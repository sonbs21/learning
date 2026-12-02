# Hướng dẫn về hashCode() trong Java

> Nguồn: [Guide to hashCode() in Java – Baeldung](https://www.baeldung.com/java-hashcode) (cập nhật lần cuối: 8/12/2025)

## 1. Tổng quan

**Băm** (hashing) là một khái niệm nền tảng của khoa học máy tính.

Trong Java, các thuật toán băm hiệu quả là nền móng của một số collection phổ biến nhất, như `HashMap` và `HashSet`.

Trong bài này, chúng ta sẽ tập trung vào cách `hashCode()` hoạt động, vai trò của nó trong các collection, và cách cài đặt nó cho đúng.

> Đọc thêm (các bài tiếng Anh được bài gốc giới thiệu):
> - *Java equals() and hashCode() Contracts*: các "hợp đồng" (contract) mà `equals()` và `hashCode()` phải tuân thủ, và mối quan hệ giữa hai method.
> - *Generate equals() and hashCode() with Eclipse*: sinh `equals()`/`hashCode()` bằng Eclipse IDE.
> - *Introduction to Project Lombok*: giới thiệu thư viện Lombok.

## 2. Dùng hashCode() trong cấu trúc dữ liệu

Những thao tác đơn giản nhất trên collection có thể kém hiệu quả trong một số tình huống.

Ví dụ, đoạn code sau kích hoạt **tìm kiếm tuyến tính** (linear search), rất kém hiệu quả với danh sách lớn:

```java
List<String> words = Arrays.asList("Welcome", "to", "Baeldung");
if (words.contains("Baeldung")) {
    System.out.println("Baeldung is in the list");
}
```

Java cung cấp một số cấu trúc dữ liệu để giải quyết riêng vấn đề này. Ví dụ, nhiều lớp cài đặt interface `Map` là **bảng băm** (hash table).

Khi dùng bảng băm, các collection này tính **giá trị băm** (hash value) của key bằng method `hashCode()`. Sau đó chúng dùng giá trị này bên trong để lưu dữ liệu, nhờ vậy các thao tác truy cập **hiệu quả hơn nhiều**.

## 3. Hiểu cách hashCode() hoạt động

Nói đơn giản, `hashCode()` trả về một **số nguyên** (`int`) được sinh ra bởi một thuật toán băm.

Các đối tượng **bằng nhau** (theo `equals()`) **phải** trả về **cùng hash code**. Các đối tượng khác nhau thì **không bắt buộc** phải có hash code khác nhau.

"Hợp đồng" chung (general contract) của `hashCode()` quy định:

- Mỗi khi được gọi trên **cùng một đối tượng** nhiều lần trong một lần chạy ứng dụng Java, `hashCode()` phải **luôn trả về cùng một giá trị**, với điều kiện không có thông tin nào dùng trong phép so sánh `equals` của đối tượng bị thay đổi. Giá trị này **không cần giữ nguyên** giữa các lần chạy khác nhau của cùng ứng dụng.
- Nếu hai đối tượng **bằng nhau** theo method `equals(Object)`, gọi `hashCode()` trên mỗi đối tượng phải cho **cùng một giá trị**.
- Nếu hai đối tượng **không bằng nhau** theo method `equals(java.lang.Object)`, gọi `hashCode()` trên mỗi đối tượng **không bắt buộc** phải cho kết quả khác nhau. Tuy nhiên, lập trình viên nên biết rằng việc trả về các số nguyên khác nhau cho các đối tượng không bằng nhau sẽ **cải thiện hiệu năng** của bảng băm.

Tài liệu Java viết rằng trong chừng mực hợp lý có thể, method `hashCode()` mặc định của lớp `Object` có trả về các số khác nhau cho các đối tượng khác nhau. Cách cài đặt thường thấy là chuyển **địa chỉ bộ nhớ nội bộ** của đối tượng thành số nguyên, nhưng ngôn ngữ Java **không bắt buộc** phải cài đặt theo cách này.

> 📝 Ghi chú của người dịch: tóm tắt hợp đồng thành một chiều suy luận dễ nhớ:
> - `a.equals(b)` ⇒ `a.hashCode() == b.hashCode()` (**bắt buộc**)
> - `a.hashCode() == b.hashCode()` ⇏ `a.equals(b)` (hash trùng **không** có nghĩa là bằng nhau, xem *va chạm băm* ở mục 7)
>
> Hệ quả quan trọng: **override `equals()` thì phải override cả `hashCode()`**. Nếu không, hai đối tượng "bằng nhau" có thể nằm ở hai bucket khác nhau, và `HashMap`/`HashSet` sẽ không tìm thấy chúng.

## 4. Một cài đặt hashCode() "ngây thơ"

Một cài đặt `hashCode()` ngây thơ (naive) nhưng **tuân thủ hoàn toàn** hợp đồng ở trên thực ra khá đơn giản.

Để minh họa, ta định nghĩa lớp mẫu `User` override cài đặt mặc định của method:

```java
public class User {

    private long id;
    private String name;
    private String email;

    // các getter/setter/constructor tiêu chuẩn

    @Override
    public int hashCode() {
        return 1;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        if (this.getClass() != o.getClass()) return false;
        User user = (User) o;
        return id == user.id
          && (name.equals(user.name)
          && email.equals(user.email));
    }

    // getter và setter ở đây
}
```

Lớp `User` cung cấp cài đặt riêng cho cả `equals()` lẫn `hashCode()`, **tuân thủ hoàn toàn** các hợp đồng tương ứng. Hơn nữa, việc `hashCode()` trả về một giá trị cố định bất kỳ **không có gì sai luật** cả.

Tuy nhiên, cài đặt này làm hiệu quả của bảng băm **gần như bằng 0**, vì mọi đối tượng đều bị lưu vào **cùng một bucket** (ngăn chứa).

Trong trường hợp này, việc tra cứu trong bảng băm diễn ra **tuyến tính**, không đem lại lợi ích thực sự nào. Ta sẽ nói thêm về điều này ở mục 7.

## 5. Cải thiện cài đặt hashCode()

Hãy cải thiện `hashCode()` hiện tại bằng cách đưa **tất cả field** của lớp `User` vào tính toán, để nó cho kết quả khác nhau với các đối tượng không bằng nhau:

```java
@Override
public int hashCode() {
    return (int) id * name.hashCode() * email.hashCode();
}
```

Thuật toán băm cơ bản này chắc chắn tốt hơn nhiều so với cái trước. Lý do là nó tính hash code của đối tượng bằng cách **nhân** hash code của các field `name`, `email` và `id`.

Nói chung, đây là một cài đặt `hashCode()` **chấp nhận được**, miễn là ta giữ cài đặt `equals()` **nhất quán** với nó.

> ⚠️ Ghi chú của người dịch: dùng **phép nhân** để kết hợp hash là một lựa chọn **kém**, chỉ nên xem là bước trung gian để học:
> - Chỉ cần **một thừa số bằng 0** (ví dụ `id = 0`, hoặc một chuỗi rỗng `""` có `hashCode() == 0`) là **toàn bộ** hash bằng `0`. Đã chạy thử: với `id = 0`, mọi `User` đều có hash `0`, nghĩa là quay về tình trạng "một bucket" như mục 4.
> - Phép nhân **có tính giao hoán**: đổi chỗ giá trị `name` và `email` cho nhau vẫn ra cùng hash (đã chạy thử).
> - Nếu `name` hoặc `email` là `null` → `NullPointerException`.
>
> Cách chuẩn là công thức "nhân 31 rồi cộng" ở mục 6.

## 6. Các cài đặt hashCode() tiêu chuẩn

Thuật toán băm dùng để tính hash code càng tốt thì hiệu năng của bảng băm càng cao.

Hãy xem một cài đặt "tiêu chuẩn" dùng **hai số nguyên tố** (7 và 31) để tăng tính duy nhất cho các hash code tính được:

```java
@Override
public int hashCode() {
    int hash = 7;
    hash = 31 * hash + (int) id;
    hash = 31 * hash + (name == null ? 0 : name.hashCode());
    hash = 31 * hash + (email == null ? 0 : email.hashCode());
    return hash;
}
```

Dù cần hiểu vai trò của `hashCode()` và `equals()`, ta **không phải tự viết từ đầu** mỗi lần, vì hầu hết các IDE đều sinh được cài đặt `hashCode()` và `equals()`. Ngoài ra, từ **Java 7** ta có method tiện ích **`Objects.hash()`** để băm thuận tiện:

```java
Objects.hash(name, email)
```

> 📝 Ghi chú của người dịch: ví dụ trên chỉ băm `name` và `email`, bỏ qua `id`. Như vậy **vẫn hợp lệ**, vì hash dùng một **tập con** các field của `equals()` không vi phạm hợp đồng, nhưng ít phân tán hơn. Thường ta truyền **đúng các field dùng trong `equals()`**: `Objects.hash(id, name, email)`. Lưu ý `Objects.hash` tạo một mảng varargs mỗi lần gọi (xem bài *Varargs*), nên chậm hơn một chút so với viết tay.

IntelliJ IDEA sinh ra cài đặt sau:

```java
@Override
public int hashCode() {
    int result = (int) (id ^ (id >>> 32));
    result = 31 * result + name.hashCode();
    result = 31 * result + email.hashCode();
    return result;
}
```

Còn Eclipse sinh ra cài đặt này:

```java
@Override
public int hashCode() {
    final int prime = 31;
    int result = 1;
    result = prime * result + ((email == null) ? 0 : email.hashCode());
    result = prime * result + (int) (id ^ (id >>> 32));
    result = prime * result + ((name == null) ? 0 : name.hashCode());
    return result;
}
```

> 📝 Ghi chú của người dịch: `(int) (id ^ (id >>> 32))` là cách băm một `long` (64 bit) thành `int` (32 bit) mà **không bỏ mất 32 bit cao**: XOR nửa cao với nửa thấp. Đây chính là cách `Long.hashCode(id)` làm. Còn `(int) id` như ở các ví dụ trên thì **cắt mất** 32 bit cao.

Ngoài các cài đặt do IDE sinh ra, ta cũng có thể tự động sinh một cài đặt hiệu quả, ví dụ bằng **Lombok**.

Khi đó, cần thêm dependency `lombok` vào `pom.xml`:

```xml
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <version>1.18.30</version>
</dependency>
```

Giờ chỉ cần gắn annotation **`@EqualsAndHashCode`** cho lớp `User`:

```java
@EqualsAndHashCode
public class User {
    // các field và method ở đây
}
```

Tương tự, nếu muốn lớp **`HashCodeBuilder`** của Apache Commons Lang sinh cài đặt `hashCode()` cho ta, ta thêm dependency Maven `commons-lang3` vào file pom:

```xml
<dependency>
    <groupId>org.apache.commons</groupId>
    <artifactId>commons-lang3</artifactId>
    <version>3.14.0</version>
</dependency>
```

Và `hashCode()` có thể cài đặt như sau:

```java
public class User {
    public int hashCode() {
        return new HashCodeBuilder(17, 37).
          append(id).
          append(name).
          append(email).
          toHashCode();
    }
}
```

Nói chung, **không có công thức chung** cho việc cài đặt `hashCode()`. Rất nên đọc cuốn *Effective Java* của Joshua Bloch, trong đó có danh sách hướng dẫn chi tiết để cài đặt thuật toán băm hiệu quả.

Để ý rằng tất cả các cài đặt trên đều dùng **số 31** dưới dạng nào đó. Đó là vì 31 có một tính chất hay: phép nhân với 31 có thể thay bằng **phép dịch bit** (bitwise shift), nhanh hơn phép nhân thông thường:

```java
31 * i == (i << 5) - i
```

> 📝 Ghi chú của người dịch: đẳng thức trên đúng với mọi `int`, kể cả khi tràn số (đã chạy thử). Tuy nhiên ta **không cần tự viết** dạng dịch bit: JIT compiler của JVM tự tối ưu phép nhân với hằng số. Ngoài ra, 31 còn được chọn vì nó là **số nguyên tố lẻ**, giúp hash phân tán đều hơn.

### 6.1. Lấy ID duy nhất của đối tượng đã override hashCode()

Khi cần lấy giá trị băm **dựa trên danh tính** (identity) của đối tượng, kể cả khi `hashCode()` đã bị override, Java cung cấp method **`System.identityHashCode(Object)`**. Nó trả về hash code mà cài đặt `hashCode()` mặc định của `Object` sẽ trả về, **bỏ qua các bản override**:

```java
@Test
void givenOverriddenHashCode_whenUsingIdentityHashCode_thenJvmIdentityIsPreserved() {
    User user1 = new User(1L, "John", "john@domain.com");
    User user2 = new User(1L, "John", "john@domain.com");

    assertEquals(user1.hashCode(), user2.hashCode());

    assertNotEquals(
      System.identityHashCode(user1),
      System.identityHashCode(user2)
    );
}
```

Ví dụ, điều này hữu ích khi debug, khi làm cache ở mức thấp, hoặc khi theo dõi từng thể hiện đối tượng độc lập với việc chúng có "bằng nhau về logic" hay không.

> ⚠️ Ghi chú của người dịch: `identityHashCode` **không đảm bảo duy nhất**. Hai đối tượng khác nhau vẫn *có thể* trùng `identityHashCode` (hiếm nhưng hợp lệ), nên assertion `assertNotEquals` trên về lý thuyết có thể fail. Nó cũng **không phải "ID duy nhất"** như tiêu đề mục gợi ý. Muốn so sánh danh tính chắc chắn thì dùng `user1 == user2`, hoặc `IdentityHashMap`.

## 7. Xử lý va chạm băm

Bản chất của bảng băm dẫn tới một khía cạnh quan trọng của cấu trúc dữ liệu này: **kể cả với thuật toán băm hiệu quả**, hai hay nhiều đối tượng vẫn có thể có **cùng hash code** dù chúng không bằng nhau. Khi đó, hash code của chúng trỏ tới **cùng một bucket** dù chúng là các key khác nhau trong bảng băm.

Tình huống này thường gọi là **va chạm băm** (hash collision). Có nhiều phương pháp xử lý, mỗi phương pháp có ưu nhược điểm riêng. `HashMap` của Java dùng phương pháp **separate chaining** (xâu chuỗi riêng biệt):

Khi hai hay nhiều đối tượng trỏ tới cùng một bucket, chúng đơn giản được lưu trong một **danh sách liên kết** (linked list). Lúc đó, bảng băm là một **mảng các danh sách liên kết**, và mỗi đối tượng có cùng hash được nối vào danh sách liên kết tại vị trí bucket tương ứng trong mảng.

Trong trường hợp xấu nhất, nhiều bucket sẽ gắn với một danh sách liên kết, và việc lấy một đối tượng trong danh sách sẽ diễn ra **tuyến tính**.

Các phương pháp xử lý va chạm băm cho thấy ngắn gọn vì sao việc cài đặt `hashCode()` hiệu quả lại **quan trọng** đến vậy.

**Java 8** mang đến một cải tiến thú vị cho cài đặt `HashMap`. Nếu kích thước một bucket vượt quá một ngưỡng nhất định, **cây** (tree map) sẽ thay thế danh sách liên kết. Nhờ đó tra cứu đạt **O(log n)** thay vì **O(n)** trong trường hợp xấu.

> 📝 Ghi chú của người dịch: cụ thể, một bucket được "cây hóa" (treeify) thành cây đỏ-đen khi có **≥ 8 phần tử** (`TREEIFY_THRESHOLD`) **và** bảng có ít nhất **64 bucket** (`MIN_TREEIFY_CAPACITY`). Nếu bảng nhỏ hơn, `HashMap` sẽ **tăng kích thước bảng** (resize) thay vì cây hóa. Cây hoạt động tốt nhất khi key cài đặt `Comparable`.

## 8. Tạo một ứng dụng đơn giản

Giờ ta sẽ kiểm tra hoạt động của một cài đặt `hashCode()` tiêu chuẩn.

Hãy tạo một ứng dụng Java đơn giản, thêm vài đối tượng `User` vào một `HashMap`, và dùng **SLF4J** để in một thông báo ra console mỗi khi method được gọi.

Đây là điểm vào của ứng dụng mẫu:

```java
public class Application {

    public static void main(String[] args) {
        Map<User, User> users = new HashMap<>();
        User user1 = new User(1L, "John", "john@domain.com");
        User user2 = new User(2L, "Jennifer", "jennifer@domain.com");
        User user3 = new User(3L, "Mary", "mary@domain.com");

        users.put(user1, user1);
        users.put(user2, user2);
        users.put(user3, user3);
        if (users.containsKey(user1)) {
            System.out.print("User found in the collection");
        }
    }
}
```

Và đây là cài đặt `hashCode()`:

```java
public class User {

    // ...

    public int hashCode() {
        int hash = 7;
        hash = 31 * hash + (int) id;
        hash = 31 * hash + (name == null ? 0 : name.hashCode());
        hash = 31 * hash + (email == null ? 0 : email.hashCode());
        logger.info("hashCode() called - Computed hash: " + hash);
        return hash;
    }
}
```

Ở đây cần lưu ý: mỗi lần một đối tượng được lưu vào hash map (`put`) và được kiểm tra bằng method `containsKey()`, `hashCode()` đều được gọi, và hash code tính được sẽ in ra console:

```
[main] INFO com.baeldung.entities.User - hashCode() called - Computed hash: 1255477819
[main] INFO com.baeldung.entities.User - hashCode() called - Computed hash: -282948472
[main] INFO com.baeldung.entities.User - hashCode() called - Computed hash: -1540702691
[main] INFO com.baeldung.entities.User - hashCode() called - Computed hash: 1255477819
User found in the collection
```

> 📝 Ghi chú của người dịch: đã chạy lại (thay SLF4J bằng `System.out.println`), các giá trị hash **khớp chính xác** với bài gốc. Ba dòng đầu ứng với ba lần `put`. Dòng thứ tư ứng với `containsKey(user1)`, cho **cùng hash với dòng đầu** vì là cùng đối tượng. Hash code của `String` được đặc tả cố định, nên kết quả này **giống nhau ở mọi máy và mọi lần chạy**.

## 9. Kết luận

Rõ ràng, để viết được cài đặt `hashCode()` hiệu quả thường cần kết hợp vài khái niệm toán học (như số nguyên tố và các số tùy chọn), cùng các phép toán logic và số học cơ bản.

Dù vậy, ta vẫn có thể cài đặt `hashCode()` hiệu quả mà không cần dùng tới những kỹ thuật này. Ta chỉ cần đảm bảo thuật toán băm sinh ra **hash code khác nhau cho các đối tượng không bằng nhau**, và nó **nhất quán với cài đặt `equals()`**.
