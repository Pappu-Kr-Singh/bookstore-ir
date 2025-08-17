/*
 * DatabaseNotConnectedException.java
 *
 * Created on October 19, 2002, 9:48 PM
 */

package com.kisnet.web.exceptions;

import com.kisnet.database.DatabaseRecord;
import com.kisnet.database.DatabaseConstants;

/**
 *
 * @author  joesulewski
 */

public class PasskeyException extends java.lang.Exception {
        
    /** Creates a new instance of DatabaseNotConnectedException */
    public PasskeyException() {
        super("The passkey has expired.");
    }
    
    public PasskeyException(String message) {
        super(message);
    }
}
