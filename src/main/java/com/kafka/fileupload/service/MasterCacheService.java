package com.kafka.fileupload.service;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.kafka.fileupload.entity.StateRegionMaster;
import com.kafka.fileupload.repo.StateRegionMasterRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MasterCacheService {

    private final StateRegionMasterRepo repository;
    private final RedisTemplate<String, Object> redisTemplate;

    public void cacheMasters(String jobId) {
    	
    	List<StateRegionMaster> all = repository.findAll();
    	
    	Set<String> masters = new HashSet<>();
        Set<String> states = new HashSet<>();
        Set<String> regions = new HashSet<>();
        
        for (StateRegionMaster m : all) {
            masters.add(m.getStateName() + "|" + m.getRegion());
            states.add(m.getStateName());
            regions.add(m.getRegion());
        }

        String key = "job:" + jobId + ":masters";
        
        String statekey = "job:" + jobId + ":state";
        
        String regionkey = "job:" + jobId + ":region";

        redisTemplate.opsForValue().set(key, masters, Duration.ofHours(2));
        
        redisTemplate.opsForValue().set(statekey, states, Duration.ofHours(2));
        
        redisTemplate.opsForValue().set(regionkey, regions, Duration.ofHours(2));
    }
}

