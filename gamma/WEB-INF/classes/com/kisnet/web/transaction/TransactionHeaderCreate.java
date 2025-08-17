/*
 * relative.java
 *
 * Created on February 24, 2004, 9:04 AM
 */

package com.kisnet.web.transaction;

import java.io.*;
import java.net.*;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.xml.parsers.*;
import java.util.*;
import java.sql.SQLException;
import org.w3c.dom.*;

import com.kisnet.database.*;
import com.kisnet.database.relationship.RelativesRecordGroup;
import com.kisnet.database.relationship.RelationshipsRecordGroup;
import com.kisnet.database.relationship.queries.GetRelative;
import com.kisnet.database.transaction.*;
import com.kisnet.database.transaction.queries.GetTransactionHeader;
import com.kisnet.xml.TransformXML;
import com.kisnet.web.*;
import com.kisnet.web.util.ErrorXMLHandler;
import com.kisnet.web.exceptions.PasskeyException;
import com.kisnet.xml.*;

/**
 *
 * @author  joesulewski
 * @version
 */
public class TransactionHeaderCreate extends RecordHandlerServlet {
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        DatabaseProperties databaseProperties=getDatabaseProperties(request);
        Document document=null;
        TransformXML transformXML;
        boolean asXML=isXMLRequest(request);
        int typeId;
        int sourceId=0;
        int destinationId=0;
        int index=0;
        int page=0;
        String description="";
        GetRelative getRelative;
        RelativesRecordGroup transactionDefinitionRecord;
        RelativesRecordGroup sourceRecord;
        RelativesRecordGroup destinationRecord;
        TransactionHeaderRecord header;
        TransactionInformationRecord transactionInfoRecord;
        XMLCache cache=new XMLCache();
        RelativeXMLOptions relativeOptions=new RelativeXMLOptions();
        TransactionHeaderXMLOptions headerOptions=new TransactionHeaderXMLOptions();
        boolean getRootTemplate=false;
        String templateFile=null;
        String responseType;
        
        relativeOptions.setIncludeAllAttributes(false);
        
        PrintWriter out = getPrintWriter(request,response);
        
        if (isUserLoggedIn(request,response,true)){
            try{
                typeId=Integer.parseInt(request.getParameter("typeid"));
                try{
                    sourceId=com.kisnet.database.util.GlobalFunctions.stringToArray(request.getParameter("sourceid"))[0];
                }catch(Exception e){
                    //getRootTemplate=true;
                }
                try{
                    index=Integer.parseInt(request.getParameter("index"));
                }catch(Exception e){
                }
                try{
                    page=Integer.parseInt(request.getParameter("page"));
                }catch(Exception e){
                }
                try{
                    destinationId= com.kisnet.database.util.GlobalFunctions.stringToArray(request.getParameter("destinationid"))[0];
                }catch(Exception e){
                    //getRootTemplate=true;
                }
                try{
                    description=request.getParameter("description");
                }catch(Exception e){}
                try{
                    getRootTemplate=com.kisnet.database.util.GlobalFunctions.getBooleanValue(request.getParameter("showtemplate"));
                }catch(Exception e){
                }
                if (typeId>0){
                    getRelative=new GetRelative(databaseProperties,typeId,false);
                    transactionDefinitionRecord=(RelativesRecordGroup)getRelative.executeQuery();
                    transactionInfoRecord=new TransactionInformationRecord(databaseProperties, transactionDefinitionRecord);
                    
                    sourceRecord=getSourceRecord(databaseProperties, transactionInfoRecord.getFromSetup(), sourceId);
                    destinationRecord=getSourceRecord(databaseProperties, transactionInfoRecord.getToSetup(), destinationId);
                    if ((sourceRecord!=null) && (destinationRecord!=null)){
                        templateFile=getResponseTemplateFile(request,transactionInfoRecord);
                        document=buildDocumentRoot(request,databaseProperties,"response",templateFile);
                        header=transactionInfoRecord.createStartTransactionHeader(java.util.Calendar.getInstance(), description, sourceRecord, destinationRecord);
                        if (header!=null){
                            responseType="success";
                        }else{
                            responseType="failure";
                        }
                        Node root=document.getFirstChild();
                        Element branch=document.createElement("success");
                        branch.appendChild(document.createTextNode(responseType));
                        root.appendChild(branch);
                        
                        branch=document.createElement("reason");
                        //branch.appendChild(document.createTextNode(responseReason));
                        root.appendChild(branch);
                        
                        TransactionHeaderXMLOptions options=new TransactionHeaderXMLOptions();
                        options.setIncludeDetails(false);
                        options.setIncludeAllAttributes(false);
                        root.appendChild(header.getXMLDomNode(transactionInfoRecord,document,new XMLCache(),new Stack(),options));
                        
                    }else{
                        if (getRootTemplate){
                            templateFile=getBaseTemplateFile(request,transactionInfoRecord);
                            document=buildDocumentRoot(request,databaseProperties,"transactioncreate",templateFile);
                        }
                        if ((getRootTemplate==false) && (sourceRecord==null)){
                            templateFile=getSourceTemplateFile(request,transactionInfoRecord);
                            document=buildDocumentRoot(request,databaseProperties,"transactioncreate",templateFile);
                            addSourceXML(document,transactionInfoRecord.getFromSetup(),index,page);
                        }
                        if ((getRootTemplate==false) && (sourceRecord!=null)&&(destinationRecord==null)){
                            templateFile=getDestinationTemplateFile(request,transactionInfoRecord);
                            document=buildDocumentRoot(request,databaseProperties,"transactioncreate",templateFile);
                            addSourceXML(document,transactionInfoRecord.getToSetup(),index,page);
                        }
                    }
                    
                    if ((document!=null)&&(templateFile!=null)){
                        Node root=document.getFirstChild();
                        Node r=root.appendChild(transactionInfoRecord.getXMLDomNode(document, cache, new Stack(),relativeOptions));
                        
                        out.println(getOutput(request,document,templateFile));
                    }
                }else{
                    ErrorXMLHandler error=new ErrorXMLHandler("Transaction Definition Error","Transaction type not found","Unable to find the transaction type with the id "+typeId);
                    out.println(error.getErrorHTML(this,asXML));
                }
            }catch(NumberFormatException e){
            }catch(java.sql.SQLException e){
            }catch(ParserConfigurationException e){
                ErrorXMLHandler error=new ErrorXMLHandler("Parser Configuration Exception","A parser exception was thrown trying to create the html file.",e.getMessage());
                out.println(error.getErrorHTML(this,asXML));
                e.printStackTrace();
            }catch(javax.xml.transform.TransformerConfigurationException e){
                ErrorXMLHandler error=new ErrorXMLHandler("Transformer Configuration Exception","A transformer exception was thrown trying to create the html file.",e.getMessage());
                out.println(error.getErrorHTML(this,asXML));
                e.printStackTrace();
            }catch(javax.xml.transform.TransformerException e){
                ErrorXMLHandler error=new ErrorXMLHandler("Transformer Configuration Exception","A transformer exception was thrown trying to create the html file.",e.getMessage());
                out.println(error.getErrorHTML(this,asXML));
                e.printStackTrace();
            }catch(PasskeyException e){
                out.println(getKeyErrorMessage(e));
            }catch (com.kisnet.database.exception.RecordDuplicationException e){
                ErrorXMLHandler error=new ErrorXMLHandler("Record Duplication Exception","A transaction header with the same date, description and status already exists.",e.getMessage());
                out.println(error.getErrorHTML(this,asXML));
                e.printStackTrace();
            }
        }
        out.close();
    }
    
    public String getDefaultTemplateName(){
        return "default/transactionheadercreate.xsl";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Creates a new transaction header.";
    }
    
    void addSourceXML(Document document,SourceSetupFields source, int index,int page)throws SQLException{
        RelationshipsRecordGroup relationships[]=source.getRelationship(true);
        RelationshipsRecordGroup relationship=null;
        XMLCache cache=new XMLCache();
        Stack stack=new Stack();
        RelationshipXMLOptions options=new RelationshipXMLOptions();
        Element relationshipRoot=document.createElement("relatees");
        Node root=document.getFirstChild();
        
        options.setIncludeAllAttributes(false);
        options.setIncludeRelatives(false);
        
        for (int i=0;i<relationships.length;i++){
            if (i==index){
                relationship=relationships[i];
            }else{
                relationshipRoot.appendChild(relationships[i].getRelationshipsRecord().getXMLDomNode(document,cache,stack,options));
            }
        }
        root.appendChild(relationshipRoot);
        if (relationship!=null){
            options.setIncludeRelatives(true);
            options.setEnablePaging(true);
            options.setPageNumber(page);
            root.appendChild(relationship.getRelationshipsRecord().getXMLDomNode(document,cache,stack,options));
        }
    }
    
    RelativesRecordGroup getSourceRecord(DatabaseProperties databaseProperties,SourceSetupFields source, int sourceId)throws SQLException{
        RelativesRecordGroup record=null;
        GetRelative getRelative;
        
        if (source.isFixed()){
            record=source.getDefaultSource(true);
        }else{
            if (sourceId>0){
                getRelative=new GetRelative(databaseProperties,sourceId,true);
                record=(RelativesRecordGroup)getRelative.executeQuery();
            }
        }
        return record;
    }
    
    String getResponseTemplateFile(HttpServletRequest request,TransactionInformationRecord infoRecord)throws SQLException {
        if (infoRecord!=null){
            String template=infoRecord.getTemplateTransactionCreateResponse(getScenario(request));
            
            if  ( (template!=null) && (template.length()>0) ){
                return getServletContext().getRealPath(getTemplateRoot()+template);
            }
        }
        return getServletContext().getRealPath(getTemplateRoot()+"default/transactionheadercreateresponse.xsl");
    }
    
    String getSourceTemplateFile(HttpServletRequest request,TransactionInformationRecord infoRecord)throws SQLException {
        if (infoRecord!=null){
            String template=infoRecord.getTemplateTransactionCreateSource(getScenario(request));
            
            if  ( (template!=null) && (template.length()>0) ){
                return getServletContext().getRealPath(getTemplateRoot()+template);
            }
        }
        return getServletContext().getRealPath(getTemplateRoot()+"default/transactionheadercreatesource.xsl");
    }
    
    String getDestinationTemplateFile(HttpServletRequest request,TransactionInformationRecord infoRecord)throws SQLException {
        if (infoRecord!=null){
            String template=infoRecord.getTemplateTransactionCreateDestination(getScenario(request));
            
            if  ( (template!=null) && (template.length()>0) ){
                return getServletContext().getRealPath(getTemplateRoot()+template);
            }
        }
        return getServletContext().getRealPath(getTemplateRoot()+"default/transactionheadercreatedestination.xsl");
    }
    
    String getBaseTemplateFile(HttpServletRequest request,TransactionInformationRecord infoRecord)throws SQLException {
        if (infoRecord!=null){
            String template=infoRecord.getTemplateTransactionCreate(getScenario(request));
            
            if  ( (template!=null) && (template.length()>0) ){
                return getServletContext().getRealPath(getTemplateRoot()+template);
            }
        }
        return getServletContext().getRealPath(getTemplateRoot()+getDefaultTemplateName());
    }
}