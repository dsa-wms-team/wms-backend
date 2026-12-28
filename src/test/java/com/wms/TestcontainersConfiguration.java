package com.wms;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * 테스트용 DB. 테스트할 때 Docker에 PostgreSQL을 새로 띄우고 끝나면 지운다. compose.yaml의 DB와는 별개다.
 * 쓰는 법: 테스트 클래스에 @Import(TestcontainersConfiguration.class)
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

	@Bean
	@ServiceConnection // 접속 주소·계정을 자동으로 연결해 준다
	PostgreSQLContainer postgresContainer() {
		return new PostgreSQLContainer(DockerImageName.parse("postgres:17"));
	}

}
