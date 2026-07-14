package main.java.com.victorrot44.txt.engine.formatter;

import main.java.com.victorrot44.txt.engine.annotation.TxtColumn;
import main.java.com.victorrot44.txt.engine.model.TxtFieldMetadata;

/**
 * Define el contrato para el formateo y conversión de valores de objectos java a 
 * su representación de archivo de texto.
 * 
 * <p>Las clases que implementen esta interfaz se encargan de transformar tipos de 
 * datos complejos (como fechas, números decimales o enum) en cadenas de texto con 
 * un formato específico requerido por el archivo plano de salida.</p>
 * 
 * @author vrodriguezr
 * @version 1.0.0 (2026-05-15)
 * @see TxtColumn
 * @see TxtFieldMetadata 
 */
@FunctionalInterface
public interface TxtValueFormatter {
    /**
     * Transforma un valor de objeto java en una cadena de texto formateada.
     * 
     * <p>La implementación debe utilizar los metadatos de la anotación {@link TxtColumn} 
     * (como patrones de fecha, longitudes o caracteres de relleno) para aplicar el 
     * formato correcto correspondiente a la columna.</p>
     * 
     * @param value    El objecto original extraído del campo de la clase. Puede ser {@code null} 
     *                 dependiendo de la configuración del modelo.
     * @param metadata La anotación {@link TxtColumn} que contiene las reglas de configuración 
     *                 específicas para este campo/columna.
     * @return Una cadena de texto ({@link String}) que representa al objeto ya formateado y 
     *         lista para ser escrita en el archivo TXT. No debería retornar {@code null} a 
     *         menos que la especificación del archivo lo permita explícitamente.
     */
    String format(Object value, TxtFieldMetadata metadata);
}
