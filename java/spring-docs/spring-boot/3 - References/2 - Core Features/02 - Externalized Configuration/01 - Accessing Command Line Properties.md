# Truy cập property từ dòng lệnh (Accessing Command Line Properties)

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.command-line-args>

Mặc định, [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) chuyển mọi tham số option trên dòng lệnh (tức là các tham số bắt đầu bằng `--`, chẳng hạn `--server.port=9000`) thành một `property` và thêm chúng vào Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html). Như đã nói ở trên, property từ dòng lệnh luôn được ưu tiên hơn các property source dựa trên file.

Nếu bạn không muốn property từ dòng lệnh được thêm vào [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html), bạn có thể tắt chúng bằng `SpringApplication.setAddCommandLineProperties(false)`.
