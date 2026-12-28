package com.wms.domain.example;

// [운영 전 삭제] 예시 코드. 배포 전에 이 파일을 지운다

import static org.assertj.core.api.Assertions.assertThat;

import com.wms.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

/**
 * 서비스 테스트. 앱 전체와 진짜 PostgreSQL(Testcontainers)을 띄우므로 Docker가 켜져 있어야 한다.
 *
 * <p>읽는 법: 값을 저장하고, 다시 조회해서 assertThat으로 같은지 확인한다.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional // 테스트가 끝나면 되돌린다. 동시성·락 테스트에는 붙이지 않는다
class ExampleServiceTest {

    @Autowired
    ExampleService exampleService;

    @Test
    @DisplayName("저장한 값을 다시 조회한다")
    void createAndFind() {
        ExampleDto.Response created = exampleService.create(new ExampleDto.CreateRequest("수납박스 M", 8));

        assertThat(exampleService.find(created.id())).isEqualTo(created);
    }
}
