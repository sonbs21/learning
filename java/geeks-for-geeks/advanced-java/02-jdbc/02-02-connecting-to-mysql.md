# Kết nối Java với cơ sở dữ liệu MySQL qua JDBC

> Nguồn: https://www.geeksforgeeks.org/java/java-database-connectivity-with-mysql/

Trong Java, ta có thể kết nối ứng dụng với cơ sở dữ liệu MySQL bằng JDBC (Java Database Connectivity). JDBC là một API chuẩn cho phép chương trình Java thực thi truy vấn SQL, lấy dữ liệu và thao tác với cơ sở dữ liệu một cách liền mạch.

![jdbc](https://media.geeksforgeeks.org/wp-content/uploads/20251001113106857509/jdbc.webp)

*Java Database Connectivity*

#### Điều kiện tiên quyết

Trước khi thiết lập JDBC với MySQL, hãy đảm bảo:

- Đã cài [MySQL](https://www.geeksforgeeks.org/mysql/how-to-install-mysql-in-windows/) trên máy.
- Đã cài Java [JDK](https://www.geeksforgeeks.org/linux-unix/download-install-java-windows-linux-macos/) trên máy.

### Tải MySQL Connector

Làm theo các bước sau để tải MySQL Connector/J:

1. Tìm "MySQL Community Downloads".
2. Vào Connector/J.
3. Chọn Platform Independent.
4. Tải file ZIP Archive.
5. Giải nén file ZIP.
6. Tìm file JAR:

```
mysql-connector-java-8.0.20.jar
```

![](https://media.geeksforgeeks.org/wp-content/uploads/20211221213908/Untitled.png)

![mysql-connector-java-8.0.20.jar_file_from_folder](https://media.geeksforgeeks.org/wp-content/uploads/20211221214850/5.png)

*Ghi chú của người dịch: từ bản 8.0.31, file jar được đổi tên thành `mysql-connector-j-<phiên bản>.jar` (tọa độ Maven `com.mysql:mysql-connector-j`). Với project Maven/Gradle, chỉ cần khai báo dependency thay vì tải tay.*

### Thiết lập kết nối cơ sở dữ liệu bằng JDBC

Làm theo các bước sau:

#### Bước 1: Tạo cơ sở dữ liệu

Đăng nhập MySQL và tạo một cơ sở dữ liệu (ví dụ `mydb`):

```sql
CREATE DATABASE mydb;
```

#### Bước 2: Tạo bảng

Tạo một bảng trong cơ sở dữ liệu, ví dụ:

```sql
CREATE TABLE designation (
    code INT PRIMARY KEY AUTO_INCREMENT,
    title CHAR(35) NOT NULL UNIQUE
);
```

#### Bước 3: Thiết lập thư mục project

Tạo thư mục project chính, đặt tên là `gfg`. Bên trong `gfg`, tạo hai thư mục:

- `src` -> chứa các file mã nguồn Java
- `lib` -> chứa file JAR MySQL connector

![directory_creation_in_cmd](https://media.geeksforgeeks.org/wp-content/uploads/20211214080654/1.png)

Đặt file jar MySQL connector vào thư mục `lib`.

![MySQL connector java jar file inside_lib_folder](https://media.geeksforgeeks.org/wp-content/uploads/20211214081106/2.png)

#### Bước 4: Cơ bản về kết nối JDBC

Để kết nối Java với MySQL, bạn cần:

**1. Lớp driver:**

```
com.mysql.cj.jdbc.Driver
```

**2. URL kết nối:**

```
jdbc:mysql://localhost:3306/mydb
```

- Thay `mydb` bằng tên cơ sở dữ liệu của bạn.
- **Username và password:** thông tin đăng nhập cơ sở dữ liệu MySQL của bạn.
- **Đăng ký driver và thiết lập kết nối:**

```java
Class.forName("com.mysql.cj.jdbc.Driver");
Connection connection = DriverManager.getConnection(
    "jdbc:mysql://localhost:3306/mydb", "mydbuser", "mydbuser"
);
```

*Ghi chú của người dịch: từ JDBC 4.0 (Java 6), driver trong classpath được tự động đăng ký qua cơ chế `ServiceLoader`, nên dòng `Class.forName(...)` không còn cần thiết; vẫn giữ được nhưng thừa.*

#### Bước 5: Ví dụ code JDBC

Trong code nguồn này, ta thiết lập kết nối và lấy toàn bộ dữ liệu từ bảng. Ta đã tạo file `check.java` trong thư mục `src`.

**Ví dụ:** chương trình Java thiết lập kết nối và lấy toàn bộ dữ liệu từ bảng.

```java
import java.sql.*;
public class Check {
    public static void main(String[] args) {
        Connection connection = null;
        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Establish connection
            connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/mydb", "mydbuser", "mydbuser"
            );
            // Create statement
            Statement statement = connection.createStatement();
            // Execute query
            ResultSet resultSet = statement.executeQuery("SELECT * FROM designation");
            // Process results
            while (resultSet.next()) {
                int code = resultSet.getInt("code");
                String title = resultSet.getString("title").trim();
                System.out.println("Code: " + code + " | Title: " + title);
            }
            // Close resources
            resultSet.close();
            statement.close();
            connection.close();
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
```

*Ghi chú của người dịch:*

- *Lớp public tên `Check` nên file phải là `Check.java` (chữ C hoa), không phải `check.java`; lệnh biên dịch ở Bước 6 cũng dùng `Check.java`.*
- *Các tài nguyên chỉ được đóng khi không có lỗi; nếu truy vấn ném exception, kết nối bị bỏ ngỏ. Nên dùng try-with-resources như ví dụ ở bài [Giới thiệu JDBC](02-01-introduction-to-jdbc.md).*
- *`.trim()` cần vì cột kiểu `CHAR(35)` có độ dài cố định (dù MySQL mặc định đã bỏ khoảng trắng cuối khi đọc `CHAR`).*

#### Bước 6: Biên dịch và chạy

**Biên dịch:**

```
javac -classpath ..\lib\mysql-connector-java-8.0.20.jar;. Check.java
```

**Chạy:**

```
java -classpath ..\lib\mysql-connector-java-8.0.20.jar;. Check
```

*Ghi chú của người dịch: các lệnh trên dành cho Windows (dấu `\` và dấu phân cách `;`). Trên Linux/macOS dùng `/` và `:`, ví dụ `javac -classpath ../lib/mysql-connector-java-8.0.20.jar:. Check.java`.*

**Lưu ý:** hãy tự thêm vài dòng dữ liệu mẫu vào bảng `designation` trước khi chạy chương trình.

![check.java_file_inside_source_folder](https://media.geeksforgeeks.org/wp-content/uploads/20211214082711/3.png)
