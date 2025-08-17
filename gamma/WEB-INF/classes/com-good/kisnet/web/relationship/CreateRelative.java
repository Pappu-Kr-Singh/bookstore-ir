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
import com.kisnet.database.attributes.AttributeGroupRecord;
import com.kisnet.database.exception.RecordDuplicationException;
import com.kisnet.database.relationship.RelativesRecord;
import com.kisnet.database.relationship.RelationshipsRecordGroup;
import com.kisnet.database.relationship.RelationshipsRecord;
import com.kisnet.database.relationship.queries.GetRelationship;
import com.kisnet.database.world.WorldRecord;

import com.kisnet.web.*;
import com.kisnet.web.util.*;
import com.kisnet.xml.*;

/**
 *
 * @author  joesulewski
 * @version
 */
public class CreateRelative extends RecordHandlerServlet {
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
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        TransformXML transformXML;
        Vector databaseRecords=new Vector();
        DatabaseProperties databaseProperties=getDatabaseProperties(request);
        RelationshipsRecord relationshipRecord;
        PrintWriter out=getPrintWriter(request,response);
        int relationshipIds[]=new int[0];
        int tableId=0;
        RelationshipsRecordGroup relationshipsRecordGroup;
        RelationshipsRecordGroup relationships[];
        RelativesRecord relativesRecord=null;
        FieldHandler f;
        String showTemplate;
        DocumentBuilderFactory factory=DocumentBuilderFactory.newInstance();
        DocumentBuilder builder;
        Document document;
        boolean asXML=isXMLRequest(request);
        Vector addedRelationships=new Vector();
        RelationshipXMLOptions relationshipOptions=new RelationshipXMLOptions();
        RelativeXMLOptions relativeOptions=new RelativeXMLOptions();
        
        relativeOptions.setIncludeAllAttributes(false);
        
        relationshipOptions.setIncludeRelatives(false);
        relationshipOptions.setIncludeAllAttributes(false);
        
        if (isUserLoggedIn(request,response,true)){
            showTemplate=request.getParameter("showtemplate");
            
            try{
                builder=factory.newDocumentBuilder();
                document= builder.newDocument();
                
                //Show template form or process new?
                if (com.kisnet.database.util.GlobalFunctions.getBooleanValue(showTemplate)==false){
                    //process new
                    if (request.getParameter("relationshipids")!=null){
                        relationshipIds=com.kisnet.database.util.GlobalFunctions.stringToArray(request.getParameter("relationshipids"));
                    }
                    if (request.getParameter("tableid")!=null){
                        tableId=Integer.parseInt(request.getParameter("tableid"));
                        
                        NewRecordFieldHandler fieldHandler=new NewRecordFieldHandler(request,databaseProperties,tableId);
                        fieldHandler.handleFields(request.getParameterNames());
                        if (fieldHandler.getWorldRecord()!=null){
                            //Add record to the relationships
                            if  ((relationshipIds!=null)&&(relationshipIds.length>0)){
                                relationships=getRelationships(databaseProperties,relationshipIds);
                                for (int i=0;i<relationships.length;i++){
                                    if (relationships[i]!=null){
                                        try{
                                            relativesRecord =relationships[i].getRelationshipsRecord().createRelativesRecord(fieldHandler.getWorldRecord().getId(),true);
                                        }catch(RecordDuplicationException e){
                                            relativesRecord=(RelativesRecord)e.getDatabaseRecord();
                                        }
                                        f=new FieldHandler(request,databaseProperties,relativesRecord.getRecordGroup(true));
                                        f.handleFields(request.getParameterNames());
                                        if (f.isErrorsExist()){
                                            ErrorXMLHandler errorHandler=new ErrorXMLHandler("Attribute Error","An error occured editing the attribute",f.getErrors());
                                            out.println(errorHandler.getErrorHTML(this,isXMLRequest(request)));
                                            out.close();
                                        }else{
                                            addedRelationships.addElement(relationships[i]);
                                        }
                                    }
                                }
                                
                                //Generates the response.  The response contains success, the relative and the list of relationships that the record was added to
                                if (relativesRecord!=null){
                                    Element root = (Element)document.createElement("response");
                                    document.appendChild(root);
                                    Element branch=document.createElement("success");
                                    branch.appendChild(document.createTextNode("true"));
                                    root.appendChild(branch);
                                    root.appendChild(relativesRecord.getXMLDomNode(document, new XMLCache(),new Stack(), relativeOptions));
                                    branch=document.createElement("relationships");
                                    root.appendChild(branch);
                                    for (int i=0;i<addedRelationships.size();i++){
                                        relationshipsRecordGroup=(RelationshipsRecordGroup)addedRelationships.elementAt(i);
                                        branch.appendChild(relationshipsRecordGroup.getRelationshipsRecord().getXMLDomNode(document,new XMLCache(),new Stack(),relationshipOptions));
                                    }
                                    addTemplateNameToRootXML(document,root,getTemplateRoot()+"default/relativecreatesuccess.xsl");
                                    out.println(getOutput(request,document,getServletContext().getRealPath(getTemplateRoot()+"default/relativecreatesuccess.xsl")));
                                }
                            }else{
                                ErrorXMLHandler error=new ErrorXMLHandler("Relationship not specified","Relationship not specified","The record was created but not added to the relationship. Make sure you specify the relationship with the relationshipids attribute.");
                                out.println(error.getErrorHTML(this,asXML));
                            }
                        }
                    }else{
                        ErrorXMLHandler error=new ErrorXMLHandler("Table ID not specified","Table ID not specified","The table id must be specified with the table id attribute.");
                        out.println(error.getErrorHTML(this,asXML));
                    }
                }else{
                    //Get the input form.
                    if (request.getParameter("relationshipid")!=null){
                        int relationshipId=Integer.parseInt(request.getParameter("relationshipid"));
                        databaseRecords=getDatabaseRecords(databaseProperties,DatabaseConstants.RELATIONSHIPS_ID,relationshipId);
                        if (databaseRecords.size()>0){
                            relationshipRecord=(RelationshipsRecord)databaseRecords.elementAt(0);
                            transformXML=new TransformXML();
                            if (asXML){
                                out.println(transformXML.transformXML(document));
                            }else{
                                out.println(transformXML.transformXML(document,getTemplateFile(request,relationshipRecord)));
                            }
                        }else{
                            ErrorXMLHandler error=new ErrorXMLHandler("Relationship Record Error","Relationship record not found","Unable to find the relationship record with the id "+relationshipId);
                            out.println(error.getErrorHTML(this,asXML));
                        }
                    }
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
    
    RelationshipsRecordGroup[] getRelationships(DatabaseProperties databaseProperties,int ids[]){
        GetRelationship getRelationship;
        RelationshipsRecordGroup relationships[]=new RelationshipsRecordGroup[0];
        
        if (ids!=null){
            relationships=new RelationshipsRecordGroup[ids.length];
            for (int i=0;i<ids.length;i++){
                try{
                    getRelationship=new GetRelationship(databaseProperties,ids[i],false,false);
                    relationships[i]=(RelationshipsRecordGroup)getRelationship.executeQuery();
                }catch(SQLException e){}
            }
        }
        return relationships;
    }
    
    public String getDefaultTemplateName(){
        return "default/createrelative.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Creates a new record and adds it to a relationship";
    }
    
    public String getTemplateAttributeName(HttpServletRequest request) throws SQLException{
        return "s.system.template.relationship.createrelative"+getScenario(request);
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
