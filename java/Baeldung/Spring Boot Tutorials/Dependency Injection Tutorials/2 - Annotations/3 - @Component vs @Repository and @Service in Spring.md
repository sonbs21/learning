# `@Component` vs `@Repository` và `@Service` trong Spring

> Nguồn: [Baeldung – @Component vs @Repository and @Service in Spring](https://www.baeldung.com/spring-component-repository-service) (cập nhật lần cuối: 11/05/2024)

## 1. Giới thiệu

Trong bài hướng dẫn ngắn này, chúng ta sẽ tìm hiểu **sự khác nhau giữa các annotation `@Component`, `@Repository` và `@Service`** trong Spring Framework.

Đọc thêm:
- [Guide to Spring @Autowired](https://www.baeldung.com/spring-autowire) – hướng dẫn các cách dùng phổ biến nhất của annotation `@Autowired` và qualifier.
- [The Spring @Qualifier Annotation](https://www.baeldung.com/spring-qualifier-annotation) – đôi khi chỉ `@Autowired` là không đủ để phân biệt các dependency. Có thể wire chính xác hơn bằng `@Qualifier`; `@Primary` cũng có thể giúp ích.

## 2. Các annotation của Spring

Trong hầu hết các ứng dụng thông thường, ta có các **tầng (layer) riêng biệt** như truy cập dữ liệu (data access), trình bày (presentation), service, nghiệp vụ (business), v.v.

Ngoài ra, mỗi tầng có nhiều bean khác nhau. Để **tự động phát hiện** các bean này, Spring dùng các **annotation quét classpath** (classpath scanning annotations).

Sau đó, Spring đăng ký từng bean vào `ApplicationContext`.

Tổng quan nhanh về một vài annotation này:

- **`@Component`** là stereotype **chung** cho bất kỳ component nào do Spring quản lý.
- **`@Service`** dùng cho các class ở **tầng service**.
- **`@Repository`** dùng cho các class ở **tầng persistence** (lưu trữ dữ liệu), đóng vai trò là database repository.

Đã có một bài viết mở rộng về các annotation này *(bản dịch: `2 - Spring @Component Annotation.md`)*, nên ở đây ta sẽ chỉ tập trung vào **sự khác biệt giữa chúng**.

## 3. Khác nhau ở điểm nào?

**Khác biệt chính** giữa các stereotype này là **chúng được dùng để phân loại khác nhau**. Khi gắn annotation cho một class để auto-detection, ta nên dùng stereotype tương ứng.

Giờ hãy đi vào chi tiết từng cái.

### 3.1. `@Component`

Ta có thể dùng `@Component` ở **khắp ứng dụng** để đánh dấu bean là component do Spring quản lý. **Spring chỉ nhận và đăng ký các bean có `@Component`**, và nói chung không tìm kiếm `@Service` hay `@Repository`.

`@Service` và `@Repository` vẫn được đăng ký vào `ApplicationContext` **vì bản thân chúng được gắn `@Component`**:

```java
@Component
public @interface Service {
}
```

```java
@Component
public @interface Repository {
}
```

> *(Ghi chú người dịch: đây là định nghĩa rút gọn. Định nghĩa thật trong Spring còn có `@Target`, `@Retention`, `@Documented` và thuộc tính `value`. Ý chính là: khi quét, Spring tìm `@Component` cả ở dạng **meta-annotation** – tức annotation gắn trên một annotation khác – nên class gắn `@Service` hay `@Repository` cũng được phát hiện.)*

**`@Service` và `@Repository` là các trường hợp đặc biệt của `@Component`**. Về mặt kỹ thuật chúng giống nhau, nhưng ta dùng chúng cho **các mục đích khác nhau**.

### 3.2. `@Repository`

Nhiệm vụ của `@Repository` là **bắt các exception đặc thù của tầng persistence** và **ném lại chúng dưới dạng một trong các unchecked exception thống nhất của Spring**.

Để làm việc này, Spring cung cấp **`PersistenceExceptionTranslationPostProcessor`**, mà ta cần thêm vào application context (**đã có sẵn nếu dùng Spring Boot**):

```xml
<bean class=
  "org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor"/>
```

Bean post processor này sẽ **thêm một advisor vào mọi bean được gắn `@Repository`**.

### 3.3. `@Service`

Ta đánh dấu bean bằng `@Service` để **cho biết chúng chứa business logic** (logic nghiệp vụ). Ngoài việc dùng ở tầng service, annotation này **không có công dụng đặc biệt nào khác**.

## 4. Kết luận

Trong bài này, chúng ta đã tìm hiểu sự khác nhau giữa các annotation `@Component`, `@Repository` và `@Service`. Chúng ta đã xem xét từng annotation riêng lẻ để hiểu phạm vi sử dụng của chúng.

Tóm lại, **luôn nên chọn annotation dựa theo quy ước của tầng** mà class thuộc về.
