package com.mycompany.partnerorganizationservice.mapper;


public final class MapperUtils {

    /** Trims text; an empty value becomes null, so the database never holds "   ". */
    public static String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
