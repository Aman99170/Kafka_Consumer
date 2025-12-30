package com.kafka.fileupload.entity;

import java.util.List;
import java.util.UUID;

import org.springframework.data.util.Pair;

import lombok.Data;


@Data
public class BatchMessage {
	private Pair<String,String> batchId;
    private List<ExcelRecord> rows;

    public BatchMessage() {}
    public BatchMessage(List<ExcelRecord> rows) {
    	Pair<String,String> pair = Pair.of(UUID.randomUUID().toString(), UUID.randomUUID().toString());
        this.batchId = pair;
        this.rows = rows;
    }
    // getters/setters
}
