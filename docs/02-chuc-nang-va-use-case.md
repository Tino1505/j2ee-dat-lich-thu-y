# 02. CHỨC NĂNG THEO ROLE, MVP VÀ USE CASE

---

## 1. DANH SÁCH CHỨC NĂNG THEO TỪNG ROLE

Ký hiệu độ ưu tiên: **MVP** = bắt buộc cho bản demo; **EXT** = mở rộng (làm nếu còn thời gian).

### 1.1. Guest (chưa đăng nhập)

| Mã | Chức năng | Ưu tiên |
|---|---|---|
| G-01 | Xem trang chủ (banner, dịch vụ nổi bật, sản phẩm mới, thú cưng nổi bật) | MVP |
| G-02 | Xem trang giới thiệu cửa hàng | MVP |
| G-03 | Xem **trang danh sách thú cưng đang bán** (lọc theo loài, giống, giới tính, tuổi, giá) và chi tiết từng thú cưng | MVP |
| G-04 | Xem danh sách sản phẩm, tìm kiếm theo tên, lọc theo danh mục/khoảng giá, sắp xếp, phân trang | MVP |
| G-05 | Xem chi tiết sản phẩm | MVP |
| G-06 | Xem bảng giá dịch vụ: Khám bệnh và Dịch vụ tắm, cắt tỉa, spa (giá, thời lượng) | MVP |
| G-07 | Xem chương trình khuyến mãi đang diễn ra | MVP |
| G-08 | Đăng ký tài khoản Customer (Email, SĐT, Mật khẩu, Xác nhận mật khẩu) → chuyển tới trang đăng nhập | MVP |
| G-09 | Đăng nhập (email + password) | MVP |

### 1.2. Customer

| Mã | Chức năng | Ưu tiên |
|---|---|---|
| C-01 | Tất cả chức năng của Guest | MVP |
| C-02 | Xác thực số điện thoại bằng OTP demo | MVP |
| C-03 | Xem / cập nhật thông tin cá nhân, đổi mật khẩu | MVP |
| C-04 | Thêm / sửa / xóa (mềm) thú cưng của mình | MVP |
| C-05 | **Đến shop → Đặt lịch hẹn – Khám bệnh**: chọn thú cưng → dịch vụ khám → ngày → khung giờ trống → bác sĩ hoặc tự đề xuất | MVP |
| C-05b | **Đến shop → Đặt lịch hẹn – Dịch vụ** (tắm, cắt tỉa, spa): chọn thú cưng → dịch vụ → ngày → khung giờ còn chỗ (không chọn bác sĩ) | MVP |
| C-06 | Xem danh sách lịch hẹn đã đặt (lọc theo loại Khám bệnh/Dịch vụ, trạng thái) | MVP |
| C-07 | Hủy lịch hẹn theo quy định (trước 2 giờ) | MVP |
| C-08 | Xem lịch sử khám & hồ sơ khám bệnh của thú cưng mình | MVP |
| C-09 | Giỏ hàng: thêm, cập nhật số lượng, xóa | MVP |
| C-10 | Áp dụng mã khuyến mãi khi thanh toán | MVP |
| C-11 | Đặt hàng (thú cưng và/hoặc sản phẩm): **Giao hàng** (COD) hoặc **Đến shop – Mua hàng** (hẹn ngày giờ đến nhận, thanh toán tại quầy) | MVP |
| C-12 | Xem lịch sử đơn hàng, chi tiết, theo dõi trạng thái | MVP |
| C-13 | Hủy đơn hàng: Giao hàng **chỉ khi `PENDING`** (đã `CONFIRMED`/`SHIPPING`/`DELIVERED` thì không); Đến shop khi chưa `COMPLETED` (BR-ORD-05) | MVP |
| C-14 | Upload ảnh đại diện thú cưng | EXT |
| C-15 | Đánh giá sản phẩm / bác sĩ | EXT |
| C-16 | Nhận email nhắc lịch khám / tái khám | EXT |
| C-17 | Quên mật khẩu qua email | EXT |

### 1.3. Doctor

| Mã | Chức năng | Ưu tiên |
|---|---|---|
| D-01 | Đăng nhập, đăng xuất | MVP |
| D-02 | Dashboard cá nhân: lịch hôm nay, lịch sắp tới, số ca đã khám trong tháng | MVP |
| D-03 | Xem lịch làm việc hằng tuần & ngày nghỉ của mình | MVP |
| D-04 | Xem danh sách lịch khám được phân công (lọc ngày, trạng thái) | MVP |
| D-05 | Xem chi tiết lịch khám: thông tin khách hàng, thú cưng, lịch sử khám của thú cưng | MVP |
| D-06 | Xác nhận tiếp nhận lịch (`PENDING → CONFIRMED`) | MVP |
| D-07 | Đánh dấu khách không đến (`CONFIRMED → NO_SHOW`) | MVP |
| D-08 | Tạo hồ sơ khám: triệu chứng, chẩn đoán, điều trị, ghi chú, ngày tái khám (→ `COMPLETED`) | MVP |
| D-09 | Cập nhật hồ sơ khám đã tạo | MVP |
| D-10 | Xem lịch sử các ca đã khám | MVP |
| D-11 | Xem / cập nhật thông tin cá nhân | MVP |
| D-12 | Gửi yêu cầu nghỉ phép để Admin duyệt | EXT |
| D-13 | **Đặt lịch giúp khách gọi điện**: tìm khách theo SĐT, chọn/thêm nhanh thú cưng, chọn dịch vụ và khung giờ trống **trong lịch của chính mình** (BR-APT-20) | MVP |

### 1.4. Admin

| Nhóm | Mã | Chức năng | Ưu tiên |
|---|---|---|---|
| Dashboard | A-01 | Thẻ số liệu: khách hàng, bác sĩ, thú cưng, lịch khám, đơn hàng, doanh thu, chi phí, lợi nhuận | MVP |
| | A-02 | Biểu đồ doanh thu/chi phí theo tháng (Chart.js) | MVP |
| Tài khoản | A-03 | Danh sách tài khoản tất cả role, tìm kiếm, khóa/mở khóa (không áp dụng cho tài khoản Admin) | MVP |
| | A-04 | Tạo tài khoản Doctor. **Không** tạo thêm Admin và **không** đổi mật khẩu Admin (1 Admin cố định, mật khẩu `Test@123` – BR-ACC-10) | MVP |
| Khách hàng | A-05 | Danh sách, tìm kiếm, xem chi tiết + danh sách thú cưng, thêm, sửa, khóa | MVP |
| Bác sĩ | A-06 | Tạo/sửa bác sĩ, khóa/mở khóa | MVP |
| | A-07 | Quản lý lịch làm việc hằng tuần (ca theo thứ) | MVP |
| | A-08 | Quản lý thời gian nghỉ | MVP |
| | A-09 | Xem lịch khám theo từng bác sĩ | MVP |
| Thú cưng đang bán | A-10 | CRUD thú cưng đang bán (loài, giống, giới tính, tuổi, tiêm phòng, giá, **số lượng tồn kho**), upload ảnh, ẩn/hiện | MVP |
| Sản phẩm | A-11 | CRUD danh mục | MVP |
| | A-12 | CRUD sản phẩm: giá, tồn kho, ảnh, ẩn/hiện | MVP |
| Dịch vụ | A-13 | CRUD dịch vụ: loại (Khám bệnh / Grooming), giá, thời lượng, bật/tắt | MVP |
| | A-13b | Cấu hình khu grooming: **số chỗ** phục vụ đồng thời, giờ mở cửa | MVP |
| Lịch hẹn | A-14 | Xem tất cả lịch hẹn, tìm kiếm, lọc (loại Khám bệnh/Dịch vụ, ngày, bác sĩ, trạng thái) | MVP |
| | A-15 | Tạo lịch giúp khách gọi điện (chọn khách → thú cưng → dịch vụ → bác sĩ nếu là khám → giờ) | MVP |
| | A-16 | Xác nhận, hủy, điều chỉnh (đổi giờ/bác sĩ) lịch; **xử lý lịch grooming** (hoàn thành, khách không đến, ghi chú) | MVP |
| Hồ sơ khám | A-17 | Xem danh sách và chi tiết hồ sơ khám (chỉ đọc) | MVP |
| Đơn hàng | A-18 | Danh sách (lọc theo hình thức Giao hàng / Đến shop), chi tiết, xác nhận, cập nhật trạng thái theo hình thức (`SHIPPING`/`DELIVERED` hoặc `COMPLETED`), hủy (hoàn kho) | MVP |
| Khuyến mãi | A-19 | CRUD mã giảm giá (% hoặc số tiền, thời gian, đơn tối thiểu, giới hạn lượt), bật/tắt | MVP |
| Thu chi | A-20 | CRUD loại chi phí và khoản chi phí | MVP |
| Báo cáo | A-21 | Doanh thu bán thú cưng, bán sản phẩm, khám bệnh, dịch vụ grooming; chi phí; lợi nhuận – lọc theo ngày/tháng/năm | MVP |
| | A-22 | Xuất báo cáo Excel/PDF | EXT |
| | A-23 | Nhật ký hoạt động (audit log) | EXT |

---

## 2. PHÂN LOẠI MVP VÀ CHỨC NĂNG MỞ RỘNG

> **MVP** (Minimum Viable Product – sản phẩm khả dụng tối thiểu): tập chức năng nhỏ nhất nhưng **chạy được trọn vẹn** và đủ để demo, đáp ứng 15 tiêu chí nghiệm thu.

| Mức | Nội dung | Mục đích |
|---|---|---|
| **MVP – Lõi (Core)** | Đăng ký/đăng nhập/phân quyền, OTP demo, quản lý thú cưng, **đặt lịch khám không trùng**, **đặt dịch vụ grooming không vượt chỗ**, xử lý lịch của bác sĩ, hồ sơ khám, giỏ hàng, đặt hàng, tồn kho, khuyến mãi | Nghiệp vụ chấm điểm chính |
| **MVP – Quản trị** | CRUD sản phẩm/danh mục/dịch vụ/thú cưng đang bán/bác sĩ/lịch làm việc/khuyến mãi/thu chi, quản lý tồn kho, dashboard, báo cáo | Đủ tiêu chí "Admin quản lý toàn bộ hệ thống" |
| **EXT – Ưu tiên cao** | Upload ảnh thú cưng của khách, email nhắc lịch, quên mật khẩu | Tăng trải nghiệm |
| **EXT – Tương lai** | Role STAFF (chọn nhân viên grooming), giá dịch vụ theo cân nặng, bán tại quầy (POS), thanh toán online, SMS thật, đánh giá, nhiều chi nhánh, xuất Excel/PDF, audit log, REST API cho mobile | Hướng phát triển trong báo cáo |

---

## 3. SƠ ĐỒ USE CASE TỔNG QUAN

> Mermaid không có loại sơ đồ Use Case chuẩn, nên bên dưới dùng `flowchart` mô phỏng. Bản **PlantUML chuẩn UML** nằm ở [diagrams/use-case.puml](diagrams/use-case.puml) (mở bằng extension "PlantUML" trong VS Code hoặc dán vào https://www.plantuml.com/plantuml).

```mermaid
flowchart LR
    Guest(["👤 Guest"])
    Customer(["👤 Customer"])
    Doctor(["🩺 Doctor"])
    Admin(["🛡️ Admin"])
    SMS(["📱 SMS Gateway"])

    subgraph SYS["Hệ thống Cún Cưng"]
        direction TB
        UC1(("Xem sản phẩm, dịch vụ,<br/>thú cưng đang bán"))
        UC2(("Đăng ký / Đăng nhập"))
        UC3(("Xác thực SĐT (OTP)"))
        UC4(("Quản lý thú cưng<br/>của mình"))
        UC5(("Đặt lịch hẹn<br/>(Khám bệnh / Dịch vụ)"))
        UC6(("Xem / Hủy lịch khám"))
        UC7(("Xem hồ sơ khám"))
        UC8(("Giỏ hàng & Đặt hàng"))
        UC9(("Áp dụng mã giảm giá"))
        UC10(("Theo dõi đơn hàng"))
        UC11(("Xem lịch làm việc"))
        UC12(("Xử lý lịch được<br/>phân công"))
        UC13(("Tạo / Cập nhật<br/>hồ sơ khám"))
        UC14(("Quản lý tài khoản,<br/>khách hàng, bác sĩ"))
        UC15(("Quản lý lịch làm việc<br/>& ngày nghỉ"))
        UC16(("Quản lý sản phẩm, danh mục,<br/>dịch vụ, thú cưng đang bán,<br/>tồn kho"))
        UC17(("Quản lý lịch hẹn<br/>(tạo giúp, xác nhận, hủy,<br/>xử lý grooming)"))
        UC18(("Quản lý đơn hàng"))
        UC19(("Quản lý khuyến mãi"))
        UC20(("Quản lý thu chi<br/>& báo cáo"))
        UC21(("Kiểm tra trùng lịch"))
        UC22(("Đặt lịch giúp khách<br/>gọi điện"))
    end

    Guest --- UC1
    Guest --- UC2
    Customer --- UC1
    Customer --- UC3
    Customer --- UC4
    Customer --- UC5
    Customer --- UC6
    Customer --- UC7
    Customer --- UC8
    Customer --- UC10
    Doctor --- UC11
    Doctor --- UC12
    Doctor --- UC13
    Doctor --- UC22
    Admin --- UC14
    Admin --- UC15
    Admin --- UC16
    Admin --- UC17
    Admin --- UC18
    Admin --- UC19
    Admin --- UC20
    UC3 --- SMS

    UC5 -. "include" .-> UC21
    UC17 -. "include" .-> UC21
    UC22 -. "include" .-> UC21
    UC8 -. "extend" .-> UC9
```

Giải thích quan hệ:
- **`<<include>>`** (bắt buộc bao gồm): "Đặt lịch khám", "Admin tạo lịch giúp" và "Doctor đặt lịch giúp khách gọi điện" **luôn luôn** gọi "Kiểm tra trùng lịch" → Admin và Doctor cũng phải tuân thủ quy tắc.
- **`<<extend>>`** (mở rộng tùy chọn): "Áp dụng mã giảm giá" chỉ xảy ra khi khách **có** nhập mã.
- Customer **kế thừa** (generalization) mọi use case của Guest.

---

## 4. DANH SÁCH USE CASE CHI TIẾT

| Mã UC | Tên | Actor chính |
|---|---|---|
| UC-01 | Đăng ký tài khoản | Guest |
| UC-02 | Đăng nhập / Đăng xuất | Guest, Customer, Doctor, Admin |
| UC-03 | Xác thực số điện thoại | Customer |
| UC-04 | Quản lý thú cưng cá nhân | Customer |
| UC-05 | **Đặt lịch hẹn** (Khám bệnh / Dịch vụ grooming) | Customer |
| UC-06 | Hủy lịch hẹn | Customer, Admin |
| UC-07 | Xem hồ sơ khám bệnh | Customer, Doctor, Admin |
| UC-08 | Quản lý giỏ hàng | Customer |
| UC-09 | **Đặt hàng** | Customer |
| UC-10 | Hủy đơn hàng | Customer, Admin |
| UC-11 | Xác nhận / xử lý lịch hẹn (khám: Doctor, Admin; grooming: Admin) | Doctor, Admin |
| UC-12 | Tạo / cập nhật hồ sơ khám | Doctor |
| UC-13 | Tạo lịch hẹn giúp khách gọi điện (Doctor: chỉ khám bệnh, lịch của mình) | Admin, Doctor |
| UC-14 | Quản lý lịch làm việc & ngày nghỉ bác sĩ | Admin |
| UC-15 | Quản lý sản phẩm & danh mục | Admin |
| UC-16 | Quản lý khuyến mãi | Admin |
| UC-17 | Quản lý thu chi & báo cáo | Admin |
| UC-18 | Quản lý tài khoản | Admin |

---

## 5. ĐẶC TẢ USE CASE QUAN TRỌNG NHẤT: UC-05 ĐẶT LỊCH HẸN (TRỌNG TÂM: KHÁM BỆNH)

> Luồng **Dịch vụ grooming** giống hệt, chỉ khác: bước 4 không chọn bác sĩ; bước 6 khóa dòng `service_resources` (khu grooming) thay cho dòng bác sĩ và kiểm tra **số chỗ** (BR-GRM-04) thay cho trùng lịch bác sĩ; ngoại lệ 6c thành "Khung giờ đã kín chỗ".

| Mục | Nội dung |
|---|---|
| **Mã / Tên** | UC-05 – Đặt lịch khám |
| **Actor** | Customer |
| **Mô tả** | Khách hàng đặt lịch khám thú y cho thú cưng của mình tại khung giờ còn trống |
| **Tiền điều kiện** (Pre-condition) | Đã đăng nhập role CUSTOMER; SĐT đã xác thực; có ít nhất 1 thú cưng |
| **Hậu điều kiện** (Post-condition) | Một bản ghi `appointments` trạng thái `PENDING` được lưu; khung giờ đó của bác sĩ và thú cưng bị chiếm |
| **Kích hoạt** (Trigger) | Khách nhấn menu "Đặt lịch khám" |

**Luồng chính (Main flow):**

1. Hệ thống hiển thị form: danh sách thú cưng của khách, danh sách dịch vụ khám đang hoạt động, ô chọn ngày.
2. Khách chọn thú cưng, dịch vụ, ngày khám.
3. Hệ thống tính các khung giờ trống của từng bác sĩ trong ngày đó (theo ca làm việc, trừ ngày nghỉ, trừ lịch active, trừ giờ đã qua) và hiển thị.
4. Khách chọn khung giờ và chọn bác sĩ cụ thể (hoặc "Hệ thống đề xuất").
5. Khách nhấn **Xác nhận đặt lịch**.
6. Hệ thống mở transaction, **khóa bản ghi bác sĩ và thú cưng**, kiểm tra lại BR-APT-02 → BR-APT-11.
7. Hệ thống lưu lịch `PENDING`, sinh mã lịch, commit transaction.
8. Hệ thống chuyển tới trang "Lịch khám của tôi" với thông báo "Đặt lịch thành công – Mã APT-…".

**Luồng thay thế / ngoại lệ (Alternative / Exception flows):**

| Mã | Điều kiện | Xử lý |
|---|---|---|
| 1a | Chưa đăng nhập | Spring Security chuyển tới `/login`, đăng nhập xong quay lại trang đặt lịch |
| 1b | SĐT chưa xác thực | Chuyển tới `/account/verify-phone`, hiện thông báo yêu cầu xác thực |
| 1c | Chưa có thú cưng | Hiện thông báo + nút "Thêm thú cưng" |
| 3a | Ngày không có khung giờ trống | Hiện "Ngày này đã kín lịch, vui lòng chọn ngày khác" |
| 4a | Chọn "Hệ thống đề xuất" | Chọn bác sĩ trống tại giờ đó có **ít lịch active nhất** trong ngày |
| 6a | Ngày giờ trong quá khứ / quá gần (< 60 phút) | Từ chối: "Không thể đặt lịch trong quá khứ…" |
| 6b | Ngoài ca làm việc / trong ngày nghỉ bác sĩ | Từ chối: "Bác sĩ không làm việc trong khung giờ này" |
| 6c | Bác sĩ đã có lịch chồng lấn (ví dụ người khác vừa đặt xong) | Từ chối: "Khung giờ vừa được đặt, vui lòng chọn giờ khác" và tải lại khung giờ trống |
| 6d | Thú cưng đã có lịch active chồng lấn | Từ chối: "Thú cưng đã có lịch khám trong khoảng thời gian này" |
| 6e | Thú cưng không thuộc khách (sửa request thủ công) | Từ chối với lỗi 403 / thông báo "Không có quyền" |

**Business rules áp dụng:** BR-APT-01 → BR-APT-14.

> Các đặc tả UC còn lại (UC-01, UC-09, UC-12, UC-13…) sẽ được bổ sung dần ở giai đoạn tương ứng và tổng hợp ở Giai đoạn 10.

