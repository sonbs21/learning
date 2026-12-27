# Durable execution SDK

> Nguồn: **AWS Lambda Developer Guide — Durable execution SDK**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-execution-sdk.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [SDK làm những gì](#1-sdk-làm-những-gì)
2. [Durable operation](#2-durable-operation)
3. [Cách tính phí durable operation](#3-cách-tính-phí-durable-operation)
   - [3.1. Thao tác cơ bản](#31-thao-tác-cơ-bản)
   - [3.2. Thao tác callback](#32-thao-tác-callback)
   - [3.3. Thao tác kết hợp](#33-thao-tác-kết-hợp)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Durable execution SDK là nền tảng để xây dựng durable functions. Nó cung cấp các primitive để checkpoint tiến độ, xử lý retry và quản lý luồng thực thi. SDK che đi sự phức tạp của việc quản lý checkpoint và replay, cho phép bạn viết code tuần tự tự động trở nên chịu được lỗi.

SDK có sẵn cho JavaScript, TypeScript, Python, Java, Go, Rust và C# (.NET). Để xem tài liệu API đầy đủ, tutorial khởi đầu nhanh và hướng dẫn riêng cho từng ngôn ngữ, xem [AWS Durable Execution SDK Developer Guide](https://docs.aws.amazon.com/durable-execution/).

**Các trang con**

- [Supported runtimes for durable functions](03-12-08-01-durable-supported-runtimes.md)

## 1. SDK làm những gì

**📘 Theo docs AWS**

**Quản lý checkpoint:** SDK tự động tạo checkpoint khi function của bạn thực thi các durable operation. Mỗi checkpoint ghi lại loại thao tác, đầu vào và kết quả. Khi function hoàn thành một step, SDK lưu checkpoint trước khi tiếp tục. Việc này đảm bảo function có thể tiếp tục từ bất kỳ thao tác đã hoàn thành nào nếu bị gián đoạn.

**Điều phối replay:** Khi function tiếp tục sau một wait hoặc gián đoạn, SDK thực hiện replay. Nó chạy code của bạn từ đầu nhưng bỏ qua các thao tác đã hoàn thành, dùng kết quả checkpoint đã lưu thay vì thực thi lại chúng. SDK đảm bảo replay là tất định. Với cùng đầu vào và checkpoint log, function của bạn cho ra cùng kết quả.

**Cô lập trạng thái:** SDK duy trì trạng thái execution tách biệt khỏi business logic của bạn. Mỗi durable execution có checkpoint log riêng mà các execution khác không truy cập được. SDK mã hóa dữ liệu checkpoint khi lưu trữ và đảm bảo trạng thái nhất quán giữa các lần replay.

Để xem giải thích chi tiết về cách checkpoint hoạt động và hành vi replay, xem [Key concepts](https://docs.aws.amazon.com/durable-execution/getting-started/key-concepts/) trong AWS Durable Execution SDK Developer Guide.

## 2. Durable operation

**📘 Theo docs AWS**

SDK cung cấp cho function của bạn một đối tượng `DurableContext`. Context này thay cho Lambda context thông thường và cung cấp các method để tạo checkpoint, quản lý luồng thực thi và phối hợp với các hệ thống bên ngoài.

`DurableContext` cung cấp các thao tác sau để xây dựng durable workflow:

| Thao tác | Mô tả |
| --- | --- |
| [Step](https://docs.aws.amazon.com/durable-execution/sdk-reference/operations/step/) | Thực thi và checkpoint một đơn vị công việc, với chiến lược retry và ngữ nghĩa thực thi cấu hình được. |
| [Wait](https://docs.aws.amazon.com/durable-execution/sdk-reference/operations/wait/) | Tạm dừng execution trong một khoảng thời gian xác định mà không tiêu tốn tài nguyên compute. |
| [Wait for Condition](https://docs.aws.amazon.com/durable-execution/sdk-reference/operations/wait-for-condition/) | Polling một điều kiện, với checkpoint tự động giữa các lần thử. |
| [Callback](https://docs.aws.amazon.com/durable-execution/sdk-reference/operations/callback/) | Tạm dừng execution và chờ một hệ thống bên ngoài cung cấp đầu vào qua Lambda API. |
| [Invoke](https://docs.aws.amazon.com/durable-execution/sdk-reference/operations/invoke/) | Gọi một Lambda function khác và chờ kết quả của nó, với checkpoint tự động. |
| [Parallel](https://docs.aws.amazon.com/durable-execution/sdk-reference/operations/parallel/) | Thực thi nhiều thao tác đồng thời, với chính sách hoàn thành cấu hình được. |
| [Map](https://docs.aws.amazon.com/durable-execution/sdk-reference/operations/map/) | Xử lý đồng thời từng phần tử trong một collection, có thể kiểm soát mức đồng thời. |
| [Child Context](https://docs.aws.amazon.com/durable-execution/sdk-reference/operations/child-context/) | Tạo một execution context cô lập để nhóm nhiều thao tác. |

Mỗi durable operation tự động tạo checkpoint, đảm bảo function của bạn có thể tiếp tục từ bất kỳ điểm nào. Để xem tài liệu tham khảo API chi tiết, ví dụ code và cách dùng theo ngôn ngữ, xem [SDK Reference](https://docs.aws.amazon.com/durable-execution/sdk-reference/) trong AWS Durable Execution SDK Developer Guide.

**💡 Giải thích thêm**

Tên method tương ứng trong SDK Java 3.1.1 (`DurableContext`):

| Thao tác | Method Java | Bản bất đồng bộ |
| --- | --- | --- |
| Step | `step` | `stepAsync` |
| Wait | `wait` | `waitAsync` |
| Wait for Condition | `waitForCondition` | `waitForConditionAsync` |
| Callback | `waitForCallback`, `createCallback` | `waitForCallbackAsync` |
| Invoke | `invoke` | `invokeAsync` |
| Parallel | `parallel` | – (nhánh trả về `DurableFuture`) |
| Map | `map` | `mapAsync` |
| Child Context | `runInChildContext` | `runInChildContextAsync` |

Các bản `...Async` trả về `DurableFuture`; gọi `get()` để lấy kết quả.

## 3. Cách tính phí durable operation

**📘 Theo docs AWS**

Mỗi durable operation bạn gọi qua `DurableContext` tạo checkpoint để theo dõi tiến độ execution và lưu dữ liệu trạng thái. Các thao tác này phát sinh phí theo mức sử dụng, và checkpoint có thể chứa dữ liệu góp vào chi phí ghi và lưu giữ dữ liệu của bạn. Dữ liệu được lưu gồm dữ liệu event của invocation, payload trả về từ step và dữ liệu truyền vào khi hoàn thành callback. Hiểu cách tính phí durable operation giúp bạn ước lượng chi phí execution và tối ưu workflow. Để biết chi tiết giá, xem [trang giá Lambda](https://aws.amazon.com/lambda/pricing/).

Kích thước payload là kích thước của dữ liệu đã serialize mà một durable operation lưu lại. Dữ liệu được đo bằng byte và kích thước có thể thay đổi tùy serializer mà thao tác dùng. Payload của một thao tác có thể là chính kết quả nếu hoàn thành thành công, hoặc là đối tượng lỗi đã serialize nếu thao tác thất bại.

### 3.1. Thao tác cơ bản

**📘 Theo docs AWS**

Các thao tác cơ bản là khối xây dựng nền tảng của durable functions:

| Thao tác | Thời điểm checkpoint | Số thao tác | Dữ liệu được lưu |
| --- | --- | --- | --- |
| Execution | Started | 1 | Kích thước input payload |
| Execution | Completed (Succeeded/Failed/Stopped) | 0 | Kích thước output payload |
| Step | Retry/Succeeded/Failed | 1 + N lần retry | Kích thước payload trả về của mỗi lần thử |
| Wait | Started | 1 | Không áp dụng |
| WaitForCondition | Mỗi lần poll | 1 + N lần poll | Kích thước payload trả về của mỗi lần poll |
| Invocation-level Retry | Started | 1 | Payload của đối tượng lỗi |

### 3.2. Thao tác callback

**📘 Theo docs AWS**

Các thao tác callback cho phép function của bạn tạm dừng và chờ hệ thống bên ngoài cung cấp đầu vào. Các thao tác này tạo checkpoint khi callback được tạo và khi nó hoàn thành:

| Thao tác | Thời điểm checkpoint | Số thao tác | Dữ liệu được lưu |
| --- | --- | --- | --- |
| CreateCallback | Started | 1 | Không áp dụng |
| Hoàn thành callback qua lời gọi API | Completed | 0 | Payload của callback |
| WaitForCallback | Started | 3 + N lần retry (context + callback + step) | Payload trả về bởi các lần thử của submitter step, cộng hai bản sao của payload callback |

### 3.3. Thao tác kết hợp

**📘 Theo docs AWS**

Các thao tác kết hợp gộp nhiều durable operation để xử lý các pattern phối hợp phức tạp như thực thi song song, xử lý mảng và context lồng nhau:

| Thao tác | Thời điểm checkpoint | Số thao tác | Dữ liệu được lưu |
| --- | --- | --- | --- |
| Parallel | Started | 1 + N nhánh (1 context cha + N context con) | Tối đa hai bản sao của kích thước payload trả về từ mỗi nhánh, cộng trạng thái của từng nhánh |
| Map | Started | 1 + N nhánh (1 context cha + N context con) | Tối đa hai bản sao của kích thước payload trả về từ mỗi lần lặp, cộng trạng thái của từng lần lặp |
| Promise helper | Completed | 1 | Kích thước payload trả về từ promise |
| RunInChildContext | Succeeded/Failed | 1 | Kích thước payload trả về từ context con |

Với các context, như từ `runInChildContext` hoặc được các thao tác kết hợp dùng bên trong, kết quả nhỏ hơn 256 KB được checkpoint trực tiếp. Kết quả lớn hơn không được lưu; thay vào đó, chúng được dựng lại trong lúc replay bằng cách xử lý lại các thao tác của context.

**💡 Giải thích thêm**

Đếm thử số thao tác cho function đơn hàng ở trang [Creating Lambda durable functions](03-12-02-00-durable-getting-started.md), khi không có retry nào:

| Phần | Số thao tác |
| --- | --- |
| Execution bắt đầu | 1 |
| 3 step | 3 |
| 1 wait | 1 |
| Execution hoàn thành | 0 |
| **Tổng** | **5** |
