package com.victorrot44.txt.engine.exception;

/**
 * Fábrica de constructores de excepciones utilizadas por la librería.
 *
 * <p>Proporciona un punto centralizado para crear instancias de
 * {@link ExceptionBuilder} especializadas para cada tipo de excepción de
 * TxtForge.</p>
 *
 * <p>El uso de esta clase permite construir excepciones de forma fluida,
 * agregando mensajes, detalles y causas antes de crear la instancia final.</p>
 *
 * <pre>{@code
 * throw TxtExceptionFactory.metadata()
 *         .message("Duplicate order detected.")
 *         .detail("order", order)
 *         .build();
 * }</pre>
 * 
 * @author vrodriguezr
 */
public final class TxtExceptionFactory {
    
    // Impide la instanciación de esta clase de utilidades.
    private TxtExceptionFactory() {
        throw new IllegalStateException("Utility class.");
    }
    
    /**
     * Crea un constructor para la excepción relacionadas con errores de configuración.
     * 
     * <p>Se utiliza cuando la configuración proporcionada por el usuario es 
     * inválido o inconsistente.</p>
     * 
     * @return un constructor de {@link TxtConfigurationException}.
     */
    public static ExceptionBuilder<TxtConfigurationException> config() {
        return ExceptionBuilder.of(TxtConfigurationException::new);
    }
    
    /**
     * Crea un constructor para la excepción relacionadas con la resolución de metadata.
     * 
     * <p>Se utiliza durante el análisis de anotaciones y la construción de la 
     * metadata de una clase.</p>
     * 
     * @return un constructor de {@link TxtMetadataException}.
     */
    public static ExceptionBuilder<TxtMetadataException> metadata() {
        return ExceptionBuilder.of(TxtMetadataException::new);
    }
    
    /**
     * Crea un constructor para la excepción relacionadas con la estructura de 
     * una clase o el acceso mediante reflexión.
     * 
     * @return un constructor de {@link TxtStructureException}.
     */
    public static ExceptionBuilder<TxtStructureException> structure() {
        return ExceptionBuilder.of(TxtStructureException::new);
    }
    
    /**
     * Crea un constructor para excepciones producidas durante el formato de valres.
     * 
     * @return un constructor de {@link TxtFormatException}. 
     */
    public static ExceptionBuilder<TxtFormatException> format() {
        return ExceptionBuilder.of(TxtFormatException::new);
    }
    
    /**
     * Crea un constructor para excepxiones relacionadas con operaciones de entra 
     * y salida.
     * 
     * @return un constructor de {@link TxtIOException}. 
     */
    public static ExceptionBuilder<TxtIOException> io() {
        return ExceptionBuilder.of(TxtIOException::new);
    }
    
}
