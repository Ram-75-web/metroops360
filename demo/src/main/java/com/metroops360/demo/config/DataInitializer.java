package com.metroops360.demo.config;
import com.metroops360.demo.entity.MetroRecord;
import com.metroops360.demo.entity.User;
import com.metroops360.demo.repository.MetroRecordRepository;
import com.metroops360.demo.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.context.annotation.Bean;





import com.metroops360.demo.entity.Station;
import com.metroops360.demo.repository.StationRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner createInitialUser(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            MetroRecordRepository metroRecordRepository,
            StationRepository stationRepository) {

        return args -> {

            // Ensure stations exist
            Station ameerpet = stationRepository.findByStationCode("AMEERPET")
                    .orElseGet(() -> {
                        Station station = new Station();
                        station.setStationCode("AMEERPET");
                        station.setStationName("Ameerpet");
                        return stationRepository.save(station);
                    });

            Station miyapur = stationRepository.findByStationCode("MIYAPUR")
                    .orElseGet(() -> {
                        Station station = new Station();
                        station.setStationCode("MIYAPUR");
                        station.setStationName("Miyapur");
                        return stationRepository.save(station);
                    });

            // Create ADMIN if it does not exist
            if (userRepository.findByUsername("admin").isEmpty()) {
                User user = new User();
                user.setUsername("admin");
                user.setPassword(passwordEncoder.encode("admin123"));
                user.setRole("ADMIN");
                user.setStatus("ACTIVE");
                userRepository.save(user);
            }

            // Create OPERATOR1 (Ameerpet) if it does not exist
            if (userRepository.findByUsername("operator1").isEmpty()) {
                User operator = new User();
                operator.setUsername("operator1");
                operator.setPassword(passwordEncoder.encode("operator123"));
                operator.setRole("OPERATOR");
                operator.setStatus("ACTIVE");
                operator.setStationCode("AMEERPET");

                userRepository.save(operator);
            }

            // Create OPERATOR2 (Miyapur) if it does not exist
            if (userRepository.findByUsername("operator2").isEmpty()) {
                User operator2 = new User();
                operator2.setUsername("operator2");
                operator2.setPassword(passwordEncoder.encode("operator123"));
                operator2.setRole("OPERATOR");
                operator2.setStatus("ACTIVE");
                operator2.setStationCode("MIYAPUR");

                userRepository.save(operator2);
            }

            // Create sample records only when the table is empty
            if (metroRecordRepository.count() == 0) {
                MetroRecord record1 = new MetroRecord();
                record1.setRecordName("Ameerpet platform inspection");
                record1.setStationCode("AMEERPET");
                record1.setStation(ameerpet);
                metroRecordRepository.save(record1);

                MetroRecord record2 = new MetroRecord();
                record2.setRecordName("Miyapur platform inspection");
                record2.setStationCode("MIYAPUR");
                record2.setStation(miyapur);
                metroRecordRepository.save(record2);
            }
        };
    }
}
