package com.wms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 앱 시작점. 이 클래스가 있는 com.wms 아래의 패키지만 스프링이 찾아 등록한다.
 * 새 코드는 com.wms.domain.{도메인} 또는 com.wms.global 아래에 만든다.
 */
@SpringBootApplication
public class WmsBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(WmsBackendApplication.class, args);
	}

}
