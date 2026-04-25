package com.logistics.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Courier {
    private String id;
    private String name;
    private String phone;
    private String siteId;
    private List<String> assignedAreas;
    private Shift shift;
    private Integer maxTasks;
    private Integer currentTasks;
    private CourierStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum Shift {
        MORNING, AFTERNOON, EVENING, ALL_DAY
    }

    public enum CourierStatus {
        ACTIVE, OFF_DUTY, LEAVE
    }

    public boolean canAcceptTask() {
        return status == CourierStatus.ACTIVE && currentTasks < maxTasks;
    }
}
