# Hướng dẫn về vòng lặp forEach trong Java

> Nguồn: [Guide to the Java forEach Loop – Baeldung](https://www.baeldung.com/foreach-java) (cập nhật lần cuối: 17/6/2025)

## 1. Tổng quan

Được giới thiệu từ **Java 8**, method **`forEach()`** cho lập trình viên một cách **ngắn gọn** để duyệt qua một collection.

Trong bài này, chúng ta sẽ xem cách dùng `forEach()` với các collection, nó nhận đối số kiểu gì, và vòng lặp này khác gì so với **vòng lặp for nâng cao** (enhanced for-loop).

> Đọc thêm (các bài tiếng Anh được bài gốc giới thiệu):
> - *The Difference Between Collection.stream().forEach() and Collection.forEach()*
> - *How to Break from Java Stream forEach*
> - *The Java Stream API Tutorial*

## 2. Cơ bản về forEach()

Trong Java, interface `Collection` có **`Iterable`** là interface cha. Từ Java 8, interface này có thêm API mới:

```java
void forEach(Consumer<? super T> action)
```

Nói đơn giản, Javadoc của `forEach` mô tả rằng nó **thực hiện hành động được truyền vào cho từng phần tử** của `Iterable`, cho đến khi xử lý hết các phần tử hoặc hành động ném ra exception.

Như vậy, với `forEach()`, ta có thể duyệt một collection và thực hiện một hành động nhất định trên từng phần tử.

> 📝 Ghi chú của người dịch: **`Consumer<T>`** là một *functional interface* có đúng một method `void accept(T t)`: nhận một giá trị và không trả về gì. Vì vậy ta có thể truyền vào một **lambda** (`name -> ...`) hoặc **method reference** (`LOG::info`).

Ví dụ, xem phiên bản dùng vòng lặp for nâng cao để duyệt và in một `Collection` các `String`:

```java
List names = List.of("Larry", "Steve", "James", "Conan", "Ellen");

for (String name : names) {
    LOG.info(name);
}
```

> ⚠️ Ghi chú của người dịch: đoạn code trên **không biên dịch được** (đã chạy: `error: incompatible types: Object cannot be converted to String`). Lý do là `List names` thiếu kiểu generic (*raw type*), nên phần tử bị coi là `Object`. Phải viết **`List<String> names`**. Lỗi này lặp lại ở mục 3.1, 3.4 và 5. Khi đọc, hãy hiểu là `List<String>`.

Ta có thể viết lại bằng `forEach()`:

```java
names.forEach(name -> {
    LOG.info(name);
});
```

Ở đây, ta gọi `forEach()` trên collection và in các tên ra console.

## 3. Dùng method forEach() với collection

Method `forEach()` phù hợp với mô hình **lập trình hàm** (functional programming) của Java, giúp code mang tính **khai báo** (declarative) hơn: ta mô tả *làm gì*, thay vì *làm thế nào*.

### 3.1. Duyệt List

Có thể dùng `forEach()` trên list:

```java
List names = List.of("Larry", "Steve", "James", "Conan", "Ellen");
names.forEach(name -> logger.info(name));
```

Đoạn code trên in mọi phần tử của collection ra console.

### 3.2. Duyệt Map bằng forEach()

`Map` **không phải** là `Iterable`, nhưng nó có phiên bản `forEach()` riêng nhận vào một **`BiConsumer`**.

Java 8 dùng `BiConsumer` thay vì `Consumer` trong `forEach()` của `Map`, để có thể thực hiện hành động trên **cả key và value** của `Map` cùng lúc.

Tạo một `Map` với các phần tử sau:

```java
Map<Integer, String> namesMap = new HashMap<>();
namesMap.put(1, "Larry");
namesMap.put(2, "Steve");
namesMap.put(3, "James");
```

Tiếp theo, duyệt `namesMap` bằng `forEach()` của `Map`:

```java
namesMap.forEach((key, value) -> LOG.info(key + " " + value));
```

Như ta thấy, ta đã dùng một `BiConsumer` để duyệt các phần tử của `Map`.

### 3.3. Duyệt Map thông qua entrySet()

Ta cũng có thể duyệt **`EntrySet`** của `Map` bằng `forEach()` của `Iterable`.

Vì các phần tử của `Map` được lưu trong một `Set` gọi là `EntrySet`, ta có thể duyệt nó bằng `forEach()`:

```java
namesMap.entrySet().forEach(entry -> LOG.info(entry.getKey() + " " + entry.getValue()));
```

> 📝 Ghi chú của người dịch: nói chính xác, `entrySet()` trả về một **"view"** (khung nhìn) lên dữ liệu của `Map`. `Map` không lưu dữ liệu trong một `Set` riêng; `entrySet()` chỉ cho phép nhìn các cặp key-value dưới dạng `Set<Map.Entry<K, V>>`.

### 3.4. Dùng forEach() để xử lý song song

Với collection lớn, dùng `forEach()` cùng **parallel stream** có thể cải thiện hiệu năng nhờ tận dụng **nhiều nhân CPU**:

```java
List names = List.of("Larry", "Steve", "James", "Conan", "Ellen");
names.parallelStream().forEach(LOG::info);
```

Đoạn code trên chạy **song song**. Tuy nhiên, chạy song song có thể **tốn nhiều tài nguyên hơn**.

> ⚠️ Ghi chú của người dịch: với parallel stream, `forEach()` **không đảm bảo thứ tự** phần tử. Đã chạy thử, kết quả in ra: `James Ellen Conan Steve Larry`. Nếu cần giữ thứ tự, dùng `forEachOrdered()`. Ngoài ra, với collection nhỏ như ví dụ này, chi phí chia luồng thường **lớn hơn** lợi ích, nên chạy song song có khi còn **chậm hơn**.

## 4. Những điều không làm được với forEach()

Dù method `forEach()` rất tiện, nó có những **giới hạn**.

### 4.1. Không gọi trực tiếp trên mảng được

Ta **không thể** gọi method này trực tiếp trên một mảng:

```java
String[] foodItems = {"rice", "beans", "egg"};
foodItems.forEach(food -> logger.info(food));
```

Đoạn code trên **không biên dịch được**, vì mảng không có method `forEach()`. Tuy nhiên, ta có thể làm nó biên dịch được bằng cách **chuyển mảng thành stream**:

```java
Arrays.stream(foodItems).forEach(food -> logger.info(food));
```

Vì stream có method `forEach()`, ta có thể chuyển mảng thành stream rồi duyệt qua các phần tử của nó.

### 4.2. Không thể sửa đổi chính collection

Hơn nữa, ta **không thể** sửa đổi chính collection bằng method này:

```java
List<String> names = List.of("Larry", "Steve", "James", "Conan", "Ellen");
names.forEach(name -> {
    if (name.equals("Larry")) {
        names.remove(name);
    }
});
```

Đoạn code trên ném lỗi **`ConcurrentModificationException`**, vì không được phép sửa collection trong khi đang duyệt nó bằng `forEach()`. Ngược lại, vòng lặp `for` truyền thống cho phép sửa đổi nếu xử lý chỉ số (index) cẩn thận.

> ⚠️ Ghi chú của người dịch: với **chính đoạn code trên**, exception thực tế là **`UnsupportedOperationException`**, không phải `ConcurrentModificationException` (đã chạy). Lý do là `List.of(...)` tạo ra list **bất biến** (immutable), mọi thao tác `remove`/`add` đều bị từ chối ngay. Muốn thấy `ConcurrentModificationException` như bài mô tả, phải dùng list sửa được như `new ArrayList<>(List.of(...))` (đã chạy, ném đúng `ConcurrentModificationException`).
>
> Cách đúng để xóa phần tử theo điều kiện là **`removeIf`**:
>
> ```java
> List<String> names = new ArrayList<>(List.of("Larry", "Steve", "James", "Conan", "Ellen"));
> names.removeIf(name -> name.equals("Larry"));
> // [Steve, James, Conan, Ellen]
> ```

### 4.3. Không thể break hay continue

Khác với vòng lặp `for` truyền thống, `forEach()` **không hỗ trợ** `break` hay `continue`:

```java
List<String> names = List.of("Larry", "Steve", "James", "Conan", "Ellen");
names.forEach(name -> {
    if (name.equals("Steve")) {
        break;
    }
    logger.info(name);
});
```

Đoạn code trên ném ra exception.

> ⚠️ Ghi chú của người dịch: chính xác là đoạn code trên **không biên dịch được** (đã chạy: `error: break outside switch or loop`), chứ không phải chạy rồi mới ném exception. Thân lambda là một hàm riêng, không phải thân vòng lặp, nên `break`/`continue` không có vòng lặp nào để thoát.
>
> Mẹo: trong lambda của `forEach`, **`return;`** có tác dụng giống **`continue`** (kết thúc xử lý phần tử hiện tại, chuyển sang phần tử kế tiếp). Muốn dừng sớm như `break` thì dùng vòng lặp for thường, hoặc Stream với `takeWhile`/`anyMatch`.

### 4.4. Không dùng được biến đếm

Method `forEach()` **không cho phép sửa** một biến đếm trong khi duyệt:

```java
List<String> names = List.of("Larry", "Steve", "James", "Conan", "Ellen");
int count = 0;
names.forEach(name -> {
    count++;
});
```

Đoạn code trên gây **lỗi biên dịch**, vì lambda yêu cầu các biến được dùng bên trong nó phải là `final`, tức là giá trị không được thay đổi sau khi khởi tạo.

> 📝 Ghi chú của người dịch: lỗi thực tế: `error: local variables referenced from a lambda expression must be final or effectively final` (đã chạy). **"Effectively final"** nghĩa là biến không có chữ `final` nhưng **không bị gán lại** lần nào sau khi khởi tạo. Quy tắc này chỉ áp dụng cho **biến cục bộ**; field của lớp thì sửa được trong lambda.

Tuy nhiên, ta có thể dùng một **biến atomic** thay thế, vì nó cho phép sửa đổi bên trong lambda.

> 📝 Ghi chú của người dịch: ví dụ với `AtomicInteger` (đã chạy, in ra `count=5`):
>
> ```java
> AtomicInteger count = new AtomicInteger();
> names.forEach(name -> count.incrementAndGet());
> System.out.println("count=" + count.get());
> ```
>
> Biến `count` vẫn là effectively final (không bị gán lại); chỉ **trạng thái bên trong** đối tượng thay đổi. Nếu chỉ cần đếm thì đơn giản nhất là dùng `names.size()`.

### 4.5. Không truy cập được phần tử trước hay sau

Ngoài ra, với vòng lặp `for` truyền thống, ta có thể tham chiếu tới phần tử **trước** hoặc **sau** trong collection:

```java
List<String> names = List.of("Larry", "Steve", "James", "Conan", "Ellen");
for (int i = 0; i < names.size(); i++) {
    String current = names.get(i);
    String previous = (i > 0) ? names.get(i - 1) : "None";
    String next = (i < names.size() - 1) ? names.get(i + 1) : "None";

    LOG.info("Current: {}, Previous: {}, Next: {}", current, previous, next);
}
```

Trong đoạn code trên, ta dùng chỉ số `i` để xác định phần tử trước (`i - 1`) và phần tử sau (`i + 1`).

Tuy nhiên, điều này **không làm được** với method `forEach()`, vì nó xử lý **từng phần tử riêng lẻ** mà không cung cấp chỉ số.

## 5. forEach() và vòng lặp for truyền thống

Cả hai đều có thể duyệt collection và mảng. Tuy nhiên, method `forEach()` **không linh hoạt** bằng vòng lặp `for` truyền thống.

> 📝 Ghi chú của người dịch: câu "cả hai đều duyệt được mảng" **mâu thuẫn** với mục 4.1. `forEach()` **không** gọi được trực tiếp trên mảng, phải chuyển qua `Arrays.stream(...)` trước.

Vòng lặp `for` cho phép ta **tự định nghĩa** biến điều khiển, điều kiện và bước tăng, còn method `forEach()` **ẩn đi** các chi tiết này:

```java
List names = List.of("Larry", "Steve", "James", "Conan", "Ellen");
for (int i = 0; i < names.size(); i++) {
    LOG.info(names.get(i));
}
```

Ta cũng có thể sửa điều kiện vòng lặp:

```java
for (int i = 0; i < names.size() - 1; i++) {
    LOG.info(names.get(i));
}
```

Trong đoạn code trên, ta **bỏ qua phần tử cuối** của collection bằng cách sửa điều kiện vòng lặp thành `names.size() - 1`. Mức linh hoạt này không có được với method `forEach()`.

Method `forEach()` cho phép thực hiện thao tác trên **từng phần tử** của collection, nhưng **không cho phép sửa đổi chính collection**.

Vòng lặp `for` cho phép thực hiện thao tác trên từng phần tử của collection, **và** cho phép sửa đổi chính collection.

## 6. forEach() và vòng lặp for nâng cao

Nhìn đơn giản, cả hai vòng lặp đều cung cấp cùng một chức năng: **duyệt qua các phần tử** trong collection.

Khác biệt chính là chúng là hai loại **iterator** (bộ duyệt) khác nhau: vòng lặp for nâng cao là **iterator ngoài** (external iterator), còn method `forEach` mới là **iterator trong** (internal iterator).

### 6.1. Iterator trong – forEach()

Loại iterator này **tự quản lý việc duyệt** ở phía sau, lập trình viên chỉ cần viết code cho việc **cần làm gì** với các phần tử của collection.

Iterator sẽ quản lý việc duyệt và đảm bảo xử lý từng phần tử một.

Xem ví dụ về iterator trong:

```java
List<String> names = List.of("Larry", "Steve", "James", "Conan", "Ellen");
names.forEach(name -> LOG.info(name));
```

Trong method `forEach` ở trên, ta thấy đối số truyền vào là một **lambda expression**. Điều này nghĩa là method chỉ cần biết **cần làm gì**, còn toàn bộ việc duyệt sẽ được xử lý **bên trong**.

### 6.2. Iterator ngoài – vòng lặp for

Iterator ngoài **trộn lẫn** việc *làm gì* với việc *lặp như thế nào*.

`Enumeration`, `Iterator` và vòng lặp for nâng cao đều là iterator ngoài (nhớ các method `iterator()`, `next()` hay `hasNext()` chứ?). Với tất cả các iterator này, **ta có trách nhiệm** chỉ định cách thực hiện việc lặp.

Xem vòng lặp quen thuộc này:

```java
List<String> names = List.of("Larry", "Steve", "James", "Conan", "Ellen");
for (String name : names) {
    LOG.info(name);
}
```

Dù ta không gọi tường minh `hasNext()` hay `next()` khi duyệt list, code bên dưới làm cho vòng lặp này hoạt động **vẫn dùng các method đó**. Nghĩa là độ phức tạp của các thao tác này được **ẩn khỏi** lập trình viên, nhưng **vẫn tồn tại**.

> 📝 Ghi chú của người dịch: trình biên dịch dịch vòng lặp for nâng cao ở trên thành dạng tương đương:
>
> ```java
> for (Iterator<String> it = names.iterator(); it.hasNext(); ) {
>     String name = it.next();
>     LOG.info(name);
> }
> ```

Ngược với iterator trong, nơi **collection tự thực hiện việc duyệt**, ở đây ta cần **code bên ngoài** lấy từng phần tử ra khỏi collection.

## 7. Kết luận

Trong bài này, chúng ta đã thấy vòng lặp `forEach` **tiện lợi hơn** vòng lặp for thông thường.

Chúng ta cũng đã xem cách method `forEach` hoạt động, và loại cài đặt nào có thể truyền vào làm đối số để thực hiện hành động trên từng phần tử của collection.

> 📝 Ghi chú của người dịch: kết luận "tiện lợi hơn" chỉ đúng với trường hợp **duyệt đơn giản**. Như các mục 4–5 đã chỉ ra, khi cần `break`/`continue`, cần chỉ số, cần sửa collection, hoặc cần cập nhật biến cục bộ, thì vòng lặp `for` (thường hoặc nâng cao) là lựa chọn phù hợp hơn.
