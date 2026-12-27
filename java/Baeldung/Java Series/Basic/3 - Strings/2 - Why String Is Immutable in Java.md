# Vì sao String bất biến trong Java?

> Nguồn: [Why String Is Immutable in Java? – Baeldung](https://www.baeldung.com/java-string-immutable) (cập nhật lần cuối: 8/1/2024)

## 1. Giới thiệu

Trong Java, `String` là **bất biến** (immutable). Một câu hỏi rất hay gặp trong phỏng vấn là: *"Vì sao String được thiết kế bất biến trong Java?"*

James Gosling, cha đẻ của Java, từng được hỏi trong một cuộc phỏng vấn rằng khi nào nên dùng đối tượng bất biến. Ông trả lời: "I would use an immutable whenever I can." (Tôi sẽ dùng đối tượng bất biến bất cứ khi nào có thể.)

Ông còn củng cố lập luận bằng các tính năng mà tính bất biến mang lại, như **caching**, **bảo mật**, **dễ tái sử dụng mà không cần sao chép**, v.v.

Trong bài này, chúng ta sẽ tìm hiểu kỹ hơn vì sao các nhà thiết kế ngôn ngữ Java quyết định giữ `String` bất biến.

## 2. Đối tượng bất biến là gì?

**Đối tượng bất biến** là đối tượng có trạng thái bên trong không đổi sau khi đã được tạo ra hoàn chỉnh. Điều này nghĩa là một khi đối tượng đã được gán cho một biến, ta không thể cập nhật tham chiếu, cũng không thể thay đổi trạng thái bên trong của nó bằng bất kỳ cách nào.

Có một bài riêng bàn chi tiết về đối tượng bất biến: *Immutable Objects in Java* (đã dịch ở file `12 - Immutable Objects in Java.md`).

> ⚠️ Ghi chú của người dịch: vế "không thể cập nhật tham chiếu" là **không chính xác** và mâu thuẫn với bài 12. Bất biến là thuộc tính của **đối tượng**, không phải của **biến**. Biến `String` vẫn **gán lại được** bình thường (trừ khi khai báo `final`):
>
> ```java
> String s = "a";
> s = "b";   // hợp lệ: biến s trỏ sang đối tượng khác
>            // đối tượng "a" không hề bị sửa
> ```

## 3. Vì sao String bất biến trong Java?

Các lợi ích chính của việc giữ lớp này bất biến là **caching**, **bảo mật**, **đồng bộ hóa** (an toàn đa luồng) và **hiệu năng**.

Hãy xem từng điểm hoạt động như thế nào.

### 3.1. Giới thiệu String Pool

`String` là cấu trúc dữ liệu được dùng **nhiều nhất**. Việc cache các **String literal** và tái sử dụng chúng giúp tiết kiệm rất nhiều bộ nhớ heap, vì các biến `String` khác nhau có thể cùng trỏ tới **một đối tượng** trong **String pool**. **String intern pool** sinh ra chính là để phục vụ mục đích này.

**Java String Pool** là vùng nhớ đặc biệt nơi JVM lưu các chuỗi. Vì `String` bất biến, JVM tối ưu lượng bộ nhớ cấp phát bằng cách chỉ lưu **một bản duy nhất** cho mỗi chuỗi literal trong pool. Quá trình này gọi là **interning**:

```java
String s1 = "Hello World";
String s2 = "Hello World";

assertThat(s1 == s2).isTrue();
```

Nhờ có String pool, trong ví dụ trên **hai biến khác nhau trỏ tới cùng một đối tượng `String`** trong pool, nhờ đó tiết kiệm tài nguyên bộ nhớ quan trọng.

Có một bài riêng về Java String Pool, bạn có thể đọc thêm để biết chi tiết.

> 📝 Ghi chú của người dịch: **vì sao pool cần bất biến?** Nếu `String` sửa được, đoạn `s1.setCharAt(0, 'J')` (giả sử có method này) sẽ làm **`s2` đổi theo**, vì cả hai trỏ cùng một đối tượng, dù code không hề đụng tới `s2`. Bất biến chính là điều kiện để chia sẻ đối tượng an toàn như vậy.
>
> Kiểm chứng thêm (đã chạy trên JDK 21):
>
> ```java
> String s1 = "Hello World";
> String w  = "World";
> String s3 = "Hello " + w;           // tạo lúc chạy
>
> s1 == "Hello World"                  // true  (cùng literal trong pool)
> s3 == s1                             // false (s3 KHÔNG nằm trong pool)
> s3.equals(s1)                        // true  (cùng nội dung)
> s3.intern() == s1                    // true  (intern() trả về bản trong pool)
> new String("Hello World") == s1      // false (new luôn tạo đối tượng mới)
> ```
>
> Bài học: **so sánh nội dung chuỗi luôn dùng `equals()`, không dùng `==`**.

### 3.2. Bảo mật

`String` được dùng rộng rãi trong ứng dụng Java để lưu các thông tin nhạy cảm như tên đăng nhập, mật khẩu, URL kết nối, kết nối mạng, v.v. Nó cũng được **class loader** của JVM dùng rất nhiều khi nạp lớp.

Vì vậy, bảo mật lớp `String` là điều **then chốt** cho bảo mật của toàn bộ ứng dụng nói chung. Ví dụ, xem đoạn code đơn giản sau:

```java
void criticalMethod(String userName) {
    // thực hiện kiểm tra bảo mật
    if (!isAlphaNumeric(userName)) {
        throw new SecurityException();
    }

    // làm vài việc phụ
    initializeDatabase();

    // tác vụ quan trọng
    connection.executeUpdate("UPDATE Customers SET Status = 'Active' " +
      " WHERE UserName = '" + userName + "'");
}
```

Trong đoạn code trên, giả sử ta nhận một đối tượng `String` từ một **nguồn không đáng tin**. Ban đầu ta thực hiện mọi kiểm tra bảo mật cần thiết để xác nhận chuỗi chỉ gồm chữ và số, sau đó làm thêm vài thao tác khác.

Hãy nhớ rằng method gọi từ nguồn không đáng tin kia **vẫn giữ tham chiếu** tới đối tượng `userName` này.

Nếu `String` có thể thay đổi, thì tới lúc thực thi câu lệnh update, ta **không thể chắc** chuỗi nhận được vẫn an toàn, dù đã kiểm tra bảo mật. Method gọi không đáng tin vẫn giữ tham chiếu và có thể **sửa chuỗi giữa các lần kiểm tra**, khiến câu truy vấn dễ bị **SQL injection**. Như vậy, `String` có thể thay đổi sẽ làm bảo mật suy giảm theo thời gian.

Cũng có thể xảy ra trường hợp `userName` được một **luồng khác** nhìn thấy, và luồng đó đổi giá trị của nó sau khi đã kiểm tra.

Nói chung, tính bất biến giúp ích trong trường hợp này, vì làm việc với code nhạy cảm sẽ dễ hơn khi giá trị không đổi: có **ít khả năng các thao tác đan xen nhau** làm ảnh hưởng tới kết quả.

> 📝 Ghi chú của người dịch:
> - Ví dụ trên chỉ để minh họa lý do thiết kế. Trong code thật, **đừng bao giờ nối chuỗi vào câu SQL** như vậy. Hãy dùng **`PreparedStatement`** với tham số `?`, đó mới là cách chống SQL injection đúng.
> - Có một mặt trái về bảo mật: vì `String` bất biến, một mật khẩu lưu trong `String` **không thể bị xóa** khỏi bộ nhớ chủ động, nó tồn tại cho tới khi bị garbage collector dọn. Vì thế nhiều API nhạy cảm (ví dụ `JPasswordField.getPassword()`, `Console.readPassword()`) trả về **`char[]`**, để có thể ghi đè bằng `Arrays.fill(pwd, '\0')` ngay sau khi dùng xong.

### 3.3. Đồng bộ hóa

Bất biến khiến `String` **tự động an toàn đa luồng** (thread-safe), vì nó không bị thay đổi khi được truy cập từ nhiều luồng.

Vì vậy, đối tượng bất biến nói chung có thể được **chia sẻ giữa nhiều luồng chạy đồng thời**. Chúng cũng thread-safe vì nếu một luồng "thay đổi" giá trị, thay vì sửa chính đối tượng đó, một `String` **mới** sẽ được tạo trong String pool. Do đó, `String` an toàn cho đa luồng.

> ⚠️ Ghi chú của người dịch: vế "một String mới sẽ được tạo **trong String pool**" là **sai**. Các chuỗi tạo ra lúc chạy (bằng `+`, `replace`, `toUpperCase`, `substring`…) là đối tượng **bình thường trên heap**, **không** tự vào pool. Chỉ **literal** và chuỗi được gọi **`intern()`** mới nằm trong pool (đã chạy: `("Hello " + w) == "Hello World"` cho `false`). Ý chính vẫn đúng: thao tác "sửa" tạo đối tượng **mới**, đối tượng cũ không đổi, nên các luồng khác đang giữ nó không bị ảnh hưởng.
>
> Lưu ý thêm: bản thân **đối tượng** `String` thread-safe, nhưng một **biến** `String` dùng chung (ví dụ field không `final`) mà nhiều luồng cùng gán lại thì vẫn cần đồng bộ hóa.

### 3.4. Cache hashCode

Vì `String` được dùng rất nhiều như một cấu trúc dữ liệu, nó cũng được dùng rộng rãi trong các cài đặt dạng băm như `HashMap`, `Hashtable`, `HashSet`, v.v. Khi làm việc với các cài đặt này, method `hashCode()` được gọi **rất thường xuyên** để chia phần tử vào các bucket.

Tính bất biến đảm bảo giá trị của `String` không đổi. Vì vậy, method `hashCode()` được override trong lớp `String` để hỗ trợ **cache**: hash được tính và lưu lại ở **lần gọi `hashCode()` đầu tiên**, và từ đó về sau luôn trả về cùng giá trị đó.

Điều này giúp cải thiện hiệu năng của các collection dùng cài đặt băm khi làm việc với `String`.

Ngược lại, nếu `String` có thể thay đổi, nội dung chuỗi bị sửa sau khi `put` sẽ cho ra **hai hashcode khác nhau** lúc thêm vào và lúc lấy ra, có thể làm **mất** đối tượng value trong `Map`.

> 📝 Ghi chú của người dịch: xem thêm bài `09 - Guide to hashCode() in Java.md`. Đây chính là lý do key của `HashMap` nên là đối tượng bất biến.

### 3.5. Hiệu năng

Như đã thấy, String pool tồn tại **nhờ** `String` bất biến. Đến lượt mình, nó cải thiện hiệu năng nhờ **tiết kiệm bộ nhớ heap** và giúp **truy cập nhanh hơn** vào các cài đặt băm khi làm việc với `String`.

Vì `String` là cấu trúc dữ liệu được dùng nhiều nhất, cải thiện hiệu năng của `String` có tác động đáng kể tới hiệu năng của toàn bộ ứng dụng nói chung.

> 📝 Ghi chú của người dịch: mặt trái về hiệu năng: vì mỗi lần "sửa" là tạo đối tượng mới, nối chuỗi nhiều lần trong vòng lặp (`s += x`) sẽ tạo ra rất nhiều đối tượng rác. Khi cần xây dựng chuỗi từng phần, hãy dùng **`StringBuilder`** (phiên bản **có thể thay đổi** của chuỗi), rồi gọi `toString()` ở cuối.

## 4. Kết luận

Qua bài này, có thể kết luận rằng `String` bất biến chính là để **tham chiếu tới chúng có thể được đối xử như một biến bình thường**: ta có thể truyền chúng qua lại giữa các method và giữa các luồng mà **không phải lo** đối tượng `String` thật sự mà nó trỏ tới bị thay đổi.

Chúng ta cũng đã tìm hiểu những lý do khác có thể đã thúc đẩy các nhà thiết kế ngôn ngữ Java làm cho lớp này bất biến.
