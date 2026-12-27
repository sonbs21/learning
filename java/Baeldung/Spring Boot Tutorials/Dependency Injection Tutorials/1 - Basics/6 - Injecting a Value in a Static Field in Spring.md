# Inject giá trị vào static field trong Spring

> Nguồn: [Baeldung – Injecting a Value in a Static Field in Spring](https://www.baeldung.com/spring-inject-static-field) (cập nhật lần cuối: 05/11/2025)

## 1. Tổng quan

Trong bài hướng dẫn này, chúng ta sẽ xem cách **inject một giá trị vào static field** bằng Spring.

## 2. Vấn đề

Để bắt đầu, giả sử ta khai báo một property trong file properties:

```properties
name = Inject a value to a static field
```

Sau đó, ta muốn inject giá trị của nó vào một biến instance.

Việc này thường được làm bằng annotation **`@Value`** trên một field instance:

```java
@Value("${name}")
private String name;
```

Vậy nên, có thể ta sẽ muốn dùng `@Value` để inject giá trị vào một **static field**:

```java
@Component
public class StaticPropertyHolder {

    @Value("${name}")
    private static String STATIC_NAME_INJECTED_ON_FIELD;

    public static String getStaticNameInjectedOnField() {
        return STATIC_NAME_INJECTED_ON_FIELD;
    }
}
```

Tuy nhiên, khi áp dụng lên static field, ta sẽ thấy giá trị của nó **vẫn là `null`**:

```java
assertNull(StaticPropertyHolder.getStaticNameInjectedOnField());
```

Đó là vì **Spring không hỗ trợ `@Value` trên static field**.

Tiếp theo, hãy tìm cách dùng annotation `@Value` để inject giá trị vào static field.

## 3. Giải pháp

Trước hết, khai báo một biến `private static` mới cùng getter và setter tương ứng:

```java
private static String STATIC_NAME;

@Value("${name}")
public void setStaticName(String name) {
    STATIC_NAME = name;
}

public static String getStaticName() {
    return STATIC_NAME;
}
```

Như ta thấy, ta **gắn annotation `@Value` lên setter method**.

Lần này, giá trị mong đợi đã được inject:

```java
assertEquals("Inject a value to a static field", StaticPropertyHolder.getStaticName());
```

Spring dùng dependency injection để điền giá trị cụ thể khi gặp annotation `@Value`. Tuy nhiên, thay vì gán giá trị cho biến instance, Spring **truyền nó vào setter** (một method instance, không phải static). Sau đó chính setter này đảm nhận việc gán giá trị cho `STATIC_NAME`.

## 4. Kết luận

Trong bài viết ngắn này, chúng ta đã xem cách inject một giá trị từ file properties vào biến static. Điểm mấu chốt là **dùng `@Value` trên setter method thay vì trên chính static field**.

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
