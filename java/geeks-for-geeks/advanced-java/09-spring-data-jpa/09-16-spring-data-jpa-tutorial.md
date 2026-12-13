# Hướng dẫn Spring Data JPA

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-data-jpa-tutorial/
>
> *Ghi chú của người dịch: đây là trang mục lục tổng hợp của GfG. Những link có bài đã dịch được trỏ về file trong repo này; các link còn lại vẫn trỏ về GfG (bài gốc tiếng Anh). Các bài của phần Spring Data JPA trong mục lục Advanced Java, theo thứ tự đọc:*
>
> 1. [Spring Data JPA là gì?](09-01-introduction-to-spring-data-jpa.md)
> 2. [Tạo project với Spring, MySQL, Spring Data JPA và Maven](09-02-project-setup-mysql-maven.md)
> 3. [Cấu hình cơ sở dữ liệu (MySQL, H2)](09-03-database-configuration.md)
> 4. [@Table](09-04-table-annotation.md)
> 5. [@Id](09-05-id-annotation.md)
> 6. [@Column](09-06-column-annotation.md)
> 7. [@GeneratedValue](09-07-generatedvalue-annotation.md)
> 8. [JpaRepository](09-08-jparepository.md)
> 9. [Thao tác CRUD trong JPA](09-09-crud-operations.md)
> 10. [Truy cập cơ sở dữ liệu bằng Spring Data JPA](09-10-access-database-with-spring-data-jpa.md)
> 11. [Query method](09-11-query-methods.md)
> 12. [Phân trang và sắp xếp](09-12-pagination-and-sorting.md)
> 13. [Dùng SQL script](09-13-using-sql-scripts.md)
> 14. [Tích hợp Hibernate và JPA](09-14-integrating-hibernate-and-jpa.md)
> 15. [Mini project: Employee Management System](09-15-employee-management-system.md)

Spring Data JPA là một framework giúp làm việc với cơ sở dữ liệu trong Java đơn giản hơn nhiều. Thay vì viết các câu truy vấn SQL dài và phức tạp, bạn có thể tương tác với cơ sở dữ liệu bằng các method Java đơn giản. Nó được xây dựng trên nền Java Persistence API (JPA) và tích hợp trơn tru với Spring Boot.

### Các tính năng chính của Spring Data JPA

- **Ít code hơn:** giảm lượng code ta cần viết. Thay vì viết các thao tác cơ sở dữ liệu dài và phức tạp, bạn có thể đạt được kết quả tương tự chỉ với vài dòng.
- **Repository dễ dùng:** bạn có thể tạo repository (tập hợp các thao tác dữ liệu) chỉ bằng cách viết interface và tên method. Spring Data JPA sinh code cần thiết cho bạn.
- **Tích hợp liền mạch:** nó làm việc hoàn hảo với các phần khác của Spring framework, như dependency injection (để quản lý các đối tượng) và quản lý transaction (để xử lý transaction cơ sở dữ liệu).

## 1. Cơ bản về Spring Data JPA

Giới thiệu các kiến thức nền tảng của Spring Data JPA, giải thích cách nó làm việc với Spring Boot và cách các repository đơn giản hóa việc thiết lập project và truy cập dữ liệu.

- [Giới thiệu](09-01-introduction-to-spring-data-jpa.md)
- [JPA vs Spring Data JPA](https://www.geeksforgeeks.org/advance-java/difference-between-jpa-and-spring-data-jpa/)
- [Tạo project](09-02-project-setup-mysql-maven.md)

## 2. Các annotation của Spring Data JPA

Giải thích các annotation cốt lõi dùng để ánh xạ class và trường Java sang bảng và cột trong cơ sở dữ liệu, giúp ORM đơn giản và linh hoạt.

- [Tạo một Entity](https://www.geeksforgeeks.org/advance-java/jpa-creating-an-entity/)
- [Annotation @Table](09-04-table-annotation.md)
- [@Id](09-05-id-annotation.md)
- [@Column](09-06-column-annotation.md)
- [@GeneratedValue](09-07-generatedvalue-annotation.md)
- [@Embedded](https://www.geeksforgeeks.org/java/hibernate-embeddable-and-embedded-annotation/)

## 3. Thao tác CRUD

Minh họa cách thực hiện hiệu quả các thao tác tạo, đọc, cập nhật và xóa bằng các method repository có sẵn.

- [Chèn dữ liệu vào bảng MySQL](https://www.geeksforgeeks.org/advance-java/spring-data-jpa-insert-data-in-mysql-table/)
- [Tìm bản ghi từ MySQL](https://www.geeksforgeeks.org/advance-java/spring-data-jpa-find-records-from-mysql/)
- [Xóa bản ghi từ MySQL](https://www.geeksforgeeks.org/advance-java/spring-data-jpa-delete-records-from-mysql/)

## 4. Truy vấn nâng cao với Spring Data JPA

Trình bày các truy vấn JPQL và SQL gốc tùy chỉnh, cùng với hỗ trợ truy vấn động, phân trang và sắp xếp.

- [@Query kèm ví dụ](https://www.geeksforgeeks.org/java/spring-data-jpa-query-annotation-with-example/)
- [Native Query kèm ví dụ](https://www.geeksforgeeks.org/java/spring-boot-jpa-native-query-with-example/)
- [@Modifying](https://www.geeksforgeeks.org/advance-java/spring-data-jpa-modifying-annotation/)
- [Phân trang và sắp xếp](09-12-pagination-and-sorting.md)

## 5. Ánh xạ quan hệ giữa các entity

Mô tả các quan hệ entity như One-to-One, One-to-Many và Many-to-Many, cho phép biểu diễn các liên kết thực tế trong mô hình cơ sở dữ liệu.

- [Ánh xạ One-to-One](https://www.geeksforgeeks.org/advance-java/jpa-one-to-one-mapping/)
- [Ánh xạ One-to-Many](https://www.geeksforgeeks.org/advance-java/jpa-one-to-many-mapping/)
- [Ánh xạ Many-To-One](https://www.geeksforgeeks.org/advance-java/jpa-many-to-one-mapping/)
- [Ánh xạ Many-To-Many](https://www.geeksforgeeks.org/advance-java/jpa-many-to-many-mapping/)
- [Ánh xạ Collection](https://www.geeksforgeeks.org/advance-java/jpa-collection-mapping/)
- [Ánh xạ Map](https://www.geeksforgeeks.org/advance-java/jpa-map-mapping/)
- [Thao tác Cascading](https://www.geeksforgeeks.org/advance-java/jpa-cascading-operations/)
- [Chiến lược Table-per-class trong JPA](https://www.geeksforgeeks.org/advance-java/jpa-table-per-class-strategy/)

## 6. Hiệu năng và tối ưu

Nêu bật các kỹ thuật caching, batching và tinh chỉnh truy vấn giúp cải thiện hiệu quả và quản lý tập dữ liệu lớn.

- [Tối ưu hiệu năng](https://www.geeksforgeeks.org/springboot/optimizing-performance-with-spring-data-jpa/)
- [Hiển thị SQL từ Spring Data JPA](https://www.geeksforgeeks.org/advance-java/show-sql-from-spring-data-jpa-hibernate-in-spring-boot/)
- [Xử lý theo lô (Batch Processing)](https://www.geeksforgeeks.org/springboot/spring-boot-batch-processing-using-spring-data-jpa-to-csv-file/)

## 7. Các chủ đề khác

Gồm các tính năng nâng cao như tích hợp REST, auditing, xử lý schema và quản lý transaction trong Spring Data JPA.

- [Đặt tên schema động](https://www.geeksforgeeks.org/springboot/how-to-set-the-schema-name-dynamically-in-spring-jpa/)
- [Spring Data REST](https://www.geeksforgeeks.org/advance-java/what-is-spring-data-rest/)
- [Spring Data LDAP](https://www.geeksforgeeks.org/springboot/spring-data-ldap/)
- [Spring Data R2DBC](https://www.geeksforgeeks.org/springboot/spring-data-r2dbc/)
- [Spring Data JDBC Extensions](https://www.geeksforgeeks.org/springboot/spring-data-jdbc-extensions/)
- [Spring Data JPA vs Spring JDBC Template](https://www.geeksforgeeks.org/springboot/spring-data-jpa-vs-spring-jdbc-template/)
