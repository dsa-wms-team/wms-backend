package com.wms;

import org.springframework.boot.SpringApplication;

/** compose 없이 앱을 띄우고 싶을 때 실행한다. DB는 Testcontainers가 임시로 만든다. */
public class TestWmsBackendApplication {

	public static void main(String[] args) {
		SpringApplication.from(WmsBackendApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
