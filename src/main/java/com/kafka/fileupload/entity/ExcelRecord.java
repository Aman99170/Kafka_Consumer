package com.kafka.fileupload.entity;

import lombok.Data;

@Data
public class ExcelRecord {
	private String pan;
    private String state;
    private String region;
    private String name;
    
    public ExcelRecord(String pan2, String state, String region, String name) {
		this.pan = pan2;
		this.state = state;
		this.region = region;
		this.name = name;
	}
}
