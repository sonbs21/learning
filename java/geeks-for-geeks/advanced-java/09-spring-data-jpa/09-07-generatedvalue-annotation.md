# Hibernate – Annotation @GeneratedValue trong JPA

> Nguồn: https://www.geeksforgeeks.org/advance-java/hibernate-generatedvalue-annotation-in-jpa/

`@GeneratedValue` là một annotation của [JPA](https://www.geeksforgeeks.org/java/jpa-introduction/) cho persistence provider biết cách sinh khóa chính của một entity. Nó cho phép tạo entity mà không cần tự gán ID.

- Dùng nó cùng [@Id](09-05-id-annotation.md) trên trường hoặc getter biểu diễn khóa chính.
- Để trống ID khi tạo một entity có khóa được sinh tự động.

## Các chiến lược sinh khóa

Thuộc tính `strategy` quyết định cách khóa chính được sinh ra. Nếu bỏ qua nó, provider dùng `GenerationType.AUTO`. Với generator kiểu sequence hoặc table có đặt tên, thuộc tính `generator` liên kết `@GeneratedValue` với cấu hình của generator đó.

![hybernate](https://media.geeksforgeeks.org/wp-content/uploads/20261205180522234571/hybernate.webp)

### 1. GenerationType.IDENTITY

Chiến lược IDENTITY dựa vào cơ sở dữ liệu để sinh khóa chính khi một dòng mới được chèn vào.

- Cần một cột cơ sở dữ liệu hỗ trợ tự sinh identity.
- Thường dùng với MySQL, PostgreSQL và SQL Server.

**Cú pháp**

```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
```

**Ví dụ:** entity `Employee` dùng ID do cơ sở dữ liệu sinh ra khi chèn một dòng mới.

```java
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Employee{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long empId;

    private String employeeName;
    private String employeeQualification;
}
```

**Giải thích:**

- `@Id` ánh xạ `empId` làm khóa chính của `Employee`.
- Khi persistence provider chèn một dòng employee, cơ sở dữ liệu sinh ID và provider gán nó vào `empId`.
- Nếu bạn tự tạo schema, hãy khai báo cột được ánh xạ tới `empId` là cột identity hoặc auto-increment.

### 2. GenerationType.SEQUENCE

Chiến lược SEQUENCE lấy giá trị khóa chính từ một sequence của cơ sở dữ liệu. Sequence là một đối tượng cơ sở dữ liệu sinh ra các giá trị số độc lập với bảng entity.

- Cho phép provider lấy định danh trước khi chèn dòng.
- Được hỗ trợ bởi các cơ sở dữ liệu có sequence gốc, như PostgreSQL và Oracle.

**Cú pháp**

```java
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE)
private Long id;
```

**Ví dụ:** entity `Department` dùng `@SequenceGenerator` để lấy ID từ `department_seq`.

```java
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;

@Entity
public class Department{
    @Id
    @SequenceGenerator(
        name = "departmentIdGenerator",
        sequenceName = "department_seq",
        allocationSize = 1
    )
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "departmentIdGenerator"
    )
    private Long departmentId;

    private String departmentName;
}
```

**Giải thích:**

- `generator = "departmentIdGenerator"` liên kết `@GeneratedValue` với `@SequenceGenerator` có tên tương ứng.
- `sequenceName = "department_seq"` xác định sequence cơ sở dữ liệu cung cấp giá trị cho `departmentId`.
- `allocationSize = 1` cấu hình generator cấp phát mỗi lần một ID. Nếu bạn tự quản lý schema, hãy tạo `department_seq` với thiết lập tương ứng.

### 3. GenerationType.TABLE

Chiến lược TABLE dùng một bảng cơ sở dữ liệu riêng để duy trì giá trị sinh khóa chính.

- Không cần cột identity gốc hay sequence của cơ sở dữ liệu.
- Cần thêm các thao tác cơ sở dữ liệu để quản lý việc cấp phát định danh.

**Cú pháp**

```java
@Id
@GeneratedValue(strategy = GenerationType.TABLE)
private Long id;
```

**Ví dụ:** entity `Project` dùng `@TableGenerator` để theo dõi việc cấp phát ID trong bảng `id_generator`.

```java
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.TableGenerator;

@Entity
public class Project{
    @Id
    @TableGenerator(
        name = "projectIdGenerator",
        table = "id_generator",
        pkColumnName = "entity_name",
        valueColumnName = "id_value",
        pkColumnValue = "project"
    )
    @GeneratedValue(
        strategy = GenerationType.TABLE,
        generator = "projectIdGenerator"
    )
    private Long projectId;

    private String projectName;
}
```

**Giải thích:**

- `generator = "projectIdGenerator"` liên kết `@GeneratedValue` với `@TableGenerator` có tên tương ứng.
- Provider dùng dòng có `entity_name` là `project` trong bảng `id_generator`.
- Provider cập nhật `id_value` khi cấp phát ID cho các entity `Project`. Các entity khác có thể dùng chung bảng generator này với khóa dòng khác.

### 4. GenerationType.AUTO (mặc định)

Chiến lược AUTO cho phép persistence provider chọn cơ chế sinh khóa chính phù hợp dựa trên kiểu định danh Java và khả năng của cơ sở dữ liệu.

- Với định danh kiểu số như `Long` và `Integer`, provider chọn giữa IDENTITY, SEQUENCE và TABLE.
- Với định danh kiểu `UUID` và `String`, AUTO tương đương với sinh UUID theo Jakarta Persistence 3.2.

**Cú pháp**

```java
@Id
@GeneratedValue(strategy = GenerationType.AUTO)
private Long id;
```

**Ví dụ:** entity `Product` dùng chiến lược AUTO mặc định bằng cách bỏ qua thuộc tính `strategy`.

```java
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class Product{
    @Id
    @GeneratedValue
    private Long productId;

    private String productName;
}
```

**Giải thích:**

- Provider chọn một chiến lược cho khóa chính `productId` kiểu `Long`.
- Tùy chiến lược được chọn, schema cơ sở dữ liệu có thể cần một cột identity, một sequence hoặc một bảng generator. Nếu bạn tự quản lý schema, hãy kiểm tra provider của bạn cần tài nguyên nào.

### 5. GenerationType.UUID

Được giới thiệu trong Jakarta Persistence 3.1, chiến lược UUID sinh định danh duy nhất toàn cục (universally unique identifier) cho khóa chính của entity.

- Hỗ trợ thuộc tính khóa chính kiểu `java.util.UUID` và `String`.
- Hữu ích trong ứng dụng phân tán, nơi nhiều instance sinh định danh độc lập với nhau.

**Cú pháp**

```java
@Id
@GeneratedValue(strategy = GenerationType.UUID)
private String id;
```

**Ví dụ:** entity này dùng một trường `String` để giữ UUID được sinh ra.

```java
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class UserAccount{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String userId;

    private String username;
}
```

**Giải thích:**

- Provider gán một chuỗi UUID cho `userId`, ví dụ `123e4567-e89b-12d3-a456-426614174000`. Giá trị thực tế khác nhau với mỗi entity mới.
- UUID hữu ích khi nhiều instance ứng dụng cần sinh ID độc lập.
- Kiểu cột SQL phụ thuộc vào kiểu trường Java, cách ánh xạ của provider và cơ sở dữ liệu. Nếu UUID được lưu trong cột kiểu ký tự, provider mặc định dùng dạng chuỗi UUID chuẩn.
