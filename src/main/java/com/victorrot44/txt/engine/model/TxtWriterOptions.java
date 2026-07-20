package com.victorrot44.txt.engine.model;

import java.util.Objects;

/**
 * Opciones de configuración utilizadas por {@link com.victorrot44.txt.engine.TxtWriter} al 
 * escribir archivos de texto.
 * 
 * <p>Las instancias de este registro son inmutables y deben crearse utilizando el {@link #builder()}.</p>
 * 
 * <pre>{@code 
 *  TxtWriterOptions options = TxtWriterOptions.builder()
 *      .overwrite()
 *      .writeHeader(false)
 *      .bufferSize(16 * 1024)
 *      .unixLineSeparator()
 *      .build();
 * }</pre>
 * 
 * @param writeMode         la estrategia utilizada al abrir el archivo de destino.
 * @param createDirectories indica si se debe crear los directorios padre que falten.
 * @param writeHeader       indica si debe de escribir la fila de encabezado.
 * @param autoFlush         indica si el escritor debe vaciar el búber despues de cada 
 *                          registro escrito.
 * @param bufferSize        el tamaño del búfer, en bytes.
 * @param lineSeparator     el separador de lineas utilizado al escribir registros.
 * 
 * @author vrodriguezr
 * @version 1.0.0
 */
public record TxtWriterOptions(
        TxtWriteMode writeMode,
        boolean createDirectories,
        boolean writeHeader,
        boolean autoFlush,
        long bufferSize,
        TxtLineSeparator lineSeparator
) {
        
    public TxtWriterOptions {
        Objects.requireNonNull(writeMode, "writeMode cannot be null");
        Objects.requireNonNull(lineSeparator, "lineSeparator cannot be null");
        if (bufferSize <= 0) {
            throw new IllegalArgumentException("bufferSize must be greater than zero.");
        }
    }
    
    public static TxtWriterOptionsBuilder builder() {
        return new TxtWriterOptionsBuilder();
    }
    
    public static TxtWriterOptions fromDefault() {
        return builder().build();
    }
    
    public static final class TxtWriterOptionsBuilder {
        
        private TxtWriteMode writeMode = TxtWriteMode.APPEND;
        private boolean createDirectories = true;
        private boolean writeHeader = true;
        private boolean autoFlush = true;
        private long bufferSize = 8192;
        private TxtLineSeparator lineSeparator = TxtLineSeparator.SYSTEM;

        public TxtWriterOptionsBuilder append() {
            this.writeMode = TxtWriteMode.APPEND;
            return this;
        }
        
        public TxtWriterOptionsBuilder overwrite() {
            this.writeMode = TxtWriteMode.OVERWRITE;
            return this;
        }
        
        public TxtWriterOptionsBuilder createNew() {
            this.writeMode = TxtWriteMode.CREATE_NEW;
            return this;
        }
        
        public TxtWriterOptionsBuilder createDirectories(boolean createDirectories) {
            this.createDirectories = createDirectories;
            return this;
        }
        
        public TxtWriterOptionsBuilder writeHeader(boolean writeHeader) {
            this.writeHeader = writeHeader;
            return this;
        }
        
        public TxtWriterOptionsBuilder autoFlush(boolean autoFlush) {
            this.autoFlush = autoFlush;
            return this;
        }
        
        public TxtWriterOptionsBuilder bufferSize(long bufferSize) {
            if (bufferSize <= 0) 
                throw new IllegalArgumentException("bufferSize must be greater than zero.");
            this.bufferSize = bufferSize;
            return this;
        }
        
        public TxtWriterOptionsBuilder systemLineSeparator() {
            this.lineSeparator = TxtLineSeparator.SYSTEM;
            return this;
        }
        
        public TxtWriterOptionsBuilder unixLineSeparator() {
            this.lineSeparator = TxtLineSeparator.LF;
            return this;
        }
        
        public TxtWriterOptionsBuilder sLineSeparator() {
            this.lineSeparator = TxtLineSeparator.CRLF;
            return this;
        }
        
        public TxtWriterOptions build() {
            return new TxtWriterOptions(writeMode, createDirectories, writeHeader, autoFlush, bufferSize, lineSeparator);
        }
        
    }
    
}
