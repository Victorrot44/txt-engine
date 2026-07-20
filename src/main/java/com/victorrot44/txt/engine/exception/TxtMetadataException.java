package com.victorrot44.txt.engine.exception;

import java.util.Map;

/**
 * Excepción específica lanzada cuando se detectan errores de configuración, inconsistencias 
 * o fallas de reflexión en los metadatos de las clases mapeadas.
 * 
 * <p>Esta excepción es utilizada principalmente por componentes de introspección como 
 * {@link com.victorrot44.txt.engine.formatter.TxtMetadataResolver} cuando la estructura
 * de la clase Java no cumple con las reglas de negocio o técnicos del framework.
 * Los escenarios típicos incluyen:</p>
 *
 * <ul>
 *   <li>Una clase que carece de la anotación obligatoria {@code TxtConfig} pero se intenta procesar.</li>
 *   <li>Configuraciones inválidas o inconsistentes en los atributos de la anotación {@code TxtColumn} (ej. índices de orden duplicados o negativos).</li>
 *   <li>Incompatibilidad entre el tipo de dato de un campo y el formateador {@link com.victorrot44.txt.engine.formatter.TxtValueFormatter} asignado.</li>
 *   <li>Fallos críticos de seguridad o acceso al intentar resolver métodos de acceso (<i>accessors</i>) por reflexión.</li>
 * </ul>
 * 
 * @author vrodriguezr
 * @version 1.0.0 (2026-05-15)
 * @see TxtException
 * @see com.victorrot44.txt.engine.formatter.TxtMetadataResolver
 */
public class TxtMetadataException extends TxtException {

    private static final long serialVersionUID = -7257011739564058920L;

    /**
     * Construye una nueva excepción de metadatos con un mensaje descriptivo, detalles 
     * contextuales y la causa raíz del fallo de configuración o reflexión.
     * 
     * <p>Este constructor delega los parámetros directamente a la clase base 
     * {@link TxtException#TxtException(String, Map, Throwable)}, heredando la lógica 
     * que asegura la inmutabilidad de los detalles adjuntos.</p>
     *
     * @param message El mensaje descriptivo que detalla el error de configuración o el fallo de reflexión.
     * @param details Mapa que contiene metadatos de diagnóstico sobre la clase o el campo que originó 
     *                el problema (ej. "target_class", "invalid_field"). Puede ser {@code null}.
     * @param cause   La causa original (como una excepción nativa de la API de reflexión de Java:
     *                {@link NoSuchMethodException}, {@link IllegalAccessException}, etc.) que provocó
     *                este fallo de metadatos. Puede ser {@code null}.
     */
    public TxtMetadataException(String message, Map<String, Object> details, Throwable cause) {
        super(message, details, cause);
    }

    /**
     * Construye una nueva excepción de metadatos con mensaje descriptivo y detalles contextuales.
     *
     * <p>Este constructor delega los parámetros directamente a la clase base
     * {@link TxtException#TxtException(String, Map, Throwable)}, heredando la lógica
     * que asegura la inmutabilidad de los detalles adjuntos.</p>
     *
     * @param message El mensaje descriptivo que detalla el error de configuración o el fallo de reflexión.
     * @param details Mapa que contiene metadatos de diagnóstico sobre la clase o el campo que originó
     *                el problema (ej. "target_class", "invalid_field"). Puede ser {@code null}.
     */
    public TxtMetadataException(String message, Map<String, Object> details) {
        this(message, details, null);
    }

    /**
     * Construye una nueva excepción de metadatos con mensaje descriptivo y la causa raíz del fallo de configuración o reflexión
     *
     * <p>Este constructor delega los parámetros directamente a la clase base
     * {@link TxtException#TxtException(String, Map, Throwable)}, heredando la lógica
     * que asegura la inmutabilidad de los detalles adjuntos.</p>
     *
     * @param message   El mensaje descriptivo que detalla el error de configuración o el fallo de reflexión.
     * @param cause     La causa original (como una excepción nativa de la API de reflexión de Java:
     *                  {@link NoSuchMethodException}, {@link IllegalAccessException}, etc.) que provocó
     *                  este fallo de metadatos. Puede ser {@code null}.
     */
    public TxtMetadataException(String message, Throwable cause) {
        this(message, null, cause);
    }

    /**
     * Construye una nueva excepción de metadatos con mensaje descriptivo.
     *
     * <p>Este constructor delega los parámetros directamente a la clase base
     * {@link TxtException#TxtException(String, Map, Throwable)}, heredando la lógica
     * que asegura la inmutabilidad de los detalles adjuntos.</p>
     *
     * @param message El mensaje descriptivo que detalla el error de configuración o el fallo de reflexión.
     */
    public TxtMetadataException(String message) {
        this(message, null, null);
    }

}
