package com.mycompany.partnerorganizationservice.mapper;

import lombok.experimental.UtilityClass;


@UtilityClass
public class MapperUtils {

    /** Trims text; an empty value becomes null, so the database never holds "   ". */
    public String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
