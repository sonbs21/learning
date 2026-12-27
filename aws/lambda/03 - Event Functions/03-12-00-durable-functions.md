# Lambda durable functions

> Nguồn: **AWS Lambda Developer Guide — Lambda durable functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-functions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lợi ích chính](#1-lợi-ích-chính)
2. [Khi nào dùng durable functions](#2-khi-nào-dùng-durable-functions)
   - [2.1. So sánh durable functions với Step Functions](#21-so-sánh-durable-functions-với-step-functions)
3. [Cách hoạt động](#3-cách-hoạt-động)
4. [Bước tiếp theo](#4-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với AWS Lambda durable functions, bạn có thể xây dựng các ứng dụng nhiều bước và AI workflow có khả năng chống chịu lỗi, thực thi được tới một năm mà vẫn giữ tiến độ một cách đáng tin cậy bất chấp các gián đoạn. Khi một durable function chạy, toàn bộ vòng đời này được gọi là một durable execution. Nó dùng các checkpoint để theo dõi tiến độ và tự động phục hồi sau lỗi thông qua replay: thực thi lại từ đầu nhưng bỏ qua phần việc đã hoàn thành.

Trong mỗi function, bạn dùng các durable operation làm khối xây dựng cơ bản. Step thực thi business logic với khả năng retry và theo dõi tiến độ dựng sẵn, còn wait tạm ngưng execution mà không phát sinh phí compute, nên rất phù hợp cho các quy trình chạy lâu như workflow có con người tham gia (human-in-the-loop) hoặc polling các dependency bên ngoài. Dù bạn xử lý đơn hàng, phối hợp microservice hay điều phối các ứng dụng AI dạng agent, durable functions tự động duy trì trạng thái và phục hồi sau lỗi trong khi bạn viết code bằng các ngôn ngữ lập trình quen thuộc.

> **Lưu ý**
>
> Hướng dẫn này nói về các chủ đề của dịch vụ Lambda như deploy, cấu hình, quyền, invocation, giám sát và quota. Về tài liệu lập trình với SDK, các tutorial khởi đầu nhanh và hướng dẫn riêng cho từng ngôn ngữ, xem [AWS Durable Execution SDK Developer Guide](https://docs.aws.amazon.com/durable-execution/).

**Các trang con**

- [Basic concepts](03-12-01-durable-basic-concepts.md)
- [Creating Lambda durable functions](03-12-02-00-durable-getting-started.md)
- [Configure Lambda durable functions](03-12-03-durable-configuration.md)
- [Durable functions or Step Functions](03-12-04-durable-step-functions.md)
- [Examples and use cases](03-12-05-durable-examples.md)
- [Security and permissions for Lambda durable functions](03-12-06-durable-security.md)
- [Encrypting AWS Lambda durable execution data](03-12-07-durable-encryption.md)
- [Durable execution SDK](03-12-08-00-durable-execution-sdk.md)
- [Invoking Lambda durable functions](03-12-09-00-durable-invoking.md)
- [Managing durable executions](03-12-10-00-durable-managing-executions.md)
- [Testing Lambda durable functions](03-12-11-durable-testing.md)
- [Monitoring durable functions](03-12-12-durable-monitoring.md)
- [Best practices for Lambda durable functions](03-12-13-durable-best-practices.md)

**💡 Giải thích thêm**

| Từ | Nghĩa |
| --- | --- |
| Durable function | Function (code) mà bạn viết và deploy |
| Durable execution | Một lần chạy trọn vẹn của function đó, kéo dài được tới một năm |
| Checkpoint | Điểm lưu tiến độ |
| Replay | Chạy lại code từ đầu, nhưng bỏ qua phần đã hoàn thành |
| Step | Durable operation chạy business logic, có retry sẵn |
| Wait | Durable operation tạm ngưng, không tốn phí compute |

## 1. Lợi ích chính

**📘 Theo docs AWS**

**Viết code chống chịu lỗi một cách tự nhiên:** Với các cấu trúc lập trình quen thuộc, bạn viết code tự động xử lý lỗi. Checkpoint dựng sẵn, retry trong suốt và phục hồi tự động giúp business logic của bạn luôn gọn gàng và tập trung.

**Chỉ trả tiền cho những gì bạn dùng:** Trong các thao tác wait, function của bạn tạm ngưng mà không phát sinh phí compute. Với các workflow chạy lâu, chờ hàng giờ hay hàng ngày, bạn chỉ trả tiền cho thời gian xử lý thực tế, không trả cho thời gian chờ nhàn rỗi.

**Vận hành đơn giản:** Với mô hình serverless của Lambda, bạn có khả năng scale tự động, kể cả scale về 0, mà không phải quản lý hạ tầng. Durable functions tự động xử lý việc quản lý trạng thái, logic retry và phục hồi sau lỗi, giảm chi phí vận hành.

## 2. Khi nào dùng durable functions

**📘 Theo docs AWS**

**Phối hợp ngắn hạn:** Phối hợp thanh toán, tồn kho và vận chuyển qua nhiều service với rollback tự động khi có lỗi. Xử lý đơn hàng qua các bước kiểm tra, ủy quyền thanh toán, phân bổ tồn kho và hoàn tất đơn hàng với đảm bảo hoàn thành.

**Xử lý thanh toán một cách tin cậy:** Xây dựng các luồng thanh toán chống chịu lỗi, duy trì trạng thái giao dịch khi có lỗi và tự động xử lý retry. Phối hợp việc ủy quyền nhiều bước, kiểm tra gian lận và quyết toán qua nhiều nhà cung cấp thanh toán, với khả năng kiểm toán đầy đủ ở mọi bước.

**Xây dựng AI workflow đáng tin cậy:** Tạo các AI workflow nhiều bước, nối chuỗi các lời gọi model, đưa phản hồi của con người vào và xử lý các task chạy lâu một cách tất định (deterministic) khi có lỗi. Tự động tiếp tục sau khi tạm ngưng, và chỉ trả tiền cho thời gian thực thi thực tế.

**Điều phối việc hoàn tất đơn hàng phức tạp:** Phối hợp xử lý đơn hàng qua các hệ thống tồn kho, thanh toán, vận chuyển và thông báo với khả năng chống chịu lỗi dựng sẵn. Tự động xử lý lỗi một phần, giữ nguyên trạng thái đơn hàng bất chấp gián đoạn, và chờ các event bên ngoài một cách hiệu quả mà không tiêu tốn tài nguyên compute.

**Tự động hóa workflow nghiệp vụ nhiều bước:** Xây dựng các workflow đáng tin cậy cho việc tiếp nhận nhân viên mới, phê duyệt khoản vay và các quy trình tuân thủ kéo dài nhiều ngày hoặc nhiều tuần. Duy trì trạng thái workflow qua các lần phê duyệt của con người, các tích hợp hệ thống và các task theo lịch, đồng thời cho thấy đầy đủ trạng thái và lịch sử của quy trình.

### 2.1. So sánh durable functions với Step Functions

**📘 Theo docs AWS**

Cả durable functions và Step Functions đều cung cấp khả năng điều phối workflow với việc quản lý trạng thái tự động. Khác biệt chính là chúng chạy ở đâu và bạn định nghĩa workflow như thế nào:

- **Durable functions:** Chạy bên trong Lambda, dùng các ngôn ngữ lập trình thông thường, được quản lý trong môi trường Lambda
- **Step Functions:** Service độc lập, DSL dạng đồ thị hoặc công cụ thiết kế trực quan, được quản lý hoàn toàn và không cần bảo trì

Durable functions lý tưởng cho việc phát triển ứng dụng trong Lambda, nơi workflow gắn chặt với business logic. Step Functions vượt trội ở việc điều phối workflow qua nhiều AWS service, nơi bạn cần thiết kế trực quan, tích hợp sẵn với hơn 220 service và hạ tầng không cần bảo trì.

Để xem so sánh chi tiết, xem [Durable functions or Step Functions](03-12-04-durable-step-functions.md).

## 3. Cách hoạt động

**📘 Theo docs AWS**

Về bản chất, durable functions là các Lambda function thông thường dùng cơ chế checkpoint/replay để theo dõi tiến độ và hỗ trợ các thao tác chạy lâu thông qua những điểm tạm ngưng do người dùng định nghĩa, thường được gọi là durable execution. Sau khi function của bạn tiếp tục từ một wait hoặc một gián đoạn, hệ thống thực hiện replay. Trong lúc replay, code của bạn chạy lại từ đầu nhưng bỏ qua các checkpoint đã hoàn thành, dùng kết quả đã lưu thay vì thực thi lại các thao tác đã xong. Cơ chế replay này đảm bảo tính nhất quán đồng thời cho phép các execution chạy lâu.

Để tận dụng cơ chế checkpoint-và-replay này trong ứng dụng của bạn, Lambda cung cấp một durable execution SDK. SDK che đi sự phức tạp của việc quản lý checkpoint và replay, và đưa ra các primitive đơn giản gọi là durable operation để bạn dùng trong code. SDK có sẵn cho JavaScript, TypeScript, Python, Java, Go, Rust và C# (.NET), tích hợp liền mạch với quy trình phát triển Lambda hiện có của bạn.

Với SDK, bạn bọc Lambda event handler của mình, và SDK sẽ cung cấp một DurableContext cùng với event. Context này cho bạn truy cập các durable operation như step và wait. Bạn viết logic của function như code tuần tự bình thường, nhưng thay vì gọi trực tiếp các service, bạn bọc các lời gọi đó trong step để có checkpoint và retry tự động. Khi cần tạm dừng execution, bạn thêm wait để tạm ngưng function mà không phát sinh phí. SDK xử lý mọi phức tạp của việc quản lý trạng thái và replay ở phía sau, nên code của bạn vẫn gọn gàng, dễ đọc.

![Sơ đồ cho thấy Lambda durable functions dùng checkpoint để lưu tiến độ và replay để tiếp tục sau khi bị gián đoạn.](https://docs.aws.amazon.com/lambda/latest/dg/images/how_durable_works.png)

**💡 Giải thích thêm**

Một function có `step A → wait → step B` sẽ chạy như sau:

| Lần chạy | Step A | Wait | Step B |
| --- | --- | --- | --- |
| Lần đầu | Thực thi, lưu checkpoint | Tạm ngưng, function dừng | Chưa tới |
| Sau khi hết wait (replay từ đầu) | Bỏ qua, lấy kết quả đã lưu | Bỏ qua, đã xong | Thực thi |

Phần code nằm **ngoài** các durable operation thì chạy lại ở mỗi lần replay.

## 4. Bước tiếp theo

**📘 Theo docs AWS**

- [AWS Durable Execution SDK Developer Guide](https://docs.aws.amazon.com/durable-execution/) – tài liệu tham khảo SDK, hướng dẫn khởi đầu nhanh, test và hướng dẫn theo ngôn ngữ
- [Bắt đầu với durable functions](03-12-02-00-durable-getting-started.md)
- [Durable functions or Step Functions](03-12-04-durable-step-functions.md)
- [Giám sát và debug durable functions](03-12-12-durable-monitoring.md)
- [Xem lại bảo mật và quyền](03-12-06-durable-security.md)
- [Encrypting AWS Lambda durable execution data](03-12-07-durable-encryption.md)
- [Làm theo các best practice](03-12-13-durable-best-practices.md)
