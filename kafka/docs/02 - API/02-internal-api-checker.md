# Internal API Checker (công cụ kiểm tra việc dùng API nội bộ)

> Phát hiện các tham chiếu tới class Kafka không công khai (non-public) trong bytecode đã biên dịch của dự án.
>
> Nguồn: <https://kafka.apache.org/44/apis/internal-api-checker/> (Apache Kafka 4.4, Apache License 2.0)

[KIP-1265](https://cwiki.apache.org/confluence/display/KAFKA/KIP-1265%3A+Mechanism+for+automatic+detection+of+internal+API+usage)
cung cấp một công cụ kiểm tra lúc build (build-time checker), đánh dấu mọi tham chiếu từ bytecode đã biên dịch của bạn tới các class Kafka **không** được gắn `@InterfaceAudience.Public`. Hãy áp dụng nó cho connector, ứng dụng Streams, hoặc bất kỳ dự án nào phụ thuộc vào `org.apache.kafka:*`, để bắt được việc dùng API nội bộ — thứ mà nếu không phát hiện sẽ âm thầm gây lỗi khi bạn nâng cấp Kafka.

Việc quét bytecode hoạt động thống nhất cho Java, Scala, Kotlin và mọi ngôn ngữ JVM khác. Khác với việc grep mã nguồn trên các dòng `import`, công cụ này bắt được cả tham chiếu dùng tên đầy đủ (fully-qualified), các kiểu được import bằng wildcard, và các tham chiếu do code generator hoặc compiler intrinsic sinh ra.

## Gradle

```groovy
plugins {
    id 'org.apache.kafka.internal-api-checker' version '4.4.0'
}
```

Plugin đăng ký một task `kafkaInternalApiChecker` trong nhóm `verification` và gắn nó vào `check`, nên `./gradlew check` sẽ làm build thất bại khi có bất kỳ tham chiếu nào tới class Kafka nội bộ mà chưa được suppress.

Các giá trị mặc định được suy ra từ plugin `java`: đối tượng quét là `sourceSets.main.output.classesDirs` (hoạt động thống nhất cho dự án Java, Scala và Kotlin), còn tập API `@InterfaceAudience.Public` được dựng từ các artifact `org.apache.kafka:*` trên `compileClasspath` và `testCompileClasspath`. Khi nâng phiên bản Kafka, task sẽ bị vô hiệu cache (invalidate), nên việc kiểm tra sẽ chạy lại với tập API public mới.

Chỉ ghi đè (override) khi giá trị mặc định không phù hợp:

```groovy
kafkaInternalApiChecker {
    enabled         = true                  // mặc định
    failOnViolation = true                  // mặc định
    classDirs.from(files('extra-classes'))  // mở rộng các thư mục gốc chứa bytecode
    // Thay thế nếu bạn để Kafka jar trên một configuration không chuẩn:
    // kafkaDependencyJars.setFrom(configurations.myKafkaBundle)
}
```

### Bỏ qua kiểm tra cho một lần chạy

Truyền `-PkafkaInternalApiChecker.skip` (bất kỳ giá trị truthy nào, hoặc không có giá trị) để tắt kiểm tra cho lần gọi Gradle đó mà không cần sửa build script:

```bash
./gradlew check -PkafkaInternalApiChecker.skip
```

## Maven

```xml
<plugin>
  <groupId>org.apache.kafka</groupId>
  <artifactId>kafka-internal-api-checker-maven-plugin</artifactId>
  <version>4.4.0</version>
  <executions>
    <execution>
      <phase>verify</phase>
      <goals><goal>verify</goal></goals>
    </execution>
  </executions>
</plugin>
```

Mojo này gắn vào phase `verify` và mặc định đọc `${project.build.outputDirectory}`.

## Báo cáo (Reports)

Mỗi lần chạy sẽ ghi một báo cáo dạng text vào `build/reports/kafka-internal-api-usage.txt` (với Maven là thư mục `target/`). Báo cáo nhóm các vi phạm theo kiểu và theo class, đồng thời liệt kê riêng các suppression để có thể kiểm toán (audit).

## Suppress các tham chiếu đã biết

Khi việc tham chiếu tới một class nội bộ là có chủ đích — thường vì phương án thay thế bằng API public vẫn đang được thiết kế — hãy gắn `@SuppressKafkaInternalApiUsage` lên class, method hoặc field, kèm một dòng lý do:

```java
import org.apache.kafka.common.annotation.SuppressKafkaInternalApiUsage;

public class MyConnector implements SinkConnector {

    @SuppressKafkaInternalApiUsage("KIP-XYZ: replace with public API once finalised")
    private final InternalKafkaHelper helper = new InternalKafkaHelper();
}
```

Các tham chiếu đã suppress sẽ được chuyển từ phần vi phạm của báo cáo sang một phần riêng **Suppressions**, kèm lý do đã ghi trong annotation, để người review có thể kiểm toán mọi "lối thoát hiểm" (escape hatch) ở mỗi lần build.

Annotation này nằm trong `kafka-clients`:

```xml
<dependency>
  <groupId>org.apache.kafka</groupId>
  <artifactId>kafka-clients</artifactId>
  <version>4.4.0</version>
</dependency>
```

## Yêu cầu về phiên bản Kafka

Công cụ đọc các annotation `@InterfaceAudience.Public` từ **các thư viện Kafka mà dự án của bạn phụ thuộc lúc biên dịch**, chứ không phải từ phiên bản Kafka mà chính plugin checker được phát hành. Nếu dự án của bạn vẫn phụ thuộc vào một bản Kafka ra đời trước KIP-1265 — tức là bản chưa gắn annotation audience trên bất kỳ class nào — công cụ sẽ thấy không có API public nào và báo mọi tham chiếu `org.apache.kafka.*` trong bytecode là vi phạm, kể cả tham chiếu tới các kiểu thực sự public như `KafkaProducer` hay `Topology`.

Hãy đảm bảo mọi dependency `org.apache.kafka:*` trên compile classpath (`kafka-clients`, `kafka-streams`, `connect-api`, `kafka-tools-api`, …) có phiên bản ít nhất là `4.4.0` trước khi bật `failOnViolation = true`. Với các dependency cũ hơn, hoặc nâng cấp chúng, hoặc tạm đặt `failOnViolation = false` để công cụ chỉ sinh báo cáo trong lúc bạn chuyển đổi.

## Thế nào được coi là "nội bộ"

Một class Kafka được coi là public khi:

1. Nó được gắn trực tiếp `@InterfaceAudience.Public`, **hoặc**
2. Nó là một nested class mà class bao ngoài gần nhất có gắn annotation là `@InterfaceAudience.Public` (kế thừa audience theo kiểu Hadoop — xem KIP để biết chi tiết).

Các class nằm ngoài `org.apache.kafka.*` không thuộc phạm vi kiểm tra. `@Deprecated` được xử lý bất đối xứng:

- **Phía cung cấp** (chuỗi kiểm tra `docsJar` của chính Kafka): một tham chiếu `@Deprecated` được coi là nằm ngoài phạm vi, để một method public đã bị deprecated nhưng vẫn nhắc tới kiểu nội bộ không bị báo như một lỗ rò mới.
- **Phía sử dụng** (công cụ checker này): một class *nội bộ* bị `@Deprecated` vẫn bị đánh dấu, vì những class deprecated là những class dễ bị xoá nhất ở bản phát hành kế tiếp. Người dùng nên chuyển khỏi chúng, chứ không nên dựa vào chúng.

## Các giới hạn đã biết

Bộ quét bytecode duyệt qua mọi lệnh gọi (callable instruction), kiểu của field, exception được khai báo và generic signature trong các class đã biên dịch, nhưng có vài loại tham chiếu được cố ý không theo dõi. Trên thực tế chúng hiếm khi xuất hiện trong code plugin/connector, nhưng một báo cáo "0 vi phạm" không loại trừ tuyệt đối chúng:

- **Annotation trên tham số (parameter annotation).** Annotation tham số có kiểu `@InternalAnno` không được duyệt (bản thân phần khai báo method vẫn được duyệt, nên kiểu của tham số, kiểu trả về và kiểu exception của method đều được bắt).
- **Annotation type-use.** Các annotation type-use theo JSR 308 gắn ở vị trí kiểu như `List<@InternalAnno String>` không được duyệt — chúng thường chỉ được dùng bởi công cụ phân tích tĩnh, và kiểu bên dưới vẫn được ghi nhận.
- **Class literal chỉ nằm trong giá trị phần tử của annotation.** Một class literal *chỉ* xuất hiện trong giá trị annotation (ví dụ `@SomeAnnotation(impl = InternalClass.class)`) sẽ không bị đánh dấu. Cùng `InternalClass.class` đó nếu được nạp vào biến cục bộ hoặc giá trị trả về của method thì *vẫn* bị bắt qua lệnh `LDC`.
- **Hằng số compile-time được inline.** Java inline các hằng `public static final` kiểu nguyên thuỷ và `String` tại nơi sử dụng, nên việc tham chiếu `InternalKafkaClass.SOME_CONSTANT_STRING` không để lại tham chiếu class nào trong bytecode và không thể phát hiện. Điều này đã được ghi rõ trong KIP.

---

Trang trước: [API](01-apis.md) · Trang tiếp theo: [Cấu hình Broker](<../03 - Configuration/01-broker-configs.md>)
