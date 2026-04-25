package com.logistics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeeCalculateResponse {
    private BigDecimal totalFee;
    private BigDecimal weightFee;
    private BigDecimal distanceFee;
    private BigDecimal urgentFee;
    private BigDecimal insuredFee;
    private String message;
}
