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
import com.kisnet.database.exception.RecordDuplicationException;
import com.kisnet.database.exception.ChildrenOutOfBoundsException;
import com.kisnet.database.exception.RecordCreationException;
import com.kisnet.database.relationship.RelativesRecordGroup;
import com.kisnet.database.relationship.queries.GetRelative;
import com.kisnet.database.transaction.actions.AddProduct;
import com.kisnet.database.transaction.*;
import com.kisnet.database.transaction.actions.CreateProduct;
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
public class ScanFromInventory extends RecordHandlerServlet {
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        DatabaseProperties databaseProperties=getDatabaseProperties(request);
        Document document=null;
        Node root=null;
        Node infoRoot=null;
        TransformXML transformXML;
        boolean asXML=isXMLRequest(request);
        String templateFile=null;
        TransactionHeaderRecord header=null;
        TransactionDetailRecord parentRecord=null;
        TransactionDetailRecord newDetail=null;
        TransactionInformationRecord transactionInfoRecord=null;
        RelativesRecordGroup parentProduct=null;
        RelativesRecordGroup productRecord=null;
        XMLCache cache=new XMLCache();
        Vector productsAdded=new Vector();
        int parentId=0;
        int quantity=1;
        double trxNumber=0.0;
        String responseType="success";
        String responseReason="";
        String identificationField="";
        String name="";
        RelativeXMLOptions relativeOptions=new RelativeXMLOptions();
        TransactionHeaderXMLOptions headerOptions=new TransactionHeaderXMLOptions();
        CreateProduct createProduct;
        TransactionRecordGroup group=null;
        
        relativeOptions.setIncludeAllAttributes(false);
        
        headerOptions.setIncludeDetails(false);
        headerOptions.setIncludeAllAttributes(false);
        headerOptions.setResolveRawData(false);
        
        PrintWriter out = getPrintWriter(request,response);
        
        if (isUserLoggedIn(request,response,true)){
            try{
                identificationField=request.getParameter("serialid");
                trxNumber=Double.parseDouble(request.getParameter("trxnumber"));
                try{
                    quantity=Integer.parseInt(request.getParameter("quantity"));
                }catch(Exception e){}
                try{
                    int i[]=com.kisnet.database.util.GlobalFunctions.stringToArray(request.getParameter("parentid"));
                    if (i.length>0){
                        parentId=i[0];
                    }
                }catch(Exception e){}
                
                GetDetail getDetail=new GetDetail(databaseProperties,parentId,true);
                group=(TransactionRecordGroup)getDetail.executeQuery();
                
                if (group!=null){
                    header=group.getHeaderRecord();
                    header.setTransactionNumber(trxNumber);
                    transactionInfoRecord=header.getTransactionInformationRecord();
                    
                    try{
                        parentProduct=group.getDetailRecord().getItemRecord(true);
                        name=parentProduct.getWorldRecord()+" - "+identificationField;
                        createProduct=new CreateProduct(transactionInfoRecord);
                        newDetail=createProduct.createProduct(header, group.getDetailRecord(),name, identificationField,true);
                        if (newDetail!=null){
                            productsAdded.addElement(newDetail.getItemRecord(true));
                        }else{
                            
                        }
                    }catch(RecordDuplicationException e){
                        responseType="fail";
                        responseReason="RecordDuplication";
                    }catch(ChildrenOutOfBoundsException e){
                        responseType="fail";
                        responseReason="ChildrenOutOfBounds";
                    }catch(RecordCreationException e){
                        responseType="fail";
                        responseReason="RecordCreation";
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
                    
                    branch=document.createElement("products");
                    for (int i=0;i<productsAdded.size();i++){
                        productRecord=(RelativesRecordGroup)productsAdded.elementAt(i);
                        branch.appendChild(productRecord.getRelativeRecord().getXMLDomNode(document,cache,new Stack(),relativeOptions));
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
                }else{
                    ErrorXMLHandler error=new ErrorXMLHandler("Detail not found","The specified detail record was not found.","The transaction detail record specified by the given record id does not exist. It's possible that you are referencing an object that has be removed or who's id has changed.");
                    out.println(error.getErrorHTML(this,asXML));
                }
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
                if (parentId==0){
                    ErrorXMLHandler error=new ErrorXMLHandler("Parent Detail ID not found","The parent item parameter must be specified.","The parent id must be the id for the detail item in which the newly scanned item will be a child.");
                    out.println(error.getErrorHTML(this,asXML));
                }
                e.printStackTrace();
            }
        }
        out.close();
    }
    
    public String getDefaultTemplateName(){
        return "default/detailscaninventoryresponse.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Adds a new product record to a transaction by scanning for the products unique serial id.";
    }
    
    /*String getTemplateFile(HttpServletRequest request,TransactionHeaderRecord headerRecord,TransactionInformationRecord infoRecord)throws SQLException {
        if (infoRecord!=null){
            String template=infoRecord.getTemplateHeaderRead(getScenario(request));
            
            if  ( (template!=null) && (template.length()>0)){
                return getServletContext().getRealPath(getTemplateRoot()+template);
            }
        }
        return getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName());
    }*/
    
    String getTemplateFile(HttpServletRequest request,TransactionHeaderRecord headerRecord,TransactionInformationRecord infoRecord)throws SQLException {
        if (infoRecord!=null){
            String template=infoRecord.getTemplateDetailScanInventoryResponse(getScenario(request));
            
            if  ( (template!=null) && (template.length()>0)){
                return getServletContext().getRealPath(getTemplateRoot()+template);
            }
        }
        return getServletContext().getRealPath(getTemplateRoot()+"default/detailscaninventoryresponse.xsl");
    }
}