# Spring – IoC Container

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-ioc-container/

Spring IoC (Inversion of Control) Container là một thành phần cốt lõi của [Spring Framework](06-01-introduction-to-spring-framework.md). Nó tạo, cấu hình và quản lý các đối tượng của ứng dụng gọi là Spring Bean.

- Tạo bean bằng XML, annotation hoặc cấu hình dựa trên Java.
- Inject dependency giữa các đối tượng của ứng dụng.
- Quản lý việc khởi tạo, hủy bean và các scope như singleton và prototype.

## Spring IoC Container hoạt động như thế nào

Spring IoC container dùng configuration metadata để tạo và quản lý bean. Nó xác định các thành phần của ứng dụng, giải quyết dependency của chúng và cung cấp các đối tượng đã được cấu hình đầy đủ cho ứng dụng.

![file](https://media.geeksforgeeks.org/wp-content/uploads/20260324103408536656/file.webp)
*IoC*

Quy trình hoạt động gồm các bước sau:

- **Configuration Metadata:** Spring đọc các định nghĩa bean (bean definition) từ file XML, annotation hoặc class cấu hình Java.
- **Business Class (POJO):** ứng dụng chứa các class Java thông thường thực hiện các nghiệp vụ. Các class này có thể trở thành Spring Bean.
- **Spring IoC Container:** container tạo các instance bean, cấu hình chúng và inject các dependency cần thiết.
- **Ứng dụng đã được cấu hình:** ứng dụng nhận các bean đã cấu hình đầy đủ và dùng chúng để thực hiện nghiệp vụ.

Điều này tách việc tạo đối tượng và quản lý dependency ra khỏi business logic, giúp ứng dụng dễ bảo trì và kiểm thử hơn.

## Các loại Spring IoC Container

Spring cung cấp hai interface IoC container chính:

### 1. BeanFactory Container

`BeanFactory` là interface IoC container cơ bản trong Spring. Nó cung cấp các khả năng nền tảng: tạo bean, dependency injection và quản lý vòng đời.

- Bean thường được tạo theo kiểu lười (lazy) khi được yêu cầu.
- Nó hỗ trợ dependency injection và có thể hỗ trợ AOP khi hạ tầng cần thiết được cấu hình.
- Phù hợp cho các ứng dụng chỉ cần chức năng container cơ bản.

**Ví dụ: dùng BeanFactory**

Ví dụ sau tạo một Spring container bằng `DefaultListableBeanFactory` và nạp các bean definition từ một file XML.

**Bước 1: Tạo MyBean.java**

```java
package com.example;

public class MyBean{

    public void doSomething(){
        System.out.println("BeanFactory is managing the bean.");
    }
}
```

**Bước 2: Tạo beans.xml**

Đặt file này trong thư mục `src/main/resources`.

```xml
<?xml version="1.0" encoding="UTF-8"?>

<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xsi:schemaLocation="
       http://www.springframework.org/schema/beans
       https://www.springframework.org/schema/beans/spring-beans.xsd">

    <bean id="myBean" class="com.example.MyBean"/>

</beans>
```

**Bước 3: Tạo BeanFactoryExample.java**

```java
package com.example;

import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.beans.factory.xml.XmlBeanDefinitionReader;
import org.springframework.core.io.ClassPathResource;

public class BeanFactoryExample{

    public static void main(String[] args){

        DefaultListableBeanFactory factory =
                new DefaultListableBeanFactory();

        XmlBeanDefinitionReader reader =
                new XmlBeanDefinitionReader(factory);

        reader.loadBeanDefinitions(
                new ClassPathResource("beans.xml"));

        MyBean myBean = factory.getBean("myBean", MyBean.class);

        myBean.doSomething();
    }
}
```

**Kết quả:**

```
BeanFactory is managing the bean.
```

**Giải thích:**

- `DefaultListableBeanFactory` tạo container `BeanFactory`.
- `XmlBeanDefinitionReader` nạp các bean definition từ `beans.xml`.
- `getBean()` lấy và tạo bean cần thiết khi được yêu cầu.
- `doSomething()` thực thi method của bean vừa lấy.

### 2. ApplicationContext Container

`ApplicationContext` là một Spring IoC container nâng cao, xây dựng trên các khả năng quản lý bean cơ bản của `BeanFactory`. Nó cung cấp thêm các tính năng để phát triển ứng dụng doanh nghiệp.

- Hỗ trợ phát sự kiện, quốc tế hóa và nạp tài nguyên.
- Tự động đăng ký các bean post-processor thông dụng qua các cấu hình application context chuẩn.
- Mặc định, khởi tạo trước (pre-instantiate) các singleton bean không lazy trong quá trình khởi tạo container.

**Ví dụ: dùng ApplicationContext**

Spring hỗ trợ cấu hình dựa trên XML và dựa trên annotation với `ApplicationContext`.

#### 1. Dùng cấu hình XML

Có thể dùng lại các file `MyBean.java` và `beans.xml` đã tạo ở ví dụ trước.

Tạo `ApplicationContextExample.java`:

```java
package com.example;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class ApplicationContextExample{

    public static void main(String[] args){

        ApplicationContext context = new ClassPathXmlApplicationContext("beans.xml");

        MyBean myBean = context.getBean("myBean", MyBean.class);

        myBean.doSomething();
    }
}
```

**Kết quả:**

```
BeanFactory is managing the bean.
```

**Giải thích:**

- `ClassPathXmlApplicationContext` nạp file cấu hình XML.
- Spring tạo singleton bean không lazy trong quá trình khởi tạo context.
- `getBean()` lấy bean đã được cấu hình.
- Method của bean thực thi và hiển thị kết quả.

#### 2. Dùng cấu hình dựa trên Java

Spring cũng hỗ trợ cấu hình dựa trên Java bằng các annotation `@Configuration` và `@Bean`.

**Bước 1: Tạo AppConfig.java**

```java
package com.example;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig{

    @Bean
    public MyBean myBean(){
        return new MyBean();
    }
}
```

**Bước 2: Tạo AnnotationContextExample.java**

```java
package com.example;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class AnnotationContextExample{

    public static void main(String[] args){

        try (AnnotationConfigApplicationContext context =
                 new AnnotationConfigApplicationContext(AppConfig.class)){

            MyBean myBean = context.getBean(MyBean.class);

            myBean.doSomething();
        }
    }
}
```

**Kết quả:**

```
BeanFactory is managing the bean.
```

**Giải thích:**

- `@Configuration` xác định class cấu hình.
- `@Bean` đăng ký đối tượng `MyBean` được trả về với container.
- `AnnotationConfigApplicationContext` nạp cấu hình Java.
- `getBean()` lấy đối tượng được quản lý.

## So sánh BeanFactory và ApplicationContext

Cả hai container đều hỗ trợ tạo bean, dependency injection và quản lý vòng đời. Tuy nhiên, `ApplicationContext` cung cấp thêm các dịch vụ cấp ứng dụng và tự động đăng ký hạ tầng.

| Tính năng | BeanFactory | ApplicationContext |
| --- | --- | --- |
| Tạo bean và dependency injection | Có | Có |
| Hỗ trợ annotation | Hỗ trợ khi đăng ký post-processor thủ công | Hỗ trợ qua cấu hình chuẩn |
| Quốc tế hóa | Không cung cấp trực tiếp | Có |
| Phát sự kiện | Không cung cấp trực tiếp | Có |
| Tự động đăng ký `BeanPostProcessor` | Không | Có |
| Tự động đăng ký `BeanFactoryPostProcessor` | Không | Có |
| Khởi tạo singleton mặc định | Lazy | Eager (sớm) với các singleton không lazy |
| Hỗ trợ AOP | Có, khi có cấu hình cần thiết | Có, với cấu hình hạ tầng chuẩn |

> **Lưu ý:** `BeanFactory` có thể hỗ trợ annotation và AOP khi các post-processor và hạ tầng cần thiết được đăng ký thủ công. Các tiện ích này được cấu hình thuận tiện hơn thông qua `ApplicationContext`.

## Lợi ích của Spring IoC Container

- **Liên kết lỏng:** dependency được cung cấp từ bên ngoài thay vì được tạo bên trong class phụ thuộc.
- **Linh hoạt:** hỗ trợ cấu hình bằng XML, dựa trên annotation và dựa trên Java.
- **Quản lý vòng đời:** xử lý việc khởi tạo và hủy bean.
- **Dễ bảo trì:** giúp các thành phần ứng dụng dễ cấu hình, thay thế và kiểm thử hơn.
