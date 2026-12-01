# Memory of Year

> 2024 멋쟁이사자처럼 데모데이 추억 앨범 서비스의 인증 · 앨범 · 편지 · 사진 백엔드 API

7인 팀(디자인 1 · 프론트엔드 2 · 백엔드 4)으로 약 2개월간 만든 추억 앨범 서비스입니다. 당시 인증 · 앨범 · 편지 · 사진 API 기반을 만들고 AWS(EC2 · DB · S3 · HTTPS) 배포를 구성해 팀 시연을 마쳤으며, 2026년에 코드를 다시 열어 앨범 소유권 · MySQL · S3 HTTP 경계를 통합 테스트로 보강했습니다.

2024년 팀 기여와 2026년 후속 검증의 경계는 [`PROVENANCE.md`](PROVENANCE.md)에 분리해 기록했습니다.

| 영역 | 한 일 | 결과 |
|---|---|---|
| [AWS 배포 경계와 인증 · 앨범 · S3 API 구성](#1-aws-배포-경계와-인증--앨범--s3-api-구성) | JWT 인증 · 앨범 · 편지 · 사진 저장 API 구현 및 EC2 · DB · S3 · HTTPS 직접 구성 | 프론트엔드 화면 연동 및 배포 API 기반 팀 시연 완료 (2024) |
| [2026년 소유권 · MySQL · S3 경계 재검증](#2-2026년-소유권--mysql--s3-경계-재검증) | 타인 앨범 수정 차단 보강 · MySQL Testcontainers · MockWebServer S3 HTTP 경계 검증 | 타인 수정 `403` 차단 · 실제 MySQL 연관 조회 · S3 요청/응답 변환 검증 고정 |

## 1. AWS 배포 경계와 인증 · 앨범 · S3 API 구성

<picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/architecture/story-deployment-boundary-dark.svg"><img src="docs/assets/architecture/story-deployment-boundary-light.svg" alt="Memory of Year의 HTTPS · EC2 Spring API · MySQL · AWS S3 배포 경계" width="880"/></picture>

**배경과 역할**

- 회원가입 · 로그인(JWT), 앨범 생성 · 조회 · 수정, 편지 작성, S3 사진 업로드 · 조회의 백엔드 기반(entity · repository · service · controller)을 구현했습니다.
- 프론트엔드 시연 화면과 요청 형식을 맞추고, HTTPS로 EC2 Spring API · DB · S3가 함께 동작하도록 AWS 환경을 직접 구성했습니다.
- 2024년 기여는 공개 원본 커밋으로 확인할 수 있으며, 스티커 기능과 제품 전체를 개인 기여로 적지 않습니다.

## 2. 2026년 소유권 · MySQL · S3 경계 재검증

<picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/architecture/story-ownership-boundary-dark.svg"><img src="docs/assets/architecture/story-ownership-boundary-light.svg" alt="2026년에 다시 확인하고 보강한 앨범 소유권 · MySQL · S3 경계 검증 구조" width="880"/></picture>

**문제**

- 2026년에 저장소를 다시 열었을 때 앨범 수정 요청이 인증 사용자의 소유권을 끝까지 검사하지 않는 경계가 있었고, H2 전용 실행과 S3 SDK HTTP 요청 경계 검증이 빠져 있었습니다.

**해결**

- 당시 팀 작업과 섞지 않고 별도 후속 작업으로 소유권 검사를 보강하고, MySQL Testcontainers와 MockWebServer로 실제 DB · S3 경계를 테스트로 고정했습니다.

**결과**

| 확인한 경계 | 검증 내용 | 근거 테스트 |
|---|---|---|
| 타인의 앨범 수정 차단 | HTTP `403` 응답과 앨범 제목 불변 확인 | [`AlbumAuthorizationIntegrationTest`][album-authorization-test] |
| 실제 MySQL 방언 · 제약 | MySQL Testcontainers에서 소유권 · 연관 조회 확인 | [`AlbumMySqlIntegrationTest`][mysql-boundary-test] |
| AWS S3 HTTP 경계 | MockWebServer로 PUT body · ListObjects 변환 확인 | [`S3HttpBoundaryTest`][s3-boundary-test] |

## 실제 데모 화면

아래 GIF는 2024년 팀 시연에 사용한 프론트엔드 화면입니다. 현재 저장소에 프론트엔드 소스나 운영 서버가 남아 있는 것은 아닙니다.

<table>
  <tr>
    <td align="center">
      <img src="https://github.com/user-attachments/assets/29880bf4-fe0b-4d6e-8473-3ffd1f1deaaf" alt="Memory of Year 시작 화면" width="280"><br>
      <strong>서비스 시작</strong>
    </td>
    <td align="center">
      <img src="https://github.com/user-attachments/assets/e109d07f-ef0c-4594-ad6b-9a2661512717" alt="Memory of Year 회원가입과 로그인 화면" width="280"><br>
      <strong>회원가입과 로그인</strong>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="https://github.com/user-attachments/assets/a6753028-b951-4c40-8da6-1b573d482818" alt="Memory of Year 앨범 생성 화면" width="280"><br>
      <strong>앨범 생성</strong>
    </td>
    <td align="center">
      <img src="https://github.com/user-attachments/assets/17f478c4-8d78-4df3-9562-41607eef195d" alt="Memory of Year 편지 작성 화면" width="280"><br>
      <strong>편지 작성</strong>
    </td>
  </tr>
</table>

## 실행 방법

Java 17이 필요합니다. 실행 후 Swagger UI는 `http://localhost:8080/swagger-ui.html`에서 확인할 수 있습니다.

```bash
# 기본 실행 (H2)
./gradlew bootRun

# MySQL 함께 실행
docker compose up --build

# 테스트
./gradlew test
```

## 한계

- 2024년 역할은 [원본 팀 저장소의 작성자 커밋](PROVENANCE.md#공개-코드로-확인되는-2024년-기여)으로 연결하며, 팀 구성 · AWS 시연 맥락은 owner-confirmed 사실로 구분합니다.
- 2026년 소유권 · MySQL · S3 테스트를 2024년 팀 결과로 소급하지 않습니다.
- 실행 환경과 원자료가 없는 과거 성능 수치, 현재 운영 서버, 사용자 수, 수상 결과는 주장하지 않습니다.

## 사용 기술

Java 17 · Spring Boot · Spring Security · Spring Data JPA · MySQL · H2 · AWS SDK for S3 · JUnit 5 · Testcontainers · MockWebServer · Docker Compose

## 문서

- [`PROVENANCE.md`](PROVENANCE.md) · [`docs/VERIFICATION.md`](docs/VERIFICATION.md)

[album-authorization-test]: https://github.com/sjh9714/memory_of_year/blob/f640957ec86709132fa53341059e2c36cf0734fb/src/test/java/com/demo/album/controller/AlbumAuthorizationIntegrationTest.java#L54-L79
[mysql-boundary-test]: https://github.com/sjh9714/memory_of_year/blob/f640957ec86709132fa53341059e2c36cf0734fb/src/test/java/com/demo/album/AlbumMySqlIntegrationTest.java#L77-L106
[s3-boundary-test]: https://github.com/sjh9714/memory_of_year/blob/f640957ec86709132fa53341059e2c36cf0734fb/src/test/java/com/demo/album/service/S3HttpBoundaryTest.java#L50-L90
