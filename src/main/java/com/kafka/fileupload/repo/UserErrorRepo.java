package com.kafka.fileupload.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kafka.fileupload.entity.UserError;

public interface UserErrorRepo extends JpaRepository<UserError, String> {
}
