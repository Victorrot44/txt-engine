package com.victorrot44.txt.engine.fixtures;

import com.victorrot44.txt.engine.annotation.TxtColumn;
import com.victorrot44.txt.engine.annotation.TxtConfig;

/**
 *
 * @author vrodriguezr
 */
@TxtConfig
public record ProductRecord(
        @TxtColumn(title = "codigo")
        Long id,
        @TxtColumn(title = "producto")
        String product
) {

}
