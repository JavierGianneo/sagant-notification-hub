package com.sagant.sagant_notification_hub.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sagant.sagant_notification_hub.models.NotificationRequest;
import com.sagant.sagant_notification_hub.security.SecurityConfig;
import com.sagant.sagant_notification_hub.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = NotificationController.class, properties = "app.security.api-key=test-key")
@Import(SecurityConfig.class)
class NotificationControllerTest {

    private static final String URL = "/api/v1/notifications";
    private static final String API_KEY = "test-key";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private NotificationService notificationService;

    private Map<String, Object> validBody() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("recipient", "user@example.com");
        body.put("channel", "MAIL");
        body.put("subject", "Asunto");
        body.put("body", "Contenido");
        body.put("priority", "HIGH");
        return body;
    }

    private ResultActions send(Map<String, Object> body) throws Exception {
        return send(objectMapper.writeValueAsString(body));
    }

    private ResultActions send(String json) throws Exception {
        return mockMvc.perform(post(URL)
                .header("X-API-Key", API_KEY)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private ResultActions sendModified(Consumer<Map<String, Object>> modifier) throws Exception {
        Map<String, Object> body = validBody();
        modifier.accept(body);
        return send(body);
    }

    private void assertRejected(ResultActions result) throws Exception {
        result.andExpect(status().isBadRequest());
        verify(notificationService, never()).processNotification(any());
    }

    // ---------- Caso exitoso ----------

    @Test
    void validRequestReturns200AndCallsService() throws Exception {
        send(validBody())
                .andExpect(status().isOk())
                .andExpect(content().string("Notification sent successfully!"));

        verify(notificationService).processNotification(any(NotificationRequest.class));
    }

    @Test
    void metadataIsOptional() throws Exception {
        Map<String, Object> body = validBody();
        body.put("metadata", Map.of("key", "value"));

        send(body).andExpect(status().isOk());
        verify(notificationService).processNotification(any(NotificationRequest.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"LOG", "SERVICE", "MAIL"})
    void allChannelsAreAccepted(String channel) throws Exception {
        sendModified(b -> b.put("channel", channel)).andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"LOW", "MEDIUM", "HIGH"})
    void allPrioritiesAreAccepted(String priority) throws Exception {
        sendModified(b -> b.put("priority", priority)).andExpect(status().isOk());
    }

    @Test
    void fieldsAtMaxLengthAreAccepted() throws Exception {
        sendModified(b -> {
            b.put("recipient", "a".repeat(30));
            b.put("subject", "a".repeat(50));
        }).andExpect(status().isOk());
    }

    @Test
    void missingRecipientReturns400() throws Exception {
        assertRejected(sendModified(b -> b.remove("recipient")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   "})
    void blankRecipientReturns400(String value) throws Exception {
        assertRejected(sendModified(b -> b.put("recipient", value)));
    }

    @Test
    void recipientLongerThan30Returns400() throws Exception {
        assertRejected(sendModified(b -> b.put("recipient", "a".repeat(101))));
    }

    @Test
    void missingChannelReturns400() throws Exception {
        assertRejected(sendModified(b -> b.remove("channel")));
    }

    @Test
    void nullChannelReturns400() throws Exception {
        assertRejected(sendModified(b -> b.put("channel", null)));
    }

    @Test
    void invalidChannelReturns400() throws Exception {
        assertRejected(sendModified(b -> b.put("channel", "SMS")));
    }

    @Test
    void missingSubjectReturns400() throws Exception {
        assertRejected(sendModified(b -> b.remove("subject")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   "})
    void blankSubjectReturns400(String value) throws Exception {
        assertRejected(sendModified(b -> b.put("subject", value)));
    }

    @Test
    void subjectLongerThan50Returns400() throws Exception {
        assertRejected(sendModified(b -> b.put("subject", "a".repeat(51))));
    }

    @Test
    void missingBodyReturns400() throws Exception {
        assertRejected(sendModified(b -> b.remove("body")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   "})
    void blankBodyReturns400(String value) throws Exception {
        assertRejected(sendModified(b -> b.put("body", value)));
    }

    @Test
    void missingPriorityReturns400() throws Exception {
        assertRejected(sendModified(b -> b.remove("priority")));
    }

    @Test
    void nullPriorityReturns400() throws Exception {
        assertRejected(sendModified(b -> b.put("priority", null)));
    }

    @Test
    void invalidPriorityReturns400() throws Exception {
        assertRejected(sendModified(b -> b.put("priority", "URGENT")));
    }

    @Test
    void emptyJsonObjectReturns400() throws Exception {
        assertRejected(send("{}"));
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        assertRejected(send("{not-a-json"));
    }

    @Test
    void missingBodyPayloadReturns400() throws Exception {
        mockMvc.perform(post(URL).header("X-API-Key", API_KEY).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
        verify(notificationService, never()).processNotification(any());
    }

    @Test
    void unsupportedContentTypeReturns415() throws Exception {
        mockMvc.perform(post(URL).header("X-API-Key", API_KEY)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("hola"))
                .andExpect(status().isUnsupportedMediaType());
        verify(notificationService, never()).processNotification(any());
    }
}

