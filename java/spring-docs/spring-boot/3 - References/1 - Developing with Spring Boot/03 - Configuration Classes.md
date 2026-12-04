# Các class cấu hình (Configuration Classes)

> Nguồn: <https://docs.spring.io/spring-boot/reference/using/configuration-classes.html>

Spring Boot ưu tiên cấu hình dựa trên Java (Java-based configuration). Mặc dù có thể dùng [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) với các nguồn XML, chúng tôi thường khuyến nghị nguồn cấu hình chính (primary source) của bạn là một class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) duy nhất. Thông thường, class định nghĩa method `main` là ứng viên tốt để làm [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) chính.

> Trên Internet có rất nhiều ví dụ cấu hình Spring dùng cấu hình XML. Nếu có thể, hãy luôn cố gắng dùng cấu hình Java tương đương. Tìm kiếm các annotation `Enable*` có thể là một điểm khởi đầu tốt.

## Import thêm các class cấu hình (Importing Additional Configuration Classes)

Bạn không cần đặt tất cả [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) vào một class duy nhất. Annotation [`@Import`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Import.html) có thể được dùng để import thêm các class cấu hình khác. Ngoài ra, bạn có thể dùng [`@ComponentScan`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/ComponentScan.html) để tự động tìm và nạp tất cả các Spring component, bao gồm cả các class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html).

## Import cấu hình XML (Importing XML Configuration)

Nếu bạn thực sự bắt buộc phải dùng cấu hình dựa trên XML, chúng tôi khuyến nghị bạn vẫn nên bắt đầu bằng một class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html). Sau đó bạn có thể dùng annotation [`@ImportResource`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/ImportResource.html) để nạp các file cấu hình XML.
