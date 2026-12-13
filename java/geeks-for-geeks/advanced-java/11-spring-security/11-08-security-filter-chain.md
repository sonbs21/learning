# Spring Security – Filter Chain kèm ví dụ

> Nguồn: https://www.geeksforgeeks.org/java/spring-security-filter-chain-with-example/

Spring Security là một framework mạnh mẽ dùng để bảo mật các ứng dụng web dựa trên Spring. Bên trong, Spring Security dùng một chuỗi servlet filter để bảo mật ứng dụng web. Mỗi request gửi đến đều đi qua các filter này trước khi truy cập được tài nguyên của ứng dụng.

- Mỗi filter trong chuỗi thực hiện một nhiệm vụ bảo mật cụ thể.
- Request đi qua nhiều filter trước khi tới controller.
- Thứ tự của các filter rất quan trọng vì các filter phụ thuộc lẫn nhau.

### Kiến trúc Filter Chain của Spring Security

Sơ đồ dưới đây cho thấy cách request được xử lý trong Spring Security bằng một filter chain.

![Spring-Security-Filters-Chain-(1).png](https://media.geeksforgeeks.org/wp-content/uploads/20230529231902/Spring-Security-Filters-Chain-(1).png)

**Luồng xử lý request:**

- **Ứng dụng client gửi request:** client gửi một HTTP request để truy cập một tài nguyên của ứng dụng.
- **Request đi vào filter chain:** request trước hết đi qua Spring Security Filter Chain.
- **Các filter xử lý request:** nhiều security filter lần lượt xử lý request.
- **Kiểm tra bảo mật diễn ra:** mỗi filter thực hiện các nhiệm vụ như xác thực và phân quyền.
- **Request tới controller:** sau khi kiểm tra thành công, request được chuyển tới Spring MVC Controller.
- **Response được trả về:** controller xử lý request và trả response về cho client.

### Triển khai Spring Security Filter Chain từng bước

Làm theo các bước dưới đây để hiểu và cài đặt Spring Security Filter Chain trong một ứng dụng Spring Boot.

*Ghi chú của người dịch: dù câu trên nói "Spring Boot", ví dụ thực tế là một ứng dụng Spring MVC thuần, đóng gói `war` và chạy trên Tomcat, giống bài [BCryptPasswordEncoder](11-05-bcryptpasswordencoder.md). Ghi chú về `maven.compiler.source/target 1.7` và Tomcat 9 ở bài đó cũng áp dụng cho `pom.xml` dưới đây.*

#### Bước 1: Tạo project và cấu hình máy chủ Apache Tomcat

- Mở Spring Tool Suite IDE.
- Tạo một Dynamic Web Project.
- Cấu hình máy chủ Apache Tomcat cho project.

Trước khi đi vào project, hãy xem cấu trúc đầy đủ của ứng dụng Spring MVC.

![File-Strcture.png](https://media.geeksforgeeks.org/wp-content/uploads/20230526132128/File-Strcture.png)

*Cấu trúc thư mục*

#### Bước 2: Thêm dependency vào file `pom.xml`

Thêm các dependency sau vào file `pom.xml`:

- Spring Web MVC
- Java Servlet API
- Spring Security Config
- Spring Security Web

File `pom.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>

<project xmlns="https://maven.apache.org/POM/4.0.0" xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <groupId>com.gfg.springsecurity</groupId>
  <artifactId>springsecurity</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <packaging>war</packaging>

  <name>springsecurity Maven Webapp</name>
  <!-- FIXME change it to the project's website -->
  <url>http://www.gfg.com</url>

  <properties>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <maven.compiler.source>1.7</maven.compiler.source>
    <maven.compiler.target>1.7</maven.compiler.target>
  </properties>

  <dependencies>
  
    <!-- https://mvnrepository.com/artifact/org.springframework/spring-webmvc -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-webmvc</artifactId>
        <version>5.3.24</version>
    </dependency>
    
    <!-- https://mvnrepository.com/artifact/javax.servlet/javax.servlet-api -->
    <dependency>
        <groupId>javax.servlet</groupId>
        <artifactId>javax.servlet-api</artifactId>
        <version>4.0.1</version>
        <scope>provided</scope>
    </dependency>    
    
    <!-- https://mvnrepository.com/artifact/org.springframework.security/spring-security-config -->
    <dependency>
        <groupId>org.springframework.security</groupId>
        <artifactId>spring-security-config</artifactId>
        <version>5.7.3</version>
    </dependency>
    
    <!-- https://mvnrepository.com/artifact/org.springframework.security/spring-security-web -->
    <dependency>
        <groupId>org.springframework.security</groupId>
        <artifactId>spring-security-web</artifactId>
        <version>5.7.3</version>
    </dependency>
    
  </dependencies>

  <build>
    <finalName>springsecurity</finalName>
    <pluginManagement><!-- lock down plugins versions to avoid using Maven defaults (may be moved to parent pom) -->
      <plugins>
        <plugin>
          <artifactId>maven-clean-plugin</artifactId>
          <version>3.1.0</version>
        </plugin>
        <!-- see https://maven.apache.org/ref/3.9.11/maven-core/default-bindings.html#Plugin_bindings_for_war_packaging -->
        <plugin>
          <artifactId>maven-resources-plugin</artifactId>
          <version>3.0.2</version>
        </plugin>
        <plugin>
          <artifactId>maven-compiler-plugin</artifactId>
          <version>3.8.0</version>
        </plugin>
        <plugin>
          <artifactId>maven-surefire-plugin</artifactId>
          <version>2.22.1</version>
        </plugin>
        <plugin>
          <artifactId>maven-war-plugin</artifactId>
          <version>3.2.2</version>
        </plugin>
        <plugin>
          <artifactId>maven-install-plugin</artifactId>
          <version>2.5.2</version>
        </plugin>
        <plugin>
          <artifactId>maven-deploy-plugin</artifactId>
          <version>2.8.2</version>
        </plugin>
      </plugins>
    </pluginManagement>
  </build>
</project>
```

#### Bước 4: Cấu hình Dispatcher Servlet

Vào `src > main > java` và tạo lớp `WebAppInitilizer`.

- Dispatcher Servlet xử lý các request gửi đến.
- Thay thế cho cấu hình `web.xml` truyền thống.

`WebAppInitilizer.java`:

```java
package com.gfg.config;

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class WebAppInitilizer extends 
               AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        Class[] configFiles = {MyAppConfig.class};
        return configFiles;
    }

    @Override
    protected String[] getServletMappings() {
        String[] mappings = {"/"};
        return mappings;
    }

}
```

*(Bài gốc nhảy từ Bước 2 sang Bước 4; người dịch giữ nguyên số bước.)*

#### Bước 5: Cấu hình Spring MVC

Tạo một lớp khác ở cùng vị trí (`src > main > java`) và đặt tên là `MyAppConfig`.

- `@EnableWebMvc` bật các tính năng của Spring MVC.
- `@ComponentScan` tự động quét các component của Spring.

`MyAppConfig.java`:

```java
package com.gfg.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

@Configuration
@EnableWebMvc
@ComponentScan("com")
public class MyAppConfig {

}
```

#### Bước 6: Tạo Spring MVC controller

Vào `src > main > java` và tạo lớp `GfgController`.

- `@Controller` đánh dấu lớp là một Spring MVC controller.
- `@GetMapping` xử lý các HTTP GET request.

`GfgController.java`:

```java
package com.gfg.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class GfgController {
    
    @GetMapping("/gfg")
    public String helloGfg() {
        return "hello-gfg";
    }
    
}
```

#### Bước 7: Tạo Spring MVC view

Tạo một file JSP tên `hello-gfg.jsp` trong `/WEB-INF/views/`.

- File JSP được dùng để hiển thị trang web.
- `WEB-INF` bảo vệ các file JSP khỏi bị trình duyệt truy cập trực tiếp.

`hello-gfg.jsp`:

```html
<!DOCTYPE html>
<html>
<body bgcolor="green">
    <h1>Hello GeeksforGeeks!</h1>
</body>
</html>
```

#### Bước 8: Cấu hình ViewResolver

Thêm cấu hình ViewResolver vào `MyAppConfig.java`.

- ViewResolver ánh xạ tên view logic tới file JSP.
- `setPrefix()` định nghĩa vị trí thư mục chứa JSP.

`MyAppConfig.java`:

```java
package com.gfg.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

@Configuration
@EnableWebMvc
@ComponentScan("com")
public class MyAppConfig {
    
    @Bean
    InternalResourceViewResolver viewResolver() {
        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("/WEB-INF/views/");
        viewResolver.setSuffix(".jsp");
        return viewResolver;
    }

}
```

#### Bước 9: Cấu hình Spring Security Filter Chain

Tạo lớp `MySecurityAppConfig.java`.

- `@EnableWebSecurity` bật Spring Security.
- Tự động tạo Spring Security Filter Chain.

`MySecurityAppConfig.java`:

```java
package com.gfg.config;

import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

// This class will help to create
// spring security filter chain
@EnableWebSecurity
public class MySecurityAppConfig {

}
```

#### Bước 10: Đăng ký Spring Security Filter Chain

Tạo lớp `SecurityInitializer.java`.

- Đăng ký các filter của Spring Security với ứng dụng.
- Bật bảo mật cho mọi request gửi đến.

`SecurityInitializer.java`:

```java
package com.gfg.config;

import org.springframework.security.web.context.AbstractSecurityWebApplicationInitializer;

// This class will help to register spring security
// filter chain with our application
public class SecurityInitializer extends AbstractSecurityWebApplicationInitializer {

}
```

#### Bước 11: Chạy ứng dụng Spring MVC

Để chạy ứng dụng Spring MVC, nhấn chuột phải vào project > **Run As > Run on Server**.

URL để chạy: `http://localhost:8080/springsecurity/hello-gfg`

Khi bạn truy cập URL này, Spring Security tự động chuyển hướng request tới trang đăng nhập mặc định:

```
http://localhost:8080/springsecurity/login
```

Kết quả sẽ trông như sau:

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230526135241/Spring-Security-Filters-Chain-Output.png)

Vậy là bạn đã tạo thành công filter chain với sự trợ giúp của Spring Security.

*Ghi chú của người dịch: controller được map ở `/gfg`; `hello-gfg` chỉ là tên view, nên URL đúng là `http://localhost:8080/springsecurity/gfg`. (Với URL trong bài, bạn vẫn thấy trang đăng nhập vì mọi request đều bị chặn, nhưng sau khi đăng nhập sẽ nhận 404.) Ví dụ này cũng không khai báo người dùng nào, nên chưa thể đăng nhập; xem bài [BCryptPasswordEncoder](11-05-bcryptpasswordencoder.md) để thêm người dùng in-memory.*
