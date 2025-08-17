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
import javax.xml.transform.*;

import com.kisnet.database.*;
import com.kisnet.database.exception.RecordDuplicationException;
import com.kisnet.database.relationship.queries.GetRelationship;
import com.kisnet.database.relationship.RelativesRecord;
import com.kisnet.database.relationship.RelationshipsRecordGroup;

import com.kisnet.web.util.*;
import com.kisnet.xml.TransformXML;

/**
 *
 * @author  joesulewski
 * @version
 */
public class NewRelative extends RelationshipAction {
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
    
    public DatabaseRecord doRelationshipAction(HttpServletRequest request,RelationshipsRecordGroup relationship,int worldRecordId)throws RecordDuplicationException,SQLException{
        RelativesRecord relative =relationship.getRelationshipsRecord().createRelativesRecord(worldRecordId, true);
        if (relative!=null){
            return relative.getWorldRecord();
        }
        return null;
    }
    
    public String getDefaultTemplateName(){
        return "default/newrelative.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Adds a new relative to a relationship";
    }
    
    public String getTemplateAttributeName(HttpServletRequest request) throws SQLException{
        return "s.system.template.relationship.newrelative"+getScenario(request);
    }
}
