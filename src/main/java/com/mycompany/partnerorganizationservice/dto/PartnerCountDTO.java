package com.mycompany.partnerorganizationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** One partner and how many active projects it works on. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartnerCountDTO {
    private Long partnerId;
    private String partnerName;
    private long count;
}
