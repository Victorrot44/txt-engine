package com.victorrot44.txt.engine.helper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import com.victorrot44.txt.engine.TxtHelper;
import com.victorrot44.txt.engine.exception.TxtConfigurationException;
import com.victorrot44.txt.engine.exception.TxtMetadataException;
import com.victorrot44.txt.engine.formatter.TxtMetadataResolver;
import com.victorrot44.txt.engine.fixtures.ClientPojo;
import com.victorrot44.txt.engine.fixtures.PersonRecord;
import com.victorrot44.txt.engine.fixtures.ProductRecord;
import com.victorrot44.txt.engine.fixtures.QuotesPojo;
import com.victorrot44.txt.engine.fixtures.SalesRecord;
import com.victorrot44.txt.engine.model.TxtClassMetadata;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 *
 * @author vrodriguezr
 */
public class TxtHelperTest {
    
    private static final String PERSON_HEADER = "NAME|AGE";
    private static final String PRODUCT_HEADER = "codigo|producto";
    private static final String CLIENT_HEADER = "NOMBRE|EMAIL|TELÉFONO";
    private static final String QUOTES_HEADER = "ID|CLIENT|DATE|STATUS|TOTAL";
    
    private static final String PERSON_LINE = "Víctor|29";
    private static final String CLIENT_LINE = "Ricardo Vega|rvega@gmail.com|722-258-5974";
    private static final String QUOTES_LINE = "1|Ricardo Vega|21-07-2026|PENDIENTE|$2,568.80";
    
    private final LocalDate date = LocalDate.of(2026, 7, 21);
    
    @Nested
    @DisplayName("Cuando se genera el encabezado.")
    class GetHeaderTests {
        
        //  --------------------------------------------------------------------
        //  Positives Cases.
        //  --------------------------------------------------------------------
        
        @Test
        @DisplayName("Debe generar el encabezado con nombre de las propiedades de la clase.")
        void shouldGenerateHeader() {
            String header = TxtHelper.getHeader(PersonRecord.class);
            assertThat(header).isEqualTo(PERSON_HEADER);
        }
        
        @Test
        @DisplayName("Debe de generar el encabezado con los titulos personalizados.")
        void shouldUseCustomTitles() {
            String headers = TxtHelper.getHeader(ProductRecord.class);
            assertThat(headers).isEqualTo(PRODUCT_HEADER);
        }
        
        @Test
        @DisplayName("Debe generar el encabezado con TxtClassMetadata.")
        void shouldGenerateHeaderByMetadata() {
            TxtClassMetadata metadata = TxtMetadataResolver.resolve(PersonRecord.class);
            String header = TxtHelper.getHeader(metadata);
            assertThat(header).isEqualTo(PERSON_HEADER);
        }
        
        @Test
        @DisplayName("Debe generar el encabezado con nombre de las propiedades de la clase y titulos personalizados.")
        void shouldUseCustomTitlesAndProperties() {
            String header = TxtHelper.getHeader(ClientPojo.class);
            assertThat(header).isEqualTo(CLIENT_HEADER);
        }
        
        @Test
        @DisplayName("Debe generar el encabezado respetando el orden de los encabezados.")
        void shouldRespectColumnOrder() {
            String header = TxtHelper.getHeader(QuotesPojo.class);
            assertThat(header).isEqualTo(QUOTES_HEADER);
        }
        
        //  --------------------------------------------------------------------
        //  Negatives Cases.
        //  --------------------------------------------------------------------
        
        @Test
        @DisplayName("Debe de lanzar excepcion cuando no se respete el orden de los encabezados.")
        void shouldThrowExceptionWhenOrderIsDuplicated() {
            assertThatThrownBy(() -> TxtHelper.getHeader(SalesRecord.class))
                    .isInstanceOf(TxtMetadataException.class);
        }
        
    }
    
    @Nested
    @DisplayName("Cuando se genera una linea de texto.")
    class ToLineTests {
        
        //  --------------------------------------------------------------------
        //  Positives Cases.
        //  --------------------------------------------------------------------
        
        @Test
        @DisplayName("Debe convertir un record a una linea de texto.")
        void shouldConvertRecordToLine() {
            PersonRecord person = new PersonRecord("Víctor", 29);
            String line = TxtHelper.toLine(person);
            assertThat(line).isEqualTo(PERSON_LINE);
        }
        
        @Test
        @DisplayName("Debe convertir un pojo a una linea de texto.")
        void shouldConvertPojoToLine() {
            ClientPojo client = new ClientPojo(1L, "Ricardo Vega", "rvega@gmail.com", "722-258-5974");
            String line = TxtHelper.toLine(client);
            assertThat(line).isEqualTo(CLIENT_LINE);
        }
        
        @Test
        @DisplayName("Debe de usar el valor por defecto en caso de que sea nulo.")
        void shouldUseDefaultValueWhenNull() {
            QuotesPojo qoutes = new QuotesPojo(1L, "Ricardo Vega", null, new BigDecimal("2568.80"), date);
            String line = TxtHelper.toLine(qoutes);
            assertThat(line).isEqualTo(QUOTES_LINE);
        }
        
        @Test
        @DisplayName("Debe de formatear el valor de las columnas.")
        void shouldApplyCustomFormatter() {
            QuotesPojo qoutes = new QuotesPojo(1L, "Ricardo Vega", "PENDIENTE", new BigDecimal("2568.80"), date);
            String line = TxtHelper.toLine(qoutes);
            assertThat(line).isEqualTo(QUOTES_LINE);
        }
        
        //  --------------------------------------------------------------------
        //  Negatives Cases.
        //  --------------------------------------------------------------------
        
        @Test
        @DisplayName("Debe lanzar excepción cunado el objeto es null")
        void shouldThrowExcepcionWhenObjectIsNull() {
            assertThatThrownBy(() -> TxtHelper.toLine(null))
                    .isInstanceOf(TxtConfigurationException.class)
                    .hasMessage("object cannot be null");
        }
        
    }
    
}
