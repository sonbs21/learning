# Cấu hình property từ biến môi trường hệ thống (Configuring System Environment Properties)

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.system-environment>

Spring Boot hỗ trợ đặt một tiền tố (prefix) cho các environment property. Điều này hữu ích nếu môi trường hệ thống được dùng chung bởi nhiều ứng dụng Spring Boot có yêu cầu cấu hình khác nhau. Tiền tố cho các property từ biến môi trường hệ thống có thể được đặt trực tiếp trên [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) bằng cách gọi method `setEnvironmentPrefix(…)` trước khi chạy ứng dụng.

Ví dụ, nếu bạn đặt tiền tố là `input`, một property như `remote.timeout` sẽ được resolve thành `INPUT_REMOTE_TIMEOUT` trong biến môi trường hệ thống.

> **NOTE:** Tiền tố *chỉ* áp dụng cho các property từ biến môi trường hệ thống. Ví dụ trên vẫn sẽ dùng `remote.timeout` khi đọc property từ các nguồn khác.
