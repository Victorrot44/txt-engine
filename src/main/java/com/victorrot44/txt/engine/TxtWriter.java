package main.java.com.victorrot44.txt.engine;

import main.java.com.victorrot44.txt.engine.annotation.TxtConfig;
import main.java.com.victorrot44.txt.engine.exception.TxtExceptionFactory;
import main.java.com.victorrot44.txt.engine.model.TxtWriteResult;
import main.java.com.victorrot44.txt.engine.model.TxtWriterOptions;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.Objects;
import java.util.stream.Stream;

/**
 *
 * @author vrodriguezr
 */
public class TxtWriter {
    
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
        Class<?> clazz = first.getClass();
        TxtConfig config = clazz.getAnnotation(TxtConfig.class);
        TxtWriterOptions options = TxtWriterOptions.fromDefault();

        long rows = 0;
        try {
            boolean writeHeader = shouldWriteHeader(path, options);
            createDirectories(path, options);
            OpenOption[] openOptions = resolveOpenOptions(options);
            Instant start = Instant.now();
            try (BufferedWriter writer = Files.newBufferedWriter(path,resolveCharset(config),openOptions)) {
                if (writeHeader && canWriteHeader(config)) {
                    writer.write(TxtHelper.getHeader(clazz));
                    writer.write(resolveLineSeparator(config));
                }
                
                rows += writeContent(iterator, first, writer, config);
                
                if (options.autoFlush()) {
                    writer.flush();
                }
            }

            Instant end = Instant.now();
            long bytes = Files.size(path);
            return new TxtWriteResult(rows,bytes,Duration.between(start, end),path);
        } catch (IOException ex) {
            throw TxtExceptionFactory.writerError(resolverFilename(config, path), rows, ex);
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
        Class<?> clazz = first.getClass();
        TxtConfig config = clazz.getAnnotation(TxtConfig.class);
        TxtWriterOptions options = TxtWriterOptions.fromDefault();

        long rows = 0;
        Instant start = Instant.now();
        
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, resolveCharset(config)),options.bufferSize())) {
            if (canWriteHeader(config)) {
                writer.write(TxtHelper.getHeader(clazz));
                writer.write(resolveLineSeparator(config));
            }
            
            rows += writeContent(iterator, first, writer, config);

            if (options.autoFlush()) {
                writer.flush();
            }
            
            Instant end = Instant.now();
            return new TxtWriteResult(rows, -1, Duration.between(start, end), null);
        } catch (IOException ex) {
            throw TxtExceptionFactory.writerError(resolverFilename(config, null), rows, ex);
        }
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
            throw new UncheckedIOException(ex);
        }
    }
    
    private <T> long writeContent(Iterator<T> iterator, T first, BufferedWriter writer, TxtConfig config) throws IOException {
        long rows = 0;
        writer.write(TxtHelper.toLine(first));
        writer.write(resolveLineSeparator(config));
        rows++;
        while (iterator.hasNext()) {
            writer.write(TxtHelper.toLine(iterator.next()));
            writer.write(resolveLineSeparator(config));
            rows++;
        }
        return rows;
    }
    
    /**
     * Crea directorios automáticamente.
     */
    private void createDirectories(Path path, TxtWriterOptions options) throws IOException {
        if (!options.createDirectories()) {
            return;
        }

        Path parent = path.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }
    }

    /**
     * Determina si debe escribirse el encabezado.
     */
    private boolean shouldWriteHeader(Path path, TxtWriterOptions options) throws IOException {
        if (!options.writeHeader()) {
            return false;
        }
        if (!options.append()) {
            return true;
        }
        return Files.notExists(path) || Files.size(path) == 0;
    }
    
    private String resolveLineSeparator(TxtConfig config) {
        if (config == null)
            return System.lineSeparator();
        return config.lineSeparator();
    }
    
    private String resolverFilename(TxtConfig config, Path path) {
        if (path != null) 
            return path.getFileName().toString();
        if (config == null) 
            return "unknown.txt";
        return config.filename().isBlank() ? "unknown.txt" : config.filename();
    }

    /**
     * Resuelve charset configurado.
     */
    private Charset resolveCharset(TxtConfig config) {
        if (config == null) {
            return Charset.defaultCharset();
        }
        return config.encoding().getCharset();
    }

    /**
     * Resuelve opciones de apertura.
     */
    private OpenOption[] resolveOpenOptions(TxtWriterOptions options) {
        if (options.append()) {
            return new OpenOption[]{
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.APPEND
            };
        }
        return new OpenOption[]{
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING
        };
    }
    
    private boolean canWriteHeader(TxtConfig config) {
        return config == null || config.showHeader();
    }
    
}
