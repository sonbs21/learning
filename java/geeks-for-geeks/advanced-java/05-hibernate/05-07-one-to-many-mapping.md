# Hibernate – Ánh xạ một-nhiều

> Nguồn: https://www.geeksforgeeks.org/java/hibernate-one-to-many-mapping/

Ánh xạ một-nhiều trong Hibernate định nghĩa một quan hệ trong đó một entity gắn với nhiều instance của entity khác. Nó thường được dùng để mô hình hóa quan hệ cha-con trong các ứng dụng làm việc với cơ sở dữ liệu. Hibernate đơn giản hóa việc này bằng cách tự quản lý quan hệ và các thao tác cơ sở dữ liệu bên dưới.

- Hỗ trợ ánh xạ hai chiều để đi từ cả phía cha lẫn phía con
- Cung cấp các tùy chọn cascade để lan truyền các thao tác như lưu và xóa
- Dùng collection (`List`/`Set`) để lưu nhiều entity con

#### Cú pháp

Biến được ánh xạ của bảng kia chịu trách nhiệm ánh xạ giữa hai bảng.

```java
@oneToMany(mappedby="nameofMappedVariable")
```

*Ghi chú của người dịch: viết đúng là `@OneToMany(mappedBy = "nameofMappedVariable")`; Java phân biệt hoa thường nên `@oneToMany`/`mappedby` không biên dịch được.*

Trong ví dụ này, ta sẽ ánh xạ trường `id` của bảng manufactures tới cột `manufacture_id` của entity model.

![Link between the table](https://media.geeksforgeeks.org/wp-content/uploads/20211219094719/newjps.png)

#### Ví dụ thực tế

Xét các nhà sản xuất xe máy:

- Một nhà sản xuất có thể sản xuất nhiều mẫu xe.
- Cùng một mẫu xe không thể do nhiều nhà sản xuất làm ra.

Đây là một quan hệ một-nhiều điển hình: một nhà sản xuất -> nhiều mẫu xe.

### Cài đặt từng bước

#### Bước 1. Tạo cơ sở dữ liệu MySQL

```sql
CREATE DATABASE mapping;
```

#### Bước 2. Tạo project khởi đầu (Spring Initializr)

- Project: Maven
- Language: Java
- Spring Boot: 2.5.7
- Packaging: JAR
- Java: 11

Dependencies:

- Spring Web
- Spring Data JPA
- MySQL Driver

Bấm **Generate**.

![Project Bootstrap](https://media.geeksforgeeks.org/wp-content/uploads/20211201150625/newjps.png)

*Ghi chú của người dịch: Spring Boot 2.5.7 rất cũ và không còn chọn được trên Spring Initializr. Với Spring Boot 3, phải dùng Java 17 và đổi mọi `javax.persistence` trong code bên dưới thành `jakarta.persistence`.*

#### Bước 3. Import project

1. Mở IDE.
2. **File > New > Project from Existing Sources**.
3. Chọn `pom.xml` và import project.

![Options to open project](https://media.geeksforgeeks.org/wp-content/uploads/20200519021758/importproject.jpg)

#### Bước 4: Cấu hình cơ sở dữ liệu

Cấu hình cơ sở dữ liệu cần để ứng dụng Spring Boot kết nối tới MySQL.

`application.properties`

```properties
spring.datasource.username=root
spring.datasource.password=Aayush
spring.datasource.url=jdbc:mysql://localhost:3306/mapping
spring.jpa.hibernate.ddl-auto=update
```

#### Bước 5: Tạo cấu trúc thư mục

Vào **src -> main -> java -> com -> example -> Mapping** và tạo hai file trong thư mục models là `Manufactures.java` và `Model.java`.

![Directory view](https://media.geeksforgeeks.org/wp-content/uploads/20211219220547/newjps.png)

#### Bước 6: Thêm entity

**1. Tạo lớp `Manufactures.java`:** lớp này chứa entity `Manufactures` với các trường liên quan cần thiết.

Lớp `Manufactures.java`:

```java
package com.example.Mapping.Models;

import javax.persistence.*;
import java.util.List;

@Entity
@Table(name = "manufactures")
public class Manufactures {

    // Unique identifier for the manufacturer
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // Name of the manufacturer
    private String manufactures_name;

    // A manufacturer can have many models
    @OneToMany(mappedBy = "manufacturer", cascade = CascadeType.ALL)
private List<Model> models;

    // Constructor with both id and name
    public Manufactures(String manufactures_name) {
    this.manufactures_name = manufactures_name;
}

    // Default constructor
    public Manufactures() {
    }

    // Getters and setters for id and name

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getManufactures_name() {
        return manufactures_name;
    }

    public void setManufactures_name(String manufactures_name) {
        this.manufactures_name = manufactures_name;
    }

    // Getter for models
    public List<Model> getModels() {
        return models;
    }

    // Setter for models
    public void setModels(List<Model> models) {
        this.models = models;
    }
}
```

**2. Tạo `Model.java`**

Lớp này chứa entity `Model` với các trường và phương thức:

```java
package com.example.Mapping.Models;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

@Entity
@Table(name = "models")
public class Model {

    // Unique identifier for the model
    @Id
    private int model_id;

    // Name of the model
    private String name;

    // A model belongs to one manufacturer Foreign key referencing the manufacturer table
    @ManyToOne
    @JoinColumn(name = "manufacture_id")
    private Manufactures manufacturer;

    // Constructor with all fields
    public Model(int model_id, String name, Manufactures manufacturer) {
        this.model_id = model_id;
        this.name = name;
        this.manufacturer = manufacturer;
    }

    // Default constructor
    public Model() {
    }

    // Getters and setters

    public int getModel_id() {
        return model_id;
    }

    public void setModel_id(int model_id) {
        this.model_id = model_id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Manufactures getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(Manufactures manufacturer) {
        this.manufacturer = manufacturer;
    }
}
```

*Ghi chú của người dịch: lớp dùng `@Table` nhưng thiếu `import javax.persistence.Table;` nên không biên dịch được. Ở đây `Model` (phía `@ManyToOne`) là phía sở hữu quan hệ: cột `manufacture_id` được điền từ trường `manufacturer`, còn danh sách `models` bên `Manufactures` chỉ là phía nghịch đảo.*

#### Bước 7. Thêm repository

**1. Tạo `ManufacturesRepo`:** interface này là cầu nối giữa entity `Manufactures` và cơ sở dữ liệu.

`ManufacturesRepo.java`:

```java
package com.example.Mapping.Repositories;

import com.example.Mapping.Models.Manufactures;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ManufacturesRepo extends JpaRepository<Manufactures, Integer> {
}
```

**2. Tạo `ModelRepo.java`:** interface này là cầu nối giữa entity `Model` và cơ sở dữ liệu.

`ModelRepo.java`:

```java
package com.example.Mapping.Repositories;

import com.example.Mapping.Models.Model;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModelRepo extends JpaRepository<Model, Integer> {
}
```

#### Bước 8. Chạy ứng dụng

Lớp driver của ứng dụng Spring Boot để kiểm tra ánh xạ một-nhiều của Hibernate.

- Ứng dụng Spring Boot này khởi tạo và lưu dữ liệu bằng các JPA repository.
- Nó tạo một entity `Manufactures` ("Honda") và hai entity `Model` liên quan ("AYZ" và "ZET") theo quan hệ một-nhiều.
- Dữ liệu sau đó được lưu qua các repository tương ứng khi ứng dụng chạy.

`MappingApplication.java`:

```java
package com.example.Mapping;

import com.example.Mapping.Models.Manufactures;
import com.example.Mapping.Models.Model;
import com.example.Mapping.Repositories.ManufacturesRepo;
import com.example.Mapping.Repositories.ModelRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot application for mapping relationships between Manufactures and Models.
 */
@SpringBootApplication
public class MappingApplication implements CommandLineRunner {

    // Injecting Manufactures and Model repositories using autowiring
    @Autowired
    private ManufacturesRepo manufacturesRepo;
    @Autowired
    private ModelRepo modelRepo;

    public static void main(String[] args) {
        SpringApplication.run(MappingApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {

        // Creating a new Manufactures object with ID 1 and name "Honda"
        Manufactures data = new Manufactures("Honda");

        // Saving the Manufactures record
        manufacturesRepo.save(data);

        // Creating two new Model objects associated with the "Honda" manufacturer
        Model model1 = new Model(1, "AYZ", data);
        Model model2 = new Model(2, "ZET", data);

        // Saving the Model records
        modelRepo.save(model1);
        modelRepo.save(model2);
    }
}
```

*Ghi chú của người dịch: chú thích "with ID 1" trong code không đúng: id của `Manufactures` do cơ sở dữ liệu tự sinh. Mỗi lần khởi động ứng dụng sẽ chèn thêm một dòng "Honda" mới, còn hai `Model` có id gán tay (1, 2) sẽ được cập nhật để trỏ sang dòng Honda mới nhất.*

Chạy ứng dụng chính:

Log console khi project chạy.

![Console logs](https://media.geeksforgeeks.org/wp-content/uploads/20211204092324/newjps.png)

#### Bước 9. Kiểm tra dữ liệu trong cơ sở dữ liệu

Bảng `manufactures` trong cơ sở dữ liệu:

```sql
SELECT * FROM manufactures;
```

![Tabular view of database](https://media.geeksforgeeks.org/wp-content/uploads/20211219222452/newjps.png)

**Bảng Model**

Bảng `models` trong cơ sở dữ liệu:

```sql
SELECT * FROM models;
```

![Tablur view of model table](https://media.geeksforgeeks.org/wp-content/uploads/20211219222542/newjps.png)

Hình dưới thể hiện các dòng trong bảng manufactures và models. Bảng models chứa giá trị `manufacture_id` liên kết tới manufactures.

![Link of articles](https://media.geeksforgeeks.org/wp-content/uploads/20211219094719/newjps.png)
