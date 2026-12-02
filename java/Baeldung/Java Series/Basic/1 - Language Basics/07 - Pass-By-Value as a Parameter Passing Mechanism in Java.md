# Truyền tham trị (Pass-By-Value) – cơ chế truyền tham số trong Java

> Nguồn: [Pass-By-Value as a Parameter Passing Mechanism in Java – Baeldung](https://www.baeldung.com/java-pass-by-value-or-pass-by-reference) (cập nhật lần cuối: 8/1/2024)

## 1. Giới thiệu

Hai cách phổ biến nhất để truyền đối số cho method là **truyền tham trị** ("pass-by-value") và **truyền tham chiếu** ("pass-by-reference"). Mỗi ngôn ngữ lập trình áp dụng các khái niệm này theo cách khác nhau. Riêng với Java, **mọi thứ đều là truyền tham trị (Pass-by-Value), không có ngoại lệ**.

Trong bài này, chúng ta sẽ minh họa cách Java truyền đối số với các kiểu khác nhau.

## 2. Truyền tham trị và truyền tham chiếu

Bắt đầu với một số cơ chế truyền tham số cho hàm:

- value (tham trị)
- reference (tham chiếu)
- result (kết quả)
- value-result (tham trị-kết quả)
- name (tên)

Hai cơ chế phổ biến nhất trong các ngôn ngữ lập trình hiện đại là "Pass-by-Value" và "Pass-by-Reference". Trước khi đi tiếp, hãy tìm hiểu hai cơ chế này.

### 2.1. Truyền tham trị (Pass-by-Value)

Khi tham số được truyền theo tham trị, method gọi (caller) và method được gọi (callee) làm việc trên **hai biến khác nhau**, là **bản sao** của nhau. Thay đổi trên biến này **không ảnh hưởng** tới biến kia.

Nghĩa là khi gọi method, các tham số truyền vào callee sẽ là **bản sao** của tham số gốc. Mọi sửa đổi trong callee **không ảnh hưởng** tới tham số gốc ở caller.

### 2.2. Truyền tham chiếu (Pass-by-Reference)

Khi tham số được truyền theo tham chiếu, caller và callee làm việc trên **cùng một đối tượng**.

Nghĩa là khi một biến được truyền theo tham chiếu, **định danh duy nhất của đối tượng** được gửi tới method. Mọi thay đổi trên các thành viên (instance members) của tham số sẽ được áp dụng lên giá trị gốc.

> ⚠️ Ghi chú của người dịch: định nghĩa trên **chưa chính xác** và dễ gây nhầm lẫn, vì nó mô tả đúng điều Java đang làm với đối tượng, trong khi Java không phải pass-by-reference.
>
> Định nghĩa chuẩn: với **pass-by-reference** (như `ref` trong C#, `&` trong C++), tham số trong callee là **bí danh (alias) của chính biến** ở caller. Vì vậy callee có thể **gán lại biến của caller**, ví dụ viết được hàm `swap(a, b)` đổi chỗ hai biến của caller. Java **không làm được** điều này (xem ví dụ `swap` ở mục 3.2).

## 3. Truyền tham số trong Java

Các khái niệm nền tảng trong mọi ngôn ngữ lập trình là **"giá trị"** (values) và **"tham chiếu"** (references). Trong Java, biến **nguyên thủy** lưu **giá trị thật**, còn biến **không nguyên thủy** lưu **biến tham chiếu** trỏ tới địa chỉ của đối tượng mà nó tham chiếu. Cả giá trị và tham chiếu đều được lưu trong **bộ nhớ stack**.

> 📝 Ghi chú của người dịch: như ở bài *Kiểu nguyên thủy*, điều này chỉ đúng với **biến cục bộ và tham số method**. Nếu là **field** của một đối tượng thì cả giá trị nguyên thủy lẫn tham chiếu đều nằm trong đối tượng đó, tức là trên **heap**.

Đối số trong Java **luôn được truyền theo tham trị**. Khi gọi method, một **bản sao** của mỗi đối số, dù là giá trị hay tham chiếu, được tạo trong bộ nhớ stack rồi truyền cho method.

Với kiểu nguyên thủy, giá trị được sao chép trong stack rồi truyền cho callee. Với kiểu không nguyên thủy, một tham chiếu trong stack trỏ tới dữ liệu thật nằm trên **heap**. Khi truyền một đối tượng, **tham chiếu** trong stack được **sao chép**, và tham chiếu mới này được truyền cho method.

Hãy xem điều này qua các ví dụ code.

### 3.1. Truyền kiểu nguyên thủy

Java có 8 kiểu dữ liệu nguyên thủy. Biến nguyên thủy được lưu trực tiếp trong bộ nhớ stack. Mỗi khi một biến kiểu nguyên thủy được truyền làm đối số, **tham số thực** (actual parameters) được sao chép sang **tham số hình thức** (formal arguments), và các tham số hình thức này chiếm **vùng nhớ riêng** trên stack.

Vòng đời của các tham số hình thức chỉ kéo dài **trong lúc method đang chạy**. Khi method trả về, chúng bị xóa khỏi stack và bị loại bỏ.

Xem ví dụ code:

```java
public class PrimitivesUnitTest {

    @Test
    public void whenModifyingPrimitives_thenOriginalValuesNotModified() {

        int x = 1;
        int y = 2;

        // Trước khi sửa
        assertEquals(x, 1);
        assertEquals(y, 2);

        modify(x, y);

        // Sau khi sửa
        assertEquals(x, 1);
        assertEquals(y, 2);
    }

    public static void modify(int x1, int y1) {
        x1 = 5;
        y1 = 10;
    }
}
```

> 📝 Ghi chú của người dịch: theo quy ước JUnit, `assertEquals` nhận `(expected, actual)`, nên viết đúng là `assertEquals(1, x)`. Bài gốc đảo thứ tự. Test vẫn chạy đúng, chỉ có thông báo lỗi (nếu test fail) sẽ bị ngược.

Hãy hiểu các assertion trên bằng cách phân tích cách các giá trị được lưu trong bộ nhớ:

- Các biến `x` và `y` trong method test là kiểu nguyên thủy, giá trị của chúng được lưu trực tiếp trong stack.
- Khi gọi method `modify()`, một **bản sao y hệt** của mỗi biến được tạo và lưu ở **vị trí khác** trong stack.
- Mọi sửa đổi trên các bản sao chỉ ảnh hưởng tới **chính chúng**, biến gốc giữ nguyên.

> 📝 Sơ đồ minh họa (người dịch vẽ thêm):
>
> ```
> STACK
> +------------------------------+
> | frame modify()               |
> |   x1 = 1 -> 5    (bản sao)   |
> |   y1 = 2 -> 10   (bản sao)   |
> +------------------------------+
> | frame test method            |
> |   x  = 1    (giữ nguyên)     |
> |   y  = 2    (giữ nguyên)     |
> +------------------------------+
> ```

### 3.2. Truyền tham chiếu đối tượng

Trong Java, mọi đối tượng đều được lưu **động** trong vùng **Heap**. Các đối tượng này được tham chiếu tới thông qua **biến tham chiếu** (reference variables).

Khác với kiểu nguyên thủy, một đối tượng Java được lưu theo **hai phần**: **biến tham chiếu** nằm trong **stack**, còn **đối tượng** mà nó trỏ tới nằm trong **heap**.

Mỗi khi một đối tượng được truyền làm đối số, một **bản sao y hệt của biến tham chiếu** được tạo ra. Bản sao này trỏ tới **cùng vị trí của đối tượng trên heap** như biến tham chiếu gốc.

Kết quả là, khi ta **thay đổi chính đối tượng đó** trong method, thay đổi sẽ **thấy được ở đối tượng gốc**. Tuy nhiên, nếu ta **gán một đối tượng mới** cho biến tham chiếu được truyền vào, thì đối tượng gốc **không bị ảnh hưởng**.

Xem ví dụ code:

```java
public class NonPrimitivesUnitTest {

    @Test
    public void whenModifyingObjects_thenOriginalObjectChanged() {
        Foo a = new Foo(1);
        Foo b = new Foo(1);

        // Trước khi sửa
        assertEquals(a.num, 1);
        assertEquals(b.num, 1);

        modify(a, b);

        // Sau khi sửa
        assertEquals(a.num, 2);
        assertEquals(b.num, 1);
    }

    public static void modify(Foo a1, Foo b1) {
        a1.num++;

        b1 = new Foo(1);
        b1.num++;
    }
}

class Foo {
    public int num;

    public Foo(int num) {
        this.num = num;
    }
}
```

Hãy phân tích các assertion trên. Ta truyền hai đối tượng `a` và `b` có cùng giá trị `1` vào method `modify()`. Ban đầu, hai tham chiếu này trỏ tới **hai đối tượng khác nhau** trên heap:

> 📝 Sơ đồ (người dịch vẽ lại từ ảnh trong bài gốc):
>
> ```
> STACK                 HEAP
> a  ---------------->  Foo { num = 1 }   (#1)
> b  ---------------->  Foo { num = 1 }   (#2)
> ```

Khi truyền `a` và `b` vào `modify()`, method tạo ra **bản sao** của các tham chiếu đó là `a1` và `b1`, **trỏ tới cùng các đối tượng cũ**:

> ```
> STACK                 HEAP
> a  ---+------------>  Foo { num = 1 }   (#1)
> a1 ---+
> b  ---+------------>  Foo { num = 1 }   (#2)
> b1 ---+
> ```

Trong `modify()`, khi ta sửa qua tham chiếu `a1`, **đối tượng gốc bị thay đổi**. Còn với `b1`, ta đã **gán một đối tượng mới**, nên nó giờ trỏ tới một đối tượng mới trên heap.

Mọi thay đổi trên `b1` sau đó **không ảnh hưởng** gì tới đối tượng gốc:

> ```
> STACK                 HEAP
> a  ---+------------>  Foo { num = 2 }   (#1)  <- bị sửa qua a1
> a1 ---+
> b  ---------------->  Foo { num = 1 }   (#2)  <- giữ nguyên
> b1 ---------------->  Foo { num = 2 }   (#3)  <- đối tượng mới, mất khi modify() kết thúc
> ```

> 📝 Ghi chú của người dịch: cách kiểm chứng rõ nhất rằng Java **không** pass-by-reference là thử viết hàm `swap`:
>
> ```java
> static void swap(Foo p, Foo q) {
>     Foo temp = p;
>     p = q;
>     q = temp;
> }
>
> Foo m = new Foo(1);
> Foo n = new Foo(2);
> swap(m, n);
> // m.num vẫn là 1, n.num vẫn là 2. Hàm swap không có tác dụng với m, n
> ```
>
> `p` và `q` chỉ là **bản sao của tham chiếu**. Đổi chỗ hai bản sao không làm thay đổi `m` và `n` ở caller (đã chạy thử: in ra `m.num=1 n.num=2`).

## 4. Kết luận

Trong bài này, chúng ta đã xem cách Java truyền tham số với kiểu nguyên thủy và kiểu không nguyên thủy.

Chúng ta đã thấy việc truyền tham số trong Java **luôn là Pass-by-Value**. Tuy nhiên, ngữ cảnh khác đi tùy theo ta đang làm việc với kiểu nguyên thủy hay đối tượng:

- Với kiểu nguyên thủy, tham số được truyền theo tham trị
- Với kiểu đối tượng, tham chiếu đối tượng được truyền theo tham chiếu

> ⚠️ Ghi chú của người dịch: gạch đầu dòng thứ hai **mâu thuẫn** với chính kết luận "luôn là Pass-by-Value" ngay phía trên. Cách nói đúng là: với kiểu đối tượng, **tham chiếu được truyền theo tham trị** (giá trị được sao chép chính là tham chiếu). Hệ quả:
> - Sửa **nội dung** đối tượng qua tham số → caller **thấy được** thay đổi.
> - **Gán lại** tham số sang đối tượng khác → caller **không** bị ảnh hưởng.
