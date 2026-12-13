# Tùy biến vị trí lưu cấu hình trong Spring Cloud Config Server

> Nguồn: https://www.geeksforgeeks.org/advance-java/customizing-the-configuration-location-in-spring-cloud-config-server/

[Spring Cloud Config](https://www.geeksforgeeks.org/advance-java/spring-boot-cloud-configuration-server/) hỗ trợ cả phía server lẫn phía client cho việc tách cấu hình ra ngoài (externalized configuration) trong hệ thống phân tán. Config Server quản lý các thuộc tính cấu hình của ứng dụng qua nhiều môi trường, cho phép chúng lấy cấu hình từ một nơi tập trung. Mặc định Spring Cloud Config Server dùng một Git repository để lưu các file cấu hình, nhưng có thể tùy biến để dùng các nơi lưu trữ khác như hệ thống file cục bộ, SVN repository hoặc cơ sở dữ liệu.

Spring Cloud Config Server đóng vai trò server cấu hình tập trung cho hệ thống phân tán. Nó cho phép nhiều ứng dụng dùng chung các thuộc tính cấu hình được lưu ở một nơi duy nhất. Mặc định nó dùng Git repository để chia sẻ cấu hình, nhưng bạn có thể tùy biến vị trí lưu cho phù hợp nhu cầu. Các lựa chọn tùy biến gồm hệ thống file cục bộ, SVN repository và cơ sở dữ liệu quan hệ.

Bài viết này hướng dẫn cách tùy biến vị trí lưu cấu hình trong Spring Cloud Config Server.

#### Điều kiện tiên quyết

- Kiến thức cơ bản về Spring Boot và Spring Cloud Config.
- Đã cài Git trên máy.
- Maven để build project.
- Một ứng dụng Spring Boot chạy được.
- Đã cài Java JDK trên máy.

#### Các backend cấu hình

- **Git repository:** backend mặc định, cấu hình được quản lý phiên bản.
- **File system:** lưu cấu hình trên hệ thống file cục bộ.
- **SVN repository:** dùng SVN để lưu cấu hình.
- **JDBC (cơ sở dữ liệu):** lưu cấu hình trong một cơ sở dữ liệu quan hệ.

#### Cách hoạt động

- Ứng dụng client yêu cầu cấu hình từ Config Server.
- Config Server lấy cấu hình từ backend đã chỉ định.
- Cấu hình được trả về cho ứng dụng client, và client áp dụng nó.

#### Luồng ví dụ

1. **Ứng dụng client:** ứng dụng Spring Boot tên `my-app` với profile `dev` yêu cầu cấu hình của nó.
2. **Config Server:** server nhận request và tìm các file cấu hình tương ứng với `my-app` và `dev` trong backend đã chỉ định (ví dụ Git repository, hệ thống file cục bộ).
3. **Lấy cấu hình:** Config Server lấy các thuộc tính cấu hình liên quan và trả về cho ứng dụng client.
4. **Áp dụng cấu hình:** ứng dụng client áp dụng các thuộc tính cấu hình nhận được để khởi tạo.

Quy trình này cho phép quản lý tập trung và quản lý phiên bản các thuộc tính cấu hình, giúp dễ xử lý các môi trường khác nhau (phát triển, kiểm thử, production). Nó đảm bảo tính nhất quán giữa các ứng dụng phân tán.

#### Các file cấu hình

##### Cấu hình của ứng dụng server

Các file này trong ứng dụng Config Server chỉ định vị trí backend lưu trữ và các chi tiết cấu hình khác. Ví dụ, nếu dùng Git repository, bạn cấu hình `application.yml` như sau:

```yaml
server:
  port: 8888

spring:
  cloud:
    config:
      server:
        git:
          uri: https://github.com/your-repo/config-repo
          searchPaths: config
```

- `server.port`: cổng mà Config Server chạy.
- `spring.cloud.config.server.git.uri`: URL của Git repository chứa các file cấu hình.
- `spring.cloud.config.server.git.searchPaths`: đường dẫn trong repository nơi đặt các file cấu hình.

##### Cấu hình của ứng dụng client

Ứng dụng client có một file `application.yml` chỉ định URL của Config Server và các thông tin cần thiết khác để kết nối tới Config Server.

```yaml
spring:
  cloud:
    config:
      uri: http://localhost:8888
      name: my-app
      profile: dev
```

- `spring.cloud.config.uri`: URL của Config Server.
- `spring.cloud.config.name`: tên của ứng dụng yêu cầu cấu hình.
- `spring.cloud.config.profile`: profile của ứng dụng (ví dụ dev, prod).

*Ghi chú của người dịch: từ Spring Boot 2.4 (Spring Cloud 2020.0), chỉ khai báo `spring.cloud.config.uri` trong `application.yml` là **không đủ**: client phải có thêm `spring.config.import=optional:configserver:` (hoặc `spring.config.import=configserver:http://localhost:8888`), nếu không ứng dụng báo lỗi lúc khởi động. Cách cũ dùng file `bootstrap.yml` chỉ còn chạy khi thêm `spring-cloud-starter-bootstrap`. Client cũng cần dependency `spring-cloud-starter-config`.*

Bằng cách tùy biến vị trí lưu cấu hình trong Config Server, ta linh hoạt hơn trong việc lưu các thuộc tính cấu hình ở đâu và bằng cách nào. Điều này giúp ta thích ứng với nhiều yêu cầu project và hạ tầng khác nhau.

### Cài đặt vị trí cấu hình tùy biến trong Spring Cloud Config Server

#### Bước 1: Tạo project Spring Boot mới

Tạo một project Spring Boot mới bằng IntelliJ IDEA với các lựa chọn sau:

- Name: config-server-demo
- Language: Java
- Type: Maven
- Packaging: Jar

Bấm nút **Next**.

![Project Metadata](https://media.geeksforgeeks.org/wp-content/uploads/20240803105026/config.png)

#### Bước 2: Thêm các dependency

Thêm các dependency sau vào project:

![Project Dependencies](https://media.geeksforgeeks.org/wp-content/uploads/20240803105123/config2.png)

Sau khi tạo project xong, cấu trúc thư mục sẽ như hình dưới:

![Project Folder Structure](https://media.geeksforgeeks.org/wp-content/uploads/20240803105149/configfile.png)

#### Bước 3: Cấu hình application properties

Tạo một file `application.properties` mới trong thư mục `config` thuộc `src/main/resources`:

Vào **src > resources > config > application.properties** và đặt code dưới đây vào.

```properties
message=Hello from the Config Server!
```

Sau đó, tạo file `application.yml` và thêm code cấu hình cho Config Server:

```yaml
spring:
  cloud:
    config:
      server:
        native:
          searchLocations: classpath:/config
```

*Ghi chú của người dịch: backend `native` chỉ được bật khi Config Server chạy với profile `native` (`spring.profiles.active=native`); bài thiếu dòng này, nên server vẫn dùng backend Git mặc định mà không có `git.uri`.*

#### Bước 4: Tạo lớp `TestController`

Tạo một endpoint đơn giản cho project. Vào `src/main/java/com/gfg/configserverdemo/TestController` và thêm code sau:

```java
package com.gfg.configserverdemo;

// Import necessary Spring annotations and classes
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Annotate the class as a REST controller and map requests to "/test"
@RestController
@RequestMapping("/test")
public class TestController {

    // Inject the value of the 'message' property from the configuration
    @Value("${message}")
    private String message;

    // Handle GET requests to "/test" and return the value of the 'message' property
    @GetMapping
    public String getMessage() {
        return message;
    }
}
```

*Ghi chú của người dịch: ví dụ này **không** chứng minh được Config Server hoạt động. `classpath:/config/application.properties` là một trong các vị trí mà chính Spring Boot tự nạp làm cấu hình của ứng dụng, nên `@Value("${message}")` đọc được giá trị ngay cả khi không có Config Server. Tài liệu Spring Cloud Config cũng khuyên: với profile `native`, nên đặt search location ở nơi **không** thuộc cấu hình riêng của server. Để thấy Config Server thật sự phục vụ cấu hình, gọi API của nó, ví dụ `GET http://localhost:8080/application/default`, hoặc dựng một ứng dụng client riêng như phần "Cấu hình của ứng dụng client" ở trên.*

#### Bước 5: Lớp main

Mở lớp main và thêm annotation `@EnableConfigServer` để kích hoạt các chức năng của Config Server:

```java
package com.gfg.configserverdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableConfigServer
public class ConfigServerDemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(ConfigServerDemoApplication.class, args);
	}

}
```

*Ghi chú của người dịch: thiếu `import org.springframework.cloud.config.server.EnableConfigServer;` nên code không biên dịch được.*

#### `pom.xml`

Đảm bảo `pom.xml` có đủ các thuộc tính và dependency cần thiết:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0" xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
	xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>
	<parent>
		<groupId>org.springframework.boot</groupId>
		<artifactId>spring-boot-starter-parent</artifactId>
		<version>3.3.2</version>
		<relativePath/> <!-- lookup parent from repository -->
	</parent>
	<groupId>com.gfg</groupId>
	<artifactId>config-server-demo</artifactId>
	<version>0.0.1-SNAPSHOT</version>
	<name>config-server-demo</name>
	<description>config-server-demo</description>
	<url/>
	<licenses>
		<license/>
	</licenses>
	<developers>
		<developer/>
	</developers>
	<scm>
		<connection/>
		<developerConnection/>
		<tag/>
		<url/>
	</scm>
	<properties>
		<java.version>17</java.version>
		<spring-cloud.version>2023.0.3</spring-cloud.version>
	</properties>
	<dependencies>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-web</artifactId>
		</dependency>
		<dependency>
			<groupId>org.springframework.cloud</groupId>
			<artifactId>spring-cloud-config-server</artifactId>
		</dependency>

		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-devtools</artifactId>
			<scope>runtime</scope>
			<optional>true</optional>
		</dependency>
		<dependency>
			<groupId>org.projectlombok</groupId>
			<artifactId>lombok</artifactId>
			<optional>true</optional>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-test</artifactId>
			<scope>test</scope>
		</dependency>
	</dependencies>
	<dependencyManagement>
		<dependencies>
			<dependency>
				<groupId>org.springframework.cloud</groupId>
				<artifactId>spring-cloud-dependencies</artifactId>
				<version>${spring-cloud.version}</version>
				<type>pom</type>
				<scope>import</scope>
			</dependency>
		</dependencies>
	</dependencyManagement>

	<build>
		<plugins>
			<plugin>
				<groupId>org.springframework.boot</groupId>
				<artifactId>spring-boot-maven-plugin</artifactId>
				<configuration>
					<excludes>
						<exclude>
							<groupId>org.projectlombok</groupId>
							<artifactId>lombok</artifactId>
						</exclude>
					</excludes>
				</configuration>
			</plugin>
		</plugins>
	</build>

</project>
```

#### Bước 6: Chạy ứng dụng

Khi project đã hoàn chỉnh, khởi động ứng dụng. Nó sẽ chạy ở cổng 8080.

![Application Runs](https://media.geeksforgeeks.org/wp-content/uploads/20240803105416/configrun-compressed.jpg)

#### Bước 7: Kiểm thử endpoint

Kiểm thử endpoint bằng Postman hoặc bất kỳ công cụ nào khác:

```
GET http://localhost:8080/test
```

##### Kết quả:

![test Endpoint Testing](https://media.geeksforgeeks.org/wp-content/uploads/20240803105500/configtest.png)

### Kết luận

Tùy biến vị trí lưu cấu hình trong Spring Cloud Config Server cho phép bạn lưu các thuộc tính cấu hình ở nhiều backend như Git, hệ thống file cục bộ hoặc cơ sở dữ liệu. Sự linh hoạt này đảm bảo bạn có thể quản lý các thuộc tính cấu hình theo cách phù hợp nhất với yêu cầu project.
