package com.kafka.fileupload.service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.kafka.fileupload.entity.BatchMessage;
import com.kafka.fileupload.entity.Jobstatus;
import com.kafka.fileupload.entity.StateRegionMaster;
import com.kafka.fileupload.repo.JobStatusRepo;

@Service
public class ExcelChunkConsumer {

    private final UserService userService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final Gson gson = new Gson();

    @Value("${app.topic.name}")
    private String topic;
    
    @Autowired
    private JobStatusRepo jobStatusRepo;
    
    @Autowired
    private MasterCacheService masterCacheService;
    
    @Autowired
    private MasterLookupService masterLookupService;

    public ExcelChunkConsumer(UserService userService,RedisTemplate<String, Object> redisTemplate) {
        this.userService = userService;
        this.redisTemplate= redisTemplate;
    }

    @KafkaListener(topics = "${app.topic.name}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(ConsumerRecord<String, String> record) {
        try {
            String payload = record.value();
            System.out.println(payload);
            BatchMessage batch = gson.fromJson(payload, BatchMessage.class);
            if (batch == null || batch.getRows() == null || batch.getRows().isEmpty()) return;
            Optional<Jobstatus> jobid = jobStatusRepo.findById(batch.getBatchId().getSecond());
            Set<String> cacheMaster = new HashSet<>();
            Set<String> cacheState = new HashSet<>();
            Set<String> cacheRegion = new HashSet<>();
            if(jobid.isPresent()) {
            	jobStatusRepo.updateStatus(batch.getBatchId().getSecond(),"RUNNING");
            	if(masterLookupService.getMasters(batch.getBatchId().getSecond()).size()==0) {
        			System.out.println("Calling cache for first time");
            		masterCacheService.cacheMasters(batch.getBatchId().getSecond());
            		cacheMaster = masterLookupService.getMasters(batch.getBatchId().getSecond());
            		cacheState = masterLookupService.getState(batch.getBatchId().getSecond());
            		cacheRegion = masterLookupService.getRegion(batch.getBatchId().getSecond());
            	}else {
            		cacheMaster = masterLookupService.getMasters(batch.getBatchId().getSecond());
            		System.out.println("size of cacheMaster"+cacheMaster.size());
            		cacheState = masterLookupService.getState(batch.getBatchId().getSecond());
            		cacheRegion = masterLookupService.getRegion(batch.getBatchId().getSecond());
            	}
            	userService.upsertBatch(batch.getRows(),cacheMaster,cacheState,cacheRegion,batch.getBatchId().getSecond());
            	Boolean jobCompleteStatus = jobStatusRepo.findTotalCount(batch.getBatchId().getSecond());
            	if(jobCompleteStatus) {
            		jobStatusRepo.updateStatus(batch.getBatchId().getSecond(),"COMPLETED");
            	}
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException(ex);
        }
    }
}

