package main.java.com.victorrot44.txt.engine.model;

import java.nio.file.Path;
import java.time.Duration;

/**
 *
 * @author vrodriguezr
 */
public record TxtWriteResult(
        long rows,          // 
        long bytes,         // 
        Duration duration,  // 
        Path output         // 
) {

   public static TxtWriteResult empty(Path path) {
       return new TxtWriteResult(0, 0, Duration.ZERO, path);
   }
    
}
