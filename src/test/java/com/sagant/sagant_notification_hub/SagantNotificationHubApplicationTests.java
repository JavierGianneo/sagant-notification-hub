package com.sagant.sagant_notification_hub;

import com.sagant.sagant_notification_hub.repository.FailedNotificationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = {
		"app.security.api-key=test-key",
		"spring.autoconfigure.exclude="
				+ "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,"
				+ "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration,"
				+ "org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration"
})
class SagantNotificationHubApplicationTests {

	@MockitoBean
	private FailedNotificationRepository failedNotificationRepository;

	@Test
	void contextLoads() {
	}

}

