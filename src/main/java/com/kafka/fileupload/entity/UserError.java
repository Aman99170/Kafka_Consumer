package com.kafka.fileupload.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users_error")
@Data
@NoArgsConstructor   // ✅ REQUIRED
@AllArgsConstructor
public class UserError {
	@Id
    private String pan;
    private String state;
    private String region;
    private String name;
    private String errorMsg;
    private String jobId;
}
