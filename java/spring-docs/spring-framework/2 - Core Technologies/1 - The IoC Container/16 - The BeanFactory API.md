# API `BeanFactory` (The `BeanFactory` API)

> Nguồn: [The `BeanFactory` API](https://docs.spring.io/spring-framework/reference/core/beans/beanfactory.html) (Spring Framework 7.1.0)

API `BeanFactory` cung cấp nền tảng bên dưới cho chức năng IoC của Spring. Các contract cụ thể của nó chủ yếu được dùng để tích hợp với các phần khác của Spring và các framework bên thứ ba liên quan, và implementation `DefaultListableBeanFactory` của nó là một delegate (đối tượng được ủy quyền) then chốt bên trong container cấp cao hơn `GenericApplicationContext`.

`BeanFactory` và các interface liên quan (như `BeanFactoryAware`, `InitializingBean`, `DisposableBean`) là các điểm tích hợp quan trọng cho các component khác của framework. Vì không đòi hỏi annotation nào hay thậm chí reflection, chúng cho phép tương tác rất hiệu quả giữa container và các component của nó. Các bean cấp ứng dụng có thể dùng cùng các callback interface này nhưng thường ưu tiên dependency injection theo kiểu khai báo, thông qua annotation hoặc cấu hình bằng code.

Lưu ý rằng tầng API `BeanFactory` lõi và implementation `DefaultListableBeanFactory` của nó không đưa ra giả định nào về định dạng cấu hình hay các annotation component sẽ được dùng. Tất cả các biến thể này đều đến thông qua các phần mở rộng (như `XmlBeanDefinitionReader` và `AutowiredAnnotationBeanPostProcessor`) và hoạt động trên các object `BeanDefinition` dùng chung, đóng vai trò biểu diễn metadata cốt lõi. Đây chính là bản chất khiến container của Spring linh hoạt và dễ mở rộng đến vậy.

<a id="context-introduction-ctx-vs-beanfactory"></a>
## `BeanFactory` hay `ApplicationContext`?

Phần này giải thích sự khác biệt giữa hai cấp container `BeanFactory` và `ApplicationContext`, cùng những hệ quả đối với việc khởi động (bootstrapping).

Bạn nên dùng `ApplicationContext` trừ khi có lý do chính đáng để không làm vậy, với `GenericApplicationContext` và subclass `AnnotationConfigApplicationContext` của nó là các implementation phổ biến cho việc khởi động tùy chỉnh. Đây là các điểm vào chính tới container lõi của Spring cho mọi mục đích thông thường: nạp file cấu hình, kích hoạt classpath scan, đăng ký bean definition và các class có annotation bằng code, và (kể từ 5.0) đăng ký functional bean definition.

Vì `ApplicationContext` bao gồm mọi chức năng của `BeanFactory`, nó thường được khuyến nghị hơn một `BeanFactory` thuần, ngoại trừ các tình huống cần toàn quyền kiểm soát việc xử lý bean. Bên trong một `ApplicationContext` (như implementation `GenericApplicationContext`), một số loại bean được phát hiện theo quy ước (tức là theo tên bean hoặc theo kiểu bean — đặc biệt là các post-processor), trong khi một `DefaultListableBeanFactory` thuần không biết gì về bất kỳ bean đặc biệt nào.

Với nhiều tính năng container mở rộng, như xử lý annotation và AOP proxy, [điểm mở rộng `BeanPostProcessor`](https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html#beans-factory-extension-bpp) là thiết yếu. Nếu bạn chỉ dùng một `DefaultListableBeanFactory` thuần, các post-processor như vậy mặc định không được phát hiện và kích hoạt. Tình huống này có thể gây khó hiểu, vì thực ra cấu hình bean của bạn không có gì sai. Đúng hơn, trong tình huống đó, container cần được khởi động đầy đủ thông qua các bước thiết lập bổ sung.

Bảng sau liệt kê các tính năng do các interface và implementation `BeanFactory` và `ApplicationContext` cung cấp.

**Bảng 1. Ma trận tính năng (Feature Matrix)**

| Tính năng (Feature) | `BeanFactory` | `ApplicationContext` |
|---|---|---|
| Khởi tạo/liên kết bean (Bean instantiation/wiring) | Có | Có |
| Quản lý vòng đời tích hợp (Integrated lifecycle management) | Không | Có |
| Tự động đăng ký `BeanPostProcessor` | Không | Có |
| Tự động đăng ký `BeanFactoryPostProcessor` | Không | Có |
| Truy cập `MessageSource` tiện lợi (cho quốc tế hóa) | Không | Có |
| Cơ chế phát hành `ApplicationEvent` có sẵn | Không | Có |

Để đăng ký tường minh một bean post-processor với `DefaultListableBeanFactory`, bạn cần gọi `addBeanPostProcessor` bằng code, như ví dụ sau:

**Java**

```java
DefaultListableBeanFactory factory = new DefaultListableBeanFactory();
// populate the factory with bean definitions

// now register any needed BeanPostProcessor instances
factory.addBeanPostProcessor(new AutowiredAnnotationBeanPostProcessor());
factory.addBeanPostProcessor(new MyBeanPostProcessor());

// now start using the factory
```

**Kotlin**

```kotlin
val factory = DefaultListableBeanFactory()
// populate the factory with bean definitions

// now register any needed BeanPostProcessor instances
factory.addBeanPostProcessor(AutowiredAnnotationBeanPostProcessor())
factory.addBeanPostProcessor(MyBeanPostProcessor())

// now start using the factory
```

Để áp dụng một `BeanFactoryPostProcessor` cho một `DefaultListableBeanFactory` thuần, bạn cần gọi method `postProcessBeanFactory` của nó, như ví dụ sau:

**Java**

```java
DefaultListableBeanFactory factory = new DefaultListableBeanFactory();
XmlBeanDefinitionReader reader = new XmlBeanDefinitionReader(factory);
reader.loadBeanDefinitions(new FileSystemResource("beans.xml"));

// bring in some property values from a Properties file
PropertySourcesPlaceholderConfigurer cfg = new PropertySourcesPlaceholderConfigurer();
cfg.setLocation(new FileSystemResource("jdbc.properties"));

// now actually do the replacement
cfg.postProcessBeanFactory(factory);
```

**Kotlin**

```kotlin
val factory = DefaultListableBeanFactory()
val reader = XmlBeanDefinitionReader(factory)
reader.loadBeanDefinitions(FileSystemResource("beans.xml"))

// bring in some property values from a Properties file
val cfg = PropertySourcesPlaceholderConfigurer()
cfg.setLocation(FileSystemResource("jdbc.properties"))

// now actually do the replacement
cfg.postProcessBeanFactory(factory)
```

Trong cả hai trường hợp, các bước đăng ký tường minh đều bất tiện, đó là lý do các biến thể `ApplicationContext` khác nhau được ưu tiên hơn một `DefaultListableBeanFactory` thuần trong các ứng dụng dựa trên Spring, đặc biệt khi dựa vào các instance `BeanFactoryPostProcessor` và `BeanPostProcessor` cho chức năng container mở rộng trong một môi trường doanh nghiệp điển hình.

> **Ghi chú (Note)**
>
> Một `AnnotationConfigApplicationContext` đã đăng ký sẵn mọi annotation post-processor thông dụng và có thể đưa thêm các processor khác vào bên dưới thông qua các annotation cấu hình, như `@EnableTransactionManagement`. Ở tầng trừu tượng của mô hình cấu hình dựa trên annotation của Spring, khái niệm bean post-processor chỉ còn là một chi tiết nội bộ của container.
