/*
 * relationship.java
 *
 * Created on February 24, 2004, 11:28 AM
 */

package com.kisnet.web.relationship;

import java.io.*;
import java.net.*;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.xml.parsers.*;
import org.w3c.dom.*;
import java.util.*;
import java.sql.SQLException;

import com.kisnet.database.*;
import com.kisnet.database.attributes.AttributeGroupRecord;
import com.kisnet.database.interfaces.*;
import com.kisnet.database.relationship.RelationshipsRecord;
import com.kisnet.database.world.WorldRecord;

import com.kisnet.web.util.*;
import com.kisnet.xml.TransformXML;
import com.kisnet.xml.XMLCache;


/**
 *
 * @author  joesulewski
 * @version
 */
public class RelationshipEdit extends Relationship {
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
        f.handleFields(attributeNames);
        
        super.processRequest(request,response);
    }
    
    public String getDefaultTemplateName(){
        return "default/relationshipwrite.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Retrieves the relationship information and allows values to be entered";
    }
    
    public String getTemplateAttributeName(HttpServletRequest request) throws SQLException{
        return "s.system.template.relationship.write"+getScenario(request);
    }
}
