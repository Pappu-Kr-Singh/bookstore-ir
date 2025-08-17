/*
 * login.java
 *
 * Created on February 24, 2004, 11:28 AM
 */

package com.kisnet.web;

import com.kisnet.database.*;
import com.kisnet.database.interfaces.UserAuthorizationInterface;
import com.kisnet.database.relationship.RelativesRecordGroup;
import com.kisnet.database.attributes.AttributeGroupRecord;
import com.kisnet.database.message.JabberHandler;

import com.kisnet.jabber.smack.JabberProperties;
import com.kisnet.jabber.smack.JabberInitiationListener;
import com.kisnet.web.exceptions.*;
import com.kisnet.xml.TransformXML;
import com.kisnet.util.KeyHandler;

import java.util.Enumeration;
import java.io.*;
import java.net.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.xml.transform.*;
import org.w3c.dom.*;

/**
 *
 * @author  joesulewski
 * @version
 */
public class GenericServlet extends HttpServlet {
    public static KeyHandler keyHandler=null;
    public static long lastKeyTime;
    /** Initializes the servlet.
     */
    public static JabberHandler jabberHandler=null;
    
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        boolean enableJabber=true;
        
        if ((enableJabber)&&(jabberHandler==null)){
            try{
                JabberProperties jabberProperties=new JabberProperties(config.getServletContext().getRealPath("WEB-INF/jabber.properties"));
                jabberHandler=new JabberHandler(jabberProperties.getUserName(),jabberProperties.getPassword(),jabberProperties.getServer(),jabberProperties.getBrokerUserName());
                /*jabberHandler.addJabberInitiationListener(new JabberInitiationListener(){
                    public void connectionFailed() {
                    }
                 
                    public void connectionSuccess() {
                        startJabberMonitor();
                    }
                });*/
                jabberHandler.start();
            }catch(java.io.IOException e){
                e.printStackTrace();
            }
        }
    }
    
    /** Destroys the servlet.
     */
    public void destroy() {
    }
    
    /** Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
     * @param request servlet request
     * @param response servlet response
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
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
    
    public PrintWriter getPrintWriter(HttpServletRequest request,HttpServletResponse response)throws IOException  {
        PrintWriter out;
        
        if ((request.getParameter("xml")!=null)&&(request.getParameter("xml").equalsIgnoreCase("true"))){
            response.setContentType("text/xml");
            out = response.getWriter();
        }else{
            response.setContentType("text/html");
            out = response.getWriter();
        }
        return out;
    }
    
    public void validateKey() throws KeyExpiredException,KeyInvalidException{
        try{
            long currentTime=java.util.Calendar.getInstance().getTimeInMillis();
            
            if  ((currentTime-lastKeyTime)>=1000*60*60){
                keyHandler=null;
            }
            if (keyHandler==null){
                System.out.println("Validating Key");
                keyHandler=new KeyHandler(getServletContext().getRealPath("/WEB-INF"));
                lastKeyTime=java.util.Calendar.getInstance().getTimeInMillis();
            }
            if (keyHandler.isKeyValid()==false){
                if (keyHandler.getPasskey().isExpired()){
                    throw new KeyExpiredException();
                }
                throw new KeyInvalidException();
            }
        }catch(java.io.IOException e){
            throw new KeyInvalidException();
        }
    }
    
    public String getKeyErrorMessage(PasskeyException e){
        if (e instanceof KeyExpiredException){
            return getKeyExpiredMessage();
        }
        if (e instanceof KeyInvalidException){
            return getKeyInvalidMessage();
        }
        return e.getMessage();
    }
    
    public String getKeyInvalidMessage(){
        return getTemplateFile("keyinvalid.html");
    }
    
    public String getKeyExpiredMessage(){
        return getTemplateFile("keyexpired.html");
    }
    
    public String getOutput(HttpServletRequest request,Document document,String templateFile)throws TransformerConfigurationException,TransformerException{
        TransformXML transformXML=new TransformXML();
        if (isXMLRequest(request)){
            return transformXML.transformXML(document);
        }else{
            return transformXML.transformXML(document,templateFile);
        }
    }
    
    public String getTemplateFile(String fileName){
        StringBuffer buffer=new StringBuffer();
        BufferedReader input;
        
        if (fileName.startsWith("/")==false){
            fileName="/"+fileName;
        }
        try{
            input=new BufferedReader(new FileReader(getServletContext().getRealPath(getTemplateRoot()+fileName)));
            while (input.ready()){
                buffer.append(input.readLine()+"\n");
            }
            input.close();
        }catch(Exception e){
            buffer.append("Template could not be found. "+e.getMessage());
        }
        return buffer.toString();
    }
    
    public String getTemplateRoot(){
        return "WEB-INF/lib/templates/";
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Short description";
    }
    
    public boolean isXMLRequest(HttpServletRequest request){
        return ((request.getParameter("xml")!=null)&&(request.getParameter("xml").equalsIgnoreCase("true")));
    }
    
    public Node createTemplateInfoRootNode(Document document,Node root) {
        Element templateInfo=document.createElement("templateinfo");
        root.appendChild(templateInfo);
        return templateInfo;
    }
    
    public Node addTemplateNameToRootXML(Document document,Node root,String name) {
        Element templateName=document.createElement("template");
        root.appendChild(templateName);
        templateName.appendChild(document.createTextNode(name));
        return templateName;
    }
    
    public Node addScenarioToRootXML(HttpServletRequest request,Document document,Node root){
        Element templateName=document.createElement("scenario");
        root.appendChild(templateName);
        if (request.getParameter("scenario")!=null){
            templateName.appendChild(document.createTextNode(request.getParameter("scenario").toString()));
        }else{
            templateName.appendChild(document.createTextNode(""));
        }
        return templateName;
    }
    
    public Node addParametersToRootXML(HttpServletRequest request,Document document,Node root){
        Enumeration e=request.getParameterNames();
        String key;
        Element parameters=document.createElement("lastparameters");
        Element item;
        root.appendChild(parameters);
        
        while(e.hasMoreElements()){
            key=e.nextElement().toString().toLowerCase();
            item=document.createElement(key);
            parameters.appendChild(item);
            item.appendChild(document.createTextNode(request.getParameter(key)));
        }
        return parameters;
    }
    
    void startJabberMonitor(){
        /*System.out.println("Monitoring connection status");
        jabberHandler.getConnection().addConnectionListener(new ConnectionListener(){
            public void connectionClosed(){
                JOptionPane.showMessageDialog(JOptionPane.getRootFrame(),"The connection to the xmpp server has been lost. Please restart the application.");
                System.exit(1);
            }
            public void connectionClosedOnError(java.lang.Exception e){
                JOptionPane.showMessageDialog(JOptionPane.getRootFrame(),"The connection to the xmpp server has been lost. Please restart the application.");
                System.exit(1);
            }
        });*/
    }
}
