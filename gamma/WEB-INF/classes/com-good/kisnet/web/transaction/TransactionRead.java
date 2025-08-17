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
import java.sql.Date;
import java.sql.Timestamp;
import java.sql.SQLException;
import org.w3c.dom.*;

import com.kisnet.database.*;
import com.kisnet.database.queries.GenericQuery;
import com.kisnet.database.transaction.*;
import com.kisnet.database.transaction.queries.GetTransactionHeaders;
import com.kisnet.database.transaction.queries.GetTransactionHeadersByDate;
import com.kisnet.database.transaction.queries.GetTransactionHeadersForType;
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
public class TransactionRead extends RecordHandlerServlet {
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        DatabaseProperties databaseProperties=getDatabaseProperties(request);
        Document document=null;
        Node root=null;
        Node infoRoot=null;
        TransformXML transformXML;
        boolean asXML=isXMLRequest(request);
        String templateFile=null;
        int transactionTypeId;
        double transactionNumber;
        GenericQuery getHeaders;
        TransactionHeaderRecord header;
        TransactionInformationRecord transactionInfoRecord=null;
        XMLCache cache=new XMLCache();
        Vector headers;
        int fromId=0;
        int toId=0;
        int headerId=0;
        java.sql.Timestamp fromDate=null;
        java.sql.Timestamp toDate=null;
        boolean dateParsed=false;
        RelativeXMLOptions relativeOptions=new RelativeXMLOptions();
        TransactionHeaderXMLOptions headerOptions=new TransactionHeaderXMLOptions();
        
        relativeOptions.setIncludeAllAttributes(false);
        headerOptions.setIncludeDetails(false);
        headerOptions.setIncludeAllAttributes(false);
        
        PrintWriter out = getPrintWriter(request,response);
        
        if (isUserLoggedIn(request,response,true)){
            try{
                transactionTypeId=Integer.parseInt(request.getParameter("id"));
                transactionNumber=Double.parseDouble(request.getParameter("trxnumber"));
                try{
                    fromId=Integer.parseInt(request.getParameter("fromid"));
                }catch(Exception e){
                    fromId=0;
                }
                try{
                    toId=Integer.parseInt(request.getParameter("toid"));
                }catch(Exception e){
                    toId=0;
                }
                
                try{
                    headerId=Integer.parseInt(request.getParameter("headerid"));
                }catch(Exception e){
                    headerId=0;
                }
                
                try{
                    fromDate=new Timestamp(java.sql.Date.valueOf(request.getParameter("fromdate")).getTime());
                    toDate=new Timestamp(java.sql.Date.valueOf(request.getParameter("todate")).getTime());
                    dateParsed=true;
                }catch(Exception e){
                    dateParsed=false;
                }
                
                if (dateParsed){
                    getHeaders=new GetTransactionHeadersByDate(databaseProperties, transactionTypeId,fromDate,toDate,transactionNumber);
                }else{
                    if ( (fromId>0) || (toId>0)){
                        getHeaders=new GetTransactionHeaders(databaseProperties, transactionTypeId, fromId, toId, transactionNumber);
                    }else{
                        getHeaders=new GetTransactionHeadersForType(databaseProperties,transactionTypeId,transactionNumber);
                    }
                }
                headers=(Vector)getHeaders.executeQuery();
                for (int i=0;i<headers.size();i++){
                    header=(TransactionHeaderRecord)headers.elementAt(i);
                    if (infoRoot==null){
                        transactionInfoRecord=header.getTransactionInformationRecord();
                        templateFile=getTemplateFile(request,header,transactionInfoRecord);
                        
                        document=buildDocumentRoot(request,databaseProperties,"transactionheaders",templateFile);
                        root=document.getFirstChild();
                        infoRoot=transactionInfoRecord.getXMLDomNode(document, cache, new Stack(),relativeOptions);
                        root.appendChild(infoRoot);
                    }
                    
                    infoRoot.appendChild(header.getXMLDomNode(transactionInfoRecord, document, cache, new Stack(), headerOptions));
                    root.appendChild(infoRoot);
                }
                
                if (templateFile==null){
                    templateFile=getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName());
                }
                if (document==null){
                    document=buildDocumentRoot(request,databaseProperties,"transactionheaders",templateFile);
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
            }catch(PasskeyException e){
                out.println(getKeyErrorMessage(e));
            }
        }
        out.close();
    }
    
    public String getDefaultTemplateName(){
        return "default/transactionread.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Retrieves a specific transaction header for a transaction.";
    }
    
    String getTemplateFile(HttpServletRequest request,TransactionHeaderRecord headerRecord,TransactionInformationRecord infoRecord)throws SQLException {
        if (infoRecord!=null){
            String template=infoRecord.getTemplateTransactionRead(getScenario(request));
            
            if  ( (template!=null) && (template.length()>0)){
                return getServletContext().getRealPath(getTemplateRoot()+template);
            }
        }
        return getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName());
    }
}