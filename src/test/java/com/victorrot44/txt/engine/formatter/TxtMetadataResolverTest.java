package com.victorrot44.txt.engine.formatter;

import com.victorrot44.txt.engine.exception.TxtMetadataException;
import com.victorrot44.txt.engine.fixtures.ClientPojo;
import com.victorrot44.txt.engine.fixtures.EmptyRecord;
import com.victorrot44.txt.engine.fixtures.NegativeOrderRecord;
import com.victorrot44.txt.engine.fixtures.PersonRecord;
import com.victorrot44.txt.engine.fixtures.PhoneFormatter;
import com.victorrot44.txt.engine.fixtures.ProductRecord;
import com.victorrot44.txt.engine.fixtures.QuotesPojo;
import com.victorrot44.txt.engine.fixtures.SalesRecord;
import com.victorrot44.txt.engine.model.TxtClassMetadata;
import com.victorrot44.txt.engine.model.TxtFieldMetadata;
import java.nio.charset.StandardCharsets;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

/**
 *
 * @author vrodriguezr
 */
public class TxtMetadataResolverTest {
    
    @Nested
    @DisplayName("Cuando se resuelve la metadata de una clase.")
    class ResolveTests {
        
        //  --------------------------------------------------------------------
        //  Positives Cases.
        //  --------------------------------------------------------------------
        
        @Test
        @DisplayName("Debe resolver correctamente la metadata de un record.")
        void shouldResolveRecordMetadata() {
            TxtClassMetadata metadata = TxtMetadataResolver.resolve(PersonRecord.class);
            assertThat(metadata.separator()).isEqualTo('|');
            assertThat(metadata.showHeader()).isTrue();
            assertThat(metadata.charset()).isEqualTo(StandardCharsets.UTF_8);
            assertThat(metadata.lineSeparator()).isEqualTo(System.lineSeparator());
            assertThat(metadata.fields()).hasSize(2);
        }
        
        @Test
        @DisplayName("Debe resolver correctamente la metadata de un POJO.")
        void shouldResolvePojoMetadata() {
            TxtClassMetadata metadata = TxtMetadataResolver.resolve(QuotesPojo.class);
            assertThat(metadata.separator()).isEqualTo('|');
            assertThat(metadata.showHeader()).isTrue();
            assertThat(metadata.charset()).isEqualTo(StandardCharsets.UTF_8);
            assertThat(metadata.lineSeparator()).isEqualTo(System.lineSeparator());
            assertThat(metadata.fields()).hasSize(5);
        }
        
        @Test
        @DisplayName("Debe utilizar titulos personalizados.")
        void shouldUseCustomTitles() {
            TxtClassMetadata metadata = TxtMetadataResolver.resolve(ProductRecord.class);
            assertThat(metadata.fields())
                    .extracting(TxtFieldMetadata::header)
                    .contains("codigo", "producto");
        }
        
        @Test
        @DisplayName("Debe utilizar el nombre del atributo cuando el titulo esta vacio.")
        void shouldUseNameAttribute() {
            TxtClassMetadata metadata = TxtMetadataResolver.resolve(PersonRecord.class);
            assertThat(metadata.fields())
                    .extracting(TxtFieldMetadata::header)
                    .contains("NAME", "AGE");
        }
        
    }
    
    @Nested
    @DisplayName("Cuando la configuración es inválida.")
    class InvalidConfigurationTests {
        
        //  --------------------------------------------------------------------
        //  Positives Cases.
        //  --------------------------------------------------------------------
        
        @Test
        @DisplayName("Debe de respetar el orden.")
        void shouldRespectOrder() {
            TxtClassMetadata metadata = TxtMetadataResolver.resolve(QuotesPojo.class);
            assertThat(metadata.fields())
                    .extracting(TxtFieldMetadata::fieldName)
                    .containsExactly("id", "client", "createdAt", "status", "total");
        }
        
        @Test
        @DisplayName("Debe resolver el patrón configurado.")
        void shouldResolverPattern() {
            TxtClassMetadata metadata = TxtMetadataResolver.resolve(QuotesPojo.class);
            assertThat(metadata.fields())
                    .extracting(TxtFieldMetadata::pattern)
                    .containsExactly("", "", "dd-MM-yyyy", "", "$#,###,###.00");
        }
        
        @Test
        @DisplayName("Debe resolver el patrón configurado.")
        void shouldResolverDefaultValue() {
            TxtClassMetadata metadata = TxtMetadataResolver.resolve(QuotesPojo.class);
            assertThat(metadata.fields())
                    .extracting(TxtFieldMetadata::defaultValue)
                    .containsExactly("", "", "", "PENDIENTE", "");
        }
        
        @Test
        @DisplayName("Debe resolver el formateador configurado.")
        void shouldInstanceFormatter() {
            TxtClassMetadata metadata = TxtMetadataResolver.resolve(ClientPojo.class);
            assertThat(metadata.fields().get(3).formatter())
                    .isInstanceOf(PhoneFormatter.class);
        }
        
        //  --------------------------------------------------------------------
        //  Negatives Cases.
        //  --------------------------------------------------------------------
        
        @Test
        @DisplayName("Debe de lanzar excepcion cuando el orden de los encabezados se duplica.")
        void shouldThrowExceptionWhenOrderIsDuplicated() {
            assertThatThrownBy(() -> TxtMetadataResolver.resolve(SalesRecord.class))
                    .isInstanceOf(TxtMetadataException.class)
                    .hasMessageContaining("Duplicate order");
        }
        
        @Test
        @DisplayName("Debe de lanzar excepcion cuando el orden es negativo.")
        void shouldThrowExceptionWhenOrderIsNegative() {
            assertThatThrownBy(() -> TxtMetadataResolver.resolve(NegativeOrderRecord.class))
                    .isInstanceOf(TxtMetadataException.class)
                    .hasMessageContaining("Negative order");
        }
        
        @Test
        @DisplayName("Debe de lanzar excepcion cuando el objecto con cuenta con la anotación TxtColumn.")
        void shouldThrowExceptionWhenNotExistTxtColumn() {
            assertThatThrownBy(() -> TxtMetadataResolver.resolve(EmptyRecord.class))
                    .isInstanceOf(TxtMetadataException.class);
        }
        
    }
    
    @Nested
    @DisplayName("Cuando se utiliza la caché")
    class CacheTests {
        
        //  --------------------------------------------------------------------
        //  Positives Cases.
        //  --------------------------------------------------------------------
        
        @Test
        @DisplayName("Debe de proporcionar la misma instancia.")
        void shouldReturnSameInstance() {
            TxtClassMetadata first = TxtMetadataResolver.resolve(PersonRecord.class);
            TxtClassMetadata second = TxtMetadataResolver.resolve(PersonRecord.class);
            assertThat(first).isSameAs(second);
        }
        
        @Test
        @DisplayName("Debe de se diferentes instancias.")
        void shouldReturnSameDifferentInstance() {
            TxtClassMetadata first = TxtMetadataResolver.resolve(PersonRecord.class);
            TxtClassMetadata second = TxtMetadataResolver.resolve(ProductRecord.class);
            assertThat(first).isNotSameAs(second);
        }
        
    }
    
}
