/*
 * RelativeUpdate.java
 *
 * Created on November 24, 2004, 12:13 PM
 */

package com.kisnet.web.util;

import com.kisnet.database.*;
import com.kisnet.database.exception.RecordDuplicationException;
import com.kisnet.database.exception.ValidationException;
import com.kisnet.database.relationship.*;
import com.kisnet.database.world.WorldRecord;

import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;
import javax.servlet.http.HttpServletRequest;

/**
 *
 * @author  joesulewski
 */
public class FieldHandler {
    DatabaseProperties databaseProperties;
    HttpServletRequest request;
    Vector errors=new Vector();
    Vector badAttributes=new Vector();
    DatabaseRecord defaultRecord=null;
    RelativesRecordGroup defaultRelativeRecord=null;
    
    public FieldHandler(HttpServletRequest request,DatabaseProperties databaseProperties) {
        this.databaseProperties=databaseProperties;
        this.request=request;
    }
    
    public FieldHandler(HttpServletRequest request,DatabaseProperties databaseProperties,RelativesRecordGroup defaultRelativeRecord) {
        this.databaseProperties=databaseProperties;
        this.request=request;
        this.defaultRelativeRecord=defaultRelativeRecord;
        if (defaultRelativeRecord!=null){
            defaultRecord=defaultRelativeRecord.getWorldRecord();
        }
    }
    
    public FieldHandler(HttpServletRequest request,DatabaseProperties databaseProperties,DatabaseRecord defaultRecord) {
        this.databaseProperties=databaseProperties;
        this.request=request;
        this.defaultRecord=defaultRecord;
    }
    
    public void handleFields(Enumeration fields){
        String field;
        Hashtable recordCache=new Hashtable();
        FieldUpdater fieldUpdater;
        AddressFieldUpdater addressFieldUpdater=null;
        boolean handlingAddress;
        
        errors=new Vector();
        badAttributes=new Vector();
        
        while (fields.hasMoreElements()){
            field=(String)fields.nextElement();
            fieldUpdater=null;
            handlingAddress=false;
            
            if (field.toLowerCase().startsWith("ratt-")){
                if (defaultRelativeRecord!=null){
                    fieldUpdater=new RelationshipAttributeFieldUpdater(request,databaseProperties,recordCache,field,defaultRelativeRecord.getRelativeRecord());
                }else{
                    fieldUpdater=new RelationshipAttributeFieldUpdater(request,databaseProperties,recordCache,field);
                }
            }
            if (field.toLowerCase().startsWith("satt-")){
                fieldUpdater=new StaticAttributeFieldUpdater(request,databaseProperties,recordCache,field,defaultRecord);
            }
            if (field.toLowerCase().startsWith("field-")){
                fieldUpdater=new DatabaseFieldUpdater(request,databaseProperties,recordCache,field,defaultRecord);
            }
            if (field.toLowerCase().startsWith("add-")){
                try{
                    if (addressFieldUpdater==null){
                        if (defaultRecord instanceof WorldRecord){
                            addressFieldUpdater=new AddressFieldUpdater(request,databaseProperties,recordCache,field,(WorldRecord)defaultRecord);
                        }else{
                            addressFieldUpdater=new AddressFieldUpdater(request,databaseProperties,recordCache,field);
                        }
                    }else{
                        addressFieldUpdater.addField(field);
                    }
                }catch(ValidationException e){
                    errors.addElement(e.getMessage());
                    badAttributes.addElement(field);
                }
                handlingAddress=true;
            }
            if  ( (handlingAddress==false) && (fieldUpdater!=null)){
                try{
                    fieldUpdater.updateField();
                }catch(RecordDuplicationException e){
                }catch(ValidationException e){
                    errors.addElement(e.getMessage());
                    badAttributes.addElement(fieldUpdater.getAttributeName());
                }
            }
        }
        if (addressFieldUpdater!=null){
            try{
                addressFieldUpdater.updateField();
            }catch(RecordDuplicationException e){
            }
        }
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
