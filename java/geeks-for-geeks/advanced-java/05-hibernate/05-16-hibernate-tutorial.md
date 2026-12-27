# Hướng dẫn Hibernate đầy đủ

> Nguồn: https://www.geeksforgeeks.org/java/hibernate-tutorial/

Hibernate là một framework ORM (Object Relational Mapping) cho Java, giúp đơn giản hóa các thao tác với cơ sở dữ liệu bằng cách ánh xạ lớp Java tới bảng cơ sở dữ liệu. Nó loại bỏ nhu cầu viết code JDBC thủ công, giúp ứng dụng gọn hơn và dễ bảo trì hơn.

*Ghi chú của người dịch: đây là trang mục lục; các link trỏ tới bài đã dịch được chuyển sang file cục bộ, các link còn lại vẫn trỏ về GfG.*

#### Các tính năng chính của Hibernate

- **Hỗ trợ ORM:** ánh xạ đối tượng Java tới bảng cơ sở dữ liệu, giảm code JDBC lặp lại.
- **Độc lập với cơ sở dữ liệu:** làm việc với nhiều cơ sở dữ liệu nhờ các SQL dialect.
- **HQL (Hibernate Query Language):** cung cấp cách truy vấn hướng đối tượng, độc lập với cơ sở dữ liệu.
- **Cơ chế caching:** cải thiện hiệu năng nhờ cache cấp 1 và cấp 2.

### Cơ bản về Hibernate

Nền tảng của Hibernate, gồm kiến trúc, vòng đời và các so sánh như JDBC với Hibernate, JPA với Hibernate, ORM với JDBC.

- [Giới thiệu](05-01-introduction-to-hibernate.md)
- [Kiến trúc](https://www.geeksforgeeks.org/java/hibernate-architecture/)
- [Vòng đời](https://www.geeksforgeeks.org/advance-java/hibernate-lifecycle/)
- [JDBC và Hibernate](https://www.geeksforgeeks.org/java/difference-between-jdbc-and-hibernate-in-java/)
- [JPA và Hibernate](https://www.geeksforgeeks.org/java/java-jpa-vs-hibernate/)
- [ORM và JDBC](https://www.geeksforgeeks.org/java/hibernate-difference-between-orm-and-jdbc/)

### Các khái niệm cốt lõi của Hibernate

Các thao tác thiết yếu của Hibernate như cấu hình, lấy đối tượng (`get()` và `load()`), chiến lược fetch, phân trang và các kiểu cascade.

- [Ví dụ dùng XML trong Eclipse](https://www.geeksforgeeks.org/java/hibernate-example-using-xml-in-eclipse/)
- [Tạo file cấu hình Hibernate](05-02-hibernate-configuration-file.md)
- [Phương thức get() và load()](https://www.geeksforgeeks.org/java/hibernate-get-and-load-method/)
- [Nạp Eager/Lazy](https://www.geeksforgeeks.org/java/hibernate-eager-lazy-loading/)
- [Phân trang](05-12-pagination.md)
- [Các kiểu cascade](https://www.geeksforgeeks.org/advance-java/hibernate-different-cascade-types/)

### Caching trong Hibernate

Giới thiệu cơ chế caching trong Hibernate, gồm cache cấp 1 và cấp 2, loại bỏ (eviction) và hết hạn cache để tối ưu hiệu năng.

- [Caching trong Hibernate](05-13-caching.md)
- [Bật và cài đặt cache cấp 1 và cấp 2](https://www.geeksforgeeks.org/java/hibernate-enable-and-implement-first-and-second-level-cache/)
- [Loại bỏ cache (eviction)](https://www.geeksforgeeks.org/java/hibernate-cache-eviction-with-example/)
- [Hết hạn cache](https://www.geeksforgeeks.org/java/hibernate-cache-expiration/)

### Annotation trong Hibernate

Các annotation thường dùng (`@Entity`, `@Table`, `@Id`, …) để định nghĩa ánh xạ và hành vi ngay trong lớp Java.

- [@Embeddable và @Embedded](https://www.geeksforgeeks.org/java/hibernate-embeddable-and-embedded-annotation/)
- [@Entity](https://www.geeksforgeeks.org/advance-java/jpa-creating-an-entity/)
- [@Table](../09-spring-data-jpa/09-04-table-annotation.md)
- [@Column](../09-spring-data-jpa/09-06-column-annotation.md)
- [@Id](../09-spring-data-jpa/09-05-id-annotation.md)
- [@GeneratedValue](../09-spring-data-jpa/09-07-generatedvalue-annotation.md)
- [@Version](https://www.geeksforgeeks.org/java/hibernate-version-annotation-with-example/)
- [@OrderBy](https://www.geeksforgeeks.org/java/hibernate-orderby-annotation-with-example/)
- [@Transient](https://www.geeksforgeeks.org/java/hibernate-transient-annotation-with-example/)

### Ánh xạ trong Hibernate

Các kiểu quan hệ đối tượng-bảng như một-một, một-nhiều, nhiều-nhiều và ánh xạ component.

- [Ánh xạ một-một](05-06-one-to-one-mapping.md)
- [Ánh xạ một-nhiều](05-07-one-to-many-mapping.md)
- [Ánh xạ nhiều-một](https://www.geeksforgeeks.org/java/hibernate-many-to-one-mapping/)
- [Ánh xạ nhiều-nhiều](05-08-many-to-many-mapping.md)
- [Ánh xạ component](https://www.geeksforgeeks.org/java/hibernate-component-mapping/)

### Hibernate với Spring Framework

Cách tích hợp Hibernate với Spring và Spring Boot cho ORM, kiểm tra dữ liệu (validation) và thao tác cơ sở dữ liệu.

- [Cấu hình và tạo bảng trong cơ sở dữ liệu](https://www.geeksforgeeks.org/springboot/spring-hibernate-configuration-and-create-a-table-in-database/)
- [Ví dụ Spring ORM](https://www.geeksforgeeks.org/springboot/spring-orm-example-using-hibernate/)
- [Tích hợp Hibernate và JPA](../09-spring-data-jpa/09-14-integrating-hibernate-and-jpa.md)
- [Validation bằng Hibernate Validator](https://www.geeksforgeeks.org/springboot/spring-boot-validation-using-hibernate-validator/)

### Hibernate với cơ sở dữ liệu

Thực hiện các thao tác CRUD, tạo bảng, HQL, SQL thuần, SQL dialect và tích hợp JPA với MySQL.

- [Thao tác CRUD](05-03-crud-operations.md)
- [Tự động tạo bảng](https://www.geeksforgeeks.org/java/automatic-table-creation-using-hibernate/)
- [Hibernate Query Language](05-09-hibernate-query-language.md)
- [SQL thuần](https://www.geeksforgeeks.org/java/hibernate-native-sql/)
- [SQL Dialect](https://www.geeksforgeeks.org/java/hibernate-sql-dialects/)
- [Ví dụ dùng JPA và MySQL](05-15-hibernate-jpa-mysql.md)

*Ghi chú của người dịch: link "SQL thuần" ở trên trỏ tới một bài GfG khác (`hibernate-native-sql`) với bài đã dịch ở [05-10](05-10-native-sql.md) (`hibernate-native-sql-query-with-example`), nên giữ nguyên link gốc.*

### Hibernate nâng cao

Các tính năng nâng cao như Hibernate Validator, xử lý theo lô (batch), interceptor và criteria query cho các thao tác dữ liệu phức tạp.

- [Validator kèm ví dụ](https://www.geeksforgeeks.org/java/hibernate-validator-with-example/)
- [Xử lý theo lô](https://www.geeksforgeeks.org/java/hibernate-batch-processing/)
- [Interceptor](https://www.geeksforgeeks.org/java/hibernate-interceptors/)
- [Criteria Query](05-11-criteria-queries.md)

### Hibernate và Log4j

Cách cấu hình ghi log cho Hibernate bằng Log4j qua file XML và file properties để gỡ lỗi và giám sát tốt hơn.

- [Ghi log bằng Log4j dùng file XML](https://www.geeksforgeeks.org/java/hibernate-logging-by-log4j-using-xml-file/)
- [Ghi log bằng Log4j dùng file properties](https://www.geeksforgeeks.org/java/hibernate-logging-by-log4j-using-properties-file/)

### Ánh xạ kế thừa

Các chiến lược ánh xạ cây kế thừa tới bảng cơ sở dữ liệu, gồm table-per-hierarchy, table-per-class và table-per-subclass.

- [Ánh xạ kế thừa](05-14-inheritance-mapping.md)
- [Table Per Hierarchy dùng file XML](https://www.geeksforgeeks.org/java/hibernate-table-per-hierarchy-using-xml-file/)
- [Table Per Concrete Class dùng file XML](https://www.geeksforgeeks.org/java/hibernate-table-per-concrete-class-using-xml-file/)
- [Ví dụ Table Per Subclass dùng file XML](https://www.geeksforgeeks.org/java/hibernate-table-per-subclass-example-using-xml-file/)
