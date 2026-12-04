# Công cụ cho lập trình viên (Developer Tools)

> Nguồn: <https://docs.spring.io/spring-boot/reference/using/devtools.html>

Spring Boot có thêm một bộ công cụ giúp trải nghiệm phát triển ứng dụng dễ chịu hơn một chút. Module `spring-boot-devtools` có thể được thêm vào bất kỳ project nào để cung cấp thêm các tính năng dùng trong lúc phát triển (development-time). Để thêm hỗ trợ devtools, hãy thêm dependency của module vào build, như các ví dụ sau cho Maven và Gradle:

**Maven**

```xml
<dependencies>
	<dependency>
		<groupId>org.springframework.boot</groupId>
		<artifactId>spring-boot-devtools</artifactId>
		<optional>true</optional>
	</dependency>
</dependencies>
```

**Gradle**

```groovy
dependencies {
	developmentOnly("org.springframework.boot:spring-boot-devtools")
}
```

> **Cảnh báo:** Devtools có thể gây ra vấn đề về classloading (nạp class), đặc biệt trong các project nhiều module (multi-module). Mục [Chẩn đoán vấn đề classloading](#chẩn-đoán-vấn-đề-classloading-diagnosing-classloading-issues) giải thích cách chẩn đoán và giải quyết chúng.

> Developer tools tự động bị tắt khi chạy một ứng dụng đã được đóng gói hoàn chỉnh. Nếu ứng dụng được khởi chạy bằng `java -jar` hoặc được khởi động từ một classloader đặc biệt, nó sẽ được coi là một "ứng dụng production". Bạn có thể kiểm soát hành vi này bằng system property `spring.devtools.restart.enabled`. Để bật devtools bất kể classloader nào được dùng để khởi chạy ứng dụng, hãy đặt system property `-Dspring.devtools.restart.enabled=true`. **Không được** làm vậy trong môi trường production, nơi việc chạy devtools là một rủi ro bảo mật. Để tắt devtools, hãy loại bỏ dependency hoặc đặt system property `-Dspring.devtools.restart.enabled=false`.

> Việc đánh dấu dependency là optional trong Maven hoặc dùng configuration `developmentOnly` trong Gradle (như ở trên) giúp ngăn devtools bị áp dụng một cách bắc cầu (transitively) sang các module khác sử dụng project của bạn.

> Các archive đã được repackage (đóng gói lại) mặc định không chứa devtools. Nếu bạn muốn dùng [một số tính năng remote devtools](#ứng-dụng-từ-xa-remote-applications), bạn cần đưa nó vào. Khi dùng Maven plugin, hãy bật việc đưa các optional dependency vào bằng cách đặt property `includeOptional` thành `true`. Bạn cũng cần đặt property `excludeDevtools` thành `false`. Khi dùng Gradle plugin, hãy [cấu hình classpath của task để bao gồm configuration `developmentOnly`](https://docs.spring.io/spring-boot/reference/gradle-plugin/packaging.html#packaging-executable.configuring.including-development-only-dependencies).

## Chẩn đoán vấn đề classloading (Diagnosing Classloading Issues)

Như đã mô tả trong mục [Restart vs Reload](#tự-động-khởi-động-lại-automatic-restart), chức năng restart được hiện thực bằng cách dùng hai classloader. Với hầu hết ứng dụng, cách này hoạt động tốt. Tuy nhiên, đôi khi nó có thể gây ra vấn đề classloading, đặc biệt trong các project nhiều module.

Để chẩn đoán xem vấn đề classloading có thực sự do devtools và hai classloader của nó gây ra hay không, hãy [thử tắt restart](#tắt-restart-disabling-restart). Nếu cách này giải quyết được vấn đề, hãy [tùy chỉnh restart classloader](#tùy-chỉnh-restart-classloader-customizing-the-restart-classloader) để bao gồm toàn bộ project của bạn.

## Giá trị mặc định của property (Property Defaults)

Một số thư viện được Spring Boot hỗ trợ dùng cache để cải thiện hiệu năng. Ví dụ, các [template engine](https://docs.spring.io/spring-boot/reference/web/servlet.html#web.servlet.spring-mvc.template-engines) cache các template đã biên dịch để tránh phải parse lại file template nhiều lần. Ngoài ra, Spring MVC có thể thêm các HTTP caching header vào response khi phục vụ static resource (tài nguyên tĩnh).

Mặc dù caching rất có lợi trong production, nó lại có thể phản tác dụng trong quá trình phát triển, khiến bạn không thấy được những thay đổi vừa thực hiện trong ứng dụng. Vì lý do này, spring-boot-devtools mặc định tắt các tùy chọn caching.

Các tùy chọn cache thường được cấu hình qua các thiết lập trong file `application.properties`. Ví dụ, Thymeleaf cung cấp property `spring.thymeleaf.cache`.

Điều tương tự cũng áp dụng cho tracing probability (xác suất lấy mẫu tracing), được đặt thành 100% vì giá trị mặc định có thể không ghi log tất cả các trace dùng cho việc kiểm thử.

Thay vì phải tự đặt các property này, module `spring-boot-devtools` tự động áp dụng cấu hình hợp lý cho thời gian phát triển.

Bảng sau liệt kê tất cả các property được áp dụng:

| Tên | Giá trị mặc định |
|---|---|
| `management.tracing.sampling.probability` | `1.0` |
| `server.servlet.jsp.init-parameters.development` | `true` |
| `server.servlet.session.persistent` | `true` |
| `spring.docker.compose.readiness.wait` | `only-if-started` |
| `spring.freemarker.cache` | `false` |
| `spring.graphql.graphiql.enabled` | `true` |
| `spring.groovy.template.cache` | `false` |
| `spring.h2.console.enabled` | `true` |
| `spring.mustache.servlet.cache` | `false` |
| `spring.mvc.log-resolved-exception` | `true` |
| `spring.reactor.netty.shutdown-quiet-period` | `0s` |
| `spring.template.provider.cache` | `false` |
| `spring.thymeleaf.cache` | `false` |
| `spring.web.error.include-binding-errors` | `always` |
| `spring.web.error.include-message` | `always` |
| `spring.web.error.include-stacktrace` | `always` |
| `spring.web.resources.cache.period` | `0` |
| `spring.web.resources.chain.cache` | `false` |

> Nếu bạn không muốn các giá trị mặc định này được áp dụng, bạn có thể đặt `spring.devtools.add-properties` thành `false` trong `application.properties`.

Vì bạn cần nhiều thông tin hơn về các web request khi phát triển ứng dụng Spring MVC và Spring WebFlux, developer tools gợi ý bạn bật logging mức `DEBUG` cho logging group `web`. Việc này sẽ cho bạn thông tin về request đến, handler nào đang xử lý nó, kết quả response và các chi tiết khác. Nếu bạn muốn log toàn bộ chi tiết request (bao gồm cả thông tin có thể nhạy cảm), bạn có thể bật các property cấu hình `spring.mvc.log-request-details` hoặc `spring.http.codecs.log-request-details`.

## Tự động khởi động lại (Automatic Restart)

Các ứng dụng dùng `spring-boot-devtools` sẽ tự động khởi động lại (restart) mỗi khi các file trên classpath thay đổi. Đây có thể là một tính năng hữu ích khi làm việc trong IDE, vì nó cho vòng phản hồi (feedback loop) rất nhanh với các thay đổi code. Mặc định, mọi entry trên classpath trỏ tới một thư mục đều được theo dõi thay đổi. Lưu ý rằng một số resource, như static asset và view template, [không cần khởi động lại ứng dụng](#loại-trừ-resource-excluding-resources).

> **Kích hoạt restart (Triggering a restart)**
>
> Vì DevTools theo dõi các resource trên classpath, cách duy nhất để kích hoạt restart là cập nhật classpath. Dù bạn dùng IDE hay một trong các build plugin, các file đã sửa phải được biên dịch lại để kích hoạt restart. Cách làm cho classpath được cập nhật phụ thuộc vào công cụ bạn dùng:
>
> - Trong Eclipse, lưu một file đã sửa sẽ khiến classpath được cập nhật và kích hoạt restart.
> - Trong IntelliJ IDEA, build project (`Build -> Build Project`) có tác dụng tương tự.
> - Nếu dùng build plugin, chạy `mvn compile` với Maven hoặc `gradle build` với Gradle sẽ kích hoạt restart.

> Nếu bạn restart với Maven hoặc Gradle bằng build plugin, bạn phải giữ `forking` ở trạng thái `enabled`. Nếu bạn tắt forking, classloader ứng dụng tách biệt (isolated) mà devtools dùng sẽ không được tạo và việc restart sẽ không hoạt động đúng.

> Nếu bạn dùng JRebel, tính năng tự động restart sẽ bị tắt để nhường chỗ cho dynamic class reloading (nạp lại class động). Các tính năng devtools khác (như ghi đè property) vẫn có thể dùng được.

> DevTools dựa vào shutdown hook của application context để đóng nó trong quá trình restart. Nó sẽ không hoạt động đúng nếu bạn đã tắt shutdown hook (`SpringApplication.setRegisterShutdownHook(false)`).

> DevTools cần tùy chỉnh [`ResourceLoader`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/io/ResourceLoader.html) được [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) sử dụng. Nếu ứng dụng của bạn đã cung cấp sẵn một cái, nó sẽ được bọc lại (wrap). Việc override trực tiếp method `getResource` trên [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) không được hỗ trợ.

> **Cảnh báo:** Tự động restart không được hỗ trợ khi dùng AspectJ weaving.

> **Restart vs Reload (Khởi động lại và nạp lại)**
>
> Công nghệ restart mà Spring Boot cung cấp hoạt động bằng cách dùng hai classloader. Các class không thay đổi (ví dụ, các class từ jar của bên thứ ba) được nạp vào một classloader *base* (cơ sở). Các class bạn đang tích cực phát triển được nạp vào một classloader *restart*. Khi ứng dụng được restart, classloader *restart* bị bỏ đi và một cái mới được tạo ra. Cách này có nghĩa là việc restart ứng dụng thường nhanh hơn nhiều so với "cold start" (khởi động nguội), vì classloader *base* đã có sẵn và đã được nạp đầy đủ.
>
> Nếu bạn thấy việc restart chưa đủ nhanh cho ứng dụng của mình hoặc gặp vấn đề classloading, bạn có thể cân nhắc các công nghệ reload như [JRebel](https://jrebel.com/software/jrebel/) của ZeroTurnaround. Chúng hoạt động bằng cách viết lại (rewrite) các class khi chúng được nạp để giúp chúng dễ reload hơn.

### Ghi log thay đổi trong condition evaluation (Logging Changes in Condition Evaluation)

Mặc định, mỗi lần ứng dụng restart, một báo cáo cho thấy phần chênh lệch (delta) của condition evaluation (việc đánh giá các điều kiện) sẽ được ghi log. Báo cáo này cho thấy các thay đổi đối với auto-configuration của ứng dụng khi bạn thực hiện các thay đổi như thêm hoặc xóa bean và đặt các property cấu hình.

Để tắt việc ghi log báo cáo này, hãy đặt property sau:

**Properties**

```properties
spring.devtools.restart.log-condition-evaluation-delta=false
```

**YAML**

```yaml
spring:
  devtools:
    restart:
      log-condition-evaluation-delta: false
```

### Loại trừ resource (Excluding Resources)

Một số resource không nhất thiết phải kích hoạt restart khi chúng thay đổi. Ví dụ, template Thymeleaf có thể được sửa trực tiếp tại chỗ. Mặc định, việc thay đổi resource trong `/META-INF/maven`, `/META-INF/resources`, `/resources`, `/static`, `/public` hoặc `/templates` không kích hoạt restart nhưng có kích hoạt [live reload](#livereload). Nếu bạn muốn tùy chỉnh các loại trừ này, bạn có thể dùng property `spring.devtools.restart.exclude`. Ví dụ, để chỉ loại trừ `/static` và `/public`, bạn sẽ đặt property sau:

**Properties**

```properties
spring.devtools.restart.exclude=static/**,public/**
```

**YAML**

```yaml
spring:
  devtools:
    restart:
      exclude: "static/**,public/**"
```

> Nếu bạn muốn giữ các giá trị mặc định đó và *thêm* các loại trừ khác, hãy dùng property `spring.devtools.restart.additional-exclude` thay thế.

### Theo dõi thêm các đường dẫn khác (Watching Additional Paths)

Bạn có thể muốn ứng dụng được restart hoặc reload khi bạn thay đổi các file không nằm trên classpath. Để làm vậy, hãy dùng property `spring.devtools.restart.additional-paths` để cấu hình thêm các đường dẫn cần theo dõi thay đổi. Bạn có thể dùng property `spring.devtools.restart.exclude` [đã mô tả ở trên](#loại-trừ-resource-excluding-resources) để kiểm soát việc các thay đổi bên dưới các đường dẫn bổ sung sẽ kích hoạt restart đầy đủ hay chỉ [live reload](#livereload).

### Tắt restart (Disabling Restart)

Nếu bạn không muốn dùng tính năng restart, bạn có thể tắt nó bằng property `spring.devtools.restart.enabled`. Trong hầu hết trường hợp, bạn có thể đặt property này trong `application.properties` (làm vậy vẫn khởi tạo restart classloader, nhưng nó sẽ không theo dõi thay đổi file).

Nếu bạn cần tắt *hoàn toàn* hỗ trợ restart (ví dụ, vì nó không hoạt động với một thư viện cụ thể nào đó), bạn cần đặt [`System`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/System.html) property `spring.devtools.restart.enabled` thành `false` trước khi gọi `SpringApplication.run(…)`, như ví dụ sau:

**Java**

```java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MyApplication {

	public static void main(String[] args) {
		System.setProperty("spring.devtools.restart.enabled", "false");
		SpringApplication.run(MyApplication.class, args);
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class MyApplication

fun main(args: Array<String>) {
	System.setProperty("spring.devtools.restart.enabled", "false")
	runApplication<MyApplication>(*args)
}
```

### Dùng trigger file (Using a Trigger File)

Nếu bạn làm việc với một IDE liên tục biên dịch các file đã thay đổi, bạn có thể muốn chỉ kích hoạt restart vào những thời điểm cụ thể. Để làm vậy, bạn có thể dùng một "trigger file" (file kích hoạt), đó là một file đặc biệt phải được sửa đổi khi bạn thực sự muốn kích hoạt việc kiểm tra restart.

> Bất kỳ cập nhật nào vào file này cũng sẽ kích hoạt việc kiểm tra, nhưng restart chỉ thực sự xảy ra nếu Devtools phát hiện ra rằng có việc cần làm.

Để dùng trigger file, hãy đặt property `spring.devtools.restart.trigger-file` thành tên (không bao gồm đường dẫn) của trigger file. Trigger file phải xuất hiện ở đâu đó trên classpath.

Ví dụ, nếu bạn có một project với cấu trúc sau:

```
src
+- main
   +- resources
      +- .reloadtrigger
```

Thì property `trigger-file` của bạn sẽ là:

**Properties**

```properties
spring.devtools.restart.trigger-file=.reloadtrigger
```

**YAML**

```yaml
spring:
  devtools:
    restart:
      trigger-file: ".reloadtrigger"
```

Giờ đây restart sẽ chỉ xảy ra khi `src/main/resources/.reloadtrigger` được cập nhật.

> Bạn có thể muốn đặt `spring.devtools.restart.trigger-file` làm một [thiết lập toàn cục (global setting)](#thiết-lập-toàn-cục-global-settings), để tất cả các project của bạn hoạt động theo cùng một cách.

Một số IDE có tính năng giúp bạn không cần tự cập nhật trigger file. [Spring Tools for Eclipse](https://spring.io/tools) và [IntelliJ IDEA (Ultimate Edition)](https://www.jetbrains.com/idea/) đều có hỗ trợ như vậy. Với Spring Tools, bạn có thể dùng nút "reload" từ console view (miễn là `trigger-file` của bạn được đặt tên là `.reloadtrigger`). Với IntelliJ IDEA, bạn có thể làm theo [hướng dẫn trong tài liệu của họ](https://www.jetbrains.com/help/idea/spring-boot.html#application-update-policies).

### Tùy chỉnh restart classloader (Customizing the Restart Classloader)

Như đã mô tả ở mục [Restart vs Reload](#tự-động-khởi-động-lại-automatic-restart), chức năng restart được hiện thực bằng cách dùng hai classloader. Nếu điều này gây ra vấn đề, bạn có thể chẩn đoán bằng cách dùng system property `spring.devtools.restart.enabled`, và nếu ứng dụng hoạt động được khi tắt restart, có thể bạn cần tùy chỉnh thứ gì được nạp bởi classloader nào.

Mặc định, mọi project đang mở trong IDE được nạp bằng classloader "restart", và mọi file `.jar` thông thường được nạp bằng classloader "base". Điều tương tự cũng đúng nếu bạn dùng `mvn spring-boot:run` hoặc `gradle bootRun`: project chứa [`@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/SpringBootApplication.html) được nạp bằng classloader "restart", và mọi thứ khác bằng classloader "base". Classpath được in ra console khi bạn khởi động ứng dụng, điều này có thể giúp xác định các entry gây vấn đề. Các class được dùng qua reflection, đặc biệt là annotation, có thể được nạp vào classloader cha (cố định) lúc khởi động trước cả các class ứng dụng dùng chúng, và điều này có thể dẫn đến việc Spring không phát hiện được chúng trong ứng dụng.

Bạn có thể chỉ định Spring Boot nạp các phần của project bằng một classloader khác bằng cách tạo file `META-INF/spring-devtools.properties`. File `spring-devtools.properties` có thể chứa các property có tiền tố `restart.exclude` và `restart.include`. Các phần tử `include` là những mục nên được kéo lên classloader "restart", còn các phần tử `exclude` là những mục nên được đẩy xuống classloader "base". Giá trị của property là một regex pattern được áp dụng lên classpath truyền cho JVM lúc khởi động. Đây là một ví dụ trong đó một số file class local bị loại trừ và một số thư viện bổ sung được đưa vào restart classloader:

```properties
restart.exclude.companycommonlibs="/mycorp-common-[\\w\\d-\\.]/(build|bin|out|target)/"
restart.include.projectcommon="/mycorp-myproj-[\\w\\d-\\.]+\\.jar"
```

> Tất cả các key của property phải là duy nhất. Miễn là một property bắt đầu bằng `restart.include.` hoặc `restart.exclude.`, nó sẽ được xem xét.

> Tất cả các file `META-INF/spring-devtools.properties` trên classpath đều được nạp. Bạn có thể đóng gói các file này bên trong project, hoặc trong các thư viện mà project sử dụng. Không thể dùng system property, chỉ dùng được file properties.

### Các hạn chế đã biết (Known Limitations)

Chức năng restart không hoạt động tốt với các object được deserialize bằng [`ObjectInputStream`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/io/ObjectInputStream.html) chuẩn. Nếu bạn cần deserialize dữ liệu, bạn có thể cần dùng [`ConfigurableObjectInputStream`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/ConfigurableObjectInputStream.html) của Spring kết hợp với `Thread.currentThread().getContextClassLoader()`.

Thật không may, một số thư viện bên thứ ba deserialize mà không xét đến context classloader. Nếu bạn gặp vấn đề như vậy, bạn cần yêu cầu tác giả gốc sửa lỗi.

## LiveReload

> **Cảnh báo:** Do mức độ phổ biến và hỗ trợ giảm sút, tính năng LiveReload bị deprecated kể từ Spring Boot 4.1.0 và không có tính năng thay thế.

Module `spring-boot-devtools` có một LiveReload server nhúng, có thể dùng để kích hoạt việc refresh trình duyệt khi một resource thay đổi. Các extension trình duyệt LiveReload có sẵn miễn phí cho Chrome, Firefox và Safari. Bạn có thể tìm các extension này bằng cách tìm 'LiveReload' trong marketplace hoặc store của trình duyệt bạn chọn.

Nếu bạn muốn khởi động LiveReload server khi ứng dụng chạy, bạn có thể đặt property `spring.devtools.livereload.enabled` thành `true`.

> Bạn chỉ có thể chạy một LiveReload server tại một thời điểm. Trước khi khởi động ứng dụng, hãy đảm bảo không có LiveReload server nào khác đang chạy. Nếu bạn khởi động nhiều ứng dụng từ IDE, chỉ ứng dụng đầu tiên có hỗ trợ LiveReload.

> Để kích hoạt LiveReload khi một file thay đổi, [Automatic Restart](#tự-động-khởi-động-lại-automatic-restart) phải được bật.

## Thiết lập toàn cục (Global Settings)

Bạn có thể cấu hình các thiết lập devtools toàn cục bằng cách thêm bất kỳ file nào sau đây vào thư mục `$HOME/.config/spring-boot`:

1. `spring-boot-devtools.properties`
2. `spring-boot-devtools.yaml`
3. `spring-boot-devtools.yml`

Mọi property được thêm vào các file này sẽ áp dụng cho *tất cả* các ứng dụng Spring Boot trên máy của bạn có dùng devtools. Ví dụ, để cấu hình restart luôn dùng [trigger file](#dùng-trigger-file-using-a-trigger-file), bạn sẽ thêm property sau vào file `spring-boot-devtools`:

**Properties**

```properties
spring.devtools.restart.trigger-file=.reloadtrigger
```

**YAML**

```yaml
spring:
  devtools:
    restart:
      trigger-file: ".reloadtrigger"
```

Mặc định, `$HOME` là thư mục home của người dùng. Để tùy chỉnh vị trí này, hãy đặt biến môi trường `SPRING_DEVTOOLS_HOME` hoặc system property `spring.devtools.home`.

> Nếu không tìm thấy file cấu hình devtools trong `$HOME/.config/spring-boot`, thư mục gốc của `$HOME` sẽ được tìm xem có file `.spring-boot-devtools.properties` hay không. Điều này cho phép bạn chia sẻ cấu hình devtools toàn cục với các ứng dụng dùng phiên bản Spring Boot cũ hơn, vốn không hỗ trợ vị trí `$HOME/.config/spring-boot`.

> Profile không được hỗ trợ trong các file properties/yaml của devtools.
>
> Mọi profile được kích hoạt trong `.spring-boot-devtools.properties` sẽ không ảnh hưởng đến việc nạp các [file cấu hình theo profile (profile-specific configuration files)](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.files.profile-specific). Tên file theo profile (dạng `spring-boot-devtools-<profile>.properties`) và các document `spring.config.activate.on-profile` trong cả file YAML lẫn Properties đều không được hỗ trợ.

### Cấu hình File System Watcher (Configuring File System Watcher)

[`FileSystemWatcher`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/devtools/filewatch/FileSystemWatcher.html) hoạt động bằng cách polling (thăm dò định kỳ) các thay đổi của class theo một khoảng thời gian nhất định, rồi chờ một khoảng quiet period (khoảng lặng) được định nghĩa trước để đảm bảo không còn thay đổi nào nữa. Vì Spring Boot hoàn toàn dựa vào IDE để biên dịch và copy file vào vị trí mà Spring Boot có thể đọc được, bạn có thể thấy có những lúc một số thay đổi không được phản ánh khi devtools restart ứng dụng. Nếu bạn thường xuyên gặp vấn đề như vậy, hãy thử tăng các tham số `spring.devtools.restart.poll-interval` và `spring.devtools.restart.quiet-period` lên các giá trị phù hợp với môi trường phát triển của bạn:

**Properties**

```properties
spring.devtools.restart.poll-interval=2s
spring.devtools.restart.quiet-period=1s
```

**YAML**

```yaml
spring:
  devtools:
    restart:
      poll-interval: "2s"
      quiet-period: "1s"
```

Giờ đây các thư mục classpath được theo dõi sẽ được polling mỗi 2 giây để tìm thay đổi, và một quiet period 1 giây được duy trì để đảm bảo không có thêm thay đổi class nào.

## Ứng dụng từ xa (Remote Applications)

Spring Boot developer tools không chỉ giới hạn ở việc phát triển local. Bạn cũng có thể dùng một số tính năng khi chạy ứng dụng từ xa (remote). Hỗ trợ remote là opt-in (phải chủ động bật), vì việc bật nó có thể là một rủi ro bảo mật. Nó chỉ nên được bật khi chạy trên một mạng tin cậy hoặc khi được bảo mật bằng SSL. Nếu bạn không có cả hai lựa chọn này, bạn không nên dùng hỗ trợ remote của DevTools. Bạn **không bao giờ** nên bật hỗ trợ này trên một bản triển khai production.

Để bật nó, bạn cần đảm bảo rằng `devtools` được đưa vào archive đã repackage, như ví dụ sau:

```xml
<build>
	<plugins>
		<plugin>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-maven-plugin</artifactId>
			<configuration>
				<includeOptional>true</includeOptional>
				<excludeDevtools>false</excludeDevtools>
			</configuration>
		</plugin>
	</plugins>
</build>
```

> Các optional dependency mặc định không được đưa vào, điều này giải thích vì sao `includeOptional` cũng có mặt.

Sau đó bạn cần đặt property `spring.devtools.remote.secret`. Giống như mọi mật khẩu hoặc secret quan trọng khác, giá trị này phải là duy nhất và đủ mạnh để không thể bị đoán hoặc brute-force.

Hỗ trợ remote devtools được cung cấp gồm hai phần: một endpoint phía server nhận các kết nối, và một ứng dụng client mà bạn chạy trong IDE. Thành phần server được tự động bật khi property `spring.devtools.remote.secret` được đặt. Thành phần client phải được khởi chạy thủ công.

> Remote devtools không được hỗ trợ cho các ứng dụng Spring WebFlux.

### Chạy ứng dụng client từ xa (Running the Remote Client Application)

Ứng dụng remote client được thiết kế để chạy từ bên trong IDE. Bạn cần chạy [`RemoteSpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/devtools/RemoteSpringApplication.html) với cùng classpath như project remote mà bạn kết nối tới. Tham số bắt buộc duy nhất của ứng dụng là URL remote mà nó kết nối tới.

Ví dụ, nếu bạn đang dùng Eclipse hoặc Spring Tools và bạn có một project tên `my-app` đã được deploy lên Cloud Foundry, bạn sẽ làm như sau:

- Chọn `Run Configurations…` từ menu `Run`.
- Tạo một "launch configuration" kiểu `Java Application` mới.
- Duyệt (browse) để chọn project `my-app`.
- Dùng [`RemoteSpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/devtools/RemoteSpringApplication.html) làm main class.
- Thêm `https://myapp.cfapps.io` vào `Program arguments` (hoặc bất kỳ URL remote nào của bạn).

Một remote client đang chạy có thể trông giống như sau:

```
  .   ____          _                                              __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _          ___               _      \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` |        | _ \___ _ __  ___| |_ ___ \ \ \ \
 \\/  ___)| |_)| | | | | || (_| []::::::[]   / -_) '  \/ _ \  _/ -_) ) ) ) )
  '  |____| .__|_| |_|_| |_\__, |        |_|_\___|_|_|_\___/\__\___|/ / / /
 =========|_|==============|___/===================================/_/_/_/
 :: Spring Boot Remote ::  (v4.2.0)

2026-11-17T03:47:18.326Z  INFO 12061 --- [           main] o.s.b.devtools.RemoteSpringApplication   : Starting RemoteSpringApplication v4.2.0 using Java 25.0.5.0.3 with PID 12061 (/Users/myuser/.m2/repository/org/springframework/boot/spring-boot-devtools/4.2.0/spring-boot-devtools-4.2.0.jar started by myuser in /opt/apps/)
2026-11-17T03:47:18.337Z  INFO 12061 --- [           main] o.s.b.devtools.RemoteSpringApplication   : No active profile set, falling back to 1 default profile: "default"
2026-11-17T03:47:19.345Z  INFO 12061 --- [           main] o.s.b.d.a.OptionalLiveReloadServer       : LiveReload server is running on port 35729
2026-11-17T03:47:19.390Z  INFO 12061 --- [           main] o.s.b.devtools.RemoteSpringApplication   : Started RemoteSpringApplication in 2.129 seconds (process running for 2.967)
```

> Vì remote client dùng cùng classpath với ứng dụng thật, nó có thể đọc trực tiếp các application property. Đây là cách property `spring.devtools.remote.secret` được đọc và gửi tới server để xác thực.

> Luôn nên dùng `https://` làm giao thức kết nối, để lưu lượng được mã hóa và mật khẩu không thể bị đánh cắp giữa đường.

> Nếu bạn cần dùng proxy để truy cập ứng dụng remote, hãy cấu hình các property `spring.devtools.remote.proxy.host` và `spring.devtools.remote.proxy.port`.

### Cập nhật từ xa (Remote Update)

Remote client theo dõi các thay đổi trên classpath của ứng dụng theo cùng cách với [restart local](#tự-động-khởi-động-lại-automatic-restart). Mọi resource được cập nhật sẽ được đẩy (push) lên ứng dụng remote và (*nếu cần*) kích hoạt restart. Điều này có thể hữu ích nếu bạn đang phát triển lặp đi lặp lại một tính năng dùng một dịch vụ cloud mà bạn không có ở local. Nói chung, việc cập nhật và restart từ xa nhanh hơn nhiều so với một chu trình rebuild và deploy đầy đủ.

Trên một môi trường phát triển chậm hơn, có thể xảy ra trường hợp quiet period không đủ, và các thay đổi trong class có thể bị chia thành nhiều đợt (batch). Server sẽ được restart sau khi đợt thay đổi class đầu tiên được upload. Đợt tiếp theo không thể gửi tới ứng dụng, vì server đang restart.

Điều này thường biểu hiện bằng một cảnh báo trong log của [`RemoteSpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/devtools/RemoteSpringApplication.html) về việc upload thất bại một số class, kèm theo một lần thử lại (retry). Nhưng nó cũng có thể dẫn đến sự không nhất quán của code ứng dụng và việc restart thất bại sau khi đợt thay đổi đầu tiên được upload. Nếu bạn thường xuyên gặp vấn đề như vậy, hãy thử tăng các tham số `spring.devtools.restart.poll-interval` và `spring.devtools.restart.quiet-period` lên các giá trị phù hợp với môi trường phát triển của bạn. Xem mục [Cấu hình File System Watcher](#cấu-hình-file-system-watcher-configuring-file-system-watcher) để biết cách cấu hình các property này.

> Các file chỉ được theo dõi khi remote client đang chạy. Nếu bạn thay đổi một file trước khi khởi động remote client, nó sẽ không được đẩy lên remote server.
