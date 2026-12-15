# Docker - Cổng khách hàng

Tài liệu này áp dụng cho phần chủ trì **Container Docker & Docker Hub**: cổng khách hàng gồm Thú cưng của tôi, Hồ sơ bệnh án, Hồ sơ cá nhân & OTP, và Cửa hàng sản phẩm.

## Thành phần

- `Dockerfile`: build ứng dụng Java 21 bằng Maven, kiểm tra bằng H2, rồi tạo runtime JRE Alpine chạy bằng user không phải root.
- `docker-compose.yml`: chế độ chạy Docker mặc định của toàn ứng dụng.
- `docker-compose.customer.yml`: compose riêng cho Cổng khách hàng, port cấu hình được và volume riêng cho tệp tải lên.
- `.dockerignore`: loại mã nguồn Git, build, database local, upload và thư mục kiểm thử khỏi build context.

Docker cục bộ chỉ dùng profile `demo` và dữ liệu mẫu. Không dùng cho hồ sơ thật.

## Chạy bằng Docker Compose

```powershell
docker compose -f docker-compose.customer.yml up --build
```

Mở `http://localhost:8080`. Để chạy port khác:

```powershell
$env:CUSTOMER_PORT="8081"
docker compose -f docker-compose.customer.yml up --build
```

Kiểm tra container:

```powershell
docker compose -f docker-compose.customer.yml ps
docker compose -f docker-compose.customer.yml logs --tail=50
docker inspect cuncung-customer-portal --format "{{.State.Health.Status}}"
curl.exe http://localhost:8080/actuator/health
```

Dừng và xóa container, giữ volume dữ liệu:

```powershell
docker compose -f docker-compose.customer.yml down
```

Xóa cả volume demo:

```powershell
docker compose -f docker-compose.customer.yml down -v
```

## Docker Desktop

1. Mở Docker Desktop và xác nhận engine đang chạy.
2. Chạy lệnh Compose ở trên.
3. Trong mục **Containers**, mở container `cuncung-customer-portal`.
4. Dùng **Logs** để kiểm tra startup và **Exec** để kiểm tra tiến trình.
5. Dừng bằng nút Stop hoặc lệnh `docker compose -f docker-compose.customer.yml down`.

## Build và tag cho Docker Hub

Thay `ten-dockerhub` bằng namespace Docker Hub thật của nhóm.

```powershell
docker login
docker build -t ten-dockerhub/cuncung-customer-portal:1.0.0 .
docker tag ten-dockerhub/cuncung-customer-portal:1.0.0 ten-dockerhub/cuncung-customer-portal:latest
docker push ten-dockerhub/cuncung-customer-portal:1.0.0
docker push ten-dockerhub/cuncung-customer-portal:latest
```

Quy tắc tag:

- `1.0.0`: release ổn định, không đổi ý nghĩa sau khi push.
- `latest`: bản mới nhất để demo nhanh.
- `feature-customer-docker`: branch hoặc bản evidence của phần cổng khách hàng.
- `1.0.0-<git-short-sha>`: trace đúng commit.

Ví dụ:

```powershell
$sha = git rev-parse --short HEAD
docker build -t ten-dockerhub/cuncung-customer-portal:1.0.0-$sha .
docker push ten-dockerhub/cuncung-customer-portal:1.0.0-$sha
docker tag ten-dockerhub/cuncung-customer-portal:1.0.0-$sha ten-dockerhub/cuncung-customer-portal:feature-customer-docker
docker push ten-dockerhub/cuncung-customer-portal:feature-customer-docker
```

Chạy image đã push:

```powershell
$env:CUSTOMER_IMAGE="ten-dockerhub/cuncung-customer-portal:1.0.0"
docker compose -f docker-compose.customer.yml pull
docker compose -f docker-compose.customer.yml up -d
```

## Luồng kiểm tra Cổng khách hàng

Sau khi container chạy, dùng tài khoản mẫu `khach1@cuncung.vn / Test@123` để kiểm tra:

1. **Thú cưng của tôi**: xem/thêm/sửa thú cưng.
2. **Hồ sơ bệnh án**: xem bệnh án đã chốt và cân nặng.
3. **Hồ sơ cá nhân & OTP**: cập nhật thông tin cá nhân và luồng OTP xác nhận tại quầy.
4. **Cửa hàng sản phẩm**: xem sản phẩm, thêm giỏ hàng và tạo đơn demo.

Ghi lại output `docker ps`, `docker compose ps`, log startup, kết quả `/actuator/health` và ảnh Docker Desktop/Docker Hub vào bằng chứng báo cáo.
