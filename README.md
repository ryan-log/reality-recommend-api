# Realty Recommend

부동산 맞춤 매물 추천 및 단지 정보 조회를 위한 백엔드 API 서비스입니다. Kotlin과 Spring Boot 3를 기반으로 하며, JPA와 MyBatis를 혼합하여 데이터 접근 효율성을 높였고, Retrofit2를 통해 외부 API 연동을 처리합니다.

## 🛠 기술 스택
- **언어**: Kotlin 1.8.21 (JDK 17)
- **프레임워크**: Spring Boot 3.1.0
- **데이터 저장소**: 
  - **Spring Data JPA**: 엔티티 관리 및 영속성 레이어 처리
  - **MyBatis 3**: 복잡한 쿼리 최적화 및 매퍼 관리
  - **Database**: MariaDB (운영/개발), H2 (로컬 테스트용)
- **외부 통신**: Retrofit2 (HTTP Client), Slack API (알림 연동)
- **문서화**: Springdoc OpenAPI 2.0.2 (Swagger UI)
- **빌드 도구**: Gradle (Kotlin DSL)
- **인프라**: Docker, Docker Compose

## 📂 프로젝트 구조
```text
/
├── realty-recommend-api/    # 메인 애플리케이션 모듈
│   ├── src/main/kotlin/     # Kotlin 소스 코드
│   │   └── realty/recommend/
│   │       ├── config/      # 설정 클래스 (JPA, MyBatis, Retrofit, Security 등)
│   │       ├── controller/  # API 컨트롤러 레이어
│   │       ├── domain/      
│   │       │   ├── database/    # JPA 엔티티 클래스
│   │       │   ├── dto/         # 데이터 전송 객체 (Request/Response)
│   │       │   └── repository/  # Repository 인터페이스 (JPA, MyBatis Mapper 인터페이스)
│   │       ├── exception/   # 전역 예외 처리 및 공통 응답 구조
│   │       └── service/     # 비즈니스 로직 레이어
│   └── src/main/resources/  # 설정 파일 및 MyBatis 매퍼 XML
├── Dockerfile               # 운영 환경(Prod) 빌드 및 배포 설정
├── Dockerfile-dev           # 개발 환경(Dev) 빌드 및 배포 설정
├── dev-avm-api.yml          # 개발 환경용 Docker Compose
└── prod-avm-api.yml         # 운영 환경용 Docker Compose
```

## 🚀 주요 API 엔드포인트
| 기능 | 메서드 | 경로 | 설명 |
| :--- | :---: | :--- | :--- |
| 맞춤 매물 추천 | `POST` | `/get-house-rec` | 사용자 맞춤 조건에 따른 추천 매물 리스트 반환 |
| 단지 코드 조회 | `POST` | `/list-danji-code` | 요청 조건에 맞는 단지 코드 및 정보 리스트 조회 |
| 해시태그 검색 | `POST` | `/search-hash-tags` | 검색어 기반 관련 해시태그 및 가중치 계산 |
| 헬스 체크 | `GET` | `/health` | 애플리케이션 가동 상태 확인 |
| 스트레스 테스트 | `GET` | `/stress` | 간단한 로직 부하 확인용 엔드포인트 |

## ⚙️ 실행 및 배포 가이드

### 환경별 설정 (Profiles)
- **Local**: `application-local.yml` (로컬 개발 환경)
- **Dev**: `application-docker.yml` (개발 서버 환경)
- **Prod**: `application-prod.yml` (운영 서버 환경)

### 로컬 실행 방법
```bash
cd realty-recommend-api
./gradlew bootRun --args='--spring.profiles.active=local'
```

### Docker Compose 배포
**개발 환경 (Dev):**
```bash
docker-compose -f dev-avm-api.yml up --build -d
```

**운영 환경 (Prod):**
```bash
docker-compose -f prod-avm-api.yml up --build -d
```

## 📝 상세 정보
- **Swagger UI**: 서버 구동 후 `http://localhost:8080/swagger-ui/index.html` 접속 (포트는 환경별로 상이)
- **로깅 시스템**: Logback을 사용하며, `src/main/resources` 내의 `logback-local.xml` 등을 통해 환경별 로그 레벨 관리
- **에러 알림**: 시스템 예외 발생 시 Slack API를 통해 실시간 알림 전송 기능 포함