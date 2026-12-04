# Sử dụng `depends-on`

> Nguồn: [Using `depends-on`](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-dependson.html) (Spring Framework 7.1.0)

Nếu một bean là dependency của một bean khác, điều đó thường có nghĩa là bean này được gán làm property của bean kia. Thông thường bạn làm việc này bằng [phần tử `<ref/>`](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-properties-detailed.html#beans-ref-element) trong metadata dạng XML hoặc thông qua [autowiring](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-autowire.html).

Tuy nhiên, đôi khi dependency giữa các bean không trực tiếp như vậy. Một ví dụ là khi cần kích hoạt static initializer (khối khởi tạo static) trong một class, chẳng hạn để đăng ký database driver. Thuộc tính `depends-on` hoặc annotation `@DependsOn` có thể ép buộc tường minh một hoặc nhiều bean phải được khởi tạo trước khi bean dùng phần tử này được khởi tạo. Ví dụ sau dùng thuộc tính `depends-on` để thể hiện sự phụ thuộc vào một bean duy nhất:

```xml
<bean id="beanOne" class="ExampleBean" depends-on="manager"/>
<bean id="manager" class="ManagerBean" />
```

Để thể hiện sự phụ thuộc vào nhiều bean, hãy cung cấp một danh sách tên bean làm giá trị của thuộc tính `depends-on` (dấu phẩy, khoảng trắng và dấu chấm phẩy đều là ký tự phân tách hợp lệ):

```xml
<bean id="beanOne" class="ExampleBean" depends-on="manager,accountDao">
	<property name="manager" ref="manager" />
</bean>

<bean id="manager" class="ManagerBean" />
<bean id="accountDao" class="x.y.jdbc.JdbcAccountDao" />
```

> **Ghi chú (Note)**
>
> Thuộc tính `depends-on` có thể chỉ định cả dependency lúc khởi tạo và — chỉ trong trường hợp bean [singleton](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html#beans-factory-scopes-singleton) — một dependency tương ứng lúc hủy (destruction). Các bean phụ thuộc có định nghĩa quan hệ `depends-on` với một bean nhất định sẽ bị hủy trước, trước khi chính bean đó bị hủy. Vì vậy, `depends-on` cũng có thể kiểm soát thứ tự tắt (shutdown).
