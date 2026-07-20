package com.victorrot44.txt.engine.model;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Objects;

/**
 * Resultado de una operación de escritura de un archivo TXT.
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
    
    public TxtWriteResult {
        Objects.requireNonNull(duration, "duration cannot be null");
        Objects.requireNonNull(outputPath, "output cannot be null");

        if (rowsWritten < 0) {
            throw new IllegalArgumentException("rows cannot be negative");
        }
        if (writtenBytes < 0) {
            throw new IllegalArgumentException("bytes cannot be negative");
        }
    }

    public static TxtWriteResult empty(Path path) {
        return new TxtWriteResult(0, 0, Duration.ZERO, path);
    }
   
    public double sizeInKb() {
        return writtenBytes/1024.0;
    }
    
    public double sizeInMb() {
        return writtenBytes / (1024.0 * 1024.0);
    }
    
}
