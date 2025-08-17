/*
 * ErrorXMLHandler.java
 *
 * Created on January 17, 2005, 11:43 AM
 */

package com.kisnet.web.util;

import java.util.Vector;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import com.kisnet.xml.TransformXML;
import com.kisnet.web.GenericServlet;

/**
 *
 * @author  joesulewski
 */
public class ErrorXMLHandler {
    String title;
    String message;
    String errorMessages[];
    
    /** Creates a new instance of ErrorXMLHandler */
    public ErrorXMLHandler(String title,String message,Vector errorMessageList) {
        errorMessages=new String[errorMessageList.size()];
        
        this.title=title;
        this.message=message;
        for (int i=0;i<errorMessageList.size();i++){
            errorMessages[i]=errorMessageList.elementAt(i).toString();
        }
    }
    
    public ErrorXMLHandler(String title,String message,String errorMessageList[]) {
        this.title=title;
        this.message=message;
        this.errorMessages=errorMessageList;
    }
    
    public ErrorXMLHandler(String title,String message,String singleErrorMessage) {
        this.title=title;
        this.message=message;
        
        errorMessages=new String[1];
        errorMessages[0]=singleErrorMessage;
    }
    
    public Document getXML(){
        DocumentBuilderFactory factory=DocumentBuilderFactory.newInstance();
        DocumentBuilder builder;
        Document document=null;
        Element root;
        Element element;
        Element messageList;
        
        try{
            builder =factory.newDocumentBuilder();
            document = builder.newDocument();
            
            root=document.createElement("error");
            document.appendChild(root);
            
            element=document.createElement("title");
            element.appendChild(document.createTextNode(title));
            root.appendChild(element);
            
            element=document.createElement("message");
            element.appendChild(document.createTextNode(message));
            root.appendChild(element);
            
            for (int i=0;i<errorMessages.length;i++){
                element=document.createElement("errormessage");
                element.appendChild(document.createTextNode(errorMessages[i]));
                root.appendChild(element);
            }
        }catch(ParserConfigurationException e){}
        return document;
    }
    
    public String getErrorHTML(GenericServlet genericServlet,boolean asXML){
        return getErrorHTML(genericServlet.getServletContext().getRealPath(genericServlet.getTemplateRoot()+"/"+getTemplateFileName()),asXML);
    }
    
    public String getErrorHTML(String templateFile,boolean asXML){
        TransformXML transformXML=new TransformXML();
        String html="";
        
        try{
            if (asXML){
                html=transformXML.transformXML(getXML());
            }else{
                html=transformXML.transformXML(getXML(),templateFile);
            }
        }catch(Exception ex){
            html=ex.getMessage();
        }
        return html;
    }
    
    public String getTemplateFileName(){
        return "errormessage.xsl";
    }
}
