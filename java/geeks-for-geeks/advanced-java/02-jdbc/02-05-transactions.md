# Transaction trong JDBC

> Nguồn: https://www.geeksforgeeks.org/java/transactions-in-jdbc/

Transaction trong JDBC cho phép nhiều thao tác SQL được thực thi như một đơn vị công việc duy nhất. Chúng duy trì tính toàn vẹn của dữ liệu bằng cách commit các thay đổi liên quan cùng nhau, hoặc rollback các thay đổi chưa commit khi một thao tác thất bại.

- Hỗ trợ quản lý transaction thủ công bằng `setAutoCommit(false)`, `commit()` và `rollback()`.
- Cung cấp savepoint và mức cô lập (isolation level) để điều khiển việc thực thi transaction và truy cập dữ liệu đồng thời.

#### Các tính chất ACID

Các tính chất ACID định nghĩa những đặc điểm cơ bản của một transaction cơ sở dữ liệu đáng tin cậy.

![transaction](https://media.geeksforgeeks.org/wp-content/uploads/20261209152653855566/transaction.webp)

- **Atomicity (tính nguyên tử):** đảm bảo mọi thao tác trong một transaction cùng được áp dụng hoặc không thao tác nào được áp dụng.
- **Consistency (tính nhất quán):** đảm bảo transaction giữ đúng các quy tắc và ràng buộc toàn vẹn của cơ sở dữ liệu.
- **Isolation (tính cô lập):** điều khiển cách các transaction đồng thời tương tác với nhau theo mức cô lập đã cấu hình.
- **Durability (tính bền vững):** đảm bảo các thay đổi đã commit vẫn còn sau các sự cố hệ thống, trong phạm vi bảo đảm độ bền của cơ sở dữ liệu.

#### Auto-commit trong JDBC

Mặc định, một kết nối JDBC hoạt động ở chế độ auto-commit. Mỗi câu SQL được tự động commit khi nó hoàn thành thành công.

Để gom nhiều câu SQL vào một transaction, hãy tắt auto-commit.

**Cú pháp:**

```java
conn.setAutoCommit(false);
```

Điều này cho phép ứng dụng tự quyết định lúc nào commit hoặc rollback transaction.

- Gom nhiều câu SQL vào một transaction duy nhất.
- Giúp duy trì tính nhất quán dữ liệu khi các thao tác phụ thuộc lẫn nhau.
- Cho phép commit các thay đổi bằng `commit()` hoặc hoàn tác bằng `rollback()` nếu một thao tác thất bại.

**Lưu ý:** tắt auto-commit cho phép quản lý transaction thủ công trên kết nối JDBC hiện tại. Nó không cung cấp quản lý transaction phân tán trên nhiều cơ sở dữ liệu hay tài nguyên.

#### Cách transaction JDBC hoạt động

![transaction2](https://media.geeksforgeeks.org/wp-content/uploads/20261209152816830051/transaction2.webp)

- Thiết lập kết nối cơ sở dữ liệu và tắt auto-commit.
- Thực thi các thao tác SQL cần thiết.
- Gọi `commit()` nếu mọi thao tác hoàn thành thành công.
- Gọi `rollback()` nếu một thao tác thất bại trước khi transaction được commit.
- Đóng các tài nguyên cơ sở dữ liệu.

#### Các bước cài đặt transaction JDBC

Ví dụ sau thực thi hai lệnh cập nhật nhân viên trong cùng một transaction. Cả hai lệnh cập nhật được commit cùng nhau, hoặc được rollback nếu một thao tác SQL thất bại trước khi commit.

##### Bước 1: Tạo cơ sở dữ liệu và bảng

Thực thi các lệnh SQL sau trong MySQL.

```sql
CREATE DATABASE jdbc_Transaction;

USE jdbc_Transaction;

CREATE TABLE employee (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    email VARCHAR(100),
    address VARCHAR(100)
) ENGINE=InnoDB;

INSERT INTO employee (name, email, address)
VALUES
('Aman', 'Aman@example.com', 'Haryana'),
('Rohit', 'Rohit@example.com', 'Delhi'),
('Ajay', 'Ajay@example.com', 'Gurgaon');
```

**Bảng trong cơ sở dữ liệu:**

![output_table](https://media.geeksforgeeks.org/wp-content/uploads/20251001122232849043/output_table.jpg)

*Bảng employee trước transaction*

##### Bước 2: Tạo project Maven và thêm dependency

Tạo một project Maven và thêm dependency MySQL Connector/J vào file `pom.xml`.

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.4.0</version>
</dependency>
```

**Lưu ý:** thay `YOUR_CURRENT_VERSION` bằng một phiên bản MySQL Connector/J ổn định, tương thích với môi trường Java và MySQL của bạn.

*Ghi chú của người dịch: đoạn XML ở trên đã ghi sẵn phiên bản `8.4.0`, không còn chỗ `YOUR_CURRENT_VERSION` nào; lưu ý này là phần sót lại từ phiên bản cũ của bài.*

##### Bước 3. Tạo lớp `EmployeeTransactionDemo`

Tạo một lớp Java tên `EmployeeTransactionDemo` để cập nhật địa chỉ của Aman và email của Rohit trong cùng một transaction.

`EmployeeTransactionDemo.java`:

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class EmployeeTransactionDemo {

    private static final String URL =
        "jdbc:mysql://localhost:3306/jdbc_Transaction";
    private static final String USER = "root";
    private static final String PASSWORD = "password";

    public static void main(String[] args) {

        String updateAddress =
            "UPDATE employee SET address = ? WHERE id = ?";

        String updateEmail =
            "UPDATE employee SET email = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)){

            conn.setAutoCommit(false);

            try{
                try (PreparedStatement stmt1 =
                         conn.prepareStatement(updateAddress);
                     PreparedStatement stmt2 =
                         conn.prepareStatement(updateEmail)){

                    stmt1.setString(1, "Chandigarh");
                    stmt1.setInt(2, 1);

                    stmt2.setString(1, "rohit_updated@example.com");
                    stmt2.setInt(2, 2);

                    // Validate both updates
                    if (stmt1.executeUpdate() != 1 ||
                        stmt2.executeUpdate() != 1) {

                        throw new SQLException("Employee update failed.");
                    }
                }

                conn.commit();
                System.out.println("Transaction committed successfully.");

            } catch (SQLException e){

                try {
                    conn.rollback();
                    System.out.println("Rollback completed.");
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }

                throw e;
            }

        } catch (SQLException e){
            e.printStackTrace();
            return;
        }

        System.out.println("Database connection closed.");
    }
}
```

**Giải thích:**

- `setAutoCommit(false)` bật chế độ quản lý transaction thủ công.
- `PreparedStatement` thứ nhất cập nhật địa chỉ của Aman thành Chandigarh.
- `PreparedStatement` thứ hai cập nhật email của Rohit thành `rohit_updated@example.com`.
- `commit()` lưu cả hai lệnh cập nhật vào cơ sở dữ liệu.
- `rollback()` cố gắng hoàn tác các thay đổi chưa commit khi xảy ra `SQLException`.
- Khối `finally` cố gắng đóng kết nối cơ sở dữ liệu.

*Ghi chú của người dịch: code không có khối `finally` nào; kết nối được đóng tự động nhờ try-with-resources ở ngoài cùng. Nhờ kiểm tra `executeUpdate() != 1`, nếu một trong hai id không tồn tại thì transaction cũng bị rollback, kể cả khi SQL không lỗi.*

##### Bước 4: Chạy chương trình

Chạy chương trình Java. Nếu cả hai lệnh cập nhật SQL và việc commit đều thành công, console hiển thị kết quả sau.

![out](https://media.geeksforgeeks.org/wp-content/uploads/20251001121541091809/out.png)

*Kết quả*

**Bảng trong cơ sở dữ liệu sau transaction:**

Các thay đổi trên bảng `employee` (cập nhật địa chỉ của Aman và email của Rohit) chỉ xuất hiện trong cơ sở dữ liệu nếu transaction được commit thành công.

![out](https://media.geeksforgeeks.org/wp-content/uploads/20251001122037005392/out.png)

*Kết quả*

Sau khi commit thành công, địa chỉ của Aman đổi thành Chandigarh và email của Rohit đổi thành `rohit_updated@example.com`.

**Lưu ý:** transaction JDBC cần cơ sở dữ liệu hỗ trợ thao tác transaction. Trong MySQL, hãy dùng storage engine có hỗ trợ transaction như InnoDB.

*Ghi chú của người dịch: phần đầu bài có nhắc savepoint nhưng không có ví dụ. Cách dùng cơ bản: `Savepoint sp = conn.setSavepoint();` rồi `conn.rollback(sp);` để chỉ hoàn tác các thay đổi sau savepoint đó.*

#### Các mức cô lập transaction trong JDBC

Mức cô lập điều khiển cách các transaction tương tác khi truy cập đồng thời vào dữ liệu dùng chung.

| Mức cô lập | Dirty read | Non-repeatable read | Phantom read |
|---|---|---|---|
| `TRANSACTION_READ_UNCOMMITTED` | Có thể xảy ra | Có thể xảy ra | Có thể xảy ra |
| `TRANSACTION_READ_COMMITTED` | Được ngăn | Có thể xảy ra | Có thể xảy ra |
| `TRANSACTION_REPEATABLE_READ` | Được ngăn | Được ngăn | Có thể xảy ra |
| `TRANSACTION_SERIALIZABLE` | Được ngăn | Được ngăn | Được ngăn |

Đây là các bảo đảm cô lập theo chuẩn. Cài đặt thực tế của từng cơ sở dữ liệu có thể cung cấp bảo đảm mạnh hơn.

**Cú pháp:**

```java
conn.setTransactionIsolation(
    Connection.TRANSACTION_READ_COMMITTED
);
```

Mức cô lập mặc định và các mức được hỗ trợ phụ thuộc vào cơ sở dữ liệu.

*Ghi chú của người dịch: ví dụ, mức mặc định của MySQL InnoDB là `REPEATABLE READ`, còn của PostgreSQL và Oracle là `READ COMMITTED`.*
