package com.victorrot44.txt.engine;

import com.victorrot44.txt.engine.exception.TxtExceptionFactory;
import com.victorrot44.txt.engine.formatter.TxtMetadataResolver;
import com.victorrot44.txt.engine.model.TxtClassMetadata;
import com.victorrot44.txt.engine.model.TxtWriteResult;
import com.victorrot44.txt.engine.model.TxtWriterOptions;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.Objects;
import java.util.stream.Stream;

/**
 *
 * @author vrodriguezr
 */
public final class TxtWriter {
    
    private final TxtWriterOptions options;
    
    public TxtWriter() {
        this(TxtWriterOptions.fromDefault());
    }
    
    public TxtWriter(TxtWriterOptions options) {
        this.options = Objects.requireNonNull(options, "options cannot be null.");
    }
    
    public static final class TxtWriterBuilder {
        
        private TxtWriterOptions options = TxtWriterOptions.fromDefault();
        
        private TxtWriterBuilder(){}
        
        public TxtWriterBuilder options(TxtWriterOptions options) {
            this.options = Objects.requireNonNull(options, "options cannot be null.");
            return this;
        }
        
        public TxtWriter build() {
            return new TxtWriter(options);
        }
        
    }
    
    public static TxtWriterBuilder builder() {
        return new TxtWriterBuilder();
    }
    
    /**
     * Escribe una colección completa a un archivo.
     *
     * @param data datos a exportar
     * @param path archivo destino
     * @param <T> tipo
     * @return resultado de escritura
     */
    public <T> TxtWriteResult write(Iterable<T> data, Path path) {
        Objects.requireNonNull(data);
        Objects.requireNonNull(path);
        Iterator<T> iterator = data.iterator();
        if (!iterator.hasNext()) {
            return TxtWriteResult.empty(path);
        }
        T first = iterator.next();
        TxtClassMetadata metadata = TxtMetadataResolver.resolve(first.getClass());
        try {
            createDirectories(path);
        } catch (IOException ex) {
            throw TxtExceptionFactory.io()
                    .message(ex.getMessage())
                    .cause(ex)
                    .build();
        }
        try (BufferedWriter writer = Files.newBufferedWriter(path, metadata.charset(), options.writeMode().options())) {
            return doWrite(iterator, first, metadata, writer, path);
        } catch (IOException ex) {
            throw TxtExceptionFactory.io()
                    .message(ex.getMessage())
                    .cause(ex)
                    .build();
        }
    }

    /**
     * Escribe utilizando Stream.
     * 
     * @param <T>    Tipo de dato
     * @param stream stream de datos
     * @param path   ruta destino
     * @return resultado de escritura.
     */
    public <T> TxtWriteResult write(Stream<T> stream, Path path) {
        return write(stream::iterator, path);
    }

    /**
     * Escribe directamente a un OutputStream.
     * @param <T>          tipo de dato.
     * @param data         datos.
     * @param outputStream stream de destino.
     * @return 
     */
    public <T> TxtWriteResult write(Iterable<T> data, OutputStream outputStream) {
        Objects.requireNonNull(data);
        Objects.requireNonNull(outputStream);
        Iterator<T> iterator = data.iterator();
        if (!iterator.hasNext()) {
            return TxtWriteResult.empty(null);
        }
        T first = iterator.next();
        TxtClassMetadata metadata = TxtMetadataResolver.resolve(first.getClass());
        int bufferSize = Math.toIntExact(options.bufferSize());
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, metadata.charset()), bufferSize)) {
            return doWrite(iterator, first, metadata, writer, null);
        } catch (IOException ex) {
            throw TxtExceptionFactory.io()
                    .message(ex.getMessage())
                    .cause(ex)
                    .build();
        }
    }
    
    private <T> TxtWriteResult doWrite(Iterator<T> iterator, T first, TxtClassMetadata metadata, BufferedWriter writer, Path output) throws IOException{
        Instant start = Instant.now();
        if (metadata.showHeader()) {
            writer.write(TxtHelper.getHeader(metadata));
            writer.write(options.lineSeparator().value());
        }
        long rows = writeContent(iterator, first, writer, metadata);
        if (options.autoFlush()) {
            writer.flush();
        }
        Instant end = Instant.now();
        long bytes = output == null ? -1 : Files.size(output);
        return new TxtWriteResult(rows, bytes, Duration.between(start, end), output);
    }
    
    /**
     * Genera el TXT como arreglo de bytes.
     * <p><i>Nota: Usar {@link #writeAsBytes(java.lang.Iterable)} solo para archivos pequeños.</i></p>
     * @param <T>  tipo de dato.
     * @param data datos.
     * @return bytes generados.
     */
    public <T> byte[] writeAsBytes(Iterable<T> data) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            write(data, baos);
            return baos.toByteArray();
        } catch (IOException ex) {
            throw TxtExceptionFactory.io()
                    .message(ex.getMessage())
                    .cause(ex)
                    .build();
        }
    }
    
    private <T> long writeContent(Iterator<T> iterator, T first, BufferedWriter writer, TxtClassMetadata metadata) throws IOException {
        writer.write(TxtHelper.toLine(first, metadata));
        writer.write(options.lineSeparator().value());
        long rows = 1;
        while (iterator.hasNext()) {
            writer.write(TxtHelper.toLine(iterator.next(), metadata));
            writer.write(options.lineSeparator().value());
            rows++;
        }
        return rows;
    }
    
    /**
     * Crea directorios automáticamente.
     */
    private void createDirectories(Path path) throws IOException {
        if (!options.createDirectories()) {
            return;
        }

        Path parent = path.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }
    }
    
}
