package com.logistics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeeCalculateRequest {
    @NotNull(message = "重量不能为空")
    @DecimalMin(value = "0.1", message = "重量必须大于0")
    private BigDecimal weight;
    
    @DecimalMin(value = "0", message = "体积必须大于等于0")
    private BigDecimal volume = BigDecimal.ZERO;
    
    private String senderArea;
    private String receiverArea;
    
    private Boolean urgent = false;
    private Boolean insured = false;
    private BigDecimal insuredAmount = BigDecimal.ZERO;
}
