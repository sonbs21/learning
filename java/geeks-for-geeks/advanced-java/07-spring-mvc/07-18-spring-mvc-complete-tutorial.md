# Spring MVC – Hướng dẫn đầy đủ

> Nguồn: https://www.geeksforgeeks.org/java/spring-mvc/
>
> (Đây là trang mục lục. Các bài đã dịch trong thư mục này được link tới file cục bộ; các bài khác giữ link gốc trên GeeksforGeeks.)

Spring MVC là một framework Java theo mẫu Model-View-Controller (MVC) để phát triển ứng dụng web. Nó tách biệt dữ liệu (Model), business logic (Controller) và phần hiển thị (View) để code gọn gàng, dễ bảo trì hơn.

- Được xây dựng xoay quanh `DispatcherServlet`, thành phần xử lý và định tuyến các request đến.
- Mang lại code gọn gàng, theo module và dễ bảo trì cho việc phát triển ứng dụng web.

## Giới thiệu Spring MVC

Spring MVC là một framework trong hệ sinh thái Spring dùng để xây dựng ứng dụng web. Nó theo mẫu thiết kế Model-View-Controller để tách biệt các mối quan tâm.

- [Giới thiệu](07-01-spring-mvc-framework.md)
- [Dispatcher Servlet trong Spring](07-02-dispatcher-servlet.md)
- [Spring MVC và Spring Boot](https://www.geeksforgeeks.org/springboot/difference-between-spring-mvc-and-spring-boot/)

## Tạo một project Spring MVC

Một project Spring MVC là một thiết lập có cấu trúc, nơi lập trình viên tạo controller, model và view. Nó cung cấp nền tảng để xây dựng ứng dụng web có khả năng mở rộng.

- [Tải và cài đặt Spring Tool Suite IDE](https://www.geeksforgeeks.org/java/how-to-download-and-install-spring-tool-suite-spring-tools-4-for-eclipse-ide/)
- [Tải và cài đặt Eclipse trên Windows](https://www.geeksforgeeks.org/techtips/how-to-download-and-install-eclipse-on-windows/)
- [Tạo Dynamic Web Project trong Eclipse/Spring Tool Suite](https://www.geeksforgeeks.org/java/how-to-create-a-dynamic-web-project-in-eclipse-spring-tool-suite/)

## Spring MVC cốt lõi

Spring MVC cốt lõi định nghĩa luồng xử lý thiết yếu cho web request. Nó gồm `DispatcherServlet`, controller, model và view resolver.

- [Tạo Model đầu tiên](07-07-create-first-model.md)
- [Tạo View đầu tiên](07-05-create-first-view.md)
- [Tạo và chạy Spring MVC Controller đầu tiên](07-03-first-spring-mvc-application.md)
- [Multi-Action Controller kèm ví dụ](https://www.geeksforgeeks.org/java/spring-multi-action-controller-with-example/)
- [Spring MVC dùng cấu hình dựa trên Java](https://www.geeksforgeeks.org/java/spring-mvc-using-java-based-configuration/)
- [ViewResolver](07-06-viewresolver.md)
- [WebApplicationContext](https://www.geeksforgeeks.org/java/webapplicationcontext-in-spring-mvc/)
- [ApplicationContext và WebApplicationContext](https://www.geeksforgeeks.org/java/difference-between-applicationcontext-and-webapplicationcontext-in-spring-mvc/)

## Xử lý dữ liệu

Xử lý dữ liệu trong Spring MVC là việc truyền thông tin giữa client và server. Nó đảm bảo data binding, ánh xạ request parameter và điền dữ liệu vào đối tượng.

- [Data Transfer Object (DTO) kèm ví dụ](https://www.geeksforgeeks.org/java/data-transfer-object-dto-in-spring-mvc-with-example/)
- [Data Binding kèm ví dụ](https://www.geeksforgeeks.org/java/data-binding-in-spring-mvc-with-example/)
- [Query String và Query Parameter](https://www.geeksforgeeks.org/java/query-string-and-query-parameter-in-spring-mvc/)
- [Data Binding hai chiều kèm ví dụ](https://www.geeksforgeeks.org/java/two-way-data-binding-in-spring-mvc-with-example/)

## Validation và xử lý exception

Validation đảm bảo dữ liệu người dùng nhập thỏa mãn các ràng buộc đã định trước khi xử lý. Xử lý exception quản lý lỗi runtime và cung cấp response có ý nghĩa.

- [Xử lý exception](07-14-exception-handling.md)
- [Validation](07-12-validation.md)
- [Validation tùy chỉnh](https://www.geeksforgeeks.org/springboot/spring-mvc-custom-validation/)
- [Validation bằng biểu thức chính quy](https://www.geeksforgeeks.org/java/spring-mvc-regular-expression-validation/)
- [Validation số](https://www.geeksforgeeks.org/java/spring-mvc-number-validation/)

## Xử lý form trong Spring MVC

Xử lý form là quá trình nhận và xử lý dữ liệu người dùng nhập qua web form. Nó ánh xạ các trường nhập liệu vào đối tượng Java để xử lý ở backend.

- [Xử lý form](07-10-form-handling.md)
- [Form Checkbox](https://www.geeksforgeeks.org/java/spring-mvc-form-checkbox/)
- [Form Radio Button](https://www.geeksforgeeks.org/java/spring-mvc-form-radio-button/)
- [Form Drop-Down List](https://www.geeksforgeeks.org/java/spring-mvc-form-drop-down-list/)
- [Form Tag Library](https://www.geeksforgeeks.org/java/spring-mvc-form-tag-library/)
- [Form Text Field](https://www.geeksforgeeks.org/java/spring-mvc-form-text-field/)
- [Nhận và hiển thị dữ liệu từ form đăng ký](https://www.geeksforgeeks.org/java/spring-mvc-capture-and-display-the-data-from-registration-form/)

## View và các thành phần giao diện

View trong Spring MVC biểu diễn tầng hiển thị của ứng dụng. Các thành phần giao diện là những phần tử như ô nhập văn bản, danh sách thả xuống và checkbox hiển thị cho người dùng.

- [Listbox](https://www.geeksforgeeks.org/java/spring-mvc-listbox/)
- [TextArea](https://www.geeksforgeeks.org/java/spring-mvc-textarea/)
- [Hidden Field](https://www.geeksforgeeks.org/java/spring-mvc-hidden-field/)
- [Password](https://www.geeksforgeeks.org/java/spring-mvc-password/)
- [Text Box](https://www.geeksforgeeks.org/java/spring-mvc-text-box/)
- [Nhiều trang view](https://www.geeksforgeeks.org/java/spring-mvc-multiple-view-page/)

## Annotation trong Spring MVC

Annotation trong Spring MVC là metadata dùng để cấu hình controller, mapping và bean. Chúng đơn giản hóa việc phát triển nhờ giảm cấu hình XML.

- [@RequestParam](07-08-requestparam-annotation.md)
- [@RequestMapping](07-04-requestmapping-annotation.md)
- [@ResponseBody](https://www.geeksforgeeks.org/java/spring-responsebody-annotation-with-example/)
- [@ModelAttribute](07-11-modelattribute-annotation.md)
- [@Component, @Repository, @Service và @Controller](https://www.geeksforgeeks.org/java/difference-between-component-repository-service-and-controller-annotations-in-spring/)

## Spring MVC với JSTL

JSTL (JavaServer Pages Standard Tag Library) cung cấp các thẻ giúp đơn giản hóa việc phát triển JSP. Nó hỗ trợ vòng lặp, điều kiện và định dạng bên trong view.

- [Ví dụ cơ bản dùng JSTL](https://www.geeksforgeeks.org/java/spring-mvc-basic-example-using-jstl/)
- [Cấu hình JSTL](https://www.geeksforgeeks.org/java/spring-mvc-jstl-configuration/)
- [Thẻ JSTL forEach kèm ví dụ](https://www.geeksforgeeks.org/java/spring-mvc-jstl-foreach-tag-with-example/)
- [Duyệt List trên JSP bằng JSTL](https://www.geeksforgeeks.org/java/spring-mvc-iterating-list-on-jsp-using-jstl/)

## Spring MVC với REST API

REST API trong Spring MVC cho phép các hệ thống giao tiếp với nhau bằng các HTTP method. Nó cho phép cung cấp và sử dụng dịch vụ theo cách chuẩn hóa.

- [Request POST](https://www.geeksforgeeks.org/java/how-to-make-post-request-in-java-spring/)
- [Request bằng method get()](https://www.geeksforgeeks.org/java/how-to-make-get-method-request-in-java-spring/)
- [Request DELETE](https://www.geeksforgeeks.org/java/how-to-make-delete-request-in-spring/)
- [Lấy dữ liệu từ một REST API mã nguồn mở bằng Spring MVC](https://www.geeksforgeeks.org/java/opensource-rest-api-url-and-retrieving-data-from-it-by-using-spring-mvc/)
- [Lấy thông tin trường đại học/cao đẳng qua REST API](https://www.geeksforgeeks.org/java/spring-mvc-get-university-college-details-via-rest-api/)

## Spring MVC với cơ sở dữ liệu

Tích hợp cơ sở dữ liệu trong Spring MVC cho phép lưu và lấy dữ liệu bền vững. Nó dùng JDBC, Hibernate hoặc JPA cho các thao tác CRUD.

- [Thao tác CRUD](07-16-crud-operations.md)
- [Project dùng Spring MVC và Hibernate 5](https://www.geeksforgeeks.org/java/how-to-create-a-project-using-spring-mvc-and-hibernate-5/)
- [Tích hợp với MySQL](07-15-integration-with-mysql.md)
- [Project mẫu tìm bác sĩ trực tuyến với MySQL](07-17-finding-doctors-online-with-mysql.md)
- [Project mẫu tính tiền điện](https://www.geeksforgeeks.org/java/spring-mvc-with-mysql-sample-project-for-calculating-electricity-bill/)
- [MySQL và JUnit – tìm nhân viên theo địa điểm](https://www.geeksforgeeks.org/java/spring-mvc-with-mysql-and-junit-finding-employees-based-on-location/)

## Các tính năng nâng cao và hữu ích

Các tính năng nâng cao mở rộng Spring MVC với các tiện ích như upload file, phân trang và tiles. Chúng cải thiện hiệu năng, tính module và trải nghiệm người dùng.

- [Upload file](https://www.geeksforgeeks.org/springboot/spring-mvc-file-upload/)
- [Phân trang kèm ví dụ](https://www.geeksforgeeks.org/java/spring-mvc-pagination-with-example/)
- [Nhiều controller](https://www.geeksforgeeks.org/java/spring-mvc-multiple-controller/)
- [Nhiều resolver mapping](https://www.geeksforgeeks.org/java/spring-mvc-multiple-resolver-mapping/)
- [Tiles](https://www.geeksforgeeks.org/java/spring-mvc-tiles/)
- [Nạp giá trị literal từ file properties](https://www.geeksforgeeks.org/java/spring-how-to-load-literal-values-from-properties-file/)
- [Ứng dụng không cần file web.xml](https://www.geeksforgeeks.org/java/spring-mvc-application-without-web-xml-file/)
- [Khắc phục lỗi "web.xml is missing and failOnMissingWebXml is set to true"](https://www.geeksforgeeks.org/java/how-to-resolve-web-xml-is-missing-and-failonmissingwebxml-is-set-to-true-in-eclipse-sts/)

> *Ghi chú của người dịch: hai bài trong mục lục Advanced Java đã được dịch nhưng không có trong trang này: [@PathVariable](07-09-pathvariable-annotation.md) và [@Controller và @RestController](07-13-controller-vs-restcontroller.md).*
