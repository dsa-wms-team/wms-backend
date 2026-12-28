package com.wms.domain.example;

// [운영 전 삭제] 예시 코드. 배포 전에 이 파일을 지운다

import com.wms.global.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * [컨트롤러] HTTP 요청을 처음 받는 곳.
 *
 * <p>하는 일은 세 가지뿐이다: 요청 받기 → 서비스 호출 → ApiResponse로 감싸 돌려주기.
 * if문으로 업무 규칙을 판단하거나 Repository를 직접 부르지 않는다.
 * try-catch도 쓰지 않는다. 예외는 GlobalExceptionHandler가 한곳에서 응답으로 바꾼다.
 *
 * <p>관리자만 부를 수 있게 하려면 메서드 위에 @PreAuthorize("hasRole('ADMIN')")를 붙인다.
 */
@RestController                  // 반환값을 JSON으로 바꿔 응답한다
@RequestMapping("/api/examples") // 이 클래스의 모든 주소 앞에 붙는다
@RequiredArgsConstructor         // Lombok: final 필드를 받는 생성자를 만든다. 스프링이 그 생성자로 객체를 넣어 준다(의존성 주입)
public class ExampleController {

    private final ExampleService exampleService;

    // GET /api/examples/1  → {id} 자리의 1이 id 변수에 들어온다
    @GetMapping("/{id}")
    public ApiResponse<ExampleDto.Response> find(@PathVariable Long id) {
        return ApiResponse.ok(exampleService.find(id));
    }

    // POST /api/examples  본문: {"name": "수납박스 M", "qty": 8}
    // @RequestBody: JSON 본문을 객체로 바꾼다
    // @Valid: DTO에 적은 검사(@NotBlank 등)를 실행한다. 빼면 검사가 동작하지 않는다
    @PostMapping
    public ApiResponse<ExampleDto.Response> create(@Valid @RequestBody ExampleDto.CreateRequest request) {
        return ApiResponse.ok("등록했습니다", exampleService.create(request));
    }
}
