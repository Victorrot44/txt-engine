package com.victorrot44.txt.engine.fixtures;

import com.victorrot44.txt.engine.annotation.TxtColumn;
import com.victorrot44.txt.engine.annotation.TxtConfig;

/**
 *
 * @author vrodriguezr
 */
@TxtConfig
public record PersonRecord(
        @TxtColumn(order = 1)
        String name,
        @TxtColumn(order = 2)
        Integer age
) {

}
