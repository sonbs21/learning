# Hệ thống quản lý nhân viên (Employee Management System) bằng Spring Boot

> Nguồn: https://www.geeksforgeeks.org/springboot/employee-management-system-using-spring-boot/

Employee Management System (EMS) là một ứng dụng web được phát triển bằng Spring Boot, giúp tổ chức quản lý hồ sơ nhân viên hiệu quả. Nó cung cấp các tính năng như thêm, cập nhật, xem và xóa thông tin nhân viên, đồng thời tích hợp MongoDB để lưu trữ dữ liệu và Thymeleaf để render giao diện động.

- Dùng Bootstrap cho giao diện responsive và hiện đại.
- Tự động sinh Employee ID duy nhất.
- Yêu cầu xác nhận trước khi xóa toàn bộ hồ sơ nhân viên.

> *Ghi chú của người dịch: dù nằm trong phần Spring Data JPA của mục lục, project này dùng **Spring Data MongoDB** (`MongoRepository`, `@Document`), không dùng JPA. Cách dùng repository thì tương tự `JpaRepository`.*

### Yêu cầu trước

- [Spring Boot](../08-spring-boot/08-20-spring-boot-complete-tutorial.md) và [Spring MVC](../07-spring-mvc/07-01-spring-mvc-framework.md)
- Thymeleaf để render HTML động
- MongoDB để lưu trữ dữ liệu
- Bootstrap cho giao diện responsive

### Các trường dữ liệu của nhân viên

Mỗi hồ sơ nhân viên gồm:

- Employee ID (tự sinh)
- Tên nhân viên
- Email nhân viên
- Số điện thoại nhân viên
- Giới tính nhân viên
- Lương nhân viên
- Vai trò nhân viên

### Thiết lập project

**Dependencies (build.gradle)**

```groovy
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-data-mongodb'
    implementation 'org.springframework.boot:spring-boot-starter-thymeleaf'
    implementation 'org.springframework.boot:spring-boot-starter-web'
    compileOnly 'org.projectlombok:lombok'
    developmentOnly 'org.springframework.boot:spring-boot-devtools'
    annotationProcessor 'org.projectlombok:lombok'
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```

### Cấu trúc project

![project-structure](https://media.geeksforgeeks.org/wp-content/uploads/20231204232745/project-structure.png)

### Cấu hình cơ sở dữ liệu

```properties
spring.data.mongodb.host=localhost
spring.data.mongodb.port=27017
spring.data.mongodb.database=ems

spring.thymeleaf.prefix=classpath:/templates/
spring.thymeleaf.suffix=.html
```

## Tầng Model

**Employee.java**

```java
package com.ems.app.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "employee")
public class Employee {
    @Id
    private String id;
    private String employeeName;
    private String employeeEmail;
    private Long employeePhone;
    private String employeeGender;
    private String employeeSalary;
    private String employeeRole;
}
```

**Các annotation:**

- `@Data`: sinh getter, setter, `equals`, `hashCode` và `toString`
- `@AllArgsConstructor`: constructor có tham số
- `@NoArgsConstructor`: constructor mặc định
- `@Document`: ánh xạ class tới một collection trong MongoDB

**ConfirmationForm.java**

Dùng để xác nhận việc xóa toàn bộ nhân viên

```java
package com.ems.app.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConfirmationForm {
    private String confirmation;
}
```

## Tầng Repository

**EmployeeRepo.java:**

```java
package com.ems.app.repo;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import com.ems.app.pojo.Employee;

@Repository
public interface EmployeeRepo extends MongoRepository<Employee, String>{ }
```

Repository kế thừa `MongoRepository`, cung cấp các thao tác CRUD cho `Employee`.

## Tầng Controller

**EmployeeController.java:** xử lý HTTP request và kết nối repository với các view Thymeleaf:

```java
@Controller
public class EmployeeController {

    @Autowired
    private EmployeeRepo employeeRepo;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("employee", new Employee());
        model.addAttribute("employees", employeeRepo.findAll());
        model.addAttribute("confirmationForm", new ConfirmationForm());
        return "index";
    }

    @PostMapping("/create")
    public String newEmployee(Employee employee, Model model) {
        String empId = "EMP" + (1000 + new Random().nextInt(9000));
        employee.setId(empId);
        employeeRepo.save(employee);
        return "redirect:/";
    }

    @PostMapping("/update")
    public String updateEmployee(@ModelAttribute Employee employee, Model model) {
        Optional<Employee> existingEmployee =
                employeeRepo.findById(employee.getId());

        if(existingEmployee.isPresent()) {
            employeeRepo.save(employee);
        }
        return "redirect:/";
    }

    @PostMapping("/remove")
    public String removeEmployee(Employee employee, Model model) {
        Optional<Employee> existingEmployee =
                employeeRepo.findById(employee.getId());

        if(existingEmployee.isPresent()) {
            employeeRepo.deleteById(employee.getId());
        }
        return "redirect:/";
    }

    @PostMapping("/remove/all")
    public String removeAll(
            @ModelAttribute ConfirmationForm confirmationForm,
            Model model) {

        if("Yes".equalsIgnoreCase(
                confirmationForm.getConfirmation())) {
            employeeRepo.deleteAll();
        }

        return "redirect:/";
    }
}
```

> *Ghi chú của người dịch:*
>
> - *Đoạn code trên thiếu dòng `package` và các import (`Controller`, `Model`, `GetMapping`, `PostMapping`, `ModelAttribute`, `Autowired`, `Random`, `Optional`, `Employee`, `ConfirmationForm`, `EmployeeRepo`).*
> - *ID được sinh ngẫu nhiên trong khoảng `EMP1000`–`EMP9999` mà không kiểm tra trùng. Vì `save()` với ID đã tồn tại sẽ **ghi đè** bản ghi cũ, việc thêm nhân viên mới có thể âm thầm xóa dữ liệu của một nhân viên khác. Nên để MongoDB tự sinh ID, hoặc kiểm tra `existsById` (hay dùng `insert()`, vốn báo lỗi khi trùng khóa) trước khi lưu.*

## Tầng View (index.html)

File `index.html` dùng Thymeleaf và Bootstrap để hiển thị dữ liệu nhân viên và các form cho thao tác CRUD. Trang gồm:

- Bảng hiển thị toàn bộ nhân viên
- Các form dạng modal để thêm, cập nhật, xóa một nhân viên
- Form dạng modal để xóa toàn bộ nhân viên sau khi gõ "Yes"

**Modal thêm nhân viên:**

```html
<div class="modal fade" id="exampleModalToggle1" aria-hidden="true" aria-labelledby="exampleModalToggleLabel" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <div class="modal-body">
                <form class="p-2" th:action="@{/create}" th:object="${employee}" method="post">
                    <h4 class="text-center">Add Employee</h4>
                    <div class="row p-2">
                        <label>Employee Name</label>
                        <input type="text" th:field="*{employeeName}" class="form-control" placeholder="employee name" required>
                    </div>
                    <div class="row p-2">
                        <label>Email</label>
                        <input type="text" th:field="*{employeeEmail}" class="form-control" placeholder="email address" required>
                    </div>
                    <div class="row p-2">
                        <label>Phone</label>
                        <input type="tel" th:field="*{employeePhone}" class="form-control" placeholder="phone number" required>
                    </div>
                    <div class="row p-2">
                        <label>Gender</label>
                        <select th:field="*{employeeGender}" class="form-select" required>
                            <option value="" selected>select option</option>
                            <option value="Male">Male</option>
                            <option value="Female">Female</option>
                        </select>
                    </div>
                    <div class="row p-2">
                        <label>Salary</label>
                        <input type="number" th:field="*{employeeSalary}" class="form-control" placeholder="salary" required>
                    </div>
                    <div class="row p-2">
                        <label>Employee Role</label>
                        <select th:field="*{employeeRole}" class="form-select" required>
                            <option value="" selected>select option</option>
                            <option value="Java">Java Developer</option>
                            <option value="Python">Python Developer</option>
                            <option value="Web">Web Developer</option>
                            <option value="Android">Android Developer</option>
                            <option value="UI">UI Developer</option>
                        </select>
                    </div>
                    <button type="submit" class="btn btn-success mt-3 mb-2">Add Employee</button>
                </form>
            </div>
        </div>
    </div>
</div>
```

> *Ghi chú của người dịch: bài gốc chỉ đưa đoạn modal "Add Employee"; phần bảng và các modal cập nhật, xóa, xóa toàn bộ của `index.html` không được trình bày.*

**Màn hình trang Index:**

![Index Page for Employee Management System](https://media.geeksforgeeks.org/wp-content/uploads/20231208195150/homen.jpg)

### Thêm dữ liệu nhân viên

Để chèn dữ liệu nhân viên vào cơ sở dữ liệu, tôi dùng đối tượng `EmployeeRepo`, đối tượng này cung cấp method `save()` dùng để lưu dữ liệu nhân viên vào cơ sở dữ liệu.

```java
@PostMapping("/create")
    public String newEmployee(Employee employee, Model model) {
        model.addAttribute("employee", new Employee());
        // creating dynamic Employee ID
        String empId = "EMP";
        Random random = new Random();
        long randomNumber = 1000 + random.nextInt(9000);
        empId = empId + randomNumber;
        employee.setId(empId);
        // save the employee
        employeeRepo.save(employee);
        return "redirect:/";
    }
```

**Màn hình thêm nhân viên:**

![Insert Employee in Database](https://media.geeksforgeeks.org/wp-content/uploads/20231208195920/im1n.jpg)

### Cập nhật dữ liệu nhân viên

Nếu muốn cập nhật một nhân viên, bạn cần ID của nhân viên đã tồn tại thì mới cập nhật được dữ liệu, ngược lại thì không thể. Việc này giống như chèn dữ liệu, nhưng trước khi chèn, trong method này tôi kiểm tra xem employee id có tồn tại hay không. Nếu tồn tại, tôi cho phép cập nhật thông tin nhân viên.

```java
@PostMapping("/update")
    public String updateEmployee(@ModelAttribute Employee employee, Model model) {
        model.addAttribute("employee", new Employee());
        Optional<Employee> existingEmployee = employeeRepo.findById(employee.getId());

        // checking employee exist or not
        if (existingEmployee.isPresent()) {
            employeeRepo.save(employee);
        } else {
            model.addAttribute("errorMessage", "Employee with ID " + employee.getId() + " not found.");
        }
        return "redirect:/";
    }
```

> *Ghi chú của người dịch: `errorMessage` được thêm vào `Model` nhưng method trả về `redirect:/`, nên thông báo này bị mất và không bao giờ hiển thị. Muốn giữ thông báo qua redirect, dùng `RedirectAttributes.addFlashAttribute(...)`.*

**Màn hình cập nhật thông tin nhân viên:**

![Updating Employee Information in System](https://media.geeksforgeeks.org/wp-content/uploads/20231208200201/img2n.jpg)

### Xóa dữ liệu nhân viên

Để xóa một nhân viên, ta cần Employee ID, khi đó mới có thể xóa một nhân viên đã tồn tại, ngược lại thì không thể xóa. Sau khi xóa thành công, kết quả được cập nhật trong bảng Employee; để làm việc này tôi dùng Thymeleaf để xử lý class POJO `Employee`.

```java
@PostMapping("/remove")
    public String removeEmployee(Employee employee, Model model) {
        model.addAttribute("employee", new Employee());
        Optional<Employee> existingEmployee = employeeRepo.findById(employee.getId());
        if (existingEmployee.isPresent()) {
            employeeRepo.deleteById(employee.getId());
        }
        return "redirect:/";
    }
```

**Màn hình xóa nhân viên:**

![Delete Employee from the Database](https://media.geeksforgeeks.org/wp-content/uploads/20231208200414/nimg3.jpg)

### Xóa toàn bộ nhân viên

Logic xóa toàn bộ nhân viên hoạt động dựa trên xác nhận của người dùng. Xác nhận ở đây đơn giản là: trước khi xóa toàn bộ dữ liệu, ứng dụng hỏi bạn xác nhận; nếu bạn gõ "yes" vào ô văn bản được cung cấp nghĩa là bạn đồng ý xóa toàn bộ dữ liệu nhân viên.

```java
@PostMapping("/remove/all")
    public String removeAll(@ModelAttribute ConfirmationForm confirmationForm, Model model) {
        String confirmation = confirmationForm.getConfirmation();
        if ("Yes".equalsIgnoreCase(confirmation)) {
            employeeRepo.deleteAll();
        } else {
            return "redirect:/";
        }
        return "redirect:/";
    }
```

**Màn hình xóa toàn bộ nhân viên:**

![Delete All Employee Details](https://media.geeksforgeeks.org/wp-content/uploads/20231208200642/imgn.jpg)

![After Deleting All Employees](https://media.geeksforgeeks.org/wp-content/uploads/20231208200900/img2n.jpg)
