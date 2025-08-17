/*
 * FieldUpdater.java
 *
 * Created on November 24, 2004, 12:19 PM
 */

package com.kisnet.web.util;

import java.util.Hashtable;
import java.sql.SQLException;

import javax.servlet.http.HttpServletRequest;
import com.kisnet.database.*;
import com.kisnet.database.queries.*;
import com.kisnet.database.exception.RecordDuplicationException;
import com.kisnet.database.exception.ValidationException;

/**
 *
 * @author  joesulewski
 */
public class FieldUpdater {
    Hashtable recordCache;
    HttpServletRequest request;
    DatabaseProperties databaseProperties;
    String attributeName="Unknown";
    
    /** Creates a new instance of FieldUpdater */
    public FieldUpdater(HttpServletRequest request,DatabaseProperties databaseProperties,Hashtable recordCache,String field) {
        this.recordCache=recordCache;
        this.request=request;
        this.databaseProperties=databaseProperties;
    }
    
    public void updateField()throws RecordDuplicationException,ValidationException {
        
    }
    
    public DatabaseRecord getDatabaseRecord(int tableId,int recordId)throws SQLException{
        GetRecordById getRecord;
        DatabaseFactory factory;
        DatabaseRecord record;
        
        if (recordCache.containsKey(tableId+""+recordId)==false){
            factory=new DatabaseFactory(getDatabaseProperties());
            getRecord=new GetRecordById(factory.openDatabase(tableId),recordId);
            record=(DatabaseRecord)getRecord.executeQuery();
            if (record!=null){
                recordCache.put(tableId+""+recordId,record);
            }
        }
        return (DatabaseRecord)recordCache.get(tableId+""+recordId);
    }
    
    public void setAttributeName(String name){
        this.attributeName=name;
    }
    
    public String getAttributeName(){
        return attributeName;
    }
    
    public DatabaseProperties getDatabaseProperties(){
        return databaseProperties;
    }
    
    public HttpServletRequest getRequest(){
        return request;
    }
}
