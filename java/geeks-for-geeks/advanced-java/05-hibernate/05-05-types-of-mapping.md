# Hibernate – Các kiểu ánh xạ

> Nguồn: https://www.geeksforgeeks.org/java/hibernate-types-of-mapping/

Ánh xạ (mapping) trong Hibernate định nghĩa cách các lớp entity Java, thuộc tính và quan hệ của chúng được biểu diễn trong các bảng của cơ sở dữ liệu quan hệ. [Hibernate](05-01-introduction-to-hibernate.md) dùng thông tin ánh xạ này để thực hiện các thao tác ORM.

- Hỗ trợ ánh xạ kiểu dữ liệu Java, collection và đối tượng nhúng (embedded) tới cột và bảng của cơ sở dữ liệu.
- Định nghĩa quan hệ giữa các entity bằng ánh xạ quan hệ (association) và khóa ngoại.

#### Các kiểu ánh xạ trong Hibernate

Hibernate hỗ trợ nhiều kiểu ánh xạ khác nhau tùy theo bản chất dữ liệu và quan hệ giữa các entity.

![htm1_1](https://media.geeksforgeeks.org/wp-content/uploads/20261211175804574509/htm1_1.webp)

##### 1. Ánh xạ giá trị cơ bản (basic value)

Ánh xạ giá trị cơ bản thường gắn một thuộc tính Java được lưu trữ với một cột duy nhất trong cơ sở dữ liệu. Hibernate xác định cách ánh xạ dựa trên kiểu Java (trừ khi được cấu hình tường minh), còn dialect của cơ sở dữ liệu quyết định kiểu cột SQL tương ứng.

**A. Kiểu nguyên thủy và các giá trị cơ bản khác**

Hibernate hỗ trợ ánh xạ kiểu nguyên thủy, lớp bao (wrapper), chuỗi và các kiểu dữ liệu Java phổ biến khác.

| Kiểu Java | Ánh xạ JDBC thường gặp |
|---|---|
| `byte` / `Byte` | TINYINT |
| `short` / `Short` | SMALLINT |
| `int` / `Integer` | INTEGER |
| `long` / `Long` | BIGINT |
| `float` / `Float` | FLOAT |
| `double` / `Double` | DOUBLE |
| `boolean` / `Boolean` | BOOLEAN |
| `char` / `Character` | CHAR |
| `String` | VARCHAR |
| `BigDecimal` | NUMERIC |
| `BigInteger` | NUMERIC |
| `byte[]` | VARBINARY |

Hibernate cũng hỗ trợ ánh xạ dạng chuỗi cho các kiểu như `Class<?>`, `Locale`, `Currency` và `TimeZone`.

**Ví dụ:** ánh xạ entity `Student` tới bảng `students`.

```java
import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private int age;

    private boolean active;

    protected Student(){
    }
}
```

![htm2_1](https://media.geeksforgeeks.org/wp-content/uploads/20261211180206606399/htm2_1.webp)

**Giải thích:**

- `@Entity` khai báo một entity được lưu trữ, còn `@Table` chỉ định bảng trong cơ sở dữ liệu.
- `@Id` xác định khóa chính, và `GenerationType.IDENTITY` dùng cột identity (tự tăng) của cơ sở dữ liệu để sinh định danh.
- Vì `@Id` được đặt trên một trường (field), Hibernate dùng cách truy cập theo trường (field access) để đọc và ghi các thuộc tính được lưu trữ.

**B. Ánh xạ ngày và giờ**

Hibernate hỗ trợ API `java.time` để ánh xạ giá trị ngày giờ tới cột của cơ sở dữ liệu quan hệ.

| Kiểu Java | Ánh xạ JDBC thường gặp |
|---|---|
| `LocalDate` | DATE |
| `LocalTime` | TIME |
| `LocalDateTime` | TIMESTAMP |

**Ví dụ:** ánh xạ các thuộc tính ngày giờ trong entity `Employee`.

```java
import java.time.LocalDate;
import java.time.LocalDateTime;

// Inside Employee entity
private LocalDate joiningDate;

private LocalDateTime lastUpdated;
```

**Giải thích:**

- `joiningDate` lưu một ngày theo lịch, không có phần giờ.
- `lastUpdated` lưu ngày và giờ, không có thông tin múi giờ.
- Hibernate ánh xạ trực tiếp các kiểu này mà không cần annotation `@Temporal`.

**C. Ánh xạ dữ liệu nhị phân và đối tượng lớn**

Hibernate hỗ trợ lưu dữ liệu nhị phân và nội dung văn bản lớn bằng annotation `@Lob`. Một `byte[]` thông thường thường ánh xạ tới VARBINARY, còn một `String` thông thường thường ánh xạ tới VARCHAR.

**Ví dụ:** ánh xạ nội dung file và mô tả dài.

```java
// Inside FileData entity
private String fileName;

@Lob
private byte[] fileData;

@Lob
private String description;
```

**Giải thích:**

- `fileName` lưu một giá trị chuỗi thông thường.
- `fileData` dùng ánh xạ đối tượng nhị phân lớn (BLOB).
- `description` dùng ánh xạ đối tượng ký tự lớn (CLOB).

Kiểu cột vật lý trong cơ sở dữ liệu phụ thuộc vào cơ sở dữ liệu và dialect Hibernate của nó.

**D. Ánh xạ enum**

Ánh xạ [enum](https://www.geeksforgeeks.org/java/enum-in-java/) lưu các hằng enum vào cột cơ sở dữ liệu bằng annotation `@Enumerated`.

| Kiểu ánh xạ | Mô tả |
|---|---|
| `EnumType.ORDINAL` | Lưu vị trí (số thứ tự) của hằng enum. |
| `EnumType.STRING` | Lưu tên của hằng enum. |

**Ví dụ:** ánh xạ vai trò người dùng bằng các hằng enum.

```java
enum Role{
    ADMIN, USER, GUEST
}

// Inside User entity
@Enumerated(EnumType.STRING)
private Role role;
```

**Giải thích:**

- `EnumType.STRING` lưu các giá trị như `ADMIN`, `USER` và `GUEST`.
- Việc sắp xếp lại thứ tự các hằng enum không làm thay đổi ý nghĩa của các giá trị đã lưu.

**Lưu ý:** ánh xạ dạng chuỗi thường được ưu tiên vì dễ bảo trì. Tuy nhiên, đổi tên một hằng enum đòi hỏi cập nhật các giá trị đã có trong cơ sở dữ liệu.

*Ghi chú của người dịch: nếu không ghi `@Enumerated`, mặc định là `ORDINAL`; khi đó thêm một hằng vào giữa enum sẽ làm sai lệch mọi dữ liệu đã lưu.*

##### 2. Ánh xạ quan hệ (association)

Ánh xạ quan hệ định nghĩa mối quan hệ giữa các entity được lưu trữ. Hibernate dùng khóa ngoại hoặc bảng nối trung gian (join table) để duy trì các quan hệ này trong cơ sở dữ liệu quan hệ.

**A. Ánh xạ một-một**

Quan hệ một-một gắn một instance của entity này với tối đa một instance của entity kia, và ngược lại. Nó được định nghĩa bằng annotation `@OneToOne`.

**Ví dụ:** một người dùng gắn với một hồ sơ (profile).

![htm3_1](https://media.geeksforgeeks.org/wp-content/uploads/20261211180306614626/htm3_1.webp)

```java
// Inside User entity
@OneToOne
@JoinColumn(name = "profile_id", unique = true)
private Profile profile;
```

**Giải thích:**

- `@OneToOne` định nghĩa quan hệ giữa `User` và `Profile`.
- `@JoinColumn` chỉ định cột khóa ngoại trong bảng `users`.
- `unique = true` khai báo một ràng buộc duy nhất, ngăn nhiều người dùng tham chiếu tới cùng một hồ sơ khi cơ sở dữ liệu áp dụng ràng buộc đó.

**B. Ánh xạ một-nhiều**

Quan hệ một-nhiều gắn một instance entity với không hoặc nhiều instance của entity khác. Nó được định nghĩa bằng annotation `@OneToMany`.

**Ví dụ:** một phòng ban có nhiều nhân viên.

![htm4_1](https://media.geeksforgeeks.org/wp-content/uploads/20261211180403132033/htm4_1.webp)

```java
// Inside Department entity
@OneToMany(mappedBy = "department")
private List<Employee> employees = new ArrayList<>();
```

**Giải thích:**

- Collection `employees` chứa các nhân viên thuộc phòng ban.
- `mappedBy = "department"` tham chiếu tới thuộc tính quan hệ trong entity `Employee`.
- `Department` là phía nghịch đảo (inverse side), còn `Employee` sở hữu quan hệ (owning side).

**C. Ánh xạ nhiều-một**

Quan hệ nhiều-một cho phép nhiều instance của một entity tham chiếu tới cùng một instance của entity khác. Nó được định nghĩa bằng annotation `@ManyToOne`.

**Ví dụ:** nhiều nhân viên thuộc cùng một phòng ban.

![htm5_1](https://media.geeksforgeeks.org/wp-content/uploads/20261211180451723243/htm5_1.webp)

```java
// Inside Employee entity
@ManyToOne
@JoinColumn(name = "department_id")
private Department department;
```

**Giải thích:**

- `@ManyToOne` thiết lập quan hệ giữa nhiều nhân viên và một phòng ban.
- `department_id` là cột khóa ngoại trong bảng nhân viên.
- `Employee` là phía sở hữu vì nó định nghĩa ánh xạ khóa ngoại.

**Lưu ý:** ánh xạ một-nhiều và nhiều-một cùng nhau tạo thành một quan hệ hai chiều. Thay đổi phải được thực hiện ở phía sở hữu (`Employee`) thì khóa ngoại trong cơ sở dữ liệu mới được cập nhật. Cả hai phía nên được giữ nhất quán trong bộ nhớ.

**D. Ánh xạ nhiều-nhiều**

Quan hệ nhiều-nhiều cho phép nhiều instance của một entity gắn với nhiều instance của entity khác. Nó được định nghĩa bằng annotation `@ManyToMany` và thường dùng một bảng nối trung gian.

**Ví dụ:** nhiều sinh viên đăng ký nhiều khóa học.

![htm6_1](https://media.geeksforgeeks.org/wp-content/uploads/20261211180544970664/htm6_1.webp)

```java
// Inside Student entity
@ManyToMany
@JoinTable(
    name = "student_course",
    joinColumns = @JoinColumn(name = "student_id"),
    inverseJoinColumns = @JoinColumn(name = "course_id")
)
private Set<Course> courses = new HashSet<>();
```

**Giải thích:**

- `@ManyToMany` định nghĩa quan hệ giữa sinh viên và khóa học.
- `@JoinTable` chỉ định bảng trung gian `student_course`.
- `joinColumns` định nghĩa khóa ngoại tham chiếu tới entity sở hữu `Student`.
- `inverseJoinColumns` định nghĩa khóa ngoại tham chiếu tới entity liên quan `Course`.

Với quan hệ hai chiều, entity `Course` định nghĩa phía nghịch đảo bằng thuộc tính `mappedBy`.

```java
// Inside Course entity
@ManyToMany(mappedBy = "courses")
private Set<Student> students = new HashSet<>();
```

**So sánh các ánh xạ quan hệ**

| Ánh xạ | Annotation | Quan hệ | Ví dụ |
|---|---|---|---|
| Một-một | `@OneToOne` | 1:1 | User và Profile |
| Một-nhiều | `@OneToMany` | 1:N | Department và các Employee |
| Nhiều-một | `@ManyToOne` | N:1 | Các Employee và Department |
| Nhiều-nhiều | `@ManyToMany` | M:N | Student và Course |

*Ghi chú của người dịch: ví dụ đầy đủ cho từng loại có ở các bài [một-một](05-06-one-to-one-mapping.md), [một-nhiều](05-07-one-to-many-mapping.md) và [nhiều-nhiều](05-08-many-to-many-mapping.md).*

##### 3. Ánh xạ collection

Ánh xạ collection cho phép entity lưu nhiều giá trị bằng các collection Java như `List`, `Set` và `Map`. Annotation `@ElementCollection` ánh xạ collection gồm các giá trị cơ bản hoặc đối tượng embeddable không có định danh entity riêng.

**Ví dụ:** ánh xạ nhiều số điện thoại của một sinh viên.

![htm7_1](https://media.geeksforgeeks.org/wp-content/uploads/20261211180651060932/htm7_1.webp)

```java
// Inside Student entity
@ElementCollection
@CollectionTable(
    name = "student_phones",
    joinColumns = @JoinColumn(name = "student_id")
)
@Column(name = "phone_number")
private Set<String> phoneNumbers = new HashSet<>();
```

**Giải thích:**

- `@ElementCollection` ánh xạ một collection các giá trị không phải entity.
- `@CollectionTable` chỉ định bảng dùng để lưu các phần tử của collection.
- `@JoinColumn` liên kết bảng collection với entity sở hữu.
- `@Column` chỉ định cột lưu từng số điện thoại.

Collection gồm các entity được ánh xạ bằng `@OneToMany` hoặc `@ManyToMany` thay vì `@ElementCollection`.

##### 4. Ánh xạ đối tượng nhúng (embedded)

Ánh xạ nhúng gom các thuộc tính liên quan vào một lớp Java dùng lại được mà không gán cho nó định danh entity riêng. Nó được định nghĩa bằng các annotation `@Embeddable` và `@Embedded`.

**Ví dụ:** nhúng thông tin địa chỉ vào entity `Customer`.

`Address.java`:

```java
import jakarta.persistence.Embeddable;

@Embeddable
public class Address{

    private String city;
    private String state;
    private String pinCode;
}
```

`Customer.java`:

```java
import jakarta.persistence.*;

@Entity
public class Customer{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Embedded
    private Address address;
}
```

![htm8_1](https://media.geeksforgeeks.org/wp-content/uploads/20261211180757616654/htm8_1.webp)

**Giải thích:**

- `@Embeddable` khai báo `Address` là một kiểu giá trị được lưu trữ, dùng lại được.
- `@Embedded` đưa các thuộc tính của `Address` vào ánh xạ của entity `Customer`.
- Mặc định, các thuộc tính địa chỉ được lưu trong bảng `customer` thay vì trong một bảng entity riêng.

##### 5. Ánh xạ kế thừa

Ánh xạ [kế thừa](https://www.geeksforgeeks.org/java/inheritance-in-java/) cho phép Hibernate biểu diễn cây phân cấp lớp Java trong các bảng của cơ sở dữ liệu quan hệ.

Annotation `@Inheritance` chỉ định chiến lược dùng để ánh xạ một cây kế thừa entity.

| Chiến lược | Mô tả |
|---|---|
| `SINGLE_TABLE` | Lưu toàn bộ cây kế thừa trong một bảng. |
| `JOINED` | Lưu thuộc tính của lớp cha và lớp con trong các bảng riêng, liên kết bằng khóa chính. |
| `TABLE_PER_CLASS` | Tạo một bảng cho mỗi lớp entity cụ thể, gồm cả các thuộc tính được kế thừa. |

**Ví dụ:** ánh xạ cây phân cấp `Employee` bằng chiến lược một bảng.

`Employee.java`:

```java
import jakarta.persistence.*;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "employee_type")
public class Employee{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
}
```

`PermanentEmployee.java`:

```java
import jakarta.persistence.*;

@Entity
@DiscriminatorValue("PERMANENT")
public class PermanentEmployee extends Employee{

    private double salary;
}
```

`ContractEmployee.java`:

```java
import jakarta.persistence.*;

@Entity
@DiscriminatorValue("CONTRACT")
public class ContractEmployee extends Employee{

    private double hourlyRate;
}
```

**Giải thích:**

- `@Inheritance` chỉ định rằng cây entity dùng một bảng cơ sở dữ liệu duy nhất.
- `@DiscriminatorColumn` xác định loại entity con mà mỗi dòng biểu diễn.
- `@DiscriminatorValue` gán giá trị phân biệt cho từng lớp con.

*Ghi chú của người dịch: xem thêm bài [Ánh xạ kế thừa](05-14-inheritance-mapping.md).*

#### Các annotation ánh xạ Hibernate thường dùng

| Annotation | Mục đích |
|---|---|
| `@Entity` | Khai báo một lớp entity được lưu trữ. |
| `@Table` | Chỉ định bảng cơ sở dữ liệu được ánh xạ. |
| `@Id` | Xác định khóa chính. |
| `@GeneratedValue` | Cấu hình cách sinh định danh. |
| `@Column` | Tùy chỉnh ánh xạ cột. |
| `@Basic` | Cấu hình ánh xạ thuộc tính cơ bản. |
| `@Transient` | Loại một thuộc tính khỏi việc lưu trữ. |
| `@Lob` | Ánh xạ giá trị nhị phân hoặc ký tự lớn. |
| `@Enumerated` | Cấu hình ánh xạ enum. |
| `@OneToOne` | Định nghĩa quan hệ một-một. |
| `@OneToMany` | Định nghĩa quan hệ một-nhiều. |
| `@ManyToOne` | Định nghĩa quan hệ nhiều-một. |
| `@ManyToMany` | Định nghĩa quan hệ nhiều-nhiều. |
| `@JoinColumn` | Chỉ định một cột nối, thường là khóa ngoại. |
| `@JoinTable` | Chỉ định một bảng quan hệ trung gian. |
| `@ElementCollection` | Ánh xạ collection gồm các giá trị cơ bản hoặc embeddable. |
| `@Embeddable` | Khai báo một kiểu embeddable. |
| `@Embedded` | Ánh xạ một đối tượng nhúng. |
| `@Inheritance` | Chỉ định chiến lược ánh xạ kế thừa entity. |

**Bài viết liên quan:**

- [Hibernate Annotations](05-04-hibernate-annotations.md)
- [Difference between Hibernate and JPA](https://www.geeksforgeeks.org/java/java-jpa-vs-hibernate/)
- [Hibernate Fetch Types (EAGER vs LAZY)](https://www.geeksforgeeks.org/java/hibernate-eager-lazy-loading/)
- [Cascade Types in Hibernate](https://www.geeksforgeeks.org/advance-java/hibernate-different-cascade-types/)
