package com.victorrot44.txt.engine.formatter;

import com.victorrot44.txt.engine.annotation.TxtColumn;
import com.victorrot44.txt.engine.model.TxtFieldMetadata;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementación por defecto y multipropósito para el formateo de valores de texto.
 * 
 * <p>Esta clase evalúa en timepo de ejecución el tipo dinámico del objecto mediante 
 * <i>Pattern Matching para switch</i> y aplica la estrategia de conversión adeacuada 
 * para fechas clásicas, la API de tiempo moderna (JSR-310), números y cadenas generales.</p>
 * 
 * <p>Incorpora un mecanismo de cache thread-safe para las instancias de {@link DateTimeFormatter} 
 * con el fin de evitar la sobrecarga por la creación repetida de patrones de formato idénticos.</p>
 * 
 * @author vrodriguezr
 * @version 1.0.0 (2026-05-12)
 * @since  21 (requerido por el uso de Pattern Matching en bloques switch)
 * @see AbstractTxtFormatter
 * @see TxtFieldMetadata 
 */
public class DefaultTxtFormatter extends AbstractTxtFormatter {
    
    /**
     * Caché global e hilo-seguro encargado de almacenar y reutilizar los formateadores
     * de la API de tiempo moderna basados en patrones de texto.
     */
    private static final Map<String, DateTimeFormatter> DATE_TIME_FORMATTERS_CACHE = new ConcurrentHashMap<>();
    /**
     * Caché global e hilo-seguro encargado de almacenar y reutilizar los formateadores 
     * de la API de fecha moderna basados en patrones de texto.
     */
    private static final Map<String,  ThreadLocal<SimpleDateFormat>> SIMPLE_DATE_FORMATTERS_CACHE = new ConcurrentHashMap<>();
    /**
     * Caché global e hilo-seguro encargado de almacenar y reutilizar los formateadores 
     * de la API de numero moderna basados en patrones de texto.
     */
    private static final Map<String, ThreadLocal<DecimalFormat>> DECIMAL_FORMATTERS_CACHE = new ConcurrentHashMap<>();
    /**
     * Formato por defecto de la fecha y hora.
     * por default es yyyy-MM-dd HH:mm:ss
     */
    private static final String DEFAULT_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";
    
    /**
     * Evalúa el tipo de objecto recibido y delega el formateo según su naturaleza.
     * 
     * <p>Si el valor es {@code null}, se retorna de manera inmediata el valor por 
     * defecto configurado en los metadatos de la columna ({@link TxtColumn#defaultValue()}).</p>
     * 
     * @param value    El objecto extraido del campo cuyo tipo sera evaluado dinamicamente.
     * @param metadata La anotación {@link TxtColumn} que contiene el patron de formateo y 
     *                 el valor por defecto.
     * @return El valor transformado en cadena de texto de acuerdo a su tipo y patrón correspondiente.
     */
    @Override
    protected String applyFormatting(Object value, TxtFieldMetadata metadata) {
        if (value == null) return metadata.defaultValue();
        String pattern = metadata.pattern();
        boolean hasPattern = pattern != null && !pattern.isBlank();
        switch (value) {
            case Date date -> {
                return formatDate(date, hasPattern, pattern);
            }
            case LocalDate date -> {
                return formatLocalDate(date, hasPattern, pattern);
            }
            case LocalDateTime datetime -> {
                return formatLocalDateTime(datetime, hasPattern, pattern);
            }
            case Number number -> {
                return formatNumber(number, hasPattern, pattern);
            }
            default -> {
                return Objects.toString(value);
            }
        }
    }
    
    /**
     * Formatea objetos del tipo tradicional {@link Date}.
     * 
     * @param date       La instancia de fecha a formatear.
     * @param hasPattern Define si se proporciono un patrón de formato válido.
     * @param pattern    El patrón de formato de fecha (ej. {@code "dd/MM/yyyy"})
     * @return El texto formateado mediante {@link SimpleDateFormat} si el patrón existe, 
     *         de lo contrario, la representación en texto nativo del objecto.
     */
    private String formatDate(Date date, boolean hasPattern, String pattern) {
        return hasPattern 
                ? SIMPLE_DATE_FORMATTERS_CACHE.computeIfAbsent(pattern, p -> ThreadLocal.withInitial(() -> new SimpleDateFormat(p))).get().format(date)
                : SIMPLE_DATE_FORMATTERS_CACHE.computeIfAbsent(DEFAULT_DATE_PATTERN, p -> ThreadLocal.withInitial(() -> new SimpleDateFormat(p))).get().format(date);
    }
    
    /**
     * Formatea objetos de la API moderna {@link LocalDate} usando optimización por caché.
     *
     * @param localDate  La instancia de fecha (sin tiempo) a formatear.
     * @param hasPattern Define si se proporcionó un patrón de formato válido.
     * @param pattern    El patrón de formato (ej. {@code "yyyy-MM-dd"}).
     * @return La fecha formateada optimizadamente reutilizando o insertando el patrón en la caché.
     */
    private String formatLocalDate(LocalDate localDate, boolean hasPattern, String pattern) {
        return hasPattern
                ? formatter(pattern).format(localDate)
                : localDate.toString();
    }
    
    /**
     * Formatea objetos de la API moderna {@link LocalDateTime} usando optimización por caché.
     *
     * @param localDateTime La instancia de fecha y tiempo a formatear.
     * @param hasPattern    Define si se proporcionó un patrón de formato válido.
     * @param pattern       El patrón de formato (ej. {@code "yyyy-MM-dd HH:mm:ss"}).
     * @return La fecha y hora formateadas optimizadamente.
     */
    private String formatLocalDateTime(LocalDateTime localDateTime, boolean hasPattern, String pattern) {
        return hasPattern
                ? formatter(pattern).format(localDateTime)
                : localDateTime.toString();
    }
    
    /**
     * Formatea cualquier {@link LocalDate} y {@link LocalDateTime}.
     * 
     * @param pattern el patrón de formato de fecha/hora.
     * @return la fecha formateda mediante {@link DateTimeFormatter} si el patrón existe.
     */
    private static DateTimeFormatter formatter(String pattern) {
        return DATE_TIME_FORMATTERS_CACHE.computeIfAbsent(pattern, DateTimeFormatter::ofPattern);
    }
    
    /**
     * Formatea cualquier subtipo de {@link Number} (Integer, Double, BigDecimal, etc.).
     *
     * @param number     El valor numérico a formatear.
     * @param hasPattern Define si se proporcionó un patrón numérico válido.
     * @param pattern    El patrón de formato numérico (ej. {@code "$#,##0.00"}).
     * @return El número formateado mediante {@link DecimalFormat} si el patrón existe; 
     *         de lo contrario, la representación en cadena del número.
     */
    private String formatNumber(Number number, boolean hasPattern, String pattern) {
        return hasPattern 
                ? DECIMAL_FORMATTERS_CACHE.computeIfAbsent(pattern, p -> ThreadLocal.withInitial(() -> new DecimalFormat(p))).get().format(number)
                : number.toString();
    }
    
}
