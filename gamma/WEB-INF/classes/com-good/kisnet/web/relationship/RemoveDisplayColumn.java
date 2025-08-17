/*
 * relationship.java
 *
 * Created on February 24, 2004, 11:28 AM
 */

package com.kisnet.web.relationship;

import java.net.*;

import javax.servlet.*;
import javax.servlet.http.*;
import java.util.*;
import java.sql.SQLException;

import com.kisnet.database.*;
import com.kisnet.database.exception.RecordDuplicationException;
import com.kisnet.database.relationship.RelationshipsRecordGroup;
import com.kisnet.web.util.*;

/**
 *
 * @author  joesulewski
 * @version
 */
public class RemoveDisplayColumn extends NewRelative {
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
        String action=request.getParameter("action");
        Vector records=getDatabaseRecords(relationship.getRelationshipsRecord().getDatabaseProperties(),DatabaseConstants.VALUENAMES_ID, (long)worldRecordId);
        DatabaseRecord record=null;
        
        if (records.size()>0){
            record=(DatabaseRecord)records.elementAt(0);
            relationship.getRelationshipsRecord().removeDisplayColumn(worldRecordId);
        }
        return record;
    }
    
    public String getDefaultTemplateName(){
        return "default/removedisplaycolumn.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Removes a new display column to a relationship";
    }
    
    public String getTemplateAttributeName(HttpServletRequest request) throws SQLException{
        return "s.system.template.relationship.removecolumn"+getScenario(request);
    }
}
