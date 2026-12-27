# Hướng dẫn về Package trong Java

> Nguồn: [Guide to Java Packages – Baeldung](https://www.baeldung.com/java-packages) (cập nhật lần cuối: 25/3/2026)

## 1. Giới thiệu

Trong bài hướng dẫn ngắn này, chúng ta sẽ tìm hiểu những điều cơ bản về **package** (gói) trong Java: cách tạo package và cách truy cập các kiểu (type) đặt bên trong chúng.

Chúng ta cũng sẽ bàn về **quy ước đặt tên** và mối liên hệ giữa tên package với **cấu trúc thư mục** bên dưới.

Cuối cùng, ta sẽ biên dịch và chạy các lớp Java nằm trong package.

## 2. Tổng quan về package trong Java

Trong Java, ta dùng package để **gom nhóm** các lớp (class), interface và package con (sub-package) có liên quan với nhau.

Lợi ích chính của việc này:

- **Dễ tìm các kiểu có liên quan**: package thường chứa những kiểu có liên hệ logic với nhau.
- **Tránh trùng tên**: package giúp định danh duy nhất một lớp. Ví dụ, ta có thể có cả `com.baeldung.Application` lẫn `com.example.Application`.
- **Kiểm soát truy cập**: kết hợp package với các access modifier (từ khóa phạm vi truy cập) để kiểm soát khả năng nhìn thấy và truy cập các kiểu.

Tiếp theo, hãy xem cách tạo và sử dụng package.

## 3. Tạo package

Để tạo package, ta dùng lệnh **`package`** và đặt nó ở **dòng code đầu tiên** của file.

Đặt một kiểu vào package tên `com.baeldung.packages`:

```java
package com.baeldung.packages;
```

Rất nên đặt mỗi kiểu mới vào một package. Nếu định nghĩa kiểu mà không đặt vào package nào, nó sẽ nằm trong **package mặc định** (default package, còn gọi là unnamed package – package không tên). Dùng package mặc định có vài nhược điểm:

- Mất lợi ích của cấu trúc package, và không thể có package con
- **Không thể import** các kiểu trong package mặc định từ package khác
- Phạm vi truy cập `protected` và **package-private** (không ghi modifier) trở nên vô nghĩa

Như đặc tả ngôn ngữ Java (JLS) đã nêu, package không tên được nền tảng Java SE cung cấp chủ yếu để **tiện lợi** khi phát triển các ứng dụng nhỏ, tạm thời, hoặc khi mới bắt đầu phát triển.

Vì vậy, ta nên **tránh dùng package mặc định** trong ứng dụng thực tế.

### 3.1. Quy ước đặt tên

Để tránh các package trùng tên, ta tuân theo một số quy ước:

- tên package viết **toàn chữ thường**
- các phần của tên package được **ngăn cách bằng dấu chấm**
- tên package còn được xác định bởi **công ty hoặc tổ chức** tạo ra nó

Để đặt tên package theo tổ chức, ta thường bắt đầu bằng cách **đảo ngược tên miền** của công ty. Sau đó, quy ước cụ thể do công ty định ra, có thể gồm tên bộ phận và tên dự án.

Ví dụ, để tạo package từ `www.baeldung.com`, ta đảo ngược nó:

```
com.baeldung
```

Sau đó có thể định nghĩa thêm các package con, như `com.baeldung.packages` hoặc `com.baeldung.packages.domain`.

### 3.2. Cấu trúc thư mục

Package trong Java **tương ứng với cấu trúc thư mục**.

Mỗi package và package con có thư mục riêng. Vì vậy, với package `com.baeldung.packages`, ta cần có cấu trúc thư mục `com` → `baeldung` → `packages`.

Hầu hết các IDE sẽ tự tạo cấu trúc thư mục này dựa trên tên package, nên ta không phải tạo bằng tay.

> 📝 Ghi chú của người dịch: cấu trúc thư mục của ví dụ trong bài này, tính từ thư mục gốc mã nguồn:
>
> ```
> src/
> └── com/
>     └── baeldung/
>         └── packages/
>             ├── TodoApp.java
>             ├── TodoList.java
>             └── domain/
>                 └── TodoItem.java
> ```

## 4. Sử dụng các thành viên của package

Bắt đầu bằng việc định nghĩa lớp `TodoItem` trong package con tên `domain`:

```java
package com.baeldung.packages.domain;

public class TodoItem {
    private Long id;
    private String description;

    // các getter và setter tiêu chuẩn
}
```

### 4.1. Import

Để dùng lớp `TodoItem` từ một lớp ở package khác, ta cần **import** nó. Sau khi import, ta có thể gọi nó bằng tên ngắn.

Ta có thể import **một kiểu** đơn lẻ từ package, hoặc dùng dấu **`*`** để import **tất cả** các kiểu trong package.

Import toàn bộ package con `domain`:

```java
import com.baeldung.packages.domain.*;
```

Giờ chỉ import riêng lớp `TodoItem`:

```java
import com.baeldung.packages.domain.TodoItem;
```

> 📝 Ghi chú của người dịch: `import ...domain.*` chỉ import các kiểu nằm **trực tiếp** trong `domain`, **không** import các package con của nó (ví dụ `domain.sub`). Ngoài ra, các lớp trong `java.lang` (như `String`, `System`) và các lớp **cùng package** thì không cần import.

JDK và các thư viện Java khác cũng có package riêng. Ta có thể import các lớp có sẵn muốn dùng trong dự án theo cách tương tự.

Ví dụ, import interface `List` và lớp `ArrayList` của Java core:

```java
import java.util.ArrayList;
import java.util.List;
```

Sau đó ta dùng các kiểu này trong ứng dụng chỉ bằng tên của chúng:

```java
public class TodoList {
    private List<TodoItem> todoItems;

    public void addTodoItem(TodoItem todoItem) {
        if (todoItems == null) {
            todoItems = new ArrayList<TodoItem>();
        }
        todoItems.add(todoItem);
    }
}
```

Ở đây, ta dùng các lớp mới của mình cùng với các lớp Java core để tạo một `List` các `TodoItem`.

> 📝 Ghi chú của người dịch: từ Java 7, có thể viết gọn `new ArrayList<>()` (toán tử diamond). Trình biên dịch tự suy ra kiểu `TodoItem`.

### 4.2. Tên đầy đủ (Fully Qualified Name)

Đôi khi ta dùng hai lớp **cùng tên** nhưng ở **khác package**. Ví dụ, dùng cả `java.sql.Date` lẫn `java.util.Date`. Khi gặp xung đột tên như vậy, ta cần dùng **tên lớp đầy đủ** (fully qualified class name, gồm cả tên package) cho ít nhất một trong hai lớp.

Dùng `TodoItem` với tên đầy đủ:

```java
public class TodoList {
    private List<com.baeldung.packages.domain.TodoItem> todoItems;

    public void addTodoItem(com.baeldung.packages.domain.TodoItem todoItem) {
        if (todoItems == null) {
            todoItems = new ArrayList<com.baeldung.packages.domain.TodoItem>();
        }
        todoItems.add(todoItem);
    }

    // các getter và setter tiêu chuẩn
}
```

## 5. Biên dịch bằng javac

Khi biên dịch các lớp nằm trong package, cần nhớ cấu trúc thư mục. Bắt đầu từ **thư mục gốc mã nguồn** (source folder), ta cần chỉ cho `javac` biết nơi tìm các file.

Ta cần biên dịch lớp `TodoItem` trước, vì lớp `TodoList` phụ thuộc vào nó.

Mở command line hoặc terminal và di chuyển tới thư mục mã nguồn.

Giờ biên dịch lớp `com.baeldung.packages.domain.TodoItem`:

```bash
javac com/baeldung/packages/domain/TodoItem.java
```

Nếu lớp biên dịch thành công, sẽ không có thông báo lỗi nào, và file `TodoItem.class` sẽ xuất hiện trong thư mục `com/baeldung/packages/domain`.

Với các kiểu có tham chiếu tới kiểu ở package khác, ta nên dùng cờ **`-classpath`** để chỉ cho `javac` nơi tìm các lớp đã biên dịch khác.

Sau khi `TodoItem` đã được biên dịch, ta có thể biên dịch các lớp `TodoList` và `TodoApp`:

```bash
javac -classpath . com/baeldung/packages/*.java
```

Một lần nữa, sẽ không có thông báo lỗi, và ta sẽ thấy hai file `.class` trong thư mục `com/baeldung/packages`.

> 📝 Ghi chú của người dịch:
> - Bài gốc **không đưa code của lớp `TodoApp`**. Để chạy thử, có thể dùng phiên bản tối giản sau:
>
>   ```java
>   package com.baeldung.packages;
>
>   import com.baeldung.packages.domain.TodoItem;
>
>   public class TodoApp {
>       public static void main(String[] args) {
>           TodoList list = new TodoList();
>           list.addTodoItem(new TodoItem());
>           System.out.println("Added a todo item");
>       }
>   }
>   ```
>
> - Khi đứng ở thư mục gốc mã nguồn, **thứ tự biên dịch và cờ `-classpath .` không bắt buộc**. Mặc định classpath đã là thư mục hiện tại, và `javac` tự tìm rồi biên dịch luôn file nguồn `TodoItem.java` mà `TodoList` phụ thuộc vào. Chỉ cần một lệnh `javac com/baeldung/packages/*.java` là đủ (đã kiểm tra trên JDK 21: `TodoItem.class` vẫn được sinh ra).

Chạy ứng dụng bằng **tên đầy đủ** của lớp `TodoApp`:

```bash
java com.baeldung.packages.TodoApp
```

Kết quả sẽ trông như sau:

> 📝 Ghi chú của người dịch: trong bài gốc, phần kết quả là một **ảnh chụp màn hình**, không có text nên không dịch được. Nội dung in ra phụ thuộc vào code của `TodoApp` (bài gốc không cung cấp). Với phiên bản `TodoApp` ở trên, kết quả là:
>
> ```
> Added a todo item
> ```
>
> Lưu ý: lệnh `java` nhận **tên lớp đầy đủ có dấu chấm** (`com.baeldung.packages.TodoApp`), **không** phải đường dẫn file (`com/baeldung/packages/TodoApp.class`).

## 6. Kết luận

Trong bài viết ngắn này, chúng ta đã tìm hiểu package là gì và vì sao nên dùng chúng.

Chúng ta đã bàn về quy ước đặt tên và mối liên hệ giữa package với cấu trúc thư mục, đồng thời xem cách tạo và sử dụng package.

Cuối cùng, chúng ta đã đi qua cách biên dịch và chạy một ứng dụng có package bằng các lệnh `javac` và `java`.
