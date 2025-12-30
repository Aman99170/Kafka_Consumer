package com.kafka.fileupload.service;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MasterLookupService {

    private final RedisTemplate<String, Object> redisTemplate;

    public Set<String> getMasters(String jobId) {

        String key = "job:" + jobId + ":masters";

        Object list = (List<String>) redisTemplate.opsForValue().get(key);
        
        if (list == null) {
            return Collections.emptySet();
        }

        return new HashSet<>((List<String>) list);
    }
    
    public Set<String> getState(String jobId) {

        String key = "job:" + jobId + ":state";

        Object list = (List<String>) redisTemplate.opsForValue().get(key);
        
        if (list == null) {
            return Collections.emptySet();   
        }

        return new HashSet<>((List<String>) list);
    }
    
    public Set<String> getRegion(String jobId) {

        String key = "job:" + jobId + ":region";

        Object list = (List<String>) redisTemplate.opsForValue().get(key);
        
        if (list == null) {
            return Collections.emptySet();
        }

        return new HashSet<>((List<String>) list);
    }
}

