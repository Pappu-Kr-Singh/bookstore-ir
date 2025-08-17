/*
 * repository.java
 *
 * Created on February 24, 2004, 11:28 AM
 */

package com.kisnet.web.world;

import java.io.*;
import java.net.*;

import javax.servlet.*;
import javax.servlet.http.*;
import org.w3c.dom.Document;
import java.util.Vector;
import java.sql.SQLException;

import com.kisnet.database.*;
import com.kisnet.database.attributes.AttributeGroupRecord;
import com.kisnet.database.interfaces.*;
import com.kisnet.database.world.WorldRecord;
import com.kisnet.xml.*;
import com.kisnet.web.RecordHandlerServlet;

/**
 *
 * @author  joesulewski
 * @version
 */
public class Repository extends RecordHandlerServlet {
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
    
    /** Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
     * @param request servlet request
     * @param response servlet response
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        WorldRecord record;
        TransformXML transformXML;
        XMLGenerator xmlGenerator;
        Vector databaseRecords=new Vector();
        DatabaseProperties databaseProperties=getDatabaseProperties(request);
        PrintWriter out=getPrintWriter(request,response);
        RelativeXMLOptions options=new RelativeXMLOptions();
        
        options.setIncludeRelationshipAttributes(true);
        options.setIncludeStaticAttributes(true);
        options.setFollowAttributeLinks(false);
        
        
        if (isUserLoggedIn(request,response,true)){
            try{
                int id=Integer.parseInt(request.getParameter("id"));
                int tableId=Integer.parseInt(request.getParameter("tableid"));
                
                databaseRecords=getDatabaseRecords(databaseProperties,tableId,id);
                if (databaseRecords.size()>0){
                    record=(WorldRecord)databaseRecords.elementAt(0);
                    xmlGenerator=new XMLGenerator(databaseRecords,"worldrecords",options);
                    
                    transformXML=new TransformXML();
                    if ((request.getParameter("xml")!=null)&&(request.getParameter("xml").equalsIgnoreCase("true"))){
                        out.println(transformXML.transformXML((Document)xmlGenerator.executeLogic()));
                    }else{
                        out.println(transformXML.transformXML((Document)xmlGenerator.executeLogic(),getTemplateFile(request,record)));
                    }
                }else{
                    out.println("Repository record not found");
                }
            }catch(NumberFormatException e){
                out.println(e.getMessage());
            }catch(SQLException e){
                out.println(e.getMessage());
                e.printStackTrace();
            }catch(Exception e){
                out.println(e.getMessage());
                e.printStackTrace();
            }
        }
        out.close();
    }
    
    /** Handles the HTTP <code>GET</code> method.
     * @param request servlet request
     * @param response servlet response
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }
    
    /** Handles the HTTP <code>POST</code> method.
     * @param request servlet request
     * @param response servlet response
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }
    
    public String getDefaultTemplateName(String tableName){
        return "default/edit"+tableName+".xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Short description";
    }
    
    public String getTemplateAttributeName(HttpServletRequest request) throws SQLException{
        return "s.system.template.repository.read"+getScenario(request);
    }
    
    String getTemplateFile(HttpServletRequest request,WorldRecord worldRecord)throws SQLException {
        AttributeGroupRecord attribute;

        attribute=worldRecord.getStaticAttributeValue(getTemplateAttributeName(request),false);
        if ((attribute!=null) && (attribute.getValueRecord()!=null) && (attribute.getValueRecord().getValue().trim().length()>0)){
            return getServletContext().getRealPath(getTemplateRoot()+attribute.getValueRecord().getValue());
        }
        return getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName(worldRecord.getDatabase().getTableName()));
    }
}
