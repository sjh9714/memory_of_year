# Memory of Year

> 2024 멋쟁이사자처럼 12기 데모데이 추억 앨범 서비스의 인증 · 앨범 · 편지 · 사진 백엔드 API

7인 팀(디자인 1 · 프론트엔드 2 · 백엔드 4)으로 약 2개월간 만든 추억 앨범 서비스입니다. 2024년에 인증 · 앨범 · 편지 · 사진 API 기반과 AWS(EC2 · DB · S3 · HTTPS) 배포를 구성해 팀 시연을 마쳤고, 2026년에 코드를 다시 열어 앨범 소유권 · MySQL · S3 HTTP 경계를 통합 테스트로 보강했습니다. 두 시점의 기여 경계는 [`PROVENANCE.md`](PROVENANCE.md)에 분리해 기록했습니다.

| 항목 | 내용 |
|---|---|
| 배경 | 멋쟁이사자처럼 대학 12기 데모데이 (7인 팀 · 2024.03 ~ 2024.12) + 2026 경계 재검증 |
| 담당 | 회원가입/JWT 인증 · 앨범/편지/S3 사진 API 기반 · AWS 배포(2024) / 소유권 · MySQL · S3 테스트 보강(2026) |
| 기술 | Java 17 · Spring Boot · Spring Security · JWT · JPA · MySQL · AWS S3 · Testcontainers · MockWebServer |

## 실제 데모 화면 (2024 팀 시연)

<table>
  <tr>
    <td align="center" width="25%"><img src="https://github.com/user-attachments/assets/29880bf4-fe0b-4d6e-8473-3ffd1f1deaaf" alt="Memory of Year 시작 화면" width="180" /><br/><sub><b>1. 서비스 시작</b></sub></td>
    <td align="center" width="25%"><img src="https://github.com/user-attachments/assets/e109d07f-ef0c-4594-ad6b-9a2661512717" alt="Memory of Year 회원가입과 로그인 화면" width="180" /><br/><sub><b>2. 회원가입 · 로그인</b></sub></td>
    <td align="center" width="25%"><img src="https://github.com/user-attachments/assets/a6753028-b951-4c40-8da6-1b573d482818" alt="Memory of Year 앨범 생성 화면" width="180" /><br/><sub><b>3. 앨범 · 사진 업로드</b></sub></td>
    <td align="center" width="25%"><img src="https://github.com/user-attachments/assets/17f478c4-8d78-4df3-9562-41607eef195d" alt="Memory of Year 편지 작성 화면" width="180" /><br/><sub><b>4. 편지 작성</b></sub></td>
  </tr>
</table>

*(위 GIF는 2024년 팀 시연에 사용한 프론트엔드 화면이며, 현재 저장소에는 백엔드 API 소스만 포함합니다.)*

## 시스템 구조

```mermaid
flowchart LR
  Client["프론트엔드 앱<br/>JWT 인증"] --> API["Spring Boot 백엔드<br/>앨범 · 사진 · 편지 API"]
  API -->|소유권 검사 · 타인 수정 403| MySQL["MySQL<br/>회원 · 앨범 · 편지 메타데이터"]
  API -->|HTTP PUT · ListObjects| S3["AWS S3<br/>사진 파일 저장"]
```

## 2026년 후속 회고 및 경계 보강

저장소를 다시 점검했을 때 앨범 수정 요청이 인증 사용자의 소유권을 끝까지 검사하지 않는 경계와, H2 전용 실행 · S3 HTTP 요청 경계 검증 누락이 확인되어 별도 후속 작업으로 보강했습니다.

| 확인한 경계 | 검증 내용 | 근거 테스트 |
|---|---|---|
| 타인 앨범 수정 차단 | HTTP `403` 응답과 앨범 제목 불변 확인 | [`AlbumAuthorizationIntegrationTest`](src/test/java/com/demo/album/controller/AlbumAuthorizationIntegrationTest.java) |
| 실제 MySQL 방언 · 제약 | MySQL Testcontainers에서 소유권 · 연관 조회 확인 | [`AlbumMySqlIntegrationTest`](src/test/java/com/demo/album/AlbumMySqlIntegrationTest.java) |
| AWS S3 HTTP 경계 | MockWebServer로 PUT body · ListObjects 변환 확인 | [`S3HttpBoundaryTest`](src/test/java/com/demo/album/service/S3HttpBoundaryTest.java) |

## 실행 방법

```bash
# 기본 실행 (H2 · Swagger UI: http://localhost:8080/swagger-ui.html)
./gradlew bootRun

# MySQL 함께 실행 · 테스트
docker compose up --build
./gradlew test
```

## 한계 및 문서

- 2024년 기여는 [원본 팀 저장소 작성자 커밋](PROVENANCE.md#공개-코드로-확인되는-2024년-기여)으로 확인 가능하며, 스티커 기능과 제품 전체를 개인 기여로 적지 않습니다.
- 2026년 테스트 보강 결과를 2024년 팀 성과로 소급하지 않으며, 원자료가 없는 과거 성능 수치 · 운영 사용자 수 · 수상 결과는 주장하지 않습니다.
- **문서**: [`PROVENANCE.md`](PROVENANCE.md) · [`docs/VERIFICATION.md`](docs/VERIFICATION.md)
