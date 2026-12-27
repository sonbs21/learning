# `@Order` trong Spring

> Nguồn: [Baeldung – @Order in Spring](https://www.baeldung.com/spring-order) (cập nhật lần cuối: 11/05/2024)

## 1. Tổng quan

Trong bài hướng dẫn này, chúng ta sẽ tìm hiểu annotation **`@Order`** của Spring. Annotation `@Order` **xác định thứ tự sắp xếp** của một component hoặc bean được gắn annotation.

Nó có một tham số tùy chọn **`value`** quyết định thứ tự của component; giá trị mặc định là **`Ordered.LOWEST_PRECEDENCE`**. Giá trị này đánh dấu rằng component có **mức ưu tiên thấp nhất** trong số tất cả các component có thứ tự.

Tương tự, giá trị **`Ordered.HIGHEST_PRECEDENCE`** có thể được dùng để đặt **mức ưu tiên cao nhất** trong số các component.

> *(Ghi chú người dịch: quy tắc cần nhớ – **giá trị càng nhỏ thì ưu tiên càng cao**. `HIGHEST_PRECEDENCE` = `Integer.MIN_VALUE`, `LOWEST_PRECEDENCE` = `Integer.MAX_VALUE`.)*

## 2. Khi nào dùng `@Order`

**Trước Spring 4.0**, annotation `@Order` chỉ được dùng cho **thứ tự thực thi của AspectJ**. Nghĩa là advice có thứ tự cao nhất sẽ chạy trước.

> *(Ghi chú người dịch: "thứ tự cao nhất" ở đây nghĩa là **mức ưu tiên cao nhất**, tức **giá trị `@Order` nhỏ nhất** – không phải con số lớn nhất.)*

**Từ Spring 4.0**, nó hỗ trợ **sắp xếp thứ tự các component được inject vào một collection**. Kết quả là Spring sẽ inject các bean cùng kiểu được autowire **theo giá trị order** của chúng.

Hãy tìm hiểu qua một ví dụ nhanh.

## 3. Cách dùng `@Order`

Trước hết, hãy thiết lập project với interface và các class liên quan.

### 3.1. Tạo Interface

Hãy tạo interface `Rating` dùng để xác định xếp hạng của một sản phẩm:

```java
public interface Rating {
    int getRating();
}
```

### 3.2. Tạo các Component

Cuối cùng, hãy tạo ba component định nghĩa xếp hạng của một số sản phẩm:

```java
@Component
@Order(1)
public class Excellent implements Rating {

    @Override
    public int getRating() {
        return 1;
    }
}

@Component
@Order(2)
public class Good implements Rating {

    @Override
    public int getRating() {
        return 2;
    }
}

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class Average implements Rating {

    @Override
    public int getRating() {
        return 3;
    }
}
```

Lưu ý rằng class `Average` có **mức ưu tiên thấp nhất** vì giá trị được ghi đè của nó.

## 4. Kiểm thử ví dụ

Đến giờ, ta đã tạo tất cả component và interface cần thiết để kiểm thử annotation `@Order`. Giờ hãy test để xác nhận nó hoạt động như mong đợi:

```java
public class RatingRetrieverUnitTest { 
    
    @Autowired
    private List<Rating> ratings;
    
    @Test
    public void givenOrder_whenInjected_thenByOrderValue() {
        assertThat(ratings.get(0).getRating(), is(equalTo(1)));
        assertThat(ratings.get(1).getRating(), is(equalTo(2)));
        assertThat(ratings.get(2).getRating(), is(equalTo(3)));
    }
}
```

> *(Ghi chú người dịch: đoạn test được rút gọn – để `@Autowired` hoạt động, class test cần chạy trong Spring context, ví dụ gắn `@SpringBootTest` hoặc `@ExtendWith(SpringExtension.class)` + `@ContextConfiguration(...)`.)*

## 5. Kết luận

Trong bài viết ngắn này, chúng ta đã tìm hiểu annotation `@Order`. `@Order` được áp dụng trong nhiều tình huống – ở những nơi **thứ tự của các component được autowire là quan trọng**. Một ví dụ là các **request filter** của Spring.

Vì ảnh hưởng của nó đến thứ tự ưu tiên khi inject, có thể ta sẽ nghĩ nó cũng ảnh hưởng đến **thứ tự khởi động của singleton**. Nhưng ngược lại, **thứ tự khởi động singleton được quyết định bởi quan hệ phụ thuộc và khai báo `@DependsOn`** – không phải `@Order`.

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
