-- [운영 전 삭제] db/example 폴더째 지운다
-- 예시 전용 테이블. local 프로필과 테스트에서만 만든다 (application-local.yaml의 flyway.locations).
-- R__ 파일은 버전 번호가 없고 내용이 바뀌면 다시 실행된다. 실제 스키마는 db/migration에 V1__ 부터 쓴다.
--
-- 실제 스키마 파일 이름 예: db/migration/V1__create_users.sql (밑줄 두 개)
-- V 파일은 한 번 적용하면 고치지 않는다. 바꿀 것이 있으면 다음 번호(V2__)를 새로 만든다.
DROP TABLE IF EXISTS examples;
CREATE TABLE examples (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    qty  INTEGER      NOT NULL CHECK (qty >= 1)  -- 화면·서버 검사를 놓쳐도 DB가 마지막으로 막는다
);
