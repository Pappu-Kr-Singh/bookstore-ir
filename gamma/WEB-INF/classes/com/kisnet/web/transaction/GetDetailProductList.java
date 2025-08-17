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
import com.kisnet.web.exceptions.PasskeyException;
import com.kisnet.xml.*;

/**
 *
 * @author  joesulewski
 * @version
 */
public class GetDetailProductList extends RecordHandlerServlet {
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        DatabaseProperties databaseProperties=getDatabaseProperties(request);
        Document document=null;
        Node root=null;
        Element element;
        Element info;
        TransformXML transformXML;
        boolean asXML=isXMLRequest(request);
        String templateFile=null;
        int transactionHeaderId;
        double transactionNumber;
        GetTransactionHeader getHeader;
        TransactionHeaderRecord header=null;
        TransactionInformationRecord transactionInfoRecord=null;
        XMLCache cache=new XMLCache();
        int parentId=0;
        int linkId=0;
        int relationshipId=0;
        boolean enablePaging=false;
        int pageNumber=0;
        RelationshipXMLOptions options=new RelationshipXMLOptions();
        
        PrintWriter out = getPrintWriter(request,response);
        
        if (isUserLoggedIn(request,response,true)){
            try{
                transactionHeaderId=Integer.parseInt(request.getParameter("headerid"));
                transactionNumber=Double.parseDouble(request.getParameter("trxnumber"));
                try{
                    parentId=Integer.parseInt(request.getParameter("parentid"));
                }catch(Exception e){}
                try{
                    linkId=Integer.parseInt(request.getParameter("linkid"));
                }catch(Exception e){}
                
                try{
                    relationshipId=Integer.parseInt(request.getParameter("id"));
                }catch(Exception e){}
                try{
                    pageNumber=Integer.parseInt(request.getParameter("page"));
                    if (pageNumber>=0){
                        enablePaging=true;
                    }
                }catch(Exception e){}
                
                
                getHeader=new GetTransactionHeader(databaseProperties,transactionHeaderId,transactionNumber);
                header=(TransactionHeaderRecord)getHeader.executeQuery();
                if (header!=null){
                    transactionInfoRecord=header.getTransactionInformationRecord();
                    
                    templateFile=getTemplateFile(request,header,transactionInfoRecord);
                    
                    document=buildDocumentRoot(request,databaseProperties,"products",templateFile);
                    root=document.getFirstChild();
                    
                    options.setEnablePaging(enablePaging);
                    options.setPageNumber(pageNumber);
                    options.setIncludeStaticAttributes(false);
                    options.setFollowAttributeLinks(false);
                    transactionInfoRecord.getDetailItemsSetup().getXMLProductList(document,root, header.getFromRecord(false), relationshipId, options);
                    
                    if (templateFile==null){
                        templateFile=getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName());
                    }
                    
                    out.println(getOutput(request,document,templateFile));
                }else{
                    ErrorXMLHandler error=new ErrorXMLHandler("Header not found","The specified header record was not found.","The transaction header record specified by the given record id does not exist. It's possible that you are referencing an object that has be removed or who's id has changed.");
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
        return "default/detailproductlist.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Retrieves a specific transaction header for a transaction.";
    }
    
    String getTemplateFile(HttpServletRequest request,TransactionHeaderRecord headerRecord,TransactionInformationRecord infoRecord)throws SQLException {
        if (infoRecord!=null){
            String template=infoRecord.getTemplateDetailProductList(getScenario(request));
            
            if  ( (template!=null) && (template.length()>0)){
                return getServletContext().getRealPath(getTemplateRoot()+template);
            }
        }
        return getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName());
    }
}