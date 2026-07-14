package main.java.com.victorrot44.txt.engine.model;

/**
 *
 * @author vrodriguezr
 */
public record TxtWriterOptions(
        boolean append,             // 
        boolean overwrite,          // 
        boolean createDirectories,  // 
        boolean writeHeader,        // 
        boolean autoFlush,          // 
        int bufferSize,             // 
        String lineSeparator        // 
) {
    
    public TxtWriterOptions {
        if (append && overwrite)
            throw new IllegalArgumentException("");
    }
    
    public static TxtWriterOptions fromDefault() {
        return new TxtWriterOptions(false, true, true, true, true, 8192, System.lineSeparator());
    }
    
    public TxtWriterOptions append(boolean append) {
        return new TxtWriterOptions(append, overwrite, createDirectories, writeHeader, autoFlush, bufferSize, lineSeparator);
    }
    
    public TxtWriterOptions overwrite(boolean overwrite) {
        return new TxtWriterOptions(append, overwrite, createDirectories, writeHeader, autoFlush, bufferSize, lineSeparator);
    }
    
}
