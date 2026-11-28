package com.metroops360.demo.service;

import com.metroops360.demo.dto.CreateRecordRequest;
import com.metroops360.demo.dto.MetroRecordResponse;
import com.metroops360.demo.dto.PagedResponse;
import com.metroops360.demo.dto.UpdateRecordRequest;
import com.metroops360.demo.entity.MetroRecord;
import com.metroops360.demo.entity.Station;
import com.metroops360.demo.entity.User;
import com.metroops360.demo.repository.MetroRecordRepository;
import com.metroops360.demo.repository.StationRepository;
import com.metroops360.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MetroRecordServiceTest {

    @Mock
    private MetroRecordRepository metroRecordRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StationRepository stationRepository;

    @InjectMocks
    private MetroRecordService metroRecordService;

    private User adminUser;
    private User ameerpetOperator;
    private User miyapurOperator;
    private Station ameerpetStation;
    private Station miyapurStation;
    private MetroRecord ameerpetRecord;
    private MetroRecord miyapurRecord;

    @BeforeEach
    void setUp() {
        adminUser = new User();
        adminUser.setId(1L);
        adminUser.setUsername("admin");
        adminUser.setRole("ADMIN");
        adminUser.setStatus("ACTIVE");
        adminUser.setStationCode(null);

        ameerpetOperator = new User();
        ameerpetOperator.setId(2L);
        ameerpetOperator.setUsername("operator1");
        ameerpetOperator.setRole("OPERATOR");
        ameerpetOperator.setStatus("ACTIVE");
        ameerpetOperator.setStationCode("AMEERPET");

        miyapurOperator = new User();
        miyapurOperator.setId(3L);
        miyapurOperator.setUsername("operator2");
        miyapurOperator.setRole("OPERATOR");
        miyapurOperator.setStatus("ACTIVE");
        miyapurOperator.setStationCode("MIYAPUR");

        ameerpetStation = new Station();
        ameerpetStation.setId(1L);
        ameerpetStation.setStationCode("AMEERPET");
        ameerpetStation.setStationName("Ameerpet");

        miyapurStation = new Station();
        miyapurStation.setId(2L);
        miyapurStation.setStationCode("MIYAPUR");
        miyapurStation.setStationName("Miyapur");

        ameerpetRecord = new MetroRecord();
        ameerpetRecord.setId(10L);
        ameerpetRecord.setRecordName("Ameerpet platform inspection");
        ameerpetRecord.setStationCode("AMEERPET");
        ameerpetRecord.setStation(ameerpetStation);

        miyapurRecord = new MetroRecord();
        miyapurRecord.setId(20L);
        miyapurRecord.setRecordName("Miyapur platform inspection");
        miyapurRecord.setStationCode("MIYAPUR");
        miyapurRecord.setStation(miyapurStation);
    }

    @Test
    @DisplayName("Scenario 1: ADMIN can delete an Ameerpet record")
    void adminCanDeleteAmeerpetRecord() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(metroRecordRepository.findById(10L)).thenReturn(Optional.of(ameerpetRecord));

        assertDoesNotThrow(() -> metroRecordService.deleteRecord(10L, "admin"));
        verify(metroRecordRepository, times(1)).delete(ameerpetRecord);
    }

    @Test
    @DisplayName("Scenario 2: ADMIN can delete a Miyapur record")
    void adminCanDeleteMiyapurRecord() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(metroRecordRepository.findById(20L)).thenReturn(Optional.of(miyapurRecord));

        assertDoesNotThrow(() -> metroRecordService.deleteRecord(20L, "admin"));
        verify(metroRecordRepository, times(1)).delete(miyapurRecord);
    }

    @Test
    @DisplayName("Scenario 3: Ameerpet OPERATOR can delete an Ameerpet record")
    void ameerpetOperatorCanDeleteAmeerpetRecord() {
        when(userRepository.findByUsername("operator1")).thenReturn(Optional.of(ameerpetOperator));
        when(metroRecordRepository.findById(10L)).thenReturn(Optional.of(ameerpetRecord));

        assertDoesNotThrow(() -> metroRecordService.deleteRecord(10L, "operator1"));
        verify(metroRecordRepository, times(1)).delete(ameerpetRecord);
    }

    @Test
    @DisplayName("Scenario 4: Ameerpet OPERATOR cannot delete a Miyapur record (Forbidden)")
    void ameerpetOperatorCannotDeleteMiyapurRecord() {
        when(userRepository.findByUsername("operator1")).thenReturn(Optional.of(ameerpetOperator));
        when(metroRecordRepository.findById(20L)).thenReturn(Optional.of(miyapurRecord));

        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> metroRecordService.deleteRecord(20L, "operator1")
        );

        assertEquals("You cannot delete records belonging to another station", exception.getMessage());
        verify(metroRecordRepository, never()).delete(any(MetroRecord.class));
    }

    @Test
    @DisplayName("Scenario 4b: Miyapur OPERATOR cannot delete an Ameerpet record (Forbidden)")
    void miyapurOperatorCannotDeleteAmeerpetRecord() {
        when(userRepository.findByUsername("operator2")).thenReturn(Optional.of(miyapurOperator));
        when(metroRecordRepository.findById(10L)).thenReturn(Optional.of(ameerpetRecord));

        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> metroRecordService.deleteRecord(10L, "operator2")
        );

        assertEquals("You cannot delete records belonging to another station", exception.getMessage());
        verify(metroRecordRepository, never()).delete(any(MetroRecord.class));
    }

    @Test
    @DisplayName("Scenario 5: Attempt to delete a nonexistent record returns 404 NOT_FOUND")
    void deleteNonExistentRecordThrowsNotFound() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(metroRecordRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> metroRecordService.deleteRecord(999L, "admin")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertTrue(exception.getReason().contains("Record not found with id: 999"));
        verify(metroRecordRepository, never()).delete(any(MetroRecord.class));
    }

    @Test
    @DisplayName("Scenario 6: Unknown user throws AccessDeniedException")
    void unauthenticatedUserThrowsAccessDenied() {
        when(userRepository.findByUsername("unknownUser")).thenReturn(Optional.empty());

        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> metroRecordService.deleteRecord(10L, "unknownUser")
        );

        assertEquals("Authenticated user not found", exception.getMessage());
        verify(metroRecordRepository, never()).delete(any(MetroRecord.class));
    }

    @Test
    @DisplayName("Create record: ADMIN can create record for any station")
    void adminCanCreateRecord() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(stationRepository.findByStationCode("AMEERPET")).thenReturn(Optional.of(ameerpetStation));
        when(metroRecordRepository.save(any(MetroRecord.class))).thenAnswer(invocation -> {
            MetroRecord r = invocation.getArgument(0);
            r.setId(100L);
            return r;
        });

        CreateRecordRequest request = new CreateRecordRequest("New Track Maintenance", "AMEERPET");
        MetroRecordResponse response = metroRecordService.createRecord(request, "admin");

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("New Track Maintenance", response.getRecordName());
        assertEquals("AMEERPET", response.getStationCode());
        assertEquals("Ameerpet", response.getStationName());
    }

    @Test
    @DisplayName("Create record: Ameerpet OPERATOR cannot create record for Miyapur (Forbidden)")
    void operatorCannotCreateRecordForAnotherStation() {
        when(userRepository.findByUsername("operator1")).thenReturn(Optional.of(ameerpetOperator));

        CreateRecordRequest request = new CreateRecordRequest("Miyapur Signaling", "MIYAPUR");
        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> metroRecordService.createRecord(request, "operator1")
        );

        assertTrue(exception.getMessage().contains("You cannot create records for another station"));
        verify(metroRecordRepository, never()).save(any(MetroRecord.class));
    }

    @Test
    @DisplayName("Search records: returns paginated and sorted records")
    void searchRecordsReturnsPagedResponse() {
        List<MetroRecord> records = List.of(ameerpetRecord);
        Page<MetroRecord> page = new PageImpl<>(records, Pageable.ofSize(10), 1);

        when(metroRecordRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        PagedResponse<MetroRecordResponse> pagedResponse = metroRecordService.searchRecords(
                "inspection", "AMEERPET", 0, 10, "id", "asc"
        );

        assertNotNull(pagedResponse);
        assertEquals(1, pagedResponse.getContent().size());
        assertEquals(1, pagedResponse.getTotalElements());
        assertEquals(0, pagedResponse.getPageNo());
        assertEquals(10, pagedResponse.getPageSize());
        assertEquals("Ameerpet platform inspection", pagedResponse.getContent().get(0).getRecordName());
    }

    @Test
    @DisplayName("Update record returns MetroRecordResponse DTO with station details")
    void updateRecordReturnsMetroRecordResponse() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(metroRecordRepository.findById(10L)).thenReturn(Optional.of(ameerpetRecord));
        when(metroRecordRepository.save(any(MetroRecord.class))).thenReturn(ameerpetRecord);

        UpdateRecordRequest request = new UpdateRecordRequest("Updated Ameerpet Record Name");
        MetroRecordResponse response = metroRecordService.updateRecord(10L, request, "admin");

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("Updated Ameerpet Record Name", response.getRecordName());
        assertEquals("AMEERPET", response.getStationCode());
        assertEquals("Ameerpet", response.getStationName());
    }
}
