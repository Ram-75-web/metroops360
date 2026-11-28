package com.metroops360.demo.repository;

import com.metroops360.demo.entity.MetroRecord;
import com.metroops360.demo.entity.Station;
import org.springframework.data.domain.Example;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StationRepository  extends JpaRepository<Station, Long> {
    Optional<Station> findByStationCode(String stationCode);
}
