# Hibernate – Phân trang

> Nguồn: https://www.geeksforgeeks.org/java/hibernate-pagination/

Phân trang (pagination) trong HQL là kỹ thuật lấy một số lượng bản ghi giới hạn từ một tập dữ liệu lớn. Nó chia kết quả thành các trang nhỏ hơn thay vì nạp toàn bộ dữ liệu cùng lúc. Nó dùng `setFirstResult()` và `setMaxResults()` để cải thiện hiệu năng và hiệu quả.

- Dùng `setFirstResult()` để xác định vị trí bắt đầu (tính từ 0)
- Dùng `setMaxResults()` để giới hạn số bản ghi
- Giúp lấy dữ liệu theo từng trang
- Cải thiện hiệu năng ứng dụng
- Giảm tải bộ nhớ và server

#### Quy trình phân trang

**1. Tạo truy vấn HQL**

- Viết truy vấn để lấy dữ liệu
- Ví dụ: `FROM Employee`

```java
String hql = "FROM User";
Query query = session.createQuery(hql);
```

**2. Đặt vị trí bắt đầu**

- Dùng `setFirstResult()`
- Xác định nơi bắt đầu lấy dữ liệu

```java
int firstResult = 20;
query.setFirstResult(firstResult);
```

**3. Đặt số kết quả tối đa**

- Dùng `setMaxResults()`
- Xác định số bản ghi cần lấy

```java
int maxResults = 10;
query.setMaxResults(maxResults);
```

**4. Thực thi truy vấn**

- Dùng `list()` hoặc `getResultList()`
- Lấy dữ liệu đã được phân trang

```java
List<User> users = query.list();
```

**5. Hiển thị kết quả**

- Hiển thị dữ liệu trên giao diện (bảng/danh sách)
- Thêm điều hướng (nút Next/Previous)

#### Ví dụ

Nếu bảng Employee có hàng nghìn bản ghi, nạp tất cả cùng lúc sẽ chậm. Phân trang giúp chỉ lấy một số bản ghi giới hạn cho mỗi trang. Điều này cải thiện hiệu năng và giúp hiển thị dữ liệu nhanh, hiệu quả hơn.

```java
// Calculate pagination parameters
int pageNumber = 1;
int pageSize = 10;
int firstResult = (pageNumber - 1) * pageSize;

// Create a HQL query to retrieve employees
String hql = "FROM Employee";
Query query = session.createQuery(hql);

// Set pagination parameters
query.setFirstResult(firstResult);
query.setMaxResults(pageSize);

// Retrieve employees from the database
List<Employee> employees = query.list();

// Display employees on the current page
for (Employee employee : employees) {
    System.out.println(employee.getName() + " - " + employee.getSalary());
}
```

**Giải thích:** tính số trang và kích thước trang, sau đó tạo một truy vấn HQL lấy dữ liệu Employee. Dùng `setFirstResult()` và `setMaxResults()` để áp dụng phân trang. Chỉ lấy và hiển thị một số bản ghi giới hạn cho mỗi trang để có hiệu năng tốt hơn.

*Ghi chú của người dịch:*

- *Nên thêm `ORDER BY` (ví dụ `FROM Employee e ORDER BY e.id`); nếu không, cơ sở dữ liệu không đảm bảo thứ tự dòng, và cùng một trang có thể trả về dữ liệu khác nhau giữa các lần gọi.*
- *Với Hibernate 6, nên dùng truy vấn có kiểu, ví dụ `session.createSelectionQuery(hql, Employee.class)`, thay cho `Query` kiểu thô; `createQuery(String)` không kèm kiểu đã deprecated.*
- *Để hiển thị tổng số trang, cần thêm một truy vấn đếm riêng (`SELECT COUNT(e) FROM Employee e`).*

#### Lợi ích của phân trang

- **Trang tải nhanh hơn:** nhờ giới hạn lượng dữ liệu nạp mỗi lần, phân trang có thể cải thiện hiệu năng của trang web, giảm thời gian tải và cải thiện trải nghiệm người dùng.
- **Trải nghiệm người dùng tốt hơn:** nhờ chia dữ liệu thành các trang nhỏ, người dùng dễ duyệt dữ liệu và tìm thông tin họ cần hơn.
- **Giảm tải cho server:** nhờ giới hạn lượng dữ liệu nạp mỗi lần, phân trang có thể giảm áp lực lên server và cải thiện khả năng mở rộng.
