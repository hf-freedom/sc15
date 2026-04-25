package com.logistics.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private String id;
    private String orderNo;
    
    private String senderName;
    private String senderPhone;
    private String senderAddress;
    private String senderArea;
    
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private String receiverArea;
    
    private BigDecimal weight;
    private BigDecimal volume;
    private Boolean urgent;
    private Boolean insured;
    private BigDecimal insuredAmount;
    
    private BigDecimal totalFee;
    private BigDecimal weightFee;
    private BigDecimal distanceFee;
    private BigDecimal urgentFee;
    private BigDecimal insuredFee;
    
    private OrderStatus status;
    private String senderSiteId;
    private String receiverSiteId;
    private String pickupCourierId;
    private String deliveryCourierId;
    
    private List<String> packageIds;
    private List<TransitNode> transitNodes;
    private List<TrajectoryRecord> trajectories;
    
    private String failureReason;
    private FailureAction failureAction;
    
    private LocalDateTime orderTime;
    private LocalDateTime pickupTime;
    private LocalDateTime deliveryTime;
    private LocalDateTime signTime;
    private LocalDateTime cancelTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum OrderStatus {
        PENDING_ASSIGNMENT,
        WAITING_FOR_PICKUP,
        PICKED_UP,
        IN_TRANSIT,
        ARRIVED_AT_DESTINATION,
        WAITING_FOR_DELIVERY,
        OUT_FOR_DELIVERY,
        SIGNED,
        DELIVERY_FAILED,
        CANCELLED,
        RETURNED
    }

    public enum FailureAction {
        REDIRECT,
        RETURN,
        MANUAL
    }
}
