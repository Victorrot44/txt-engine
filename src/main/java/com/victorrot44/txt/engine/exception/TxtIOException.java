package main.java.com.victorrot44.txt.engine.exception;

import java.util.Map;

/**
 * Excepción específica lanzada cuando ocurre un error crítico de Entrada/Salida (I/O) 
 * durante la manipulación física de archivos de texto (TXT).
 * 
 * <p>Esta clase se utiliza principalmente para envolver (<i>wrap</i>) excepciones 
 * verificadas de bajo nivel, tales como {@link java.io.IOException}, transformándolas 
 * en excepciones no controladas (<i>runtime</i>). 
 * Los escenarios típicos de error incluyen:</p>
 * <ul>
 *   <li>Inexistencia del archivo físico especificado en la ruta de lectura.</li>
 *   <li>Falta de permisos en el sistema operativo para escribir o crear el archivo.</li>
 *   <li>Interrupciones abruptas o fallos de hardware en el flujo (<i>stream</i>) de datos.</li>
 *   <li>Problemas de bloqueo de archivos (<i>file locking</i>) por otros procesos concurrentes.</li>
 * </ul>
 * 
 * @author vrodriguezr
 * @version 1.0.0 (2026-05-15)
 * @see TxtException
 * @see IOException
 */
public class TxtIOException extends TxtException {

    private static final long serialVersionUID = -1127325300061323402L;

    /**
     * Construye una nueva excepción de Entrada/Salida con un mensaje descriptivo, 
     * detalles contextuales y la causa raíz del fallo físico.
     * 
     * <p>Este constructor delega los parámetros directamente a la clase base 
     * {@link TxtException#TxtException(String, Map, Throwable)}, manteniendo las 
     * garantías de inmutabilidad sobre el mapa de detalles.</p>
     *
     * @param message El mensaje descriptivo que detalla la naturaleza del fallo de I/O.
     * @param details Mapa que contiene metadatos de diagnóstico sobre el estado del entorno o del 
     *                archivo al momento de fallar (ej. "absolute_path", "filename"). Puede ser {@code null}.
     * @param cause   La causa original (típicamente una instancia o subclase de {@link java.io.IOException}) 
     *                que provocó este fallo de bajo nivel. Puede ser {@code null}.
     */
    public TxtIOException(String message, Map<String, Object> details, Throwable cause) {
        super(message, details, cause);
    }

}
