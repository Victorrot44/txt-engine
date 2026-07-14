package main.java.com.victorrot44.txt.engine.exception;

import java.util.Map;

/**
 * Exceptión base no controlada (<i>un-checked exception</i>) para el ecosistema 
 * de procesamiento de archivos TXT.
 * 
 * <p>Sirve como la raíz de todos los fallos lógicos o técnicos que ocurran durante 
 * el mapeo, la lectura, la escritura o el formateo de archivos planos. Adicionalmente, 
 * permite adjuntar un mapa de detalles contextuales inmutables (como índices de fila, 
 * nombres de columna o valores erróneos) para facilitar el rastreo y diagnóstico del 
 * error.</p>
 * 
 * @author vrodriguezr
 * @version 1.0.0 (2026-05-15)
 * @see RuntimeException
 */
public class TxtException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    /** 
     * Mapa inmutable que contiene el contexto o metadatos especificos del error 
     * para labores de depuración. 
     */
    private final Map<String, Object> details;
    
    /**
     * Constructor principal y canónico que inicializa la excepción con un mensaje, 
     * detalles contextuales y la causa raíz del fallo.
     * 
     * <p>Para garantizar la inmutabilidad de los metadatos de error, el mapa recibido 
     * es copiado de forma segura mediante {@link Map#copyOf(Map)}. Si el parámetro 
     * {@code details} es {@code null}, se asigna un mapa vacío.</p>
     *
     * @param message El mensaje descriptivo del error detallando la causa del fallo.
     * @param details Mapa con datos contextuales adicionales sobre el estado de la aplicación al fallar. 
     *                Puede ser {@code null}.
     * @param cause   La causa original (otra excepción) que provocó el lanzamiento de esta, permitiendo 
     *                el encadenamiento de excepciones. Puede ser {@code null}.
     */
    protected TxtException(String message, Map<String, Object> details, Throwable cause) {
        super(message, cause);
        this.details = details == null ? Map.of() : Map.copyOf(details);
    }
    
    /**
     * Construye una nueva excepción especificando únicamente un mensaje descriptivo.
     * 
     * <p>Inicializa internamente el mapa de detalles como vacío y la causa como {@code null}. </p>
     *
     * @param message El mensaje descriptivo del error.
     */
    protected TxtException(String message) {
        this(message, Map.of(), null);
    }
    
    /**
     * Construye una nueva excepción especificando un mensaje descriptivo y la causa raíz del fallo.
     * 
     * <p>Inicializa internamente el mapa de detalles como vacío. Útil para envolver excepciones de bajo 
     * nivel (como {@code IOException} o {@code ReflectionException}).</p>
     *
     * @param message El mensaje descriptivo del error.
     * @param cause   La causa original que provocó el lanzamiento de esta excepción.
     */
    protected TxtException(String message, Throwable cause) {
        this(message, Map.of(), cause);
    }
    
    /**
     * Construye una nueva excepción especificando un mensaje descriptivo y un mapa de contexto.
     * 
     * <p>Inicializa internamente la causa raíz como {@code null}. </p>
     *
     * @param message El mensaje descriptivo del error.
     * @param details Mapa con datos contextuales adicionales sobre el fallo.
     */
    protected TxtException(String message, Map<String, Object> details) {
        this(message, details, null);
    }
    
    /**
     * Recupera el mapa inmutable de detalles contextuales asociados al error.
     * 
     * <p>Este mapa permite a los manejadores globales de excepciones (<i>Global Exception Handlers</i>) 
     * extraer información rica del entorno del fallo sin necesidad de parsear el mensaje de texto.</p>
     *
     * @return Un {@link Map} no modificable que contiene parejas de clave-valor con la información del error. 
     *         Nunca retorna {@code null}.
     */
    public Map<String, Object> getDetails() {
        return this.details;
    }
    
}
