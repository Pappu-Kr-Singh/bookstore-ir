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
import java.util.Stack;
import java.util.Vector;
import org.w3c.dom.*;

import java.sql.SQLException;

import com.kisnet.database.*;
import com.kisnet.database.interfaces.*;
import com.kisnet.database.relationship.RelativesRecord;
import com.kisnet.database.relationship.RelationshipsRecordGroup;
import com.kisnet.database.attributes.AttributeGroupRecord;
import com.kisnet.database.world.WorldRecord;

import com.kisnet.xml.*;
import com.kisnet.web.util.ErrorXMLHandler;
import com.kisnet.web.RecordHandlerServlet;

/**
 *
 * @author  joesulewski
 * @version
 */
public class RelativeRead extends RecordHandlerServlet {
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
    
    /** Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
     * @param request servlet request
     * @param response servlet response
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        RelativesRecord relativeRecord;
        TransformXML transformXML;
        Vector databaseRecords=new Vector();
        DatabaseProperties databaseProperties=getDatabaseProperties(request);
        PrintWriter out=getPrintWriter(request,response);
        Document document=null;
        boolean asXML=isXMLRequest(request);
        XMLCache cache=new XMLCache();
        Stack stack=new Stack();
        RelativeXMLOptions options=new RelativeXMLOptions();
        
        if (isUserLoggedIn(request,response,true)){
            try{
                long id=Long.parseLong(request.getParameter("id"));
                
                databaseRecords=getDatabaseRecords(databaseProperties,DatabaseConstants.RELATIVESDATA_ID,id);
                if (databaseRecords.size()>0){
                    relativeRecord=(RelativesRecord)databaseRecords.elementAt(0);
                    
                    String templateFile=getTemplateFile(request,relativeRecord);
                    document = buildDocumentRoot(request,databaseProperties,"relatives",templateFile);
                    Node root=document.getFirstChild();

                    Node r=relativeRecord.getXMLDomNode(document,cache,stack,options);
                    root.appendChild(r);

                    out.println(getOutput(request,document,templateFile));
                }else{
                    ErrorXMLHandler error=new ErrorXMLHandler("Relative Record Error","Relative record not found","Unable to find the relative record with the id "+id);
                    out.println(error.getErrorHTML(this,asXML));
                }
            }catch(NumberFormatException e){
                ErrorXMLHandler error=new ErrorXMLHandler("Relative Record Error","Invalid ID field","Make sure the ID parameter is an integer value");
                out.println(error.getErrorHTML(this,asXML));
            }catch(SQLException e){
                ErrorXMLHandler error=new ErrorXMLHandler("SQL Error","An sql error occured",e.getMessage());
                out.println(error.getErrorHTML(this,asXML));
                e.printStackTrace();
            }catch(Exception e){
                ErrorXMLHandler error=new ErrorXMLHandler("Relative Record Error","An error occured trying to retrieve the relative record",e.getMessage());
                out.println(error.getErrorHTML(this,asXML));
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
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Retrieves the data behind a relative record";
    }
    
    public String getDefaultTemplateName(){
        return "default/relativeview.xsl";
    }
    
    public int getTemplateAttributeId(){
        if (templateAttributeId==0){
        }
        return 0;
    }
    
    public String getTemplateAttributeName(HttpServletRequest request) throws SQLException{
        return "s.system.template.relative.read"+getScenario(request);
    }
    
    String getTemplateFile(HttpServletRequest request,RelativesRecord relativeRecord)throws SQLException {
        RelationshipsRecordGroup relationship;
        WorldRecord worldRecord;
        AttributeGroupRecord attribute=relativeRecord.getRelationshipAttributeValue(getTemplateAttributeName(request),false);
        
        if (attribute==null){
            relationship=relativeRecord.getRelationship(true,false);
            attribute=relationship.getRelationshipNameRecord().getStaticAttributeValue(getTemplateAttributeName(request),false);
        }
        if (attribute==null){
            worldRecord=relativeRecord.getWorldRecord();
            attribute=worldRecord.getStaticAttributeValue(getTemplateAttributeName(request),false);
        }
        if ((attribute!=null) && (attribute.getValueRecord()!=null) && (attribute.getValueRecord().getValue().trim().length()>0)){
            return getServletContext().getRealPath(getTemplateRoot()+attribute.getValueRecord().getValue());
        }
        return getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName());
    }
}
