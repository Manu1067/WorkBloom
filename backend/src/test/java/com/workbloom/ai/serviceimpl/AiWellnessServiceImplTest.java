package com.workbloom.ai.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.workbloom.ai.dto.AiWellnessRequest;
import com.workbloom.ai.dto.AiWellnessResponse;
import com.workbloom.exception.ServiceUnavailableException;
import com.workbloom.wellness.repository.MoodLogRepository;

class AiWellnessServiceImplTest {

    private MockRestServiceServer server;
    private AiWellnessServiceImpl service;

    @BeforeEach
    void setUp() {
        MoodLogRepository moods = mock(MoodLogRepository.class);
        when(moods.findByEmployee_IdOrderByRecordedAtDesc(1L)).thenReturn(List.of());

        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        service = new AiWellnessServiceImpl(builder, "test-key", "test-model", moods);
    }

    @Test
    void returnsScoreAndRecommendation() {
        server.expect(header("x-goog-api-key", "test-key"))
                .andRespond(withSuccess(
                        "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"Take a break.\"}]}}]}",
                        MediaType.APPLICATION_JSON));

        AiWellnessResponse response = service.analyzeWellness(1L, new AiWellnessRequest());

        assertThat(response.getWellnessScore()).isEqualTo(6.0);
        assertThat(response.getRiskLevel()).isEqualTo("MODERATE");
        assertThat(response.getRecommendation()).isEqualTo("Take a break.");
        server.verify();
    }

    @Test
    void translatesHttpErrorIntoServiceUnavailable() {
        server.expect(header("x-goog-api-key", "test-key"))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThatThrownBy(() -> service.analyzeWellness(1L, new AiWellnessRequest()))
                .isInstanceOf(ServiceUnavailableException.class);
    }

    @Test
    void translatesEmptyAnswerIntoServiceUnavailable() {
        server.expect(header("x-goog-api-key", "test-key"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> service.analyzeWellness(1L, new AiWellnessRequest()))
                .isInstanceOf(ServiceUnavailableException.class);
    }
}