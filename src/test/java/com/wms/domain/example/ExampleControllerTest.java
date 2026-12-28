package com.wms.domain.example;

// [운영 전 삭제] 예시 코드. 배포 전에 이 파일을 지운다

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wms.global.config.SecurityConfig;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 컨트롤러 테스트. 웹 계층만 띄워서 빠르고, DB와 Docker가 필요 없다.
 *
 * <p>읽는 법: given(가짜가 돌려줄 값 정하기) → perform(요청 보내기) → andExpect(응답 확인).
 * jsonPath의 $는 응답 JSON 전체이고, $.data.name은 data 안의 name이다.
 */
@WebMvcTest(ExampleController.class)
@Import({SecurityConfig.class, ExampleService.class})
class ExampleControllerTest {

    @Autowired
    MockMvc mockMvc; // 서버를 띄우지 않고 HTTP 요청을 흉내 낸다

    @MockitoBean // DB 대신 가짜 저장소를 쓴다
    ExampleRepository exampleRepository;

    @Test
    @DisplayName("성공하면 공통 형식으로 돌려준다")
    void success() throws Exception {
        given(exampleRepository.findById(1L)).willReturn(Optional.of(new Example("수납박스 M", 8)));

        mockMvc.perform(get("/api/examples/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.code").value("OK"))
                .andExpect(jsonPath("$.data.name").value("수납박스 M"));
    }

    @Test
    @DisplayName("업무 예외는 ErrorCode의 상태와 코드가 된다")
    void businessError() throws Exception {
        mockMvc.perform(get("/api/examples/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    @DisplayName("입력값이 틀리면 DTO의 문구를 돌려준다")
    void validationError() throws Exception {
        mockMvc.perform(post("/api/examples")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"수납박스\",\"qty\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("수량은 1 이상 입력하세요"));
    }

    @Test
    @DisplayName("이름이 100자를 넘으면 400이다")
    void nameTooLong() throws Exception {
        mockMvc.perform(post("/api/examples")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + "a".repeat(101) + "\",\"qty\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("이름은 100자까지 입력하세요"));
    }

    // 보안 설정 확인용. example을 지울 때 이 테스트는 다른 테스트 파일로 옮긴다
    @Test
    @DisplayName("로그인이 필요한 주소는 같은 형식의 401이다")
    void unauthorized() throws Exception {
        mockMvc.perform(get("/api/stocks"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }
}
