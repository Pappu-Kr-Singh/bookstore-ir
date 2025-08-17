/*
 * AttributeFieldUpdater.java
 *
 * Created on November 24, 2004, 12:19 PM
 */

package com.kisnet.web.util;

import java.util.Vector;
import java.util.Enumeration;
import java.util.Hashtable;
import java.sql.SQLException;
import javax.servlet.http.HttpServletRequest;

import com.kisnet.database.*;
import com.kisnet.database.world.AddressRecord;
import com.kisnet.database.world.AddressDatabase;
import com.kisnet.database.world.WorldRecord;
import com.kisnet.database.exception.RecordDuplicationException;
import com.kisnet.database.exception.ValidationException;

/**
 *
 * @author  joesulewski
 */
public class AddressFieldUpdater extends FieldUpdater{
    Hashtable recordTable=new Hashtable();
    WorldRecord defaultRecord=null;
    
    /** Creates a new instance of AttributeFieldUpdater */
    public AddressFieldUpdater(HttpServletRequest request, DatabaseProperties databaseProperties, Hashtable recordCache, String field) throws ValidationException{
        super(request,databaseProperties,recordCache,field);
        addField(field);
    }
    
    public AddressFieldUpdater(HttpServletRequest request, DatabaseProperties databaseProperties, Hashtable recordCache, String field,WorldRecord defaultRecord) throws ValidationException{
        super(request,databaseProperties,recordCache,field);
        addField(field);
        this.defaultRecord=defaultRecord;
    }
    
    public void addField(String field)throws ValidationException{
        String fields[]=field.split("-");
        Hashtable fieldTable;
        HttpServletRequest request=getRequest();
        
        if (fields.length>=4){
            try{
                int tableId=Integer.parseInt(fields[1]);
                int recordId=Integer.parseInt(fields[2]);
                int fieldId=Integer.parseInt(fields[3]);
                
                fieldTable=(Hashtable)recordTable.get(tableId+"-"+recordId);
                if (fieldTable==null){
                    recordTable.put(tableId+"-"+recordId,new Hashtable());
                    fieldTable=(Hashtable)recordTable.get(tableId+"-"+recordId);
                    fieldTable.put("tableid",new Integer(tableId));
                    fieldTable.put("recordId",new Integer(recordId));
                }
                if (fieldTable!=null){
                    fieldTable.put(fieldId+"",request.getParameter(field).toString());
                }
            }catch(NumberFormatException e){
                throw new ValidationException(null,"The format for the address record is add-table-recordid-fieldid-value with the country staring at field id 0.");
            }
        }else{
            throw new ValidationException(null,"The format for the address record is add-table-recordid-fieldid-value with the country staring at field id 0.");
        }
    }
    
    public void updateField()throws RecordDuplicationException{
        String fields[];
        Enumeration recordKeys;
        int tableId;
        int recordId;
        String fieldName;
        WorldRecord databaseRecord=defaultRecord;
        DatabaseProperties databaseProperties=getDatabaseProperties();
        HttpServletRequest request=getRequest();
        Hashtable fieldTable;
        String addressFields[];
        AddressRecord address;
        DatabaseFactory factory=new DatabaseFactory(databaseProperties);
        AddressDatabase addressDatabase=(AddressDatabase)factory.openDatabase(DatabaseConstants.ADDRESS_ID);
        
        recordKeys=(Enumeration)recordTable.keys();
        try{
            while(recordKeys.hasMoreElements()){
                fieldTable=(Hashtable)recordTable.get(recordKeys.nextElement());
                addressFields=new String[fieldTable.size()-2];
                
                tableId=((Integer)fieldTable.get("tableid")).intValue();
                recordId=((Integer)fieldTable.get("recordId")).intValue();
                
                //Remove size of 2 because of the tableid and record id fields added
                for (int i=0;i<fieldTable.size()-2;i++){
                    if (fieldTable.containsKey(i+"")){
                        addressFields[i]=(fieldTable.get(i+"").toString());
                    }else{
                        addressFields[i]="";
                    }
                }
                
                if (recordId>0){
                    databaseRecord=(WorldRecord)getDatabaseRecord(tableId,recordId);
                }
                if (databaseRecord!=null){
                    address=AddressRecord.getAddressRecord(databaseProperties,addressFields[0]);
                    address=address.createAddress(addressDatabase, addressFields);
                    databaseRecord.setPlaceOfBirth(address.getId());
                    databaseRecord.writeRecord();
                }
            }
        }catch(NumberFormatException e){
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
}
