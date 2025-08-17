/*
 * AttributeFieldUpdater.java
 *
 * Created on November 24, 2004, 12:19 PM
 */

package com.kisnet.web.util;

import java.util.Hashtable;
import java.sql.SQLException;
import javax.servlet.http.HttpServletRequest;

import com.kisnet.database.*;
import com.kisnet.database.exception.RecordDuplicationException;

/**
 *
 * @author  joesulewski
 */
public class DatabaseFieldUpdater  extends FieldUpdater{
    String field;
    String fields[];
    DatabaseRecord defaultRecord=null;
    
    /** Creates a new instance of AttributeFieldUpdater */
    public DatabaseFieldUpdater(HttpServletRequest request,DatabaseProperties databaseProperties,Hashtable recordCache,String field) {
        super(request,databaseProperties,recordCache,field);
        this.field=field;
        fields=field.split("-");
    }
    
    public DatabaseFieldUpdater(HttpServletRequest request,DatabaseProperties databaseProperties,Hashtable recordCache,String field,DatabaseRecord defaultRecord) {
        super(request,databaseProperties,recordCache,field);
        this.field=field;
        this.defaultRecord=defaultRecord;
        fields=field.split("-");
    }
    
    public void updateField()throws RecordDuplicationException{
        // fields[];
        int tableId;
        int recordId;
        String fieldName;
        DatabaseRecord databaseRecord=defaultRecord;
        DatabaseProperties databaseProperties=getDatabaseProperties();
        HttpServletRequest request=getRequest();
        
        if (fields.length>=4){
            try{
                tableId=Integer.parseInt(fields[1]);
                recordId=Integer.parseInt(fields[2]);
                fieldName=fields[3];
                
                if (recordId>0){
                    databaseRecord=getDatabaseRecord(tableId,recordId);
                }
                
                if ((databaseRecord!=null) && (databaseRecord.isFieldExist(fieldName))){
                    databaseRecord.put(fieldName, request.getParameter(field).toString());
                    databaseRecord.writeRecord();
                }
            }catch(NumberFormatException e){
            }catch(SQLException e){
                e.printStackTrace();
            }
        }
    }
    
    public int getTableId(){         
         try{
             return Integer.parseInt(fields[1]);
         }catch(Exception e){}
         return 0;
    }
    
    public int getRecordId(){
         try{
             return Integer.parseInt(fields[1]);
         }catch(Exception e){}
         return 0;
    }
    
    public String getFieldName(){
        try{
             return fields[3].toLowerCase();
         }catch(Exception e){}
         return "";
    }
    
    public String getFullFieldName(){
        return field;
    }
}
