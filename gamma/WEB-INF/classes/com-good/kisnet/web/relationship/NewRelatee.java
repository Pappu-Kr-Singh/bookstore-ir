/*
 * relationship.java
 *
 * Created on February 24, 2004, 11:28 AM
 */

package com.kisnet.web.relationship;

import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.SQLException;

import com.kisnet.database.*;
import com.kisnet.database.exception.RecordDuplicationException;
import com.kisnet.database.relationship.RelationshipsRecordGroup;

/**
 *
 * @author  joesulewski
 * @version
 */
public class NewRelatee extends RelationshipAction {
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
        return relationship.getRelationshipsRecord().createNewRelateeRecord(worldRecordId);
    }
        
    public String getDefaultTemplateName(){
        return "default/newrelatee.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Adds a new relatee to a relationship";
    }
    
    public String getTemplateAttributeName(HttpServletRequest request) throws SQLException{
        return "s.system.template.relationship.newrelatee"+getScenario(request);
    }
}
