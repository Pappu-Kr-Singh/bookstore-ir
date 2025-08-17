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
public class AddDetailProduct extends RecordHandlerServlet {
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        DatabaseProperties databaseProperties=getDatabaseProperties(request);
        Document document=null;
        Node root=null;
        Node infoRoot=null;
        TransformXML transformXML;
        boolean asXML=isXMLRequest(request);
        String templateFile=null;
        int transactionHeaderId=0;
        double transactionNumber=0.0;
        GetTransactionHeader getHeader;
        TransactionHeaderRecord header=null;
        TransactionDetailRecord parentRecord=null;
        TransactionDetailRecord newDetail=null;
        TransactionInformationRecord transactionInfoRecord=null;
        RelativesRecordGroup productRecord=null;
        XMLCache cache=new XMLCache();
        Vector productsAdded=new Vector();
        int parentId=0;
        int productIds[]=null;
        int type=AddProduct.GENERIC;
        int linkId=0;
        String responseType="success";
        String responseReason="";
        int quantity=1;
        RelativeXMLOptions relativeOptions=new RelativeXMLOptions();
        TransactionHeaderXMLOptions headerOptions=new TransactionHeaderXMLOptions();
        
        relativeOptions.setIncludeAllAttributes(false);
        
        headerOptions.setIncludeDetails(false);
        headerOptions.setIncludeAllAttributes(false);
        headerOptions.setResolveRawData(false);
        
        PrintWriter out = getPrintWriter(request,response);
        
        if (isUserLoggedIn(request,response,true)){
            try{
                transactionHeaderId=Integer.parseInt(request.getParameter("headerid"));
                transactionNumber=Double.parseDouble(request.getParameter("trxnumber"));
                //try{
                productIds=com.kisnet.database.util.GlobalFunctions.stringToArray(request.getParameter("relativeid"));
                /*}catch(Exception e){
                    int t[]=com.kisnet.database.util.GlobalFunctions.stringToArray(request.getParameter("relativeid").toString());
                    if (t.length>0){
                        productIds[0]=t[0];
                    }
                }*/
                try{
                    quantity=Integer.parseInt(request.getParameter("quantity"));
                }catch(Exception e){}
                try{
                    parentId=Integer.parseInt(request.getParameter("parentid"));
                }catch(Exception e){}
                try{
                    type=Integer.parseInt(request.getParameter("type"));
                }catch(Exception e){}
                try{
                    linkId=Integer.parseInt(request.getParameter("linkid"));
                }catch(Exception e){}
                
                getHeader=new GetTransactionHeader(databaseProperties,transactionHeaderId,transactionNumber);
                header=(TransactionHeaderRecord)getHeader.executeQuery();
                if (header!=null){
                    transactionInfoRecord=header.getTransactionInformationRecord();
                    try{
                        for (int i=0;i<productIds.length;i++){
                            GetRelative getRelative=new GetRelative(databaseProperties,productIds[i],true);
                            productRecord=(RelativesRecordGroup)getRelative.executeQuery();
                            
                            if (parentId>0){
                                GetDetail getDetail=new GetDetail(databaseProperties,parentId,false);
                                parentRecord=(TransactionDetailRecord)getDetail.executeQuery();
                                if (parentRecord.getHeaderId()!=header.getId()){
                                    parentRecord=null;
                                }
                            }
                            if (productRecord!=null){
                                if (parentRecord!=null){
                                    newDetail=header.addProduct(transactionInfoRecord,parentRecord, productRecord,type, linkId);
                                }else{
                                    newDetail=header.addProduct(transactionInfoRecord, productRecord,type, linkId);
                                }
                                if (newDetail!=null){
                                    newDetail.setQuantity(quantity);
                                    newDetail.writeRecord();
                                }
                                productsAdded.addElement(productRecord);
                            }else{
                                ErrorXMLHandler error=new ErrorXMLHandler("Product not found","The specified product record was not found.","The product specified by the given record id does not exist. It's possible that you are referencing an object that has be removed or who's id has changed.");
                                out.println(error.getErrorHTML(this,asXML));
                                out.close();
                                return;
                            }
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
                    ErrorXMLHandler error=new ErrorXMLHandler("Header not found","The specified header record was not found.","The transaction header record specified by the given record id does not exist. It's possible that you are referencing an object that has be removed or who's id has changed.");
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
                if (transactionHeaderId==0){
                    ErrorXMLHandler error=new ErrorXMLHandler("Header ID not found","The headerid parameter must be specified.","The header id must be the id for the transaction header record that the product will be added.");
                    out.println(error.getErrorHTML(this,asXML));
                }
                if (transactionNumber==0.0){
                    ErrorXMLHandler error=new ErrorXMLHandler("Transaction Number not found","The trxnumber parameter must be specified.","The transaction number must be the transaction number such as 1.1, 2.4, 1.4 etc.");
                    out.println(error.getErrorHTML(this,asXML));
                }
                if ( (productIds!=null) || (productIds.length==0)){
                    ErrorXMLHandler error=new ErrorXMLHandler("Product not found","The relativeid must be specified and refer to the product id to be added to the transaction.","The product id must the be the id number of the relative record that represents the transaction record.");
                    out.println(error.getErrorHTML(this,asXML));
                }
            }
        }
        out.close();
    }
    
    public String getDefaultTemplateName(){
        return "default/detailaddresponse.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Adds a new product record to a transaction.";
    }
    
    String getTemplateFile(HttpServletRequest request,TransactionHeaderRecord headerRecord,TransactionInformationRecord infoRecord)throws SQLException {
        if (infoRecord!=null){
            String template=infoRecord.getTemplateDetailAddResponse(getScenario(request));
            
            if  ( (template!=null) && (template.length()>0)){
                return getServletContext().getRealPath(getTemplateRoot()+template);
            }
        }
        return getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName());
    }
}