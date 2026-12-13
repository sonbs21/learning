# Khác biệt giữa Core Java và Advanced Java

> Nguồn: https://www.geeksforgeeks.org/java/difference-between-core-java-and-advanced-java/

Core Java và Advanced Java là hai giai đoạn quan trọng trên con đường học của một lập trình viên Java. Chúng giúp hiểu cách Java phát triển từ các khái niệm cơ bản tới phát triển ứng dụng thực tế.

- Core Java tập trung vào các khái niệm lập trình nền tảng và xây dựng ứng dụng cơ bản.
- Advanced Java tập trung vào phát triển ứng dụng web, ứng dụng doanh nghiệp và ứng dụng làm việc với cơ sở dữ liệu.

### Core Java

[Core Java](https://www.geeksforgeeks.org/java/introduction-to-java/) là phần nền tảng của lập trình Java, cung cấp các khối xây dựng cơ bản để phát triển ứng dụng chạy độc lập. Nó tập trung vào các khái niệm lập trình thiết yếu và tạo nền móng để học các công nghệ nâng cao.

- Các khái niệm lập trình hướng đối tượng (OOP) như lớp, đối tượng, kế thừa và đa hình
- Collections Framework để xử lý các nhóm đối tượng
- Xử lý exception để quản lý lỗi lúc chạy
- Đa luồng (multithreading) để thực thi nhiều tác vụ cùng lúc

### Advanced Java

[Advanced Java](01-01-what-is-advanced-java.md) là phần mở rộng của Core Java, tập trung vào xây dựng ứng dụng web, ứng dụng phân tán và ứng dụng cấp doanh nghiệp. Nó cung cấp các API và framework để làm việc với cơ sở dữ liệu, mạng và phát triển ứng dụng quy mô lớn.

- JDBC để kết nối cơ sở dữ liệu và thực hiện thao tác CRUD
- Servlet và JSP để xây dựng ứng dụng web động
- Các framework như Spring và Hibernate để phát triển ứng dụng doanh nghiệp
- Web service (REST/SOAP) để giao tiếp giữa các ứng dụng

### Core Java và Advanced Java

Dưới đây là bảng so sánh Core Java và Advanced Java.

| Khía cạnh | Core Java | Advanced Java |
|---|---|---|
| Định nghĩa | Phần cơ bản của Java cho lập trình đa mục đích | Phần chuyên sâu của Java cho ứng dụng doanh nghiệp và ứng dụng web |
| Loại ứng dụng | Ứng dụng chạy độc lập (desktop/console) | Ứng dụng web và ứng dụng cấp doanh nghiệp |
| Lĩnh vực tập trung | Cơ bản về OOP, Collections, đa luồng, xử lý exception | Kết nối cơ sở dữ liệu, Servlet, JSP, web service, EJB |
| Package sử dụng | `java.lang`, `java.util`, `java.io` | `javax.servlet`, `javax.sql`, `javax.mail`, … |
| Độ phức tạp | Phù hợp người mới bắt đầu | Phức tạp hơn, đòi hỏi kiến thức Core Java |
| Lộ trình học | Bước đầu tiên cho người học Java | Bước tiếp theo sau khi nắm vững Core Java |
| Ứng dụng trong ngành | Công cụ desktop, ứng dụng quy mô nhỏ | Ứng dụng web, hệ thống doanh nghiệp, tính toán phân tán |

*Ghi chú của người dịch: "Advanced Java" không phải một phiên bản hay đặc tả chính thức của Java mà là cách gọi quen thuộc (phổ biến ở Ấn Độ) cho nhóm công nghệ nêu trên. Với các ứng dụng hiện đại, `javax.servlet` và `javax.mail` đã đổi thành `jakarta.servlet` và `jakarta.mail`; riêng `javax.sql` vẫn thuộc JDK nên giữ nguyên tên.*
