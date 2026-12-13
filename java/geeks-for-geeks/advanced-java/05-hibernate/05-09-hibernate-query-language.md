# Hibernate Query Language (HQL)

> Nguồn: https://www.geeksforgeeks.org/java/hibernate-query-language/

[Hibernate](05-01-introduction-to-hibernate.md) Query Language (HQL) là một ngôn ngữ truy vấn hướng đối tượng dùng để làm việc với cơ sở dữ liệu qua Hibernate. Khác với [SQL](https://www.geeksforgeeks.org/sql/sql-concepts-and-queries/), nó làm việc với các lớp entity và thuộc tính của chúng thay vì bảng và cột. Nó độc lập với cơ sở dữ liệu, vì Hibernate tự động chuyển HQL thành SQL.

- Độc lập với cơ sở dữ liệu: cùng một câu HQL chạy được trên nhiều cơ sở dữ liệu khác nhau.
- Hỗ trợ join, hàm tổng hợp, nhóm (grouping), sắp xếp, truy vấn con (subquery), …
- Hỗ trợ truy vấn theo kế thừa: truy vấn trên lớp cha có thể bao gồm cả các entity của lớp con.
- Thuộc tính trong HQL ánh xạ trực tiếp tới trường của lớp Java, không phải tên cột.

![hql](https://media.geeksforgeeks.org/wp-content/uploads/20260325161459578744/hql.webp)

*HQL*

Interface `Query` cung cấp các phương thức và khả năng hướng đối tượng để biểu diễn và thao tác với các truy vấn HQL.

**Lưu ý:** các từ khóa HQL (FROM, SELECT, WHERE) không phân biệt hoa thường, nhưng tên lớp entity và tên thuộc tính thì có phân biệt.

### Các mệnh đề của HQL

Có nhiều mệnh đề HQL để làm việc với cơ sở dữ liệu quan hệ; một số được liệt kê dưới đây:

#### 1. Mệnh đề FROM

Dùng để nạp toàn bộ đối tượng persistent vào bộ nhớ, tức là lấy về các đối tượng (entity) hoàn chỉnh từ cơ sở dữ liệu.

- Lấy đầy đủ dữ liệu của entity
- Làm việc với tên lớp, không phải tên bảng

```java
String hib = "FROM Student";
Query<Student> query = session.createQuery(hib, Student.class);
List results = query.list();
```

#### 2. Mệnh đề SELECT

Mệnh đề SELECT được dùng khi chỉ cần một vài thuộc tính của đối tượng thay vì toàn bộ đối tượng, tức là lấy các thuộc tính cụ thể.

- Cải thiện hiệu năng nhờ chỉ chọn một số trường
- Trả về dữ liệu một phần (cột/thuộc tính)

```java
String hib = "SELECT s.name FROM Student s";
Query<String> query = session.createQuery(hib, String.class);
List<String> results = query.list();
```

#### 3. Mệnh đề WHERE

Việc lọc bản ghi được thực hiện bằng mệnh đề WHERE. Nó dùng để chỉ lấy các bản ghi thỏa một tập tiêu chí.

- Chỉ lấy dữ liệu khớp điều kiện
- Hỗ trợ các toán tử (`=`, `>`, `<`, …)

```java
String hib = "FROM Student S WHERE S.id = 5";
Query<Student> query = session.createQuery(hib, Student.class);
List results = query.list();
```

#### 4. Mệnh đề ORDER BY

Mệnh đề ORDER BY dùng để sắp xếp kết quả của một truy vấn HQL.

- Hỗ trợ ASC (tăng dần) và DESC (giảm dần)
- Áp dụng trên thuộc tính của entity

```java
String hib = "FROM Student S WHERE S.id > 5 ORDER BY S.id DESC";
Query<Student> query = session.createQuery(hib, Student.class);
List results = query.list();
```

**Lưu ý:**

- `ORDER BY ... DESC` sắp xếp giảm dần
- `ORDER BY ... ASC` sắp xếp tăng dần

#### 5. Mệnh đề UPDATE

Mệnh đề UPDATE cần khi muốn cập nhật giá trị của một thuộc tính, tức là cập nhật dữ liệu entity trong cơ sở dữ liệu.

- Sửa các bản ghi có sẵn
- Hỗ trợ tham số có tên (named parameter)

```java
String hib = "UPDATE Student SET name = :n WHERE roll = :i";
Query query = session.createQuery(hib);
query.setParameter("n", "John");
query.setParameter("i", 23);
int status = query.executeUpdate();
System.out.println(status);
```

#### 6. Mệnh đề DELETE

Xóa các dòng (entity) khỏi cơ sở dữ liệu theo một điều kiện.

- Xóa các dòng cụ thể theo điều kiện
- Hoạt động mà không cần nạp đối tượng

```java
String hib = "DELETE FROM Student WHERE id=10";
Query<Student> query = session.createQuery(hib, Student.class);
query.executeUpdate();
```

*Ghi chú của người dịch: với Hibernate 6, không được truyền kiểu kết quả (`Student.class`) cho câu lệnh UPDATE/DELETE/INSERT; Hibernate sẽ báo lỗi vì truy vấn thay đổi dữ liệu không có kiểu kết quả. Dùng `session.createMutationQuery(hib).executeUpdate()` (Hibernate 6), hoặc `session.createQuery(hib)` không kèm kiểu như ở mục UPDATE (dạng này đã deprecated ở Hibernate 6). Câu lệnh thay đổi dữ liệu cũng phải chạy bên trong một transaction.*

#### 7. Mệnh đề INSERT

Cần khi muốn chèn giá trị vào quan hệ (bảng).

- Hỗ trợ chèn hàng loạt
- Dùng câu SELECT để lấy giá trị

```java
String hib ="INSERT INTO Student(firstName, lastName) " +
            "SELECT s.firstName, s.lastName FROM BackupStudent s";
Query query = session.createQuery(hib);
int result = query.executeUpdate();
```

### Phân trang bằng Query

Để phân trang bằng query, có hai phương thức; bảng dưới đây mô tả các phương thức đó.

1. `Query setMaxResults(int max)`: yêu cầu Hibernate lấy một số lượng phần tử nhất định.
2. `Query setFirstResult(int starting_no)`: nhận một số nguyên là vị trí dòng đầu tiên trong tập kết quả, bắt đầu từ dòng 0.

#### Ví dụ phân trang bằng HQL

Để lấy mỗi lần một ít dòng dữ liệu, ta dùng phân trang với HQL. Trong ví dụ này, ta lấy các dòng 5 tới 10.

```java
String hib = "FROM Student";
Query query=session.createQuery(hib);
query.setFirstResult(5);
query.setMaxResults(10);
List list=query.list();
```

Ví dụ trên trả về 10 bản ghi bắt đầu từ vị trí 5 (tức là dòng 6 tới 15, tính chỉ số từ 0).

*Ghi chú của người dịch: câu "lấy các dòng 5 tới 10" ở trên mâu thuẫn với code; `setMaxResults(10)` lấy **10** dòng, như câu giải thích ngay sau code. Muốn lấy đúng dòng thứ 6 tới 10 thì dùng `setMaxResults(5)`. Nên có `ORDER BY` khi phân trang, nếu không thứ tự dòng không được đảm bảo. Xem thêm bài [Phân trang](05-12-pagination.md).*

### Các hàm tổng hợp

Giống SQL, HQL có nhiều hàm tổng hợp; một số được nêu dưới đây.

#### Average (trung bình)

Tìm điểm trung bình.

- Làm việc với dữ liệu số
- Trả về một kết quả duy nhất

```java
String hib = "SELECT AVG(marks) FROM Student";
Query q=session.createQuery(hib);
```

#### Max (lớn nhất)

Tìm điểm cao nhất trong mọi điểm.

- Hữu ích cho truy vấn lấy giá trị lớn nhất
- Làm việc với số/ngày

```java
String hib = "SELECT MAX(marks) FROM Student";
Query q=session.createQuery(hib);
```

#### Min (nhỏ nhất)

Tìm điểm thấp nhất trong mọi điểm.

- Lấy giá trị nhỏ nhất
- Làm việc với số/ngày

```java
String hib = "SELECT MIN(marks) FROM Student";
Query q=session.createQuery(hib);
```

#### Count (đếm)

Đếm số id hiện có.

- Trả về tổng số dòng
- Thường dùng kèm điều kiện

```java
String hib = "SELECT COUNT(id) FROM Student";
Query q=session.createQuery(hib);
```

#### Sum (tổng)

Tính tổng điểm của mọi sinh viên.

- Làm việc với trường số
- Trả về kết quả tổng hợp

```java
String hib = "SELECT SUM(marks) FROM Student";
Query q=session.createQuery(hib);
List<Integer> list=q.list();
System.out.println(list.get(0));
```

*Ghi chú của người dịch: các đoạn AVG/MAX/MIN/COUNT chỉ tạo truy vấn, chưa thực thi; cần gọi thêm `q.getSingleResult()` (hoặc `uniqueResult()`). Theo đặc tả JPA, `SUM` trên trường số nguyên trả về `Long`, `AVG` trả về `Double` và `COUNT` trả về `Long`, nên nên khai báo `List<Long>` thay vì `List<Integer>`, hoặc dùng `createQuery(hib, Long.class)`.*
