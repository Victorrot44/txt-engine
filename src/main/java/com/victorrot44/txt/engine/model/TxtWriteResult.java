package com.victorrot44.txt.engine.model;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Objects;

/**
 * Representa el resultado de una operación de escritura realizada por {@link com.victorrot44.txt.engine.TxtWriterr}.
 * 
 * <p>Contiene información sobre la cantidad de registros escritos, el tamaño del 
 * archivo generado, el tiempo empleado y la ruta del archivo de salida.</p>
 * 
 * @param rowsWritten   cantidad de registros escritos.
 * @param writtenBytes  tamaño del archivo generado en bytes.
 * @param duration      tiempo empleado durante la escritura.
 * @param outputPath    ruta del archivo generado.
 * 
 * @author vrodriguezr
 */
public record TxtWriteResult(
        long rowsWritten,
        long writtenBytes,
        Duration duration,
        Path outputPath
) {
    
    /**
     * Crea una nueva instancia validando sus parámetros.
     * 
     * @param rowsWritten   cantidad de registros escritos.
     * @param writtenBytes  tamaño del archivo generado en bytes.
     * @param duration      tiempo empleado durante la escritura.
     * @param outputPath    ruta del archivo generado.
     * @throws NullPointerException si {@code duration} o {@code outputPath} son {@code null}.
     * @throws IllegalArgumentException si {@code rowsWritten} o {@code writtenBytes} son negativos.
     */
    public TxtWriteResult {
        Objects.requireNonNull(duration, "duration cannot be null");
        Objects.requireNonNull(outputPath, "outputPath cannot be null");
        if (rowsWritten < 0) {
            throw new IllegalArgumentException("rowsWritten cannot be negative");
        }
        if (writtenBytes < 0) {
            throw new IllegalArgumentException("writtenBytes cannot be negative");
        }
    }

    /**
     * Crea un resultado vacío.
     * 
     * @param path ruta del archivo de salida.
     * @return una instancia con cero registros, cero bytes y duración igual a {@link Duration#ZERO}.
     */
    public static TxtWriteResult empty(Path path) {
        return new TxtWriteResult(0, 0, Duration.ZERO, path);
    }
   
    /**
     * Obtiene el tamaño escrito expresado en kilobytes (KB).
     * 
     * @return si el tamaño del archivo en kilibytes.
     */
    public double sizeInKB() {
        return writtenBytes/1024.0;
    }
    
    /**
     * Obtiene el tamaño escrito expresado en megabytes (MB).
     * 
     * @return el tamaño del archivo en megabytes.
     */
    public double sizeInMB() {
        return writtenBytes / (1024.0 * 1024.0);
    }
    
    /**
     * Obtiene el tamaño escrito expesado en Gigabytes (GB).
     * 
     * @return el tamaño del archivo en gigabytes.
     */
    public double sizeInGB() {
        return writtenBytes / (1024.0 * 1024.0 * 1024.0);
    }
    
    /**
     * Indica si no se escribio nada en el archivo.
     * @return {@true} si el archivo esta basio;
     *         {@false} en caso contrario.
     */
    public boolean isEmpty() {
        return rowsWritten == 0;
    }
    
}
