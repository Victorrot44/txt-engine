package com.victorrot44.txt.engine.fixtures;

import com.victorrot44.txt.engine.formatter.TxtValueFormatter;
import com.victorrot44.txt.engine.model.TxtFieldMetadata;
import java.util.Objects;

/**
 *
 * @author vrodriguezr
 */
public class PhoneFormatter implements TxtValueFormatter {

    private static final String PATTERN = "^(\\d{3})-(\\d{3})-(\\d{4})$";
    
    @Override
    public String format(Object value, TxtFieldMetadata metadata) {
        String str = Objects.toString(value, "");
        if (str.isBlank() || str.matches("\\d{10}"))
            return "";
        if (str.matches(PATTERN))
            return str;
        return str.replaceFirst(PATTERN, "$1 $2 $3");
    }
    
}
