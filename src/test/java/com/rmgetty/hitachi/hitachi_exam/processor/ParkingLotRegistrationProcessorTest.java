package com.rmgetty.hitachi.hitachi_exam.processor;

import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingRegistrationCommand;
import com.rmgetty.hitachi.hitachi_exam.entity.ParkingLot;
import com.rmgetty.hitachi.hitachi_exam.exception.ParkingLotRegistrationException;
import com.rmgetty.hitachi.hitachi_exam.repository.ParkingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParkingLotRegistrationProcessorTest {

    @Mock
    private ParkingRepository parkingRepository;

    private ParkingLotRegistrationProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new ParkingLotRegistrationProcessor(parkingRepository);
    }

    @Test
    void process_shouldCreateSaveAndReturnParkingLot() {
        ParkingRegistrationCommand command = ParkingRegistrationCommand.builder()
                .location("Downtown")
                .capacity(10)
                .costPerMinute(new BigDecimal("0.50"))
                .build();

        ParkingLot result = processor.process(command);

        assertThat(result.getParkingLotId()).isNotBlank();
        assertThat(UUID.fromString(result.getParkingLotId())).isNotNull();
        assertThat(result.getLocation()).isEqualTo("Downtown");
        assertThat(result.getCapacity()).isEqualTo(10);
        assertThat(result.getOccupiedSpaces()).isZero();
        assertThat(result.getCostPerMinute()).isEqualByComparingTo("0.50");

        ArgumentCaptor<ParkingLot> parkingLotCaptor =
                ArgumentCaptor.forClass(ParkingLot.class);
        verify(parkingRepository).save(parkingLotCaptor.capture());

        ParkingLot savedParkingLot = parkingLotCaptor.getValue();
        assertThat(savedParkingLot).isSameAs(result);
        assertThat(savedParkingLot.getParkingLotId()).isEqualTo(result.getParkingLotId());
        assertThat(savedParkingLot.getLocation()).isEqualTo("Downtown");
        assertThat(savedParkingLot.getCapacity()).isEqualTo(10);
        assertThat(savedParkingLot.getOccupiedSpaces()).isZero();
        assertThat(savedParkingLot.getCostPerMinute()).isEqualByComparingTo("0.50");
    }

    @Test
    void process_shouldWrapRepositoryFailure() {
        ParkingRegistrationCommand command = ParkingRegistrationCommand.builder()
                .location("Downtown")
                .capacity(10)
                .costPerMinute(new BigDecimal("0.50"))
                .build();
        DataAccessResourceFailureException repositoryFailure =
                new DataAccessResourceFailureException("Database unavailable");
        when(parkingRepository.save(any(ParkingLot.class)))
                .thenThrow(repositoryFailure);

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(ParkingLotRegistrationException.class)
                .hasMessage("Unable to complete parking lot registration.")
                .hasCauseInstanceOf(DataAccessResourceFailureException.class);
    }
}
