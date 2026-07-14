package main.java.com.victorrot44.txt.engine.exception;

import java.util.Map;

/**
 *
 * @author vrodriguezr
 */
public class TxtStructureException extends TxtException {

    private static final long serialVersionUID = 4297732799822405982L;

    public TxtStructureException(String message, Map<String, Object> details, Throwable cause) {
        super(message, details, cause);
    }

}
