package com.kafka.fileupload.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kafka.fileupload.entity.Jobstatus;

import jakarta.transaction.Transactional;

public interface JobStatusRepo extends JpaRepository<Jobstatus, String> {
	@Modifying
	@Transactional
	@Query("UPDATE Jobstatus SET status = :status where id =:id")
	void updateStatus(@Param("id") String id,@Param("status") String status);

	@Modifying
	@Transactional
	@Query("UPDATE Jobstatus SET failureCount = failureCount+:failureCount,successCount = successCount+:successCount where id =:jobId")
	void updateCount(@Param("failureCount") int failureCount,@Param("successCount") int successCount, @Param("jobId") String jobId);

	@Query("select case when successCount+failureCount = totalRecords then true else false end status from Jobstatus where id=:jobId")
	Boolean findTotalCount(@Param("jobId") String jobId);
}

