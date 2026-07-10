# Memory of Year provenance

이 문서는 원본 2024 협업 저장소의 공개 이력, 현재 저장소의 후속 작업, 저장소 밖에서 사용자가
확인한 사실을 서로 구분합니다.

## 공개 원본

- 원본 저장소: [`2024GanzithonPYTHON/7_Ganzi_BackEnd`](https://github.com/2024GanzithonPYTHON/7_Ganzi_BackEnd)
- 현재 저장소 최초 squash: [`9742f3a`](https://github.com/sjh9714/memory_of_year/commit/9742f3a2ad6f9828b0ae184134218819370d1885)

현재 저장소는 `Clean history`라는 단일 squash에서 시작하므로, 이 저장소의 contributor 수만으로
당시 협업 인원이나 역할을 추론하지 않습니다. 기여 귀속은 원본 저장소의 작성자 커밋을 기준으로 합니다.

## 본인 작성으로 확인되는 2024 기반

| 원본 커밋 | 공개 diff로 확인되는 범위 |
| --- | --- |
| [`1ad1bf5`](https://github.com/2024GanzithonPYTHON/7_Ganzi_BackEnd/commit/1ad1bf5cee6bf2d0c27a5e3f0e751d4af9a26b79) | Spring 프로젝트 초기 설정, 회원가입·로그인, User/JWT/security 기반 |
| [`ec5e071`](https://github.com/2024GanzithonPYTHON/7_Ganzi_BackEnd/commit/ec5e0712bd8117af92a2438af14a1c9e80898c10) | Album entity/repository/service/controller와 관련 테스트 기반 |
| [`4df0379`](https://github.com/2024GanzithonPYTHON/7_Ganzi_BackEnd/commit/4df0379159c025e55b2eb62ef0882c982351c86a) | LetterController 시작 |
| [`d1a5b5e`](https://github.com/2024GanzithonPYTHON/7_Ganzi_BackEnd/commit/d1a5b5eb314f0f10a127b873cd72fbcd1d22fa9b) | Letter·Photo entity/repository/service와 PhotoController 기반 |

따라서 포트폴리오에서 안전하게 설명할 수 있는 초기 기여 범위는 인증, 앨범, 편지, 사진의
백엔드 기반입니다. 스티커, 전체 제품, 모든 후속 기능을 2024년 개인 기여로 확장하지 않습니다.

## 현재 저장소의 후속 작업

2026년 리팩터링·테스트·MySQL/Docker·문서 작업은 현재 저장소에서 개인적으로 수행한 후속
hardening입니다. 이것을 2024년 팀 기간의 결과나 당시 운영 경험으로 합치지 않습니다.

## 사용자 확인 사실

저장소 소유자는 당시 프론트엔드 데모 화면이 실제 백엔드 흐름과 연결되어 동작했음을 확인했습니다.
README의 화면은 그 데모 맥락을 보여주기 위한 자료입니다. 이는 공개 원본 코드 이력과 다른 종류의
근거이므로 다음을 의미하지 않습니다.

- 현재 저장소에 프론트엔드 소스가 포함되어 있다는 주장
- 공개 production 배포가 있었다는 주장
- 팀 인원이나 역할 분포에 대한 주장
- 실제 사용자 수나 장기 운영 기간에 대한 주장

## 주장 경계

- 확인되지 않은 팀 규모, 직책, 수상, 배포 URL을 만들지 않습니다.
- load-test script만으로 성능 수치를 측정 완료로 공개하지 않습니다.
- S3 mock/HTTP boundary 테스트를 실제 AWS 운영 이력으로 표현하지 않습니다.
