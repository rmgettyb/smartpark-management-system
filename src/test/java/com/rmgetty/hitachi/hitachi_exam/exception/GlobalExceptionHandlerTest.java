package com.rmgetty.hitachi.hitachi_exam.exception;

import com.rmgetty.hitachi.hitachi_exam.dto.response.ErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.LocalDateTime;
import java.time.Clock;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleValidationExceptions_shouldReturnFieldErrors() {
        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getAllErrors()).thenReturn(List.of(
                new FieldError("vehicleRegistrationCommand", "licensePlate",
                        "License plate is required."),
                new FieldError("vehicleRegistrationCommand", "ownersName",
                        "Owner name is required.")
        ));

        ResponseEntity<Map<String, String>> response =
                handler.handleValidationExceptions(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsExactlyInAnyOrderEntriesOf(Map.of(
                "licensePlate", "License plate is required.",
                "ownersName", "Owner name is required."
        ));
    }

    @Test
    void handleIllegalArgument_shouldReturnBadRequestAndMessage() {
        ResponseEntity<String> response =
                handler.handleIllegalArgument(new IllegalArgumentException("Invalid input"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("Invalid input");
    }

    @Test
    void handleRuntime_shouldReturnBadRequestErrorResponse() {
        ResponseEntity<ErrorResponse> response =
                handler.handleRuntime(new RuntimeException("Unexpected failure"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).satisfies(body -> {
            assertThat(body).isNotNull();
            assertThat(body.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
            assertThat(body.getError()).isEqualTo(HttpStatus.BAD_REQUEST.getReasonPhrase());
            assertThat(body.getMessage()).isEqualTo("Unexpected failure");
            assertThat(body.getTimestamp()).isNotNull();
        });
    }

    @Test
    void handleNotFoundException_shouldReturnNotFoundErrorResponse() {
        LocalDateTime beforeCall = LocalDateTime.now(Clock.systemUTC());

        ResponseEntity<ErrorResponse> response = handler.handleNotFoundException(
                new ParkingLotNotFoundException("Parking lot not found"));

        LocalDateTime afterCall = LocalDateTime.now(Clock.systemUTC());
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).satisfies(body -> {
            assertThat(body).isNotNull();
            assertThat(body.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
            assertThat(body.getError()).isEqualTo(HttpStatus.NOT_FOUND.getReasonPhrase());
            assertThat(body.getMessage()).isEqualTo("Parking lot not found");
            assertThat(body.getTimestamp()).isBetween(beforeCall, afterCall);
        });
    }
}
