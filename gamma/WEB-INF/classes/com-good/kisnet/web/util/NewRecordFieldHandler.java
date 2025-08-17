/*
 * RelativeUpdate.java
 *
 * Created on November 24, 2004, 12:13 PM
 */

package com.kisnet.web.util;

import com.kisnet.database.*;
import com.kisnet.database.search.SimpleFieldSearch;
import com.kisnet.database.exception.RecordDuplicationException;
import com.kisnet.database.exception.ValidationException;
import com.kisnet.database.relationship.*;
import com.kisnet.database.world.*;

import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;
import javax.servlet.http.HttpServletRequest;

/**
 *
 * @author  joesulewski
 */
public class NewRecordFieldHandler {
    DatabaseProperties databaseProperties;
    HttpServletRequest request;
    Vector errors=new Vector();
    Vector badAttributes=new Vector();
    int tableId;
    WorldRecord worldRecord=null;
    
    public NewRecordFieldHandler(HttpServletRequest request, DatabaseProperties databaseProperties,int tableId) {
        this.databaseProperties=databaseProperties;
        this.request=request;
        this.tableId=tableId;
    }
    
    public void handleFields(Enumeration fields)throws java.sql.SQLException{
        String field;
        Hashtable recordCache=new Hashtable();
        Hashtable fieldCache=new Hashtable();
        Hashtable otherFields=new Hashtable();
        DatabaseFieldUpdater databaseField;
        SimpleFieldSearch search;
        
        errors=new Vector();
        badAttributes=new Vector();
        
        while (fields.hasMoreElements()){
            field=(String)fields.nextElement();
            
            if (field.toLowerCase().startsWith("ratt-")){
                otherFields.put(field,field);
            }
            if (field.toLowerCase().startsWith("satt-")){
                otherFields.put(field,field);
            }
            if (field.toLowerCase().startsWith("field-")){
                databaseField=new DatabaseFieldUpdater(request, databaseProperties,recordCache,field);
                if (request.getParameter(field)!=null){
                    fieldCache.put(databaseField.getFieldName(),databaseField);
                }
            }
            if (field.toLowerCase().startsWith("add-")){
                otherFields.put(field,field);
            }
        }
        
        findWorldRecord(fieldCache);
    }
    
    void findWorldRecord(Hashtable fieldCache)throws java.sql.SQLException{
        SimpleFieldSearch search;
        DatabaseFieldUpdater databaseField;
        String firstField="";
        String firstValue="";
        String databaseFieldName="";
        boolean foundFirstValue=false;
        String searchString="";
        WorldDatabase database;
        Vector results;
        
        Enumeration e=fieldCache.keys();
        if (fieldCache.size()>0){
            while (e.hasMoreElements()){
                databaseFieldName=e.nextElement().toString();
                databaseField=(DatabaseFieldUpdater)fieldCache.get(databaseFieldName);
                if (!foundFirstValue){
                    firstField=databaseFieldName;
                    firstValue=request.getParameter(databaseField.getFullFieldName());
                    foundFirstValue=true;
                }else{
                    if (searchString.length()>0){
                        searchString+=" and ";
                    }
                    searchString=searchString+"\""+databaseFieldName+"\"=\""+request.getParameter(databaseField.getFullFieldName())+"\"";
                }
            }
                        
            DatabaseFactory factory=new DatabaseFactory(databaseProperties);
            database=(WorldDatabase)factory.openDatabase(tableId);
            
            search=new SimpleFieldSearch(database,firstField,firstValue);
            search.setSearchFilter(searchString);
            results=(Vector)search.executeQuery();
            
            if (results.size()==0){
                worldRecord=(WorldRecord)database.createNewRecord();
            }else{
                worldRecord=(WorldRecord)results.elementAt(0);
            }
            
            e=fieldCache.keys();
            if (fieldCache.size()>0){
                while (e.hasMoreElements()){
                    databaseFieldName=e.nextElement().toString();
                    databaseField=(DatabaseFieldUpdater)fieldCache.get(databaseFieldName);
                    if(worldRecord.isFieldExist(databaseFieldName)){
                        worldRecord.put(databaseFieldName,request.getParameter(databaseField.getFullFieldName()));
                    }
                }
            }
            try{
                worldRecord.writeRecord();
            }catch(com.kisnet.database.exception.RecordDuplicationException ex){
                worldRecord=(WorldRecord)ex.getDatabaseRecord();
            }
        }
    }
    
    public WorldRecord getWorldRecord(){
        return worldRecord;
    }
    
    public boolean isErrorsExist(){
        return errors.size()>0;
    }
    
    public Vector getErrors(){
        Vector e=new Vector();
        for (int i=0;i<errors.size();i++){
            e.addElement(badAttributes.elementAt(i).toString()+": "+errors.elementAt(i));
        }
        return e;
    }
}
