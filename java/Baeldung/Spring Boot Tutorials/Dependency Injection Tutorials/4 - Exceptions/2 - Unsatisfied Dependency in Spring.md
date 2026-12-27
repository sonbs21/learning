# Unsatisfied Dependency trong Spring

> Nguồn: [Baeldung – Unsatisfied Dependency in Spring](https://www.baeldung.com/spring-unsatisfied-dependency) (cập nhật lần cuối: 11/05/2024)

## 1. Tổng quan

Trong bài hướng dẫn ngắn này, chúng ta sẽ giải thích **`UnsatisfiedDependencyException`** của Spring: nguyên nhân gây ra nó và cách tránh.

## 2. Nguyên nhân của `UnsatisfiedDependencyException`

Đúng như tên gọi, `UnsatisfiedDependencyException` bị ném ra khi **một dependency của bean hoặc property không được đáp ứng** (unsatisfied).

Điều này có thể xảy ra khi ứng dụng Spring cố wire một bean nhưng **không thể phân giải được một trong các dependency bắt buộc**.

## 3. Ứng dụng ví dụ

Giả sử ta có class service `PurchaseDeptService`, phụ thuộc vào `InventoryRepository`:

```java
@Service
public class PurchaseDeptService {
    public PurchaseDeptService(InventoryRepository repository) {
        this.repository = repository;
    }
}
```

> *(Ghi chú người dịch: đoạn code được rút gọn – class thật cần khai báo field `private final InventoryRepository repository;`.)*

```java
public interface InventoryRepository {
}
```

```java
@Repository
public class ShoeRepository implements InventoryRepository {
}
```

```java
@SpringBootApplication
public class SpringDependenciesExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringDependenciesExampleApplication.class, args);
    }
}
```

Tạm thời, ta giả sử tất cả các class này nằm trong cùng một package tên là `com.baeldung.dependency.exception.app`.

Khi chạy ứng dụng Spring Boot này, mọi thứ hoạt động bình thường.

Hãy xem ta có thể gặp những vấn đề gì nếu **bỏ sót một bước cấu hình**.

## 4. Thiếu annotation Component

Giờ hãy bỏ annotation `@Repository` khỏi class `ShoeRepository`:

```java
public class ShoeRepository implements InventoryRepository {
}
```

Khi khởi động lại ứng dụng, ta sẽ thấy thông báo lỗi sau:

```text
UnsatisfiedDependencyException: Error creating bean with name 'purchaseDeptService': Unsatisfied dependency expressed through constructor parameter 0
```

Spring **không được chỉ dẫn** để tạo bean `ShoeRepository` và thêm nó vào application context, nên nó không thể inject bean này và ném exception.

**Thêm lại annotation `@Repository`** lên `ShoeRepository` sẽ giải quyết vấn đề.

## 5. Package không được quét

Giờ hãy chuyển `ShoeRepository` (cùng với `InventoryRepository`) sang một package riêng tên là `com.baeldung.dependency.exception.repository`.

Một lần nữa, khi chạy ứng dụng, nó lại ném `UnsatisfiedDependencyException`.

> *(Ghi chú người dịch: lý do là `@SpringBootApplication` mặc định chỉ quét package chứa nó – `...exception.app` – và các package con. Package `...exception.repository` là package "anh em", không phải package con, nên không được quét. Xem `1 - Basics/3 - Spring Component Scanning.md`.)*

Để giải quyết, ta có thể **cấu hình quét package ở package cha** và đảm bảo mọi class liên quan đều được bao gồm:

```java
@SpringBootApplication
@ComponentScan(basePackages = {"com.baeldung.dependency.exception"})
public class SpringDependenciesExampleApplication {
    public static void main(String[] args) {
        SpringApplication.run(SpringDependenciesExampleApplication.class, args);
    }
}
```

## 6. Không phân giải được dependency duy nhất (Non-unique)

Giả sử ta thêm một implementation khác của `InventoryRepository` — `DressRepository`:

```java
@Repository
public class DressRepository implements InventoryRepository {
}
```

Giờ khi chạy ứng dụng, nó lại một lần nữa ném `UnsatisfiedDependencyException`.

Tuy nhiên, lần này tình huống khác. Lý do là **dependency không thể được phân giải khi có nhiều hơn một bean thỏa mãn nó**.

Để giải quyết, ta có thể thêm **`@Qualifier`** để phân biệt các repository:

```java
@Qualifier("dresses")
@Repository
public class DressRepository implements InventoryRepository {
}
```

```java
@Qualifier("shoes")
@Repository
public class ShoeRepository implements InventoryRepository {
}
```

Ngoài ra, ta phải thêm qualifier vào dependency trong constructor của `PurchaseDeptService`:

```java
public PurchaseDeptService(@Qualifier("dresses") InventoryRepository repository) {
    this.repository = repository;
}
```

Điều này khiến `DressRepository` trở thành **lựa chọn hợp lệ duy nhất**, và Spring sẽ inject nó vào `PurchaseDeptService`.

> *(Ghi chú người dịch: một cách khác là gắn **`@Primary`** lên repository dùng mặc định – xem `2 - Annotations/6 - Spring @Primary Annotation.md`.)*

## 7. Kết luận

Trong bài này, chúng ta đã xem một số trường hợp phổ biến nhất gặp phải `UnsatisfiedDependencyException`, và học cách giải quyết các vấn đề đó.

Chúng tôi cũng có một bài hướng dẫn tổng quát hơn về [Spring `BeanCreationException`](https://www.baeldung.com/spring-beancreationexception).

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
