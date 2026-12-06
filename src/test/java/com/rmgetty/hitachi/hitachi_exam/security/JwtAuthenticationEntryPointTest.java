package com.rmgetty.hitachi.hitachi_exam.security;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import tools.jackson.databind.ObjectMapper;

import java.io.ByteArrayOutputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationEntryPointTest {
    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;

    @Test
    void commenceWritesUnauthorizedJsonResponse() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        JwtAuthenticationEntryPoint entryPoint = new JwtAuthenticationEntryPoint(objectMapper);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        when(response.getOutputStream()).thenReturn(new ServletOutputStream() {
            @Override
            public void write(int b) {
                output.write(b);
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setWriteListener(WriteListener listener) {
                throw new UnsupportedOperationException(
                        "Asynchronous writes are not supported by this test stream."
                );
            }
        });

        entryPoint.commence(request, response, new BadCredentialsException("bad"));

        verify(response).setStatus(401);
        verify(response).setContentType("application/json");
        assertThat(output.toString()).contains("\"status\":401")
                .contains("\"error\":\"Unauthorized\"")
                .contains("Authentication is required");
    }
}
