# Các loại Statement trong JDBC

> Nguồn: https://www.geeksforgeeks.org/java/types-of-statements-in-jdbc/

[JDBC](02-01-introduction-to-jdbc.md) cung cấp các interface statement để thực thi lệnh SQL và lấy kết quả từ cơ sở dữ liệu. Các interface này hỗ trợ thực thi SQL trực tiếp, truy vấn có tham số và gọi stored procedure.

- Hỗ trợ các thao tác SELECT, INSERT, UPDATE và DELETE.
- Cung cấp ba interface statement: `Statement`, `PreparedStatement` và `CallableStatement`.

![jdbcx](https://media.geeksforgeeks.org/wp-content/uploads/20260204171147847535/jdbcx.webp)

*Các loại statement*

#### Điều kiện tiên quyết

Trước khi chạy các ví dụ, cấu hình MySQL Connector/J trong project Java và tạo cơ sở dữ liệu và bảng sau.

```sql
CREATE DATABASE company;

USE company;

CREATE TABLE people (
    id INT PRIMARY KEY,
    name VARCHAR(100),
    age INT
);

INSERT INTO people VALUES
(1, 'Akshat', 25),
(2, 'Ravi', 30),
(3, 'Rahul', 25);
```

Mọi ví dụ đều dùng cùng cơ sở dữ liệu và bảng này. Thay `your_password` bằng mật khẩu MySQL của bạn.

#### 1. Statement

Interface `Statement` thực thi câu lệnh SQL mà không gắn tham số. Nó phù hợp với các câu SQL cố định, không cần dữ liệu đầu vào từ bên ngoài.

**Cú pháp:**

```java
Statement st = con.createStatement();
```

**Ví dụ:** lấy bản ghi bằng `Statement`.

```java
import java.sql.*;

class Geeks {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/company";
        String user = "root";
        String password = "your_password";

        String query = "SELECT name, age FROM people ORDER BY id";

        try (Connection con = DriverManager.getConnection(url, user, password);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            // Process the results
            while (rs.next()) {
                System.out.println("Name: " + rs.getString("name")
                        + ", Age: " + rs.getInt("age"));
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
```

**Kết quả:**

```text
Name: Akshat, Age: 25
Name: Ravi, Age: 30
Name: Rahul, Age: 25
```

**Giải thích:** phương thức `createStatement()` tạo một đối tượng `Statement`. Phương thức `executeQuery()` thực thi truy vấn SQL và trả về kết quả.

Tránh nối chuỗi dữ liệu người dùng không đáng tin vào câu SQL, vì điều đó có thể dẫn tới SQL injection.

#### 2. PreparedStatement

Interface `PreparedStatement` biểu diễn một câu SQL được chuẩn bị trước, hỗ trợ gắn tham số bằng các placeholder `?`. Nó cho phép thực thi lặp lại cùng một câu lệnh với các giá trị tham số khác nhau.

**Cú pháp:**

```java
String query = "SELECT name FROM people WHERE age = ?";
PreparedStatement ps = con.prepareStatement(query);
ps.setInt(1, 25);
```

**Ví dụ:** lấy bản ghi bằng truy vấn có tham số.

```java
import java.sql.*;

class Geeks{
    public static void main(String[] args){
        String url = "jdbc:mysql://localhost:3306/company";
        String user = "root";
        String password = "your_password";

        String query = "SELECT name FROM people WHERE age = ? ORDER BY id";

        try (Connection con = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = con.prepareStatement(query)){

            // Bind the parameter value
            ps.setInt(1, 25);

            try (ResultSet rs = ps.executeQuery()){
                while (rs.next()){
                    System.out.println("Name: " + rs.getString("name"));
                }
            }

        } catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }
}
```

**Kết quả:**

```text
Name: Akshat
Name: Rahul
```

**Giải thích:** phương thức `setInt()` gắn giá trị tuổi vào placeholder thứ nhất. Truy vấn lấy những người có tuổi bằng 25.

`PreparedStatement` giúp ngăn SQL injection khi các giá trị từ bên ngoài được truyền qua tham số được gắn.

*Ghi chú của người dịch: chỉ giá trị mới gắn được qua `?`; tên bảng, tên cột hay từ khóa như `ASC`/`DESC` không thể là tham số. Nếu những phần đó phụ thuộc vào đầu vào người dùng, phải kiểm tra theo danh sách giá trị cho phép (whitelist) trước khi ghép vào câu SQL.*

#### 3. CallableStatement

Interface `CallableStatement` thực thi các stored procedure được định nghĩa trong cơ sở dữ liệu. Nó kế thừa `PreparedStatement` và hỗ trợ các tham số IN, OUT và INOUT.

**Cú pháp:**

```java
CallableStatement cs = con.prepareCall("{call GetPeopleInfo()}");
```

**Ví dụ:**

Lấy bản ghi bằng một stored procedure.

Trước hết, tạo stored procedure trong MySQL.

```sql
USE company;

DELIMITER //

CREATE PROCEDURE GetPeopleInfo()
BEGIN
    SELECT name, age FROM people ORDER BY id;
END //

DELIMITER ;
```

**Chương trình Java:**

```java
import java.sql.*;

class Geeks{
    public static void main(String[] args){
        String url = "jdbc:mysql://localhost:3306/company";
        String user = "root";
        String password = "your_password";

        String query = "{call GetPeopleInfo()}";

        try (Connection con = DriverManager.getConnection(url, user, password);
             CallableStatement cs = con.prepareCall(query);
             ResultSet rs = cs.executeQuery()){

            // Process stored procedure results
            while (rs.next()){
                System.out.println("Name: " + rs.getString("name")
                        + ", Age: " + rs.getInt("age"));
            }

        } catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }
}
```

**Kết quả:**

```text
Name: Akshat, Age: 25
Name: Ravi, Age: 30
Name: Rahul, Age: 25
```

**Giải thích:** phương thức `prepareCall()` chuẩn bị một lời gọi stored procedure. Phương thức `executeQuery()` thực thi procedure và lấy tập kết quả của nó.

*Ghi chú của người dịch: với tham số OUT, cần đăng ký trước khi thực thi bằng `cs.registerOutParameter(index, Types.INTEGER)` rồi đọc bằng `cs.getInt(index)` sau khi gọi `execute()`.*

#### Các phương thức thực thi của JDBC statement

Cả ba interface statement đều cung cấp các phương thức để thực thi câu SQL.

| Phương thức | Mô tả | Kiểu trả về |
|---|---|---|
| `executeQuery()` | Thực thi câu SQL trả về một tập kết quả duy nhất. | `ResultSet` |
| `executeUpdate()` | Thực thi câu DML hoặc câu SQL không trả về tập kết quả, như DDL. | `int` |
| `execute()` | Thực thi câu SQL có thể trả về các loại kết quả khác nhau. | `boolean` |

Phương thức `execute()` trả về `true` nếu kết quả đầu tiên là một `ResultSet`, và `false` nếu đó là số dòng bị cập nhật hoặc không có kết quả.

**Lưu ý:** các phương thức thực thi của `Statement` nhận một chuỗi SQL, còn `PreparedStatement` và `CallableStatement` dùng câu SQL hoặc lời gọi procedure đã chỉ định lúc tạo chúng.

#### Khác biệt giữa Statement, PreparedStatement và CallableStatement

| Đặc điểm | Statement | PreparedStatement | CallableStatement |
|---|---|---|---|
| Mục đích | Thực thi SQL trực tiếp | Thực thi SQL có tham số | Thực thi stored procedure |
| Cách tạo | `createStatement()` | `prepareStatement()` | `prepareCall()` |
| Gắn tham số | Không hỗ trợ | Hỗ trợ tham số đầu vào | Hỗ trợ tham số IN, OUT và INOUT |
| Tái sử dụng | Thực thi được nhiều câu SQL khác nhau | Dùng lại câu SQL đã chuẩn bị với giá trị khác | Dùng lại lời gọi stored procedure |
| Hiệu năng | Phù hợp cho việc thực thi thỉnh thoảng | Có thể cải thiện hiệu năng khi thực thi lặp lại | Phụ thuộc vào procedure và cơ sở dữ liệu |
| Chống SQL injection | Không an toàn khi nối chuỗi đầu vào không tin cậy | Hỗ trợ gắn tham số an toàn | Hỗ trợ gắn tham số an toàn |
| Giá trị trả về | Tập kết quả hoặc số dòng cập nhật | Tập kết quả hoặc số dòng cập nhật | Tập kết quả, số dòng cập nhật và tham số đầu ra |
| Trường hợp dùng | Câu SQL cố định | Truy vấn có dữ liệu đầu vào từ bên ngoài | Stored procedure của cơ sở dữ liệu |

`PreparedStatement` kế thừa `Statement`, còn `CallableStatement` kế thừa `PreparedStatement`.
