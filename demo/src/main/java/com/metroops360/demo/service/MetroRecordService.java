package com.metroops360.demo.service;

import com.metroops360.demo.dto.CreateRecordRequest;
import com.metroops360.demo.dto.MetroRecordResponse;
import com.metroops360.demo.dto.PagedResponse;
import com.metroops360.demo.dto.UpdateRecordRequest;
import com.metroops360.demo.entity.MetroRecord;
import com.metroops360.demo.entity.Station;
import com.metroops360.demo.entity.User;
import com.metroops360.demo.repository.MetroRecordRepository;
import com.metroops360.demo.repository.MetroRecordSpecification;
import com.metroops360.demo.repository.StationRepository;
import com.metroops360.demo.repository.UserRepository;
import org.springframework.data.jpa.domain.Specification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MetroRecordService {

    private static final Logger log = LoggerFactory.getLogger(MetroRecordService.class);

    private final MetroRecordRepository metroRecordRepository;
    private final UserRepository userRepository;
    private final StationRepository stationRepository;

    public MetroRecordService(
            MetroRecordRepository metroRecordRepository,
            UserRepository userRepository,
            StationRepository stationRepository) {
        this.metroRecordRepository = metroRecordRepository;
        this.userRepository = userRepository;
        this.stationRepository = stationRepository;
    }

    @Transactional(readOnly = true)
    public MetroRecordResponse getRecordById(Long id) {
        MetroRecord record = metroRecordRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Record not found with id: " + id
                ));

        return toMetroRecordResponse(record);
    }

    @Transactional(readOnly = true)
    public List<MetroRecordResponse> getAllRecords() {
        return metroRecordRepository.findAll()
                .stream()
                .map(this::toMetroRecordResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PagedResponse<MetroRecordResponse> searchRecords(
            String recordName,
            String stationCode,
            int pageNo,
            int pageSize,
            String sortBy,
            String sortDir) {

        int validPageNo = Math.max(pageNo, 0);
        int validPageSize = (pageSize < 1) ? 10 : Math.min(pageSize, 100);

        String validSortBy = "id";
        if ("recordName".equalsIgnoreCase(sortBy)) {
            validSortBy = "recordName";
        } else if ("stationCode".equalsIgnoreCase(sortBy)) {
            validSortBy = "stationCode";
        }

        Sort sort = "desc".equalsIgnoreCase(sortDir)
                ? Sort.by(validSortBy).descending()
                : Sort.by(validSortBy).ascending();

        Pageable pageable = PageRequest.of(validPageNo, validPageSize, sort);

        String cleanRecordName = (recordName != null && !recordName.trim().isEmpty())
                ? recordName.trim()
                : null;

        String cleanStationCode = (stationCode != null && !stationCode.trim().isEmpty())
                ? stationCode.trim()
                : null;

        Specification<MetroRecord> spec = MetroRecordSpecification.filter(cleanRecordName, cleanStationCode);
        Page<MetroRecord> page = metroRecordRepository.findAll(spec, pageable);

        List<MetroRecordResponse> content = page.getContent()
                .stream()
                .map(this::toMetroRecordResponse)
                .collect(Collectors.toList());

        return new PagedResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast(),
                page.isFirst()
        );
    }

    @Transactional
    public MetroRecordResponse createRecord(CreateRecordRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AccessDeniedException("Authenticated user not found"));

        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());
        boolean sameStation = user.getStationCode() != null
                && user.getStationCode().equalsIgnoreCase(request.getStationCode());

        if (!isAdmin && !sameStation) {
            throw new AccessDeniedException(
                    "You cannot create records for another station. Assigned station: " + user.getStationCode());
        }

        Station station = stationRepository.findByStationCode(request.getStationCode())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Station not found: " + request.getStationCode()
                ));

        MetroRecord record = new MetroRecord();
        record.setRecordName(request.getRecordName().trim());
        record.setStationCode(station.getStationCode());
        record.setStation(station);

        MetroRecord saved = metroRecordRepository.save(record);
        log.info("Metro record created with id: {} by user: {}", saved.getId(), username);
        return toMetroRecordResponse(saved);
    }

    @Transactional
    public MetroRecordResponse createRecord(CreateRecordRequest request) {
        Station station = stationRepository.findByStationCode(request.getStationCode())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Station not found: " + request.getStationCode()
                ));

        MetroRecord record = new MetroRecord();
        record.setRecordName(request.getRecordName().trim());
        record.setStationCode(station.getStationCode());
        record.setStation(station);

        MetroRecord saved = metroRecordRepository.save(record);
        return toMetroRecordResponse(saved);
    }

    @Transactional
    public MetroRecordResponse updateRecord(
            Long recordId,
            UpdateRecordRequest request,
            String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new AccessDeniedException("Authenticated user not found"));

        MetroRecord record = metroRecordRepository.findById(recordId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Record not found with id: " + recordId));

        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());

        boolean sameStation = user.getStationCode() != null
                && record.getStationCode() != null
                && user.getStationCode().equalsIgnoreCase(record.getStationCode());

        if (!isAdmin && !sameStation) {
            throw new AccessDeniedException("You cannot update records belonging to another station");
        }

        record.setRecordName(request.getRecordName().trim());

        MetroRecord savedRecord = metroRecordRepository.save(record);
        log.info("Metro record updated with id: {} by user: {}", savedRecord.getId(), username);
        return toMetroRecordResponse(savedRecord);
    }

    @Transactional
    public void deleteRecord(Long recordId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new AccessDeniedException("Authenticated user not found"));

        MetroRecord record = metroRecordRepository.findById(recordId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Record not found with id: " + recordId));

        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());

        boolean sameStation = user.getStationCode() != null
                && record.getStationCode() != null
                && user.getStationCode().equalsIgnoreCase(record.getStationCode());

        if (!isAdmin && !sameStation) {
            throw new AccessDeniedException("You cannot delete records belonging to another station");
        }

        metroRecordRepository.delete(record);
        log.info("Metro record deleted with id: {} by user: {}", recordId, username);
    }

    private MetroRecordResponse toMetroRecordResponse(MetroRecord record) {
        MetroRecordResponse response = new MetroRecordResponse();
        response.setId(record.getId());
        response.setRecordName(record.getRecordName());
        response.setStationCode(record.getStationCode());

        if (record.getStation() != null) {
            response.setStationName(record.getStation().getStationName());
        }

        return response;
    }
}
