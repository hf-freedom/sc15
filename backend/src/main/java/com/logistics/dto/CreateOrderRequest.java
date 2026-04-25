package com.logistics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {
    @NotBlank(message = "寄件人姓名不能为空")
    private String senderName;
    
    @NotBlank(message = "寄件人电话不能为空")
    private String senderPhone;
    
    @NotBlank(message = "寄件地址不能为空")
    private String senderAddress;
    
    @NotBlank(message = "寄件区域不能为空")
    private String senderArea;
    
    @NotBlank(message = "收件人姓名不能为空")
    private String receiverName;
    
    @NotBlank(message = "收件人电话不能为空")
    private String receiverPhone;
    
    @NotBlank(message = "收件地址不能为空")
    private String receiverAddress;
    
    @NotBlank(message = "收件区域不能为空")
    private String receiverArea;
    
    @NotNull(message = "重量不能为空")
    private BigDecimal weight;
    
    private BigDecimal volume = BigDecimal.ZERO;
    
    private Boolean urgent = false;
    
    private Boolean insured = false;
    
    private BigDecimal insuredAmount = BigDecimal.ZERO;
    
    private String description;
}
