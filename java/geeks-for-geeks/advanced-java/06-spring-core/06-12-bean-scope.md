# Custom Bean Scope trong Spring

> Nguồn: https://www.geeksforgeeks.org/springboot/custom-bean-scope-in-spring/
>
> (Mục "Bean Scope" trong mục lục Advanced Java trỏ về bài này.)

Trong [Spring Framework](06-01-introduction-to-spring-framework.md), bean scope định nghĩa vòng đời và phạm vi hiển thị (visibility) của bean trong application context. Spring cung cấp sẵn nhiều scope như singleton, prototype, request, session và application. Tuy nhiên, một số ứng dụng cần kiểm soát vòng đời bean nhiều hơn, điều này có thể đạt được bằng custom bean scope (scope tùy chỉnh).

- Spring cho phép lập trình viên tạo custom bean scope khi các scope có sẵn không đáp ứng nhu cầu của ứng dụng.
- Custom scope giúp kiểm soát việc tạo và hủy bean dựa trên business logic cụ thể.
- Chúng mang lại sự linh hoạt cao hơn trong việc quản lý vòng đời bean ở các ứng dụng phức tạp.

### Khi nào dùng Custom Scope

- Khi một bean cần sống lâu hơn một HTTP request nhưng ngắn hơn singleton.
- Khi quản lý tài nguyên theo từng thread, từng người dùng hoặc từng tenant.
- Khi các scope có sẵn không cung cấp hành vi vòng đời cần thiết.

## Các bước tạo một Custom Thread-Local Scope

### Bước 1: Tạo Maven project

1. Mở IntelliJ / Eclipse / STS.
2. Chọn File -> New -> Maven Project.
3. Chọn Create a simple project (bỏ qua bước chọn archetype).
4. Nhập các thông tin sau:
   - Group Id: com.example
   - Artifact Id: custom-scope-demo
   - Packaging: jar
   - Java Version: 17 trở lên

Nhấn Finish để tạo project.

### Bước 2: Thêm Spring dependency

Mở file `pom.xml` và thêm Spring dependency.

```xml
<dependencies>

    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-context</artifactId>
        <version>6.1.6</version>
    </dependency>

</dependencies>
```

Sau đó update Maven project để tải các dependency.

### Bước 3: Tạo cấu trúc package cho project

Tạo cấu trúc package như sau bên trong `src/main/java`.

![ou](https://media.geeksforgeeks.org/wp-content/uploads/20260306111232853353/ou.png)
*Cấu trúc project*

### Bước 4: Cài đặt Custom Scope

Spring cung cấp interface:

```
org.springframework.beans.factory.config.Scope
```

Ta cần implement interface này để định nghĩa hành vi của custom scope.

Tạo class `ThreadLocalScope.java`.

```java
package com.example.scope;

import org.springframework.beans.factory.ObjectFactory;
import org.springframework.beans.factory.config.Scope;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ThreadLocalScope implements Scope {

    private final ThreadLocal<Map<String, Object>> threadLocal =
            ThreadLocal.withInitial(ConcurrentHashMap::new);

    @Override
    public Object get(String name, ObjectFactory<?> objectFactory) {

        Map<String, Object> scopedObjects = threadLocal.get();

        return scopedObjects.computeIfAbsent(name,
                k -> objectFactory.getObject());
    }

    @Override
    public Object remove(String name) {
        return threadLocal.get().remove(name);
    }

    @Override
    public void registerDestructionCallback(String name, Runnable callback) {
        // Optional destruction logic
    }

    @Override
    public Object resolveContextualObject(String key) {
        return null;
    }

    @Override
    public String getConversationId() {
        return Thread.currentThread().getName();
    }
}
```

**Giải thích:**

- Tạo một map `ThreadLocal` để lưu các instance bean.
- Mỗi thread giữ bản sao bean riêng của nó.
- Bean chỉ được dùng chung trong cùng một thread.

### Bước 5: Đăng ký Custom Scope

Giờ ta phải đăng ký custom scope trong cấu hình Spring.

Tạo `AppConfig.java`.

```java
package com.example.config;

import com.example.scope.ThreadLocalScope;
import com.example.service.MyBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.config.CustomScopeConfigurer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class AppConfig {

    @Bean
    public static CustomScopeConfigurer customScopeConfigurer() {

        CustomScopeConfigurer configurer =
                new CustomScopeConfigurer();

        Map<String, Object> scopes = new HashMap<>();

        scopes.put("thread-local", new ThreadLocalScope());

        configurer.setScopes(scopes);

        return configurer;
    }

    @Bean
    @org.springframework.context.annotation.Scope("thread-local")
    public MyBean myBean() {
        return new MyBean();
    }
}
```

Ở đây ta định nghĩa một scope mới tên `thread-local` và đăng ký nó với Spring.

### Bước 6: Tạo class Bean

**MyBean.java**

```java
package com.example.service;

public class MyBean {

    public MyBean() {
        System.out.println("MyBean instance created");
    }
}
```

### Bước 7: Tạo class Main để kiểm tra Custom Scope

**CustomScopeDemo.java**

```java
package com.example;

import com.example.config.AppConfig;
import com.example.service.MyBean;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class CustomScopeDemo {

    public static void main(String[] args) {

        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);

        Runnable task = () -> {

            MyBean bean1 = context.getBean(MyBean.class);
            MyBean bean2 = context.getBean(MyBean.class);

            System.out.println(Thread.currentThread().getName()
                    + " : " + (bean1 == bean2));
        };

        Thread t1 = new Thread(task, "Thread-1");
        Thread t2 = new Thread(task, "Thread-2");

        t1.start();
        t2.start();
    }
}
```

### Bước 8: Chạy ứng dụng

- Mở class `CustomScopeDemo.java`.
- Chuột phải vào file.
- Nhấn Run As -> Java Application.
- Chương trình sẽ khởi động và thực thi các thread.
- Console sẽ hiển thị kết quả.

![ou](https://media.geeksforgeeks.org/wp-content/uploads/20260306111419756869/ou.png)
*Kết quả*

## Ưu điểm của Custom Bean Scope

- Kiểm soát chi tiết vòng đời bean.
- Cho phép quản lý bean theo từng thread, từng người dùng hoặc từng phiên hội thoại (conversation).
- Giảm sử dụng tài nguyên bằng cách giới hạn thời gian sống của bean trong các ngữ cảnh cụ thể.
- Cải thiện tính module bằng cách cô lập bean theo yêu cầu nghiệp vụ.
