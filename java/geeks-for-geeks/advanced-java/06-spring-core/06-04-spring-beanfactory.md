# Spring – BeanFactory

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-beanfactory/

Spring `BeanFactory` là container đơn giản nhất trong [Spring framework](06-01-introduction-to-spring-framework.md), quản lý việc tạo và vòng đời của bean bằng dependency injection. Nó nạp các bean definition và dependency của chúng lúc runtime dựa trên configuration metadata. Nó đóng vai trò IoC container cơ bản, còn `ApplicationContext` kế thừa interface `BeanFactory` và bổ sung các tính năng cấp doanh nghiệp.

- Tạo instance, cấu hình và quản lý bean bằng cấu hình XML hoặc dựa trên Java.
- Hỗ trợ nạp bean kiểu lazy, chỉ tạo chúng khi được yêu cầu.
- Không hỗ trợ các tính năng nâng cao như cấu hình dựa trên annotation (khác với `ApplicationContext`).

## Cây phân cấp các class của interface BeanFactory

Cây phân cấp của Spring container và các implementation của nó, cho thấy quan hệ giữa `BeanFactory`, `ApplicationContext` và các class context dựa trên XML và Annotation.

![beanfactory](https://media.geeksforgeeks.org/wp-content/uploads/20260425101359201585/beanfactory.webp)
*Cây phân cấp class của BeanFactory*

## Một số method thường dùng của BeanFactory

Trước khi đi vào phần cài đặt, hãy xem qua một số method của Bean Factory, được trình bày dưới dạng bảng:

| Method | Mô tả |
| --- | --- |
| `containsBean(String name)` | Bean factory này có chứa bean definition hoặc singleton instance được đăng ký từ bên ngoài với tên đã cho không? |
| `getAliases(String name)` | Trả về các alias (bí danh) của tên bean đã cho, nếu có. |
| `getBean(Class<T> requiredType)` | Trả về instance bean khớp duy nhất với kiểu đối tượng đã cho, nếu có. |
| `getBean(Class<T> requiredType, Object... args)` | Trả về một instance của bean chỉ định, có thể dùng chung (shared) hoặc độc lập. |
| `getBean(String name)` | Trả về một instance của bean chỉ định, có thể dùng chung hoặc độc lập. |
| `getBean(String name, Class<T> requiredType)` | Trả về một instance của bean chỉ định, có thể dùng chung hoặc độc lập. |
| `getBean(String name, Object... args)` | Trả về một instance của bean chỉ định, có thể dùng chung hoặc độc lập. |
| `getBeanProvider(Class<T> requiredType)` | Trả về một provider cho bean chỉ định, cho phép lấy instance theo kiểu lazy khi cần, kèm các tùy chọn về tính sẵn có và tính duy nhất. |
| `getBeanProvider(ResolvableType requiredType)` | Trả về một provider cho bean chỉ định, cho phép lấy instance theo kiểu lazy khi cần, kèm các tùy chọn về tính sẵn có và tính duy nhất. |
| `getType(String name)` | Xác định kiểu của bean có tên đã cho. |
| `getType(String name, boolean allowFactoryBeanInit)` | Xác định kiểu của bean có tên đã cho. |
| `isPrototype(String name)` | Bean này có phải prototype không? Tức là `getBean(java.lang.String)` có luôn trả về các instance độc lập không? |
| `isSingleton(String name)` | Bean này có phải singleton dùng chung không? Tức là `getBean(java.lang.String)` có luôn trả về cùng một instance không? |
| `isTypeMatch(String name, Class<?> typeToMatch)` | Kiểm tra bean có tên đã cho có khớp với kiểu chỉ định không. |
| `isTypeMatch(String name, ResolvableType typeToMatch)` | Kiểm tra bean có tên đã cho có khớp với kiểu chỉ định không. |

### Quy trình

- Đầu tiên, tạo một Spring project bằng [Spring Initializr](https://www.geeksforgeeks.org/springboot/spring-initializr/)
- Tạo một class POJO.
- Cấu hình bean `Student` trong file `bean-factory-demo.xml`.
- Sau đó viết class ứng dụng.

### Cấu trúc project

Sau khi tạo tất cả package và class, cấu trúc project trông như sau:

![Folder-Structure](https://media.geeksforgeeks.org/wp-content/uploads/20240318002100/Bean-Factory-Folder-Structure.png)

## Các bước cấu hình Bean Factory trong Spring

Làm theo các bước sau để cấu hình và khởi tạo Spring `BeanFactory` trong ứng dụng.

### Bước 1: Tạo class POJO Student

Định nghĩa class `Student` dưới dạng POJO sẽ được quản lý như một Spring bean.

**Student.java:**

```java
// POJO class
public class Student {

  // Member variables
  private String name;
  private String age;

  // Constructor 1
  public Student() {
  }

  // Constructor 2
  public Student(String name, String age) {
    this.name = name;
    this.age = age;
  }

  // Method inside POJO class
  @Override
  public String toString() {

    // Print student class attributes
    return "Student{" + "name='" + name + '\'' + ", age='" + age + '\'' + '}';
  }
}
```

### Bước 2: Cấu hình bean Student trong file bean-factory-demo.xml

Cấu hình bean `Student` trong file XML để `BeanFactory` biết cách tạo nó.

**Cấu hình bean bằng XML:**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans/"
        xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
        xsi:schemaLocation="http://www.springframework.org/schema/beans/
        https://www.springframework.org/schema/beans/spring-beans.xsd">
    <bean id="student" class="com.gfg.demo.domain.Student">
        <constructor-arg name="name" value="Tina"/>
        <constructor-arg name="age" value="21"/>
    </bean>
</beans>
```

> *Ghi chú của người dịch: namespace chuẩn là `http://www.springframework.org/schema/beans` (không có dấu `/` ở cuối) và `xmlns:xsi` chuẩn là `http://www.w3.org/2001/XMLSchema-instance` (http, không phải https). Nếu để như bài gốc, Spring có thể báo lỗi khi đọc file XML; hãy dùng phần khai báo như ở bài [IoC Container](06-03-spring-ioc-container.md).*

### Bước 3: Viết class main

Nạp `BeanFactory` và lấy bean `Student` từ container.

```java
// Main class
public class DemoApplication 
{
// Main driver method
  public static void main(String[] args) 
  {
    // Creating object in a spring container (Beans)
    BeanFactory factory = new ClassPathXmlApplicationContext("bean-factory-demo.xml");
    Student student = (Student) factory.getBean("student");

    System.out.println(student);
  }
}
```

#### Kết quả:

![Bean-Factory-Output](https://media.geeksforgeeks.org/wp-content/uploads/20240318000702/Bean-Factory-Output.png)

**Giải thích:** kết quả trên console cho thấy bean `Student` đã được `BeanFactory` tạo thành công, và các giá trị của nó (name = Tina, age = 21) được lấy ra và hiển thị đúng.

> **Lưu ý:** class `XmlBeanFactory` đã bị deprecated (không còn khuyến khích dùng).

Hãy hiểu đoạn code trên qua hình minh họa:

![Diagram to understand the flow](https://media.geeksforgeeks.org/wp-content/uploads/20230803004010/Screenshot-2023-08-03-003958.png)

Luồng chương trình như sau:

- Đầu tiên, Bean factory đọc file cấu hình XML và, theo đặc tả được định nghĩa trong đó, tạo bean của POJO student.
- Sau đó tham chiếu `student` yêu cầu đối tượng student từ object factory.
- Cuối cùng, Spring object factory giao Spring bean (student) cho tham chiếu của nó. Lưu ý rằng bean do object factory trả về có kiểu `Object`, nên ta phải ép kiểu (typecast) nó về bean mong muốn.

## So sánh BeanFactory và ApplicationContext

| Đặc điểm | BeanFactory | ApplicationContext |
| --- | --- | --- |
| Định nghĩa | Container cơ bản để quản lý bean | Container nâng cao xây dựng trên BeanFactory |
| Loại interface | Interface gốc | Interface con của BeanFactory |
| Khởi tạo bean | Lazy loading (bean được tạo khi được yêu cầu) | Eager loading (mặc định bean được tạo lúc khởi động) |
| Hiệu năng | Khởi động nhanh hơn, chậm hơn lúc runtime | Khởi động chậm hơn, hiệu năng runtime tốt hơn |
| Dependency Injection | Hỗ trợ | Hỗ trợ |
| Hỗ trợ bean scope | Các scope cơ bản | Hỗ trợ mọi scope + các web scope |
| Xử lý sự kiện | Không hỗ trợ | Hỗ trợ phát và lắng nghe sự kiện |
| Quốc tế hóa (i18n) | Không hỗ trợ | Hỗ trợ |
| Hỗ trợ annotation | Hạn chế | Hỗ trợ đầy đủ (ví dụ: `@Component`, `@Autowired`) |
| Tích hợp AOP | Hạn chế | Hỗ trợ đầy đủ |
| Xử lý tài nguyên | Cơ bản | Xử lý tài nguyên nâng cao |
| Trường hợp sử dụng | Ứng dụng nhẹ, hệ thống nhạy cảm về bộ nhớ | Ứng dụng doanh nghiệp |
| Các implementation thường gặp | `XmlBeanFactory` (Deprecated) | `ClassPathXmlApplicationContext`, `AnnotationConfigApplicationContext`, `WebApplicationContext` |
| Khuyến nghị sử dụng | Hiện nay hiếm khi dùng | Được dùng rộng rãi trong ứng dụng Spring hiện đại |
