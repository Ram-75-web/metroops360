package com.metroops360.demo.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetroRecordResponse {
    private Long id;
    private String recordName;
    private String stationCode;
    private String stationName;
}