/*
 * relationship.java
 *
 * Created on February 24, 2004, 11:28 AM
 */

package com.kisnet.web.relationship;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.SQLException;
import javax.xml.parsers.*;
import org.w3c.dom.*;
import java.util.*;
import javax.xml.transform.*;

import com.kisnet.database.*;
import com.kisnet.database.exception.RecordDuplicationException;
import com.kisnet.database.relationship.RelativesRecord;
import com.kisnet.database.relationship.RelationshipsRecordGroup;
import com.kisnet.database.relationship.actions.DeleteRelativeRecord;
import com.kisnet.web.util.*;

/**
 *
 * @author  joesulewski
 * @version
 */
public class DeleteRelative extends NewRelative {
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
        
    public DatabaseRecord doRelationshipAction(HttpServletRequest request,RelationshipsRecordGroup relationship,int relativeId)throws RecordDuplicationException,SQLException{
        Vector records=getDatabaseRecords(relationship.getRelationshipsRecord().getDatabaseProperties(),DatabaseConstants.RELATIVESDATA_ID,relativeId);
        
        if (records.size()>0){
            RelativesRecord relative=(RelativesRecord)records.elementAt(0);
            
            if (relative!=null){
                if (relationship==null){
                    relationship=relative.getRelationship(true,false);
                }
                DeleteRelativeRecord deleteRecord=new DeleteRelativeRecord(relationship.getRelationshipsRecord().getDatabaseProperties(),relative);
                deleteRecord.performAction();
                return relative.getWorldRecord();
            }
        }
        return null;
    }
    
    public String getDefaultTemplateName(){
        return "default/deleterelative.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Removes a relative from a relationship";
    }
    
    public String getTemplateAttributeName(HttpServletRequest request) throws SQLException{
        return "s.system.template.relationship.deleterelative"+getScenario(request);
    }
}