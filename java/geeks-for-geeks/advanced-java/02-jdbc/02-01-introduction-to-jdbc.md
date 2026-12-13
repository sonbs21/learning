# Giới thiệu JDBC

> Nguồn: https://www.geeksforgeeks.org/java/introduction-to-jdbc/

JDBC (Java Database Connectivity) là một API chuẩn của Java cho phép ứng dụng Java kết nối và làm việc với các cơ sở dữ liệu quan hệ. Nó cung cấp các phương thức để thực thi truy vấn SQL, lấy kết quả và thực hiện các thao tác với cơ sở dữ liệu như thêm, cập nhật và xóa dữ liệu.

- Hỗ trợ các thao tác SQL như SELECT, INSERT, UPDATE và DELETE.
- Làm việc với nhiều cơ sở dữ liệu quan hệ như MySQL, Oracle, PostgreSQL và SQL Server.
- Dùng JDBC driver để thiết lập giao tiếp giữa ứng dụng Java và cơ sở dữ liệu.

### Kiến trúc JDBC

JDBC API cung cấp các interface chuẩn, còn JDBC driver cài đặt phần giao tiếp riêng cho từng cơ sở dữ liệu.

![JDBC-Architecture](https://media.geeksforgeeks.org/wp-content/uploads/20250117153514606749/JDBC-Architecture.webp)

*Kiến trúc JDBC*

#### Các thành phần của JDBC:

**1. Ứng dụng (Application):** có thể là một ứng dụng Java hoặc một servlet giao tiếp với nguồn dữ liệu.

**2. JDBC API:** cho phép chương trình Java thực thi truy vấn SQL và lấy kết quả từ cơ sở dữ liệu. Một số thành phần chính của JDBC API gồm:

- Các interface như `Driver`, `ResultSet`, `RowSet`, `PreparedStatement` và `Connection`, giúp quản lý các tác vụ cơ sở dữ liệu khác nhau.
- Các lớp như `DriverManager`, `Types`, `Blob` và `Clob`, giúp quản lý kết nối cơ sở dữ liệu.

**3. DriverManager:** dùng các driver riêng của từng cơ sở dữ liệu để thiết lập kết nối giữa ứng dụng Java và cơ sở dữ liệu.

**4. JDBC driver:** JDBC driver là các bộ chuyển đổi (adapter), chuyển request từ chương trình Java thành giao thức mà hệ quản trị cơ sở dữ liệu hiểu được.

*Ghi chú của người dịch: `Blob` và `Clob` thực ra là interface (không phải lớp), dùng cho dữ liệu nhị phân và văn bản lớn, không liên quan tới việc quản lý kết nối.*

### Các mô hình xử lý của JDBC

Kiến trúc JDBC gồm [mô hình xử lý hai tầng và ba tầng](https://www.geeksforgeeks.org/dbms/dbms-architecture-2-level-3-level/) để truy cập cơ sở dữ liệu, như mô tả dưới đây:

#### 1. Kiến trúc hai tầng

Ứng dụng Java giao tiếp trực tiếp với cơ sở dữ liệu qua JDBC driver. Nó gửi truy vấn tới cơ sở dữ liệu, rồi kết quả được gửi lại cho ứng dụng. Ví dụ, trong mô hình client/server, máy của người dùng đóng vai trò client giao tiếp với một server cơ sở dữ liệu từ xa.

**Cấu trúc:**

```
Client Application (Java) -> JDBC Driver -> Database
```

#### 2. Kiến trúc ba tầng

Trong mô hình này, truy vấn của người dùng được gửi tới các dịch vụ ở tầng giữa, tầng này làm việc với cơ sở dữ liệu. Kết quả từ cơ sở dữ liệu được tầng giữa xử lý rồi gửi lại cho người dùng.

**Cấu trúc:**

```
Client Application -> Application Server -> JDBC Driver -> Database
```

### Các JDBC driver

JDBC driver là các adapter phía client (được cài trên máy client, không phải trên server) chuyển request từ chương trình Java thành giao thức mà hệ quản trị cơ sở dữ liệu hiểu được. Có 4 loại JDBC driver:

- Driver loại 1 hay driver cầu nối JDBC-ODBC
- Driver loại 2 hay driver Native-API (một phần viết bằng Java)
- Driver loại 3 hay driver Network Protocol (hoàn toàn bằng Java)
- Driver loại 4 hay driver Thin (hoàn toàn bằng Java) – loại được dùng rộng rãi. Các driver cũ như cầu nối JDBC-ODBC đã bị deprecated và không còn được hỗ trợ trong các phiên bản Java hiện đại.

*Ghi chú của người dịch: "phía client" ở đây nghĩa là phía ứng dụng gọi tới cơ sở dữ liệu; trong kiến trúc ba tầng, driver nằm trên application server chứ không phải trên máy người dùng. Cầu nối JDBC-ODBC đã bị gỡ hẳn khỏi JDK từ Java 8. Driver MySQL Connector/J và PostgreSQL JDBC đều là loại 4.*

### Luồng làm việc JDBC cơ bản

Một chương trình JDBC điển hình theo các bước sau:

- Thêm dependency JDBC driver của cơ sở dữ liệu.
- Thiết lập kết nối cơ sở dữ liệu.
- Tạo một `Statement` hoặc `PreparedStatement`.
- Thực thi truy vấn SQL.
- Xử lý `ResultSet` với các truy vấn trả về dữ liệu.
- Commit hoặc rollback transaction khi cần.
- Đóng các tài nguyên JDBC.

**Ví dụ:**

```java
try (Connection con = DriverManager.getConnection(url, user, password);
     PreparedStatement ps = con.prepareStatement(
         "SELECT * FROM employee WHERE id = ?")) {

    ps.setInt(1, 101);

    try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            System.out.println(rs.getString("name"));
        }
    }
}
```

Câu lệnh try-with-resources tự động đóng các tài nguyên JDBC như `Connection`, `Statement` và `ResultSet`.

#### Các lớp và interface của JDBC

| Lớp/Interface | Mô tả |
|---|---|
| `DriverManager` | Quản lý JDBC driver và thiết lập kết nối cơ sở dữ liệu. |
| `Connection` | Biểu diễn một phiên làm việc với một cơ sở dữ liệu cụ thể. |
| `Statement` | Dùng để thực thi truy vấn SQL tĩnh. |
| `PreparedStatement` | Câu SQL được biên dịch trước, dùng cho truy vấn động có tham số. |
| `CallableStatement` | Dùng để thực thi stored procedure trong cơ sở dữ liệu. |
| `ResultSet` | Biểu diễn tập kết quả của một truy vấn, cho phép duyệt qua các dòng. |
| `SQLException` | Xử lý các ngoại lệ liên quan tới SQL trong các thao tác cơ sở dữ liệu. |

### Ưu điểm của JDBC

- Cung cấp một API chuẩn để kết nối cơ sở dữ liệu.
- Hỗ trợ nhiều hệ cơ sở dữ liệu quan hệ qua các driver riêng của từng cơ sở dữ liệu.
- Cho phép ứng dụng Java thực thi trực tiếp các câu lệnh SQL.
- Hỗ trợ transaction và điều khiển transaction.
- Cung cấp `PreparedStatement` cho các thao tác SQL có tham số.
- Hỗ trợ xử lý kết quả truy vấn qua `ResultSet`.
- Chạy được trên nhiều nền tảng khi có JDBC driver tương thích.

### Hạn chế của JDBC

- Cần một JDBC driver phù hợp cho cơ sở dữ liệu đích.
- Lập trình viên phải tự viết truy vấn SQL và quản lý tài nguyên cơ sở dữ liệu.
- Phải xử lý `SQLException`.
- Ứng dụng lớn có thể cần thêm các tầng cho connection pooling, quản lý transaction và ánh xạ dữ liệu.
- JDBC chỉ cung cấp truy cập cơ sở dữ liệu ở mức thấp so với các công nghệ cấp cao hơn như JPA và Spring Data (xem phần [Hibernate](../05-hibernate/05-01-introduction-to-hibernate.md) và [Spring JDBC](../10-spring-jdbc/10-03-jdbc-template.md)).

#### Bài viết liên quan

- [MySQL JDBC Connection](https://www.geeksforgeeks.org/java/establishing-jdbc-connection-in-java/)
