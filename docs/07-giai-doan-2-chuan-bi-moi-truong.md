# 07. GIAI ĐOẠN 2 – CHUẨN BỊ MÔI TRƯỜNG PHÁT TRIỂN

> Mục tiêu: máy tính có đủ **JDK 21, Maven, SQL Server (bật SQL Authentication + TCP/IP 1433), SSMS 20, VS Code + extension**, và **kết nối được SQL Server bằng tài khoản riêng của ứng dụng**.
> Tài liệu này cũng dùng cho mục "Hướng dẫn cài đặt" của báo cáo.

---

## 0. TÌNH TRẠNG MÁY HIỆN TẠI (đã kiểm tra tự động ngày 12/11/2026)

| Thành phần | Yêu cầu | Hiện trạng | Việc cần làm |
|---|---|---|---|
| JDK | 21 | ✅ Temurin **21.0.13**, `JAVA_HOME` đã đặt | Chỉ kiểm tra lại (Bước 1) |
| Maven | 3.9.x | ❌ **Chưa cài** (`mvn` không nhận) | **Cài đặt (Bước 2)** |
| SQL Server Database Engine | 2019/2022 | ✅ **SQL Server 2022 Express** (16.0), instance `SQLEXPRESS`, đang chạy | — |
| Chế độ xác thực | SQL Server and Windows | ❌ **Chỉ Windows Authentication** | **Bật Mixed Mode (Bước 3)** |
| TCP/IP cổng 1433 | Bật | ❌ **TCP/IP đang tắt** | **Bật + đặt cổng 1433 (Bước 4)** |
| Login cho ứng dụng | `cuncung_app` | ❌ Chưa có | **Tạo login (Bước 5)** |
| SSMS | 20 | ✅ Đã cài | — |
| `sqlcmd` | có | ✅ Có (ODBC 17) | — |
| VS Code | có | ✅ Đã cài | — |
| Extension Java/Spring | Extension Pack for Java, Spring Boot Extension Pack | ❌ Chưa cài | **Cài (Bước 6)** |

> Thứ tự thực hiện: Bước 1 → 7. Mỗi bước có **kết quả mong đợi**; chỉ sang bước sau khi bước trước đúng kết quả.

---

## BƯỚC 1 – KIỂM TRA JAVA (JDK 21)

> **JDK** (Java Development Kit) = bộ công cụ để biên dịch và chạy Java. Spring Boot 3 yêu cầu tối thiểu Java 17; dự án dùng **Java 21 (LTS – hỗ trợ dài hạn)**.

1. **Mở ứng dụng:** nhấn phím `Windows`, gõ `PowerShell`, chọn **Windows PowerShell**.
2. **Nhập lệnh** (copy từng dòng, dán bằng chuột phải, nhấn `Enter`):

```powershell
java -version
echo $env:JAVA_HOME
```

3. **Kết quả mong đợi:**

```text
openjdk version "21.0.13" 2026-10-20 LTS
OpenJDK Runtime Environment Temurin-21.0.13+9 ...
C:\Program Files\Eclipse Adoptium\jdk-21.0.13.9-hotspot\
```

<details>
<summary>📌 Nếu máy khác chưa có JDK 21 (dùng cho báo cáo / máy bạn cùng nhóm)</summary>

1. Mở PowerShell, chạy: `winget install EclipseAdoptium.Temurin.21.JDK`
2. Đóng PowerShell, mở lại, chạy `java -version` → phải thấy `21.x`.
3. Nếu `JAVA_HOME` trống, chạy (thay đúng đường dẫn thư mục JDK trên máy):

```powershell
[Environment]::SetEnvironmentVariable("JAVA_HOME", "C:\Program Files\Eclipse Adoptium\jdk-21.0.13.9-hotspot", "User")
```
</details>

---

## BƯỚC 2 – CÀI ĐẶT MAVEN 3.9.16

> **Maven** = công cụ quản lý thư viện (dependency) và build project Java. File `pom.xml` (Giai đoạn 3) khai báo thư viện → Maven tự tải về.

1. **Mở ứng dụng:** Windows PowerShell (không cần quyền Administrator).
2. **Copy toàn bộ khối lệnh dưới đây**, dán vào PowerShell, nhấn `Enter`:

```powershell
# ===== Cài Maven 3.9.16 vào C:\Tools và thêm vào PATH của người dùng =====
$ver  = "3.9.16"
$zip  = "$env:TEMP\apache-maven-$ver-bin.zip"
$dest = "C:\Tools"
$url1 = "https://dlcdn.apache.org/maven/maven-3/$ver/binaries/apache-maven-$ver-bin.zip"
$url2 = "https://archive.apache.org/dist/maven/maven-3/$ver/binaries/apache-maven-$ver-bin.zip"

try   { Invoke-WebRequest $url1 -OutFile $zip -UseBasicParsing }
catch { Invoke-WebRequest $url2 -OutFile $zip -UseBasicParsing }

# Kiểm tra tính toàn vẹn file tải về (SHA-512) – đảm bảo file không bị hỏng
$expected = (Invoke-WebRequest "$url2.sha512" -UseBasicParsing).Content.Split(" ")[0].Trim()
$actual   = (Get-FileHash $zip -Algorithm SHA512).Hash
if ($expected -ne $actual) { throw "File Maven bị lỗi, hãy chạy lại khối lệnh." }

New-Item -ItemType Directory -Path $dest -Force | Out-Null
Expand-Archive -Path $zip -DestinationPath $dest -Force

$mavenHome = "$dest\apache-maven-$ver"
[Environment]::SetEnvironmentVariable("MAVEN_HOME", $mavenHome, "User")
$userPath = [Environment]::GetEnvironmentVariable("Path", "User")
if ($userPath -notlike "*apache-maven*") {
    [Environment]::SetEnvironmentVariable("Path", "$userPath;$mavenHome\bin", "User")
}
Write-Host "Da cai Maven tai $mavenHome. Hay DONG va MO LAI PowerShell." -ForegroundColor Green
```

3. **Đóng PowerShell và mở lại** (để nhận biến môi trường mới), chạy:

```powershell
mvn -v
```

4. **Kết quả mong đợi:**

```text
Apache Maven 3.9.16 (...)
Maven home: C:\Tools\apache-maven-3.9.16
Java version: 21.0.13, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-21.0.13.9-hotspot
```

> ✅ Dòng `Java version: 21...` chứng tỏ Maven dùng đúng JDK 21.

| Lỗi thường gặp | Nguyên nhân | Cách sửa |
|---|---|---|
| `mvn is not recognized` | Chưa mở lại PowerShell / VS Code | Đóng **tất cả** cửa sổ PowerShell và VS Code rồi mở lại |
| `The JAVA_HOME environment variable is not defined correctly` | `JAVA_HOME` sai | Làm lại phần 📌 ở Bước 1 |
| Lỗi tải file (timeout) | Mạng chặn | Chạy lại khối lệnh; hoặc tải tay file `apache-maven-3.9.16-bin.zip` tại https://maven.apache.org/download.cgi, giải nén vào `C:\Tools` rồi chạy 5 dòng cuối của khối lệnh |

---

## BƯỚC 3 – BẬT CHẾ ĐỘ XÁC THỰC "SQL SERVER AND WINDOWS" (MIXED MODE)

> **Vì sao?** Hiện SQL Server chỉ cho đăng nhập bằng tài khoản Windows. Ứng dụng Spring Boot cần đăng nhập bằng **username/password riêng** (`cuncung_app`) – cách phổ biến và dễ cấu hình nhất với JDBC.
>
> **SSMS 20** là công cụ giao diện; **SQL Server (SQLEXPRESS)** là "máy chủ" thật sự lưu dữ liệu. SSMS chỉ là "cửa sổ điều khiển" kết nối tới máy chủ đó.

1. **Mở ứng dụng:** nhấn `Windows`, gõ `SSMS`, chọn **SQL Server Management Studio 20**.
2. **Hộp thoại "Connect to Server"**, nhập:

| Ô | Giá trị |
|---|---|
| Server type | `Database Engine` |
| Server name | `.\SQLEXPRESS` (dấu chấm = máy hiện tại) |
| Authentication | `Windows Authentication` |
| Encryption | `Mandatory` (mặc định) |
| ☑ **Trust server certificate** | **Đánh dấu** (bắt buộc với máy local, vì SQL Server dùng chứng chỉ tự ký) |

3. **Nhấn nút** `Connect` → bên trái (Object Explorer) hiện tên server.
4. **Chuột phải** vào tên server (dòng trên cùng, ví dụ `DESKTOP-xxx\SQLEXPRESS`) → chọn **Properties**.
5. Cột trái chọn trang **Security** → mục *Server authentication* chọn **`SQL Server and Windows Authentication mode`** → nhấn **OK**.
6. **Kết quả mong đợi:** thông báo *"Some of your configuration changes will not take effect until SQL Server is restarted"* → nhấn **OK**. (Việc khởi động lại làm ở cuối Bước 4.)

---

## BƯỚC 4 – BẬT TCP/IP VÀ ĐẶT CỔNG CỐ ĐỊNH 1433

> **Vì sao?** JDBC driver kết nối SQL Server qua mạng TCP. SQL Server Express mặc định **tắt TCP/IP** và dùng cổng ngẫu nhiên → Spring Boot không kết nối được. Ta bật TCP/IP và cố định cổng **1433** (cổng chuẩn của SQL Server).

1. **Mở ứng dụng:** nhấn `Windows + R`, gõ `SQLServerManager16.msc`, nhấn `Enter` (đây là **SQL Server 2022 Configuration Manager**; chọn **Yes** nếu Windows hỏi quyền).
2. **Cột trái**, mở **SQL Server Network Configuration** → nhấn **Protocols for SQLEXPRESS**.
3. **Cột phải**, chuột phải **TCP/IP** → chọn **Enable** → hộp thoại cảnh báo nhấn **OK**.
4. **Chuột phải TCP/IP** lần nữa → **Properties** → chọn tab **IP Addresses** → kéo xuống **cuối cùng**, mục **IPAll**:

| Ô | Giá trị |
|---|---|
| TCP Dynamic Ports | **xóa trống** (xóa số `0`) |
| TCP Port | `1433` |

   Nhấn **OK**.
5. **Khởi động lại SQL Server:** cột trái chọn **SQL Server Services** → cột phải chuột phải **SQL Server (SQLEXPRESS)** → **Restart**. Chờ trạng thái về **Running**.

   *Cách khác:* mở PowerShell **Run as Administrator** và chạy:

```powershell
Restart-Service -Name 'MSSQL$SQLEXPRESS' -Force
```

6. **Kiểm tra** (PowerShell thường):

```powershell
Test-NetConnection -ComputerName localhost -Port 1433 | Select-Object ComputerName, RemotePort, TcpTestSucceeded
```

   **Kết quả mong đợi:** `TcpTestSucceeded : True`.

| Lỗi thường gặp | Cách sửa |
|---|---|
| Không tìm thấy `SQLServerManager16.msc` | Mở thư mục `C:\Windows\SysWOW64\` và chạy file `SQLServerManager16.msc` |
| `TcpTestSucceeded : False` | Kiểm tra lại IPAll (Dynamic Ports phải **trống**), sau đó **Restart** service |
| Service không khởi động lại được | Cổng 1433 bị chương trình khác dùng: chạy `Get-NetTCPConnection -LocalPort 1433` để xem; đổi sang cổng `1434` và ghi nhớ để dùng ở Giai đoạn 3 |

---

## BƯỚC 5 – TẠO LOGIN `cuncung_app` CHO ỨNG DỤNG

> **Login** = tài khoản đăng nhập vào SQL Server. Dùng login riêng thay vì `sa` (quản trị tối cao) theo nguyên tắc **least privilege** (chỉ cấp quyền vừa đủ) – ở Giai đoạn 3 login này chỉ được quyền trên database `CunCungDB`.

1. **Mở ứng dụng:** SSMS 20 (vẫn đang kết nối `.\SQLEXPRESS` bằng Windows Authentication).
2. **Menu** `File` → `Open` → `File...` (hoặc `Ctrl + O`).
3. **Chọn file:** `C:\Users\Admin\Documents\2. HUTECH\spring-e2e\2410060219-cun-cung\database\00_create_login.sql` → **Open**.
4. **Nhấn nút** `Execute` trên thanh công cụ (hoặc phím `F5`).
5. **Kết quả mong đợi:**
   - Tab *Messages*: `Đã tạo login cuncung_app.`
   - Tab *Results*: 1 dòng `cuncung_app | SQL_LOGIN | 0 | ...`

> File script: [00_create_login.sql](../database/00_create_login.sql). Mật khẩu local: `CunCung@2026` (chỉ dùng cho máy học tập; ứng dụng sẽ đọc mật khẩu từ **biến môi trường**, không ghi vào source code).

---

## BƯỚC 6 – CÀI EXTENSION CHO VISUAL STUDIO CODE

> **Extension** = tiện ích mở rộng của VS Code.

| Extension | Mã | Tác dụng |
|---|---|---|
| **Extension Pack for Java** (bắt buộc) | `vscjava.vscode-java-pack` | Gợi ý code, biên dịch, debug, chạy test Java, hỗ trợ Maven |
| **Spring Boot Extension Pack** (bắt buộc) | `vmware.vscode-boot-dev-pack` | Tạo project Spring Boot (Spring Initializr), Spring Boot Dashboard, gợi ý `application.properties` |
| Markdown Preview Mermaid Support (khuyến nghị) | `bierner.markdown-mermaid` | Xem sơ đồ Mermaid trong tài liệu `docs/` |
| PlantUML (tùy chọn) | `jebbs.plantuml` | Xem file `use-case.puml` (`Alt + D`) |

**Cách 1 – Bằng lệnh (nhanh):** mở PowerShell, chạy:

```powershell
code --install-extension vscjava.vscode-java-pack
code --install-extension vmware.vscode-boot-dev-pack
code --install-extension bierner.markdown-mermaid
code --install-extension jebbs.plantuml
```

**Cách 2 – Bằng giao diện:**
1. Mở **VS Code** → nhấn biểu tượng **Extensions** ở thanh bên trái (hoặc `Ctrl + Shift + X`).
2. Ô tìm kiếm gõ `Extension Pack for Java` → chọn đúng nhà phát hành **Microsoft** → nhấn **Install**.
3. Tìm `Spring Boot Extension Pack` (nhà phát hành **VMware / Broadcom**) → **Install**.

**Kiểm tra:**

```powershell
code --list-extensions | Select-String "java-pack|boot-dev-pack|redhat.java|spring-boot"
```

**Kết quả mong đợi** (có ít nhất các dòng):

```text
redhat.java
vmware.vscode-boot-dev-pack
vmware.vscode-spring-boot
vscjava.vscode-java-pack
```

Sau khi cài, **đóng và mở lại VS Code**. Nhấn `Ctrl + Shift + P`, gõ `Spring Initializr` → phải thấy lệnh **"Spring Initializr: Create a Maven Project..."** (sẽ dùng ở Giai đoạn 3).

---

## BƯỚC 7 – KIỂM TRA KẾT NỐI SQL SERVER BẰNG LOGIN `cuncung_app`

### 7.1. Bằng `sqlcmd` (dòng lệnh)

```powershell
sqlcmd -S "localhost,1433" -U cuncung_app -P "CunCung@2026" -C -Q "SELECT SUSER_SNAME() AS DangNhapVoi, @@SERVERNAME AS MayChu, LEFT(@@VERSION, 40) AS PhienBan"
```

> `-S localhost,1433` = máy chủ + cổng (giống hệt cách JDBC kết nối) · `-U/-P` = login SQL · `-C` = tin tưởng chứng chỉ tự ký.

**Kết quả mong đợi:**

```text
DangNhapVoi   MayChu                PhienBan
------------- --------------------- ----------------------------------------
cuncung_app   DESKTOP-xxx\SQLEXPRESS Microsoft SQL Server 2022 (RTM) - 16.0
```

### 7.2. Bằng SSMS 20 (giao diện)

1. Trong SSMS: **File** → **Connect Object Explorer...**
2. Nhập:

| Ô | Giá trị |
|---|---|
| Server name | `localhost,1433` |
| Authentication | `SQL Server Authentication` |
| Login | `cuncung_app` |
| Password | `CunCung@2026` |
| ☑ Trust server certificate | Đánh dấu |

3. Nhấn **Connect** → **Kết quả mong đợi:** Object Explorer có thêm một server hiển thị `localhost,1433 (... - cuncung_app)`.

| Lỗi | Nguyên nhân | Cách sửa |
|---|---|---|
| `Login failed for user 'cuncung_app'` (Error 18456) | Chưa bật Mixed Mode hoặc chưa restart | Làm lại Bước 3, rồi Restart service (Bước 4.5) |
| `A network-related or instance-specific error` / `TCP Provider: No connection could be made` | TCP/IP chưa bật hoặc sai cổng | Làm lại Bước 4 |
| `The certificate chain was issued by an authority that is not trusted` | Chưa tick *Trust server certificate* (SSMS) hoặc thiếu `-C` (sqlcmd) | Tick ô / thêm `-C` |

---

## BƯỚC 8 – KIỂM TRA TỔNG HỢP (CHẠY 1 LẦN, GỬI KẾT QUẢ LẠI)

Copy khối lệnh sau vào PowerShell (mở mới), nhấn `Enter`, rồi **chụp màn hình hoặc copy kết quả** gửi lại:

```powershell
Write-Host "1) Java:"      -ForegroundColor Cyan; java -version 2>&1 | Select-Object -First 1
Write-Host "2) Maven:"     -ForegroundColor Cyan; mvn -v 2>&1 | Select-Object -First 1
Write-Host "3) SQL port:"  -ForegroundColor Cyan; (Test-NetConnection localhost -Port 1433 -WarningAction SilentlyContinue).TcpTestSucceeded
Write-Host "4) SQL login:" -ForegroundColor Cyan; sqlcmd -S "localhost,1433" -U cuncung_app -P "CunCung@2026" -C -h -1 -Q "SET NOCOUNT ON; SELECT SUSER_SNAME()"
Write-Host "5) Mixed mode (0 = da bat):" -ForegroundColor Cyan; sqlcmd -S "localhost,1433" -U cuncung_app -P "CunCung@2026" -C -h -1 -Q "SET NOCOUNT ON; SELECT SERVERPROPERTY('IsIntegratedSecurityOnly')"
Write-Host "6) VS Code extensions:" -ForegroundColor Cyan; code --list-extensions | Select-String "java-pack|boot-dev-pack"
```

**Kết quả mong đợi:**

| # | Phải thấy |
|---|---|
| 1 | `openjdk version "21.0.13" ...` |
| 2 | `Apache Maven 3.9.16 ...` |
| 3 | `True` |
| 4 | `cuncung_app` |
| 5 | `0` |
| 6 | `vscjava.vscode-java-pack` và `vmware.vscode-boot-dev-pack` |

---

## CHECKLIST HOÀN THÀNH GIAI ĐOẠN 2 (đã xác nhận 12/11/2026)

- [x] JDK 21 hoạt động, `JAVA_HOME` đúng (Temurin 21.0.13)
- [x] Maven 3.9.16 – `mvn -v` hiển thị Java 21.0.13
- [x] SQL Server bật **SQL Server and Windows Authentication mode** (`IsIntegratedSecurityOnly = 0`)
- [x] TCP/IP bật, cổng **1433**, `TcpTestSucceeded = True`
- [x] Login `cuncung_app` tạo thành công, đăng nhập được bằng `sqlcmd` và SSMS (`localhost,1433`)
- [x] VS Code có Extension Pack for Java + Spring Boot Extension Pack (lệnh *Spring Initializr: Create a Maven Project...* đã xuất hiện)

## BÀI HỌC RÚT RA KHI CÀI ĐẶT (lỗi thực tế đã gặp)

| Tình huống | Nguyên nhân | Cách xử lý |
|---|---|---|
| Đổi chế độ xác thực / bật TCP/IP xong nhưng cổng 1433 vẫn `False` | Chỉ **đóng/mở SSMS** – SSMS chỉ là công cụ, không phải máy chủ | **Restart service** `SQL Server (SQLEXPRESS)` trong Configuration Manager |
| `mvn is not recognized` dù đã cài Maven | Terminal cũ của VS Code giữ biến PATH trước khi cài / mở nhầm thư mục | Kill terminal (🗑), mở terminal mới trong đúng thư mục project; hoặc nạp lại PATH bằng lệnh `C:/Users/Admin/.gemini/antigravity/bin;C:\Program Files\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin;C:\Windows\system32;C:\Windows;C:\Windows\System32\Wbem;C:\Windows\System32\WindowsPowerShell\v1.0\;C:\Windows\System32\OpenSSH\;C:\Program Files\Git\cmd;C:\Program Files\nodejs\;C:\Program Files\dotnet\;C:\Program Files (x86)\Microsoft SQL Server\160\Tools\Binn\;C:\Program Files\Microsoft SQL Server\160\Tools\Binn\;C:\Program Files\Microsoft SQL Server\Client SDK\ODBC\170\Tools\Binn\;C:\Program Files\Microsoft SQL Server\160\DTS\Binn\;C:\Program Files (x86)\Microsoft SQL Server\160\DTS\Binn\;C:\Program Files\Microsoft SQL Server\150\Tools\Binn\;C:\Program Files (x86)\Windows Kits\10\Windows Performance Toolkit\;C:\Users\Admin\AppData\Local\Programs\Python\Python311\Scripts\;C:\Users\Admin\AppData\Local\Programs\Python\Python311\;C:\Users\Admin\AppData\Local\Programs\Python\Python312\Scripts\;C:\Users\Admin\AppData\Local\Programs\Python\Python312\;C:\Users\Admin\AppData\Local\Programs\Python\Launcher\;C:\Users\Admin\AppData\Local\Microsoft\WindowsApps;C:\Users\Admin\AppData\Local\Programs\Antigravity IDE\bin;C:\Users\Admin\AppData\Roaming\npm;C:\Users\Admin\.dotnet\tools;C:\Users\Admin\AppData\Local\Programs\Microsoft VS Code\bin;C:\Users\Admin\AppData\Local\Programs\Microsoft VS Code\bin\copilot-shim = ...` |
| `Oops, something went wrong… PSReadLine… Ctrl+v` | Lỗi hiển thị của PowerShell 5.1 khi dán nhiều dòng vào khung terminal nhỏ | Bỏ qua (lệnh vẫn chạy); phóng to khung Terminal trước khi dán |
| `java -version` hiện chữ đỏ `NativeCommandError` | `java -version` ghi ra stderr, PowerShell 5.1 tô đỏ | Bỏ qua – không phải lỗi |
| SSMS báo lỗi chứng chỉ khi kết nối | SQL Server dùng chứng chỉ tự ký | Tick **Trust server certificate** |

## THÔNG SỐ KẾT NỐI DÙNG CHO GIAI ĐOẠN 3

| Thông số | Giá trị |
|---|---|
| Host, cổng | `localhost` , `1433` |
| Instance | `SQLEXPRESS` (không cần ghi trong URL khi đã dùng cổng cố định) |
| Login / mật khẩu | `cuncung_app` / `CunCung@2026` (sẽ đặt vào biến môi trường `DB_USERNAME`, `DB_PASSWORD`) |
| Database (sẽ tạo ở GĐ3) | `CunCungDB` |
| Tùy chọn JDBC | `encrypt=true;trustServerCertificate=true` |