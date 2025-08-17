/*
 * relative.java
 *
 * Created on February 24, 2004, 9:04 AM
 */

package com.kisnet.web.relationship;

import java.io.*;
import java.net.*;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.xml.parsers.*;
import java.sql.SQLException;
import java.util.*;
import org.w3c.dom.*;

import com.kisnet.database.*;
import com.kisnet.database.relationship.RelativesRecord;

import com.kisnet.web.util.*;
import com.kisnet.xml.XMLCache;

/**
 *
 * @author  joesulewski
 * @version
 */
public class RelativeWrite extends RelativeRead {
    int templateAttributeId=0;
    
    /** Initializes the servlet.
     */
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
    }
    
    /** Destroys the servlet.
     */
    public void destroy() {
        super.destroy();
    }
    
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
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Handles writing data for relative records";
    }
    
    public String getDefaultTemplateName(){
        return "default/relativewrite.xsl";
    }
    
    public int getTemplateAttributeId(){
        if (templateAttributeId==0){
        }
        return 0;
    }
    
    public String getTemplateAttributeName(HttpServletRequest request) throws SQLException{
        return "s.system.template.relative.write"+getScenario(request);
    }
}
