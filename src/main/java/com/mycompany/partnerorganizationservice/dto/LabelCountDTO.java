package com.mycompany.partnerorganizationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** One bar of a chart, e.g. { "label": "ONGOING", "count": 12 }. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LabelCountDTO {
    private String label;
    private long count;
}
