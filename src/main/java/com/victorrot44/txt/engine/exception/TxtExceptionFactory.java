package com.victorrot44.txt.engine.exception;

import java.util.Map;

/**
 *
 * @author vrodriguezr
 */
public final class TxtExceptionFactory {
    
    private TxtExceptionFactory() {
        throw new IllegalStateException("Utility class.");
    }
    
    // opciones o parametros invalidos.
    public static ExceptionBuilder<TxtConfigurationException> config() {
        return ExceptionBuilder.of(TxtConfigurationException::new);
    }
    
    // problemas al analizar anotaciones y construir la metadata.
    public static ExceptionBuilder<TxtMetadataException> metadata() {
        return ExceptionBuilder.of(TxtMetadataException::new);
    }
    
    // errores de reflexion al acceder a campos o metodos.
    public static ExceptionBuilder<TxtStructureException> structure() {
        return ExceptionBuilder.of(TxtStructureException::new);
    }
    
    // fallos al convertir un valor java a texto.
    public static ExceptionBuilder<TxtFormatException> format() {
        return ExceptionBuilder.of(TxtFormatException::new);
    }
    
    // problemas al interactuar con el sistema de archivos o el flujo de escritura.
    public static ExceptionBuilder<TxtIOException> io() {
        return ExceptionBuilder.of(TxtIOException::new);
    }
    
}
