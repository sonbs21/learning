# Phát triển ứng dụng Spring Boot đầu tiên (Developing Your First Spring Boot Application)

> Nguồn: <https://docs.spring.io/spring-boot/tutorial/first-application/index.html>

Phần này mô tả cách phát triển một ứng dụng web "Hello World!" nhỏ, làm nổi bật một số tính năng chính của Spring Boot. Bạn có thể chọn Maven hoặc Gradle làm build system.

> **Mẹo:** Website [spring.io](https://spring.io) có rất nhiều [hướng dẫn](https://spring.io/guides) "Getting Started" dùng Spring Boot. Nếu bạn cần giải quyết một vấn đề cụ thể, hãy xem ở đó trước.
>
> Bạn có thể đi tắt các bước bên dưới bằng cách vào [start.spring.io](https://start.spring.io) và chọn starter "Web" từ ô tìm kiếm dependency. Làm vậy sẽ tạo ra một cấu trúc project mới để bạn có thể [bắt đầu viết code ngay](#viết-code-writing-the-code). Xem [hướng dẫn sử dụng start.spring.io](https://github.com/spring-io/start.spring.io/blob/main/USING.adoc) để biết thêm chi tiết.

> **Ghi chú:** Tutorial này cung cấp các bước bạn có thể làm theo để xây dựng ứng dụng Spring Boot đầu tiên. Bạn không cần biết Java, tuy nhiên, nếu bạn là kiểu người thích học kiến thức nền tảng trước, bạn có thể muốn xem qua [dev.java/learn/](https://dev.java/learn/) trước khi bắt đầu.

## Yêu cầu trước (Prerequisites)

Trước khi bắt đầu, hãy mở terminal và chạy các lệnh sau để đảm bảo bạn đã cài một phiên bản Java hợp lệ:

```shell
$ java -version
openjdk version "17.0.18" 2026-01-20 LTS
OpenJDK Runtime Environment (build 17.0.18+10-LTS)
OpenJDK 64-Bit Server VM (build 17.0.18+10-LTS, mixed mode, sharing)
```

> **Ghi chú:** Ví dụ này cần được tạo trong một thư mục riêng. Các hướng dẫn tiếp theo giả định rằng bạn đã tạo một thư mục phù hợp và đó là thư mục hiện tại của bạn.

### Maven

Nếu bạn muốn dùng Maven, hãy đảm bảo bạn đã cài Maven:

```shell
$ mvn -v
Apache Maven 3.9.12 (848fbb4bf2d427b72bdb2471c22fced7ebd9a7a1)
Maven home: /Users/developer/.sdkman/candidates/maven/current
Java version: 17.0.18, vendor: BellSoft, runtime: /Users/developer/.sdkman/candidates/java/17.0.18-librca
```

### Gradle

Nếu bạn muốn dùng Gradle, hãy đảm bảo bạn đã cài Gradle:

```shell
$ gradle --version

------------------------------------------------------------
Gradle 8.14.4
------------------------------------------------------------

Build time:    2026-01-23 16:30:23 UTC
Revision:      ad5ff774b4b0e9a8a0cf1a14ca70d7230003c3ad

Kotlin:        2.0.21
Groovy:        3.0.25
Ant:           Apache Ant(TM) version 1.10.15 compiled on August 25 2024
Launcher JVM:  17.0.18 (BellSoft 17.0.18+10-LTS)
Daemon JVM:    /Users/developer/.sdkman/candidates/java/17.0.18-librca (no JDK specified, using current Java home)
OS:            Mac OS X 26.3 aarch64
```

## Thiết lập project với Maven (Setting Up the Project With Maven)

Chúng ta cần bắt đầu bằng việc tạo file Maven `pom.xml`. File `pom.xml` là "công thức" (recipe) được dùng để build project của bạn. Mở trình soạn thảo văn bản yêu thích của bạn và thêm nội dung sau:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>
    <parent>
		<groupId>org.springframework.boot</groupId>
		<artifactId>spring-boot-starter-parent</artifactId>
		<version>4.2.0</version>
	</parent>
	<groupId>com.example</groupId>
	<artifactId>myproject</artifactId>
	<version>0.0.1-SNAPSHOT</version>

	<!-- Additional lines to be added here... -->

</project>
```

Đoạn trên sẽ cho bạn một bản build chạy được.

Bạn có thể kiểm tra bằng cách chạy `mvn package` (tạm thời, bạn có thể bỏ qua cảnh báo "jar will be empty - no content was marked for inclusion!").

> **Ghi chú:** Tại thời điểm này, bạn có thể import project vào IDE (hầu hết các IDE Java hiện đại đều có hỗ trợ sẵn cho Maven). Để đơn giản, chúng ta tiếp tục dùng một trình soạn thảo văn bản thuần cho ví dụ này.

## Thiết lập project với Gradle (Setting Up the Project With Gradle)

Chúng ta cần bắt đầu bằng việc tạo file Gradle `build.gradle`. File `build.gradle` là build script được dùng để build project của bạn. Mở trình soạn thảo văn bản yêu thích của bạn và thêm nội dung sau:

```groovy
plugins {
	id 'java'
	id 'org.springframework.boot' version '4.2.0'
	id 'io.spring.dependency-management' version '1.1.7'
}

group = 'com.example'
version = '0.0.1-SNAPSHOT'

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)
	}
}

repositories {
	mavenCentral()
}

dependencies {
}
```

Đoạn trên sẽ cho bạn một bản build chạy được. Bạn có thể kiểm tra bằng cách chạy `gradle classes`.

> **Ghi chú:** Tại thời điểm này, bạn có thể import project vào IDE (hầu hết các IDE Java hiện đại đều có hỗ trợ sẵn cho Gradle). Để đơn giản, chúng ta tiếp tục dùng một trình soạn thảo văn bản thuần cho ví dụ này.

## Thêm dependency vào classpath (Adding Classpath Dependencies)

Spring Boot cung cấp một số starter cho phép bạn thêm các jar vào classpath. Starter cung cấp các dependency mà bạn có khả năng sẽ cần khi phát triển một loại ứng dụng cụ thể.

### Maven

Hầu hết các ứng dụng Spring Boot dùng `spring-boot-starter-parent` trong phần `parent` của POM. `spring-boot-starter-parent` là một starter đặc biệt cung cấp các giá trị mặc định hữu ích cho Maven. Nó cũng cung cấp một phần [`dependency-management`](https://docs.spring.io/spring-boot/reference/using/build-systems.html#using.build-systems.dependency-management) để bạn có thể bỏ qua thẻ `version` cho các dependency "được chứng nhận" ("blessed").

Vì chúng ta đang phát triển một ứng dụng web, chúng ta thêm dependency `spring-boot-starter-webmvc`. Trước đó, chúng ta có thể xem hiện tại đang có gì bằng cách chạy lệnh sau:

```shell
$ mvn dependency:tree

[INFO] com.example:myproject:jar:0.0.1-SNAPSHOT
```

Lệnh `mvn dependency:tree` in ra dạng cây các dependency của project. Bạn có thể thấy rằng bản thân `spring-boot-starter-parent` không cung cấp dependency nào. Để thêm các dependency cần thiết, hãy sửa `pom.xml` và thêm dependency `spring-boot-starter-webmvc` ngay bên dưới phần `parent`:

```xml
<dependencies>
	<dependency>
		<groupId>org.springframework.boot</groupId>
		<artifactId>spring-boot-starter-webmvc</artifactId>
	</dependency>
</dependencies>
```

Nếu bạn chạy lại `mvn dependency:tree`, bạn sẽ thấy giờ đã có thêm một số dependency, bao gồm web server Tomcat và chính Spring Boot.

### Gradle

Hầu hết các ứng dụng Spring Boot dùng Gradle plugin `org.springframework.boot`. Plugin này cung cấp các giá trị mặc định và các Gradle task hữu ích. Gradle plugin `io.spring.dependency-management` cung cấp [dependency management](https://docs.spring.io/spring-boot/reference/using/build-systems.html#using.build-systems.dependency-management) để bạn có thể bỏ qua thẻ `version` cho các dependency "được chứng nhận" ("blessed").

Vì chúng ta đang phát triển một ứng dụng web, chúng ta thêm dependency `spring-boot-starter-webmvc`. Trước đó, chúng ta có thể xem hiện tại đang có gì bằng cách chạy lệnh sau:

```shell
$ gradle dependencies

> Task :dependencies

------------------------------------------------------------
Root project 'myproject'
------------------------------------------------------------
```

Lệnh `gradle dependencies` in ra dạng cây các dependency của project. Hiện tại project chưa có dependency nào. Để thêm các dependency cần thiết, hãy sửa `build.gradle` và thêm dependency `spring-boot-starter-webmvc` vào phần `dependencies`:

```groovy
dependencies {
	implementation 'org.springframework.boot:spring-boot-starter-webmvc'
}
```

Nếu bạn chạy lại `gradle dependencies`, bạn sẽ thấy giờ đã có thêm một số dependency, bao gồm web server Tomcat và chính Spring Boot.

## Viết code (Writing the Code)

Để hoàn thành ứng dụng, chúng ta cần tạo một file Java duy nhất. Mặc định, Maven và Gradle biên dịch mã nguồn từ `src/main/java`, vì vậy bạn cần tạo cấu trúc thư mục đó rồi thêm một file tên `src/main/java/com/example/MyApplication.java` chứa đoạn code sau:

**Java**

```java
package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SpringBootApplication
public class MyApplication {

	@RequestMapping("/")
	String home() {
		return "Hello World!";
	}

	public static void main(String[] args) {
		SpringApplication.run(MyApplication.class, args);
	}

}
```

**Kotlin**

```kotlin
package com.example

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@SpringBootApplication
class MyApplication {

	@RequestMapping("/")
	fun home() = "Hello World!"

}

fun main(args: Array<String>) {
	runApplication<MyApplication>(*args)
}
```

Mặc dù ở đây không có nhiều code, nhưng có khá nhiều thứ đang diễn ra. Chúng ta sẽ đi qua từng phần quan trọng trong vài mục tiếp theo.

### Annotation @RestController và @RequestMapping (The @RestController and @RequestMapping Annotations)

Annotation đầu tiên trên class `MyApplication` của chúng ta là [`@RestController`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/bind/annotation/RestController.html). Nó được gọi là một stereotype annotation (annotation định danh vai trò). Nó cung cấp gợi ý cho người đọc code và cho Spring rằng class này đóng một vai trò cụ thể. Trong trường hợp này, class của chúng ta là một web [`@Controller`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Controller.html), vì vậy Spring sẽ xét đến nó khi xử lý các web request đến.

Annotation [`@RequestMapping`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/bind/annotation/RequestMapping.html) cung cấp thông tin "routing" (định tuyến). Nó cho Spring biết rằng mọi HTTP request có path `/` đều phải được ánh xạ (map) tới method `home`. Annotation [`@RestController`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/bind/annotation/RestController.html) bảo Spring trả chuỗi kết quả trực tiếp về cho bên gọi.

> **Mẹo:** Các annotation [`@RestController`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/bind/annotation/RestController.html) và [`@RequestMapping`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/bind/annotation/RequestMapping.html) là annotation của Spring MVC (chúng không dành riêng cho Spring Boot). Xem [phần MVC](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc.html) trong Spring Reference Documentation để biết thêm chi tiết.

### Annotation @SpringBootApplication (The @SpringBootApplication Annotation)

Annotation thứ hai ở mức class là [`@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/SpringBootApplication.html). Annotation này được gọi là một meta-annotation, nó kết hợp [`@SpringBootConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringBootConfiguration.html), [`@EnableAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html) và [`@ComponentScan`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/ComponentScan.html).

Trong số đó, annotation mà chúng ta quan tâm nhất ở đây là [`@EnableAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html). [`@EnableAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html) bảo Spring Boot "đoán" xem bạn muốn cấu hình Spring như thế nào, dựa trên các dependency jar mà bạn đã thêm vào. Vì `spring-boot-starter-webmvc` đã thêm Tomcat và Spring MVC, auto-configuration sẽ giả định rằng bạn đang phát triển một ứng dụng web và thiết lập Spring cho phù hợp.

> **Starter và Auto-configuration (Starters and Auto-configuration)**
>
> Auto-configuration được thiết kế để hoạt động tốt với starter, nhưng hai khái niệm này không gắn chặt trực tiếp với nhau. Bạn được tự do chọn các dependency jar nằm ngoài các starter. Spring Boot vẫn sẽ cố hết sức để tự động cấu hình ứng dụng của bạn.

### Method "main" (The "main" Method)

Phần cuối cùng của ứng dụng là method `main`. Đây là một method chuẩn, tuân theo quy ước của Java cho điểm khởi đầu (entry point) của ứng dụng. Method main của chúng ta ủy quyền (delegate) cho class [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) của Spring Boot bằng cách gọi `run`. [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) khởi động (bootstrap) ứng dụng của chúng ta, khởi động Spring, và đến lượt Spring khởi động web server Tomcat đã được tự động cấu hình. Chúng ta cần truyền `MyApplication.class` làm tham số cho method `run` để cho [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) biết đâu là Spring component chính. Mảng `args` cũng được truyền vào để đưa ra các tham số dòng lệnh (command-line arguments).

## Chạy ví dụ (Running the Example)

### Maven

Tại thời điểm này, ứng dụng của bạn đã có thể chạy. Vì bạn đã dùng POM `spring-boot-starter-parent`, bạn có sẵn một goal `run` hữu ích để khởi động ứng dụng. Gõ `mvn spring-boot:run` từ thư mục gốc của project để khởi động ứng dụng. Bạn sẽ thấy output tương tự như sau:

```shell
$ mvn spring-boot:run

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::  (v4.2.0)
....... . . .
....... . . . (log output here)
....... . . .
........ Started MyApplication in 0.906 seconds (process running for 6.514)
```

Nếu bạn mở trình duyệt web tới [localhost:8080](http://localhost:8080), bạn sẽ thấy output sau:

```
Hello World!
```

Để thoát ứng dụng một cách êm ái (gracefully), nhấn `ctrl-c`.

### Gradle

Tại thời điểm này, ứng dụng của bạn đã có thể chạy. Vì bạn đã dùng Gradle plugin `org.springframework.boot`, bạn có sẵn một goal `bootRun` hữu ích để khởi động ứng dụng. Gõ `gradle bootRun` từ thư mục gốc của project để khởi động ứng dụng. Bạn sẽ thấy output tương tự như sau:

```shell
$ gradle bootRun

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::  (v4.2.0)
....... . . .
....... . . . (log output here)
....... . . .
........ Started MyApplication in 0.906 seconds (process running for 6.514)
```

Nếu bạn mở trình duyệt web tới [localhost:8080](http://localhost:8080), bạn sẽ thấy output sau:

```
Hello World!
```

Để thoát ứng dụng một cách êm ái, nhấn `ctrl-c`.

## Tạo file jar thực thi được (Creating an Executable Jar)

Chúng ta kết thúc ví dụ bằng việc tạo một file jar thực thi được (executable jar) hoàn toàn độc lập (self-contained), có thể chạy trên production. Executable jar (đôi khi được gọi là "uber jar" hoặc "fat jar") là các archive chứa các class đã biên dịch của bạn cùng với tất cả các dependency jar mà code của bạn cần để chạy.

> **Executable jar và Java (Executable jars and Java)**
>
> Java không cung cấp một cách chuẩn để nạp các file jar lồng nhau (nested jar — các file jar nằm bên trong một jar khác). Điều này có thể gây khó khăn nếu bạn muốn phân phối một ứng dụng độc lập.
>
> Để giải quyết vấn đề này, nhiều lập trình viên dùng "uber" jar. Một uber jar đóng gói tất cả các class từ tất cả các dependency của ứng dụng vào một archive duy nhất. Vấn đề của cách tiếp cận này là khó nhìn ra được những thư viện nào có trong ứng dụng của bạn. Nó cũng có thể gây vấn đề nếu cùng một tên file được dùng (nhưng với nội dung khác nhau) trong nhiều jar.
>
> Spring Boot đi theo một [cách tiếp cận khác](https://docs.spring.io/spring-boot/specification/executable-jar/index.html) và cho phép bạn thực sự lồng các jar trực tiếp vào nhau.

### Maven

Để tạo một executable jar, chúng ta cần thêm `spring-boot-maven-plugin` vào `pom.xml`. Để làm vậy, hãy chèn các dòng sau ngay bên dưới phần `dependencies`:

```xml
<build>
	<plugins>
		<plugin>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-maven-plugin</artifactId>
		</plugin>
	</plugins>
</build>
```

> **Ghi chú:** POM `spring-boot-starter-parent` có cấu hình `<executions>` để gắn (bind) goal `repackage`. Nếu bạn không dùng parent POM, bạn cần tự khai báo cấu hình này. Xem [tài liệu của plugin](https://docs.spring.io/spring-boot/maven-plugin/getting-started.html) để biết chi tiết.

Lưu `pom.xml` và chạy `mvn package` từ dòng lệnh, như sau:

```shell
$ mvn package

[INFO] Scanning for projects...
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] Building myproject 0.0.1-SNAPSHOT
[INFO] ------------------------------------------------------------------------
[INFO] .... ..
[INFO] --- maven-jar-plugin:2.4:jar (default-jar) @ myproject ---
[INFO] Building jar: /Users/developer/example/spring-boot-example/target/myproject-0.0.1-SNAPSHOT.jar
[INFO]
[INFO] --- spring-boot-maven-plugin:4.2.0:repackage (default) @ myproject ---
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

Nếu nhìn vào thư mục `target`, bạn sẽ thấy `myproject-0.0.1-SNAPSHOT.jar`. File này có kích thước khoảng 18 MB. Nếu bạn muốn xem bên trong, bạn có thể dùng `jar tvf`, như sau:

```shell
$ jar tvf target/myproject-0.0.1-SNAPSHOT.jar
```

Bạn cũng sẽ thấy một file nhỏ hơn nhiều tên là `myproject-0.0.1-SNAPSHOT.jar.original` trong thư mục `target`. Đây là file jar gốc mà Maven đã tạo ra trước khi được Spring Boot repackage (đóng gói lại).

Để chạy ứng dụng đó, hãy dùng lệnh `java -jar`, như sau:

```shell
$ java -jar target/myproject-0.0.1-SNAPSHOT.jar

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::  (v4.2.0)
....... . . .
....... . . . (log output here)
....... . . .
........ Started MyApplication in 0.497 seconds (process running for 0.651)
```

Như trước, để thoát ứng dụng, nhấn `ctrl-c`.

### Gradle

Để tạo một executable jar, chúng ta cần chạy `gradle bootJar` từ dòng lệnh, như sau:

```shell
$ gradle bootJar

BUILD SUCCESSFUL in 639ms
3 actionable tasks: 3 executed
```

Nếu nhìn vào thư mục `build/libs`, bạn sẽ thấy `myproject-0.0.1-SNAPSHOT.jar`. File này có kích thước khoảng 18 MB. Nếu bạn muốn xem bên trong, bạn có thể dùng `jar tvf`, như sau:

```shell
$ jar tvf build/libs/myproject-0.0.1-SNAPSHOT.jar
```

Để chạy ứng dụng đó, hãy dùng lệnh `java -jar`, như sau:

```shell
$ java -jar build/libs/myproject-0.0.1-SNAPSHOT.jar

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::  (v{version-spring-boot})
....... . . .
....... . . . (log output here)
....... . . .
........ Started MyApplication in 0.484 seconds (process running for 0.642)
```

Như trước, để thoát ứng dụng, nhấn `ctrl-c`.
