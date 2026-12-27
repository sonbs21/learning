# Understanding retry behavior in Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Understanding retry behavior in Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/invocation-retries.html>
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

Khi gọi trực tiếp một Event Function, bạn quyết định chiến lược xử lý các lỗi liên quan tới code của function. Lambda không tự động retry các loại lỗi này thay bạn. Để retry, bạn có thể tự gọi lại function, gửi event thất bại tới một queue để debug, hoặc bỏ qua lỗi. Code của function có thể đã chạy xong hoàn toàn, chạy một phần, hoặc chưa chạy gì cả. Nếu bạn retry, hãy bảo đảm code của function xử lý được cùng một event nhiều lần mà không gây ra giao dịch trùng lặp hoặc tác dụng phụ không mong muốn khác.

Khi gọi gián tiếp một function, bạn cần biết hành vi retry của bên gọi và của mọi dịch vụ mà request đi qua. Điều này gồm các kịch bản sau.

- **Asynchronous invocation** – Lambda retry lỗi function hai lần. Nếu function không có đủ capacity để xử lý mọi request đến, event có thể chờ trong queue nhiều giờ trước khi được gửi tới function. Bạn có thể cấu hình dead-letter queue trên function để giữ lại các event không được xử lý thành công. Xem thêm [Adding a dead-letter queue](03-08-02-03-invocation-async-retain-records.md).
- **Event source mapping** – Event source mapping đọc từ stream sẽ retry toàn bộ batch item. Lỗi lặp lại chặn việc xử lý shard bị ảnh hưởng cho tới khi lỗi được giải quyết hoặc các item hết hạn. Để phát hiện shard bị kẹt, bạn có thể giám sát metric [Iterator Age](03-10-01-00-monitoring-metrics.md).

  Với event source mapping đọc từ queue, bạn quyết định khoảng thời gian giữa các lần retry và nơi nhận event thất bại bằng cách cấu hình visibility timeout và redrive policy trên source queue. Xem thêm [How Lambda processes records from stream and queue-based event sources](03-08-03-00-invocation-eventsourcemapping.md) và các chủ đề riêng cho từng dịch vụ trong [Invoking Lambda with events from other AWS services](03-11-00-lambda-services.md).
- **Dịch vụ AWS** – Dịch vụ AWS có thể gọi function [đồng bộ](03-08-01-invocation-sync.md) hoặc bất đồng bộ. Với synchronous invocation, dịch vụ đó quyết định có retry hay không. Ví dụ, Amazon S3 batch operations retry thao tác nếu Lambda Event Function trả về response code `TemporaryFailure`. Các dịch vụ làm proxy cho request từ user hoặc client phía upstream có thể có chiến lược retry riêng, hoặc có thể chuyển error response về cho bên gửi request. Ví dụ, API Gateway luôn chuyển error response về cho bên gửi request.

  Với asynchronous invocation, logic retry giống nhau bất kể nguồn gọi. Mặc định, Lambda retry một asynchronous invocation thất bại tối đa hai lần. Xem thêm [How Lambda handles errors and retries with asynchronous invocation](03-08-02-01-invocation-async-error-handling.md).
- **Account và client khác** – Khi cấp quyền truy cập cho account khác, bạn có thể dùng [resource-based policy](03-23-02-02-00-access-control-resource-based.md) để giới hạn các dịch vụ hoặc tài nguyên mà họ có thể cấu hình để gọi function của bạn. Để bảo vệ function khỏi bị quá tải, hãy cân nhắc đặt một lớp API phía trước function bằng [Amazon API Gateway](03-11-02-00-services-apigateway.md). Để biết cách xử lý lỗi API Gateway, xem [Handling Lambda errors with an API Gateway API](03-11-02-02-services-apigateway-errors.md).

Để giúp bạn xử lý lỗi trong ứng dụng Lambda, Lambda tích hợp với các dịch vụ như Amazon CloudWatch và AWS X-Ray. Bạn có thể kết hợp log, metric, alarm và tracing để nhanh chóng phát hiện và xác định vấn đề trong code function, API hoặc các tài nguyên khác hỗ trợ ứng dụng. Xem thêm [Monitoring, debugging, and troubleshooting Lambda Event Functions](03-10-00-lambda-monitoring.md).

**💡 Giải thích thêm**

| Cách gọi | Ai retry khi function lỗi |
| --- | --- |
| Bạn gọi trực tiếp | Bạn tự quyết định, Lambda không retry |
| Asynchronous | Lambda, mặc định tối đa 2 lần |
| Event source mapping từ stream | Retry cả batch, shard bị chặn tới khi hết lỗi hoặc item hết hạn |
| Event source mapping từ queue | Theo visibility timeout và redrive policy trên source queue |
| Dịch vụ AWS gọi đồng bộ | Dịch vụ đó quyết định |
