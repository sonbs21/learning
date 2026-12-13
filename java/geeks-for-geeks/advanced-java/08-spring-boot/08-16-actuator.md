# Spring Boot – Actuator

> Nguồn: https://www.geeksforgeeks.org/java/spring-boot-actuator/

Giám sát và quản lý ứng dụng trong production là điều thiết yếu để đảm bảo ổn định và hiệu năng. [Spring Boot](08-20-spring-boot-complete-tutorial.md) Actuator cung cấp sẵn các tính năng để theo dõi sức khỏe, số liệu (metrics) và trạng thái nội bộ của ứng dụng thông qua các endpoint dễ dùng.

- Cung cấp các endpoint sẵn sàng cho production (như `/actuator/health`) để kiểm tra trạng thái ứng dụng
- Hỗ trợ giám sát qua HTTP endpoint và tích hợp JMX
- Giúp theo dõi metrics, hiệu năng và hành vi hệ thống để quản lý tốt hơn

![Spring-Boot-Starter-Actuator_](https://media.geeksforgeeks.org/wp-content/uploads/20250318160722633679/Spring-Boot-Starter-Actuator_.webp)
*Spring Boot Starter Actuator*

### Ưu điểm của ứng dụng dùng Actuator

- Tăng sự hài lòng của khách hàng.
- Giảm thời gian ngừng hoạt động (downtime).
- Tăng năng suất.
- Cải thiện quản lý an ninh mạng.
- Tăng tỷ lệ chuyển đổi.

## 1. Cấu hình Actuator

Để dùng hibernate validator, các cấu hình này là cần thiết trong project Spring Boot của bạn.

> *Ghi chú của người dịch: câu trên trong bài gốc bị chép nhầm từ bài khác — ở đây là cấu hình để dùng Actuator, không liên quan tới Hibernate Validator.*

### 1.1 Thêm dependency Actuator

Để dùng "Actuator", thêm dependency sau vào file cài đặt project của ứng dụng.

**Với Maven (pom.xml):**

```xml
<dependencies>
 <dependency>
 <groupId>org.springframework.boot</groupId>
 <artifactId>spring-boot-starter-actuator</artifactId>
 </dependency>
</dependencies>
```

**Với Gradle (build.gradle):**

```groovy
dependencies {
 implementation 'org.springframework.boot:spring-boot-starter-actuator'
}
```

### 1.2 Cấu hình Actuator trong application.properties

Actuator cung cấp nhiều tùy chọn cấu hình để tùy chỉnh hành vi của nó. Dưới đây là một số cấu hình thường gặp:

- Ta cũng có thể đổi endpoint mặc định bằng cách thêm dòng sau vào file `application.properties`.

```properties
management.endpoints.web.base-path=/details
```

- **Bao gồm ID/endpoint**

Mặc định, mọi ID đều được đặt là false trừ `health`. Để bao gồm một ID, dùng thuộc tính sau trong file `application.properties`.

```properties
management.endpoint.<id>.enabled
```

Ví dụ -> `management.endpoint.metrics.enabled=true`

- Liệt kê mọi ID muốn bao gồm, phân cách bằng dấu phẩy.

```properties
management.endpoints.web.exposure.include=metrics,info
```

- Chỉ bao gồm các ID `metrics` và `info`, loại trừ mọi ID khác (kể cả `health`).

Để thêm/bao gồm thông tin của mọi ID về ứng dụng, ta có thể làm trong file `application.properties` bằng cách đơn giản thêm dòng sau

```properties
management.endpoints.web.exposure.include=*
```

- **Loại trừ ID/endpoint**

Để loại trừ một ID hoặc endpoint, dùng thuộc tính sau và liệt kê các ID tương ứng, phân cách bằng dấu phẩy, trong file `application.properties`.

```properties
management.endpoints.web.exposure.exclude
```

Ví dụ -> `management.endpoints.web.exposure.exclude=info`

> *Ghi chú của người dịch: trong Spring Boot 2.x/3.x, phần lớn endpoint mặc định đã được bật (enabled), nhưng qua HTTP chỉ có `health` được công khai (exposed). Thứ bạn thường cần chỉnh là `management.endpoints.web.exposure.include`, không phải `enabled`. Từ Spring Boot 3.4, `management.endpoint.<id>.enabled` được thay bằng `management.endpoint.<id>.access`.*

**Cấu trúc thư mục project:**

Hình dưới đây cho thấy project của bạn phải trông như thế nào:

![FolderStructure](https://media.geeksforgeeks.org/wp-content/uploads/20250428171954483011/FolderStructure.jpg)
*Cấu trúc thư mục*

## 2. Cài đặt project

### 2.1 Class Entity

`UserEntity.java` (class entity biểu diễn dữ liệu model) được giải thích dưới đây:

- Class này đóng vai trò một Java bean đơn giản, các thuộc tính của nó được method `get()` của REST API trả về dưới dạng response JSON.
- Thư viện Lombok được dùng để tự động sinh các method GETTER/SETTER nhờ annotation `@Data`.
- Annotation `@RequiredArgsConstructor` dùng để sinh constructor không tham số; nếu có trường `final` hoặc `@NonNull` thì constructor có các tham số tương ứng được tạo ra.
- Để thêm thư viện Lombok vào ứng dụng, thêm dependency tương ứng vào file build của project.
- Annotation `@Component` được dùng để bean này tự động được đăng ký vào application context của Spring.

**Cài đặt:**

```java
package gfg;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@Data
@RequiredArgsConstructor
public class UserEntity {
    String id = "1";
    String name = "Darshan.G.Pawar";
    String userName = "@drash";
    String email = "drash@geek";
    String pincode = "422-009";
}
```

### 2.2 Controller

`RESTfulController.java` (một REST API controller) để định nghĩa API và kiểm thử chương trình.

Method `get()` của controller này dùng bean `UserEntity` để trả về response JSON. Bean `UserEntity` được lấy về qua annotation `@Autowired`, vì nó đã được đăng ký trong application context của Spring.

```java
package gfg;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/get")
public class RESTfulController {

    @Autowired
    UserEntity entity;
  
    @GetMapping("/data") 
      public UserEntity getEntity(){
        return entity;
    }
}
```

## 3. Kiểm thử các API của Actuator

### 3.1 API của Controller

Ở đây dùng extension JSON Formatter của Chrome để tự động phân tích body JSON. Ngoài ra, nó sẽ cần khi làm việc với "Actuator".

![ControllerAPI](https://media.geeksforgeeks.org/wp-content/uploads/20250428172017482198/ControllerAPI.jpg)

### 3.2 Làm việc với các API của Spring Boot Actuator

Để truy cập dịch vụ "Actuator", bạn sẽ dùng HTTP endpoint vì làm việc với nó thuận tiện.

#### 3.2.1 /actuator

Rất đơn giản, chỉ cần gọi endpoint mặc định `/actuator`, đảm bảo ứng dụng đang chạy.

**Ví dụ:**

![ActuatorAPI](https://media.geeksforgeeks.org/wp-content/uploads/20250428172051397052/ActuatorAPI.jpg)

Ta cũng có thể đổi endpoint mặc định bằng cách thêm dòng sau vào file `application.properties`.

```properties
management.endpoints.web.base-path=/details
```

![ActuatorAPI](https://media.geeksforgeeks.org/wp-content/uploads/20250428172425376652/ActuatorAPI.jpg)

#### 3.2.2 /actuator/health

Ta có thể nhấn vào các link ở trên để xem thông tin tương ứng. Ngoài ra, ta có thể kích hoạt các Actuator ID khác và dùng chúng sau `/actuator` để xem thêm thông tin. Ví dụ, ID `health` được kích hoạt mặc định. Do đó ta có thể nhấn vào link trong hình hoặc dùng trực tiếp `http://localhost:8080/actuator/health`.

![healthAPI](https://media.geeksforgeeks.org/wp-content/uploads/20260309104142295424/healthAPI.jpg)

`UP` nghĩa là sức khỏe của ứng dụng tốt.

## Các endpoint Actuator thường dùng

Có tổng cộng 25 ID, trong đó những ID thường dùng được liệt kê dưới đây:

| Endpoint ID | Mô tả |
| --- | --- |
| beans | Hiển thị danh sách đầy đủ mọi Spring bean trong ứng dụng. |
| caches | Cung cấp các cache hiện có. |
| conditions | Hiển thị các điều kiện đã được đánh giá trên các class cấu hình và auto-configuration. |
| health | Hiển thị thông tin sức khỏe ứng dụng. |
| httptrace | Hiển thị thông tin HTTP trace (100 request gần nhất). |
| loggers | Hiển thị và sửa cấu hình của các logger trong ứng dụng. |
| mappings | Hiển thị danh sách tổng hợp mọi đường dẫn `@RequestMapping`. |
| sessions | Lấy và xóa session người dùng (cần Spring Session). |
| threaddump | Thực hiện thread dump. |

> *Ghi chú của người dịch: từ Spring Boot 3, endpoint `httptrace` được đổi tên thành `httpexchanges` và chỉ hoạt động khi có bean `HttpExchangeRepository`.*

#### 3.2.3 /actuator/beans

![Actuatorbean](https://media.geeksforgeeks.org/wp-content/uploads/20250428172715277773/Actuatorbean.jpg)

#### 3.2.4 /actuator/mappings

![ActuartorMapping](https://media.geeksforgeeks.org/wp-content/uploads/20250428172822337345/ActuartorMapping.jpg)

### Bao gồm ID/endpoint

Mặc định, mọi ID đều được đặt là false trừ `health`. Để bao gồm một ID, dùng thuộc tính sau trong file `application.properties`.

```properties
management.endpoint.<id>.enabled
```

Ví dụ -> `management.endpoint.metrics.enabled=true`

HOẶC, ta có thể liệt kê mọi ID muốn bao gồm, phân cách bằng dấu phẩy.

```properties
management.endpoints.web.exposure.include=metrics,info
```

Dòng này sẽ chỉ bao gồm các ID `metrics` và `info`, loại trừ mọi ID khác (kể cả `health`). Để thêm/bao gồm thông tin của mọi ID về ứng dụng, ta có thể làm trong file `application.properties` bằng cách đơn giản thêm dòng sau

```properties
management.endpoints.web.exposure.include=*
```

**Kết quả:**

![Output](https://media.geeksforgeeks.org/wp-content/uploads/20250428172934833436/Output.jpg)

### Loại trừ ID/endpoint

Để loại trừ một ID hoặc endpoint, dùng thuộc tính sau và liệt kê các ID tương ứng, phân cách bằng dấu phẩy, trong file `application.properties`.

```properties
management.endpoints.web.exposure.exclude
```

Ví dụ -> `management.endpoints.web.exposure.exclude=info`

Dùng `*` thay cho ID trong thuộc tính để loại trừ mọi ID hoặc endpoint.

> **Lưu ý:**
>
> 1. Trước khi đặt `management.endpoints.web.exposure.include`, hãy đảm bảo các actuator được công khai không chứa thông tin nhạy cảm.
> 2. Chúng nên được bảo vệ bằng cách đặt sau firewall hoặc được bảo mật bằng thứ như Spring Security.
