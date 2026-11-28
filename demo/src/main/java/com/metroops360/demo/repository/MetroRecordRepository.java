package com.metroops360.demo.repository;

import com.metroops360.demo.entity.MetroRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MetroRecordRepository extends JpaRepository<MetroRecord, Long>, JpaSpecificationExecutor<MetroRecord> {
}
