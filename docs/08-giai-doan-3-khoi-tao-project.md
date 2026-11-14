# 08. GIAI ĐOẠN 3 – KHỞI TẠO PROJECT SPRING BOOT

> Mục tiêu: tạo project Spring Boot **3.5.16** (Java 21, Maven) trong thư mục `2410060219-cun-cung`, kết nối SQL Server database `CunCungDB` bằng login `cuncung_app`, chạy được trang **http://localhost:8080** hiển thị "Kết nối SQL Server thành công", và tạo sẵn cấu trúc package.

> [!NOTE]
> **Vì sao không dùng Spring Initializr?** Từ năm 2026, start.spring.io chỉ còn cung cấp Spring Boot 4.x. Đề bài bắt buộc **Spring Boot 3.x**, nên ta dùng bản 3.x mới nhất là **3.5.16** (vẫn có trên Maven Central) và tự tạo file `pom.xml`. Kết quả hoàn toàn giống project do Initializr sinh ra. (Quyết định đã thống nhất ngày 12/11/2026.)

---

## TỔNG QUAN CÁC VIỆC

| Việc | Nội dung | Công cụ |
|---|---|---|
| 1 | Tạo database `CunCungDB`, cấp quyền cho `cuncung_app` | SSMS |
| 2 | Đặt biến môi trường `DB_USERNAME`, `DB_PASSWORD` | VS Code Terminal |
| 3 | Tạo `pom.xml` | VS Code |
| 4 | Tạo class khởi động `CunCungApplication` | VS Code |
| 5 | Tạo `application.properties`, `application-dev.properties` | VS Code |
| 6 | Tạo trang kiểm tra kết nối (DTO, Service, Controller, HTML) | VS Code |
| 7 | Chạy ứng dụng, mở http://localhost:8080 | VS Code + trình duyệt |
| 8 | Tạo cấu trúc package còn lại + `.gitignore` | VS Code Terminal |

Cấu trúc sau khi hoàn thành Giai đoạn 3:

```text
2410060219-cun-cung/
├── pom.xml                                   ← Việc 3
├── .gitignore                                ← Việc 8
├── database/
│   ├── 00_create_login.sql                   (GĐ2)
│   └── 01_create_database.sql                ← Việc 1
├── docs/ ...
└── src/main/
    ├── java/com/cuncung/
    │   ├── CunCungApplication.java           ← Việc 4
    │   ├── controller/publicsite/HomeController.java   ← Việc 6
    │   ├── dto/response/DatabaseInfoView.java          ← Việc 6
    │   ├── service/DatabaseInfoService.java            ← Việc 6
    │   └── (các package khác + package-info.java)      ← Việc 8
    └── resources/
        ├── application.properties            ← Việc 5
        ├── application-dev.properties        ← Việc 5
        └── templates/public/home.html        ← Việc 6
```

---

## VIỆC 1 – TẠO DATABASE `CunCungDB`

1. Mở **SSMS 20** → Connect `DESKTOP-78KUFGO\SQLEXPRESS` bằng **Windows Authentication** (☑ Trust server certificate).
2. `File` → `Open` → `File...` → chọn `...\2410060219-cun-cung\database\01_create_database.sql` → **Open**.
3. Nhấn **Execute** (`F5`).
4. **Kết quả mong đợi:**
   - *Messages*: `Đã tạo database CunCungDB.` và `Đã tạo user cuncung_app trong CunCungDB.`
   - *Results*: 2 dòng `cuncung_app | db_datareader` và `cuncung_app | db_datawriter`.
   - Object Explorer → **Databases** → nhấn `F5` → thấy **CunCungDB**.

**Giải thích:** `LOGIN` (Giai đoạn 2) là "chìa khóa vào tòa nhà SQL Server"; `USER` là "chìa khóa vào phòng CunCungDB". Ứng dụng chỉ có quyền **đọc/ghi dữ liệu** (`db_datareader`, `db_datawriter`), **không** có quyền tạo/xóa bảng → an toàn hơn.

---

## VIỆC 2 – ĐẶT BIẾN MÔI TRƯỜNG CHO MẬT KHẨU DATABASE

> **Biến môi trường** (environment variable) = giá trị lưu trong Windows, chương trình đọc khi chạy. Nhờ vậy mật khẩu **không nằm trong source code** (yêu cầu bảo mật mục 9).

Trong **VS Code Terminal**, chạy:

```powershell
[Environment]::SetEnvironmentVariable("DB_USERNAME", "cuncung_app", "User")
[Environment]::SetEnvironmentVariable("DB_PASSWORD", "CunCung@2026", "User")
```

Sau đó **đóng hẳn VS Code và mở lại**, mở Terminal mới, kiểm tra:

```powershell
echo $env:DB_USERNAME
echo $env:DB_PASSWORD
```

**Kết quả mong đợi:** `cuncung_app` và `CunCung@2026`.

---

## VIỆC 3 – TẠO FILE `pom.xml`

**Thao tác:** Explorer → rê chuột lên tên thư mục `2410060219-CUN-CUNG` → nhấn biểu tượng **New File** (📄+) → gõ `pom.xml` → `Enter` → dán nội dung bên dưới → `Ctrl + S`.

- **Vị trí:** thư mục gốc của project.
- **Nhiệm vụ:** "bản khai" của project cho Maven: tên project, phiên bản Java, các thư viện cần dùng, cách build.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <!-- Kế thừa cấu hình chuẩn của Spring Boot 3.5.16:
         quản lý sẵn phiên bản của hàng trăm thư viện, cấu hình plugin build -->
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.5.16</version>
        <relativePath/>
    </parent>

    <!-- Định danh của project -->
    <groupId>com.cuncung</groupId>
    <artifactId>cun-cung</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>Cun Cung</name>
    <description>Cún Cưng – Pet Care &amp; Veterinary Booking System</description>

    <properties>
        <java.version>21</java.version>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <!-- Spring MVC + Tomcat nhúng: nhận request HTTP, trả về trang web -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- Thymeleaf: template engine sinh HTML phía server -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-thymeleaf</artifactId>
        </dependency>

        <!-- Spring Data JPA + Hibernate: làm việc với database bằng đối tượng Java -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>

        <!-- Validation: kiểm tra dữ liệu form (@NotBlank, @Email, @Size...) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- JDBC Driver của Microsoft SQL Server (chỉ cần khi chạy) -->
        <dependency>
            <groupId>com.microsoft.sqlserver</groupId>
            <artifactId>mssql-jdbc</artifactId>
            <scope>runtime</scope>
        </dependency>

        <!-- DevTools: tự khởi động lại ứng dụng khi sửa code (chỉ dùng khi phát triển) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>

        <!-- Lombok: tự sinh getter/setter/constructor bằng annotation -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        <!-- Kiểm thử: JUnit 5, Mockito, AssertJ, Spring Test -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <!-- Khai báo Lombok là annotation processor cho trình biên dịch -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <configuration>
                    <annotationProcessorPaths>
                        <path>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                            <version>${lombok.version}</version>
                        </path>
                    </annotationProcessorPaths>
                </configuration>
            </plugin>

            <!-- Plugin của Spring Boot: chạy app (mvn spring-boot:run), đóng gói file .jar -->
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### Giải thích `pom.xml`

| Phần | Ý nghĩa |
|---|---|
| `<parent>` spring-boot-starter-parent 3.5.16 | "Kế thừa" cấu hình của Spring Boot: ta **không cần ghi phiên bản** cho từng thư viện bên dưới – Spring Boot đã chọn sẵn các phiên bản tương thích với nhau |
| `groupId` / `artifactId` / `version` | "Họ tên" của project: `com.cuncung:cun-cung:0.0.1-SNAPSHOT`. `SNAPSHOT` = bản đang phát triển |
| `java.version` = 21 | Biên dịch bằng Java 21 |
| **starter** (`spring-boot-starter-...`) | Một "gói combo" thư viện cho một chức năng. Ví dụ `starter-web` gồm Spring MVC + Tomcat + Jackson |
| `scope = runtime` | Chỉ cần khi **chạy**, không cần khi biên dịch (driver JDBC) |
| `scope = test` | Chỉ dùng khi chạy test |
| `optional = true` | Không truyền sang project khác phụ thuộc vào project này |
| `annotationProcessorPaths` | Cho trình biên dịch biết Lombok sẽ "sinh code" lúc biên dịch |
| `spring-boot-maven-plugin` | Cung cấp lệnh `mvn spring-boot:run` và đóng gói `.jar` chạy độc lập |

> **Spring Security** chưa thêm ở giai đoạn này. Nếu thêm ngay, mọi trang sẽ bị khóa bằng màn hình đăng nhập mặc định, gây khó hiểu. Ta sẽ thêm ở **Giai đoạn 5** cùng với phần đăng nhập/phân quyền.

**Sau khi lưu:** VS Code (extension Java) sẽ tự nhận ra project Maven; góc phải dưới có thể hỏi *"Do you want to synchronize the Java classpath/configuration?"* → chọn **Always** (hoặc **Yes**). Chờ thanh trạng thái dưới cùng hết chữ *"Java: Importing..."*.

---

## VIỆC 4 – TẠO CLASS KHỞI ĐỘNG `CunCungApplication`

**Thao tác:** Explorer → rê chuột lên thư mục gốc → **New File** → gõ đúng đường dẫn:

```text
src/main/java/com/cuncung/CunCungApplication.java
```

→ `Enter` (VS Code tự tạo các thư mục con) → dán nội dung → `Ctrl + S`.

```java
package com.cuncung;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CunCungApplication {

    public static void main(String[] args) {
        SpringApplication.run(CunCungApplication.class, args);
    }
}
```

| Thành phần | Ý nghĩa |
|---|---|
| `package com.cuncung;` | Package gốc. **Mọi class khác phải nằm trong `com.cuncung` hoặc package con** để Spring tìm thấy |
| `@SpringBootApplication` | Gộp 3 annotation: `@Configuration` (class cấu hình), `@EnableAutoConfiguration` (tự cấu hình theo thư viện có trong pom – ví dụ thấy mssql-jdbc thì tự tạo kết nối DB), `@ComponentScan` (tự quét và tạo đối tượng cho các class có `@Controller`, `@Service`, `@Repository`... trong package `com.cuncung`) |
| `SpringApplication.run(...)` | Khởi động Spring: tạo các đối tượng (bean), kết nối DB, bật Tomcat ở cổng 8080 |

---

## VIỆC 5 – TẠO FILE CẤU HÌNH

### 5.1. `src/main/resources/application.properties`

```properties
# =====================================================================
# CẤU HÌNH CHUNG – dùng cho mọi môi trường
# Không ghi mật khẩu ở đây: lấy từ biến môi trường DB_USERNAME, DB_PASSWORD
# =====================================================================

spring.application.name=cun-cung

# Profile mặc định là "dev" (máy cá nhân). Có thể đổi bằng biến môi trường SPRING_PROFILES_ACTIVE
spring.profiles.active=${SPRING_PROFILES_ACTIVE:dev}

# ---------- Web server ----------
server.port=8080
server.servlet.encoding.charset=UTF-8
server.servlet.encoding.force=true
# Không hiển thị chi tiết lỗi kỹ thuật cho người dùng
server.error.include-stacktrace=never
server.error.include-message=never

# ---------- Kết nối SQL Server ----------
spring.datasource.url=jdbc:sqlserver://${DB_HOST:localhost}:${DB_PORT:1433};databaseName=${DB_NAME:CunCungDB};encrypt=true;trustServerCertificate=true
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.microsoft.sqlserver.jdbc.SQLServerDriver

# ---------- JPA / Hibernate ----------
# validate: Hibernate chỉ KIỂM TRA Entity khớp với bảng, KHÔNG tự tạo/sửa bảng
spring.jpa.hibernate.ddl-auto=validate
# Tắt Open Session In View: truy vấn DB phải xong trong tầng Service
spring.jpa.open-in-view=false
```

### 5.2. `src/main/resources/application-dev.properties`

```properties
# =====================================================================
# CẤU HÌNH RIÊNG CHO MÔI TRƯỜNG PHÁT TRIỂN (profile "dev")
# =====================================================================

# In câu SQL do Hibernate sinh ra ra console để dễ học và debug
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Tắt cache Thymeleaf: sửa HTML xong chỉ cần F5 trình duyệt
spring.thymeleaf.cache=false

# Log chi tiết cho code của dự án
logging.level.com.cuncung=DEBUG
```

### Giải thích

| Cấu hình | Ý nghĩa |
|---|---|
| `${DB_USERNAME}` | Spring đọc giá trị từ **biến môi trường** `DB_USERNAME` (Việc 2) |
| `${DB_HOST:localhost}` | Đọc biến `DB_HOST`; nếu không có thì dùng mặc định `localhost` (phần sau dấu `:`) |
| `jdbc:sqlserver://localhost:1433;databaseName=CunCungDB` | Địa chỉ kết nối: máy `localhost`, cổng `1433` (đã mở ở GĐ2), database `CunCungDB` |
| `encrypt=true;trustServerCertificate=true` | Mã hóa kết nối và tin chứng chỉ tự ký – tương đương ô *Trust server certificate* trong SSMS |
| **Profile** `dev` | Bộ cấu hình theo môi trường. File `application-dev.properties` chỉ được dùng khi profile `dev` bật – sau này có thể thêm `application-prod.properties` |
| `ddl-auto=validate` | Bảng do ta tự tạo bằng script SQL (Giai đoạn 4); Hibernate chỉ kiểm tra khớp, phát hiện sai sót sớm |
| `open-in-view=false` | Best practice: tránh truy vấn DB "lén" khi đang render HTML |

---

## VIỆC 6 – TRANG KIỂM TRA KẾT NỐI DATABASE

Luồng hoạt động (đúng kiến trúc phân tầng đã thiết kế):

```mermaid
sequenceDiagram
    actor U as Trình duyệt
    participant C as HomeController
    participant S as DatabaseInfoService
    participant DB as SQL Server
    U->>C: GET /
    C->>S: getDatabaseInfo()
    S->>DB: SELECT DB_NAME(), SUSER_SNAME(), version
    DB-->>S: CunCungDB, cuncung_app, 16.0...
    S-->>C: DatabaseInfoView
    C-->>U: public/home.html (đã điền dữ liệu)
```

### 6.1. `src/main/java/com/cuncung/dto/response/DatabaseInfoView.java`

```java
package com.cuncung.dto.response;

/**
 * Thông tin kết nối database dùng để hiển thị trên trang kiểm tra.
 *
 * @param databaseName tên database đang kết nối (CunCungDB)
 * @param loginName    tài khoản SQL Server đang dùng (cuncung_app)
 * @param serverVersion phiên bản SQL Server
 */
public record DatabaseInfoView(String databaseName, String loginName, String serverVersion) {
}
```

- **DTO** (Data Transfer Object): đối tượng chỉ dùng để **mang dữ liệu** từ Service sang giao diện.
- **`record`** (Java 16+): cách viết ngắn cho class chỉ chứa dữ liệu bất biến – Java tự sinh constructor, getter `databaseName()`, `equals`, `toString`.

### 6.2. `src/main/java/com/cuncung/service/DatabaseInfoService.java`

```java
package com.cuncung.service;

import com.cuncung.dto.response.DatabaseInfoView;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DatabaseInfoService {

    private static final String SQL_DATABASE_INFO = """
            SELECT DB_NAME()                                          AS database_name,
                   SUSER_SNAME()                                      AS login_name,
                   CAST(SERVERPROPERTY('ProductVersion') AS VARCHAR(30)) AS server_version
            """;

    private final JdbcTemplate jdbcTemplate;

    public DatabaseInfoView getDatabaseInfo() {
        return jdbcTemplate.queryForObject(SQL_DATABASE_INFO, (rs, rowNum) -> new DatabaseInfoView(
                rs.getString("database_name"),
                rs.getString("login_name"),
                rs.getString("server_version")));
    }
}
```

| Thành phần | Ý nghĩa |
|---|---|
| `@Service` | Đánh dấu class tầng **Service**; Spring tự tạo 1 đối tượng (bean) và quản lý |
| `@RequiredArgsConstructor` (Lombok) | Tự sinh constructor nhận tất cả field `final` → Spring dùng constructor đó để **tiêm (inject)** `JdbcTemplate` vào. Đây là **Dependency Injection** qua constructor – cách được khuyến nghị |
| `JdbcTemplate` | Công cụ của Spring để chạy câu SQL thuần; được Spring Boot tự tạo vì có DataSource |
| `"""..."""` | **Text block** (Java 15+) – viết chuỗi nhiều dòng dễ đọc |
| `(rs, rowNum) -> new DatabaseInfoView(...)` | Lambda chuyển 1 dòng kết quả SQL thành đối tượng Java |

> Lớp này chỉ dùng cho việc kiểm tra kết nối. Từ Giai đoạn 4 ta truy vấn qua **Repository (Spring Data JPA)**.

### 6.3. `src/main/java/com/cuncung/controller/publicsite/HomeController.java`

```java
package com.cuncung.controller.publicsite;

import com.cuncung.service.DatabaseInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final DatabaseInfoService databaseInfoService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("dbInfo", databaseInfoService.getDatabaseInfo());
        return "public/home";
    }
}
```

| Thành phần | Ý nghĩa |
|---|---|
| `@Controller` | Class tầng **Controller**, trả về **tên trang HTML** |
| `@GetMapping("/")` | Xử lý request `GET http://localhost:8080/` |
| `Model` | "Túi dữ liệu" gửi sang trang HTML; `addAttribute("dbInfo", ...)` đặt tên biến là `dbInfo` |
| `return "public/home"` | Thymeleaf tìm file `src/main/resources/templates/public/home.html` |
| Gọi Service, không gọi DB | Đúng quy tắc: **Controller không truy vấn database trực tiếp** |

### 6.4. `src/main/resources/templates/public/home.html`

```html
<!DOCTYPE html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Cún Cưng – Pet Care &amp; Veterinary</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-5">
    <div class="text-center mb-4">
        <h1 class="display-5 fw-bold">🐶 Xin chào Cún Cưng!</h1>
        <p class="lead text-muted">Ứng dụng Spring Boot đã chạy thành công.</p>
    </div>

    <div class="card shadow-sm mx-auto" style="max-width: 560px;">
        <div class="card-header bg-success text-white fw-semibold">
            ✅ Kết nối SQL Server thành công
        </div>
        <ul class="list-group list-group-flush">
            <li class="list-group-item d-flex justify-content-between">
                <span>Database</span>
                <strong th:text="${dbInfo.databaseName}">CunCungDB</strong>
            </li>
            <li class="list-group-item d-flex justify-content-between">
                <span>Tài khoản đăng nhập</span>
                <strong th:text="${dbInfo.loginName}">cuncung_app</strong>
            </li>
            <li class="list-group-item d-flex justify-content-between">
                <span>Phiên bản SQL Server</span>
                <strong th:text="${dbInfo.serverVersion}">16.0</strong>
            </li>
        </ul>
    </div>
</div>
</body>
</html>
```

- `xmlns:th="http://www.thymeleaf.org"`: khai báo dùng thuộc tính Thymeleaf `th:*`.
- `th:text="${dbInfo.databaseName}"`: thay nội dung thẻ bằng giá trị thật từ `Model` (chữ `CunCungDB` bên trong chỉ là chữ mẫu khi mở file HTML trực tiếp).
- Bootstrap 5 được nạp từ CDN.

> Trang này là trang tạm để kiểm tra. Trang chủ thật sẽ làm ở Giai đoạn 6.

---

## VIỆC 7 – CHẠY ỨNG DỤNG

**Cách 1 – Terminal (khuyên dùng để học):**

```powershell
mvn spring-boot:run
```

Lần đầu Maven tải thư viện, mất 1–3 phút. **Kết quả mong đợi** – dòng cuối của log:

```text
Tomcat started on port 8080 (http) with context path '/'
Started CunCungApplication in x.xxx seconds
```

Mở trình duyệt: **http://localhost:8080** → thấy *"🐶 Xin chào Cún Cưng!"* và khung xanh *"✅ Kết nối SQL Server thành công"* với `Database = CunCungDB`, `Tài khoản đăng nhập = cuncung_app`.

**Dừng ứng dụng:** nhấn vào Terminal → `Ctrl + C` → gõ `Y` nếu được hỏi.

**Cách 2 – Spring Boot Dashboard:** thanh bên trái Explorer → mục **SPRING BOOT DASHBOARD** → nút ▶ cạnh `cun-cung`.

### Lỗi thường gặp

| Lỗi trong log | Nguyên nhân | Cách sửa |
|---|---|---|
| `Login failed for user ''` hoặc `Could not resolve placeholder 'DB_USERNAME'` | Chưa có biến môi trường / chưa mở lại VS Code | Làm lại Việc 2, **đóng hẳn và mở lại VS Code** |
| `Cannot open database "CunCungDB" requested by the login` | Chưa chạy `01_create_database.sql` | Làm Việc 1 |
| `The TCP/IP connection to the host localhost, port 1433 has failed` | SQL Server dừng / TCP chưa bật | Kiểm tra service `SQL Server (SQLEXPRESS)` đang Running |
| `Port 8080 was already in use` | Có ứng dụng khác dùng cổng 8080 | Dừng app cũ (`Ctrl + C`) hoặc tìm tiến trình: `Get-NetTCPConnection -LocalPort 8080` |
| `TemplateInputException: Error resolving template [public/home]` | Sai tên/thư mục file HTML | Kiểm tra đúng `src/main/resources/templates/public/home.html` |
| Chữ tiếng Việt bị lỗi font | File không lưu UTF-8 | Góc phải dưới VS Code phải hiện **UTF-8** |

---

## VIỆC 8 – TẠO CẤU TRÚC PACKAGE CÒN LẠI VÀ `.gitignore`

### 8.1. Các package theo kiến trúc phân tầng

Mỗi package có một file `package-info.java` mô tả nhiệm vụ (giúp package xuất hiện trong project dù chưa có class, đồng thời là tài liệu cho người đọc code). Chạy khối lệnh trong Terminal (tại thư mục gốc project):

```powershell
$base = "src\main\java\com\cuncung"
$packages = [ordered]@{
  "config"                = "Cấu hình chung của ứng dụng (bean, MVC, upload file, múi giờ)."
  "security"              = "Đăng nhập, phân quyền CUSTOMER / DOCTOR / ADMIN với Spring Security."
  "entity"                = "Các Entity JPA ánh xạ bảng trong SQL Server."
  "entity.enums"          = "Các enum trạng thái và loại: AppointmentStatus, OrderStatus, ServiceType..."
  "repository"            = "Các interface Spring Data JPA truy vấn database."
  "dto.request"           = "DTO nhận dữ liệu từ form gửi lên (có annotation validation)."
  "dto.response"          = "DTO chứa dữ liệu để hiển thị lên giao diện."
  "service"               = "Tầng xử lý nghiệp vụ (business logic) và transaction."
  "controller.publicsite" = "Controller cho các trang công khai (trang chủ, sản phẩm, đăng ký, đăng nhập)."
  "controller.customer"   = "Controller cho các chức năng của khách hàng (CUSTOMER)."
  "controller.doctor"     = "Controller cho các chức năng của bác sĩ (DOCTOR)."
  "controller.admin"      = "Controller cho các chức năng quản trị (ADMIN)."
  "exception"             = "Exception nghiệp vụ và bộ xử lý lỗi tập trung (@ControllerAdvice)."
  "validation"            = "Annotation và validator kiểm tra dữ liệu tự định nghĩa."
}
$utf8 = New-Object System.Text.UTF8Encoding($false)
foreach ($p in $packages.Keys) {
  $dir = Join-Path $base ($p -replace '\.', '\')
  New-Item -ItemType Directory -Path $dir -Force | Out-Null
  $file = Join-Path $dir "package-info.java"
  if (-not (Test-Path $file)) {
    $content = "/**`r`n * $($packages[$p])`r`n */`r`npackage com.cuncung.$p;`r`n"
    [IO.File]::WriteAllText((Resolve-Path $dir).Path + "\package-info.java", $content, $utf8)
  }
}
Get-ChildItem $base -Recurse -Filter package-info.java | ForEach-Object { $_.FullName.Replace((Get-Location).Path + "\", "") }
```

**Kết quả mong đợi:** in ra 14 đường dẫn `src\main\java\com\cuncung\...\package-info.java`.

> Lưu file bằng UTF-8 **không BOM** vì trình biên dịch Java báo lỗi nếu file có BOM.

### 8.2. `.gitignore` (thư mục gốc)

```gitignore
# Maven build output
target/

# IDE
.idea/
*.iml
.vscode/*
!.vscode/settings.json

# Hệ điều hành
Thumbs.db
.DS_Store

# Ảnh người dùng upload và file log
uploads/
*.log

# File chứa biến môi trường / bí mật (không đưa lên Git)
.env
*.env
```

---

## CHECKLIST HOÀN THÀNH GIAI ĐOẠN 3

- [x] Database `CunCungDB` tồn tại; `cuncung_app` thuộc `db_datareader`, `db_datawriter`
- [x] Biến môi trường `DB_USERNAME`, `DB_PASSWORD` có giá trị trong Terminal VS Code
- [x] `pom.xml` được VS Code nhận là project Maven (không báo lỗi đỏ)
- [x] `mvn spring-boot:run` → `Started CunCungApplication`
- [x] http://localhost:8080 hiển thị `CunCungDB` và `cuncung_app`
- [x] Có đủ 14 package với `package-info.java` và file `.gitignore`

