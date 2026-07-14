package main.java.com.victorrot44.txt.engine.exception;

import java.util.Map;

/**
 * Excepción específica lanzada cuando ocurre un error en la estructura, sintaxis 
 * o formato de los datos al procesar un archivo de texto (TXT).
 * 
 * <p>Los escenarios típicos de uso de esta excepción incluyen:</p>
 * <ul>
 *   <li>Fallas al parsear o convertir una cadena de texto a un objeto Java (ej. una fecha que no coincide con el patrón esperado).</li>
 *   <li>Violaciones en la longitud fija requerida para una columna.</li>
 *   <li>Presencia de caracteres no válidos o inesperados según la configuración de la columna.</li>
 * </ul>
 * 
 * <p>Al heredar de {@link TxtException}, mantiene la capacidad de adjuntar un mapa inmutable 
 * de detalles diagnósticos (como el número de fila, el nombre del encabezado o el valor 
 * conflictivo).</p>
 * 
 * @author vrodriguezr
 * @version 1.0.0 (2026-05-15)
 * @see TxtException
 */
public class TxtFormatException extends TxtException {

    private static final long serialVersionUID = 189185679332522338L;

    /**
     * Construye una nueva excepción de formato con un mensaje descriptivo, detalles contextuales 
     * y la causa raíz del fallo.
     * 
     * <p>
     * Este constructor delega los parámetros directamente a {@link TxtException#TxtException(String, Map, Throwable)}, 
     * donde el mapa de detalles es copiado de forma segura para garantizar su inmutabilidad.
     * </p>
     *
     * @param message El mensaje descriptivo detallando la razón específica del fallo de formato.
     * @param details Mapa que contiene metadatos de diagnóstico adicionales sobre el estado físico o 
     *                lógico del archivo al momento de fallar (ej. "row_number", "field_name"). Puede ser {@code null}.
     * @param cause   La causa original (como una excepción de conversión interna) que desencadenó 
     *                esta excepción. Puede ser {@code null}.
     */
    public TxtFormatException(String message, Map<String, Object> details, Throwable cause) {
        super(message, details, cause);
    }

}
