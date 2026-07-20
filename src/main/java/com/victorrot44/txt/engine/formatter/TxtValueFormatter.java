package com.victorrot44.txt.engine.formatter;

import com.victorrot44.txt.engine.model.TxtFieldMetadata;

/**
 * Define el contrato para transformar un valor de Java en su representación textual 
 * durante la generación de archivos TXT.
 *
 * <p>Las implementaciones pueden aplicar reglas de conversión, formateo o personalización 
 * utilizando la información contenida en {@link TxtFieldMetadata}.</p>
 * 
 * @author vrodriguezr
 * @version 1.0.0 (2026-05-15)
 * @see TxtFieldMetadata 
 */
@FunctionalInterface
public interface TxtValueFormatter {
    
    /**
     * Convierte un valor Java en su representación textual.
     * 
     * @param value     valor a convertir.
     * @param metadata  metadatos del campo asociados al valor.
     * @return representación textual del valor.
     */
    String format(Object value, TxtFieldMetadata metadata);
    
}
