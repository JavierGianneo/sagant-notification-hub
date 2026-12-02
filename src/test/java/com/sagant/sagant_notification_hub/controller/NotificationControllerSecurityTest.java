package com.sagant.sagant_notification_hub.controller;

import com.sagant.sagant_notification_hub.security.SecurityConfig;
import com.sagant.sagant_notification_hub.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = NotificationController.class, properties = "app.security.api-key=test-key")
@Import(SecurityConfig.class)
class NotificationControllerSecurityTest {

    private static final String URL = "/api/v1/notifications";
    private static final String BODY = "{\"recipient\":\"a@b.com\",\"channel\":\"LOG\",\"subject\":\"s\",\"body\":\"b\",\"priority\":\"HIGH\"}";
    private static final String BODY_WITHOUT_PRIORITY = "{\"recipient\":\"a@b.com\",\"channel\":\"LOG\",\"subject\":\"s\",\"body\":\"b\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationService notificationService;

    @Test
    void withoutApiKeyReturns401() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isUnauthorized());
        verify(notificationService, never()).processNotification(any());
    }

    @Test
    void withWrongApiKeyReturns401() throws Exception {
        mockMvc.perform(post(URL).header("X-API-Key", "wrong")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isUnauthorized());
        verify(notificationService, never()).processNotification(any());
    }

    @Test
    void withValidApiKeyReturns200() throws Exception {
        mockMvc.perform(post(URL).header("X-API-Key", "test-key")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk());
        verify(notificationService).processNotification(any());
    }

    @Test
    void withValidApiKeyAndMissingPriorityReturns400() throws Exception {
        mockMvc.perform(post(URL).header("X-API-Key", "test-key")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY_WITHOUT_PRIORITY))
                .andExpect(status().isBadRequest());
        verify(notificationService, never()).processNotification(any());
    }

    @Test
    void withValidApiKeyAndEmptyBodyReturns400() throws Exception {
        mockMvc.perform(post(URL).header("X-API-Key", "test-key")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        verify(notificationService, never()).processNotification(any());
    }
}
