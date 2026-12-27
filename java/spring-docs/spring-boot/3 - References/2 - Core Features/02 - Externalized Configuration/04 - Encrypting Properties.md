# Mã hóa property (Encrypting Properties)

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.encrypting>

Spring Boot không có sẵn hỗ trợ nào để mã hóa giá trị property. Tuy nhiên, nó cung cấp các hook point (điểm móc) cần thiết để sửa đổi các giá trị nằm trong Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html). Interface [`EnvironmentPostProcessor`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/EnvironmentPostProcessor.html) cho phép bạn thao tác với [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) trước khi ứng dụng khởi động. Xem [Customize the Environment or ApplicationContext Before It Starts](https://docs.spring.io/spring-boot/how-to/application.html#howto.application.customize-the-environment-or-application-context) để biết chi tiết.

Nếu bạn cần một cách an toàn để lưu credential và mật khẩu, project [Spring Cloud Vault](https://cloud.spring.io/spring-cloud-vault/) hỗ trợ lưu cấu hình bên ngoài trong [HashiCorp Vault](https://www.vaultproject.io/).
