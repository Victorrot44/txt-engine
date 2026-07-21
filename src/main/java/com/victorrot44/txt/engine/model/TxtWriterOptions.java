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
    
    /**
     * Instancia que crea y valida {@code TxtWriterOptions}.
     * 
     * @param writeMode         la estrategia utilizada al abrir el archivo de destino.
     * @param createDirectories indica si se debe crear los directorios padre que falten.
     * @param writeHeader       indica si debe de escribir la fila de encabezado.
     * @param autoFlush         indica si el escritor debe vaciar el búfer despues de cada 
     *                          registro escrito.
     * @param bufferSize        el tamaño del búfer, en bytes.
     * @param lineSeparator     el separador de lineas utilizado al escribir registros.
     * 
     * @throws NullPointerException si {@code writeMode} o {@code lineSeparator} es {@code null}.
     * @throws IllegalArgumentException si {@code bufferSize} es menor o igual a cero.
     */
    public TxtWriterOptions {
        Objects.requireNonNull(writeMode, "writeMode cannot be null");
        Objects.requireNonNull(lineSeparator, "lineSeparator cannot be null");
        if (bufferSize <= 0) {
            throw new IllegalArgumentException("bufferSize must be greater than zero.");
        }
    }
    
    /**
     * Crea un constructor fluido con la configuración predeterminada.
     * @return un nuevo {@link TxtWriterOptionsBuilder}.
     */
    public static TxtWriterOptionsBuilder builder() {
        return new TxtWriterOptionsBuilder();
    }
    
    /**
     * Crea un {@code TxtWriterOptions} con valores por defecto.
     * <pre>{@code 
     *  TxtWriterOptions options = TxtWriterOptions.builder()
     *      .append()
     *      .createDirectories(true)
     *      .writeHeader(true)
     *      .autoFlush(true)
     *      .bufferSize(8192)
     *      .unixLineSeparator()
     *      .systemLineSeparator()
     *      .build();
     * }</pre>
     * @return 
     */
    public static TxtWriterOptions fromDefault() {
        return builder().build();
    }
    
    /**
     * Constructor fluido para crear instancias de {@link TxtWriterOptions}.
     * 
     * <p>Todos los valores se inicializan con la configuración predeterminada y 
     * pueden modificarse mediante los métodos disponibles antes de invocar 
     * {@link #build()}.</p>
     */
    public static final class TxtWriterOptionsBuilder {
        
        /**
         * La estrategia utilizada al abrir el archivo de destino.
         * <b>Nota:</b> por defecto {@link TxtWriteMode#APPEND}.
         */
        private TxtWriteMode writeMode = TxtWriteMode.APPEND;
        /**
         * Indica si se debe crear los directorios padre que falten.
         * <b>Nota:</b> por defecto es {@code true}.
         */
        private boolean createDirectories = true;
        /**
         * Indica si se debe de escribir la fila de encabezado.
         * <b>Nota:</b> por defecto es {@code true}.
         */
        private boolean writeHeader = true;
        /**
         * Indica si el escritor debe vaciar el búfer despues de cada registro escrito.
         * <b>Nota:</b> por defecto es {@code true}.
         */
        private boolean autoFlush = true;
        /**
         * El tamaño del búfer, en bytes.
         * <b>Nota:</b> por defecto es {@code 8192} bytes.
         */
        private long bufferSize = 8192;
        /**
         * El separador de lineas utilizado al escribir regustros.
         * <b>Nota:</b> por defecto es {@code TxtLineSeparator.SYSTEM}.
         */
        private TxtLineSeparator lineSeparator = TxtLineSeparator.SYSTEM;

        /**
         * Configura el modo de escritura para agregar información al final del 
         * archivo existente.
         * 
         * @return esta misma instancia del constructor.
         */
        public TxtWriterOptionsBuilder append() {
            this.writeMode = TxtWriteMode.APPEND;
            return this;
        }
        
        /**
         * Configura el modo de escritura para sobreescribir el contenido del 
         * archivo si este ya existe.
         * 
         * @return esta misma instancia del constructor.
         */
        public TxtWriterOptionsBuilder overwrite() {
            this.writeMode = TxtWriteMode.OVERWRITE;
            return this;
        }
        
        /**
         * Configura el modo de escritura para crear un archivo nuevo.
         * 
         * <p>Si el archivo ya existe, se producirá una excepción durante la 
         * escritura.</p>
         * 
         * @return esta misma instancia del constructor.
         */
        public TxtWriterOptionsBuilder createNew() {
            this.writeMode = TxtWriteMode.CREATE_NEW;
            return this;
        }
        
        /**
         * Indica si debe crearse automáticamente los directorios inexistentes.
         * 
         * @param createDirectories {@code true} para crear los directorios, en caso contrario {@code false}.
         * @return esta misma instancia del constructor.
         */
        public TxtWriterOptionsBuilder createDirectories(boolean createDirectories) {
            this.createDirectories = createDirectories;
            return this;
        }
        
        /**
         * Indica si debe escribir el encabezado del archivo.
         * 
         * @param writeHeader {@code true} para escribir el encabezado;
         *                    {@code false} para omitirlo.
         * @return esta misma instancia del constructor.
         */
        public TxtWriterOptionsBuilder writeHeader(boolean writeHeader) {
            this.writeHeader = writeHeader;
            return this;
        }
        
        /**
         * Indica si el contenido debe vaciarse automáticamente después de cada escritura.
         * 
         * @param autoFlush {@code true} para realizar el vaciado automático;
         *                  {@code false} en caso contrario.
         * @return esta misma instancia del constructor.
         */
        public TxtWriterOptionsBuilder autoFlush(boolean autoFlush) {
            this.autoFlush = autoFlush;
            return this;
        }
        
        /**
         * Establece el tamaño del búfer utilizado durante la escritura.
         * 
         * @param bufferSize tamaño del búfer en bytes.
         * @return esta misma instancia del constructor.
         * @throws IllegalArgumentException si {@code bufferSize} es menor o igual a cero.
         */
        public TxtWriterOptionsBuilder bufferSize(long bufferSize) {
            if (bufferSize <= 0) 
                throw new IllegalArgumentException("bufferSize must be greater than zero.");
            this.bufferSize = bufferSize;
            return this;
        }
        
        /**
         * Utiliza el separador de línea predeterminado del sistema operativo.
         * 
         * @return esta misma instancia del constructor.
         */
        public TxtWriterOptionsBuilder systemLineSeparator() {
            this.lineSeparator = TxtLineSeparator.SYSTEM;
            return this;
        }
        
        /**
         * Utiliza el separador de línea Unix({@code \n}).
         * 
         * @return esta misma instancia del constructor.
         */
        public TxtWriterOptionsBuilder unixLineSeparator() {
            this.lineSeparator = TxtLineSeparator.LF;
            return this;
        }
        
        /**
         * Utiliza el separador de línea Windows({@code \r\n}).
         * 
         * @return esta misma instancia del constructor.
         */
        public TxtWriterOptionsBuilder sLineSeparator() {
            this.lineSeparator = TxtLineSeparator.CRLF;
            return this;
        }
        
        /**
         * Construye una instancia inmutable de {@link TxtWriterOptions}.
         * 
         * @return una nueva instancia de {@link TxtWriterOptions}.
         */
        public TxtWriterOptions build() {
            return new TxtWriterOptions(writeMode, createDirectories, writeHeader, autoFlush, bufferSize, lineSeparator);
        }
        
    }
    
}
