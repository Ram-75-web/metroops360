package com.metroops360.demo.repository;

import com.metroops360.demo.entity.MetroRecord;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class MetroRecordSpecification {

    public static Specification<MetroRecord> filter(String recordName, String stationCode) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (recordName != null && !recordName.trim().isEmpty()) {
                predicates.add(cb.like(
                        cb.lower(root.get("recordName")),
                        "%" + recordName.trim().toLowerCase() + "%"
                ));
            }

            if (stationCode != null && !stationCode.trim().isEmpty()) {
                predicates.add(cb.equal(
                        cb.lower(root.get("stationCode")),
                        stationCode.trim().toLowerCase()
                ));
            }

            if (query != null && !Long.class.equals(query.getResultType()) && !long.class.equals(query.getResultType())) {
                root.fetch("station", JoinType.LEFT);
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
