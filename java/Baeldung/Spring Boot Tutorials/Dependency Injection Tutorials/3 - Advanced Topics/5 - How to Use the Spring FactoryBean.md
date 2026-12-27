# Cách dùng `FactoryBean` trong Spring

> Nguồn: [Baeldung – How to Use the Spring FactoryBean?](https://www.baeldung.com/spring-factorybean) (cập nhật lần cuối: 08/08/2024)

## 1. Tổng quan

Trong Spring bean container có **hai loại bean**: **bean thông thường (ordinary bean)** và **factory bean**. Spring dùng trực tiếp loại thứ nhất, còn loại thứ hai **có thể tự sinh ra các đối tượng**, và các đối tượng này được framework quản lý.

Nói đơn giản, ta có thể tạo một factory bean bằng cách **implement interface `org.springframework.beans.factory.FactoryBean`**.

## 2. Cơ bản về Factory Bean

### 2.1. Implement một `FactoryBean`

Trước hết hãy xem interface `FactoryBean`:

```java
public interface FactoryBean {
    T getObject() throws Exception;
    Class<?> getObjectType();
    boolean isSingleton();
}
```

> *(Ghi chú người dịch: khai báo thật là generic – `public interface FactoryBean<T>`. Ngoài ra, từ Spring 5.0, `isSingleton()` là **default method** trả về `true`, nên không bắt buộc phải override.)*

Hãy bàn về ba method:

- **`getObject()`** – trả về **đối tượng do factory sinh ra**, và đây là đối tượng sẽ được Spring container sử dụng
- **`getObjectType()`** – trả về **kiểu của đối tượng** mà `FactoryBean` này sinh ra
- **`isSingleton()`** – cho biết đối tượng do `FactoryBean` này sinh ra **có phải singleton hay không**

Giờ hãy implement một `FactoryBean` ví dụ. Ta sẽ implement `ToolFactory`, sinh ra các đối tượng kiểu `Tool`:

```java
public class Tool {

    private int id;

    // standard constructors, getters and setters
}
```

Bản thân `ToolFactory`:

```java
public class ToolFactory implements FactoryBean<Tool> {

    private int factoryId;
    private int toolId;

    @Override
    public Tool getObject() throws Exception {
        return new Tool(toolId);
    }

    @Override
    public Class<?> getObjectType() {
        return Tool.class;
    }

    @Override
    public boolean isSingleton() {
        return false;
    }

    // standard setters and getters
}
```

Như ta thấy, `ToolFactory` là một `FactoryBean`, có thể sinh ra các đối tượng `Tool`.

### 2.2. Dùng `FactoryBean` với cấu hình XML

Giờ hãy xem cách dùng `ToolFactory`.

Ta bắt đầu tạo một tool bằng cấu hình XML – `factorybean-spring-ctx.xml`:

```xml
<beans ...>

    <bean id="tool" class="com.baeldung.factorybean.ToolFactory">
        <property name="factoryId" value="9090"/>
        <property name="toolId" value="1"/>
    </bean>
</beans>
```

Tiếp theo, ta kiểm tra xem đối tượng `Tool` có được inject đúng không:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:factorybean-spring-ctx.xml" })
public class FactoryBeanXmlConfigTest {
    @Autowired
    private Tool tool;

    @Test
    public void testConstructWorkerByXml() {
        assertThat(tool.getId(), equalTo(1));
    }
}
```

Kết quả test cho thấy ta đã inject thành công đối tượng `tool` do `ToolFactory` sinh ra, với các property được cấu hình trong `factorybean-spring-ctx.xml`.

Kết quả test cũng cho thấy **Spring container dùng đối tượng do `FactoryBean` sinh ra**, chứ **không dùng chính `FactoryBean`**, để thực hiện dependency injection.

Dù Spring container dùng **giá trị trả về của `getObject()`** làm bean, ta **vẫn có thể dùng chính `FactoryBean`**.

Để truy cập `FactoryBean`, chỉ cần **thêm ký tự `&` trước tên bean**.

Hãy thử lấy factory bean và property `factoryId` của nó:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:factorybean-spring-ctx.xml" })
public class FactoryBeanXmlConfigTest {

    @Resource(name = "&tool")
    private ToolFactory toolFactory;

    @Test
    public void testConstructWorkerByXml() {
        assertThat(toolFactory.getFactoryId(), equalTo(9090));
    }
}
```

### 2.3. Dùng `FactoryBean` với cấu hình Java

Dùng `FactoryBean` với cấu hình Java hơi khác so với cấu hình XML: ta phải **gọi tường minh method `getObject()`** của `FactoryBean`.

Hãy chuyển ví dụ ở phần trước sang cấu hình Java:

```java
@Configuration
public class FactoryBeanAppConfig {
 
    @Bean(name = "tool")
    public ToolFactory toolFactory() {
        ToolFactory factory = new ToolFactory();
        factory.setFactoryId(7070);
        factory.setToolId(2);
        return factory;
    }

    @Bean
    public Tool tool() throws Exception {
        return toolFactory().getObject();
    }
}
```

Sau đó, ta kiểm tra xem đối tượng `Tool` có được inject đúng không:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = FactoryBeanAppConfig.class)
public class FactoryBeanJavaConfigTest {

    @Autowired
    private Tool tool;
 
    @Resource(name = "&tool")
    private ToolFactory toolFactory;

    @Test
    public void testConstructWorkerByJava() {
        assertThat(tool.getId(), equalTo(2));
        assertThat(toolFactory.getFactoryId(), equalTo(7070));
    }
}
```

Kết quả test cho thấy hiệu quả tương tự như test với cấu hình XML ở trên.

> *(Ghi chú người dịch: theo hiểu biết của người dịch, việc gọi tường minh `getObject()` **không bắt buộc** – chỉ cần method `@Bean` trả về `ToolFactory` là Spring đã tự dùng `getObject()` để tạo bean `Tool`, giống cấu hình XML. Ngoài ra, trong ví dụ trên cả hai method `@Bean` đều mang tên bean `"tool"` (một cái do `name = "tool"`, một cái do tên method). Trên Spring Boot 2.1+, việc **ghi đè bean trùng tên bị tắt mặc định** nên cấu hình này có thể báo lỗi khi khởi động. Nên kiểm tra lại khi chạy thử.)*

## 3. Các cách khởi tạo

Đôi khi ta cần thực hiện một số thao tác **sau khi `FactoryBean` đã được thiết lập** nhưng **trước khi method `getObject()` được gọi**, ví dụ như kiểm tra property.

Ta có thể làm điều này bằng cách **implement interface `InitializingBean`** hoặc dùng annotation **`@PostConstruct`**.

Chi tiết hơn về hai cách này đã được giới thiệu trong một bài viết khác: [Guide To Running Logic on Startup in Spring](https://www.baeldung.com/running-setup-logic-on-startup-in-spring).

## 4. `AbstractFactoryBean`

Spring cung cấp **`AbstractFactoryBean`** như một **class cha dạng template đơn giản** cho các implementation `FactoryBean`. Với class cơ sở này, ta có thể implement factory bean tạo đối tượng singleton hoặc prototype **thuận tiện hơn**.

Hãy implement `SingleToolFactory` và `NonSingleToolFactory` để minh họa cách dùng `AbstractFactoryBean` cho cả kiểu singleton và prototype:

```java
public class SingleToolFactory extends AbstractFactoryBean<Tool> {

    private int factoryId;
    private int toolId;

    @Override
    public Class<?> getObjectType() {
        return Tool.class;
    }

    @Override
    protected Tool createInstance() throws Exception {
        return new Tool(toolId);
    }

    // standard setters and getters
}
```

Và giờ là implementation không phải singleton:

```java
public class NonSingleToolFactory extends AbstractFactoryBean<Tool> {

    private int factoryId;
    private int toolId;

    public NonSingleToolFactory() {
        setSingleton(false);
    }

    @Override
    public Class<?> getObjectType() {
        return Tool.class;
    }

    @Override
    protected Tool createInstance() throws Exception {
        return new Tool(toolId);
    }

    // standard setters and getters
}
```

Cấu hình XML cho các factory bean này:

```xml
<beans ...>

    <bean id="singleTool" class="com.baeldung.factorybean.SingleToolFactory">
        <property name="factoryId" value="3001"/>
        <property name="toolId" value="1"/>
    </bean>

    <bean id="nonSingleTool" class="com.baeldung.factorybean.NonSingleToolFactory">
        <property name="factoryId" value="3002"/>
        <property name="toolId" value="2"/>
    </bean>
</beans>
```

Giờ ta kiểm tra xem các property của đối tượng `Tool` có được inject như mong đợi không:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:factorybean-abstract-spring-ctx.xml" })
public class AbstractFactoryBeanTest {

    @Resource(name = "singleTool")
    private Tool tool1;
 
    @Resource(name = "singleTool")
    private Tool tool2;
 
    @Resource(name = "nonSingleTool")
    private Tool tool3;
 
    @Resource(name = "nonSingleTool")
    private Tool tool4;

    @Test
    public void testSingleToolFactory() {
        assertThat(tool1.getId(), equalTo(1));
        assertTrue(tool1 == tool2);
    }

    @Test
    public void testNonSingleToolFactory() {
        assertThat(tool3.getId(), equalTo(2));
        assertThat(tool4.getId(), equalTo(2));
        assertTrue(tool3 != tool4);
    }
}
```

Như thấy qua các test, **`SingleToolFactory` sinh ra đối tượng singleton**, còn **`NonSingleToolFactory` sinh ra đối tượng prototype**.

Lưu ý rằng **không cần thiết lập property singleton trong `SingleToolFactory`**, vì trong `AbstractFactoryBean`, giá trị mặc định của property singleton là **`true`**.

## 5. Kết luận

Dùng `FactoryBean` có thể là một cách làm tốt để **đóng gói logic khởi tạo phức tạp**, hoặc giúp **cấu hình các đối tượng có nhiều tùy chọn** dễ dàng hơn trong Spring.

Trong bài này, chúng ta đã giới thiệu những điều cơ bản về cách implement `FactoryBean`, cách dùng nó trong cả cấu hình XML lẫn cấu hình Java, cùng một số khía cạnh khác của `FactoryBean`, như khởi tạo `FactoryBean` và `AbstractFactoryBean`.

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
