# Hướng dẫn nhanh về Bean Scope trong Spring

> Nguồn: [Baeldung – Quick Guide to Spring Bean Scopes](https://www.baeldung.com/spring-bean-scopes) (cập nhật lần cuối: 11/05/2024)

## 1. Tổng quan

Trong bài hướng dẫn ngắn này, chúng ta sẽ tìm hiểu các loại **bean scope** (phạm vi của bean) khác nhau trong Spring Framework.

**Scope của một bean xác định vòng đời (life cycle) và phạm vi hiển thị (visibility) của bean đó** trong các context mà ta sử dụng nó.

Phiên bản mới nhất của Spring định nghĩa 6 loại scope:

- singleton
- prototype
- request
- session
- application
- websocket

Bốn scope cuối – **request**, **session**, **application** và **websocket** – chỉ có trong **ứng dụng web-aware** (ứng dụng có hỗ trợ môi trường web).

Đọc thêm:
- [What Is a Spring Bean?](https://www.baeldung.com/spring-bean) – giải thích nhanh và thực tế Spring Bean là gì.
- [Spring Bean Annotations](https://www.baeldung.com/spring-bean-annotations) – cách và khi nào dùng các annotation chuẩn `@Component`, `@Repository`, `@Service` và `@Controller`.

## 2. Singleton Scope

Khi định nghĩa bean với scope **singleton**, container chỉ tạo **một instance duy nhất** của bean đó; mọi yêu cầu lấy bean theo tên đó đều trả về **cùng một đối tượng** (đã được cache). Mọi thay đổi trên đối tượng sẽ được phản ánh ở tất cả các tham chiếu tới bean. **Đây là scope mặc định** nếu không chỉ định scope nào khác.

Hãy tạo entity `Person` để minh họa khái niệm scope:

```java
public class Person {
    private String name;

    // standard constructor, getters and setters
}
```

Sau đó, ta định nghĩa bean với scope singleton bằng annotation `@Scope`:

```java
@Bean
@Scope("singleton")
public Person personSingleton() {
    return new Person();
}
```

Ta cũng có thể dùng hằng số thay cho giá trị String như sau:

```java
@Scope(value = ConfigurableBeanFactory.SCOPE_SINGLETON)
```

Giờ ta viết một test cho thấy hai đối tượng cùng tham chiếu tới một bean sẽ có cùng giá trị, dù chỉ một trong hai thay đổi trạng thái – vì cả hai đều trỏ tới **cùng một instance**:

```java
private static final String NAME = "John Smith";

@Test
public void givenSingletonScope_whenSetName_thenEqualNames() {
    ApplicationContext applicationContext = 
      new ClassPathXmlApplicationContext("scopes.xml");

    Person personSingletonA = (Person) applicationContext.getBean("personSingleton");
    Person personSingletonB = (Person) applicationContext.getBean("personSingleton");

    personSingletonA.setName(NAME);
    Assert.assertEquals(NAME, personSingletonB.getName());

    ((AbstractApplicationContext) applicationContext).close();
}
```

File `scopes.xml` trong ví dụ này cần chứa định nghĩa XML của các bean được dùng:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://www.springframework.org/schema/beans 
    http://www.springframework.org/schema/beans/spring-beans.xsd">

    <bean id="personSingleton" class="org.baeldung.scopes.Person" scope="singleton"/>    
</beans>
```

## 3. Prototype Scope

Bean có scope **prototype** sẽ trả về **một instance khác nhau mỗi lần** được yêu cầu từ container. Nó được định nghĩa bằng cách đặt giá trị `prototype` cho annotation `@Scope` trong định nghĩa bean:

```java
@Bean
@Scope("prototype")
public Person personPrototype() {
    return new Person();
}
```

Ta cũng có thể dùng hằng số giống như với singleton:

```java
@Scope(value = ConfigurableBeanFactory.SCOPE_PROTOTYPE)
```

Giờ ta viết một test tương tự như trên, cho thấy hai đối tượng cùng yêu cầu một tên bean có scope prototype. Chúng sẽ có **trạng thái khác nhau** vì không còn trỏ tới cùng một instance:

```java
private static final String NAME = "John Smith";
private static final String NAME_OTHER = "Anna Jones";

@Test
public void givenPrototypeScope_whenSetNames_thenDifferentNames() {
    ApplicationContext applicationContext = 
      new ClassPathXmlApplicationContext("scopes.xml");

    Person personPrototypeA = (Person) applicationContext.getBean("personPrototype");
    Person personPrototypeB = (Person) applicationContext.getBean("personPrototype");

    personPrototypeA.setName(NAME);
    personPrototypeB.setName(NAME_OTHER);

    Assert.assertEquals(NAME, personPrototypeA.getName());
    Assert.assertEquals(NAME_OTHER, personPrototypeB.getName());

    ((AbstractApplicationContext) applicationContext).close();
}
```

File `scopes.xml` tương tự như ở phần trước, thêm định nghĩa XML cho bean có scope prototype:

```xml
<bean id="personPrototype" class="org.baeldung.scopes.Person" scope="prototype"/>
```

## 4. Các scope dành cho Web (Web Aware Scopes)

Như đã nói, có bốn scope bổ sung chỉ dùng được trong **web-aware application context**. Trên thực tế, ta ít dùng chúng hơn.

- Scope **request** tạo một instance bean cho **một HTTP request**.
- Scope **session** tạo một instance bean cho **một HTTP Session**.
- Scope **application** tạo instance bean cho **vòng đời của một `ServletContext`**.
- Scope **websocket** tạo instance bean cho **một WebSocket session** cụ thể.

Hãy tạo một class dùng để khởi tạo các bean:

```java
public class HelloMessageGenerator {
    private String message;
    
    // standard getter and setter
}
```

### 4.1. Request Scope

Ta định nghĩa bean với scope request bằng annotation `@Scope`:

```java
@Bean
@Scope(value = WebApplicationContext.SCOPE_REQUEST, proxyMode = ScopedProxyMode.TARGET_CLASS)
public HelloMessageGenerator requestScopedBean() {
    return new HelloMessageGenerator();
}
```

Thuộc tính **`proxyMode` là cần thiết** vì tại thời điểm khởi tạo web application context, **chưa có request nào đang hoạt động**. Spring tạo ra một **proxy** để inject như một dependency, và chỉ khởi tạo bean thật (target bean) khi nó được cần đến trong một request.

Ta cũng có thể dùng composed annotation **`@RequestScope`** như một cách viết tắt cho định nghĩa trên:

```java
@Bean
@RequestScope
public HelloMessageGenerator requestScopedBean() {
    return new HelloMessageGenerator();
}
```

Tiếp theo, ta định nghĩa một controller có tham chiếu được inject tới `requestScopedBean`. Ta cần gọi cùng một request hai lần để kiểm tra các scope dành riêng cho web.

Nếu hiển thị message mỗi lần request chạy, ta sẽ thấy giá trị bị **reset về `null`**, dù sau đó nó được thay đổi trong method. Đó là vì **mỗi request nhận một instance bean khác nhau**.

```java
@Controller
public class ScopesController {
    @Resource(name = "requestScopedBean")
    HelloMessageGenerator requestScopedBean;

    @RequestMapping("/scopes/request")
    public String getRequestScopeMessage(final Model model) {
        model.addAttribute("previousMessage", requestScopedBean.getMessage());
        requestScopedBean.setMessage("Good morning!");
        model.addAttribute("currentMessage", requestScopedBean.getMessage());
        return "scopesExample";
    }
}
```

### 4.2. Session Scope

Ta định nghĩa bean với scope session theo cách tương tự:

```java
@Bean
@Scope(value = WebApplicationContext.SCOPE_SESSION, proxyMode = ScopedProxyMode.TARGET_CLASS)
public HelloMessageGenerator sessionScopedBean() {
    return new HelloMessageGenerator();
}
```

Cũng có một composed annotation riêng giúp đơn giản hóa định nghĩa bean:

```java
@Bean
@SessionScope
public HelloMessageGenerator sessionScopedBean() {
    return new HelloMessageGenerator();
}
```

Tiếp theo, ta định nghĩa một controller có tham chiếu tới `sessionScopedBean`. Một lần nữa, ta cần chạy hai request để cho thấy giá trị của field `message` **giữ nguyên trong cùng một session**.

Trong trường hợp này, ở request đầu tiên, giá trị `message` là `null`. Nhưng khi đã được thay đổi, giá trị đó **được giữ lại cho các request sau**, vì cùng một instance bean được trả về trong suốt session.

```java
@Controller
public class ScopesController {
    @Resource(name = "sessionScopedBean")
    HelloMessageGenerator sessionScopedBean;

    @RequestMapping("/scopes/session")
    public String getSessionScopeMessage(final Model model) {
        model.addAttribute("previousMessage", sessionScopedBean.getMessage());
        sessionScopedBean.setMessage("Good afternoon!");
        model.addAttribute("currentMessage", sessionScopedBean.getMessage());
        return "scopesExample";
    }
}
```

### 4.3. Application Scope

Scope **application** tạo instance bean cho vòng đời của một `ServletContext`.

Nó **giống với singleton**, nhưng có **một khác biệt rất quan trọng** về phạm vi của bean.

Khi bean có scope application, **cùng một instance được chia sẻ giữa nhiều ứng dụng servlet chạy trong cùng một `ServletContext`**, trong khi bean singleton chỉ có phạm vi trong **một application context duy nhất**.

Hãy tạo bean với scope application:

```java
@Bean
@Scope(
  value = WebApplicationContext.SCOPE_APPLICATION, proxyMode = ScopedProxyMode.TARGET_CLASS)
public HelloMessageGenerator applicationScopedBean() {
    return new HelloMessageGenerator();
}
```

Tương tự như scope request và session, ta có thể dùng phiên bản ngắn gọn hơn:

```java
@Bean
@ApplicationScope
public HelloMessageGenerator applicationScopedBean() {
    return new HelloMessageGenerator();
}
```

Giờ hãy tạo một controller tham chiếu tới bean này:

```java
@Controller
public class ScopesController {
    @Resource(name = "applicationScopedBean")
    HelloMessageGenerator applicationScopedBean;

    @RequestMapping("/scopes/application")
    public String getApplicationScopeMessage(final Model model) {
        model.addAttribute("previousMessage", applicationScopedBean.getMessage());
        applicationScopedBean.setMessage("Good afternoon!");
        model.addAttribute("currentMessage", applicationScopedBean.getMessage());
        return "scopesExample";
    }
}
```

Trong trường hợp này, một khi đã được gán trong `applicationScopedBean`, giá trị `message` sẽ **được giữ lại cho mọi request, mọi session tiếp theo, và thậm chí cho các ứng dụng servlet khác** truy cập bean này, miễn là chúng chạy trong cùng một `ServletContext`.

### 4.4. WebSocket Scope

Cuối cùng, hãy tạo bean với scope websocket:

```java
@Bean
@Scope(scopeName = "websocket", proxyMode = ScopedProxyMode.TARGET_CLASS)
public HelloMessageGenerator websocketScopedBean() {
    return new HelloMessageGenerator();
}
```

Khi được truy cập lần đầu, bean có scope WebSocket được lưu vào **các attribute của WebSocket session**. Sau đó, cùng một instance bean sẽ được trả về mỗi khi bean đó được truy cập trong suốt WebSocket session.

Có thể nói nó **hoạt động như singleton, nhưng chỉ giới hạn trong một WebSocket session**.

## 5. Kết luận

Trong bài này, chúng ta đã tìm hiểu các bean scope khác nhau mà Spring cung cấp và mục đích sử dụng của từng loại.

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
