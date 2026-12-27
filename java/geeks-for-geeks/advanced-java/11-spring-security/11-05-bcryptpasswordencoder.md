# Spring Security – Cài đặt BCryptPasswordEncoder

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-security-implementation-of-bcryptpasswordencoder/

Spring Security là một framework giúp bảo mật các ứng dụng web Java bằng cách cung cấp xác thực, phân quyền và bảo vệ trước các kiểu tấn công phổ biến như CSRF và chiếm đoạt phiên (session hijacking). Nó tích hợp liền mạch với framework [Spring MVC](../07-spring-mvc/07-01-spring-mvc-framework.md) và cho lập trình viên sự linh hoạt để định nghĩa các quy tắc bảo mật riêng.

#### BCryptPasswordEncoder là gì

Spring Security dùng interface `PasswordEncoder` để định nghĩa cách lưu trữ và kiểm tra mật khẩu.

- `BCryptPasswordEncoder` là một trong các lớp cài đặt `PasswordEncoder`.
- Nó dùng hàm băm BCrypt, áp dụng một thuật toán băm mạnh kèm salt (chuỗi ngẫu nhiên trộn vào mật khẩu trước khi băm) để bảo vệ mật khẩu trước tấn công brute-force và rainbow table.
- Thay vì lưu mật khẩu dạng văn bản thuần, ta lưu giá trị đã băm trong hệ thống.

**Định nghĩa lớp:**

```java
public class BCryptPasswordEncoder 
        extends Object 
        implements PasswordEncoder
```

### Cài đặt BCryptPasswordEncoder từng bước

#### Bước 1: Tạo project trong Spring Tool Suite (STS)

- Mở STS 4 IDE.
- [Tạo một Dynamic Web Project.](https://www.geeksforgeeks.org/java/how-to-create-a-dynamic-web-project-in-eclipse-spring-tool-suite/)
- [Cấu hình máy chủ Apache Tomcat](https://www.geeksforgeeks.org/java/configuration-of-apache-tomcat-server-with-eclipse-ide/)

#### Bước 2: Cấu trúc thư mục

Trước khi đi vào project, hãy xem cấu trúc đầy đủ của ứng dụng Spring MVC.

![File-Strcture.png](https://media.geeksforgeeks.org/wp-content/uploads/20230526132128/File-Strcture.png)

*Cấu trúc thư mục*

#### Bước 3: Thêm dependency vào file `pom.xml`

Thêm các dependency sau vào file `pom.xml`:

- Spring Web MVC
- Java Servlet API
- Spring Security Config
- Spring Security Web

Dưới đây là file `pom.xml` hoàn chỉnh. Hãy đối chiếu xem bạn có thiếu dependency nào không.

`pom.xml`:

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

*Ghi chú của người dịch: `maven.compiler.source/target` đặt là `1.7`, trong khi Spring 5.3 cần tối thiểu Java 8; các JDK hiện đại (từ JDK 20) còn không chấp nhận mức 7 và báo lỗi biên dịch. Hãy đổi thành `1.8` (hoặc `<maven.compiler.release>` với phiên bản JDK bạn dùng). Project này dùng Spring 5 / Spring Security 5.7 với `javax.servlet`, nên cần Tomcat 9 (Tomcat 10+ dùng `jakarta.servlet`).*

#### Bước 4: Cấu hình Dispatcher Servlet

Vào `src > main > java` và tạo lớp `WebAppInitilizer`. Dưới đây là code của file `WebAppInitilizer.java`.

File `WebAppInitilizer.java`:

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

#### Bước 5: Cấu hình Spring MVC

Tạo một lớp khác ở cùng vị trí (`src > main > java`) và đặt tên là `MyAppConfig`. Dưới đây là code của file `MyAppConfig.java`.

`MyAppConfig.java`:

```java
package com.gfg.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableWebMvc
@ComponentScan("com")
public class MyAppConfig {

    // Configure view resolver
    @Bean
    InternalResourceViewResolver viewResolver() {
        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("/WEB-INF/views/");
        viewResolver.setSuffix(".jsp");
        return viewResolver;
    }
    @Bean
    PasswordEncoder getPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
```

#### Bước 6: Tạo controller

Vào `src > main > java` và tạo lớp `GfgController`. Dưới đây là code của file `GfgController.java`.

File `GfgController.java`:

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

#### Bước 7: Tạo view (trang JSP)

Vào `src > main > webapp > WEB-INF`, nhấn chuột phải > **New > Folder** và đặt tên thư mục là `views`. Sau đó nhấn chuột phải vào `views` > **New > JSP File** và đặt tên cho view đầu tiên.

`hello-gfg.jsp`:

```html
<!DOCTYPE html>
<html>
<body bgcolor="green">
    <h1>Hello GeeksforGeeks!</h1>
</body>
</html>
```

#### Bước 8: Cấu hình Spring Security

Vào `src > main > java`, tạo lớp `MySecurityAppConfig` và đánh dấu lớp bằng annotation `@EnableWebSecurity`.

```java
package com.gfg.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.password.PasswordEncoder;

@SuppressWarnings("deprecation")
@EnableWebSecurity
public class MySecurityAppConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
    auth.inMemoryAuthentication()
        .passwordEncoder(passwordEncoder)   
        .withUser("gfg")
        .password(passwordEncoder.encode("gfg123")) // Encode at runtime
        .roles("ADMIN");
    }

}
```

*Ghi chú của người dịch: `WebSecurityConfigurerAdapter` đã bị deprecated từ Spring Security 5.7 (vì vậy mới có `@SuppressWarnings("deprecation")`) và bị gỡ bỏ ở Spring Security 6.0. Ở các phiên bản mới, thay bằng một bean `UserDetailsService` (ví dụ `InMemoryUserDetailsManager`) và một bean `SecurityFilterChain`, như trong bài [Kiến trúc Spring Security](11-02-spring-security-architecture.md).*

#### Bước 9: Đăng ký Security Filter Chain

Vào `src > main > java` và tạo lớp `SecurityInitializer`.

File `SecurityInitializer.java`:

```java
package com.gfg.config;

import org.springframework.security.web.context.AbstractSecurityWebApplicationInitializer;

// This class will help to register spring security filter chain with our application
public class SecurityInitializer extends AbstractSecurityWebApplicationInitializer {

}
```

Vậy là ta đã thiết lập xong Spring Security Filter Chain.

#### Bước 10: Chạy ứng dụng Spring

Để chạy ứng dụng Spring MVC, nhấn chuột phải vào project > **Run As > Run on Server**. Sau đó dùng URL sau để gọi controller.

```
http://localhost:8080/springsecurity/gfg
```

Khi bạn truy cập URL này, bạn sẽ thấy nó tự động chuyển hướng tới URL sau:

```
http://localhost:8080/springsecurity/login
```

Kết quả sẽ trông như sau:

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230526135241/Spring-Security-Filters-Chain-Output.png)

Bây giờ đăng nhập bằng thông tin sau:

- Username: `gfg`
- Password: `gfg123`

![Spring-Security---Password-Encoder-1.png](https://media.geeksforgeeks.org/wp-content/uploads/20230603013339/Spring-Security---Password-Encoder-1.png)

Và giờ bạn có thể truy cập endpoint của mình.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230603013410/Spring-Security-Password-Encoder-2.png)

#### Bài viết liên quan

- [Spring – Cấu hình Dispatcher Servlet theo ba cách khác nhau](https://www.geeksforgeeks.org/java/spring-configure-dispatcher-servlet-in-three-different-ways/)
- [Cách tạo view đầu tiên trong Spring MVC](../07-spring-mvc/07-05-create-first-view.md)
- [ViewResolver trong Spring MVC](../07-spring-mvc/07-06-viewresolver.md)
- [Tạo và chạy controller Spring MVC đầu tiên trong Eclipse/Spring Tool Suite](../07-spring-mvc/07-03-first-spring-mvc-application.md)
