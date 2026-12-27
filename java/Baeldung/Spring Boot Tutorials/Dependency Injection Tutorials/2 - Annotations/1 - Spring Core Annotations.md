# Các Annotation cốt lõi của Spring (Spring Core Annotations)

> Nguồn: [Baeldung – Spring Core Annotations](https://www.baeldung.com/spring-core-annotations) (tác giả: Attila Fejér, cập nhật lần cuối: 08/01/2024)
>
> Bài này thuộc một series; bài tiếp theo: [Spring Web Annotations](https://www.baeldung.com/spring-mvc-annotations).

## 1. Tổng quan

Ta có thể tận dụng khả năng của **Spring DI engine** thông qua các annotation trong hai package `org.springframework.beans.factory.annotation` và `org.springframework.context.annotation`.

Ta thường gọi chúng là **"Spring core annotations"**, và bài này sẽ điểm qua các annotation đó.

## 2. Các annotation liên quan đến DI

### 2.1. `@Autowired`

Ta dùng `@Autowired` để **đánh dấu một dependency mà Spring sẽ phân giải và inject**. Có thể dùng annotation này với constructor injection, setter injection hoặc field injection.

Constructor injection:

```java
class Car {
    Engine engine;

    @Autowired
    Car(Engine engine) {
        this.engine = engine;
    }
}
```

Setter injection:

```java
class Car {
    Engine engine;

    @Autowired
    void setEngine(Engine engine) {
        this.engine = engine;
    }
}
```

Field injection:

```java
class Car {
    @Autowired
    Engine engine;
}
```

`@Autowired` có một tham số kiểu boolean tên là **`required`**, giá trị mặc định là `true`. Nó điều chỉnh hành vi của Spring khi **không tìm thấy bean phù hợp** để wire: nếu `true` thì ném exception, ngược lại thì không wire gì cả.

Lưu ý: nếu dùng constructor injection, **mọi tham số của constructor đều là bắt buộc**.

**Từ phiên bản 4.3**, ta **không cần gắn `@Autowired` tường minh lên constructor**, trừ khi class khai báo **từ hai constructor trở lên**.

Xem thêm chi tiết trong các bài về [`@Autowired`](https://www.baeldung.com/spring-autowire) và [constructor injection](https://www.baeldung.com/constructor-injection-in-spring) *(bản dịch: `1 - Basics/4 - Constructor Dependency Injection in Spring.md`)*.

### 2.2. `@Bean`

`@Bean` đánh dấu một **factory method** dùng để khởi tạo một Spring bean:

```java
@Bean
Engine engine() {
    return new Engine();
}
```

**Spring gọi các method này khi cần một instance mới** của kiểu trả về.

Bean được tạo ra có **tên trùng với tên factory method**. Nếu muốn đặt tên khác, ta dùng tham số `name` hoặc `value` của annotation này (`value` là alias của `name`):

```java
@Bean("engine")
Engine getEngine() {
    return new Engine();
}
```

Lưu ý: mọi method gắn `@Bean` phải nằm trong class `@Configuration`.

> *(Ghi chú người dịch: nói chính xác thì `@Bean` vẫn dùng được trong class `@Component` thường – gọi là "lite mode" – nhưng khi đó các lời gọi giữa các method `@Bean` không được Spring chặn lại, nên mỗi lần gọi sẽ tạo đối tượng mới. Vì vậy đặt `@Bean` trong class `@Configuration` là cách nên dùng.)*

### 2.3. `@Qualifier`

Ta dùng `@Qualifier` cùng với `@Autowired` để **chỉ rõ bean id hoặc tên bean** muốn dùng trong các tình huống nhập nhằng.

Ví dụ, hai bean sau cùng implement một interface:

```java
class Bike implements Vehicle {}

class Car implements Vehicle {}
```

Nếu Spring cần inject một bean `Vehicle`, nó sẽ tìm thấy **nhiều định nghĩa phù hợp**. Trong trường hợp này, ta chỉ định tên bean tường minh bằng annotation `@Qualifier`.

Dùng constructor injection:

```java
@Autowired
Biker(@Qualifier("bike") Vehicle vehicle) {
    this.vehicle = vehicle;
}
```

Dùng setter injection:

```java
@Autowired
void setVehicle(@Qualifier("bike") Vehicle vehicle) {
    this.vehicle = vehicle;
}
```

Hoặc:

```java
@Autowired
@Qualifier("bike")
void setVehicle(Vehicle vehicle) {
    this.vehicle = vehicle;
}
```

Dùng field injection:

```java
@Autowired
@Qualifier("bike")
Vehicle vehicle;
```

Để biết mô tả chi tiết hơn, hãy đọc [bài viết này](https://www.baeldung.com/spring-qualifier-annotation).

### 2.4. `@Value`

Ta dùng `@Value` để **inject giá trị property vào bean**. Nó tương thích với constructor, setter và field injection.

Constructor injection:

```java
Engine(@Value("8") int cylinderCount) {
    this.cylinderCount = cylinderCount;
}
```

Setter injection:

```java
@Autowired
void setCylinderCount(@Value("8") int cylinderCount) {
    this.cylinderCount = cylinderCount;
}
```

Hoặc:

```java
@Value("8")
void setCylinderCount(int cylinderCount) {
    this.cylinderCount = cylinderCount;
}
```

Field injection:

```java
@Value("8")
int cylinderCount;
```

Tất nhiên, inject các giá trị cố định như vậy thì không mấy hữu ích. Vì thế, ta có thể dùng **chuỗi placeholder** trong `@Value` để lấy các giá trị được định nghĩa ở **nguồn bên ngoài**, ví dụ file `.properties` hoặc `.yaml`.

Giả sử có file `.properties` sau:

```properties
engine.fuelType=petrol
```

Ta inject giá trị của `engine.fuelType` như sau:

```java
@Value("${engine.fuelType}")
String fuelType;
```

Ta thậm chí có thể dùng `@Value` với **SpEL** (Spring Expression Language). Các ví dụ nâng cao hơn có trong [bài viết về `@Value`](https://www.baeldung.com/spring-value-annotation).

### 2.5. `@DependsOn`

Annotation này khiến Spring **khởi tạo các bean khác trước** bean được gắn annotation. Thông thường, hành vi này diễn ra tự động dựa trên các dependency tường minh giữa các bean.

Ta chỉ cần annotation này khi **dependency là ngầm định**, ví dụ: nạp JDBC driver hoặc khởi tạo biến static.

Ta gắn `@DependsOn` lên class phụ thuộc, chỉ định tên các bean mà nó phụ thuộc vào. Tham số `value` của annotation nhận một mảng chứa tên các bean dependency:

```java
@DependsOn("engine")
class Car implements Vehicle {}
```

Ngoài ra, nếu định nghĩa bean bằng `@Bean`, thì factory method nên được gắn `@DependsOn`:

```java
@Bean
@DependsOn("fuel")
Engine engine() {
    return new Engine();
}
```

### 2.6. `@Lazy`

Ta dùng `@Lazy` khi muốn **khởi tạo bean một cách lười (lazily)**. Mặc định, Spring tạo **tất cả singleton bean ngay (eagerly)** lúc khởi động application context.

Tuy nhiên, có những trường hợp ta cần tạo bean **khi nó được yêu cầu**, chứ không phải lúc ứng dụng khởi động.

Annotation này hoạt động khác nhau tùy vào **vị trí đặt nó**. Ta có thể đặt nó trên:

- một **factory method `@Bean`** – để trì hoãn việc gọi method (tức là trì hoãn việc tạo bean)
- một **class `@Configuration`** – mọi method `@Bean` bên trong đều bị ảnh hưởng
- một **class `@Component`** (không phải `@Configuration`) – bean này sẽ được khởi tạo lười
- một **constructor, setter hoặc field `@Autowired`** – để nạp chính dependency đó một cách lười (thông qua proxy)

Annotation này có tham số tên `value`, mặc định là `true`. Nó hữu ích để **ghi đè hành vi mặc định**.

Ví dụ: đánh dấu bean cần nạp ngay khi thiết lập toàn cục là lazy, hoặc cấu hình một số method `@Bean` cụ thể nạp ngay trong một class `@Configuration` được gắn `@Lazy`:

```java
@Configuration
@Lazy
class VehicleFactoryConfig {

    @Bean
    @Lazy(false)
    Engine engine() {
        return new Engine();
    }
}
```

Để đọc thêm, hãy xem [bài viết này](https://www.baeldung.com/spring-lazy-annotation).

### 2.7. `@Lookup`

Một method gắn `@Lookup` báo cho Spring **trả về một instance của kiểu trả về của method** mỗi khi ta gọi nó.

Thông tin chi tiết về annotation này có trong [bài viết này](https://www.baeldung.com/spring-lookup).

### 2.8. `@Primary`

Đôi khi ta cần định nghĩa **nhiều bean cùng kiểu**. Khi đó việc inject sẽ thất bại vì Spring không biết ta cần bean nào.

Ta đã thấy một cách xử lý tình huống này: đánh dấu mọi điểm wiring bằng `@Qualifier` và chỉ định tên bean cần dùng.

Tuy nhiên, phần lớn thời gian ta cần một bean cụ thể và hiếm khi dùng các bean còn lại. Ta có thể dùng `@Primary` để đơn giản hóa trường hợp này: nếu đánh dấu **bean được dùng thường xuyên nhất** bằng `@Primary`, nó sẽ được chọn tại các **điểm inject không có qualifier**:

```java
@Component
@Primary
class Car implements Vehicle {}

@Component
class Bike implements Vehicle {}

@Component
class Driver {
    @Autowired
    Vehicle vehicle;
}

@Component
class Biker {
    @Autowired
    @Qualifier("bike")
    Vehicle vehicle;
}
```

Trong ví dụ trên, `Car` là vehicle chính (primary). Vì vậy, trong class `Driver`, Spring inject một bean `Car`. Tất nhiên, trong bean `Biker`, giá trị của field `vehicle` sẽ là một đối tượng `Bike` vì nó đã được chỉ định qualifier.

### 2.9. `@Scope`

Ta dùng `@Scope` để định nghĩa **scope** của một class `@Component` hoặc một định nghĩa `@Bean`. Nó có thể là `singleton`, `prototype`, `request`, `session`, `globalSession` hoặc một scope tùy chỉnh.

> *(Ghi chú người dịch: scope `globalSession` (dành cho Portlet) đã bị loại bỏ từ Spring 5. Các scope web hiện có là `request`, `session`, `application` và `websocket` – xem `1 - Basics/2 - Quick Guide to Spring Bean Scopes.md`.)*

Ví dụ:

```java
@Component
@Scope("prototype")
class Engine {}
```

## 3. Các annotation cấu hình Context

Ta có thể cấu hình application context bằng các annotation được mô tả trong phần này.

### 3.1. `@Profile`

Nếu muốn Spring **chỉ dùng một class `@Component` hoặc một method `@Bean` khi một profile cụ thể đang active**, ta đánh dấu nó bằng `@Profile`. Tên profile được cấu hình qua tham số `value` của annotation:

```java
@Component
@Profile("sportDay")
class Bike implements Vehicle {}
```

Đọc thêm về profile trong [bài viết này](https://www.baeldung.com/spring-profiles).

### 3.2. `@Import`

Với annotation này, ta có thể dùng các class `@Configuration` cụ thể **mà không cần component scanning**. Ta truyền các class đó qua tham số `value` của `@Import`:

```java
@Import(VehiclePartSupplier.class)
class VehicleFactoryConfig {}
```

### 3.3. `@ImportResource`

Annotation này cho phép **import cấu hình XML**. Ta chỉ định vị trí file XML bằng tham số `locations`, hoặc alias của nó là `value`:

```java
@Configuration
@ImportResource("classpath:/annotations.xml")
class VehicleFactoryConfig {}
```

### 3.4. `@PropertySource`

Với annotation này, ta có thể **khai báo các file property** cho thiết lập của ứng dụng:

```java
@Configuration
@PropertySource("classpath:/annotations.properties")
class VehicleFactoryConfig {}
```

`@PropertySource` tận dụng tính năng **repeating annotations của Java 8**, nghĩa là ta có thể gắn nó lên một class nhiều lần:

```java
@Configuration
@PropertySource("classpath:/annotations.properties")
@PropertySource("classpath:/vehicle-factory.properties")
class VehicleFactoryConfig {}
```

### 3.5. `@PropertySources`

Ta có thể dùng annotation này để chỉ định **nhiều cấu hình `@PropertySource`**:

```java
@Configuration
@PropertySources({ 
    @PropertySource("classpath:/annotations.properties"),
    @PropertySource("classpath:/vehicle-factory.properties")
})
class VehicleFactoryConfig {}
```

Lưu ý: từ Java 8, ta có thể đạt được điều tương tự bằng tính năng repeating annotations như mô tả ở trên.

## 4. Kết luận

Trong bài này, chúng ta đã có cái nhìn tổng quan về các Spring core annotation phổ biến nhất. Chúng ta đã thấy cách cấu hình bean wiring và application context, cũng như cách đánh dấu class cho component scanning.

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
