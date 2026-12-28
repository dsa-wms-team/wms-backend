package com.wms.domain.example;

// [운영 전 삭제] 예시 코드. 배포 전에 이 파일을 지운다

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * [엔티티] DB 테이블 한 줄(row)을 자바 객체로 표현한 것.
 *
 * <p>예시 도메인의 읽는 순서: Controller → Service → Repository → Entity, DTO
 *
 * <pre>
 * 요청 → ExampleController   요청을 받고 입력값을 검사한다
 *      → ExampleService      업무 규칙을 처리한다 (트랜잭션)
 *      → ExampleRepository   DB에 저장하고 조회한다
 *      → Example             테이블 examples의 한 줄
 * 응답 ← ExampleDto.Response 를 ApiResponse에 담아 돌려준다
 * </pre>
 *
 * <p>테이블은 JPA가 만들지 않는다. Flyway의 SQL이 만들고(db/example/R__example.sql),
 * 여기에는 그 모양을 그대로 옮겨 적는다. 서로 다르면 앱이 시작할 때 오류가 난다(ddl-auto: validate).
 *
 * <p>@Setter와 @Data는 쓰지 않는다. 어디서든 값이 바뀌면 추적하기 어렵기 때문이다.
 * 값을 바꿔야 하면 decreaseQty(3)처럼 의도가 드러나는 메서드를 만든다.
 */
@Entity                          // JPA가 관리하는 클래스라는 표시
@Table(name = "examples")        // 연결할 테이블 이름
@Getter                          // Lombok: getId(), getName(), getQty()를 자동으로 만든다
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA가 조회할 때 쓰는 빈 생성자. 밖에서는 못 부른다
public class Example {

    @Id // 기본키(PK)
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 번호는 DB가 1, 2, 3… 순서로 매긴다
    private Long id;

    @Column(nullable = false, length = 100) // NOT NULL, VARCHAR(100)
    private String name;

    @Column(nullable = false)
    private int qty;

    // 새 객체를 만들 때 쓰는 생성자. id는 저장할 때 DB가 채우므로 받지 않는다
    public Example(String name, int qty) {
        this.name = name;
        this.qty = qty;
    }
}
