# AWS Lambda Event Functions (formerly Lambda functions)

> Nguồn: **AWS Lambda Developer Guide — AWS Lambda Event Functions (formerly Lambda functions)**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-functions-chapter.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Mẹo**
>
> Tham gia các workshop thực hành miễn phí cùng chuyên gia Serverless để học cách xây dựng ứng dụng Serverless theo best practice. [Đăng ký workshop serverless miễn phí](https://aws-experience.com/amer/smb/events/series/Get-Hands-On-With-Serverless?trk=188abe3e-9f94-4e84-aefb-398d944ad567%26sc_channel%3del) trên website AWS Experience.

AWS Lambda Event Functions, trước đây gọi là Lambda functions, chạy code của bạn để phản hồi các event từ những nguồn như Amazon Simple Storage Service (Amazon S3), Amazon Simple Queue Service (Amazon SQS) và EventBridge, mà không cần quản lý server. Một function nhận event, chạy handler của bạn và trả về response. Function tự động scale lên và xuống, với giá tính theo mức sử dụng. Để bắt đầu, xem [Create your first function](03-02-getting-started.md). Để biết thêm về [best practice](03-19-best-practices.md), [các ngôn ngữ lập trình](03-04-00-lambda-programming-languages.md), [tenant isolation](03-14-00-tenant-isolation.md) và [các công cụ phát triển và deploy](03-21-00-tools-to-develop-deploy-manage.md), xem các chủ đề liên quan bên dưới.

> **Lưu ý**
>
> **Event Functions** là tên của loại Lambda function ban đầu, và Lambda console gắn nhãn nó là **Event function**. Resource bên dưới không thay đổi: các API operation (như `CreateFunction` và `Invoke`), các AWS SDK, AWS CLI và loại resource `AWS::Lambda::Function` vẫn dùng từ *function*, nên bạn không cần đổi code hay cấu hình nào.

Để biết thông tin về giá, xem [AWS Lambda Pricing](https://aws.amazon.com/lambda/pricing/).

## 1. Khi nào dùng Event Functions

**📘 Theo docs AWS**

Bạn có thể dùng Event Functions cho:

- **Xử lý file**: Tự động xử lý file khi chúng được upload lên Amazon Simple Storage Service. Xem [các ví dụ xử lý file](03-03-00-example-apps.md).
- **Workflow chạy dài**: Xây dựng các workflow nhiều bước, có state, chạy được tới một năm. Xem [durable Lambda functions](03-12-00-durable-functions.md).
- **Thao tác database và tích hợp**: Phản hồi các thay đổi trong database và tự động hóa các luồng dữ liệu. Xem [các ví dụ về database](03-03-00-example-apps.md).
- **Tác vụ theo lịch và định kỳ**: Chạy các thao tác tự động theo lịch đều đặn bằng EventBridge. Xem [các ví dụ về tác vụ theo lịch](03-03-00-example-apps.md).
- **Xử lý stream**: Xử lý các luồng dữ liệu thời gian thực để phân tích và giám sát. Xem [Kinesis Data Streams](03-11-11-00-with-kinesis.md).
- **Ứng dụng web**: Xử lý web request và API request qua Amazon API Gateway, Application Load Balancer hoặc [Lambda function URL](03-08-09-00-urls-configuration.md). Mặc định, mỗi execution environment xử lý một request tại một thời điểm. Trên Lambda Managed Instances, một execution environment xử lý nhiều request đồng thời.
- **Backend cho mobile**: Tạo các API backend an toàn cho ứng dụng mobile và web.
- **Backend cho IoT**: Xử lý API request từ web, mobile, IoT và bên thứ ba. Xem [IoT](03-11-10-services-iot.md).

Để phục vụ HTTP traffic trực tiếp từ một web server tiêu chuẩn, hãy dùng Lambda Web Functions. Xem thêm [AWS Lambda Web Functions](../04%20-%20Web%20Functions/04-00-web-functions.md).

## 2. Event Functions và durable functions

**📘 Theo docs AWS**

[Event Functions](03-00-lambda-functions-chapter.md) chạy tối đa 30 phút mỗi invocation, rất phù hợp cho các tác vụ event-driven như xử lý API request, xử lý file upload hoặc phản hồi thay đổi trong database. Trên Lambda Managed Instances, function có thể chạy tới 90 phút với các invocation bất đồng bộ và invocation qua event source mapping (ESM). [Durable functions](03-12-00-durable-functions.md) mở rộng mô hình này cho các workload cần chạy lâu hơn và sống sót qua các lần gián đoạn. Chúng tự động checkpoint tiến độ để có thể chạy tiếp một cách đáng tin cậy sau lỗi, và có thể chạy tới một năm khi được gọi bất đồng bộ. Hãy dùng durable functions khi bạn cần workflow nhiều bước, bước phê duyệt của con người (human-in-the-loop), hoặc điều phối giữa các dịch vụ trong thời gian dài.

**💡 Giải thích thêm**

| | Thời gian chạy tối đa | Khi nào dùng |
| --- | --- | --- |
| Event Functions | 30 phút mỗi invocation | API request, file upload, thay đổi database |
| Event Functions trên Lambda Managed Instances | 90 phút với invocation bất đồng bộ và ESM | Như trên, nhưng cần chạy lâu hơn |
| Durable functions | 1 năm khi gọi bất đồng bộ | Workflow nhiều bước, chờ người phê duyệt |

**Checkpoint** nghĩa là lưu lại tiến độ. Khi có lỗi, function chạy tiếp từ chỗ đã lưu, không phải làm lại từ đầu.

## 3. Lambda hoạt động như thế nào

**📘 Theo docs AWS**

Khi dùng Lambda, bạn chỉ chịu trách nhiệm về code của mình. Lambda chạy code của bạn trên một hạ tầng compute có tính sẵn sàng cao và quản lý toàn bộ tài nguyên tính toán, bao gồm bảo trì server và hệ điều hành, cấp phát dung lượng, tự động scaling và logging.

Vì Lambda là dịch vụ compute serverless, event-driven, nó dùng cách tiếp cận lập trình khác với ứng dụng web truyền thống. Mô hình sau minh họa cách Lambda hoạt động:

1. Bạn viết và tổ chức code trong các [Lambda function](03-01-00-concepts-basics.md), là những khối cơ bản dùng để tạo nên một ứng dụng Lambda.
2. Bạn kiểm soát bảo mật và quyền truy cập thông qua [Lambda permissions](03-23-00-lambda-permissions.md), dùng [execution role](03-23-01-00-lambda-intro-execution-role.md) để quản lý function của bạn được tương tác với những dịch vụ AWS nào và những resource policy nào được tương tác với code của bạn.
3. Các event source và dịch vụ AWS [kích hoạt (trigger)](03-01-02-concepts-event-driven-architectures.md) Lambda function của bạn, truyền event data dưới định dạng JSON để function xử lý (bao gồm cả event source mapping).
4. [Lambda chạy code của bạn](03-01-01-00-concepts-how-lambda-runs-code.md) bằng runtime theo từng ngôn ngữ (như Node.js và Python), trong các execution environment đóng gói runtime, layer và extension của bạn.

> **Mẹo**
>
> Để học cách xây dựng **giải pháp serverless**, xem [Serverless Developer Guide](https://docs.aws.amazon.com/serverless/latest/devguide/).

## 4. Các tính năng chính

**📘 Theo docs AWS**

**Cấu hình, kiểm soát và deploy ứng dụng an toàn:**

- [Environment variables](03-07-08-00-configuration-envvars.md) thay đổi hành vi ứng dụng mà không cần deploy code mới.
- [Versions](03-07-15-configuration-versions.md) thử nghiệm tính năng mới một cách an toàn trong khi vẫn giữ môi trường production ổn định.
- [Layers](03-16-00-chapter-layers.md) tối ưu việc tái sử dụng và bảo trì code bằng cách chia sẻ các thành phần chung giữa nhiều function.
- [Code signing](../06%20-%20Security/06-09-00-configuration-codesigning.md) thực thi tuân thủ bảo mật bằng cách đảm bảo chỉ code đã được phê duyệt mới lên được hệ thống production.

**Scale và vận hành ổn định:**

- [Kiểm soát concurrency và scaling](03-09-00-lambda-concurrency.md) quản lý chính xác khả năng phản hồi của ứng dụng và mức sử dụng tài nguyên khi traffic tăng đột biến.
- [SnapStart](03-13-00-snapstart.md) giảm đáng kể thời gian cold start. Lambda SnapStart có thể đạt thời gian khởi động dưới một giây, thường không cần thay đổi code của Event Function.
- [Response streaming](03-07-17-00-configuration-response-streaming.md) tối ưu hiệu năng function bằng cách gửi dần các payload lớn để xử lý theo thời gian thực.
- [Container images](03-07-02-images-create.md) đóng gói các function có dependency phức tạp bằng quy trình container.

**Kết nối và tích hợp liền mạch:**

- [VPC networks](03-07-09-configuration-vpc.md) bảo vệ các tài nguyên nhạy cảm và dịch vụ nội bộ.
- [File systems](03-07-13-00-configuration-filesystem.md) tích hợp file system để chia sẻ dữ liệu lâu dài và quản lý các thao tác có state giữa các lần gọi function.
- [Function URLs](03-08-09-00-urls-configuration.md) tạo API và endpoint public mà không cần thêm dịch vụ khác.
- [Extensions](03-17-00-lambda-extensions.md) bổ sung cho function các công cụ giám sát, bảo mật và vận hành.

## 5. Thông tin liên quan

**📘 Theo docs AWS**

- Để biết Lambda hoạt động như thế nào, xem [How Lambda works](03-01-00-concepts-basics.md).
- Để bắt đầu dùng Lambda, xem [Create your first Lambda function](03-02-getting-started.md).
- Để xem danh sách ứng dụng ví dụ, xem [Getting started with example applications and patterns](03-03-00-example-apps.md).
