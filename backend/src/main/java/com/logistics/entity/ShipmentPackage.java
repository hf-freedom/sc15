package com.logistics.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShipmentPackage {
    private String id;
    private String orderId;
    private String packageNo;
    private BigDecimal weight;
    private BigDecimal volume;
    private String description;
    private PackageStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum PackageStatus {
        PENDING,
        PICKED_UP,
        IN_TRANSIT,
        ARRIVED,
        OUT_FOR_DELIVERY,
        SIGNED
    }
}
