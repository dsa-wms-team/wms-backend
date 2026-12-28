package com.wms.domain.example;

// [운영 전 삭제] 예시 코드. 배포 전에 이 파일을 지운다

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * [DTO] 화면과 주고받는 데이터의 모양.
 *
 * <p>엔티티를 그대로 주고받지 않는 이유: 테이블 칸이 바뀔 때마다 API 모양도 바뀌고,
 * 비밀번호 해시처럼 보내면 안 되는 값이 나갈 수 있다.
 *
 * <p>record는 값을 담기만 하는 클래스를 짧게 쓰는 문법이다. 생성자와 name(), qty() 같은 조회 메서드가
 * 자동으로 생기고, 만든 뒤에는 값을 바꿀 수 없다.
 */
public class ExampleDto {

    // 요청: 화면 → 서버. message는 검사에 걸렸을 때 화면에 그대로 보인다
    public record CreateRequest(
            @NotBlank(message = "이름을 입력하세요")                  // null, "", 공백만 있는 값을 거부
            @Size(max = 100, message = "이름은 100자까지 입력하세요") // DB의 VARCHAR(100)과 맞춘다. 없으면 DB 오류(500)가 난다
            String name,
            @Min(value = 1, message = "수량은 1 이상 입력하세요")
            int qty) {
    }

    // 응답: 서버 → 화면
    public record Response(Long id, String name, int qty) {

        // 엔티티를 응답 DTO로 바꾸는 메서드
        public static Response from(Example example) {
            return new Response(example.getId(), example.getName(), example.getQty());
        }
    }
}
