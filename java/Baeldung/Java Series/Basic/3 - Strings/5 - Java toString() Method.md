# Method toString() trong Java

> Nguồn: [Java toString() Method – Baeldung](https://www.baeldung.com/java-tostring) (cập nhật lần cuối: 7/4/2025)

## 1. Tổng quan

Mọi lớp trong Java đều là **lớp con của lớp `Object`**, trực tiếp hoặc gián tiếp. Và vì lớp `Object` có method **`toString()`**, ta có thể gọi `toString()` trên **bất kỳ đối tượng nào** để lấy **chuỗi biểu diễn** (string representation) của nó.

Trong bài này, chúng ta sẽ xem hành vi mặc định của `toString()` và học cách thay đổi hành vi đó.

## 2. Hành vi mặc định

Mỗi khi ta **in một tham chiếu đối tượng**, method `toString()` sẽ được gọi ngầm bên trong. Vì vậy, nếu không định nghĩa `toString()` trong lớp của mình, `Object#toString()` sẽ được gọi.

`toString()` của `Object` khá chung chung:

```java
public String toString() {
    return getClass().getName()+"@"+Integer.toHexString(hashCode());
}
```

> 📝 Ghi chú của người dịch: tức là **tên lớp đầy đủ** + `@` + **`hashCode()` ở dạng hệ 16** (xem bài `09 - Guide to hashCode() in Java.md`).
>
> `toString()` được gọi ngầm trong các trường hợp: `System.out.println(obj)`, nối chuỗi `"..." + obj`, `String.valueOf(obj)`. Ở các trường hợp này, nếu `obj` là `null` thì in ra chữ `null` an toàn. Nhưng gọi **tường minh** `obj.toString()` khi `obj` là `null` sẽ ném **`NullPointerException`** (đã chạy).

Để xem cách hoạt động, hãy tạo một đối tượng `Customer` dùng xuyên suốt bài:

```java
public class Customer {
    private String firstName;
    private String lastName;
    // các getter và setter tiêu chuẩn. Không cài đặt toString()
}
```

Giờ nếu in đối tượng `Customer`, `Object#toString()` sẽ được gọi, và kết quả sẽ tương tự:

```
com.baeldung.tostring.Customer@6d06d69c
```

## 3. Override hành vi mặc định

Nhìn kết quả ở trên, ta thấy nó **không cho biết nhiều** về nội dung của đối tượng `Customer`. Thường thì ta không quan tâm tới hashcode của đối tượng, mà quan tâm tới **nội dung các thuộc tính** của nó.

Bằng cách **override** hành vi mặc định của `toString()`, ta có thể làm kết quả trả về **có ý nghĩa hơn**.

Giờ hãy xem vài tình huống khác nhau để biết cách override hành vi mặc định này.

## 4. Kiểu nguyên thủy và String

Đối tượng `Customer` của ta có cả thuộc tính kiểu `String` lẫn kiểu nguyên thủy. Ta cần override `toString()` để có kết quả ý nghĩa hơn:

```java
public class CustomerPrimitiveToString extends Customer {
    private long balance;

    @Override
    public String toString() {
        return "Customer [balance=" + balance + ", getFirstName()=" + getFirstName()
          + ", getLastName()=" + getLastName() + "]";
    }
}
```

Xem kết quả khi gọi `toString()`:

```java
@Test
public void givenPrimitive_whenToString_thenCustomerDetails() {
    CustomerPrimitiveToString customer = new CustomerPrimitiveToString();
    customer.setFirstName("Rajesh");
    customer.setLastName("Bhojwani");
    customer.setBalance(110);
    assertEquals("Customer [balance=110, getFirstName()=Rajesh, getLastName()=Bhojwani]",
      customer.toString());
}
```

> 📝 Ghi chú của người dịch: luôn đặt annotation **`@Override`**. Nếu gõ nhầm tên (ví dụ `tostring()`), trình biên dịch sẽ báo lỗi thay vì âm thầm tạo một method mới không ai gọi.

## 5. Đối tượng Java phức tạp

Giờ xét trường hợp đối tượng `Customer` có thêm thuộc tính `order` kiểu `Order`. Lớp `Order` có cả field kiểu `String` lẫn kiểu nguyên thủy.

Hãy override `toString()` lần nữa:

```java
public class CustomerComplexObjectToString extends Customer {
    private Order order;
    //các setter và getter tiêu chuẩn

    @Override
    public String toString() {
        return "Customer [order=" + order + ", getFirstName()=" + getFirstName()
          + ", getLastName()=" + getLastName() + "]";
    }
}
```

Vì `order` là một đối tượng phức tạp, nếu chỉ in đối tượng `Customer` mà **không override** `toString()` trong lớp `Order`, nó sẽ in `order` dưới dạng `Order@<hashcode>`.

Để sửa, hãy override `toString()` trong `Order` nữa:

```java
public class Order {

    private String orderId;
    private String desc;
    private long value;
    private String status;

    @Override
    public String toString() {
        return "Order [orderId=" + orderId + ", desc=" + desc + ", value=" + value + "]";
    }
}
```

Giờ xem điều gì xảy ra khi gọi `toString()` trên đối tượng `Customer` có chứa thuộc tính `order`:

```java
@Test
public void givenComplex_whenToString_thenCustomerDetails() {
    CustomerComplexObjectToString customer = new CustomerComplexObjectToString();
    // .. thiết lập customer như trước
    Order order = new Order();
    order.setOrderId("A1111");
    order.setDesc("Game");
    order.setStatus("In-Shiping");
    customer.setOrders(order);

    assertEquals("Customer [order=Order [orderId=A1111, desc=Game, value=0], " +
      "getFirstName()=Rajesh, getLastName()=Bhojwani]", customer.toString());
}
```

> 📝 Ghi chú của người dịch:
> - Field tên là `order` (số ít) nhưng test gọi `setOrders(order)`. Theo quy ước getter/setter thì phải là **`setOrder`**. Có lẽ mã nguồn gốc đặt tên setter khác với field; khi tự viết lại, hãy dùng `setOrder`.
> - `toString()` của `Order` **bỏ qua** field `status`, nên `"In-Shiping"` không xuất hiện trong kết quả. Ta được tự chọn field nào đưa vào. Thường nên **bỏ dữ liệu nhạy cảm** (mật khẩu, token…) ra khỏi `toString()`, vì chuỗi này hay bị ghi vào log.

## 6. Mảng đối tượng

Tiếp theo, hãy đổi `Customer` để có một **mảng** `Order`. Nếu chỉ in đối tượng `Customer` mà không xử lý riêng cho `orders`, nó sẽ in `orders` dưới dạng `Order;@<hashcode>`.

> 📝 Ghi chú của người dịch: kết quả thực tế có thêm tiền tố **`[L`**, ví dụ `[Lcom.baeldung.tostring.Order;@2805c96b`. Ở đây `[` nghĩa là "mảng", `L…;` là kiểu đối tượng. Với mảng nguyên thủy thì ra dạng `[I@184cf7cf` (`I` = `int`) (đã chạy). Lý do là **mảng không override `toString()`**, nên dùng bản mặc định của `Object`.

Để sửa, hãy dùng **`Arrays.toString()`** cho field `orders`:

```java
public class CustomerArrayToString extends Customer {
    private Order[] orders;

    @Override
    public String toString() {
        return "Customer [orders=" + Arrays.toString(orders)
          + ", getFirstName()=" + getFirstName()
          + ", getLastName()=" + getLastName() + "]";
    }
}
```

Xem kết quả khi gọi `toString()` ở trên:

```java
@Test
public void givenArray_whenToString_thenCustomerDetails() {
    CustomerArrayToString customer = new CustomerArrayToString();
    // .. thiết lập customer như trước
    // .. thiết lập order như trước
    customer.setOrders(new Order[] { order });

    assertEquals("Customer [orders=[Order [orderId=A1111, desc=Game, value=0]], " +
      "getFirstName()=Rajesh, getLastName()=Bhojwani]", customer.toString());
}
```

> 📝 Ghi chú của người dịch: với **mảng nhiều chiều** (mảng của mảng), dùng **`Arrays.deepToString()`**. `Arrays.toString()` chỉ in được một cấp, các mảng con vẫn ra dạng `[I@...`.

## 7. Lớp bọc, Collection và StringBuffer

Khi một đối tượng được tạo **hoàn toàn từ** các lớp bọc (wrapper), collection hoặc `StringBuffer`, ta **không cần** cài đặt `toString()` riêng cho chúng, vì các đối tượng này **đã override** `toString()` với cách biểu diễn có ý nghĩa:

```java
public class CustomerWrapperCollectionToString extends Customer {
    private Integer score; // đối tượng lớp bọc
    private List<String> orders; // đối tượng Collection
    private StringBuffer fullname; // đối tượng StringBuffer

    @Override
    public String toString() {
        return "Customer [score=" + score + ", orders=" + orders + ", fullname=" + fullname
          + ", getFirstName()=" + getFirstName() + ", getLastName()=" + getLastName() + "]";
    }
}
```

Lại xem kết quả khi gọi `toString()`:

```java
@Test
public void givenWrapperCollectionStrBuffer_whenToString_thenCustomerDetails() {
    CustomerWrapperCollectionToString customer = new CustomerWrapperCollectionToString();
    // .. thiết lập customer như trước
    // .. thiết lập orders như trước
    customer.setOrders(new Order[] { order });

    StringBuffer fullname = new StringBuffer();
    fullname.append(customer.getLastName()+ ", " + customer.getFirstName());

    assertEquals("Customer [score=8, orders=[Book, Pen], fullname=Bhojwani, Rajesh, getFirstName()=Rajesh, "
      + "getLastName()=Bhojwani]", customer.toString());
}
```

> ⚠️ Ghi chú của người dịch: test này trong bài **không khớp** với lớp ở trên, và sẽ không biên dịch/chạy đúng như được viết:
> - `orders` có kiểu `List<String>`, nhưng test lại gọi `setOrders(new Order[] { order })`, sai kiểu. Kết quả mong đợi `orders=[Book, Pen]` cho thấy đáng lẽ phải là `customer.setOrders(List.of("Book", "Pen"))`.
> - Test **không hề gán** `score` (mong đợi `8`), và tạo `fullname` nhưng **không gán** vào `customer` (thiếu `customer.setScore(8)` và `customer.setFullname(fullname)`).
>
> Ý chính của mục vẫn đúng. Đã chạy thử: `List.of("Book", "Pen")` in ra `[Book, Pen]`, `Integer` 8 in ra `8`, `StringBuffer` in ra nội dung `Bhojwani, Rajesh`.

## 8. Kết luận

Trong bài này, chúng ta đã xem cách tự cài đặt method `toString()`.

> 📝 Ghi chú của người dịch: trong thực tế, ít khi phải tự viết `toString()` bằng tay:
> - **IDE** (IntelliJ: `Alt+Insert` → *toString()*) sinh code tự động.
> - **Lombok**: gắn `@ToString` lên lớp.
> - **`record`** (Java 16+) tự sinh `toString()`. Đã chạy: `record Customer(String firstName, String lastName, long balance)` in ra `Customer[firstName=Rajesh, lastName=Bhojwani, balance=110]`.
>
> Ngoài ra, khi in mảng, nhớ dùng `Arrays.toString()` hoặc `Arrays.deepToString()`.
