package com.metroops360.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateRecordRequest {

    @NotBlank(message = "Record name is required")
    @Size(min = 3, max = 100, message = "Record name must be between 3 and 100 characters")
    private String recordName;

    @NotBlank(message = "Station code is required")
    @Size(min = 2, max = 20, message = "Station code must be between 2 and 20 characters")
    private String stationCode;
}