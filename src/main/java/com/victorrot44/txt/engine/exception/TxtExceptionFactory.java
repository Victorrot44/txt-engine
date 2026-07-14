package main.java.com.victorrot44.txt.engine.exception;

import main.java.com.victorrot44.txt.engine.formatter.TxtValueFormatter;

/**
 *
 * @author vrodriguezr
 */
public final class TxtExceptionFactory {
    
    private TxtExceptionFactory() {
        throw new IllegalStateException("Utility class.");
    }
    
    public static TxtException formatterError(String message, Class<? extends TxtValueFormatter> clazz) {
        return ExceptionBuilder.of(TxtFormatException::new)
                .message(message)
                .detail("formatter", clazz.getName())
                .build();
    }
    
    public static TxtException fieldAccessError(String message, String field, Throwable cause) {
        return ExceptionBuilder.of(TxtStructureException::new)
                .message(message)
                .detail("field", field)
                .cause(cause)
                .build();
    }
    
    public static TxtException accessError(String message, Throwable cause) {
        return ExceptionBuilder.of(TxtStructureException::new)
                .message(message)
                .cause(cause)
                .build();
    }
    
    public static TxtException ioError(String filePath, Throwable cause) {
        return ExceptionBuilder.of(TxtIOException::new)
                .message("Error de I/O al procesar archivo")
                .detail("file", filePath)
                .cause(cause)
                .build();
    }
    
    public static TxtException writerError(String filename, long row, Throwable cause) {
        return ExceptionBuilder.of(TxtIOException::new)
                .message("Error escribiendo en el archivo")
                .detail("filename", filename)
                .detail("row", row)
                .cause(cause)
                .build();
    }
    
}
