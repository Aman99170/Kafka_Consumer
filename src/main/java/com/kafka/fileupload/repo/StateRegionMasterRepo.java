package com.kafka.fileupload.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kafka.fileupload.entity.StateRegionMaster;

public interface StateRegionMasterRepo extends JpaRepository<StateRegionMaster, String> {
}
