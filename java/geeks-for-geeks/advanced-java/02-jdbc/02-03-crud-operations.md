# Thao tác CRUD với JDBC

> Nguồn: https://www.geeksforgeeks.org/java/simplifying-crud-operation-with-jdbc/

JDBC giúp việc thực hiện các thao tác CRUD (Create, Read, Update, Delete) trở nên đơn giản nhờ cung cấp các API chuẩn để làm việc với cơ sở dữ liệu quan hệ. Nó cho phép lập trình viên thực thi truy vấn SQL và quản lý dữ liệu hiệu quả trong ứng dụng Java.

- Cung cấp các phương thức đơn giản như `executeQuery()` và `executeUpdate()` cho các thao tác cơ sở dữ liệu
- Hỗ trợ prepared statement để thực thi truy vấn an toàn và hiệu quả
- Giúp quản lý kết nối và xử lý transaction dễ dàng

CRUD là viết tắt của:

- **C (Create)** -> chèn bản ghi mới vào cơ sở dữ liệu.
- **R (Read)** -> lấy bản ghi từ cơ sở dữ liệu.
- **U (Update)** -> sửa bản ghi có sẵn.
- **D (Delete)** -> xóa bản ghi khỏi cơ sở dữ liệu.

**Điều kiện tiên quyết:**

- [Đã cài cơ sở dữ liệu MySQL.](https://www.geeksforgeeks.org/mysql/how-to-install-mysql-in-windows/)
- File jar MySQL Connector.

### Thao tác CRUD trong JDBC với MySQL

Thao tác CRUD trong JDBC với MySQL là dùng code Java để thực hiện các hành động tạo, đọc, cập nhật và xóa trên cơ sở dữ liệu MySQL bằng các câu truy vấn SQL thực thi qua JDBC API.

#### Bước 1. Thiết lập cơ sở dữ liệu trong MySQL

- Ở bước này, ta tạo một cơ sở dữ liệu và một bảng để lưu bản ghi sinh viên.
- Chạy các lệnh sau trong MySQL Workbench / CLI:

```sql
CREATE DATABASE studentdb;

USE studentdb;

CREATE TABLE students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    email VARCHAR(150) UNIQUE
);
```

#### Bước 2. Dependency Maven cho MySQL

- Ta thêm dependency MySQL connector vào `pom.xml` để Java có thể giao tiếp với MySQL.
- Dependency này được tự động tải về từ Maven Central.

`pom.xml`:

```xml
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>9.0.0</version>
</dependency>
```

*Ghi chú của người dịch: tọa độ này sai. Artifact `mysql-connector-j` có groupId là `com.mysql`, không phải `mysql`; với `mysql:mysql-connector-j` Maven sẽ báo không tìm thấy dependency. Viết đúng: `<groupId>com.mysql</groupId><artifactId>mysql-connector-j</artifactId>`.*

#### Bước 3. Tạo kết nối JDBC

- Lớp tiện ích này thiết lập kết nối tới MySQL bằng JDBC.
- Đổi username và password theo thiết lập MySQL trên máy bạn.

```java
import java.sql.Connection;
import java.sql.DriverManager;

public class Geeks{
    private static final String URL = "jdbc:mysql://localhost:3306/studentdb";
    private static final String USER = "root";   // change if different
    private static final String PASSWORD = "yourpassword"; // change to your MySQL password

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
```

*Ghi chú của người dịch: khi kết nối thất bại, `getConnection()` in lỗi rồi trả về `null`; các lớp bên dưới sẽ gặp `NullPointerException` ở `conn.prepareStatement(...)`, che mất lỗi thật. Nên để phương thức ném `SQLException` ra cho bên gọi xử lý.*

#### Bước 4. Thao tác Create (thêm sinh viên)

- Dùng câu INSERT để thêm bản ghi sinh viên mới vào cơ sở dữ liệu.
- Ta dùng `PreparedStatement` để chống SQL injection.

Đoạn code này thêm các bản ghi sinh viên mới vào cơ sở dữ liệu.

```java
import java.sql.Connection;
import java.sql.PreparedStatement;

public class CreateStudent {
    public static void insertStudent(String name, int age, String email) {
        String sql = "INSERT INTO students (name, age, email) VALUES (?, ?, ?)";

        try (Connection conn = Geeks.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.setInt(2, age);
            stmt.setString(3, email);

            int rows = stmt.executeUpdate();
            System.out.println(rows + " student inserted successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

#### Bước 5. Thao tác Read (lấy danh sách sinh viên)

- Dùng câu SELECT để lấy thông tin sinh viên từ bảng.
- Kết quả được lưu trong một `ResultSet`, ta duyệt qua nó để hiển thị bản ghi.

```java
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class ReadStudent {
    public static void getAllStudents() {
        String sql = "SELECT * FROM students";

        try (Connection conn = Geeks.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | " +
                                   rs.getString("name") + " | " +
                                   rs.getInt("age") + " | " +
                                   rs.getString("email"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

#### Bước 6. Thao tác Update (sửa email sinh viên)

- Dùng câu UPDATE để đổi thông tin sinh viên có sẵn.
- Ở đây ta cập nhật email của sinh viên theo id.

```java
import java.sql.Connection;
import java.sql.PreparedStatement;

public class UpdateStudent {
    public static void updateStudent(int id, String newEmail) {
        String sql = "UPDATE students SET email = ? WHERE id = ?";

        try (Connection conn = Geeks.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newEmail);
            stmt.setInt(2, id);

            int rows = stmt.executeUpdate();
            System.out.println(rows + " student updated successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

#### Bước 7. Thao tác Delete (xóa sinh viên)

- Dùng câu DELETE để xóa bản ghi sinh viên theo ID.
- Sau khi xóa, bản ghi sẽ không còn xuất hiện trong bảng.

```java
import java.sql.Connection;
import java.sql.PreparedStatement;

public class DeleteStudent {
    public static void deleteStudent(int id) {
        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection conn = Geeks.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            int rows = stmt.executeUpdate();
            System.out.println(rows + " student deleted successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

#### Bước 8. Lớp main (thử mọi thao tác CRUD)

- Đây là lớp driver để thử lần lượt cả bốn thao tác.
- Thêm -> Hiển thị -> Cập nhật -> Xóa -> Hiển thị lại.

```java
public class MainApp {
    public static void main(String[] args) {
        // CREATE
        CreateStudent.insertStudent("Alice", 22, "alice@gmail.com");
        CreateStudent.insertStudent("Bob", 23, "bob@gmail.com");

        // READ
        System.out.println("\nAll Students:");
        ReadStudent.getAllStudents();

        // UPDATE
        UpdateStudent.updateStudent(1, "alice_new@gmail.com");

        // DELETE
        DeleteStudent.deleteStudent(2);

        // READ again
        System.out.println("\nAfter Update/Delete:");
        ReadStudent.getAllStudents();
    }
}
```

*Ghi chú của người dịch: `updateStudent(1, ...)` và `deleteStudent(2)` giả định bảng mới tạo nên Alice có id 1, Bob có id 2. Chạy chương trình lần thứ hai sẽ lỗi khi chèn Bob vì email `bob@gmail.com` vi phạm ràng buộc `UNIQUE`, và các id cũng khác đi.*

#### Bước 9. Chạy ứng dụng

- Chạy lớp `MainApp` và xem kết quả trong console của IntelliJ.
- Ta sẽ thấy tác động của từng thao tác lần lượt.

**Kết quả:**

![frame_3098](https://media.geeksforgeeks.org/wp-content/uploads/20250915113503125623/frame_3098.webp)

*Kết quả*
