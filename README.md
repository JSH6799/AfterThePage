# After the Page

[日本語版 README](README_JA.md)

**After the Page**는 독서 기록을 관리하고, 독서 과정과 감상을 공유할 수 있는 독서 기록 웹 애플리케이션입니다.

도서 검색부터 개인 서재 관리, 독서 기록 작성, 독서 캘린더, 독서 목표 설정까지 독서와 관련된 기능을 하나의 서비스에서 이용할 수 있습니다.

---

## 1. 프로젝트 개요

| 항목 | 내용 |
|---|---|
| 프로젝트명 | After the Page |
| 개발 기간 | 2026.12.01 ~ 2026.12.14 |
| 개발 인원 | 1명 |
| 개발 형태 | 개인 프로젝트 |
| 서비스 유형 | 독서 기록 웹 애플리케이션 |

## 2. 주요 기능

### 회원 기능
- 회원가입 및 로그인
- 프로필 관리
- 프로필 이미지 변경
- 회원 탈퇴

### 도서 기능
- 도서 목록 및 검색
- 도서 상세 정보 조회
- 저자 및 태그 기반 검색
- 도서 등록 신청
- 도서 신청 내역 확인

### 개인 서재
- 도서 개인 서재에 추가
- 독서 상태 관리
- 읽기 전, 읽는 중, 완독, 중단 상태 관리

### 독서 기록
- 독서 세션 생성 및 관리
- 독서 메모 작성, 수정, 삭제
- 인상 깊은 문장 등록
- 독서 기록 이미지 첨부
- 독서 기록 공개 설정
- 공개 독서 기록 조회
- 이모지 리액션 기능

### 독서 캘린더
- 월별 캘린더 조회
- 독서 기간 표시
- 독서 시작일 및 종료일 표시
- 독서 기록이 작성된 날짜 표시
- 날짜별 독서 활동 확인

### 독서 목표
- 독서 목표 설정
- 목표 달성 현황 확인
- 목표 달성률 표시

### 태그 제안
- 신규 태그 제안
- 태그 제안 내역 확인
- 관리자 승인 및 반려

### 문의 및 공지사항
- 문의 등록
- 문의 내역 확인
- 관리자 답변 확인
- 공지사항 목록 및 상세 조회

### 관리자 기능
- 관리자 대시보드
- 회원 관리
- 회원 상세 정보 조회
- 도서 관리
- 도서 신청 관리
- 태그 관리
- 태그 제안 관리
- 문의 관리
- 공지사항 관리

## 3. 기술 스택

### Backend
- Java 21
- Spring Boot 4.0.10
- Spring Security
- MyBatis
- Gradle

### Frontend
- HTML5
- CSS3
- JavaScript
- Thymeleaf
- Bootstrap 5.3.8
- Bootstrap Icons

### Database
- MySQL

### 기타
- Lombok
- Jakarta Validation
- Git / GitHub
- IntelliJ IDEA

## 4. 개발 환경

| 항목 | 내용 |
|---|---|
| IDE | IntelliJ IDEA |
| JDK | Java 21 |
| Framework | Spring Boot 4.0.10 |
| Build Tool | Gradle |
| Database | MySQL |
| Port | 8084 |

## 5. 프로젝트 구조

```text
AfterThePage/
├── src/
│   ├── main/
│   │   ├── java/com/afterthepage/
│   │   │   ├── config/       # 설정
│   │   │   ├── controller/   # 컨트롤러
│   │   │   ├── dto/          # DTO
│   │   │   ├── mapper/       # MyBatis Mapper
│   │   │   ├── security/     # 인증 및 인가
│   │   │   └── service/      # 서비스
│   │   └── resources/
│   │       ├── mapper/       # MyBatis XML
│   │       ├── static/
│   │       │   ├── css/
│   │       │   ├── images/
│   │       │   └── js/
│   │       ├── templates/    # Thymeleaf
│   │       ├── messages.properties
│   │       ├── messages_ko.properties
│   │       └── messages_ja.properties
│   └── test/
├── build.gradle
├── settings.gradle
├── README.md
└── README_JA.md
```

## 6. 데이터베이스 설계

- 데이터베이스명: `afterThePage`
- 테이블 수: 25개
- MySQL 사용
- MyBatis XML Mapper를 통한 SQL 관리

ERD 및 테이블 설계서는 한국어와 일본어 버전으로 작성했습니다.

## 7. 주요 구현 내용

- Spring Security 기반 인증 및 인가
- MyBatis XML Mapper를 활용한 데이터베이스 접근
- Thymeleaf 기반 서버 사이드 렌더링
- Cookie를 이용한 한국어 및 일본어 전환
- 파일 업로드 기능
- 회원 권한에 따른 접근 제어
- 독서 기록 공개 및 비공개 관리
- 이모지 리액션 등록 및 취소
- 관리자 전용 관리 화면
- 독서 캘린더 및 독서 목표 관리

## 8. 실행 방법

### 1) 저장소 클론

```bash
git clone https://github.com/JSH6799/AfterThePage.git
```

### 2) 데이터베이스 준비

MySQL에 `afterThePage` 데이터베이스를 생성하고 필요한 테이블을 준비합니다.

### 3) 애플리케이션 설정

`src/main/resources/application-example.properties`를 참고하여 로컬 환경용 `application.properties`를 설정합니다.

데이터베이스 접속 정보 등 환경에 맞는 설정값을 입력해야 합니다.

### 4) 애플리케이션 실행

Windows 환경:

```bash
gradlew.bat bootRun
```

### 5) 브라우저 접속

```text
http://localhost:8084
```

## 9. 향후 개선 사항

- AWS를 이용한 서비스 배포
- 테스트 코드 확장
- UI/UX 지속적인 개선
- 반응형 화면 개선

## 10. 문서

- [한국어 README](README.md)
- [日本語版 README](README_JA.md)

---

**After the Page**  
*책을 읽은 뒤에도, 나만의 기록은 계속됩니다.*