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
import com.kisnet.database.relationship.RelativesRecord;
import com.kisnet.database.world.WorldRecord;
import com.kisnet.database.exception.RecordDuplicationException;
import com.kisnet.database.exception.ValidationException;

/**
 *
 * @author  joesulewski
 */
public class RelationshipAttributeFieldUpdater extends FieldUpdater{
    String field;
    RelativesRecord defaultRelativesRecord=null;
    
    /** Creates a new instance of AttributeFieldUpdater */
    public RelationshipAttributeFieldUpdater(HttpServletRequest request,DatabaseProperties databaseProperties,Hashtable recordCache,String field){
        super(request,databaseProperties,recordCache,field);
        this.field=field;
    }
    
    public RelationshipAttributeFieldUpdater(HttpServletRequest request,DatabaseProperties databaseProperties,Hashtable recordCache,String field,RelativesRecord defaultRelativesRecord){
        super(request,databaseProperties,recordCache,field);
        this.field=field;
	this.defaultRelativesRecord=defaultRelativesRecord;
    }
    
    public void updateField()throws RecordDuplicationException,ValidationException {
        String fields[];
        int recordId=0;
        int attributeId=0;
        RelativesRecord relativeRecord=defaultRelativesRecord;
        WorldRecord attributeRecord;
        DatabaseProperties databaseProperties=getDatabaseProperties();
        HttpServletRequest request=getRequest();
        
        fields=field.split("-");
        
        if (fields.length>=3){
            try{
                recordId=Integer.parseInt(fields[1]);
                attributeId=Integer.parseInt(fields[2]);
                
                if (recordId>0){
                    relativeRecord=(RelativesRecord)getDatabaseRecord(DatabaseConstants.RELATIVESDATA_ID,recordId);
                }
                attributeRecord=(WorldRecord)getDatabaseRecord(DatabaseConstants.VALUENAMES_ID,attributeId);
                if ((relativeRecord!=null)&&(attributeRecord!=null)){
                    setAttributeName(attributeRecord.toString());
                    relativeRecord.setRelationshipAttribute(attributeRecord.getName().toLowerCase(), request.getParameter(field));
                }
            }catch(NumberFormatException e){
                String message="The following fields were not set properly.  ";
                boolean addAnd=false;
                if (recordId==0){
                    message+="Record Id ";
                    addAnd=true;
                }
                if (attributeId==0){
                    if (addAnd){
                        message+=" and ";
                    }
                    message+="Attribute Id ";
                }
                message+=". The format for setting a relationship attribute is ratt-recordId-attributeId-value";
                throw new ValidationException(null,message);
            }catch(SQLException e){
                e.printStackTrace();
            }
        }
    }
}
