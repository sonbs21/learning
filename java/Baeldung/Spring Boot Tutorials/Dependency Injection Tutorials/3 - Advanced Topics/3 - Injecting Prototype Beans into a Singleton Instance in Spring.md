# Inject Prototype Bean vào Singleton trong Spring

> Nguồn: [Baeldung – Injecting Prototype Beans into a Singleton Instance in Spring](https://www.baeldung.com/spring-inject-prototype-bean-into-singleton) (cập nhật lần cuối: 16/09/2026)

## 1. Tổng quan

Trong bài viết ngắn này, chúng ta sẽ trình bày **các cách khác nhau để inject prototype bean vào một singleton**. Ta sẽ bàn về trường hợp sử dụng và ưu/nhược điểm của từng cách.

**Mặc định, Spring bean là singleton.** Vấn đề nảy sinh khi ta cố wire các bean **có scope khác nhau**. Ví dụ: inject một prototype bean vào một singleton. Đây được gọi là **vấn đề inject bean có scope (scoped bean injection problem)**.

Để tìm hiểu thêm về bean scope, [bài viết này](https://www.baeldung.com/spring-bean-scopes) là điểm khởi đầu tốt. *(Bản dịch: `1 - Basics/2 - Quick Guide to Spring Bean Scopes.md`)*

## 2. Vấn đề khi inject Prototype Bean

Để mô tả vấn đề, hãy cấu hình các bean sau:

```java
@Configuration
public class AppConfig {

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public PrototypeBean prototypeBean() {
        return new PrototypeBean();
    }

    @Bean
    public SingletonBean singletonBean() {
        return new SingletonBean();
    }
}
```

Lưu ý bean thứ nhất có scope **prototype**, bean còn lại là **singleton**.

Giờ hãy inject bean prototype vào singleton – rồi expose nó qua method `getPrototypeBean()`:

```java
public class SingletonBean {

    // ..

    @Autowired
    private PrototypeBean prototypeBean;

    public SingletonBean() {
        logger.info("Singleton instance created");
    }

    public PrototypeBean getPrototypeBean() {
        logger.info(String.valueOf(LocalTime.now()));
        return prototypeBean;
    }
}
```

Sau đó, nạp `ApplicationContext` và lấy singleton bean hai lần:

```java
public static void main(String[] args) throws InterruptedException {
    AnnotationConfigApplicationContext context 
      = new AnnotationConfigApplicationContext(AppConfig.class);
    
    SingletonBean firstSingleton = context.getBean(SingletonBean.class);
    PrototypeBean firstPrototype = firstSingleton.getPrototypeBean();
    
    // get singleton bean instance one more time
    SingletonBean secondSingleton = context.getBean(SingletonBean.class);
    PrototypeBean secondPrototype = secondSingleton.getPrototypeBean();

    isTrue(firstPrototype.equals(secondPrototype), "The same instance should be returned");
}
```

Đây là output trên console:

```text
Singleton Bean created
Prototype Bean created
11:06:57.894
// should create another prototype bean instance here
11:06:58.895
```

**Cả hai bean đều chỉ được khởi tạo một lần**, lúc application context khởi động.

> *(Ghi chú người dịch: lý do là **dependency của singleton chỉ được inject một lần** – khi singleton được tạo. Sau đó singleton cứ giữ mãi instance prototype đó, nên scope prototype mất tác dụng. Các phần sau là những cách để lấy một instance prototype **mới** mỗi lần cần.)*

## 3. Inject `ApplicationContext`

Ta cũng có thể **inject trực tiếp `ApplicationContext`** vào một bean.

Để làm vậy, có thể dùng annotation `@Autowired` hoặc implement interface **`ApplicationContextAware`**:

```java
public class SingletonAppContextBean implements ApplicationContextAware {

    private ApplicationContext applicationContext;

    public PrototypeBean getPrototypeBean() {
        return applicationContext.getBean(PrototypeBean.class);
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) 
      throws BeansException {
        this.applicationContext = applicationContext;
    }
}
```

Mỗi lần gọi method `getPrototypeBean()`, một **instance mới** của `PrototypeBean` sẽ được trả về từ `ApplicationContext`.

Tuy nhiên, cách này có **nhược điểm nghiêm trọng**. Nó **đi ngược nguyên lý Inversion of Control**, vì ta trực tiếp xin dependency từ container.

Ngoài ra, ta lấy prototype bean từ `applicationContext` ngay bên trong class `SingletonAppcontextBean`. Điều này có nghĩa là **code bị gắn chặt (coupling) với Spring Framework**.

## 4. Method Injection

Một cách khác để giải quyết vấn đề là **method injection** với annotation **`@Lookup`**:

```java
@Component
public class SingletonLookupBean {

    @Lookup
    public PrototypeBean getPrototypeBean() {
        return null;
    }
}
```

Spring sẽ **override method `getPrototypeBean()`** được gắn `@Lookup`. Sau đó nó đăng ký bean vào application context. Mỗi khi ta gọi method `getPrototypeBean()`, nó trả về **một instance `PrototypeBean` mới**.

Spring sẽ dùng **CGLIB** để sinh bytecode chịu trách nhiệm lấy `PrototypeBean` từ application context.

## 5. API `javax.inject`

Phần thiết lập cùng các dependency cần thiết được mô tả trong [bài viết về Spring wiring này](https://www.baeldung.com/spring-annotations-resource-inject-autowire). *(Bản dịch: `2 - Annotations/5 - Wiring in Spring - @Autowired, @Resource and @Inject.md`)*

Đây là singleton bean:

```java
public class SingletonProviderBean {

    @Autowired
    private Provider<PrototypeBean> myPrototypeBeanProvider;

    public PrototypeBean getPrototypeInstance() {
        return myPrototypeBeanProvider.get();
    }
}
```

Ta dùng interface **`Provider`** để inject prototype bean. Với mỗi lần gọi method `getPrototypeInstance()`, method `myPrototypeBeanProvider.get()` trả về **một instance mới** của `PrototypeBean`.

> *(Ghi chú người dịch: từ Spring 6 / Spring Boot 3, dùng `jakarta.inject.Provider` thay cho `javax.inject.Provider`.)*

## 6. Scoped Proxy

Mặc định, Spring giữ một tham chiếu tới **đối tượng thật** để thực hiện việc inject. Ở đây, ta tạo một **đối tượng proxy** để wire đối tượng thật với đối tượng phụ thuộc vào nó.

Mỗi lần method trên đối tượng proxy được gọi, **proxy tự quyết định** nên tạo instance mới của đối tượng thật hay dùng lại instance có sẵn.

Để thiết lập, ta sửa class `AppConfig`, thêm annotation `@Scope` mới:

```java
@Scope(
  value = ConfigurableBeanFactory.SCOPE_PROTOTYPE, 
  proxyMode = ScopedProxyMode.TARGET_CLASS)
```

Mặc định, Spring dùng thư viện **CGLIB** để tạo class con trực tiếp từ đối tượng. Để tránh dùng CGLIB, ta có thể cấu hình proxy mode là **`ScopedProxyMode.INTERFACES`**, để dùng **JDK dynamic proxy** thay thế.

> *(Ghi chú người dịch: cần cẩn thận – với scope **prototype** + proxy, **mỗi lần gọi bất kỳ method nào** trên proxy đều tạo ra một instance mới. Vì thế, gọi `bean.setName("A")` rồi `bean.getName()` sẽ chạy trên **hai instance khác nhau**, và `getName()` không trả về "A".)*

## 7. Interface `ObjectFactory`

Spring cung cấp interface **`ObjectFactory<T>`** để tạo ra đối tượng của kiểu cho trước **theo yêu cầu (on demand)**:

```java
public class SingletonObjectFactoryBean {

    @Autowired
    private ObjectFactory<PrototypeBean> prototypeBeanObjectFactory;

    public PrototypeBean getPrototypeInstance() {
        return prototypeBeanObjectFactory.getObject();
    }
}
```

Hãy xem method `getPrototypeInstance()`: **`getObject()` trả về một instance `PrototypeBean` hoàn toàn mới cho mỗi lần gọi**. Ở đây ta có nhiều quyền kiểm soát hơn đối với việc khởi tạo prototype.

Ngoài ra, `ObjectFactory` là **một phần của framework**, nghĩa là không cần thiết lập thêm gì để dùng cách này.

## 8. Tạo Bean lúc Runtime bằng `java.util.Function`

Một lựa chọn khác là **tạo các instance prototype bean lúc runtime**, cách này còn cho phép ta **truyền tham số** cho instance.

Để xem ví dụ, hãy thêm field `name` vào class `PrototypeBean`:

```java
public class PrototypeBean {
    private String name;
    
    public PrototypeBean(String name) {
        this.name = name;
        logger.info("Prototype instance " + name + " created");
    }

    //...   
}
```

Tiếp theo, ta inject một **bean factory** vào singleton bean bằng interface **`java.util.Function`**:

```java
public class SingletonFunctionBean {
    
    @Autowired
    private Function<String, PrototypeBean> beanFactory;
    
    public PrototypeBean getPrototypeInstance(String name) {
        PrototypeBean bean = beanFactory.apply(name);
        return bean;
    }

}
```

Cuối cùng, ta định nghĩa factory bean, prototype bean và singleton bean trong cấu hình:

```java
@Configuration
public class AppConfig {
    @Bean
    public Function<String, PrototypeBean> beanFactory() {
        return name -> prototypeBeanWithParam(name);
    } 

    @Bean
    @Scope(value = "prototype")
    public PrototypeBean prototypeBeanWithParam(String name) {
       return new PrototypeBean(name);
    }
    
    @Bean
    public SingletonFunctionBean singletonFunctionBean() {
        return new SingletonFunctionBean();
    }
    //...
}
```

## 9. Kiểm thử

Giờ hãy viết một JUnit test đơn giản để thử trường hợp dùng interface `ObjectFactory`:

```java
@Test
public void givenPrototypeInjection_WhenObjectFactory_ThenNewInstanceReturn() {

    AbstractApplicationContext context
     = new AnnotationConfigApplicationContext(AppConfig.class);

    SingletonObjectFactoryBean firstContext
     = context.getBean(SingletonObjectFactoryBean.class);
    SingletonObjectFactoryBean secondContext
     = context.getBean(SingletonObjectFactoryBean.class);

    PrototypeBean firstInstance = firstContext.getPrototypeInstance();
    PrototypeBean secondInstance = secondContext.getPrototypeInstance();

    assertTrue("New instance expected", firstInstance != secondInstance);
}
```

Sau khi chạy test thành công, ta thấy rằng **mỗi lần gọi method `getPrototypeInstance()`, một instance prototype bean mới được tạo ra**.

## 10. Kết luận

Trong bài hướng dẫn ngắn này, chúng ta đã tìm hiểu nhiều cách để inject prototype bean vào một singleton.

| Cách | Ghi chú ngắn |
|---|---|
| Inject `ApplicationContext` | Đơn giản nhưng vi phạm IoC, gắn chặt với Spring |
| `@Lookup` (method injection) | Gọn; Spring override method bằng CGLIB |
| `Provider<T>` (`javax/jakarta.inject`) | Chuẩn JSR-330, cần thêm dependency |
| Scoped proxy | Không cần đổi code nơi inject; mỗi lần gọi method có thể ra instance mới |
| `ObjectFactory<T>` | Có sẵn trong Spring, không cần thêm gì |
| `Function<String, T>` | Cho phép truyền tham số khi tạo instance |

> *(Bảng tóm tắt do người dịch thêm vào để dễ ôn tập; bài gốc không có.)*

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
