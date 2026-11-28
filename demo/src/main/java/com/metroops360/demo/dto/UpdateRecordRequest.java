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
public class UpdateRecordRequest {

    @NotBlank(message = "Record name is required")
    @Size(min = 3, max = 100, message = "Record name must be between 3 and 100 characters")
    private String recordName;
}
