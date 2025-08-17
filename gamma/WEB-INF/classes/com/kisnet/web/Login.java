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
import com.kisnet.web.exceptions.*;

import java.io.*;
import java.net.*;

import javax.servlet.*;
import javax.servlet.http.*;

/**
 *
 * @author  joesulewski
 * @version
 */
public class Login extends GenericServlet {
    /** Initializes the servlet.
     */
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        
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
        DatabaseProperties databaseProperties=null;
        RelativesRecordGroup user;
        AttributeGroupRecord attribute;
        
        try{
            validateKey();
            
            if ( (request.getParameter("username")==null) || (request.getParameter("password")==null)){
                out.println(getLoginTemplate());
                out.close();
            }else{
                if(logUserIn(request,request.getParameter("username"),request.getParameter("password"))==false){
                    out.println("Login failed");
                }
                databaseProperties=getDatabaseProperties(request);
                if (databaseProperties!=null){
                    try{
                        user=databaseProperties.getUserProfile().getLoginRecord();
                        attribute=user.getRelativeRecord().getRelationshipAttributeValue("s.system.user.homepage",false);
                        if ((attribute!=null)&&(attribute.getValueRecord().getValue().trim().length()>0)){
                            response.sendRedirect(response.encodeRedirectURL(attribute.getValueRecord().getValue()));
                        }else{
                            response.sendRedirect(response.encodeRedirectURL("relativeview?id="+user.getRelativeRecord().getId()));
                        }
                    }catch(Exception e){
                    }
                }
                
            }
        }catch(PasskeyException e){
            out.println(getKeyErrorMessage(e));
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
    
    public String getErrorLoginTemplate(){
        StringBuffer buffer=new StringBuffer();
        BufferedReader input;
        
        try{
            input=new BufferedReader(new FileReader(getServletContext().getRealPath(getTemplateRoot()+"errorlogin.html")));
            while (input.ready()){
                buffer.append(input.readLine()+"\n");
            }
            input.close();
        }catch(Exception e){
            buffer.append("Login template could not be found. "+e.getMessage());
        }
        return buffer.toString();
    }
    
    public String getLoginTemplate(){
        StringBuffer buffer=new StringBuffer();
        BufferedReader input;
        
        try{
            input=new BufferedReader(new FileReader(getServletContext().getRealPath(getTemplateRoot()+"login.html")));
            while (input.ready()){
                buffer.append(input.readLine()+"\n");
            }
            input.close();
        }catch(Exception e){
            buffer.append("Login template could not be found. "+e.getMessage());
        }
        return buffer.toString();
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Short description";
    }
    
    public boolean isUserLoggedIn(HttpServletRequest request,HttpServletResponse response,boolean doRedirect){
        boolean result;
        
        HttpSession session=request.getSession(true);
        result=(session.getAttribute("databaseproperties")!=null);
        if  ((doRedirect) && (result==false)){
            if (logUserIn(request,request.getParameter("username"),request.getParameter("password"))){
                return true;
            }
            response.encodeRedirectURL("login");
        }
        return result;
    }
    
    public DatabaseProperties getDatabaseProperties(HttpServletRequest request){
        HttpSession session=request.getSession(true);
        DatabaseProperties properties= (DatabaseProperties)session.getAttribute("databaseproperties");
        if (properties==null){
            logUserIn(request,request.getParameter("username"),request.getParameter("password"));
            session=request.getSession(true);
            properties= (DatabaseProperties)session.getAttribute("databaseproperties");
        }
        return properties;
    }
    
    boolean logUserIn(HttpServletRequest request,String userName,String password){
        DatabaseProperties databaseProperties=new DatabaseProperties();
        UserAuthorizationInterface userAuthorization;
        HttpSession session=request.getSession(true);
        boolean returnValue=false;
        
        try{
            session.invalidate();
        }catch(Exception e){}
        session=request.getSession(true);
        try{
            databaseProperties.loadProperties(getServletContext().getRealPath("WEB-INF/databaseproperties.properties"),10);
            System.out.println("**************************************************");
            System.out.println(databaseProperties);
            System.out.println("**************************************************");
            userAuthorization=(UserAuthorizationInterface)databaseProperties.getUserAuthorizationClass();
            userAuthorization.setDatabaseProperties(databaseProperties);
            returnValue=userAuthorization.authorizeUser(userName,password);
            if (returnValue){
                session.setAttribute("databaseproperties",databaseProperties);
            }
            if (jabberHandler!=null){
                jabberHandler.addDatabaseProperty(databaseProperties);
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return returnValue;
    }
}
