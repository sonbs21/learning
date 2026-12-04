# Định nghĩa các loại Advice mới (Defining New Advice Types)

> Nguồn: [Defining New Advice Types](https://docs.spring.io/spring-framework/reference/core/aop-api/extensibility.html) (Spring Framework 7.1.0)

Spring AOP được thiết kế để có thể mở rộng. Dù chiến lược hiện thực bằng interception hiện đang được dùng nội bộ, vẫn có thể hỗ trợ các loại advice tùy ý bên cạnh interception around advice, before advice, throws advice và after returning advice.

Package `org.springframework.aop.framework.adapter` là một package SPI cho phép thêm hỗ trợ cho các loại advice tùy chỉnh mới mà không cần thay đổi framework cốt lõi. Ràng buộc duy nhất đối với một kiểu `Advice` tùy chỉnh là nó phải implement marker interface `org.aopalliance.aop.Advice`.

Xem javadoc của [`org.springframework.aop.framework.adapter`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/aop/framework/adapter/package-summary.html) để biết thêm thông tin.
