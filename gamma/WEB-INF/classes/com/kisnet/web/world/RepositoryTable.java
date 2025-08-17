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
import com.kisnet.database.queries.GenericQuery;
import com.kisnet.database.queries.GetAllRecords;
import com.kisnet.database.world.WorldRecord;
import com.kisnet.database.world.queries.GetTopLinkPath;
import com.kisnet.xml.*;
import com.kisnet.web.RecordHandlerServlet;

/**
 *
 * @author  joesulewski
 * @version
 */
public class RepositoryTable extends RecordHandlerServlet {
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
        DatabaseFactory factory=new DatabaseFactory(databaseProperties);
        PrintWriter out=getPrintWriter(request,response);
        GenericQuery query;
        String type="view"; //Can be either view or selection
        int linkid=0;
        boolean showRoot=false;
        RelativeXMLOptions options=new RelativeXMLOptions();
        
        options.setIncludeAllAttributes(false);
        
        if (isUserLoggedIn(request,response,true)){
            try{
                int tableId=Integer.parseInt(request.getParameter("tableid"));
                try{
                    linkid=Integer.parseInt(request.getParameter("linkid"));
                }catch(Exception e){}
                type=request.getParameter("type");
                if (type==null){
                    type="view";
                }
                try{
                    showRoot=com.kisnet.database.util.GlobalFunctions.getBooleanValue(request.getParameter("root"));
                }catch(Exception e){}
                
                System.out.println("Show root "+showRoot);
                if (showRoot){
                    query=new GetTopLinkPath((com.kisnet.database.world.WorldDatabase)factory.openDatabase(tableId));
                }else{
                    query=new GetAllRecords(factory.openDatabase(tableId));
                    if (linkid>0){
                        query.setSearchFilter("linkid="+linkid);
                    }
                }
                databaseRecords=(Vector)query.executeQuery();
                if (databaseRecords.size()>0){
                    record=(WorldRecord)databaseRecords.elementAt(0);
                    xmlGenerator=new XMLGenerator(databaseRecords,"worldrecords", options);
                    
                    Document document=(Document)xmlGenerator.executeLogic();
                    String templateFile=getTemplateFile(request,record,type);
                    addTemplateNameToRootXML(document, document.getFirstChild(),templateFile);
                    
                    transformXML=new TransformXML();
                    if ((request.getParameter("xml")!=null)&&(request.getParameter("xml").equalsIgnoreCase("true"))){
                        out.println(transformXML.transformXML(document));
                    }else{
                        out.println(transformXML.transformXML(document,templateFile));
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
    
    public String getDefaultTemplateName(String tableName,String type){
        if (type.trim().equalsIgnoreCase("edit")){
            return "default/edit"+tableName+".xsl";
        }
        return "default/view"+tableName+".xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Short description";
    }
    
    public String getTemplateAttributeName(HttpServletRequest request) throws SQLException{
        return "s.system.template.repository.read.success"+getScenario(request);
    }
    
    String getTemplateFile(HttpServletRequest request,WorldRecord worldRecord,String type)throws SQLException {
        AttributeGroupRecord attribute;
        
        attribute=worldRecord.getStaticAttributeValue(getTemplateAttributeName(request),false);
        if ((attribute!=null) && (attribute.getValueRecord()!=null) && (attribute.getValueRecord().getValue().trim().length()>0)){
            return getServletContext().getRealPath(getTemplateRoot()+attribute.getValueRecord().getValue());
        }
        return getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName(worldRecord.getDatabase().getTableName(),type));
    }
}
