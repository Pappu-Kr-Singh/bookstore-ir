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
import com.kisnet.database.transaction.actions.DeleteDetailRecord;
import com.kisnet.database.transaction.*;
import com.kisnet.database.transaction.queries.GetTransactionHeader;
import com.kisnet.database.transaction.queries.GetDetail;
import com.kisnet.xml.TransformXML;
import com.kisnet.web.*;
import com.kisnet.web.util.ErrorXMLHandler;
import com.kisnet.xml.*;

/**
 *
 * @author  joesulewski
 * @version
 */
public class RemoveDetailProduct extends RecordHandlerServlet {
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        DatabaseProperties databaseProperties=getDatabaseProperties(request);
        Document document=null;
        Node root=null;
        Node infoRoot=null;
        TransformXML transformXML;
        boolean asXML=isXMLRequest(request);
        String templateFile=null;
        GetTransactionHeader getHeader;
        TransactionHeaderRecord header=null;
        TransactionDetailRecord detailRecord=null;
        TransactionRecordGroup recordGroup=null;
        TransactionInformationRecord transactionInfoRecord=null;
        XMLCache cache=new XMLCache();
        String responseType="success";
        String responseReason="";
        RelativeXMLOptions relativeOptions=new RelativeXMLOptions();
        TransactionHeaderXMLOptions headerOptions=new TransactionHeaderXMLOptions();
        TransactionDetailXMLOptions detailOptions=new TransactionDetailXMLOptions();
        DeleteDetailRecord deleteDetailRecord;
        GetDetail getDetail;
        int detailIds[]=null;
        Vector deletedItems=new Vector();
        
        relativeOptions.setIncludeAllAttributes(false);
        
        headerOptions.setIncludeDetails(false);
        headerOptions.setIncludeAllAttributes(false);
        headerOptions.setResolveRawData(false);
        
        detailOptions.setIncludeAllAttributes(false);
        
        PrintWriter out = getPrintWriter(request,response);
        
        if (isUserLoggedIn(request,response,true)){
            try{
                detailIds=com.kisnet.database.util.GlobalFunctions.stringToArray(request.getParameter("detailid"));
                
                for (int i=0;i<detailIds.length;i++){
                    getDetail=new GetDetail(databaseProperties,detailIds[i],true);
                    recordGroup=(TransactionRecordGroup)getDetail.executeQuery();
                    
                    if (recordGroup!=null){
                        header=recordGroup.getHeaderRecord();
                        detailRecord=recordGroup.getDetailRecord();
                        if ( (transactionInfoRecord==null) || (header.getTransactionType()!=transactionInfoRecord.getTransactionDefinition().getRelativeRecord().getId())){
                            transactionInfoRecord=header.getTransactionInformationRecord();
                        }
                        
                        if (detailRecord.isDeletable()){
                            DeleteDetailRecord deleteDetail=new DeleteDetailRecord(detailRecord);
                            deleteDetail.performAction();
                            deletedItems.addElement(detailRecord);
                        }else{
                            responseType="failed";
                            responseReason="frozen";
                        }
                    }else{
                        ErrorXMLHandler error=new ErrorXMLHandler("Detail not found","The specified detail record was not found.","The transaction detail record specified by the given record id does not exist. It's possible that you are referencing an object that has be removed or who's id has changed.");
                        out.println(error.getErrorHTML(this,asXML));
                        out.close();
                        return;
                    }
                }
                templateFile=getTemplateFile(request,header,transactionInfoRecord);
                
                document=buildDocumentRoot(request,databaseProperties,"response",templateFile);
                root=document.getFirstChild();
                Element branch=document.createElement("success");
                branch.appendChild(document.createTextNode(responseType));
                root.appendChild(branch);
                
                branch=document.createElement("reason");
                branch.appendChild(document.createTextNode(responseReason));
                root.appendChild(branch);
                
                branch=document.createElement("details");
                for (int i=0;i<deletedItems.size();i++){
                    detailRecord=(TransactionDetailRecord)deletedItems.elementAt(i);
                    branch.appendChild(detailRecord.getXMLDomNode(document,cache,new Stack(),detailOptions));
                    
                }
                root.appendChild(branch);
                
                infoRoot=transactionInfoRecord.getXMLDomNode(document, cache, new Stack(),relativeOptions);
                root.appendChild(infoRoot);
                
                infoRoot.appendChild(header.getXMLDomNode(transactionInfoRecord, document, cache, new Stack(), headerOptions));
                root.appendChild(infoRoot);
                
                if (templateFile==null){
                    templateFile=getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName());
                }
                
                out.println(getOutput(request,document,templateFile));
                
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
            }catch(Exception e){
                if ( (detailIds==null) || (detailIds.length==0) ){
                    ErrorXMLHandler error=new ErrorXMLHandler("Transaction detail not found","The detailid must be specified and refer to the product id to be removed from the transaction.","The detail id must the be the id number of the transaction detail record that represents the transaction record.");
                    out.println(error.getErrorHTML(this,asXML));
                }else{
                    ErrorXMLHandler error=new ErrorXMLHandler("Unknown Error","An unknown error has occured.",e.getMessage());
                    out.println(error.getErrorHTML(this,asXML));
                }
            }
        }
        out.close();
    }
    
    public String getDefaultTemplateName(){
        return "default/detaildeleteresponse.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Removes a specific transaction detail record from a transaction.";
    }
    
    String getTemplateFile(HttpServletRequest request,TransactionHeaderRecord headerRecord,TransactionInformationRecord infoRecord)throws SQLException {
        if (infoRecord!=null){
            String template=infoRecord.getTemplateDetailDeleteResponse(getScenario(request));
            
            if  ( (template!=null) && (template.length()>0)){
                return getServletContext().getRealPath(getTemplateRoot()+template);
            }
        }
        return getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName());
    }
}