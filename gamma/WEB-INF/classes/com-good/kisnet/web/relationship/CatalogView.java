/*
 * Catalog.java
 *
 * Created on February 28, 2005, 2:45 PM
 */

package com.kisnet.web.relationship;

import javax.servlet.http.*;
import java.sql.SQLException;

/**
 *
 * @author  joesulewski
 */
public class CatalogView extends Relationship{
    
    /** Creates a new instance of Catalog */
    public CatalogView() {
    }
    
    public String getDefaultTemplateName(){
        return "default/catalog.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Retrieves the relationship information";
    }
    
    public String getTemplateAttributeName(HttpServletRequest request) throws SQLException{
        return "s.system.template.catalog.read"+getScenario(request);
    }
}
