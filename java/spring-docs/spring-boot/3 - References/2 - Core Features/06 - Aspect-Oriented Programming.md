# Lập trình hướng khía cạnh (Aspect-Oriented Programming)

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/aop.html>

Spring Boot cung cấp auto-configuration cho lập trình hướng khía cạnh (aspect-oriented programming, AOP). Bạn có thể tìm hiểu thêm về AOP với Spring trong [tài liệu tham khảo của Spring Framework](https://docs.spring.io/spring-framework/reference/7.1/core/aop-api.html).

Mặc định, auto-configuration của Spring Boot cấu hình Spring AOP dùng CGLib proxy. Để dùng JDK proxy thay thế, hãy đặt `spring.aop.proxy-target-class` thành `false`.

Nếu có AspectJ trên classpath, auto-configuration của Spring Boot sẽ tự động bật AspectJ auto proxy, nên bạn không cần dùng [`@EnableAspectJAutoProxy`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/EnableAspectJAutoProxy.html).
