# Giới thiệu Spring Boot

> Nguồn: https://www.geeksforgeeks.org/springboot/introduction-to-spring-boot/

Spring là một trong những framework phổ biến nhất để xây dựng ứng dụng doanh nghiệp, nhưng các project Spring truyền thống cần cấu hình XML rất nhiều, khiến chúng phức tạp với người mới. Spring Boot giải quyết vấn đề này bằng cách cung cấp một framework sẵn dùng, đạt chuẩn production, chạy trên nền Spring, loại bỏ cấu hình rườm rà (boilerplate) và cho phép phát triển nhanh.

- Giảm thời gian phát triển nhờ đơn giản hóa việc thiết lập project
- Cung cấp các giá trị mặc định có chủ kiến (opinionated defaults) để ra quyết định nhanh hơn
- Giúp xây dựng và deploy các ứng dụng độc lập (standalone) dễ dàng hơn

## Tính năng

Spring Boot cung cấp mọi tính năng của Spring trong khi dễ dùng hơn đáng kể. Đây là các tính năng chính:

- **Auto-Configuration (tự động cấu hình):** Spring Boot tự động cấu hình ứng dụng dựa trên các dependency có trong project.
- **Server nhúng:** Spring Boot có sẵn các server nhúng như Tomcat, Jetty hoặc Undertow, cho phép ứng dụng chạy mà không cần cài server bên ngoài.
- **Deploy dễ dàng:** ứng dụng Spring Boot có thể được đóng gói thành file JAR hoặc WAR và deploy trực tiếp lên server hoặc môi trường cloud. Tính đến năm 2025, nó tích hợp liền mạch với Docker và Kubernetes để deploy và mở rộng theo kiểu cloud-native dễ dàng hơn.
- **Ứng dụng độc lập:** ứng dụng có thể chạy dưới dạng file JAR thực thi được với một method `main()` đơn giản.
- **Kiến trúc dựa trên microservice:** Spring Boot hỗ trợ xây dựng các service độc lập, theo module thay vì một ứng dụng nguyên khối (monolithic), cải thiện khả năng mở rộng, khả năng bảo trì và tính linh hoạt khi deploy.

## Quá trình phát triển của Spring Boot

Spring Boot ra đời năm 2013 sau một yêu cầu trên JIRA của Mike Youngstrom nhằm đơn giản hóa việc khởi tạo (bootstrapping) Spring.

**Các phiên bản Spring Boot chính:**

- Spring Boot 1.0 (tháng 4/2014)
- Spring Boot 2.0 (tháng 3/2018)
- Spring Boot 3.0 (tháng 11/2022) (đưa vào Jakarta EE 9+, hỗ trợ GraalVM)
- Phiên bản mới nhất (2025): Spring Boot 3.x (cải tiến về observability, native image và container hóa)

## Kiến trúc Spring Boot

Để hiểu kiến trúc của Spring Boot, hãy xem xét các tầng và thành phần khác nhau của nó.

![introduction-to-Spring-Boot](https://media.geeksforgeeks.org/wp-content/uploads/20250828113913303626/introduction-to-Spring-Boot.webp)
*Kiến trúc luồng của Spring Boot*

Hãy tìm hiểu kiến trúc phân tầng trong phát triển ứng dụng, giúp tổ chức code bằng cách tách trách nhiệm ra các tầng khác nhau, cải thiện khả năng bảo trì và mở rộng.

- **Client Layer:** người dùng hoặc hệ thống bên ngoài gửi request HTTP/HTTPS để tương tác với ứng dụng.
- **Controller Layer (tầng hiển thị):** xử lý request của client, chuyển chúng tới tầng service và trả về response.
- **Service Layer (tầng business logic):** chứa business logic và điều phối thao tác giữa tầng controller và tầng repository.
- **Repository Layer (tầng truy cập dữ liệu):** quản lý các thao tác cơ sở dữ liệu như tạo, đọc, cập nhật và xóa (CRUD).
- **Model Layer (tầng entity):** biểu diễn cấu trúc dữ liệu của ứng dụng và ánh xạ đối tượng Java tới bảng cơ sở dữ liệu.
- **Database Layer:** hệ thống lưu trữ, nơi dữ liệu ứng dụng được lưu bền vững và truy xuất.

### Luồng request trong Spring Boot

```
Client -> Controller -> Service -> Repository -> Database
 <- Repository <- Service <- Controller <- Client (Response)
```

- Client gửi một HTTP request (GET/POST/PUT/DELETE) tới ứng dụng.
- Controller nhận request và ánh xạ nó tới endpoint phù hợp.
- Tầng Service thực thi business logic cần thiết.
- Tầng Repository làm việc với Database để thực hiện các thao tác CRUD.
- Database trả dữ liệu được yêu cầu về cho Repository.
- Repository chuyển dữ liệu ngược lại cho tầng Service.
- Service xử lý kết quả (nếu cần) và trả về cho Controller.
- Controller chuẩn bị và gửi response cuối cùng cho Client.
- Nếu dùng Spring MVC, response có thể là JSON/XML hoặc một view được render (như trang JSP hoặc Thymeleaf), tùy thiết kế ứng dụng.

### Ứng dụng của Spring Boot

Spring Boot được dùng rộng rãi trong phát triển phần mềm hiện đại nhờ sự đơn giản, khả năng mở rộng và các tính năng sẵn sàng cho production. Đây là một số ứng dụng chính:

- **Ứng dụng doanh nghiệp:** xây dựng các ứng dụng phức tạp như Hệ thống Quản lý Bệnh viện, Hệ thống Ngân hàng hoặc giải pháp ERP với cấu hình tối thiểu.
- **Ứng dụng cloud-native:** tích hợp liền mạch với Docker, Kubernetes và các nền tảng cloud (AWS, Azure, GCP) để deploy và mở rộng.
- **Ứng dụng thời gian thực:** hỗ trợ Reactive Programming cho ứng dụng chat, nền tảng streaming, hệ thống IoT và hệ thống hướng sự kiện.
- **Ứng dụng xử lý theo lô (batch):** với Spring Batch, Spring Boot được dùng cho ETL (Extract, Transform, Load), tạo báo cáo và xử lý dữ liệu lớn.
