package main.java.com.victorrot44.txt.engine.formatter;

import main.java.com.victorrot44.txt.engine.annotation.TxtColumn;
import main.java.com.victorrot44.txt.engine.model.TxtFieldMetadata;

/**
 * Clase base abstracta que proporciona un esqueleto estructural para el formateo 
 * y la limpieza de valores destinados a archivos de texto plano.
 * 
 * <p>Implementa el patrón <i>Template Method</i> a través del método {@link #format(Object, TxtColumn)},
 * asegurando que todos los formateadores especificos ejecutan primero su lógica de conversión y, 
 * posteriormente, un proceso mandatorio de sanitización de caracteres conflictivos.</p>
 * 
 * @author vrodriguezr
 * @version 1.0.0 (2026-05-12)
 * @see TxtValueFormatter
 * @see TxtFieldMetadata 
 */
public abstract class AbstractTxtFormatter implements TxtValueFormatter{
    
    /**
     * Orquesta el proceso de formateo aplicando la plantilla de conversión y sanitización.
     * 
     * <p>Este método implementa el contrato de {@link TxtValueFormatter#format(Object, TxtColumn)}.
     * No debe ser sobreescrito por las subclases para garantizar que la regla de negocio de 
     * sanitización se ejecute siempre de manera uniforme.</p>
     * 
     * @param value    El objecto extraído del campo de la clase.
     * @param metadata La anotación {@link TxtColumn} con las reglas de configuración del campo.
     * @return La cadena de texto final formateada, sanitizada y segura para ser escrita en el archivo.
     */
    @Override
    public String format(Object value, TxtFieldMetadata  metadata) {
        String formatted = applyFormatting(value, metadata);
        return sanitize(formatted);
    }
    
    /**
     * Define la lógica específica de conversión y formateo para un tipo de dato particular.
     * 
     * <p>Las subclases concretas (por ejemplo, formateadores de fechas, números o textos específicos) 
     * deben implementar este método para transformar el objeto Java en su representación inicial 
     * de texto.</p>
     *
     * @param value    El objeto original a transformar.
     * @param metadata La anotación {@link TxtColumn} que contiene las reglas de configuración 
     *                 específicas (como patrones o longitudes).
     * @return Una cadena de texto que representa al objeto antes de pasar por el proceso de limpieza.
     */
    protected abstract String applyFormatting(Object value, TxtFieldMetadata metadata);
    
    /**
     * Limpia la cadena de texto formateada para prevenir rupturas en la estructura del archivo plano.
     * 
     * <p>Reemplaza caracteres de control como saltos de línea ({@code \n}, {@code \r}) y tabulaciones 
     * ({@code \t}) por espacios en blanco simples, evitando que una sola fila lógica de datos se 
     * fragmente accidentalmente en múltiples líneas físicas del archivo. Si el valor recibido es 
     * {@code null}, retorna una cadena vacía.</p>
     *
     * @param value La cadena de texto generada por {@link #applyFormatting(Object, TxtColumn)} que se desea limpiar.
     * @return La cadena de texto sanitizada sin caracteres de control, o una cadena vacía ({@code ""}) si el parámetro era {@code null}.
     */
    protected String sanitize(String value) {
        if (value == null) return "";
        return value.replace('\n', ' ')
                .replace('\r', ' ')
                .replace('\t', ' ');
    }
    
}
