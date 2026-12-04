# JSON Application Properties

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.application-json>

Biến môi trường và system property thường có những hạn chế khiến một số tên property không dùng được. Để giải quyết việc này, Spring Boot cho phép bạn mã hóa một khối property thành một cấu trúc JSON duy nhất.

Khi ứng dụng khởi động, mọi property `spring.application.json` hoặc `SPRING_APPLICATION_JSON` sẽ được parse và thêm vào [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html).

Ví dụ, property `SPRING_APPLICATION_JSON` có thể được truyền trên dòng lệnh trong một UN*X shell dưới dạng biến môi trường:

```shell
$ SPRING_APPLICATION_JSON='{"my":{"name":"test"}}' java -jar myapp.jar
```

Trong ví dụ trên, bạn sẽ có `my.name=test` trong Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html).

Cũng có thể truyền cùng JSON đó dưới dạng system property:

```shell
$ java -Dspring.application.json='{"my":{"name":"test"}}' -jar myapp.jar
```

Hoặc bạn có thể truyền JSON bằng một tham số dòng lệnh:

```shell
$ java -jar myapp.jar --spring.application.json='{"my":{"name":"test"}}'
```

Nếu bạn deploy lên một Application Server truyền thống, bạn cũng có thể dùng một biến JNDI tên là `java:comp/env/spring.application.json`.

> **NOTE:** Mặc dù các giá trị `null` trong JSON vẫn được thêm vào property source kết quả, [`PropertySourcesPropertyResolver`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/PropertySourcesPropertyResolver.html) coi các property `null` là giá trị không tồn tại. Điều này có nghĩa là JSON không thể dùng giá trị `null` để ghi đè property từ các property source có thứ tự thấp hơn.
