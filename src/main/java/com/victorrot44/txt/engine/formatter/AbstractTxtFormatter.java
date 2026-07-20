package com.victorrot44.txt.engine.formatter;

import com.victorrot44.txt.engine.model.TxtFieldMetadata;

/**
 * Clase base abstracta que proporciona un esqueleto estructural para el formateo 
 * y la limpieza de valores destinados a archivos de texto plano.
 * 
 * @author vrodriguezr
 * @version 1.0.0 (2026-05-12)
 */
public abstract class AbstractTxtFormatter implements TxtValueFormatter{
    
    @Override
    public String format(Object value, TxtFieldMetadata  metadata) {
        String formatted = applyFormatting(value, metadata);
        return sanitize(formatted);
    }
    
    protected abstract String applyFormatting(Object value, TxtFieldMetadata metadata);
    
    protected String sanitize(String value) {
        if (value == null) return "";
        return value.replace('\n', ' ')
                .replace('\r', ' ')
                .replace('\t', ' ');
    }
    
}
