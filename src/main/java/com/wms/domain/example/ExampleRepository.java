package com.wms.domain.example;

// [운영 전 삭제] 예시 코드. 배포 전에 이 파일을 지운다

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * [리포지토리] DB에 저장하고 조회하는 곳.
 *
 * <p>인터페이스만 만들면 구현은 Spring Data JPA가 해 준다.
 * JpaRepository&lt;엔티티, 기본키 타입&gt;을 상속하면 save, findById, findAll, delete를 바로 쓸 수 있다.
 *
 * <p>조건이 필요하면 메서드 이름만 적어도 된다. 예: List&lt;Example&gt; findByName(String name);
 * 복잡한 검색은 @Query로 직접 쓴다.
 */
public interface ExampleRepository extends JpaRepository<Example, Long> {
}
