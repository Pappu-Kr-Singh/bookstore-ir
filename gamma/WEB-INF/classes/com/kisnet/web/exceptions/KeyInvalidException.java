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

public class KeyInvalidException extends PasskeyException {
        
    /** Creates a new instance of DatabaseNotConnectedException */
    public KeyInvalidException() {
        super("The passkey is not valid.");
    }
    
    public KeyInvalidException(String message) {
        super(message);
    }
}
