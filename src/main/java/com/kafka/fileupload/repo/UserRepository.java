package com.kafka.fileupload.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kafka.fileupload.entity.User;

public interface UserRepository extends JpaRepository<User, String> {
}
