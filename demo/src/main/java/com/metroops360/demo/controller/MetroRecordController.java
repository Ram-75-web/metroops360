package com.metroops360.demo.controller;

import com.metroops360.demo.dto.CreateRecordRequest;
import com.metroops360.demo.dto.MetroRecordResponse;
import com.metroops360.demo.dto.PagedResponse;
import com.metroops360.demo.dto.UpdateRecordRequest;
import com.metroops360.demo.service.MetroRecordService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/records")
public class MetroRecordController {

    private final MetroRecordService metroRecordService;

    public MetroRecordController(MetroRecordService metroRecordService) {
        this.metroRecordService = metroRecordService;
    }

    @GetMapping
    public PagedResponse<MetroRecordResponse> getRecords(
            @RequestParam(required = false) String recordName,
            @RequestParam(required = false) String stationCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        return metroRecordService.searchRecords(
                recordName,
                stationCode,
                page,
                size,
                sortBy,
                sortDir
        );
    }

    @GetMapping("/all")
    public List<MetroRecordResponse> getAllRecords() {
        return metroRecordService.getAllRecords();
    }

    @GetMapping("/{id}")
    public MetroRecordResponse getRecordById(@PathVariable Long id) {
        return metroRecordService.getRecordById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public MetroRecordResponse createRecord(
            @Valid @RequestBody CreateRecordRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return metroRecordService.createRecord(request, userDetails.getUsername());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public MetroRecordResponse updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRecordRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return metroRecordService.updateRecord(
                id, request, userDetails.getUsername());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRecord(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        metroRecordService.deleteRecord(
                id, userDetails.getUsername());
    }
}
