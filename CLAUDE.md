# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Tổng quan

Backend của mạng xã hội **Flowzone** (tên cũ: fsocial): một ứng dụng Spring Boot 3.4.1 / Java 21 duy nhất (Maven `com.flowzone:flowzone`, main class `com.flowzone.FlowzoneApplication`), tổ chức theo kiểu **modular monolith**. Package gốc đã đổi từ `com.fsocial` sang `com.flowzone`; vài chỗ vẫn giữ tên cũ có chủ đích: domain `fsocial.online` (CORS, mail Resend), Firebase project `fsocial-3cbca`, và các FQCN `com.fsocial.*` trong `idClassMapping` của `RabbitMQConfig`. Dự án đang giữa quá trình migrate từ cấu trúc layered cũ (`com.fsocial.postservice.*`) + MongoDB sang module theo feature + PostgreSQL/JPA. Các tài liệu trong `docs/` (BRD feed, feed-scoring-analysis) viết từ thời MongoDB — logic vẫn đúng, nhưng phần lưu trữ giờ là Postgres.

Code comment, log và tài liệu chủ yếu bằng tiếng Việt; message trả về API bằng tiếng Anh.

## Công nghệ & phiên bản

Phiên bản thực tế do Maven resolve (phần lớn do BOM của Spring Boot 3.4.1 và Spring AI quản lý). Khi tra tài liệu hay ví dụ, chọn đúng major.minor dưới đây. Sau khi sửa `pom.xml`, kiểm tra lại bằng `./mvnw dependency:list` hoặc `./mvnw dependency:tree`.

| Nhóm | Công nghệ | Phiên bản | Ghi chú |
|---|---|---|---|
| Runtime / build | Java | 21 | Image Docker: Amazon Corretto 21 |
| | Maven (wrapper) | 3.9.9 | |
| Framework | Spring Boot | 3.4.1 | Jakarta EE 10 (`jakarta.*`, không phải `javax.*`) |
| | Spring Framework (Web MVC, WebSocket, Messaging) | 6.2.1 | Embedded Tomcat 10.1.34 |
| Security | Spring Security (OAuth2 Resource Server) | 6.4.2 | |
| | Nimbus JOSE + JWT | 9.37.3 | Dùng để ký và verify access token. `jjwt` 0.12.6 có trong pom nhưng **không** được dùng |
| Persistence | Spring Data JPA | 3.4.1 | |
| | Hibernate ORM | 6.6.4.Final | Jakarta Persistence 3.1 |
| | PostgreSQL JDBC driver | 42.7.4 | DB chạy image `postgis/postgis` (version lấy từ biến `POSTGIS_VERSION`) |
| | Flyway (+ `flyway-database-postgresql`) | 10.20.1 | |
| Cache | Spring Data Redis + Lettuce | 3.4.1 / 6.4.1 | Redisson 3.45.0 có trong pom nhưng chưa dùng |
| Messaging | Spring AMQP / Spring Rabbit | 3.2.1 | RabbitMQ (CloudAMQP, SSL) |
| AI | Spring AI (BOM) | 1.1.8 | Dùng `ChatClient` + `spring-ai-openai` trỏ tới Gemini (endpoint OpenAI-compatible). Starter pgvector có trong pom nhưng chưa dùng |
| Mapping / codegen | MapStruct | 1.6.3 | |
| | Lombok | 1.18.48 | Kèm `lombok-mapstruct-binding` 0.2.0 |
| JSON | Jackson | 2.18.2 | |
| API docs | springdoc-openapi (webmvc-ui) | 2.8.5 | Swagger UI 5.18.3 |
| Tích hợp ngoài | Cloudinary (`cloudinary-http5`) | 2.0.0 | Upload media |
| | Firebase Admin SDK | 9.4.3 | Push FCM |
| | Resend Java + Spring Mail (`JavaMailSender`) | 4.28.0 / Boot 3.4.1 | Gửi mail. SendGrid 4.10.2 có trong pom nhưng không dùng |
| | Google API Client | 2.2.0 | Verify Google id_token. `google-api-services-people` có trong pom nhưng không dùng |
| Tiện ích | uuid-creator | 5.3.7 | Sinh UUIDv7 cho ID entity |
| | java-dotenv | 5.2.2 | Nạp `.env` |
| Test | JUnit Jupiter / Mockito / AssertJ | 5.11.4 / 5.14.2 / 3.26.3 | Kèm `spring-security-test` |
| Hạ tầng phụ | Martin (MapLibre tile server) | lấy từ `MARTIN_VERSION` | Chỉ có trong `docker-compose.yml` |

## Lệnh thường dùng

Dùng Maven wrapper (`./mvnw` trong Git Bash, `.\mvnw.cmd` trong PowerShell). Không có linter/formatter nào được cấu hình.

```bash
./mvnw clean package -DskipTests        # build jar (Dockerfile cũng build như vậy)
./mvnw spring-boot:run                  # chạy app, cần file .env ở root (xem phần Cấu hình)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev,role-seed   # seed role USER/ADMIN + permission (RoleSedd)

./mvnw test                                                   # toàn bộ test
./mvnw test -Dtest=ScoringServiceTest                         # một class
./mvnw test -Dtest=ScoringServiceTest#globalScore_engagementWeights   # một method

docker compose up -d database           # Postgres (image PostGIS) local; service martin là vector tile server
```

Swagger UI: `http://localhost:8080/api/v1/docs` (profile dev). Context path khác nhau giữa profile: dev là `/api/v1`, pro là `/api/v1/post`.

Project target Java 21. Chạy Maven bằng JDK mới hơn (vd 27) vẫn build được, nhưng Mockito/Byte Buddy không mock được interface như `EntityManager` → `MediaBeanWiringTest` lỗi; dùng JDK 21 cho `JAVA_HOME` khi chạy test.

**Lưu ý về test:** các test `@SpringBootTest` (`FlowzoneApplicationTests`, `MigrationSanityTest`) kết nối tới Postgres/Redis/RabbitMQ **thật** lấy từ `.env` — không có Testcontainers. Chúng dùng `@Transactional` để rollback. Các test thuần (`feed/internal/*`, `MediaBeanWiringTest`) và test slice `@WebMvcTest` (`RbacEndpointSecurityTest`: nạp `AppConfig` thật, tự ký token HS256) không cần hạ tầng — ưu tiên viết test kiểu này khi có thể.

## Cấu hình & môi trường

- `.env` ở root được `FlowzoneApplication.main()` nạp vào System properties (biến môi trường thật được ưu tiên hơn). Test không đi qua `main()` nên dùng `DotenvTestEnvironmentPostProcessor` (đăng ký trong `src/test/resources/META-INF/spring.factories`) để làm việc tương tự.
- `application.yml` chỉ chọn profile từ `SPRING_PROFILES_ACTIVE`; toàn bộ cấu hình nằm trong `application-dev.yml` và `application-pro.yml`. Thêm key cấu hình mới thì phải thêm vào **cả hai** file. Hai profile khác nhau ở vài chỗ quan trọng (context path, `jwt.duration` 3 phút ở dev vs 60 phút ở pro, log level).
- `.gitignore` bỏ qua mọi `*.yml` trừ `src/main/resources/application*.yml` — `docker-compose.yml` vì thế không được track.
- `logs/` do logback ghi ra (`logback-spring.xml`) — không commit thay đổi trong thư mục này.

## Kiến trúc

### Module

Mỗi feature là một package `com.flowzone.<module>`. Module mới tạo theo cấu trúc mẫu dưới đây (thư mục con nào không cần thì bỏ):

```
com.flowzone/
├── shared/                         # Hạ tầng dùng chung: config, security, exception, response, persistence, redis, mail, util
└── <module>/
    ├── api/                        # PUBLIC — phần duy nhất module khác được import
    │   ├── <Xxx>Api.java           # interface: các thao tác module khác được phép gọi
    │   ├── <Xxx>DTO.java           # DTO/record xuất hiện trong chữ ký của <Xxx>Api
    │   └── <Xxx>Type.java          # enum dùng chung
    └── internal/                   # PRIVATE — chỉ chính module này dùng
        ├── controller/             # REST (@RestController) / STOMP (@MessageMapping) endpoint
        ├── service/
        │   ├── <Xxx>Service.java       # interface nghiệp vụ nội bộ
        │   ├── <Xxx>ServiceImpl.java   # logic nghiệp vụ, @Transactional
        │   └── <Xxx>ApiImpl.java       # class RIÊNG implement <Xxx>Api
        ├── repository/             # Spring Data JPA repository
        ├── entity/                 # JPA entity, kế thừa AbstractEntity
        ├── dto/                    # request/response của controller
        ├── mapper/                 # MapStruct: entity <-> DTO
        ├── consumer/               # @RabbitListener
        ├── scheduler/              # @Scheduled job
        └── config/ enums/ util/ client/   # cấu hình bean, enum nội bộ, helper, HTTP client ra ngoài
```

**`api/` — hợp đồng public**
- Chỉ khai báo, không chứa logic: interface `<Xxx>Api` cùng các DTO/record/enum mà chữ ký của nó cần. Một module có thể có nhiều interface (vd `RoleApi`, `FinWalletApi`).
- Chữ ký method chỉ dùng kiểu nằm trong `api/` của chính module, trong `shared`, hoặc của JDK. Không trả về/nhận entity hay DTO của `internal/`, vì như thế module gọi sẽ buộc phải import `internal`.
- Khi module khác cần dữ liệu hay thao tác mới: thêm method vào đây. Ưu tiên method batch (vd `getOwners(List<String>)`) để tránh N+1.
- Publisher sự kiện RabbitMQ để module khác phát event (`NotificationEvent`, `InteractionEventPublisher`) hiện cũng đặt ở `api/`.

**`internal/` — cài đặt**
- `controller/`: lấy userId từ JWT, validate input, gọi service, trả `ApiResponse<T>`.
- `service/`: logic nghiệp vụ và ranh giới transaction (association LAZY phải load ở đây vì `open-in-view: false`). Cần module khác thì inject `<Xxx>Api` của module đó.
- `<Xxx>ApiImpl`: class riêng (mẫu: `media/internal/service/MediaApiImpl`), chỉ ủy quyền sang service/repository và map kết quả sang DTO của `api/`. **Không** để `<Xxx>ServiceImpl` implement luôn `<Xxx>Api` — interface public và nghiệp vụ nội bộ phải tách được độc lập.
- `entity/` + `repository/`: đổi entity thì phải có migration Flyway (xem phần Persistence). Entity mới không tạo quan hệ JPA (`@ManyToOne`, `@OneToMany`…) sang entity của module khác; chỉ lưu ID dạng `String`.
- `dto/`, `mapper/`, `consumer/`, `scheduler/`: chỉ phục vụ nội bộ module.

**Quy tắc phụ thuộc giữa module (bắt buộc với mọi code mới)**
1. Module khác chỉ được gọi qua `com.flowzone.<module>.api.*`. **Cấm** import bất cứ thứ gì trong `com.flowzone.<module>.internal.*` của module khác: entity, repository, service, DTO, enum, mapper.
2. Mỗi interface `<Xxx>Api` được implement ở một class riêng `<Xxx>ApiImpl` trong `internal/service/`.
3. `api/` chưa có thứ cần dùng → thêm method vào `<Xxx>Api` của module đích và implement trong `<Xxx>ApiImpl`. Không "đi tắt" vào `internal`.

**Hiện trạng code cũ** (không lấy làm mẫu): vẫn còn nhiều import chéo vào `internal`, quan hệ JPA xuyên module (`Post.owner → User`, `Post.media ↔ Attachments`, `Comment.post → Post`), một số `<Xxx>Api` trả về entity (`UserApi`, `MediaApi`, `RoleApi`) hoặc DTO internal (`FeedApi`), và một số `<Xxx>ServiceImpl` implement luôn `<Xxx>Api`. Một phần đã đánh dấu `TODO(modulith)`. Khi sửa vào những chỗ này thì chuyển dần về đúng quy tắc trên, không thêm vi phạm mới.

### Persistence (PostgreSQL + JPA + Flyway)

- `spring.jpa.hibernate.ddl-auto: validate` — mọi thay đổi entity **bắt buộc** đi kèm migration Flyway mới trong `src/main/resources/db/migration/V{n}__mo_ta.sql` (đánh số tiếp theo số lớn nhất hiện có; không sửa migration đã chạy). Schema lệch thì app không khởi động được.
- Entity kế thừa `shared/persistence/AbstractEntity<T>`: `id` String sinh bằng UUIDv7 (`UuidV7Generator`), `createdBy`/`updatedBy` tự điền qua Spring Data auditing (`ApplicationAuditAware`), `createdAt` mặc định `now()`.
- `open-in-view: false` → association LAZY phải được load trong `@Transactional` của service, không phải ở controller/mapper.
- Query feed dùng constructor projection (`select new ...PostFeedRow(...)`) để lấy kèm đếm like/comment và `isLikedByRequester` trong một query; `Post.tags` là cột `text[]` của Postgres.
- Xóa post dựa vào `ON DELETE CASCADE` ở DB cho attachments/comment/like. Nếu các entity con còn managed trong persistence context thì flush sẽ ném `TransientObjectException` — xóa trong context chỉ có Post (xem `MigrationSanityTest.deletingPost_cascadesLikeTagMedia`). Đừng gọi `save()` (merge) trên một Post đang managed có chứa `Attachments` transient — Hibernate sẽ thay bằng bản rỗng; persist attachments qua `AttachmentsRepository`.

### Quy ước API

- Controller trả về `ApiResponse<T>` (`statusCode`, `message`, `dateTime`, `data`), dựng bằng builder.
- Lỗi nghiệp vụ: `throw new AppException(StatusCode.X)`. `StatusCode` (implements `CodeEnum`) gói mã lỗi ứng dụng + message + HTTP status; `GlobalExceptionHandler` chuyển thành response. Lỗi mới → thêm hằng vào `StatusCode`.
- DI: `@RequiredArgsConstructor` + `@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)`. MapStruct có `defaultComponentModel=spring` cấu hình sẵn trong `pom.xml` (kèm `lombok-mapstruct-binding`).

### Bảo mật

- OAuth2 Resource Server với JWT do chính module `auth` phát hành (`JwtServiceImpl`, HMAC bằng `JWT_SIGNER_KEY`). User hiện tại: `@AuthenticationPrincipal Jwt jwt` → `jwt.getSubject()` là userId. Role lấy từ claim `scope`, được thêm tiền tố `ROLE_` → dùng `@PreAuthorize("hasRole('ADMIN')")`.
- `shared/security/CustomJwtDecode` bọc `NimbusJwtDecoder`: verify chữ ký HS256 bằng bytes của `jwt.signerKey` (cùng cách `JwtServiceImpl` ký), bắt buộc có `exp` và chưa hết hạn. Nếu đổi thuật toán/cách ký trong `JwtServiceImpl` thì phải đổi decoder theo (test: `CustomJwtDecodeTest`). Logout chỉ vô hiệu refresh token; access token vẫn dùng được tới khi hết hạn.
- Endpoint public khai báo trong `AppConfig.PUBLIC_ENDPOINTS` (có cả `/auth/**`, `/internal/**`, `/ws/**`); còn lại đều yêu cầu Bearer token. `/role/**` và `/permission/**` chỉ dành cho ADMIN (`@PreAuthorize` trên mọi method; test: `RbacEndpointSecurityTest`) — role/permission ban đầu được tạo bằng profile `role-seed`, không qua API.
- WebSocket STOMP ở `/ws`: handshake là public, xác thực thực sự diễn ra ở frame CONNECT qua `StompAuthChannelInterceptor`. Broker đơn giản `/topic`, `/queue`; prefix app `/app`, user `/user`. Dùng cho `chat` (`/user/queue/messages`, `/queue/errors`, trạng thái online) và `ai` (chat với trợ lý).

### Bất đồng bộ (RabbitMQ)

Exchange/queue khai báo trong `shared/config/RabbitMQConfig`, tên nằm ở enum `shared/messaging/AMQPConst`:
- Xóa post → fanout `post.delete.exchange` → `media` `AttachmentsConsumer` dọn file.
- Tương tác (`LIKE`/`UNLIKE`/`COMMENT`/`SHARE`) → `InteractionEventPublisher` → fanout `interaction.fanout.exchange` → `feed` `ScoreUpdateConsumer` (global score) + `InterestUpdateConsumer` (interest graph của user).
- Thông báo → `NotificationEvent.publishCreateNotification` → direct exchange `notification` → `NotificationConsumer` → lưu notification (gộp theo nhóm). Push FCM nằm riêng ở `FcmServiceImpl`.

**Bẫy:** message converter Jackson dùng header `__TypeId__` = FQCN của class. Khi di chuyển/đổi tên một DTO được gửi qua RabbitMQ, phải thêm FQCN cũ vào `idClassMapping` trong `RabbitMQConfig`, nếu không message còn tồn trong queue sẽ không deserialize được. Các khóa `com.fsocial.*` trong đó là FQCN cũ (trước khi đổi package) — đừng find-replace chúng sang `com.flowzone`.

### Feed gợi ý

`feed` xây timeline cá nhân hóa: điểm global (engagement có trọng số like/comment/share, trừ phạt theo tuổi bài) + interest graph theo hashtag (70% exploit theo trọng số tag, phần còn lại explore), loại bỏ bài đã xem (`SeenPost`). Scheduler: `InterestDecayScheduler` (02:00) và `SeenPostPurgeScheduler` (03:00). Công thức và tiêu chí nghiệm thu (mã `AC-*` trong tên test) ở `docs/feed-scoring-analysis.md` và `docs/BRD_Feed_Recommendation_MongoDB.md`.

### Tích hợp ngoài

- **AI** (`ai`): Spring AI OpenAI starter trỏ tới endpoint OpenAI-compatible của Gemini (`GEMINI_KEY`, `OPEN_BASE_URL`, `COMPLETIONS_PATH`, `MODEL`). System prompt ở `AIChatConfig`; toàn bộ nội dung FAQ (`FaqApi.findAllContents()`) được nhét vào phần CONTEXT — không dùng vector search dù starter pgvector có trong classpath.
- **Redis** (`shared/redis/RedisService` hoặc `StringRedisTemplate` trực tiếp): OTP đăng ký/đặt lại mật khẩu (`RedisKeyType`), trạng thái ban, trạng thái online của chat, dedup feed following (`viewedFollowing:{userId}`).
- **Cloudinary** (upload media), **Firebase Admin** (FCM; service account ở `src/main/resources/firebase/`, đã gitignore), **Resend** + SMTP Gmail (mail), **Google API client** (verify id_token khi đăng nhập Google).
