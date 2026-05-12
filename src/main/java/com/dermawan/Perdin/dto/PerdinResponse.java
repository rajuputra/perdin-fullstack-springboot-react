package com.dermawan.Perdin.dto;

import com.dermawan.Perdin.entity.PerdinStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class PerdinResponse {
    private Long id;
    private String username;
    private String purpose;
    private LocalDate startDate;
    private LocalDate endDate;
    private String originCityName;
    private String destinationCityName;
    private Integer duration;
    private PerdinStatus status;
    private BigDecimal dailyAllowance;
    private String currency;
    private BigDecimal totalAllowance;
    private Double distance;
}
