# Kế thừa Bean Definition (Bean Definition Inheritance)

> Nguồn: [Bean Definition Inheritance](https://docs.spring.io/spring-framework/reference/core/beans/child-bean-definitions.html) (Spring Framework 7.1.0)

Một bean definition có thể chứa rất nhiều thông tin cấu hình, bao gồm tham số constructor, giá trị property và các thông tin đặc thù của container, chẳng hạn method khởi tạo, tên static factory method, v.v. Một bean definition con (child) kế thừa dữ liệu cấu hình từ một definition cha (parent). Definition con có thể ghi đè một số giá trị hoặc thêm giá trị khác khi cần. Dùng bean definition cha và con có thể tiết kiệm rất nhiều công gõ. Thực chất, đây là một dạng template (khuôn mẫu).

Nếu bạn làm việc với interface `ApplicationContext` bằng code, các bean definition con được biểu diễn bởi class `ChildBeanDefinition`. Hầu hết người dùng không làm việc với chúng ở cấp độ này. Thay vào đó, họ cấu hình bean definition theo cách khai báo trong một class như `ClassPathXmlApplicationContext`. Khi dùng configuration metadata dạng XML, bạn có thể chỉ ra một bean definition con bằng thuộc tính `parent`, với giá trị là bean cha. Ví dụ sau cho thấy cách làm:

```xml
<bean id="inheritedTestBean" abstract="true"
		class="org.springframework.beans.TestBean">
	<property name="name" value="parent"/>
	<property name="age" value="1"/>
</bean>

<bean id="inheritsWithDifferentClass"
		class="org.springframework.beans.DerivedTestBean"
		parent="inheritedTestBean" init-method="initialize">  (1)
	<property name="name" value="override"/>
	<!-- the age property value of 1 will be inherited from parent -->
</bean>
```

1. Chú ý thuộc tính `parent`.

Một bean definition con dùng bean class của definition cha nếu không chỉ định class nào, nhưng cũng có thể ghi đè nó. Trong trường hợp sau, bean class con phải tương thích với cha (tức là nó phải chấp nhận các giá trị property của cha).

Một bean definition con kế thừa scope, giá trị tham số constructor, giá trị property và các method override từ cha, với tùy chọn thêm giá trị mới. Mọi thiết lập scope, method khởi tạo, destroy method hoặc `static` factory method mà bạn chỉ định đều ghi đè thiết lập tương ứng của cha.

Các thiết lập còn lại luôn được lấy từ definition con: depends on, autowire mode, dependency check, singleton và lazy init.

Ví dụ trên đánh dấu tường minh bean definition cha là abstract bằng thuộc tính `abstract`. Nếu definition cha không chỉ định class, việc đánh dấu tường minh bean definition cha là `abstract` là bắt buộc, như ví dụ sau:

```xml
<bean id="inheritedTestBeanWithoutClass" abstract="true">
	<property name="name" value="parent"/>
	<property name="age" value="1"/>
</bean>

<bean id="inheritsWithClass" class="org.springframework.beans.DerivedTestBean"
		parent="inheritedTestBeanWithoutClass" init-method="initialize">
	<property name="name" value="override"/>
	<!-- age will inherit the value of 1 from the parent bean definition-->
</bean>
```

Bean cha không thể tự khởi tạo riêng vì nó chưa hoàn chỉnh, và nó cũng được đánh dấu tường minh là `abstract`. Khi một definition là `abstract`, nó chỉ dùng được như một bean definition template thuần túy, đóng vai trò definition cha cho các definition con. Cố dùng riêng một bean cha `abstract` như vậy — bằng cách tham chiếu tới nó như một ref property của bean khác hoặc gọi tường minh `getBean()` với ID của bean cha — sẽ trả về lỗi. Tương tự, method nội bộ `preInstantiateSingletons()` của container bỏ qua các bean definition được định nghĩa là abstract.

> **Ghi chú (Note)**
>
> Mặc định, `ApplicationContext` khởi tạo trước tất cả các singleton. Vì vậy, điều quan trọng (ít nhất là với singleton bean) là nếu bạn có một bean definition (cha) mà bạn chỉ định dùng làm template, và definition này có chỉ định class, bạn phải đảm bảo đặt thuộc tính abstract thành true, nếu không application context sẽ thực sự (cố gắng) khởi tạo trước bean `abstract` đó.
