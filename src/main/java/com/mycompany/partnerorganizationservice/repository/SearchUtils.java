package com.mycompany.partnerorganizationservice.repository;

public final class SearchUtils {

    /** JPQL for a case-insensitive "contains": lower(column) like :search escape '\' */
    static final String LIKE = " like :search escape '\\'";

    /**
     * "acme" -> "%acme%" for a case-insensitive "contains" search. Returns null for an empty search (= no filter).
     * % and _ typed by the user are escaped, so they are searched for literally instead of acting as wildcards.
     */
    public static String containsPattern(String search) {
        if (search == null || search.isBlank()) {
            return null;
        }
        String escaped = search.trim().toLowerCase()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
