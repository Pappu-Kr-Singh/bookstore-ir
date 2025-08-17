/*
 * relative.java
 *
 * Created on February 24, 2004, 9:04 AM
 */

package com.kisnet.web.transaction;

import java.io.*;
import java.net.*;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.xml.parsers.*;
import java.util.*;
import java.sql.SQLException;
import org.w3c.dom.*;

import com.kisnet.database.*;
import com.kisnet.database.interfaces.TransferActionInterface;
import com.kisnet.database.transaction.*;
import com.kisnet.database.transaction.queries.GetTransactionHeader;
import com.kisnet.database.transaction.queries.GetDetail;
import com.kisnet.database.relationship.RelativesRecordGroup;
import com.kisnet.xml.TransformXML;
import com.kisnet.web.*;
import com.kisnet.web.util.ErrorXMLHandler;
import com.kisnet.web.exceptions.PasskeyException;
import com.kisnet.xml.*;

/**
 *
 * @author  joesulewski
 * @version
 */
public class TransactionDetailTransfer extends TransactionHeaderCreate {
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        DatabaseProperties databaseProperties=getDatabaseProperties(request);
        Document document=null;
        boolean asXML=isXMLRequest(request);
        int headerId;
        double transactionNumber;
        int detailIds[];
        TransactionDetailRecord detailRecords[];
        int sourceId=0;
        int destinationId=0;
        int index=0;
        int page=0;
        SourceSetupFields sourceSetup;
        TransferSourceHandler sourceHandler;
        TransferSourceHandler destinationHandler;
        
        GetTransactionHeader getHeader;
        GetDetail getDetail;
        TransactionHeaderRecord header;
        TransactionHeaderRecord newHeader=null;
        TransactionDetailRecord detail;
        TransactionInformationRecord transactionInfoRecord;
        TransactionInformationRecord destinationTransactionInfoRecord;
        XMLCache cache=new XMLCache();
        RelativeXMLOptions relativeOptions=new RelativeXMLOptions();
        TransactionHeaderXMLOptions headerOptions=new TransactionHeaderXMLOptions();
        TransactionDetailXMLOptions detailOptions=new TransactionDetailXMLOptions();
        String templateFile="";
        String responseType="";
        String responseReason="";
        RelativesRecordGroup fromRecord=null;
        RelativesRecordGroup toRecord=null;
        
        relativeOptions.setIncludeAllAttributes(false);
        headerOptions.setIncludeDetails(false);
        headerOptions.setIncludeAllAttributes(false);
        detailOptions.setIncludeColumnHeaders(false);
        detailOptions.setIncludeAllAttributes(false);
        
        PrintWriter out = getPrintWriter(request,response);
        
        if (isUserLoggedIn(request,response,true)){
            try{
                headerId=Integer.parseInt(request.getParameter("headerid"));
                transactionNumber=Double.parseDouble(request.getParameter("trxnumber"));
                detailIds=com.kisnet.database.util.GlobalFunctions.stringToArray(request.getParameter("detailids"));
                try{
                    int ids[]=com.kisnet.database.util.GlobalFunctions.stringToArray(request.getParameter("sourceid"));
                    if (ids.length>0){
                        sourceId=ids[0];
                    }
                }catch(Exception e){}
                try{
                    int ids[]=com.kisnet.database.util.GlobalFunctions.stringToArray(request.getParameter("destinationid"));
                    if (ids.length>0){
                        destinationId=ids[0];
                    }
                }catch(Exception e){}
                try{
                    index=Integer.parseInt(request.getParameter("index"));
                }catch(Exception e){}
                try{
                    page=Integer.parseInt(request.getParameter("page"));
                }catch(Exception e){}
                
                getHeader=new GetTransactionHeader(databaseProperties,headerId,transactionNumber);
                header=(TransactionHeaderRecord)getHeader.executeQuery();
                if (header!=null){
                    transactionInfoRecord=header.getTransactionInformationRecord();
                    String pathId=header.getDestinationPathId(transactionInfoRecord);
                    TransferActionInterface transferAction=transactionInfoRecord.getTransferActionHandler(pathId);
                    destinationTransactionInfoRecord=transactionInfoRecord.getDestinationTransaction(header.getDestinationPathId(transactionInfoRecord));
                    
                    if (transferAction.isCloseoutTransaction(transactionInfoRecord,pathId)==false){
                        if (sourceId==0){
                            sourceSetup=destinationTransactionInfoRecord.getFromSetup();
                            sourceHandler=new TransferSourceHandler(transactionInfoRecord, destinationTransactionInfoRecord, header, sourceSetup);
                            if  (sourceHandler.isSourceFound()==false){
                                templateFile=getSourceTemplateFile(request,destinationTransactionInfoRecord);
                                document=buildDocumentRoot(request,databaseProperties,"transactioncreate",templateFile);
                                addSourceXML(document,sourceSetup,index,page);
                            }
                        }
                        
                        if ((destinationId==0)&&(templateFile.length()==0)){
                            sourceSetup=destinationTransactionInfoRecord.getToSetup();
                            destinationHandler=new TransferSourceHandler(transactionInfoRecord, destinationTransactionInfoRecord, header, sourceSetup);
                            if  (destinationHandler.isSourceFound()==false){
                                templateFile=getDestinationTemplateFile(request,destinationTransactionInfoRecord);
                                document=buildDocumentRoot(request,databaseProperties,"transactioncreate",templateFile);
                                addSourceXML(document,sourceSetup,index,page);
                            }
                        }
                    }
                    
                    if ((templateFile.length()>0)&&(document!=null)){
                        Node root=document.getFirstChild();
                        Node r=root.appendChild(destinationTransactionInfoRecord.getXMLDomNode(document, cache, new Stack(),relativeOptions));
                        out.println(getOutput(request,document,templateFile));
                    }else{
                        detailRecords=new TransactionDetailRecord[detailIds.length];
                        for (int i=0;i<detailIds.length;i++){
                            getDetail=new GetDetail(databaseProperties,detailIds[i],false);
                            TransactionRecordGroup group=(TransactionRecordGroup)getDetail.executeQuery();
                            detail=null;
                            if (group!=null){
                                detail=group.getDetailRecord();
                            }
                            detailRecords[i]=detail;
                        }
                        
                        if (destinationTransactionInfoRecord!=null){
                            fromRecord=getSourceRecord(databaseProperties,destinationTransactionInfoRecord.getFromSetup(),sourceId);
                            toRecord=getSourceRecord(databaseProperties,destinationTransactionInfoRecord.getToSetup(),destinationId);
                        }
                        templateFile=getTemplateFile(request,header,transactionInfoRecord);
                        document=buildDocumentRoot(request,databaseProperties,"response",templateFile);
                        Node root=document.getFirstChild();
                        
                        try{                            
                            if (transactionInfoRecord.isAutomateTransfer()){
                                WebAutomateTransferDetails webAutomate=new WebAutomateTransferDetails(null,databaseProperties,transactionInfoRecord.getAutomateTransferDestination());
                                webAutomate.transferDetails(transactionInfoRecord, destinationTransactionInfoRecord,header, detailRecords,fromRecord,toRecord,pathId);
                                destinationTransactionInfoRecord=webAutomate.getLastTransactionInformationRecord();
                                newHeader=webAutomate.getLastHeaderRecord();
                                
                                //Was automate stopped for a request
                                if (webAutomate.isRequestInfo()){
                                    if (webAutomate.isRequestSource()){
                                        sourceSetup=destinationTransactionInfoRecord.getFromSetup();
                                        templateFile=getSourceTemplateFile(request,destinationTransactionInfoRecord);
                                        document=buildDocumentRoot(request,databaseProperties,"transactioncreate",templateFile);
                                        addSourceXML(document,sourceSetup,index,page);
                                        out.println(getOutput(request,document,templateFile));
                                        out.close();
                                        return;
                                    }
                                    if (webAutomate.isRequestDestination()){
                                        sourceSetup=destinationTransactionInfoRecord.getToSetup();
                                        templateFile=getDestinationTemplateFile(request,destinationTransactionInfoRecord);
                                        document=buildDocumentRoot(request,databaseProperties,"transactioncreate",templateFile);
                                        addSourceXML(document,sourceSetup,index,page);
                                        out.println(getOutput(request,document,templateFile));
                                        out.close();
                                        return;
                                    }
                                }
                            }else{
                                newHeader=transferAction.transferHeader(transactionInfoRecord, destinationTransactionInfoRecord,header, detailRecords,fromRecord,toRecord,pathId);
                            }
                            responseType="success";
                        }catch(com.kisnet.database.exception.RecordDuplicationException e){
                            responseType="failure";
                            responseReason=e.getMessage();
                        }catch(com.kisnet.database.exception.OperationCanceledException e){
                            responseType="failure";
                            responseReason=e.getMessage();
                        }
                        Element branch=document.createElement("success");
                        branch.appendChild(document.createTextNode(responseType));
                        root.appendChild(branch);
                        branch=document.createElement("reason");
                        branch.appendChild(document.createTextNode(responseReason));
                        root.appendChild(branch);
                        
                        branch=document.createElement("source");
                        root.appendChild(branch);
                        Node r=root.appendChild(transactionInfoRecord.getXMLDomNode(document, cache, new Stack(),relativeOptions));
                        r.appendChild(header.getXMLDomNode(transactionInfoRecord, document, cache, new Stack(), headerOptions));
                        branch.appendChild(r);
                        
                        branch=document.createElement("destination");
                        root.appendChild(branch);
                        if  ((newHeader!=null)&&(destinationTransactionInfoRecord!=null)){
                            r=root.appendChild(destinationTransactionInfoRecord.getXMLDomNode(document, cache, new Stack(),relativeOptions));
                            r.appendChild(newHeader.getXMLDomNode(destinationTransactionInfoRecord, document, cache, new Stack(), headerOptions));
                            branch.appendChild(r);
                        }
                        
                        branch=document.createElement("products");
                        root.appendChild(branch);
                        for (int i=0;i<detailRecords.length;i++){
                            branch.appendChild(detailRecords[i].getXMLDomNode(document,cache,new Stack(),detailOptions));
                        }
                        out.println(getOutput(request,document,templateFile));
                    }
                }else{
                    ErrorXMLHandler error=new ErrorXMLHandler("Transaction Header Error","Transaction Header not found","Unable to find the transaction header with the id "+headerId);
                    out.println(error.getErrorHTML(this,asXML));
                }
            }catch(NumberFormatException e){
            }catch(java.sql.SQLException e){
            }catch(ParserConfigurationException e){
                ErrorXMLHandler error=new ErrorXMLHandler("Parser Configuration Exception","A parser exception was thrown trying to create the html file.",e.getMessage());
                out.println(error.getErrorHTML(this,asXML));
                e.printStackTrace();
            }catch(javax.xml.transform.TransformerConfigurationException e){
                ErrorXMLHandler error=new ErrorXMLHandler("Transformer Configuration Exception","A transformer exception was thrown trying to create the html file.",e.getMessage());
                out.println(error.getErrorHTML(this,asXML));
                e.printStackTrace();
            }catch(javax.xml.transform.TransformerException e){
                ErrorXMLHandler error=new ErrorXMLHandler("Transformer Configuration Exception","A transformer exception was thrown trying to create the html file.",e.getMessage());
                out.println(error.getErrorHTML(this,asXML));
                e.printStackTrace();
            }catch(PasskeyException e){
                out.println(getKeyErrorMessage(e));
            }
        }
        out.close();
    }
    
    public String getDefaultTemplateName(){
        return "default/detailtransferresponse.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Transfers selected detail records for a specific header";
    }
    
    String getSourceTemplateFile(HttpServletRequest request,TransactionInformationRecord infoRecord)throws SQLException {
        if (infoRecord!=null){
            String template=infoRecord.getTemplateTransactionRequestSource(getScenario(request));
            
            if  ( (template!=null) && (template.length()>0) ){
                return getServletContext().getRealPath(getTemplateRoot()+template);
            }
        }
        return getServletContext().getRealPath(getTemplateRoot()+"default/transactionheaderrequestsource.xsl");
    }
    
    String getDestinationTemplateFile(HttpServletRequest request,TransactionInformationRecord infoRecord)throws SQLException {
        if (infoRecord!=null){
            String template=infoRecord.getTemplateTransactionRequestDestination(getScenario(request));
            
            if  ( (template!=null) && (template.length()>0) ){
                return getServletContext().getRealPath(getTemplateRoot()+template);
            }
        }
        return getServletContext().getRealPath(getTemplateRoot()+"default/transactionheaderrequestdestination.xsl");
    }
    
    String getTemplateFile(HttpServletRequest request,TransactionHeaderRecord headerRecord,TransactionInformationRecord infoRecord)throws SQLException {
        if (infoRecord!=null){
            String template=infoRecord.getTemplateTransactionTransferResponse(getScenario(request));
            
            if  ( (template!=null) && (template.length()>0)){
                return getServletContext().getRealPath(getTemplateRoot()+template);
            }
        }
        return getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName());
    }
}