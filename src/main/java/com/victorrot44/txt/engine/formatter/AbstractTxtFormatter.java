package com.victorrot44.txt.engine.formatter;

import com.victorrot44.txt.engine.model.TxtFieldMetadata;

/**
 * Implementación base de {@link TxtValueFormatter} que proporciona el flujo común 
 * para el formateo de valores.
 *
 * <p>El proceso de formateo consta de dos etapas:</p>
 * <ol>
 *     <li>Aplicar el formato específico mediante
 *     {@link #applyFormatting(Object, TxtFieldMetadata)}.</li>
 *     <li>Sanitizar el resultado reemplazando caracteres de control que
 *     puedan afectar la estructura del archivo de texto.</li>
 * </ol>
 *
 * <p>Las implementaciones únicamente deben encargarse de definir la lógica de 
 * conversión del valor a texto.</p>
 * 
 * @author vrodriguezr
 * @version 1.0.0 (2026-05-12)
 */
public abstract class AbstractTxtFormatter implements TxtValueFormatter{
    
    /**
     * Formatea un valor y sanitiza el resultado antes de devolverlo.
     *
     * @param value    valor a formatear
     * @param metadata metadata asociada al campo
     * @return representación textual del valor lista para escribirse en el archivo
     */
    @Override
    public String format(Object value, TxtFieldMetadata  metadata) {
        String formatted = applyFormatting(value, metadata);
        return sanitize(formatted);
    }
    
    /**
     * Aplica el formato especifico al valor indicado.
     * 
     * @param value    valor a formatear.
     * @param metadata metadata del campo.
     * @return representación textual del valor.
     */
    protected abstract String applyFormatting(Object value, TxtFieldMetadata metadata);
    
    /**
     * Elimina caracteres de control que podrían alterar la estructura del archivo de texto.
     * 
     * <p>Actualmente reemplaza los caracteres de salto de línea, retorno de carro 
     * y tabulación, una cadena vacía si el valor es {@code null}.</p>
     * 
     * @param value texto a sanitizar.
     * @return 
     */
    protected String sanitize(String value) {
        if (value == null) return "";
        return value.replace('\n', ' ')
                .replace('\r', ' ')
                .replace('\t', ' ');
    }
    
}
