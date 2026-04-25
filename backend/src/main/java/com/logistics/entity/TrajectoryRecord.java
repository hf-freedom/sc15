package com.logistics.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrajectoryRecord {
    private String id;
    private String orderId;
    private Integer sequence;
    private TrajectoryType type;
    private String location;
    private String siteId;
    private String description;
    private LocalDateTime time;
    private String operator;

    public enum TrajectoryType {
        ORDER_PLACED,
        COURIER_ASSIGNED,
        WAITING_PICKUP,
        PICKED_UP,
        IN_TRANSIT,
        ARRIVED_AT_STATION,
        OUT_FOR_DELIVERY,
        SIGNED,
        DELIVERY_FAILED,
        CANCELLED,
        RETURNED
    }
}
