package com.logistics.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Site {
    private String id;
    private String name;
    private String code;
    private List<String> coverageAreas;
    private String parentHubId;
    private SiteStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum SiteStatus {
        ACTIVE, INACTIVE, MAINTENANCE
    }
}
