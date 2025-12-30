package com.kafka.fileupload.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "state_region_master")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StateRegionMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "state_name", nullable = false, length = 100)
    private String stateName;

    @Column(name = "region", nullable = false, length = 50)
    private String region;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        if (this.isActive == null) {
            this.isActive = true;
        }
    }
    
    public StateRegionMaster(String statename,String region){
    	this.stateName = statename;
    	this.region = region;
    }
    
}

