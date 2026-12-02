# `NoSuchBeanDefinitionException` trong Spring

> Nguồn: [Baeldung – Spring NoSuchBeanDefinitionException](https://www.baeldung.com/spring-nosuchbeandefinitionexception) (tác giả: Eugen Paraschiv, cập nhật lần cuối: 15/07/2026)

## 1. Tổng quan

Trong bài này, chúng ta sẽ bàn về exception **`org.springframework.beans.factory.NoSuchBeanDefinitionException`** của Spring.

Đây là một exception phổ biến được **`BeanFactory`** ném ra khi cố phân giải một bean **không hề được định nghĩa** trong Spring Context.

Chúng ta sẽ minh họa các nguyên nhân có thể gây ra vấn đề này và các giải pháp hiện có.

Và tất nhiên, exception luôn xảy ra khi ta ít ngờ tới nhất, nên hãy xem [danh sách đầy đủ các exception và cách xử lý trong Spring](https://www.baeldung.com/spring-exceptions).

Đọc thêm:
- [Spring Exceptions Series](https://www.baeldung.com/spring-exceptions) – một số exception phổ biến nhất trong Spring kèm ví dụ: vì sao chúng xảy ra và cách xử lý nhanh.
- [Spring BeanCreationException](https://www.baeldung.com/spring-beancreationexception) – hướng dẫn nhanh, thực tế để xử lý các nguyên nhân khác nhau của `BeanCreationException`.

## 2. Nguyên nhân: No Qualifying Bean of Type […] Found for Dependency

Nguyên nhân phổ biến nhất của exception này đơn giản là **cố inject một bean chưa được định nghĩa**.

Ví dụ, `BeanA` wire một bean cộng tác là `BeanB`:

```java
@Component
public class BeanA {

    @Autowired
    private BeanB dependency;
    //...
}
```

> *(Ghi chú người dịch: bài gốc viết ngược – "BeanB is wiring in a collaborator, BeanA". Theo code, chính `BeanA` mới là bean cần `BeanB`.)*

Giờ nếu dependency `BeanB` **không được định nghĩa** trong Spring Context, quá trình khởi động sẽ thất bại với exception "no such bean definition":

```text
org.springframework.beans.factory.NoSuchBeanDefinitionException: 
No qualifying bean of type [com.baeldung.packageB.BeanB]
  found for dependency: 
expected at least 1 bean which qualifies as
  autowire candidate for this dependency. 
Dependency annotations: 
  {@org.springframework.beans.factory.annotation.Autowired(required=true)}
```

Spring chỉ rõ lý do: **expected at least 1 bean which qualifies as autowire candidate for this dependency** (cần ít nhất 1 bean đủ điều kiện để autowire cho dependency này).

Một lý do khiến `BeanB` có thể không tồn tại trong context – nếu bean được phát hiện tự động qua **classpath scanning**, và `BeanB` đã được gắn annotation bean đúng (`@Component`, `@Repository`, `@Service`, `@Controller`, v.v.) – là nó có thể được định nghĩa trong **một package không được Spring quét**:

```java
package com.baeldung.packageB;
@Component
public class BeanB { ...}
```

Và classpath scanning có thể được cấu hình như sau:

```java
@Configuration
@ComponentScan("com.baeldung.packageA")
public class ContextWithJavaConfig {
    ...
}
```

Nếu bean không được quét tự động mà được **định nghĩa thủ công**, thì đơn giản là `BeanB` **chưa được định nghĩa** trong Spring Context hiện tại.

## 3. Nguyên nhân: Field […] in […] Required a Bean of Type […] That Could Not Be Found

Trong ứng dụng **Spring Boot** với tình huống trên, ta nhận được một **thông báo khác**.

Hãy lấy cùng ví dụ trong đó `BeanB` được wire vào `BeanA`, nhưng `BeanB` không được định nghĩa:

```java
@Component
public class BeanA {

    @Autowired
    private BeanB dependency;
    //...
}
```

Nếu ta chạy ứng dụng đơn giản này, ứng dụng cố nạp `BeanA`:

```java
@SpringBootApplication
public class NoSuchBeanDefinitionDemoApp {

    public static void main(String[] args) {
        SpringApplication.run(NoSuchBeanDefinitionDemoApp.class, args);
    }
}
```

Ứng dụng sẽ **không khởi động được** với thông báo lỗi sau:

```text
***************************
APPLICATION FAILED TO START
***************************

Description:

Field dependency in com.baeldung.springbootmvc.nosuchbeandefinitionexception.BeanA required a bean of type 'com.baeldung.springbootmvc.nosuchbeandefinitionexception.BeanB' that could not be found.


Action:

Consider defining a bean of type 'com.baeldung.springbootmvc.nosuchbeandefinitionexception.BeanB' in your configuration.
```

Ở đây `com.baeldung.springbootmvc.nosuchbeandefinitionexception` là package chứa `BeanA`, `BeanB` và `NoSuchBeanDefinitionDemoApp`.

## 4. Nguyên nhân: No Qualifying Bean of Type […] Is Defined

Một nguyên nhân khác gây ra exception là **có hai định nghĩa bean** trong context, thay vì một.

Giả sử interface `IBeanB` được implement bởi hai bean, `BeanB1` và `BeanB2`:

```java
@Component
public class BeanB1 implements IBeanB {
    //
}
@Component
public class BeanB2 implements IBeanB {
    //
}
```

Giờ nếu `BeanA` autowire interface này, Spring sẽ **không biết nên inject implementation nào** trong hai cái:

```java
@Component
public class BeanA {

    @Autowired
    private IBeanB dependency;
    ...
}
```

Và một lần nữa, điều này dẫn đến exception `NoSuchBeanDefinitionException` bị `BeanFactory` ném ra:

```text
Caused by: org.springframework.beans.factory.NoUniqueBeanDefinitionException: 
No qualifying bean of type 
  [com.baeldung.packageB.IBeanB] is defined: 
expected single matching bean but found 2: beanB1,beanB2
```

Tương tự, Spring chỉ rõ lý do wire thất bại: **expected single matching bean but found 2** (cần đúng một bean khớp nhưng tìm thấy 2).

Tuy nhiên, lưu ý rằng trong trường hợp này, exception chính xác được ném ra **không phải `NoSuchBeanDefinitionException`** mà là **một class con của nó: `NoUniqueBeanDefinitionException`**. Exception mới này được giới thiệu từ **Spring 3.2.1** chính vì lý do này – để **phân biệt** giữa trường hợp **không tìm thấy** định nghĩa bean nào và trường hợp **tìm thấy nhiều** định nghĩa trong context.

Trước thay đổi này, exception trên trông như sau:

```text
Caused by: org.springframework.beans.factory.NoSuchBeanDefinitionException: 
No qualifying bean of type [com.baeldung.packageB.IBeanB] is defined: 
expected single matching bean but found 2: beanB1,beanB2
```

Một giải pháp cho vấn đề này là dùng annotation **`@Qualifier`** để chỉ định chính xác tên bean muốn wire:

```java
@Component
public class BeanA {

    @Autowired
    @Qualifier("beanB2")
    private IBeanB dependency;
    ...
}
```

Giờ Spring đã có đủ thông tin để quyết định inject bean nào – `BeanB1` hay `BeanB2` (**tên mặc định của `BeanB2` là `beanB2`**).

> *(Ghi chú người dịch: cũng có thể dùng `@Primary` – xem `2 - Annotations/6 - Spring @Primary Annotation.md`.)*

## 5. Nguyên nhân: No Bean Named […] Is Defined

`NoSuchBeanDefinitionException` cũng có thể bị ném ra khi **yêu cầu một bean chưa được định nghĩa theo tên** từ Spring context:

```java
@Component
public class BeanA implements InitializingBean {

    @Autowired
    private ApplicationContext context;

    @Override
    public void afterPropertiesSet() {
        context.getBean("someBeanName");
    }
}
```

Trong trường hợp này, không có định nghĩa bean nào cho `"someBeanName"`, dẫn đến exception sau:

```text
Caused by: org.springframework.beans.factory.NoSuchBeanDefinitionException: 
No bean named 'someBeanName' is defined
```

Một lần nữa, Spring chỉ ra lý do thất bại rõ ràng và ngắn gọn: **No bean named X is defined** (không có bean nào tên X được định nghĩa).

## 6. Nguyên nhân: Bean bị Proxy

Khi một bean trong context được proxy bằng cơ chế **JDK Dynamic Proxy**, proxy **sẽ không kế thừa (extend) bean gốc** (nhưng sẽ implement cùng các interface).

Vì thế, nếu bean được inject **theo interface**, nó sẽ được wire đúng. Tuy nhiên, nếu bean được inject **theo class thực tế**, Spring sẽ không tìm thấy định nghĩa bean nào khớp với class đó, vì proxy không thực sự kế thừa class.

Một lý do rất phổ biến khiến bean bị proxy là **hỗ trợ transaction của Spring**, cụ thể là các bean được gắn **`@Transactional`**.

Ví dụ, nếu `ServiceA` inject `ServiceB`, và cả hai service đều có transaction, việc **inject theo class sẽ không hoạt động**:

```java
@Service
@Transactional
public class ServiceA implements IServiceA{

    @Autowired
    private ServiceB serviceB;
    ...
}

@Service
@Transactional
public class ServiceB implements IServiceB{
    ...
}
```

Cũng hai service đó, lần này **inject đúng theo interface**, sẽ hoạt động tốt:

```java
@Service
@Transactional
public class ServiceA implements IServiceA{

    @Autowired
    private IServiceB serviceB;
    ...
}

@Service
@Transactional
public class ServiceB implements IServiceB{
    ...
}
```

> *(Ghi chú người dịch: **Spring Boot 2.0+** mặc định dùng **proxy CGLIB** (`spring.aop.proxy-target-class=true`) – proxy kiểu này **kế thừa** class gốc, nên inject theo class vẫn hoạt động. Vấn đề ở mục này chủ yếu xảy ra khi dự án dùng JDK dynamic proxy, ví dụ Spring thuần không dùng Boot, hoặc đã đặt `proxy-target-class=false`.)*

## 7. Kết luận

Bài viết này đã bàn về các ví dụ cho những nguyên nhân có thể gây ra `NoSuchBeanDefinitionException` phổ biến – tập trung vào cách xử lý các exception này trong thực tế.

Xem thêm các bài đã dịch: `2 - Unsatisfied Dependency in Spring.md`, `1 - Basics/3 - Spring Component Scanning.md`, `2 - Annotations/4 - Guide to Spring @Autowired.md`.

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).

Cuối cùng, [danh sách đầy đủ các exception và cách xử lý trong Spring](https://www.baeldung.com/spring-exceptions) có thể là một tài liệu tốt để đánh dấu lại.
