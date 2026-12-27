# Hướng dẫn JDBC đầy đủ

> Nguồn: https://www.geeksforgeeks.org/java/jdbc-tutorial/

JDBC (Java Database Connectivity) là một API chuẩn của Java cho phép ứng dụng Java kết nối tới các cơ sở dữ liệu quan hệ. Nó cung cấp một tập interface và lớp để gửi truy vấn SQL, lấy kết quả và quản lý kết nối cơ sở dữ liệu. Với JDBC, lập trình viên có thể xây dựng các ứng dụng dùng cơ sở dữ liệu, chuyển đổi được giữa nhiều cơ sở dữ liệu khác nhau như MySQL, PostgreSQL, Oracle, …

![jdbc](https://media.geeksforgeeks.org/wp-content/uploads/20250909111620289187/jdbc.webp)

*JDBC*

*Ghi chú của người dịch: đây là trang tổng hợp, vừa tóm tắt vừa liệt kê link; các link trỏ tới bài đã dịch được chuyển sang file cục bộ.*

#### Các tính năng của JDBC

- **Độc lập nền tảng:** viết một lần, chạy mọi nơi (dựa trên Java).
- **Độc lập cơ sở dữ liệu:** làm việc với mọi cơ sở dữ liệu quan hệ nhờ driver.
- **API chuẩn:** cung cấp một tập interface chuẩn (`Connection`, `Statement`, `ResultSet`, …).
- **An toàn:** dùng mô hình bảo mật và cơ chế xử lý exception của Java.
- **Dễ dùng:** đơn giản hóa việc kết nối cơ sở dữ liệu bằng các lời gọi phương thức đơn giản.
- **Hỗ trợ SQL:** thực thi trực tiếp các truy vấn SQL từ code Java.

### 1. Kiến trúc JDBC

Kiến trúc [JDBC](02-01-introduction-to-jdbc.md) định nghĩa cách ứng dụng Java làm việc với cơ sở dữ liệu thông qua driver bằng một API chuẩn.

![JDBC-Architecture](https://media.geeksforgeeks.org/wp-content/uploads/20250117153514606749/JDBC-Architecture.webp)

#### Kiến trúc JDBC gồm hai tầng chính

**1. JDBC API (tầng ứng dụng)**

- Cung cấp cho ứng dụng Java interface để làm việc với cơ sở dữ liệu.
- Gồm các lớp và interface trong package `java.sql` và `javax.sql`.
- Ví dụ các interface: `Connection`, `Statement`, `PreparedStatement`, `ResultSet`.

**2. JDBC Driver API (tầng driver)**

- Đóng vai trò cầu nối giữa các lời gọi JDBC API và cơ sở dữ liệu thật.
- Chuyển các lời gọi phương thức Java thành lời gọi riêng của từng cơ sở dữ liệu.

### 2. Ví dụ thực tế về JDBC

Giả sử có hai nơi, A (ứng dụng Java) và B (cơ sở dữ liệu), nơi người ở hai bên không hiểu ngôn ngữ của nhau. Để giao tiếp, họ dùng một chiếc xe có người phiên dịch chở thông điệp qua lại.

![Establishing-JDBC-Connection-in-Java](https://media.geeksforgeeks.org/wp-content/uploads/20260406153650465608/Establishing-JDBC-Connection-in-Java.webp)

- Ứng dụng Java (nơi A) chuẩn bị một yêu cầu (truy vấn SQL)
- Yêu cầu được đặt vào một chiếc hộp (đối tượng `Statement`)
- Một chiếc xe (JDBC driver) chở chiếc hộp này tới cơ sở dữ liệu
- `Connection` đóng vai trò con đường nối hai nơi
- Cơ sở dữ liệu (nơi B) xử lý yêu cầu và chuẩn bị kết quả
- Kết quả được đặt vào một chiếc hộp khác (`ResultSet`)
- Chiếc xe mang kết quả trở lại ứng dụng Java

Toàn bộ hệ thống giao tiếp này chính là Java Database Connectivity (JDBC).

### 3. Các loại JDBC driver

[JDBC driver](https://www.geeksforgeeks.org/java/jdbc-drivers/) đóng vai trò trung gian giữa ứng dụng Java và cơ sở dữ liệu.

- [Driver loại 1 hay driver cầu nối JDBC-ODBC (Bridge Driver)](https://www.geeksforgeeks.org/java/jdbc-type-1-driver/): dùng driver ODBC, nay đã bị deprecated.
- [Driver loại 2 hay driver Native-API (Native API)](https://www.geeksforgeeks.org/java/jdbc-type-2-driver/): chuyển lời gọi JDBC thành lời gọi API gốc (native) của cơ sở dữ liệu.
- [Driver loại 3 hay driver Network Protocol (Network Protocol)](https://www.geeksforgeeks.org/java/jdbc-type-3-driver/): dùng một server trung gian (middleware) để giao tiếp với cơ sở dữ liệu.
- [Driver loại 4 hay driver Thin (Native protocol)](https://www.geeksforgeeks.org/java/jdbc-type-4-driver/): giao tiếp trực tiếp với cơ sở dữ liệu, được dùng phổ biến nhất.

### 4. Các lớp và interface của JDBC

Một số interface phổ biến của JDBC API:

- [Interface Driver](https://www.geeksforgeeks.org/java/driver-interface-in-jdbc/): xử lý giao tiếp giữa ứng dụng Java và cơ sở dữ liệu.
- [Interface Connection](https://www.geeksforgeeks.org/java/connection-interface-in-java-jdbc/): biểu diễn một phiên/kết nối với một cơ sở dữ liệu cụ thể.
- [Interface Statement](02-04-types-of-statements.md): dùng để thực thi các truy vấn SQL đơn giản không có tham số.
- [Interface PreparedStatement](https://www.geeksforgeeks.org/java/how-to-use-preparedstatement-in-java/): dùng để thực thi các truy vấn SQL có tham số, được biên dịch trước.
- [Interface CallableStatement](https://www.geeksforgeeks.org/java/how-to-use-callable-statement-in-java-to-call-stored-procedure/): dùng để gọi stored procedure trong cơ sở dữ liệu.
- [Interface ResultSet](https://www.geeksforgeeks.org/java/jdbc-result-set/): biểu diễn dữ liệu lấy về từ một truy vấn SELECT.
- [Interface ResultSetMetaData](https://www.geeksforgeeks.org/java/jdbc-resultsetmetadata-for-resultset-column-examination/): cung cấp thông tin về các cột của một `ResultSet`.
- [Interface DatabaseMetaData](https://www.geeksforgeeks.org/java/how-to-extract-database-metadata-using-jdbc/): cung cấp thông tin về cơ sở dữ liệu (bảng, driver, …).
- [Interface RowSet](https://www.geeksforgeeks.org/java/what-is-rowset-in-java-jdbc/): một phiên bản có thể cuộn (scrollable) và cập nhật được của `ResultSet`.

Một số lớp quan trọng của JDBC API:

- **Lớp DriverManager:** quản lý và nạp các driver cơ sở dữ liệu để thiết lập kết nối.
- **Lớp Blob:** biểu diễn đối tượng nhị phân lớn (ví dụ hình ảnh, âm thanh, video).
- **Lớp Clob:** biểu diễn đối tượng ký tự lớn (ví dụ file văn bản, chuỗi lớn).
- **Lớp Types:** định nghĩa các hằng số cho kiểu dữ liệu SQL.

*Ghi chú của người dịch: `Blob` và `Clob` thực ra là **interface** trong `java.sql`, không phải lớp; `DriverManager` và `Types` mới là lớp.*

### 5. Thiết lập kết nối JDBC

![Lightbox](https://media.geeksforgeeks.org/wp-content/uploads/20231117111711/Establishing-JDBC-Connection-in-Java-768.png)

Để [kết nối cơ sở dữ liệu](https://www.geeksforgeeks.org/java/establishing-jdbc-connection-in-java/) bằng JDBC, làm theo các bước chuẩn sau:

1. **Import package JDBC:** đưa các lớp `java.sql` vào để thao tác cơ sở dữ liệu.
2. **Nạp và đăng ký driver:** nạp lớp JDBC driver để có thể giao tiếp, bằng phương thức `forName()`.
3. **Thiết lập kết nối:** dùng `DriverManager` để kết nối tới cơ sở dữ liệu.
4. **Tạo statement:** tạo `Statement` hoặc `PreparedStatement` để gửi truy vấn SQL.
5. **Thực thi truy vấn:** chạy các lệnh SQL như SELECT, INSERT, UPDATE hoặc DELETE.
6. **Xử lý kết quả:** lấy và xử lý dữ liệu từ `ResultSet`.
7. **Đóng tài nguyên:** giải phóng kết nối và các đối tượng cơ sở dữ liệu.

### 6. Ví dụ JDBC

Dưới đây là một ví dụ đơn giản dùng cơ sở dữ liệu MySQL.

**Thiết lập SQL**

Giả sử ta có bảng `students`:

```sql
CREATE DATABASE school;
USE school;

CREATE TABLE students (
    id INT PRIMARY KEY,
    name VARCHAR(50),
    age INT
);

INSERT INTO students VALUES (1, 'Amit', 21), (2, 'Riya', 22);
```

**Code Java**

```java
import java.sql.*;

public class JDBCDemo {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/school";
        String user = "root";
        String password = "your_password";

        try {
            // 1. Load Driver (Optional for newer JDBC versions)
            Class.forName("com.mysql.cj.jdbc.Driver");

            // 2. Establish Connection
            Connection con = DriverManager.getConnection(url, user, password);

            // 3. Create Statement
            Statement stmt = con.createStatement();

            // 4. Execute Query
            ResultSet rs = stmt.executeQuery("SELECT * FROM students");

            // 5. Process Results
            while (rs.next()) {
                System.out.println(rs.getInt("id") + " " + rs.getString("name") + " " + rs.getInt("age"));
            }

            // 6. Close resources
            rs.close();
            stmt.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

*Ghi chú của người dịch: như chú thích trong code, `Class.forName` không còn bắt buộc từ JDBC 4.0. Các tài nguyên chỉ được đóng khi không có lỗi; nên dùng try-with-resources như ở bài [Giới thiệu JDBC](02-01-introduction-to-jdbc.md).*

### 7. Thao tác CRUD với JDBC

[CRUD](02-03-crud-operations.md) là viết tắt của Create, Read, Update, Delete, bốn thao tác cơ bản thực hiện trên cơ sở dữ liệu bằng JDBC.

- **Create:** chèn bản ghi mới vào cơ sở dữ liệu (câu INSERT).
- **Read:** lấy bản ghi từ cơ sở dữ liệu (câu SELECT).
- **Update:** sửa bản ghi có sẵn trong cơ sở dữ liệu (câu UPDATE).
- **Delete:** xóa bản ghi khỏi cơ sở dữ liệu (câu DELETE).

### 8. Xử lý exception trong JDBC

Khi làm việc với cơ sở dữ liệu, có thể xảy ra các vấn đề như:

- Cú pháp SQL sai
- Hết thời gian chờ kết nối
- Khai báo sai kiểu dữ liệu
- Thiếu driver cơ sở dữ liệu

Để xử lý các vấn đề này một cách êm đẹp, JDBC cung cấp cơ chế [xử lý exception](https://www.geeksforgeeks.org/java/jdbc-exception-handling/).

**Ví dụ:**

```java
catch (SQLException e) {
    System.out.println("Error: " + e.getMessage());
    System.out.println("SQL State: " + e.getSQLState());
    System.out.println("Error Code: " + e.getErrorCode());
}
```

### 9. Transaction trong JDBC

Một [transaction](02-05-transactions.md) là một chuỗi thao tác SQL được thực thi như một đơn vị công việc duy nhất. Transaction giúp duy trì tính nhất quán và toàn vẹn dữ liệu trong ứng dụng. Mặc định, JDBC chạy ở chế độ auto-commit (mỗi câu SQL được commit ngay). Để quản lý transaction thủ công:

- `setAutoCommit(false)`: tắt auto-commit.
- `commit()`: lưu vĩnh viễn các thay đổi.
- `rollback()`: hoàn tác các thay đổi kể từ lần commit gần nhất.

**Ví dụ:**

```java
con.setAutoCommit(false);

PreparedStatement ps1 = con.prepareStatement("UPDATE accounts SET balance=balance-100 WHERE id=1");
PreparedStatement ps2 = con.prepareStatement("UPDATE accounts SET balance=balance+100 WHERE id=2");

ps1.executeUpdate();
ps2.executeUpdate();

con.commit();  // commit if both succeed
con.rollback(); // rollback if error
```

*Ghi chú của người dịch: đoạn trên chỉ liệt kê các lời gọi; viết như vậy thì `rollback()` luôn chạy ngay sau `commit()` (và không có tác dụng). Đúng ra `commit()` nằm trong khối `try`, còn `rollback()` nằm trong khối `catch`, như ví dụ đầy đủ ở bài [Transaction trong JDBC](02-05-transactions.md).*
