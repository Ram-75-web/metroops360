package com.metroops360.demo.service;

import com.metroops360.demo.dto.StationResponse;
import com.metroops360.demo.entity.Station;
import com.metroops360.demo.repository.StationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StationService {

    private final StationRepository stationRepository;

    public StationService(StationRepository stationRepository) {
        this.stationRepository = stationRepository;
    }

    @Transactional(readOnly = true)
    public List<StationResponse> getAllStations() {
        return stationRepository.findAll()
                .stream()
                .map(this::toStationResponse)
                .collect(Collectors.toList());
    }

    private StationResponse toStationResponse(Station station) {
        return new StationResponse(
                station.getId(),
                station.getStationCode(),
                station.getStationName()
        );
    }
}
