# 01. TỔNG QUAN DỰ ÁN VÀ PHÂN TÍCH NGHIỆP VỤ

> Giai đoạn 1 – Phân tích và thiết kế. Tài liệu này dùng trực tiếp cho chương "Giới thiệu đề tài" và "Phân tích yêu cầu" của báo cáo.
>
> **Lịch sử cập nhật:**
> - v1.0 (12/11/2026): Bản đầu tiên.
> - v1.1 (12/11/2026): Bổ sung luồng đăng ký, tài khoản Admin duy nhất, hai hình thức nhận hàng, quy tắc hủy đơn, các business rule còn thiếu.
> - v1.2 (12/11/2026): Theo 4 góp ý review – lý do "khó kiểm soát tồn kho"; bán thú cưng online (tồn kho theo số con); Doctor đặt lịch giúp khách gọi điện.
> - v1.3 (12/11/2026): **Phân loại lại giao dịch thành 2 nhóm: GIAO HÀNG và ĐẾN SHOP** (mục 2.4). Giao hàng gồm Bán cún/thú cưng và Mua sản phẩm. Đến shop gồm Mua hàng (hẹn đến nhận) và Đặt lịch hẹn (Khám bệnh, Dịch vụ tắm/cắt tỉa/spa). **Dịch vụ grooming đưa vào MVP** (không cần bác sĩ, giới hạn số chỗ mỗi khung giờ – BR-GRM). Bỏ quy tắc "đơn có thú cưng chỉ nhận tại shop".
> - v1.4 (12/11/2026): Chốt 6 điểm – họ tên không bắt buộc; **Admin dùng 1 mật khẩu cố định `Test@123`, không đổi được**; **phí ship cố định 30.000đ** (sau này tính theo km); **giờ hẹn nhận hàng chọn theo slot 30 phút**, slot sớm nhất = hiện tại + 30 phút làm tròn lên; **đơn Giao hàng đã xác nhận (CONFIRMED) hoặc đang giao (SHIPPING) khách không được hủy**; package gốc `com.cuncung`.

---

## 1. TỔNG QUAN DỰ ÁN CÚN CƯNG

### 1.1. Giới thiệu đề tài

**Cún Cưng** (Pet Care & Veterinary Booking System) là website phục vụ một cửa hàng chăm sóc thú cưng có phòng khám thú y và khu dịch vụ làm đẹp (grooming). Hệ thống gộp 3 mảng nghiệp vụ trên cùng một nền tảng:

| Mảng | Mô tả ngắn |
|---|---|
| **E-commerce** (thương mại điện tử) | **Bán cún/thú cưng** (trang danh sách theo loài, giống) và bán thức ăn, phụ kiện, đồ chơi, thuốc/vệ sinh; giỏ hàng; hai hình thức: **Giao hàng** (COD) hoặc **Đến shop** nhận hàng; mã giảm giá |
| **Booking** (đặt lịch hẹn đến shop) | **Khám bệnh** (chọn bác sĩ, khung giờ trống, có hồ sơ bệnh án) và **Dịch vụ** tắm, cắt tỉa, spa (không cần bác sĩ, giới hạn số chỗ); Admin hoặc bác sĩ đặt giúp khi khách gọi điện |
| **Back-office** (quản trị nội bộ) | Admin quản lý tài khoản, sản phẩm, thú cưng đang bán, **tồn kho**, dịch vụ, lịch hẹn, đơn hàng, khuyến mãi, thu chi, báo cáo |

### 1.2. Lý do chọn đề tài

1. Nhu cầu nuôi thú cưng tại Việt Nam tăng nhanh, nhiều cửa hàng vẫn nhận lịch qua điện thoại/Zalo → dễ **trùng lịch**, quá tải khu grooming, thất lạc thông tin.
2. Hồ sơ khám bệnh thường ghi giấy → khó tra cứu lịch sử điều trị.
3. **Khó kiểm soát tồn kho:** số lượng thú cưng đang bán (theo từng giống), thức ăn, phụ kiện, đồ chơi thường ghi sổ hoặc Excel → không biết chính xác còn bao nhiêu, dễ bán vượt số lượng, lệch số liệu giữa bán online và bán tại quầy.
4. Đề tài có đủ "độ khó" để thể hiện kiến thức J2EE: phân quyền 3 role, transaction, xử lý đồng thời (concurrency), quan hệ dữ liệu phức tạp, báo cáo thống kê.
5. Nghiệp vụ gần gũi, dễ trình diễn (demo) trước hội đồng.

### 1.3. Mục tiêu hệ thống

- Website chạy ổn định trên máy local, kết nối Microsoft SQL Server.
- Giao diện thân thiện, responsive (hiển thị tốt trên máy tính và điện thoại).
- Đặt lịch khám **không bao giờ trùng lịch bác sĩ**; đặt dịch vụ **không bao giờ vượt số chỗ** của khu grooming – kể cả khi nhiều người đặt cùng lúc.
- Bán hàng **không bao giờ âm tồn kho** hoặc trừ/hoàn kho hai lần.
- Phân quyền chặt chẽ: CUSTOMER, DOCTOR, ADMIN.
- Có dữ liệu demo, test case và tài liệu báo cáo đầy đủ.

### 1.4. Phạm vi (Scope)

| Trong phạm vi (In scope) | Ngoài phạm vi (Out of scope – có thể mở rộng sau) |
|---|---|
| **Giao hàng** (COD): bán cún/thú cưng và sản phẩm | Thanh toán online (VNPay, MoMo…), tích hợp hãng vận chuyển |
| **Đến shop – Mua hàng**: đặt online, hẹn giờ đến nhận, thanh toán tại quầy | Bán hàng tại quầy (POS) cho khách vãng lai |
| **Đến shop – Đặt lịch hẹn**: Khám bệnh (có bác sĩ) và Dịch vụ tắm/cắt tỉa/spa (theo số chỗ) | Chọn nhân viên grooming cụ thể (role STAFF), giá dịch vụ theo cân nặng |
| OTP xác thực SĐT dạng **demo** (in ra log) | Gửi SMS thật (đã thiết kế interface để tích hợp sau) |
| Một chi nhánh, **một tài khoản Admin** cố định | Nhiều chi nhánh, nhiều quản trị viên |
| Admin/bác sĩ đặt lịch giúp khách gọi điện (khách đã có tài khoản) | Tổng đài, đặt lịch qua chatbot |

---

## 2. PHÂN TÍCH NGHIỆP VỤ THỰC TẾ

### 2.1. Hoạt động thực tế của cửa hàng

```mermaid
flowchart LR
    A["Khách hàng<br/>(chủ thú cưng)"] -->|"Mua cún, sản phẩm"| B["Cửa hàng"]
    A -->|"Đặt lịch khám"| C["Phòng khám"]
    A -->|"Đặt lịch tắm, cắt tỉa"| S["Khu grooming"]
    C -->|"Phân công"| D["Bác sĩ thú y"]
    D -->|"Khám, ghi hồ sơ"| E["Hồ sơ bệnh án"]
    B -->|"Doanh thu bán hàng"| F["Chủ shop (Admin)"]
    C -->|"Doanh thu khám"| F
    S -->|"Doanh thu dịch vụ"| F
    F -->|"Ghi chi phí:<br/>lương, nhập hàng, điện nước"| G["Báo cáo lợi nhuận"]
```

Giải thích:
- **Khách hàng** vừa là người mua hàng, vừa là chủ thú cưng cần khám bệnh hoặc làm đẹp.
- **Bác sĩ** làm việc theo ca cố định trong tuần, có thể xin nghỉ đột xuất. Khi chủ thú cưng **gọi điện**, bác sĩ có thể **đặt lịch khám giúp** ngay trên hệ thống.
- **Khu grooming** có số bàn cố định (ví dụ 2 bàn) → mỗi khung giờ chỉ nhận tối đa bấy nhiêu thú cưng.
- **Chủ shop** cần biết: hôm nay có bao nhiêu lịch, bác sĩ nào rảnh, còn chỗ grooming không, đơn nào cần giao/chuẩn bị, **còn bao nhiêu con thú cưng/sản phẩm trong kho**, tháng này lãi/lỗ bao nhiêu.

### 2.2. Xác định Actor (tác nhân)

> **Actor** = "ai/cái gì" tương tác với hệ thống từ bên ngoài.

| Actor | Loại | Mô tả |
|---|---|---|
| **Guest** (Khách vãng lai) | Người | Chưa đăng nhập; xem trang chủ, sản phẩm, **danh sách thú cưng đang bán**, dịch vụ, khuyến mãi; đăng ký/đăng nhập |
| **Customer** (Khách hàng) | Người | Tự đăng ký; quản lý thú cưng, đặt lịch khám/dịch vụ, mua hàng (giao hàng hoặc đến shop), xem hồ sơ khám |
| **Doctor** (Bác sĩ thú y) | Người | Tài khoản do Admin tạo; xử lý lịch khám được phân công, ghi hồ sơ bệnh án; **đặt lịch khám giúp khách gọi điện** |
| **Admin** (Chủ shop) | Người | **Duy nhất một tài khoản**, tạo sẵn; toàn quyền quản trị; **xử lý lịch dịch vụ grooming** (xác nhận, hoàn thành) |
| **SMS Gateway** | Hệ thống ngoài | Gửi OTP. Bản demo: in OTP ra log (`LogSmsSender`) |
| **System Scheduler** | Hệ thống (tùy chọn) | Tác vụ định kỳ: dọn OTP hết hạn, nhắc lịch (mở rộng) |

> Guest là trạng thái "chưa đăng nhập" của Customer, không phải một role trong database. Database chỉ có 3 role: `CUSTOMER`, `DOCTOR`, `ADMIN`.

### 2.3. Các khái niệm nghiệp vụ quan trọng (Domain glossary)

| Thuật ngữ | Giải thích dễ hiểu |
|---|---|
| **Pet** (thú cưng của khách) | Thú cưng thuộc sở hữu một Customer, dùng để đặt lịch khám/dịch vụ, có hồ sơ bệnh án |
| **Pet listing** (thú cưng shop đang bán) | Một "mặt hàng thú cưng", ví dụ "Chó Poodle Tiny – đực – 2 tháng tuổi", có giá và **tồn kho = số con còn bán**. Về kỹ thuật là **sản phẩm loại `PET`**. **Không** có chủ, **không** đặt lịch được |
| **Product type** (loại sản phẩm) | `GOODS` – hàng hóa (thức ăn, phụ kiện, đồ chơi, thuốc/vệ sinh); `PET` – thú cưng đang bán |
| **Fulfillment method** (hình thức đơn hàng) | `DELIVERY` – **Giao hàng** tận nơi, trả tiền khi nhận (COD); `IN_STORE` – **Đến shop**: khách hẹn giờ đến nhận hàng và thanh toán tại quầy |
| **Service** (dịch vụ) | Có giá và thời lượng. Hai loại: `VET_EXAM` – **Khám bệnh** (cần bác sĩ); `GROOMING` – **Dịch vụ** tắm, cắt tỉa, spa (không cần bác sĩ) |
| **Appointment** (lịch hẹn) | Hẹn đến shop: thú cưng + dịch vụ + khoảng thời gian `[startAt, endAt)`; lịch khám có thêm bác sĩ |
| **Grooming capacity** (số chỗ grooming) | Số thú cưng tối đa được phục vụ **cùng lúc** ở khu grooming (ví dụ 2 bàn) |
| **DoctorSchedule** (lịch làm việc) | Ca làm việc lặp lại hằng tuần, ví dụ "Thứ 2: 08:00–12:00" |
| **DoctorTimeOff** (thời gian nghỉ) | Khoảng nghỉ đột xuất, ví dụ "15/11 cả ngày – nghỉ phép" |
| **Time slot** (khung giờ) | Các mốc giờ bắt đầu cách nhau 30 phút mà khách có thể chọn |
| **MedicalRecord** (hồ sơ khám) | Kết quả của một lịch **khám bệnh**: triệu chứng, chẩn đoán, điều trị, ngày tái khám |
| **Active appointment** (lịch đang hoạt động) | Lịch ở trạng thái `PENDING` hoặc `CONFIRMED` → **đang chiếm khung giờ/chỗ** |
| **Snapshot** (bản chụp dữ liệu) | Lưu lại giá/tên tại thời điểm đặt, để sau này đổi giá không làm sai đơn/lịch cũ |

### 2.4. Phân loại giao dịch: GIAO HÀNG và ĐẾN SHOP

Mọi giao dịch của khách được chia thành **2 nhóm lớn** – đây là cách khách nhìn thấy trên giao diện:

```mermaid
flowchart TD
    ROOT["Giao dịch của khách hàng"]
    ROOT --> GH["🚚 GIAO HÀNG<br/>(DELIVERY – thanh toán COD)"]
    ROOT --> DS["🏪 ĐẾN SHOP<br/>(IN_STORE – thanh toán tại quầy)"]

    GH --> GH1["Bán cún / thú cưng"]
    GH --> GH2["Mua sản phẩm<br/>thức ăn, phụ kiện, đồ chơi"]

    DS --> DS1["Mua hàng<br/>đặt online, hẹn giờ đến nhận"]
    DS --> DS2["Đặt lịch hẹn"]
    DS2 --> DS21["Khám bệnh<br/>(cần bác sĩ)"]
    DS2 --> DS22["Dịch vụ<br/>tắm, cắt tỉa, spa<br/>(không cần bác sĩ)"]

    GH1 -.-> ORD[("Lưu thành ĐƠN HÀNG<br/>orders")]
    GH2 -.-> ORD
    DS1 -.-> ORD
    DS21 -.-> APT[("Lưu thành LỊCH HẸN<br/>appointments")]
    DS22 -.-> APT
```

| Nhóm | Loại | Lưu ở đâu | Mã kỹ thuật | Thanh toán | Ai xử lý |
|---|---|---|---|---|---|
| **Giao hàng** | Bán cún/thú cưng | Đơn hàng | `orders.fulfillment_method = DELIVERY`, sản phẩm `PET` | COD | Admin |
| | Mua sản phẩm | Đơn hàng | `DELIVERY`, sản phẩm `GOODS` | COD | Admin |
| **Đến shop** | Mua hàng | Đơn hàng | `orders.fulfillment_method = IN_STORE` (có `pickup_at`) | Tại quầy | Admin |
| | Đặt lịch hẹn – Khám bệnh | Lịch hẹn | `services.service_type = VET_EXAM` | Tại quầy | Doctor (Admin hỗ trợ) |
| | Đặt lịch hẹn – Dịch vụ | Lịch hẹn | `services.service_type = GROOMING` | Tại quầy | Admin |

> Một đơn hàng có thể chứa **cả** thú cưng và sản phẩm (ví dụ mua 1 bé Poodle + 1 túi thức ăn) ở cả hai hình thức Giao hàng và Đến shop.

**Gợi ý giao diện:** Trang "Đơn hàng & Lịch hẹn của tôi" có 2 tab **Giao hàng** | **Đến shop**; tab Đến shop chia nhỏ: *Mua hàng*, *Khám bệnh*, *Dịch vụ*.

### 2.5. Luồng đăng ký và tài khoản

#### 2.5.1. Khách hàng mới – Đăng ký

```mermaid
flowchart LR
    A["Guest mở /register"] --> B["Nhập Email, Số điện thoại,<br/>Mật khẩu, Xác nhận mật khẩu"]
    B --> C{"Hợp lệ?<br/>email/SĐT chưa tồn tại,<br/>mật khẩu khớp"}
    C -- Không --> B
    C -- Có --> D["Tạo tài khoản CUSTOMER<br/>phone_verified = 0"]
    D --> E["Chuyển tới /login<br/>'Đăng ký thành công'"]
    E --> F["Đăng nhập bằng email + mật khẩu"]
    F --> G["Xác thực SĐT bằng OTP<br/>(bắt buộc trước khi đặt lịch hẹn)"]
```

| Trường | Bắt buộc | Kiểm tra |
|---|---|---|
| Email | ✅ | Đúng định dạng, chưa tồn tại (dùng để đăng nhập) |
| Số điện thoại | ✅ | Số di động Việt Nam 10 số (bắt đầu `03`, `05`, `07`, `08`, `09`), chưa tồn tại |
| Mật khẩu | ✅ | ≥ 8 ký tự, có cả chữ và số |
| Xác nhận mật khẩu | ✅ | Trùng với Mật khẩu |

> **Họ tên** không bắt buộc khi đăng ký (giữ form ngắn gọn). Khách bổ sung trong trang "Thông tin tài khoản"; khi đặt hàng, form luôn yêu cầu tên người nhận.

#### 2.5.2. Tài khoản Admin – Duy nhất, cố định

- Hệ thống có **đúng một** tài khoản Admin, được tạo sẵn bằng script dữ liệu khởi tạo (mật khẩu lưu dạng BCrypt).
- Thông tin đăng nhập cố định: `admin@cuncung.vn` / **`Test@123`** (lưu trong database dưới dạng BCrypt, ghi rõ trong README).
- **Không** có chức năng đăng ký/tạo thêm Admin; tài khoản Admin không thể bị khóa hoặc xóa.
- Admin dùng **một mật khẩu cứng duy nhất**, **không có** chức năng đổi mật khẩu Admin trên giao diện.
- ⚠️ Đây là thiết lập cho môi trường học tập/demo. Nếu triển khai thật phải đổi mật khẩu trực tiếp trong database (chạy lại script với hash BCrypt mới).

#### 2.5.3. Tài khoản Doctor

- Chỉ Admin tạo; bác sĩ đăng nhập bằng email + mật khẩu do Admin cấp và nên đổi mật khẩu ở lần đầu.

### 2.6. Luồng Đặt lịch hẹn (Khám bệnh / Dịch vụ)

1. Khách đăng nhập; nếu SĐT chưa xác thực → chuyển tới trang xác thực OTP.
2. Vào **Đến shop → Đặt lịch hẹn** → chọn **thú cưng của mình** (nếu chưa có → nhắc thêm thú cưng).
3. Chọn **loại lịch hẹn**: **Khám bệnh** hoặc **Dịch vụ** → chọn dịch vụ cụ thể (ví dụ "Khám tổng quát 30 phút", "Tắm + sấy 60 phút", "Cắt tỉa tạo kiểu 90 phút").
4. Chọn **ngày** → hệ thống hiển thị **khung giờ còn trống**:
   - *Khám bệnh*: theo ca làm việc bác sĩ, trừ ngày nghỉ, trừ lịch active của bác sĩ.
   - *Dịch vụ*: theo giờ mở cửa khu grooming, khung giờ còn trống khi **số lịch grooming đang chồng lấn < số chỗ**.
5. *Khám bệnh*: chọn bác sĩ cụ thể **hoặc** "Để hệ thống đề xuất" (bác sĩ rảnh, ít lịch nhất trong ngày). *Dịch vụ*: không chọn người thực hiện.
6. Xác nhận → **Service kiểm tra lại toàn bộ quy tắc trong transaction có khóa** → lưu lịch `PENDING`.
7. Hiển thị thông báo thành công + mã lịch (ví dụ `APT-20261112-0001`).
8. Xác nhận lịch → `CONFIRMED` (khám: Admin hoặc bác sĩ; dịch vụ: Admin). Đến giờ hẹn, thực hiện xong → `COMPLETED` (khám: bác sĩ tạo hồ sơ khám; dịch vụ: Admin đánh dấu hoàn thành).

#### 2.6.1. Đặt lịch giúp khách gọi điện (Admin / Doctor)

```mermaid
flowchart LR
    A["Khách gọi điện<br/>đến shop"] --> B["Admin/Doctor tìm khách<br/>theo SĐT"]
    B --> C{"Đã có tài khoản?"}
    C -- Không --> C1["Admin tạo tài khoản khách<br/>(Doctor chuyển cho Admin)"] --> B
    C -- Có --> D["Chọn thú cưng của khách<br/>(hoặc thêm nhanh thú cưng mới)"]
    D --> E["Chọn dịch vụ, ngày, khung giờ trống"]
    E --> F["Xác nhận → kiểm tra toàn bộ rule<br/>trong transaction có khóa"]
    F --> G["Lưu lịch CONFIRMED<br/>created_by = người đặt giúp"]
```

- Dùng **chung** hàm kiểm tra và khóa với luồng khách tự đặt → không thể tạo lịch trùng hoặc vượt chỗ.
- Lịch đặt qua điện thoại được lưu thẳng trạng thái `CONFIRMED`.
- **Doctor** chỉ đặt giúp lịch **Khám bệnh** vào lịch của **chính mình**; **Admin** đặt giúp cả Khám bệnh (bác sĩ bất kỳ) và Dịch vụ.

### 2.7. Vòng đời (State machine) lịch hẹn

Áp dụng chung cho Khám bệnh và Dịch vụ.

```mermaid
stateDiagram-v2
    [*] --> PENDING: Customer tự đặt online
    [*] --> CONFIRMED: Admin/Doctor đặt giúp qua điện thoại
    PENDING --> CONFIRMED: Xác nhận (khám - Admin/Doctor, dịch vụ - Admin)
    PENDING --> CANCELLED: Customer hủy / Admin hủy
    CONFIRMED --> COMPLETED: Thực hiện xong (từ giờ hẹn trở đi)
    CONFIRMED --> CANCELLED: Customer hủy (đúng hạn) / Admin hủy
    CONFIRMED --> NO_SHOW: Đánh dấu khách không đến (sau giờ hẹn)
    COMPLETED --> [*]
    CANCELLED --> [*]
    NO_SHOW --> [*]
```

| Trạng thái | Ý nghĩa | Chiếm khung giờ/chỗ? |
|---|---|---|
| `PENDING` | Chờ xác nhận | ✅ Có |
| `CONFIRMED` | Đã xác nhận | ✅ Có |
| `COMPLETED` | Đã thực hiện xong | ❌ Không |
| `CANCELLED` | Đã hủy | ❌ Không |
| `NO_SHOW` | Khách không đến | ❌ Không |

> Mọi chuyển trạng thái không có trong sơ đồ (ví dụ `COMPLETED → PENDING`) đều bị Service từ chối.

### 2.8. Vòng đời đơn hàng (Giao hàng / Đến shop – Mua hàng)

| Hình thức | Mã | Thanh toán | Thông tin bắt buộc | Phí vận chuyển |
|---|---|---|---|---|
| **Giao hàng** | `DELIVERY` | COD – trả tiền khi nhận hàng | Tên người nhận, SĐT, địa chỉ giao | Theo BR-ORD-10 |
| **Đến shop** | `IN_STORE` | Thanh toán tại quầy | Tên người nhận, SĐT, **ngày giờ hẹn đến nhận** | 0đ |

#### 2.8.1. Đơn Giao hàng (DELIVERY)

```mermaid
stateDiagram-v2
    [*] --> PENDING: Customer đặt hàng (trừ kho)
    PENDING --> CONFIRMED: Admin gọi điện xác nhận với khách
    PENDING --> CANCELLED: Customer/Admin hủy (hoàn kho)
    CONFIRMED --> SHIPPING: Admin giao cho shipper
    CONFIRMED --> CANCELLED: Chỉ Admin hủy (hoàn kho)
    SHIPPING --> DELIVERED: Giao thành công, đã thu tiền COD
    SHIPPING --> CANCELLED: Chỉ Admin – giao thất bại (hoàn kho)
    DELIVERED --> [*]
    CANCELLED --> [*]
```

#### 2.8.2. Đơn Đến shop – Mua hàng (IN_STORE) – không có SHIPPING, DELIVERED

```mermaid
stateDiagram-v2
    [*] --> PENDING: Customer đặt hàng + hẹn giờ đến nhận (trừ kho)
    PENDING --> CONFIRMED: Admin xác nhận, chuẩn bị hàng
    PENDING --> CANCELLED: Customer/Admin hủy (hoàn kho)
    CONFIRMED --> COMPLETED: Khách đến nhận và thanh toán tại quầy
    CONFIRMED --> CANCELLED: Customer/Admin hủy (hoàn kho)
    COMPLETED --> [*]
    CANCELLED --> [*]
```

#### 2.8.3. Ma trận quyền hủy đơn

| Trạng thái hiện tại | Giao hàng – Customer | Giao hàng – Admin | Đến shop – Customer | Đến shop – Admin |
|---|---|---|---|---|
| `PENDING` | ✅ | ✅ | ✅ | ✅ |
| `CONFIRMED` | ❌ (đã gọi xác nhận) | ✅ | ✅ | ✅ |
| `SHIPPING` | ❌ (đang giao) | ✅ (giao thất bại) | – | – |
| `DELIVERED` | ❌ | ❌ | – | – |
| `COMPLETED` | – | – | ❌ | ❌ |
| `CANCELLED` | ❌ (đã hủy) | ❌ | ❌ | ❌ |

> **Quyết định thiết kế:** Trừ kho ngay khi đặt hàng (`PENDING`) để giữ hàng cho khách, tránh bán vượt tồn kho. Khi hủy → hoàn kho **đúng một lần** (vì chỉ có một lần chuyển sang `CANCELLED`, được bảo vệ bằng khóa).

### 2.9. Danh sách Business Rules (quy tắc nghiệp vụ)

Mỗi rule có mã để tham chiếu khi viết code và test case.

#### Lịch hẹn chung & Khám bệnh (BR-APT)

| Mã | Quy tắc |
|---|---|
| BR-APT-01 | Phải đăng nhập với role CUSTOMER (tự đặt), hoặc ADMIN/DOCTOR (đặt giúp) mới được tạo lịch hẹn |
| BR-APT-02 | Customer **tự đặt** phải **xác thực số điện thoại** trước (xem BR-APT-17 cho trường hợp đặt giúp) |
| BR-APT-03 | Thú cưng phải **thuộc sở hữu** của khách hàng được đặt lịch và chưa bị xóa |
| BR-APT-04 | Không được đặt lịch **trong quá khứ**; phải đặt trước ít nhất **60 phút** và tối đa **30 ngày** |
| BR-APT-05 | *Khám bệnh*: khoảng `[startAt, endAt)` phải **nằm trọn** trong một ca làm việc (DoctorSchedule) của bác sĩ |
| BR-APT-06 | *Khám bệnh*: không được giao với bất kỳ **thời gian nghỉ** (DoctorTimeOff) nào của bác sĩ |
| BR-APT-07 | *Khám bệnh*: **Bác sĩ không có hai lịch active chồng lấn**: tồn tại lịch X active với `X.startAt < newEnd AND X.endAt > newStart` → từ chối |
| BR-APT-08 | **Thú cưng không có hai lịch active chồng lấn** – áp dụng **chung cho cả khám bệnh và dịch vụ** (một bé không thể vừa khám vừa tắm cùng lúc) |
| BR-APT-09 | Chỉ `PENDING`, `CONFIRMED` được tính là active. `CANCELLED`, `COMPLETED`, `NO_SHOW` không chiếm chỗ |
| BR-APT-10 | `endAt = startAt + service.durationMinutes`. Giờ bắt đầu phải là bội số **30 phút** (08:00, 08:30…) |
| BR-APT-11 | Dịch vụ phải đang **hoạt động**; với khám bệnh, bác sĩ phải đang hoạt động (không bị khóa, đang nhận lịch) |
| BR-APT-12 | Customer chỉ được hủy lịch `PENDING`/`CONFIRMED` và trước giờ hẹn ít nhất **2 giờ**. Admin hủy được bất kỳ lúc nào khi lịch còn `PENDING`/`CONFIRMED` |
| BR-APT-13 | **Admin và Doctor cũng phải tuân thủ BR-APT-03 → BR-APT-11 và BR-GRM** khi tạo/điều chỉnh lịch giúp khách (trừ BR-APT-02, xem BR-APT-17) |
| BR-APT-14 | Kiểm tra tại **tầng Service, trong transaction có khóa bi quan (pessimistic lock)** để chống double booking đồng thời |
| BR-APT-15 | Doctor chỉ thao tác trên lịch khám **được phân công cho mình**; Doctor không thao tác lịch dịch vụ grooming |
| BR-APT-16 | Điều chỉnh lịch (reschedule) = kiểm tra lại toàn bộ rule, **loại trừ chính lịch đang sửa** khỏi kiểm tra trùng/đếm chỗ |
| BR-APT-17 | Admin/Doctor đặt lịch giúp khách: **không bắt buộc** khách đã xác thực SĐT (đã xác minh qua cuộc gọi), nhưng khách **phải có** tài khoản và số điện thoại |
| BR-APT-18 | Chỉ được chuyển sang `COMPLETED` hoặc `NO_SHOW` khi **thời điểm hiện tại ≥ startAt**; đánh dấu thủ công |
| BR-APT-19 | Phí = `appointments.price` (snapshot giá dịch vụ lúc đặt), **thu tại quầy**; được tính là đã thu khi lịch chuyển sang `COMPLETED` |
| BR-APT-20 | **Doctor đặt lịch giúp**: chỉ lịch **Khám bệnh**, luôn gán cho **chính bác sĩ đó**; tìm khách theo SĐT, được **thêm nhanh** thú cưng mới cho khách; lưu `CONFIRMED`; `created_by` ghi nhận bác sĩ. Doctor **không** tạo được tài khoản khách hàng |

#### Dịch vụ tắm, cắt tỉa, spa (BR-GRM)

| Mã | Quy tắc |
|---|---|
| BR-GRM-01 | Dịch vụ loại `GROOMING` **không cần bác sĩ** (`doctor_id` để trống); khách không chọn người thực hiện |
| BR-GRM-02 | Khu grooming có **số chỗ phục vụ đồng thời** (mặc định **2**) và **giờ mở cửa** (mặc định **08:00–18:00** hằng ngày) – Admin cấu hình được |
| BR-GRM-03 | Khoảng `[startAt, endAt)` phải nằm trọn trong giờ mở cửa khu grooming |
| BR-GRM-04 | **Không vượt số chỗ:** số lịch grooming active chồng lấn với khoảng mới (`X.startAt < newEnd AND X.endAt > newStart`) phải **nhỏ hơn** số chỗ, nếu không → từ chối "Khung giờ đã kín chỗ" |
| BR-GRM-05 | Chống vượt chỗ khi đặt đồng thời: **khóa dòng cấu hình khu grooming** (pessimistic lock) trước khi đếm, cùng cơ chế với khóa bác sĩ |
| BR-GRM-06 | Admin xác nhận, đánh dấu hoàn thành/khách không đến; lịch grooming **không** có hồ sơ bệnh án (có thể ghi chú khi hoàn thành) |

#### Hồ sơ khám bệnh (BR-MR)

| Mã | Quy tắc |
|---|---|
| BR-MR-01 | Chỉ lịch **Khám bệnh** mới có hồ sơ; mỗi lịch khám có **tối đa một** hồ sơ (quan hệ 1-1) |
| BR-MR-02 | Chỉ bác sĩ phụ trách lịch đó mới được tạo/sửa hồ sơ; lịch phải ở trạng thái `CONFIRMED` (tạo hồ sơ đồng thời chuyển sang `COMPLETED`, tuân theo BR-APT-18) hoặc `COMPLETED` |
| BR-MR-03 | Customer chỉ xem hồ sơ của thú cưng thuộc sở hữu mình |
| BR-MR-04 | Ngày tái khám (nếu có) phải sau ngày khám |

#### Thú cưng của khách (BR-PET)

| Mã | Quy tắc |
|---|---|
| BR-PET-01 | **Không cho xóa** thú cưng đang có lịch `PENDING`/`CONFIRMED`; khách phải hủy lịch trước |
| BR-PET-02 | Xóa thú cưng là **xóa mềm** (`deleted = 1`) để giữ lịch sử khám và hồ sơ bệnh án |
| BR-PET-03 | Customer chỉ xem/sửa/xóa thú cưng của mình |

#### Thú cưng shop đang bán (BR-SHP)

| Mã | Quy tắc |
|---|---|
| BR-SHP-01 | Thú cưng đang bán là **sản phẩm loại `PET`**, có trang danh sách riêng (`/pets`), lọc theo loài, giống, giới tính, độ tuổi, khoảng giá |
| BR-SHP-02 | Tồn kho = **số con còn bán**. Khi tồn kho = 0 → vẫn hiển thị nhãn **"Đã bán hết"** và không cho thêm vào giỏ. Chỉ `visible = 0` mới bị ẩn |
| BR-SHP-03 | Áp dụng chung BR-ORD-01 → BR-ORD-06 (giỏ hàng, trừ kho nguyên tử, hoàn kho khi hủy); bán được qua cả **Giao hàng** và **Đến shop** |
| BR-SHP-04 | Mỗi mặt hàng thú cưng phải có: loài, giống, giới tính, tuổi (tháng), tình trạng tiêm phòng/tẩy giun, ảnh |
| BR-SHP-05 | Chỉ Admin được thêm/sửa/ẩn thú cưng đang bán và điều chỉnh tồn kho |

#### Bán hàng (BR-ORD)

| Mã | Quy tắc |
|---|---|
| BR-ORD-01 | Chỉ thêm vào giỏ sản phẩm đang hiển thị và còn hàng; số lượng ≥ 1 |
| BR-ORD-02 | Khi đặt hàng: kiểm tra tồn kho **lần cuối trong transaction**, trừ kho bằng câu lệnh nguyên tử `UPDATE ... SET stock = stock - q WHERE id = ? AND stock >= q` |
| BR-ORD-03 | Tồn kho **không bao giờ âm** (thêm `CHECK (stock_quantity >= 0)` ở database) |
| BR-ORD-04 | Lưu **snapshot** tên sản phẩm và đơn giá vào OrderItem |
| BR-ORD-05 | Quyền hủy đơn theo **ma trận mục 2.8.3**: Giao hàng – Customer **chỉ** hủy được khi `PENDING`; **không** hủy được khi đã `CONFIRMED` (Admin đã gọi xác nhận), `SHIPPING`, `DELIVERED` – muốn hủy phải gọi shop; Admin hủy được `PENDING`, `CONFIRMED`, `SHIPPING` (giao thất bại). Đến shop – Customer và Admin hủy được khi chưa `COMPLETED` |
| BR-ORD-06 | Hủy đơn → hoàn kho **đúng một lần** (khóa dòng đơn hàng + kiểm tra trạng thái cũ trước khi chuyển) |
| BR-ORD-07 | Doanh thu bán hàng chỉ tính đơn đã hoàn tất: Giao hàng ở `DELIVERED`, Đến shop ở `COMPLETED` |
| BR-ORD-08 | Customer chỉ xem đơn hàng của mình |
| BR-ORD-09 | Trạng thái hợp lệ theo hình thức: `DELIVERY` dùng `PENDING → CONFIRMED → SHIPPING → DELIVERED` (+ `CANCELLED`); `IN_STORE` dùng `PENDING → CONFIRMED → COMPLETED` (+ `CANCELLED`) |
| BR-ORD-10 | Phí vận chuyển: Giao hàng – **cố định 30.000đ**/đơn; Đến shop – **0đ**. Phí lấy từ cấu hình (`app.shipping.flat-fee`) qua một class tính phí riêng (`ShippingFeeCalculator`) để sau này đổi sang **tính theo km** mà không sửa logic đặt hàng |
| BR-ORD-11 | Thanh toán: Giao hàng → `COD`, chuyển `PAID` khi `DELIVERED`; Đến shop → `PAY_AT_STORE`, chuyển `PAID` khi `COMPLETED`. Đơn hủy giữ `UNPAID` |
| BR-ORD-12 | Giỏ hàng luôn hiển thị **giá hiện tại**; giá chỉ được "chốt" (snapshot) khi đặt hàng. Nếu số lượng trong giỏ vượt tồn kho hoặc sản phẩm bị ẩn → báo khách điều chỉnh |
| BR-ORD-13 | Đơn Đến shop – **giờ hẹn nhận chọn theo slot 30 phút**: slot sớm nhất = thời điểm đặt + **30 phút**, **làm tròn lên** mốc :00 hoặc :30 kế tiếp (ví dụ đặt lúc 14:10 → 14:40 → slot đầu tiên **15:00**, tiếp theo 15:30, 16:00…; đặt lúc 14:00 → 14:30 → slot đầu **14:30**). Slot phải nằm trong giờ mở cửa **08:00–20:00** (ngoài giờ thì nhảy sang 08:00 ngày kế tiếp) và trong vòng **7 ngày**. Server **tính lại** slot hợp lệ khi đặt hàng, không tin giá trị gửi từ trình duyệt. Quá giờ hẹn 3 ngày mà khách chưa đến → Admin được hủy (hoàn kho) |
| BR-ORD-14 | Mọi đơn **Giao hàng** (đặc biệt đơn có **thú cưng**): Admin **gọi điện xác nhận** với khách trước khi chuyển `CONFIRMED`; từ lúc `CONFIRMED` trở đi khách **không** tự hủy online được (BR-ORD-05). Đơn có thú cưng giao kèm sổ tiêm phòng (ghi chú trên đơn) |

#### Khuyến mãi (BR-PRO)

| Mã | Quy tắc |
|---|---|
| BR-PRO-01 | Mã hợp lệ khi: `active = 1`, `startAt ≤ now ≤ endAt`, chưa vượt `usageLimit`, chưa vượt giới hạn mỗi người |
| BR-PRO-02 | Tạm tính đơn hàng ≥ `minOrderAmount` |
| BR-PRO-03 | `PERCENT`: giảm = subtotal × % (không vượt `maxDiscountAmount` nếu có). `FIXED`: giảm số tiền cố định. Giảm **không vượt quá** subtotal và **không áp dụng** cho phí vận chuyển |
| BR-PRO-04 | Mỗi đơn dùng tối đa **1 mã**; bản demo chỉ áp dụng cho **đơn hàng** (chưa áp dụng cho lịch hẹn). Hủy đơn → trả lại lượt dùng mã |
| BR-PRO-05 | Khi đếm lượt dùng (`perUserLimit`, `usageLimit`) chỉ tính các đơn **chưa bị hủy** |

#### Tài khoản và xác thực (BR-ACC)

| Mã | Quy tắc |
|---|---|
| BR-ACC-01 | Email là duy nhất, dùng để đăng nhập. Số điện thoại là duy nhất |
| BR-ACC-02 | Mật khẩu mã hóa **BCrypt**, tối thiểu 8 ký tự, có chữ và số |
| BR-ACC-03 | Đăng ký công khai luôn tạo role **CUSTOMER**. Tài khoản DOCTOR chỉ do Admin tạo |
| BR-ACC-04 | Tài khoản bị khóa không đăng nhập được |
| BR-ACC-05 | OTP: 6 chữ số, hết hạn sau **5 phút**, tối đa **5 lần nhập sai**, gửi lại sau **60 giây**; OTP lưu dạng **hash** |
| BR-ACC-06 | OTP chỉ in ra log khi chạy profile `dev` |
| BR-ACC-07 | Form đăng ký gồm **Email, Số điện thoại, Mật khẩu, Xác nhận mật khẩu**; đăng ký thành công → chuyển tới trang đăng nhập |
| BR-ACC-08 | Khi khách **đổi số điện thoại** → `phone_verified` đặt lại `0`, phải xác thực OTP lại trước khi đặt lịch |
| BR-ACC-09 | Khóa tài khoản bác sĩ còn lịch `PENDING`/`CONFIRMED` sắp tới → hệ thống **cảnh báo và liệt kê** các lịch đó để Admin đổi bác sĩ hoặc hủy trước; không tự động hủy |
| BR-ACC-10 | Hệ thống có **đúng một** tài khoản ADMIN, tạo sẵn với email `admin@cuncung.vn` và **mật khẩu cố định `Test@123`** (lưu BCrypt); không có chức năng tạo thêm Admin, **không có chức năng đổi mật khẩu Admin**; tài khoản Admin không thể bị khóa/xóa |

#### Báo cáo (BR-RPT)

| Mã | Quy tắc |
|---|---|
| BR-RPT-01 | Doanh thu bán hàng lọc theo **ngày hoàn tất đơn**: `delivered_at` (Giao hàng) hoặc `completed_at` (Đến shop); tách được doanh thu **bán thú cưng** và **bán sản phẩm** |
| BR-RPT-02 | Doanh thu lịch hẹn lọc theo **ngày hẹn** (`start_at`) của lịch `COMPLETED`; tách **Khám bệnh** và **Dịch vụ grooming** |
| BR-RPT-03 | Chi phí lọc theo `expense_date` |
| BR-RPT-04 | Lợi nhuận = Doanh thu bán hàng + Doanh thu lịch hẹn − Chi phí, trong cùng khoảng thời gian lọc |

---

## 3. YÊU CẦU PHI CHỨC NĂNG (Non-functional Requirements)

| Nhóm | Yêu cầu |
|---|---|
| **Bảo mật** | BCrypt; CSRF cho mọi form; phân quyền ở backend (URL + kiểm tra quyền sở hữu dữ liệu); không hardcode mật khẩu DB (dùng biến môi trường); không lộ stack trace ra giao diện |
| **Toàn vẹn dữ liệu** | Transaction cho đặt lịch, đặt hàng, hủy đơn; PK/FK/UNIQUE/CHECK ở DB; pessimistic lock chống double booking và vượt chỗ grooming |
| **Hiệu năng** | Trang danh sách có phân trang (mặc định 10–12 bản ghi/trang); index cho cột tìm kiếm thường xuyên; thời gian phản hồi < 2 giây trên local |
| **Khả dụng (Usability)** | Responsive (Bootstrap 5), phân nhóm rõ **Giao hàng / Đến shop**, thông báo thành công/lỗi rõ ràng bằng tiếng Việt, validation cả frontend và backend |
| **Bảo trì (Maintainability)** | Layered Architecture, mỗi class một trách nhiệm, đặt tên rõ ràng, có tài liệu |
| **Mở rộng (Extensibility)** | `services.service_type` để thêm loại dịch vụ; bảng tài nguyên dịch vụ để thêm khu/phòng mới; interface `SmsSender` để thay SMS thật; `payment_method` tách riêng để thêm thanh toán online |
| **Múi giờ** | Toàn hệ thống dùng giờ Việt Nam `Asia/Ho_Chi_Minh` |
| **Kiểm thử** | Unit test (JUnit 5 + Mockito) cho Service; integration test cho đặt lịch đồng thời (bác sĩ và grooming) và tồn kho |
