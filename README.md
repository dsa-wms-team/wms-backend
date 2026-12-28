# WMS Backend

물류센터의 재고를 위치 단위로 관리하고, 입고·출고·이동·실사를 등록하면 재고와 이력이 자동으로 바뀌는 시스템의 백엔드입니다.

## 도메인 구조

`com.wms` 아래를 업무 코드(`domain`)와 공통 코드(`global`)로 나눕니다. `domain` 아래에 도메인별 패키지를 두고, 각 패키지 안을 controller / service / repository로 나눕니다. 도메인 패키지는 개발하면서 추가합니다.

```
com.wms
├── domain
│   ├── auth        인증
│   ├── user        사용자
│   ├── catalog     분류·상품
│   ├── warehouse   창고·위치
│   ├── inventory   입고·출고·이동·취소·조회
│   ├── stocktake   재고실사
│   └── report      신고함
└── global          공통 응답·오류·설정
```

- 재고를 바꾸는 코드는 재고 공통 서비스 한 곳에만 둡니다.
- 락 순서: 창고 → 상품 → 위치(ID 작은 순) → 재고

## 기술 스택

| 구분 | 사용 기술 |
|---|---|
| 언어·빌드 | Java 21, Gradle |
| 프레임워크 | Spring Boot 4.2.1, Spring Security(JWT), Spring Data JPA, Bean Validation, Actuator |
| DB | PostgreSQL 17, Flyway (운영: Supabase) |
| 문서·테스트 | springdoc(Swagger UI), JUnit 5, Testcontainers |
| 배포(예정) | AWS EC2, Docker, Nginx, GitHub Actions |

## 설정 파일(YAML)

| 파일 | 설명 |
|---|---|
| `src/main/resources/application.yaml` | 공통 설정. 프로필을 지정하지 않으면 `local`로 실행됩니다. |
| `src/main/resources/application-local.yaml` | 로컬 개발용. Docker의 PostgreSQL에 접속합니다. |
| `src/main/resources/application-prod.yaml` | 운영용. `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` 환경 변수를 읽고 Swagger를 끕니다. |
| `compose.yaml` | 로컬 PostgreSQL 컨테이너 설정. `docker compose up -d`로 실행합니다. |

## 라이선스

Copyright (c) 2026 강수민, 정지훈, 최정민, 최현서 · [MIT License](LICENSE)
