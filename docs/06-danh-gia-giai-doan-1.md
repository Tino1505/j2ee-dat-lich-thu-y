# 06. ĐÁNH GIÁ KẾT QUẢ GIAI ĐOẠN 1 – PHÂN TÍCH VÀ THIẾT KẾ

> Ngày đánh giá: 12/11/2026 · Phiên bản tài liệu được đánh giá: 01 (v1.3), 02–05, diagrams/use-case.puml.
> Mục đích: kiểm tra Giai đoạn 1 đã đủ điều kiện chuyển sang Giai đoạn 2 chưa, và ghi nhận rủi ro cần theo dõi.

---

## 1. KẾT LUẬN NHANH

| Tiêu chí | Đánh giá |
|---|---|
| Đủ 10 đầu ra (deliverable) Giai đoạn 1 theo master prompt mục 16 | ✅ 10/10 |
| Nghiệp vụ đã được chốt rõ ràng, có mã rule để code và test | ✅ ~75 business rule có mã |
| Database đã thiết kế đủ để viết script SQL | ✅ 23 bảng, PK/FK/UNIQUE/CHECK/INDEX |
| Tính nhất quán giữa các tài liệu 01–05 | ✅ Đã đồng bộ sau v1.3 |
| Rủi ro lớn nhất | ⚠️ **Phạm vi đã tăng** (bán thú cưng, grooming, bác sĩ đặt giúp) → khối lượng Giai đoạn 6–8 tăng khoảng 25–30% |
| **Điểm tự đánh giá** | **8.5 / 10** – đủ điều kiện sang Giai đoạn 2 |

---

## 2. KIỂM TRA ĐẦU RA THEO YÊU CẦU (MASTER PROMPT MỤC 16)

| # | Đầu ra yêu cầu | Vị trí | Trạng thái | Ghi chú |
|---|---|---|---|---|
| 1 | Tổng quan dự án | 01 – mục 1 | ✅ | Có lý do chọn đề tài, mục tiêu, phạm vi in/out |
| 2 | Phân tích nghiệp vụ thực tế | 01 – mục 2 | ✅ | Có phân loại **Giao hàng / Đến shop**, state machine, ~75 rule |
| 3 | Danh sách chức năng theo role | 02 – mục 1 | ✅ | Guest, Customer, Doctor, Admin – có mã chức năng |
| 4 | Phân loại MVP / mở rộng | 02 – mục 2 | ✅ | |
| 5 | Sơ đồ Use Case tổng quan | 02 – mục 3 + `use-case.puml` | ✅ | Mermaid (mô phỏng) + PlantUML (chuẩn UML) |
| 6 | Kiến trúc hệ thống | 03 | ✅ | Layered, sequence, activity, chống double booking, bảo mật |
| 7 | Thiết kế database sơ bộ | 04 – mục 1–3 | ✅ | Chi tiết đến kiểu dữ liệu và ràng buộc |
| 8 | ERD + giải thích quan hệ | 04 – mục 4–5 | ✅ | Giải thích 1-1, 1-n, n-n |
| 9 | Cấu trúc thư mục source code | 05 – mục 1 | ✅ | Có quy ước đặt tên, bản đồ URL |
| 10 | Lộ trình triển khai | 05 – mục 2 | ✅ | Có checkpoint từng giai đoạn |

---

## 3. ĐỐI CHIẾU YÊU CẦU NGHIỆP VỤ BẮT BUỘC (MASTER PROMPT MỤC 5)

| Yêu cầu bắt buộc | Rule đáp ứng | Đánh giá |
|---|---|---|
| Không trùng lịch bác sĩ (kiểm tra theo **khoảng**, không chỉ giờ bắt đầu) | BR-APT-07 (`ExistingStart < NewEnd AND ExistingEnd > NewStart`) | ✅ |
| Không đặt ngoài giờ làm việc / trong giờ nghỉ / quá khứ | BR-APT-04, 05, 06 | ✅ |
| Không đặt cho thú cưng không thuộc sở hữu | BR-APT-03 | ✅ |
| Một thú cưng không có 2 lịch active chồng lấn | BR-APT-08 (áp dụng cả khám + grooming) | ✅ |
| Lịch hủy/hoàn thành không chiếm chỗ | BR-APT-09 | ✅ |
| Admin cũng phải tuân thủ | BR-APT-13 (mở rộng cho cả Doctor) | ✅ |
| Xử lý đặt đồng thời bằng transaction + khóa SQL Server | BR-APT-14, BR-GRM-05, tài liệu 03 mục 5 | ✅ |
| Trạng thái PENDING/CONFIRMED/COMPLETED/CANCELLED/NO_SHOW | 01 mục 2.7 | ✅ |
| Hồ sơ khám bệnh, khách chỉ xem của mình | BR-MR-01 → 04 | ✅ |
| Bán hàng không âm kho, không trừ/hoàn 2 lần | BR-ORD-02, 03, 06 | ✅ |
| COD / thanh toán tại cửa hàng | BR-ORD-11 | ✅ |
| Phân biệt thú cưng shop và thú cưng của khách | Glossary + 04 mục 3.3 | ✅ |
| Dịch vụ có khả năng mở rộng spa/cắt tỉa | **Đã đưa vào MVP** (BR-GRM) | ✅ vượt yêu cầu |

---

## 4. ĐỐI CHIẾU KỊCH BẢN KIỂM THỬ (MASTER PROMPT MỤC 11) – TRUY VẾT SANG RULE

Bảng này cho thấy mọi test case bắt buộc **đều đã có rule tương ứng** → Giai đoạn 9 viết test được ngay.

| Test case bắt buộc | Rule kiểm chứng |
|---|---|
| Đặt lịch thành công | UC-05 luồng chính |
| Không đăng nhập nhưng cố đặt lịch | BR-APT-01 |
| Chưa xác thực số điện thoại | BR-APT-02 |
| Không có thú cưng | UC-05 ngoại lệ 1c |
| Chọn ngày trong quá khứ | BR-APT-04 |
| Chọn ngoài giờ làm việc | BR-APT-05 |
| Bác sĩ đã có lịch | BR-APT-07 |
| Hai khách hàng đặt cùng thời điểm | BR-APT-14 (+ BR-GRM-05 cho grooming) |
| Một thú cưng đặt hai lịch bị trùng | BR-APT-08 |
| Bác sĩ nghỉ | BR-APT-06 |
| Hủy lịch | BR-APT-12 |
| Admin tạo lịch giúp khách | BR-APT-13, 17 |
| *(bổ sung)* Grooming kín chỗ | BR-GRM-04 |
| *(bổ sung)* Doctor đặt giúp vào lịch bác sĩ khác | BR-APT-20 |
| Mua hàng thành công / hết hàng / vượt tồn kho | BR-ORD-01, 02, 03 |
| Mã khuyến mãi hợp lệ / hết hạn | BR-PRO-01 → 03 |
| Hủy đơn / hoàn trả tồn kho | BR-ORD-05, 06 |
| *(bổ sung)* Khách hủy đơn Giao hàng đang SHIPPING | BR-ORD-05 (phải bị từ chối) |
| Customer/Doctor truy cập Admin | Tài liệu 03 mục 8 – phân quyền URL |
| Customer xem hồ sơ của người khác | BR-MR-03 |
| Doctor xem lịch của bác sĩ khác | BR-APT-15 |

---

## 5. ĐIỂM MẠNH

1. **Nghiệp vụ được mã hóa thành rule** (BR-xxx) → dễ truy vết từ yêu cầu → code → test → báo cáo.
2. **Chống double booking có cơ sở kỹ thuật rõ ràng** (pessimistic lock theo dòng bác sĩ / khu grooming / thú cưng, thứ tự khóa cố định chống deadlock), có so sánh phương án để trình bày trước hội đồng.
3. **Database có "lưới an toàn" ở tầng DB**: `CHECK stock >= 0`, CHECK đúng-một-trong-hai (bác sĩ hoặc khu grooming), CHECK hình thức đơn hàng, index đơn Admin duy nhất.
4. **Tái sử dụng tối đa**: thú cưng đang bán dùng chung bảng `products` → không viết lại logic giỏ hàng/tồn kho; khám bệnh và grooming dùng chung bảng `appointments` và state machine.
5. **Phân loại Giao hàng / Đến shop** bám sát cách khách hàng thực tế nghĩ, dễ thiết kế giao diện.
6. Tài liệu viết sẵn theo cấu trúc báo cáo môn học (mục 1–4, 6–8, 10–13 của yêu cầu tài liệu đã có nội dung).

---

## 6. ĐIỂM CÒN THIẾU / RỦI RO VÀ CÁCH XỬ LÝ

| # | Vấn đề | Mức độ | Hướng xử lý | Khi nào |
|---|---|---|---|---|
| R1 | **Phạm vi tăng** (bán thú cưng, grooming, bác sĩ đặt giúp) → nguy cơ trễ tiến độ | 🔴 Cao | Giữ đúng thứ tự ưu tiên ở 05 mục 2; grooming làm **sau** khi đặt lịch khám chạy ổn định vì dùng lại 80% code | GĐ6 |
| R2 | Chưa có **Class Diagram** (mục 9 yêu cầu báo cáo) | 🟡 Trung bình | Vẽ sau khi tạo xong Entity để sơ đồ khớp code thật | Cuối GĐ4 |
| R3 | Chỉ có đặc tả chi tiết **UC-05**; UC đặt hàng (UC-09), hồ sơ khám (UC-12) chưa đặc tả | 🟡 Trung bình | Bổ sung khi làm chức năng tương ứng | GĐ6–7 |
| R4 | Chưa có **wireframe / sitemap giao diện** | 🟡 Trung bình | Phác layout chung (public/customer/doctor/admin) khi dựng Thymeleaf layout | GĐ4.7 |
| R5 | Index "chỉ 1 Admin" phụ thuộc `ROLE_ADMIN` có `id = 1` | 🟢 Thấp | Script seed chèn roles với `SET IDENTITY_INSERT` để cố định id | GĐ4 |
| R6 | Đánh dấu NO_SHOW và hủy đơn Đến shop quá hạn đều **thủ công** | 🟢 Thấp | Chấp nhận cho demo; tác vụ tự động (`@Scheduled`) để ở hướng phát triển | – |
| R7 | Khuyến mãi chưa áp dụng cho lịch hẹn | 🟢 Thấp | Ghi rõ trong BR-PRO-04; mở rộng sau | – |
| R8 | Kiểm thử đồng thời với pessimistic lock cần **SQL Server thật** (H2 không mô phỏng đúng `UPDLOCK`) | 🟡 Trung bình | Dùng database test riêng `CunCungDB_Test` trên SQL Server local | GĐ9 |
| R9 | Mermaid không có loại sơ đồ Use Case chuẩn | 🟢 Thấp | Đã có bản PlantUML chuẩn UML để đưa vào báo cáo | – |

---

## 7. CÁC QUYẾT ĐỊNH ĐÃ CHỐT TRONG GIAI ĐOẠN 1

| Chủ đề | Quyết định |
|---|---|
| Phân loại giao dịch | **Giao hàng** (bán cún/thú cưng + sản phẩm, COD) · **Đến shop** (Mua hàng hẹn giờ nhận; Đặt lịch hẹn: Khám bệnh, Dịch vụ) |
| Grooming | Có trong MVP, không cần bác sĩ, giới hạn **2 chỗ** đồng thời, giờ 08:00–18:00 (Admin cấu hình) |
| Thú cưng đang bán | Là sản phẩm loại `PET`, tồn kho theo số con, bán được cả Giao hàng và Đến shop |
| Đặt lịch giúp | Admin (khám + dịch vụ, bác sĩ bất kỳ) · Doctor (chỉ khám, lịch của mình) · lưu `CONFIRMED` |
| Tài khoản | Đăng ký: Email, SĐT, Mật khẩu, Xác nhận; **1 Admin cố định**; Doctor do Admin tạo |
| Hủy đơn | Giao hàng: khách hủy khi chưa SHIPPING · Đến shop: hủy khi chưa COMPLETED |
| Kỹ thuật | Mỗi user 1 role · Schema bằng script SQL + `ddl-auto=validate` · Trừ kho khi đặt · Bước khung giờ 30 phút |

## 8. CÁC ĐIỂM ĐÃ ĐƯỢC XÁC NHẬN (12/11/2026)

| # | Điểm | Kết quả |
|---|---|---|
| 1 | Họ tên khi đăng ký | ✅ Không bắt buộc |
| 2 | Mật khẩu Admin | ✅ Cố định `Test@123`, không đổi được (BR-ACC-10) |
| 3 | Phí ship | ✅ Cố định 30.000đ, thiết kế sẵn để đổi sang tính theo km (BR-ORD-10) |
| 4 | Giờ hẹn nhận tại shop | ✅ Slot 30 phút, slot đầu = hiện tại + 30 phút làm tròn lên (BR-ORD-13) |
| 5 | Gọi xác nhận đơn giao hàng | ✅ Đơn đã CONFIRMED hoặc SHIPPING thì khách không được hủy (BR-ORD-05, 14) |
| 6 | Package gốc | ✅ `com.cuncung` |

> Rủi ro bổ sung **R10**: mật khẩu Admin cố định chỉ phù hợp môi trường demo – đã ghi cảnh báo trong tài liệu 01 mục 2.5.2.

---

## 9. ĐIỀU KIỆN CHUYỂN SANG GIAI ĐOẠN 2

- [x] Đủ 10 đầu ra Giai đoạn 1.
- [x] Business rule bao phủ toàn bộ test case bắt buộc.
- [x] Thiết kế database đủ chi tiết để viết script.
- [x] Bạn đã xác nhận 6 điểm ở mục 8.
- [ ] Bạn gửi từ khóa **TIẾP TỤC**.

