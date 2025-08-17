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
import com.kisnet.web.util.FieldHandler;
import com.kisnet.xml.*;

/**
 *
 * @author  joesulewski
 * @version
 */
public class TransactionHeaderEdit extends TransactionHeaderRead {
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Enumeration attributeNames=request.getParameterNames();
        DatabaseProperties databaseProperties=getDatabaseProperties(request);
        FieldHandler f=new FieldHandler(request,databaseProperties);
        
        if (isUserLoggedIn(request,response,true)){
            f.handleFields(attributeNames);
            if (f.isErrorsExist()){
                PrintWriter out=getPrintWriter(request,response);
                ErrorXMLHandler errorHandler=new ErrorXMLHandler("Attribute Error","An error occured editing the attribute",f.getErrors());
                out.println(errorHandler.getErrorHTML(this,isXMLRequest(request)));
                out.close();
            }
        }
        if (f.isErrorsExist()==false){
            super.processRequest(request,response);
        }
    }
    
    public String getDefaultTemplateName(){
        return "default/transactionheaderedit.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Retrieves a specific transaction header for a transaction.";
    }
    
    String getTemplateFile(HttpServletRequest request,TransactionHeaderRecord headerRecord,TransactionInformationRecord infoRecord)throws SQLException {
        if (infoRecord!=null){
            String template=infoRecord.getTemplateHeaderEdit(getScenario(request));
            
            if  ( (template!=null) && (template.length()>0)){
                return getServletContext().getRealPath(getTemplateRoot()+template);
            }
        }
        return getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName());
    }
}