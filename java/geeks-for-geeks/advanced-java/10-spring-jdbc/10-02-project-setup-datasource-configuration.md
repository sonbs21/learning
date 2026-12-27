# Spring JDBC: thiết lập project và cấu hình DataSource (ví dụ Spring JDBC)

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-jdbc-example/

Spring JDBC cung cấp một cách đơn giản hơn để làm việc với cơ sở dữ liệu quan hệ bằng cách giảm bớt code JDBC lặp đi lặp lại (boilerplate). Nó dùng `JdbcTemplate` để xử lý hiệu quả các việc thường gặp như quản lý kết nối, thực thi truy vấn và xử lý ngoại lệ.

- Không cần tự quản lý tài nguyên như đóng `Connection`, `Statement` và `ResultSet`.
- Cung cấp `JdbcTemplate` để thực thi truy vấn SQL và cập nhật dữ liệu một cách dễ dàng.
- Chuyển các SQL exception thành một hệ thống phân cấp exception thống nhất, dạng unchecked, để xử lý tốt hơn.

**Điều kiện tiên quyết:**

- Hiểu cơ bản về [JDBC](../02-jdbc/02-07-jdbc-tutorial.md)
- Đã cài đặt cơ sở dữ liệu MySQL
- IDE cho Java (IntelliJ IDEA hoặc Eclipse)
- Các file JAR của Spring và MySQL Connector

### Triển khai từng bước

#### Bước 1: Tạo project Java

- Tạo một project Java đơn giản trong IntelliJ IDEA hoặc Eclipse.
- Thiết lập cấu trúc project (thư mục `src`, các package, …).
- Đảm bảo Java đã được cấu hình đúng trong IDE.

#### Bước 2: Chuẩn bị cơ sở dữ liệu

- Tạo một cơ sở dữ liệu MySQL (ví dụ `studentdb`).
- Tạo một bảng (ví dụ `hostelstudentinfo`).
- Chèn vài bản ghi mẫu vào bảng để thử nghiệm.
- Kiểm tra dữ liệu bằng MySQL Workbench hoặc dòng lệnh.

![Data Inside our MySQL Database](https://media.geeksforgeeks.org/wp-content/uploads/20220209224257/jdbc1.PNG)

#### Bước 3: Tạo lớp DAO

- Tạo lớp `StudentDAO`.
- Khai báo các thuộc tính kết nối: `driver`, `url`, `username`, `password`.
- Dùng setter injection cho các thuộc tính này.
- Tạo phương thức `selectAllRows()` để lấy dữ liệu bằng JDBC.

```java
import java.sql.*;

// Main class
public class StudentDAO {

    // Class data members
    private String driver;
    private String url;
    private String userName;
    private String password;

    // Setter methods for dependency injection
    public void setDriver(String driver) {
        this.driver = driver;
    }
    public void setUrl(String url) {
        this.url = url;
    }
    public void setUserName(String userName) {
        this.userName = userName;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    // Method to fetch all student records
    public void selectAllRows() throws ClassNotFoundException, SQLException {
        System.out.println("Retrieving all student data..");

        // Load driver
        Class.forName(driver);

        // Establish connection
        Connection con = DriverManager.getConnection(url, userName, password);

        // Execute query
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM studentdb.hostelstudentinfo");

        while (rs.next()) {
            int studentId = rs.getInt(1);
            String studentName = rs.getString(2);
            double hostelFees = rs.getDouble(3);
            String foodType = rs.getString(4);

            System.out.println(studentId + " " + studentName + " " + hostelFees + " " + foodType);
        }

        // Close connection
        con.close();
    }
}
```

*Ghi chú của người dịch: dù bài giới thiệu `JdbcTemplate`, lớp DAO này thực chất dùng JDBC thuần (`DriverManager`, `Statement`, `ResultSet`), không dùng chút nào của Spring JDBC ngoài việc để Spring tiêm giá trị qua setter. Ngoài ra `Statement` và `ResultSet` không được đóng, còn `con.close()` sẽ bị bỏ qua nếu truy vấn ném ngoại lệ; nên dùng try-with-resources. Cách làm với `JdbcTemplate` thật sự có ở bài [Spring JDBC Template](10-03-jdbc-template.md).*

#### Bước 4: Thêm dependency (file JAR)

- Thêm JAR của Spring JDBC.
- Thêm JAR của MySQL Connector.
- Đảm bảo các thư viện đã được thêm đúng vào build path.
- Kiểm tra để chắc chắn không có lỗi thiếu dependency.

#### Bước 5: Cấu hình Spring bean (`beans.xml`)

- Định nghĩa bean `StudentDAO`.
- Tiêm các giá trị kết nối cơ sở dữ liệu bằng setter injection.
- Cấu hình: lớp driver, URL cơ sở dữ liệu, username và password.
- Đảm bảo khai báo XML schema đúng.

Cấu hình Spring (`beans.xml`):

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans/"
       xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
       xsi:schemaLocation="http://www.springframework.org/schema/beans/
        https://www.springframework.org/schema/beans/spring-beans.xsd">

    <bean id="studentDAO" class="StudentDAO">
        <property name="driver" value="com.mysql.cj.jdbc.Driver"/>
        <property name="url" value="jdbc:mysql://localhost:3306/studentdb"/>
        <property name="userName" value="root"/>
        <property name="password" value="your_password"/>
    </bean>

</beans>
```

*Ghi chú của người dịch: các namespace trong file XML này bị sai, Spring sẽ không đọc được file. Namespace phải viết chính xác `xmlns="http://www.springframework.org/schema/beans"` (không có dấu `/` ở cuối), `xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"` (là `http`, không phải `https`), và `xsi:schemaLocation="http://www.springframework.org/schema/beans https://www.springframework.org/schema/beans/spring-beans.xsd"`.*

#### Bước 6: Tạo lớp main

- Nạp Spring Application Context bằng `ClassPathXmlApplicationContext`.
- Lấy bean `StudentDAO` bằng `getBean()`.
- Gọi phương thức `selectAllRows()`.
- Chạy ứng dụng để lấy dữ liệu.

```java
// Importing required classes
import java.sql.SQLException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

// Main class
public class Main {
    public static void main(String[] args) throws SQLException, ClassNotFoundException {
        
        // Initialize Spring Application Context
        ApplicationContext context = new ClassPathXmlApplicationContext("beans.xml");

        // Retrieve bean
        StudentDAO studentDAO = context.getBean("studentDAO", StudentDAO.class);

        // Call method to fetch student records
        studentDAO.selectAllRows();
    }
}
```

**Kết quả:** sau khi chạy chương trình, kết quả sau sẽ được hiển thị:

```
Retrieving all student data..
1 Asish 300.5 Veg
2 Vicky 245.89 Non Veg
3 Anshul 123.67 Veg
```

Có thể thấy ta đã lấy dữ liệu thành công từ cơ sở dữ liệu MySQL.
