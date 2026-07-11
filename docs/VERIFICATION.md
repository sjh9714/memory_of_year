# 현재 검증 범위

이 문서는 2026년 현재 저장소에서 재현할 수 있는 테스트만 다룹니다. 2024년 팀 시연과 AWS 배포 경험은 [`PROVENANCE.md`](../PROVENANCE.md)의 owner-confirmed 항목으로 따로 관리합니다.

## 대표 시나리오

| 질문 | 테스트 | 확인 방법 |
| --- | --- | --- |
| 앨범 소유자가 수정할 수 있는가 | `AlbumAuthorizationIntegrationTest.ownerCanUpdateAlbum` | HTTP 성공과 저장된 제목 확인 |
| 타인이 앨범 ID를 알면 수정할 수 있는가 | `AlbumAuthorizationIntegrationTest.otherUserCannotUpdateAlbum` | HTTP 403과 기존 제목 유지 확인 |
| 같은 경계가 MySQL에서도 유지되는가 | `AlbumMySqlIntegrationTest.ownershipBoundaryPersistsOnMySql` | MySQL Testcontainers에서 예외와 영속 상태 확인 |
| MySQL에서 owner·letter 관계를 읽을 수 있는가 | `AlbumMySqlIntegrationTest.albumSummaryLoadsOwnerAndLettersOnMySql` | entity graph 결과의 owner와 letter count 확인 |
| S3 업로드 요청이 의도한 bucket/key/body를 보내는가 | `S3HttpBoundaryTest.uploadUsesExpectedHttpBoundary` | AWS SDK가 보낸 실제 HTTP 요청 검사 |
| S3 목록 응답을 서비스 URL로 바꾸는가 | `S3HttpBoundaryTest.listParsesS3XmlResponse` | ListObjects XML 응답 parsing 확인 |

## 실행

전체 테스트:

```bash
./gradlew test
```

Docker가 실행 중이면 MySQL Testcontainers 테스트도 함께 실행됩니다. Docker를 사용할 수 없는 환경에서는 해당 테스트가 skip되므로, CI 결과를 해석할 때 실행 여부를 확인해야 합니다.

특정 경계만 다시 실행할 수 있습니다.

```bash
./gradlew test --tests '*AlbumAuthorizationIntegrationTest'
./gradlew test --tests '*AlbumMySqlIntegrationTest'
./gradlew test --tests '*S3HttpBoundaryTest'
```

## 해석 경계

- MockWebServer 검증은 AWS SDK의 HTTP 요청·응답 변환을 확인합니다. 실제 AWS 운영 이력을 증명하지 않습니다.
- MySQL Testcontainers는 현재 schema와 dialect 경계를 확인합니다. 운영 DB의 성능이나 가용성을 측정하지 않습니다.
- `load-test/`의 k6 파일은 시나리오 입력입니다. 실행 환경과 raw 결과가 없으므로 성능 evidence로 사용하지 않습니다.
