# Augment Lambda Event Functions using Lambda extensions

> Nguồn: **AWS Lambda Developer Guide — Augment Lambda Event Functions using Lambda extensions**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-extensions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Execution environment](#1-execution-environment)
2. [Ảnh hưởng tới hiệu năng và tài nguyên](#2-ảnh-hưởng-tới-hiệu-năng-và-tài-nguyên)
3. [Quyền](#3-quyền)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng Lambda extension để bổ sung khả năng cho Lambda Event Function. Ví dụ, dùng Lambda extension để tích hợp Event Function với các công cụ giám sát, quan sát, bảo mật và quản trị mà bạn ưa dùng. Bạn có thể chọn từ nhiều công cụ do các [AWS Lambda Partner](https://aws.amazon.com/lambda/partners/) cung cấp, hoặc [tự tạo Lambda extension của mình](03-17-03-runtimes-extensions-api.md).

Lambda hỗ trợ external extension và internal extension. External extension chạy như một process độc lập trong execution environment và tiếp tục chạy sau khi Event Function invocation được xử lý xong. Vì extension chạy như các process riêng, bạn có thể viết chúng bằng ngôn ngữ khác với Event Function. Mọi [Lambda Event Function runtime](03-05-00-lambda-runtimes.md) đều hỗ trợ extension.

Internal extension chạy như một phần của runtime process. Event Function truy cập internal extension bằng wrapper script hoặc các cơ chế trong process như `JAVA_TOOL_OPTIONS`. Để biết thêm thông tin, xem [Modifying the runtime environment](03-05-03-runtimes-modify.md).

Bạn có thể thêm extension vào Event Function bằng Lambda console, AWS Command Line Interface (AWS CLI), hoặc các service và công cụ infrastructure as code (IaC) như CloudFormation, AWS Serverless Application Model (AWS SAM) và Terraform.

Bạn bị tính phí cho thời gian thực thi mà extension tiêu thụ (theo từng 1 ms). Không mất phí khi cài extension của chính bạn. Để biết thêm về giá cho extension, xem [AWS Lambda Pricing](https://aws.amazon.com/lambda/pricing/). Để biết giá của các extension đối tác, xem website của các đối tác đó. Xem [AWS Lambda extensions partners](03-17-02-extensions-api-partners.md) để có danh sách các extension đối tác chính thức.

**Các trang con**

- [Configuring Lambda extensions](03-17-01-extensions-configuration.md)
- [AWS Lambda extensions partners](03-17-02-extensions-api-partners.md)
- [Using the Lambda Extensions API to create extensions](03-17-03-runtimes-extensions-api.md)
- [Accessing real-time telemetry data for extensions using the Telemetry API](03-17-04-00-telemetry-api.md)

**💡 Giải thích thêm**

| | External extension | Internal extension |
| --- | --- | --- |
| Chạy ở đâu | Process riêng | Trong runtime process (với Java là trong cùng JVM) |
| Sau khi function trả kết quả | Vẫn chạy tiếp được | Không |
| Ngôn ngữ | Bất kỳ | Cùng runtime |
| Ví dụ với Java | Chương trình trong `/opt/extensions/` | Java agent nạp qua `JAVA_TOOL_OPTIONS=-javaagent:...` |

Đa số người dùng chỉ cần gắn extension có sẵn. Bạn chỉ cần đọc các trang về Extensions API và Telemetry API nếu muốn tự viết extension.

## 1. Execution environment

**📘 Theo docs AWS**

Lambda invoke Event Function trong một [execution environment](03-01-01-02-lambda-runtime-environment.md), nơi cung cấp một môi trường runtime an toàn và cô lập. Execution environment quản lý các tài nguyên cần để chạy Event Function và hỗ trợ vòng đời cho runtime và extension của Event Function.

Vòng đời của execution environment gồm các giai đoạn sau:

- `Init`: Trong giai đoạn này, Lambda tạo hoặc unfreeze một execution environment với các tài nguyên đã cấu hình, tải code của function và mọi layer, khởi tạo các extension, khởi tạo runtime, rồi chạy code khởi tạo của function (code nằm ngoài handler chính). Giai đoạn `Init` diễn ra trong lần invocation đầu tiên, hoặc trước các function invocation nếu bạn đã bật [provisioned concurrency](03-09-02-provisioned-concurrency.md).

  Giai đoạn `Init` được chia thành ba giai đoạn con: `Extension init`, `Runtime init` và `Function init`. Các giai đoạn con này đảm bảo mọi extension và runtime hoàn tất việc thiết lập trước khi code function chạy.

  Khi [SnapStart](03-13-00-snapstart.md) được kích hoạt, giai đoạn `Init` diễn ra khi bạn publish một phiên bản function. Lambda lưu một snapshot trạng thái bộ nhớ và đĩa của execution environment đã khởi tạo, lưu trữ snapshot đã mã hóa và cache nó để truy cập với độ trễ thấp. Nếu bạn có một [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) before-checkpoint, code đó chạy ở cuối giai đoạn `Init`.
- `Restore` (chỉ với SnapStart): Khi bạn invoke một function [SnapStart](03-13-00-snapstart.md) lần đầu và khi function scale lên, Lambda khôi phục các execution environment mới từ snapshot đã lưu thay vì khởi tạo function từ đầu. Nếu bạn có một [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) after-restore, code đó chạy ở cuối giai đoạn `Restore`. Bạn bị tính phí cho thời lượng của các runtime hook after-restore. Runtime phải nạp xong và các runtime hook after-restore phải hoàn tất trong giới hạn timeout (10 giây). Nếu không, bạn sẽ nhận SnapStartTimeoutException. Khi giai đoạn `Restore` hoàn tất, Lambda invoke function handler ([giai đoạn Invoke](03-01-01-02-lambda-runtime-environment.md)).
- `Invoke`: Trong giai đoạn này, Lambda invoke function handler. Sau khi function chạy xong, Lambda chuẩn bị xử lý một function invocation khác.
- `Shutdown`: Giai đoạn này được kích hoạt nếu Lambda function không nhận invocation nào trong một khoảng thời gian. Trong giai đoạn `Shutdown`, Lambda tắt runtime, báo cho các extension để chúng dừng gọn gàng, rồi gỡ bỏ environment. Lambda gửi một sự kiện `Shutdown` tới từng extension, báo cho extension biết environment sắp bị tắt.

Trong giai đoạn `Init`, Lambda giải nén các layer chứa extension vào thư mục `/opt` trong execution environment. Lambda tìm extension trong thư mục `/opt/extensions/`, coi mỗi file là một bootstrap thực thi được để khởi chạy extension, và khởi động mọi extension song song.

## 2. Ảnh hưởng tới hiệu năng và tài nguyên

**📘 Theo docs AWS**

Kích thước các extension của Event Function được tính vào giới hạn kích thước deployment package. Với file .zip, tổng kích thước giải nén của Event Function và mọi extension không được vượt giới hạn kích thước deployment package giải nén là 250 MB.

Extension có thể ảnh hưởng tới hiệu năng của Event Function vì chúng dùng chung các tài nguyên của Event Function như CPU, bộ nhớ và lưu trữ. Ví dụ, nếu một extension thực hiện các thao tác nặng về tính toán, bạn có thể thấy thời lượng thực thi của Event Function tăng lên.

Mỗi extension phải khởi tạo xong trước khi Lambda invoke Event Function. Do đó, một extension tốn nhiều thời gian khởi tạo có thể làm tăng độ trễ của Event Function invocation.

Để đo thời gian extension dùng thêm sau khi Event Function thực thi, bạn có thể dùng [function metric](03-10-01-00-monitoring-metrics.md) `PostRuntimeExtensionsDuration`. Để đo mức tăng bộ nhớ sử dụng, bạn có thể dùng metric `MaxMemoryUsed`. Để hiểu ảnh hưởng của một extension cụ thể, bạn có thể chạy các phiên bản khác nhau của Event Function song song với nhau.

> **Lưu ý**
>
> Metric `MaxMemoryUsed` là một trong các [Metrics collected by Lambda Insights](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/Lambda-Insights-metrics.html), không phải metric gốc của Lambda.

## 3. Quyền

**📘 Theo docs AWS**

Extension truy cập được các tài nguyên giống như Event Function. Vì extension được thực thi trong cùng environment với Event Function, các quyền được dùng chung giữa Event Function và extension.

Với file .zip, bạn có thể tạo một CloudFormation template để đơn giản hóa việc gắn cùng một cấu hình extension, gồm cả các quyền AWS Identity and Access Management (IAM), vào nhiều Event Function.

**💡 Giải thích thêm**

Gắn extension của bên thứ ba nghĩa là cho code của họ dùng execution role của function. Chỉ dùng extension từ nguồn bạn tin tưởng, và giữ quyền của execution role ở mức tối thiểu.
