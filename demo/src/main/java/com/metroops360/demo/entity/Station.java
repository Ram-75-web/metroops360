
package com.metroops360.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "stations")
public class Station {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "station_code", nullable = false, unique = true)
    private String stationCode;

    @Column(name = "station_name", nullable = false)
    private String stationName;


    @OneToMany(mappedBy = "station")
    private List<MetroRecord> records = new ArrayList<>();
}
