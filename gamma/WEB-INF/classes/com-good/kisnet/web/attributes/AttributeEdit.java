/*
 * relationship.java
 *
 * Created on February 24, 2004, 11:28 AM
 */

package com.kisnet.web.attributes;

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
import com.kisnet.database.attributes.ResolveAttributeValue;
import com.kisnet.database.interfaces.*;
import com.kisnet.database.relationship.RelationshipsRecord;
import com.kisnet.database.relationship.RelativesRecord;
import com.kisnet.database.world.WorldRecord;
import com.kisnet.web.util.*;
import com.kisnet.web.RecordHandlerServlet;

import com.kisnet.xml.*;


/**
 *
 * @author  joesulewski
 * @version
 */
public class AttributeEdit extends RecordHandlerServlet {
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
        DatabaseProperties databaseProperties=getDatabaseProperties(request);
        PrintWriter out=getPrintWriter(request,response);
        boolean enablePaging=false;
        int pageNumber=0;
        
        DocumentBuilderFactory factory=DocumentBuilderFactory.newInstance();
        DocumentBuilder builder;
        Document document=null;
        Element element;
        Element properties;
        XMLCache cache=new XMLCache();
        Stack stack=new Stack();
        
        String type=request.getParameter("type");
        int id=0;
        int tableId=0;
        int attributeId=0;
        int attributeRelationshipId=0;
        int index=0;
        int linkid=0;
        ResolveAttributeValue resolveTable;
        boolean doResolve=false;
        WorldRecord worldRecord;
        AttributeGroupRecord attribute=null;
        RelativesRecord relativeRecord;
        boolean asXML=isXMLRequest(request);
        RelativeXMLOptions relativeOptions=new RelativeXMLOptions();
        RelationshipXMLOptions relationshipOptions=new RelationshipXMLOptions();
        
        
        if (isUserLoggedIn(request,response,true)){
            FieldHandler f=new FieldHandler(request,databaseProperties);
            f.handleFields(request.getParameterNames());
            try{
                if (type!=null){
                    type=type.toLowerCase();
                    id=Integer.parseInt(request.getParameter("id"));
                    try{
                        linkid=Integer.parseInt(request.getParameter("linkid"));
                    }catch(Exception e){}
                    attributeId=Integer.parseInt(request.getParameter("attid"));
                    if (type.startsWith("s")){
                        tableId=Integer.parseInt(request.getParameter("tableid"));
                        databaseRecords=getDatabaseRecords(databaseProperties,tableId,id);
                        if (databaseRecords.size()>0){
                            worldRecord=(WorldRecord)databaseRecords.elementAt(0);
                            attribute=worldRecord.getStaticAttributeValue(attributeId,true);
                            attributeRelationshipId=worldRecord.getStaticAttributesRelationshipRecord().getId();
                            doResolve=true;
                        }
                    }
                    if (type.startsWith("r")){
                        try{
                            index=Integer.parseInt(request.getParameter("index"));
                        }catch(Exception e){}
                        databaseRecords=getDatabaseRecords(databaseProperties,DatabaseConstants.RELATIVESDATA_ID,id);
                        if (databaseRecords.size()>0){
                            relativeRecord=(RelativesRecord)databaseRecords.elementAt(0);
                            attributeRelationshipId=relativeRecord.getRelationshipId();
                            attribute=relativeRecord.getRelationshipAttributeValue(attributeId,true);
                            doResolve=true;
                        }
                    }
                    try{
                        pageNumber=Integer.parseInt(request.getParameter("page"));
                        if (pageNumber>=0){
                            enablePaging=true;
                        }
                    }catch(Exception e){}
                    
                    //if (attribute!=null){
                    if  ((doResolve)&&(attribute!=null)){
                        resolveTable=new ResolveAttributeValue(databaseProperties,DatabaseConstants.VALUE_ID);
                        resolveTable.setAttributeRecord(attribute.getAttributeRecord(), attributeRelationshipId);
                        //resolveTable.buildAttributeTable(attributeId,attributeRelationshipId);
                        
                        try{
                            builder =factory.newDocumentBuilder();
                            document = builder.newDocument();
                            
                            Element root = (Element)document.createElement("attribute");
                            root.appendChild(com.kisnet.xml.XMLFunctions.getXMLInformationNode(databaseProperties,document,cache,stack,relativeOptions));
                            document.appendChild(root);
                            
                            properties=document.createElement("properties");
                            root.appendChild(properties);
                            element=document.createElement("type");
                            element.appendChild(document.createTextNode(type));
                            properties.appendChild(element);
                            element=document.createElement("id");
                            element.appendChild(document.createTextNode(""+id));
                            properties.appendChild(element);
                            element=document.createElement("attributeid");
                            element.appendChild(document.createTextNode(""+attributeId));
                            properties.appendChild(element);
                            element=document.createElement("tableid");
                            element.appendChild(document.createTextNode(""+tableId));
                            properties.appendChild(element);
                            element=document.createElement("index");
                            element.appendChild(document.createTextNode(""+index));
                            properties.appendChild(element);
                            element=document.createElement("page");
                            element.appendChild(document.createTextNode(""+pageNumber));
                            properties.appendChild(element);
                            
                            boolean resolveAttribute=((resolveTable.getFieldType()<1)&&(resolveTable.getFieldType()!=resolveTable.RELATIONSHIP_VALUE));
                            
                            relationshipOptions.setIncludeRelationshipAttributes(resolveAttribute);
                            relationshipOptions.setEnablePaging(enablePaging);
                            relationshipOptions.setPageNumber(pageNumber);
                            relationshipOptions.setLinkId(linkid);
                            
                            Node r=resolveTable.getXMLDomNode(document,cache,stack, relationshipOptions,index);
                            root.appendChild(r);
                            
                            String templateFile=getTemplateRoot()+resolveTable.getWebTemplate();
                            addTemplateNameToRootXML(document,root,templateFile);
                            
                            transformXML=new TransformXML();
                            if (asXML){
                                out.println(transformXML.transformXML(document));
                            }else{
                                //System.out.println("Template file is "+getTemplateRoot()+resolveTable.getWebTemplate());
                                out.println(transformXML.transformXML(document,getServletContext().getRealPath(templateFile)));
                            }
                        }catch(ParserConfigurationException e){
                            ErrorXMLHandler errorHandler=new ErrorXMLHandler("Attribute Error","Parser error",e.getMessage());
                            out.println(errorHandler.getErrorHTML(this,asXML));
                        }catch(NumberFormatException e){
                            ErrorXMLHandler errorHandler=new ErrorXMLHandler("Attribute Error","Number format error","Make sure the id and attid fields are integers.");
                            out.println(errorHandler.getErrorHTML(this,asXML));
                        }catch(Exception e){
                            ErrorXMLHandler errorHandler=new ErrorXMLHandler("Attribute Error","An error occured editing the attribute",e.getMessage());
                            out.println(errorHandler.getErrorHTML(this,asXML));
                        }
                    }
                }
            }catch(NumberFormatException e){
                ErrorXMLHandler errorHandler=new ErrorXMLHandler("Attribute Error","Number format error","Make sure the id and attid fields are integers.");
                out.println(errorHandler.getErrorHTML(this,asXML));
            }catch(SQLException e){
                ErrorXMLHandler errorHandler=new ErrorXMLHandler("Attribute Error","SQL Error",e.getMessage());
                out.println(errorHandler.getErrorHTML(this,asXML));
                e.printStackTrace();
            }
        }
        out.close();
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
    
    public String getTemplateAttributeName() throws SQLException{
        return "s.system.template.relationship.read";
    }
    
    String getTemplateFile(RelationshipsRecord relationship)throws SQLException {
        WorldRecord worldRecord;
        AttributeGroupRecord attribute;
        
        worldRecord=relationship.getRelationshipName();
        attribute=worldRecord.getStaticAttributeValue(getTemplateAttributeName(),false,false);
        if ((attribute!=null) && (attribute.getValueRecord()!=null) && (attribute.getValueRecord().getValue().trim().length()>0)){
            return getServletContext().getRealPath(getTemplateRoot()+attribute.getValueRecord().getValue());
        }
        return getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName());
    }
}
