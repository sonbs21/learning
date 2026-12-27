# Cách tạo một ứng dụng Spring đơn giản

> Nguồn: https://www.geeksforgeeks.org/java/how-to-create-a-simple-spring-application/

Tạo một ứng dụng Spring đơn giản giúp lập trình viên hiểu Spring Framework đơn giản hóa việc phát triển Java như thế nào bằng cách quản lý dependency và luồng ứng dụng. Nó cung cấp một cách nhẹ nhàng và linh hoạt để xây dựng ứng dụng có khả năng mở rộng, dễ bảo trì.

- Dùng [Dependency Injection](06-09-spring-dependency-injection.md) (DI) để giảm liên kết chặt (tight coupling) giữa các thành phần
- Hỗ trợ cấu hình dễ dàng qua annotation hoặc XML
- Đơn giản hóa việc phát triển ứng dụng Java cấp doanh nghiệp

### Điều kiện tiên quyết

- [Cài Java Development Kit (JDK).](https://www.geeksforgeeks.org/java/download-and-install-jdk-on-windows-mac-and-linux/)
- [Tải và cài IntelliJ.](https://www.geeksforgeeks.org/java/download-and-install-jdk-on-windows-mac-and-linux/)

> *Ghi chú của người dịch: link "Tải và cài IntelliJ" trong bài gốc trỏ nhầm về trang cài JDK.*

## Cài đặt từng bước

Làm theo các bước sau để xây dựng và chạy một ứng dụng đơn giản bằng Spring Framework.

### Bước 1: Tạo một Maven project

Hãy bắt đầu bằng việc tạo một Spring project đơn giản dựa trên Maven theo từng bước.

- Mở IntelliJ IDEA.
- Vào tab File -> nhấn New -> Project.
- Chọn Maven làm loại project.
- Nhấn Next và chọn Quick Start Archetype.
- Điền các thông tin như -> GroupId: com.Vishnu, ArtifactId: SpringApplication.
- Chọn vị trí cho project và nhấn Finish.

![step1](https://media.geeksforgeeks.org/wp-content/uploads/20250626153155392629/step1.jpg)
*Bước 1*

### Bước 2: Cấu trúc project

Sau khi tạo project thành công và thêm các dependency cần thiết vào ứng dụng Spring, cấu trúc project sẽ trông như sau.

![step1](https://media.geeksforgeeks.org/wp-content/uploads/20250626153459224391/step1.jpg)
*Bước 2*

### Bước 3: Thêm dependency vào file pom.xml

Làm theo các bước dưới đây để thêm dependency vào `pom.xml`:

- Mở file `pom.xml`.
- Truy cập trang Maven repository để tìm các dependency cần thiết.
- Thêm dependency vào bên trong `pom.xml`.
- Chuột phải và reload maven dependencies.

**pom.xml:**

```xml
<project xmlns="https://maven.apache.org/POM/4.0.0" 
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance" 
         xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.example</groupId>
    <artifactId>spring-demo</artifactId>
    <version>1.0-SNAPSHOT</version>
    <dependencies>
    <!-- Spring Core -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-core</artifactId>
        <version>5.3.29</version>
    </dependency>

    <!-- Spring Context -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-context</artifactId>
        <version>5.3.29</version>
    </dependency>
</dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>1.8</source>
                    <target>1.8</target>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### Bước 4: Mở class Main và chạy

Mở class chính có chứa method `main` và chạy ứng dụng Spring. Nếu mọi thứ được thiết lập đúng, ứng dụng Spring sẽ chạy thành công và bạn sẽ thấy kết quả mong muốn trên console.

**App.java:**

```java
package org.vishnu;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class App {

    public static void main(String[] args) {

        // Initialize Spring IoC Container
        ApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);

        // Retrieve bean from the container
        MessageService messageService =
                context.getBean(MessageService.class);

        // Use the bean
        messageService.displayMessage();

        // Close the container
        ((AnnotationConfigApplicationContext) context).close();
    }
}
```

### Bước 5: Tạo class MessageService

Tạo một class Java đơn giản chứa business logic. Class này sẽ được IoC container quản lý như một Spring bean thông qua cấu hình định nghĩa trong `AppConfig`.

**AppConfig.java**

```java
package org.vishnu;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public MessageService messageService() {
        return new MessageService();
    }
}
```

**MessageService.java**

```java
package org.vishnu;

public class MessageService {

    public void displayMessage() {
        System.out.println("Hello Spring!");
    }
}
```

**Kết quả:**

![step3](https://media.geeksforgeeks.org/wp-content/uploads/20250626154807649780/step3.jpg)
*Bước 4*
