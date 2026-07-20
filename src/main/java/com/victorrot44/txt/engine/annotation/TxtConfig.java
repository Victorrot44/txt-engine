package com.victorrot44.txt.engine.annotation;

import com.victorrot44.txt.engine.model.TxtEncoding;
import com.victorrot44.txt.engine.model.TxtLineSeparator;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotación utilizada para definir la configuración general de generación de archivos TXT.
 * 
 * <p>Esta anotación debe aplicarse a nivel de clase o {@code record} para establecer la configuración global utilizada
 * dureante la generación del archivo TXT.</p>
 * 
 * <p>La configuración definida en esta anotación aplica para todas las columnas exportadas 
 * de la entidad.</p>
 * 
 * <h2>Características soportadas</h2>
 * 
 * <ul>
 *  <li>Separador de columnas.</li>
 *  <li>Inclusión de encabezados.</li>
 *  <li>Codificación del archivo.</li>
 *  <li>Separador de líneas.</li>
 * </ul>
 *
 * <p>Esta anotación es opcional.<br/>
 * Cuando no se encuentra presente, el exportador utilizará la configuración predeterminada de la libreria.</p>
 *
 * <pre>{@code
 *  @TxtConfig(
 *      separator='|',
 *      showHeader=true,
 *      encoding=TxtEncoding.UTF_8,
 *      lineSeparator=TxtLineSeparator.SYSTEM
 *  )
 *  public record Customer(
 *      @TxtColumn(order = 1)
 *      String id,
 *      @TxtColumn(order = 2)
 *      String name
 *  ) {}
 *  }</pre>
 * 
 * @author vrodriguezr
 * @version 1.0.0
 * @see com.victorrot44.txt.engine.annotation.TxtColumn
 * @see com.victorrot44.txt.engine.TxtWriter
 * @see com.victorrot44.txt.engine.model.TxtEncoding
 * @see com.victorrot44.txt.engine.model.TxtLineSeparator
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface TxtConfig {
    
    /**
     * Define el carácter separador utilizado entre columnas del archivo TXT.
     * 
     * <p>El valor por defecto es {@code |}</p>
     * 
     * @return carácter separador.
     */
    char separator() default '|';
    /**
     * Indica si el archivo TXT debe incluir una línea de encabezado con los títulos 
     * definidos en {@link TxtColumn#title()}.
     * 
     * <p>Cuando el valor es {@code true}, el exportador generará la cabecera, en 
     * caso contrario, únicamente se exportarán los registros.</p>
     * 
     * @return {@code true} si debe de incluir encabezado, de lo contrario, solo los registros.
     */
    boolean showHeader() default true;
    /**
     * Define la codificación de caracteres utilizada para generar el archivo TXT.
     * 
     * <p>El valor por defecto es {@link TxtEncoding#UTF_8}</p>
     * 
     * @return la codificación de caracteres.
     */
    TxtEncoding encoding() default TxtEncoding.UTF_8;
    /**
     * Define el salto de linea.
     *
     * <p>El valor por defecto es {@link TxtLineSeparator#SYSTEM}.</p>
     *
     * @return el salto de linea.
     */
    TxtLineSeparator lineSeparator() default TxtLineSeparator.SYSTEM;
    
}
