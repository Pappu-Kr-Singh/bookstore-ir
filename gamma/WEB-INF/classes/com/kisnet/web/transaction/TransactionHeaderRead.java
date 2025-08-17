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
import com.kisnet.database.transaction.*;
import com.kisnet.database.transaction.queries.GetTransactionHeader;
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
public class TransactionHeaderRead extends RecordHandlerServlet {
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        DatabaseProperties databaseProperties=getDatabaseProperties(request);
        Document document;
        TransformXML transformXML;
        boolean asXML=isXMLRequest(request);
        int headerId;
        double transactionNumber;
        GetTransactionHeader getHeader;
        TransactionHeaderRecord header;
        TransactionInformationRecord transactionInfoRecord;
        XMLCache cache=new XMLCache();
        RelativeXMLOptions relativeOptions=new RelativeXMLOptions();
        TransactionHeaderXMLOptions headerOptions=new TransactionHeaderXMLOptions();
        
        relativeOptions.setIncludeAllAttributes(false);
        headerOptions.setIncludeDetails(true);
        headerOptions.setIncludeAllAttributes(false);
        
        //response.setContentType("text/html");
        PrintWriter out = getPrintWriter(request,response);
        
        if (isUserLoggedIn(request,response,true)){
            try{
                headerId=Integer.parseInt(request.getParameter("id"));
                transactionNumber=Double.parseDouble(request.getParameter("trxnumber"));
                
                getHeader=new GetTransactionHeader(databaseProperties,headerId,transactionNumber);
                header=(TransactionHeaderRecord)getHeader.executeQuery();
                if (header!=null){
                    transactionInfoRecord=header.getTransactionInformationRecord();
                    String templateFile=getTemplateFile(request,header,transactionInfoRecord);

                    document=buildDocumentRoot(request,databaseProperties,"transactionheaders",templateFile);
                    Node root=document.getFirstChild();
                    
                    Node r=root.appendChild(transactionInfoRecord.getXMLDomNode(document, cache, new Stack(),relativeOptions));
                    r.appendChild(header.getXMLDomNode(transactionInfoRecord, document, cache, new Stack(), headerOptions));
                    root.appendChild(r);
                    
                    out.println(getOutput(request,document,templateFile));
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
        return "default/transactionheaderread.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Retrieves a specific transaction header for a transaction.";
    }
    
    String getTemplateFile(HttpServletRequest request,TransactionHeaderRecord headerRecord,TransactionInformationRecord infoRecord)throws SQLException {
        if (infoRecord!=null){
            String template=infoRecord.getTemplateHeaderRead(getScenario(request));
            
            if  ( (template!=null) && (template.length()>0)){
                return getServletContext().getRealPath(getTemplateRoot()+template);
            }
        }
        return getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName());
    }
}