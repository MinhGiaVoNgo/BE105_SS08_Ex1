# Bài tập 1 (SS08): Cài đặt Circuit Breaker cơ bản (Ngắt mạch khi sập nguồn)

## Nội dung chính
- Tích hợp Resilience4j (`resilience4j-spring-boot3` — bản tương thích Spring Boot 3 thay cho `resilience4j-spring-boot2`, kèm `spring-boot-starter-aop` và `spring-boot-starter-actuator`) vào `appointment-service` (Port `8083`).
- Cấu hình `doctorServiceCB` trong `application.properties`:
  - `failure-rate-threshold=50`
  - `minimum-number-of-calls=5`
  - `wait-duration-in-open-state=10s`
  - `permitted-number-of-calls-in-half-open-state=3`
  - `logging.level.io.github.resilience4j=DEBUG`
- Gắn `@CircuitBreaker(name = "doctorServiceCB")` vào `DoctorClientService.verifyDoctorExists(...)` và đăng ký listener in log ngay khi mạch đổi trạng thái (`CLOSED -> OPEN -> HALF_OPEN -> CLOSED`).

## Cách chạy và kiểm tra
1. Tắt `doctor-service` (8082), khởi động `appointment-service` (8083):
   ```bash
   cd appointment-service
   mvn spring-boot:run
   ```
2. Gọi `POST http://localhost:8083/api/v1/appointments` 5 lần liên tiếp:
   ```bash
   curl -X POST http://localhost:8083/api/v1/appointments \
     -H "Content-Type: application/json" \
     -d '{"patientId":1,"doctorId":1,"appointmentDate":"2026-12-25T09:00:00","reason":"Kham dinh ky"}'
   ```
3. Sau 5 lần lỗi, mạch chuyển từ `CLOSED` sang `OPEN` (log in rõ ở terminal và kiểm tra thêm qua `GET http://localhost:8083/api/v1/appointments/circuit-state`). Lần gọi thứ 6 bị ngắt nhanh tức thì (`503 Service Unavailable`).
