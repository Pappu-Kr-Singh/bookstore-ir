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
import com.kisnet.database.world.WorldRecord;
import com.kisnet.database.exception.RecordDuplicationException;
import com.kisnet.database.exception.ValidationException;
/**
 *
 * @author  joesulewski
 */
public class StaticAttributeFieldUpdater extends FieldUpdater {
    String field;
    String attributeName="unknown";
    DatabaseRecord defaultRecord=null;
    
    /** Creates a new instance of AttributeFieldUpdater */
    public StaticAttributeFieldUpdater(HttpServletRequest request,DatabaseProperties databaseProperties,Hashtable recordCache,String field) {
        super(request,databaseProperties,recordCache,field);
        this.field=field;
    }
    
    /** Creates a new instance of AttributeFieldUpdater */
    public StaticAttributeFieldUpdater(HttpServletRequest request,DatabaseProperties databaseProperties,Hashtable recordCache,String field,DatabaseRecord defaultRecord) {
        super(request,databaseProperties,recordCache,field);
        this.field=field;
        this.defaultRecord=defaultRecord;
    }
    
    public void updateField()throws RecordDuplicationException,ValidationException{
        String fields[];
        int tableId=0;
        int recordId=0;
        int attributeId=0;
        WorldRecord record=null;
        WorldRecord attributeRecord;
        DatabaseProperties databaseProperties=getDatabaseProperties();
        HttpServletRequest request=getRequest();
        
        /*if (field.endsWith("-")==false){
            field=field+"-";
        }*/
        fields=field.split("-");
        
        if (fields.length>=4){
            try{
                recordId=Integer.parseInt(fields[1]);
                tableId=Integer.parseInt(fields[2]);
                attributeId=Integer.parseInt(fields[3]);
                
                if (defaultRecord instanceof WorldRecord){
                    record=(WorldRecord)defaultRecord;
                }
                if (recordId>0){
                    record=(WorldRecord)getDatabaseRecord(tableId,recordId);
                }
                attributeRecord=(WorldRecord)getDatabaseRecord(DatabaseConstants.VALUENAMES_ID,attributeId);
                if ((record!=null)&&(attributeRecord!=null)){
                    setAttributeName(attributeRecord.toString());
                    record.setStaticAttribute(attributeRecord.getName().toLowerCase(), request.getParameter(field));
                }
            }catch(NumberFormatException e){
                String message="The following fields were not set properly.  ";
                
                if (tableId==0){
                    message+="Table Id ";
                }
                if (recordId==0){
                    message+="Record Id ";
                }
                if (attributeId==0){
                    message+="Attribute Id ";
                }
                message+=". The format for setting a characteristic attribute is satt-recordId-tableid-attributeId-value";
                throw new ValidationException(null,message);
            }catch(SQLException e){
                e.printStackTrace();
            }
        }
    }
}
