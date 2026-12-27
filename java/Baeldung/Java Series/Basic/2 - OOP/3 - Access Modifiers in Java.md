# Access Modifier trong Java

> Nguồn: [Access Modifiers in Java – Baeldung](https://www.baeldung.com/java-access-modifiers) (cập nhật lần cuối: 23/7/2024)

## 1. Tổng quan

Trong bài này, ta sẽ bàn về **access modifier** (bộ điều chỉnh quyền truy cập) trong Java, dùng để đặt mức truy cập cho class, biến, method và constructor.

Nói đơn giản, có **bốn** access modifier: `public`, `private`, `protected` và **default** (không có từ khóa).

Trước khi bắt đầu, lưu ý: **class top-level chỉ được dùng `public` hoặc default**. Ở cấp **thành viên** (member) thì dùng được cả bốn.

> 📝 Ghi chú của người dịch: đã chạy thử `private class Top {}` trong file riêng, `javac` báo `error: modifier private not allowed here`. "Thành viên" ở đây gồm field, method, constructor và **class lồng nhau** (nested class). Class lồng nhau thì được dùng `private`/`protected`.

## 2. Default

Khi ta **không ghi từ khóa nào**, Java sẽ gán quyền truy cập mặc định cho class, method hay thuộc tính đó. Default còn được gọi là **package-private**: mọi thành viên đều thấy được **trong cùng package**, nhưng **không truy cập được từ package khác**:

```java
package com.baeldung.accessmodifiers;

public class SuperPublic {
    static void defaultMethod() {
        ...
    }
}
```

`defaultMethod()` truy cập được từ class khác **cùng package**:

```java
package com.baeldung.accessmodifiers;

public class Public {
    public Public() {
        SuperPublic.defaultMethod(); // Dùng được trong cùng package.
    }
}
```

Tuy nhiên, nó không dùng được ở package khác.

> 📝 Ghi chú của người dịch: có một ngoại lệ dễ nhầm. Thành viên của **interface** không ghi modifier thì mặc định là **`public`**, không phải package-private.

## 3. Public

Nếu thêm từ khóa `public` vào class, method hay thuộc tính, ta đang mở nó cho **cả thế giới**: mọi class ở mọi package đều dùng được. Đây là access modifier **ít hạn chế nhất**:

```java
package com.baeldung.accessmodifiers;

public class SuperPublic {
    public static void publicMethod() {
        ...
    }
}
```

`publicMethod()` dùng được ở package khác:

```java
package com.baeldung.accessmodifiers.another;

import com.baeldung.accessmodifiers.SuperPublic;

public class AnotherPublic {
    public AnotherPublic() {
        SuperPublic.publicMethod(); // Dùng được ở mọi nơi. Lưu ý là khác package.
    }
}
```

Bài gốc có link tới một bài riêng, nói chi tiết hơn về `public` khi dùng cho class, interface, class/interface public lồng nhau và method.

## 4. Private

Mọi method, thuộc tính hay constructor có từ khóa `private` chỉ truy cập được **từ chính class đó**. Đây là access modifier **hạn chế nhất**, và là cốt lõi của khái niệm **đóng gói** (encapsulation). Mọi dữ liệu đều bị ẩn khỏi thế giới bên ngoài:

```java
package com.baeldung.accessmodifiers;

public class SuperPublic {
    static private void privateMethod() {
        ...
    }

    private void anotherPrivateMethod() {
        privateMethod(); // chỉ dùng được trong cùng class.
    }
}
```

Bài gốc có link tới một bài chi tiết hơn về `private` khi dùng cho field, constructor, method và inner class.

> 📝 Ghi chú của người dịch: bài gốc viết `static private` và `static protected`. Code vẫn biên dịch được, nhưng **trái** với thứ tự chuẩn mà chính bài này khuyên ở mục 7. Nên viết `private static` và `protected static`.

## 5. Protected

Nằm giữa `public` và `private` là access modifier `protected`.

Nếu khai báo method, thuộc tính hay constructor với `protected`, ta truy cập được nó **từ cùng package** (giống package-private), và **từ mọi subclass** của class đó, **kể cả khi subclass nằm ở package khác**:

```java
package com.baeldung.accessmodifiers;

public class SuperPublic {
    static protected void protectedMethod() {
        ...
    }
}
```

`protectedMethod()` dùng được trong subclass (bất kể package):

```java
package com.baeldung.accessmodifiers.another;

import com.baeldung.accessmodifiers.SuperPublic;

public class AnotherSubClass extends SuperPublic {
    public AnotherSubClass() {
        SuperPublic.protectedMethod(); // Dùng được trong subclass. Lưu ý là khác package.
    }
}
```

Bài gốc có link tới một bài riêng, nói thêm về `protected` khi dùng cho field, method, constructor và inner class, cùng khả năng truy cập trong cùng package hoặc khác package.

> 📝 Ghi chú của người dịch: ví dụ trên dùng method **`static`** nên chạy được. Với method **instance**, có một bẫy: subclass ở package khác chỉ gọi được thành viên `protected` **qua tham chiếu kiểu subclass** (hoặc `this`/`super`). Không gọi được qua một object kiểu lớp cha. Mình đã chạy thử trong `AnotherSubClass` (khác package):
>
> ```java
> new AnotherSubClass().instanceProtected(); // OK
> new SuperPublic().instanceProtected();     // LỖI
> // error: instanceProtected() has protected access in SuperPublic
> ```

## 6. So sánh

Bảng dưới tóm tắt các access modifier. Có thể thấy một class, dù dùng modifier nào, **luôn truy cập được thành viên của chính nó**:

| Modifier | Class | Package | Subclass | World |
|---|---|---|---|---|
| `public` | Y | Y | Y | Y |
| `protected` | Y | Y | Y | N |
| default | Y | Y | N | N |
| `private` | Y | N | N | N |

> 📝 Ghi chú của người dịch: cột **Subclass** ở đây nghĩa là subclass **ở package khác**. Subclass cùng package vẫn truy cập được thành viên default, vì nó thuộc cột Package.

## 7. Thứ tự chuẩn của các modifier

Java **không bắt buộc** thứ tự các modifier. Tuy nhiên, **Java Language Specification (JLS)** khuyến nghị một thứ tự chuẩn (canonical order). Thứ tự này giúp code nhất quán giữa các codebase và dễ đọc hơn.

Thứ tự chuẩn áp dụng cho field, method, class và module. Đây là khuyến nghị cho **modifier của field**:

1. Annotation
2. `public`/`protected`/`private`
3. `static`
4. `final`
5. `transient`
6. `volatile`

Annotation đứng đầu, sau đó là một access modifier, rồi tới các từ khóa khác. Ví dụ, khai báo một hằng số có giá trị 1:

```java
@Id
private static final long ID = 1;
```

Code trên theo đúng thứ tự chuẩn của JLS.

JLS cũng khuyến nghị thứ tự cho **modifier của class**:

1. Annotation
2. `public`/`protected`/`private`
3. `abstract`
4. `static`
5. `final`
6. `strictfp`

Giống field, annotation đứng đầu, rồi tới access modifier và các từ khóa khác.

> 📝 Ghi chú của người dịch: từ Java 17, JLS thêm `sealed` và `non-sealed` vào danh sách modifier của class, đứng sau `final`. Cũng từ Java 17, **`strictfp` đã lỗi thời**: mọi phép tính dấu phẩy động đều strict, nên viết `strictfp` chỉ sinh cảnh báo.

Cuối cùng, đây là thứ tự chuẩn cho **modifier của method** theo JLS:

1. Annotation
2. `public`/`protected`/`private`
3. `abstract`
4. `static`
5. `final`
6. `synchronized`
7. `native`
8. `strictfp`

Quan trọng: **không phải modifier nào cũng dùng chung được với nhau**. Ví dụ `public`, `protected` và `private` loại trừ lẫn nhau.

> 📝 Ghi chú của người dịch: vài cặp không đi chung được khác: `abstract` với `final`, `abstract` với `private`, `abstract` với `static` (cho method).

Ngoài ra, IDE như IntelliJ có thể tự sắp xếp modifier theo thứ tự chuẩn khi format code. Tính năng này giúp giữ nhất quán và tuân theo khuyến nghị của JLS.

## 8. Kết luận

Trong bài ngắn này, ta đã tập trung vào access modifier trong Java.

Thực hành tốt là dùng **mức truy cập hạn chế nhất có thể** cho mỗi thành viên để tránh bị dùng sai. Ta nên luôn dùng `private`, trừ khi có lý do chính đáng để không làm vậy.

Chỉ nên dùng `public` khi thành viên đó là **một phần của API**.
