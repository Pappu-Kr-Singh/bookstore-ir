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
import com.kisnet.database.exception.RecordDuplicationException;
import com.kisnet.database.relationship.queries.GetRelationship;
import com.kisnet.database.relationship.RelativesRecord;
import com.kisnet.database.relationship.RelationshipsRecordGroup;
import com.kisnet.xml.XMLCache;
import com.kisnet.web.exceptions.PasskeyException;
import com.kisnet.web.util.*;
import com.kisnet.xml.*;

/**
 *
 * @author  joesulewski
 * @version
 */
public class RelationshipAction extends Relationship {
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
        DatabaseProperties databaseProperties=getDatabaseProperties(request);
        int relationshipId=0;
        TransformXML transformXML;
        int worldRecordIds[]=new int[0];
        GetRelationship getRelationship;
        RelationshipsRecordGroup relationship;
        DatabaseRecord record;
        Document document=null;
        Element element;
        Element handled;
        Element notHandled;
        Element relationshipElement;
        RelationshipXMLOptions options=new RelationshipXMLOptions();
        
        options.setIncludeAllAttributes(false);
        options.setIncludeRelatives(false);
        
        PrintWriter out=getPrintWriter(request,response);
        try{
            relationshipId=Integer.parseInt(request.getParameter("relationshipid"));
            worldRecordIds=com.kisnet.database.util.GlobalFunctions.stringToArray(request.getParameter("ids"));
            
            if  ((worldRecordIds!=null)&&(worldRecordIds.length>0)){
                getRelationship=new GetRelationship(databaseProperties,relationshipId,true,true);
                relationship=(RelationshipsRecordGroup)getRelationship.executeQuery();
                
                String templateFile=getTemplateFile(request,relationship.getRelationshipsRecord());
                document = buildDocumentRoot(request,databaseProperties,"response",templateFile);
                Node root=document.getFirstChild();
                handled=document.createElement("success");
                root.appendChild(handled);
                notHandled=document.createElement("failed");
                root.appendChild(notHandled);
                
                relationshipElement=document.createElement("relationship");
                root.appendChild(relationshipElement);
                element=document.createElement("relator");
                relationshipElement.appendChild(element);
                element.appendChild(relationship.getRelationshipNameRecord().getXMLDomNode(document,new XMLCache(),new Stack(),options));
                element=document.createElement("relatee");
                relationshipElement.appendChild(element);
                element.appendChild(relationship.getRelateeRecord().getXMLDomNode(document,new XMLCache(),new Stack(),options));
                
                if (relationship!=null){
                    for (int i=0;i<worldRecordIds.length;i++){
                        element=document.createElement("description");
                        try{
                            record=doRelationshipAction(request,relationship,worldRecordIds[i]);
                            if (record!=null){
                                element.appendChild(document.createTextNode(record.toString()));
                                handled.appendChild(element);
                            }else{
                                element.appendChild(document.createTextNode("No info given"));
                                notHandled.appendChild(element);
                            }
                        }catch(RecordDuplicationException e){
                            if (e.getDatabaseRecord() instanceof RelativesRecord){
                                element.appendChild(document.createTextNode(((RelativesRecord)e.getDatabaseRecord()).getWorldRecord().toString()));
                            }else{
                                element.appendChild(document.createTextNode(e.getDatabaseRecord().toString()));
                            }
                            notHandled.appendChild(element);
                        }
                    }

                    out.println(getOutput(request,document,templateFile));
                }else{
                    ErrorXMLHandler error=new ErrorXMLHandler("Relationship Error","Relationship not found","Unable to find the relationship with the id "+relationshipId);
                    out.println(error.getErrorHTML(this,isXMLRequest(request)));
                }
            }else{
                ErrorXMLHandler error=new ErrorXMLHandler("Relationship Error","No records specified","No records have been specified to be handled by the relationship");
                out.println(error.getErrorHTML(this,isXMLRequest(request)));
            }
        }catch(NumberFormatException e){
            ErrorXMLHandler error=new ErrorXMLHandler("Parameter Error","Invalid Id","Make sure the relationship id field is an integer");
            out.println(error.getErrorHTML(this,isXMLRequest(request)));
        }catch(SQLException e){
            ErrorXMLHandler error=new ErrorXMLHandler("SQL Exception ","SQL Exception",e.getMessage());
            out.println(error.getErrorHTML(this,isXMLRequest(request)));
        }catch(ParserConfigurationException e){
            ErrorXMLHandler error=new ErrorXMLHandler("XML Error ","XML Parser Error",e.getMessage());
            out.println(error.getErrorHTML(this,isXMLRequest(request)));
        }catch(TransformerException e){
            ErrorXMLHandler error=new ErrorXMLHandler("Transform Exception","XSL Parser Error",e.getMessage());
            out.println(error.getErrorHTML(this,isXMLRequest(request)));
        }catch(PasskeyException e){
                out.println(getKeyErrorMessage(e));
            }
        out.close();
    }
    
    public String getRootName(){
        return "newrelative";
    }
    
    public String getFolderName(){
        return "relative";
    }
    
    public DatabaseRecord doRelationshipAction(HttpServletRequest request,RelationshipsRecordGroup relationship,int worldRecordId)throws RecordDuplicationException,SQLException{
        return relationship.getRelationshipsRecord().createRelativesRecord(worldRecordId, true);
    }
    
    public String getDefaultTemplateName(){
        return "default/newrelative.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Adds a new relative to a relationship";
    }
    
    public String getTemplateAttributeName(HttpServletRequest request) throws SQLException{
        return "s.system.template.relationship.newrelative"+getScenario(request);
    }
}
