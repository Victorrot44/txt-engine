package com.victorrot44.txt.engine.exception;

import java.util.Map;

/**
 *
 * @author vrodriguezr
 */
public class TxtConfigurationException extends TxtException {

    private static final long serialVersionUID = -7179509979959030856L;
    
    public TxtConfigurationException(String message, Map<String, Object> details, Throwable cause) {
        super(message, details, cause);
    }
    
}
