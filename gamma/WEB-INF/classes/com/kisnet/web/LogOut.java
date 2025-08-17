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

import java.io.*;
import java.net.*;

import javax.servlet.*;
import javax.servlet.http.*;

/**
 *
 * @author  joesulewski
 * @version
 */
public class LogOut extends HttpServlet {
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
        response.setContentType("text/xhtml");
        PrintWriter out = response.getWriter();
        
        try{
            request.getSession().invalidate();
        }catch(Exception e){}
        response.sendRedirect("index.xhtml");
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
            input=new BufferedReader(new FileReader(getTemplateRoot()+"errorlogin.html"));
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
            input=new BufferedReader(new FileReader(getTemplateRoot()+"login.html"));
            while (input.ready()){
                buffer.append(input.readLine()+"\n");
            }
            input.close();
        }catch(Exception e){
            buffer.append("Login template could not be found. "+e.getMessage());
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
    
    public boolean isUserLoggedIn(HttpServletRequest request){
        HttpSession session=request.getSession(true);
        return (session.getAttribute("databaseproperties")!=null);
    }
    
    public DatabaseProperties getDatabaseProperties(HttpServletRequest request){
        HttpSession session=request.getSession(true);
        return (DatabaseProperties)session.getAttribute("databaseproperties");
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
            databaseProperties.loadProperties(getServletContext().getRealPath("WEB-INF/databaseproperties.properties"),2);
            System.out.println("**************************************************");
            System.out.println(databaseProperties);
            System.out.println("**************************************************");
            userAuthorization=(UserAuthorizationInterface)databaseProperties.getUserAuthorizationClass();
            userAuthorization.setDatabaseProperties(databaseProperties);
            returnValue=userAuthorization.authorizeUser(userName,password);
            if (returnValue){
                session.setAttribute("databaseproperties",databaseProperties);
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return returnValue;
    }
}
