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
import java.util.Stack;
import java.util.Vector;
import java.sql.SQLException;

import com.kisnet.database.*;
import com.kisnet.database.attributes.AttributeGroupRecord;
import com.kisnet.database.interfaces.*;
import com.kisnet.database.relationship.RelationshipsRecord;
import com.kisnet.database.relationship.RelationshipsRecordGroup;
import com.kisnet.database.relationship.RelativesRecordGroup;
import com.kisnet.database.relationship.queries.GetRelative;
import com.kisnet.database.relationship.queries.GetRelationshipByType;
import com.kisnet.database.world.WorldRecord;

import com.kisnet.xml.*;

import com.kisnet.web.util.ErrorXMLHandler;
import com.kisnet.web.RecordHandlerServlet;


/**
 *
 * @author  joesulewski
 * @version
 */
public class Relationship extends RecordHandlerServlet {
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
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)throws ServletException, IOException {
        RelationshipsRecord relationshipRecord;
        TransformXML transformXML;
        Vector databaseRecords=new Vector();
        DatabaseProperties databaseProperties=null;
        GetRelationshipByType getRelationship;
        PrintWriter out=getPrintWriter(request,response);
        boolean enablePaging=false;
        int pageNumber=0;
        boolean asXML=isXMLRequest(request);
        String templateFile;
        int relativeId=0;
        RelationshipXMLOptions relationshipOptions=new RelationshipXMLOptions();
        RelativeXMLOptions relativeOptions=new RelativeXMLOptions();
        
        Document document=null;
        XMLCache cache=new XMLCache();
        Stack stack=new Stack();
        
        if (isUserLoggedIn(request,response,true)){
            databaseProperties=getDatabaseProperties(request);
            try{
                try{
                    relativeId=Integer.parseInt(request.getParameter("relativeid"));
                }catch(Exception e){}
                int id=Integer.parseInt(request.getParameter("id"));
                databaseRecords=getDatabaseRecords(databaseProperties,DatabaseConstants.RELATIONSHIPS_ID,id);
                if (databaseRecords.size()>0){
                    relationshipRecord=(RelationshipsRecord)databaseRecords.elementAt(0);
                    
                    try{
                        pageNumber=Integer.parseInt(request.getParameter("page"));
                        if (pageNumber>=0){
                            enablePaging=true;
                        }
                    }catch(Exception e){}
                    
                    templateFile=getTemplateFile(request,relationshipRecord);
                    document = buildDocumentRoot(request,databaseProperties,"relationships",templateFile);
                    Node root=document.getFirstChild();
                    
                    relationshipOptions.setIncludeStaticAttributes(false);
                    relationshipOptions.setEnablePaging(enablePaging);
                    relationshipOptions.setPageNumber(pageNumber);
                    
                    Node r=relationshipRecord.getXMLDomNode(document,cache,stack,relationshipOptions);
                    addRelationships(databaseProperties,document,r,relationshipRecord.getRelationshipNameId());
                    root.appendChild(r);
                    
                    if (relativeId>0){
                        try{
                            GetRelative getRelative=new GetRelative(databaseProperties, relativeId,false);
                            RelativesRecordGroup relative=(RelativesRecordGroup)getRelative.executeQuery();
                            root.appendChild(relative.getRelativeRecord().getXMLDomNode(document,cache,stack,relativeOptions));
                        }catch(Exception e){
                        }
                    }
                    
                    out.println(getOutput(request,document,templateFile));
                }else{
                    ErrorXMLHandler error=new ErrorXMLHandler("Relationship Error","Relationship not found","Unable to find the relationship with the id "+id);
                    out.println(error.getErrorHTML(this,asXML));
                }
            }catch(ParserConfigurationException e){
                ErrorXMLHandler error=new ErrorXMLHandler("Parser Configuration Exception","A parser exception was thrown trying to create the html file.",e.getMessage());
                out.println(error.getErrorHTML(this,asXML));
                e.printStackTrace();
            }catch(NumberFormatException e){
                ErrorXMLHandler error=new ErrorXMLHandler("Relationship Record Error","Invalid ID field","Make sure the ID parameter is an integer value");
                out.println(error.getErrorHTML(this,asXML));
                e.printStackTrace();
            }catch(SQLException e){
                ErrorXMLHandler error=new ErrorXMLHandler("SQL Error","An sql error occured",e.getMessage());
                out.println(error.getErrorHTML(this,asXML));
                e.printStackTrace();
            }catch(Exception e){
                ErrorXMLHandler error=new ErrorXMLHandler("Error","A exception occured trying to create the html file.",e.getMessage());
                out.println(error.getErrorHTML(this,asXML));
                e.printStackTrace();
            }
        }
        out.close();
    }
    
    void addRelationships(DatabaseProperties databaseProperties,Document document,Node root,int relationshipNameId)throws SQLException{
        GetRelationshipByType getRelationship=new GetRelationshipByType(databaseProperties,relationshipNameId,false,false);
        Vector relationships=(Vector)getRelationship.executeQuery();
        Element element;
        Element relationshipRoot;
        RelationshipsRecordGroup relationship;
        RelationshipXMLOptions relationshipOptions=new RelationshipXMLOptions();
        
        relationshipOptions.setIncludeRelatives(false);
        relationshipOptions.setIncludeRelationshipAttributes(false);
        relationshipOptions.setIncludeStaticAttributes(false);
        relationshipOptions.setEnablePaging(false);
        
        relationshipRoot=document.createElement("relatees");
        root.appendChild(relationshipRoot);
        
        for (int i=0;i<relationships.size();i++){
            relationship=(RelationshipsRecordGroup)relationships.elementAt(i);
            relationshipRoot.appendChild(relationship.getRelationshipsRecord().getXMLDomNode(document,new XMLCache(),new Stack(),relationshipOptions));
        }
    }
    
    /** Handles the HTTP <code>GET</code> method.
     * @param request servlet request
     * @param response servlet response
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)throws ServletException, IOException {
        processRequest(request, response);
    }
    
    /** Handles the HTTP <code>POST</code> method.
     * @param request servlet request
     * @param response servlet response
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)throws ServletException, IOException {
        processRequest(request, response);
    }
    
    public String getDefaultTemplateName(){
        return "default/relationship.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Retrieves the relationship information";
    }
    
    public String getTemplateAttributeName(HttpServletRequest request) throws SQLException{
        return "s.system.template.relationship.read"+getScenario(request);
    }
    
    String getTemplateFile(HttpServletRequest request,RelationshipsRecord relationship)throws SQLException {
        WorldRecord worldRecord;
        AttributeGroupRecord attribute;
        
        worldRecord=relationship.getRelationshipName();
        attribute=worldRecord.getStaticAttributeValue(getTemplateAttributeName(request),false,false);
        if ((attribute!=null) && (attribute.getValueRecord()!=null) && (attribute.getValueRecord().getValue().trim().length()>0)){
            return getServletContext().getRealPath(getTemplateRoot()+attribute.getValueRecord().getValue());
        }
        return getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName());
    }
}
