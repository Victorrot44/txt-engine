package com.victorrot44.txt.engine.exception;

import java.util.Map;

/**
 * Excepción que indica un error en la configuración de la liberaría.
 * 
 * <p>Se produce cuando se detecta una configuración es inválida durente el análisis 
 * de las clases anotadas, la creación de metadatos o la inicialización de los 
 * componentes de la librería.</p>
 * 
 * <p>Algunos ejemplos incluyen:</p>
 * <ul>
 *     <li>Parámetros obligatorios con valor {@code null}.</li>
 *     <li>Configuraciones inconsistentes.</li>
 *     <li>Valores de configuración no soportados.</li>
 * </ul>
 *
 * @author vrodriguezr
 * @see TxtException
 */
public class TxtConfigurationException extends TxtException {

    private static final long serialVersionUID = -7179509979959030856L;
    
    /**
     * Crea una nueva excepción de configuración.
     * 
     * @param message mensaje descriptivo del error.
     * @param details información adicional relacionada con la excepción, puede ser {@code null}.
     * @param cause   causa original del error, puede ser {@code null}
     */
    public TxtConfigurationException(String message, Map<String, Object> details, Throwable cause) {
        super(message, details, cause);
    }
    
}
