# Memory of Year 근거 기록

Memory of Year의 2024년 팀 경험과 2026년 후속 작업을 섞지 않기 위한 문서입니다. 공개 코드로 확인되는 사실과 저장소 소유자가 확인한 경험을 구분합니다.

## 공개 코드로 확인되는 2024년 기여

- 원본 팀 저장소: [`2024GanzithonPYTHON/7_Ganzi_BackEnd`](https://github.com/2024GanzithonPYTHON/7_Ganzi_BackEnd)
- 현재 저장소 최초 squash: [`9742f3a`](https://github.com/sjh9714/memory_of_year/commit/9742f3a2ad6f9828b0ae184134218819370d1885)

| 원본 커밋 | 확인되는 범위 |
| --- | --- |
| [`1ad1bf5`](https://github.com/2024GanzithonPYTHON/7_Ganzi_BackEnd/commit/1ad1bf5cee6bf2d0c27a5e3f0e751d4af9a26b79) | Spring 초기 설정, 회원가입·로그인, User/JWT/security 기반 |
| [`ec5e071`](https://github.com/2024GanzithonPYTHON/7_Ganzi_BackEnd/commit/ec5e0712bd8117af92a2438af14a1c9e80898c10) | Album entity/repository/service/controller와 테스트 기반 |
| [`4df0379`](https://github.com/2024GanzithonPYTHON/7_Ganzi_BackEnd/commit/4df0379159c025e55b2eb62ef0882c982351c86a) | LetterController 시작 |
| [`d1a5b5e`](https://github.com/2024GanzithonPYTHON/7_Ganzi_BackEnd/commit/d1a5b5eb314f0f10a127b873cd72fbcd1d22fa9b) | Letter·Photo entity/repository/service와 PhotoController 기반 |

따라서 안전하게 설명할 수 있는 개인 기여는 인증, 앨범, 편지, 사진의 백엔드 기반입니다. 현재 저장소의 contributor 수나 squash history로 당시 팀 구성과 기여 비율을 추론하지 않습니다.

## 저장소 소유자가 확인한 2024년 맥락

다음 내용은 공개 Git history가 아니라 프로젝트 참여자의 경험 확인에 근거합니다.

- 2024 멋쟁이사자처럼 데모데이를 위해 약 2개월 진행했습니다.
- 팀은 7명으로, 디자인 1명·프론트엔드 2명·백엔드 4명이었습니다.
- 위 API를 프론트엔드 화면에 연결했습니다.
- AWS EC2, DB, S3와 HTTPS를 직접 구성했습니다.
- 팀 시연은 배포된 API를 연결한 화면으로 진행했습니다.
- README의 GIF는 당시 팀 데모 화면입니다.

이 사실은 코드 작성 범위를 넓히는 근거로 사용하지 않습니다. 또한 현재 공개 서버, 장기 운영, 실사용자 수, 가용성이나 성능을 뜻하지 않습니다.

## 2026년 후속 작업

2026년에는 현재 저장소에서 개인적으로 리팩터링과 검증을 진행했습니다.

- 앨범 수정에 소유권 검사를 추가했습니다.
- 타인 수정 차단을 HTTP 통합 테스트로 고정했습니다.
- MySQL Testcontainers에서 소유권과 entity graph 조회를 확인했습니다.
- MockWebServer에서 S3 SDK의 업로드·목록 HTTP 경계를 확인했습니다.

후속 작업 merge commit: [`f640957`](https://github.com/sjh9714/memory_of_year/commit/f640957ec86709132fa53341059e2c36cf0734fb)

이 작업을 2024년 팀 기간의 결과로 합치지 않습니다.

## 주장하지 않는 것

- 스티커 기능이나 제품 전체를 혼자 구현했다는 주장
- 2026년 테스트가 2024년 당시에도 존재했다는 주장
- 현재 접근 가능한 production 배포 URL
- 사용자 수, 운영 기간, 수상, 운영 성능
- k6 스크립트만으로 계산한 성능 개선 수치
