package com.reussite.app.service;

import com.reussite.app.repository.NotificationConfigRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.mockito.Mockito.mock;

class MultiChannelNotificationServiceTest {

    @Test
    void sendsBrevoApiKeyInHeaderAndEmailDetailsInRequestBody() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        MultiChannelNotificationService service = new MultiChannelNotificationService(
                builder.build(),
                mock(NotificationConfigRepository.class),
                "unit-test-api-key",
                "verified@example.com",
                "100% Réussite"
        );

        server.expect(requestTo("https://api.brevo.com/v3/smtp/email"))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andExpect(header("api-key", "unit-test-api-key"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.sender.email").value("verified@example.com"))
                .andExpect(jsonPath("$.to[0].email").value("recipient@example.com"))
                .andExpect(jsonPath("$.api-key").doesNotExist())
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        service.sendTestEmail("recipient@example.com");

        server.verify();
    }
}
