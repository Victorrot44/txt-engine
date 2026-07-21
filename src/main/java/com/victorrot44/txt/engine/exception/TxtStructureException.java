package com.victorrot44.txt.engine.exception;

import java.util.Map;

/**
 *  Excepción que indica un error de estructura la liberaría.
 * 
 * @author vrodriguezr
 * @see TxtException
 */
public class TxtStructureException extends TxtException {

    private static final long serialVersionUID = 4297732799822405982L;

    /**
     * Crea una nueva excepción de estructura.
     * 
     * @param message mensaje descriptivo del error.
     * @param details información adicional relacionada con la excepción, puede ser {@code null}.
     * @param cause   causa original del error, puede ser {@code null}
     */
    public TxtStructureException(String message, Map<String, Object> details, Throwable cause) {
        super(message, details, cause);
    }

}
