# Quốc tế hóa (Internationalization)

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/internationalization.html>

Spring Boot hỗ trợ message đã được bản địa hóa (localized message), để ứng dụng của bạn có thể phục vụ người dùng với các ngôn ngữ ưa thích khác nhau. Mặc định, Spring Boot tìm xem có resource bundle `messages` ở thư mục gốc của classpath hay không.

> **NOTE:** Auto-configuration được áp dụng khi file properties mặc định của resource bundle đã cấu hình có sẵn (mặc định là `messages.properties`). Nếu resource bundle của bạn chỉ chứa các file properties cho từng ngôn ngữ cụ thể, bạn bắt buộc phải thêm file mặc định. Nếu không tìm thấy file properties nào khớp với bất kỳ base name nào đã cấu hình, sẽ không có [`MessageSource`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/MessageSource.html) nào được auto-configure.

Basename (tên gốc) của resource bundle cũng như một số thuộc tính khác có thể được cấu hình bằng namespace `spring.messages`, như ví dụ sau:

**Properties**

```properties
spring.messages.basename=messages, config.i18n.messages
spring.messages.common-messages=classpath:my-common-messages.properties
spring.messages.fallback-to-system-locale=false
```

**YAML**

```yaml
spring:
  messages:
    basename: "messages, config.i18n.messages"
    common-messages: "classpath:my-common-messages.properties"
    fallback-to-system-locale: false
```

> **TIP:** Property `spring.messages.basename` hỗ trợ một danh sách vị trí, có thể là tên package hoặc một resource được resolve từ thư mục gốc của classpath. Property `spring.messages.common-messages` hỗ trợ một danh sách resource là các file property.

Xem [`MessageSourceProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/context/MessageSourceProperties.html) để biết thêm các tùy chọn được hỗ trợ.

Nếu bạn cần dùng một implementation khác của [`AbstractResourceBasedMessageSource`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/support/AbstractResourceBasedMessageSource.html), Spring Boot cung cấp một bean [`ResourceBasedMessageSourceConfigurer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/context/ResourceBasedMessageSourceConfigurer.html) mà bạn có thể dùng để áp dụng các thiết lập giống như message source được auto-configure.
