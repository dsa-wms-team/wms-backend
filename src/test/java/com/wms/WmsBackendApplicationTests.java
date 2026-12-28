package com.wms;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class WmsBackendApplicationTests {

	// 앱 전체가 오류 없이 뜨는지 확인한다
	@Test
	void contextLoads() {
	}

}
