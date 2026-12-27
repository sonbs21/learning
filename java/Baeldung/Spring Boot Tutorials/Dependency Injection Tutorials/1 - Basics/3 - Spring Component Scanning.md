# Component Scanning trong Spring

> Nguồn: [Baeldung – Spring Component Scanning](https://www.baeldung.com/spring-component-scanning) (cập nhật lần cuối: 11/05/2024)

## 1. Tổng quan

Trong bài này, chúng ta sẽ tìm hiểu **component scanning** (quét component) trong Spring. Khi làm việc với Spring, ta có thể gắn annotation lên các class để biến chúng thành **Spring bean**. Hơn nữa, ta có thể **chỉ cho Spring biết nơi cần tìm** các class được gắn annotation này, vì không phải class nào cũng cần trở thành bean trong một lần chạy cụ thể.

Tất nhiên, component scanning có một số **thiết lập mặc định**, nhưng ta cũng có thể **tùy chỉnh các package** cần quét.

Trước hết, hãy xem các thiết lập mặc định.

Đọc thêm:
- [Spring Bean Annotations](https://www.baeldung.com/spring-bean-annotations) – cách và khi nào dùng các annotation chuẩn `@Component`, `@Repository`, `@Service` và `@Controller`.
- [Spring @ComponentScan – Filter Types](https://www.baeldung.com/spring-componentscan-filter-type) – các loại filter có thể dùng với annotation `@ComponentScan`.
- [Create a Custom Auto-Configuration with Spring Boot](https://www.baeldung.com/spring-boot-custom-auto-configuration) – hướng dẫn nhanh, thực tế để tạo auto-configuration tùy chỉnh trong Spring Boot.

## 2. `@ComponentScan` không có tham số

### 2.1. Dùng `@ComponentScan` trong ứng dụng Spring

Với Spring, ta dùng annotation **`@ComponentScan`** cùng với annotation **`@Configuration`** để chỉ định các package muốn quét. **`@ComponentScan` không có tham số sẽ bảo Spring quét package hiện tại và toàn bộ các package con của nó.**

Giả sử ta có class `@Configuration` sau trong package `com.baeldung.componentscan.springapp`:

```java
@Configuration
@ComponentScan
public class SpringComponentScanApp {
    private static ApplicationContext applicationContext;

    @Bean
    public ExampleBean exampleBean() {
        return new ExampleBean();
    }

    public static void main(String[] args) {
        applicationContext = 
          new AnnotationConfigApplicationContext(SpringComponentScanApp.class);

        for (String beanName : applicationContext.getBeanDefinitionNames()) {
            System.out.println(beanName);
        }
    }
}
```

Ngoài ra, ta có hai component `Cat` và `Dog` trong package `com.baeldung.componentscan.springapp.animals`:

```java
package com.baeldung.componentscan.springapp.animals;
// ...
@Component
public class Cat {}
```

```java
package com.baeldung.componentscan.springapp.animals;
// ...
@Component
public class Dog {}
```

Cuối cùng, ta có component `Rose` trong package `com.baeldung.componentscan.springapp.flowers`:

```java
package com.baeldung.componentscan.springapp.flowers;
// ...
@Component
public class Rose {}
```

Output của method `main()` sẽ chứa **tất cả bean** thuộc package `com.baeldung.componentscan.springapp` và các package con của nó:

```text
springComponentScanApp
cat
dog
rose
exampleBean
```

Lưu ý rằng **chính class ứng dụng chính cũng là một bean**, vì nó được gắn `@Configuration` – mà `@Configuration` bản chất là một `@Component`.

Cũng cần lưu ý rằng **class ứng dụng chính (main class) và class cấu hình (configuration class) không nhất thiết là một**. Nếu chúng khác nhau, việc đặt main class ở đâu không quan trọng. **Chỉ vị trí của configuration class là quan trọng**, vì mặc định component scanning bắt đầu từ package của nó.

Cuối cùng, trong ví dụ của chúng ta, `@ComponentScan` tương đương với:

```java
@ComponentScan(basePackages = "com.baeldung.componentscan.springapp")
```

Tham số **`basePackages`** là một package hoặc một mảng các package cần quét.

### 2.2. Dùng `@ComponentScan` trong ứng dụng Spring Boot

Điểm "mẹo" của Spring Boot là **nhiều thứ diễn ra ngầm định**. Ta dùng annotation **`@SpringBootApplication`**, nhưng thực chất nó là tổ hợp của ba annotation:

```java
@Configuration
@EnableAutoConfiguration
@ComponentScan
```

Hãy tạo một cấu trúc tương tự trong package `com.baeldung.componentscan.springbootapp`. Lần này, ứng dụng chính sẽ là:

```java
package com.baeldung.componentscan.springbootapp;
// ...
@SpringBootApplication
public class SpringBootComponentScanApp {
    private static ApplicationContext applicationContext;

    @Bean
    public ExampleBean exampleBean() {
        return new ExampleBean();
    }

    public static void main(String[] args) {
        applicationContext = SpringApplication.run(SpringBootComponentScanApp.class, args);
        checkBeansPresence(
          "cat", "dog", "rose", "exampleBean", "springBootComponentScanApp");

    }

    private static void checkBeansPresence(String... beans) {
        for (String beanName : beans) {
            System.out.println("Is " + beanName + " in ApplicationContext: " + 
              applicationContext.containsBean(beanName));
        }
    }
}
```

Tất cả các package và class khác giữ nguyên, ta chỉ sao chép chúng sang package `com.baeldung.componentscan.springbootapp` bên cạnh.

Spring Boot quét package tương tự như ví dụ trước. Hãy kiểm tra output:

```text
Is cat in ApplicationContext: true
Is dog in ApplicationContext: true
Is rose in ApplicationContext: true
Is exampleBean in ApplicationContext: true
Is springBootComponentScanApp in ApplicationContext: true
```

Lý do ở ví dụ thứ hai ta chỉ **kiểm tra sự tồn tại** của các bean (thay vì in ra tất cả bean) là vì **output sẽ quá dài**.

Nguyên nhân là annotation **`@EnableAutoConfiguration`** ngầm định, khiến Spring Boot **tự động tạo rất nhiều bean** dựa trên các dependency trong file `pom.xml`.

## 3. `@ComponentScan` có tham số

Giờ hãy tùy chỉnh các đường dẫn cần quét. Ví dụ, giả sử ta muốn **loại bỏ bean `Rose`**.

### 3.1. `@ComponentScan` cho các package cụ thể

Có vài cách để làm điều này. Cách thứ nhất, ta có thể đổi base package:

```java
@ComponentScan(basePackages = "com.baeldung.componentscan.springapp.animals")
@Configuration
public class SpringComponentScanApp {
   // ...
}
```

Bây giờ output sẽ là:

```text
springComponentScanApp
cat
dog
exampleBean
```

Hãy xem điều gì đứng sau kết quả này:

- `springComponentScanApp` được tạo vì nó là configuration được truyền làm tham số cho `AnnotationConfigApplicationContext`
- `exampleBean` là bean được cấu hình bên trong configuration
- `cat` và `dog` nằm trong package được chỉ định `com.baeldung.componentscan.springapp.animals`

Tất cả các tùy chỉnh liệt kê ở trên **cũng áp dụng được cho Spring Boot**. Ta có thể dùng `@ComponentScan` cùng với `@SpringBootApplication` và kết quả sẽ giống hệt:

```java
@SpringBootApplication
@ComponentScan(basePackages = "com.baeldung.componentscan.springbootapp.animals")
```

### 3.2. `@ComponentScan` với nhiều package

Spring cung cấp một cách tiện lợi để chỉ định **nhiều tên package**. Để làm vậy, ta dùng **mảng String**.

Mỗi phần tử của mảng là một tên package:

```java
@ComponentScan(basePackages = {"com.baeldung.componentscan.springapp.animals", "com.baeldung.componentscan.springapp.flowers"})
```

Ngoài ra, **từ Spring 4.1.1**, ta có thể dùng **dấu phẩy, dấu chấm phẩy hoặc khoảng trắng** để phân tách danh sách package:

```java
@ComponentScan(basePackages = "com.baeldung.componentscan.springapp.animals;com.baeldung.componentscan.springapp.flowers")
@ComponentScan(basePackages = "com.baeldung.componentscan.springapp.animals,com.baeldung.componentscan.springapp.flowers")
@ComponentScan(basePackages = "com.baeldung.componentscan.springapp.animals com.baeldung.componentscan.springapp.flowers")
```

### 3.3. `@ComponentScan` với điều kiện loại trừ (exclusions)

Một cách khác là dùng **filter**, chỉ định pattern cho các class cần loại trừ:

```java
@ComponentScan(excludeFilters = 
  @ComponentScan.Filter(type=FilterType.REGEX,
    pattern="com\\.baeldung\\.componentscan\\.springapp\\.flowers\\..*"))
```

Ta cũng có thể chọn **loại filter khác**, vì annotation này hỗ trợ nhiều tùy chọn linh hoạt để lọc các class được quét:

```java
@ComponentScan(excludeFilters = 
  @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, value = Rose.class))
```

## 4. Package mặc định (Default Package)

Ta nên **tránh đặt class `@Configuration` trong default package** (tức là không khai báo package nào cả). Nếu làm vậy, Spring sẽ **quét toàn bộ class trong tất cả các jar trên classpath**, gây ra lỗi và nhiều khả năng ứng dụng sẽ không khởi động được.

## 5. Kết luận

Trong bài này, chúng ta đã tìm hiểu Spring quét những package nào theo mặc định và cách tùy chỉnh các đường dẫn quét này.

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
