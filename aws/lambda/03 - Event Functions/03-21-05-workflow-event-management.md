# Managing Lambda workflows and events

> Nguồn: **AWS Lambda Developer Guide — Managing Lambda workflows and events**
> <https://docs.aws.amazon.com/lambda/latest/dg/workflow-event-management.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều phối lấy code làm đầu với durable functions](#1-điều-phối-lấy-code-làm-đầu-với-durable-functions)
2. [Điều phối workflow với Step Functions](#2-điều-phối-workflow-với-step-functions)
3. [Quản lý event với EventBridge và EventBridge Scheduler](#3-quản-lý-event-với-eventbridge-và-eventbridge-scheduler)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi xây dựng ứng dụng serverless với Lambda, bạn thường cần cách để điều phối việc thực thi function và xử lý event. AWS cung cấp một số cách tiếp cận để điều phối Lambda Event Function:

- [Lambda durable functions](03-12-00-durable-functions.md) để điều phối workflow lấy code làm đầu bên trong Lambda
- AWS Step Functions để điều phối workflow trực quan trên nhiều service
- Amazon EventBridge Scheduler và Amazon EventBridge cho các kiến trúc hướng sự kiện và lập lịch

Bạn cũng có thể tích hợp các cách tiếp cận này với nhau. Ví dụ, bạn có thể dùng EventBridge Scheduler để trigger durable function hoặc workflow Step Functions khi xảy ra các event cụ thể, hoặc cấu hình workflow publish event tới EventBridge Scheduler tại các điểm thực thi được định nghĩa. Các chủ đề sau trong mục này cung cấp thêm thông tin về cách bạn có thể dùng các lựa chọn điều phối này.

**💡 Giải thích thêm**

| Bạn cần | Dùng |
| --- | --- |
| Nhiều bước nối tiếp, viết ngay trong code Java | Durable functions |
| Nối nhiều AWS service, muốn thấy sơ đồ | Step Functions |
| Một event kích hoạt nhiều nơi nhận độc lập | EventBridge |
| Chạy theo giờ hoặc lịch cron | EventBridge Scheduler |

Trong ví dụ của AWS ở trên, phần "khi xảy ra event" và "publish event" là việc của **EventBridge**, còn EventBridge Scheduler chỉ chạy theo thời gian.

## 1. Điều phối lấy code làm đầu với durable functions

**📘 Theo docs AWS**

Lambda durable functions cung cấp một cách tiếp cận lấy code làm đầu để điều phối workflow, cho phép bạn xây dựng các workflow có trạng thái, chạy lâu trực tiếp trong Lambda function. Khác với các service điều phối bên ngoài, durable functions giữ logic workflow trong code, giúp dễ quản lý phiên bản, test và bảo trì hơn, cùng với business logic của bạn.

Durable functions lý tưởng khi bạn cần:

- **Dùng ngôn ngữ lập trình chuẩn:** Định nghĩa workflow bằng các ngôn ngữ lập trình quen thuộc như JavaScript và Python
- **Quy trình chạy lâu:** Thực thi workflow có thể chạy tới một năm, vượt xa giới hạn invocation 30 phút
- **Phát triển đơn giản hơn:** Giữ logic workflow và business logic trong cùng codebase để dễ bảo trì và test hơn
- **Chờ mà vẫn tiết kiệm chi phí:** Tạm dừng việc thực thi trong các trạng thái chờ mà không tiêu thụ tài nguyên tính toán
- **Quản lý trạng thái dựng sẵn:** Tự động checkpoint và lưu trạng thái mà không cần cấu hình lưu trữ bên ngoài

Để được giúp chọn giữa durable functions và Step Functions, xem [Durable functions or Step Functions](03-12-04-durable-step-functions.md).

Để biết thêm về durable functions, xem [Lambda durable functions](03-12-00-durable-functions.md).

**💡 Giải thích thêm**

Docs chỉ nhắc JavaScript và Python, nhưng cũng có SDK cho Java. Các bài về durable functions (chương 03-12) có ví dụ Java.

## 2. Điều phối workflow với Step Functions

**📘 Theo docs AWS**

AWS Step Functions là một service điều phối workflow giúp bạn phối hợp nhiều Lambda function và các AWS service khác thành các workflow có cấu trúc. Các workflow này có thể duy trì trạng thái, xử lý lỗi bằng cơ chế retry tinh vi, và xử lý dữ liệu ở quy mô lớn.

Step Functions cung cấp hai loại workflow để đáp ứng các nhu cầu điều phối khác nhau:

**Standard workflow**

Lý tưởng cho các workflow chạy lâu, có thể kiểm toán, cần ngữ nghĩa thực thi exactly-once. Standard workflow có thể chạy tới một năm, cung cấp lịch sử thực thi chi tiết và hỗ trợ debug trực quan. Chúng phù hợp với các quy trình như xử lý đơn hàng, pipeline xử lý dữ liệu, hoặc các job phân tích nhiều bước.

**Express workflow**

Được thiết kế cho workload có tốc độ event cao, thời lượng ngắn, với ngữ nghĩa thực thi at-least-once. Express workflow có thể chạy tới năm phút và lý tưởng cho việc xử lý event khối lượng lớn, biến đổi dữ liệu streaming, hoặc các kịch bản nạp dữ liệu IoT. Chúng cung cấp throughput cao hơn và chi phí có thể thấp hơn so với Standard workflow.

> **Lưu ý**
>
> Để biết thêm về các loại workflow của Step Functions, xem [Choosing workflow type in Step Functions](https://docs.aws.amazon.com/step-functions/latest/dg/choosing-workflow-type.html).

Trong các workflow này, Step Functions cung cấp hai loại Map state để xử lý song song:

**Inline Map**

Xử lý các item từ một mảng JSON trong lịch sử thực thi của workflow cha. Inline Map hỗ trợ tới 40 vòng lặp đồng thời và phù hợp với các bộ dữ liệu nhỏ hơn hoặc khi bạn cần giữ mọi xử lý trong một lần thực thi. Để biết thêm thông tin, xem [Using Map state in Inline mode](https://docs.aws.amazon.com/step-functions/latest/dg/amazon-states-language-map-state.html).

**Distributed Map**

Cho phép xử lý workload song song quy mô lớn bằng cách lặp qua các bộ dữ liệu vượt 256 KiB hoặc cần hơn 40 vòng lặp đồng thời. Với hỗ trợ tới 10.000 lần thực thi workflow con song song, Distributed Map rất phù hợp để xử lý dữ liệu bán cấu trúc lưu trong Amazon S3, như file JSON hoặc CSV, nên lý tưởng cho xử lý batch và các thao tác ETL. Để biết thêm thông tin, xem [Using Map state in Distributed mode](https://docs.aws.amazon.com/step-functions/latest/dg/state-map-distributed.html).

Bằng cách kết hợp các loại workflow và Map state này, Step Functions cung cấp một bộ công cụ linh hoạt và mạnh mẽ để điều phối các ứng dụng serverless phức tạp, từ thao tác quy mô nhỏ tới pipeline xử lý dữ liệu quy mô lớn.

Để bắt đầu dùng Lambda với Step Functions, xem [Orchestrating Lambda functions with Step Functions](03-11-18-with-step-functions.md).

## 3. Quản lý event với EventBridge và EventBridge Scheduler

**📘 Theo docs AWS**

Amazon EventBridge là một event bus service giúp bạn xây dựng kiến trúc hướng sự kiện. Nó định tuyến event giữa các AWS service, ứng dụng tích hợp và ứng dụng software as a service (SaaS). EventBridge Scheduler là một serverless scheduler. Với EventBridge Scheduler, bạn có thể tạo, chạy và quản lý tác vụ từ một service trung tâm, invoke Lambda function theo lịch bằng biểu thức cron và rate, hoặc cấu hình các invocation một lần.

Amazon EventBridge và EventBridge Scheduler giúp bạn xây dựng kiến trúc hướng sự kiện với Lambda. EventBridge định tuyến event giữa các AWS service, ứng dụng tích hợp và ứng dụng SaaS, trong khi EventBridge Scheduler cung cấp khả năng lập lịch cụ thể để invoke Lambda function định kỳ hoặc một lần.

Các service này cung cấp một số khả năng chính khi làm việc với Lambda function:

- Tạo rule khớp và định tuyến event tới Lambda function bằng EventBridge
- Thiết lập function invocation định kỳ bằng biểu thức cron và rate với EventBridge Scheduler
- Cấu hình function invocation một lần vào ngày giờ cụ thể
- Định nghĩa time window linh hoạt và retry policy cho các invocation theo lịch

Để biết thêm thông tin, xem [Invoke a Lambda Event Function on a schedule](03-11-09-with-eventbridge-scheduler.md).
