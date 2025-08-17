/*
 * relative.java
 *
 * Created on February 24, 2004, 9:04 AM
 */

package com.kisnet.web.attributes;

import java.io.*;
import java.net.*;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.xml.parsers.*;
import java.util.*;
import org.w3c.dom.*;

import com.kisnet.database.*;
import com.kisnet.xml.TransformXML;
import com.kisnet.web.util.*;
import com.kisnet.web.util.ErrorXMLHandler;
import com.kisnet.web.RecordHandlerServlet;
import com.kisnet.web.relationship.RelativeRead;

/**
 *
 * @author  joesulewski
 * @version
 */
public class AttributeWrite extends RelativeRead {
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Handles writing data for relative records";
    }
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Enumeration attributeNames=request.getParameterNames();
        DatabaseProperties databaseProperties=getDatabaseProperties(request);
        DocumentBuilderFactory factory=DocumentBuilderFactory.newInstance();
        DocumentBuilder builder;
        Document document;
        TransformXML transformXML;
        boolean asXML=false;
        
        //response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        
        asXML=isXMLRequest(request);
                
        if (isUserLoggedIn(request,response,true)){
            FieldHandler f=new FieldHandler(request,databaseProperties);
            f.handleFields(attributeNames);
            
            if (f.isErrorsExist()==false){
                try{
                    builder =factory.newDocumentBuilder();
                    document = builder.newDocument();
                    Element root = (Element)document.createElement("atributewrite");
                    document.appendChild(root);
                    Element branch=document.createElement("success");
                    branch.appendChild(document.createTextNode("true"));
                    root.appendChild(branch);
                    
                    addTemplateNameToRootXML(document,root,getTemplateRoot()+"default/attributewritesuccess.xsl");
                    transformXML=new TransformXML();
                    if (asXML){
                        out.println(transformXML.transformXML(document));
                    }else{
                        out.println(transformXML.transformXML(document,getServletContext().getRealPath(getTemplateRoot()+"default/attributewritesuccess.xsl")));
                    }
                }catch(Exception e){
                    ErrorXMLHandler errorHandler=new ErrorXMLHandler("Attribute right error","An error occured writing the attributes",e.getMessage());
                    out.println(errorHandler.getErrorHTML(this,asXML));
                }
            }else{
                ErrorXMLHandler errorHandler=new ErrorXMLHandler("Attribute right error","An error occured writing the attributes",f.getErrors());
                out.println(errorHandler.getErrorHTML(this,asXML));
            }
        }
        out.close();
    }
}