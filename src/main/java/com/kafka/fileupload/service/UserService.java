package com.kafka.fileupload.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.kafka.fileupload.entity.ExcelRecord;
import com.kafka.fileupload.entity.StateRegionMaster;
import com.kafka.fileupload.entity.User;
import com.kafka.fileupload.entity.UserError;
import com.kafka.fileupload.repo.JobStatusRepo;
import com.kafka.fileupload.repo.UserErrorRepo;
import com.kafka.fileupload.repo.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class UserService {

    private final UserRepository repo;
    private final UserErrorRepo userErrorRepo;
    private final JobStatusRepo jobStatusRepo;

    public UserService(UserRepository repo,UserErrorRepo userErrorRepo,JobStatusRepo jobStatusRepo) { this.repo = repo; this.userErrorRepo = userErrorRepo;this.jobStatusRepo = jobStatusRepo; }

    @Transactional
    public void upsertBatch(List<ExcelRecord> rows,Set<String> cacheMaster,Set<String> cacheState ,Set<String> cacheRegion,String jobId) {
        List<String> pans = rows.stream().map(ExcelRecord::getPan).collect(Collectors.toList());
        // Find existing users for this batch
        List<User> existing = repo.findAllById(pans);
        Map<String, User> existingMap = existing.stream().collect(Collectors.toMap(User::getPan, Function.identity()));
 
        List<User> toSave = new ArrayList<>();
        List<UserError> toSaveInError = new ArrayList<>();

        for (ExcelRecord r : rows) {
        	boolean isCorrectState = checkCorrectState(r,cacheState);
        	boolean isCorrectRegion =checkCorrectRegion(r,cacheRegion);
        	boolean isCorrectStateRegion =checkCorrectStateRegionMapping(r,cacheMaster);
        	String errorMsg ="";
        	if(isCorrectState==false) {
        		errorMsg +="Incorrect State";
        	}
        	if(isCorrectRegion==false) {
        		errorMsg +="Incorrect Region";
        	}
        	if(isCorrectState==true && isCorrectRegion==true && isCorrectStateRegion==false) {
        		errorMsg +="Incorrect State Region Mapping";
        	}
        	if(errorMsg.equals("")) {
            User u = existingMap.get(r.getPan());
            if (u == null) {
                u = new User(r.getPan(), r.getState(), r.getRegion(), r.getName());
            } else {
                u.setState(r.getState());
                u.setRegion(r.getRegion());
                u.setName(r.getName());
            }
            toSave.add(u);
        	}else {
        		UserError u = new UserError(r.getPan(), r.getState(), r.getRegion(), r.getName(),errorMsg,jobId);
        		toSaveInError.add(u);
        	}
        }
        userErrorRepo.saveAll(toSaveInError);
        repo.saveAll(toSave);
        jobStatusRepo.updateCount(toSaveInError.size(),toSave.size(),jobId);
        repo.flush();
    }

	private boolean checkCorrectRegion(ExcelRecord r, Set<String> cacheRegion) {
		String region = r.getRegion();
		if(cacheRegion.contains(region)) {
			return true;
		}
		return false;
	}

	private boolean checkCorrectState(ExcelRecord r, Set<String> cacheState) {
		String state = r.getState();
		if(cacheState.contains(state)) {
			return true;
		}
		return false;
	}

	private boolean checkCorrectStateRegionMapping(ExcelRecord r,Set<String> cacheSet) {
		String state = r.getState();
		String region = r.getRegion();
		if(cacheSet.contains(state +"|" + region)) {
			return true;
		}
		return false;
	}
}

