# Kiểm thử REST API và các test case thủ công

> Nguồn: https://www.geeksforgeeks.org/software-testing/rest-api-testing-and-manual-test-cases/
>
> (Mục "Testing REST APIs (with Postman or curl)" trong mục lục Advanced Java trỏ về bài này.)

Kiểm thử REST API là việc kiểm tra tính đúng đắn, hiệu năng và độ tin cậy của các API theo nguyên tắc REST. Khác với kiểm thử giao diện (GUI), kiểm thử REST API tập trung vào việc kiểm tra request-response ở tầng thông điệp bằng các công cụ như Postman hoặc cURL.

### Mục tiêu

- Đảm bảo các endpoint API trả về response như mong đợi.
- Kiểm tra HTTP status code, header và payload.
- Kiểm tra sự tích hợp giữa client và server.
- Đảm bảo các cơ chế bảo mật và xử lý lỗi hoạt động như dự định.

## Các cách kiểm thử REST API

Có nhiều cách tiếp cận để kiểm thử RESTful API tùy theo yêu cầu và môi trường kiểm thử.

1. **Kiểm thử thủ công:** thực hiện bằng các công cụ như Postman hoặc Insomnia để gửi request thủ công và kiểm tra dữ liệu response.
2. **Kiểm thử tự động:** dùng framework và thư viện để tự động hóa các test case API:
   - RestAssured (Java)
   - HTTPClient (Java)
   - SuperTest (JavaScript)
   - Pytest + Requests (Python)
3. **Unit Testing:** lập trình viên viết unit test cho từng method API để kiểm tra hành vi độc lập bằng các mock service.
4. **Integration Testing:** kiểm tra tương tác của API với các service hoặc cơ sở dữ liệu khác để đảm bảo toàn bộ luồng hoạt động đúng từ đầu đến cuối.
5. **Performance Testing:** kiểm tra tốc độ, độ ổn định và khả năng mở rộng của API khi chịu tải bằng các công cụ như JMeter hoặc K6.

## Các bước kiểm thử REST API

Quy trình chung của kiểm thử REST API gồm chuẩn bị môi trường, gửi request và kiểm tra response.

### Bước 1: Thiết lập môi trường kiểm thử

Tạo một môi trường phù hợp để kiểm thử API. Cấu hình các server và cơ sở dữ liệu cần thiết theo yêu cầu của project.

### Bước 2: Chọn công cụ kiểm thử

Chọn các công cụ như Postman, REST-assured hoặc Swagger. Chúng có thể được dùng trực tuyến (trên trình duyệt) hoặc cài đặt cục bộ.

### Bước 3: Nhập endpoint API

Nhập URL của API vào ô request của công cụ bạn chọn.

![Enter the API URL(Postman)](https://media.geeksforgeeks.org/wp-content/uploads/20221031224702/Untitled12.png)
*Nhập endpoint API*

### Bước 4: Chọn HTTP method

Chọn HTTP method phù hợp theo loại thao tác:

- **GET:** lấy dữ liệu
- **POST:** tạo dữ liệu
- **PUT:** cập nhật dữ liệu
- **DELETE:** xóa dữ liệu

![Select the HTTP Method(Postman)](https://media.geeksforgeeks.org/wp-content/uploads/20221031224044/Untitled11.png)
*Chọn HTTP method*

### Bước 5: Thêm header

Nhập các header cần thiết (như `Content-Type`, `Authorization` hoặc `Accept`) vào phần header.

![Provide Headers(Postman)](https://media.geeksforgeeks.org/wp-content/uploads/20221031225205/Untitled13.png)
*Nhập header*

### Bước 6: Khai báo tham số

Nếu cần query parameter hoặc path parameter, hãy thêm chúng vào tab Params.

**Ví dụ:** `id=101` để lọc hoặc tìm kiếm.

![Write in params(key , value , [Description] is optional) the variables.](https://media.geeksforgeeks.org/wp-content/uploads/20221031225602/Untitled14.png)

### Bước 7: Cung cấp request body

Chuyển sang tab Body và chọn định dạng dữ liệu phù hợp, ví dụ JSON.

![Provide the Body content(Postman)](https://media.geeksforgeeks.org/wp-content/uploads/20221031230152/Untitled15.png)
*Cung cấp request body*

### Bước 8: Gửi request

Nhấn nút Send để gọi API và xem response của server.

![Click on send button to call the API.(Postman)](https://media.geeksforgeeks.org/wp-content/uploads/20221031230500/Untitled16.png)
*Gửi request*

### Bước 9: Xác nhận và phân tích response

Kiểm tra status code, response body và header để xác nhận kết quả.

![Authenticate the Result.(Postman)](https://media.geeksforgeeks.org/wp-content/uploads/20221031231700/Untitled17.png)

> *Ghi chú của người dịch: bài gốc là hướng dẫn chung với Postman, không có ví dụ dùng cURL dù mục lục ghi "with Postman or curl". Một request tương đương bằng cURL có dạng: `curl -X POST http://localhost:8080/api/details -H "Content-Type: application/json" -d '{"id":1,"name":"John Doe"}'`.*

### Xác nhận kết quả

Để đảm bảo response đúng, hãy phân tích các yếu tố chính như status code và định dạng response.

| Dải status code | Nhóm | Mô tả |
| --- | --- | --- |
| 1xx | Informational | Request đã được nhận và đang xử lý. |
| 2xx | Success | Request đã hoàn thành thành công. |
| 3xx | Redirection | Cần thêm hành động để hoàn tất request. |
| 4xx | Client Error | Request không hợp lệ hoặc truy cập không được phép. |
| 5xx | Server Error | Lỗi ở phía server. |

## Các HTTP status code thường gặp

| Mã | Ý nghĩa |
| --- | --- |
| 200 | OK |
| 201 | Created |
| 204 | No Content |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 405 | Method Not Allowed |
| 500 | Internal Server Error |
| 502 | Bad Gateway |
| 503 | Service Unavailable |

Một bài kiểm thử API thành công xác nhận:

- Status code và content type đúng.
- Cấu trúc response như mong đợi.
- Xử lý lỗi đúng với đầu vào không hợp lệ.

## Các công cụ hàng đầu để kiểm thử REST API

### 1. Postman

Một công cụ có giao diện đồ họa phổ biến cho kiểm thử API thủ công và tự động.

**Tính năng:**

- Dễ thiết lập tham số và header.
- Hỗ trợ tự động hóa qua script và collection.
- Cho phép lưu và tái sử dụng các request API.
- Giao diện phong phú để debug và kiểm tra.

### 2. REST-assured

Một thư viện Java được thiết kế để kiểm thử tự động REST API.

**Tính năng:**

- Hỗ trợ nhiều HTTP method như GET, POST, PUT, DELETE, PATCH.
- Cho phép kiểm thử mà không cần hiểu sâu chi tiết bên trong HTTP.
- Theo cú pháp BDD (Given/When/Then) để dễ đọc.
- Dễ tích hợp với JUnit hoặc TestNG.

### 3. Swagger

Một bộ công cụ mã nguồn mở để thiết kế, viết tài liệu và kiểm thử REST API dựa trên OpenAPI Specification.

**Các thành phần chính:**

- Swagger Editor
- Swagger UI
- Swagger Codegen
- Swagger Core

**Tính năng:**

- Cho phép tạo tài liệu API tương tác.
- Hỗ trợ vòng đời API từ thiết kế tới triển khai.
- Quản lý API tập trung và cộng tác.
- Hỗ trợ thiết kế API an toàn và quản lý phiên bản.

### 4. Karate DSL

Một framework mã nguồn mở cho tự động hóa API, xây dựng trên nền Cucumber và Java.

**Tính năng:**

- Hỗ trợ kiểm tra JSON và XML.
- Cho phép chạy test song song đa luồng.
- Đơn giản hóa việc viết test nhờ ngôn ngữ chuyên biệt (DSL) của nó.
- Có sẵn các assertion và kiểm tra schema.
- Cho phép chuyển đổi cấu hình và tái sử dụng payload.

### 5. Katalon Studio

Một công cụ tự động hóa toàn diện cho kiểm thử API, Web, Mobile và Desktop.

**Tính năng:**

- Hỗ trợ cả REST và SOAP API.
- Cho phép import API từ Postman, Swagger hoặc WSDL.
- Có chế độ kiểm thử thủ công và viết script.
- Có kiểm thử theo dữ liệu (data-driven) và báo cáo có sẵn.
- Tích hợp với các công cụ CI/CD để tự động hóa triển khai.

## Các thách thức khi kiểm thử REST API

- **Thiết lập ban đầu:** cấu hình môi trường kiểm thử, cơ sở dữ liệu và server cần kiến thức kỹ thuật và có thể mất thời gian trước khi bắt đầu kiểm thử.
- **Duy trì định dạng dữ liệu:** giữ schema của API luôn cập nhật để đảm bảo các tham số mới hoặc đã sửa vẫn tương thích với code hiện có.
- **Thứ tự gọi API:** API phải được gọi đúng thứ tự; ví dụ, gửi request GET trước POST có thể gây lỗi nếu dữ liệu chưa tồn tại.
- **Kiểm tra tham số:** kiểm tra mọi tham số đầu vào là thách thức khi phải xác minh nhiều kiểu dữ liệu, khoảng giá trị và định dạng.
- **Kiểm thử tổ hợp tham số:** API phức tạp có thể có rất nhiều tổ hợp tham số, khiến việc kiểm thử mọi trường hợp một cách hiệu quả trở nên khó khăn.
- **Kiểm tra thời gian phản hồi:** response API chậm, nhất là khi vượt quá 10 giây, có thể ảnh hưởng xấu tới hiệu năng ứng dụng và trải nghiệm người dùng.
