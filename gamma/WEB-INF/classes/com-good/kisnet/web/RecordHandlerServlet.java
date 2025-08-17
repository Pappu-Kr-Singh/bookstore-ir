/*
 * relative.java
 *
 * Created on February 24, 2004, 9:04 AM
 */

package com.kisnet.web;

import java.io.*;
import java.net.*;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.xml.parsers.*;
import org.w3c.dom.*;
import java.util.Vector;
import java.util.Stack;
import java.sql.SQLException;

import com.kisnet.database.*;
import com.kisnet.database.queries.GetRecordById;
import com.kisnet.database.interfaces.*;
import com.kisnet.database.relationship.RelativesRecord;
import com.kisnet.database.relationship.RelationshipsRecordGroup;
import com.kisnet.database.attributes.AttributeGroupRecord;
import com.kisnet.database.world.WorldRecord;
import com.kisnet.web.exceptions.*;

import com.kisnet.xml.TransformXML;
import com.kisnet.xml.XMLGenerator;
import com.kisnet.xml.XMLCache;
import com.kisnet.xml.RelativeXMLOptions;

/**
 *
 * @author  joesulewski
 * @version
 */
public class RecordHandlerServlet extends Login {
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
    
    public Vector getDatabaseRecords(DatabaseProperties databaseProperties,int tableId,long id) throws SQLException{
        long ids[]=new long[1];
        ids[0]=id;
        return getDatabaseRecords(databaseProperties,tableId,ids);
    }
    
    public Vector getDatabaseRecords(DatabaseProperties databaseProperties,int tableId,long id[]) throws SQLException{
        GetRecordById getRecord;
        DatabaseRecord databaseRecord;
        Vector databaseRecords=new Vector();
        DatabaseFactory factory=new DatabaseFactory(databaseProperties);
        
        for (int i=0;i<id.length;i++){
            getRecord=new GetRecordById(factory.openDatabase(tableId),(int)id[i]);
            databaseRecord=(DatabaseRecord)getRecord.executeQuery();
            if (databaseRecord!=null){
                databaseRecords.addElement(databaseRecord);
            }
        }
        return databaseRecords;
    }
    
    
    public Document buildDocumentRoot(HttpServletRequest request,DatabaseProperties databaseProperties,String rootName,String templateFile)throws ParserConfigurationException,KeyExpiredException,KeyInvalidException{
        DocumentBuilderFactory factory=DocumentBuilderFactory.newInstance();
        DocumentBuilder builder;
        Document document;
        RelativeXMLOptions options=new RelativeXMLOptions();
        Node userProperties;
        
        validateKey();
        builder =factory.newDocumentBuilder();
        document = builder.newDocument();
        
        Element root = (Element)document.createElement(rootName);
        HttpSession session=request.getSession(true);
        userProperties= (Node)session.getAttribute("userproperties");
        if (userProperties==null){
            System.out.println("Creating user properties");
            userProperties=com.kisnet.xml.XMLFunctions.getXMLInformationNode(databaseProperties,document,new XMLCache(),new Stack(), options);
            session.setAttribute("userproperties",userProperties);
        }
        root.appendChild(document.importNode(userProperties,true));
        document.appendChild(root);
        
        Node infoRoot=createTemplateInfoRootNode(document,root);
        addTemplateNameToRootXML(document,infoRoot,templateFile);
        addScenarioToRootXML(request,document,infoRoot);
        addParametersToRootXML(request,document,root);
        
        return document;
    }
        
    public String getScenario(HttpServletRequest request){
        String scenario=request.getParameter("scenario");
        if ( (scenario!=null) && (scenario.length()>0) && (scenario.startsWith(".")==false)){
            scenario="."+scenario;
        }
        if (scenario==null){
            scenario="";
        }
        return scenario.toLowerCase();
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Short description";
    }
}
