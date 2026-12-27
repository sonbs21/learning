# Tạo ứng dụng Servlet đầu tiên bằng NetBeans IDE

> Nguồn: https://www.geeksforgeeks.org/java/creating-first-servlet-application-using-netbeans-ide/
>
> (Mục "Working" trong mục lục Advanced Java cũng trỏ về bài này.)

Java Servlets được dùng để xây dựng ứng dụng web động bằng cách xử lý request của client và tạo response trên server. NetBeans IDE đơn giản hóa việc phát triển servlet nhờ các công cụ có sẵn để tạo project, cấu hình và deploy. Trong hướng dẫn này, chúng ta sẽ tạo ứng dụng servlet đầu tiên bằng NetBeans.

- NetBeans hỗ trợ các tính năng Java EE cần cho việc phát triển servlet.
- Cần một servlet container như GlassFish hoặc Tomcat để chạy ứng dụng.

### Điều kiện tiên quyết

- [Cài NetBeans 8.2](https://www.geeksforgeeks.org/java/how-to-install-netbeans-java-ide-on-windows/)
- Plugin Java EE
- GlassFish 5.0 Server.

## Các bước tạo ứng dụng Servlet bằng NetBeans IDE

Làm theo các bước sau để tạo và chạy một ứng dụng Servlet đơn giản bằng NetBeans IDE.

### Bước 1: Tạo Web Application

Chọn File > New > Java Web > Web Application. Nhập Project Name và Project Location.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220118193442/11.png)

### Bước 2: Cấu hình Server

Chọn server để deploy (Apache Tomcat hoặc GlassFish), chọn plugin Java EE, đặt context path, rồi nhấn Next hoặc Finish để tiếp tục.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220118201832/2.png)

### Bước 3: Thêm lớp Servlet

Trong Source Packages, chuột phải -> New -> Servlet -> nhập tên lớp và package.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220118202250/32.png)

![](https://media.geeksforgeeks.org/wp-content/uploads/20220118202521/4.png)

### Bước 4: Cấu hình deploy Servlet

Khai báo tên servlet và URL pattern bằng `web.xml` hoặc annotation.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220118203756/5.png)

### Bước 5: Viết logic cho Servlet

Cài đặt logic xử lý request bên trong method `doGet()` hoặc `doPost()` của lớp servlet.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220118203914/61.png)

### Bước 6: Tạo trang Index HTML

Tạo `index.html` để gọi servlet hoặc gửi dữ liệu nhập vào.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220118204013/71.png)

### Bước 7: Build và chạy project

Nhấn Clean and Build, rồi Run project.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220118204150/82.png)

### Bước 8: Xem kết quả

Mở trình duyệt và xem kết quả trên localhost với URL đã khai báo.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220118204406/9.png)

![](https://media.geeksforgeeks.org/wp-content/uploads/20220118204419/10.png)
