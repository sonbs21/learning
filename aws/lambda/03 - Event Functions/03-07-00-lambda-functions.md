# Configuring AWS Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Configuring AWS Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-functions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Tìm hiểu cách cấu hình các khả năng và tùy chọn cốt lõi của Lambda Event Function bằng Lambda API hoặc console.

- **[.zip file archives](03-07-01-00-configuration-function-zip.md)** – Tạo deployment package cho Lambda function khi bạn muốn đưa vào dependency, custom runtime layer, hoặc bất kỳ file nào ngoài code function. Deployment package là một file nén .zip chứa code function và dependency.
- **[Container images](03-07-02-images-create.md)** – Dùng container image để đóng gói code function và dependency khi bạn cần kiểm soát nhiều hơn quá trình build, hoặc khi function cần cấu hình runtime tùy chỉnh. Bạn có thể build, test và deploy Lambda function dưới dạng container image bằng các công cụ như Docker CLI.
- **[Self-managed S3 code storage](03-07-03-configuration-self-managed-storage.md)** – Cấu hình function và layer dùng S3 bucket của chính bạn để lưu code. Lambda tham chiếu code trực tiếp từ S3 bucket của bạn, nhờ đó không còn giới hạn của Lambda-managed storage và giảm thời gian tới lần invoke đầu tiên.
- **[Memory](03-07-04-configuration-memory.md)** – Tìm hiểu cách tăng memory của function và khi nào nên tăng.
- **[Ephemeral storage](03-07-05-configuration-ephemeral-storage.md)** – Tìm hiểu cách tăng dung lượng lưu trữ tạm của function và khi nào nên tăng.
- **[Timeout](03-07-07-configuration-timeout.md)** – Tìm hiểu cách tăng giá trị timeout của function và khi nào nên tăng.
- **[Environment variables](03-07-08-00-configuration-envvars.md)** – Bạn có thể làm cho code function dễ chuyển đổi giữa các môi trường và giữ secret ngoài code bằng cách lưu chúng trong cấu hình function dưới dạng biến môi trường.
- **[Outbound networking](03-07-09-configuration-vpc.md)** – Bạn có thể dùng Lambda function với các tài nguyên AWS trong một Amazon VPC. Kết nối function với VPC cho bạn truy cập các tài nguyên trong private subnet, như relational database và cache.
- **[Inbound networking](03-07-12-configuration-vpc-endpoints.md)** – Bạn có thể dùng interface VPC endpoint để gọi Lambda function mà không đi qua internet công cộng.
- **[File system](03-07-13-00-configuration-filesystem.md)** – Bạn có thể dùng Lambda function để mount một Amazon EFS vào một thư mục cục bộ. File system cho phép code function truy cập và sửa các tài nguyên dùng chung một cách an toàn và ở concurrency cao.
- **[Aliases](03-07-14-00-configuration-aliases.md)** – Bạn có thể cấu hình client gọi một Lambda function version cụ thể bằng alias, thay vì phải cập nhật client.
- **[Versions](03-07-15-configuration-versions.md)** – Bằng cách publish một version của function, bạn có thể lưu code và cấu hình thành một tài nguyên riêng không thể thay đổi.
- **[Tags](03-07-16-configuration-tags.md)** – Dùng tag để bật attribute-based access control (ABAC), để sắp xếp các Lambda function, và để lọc và tạo báo cáo về function bằng dịch vụ AWS Cost Explorer hoặc AWS Billing and Cost Management.
- **[Response streaming](03-07-17-00-configuration-response-streaming.md)** – Bạn có thể cấu hình Lambda function URL để stream response payload về client. Response streaming có lợi cho các ứng dụng nhạy cảm với độ trễ vì cải thiện time to first byte (TTFB). Lý do là bạn có thể gửi từng phần response về client ngay khi có. Ngoài ra, bạn có thể dùng response streaming để xây dựng function trả về payload lớn hơn.
- **[Metadata endpoint](03-07-18-configuration-metadata-endpoint.md)** – Dùng Lambda metadata endpoint để biết function đang chạy ở Availability Zone nào. Nhờ đó bạn có thể tối ưu độ trễ bằng cách định tuyến tới tài nguyên cùng AZ, và triển khai các mẫu resilience có nhận biết AZ.

**💡 Giải thích thêm**

| Muốn cấu hình | Đọc |
| --- | --- |
| Cách đóng gói và lưu code | .zip file archives, Container images, Self-managed S3 code storage |
| Tài nguyên khi chạy | Memory, Ephemeral storage, Timeout |
| Cấu hình và secret | Environment variables |
| Mạng và file | Outbound networking, Inbound networking, File system |
| Phát hành và quản lý | Versions, Aliases, Tags |
