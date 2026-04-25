package com.logistics.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransitNode {
    private String id;
    private String orderId;
    private Integer sequence;
    private String siteId;
    private String siteName;
    private NodeType nodeType;
    private NodeStatus status;
    private LocalDateTime estimatedArrivalTime;
    private LocalDateTime actualArrivalTime;
    private LocalDateTime departureTime;
    private String remark;

    public enum NodeType {
        SENDER_SITE,
        TRANSIT_HUB,
        RECEIVER_SITE
    }

    public enum NodeStatus {
        PENDING,
        ARRIVED,
        DEPARTED,
        COMPLETED
    }
}
