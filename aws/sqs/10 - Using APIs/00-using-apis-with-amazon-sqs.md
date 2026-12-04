# Sử dụng API với Amazon SQS (Using APIs with Amazon SQS)

> Nguồn: [Using APIs with Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-working-with-apis.html)

Chủ đề này cung cấp thông tin về việc xây dựng (construct) các endpoint của Amazon SQS, thực hiện các query API request bằng method GET và POST, và sử dụng các batch API action. Để biết thông tin chi tiết về các [action](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_Operations.html) của Amazon SQS — bao gồm parameter, lỗi, ví dụ và [kiểu dữ liệu (data type)](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_Types.html) — xem [*Amazon Simple Queue Service API Reference*](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/).

Để truy cập Amazon SQS bằng nhiều ngôn ngữ lập trình khác nhau, bạn cũng có thể sử dụng các [AWS SDK](https://aws.amazon.com/tools/#sdk), vốn có sẵn các chức năng tự động sau:

- Ký (sign) các service request bằng mật mã học (cryptographically)
- Retry request
- Xử lý các error response

Để biết thêm thông tin, xem [Using Amazon SQS with an AWS SDK](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sdk-general-information-section.html).

Về thông tin công cụ dòng lệnh (command line tool), xem các phần Amazon SQS trong [*AWS CLI Command Reference*](https://docs.aws.amazon.com/cli/latest/reference/sqs/index.html) và [*AWS Tools for PowerShell Cmdlet Reference*](https://docs.aws.amazon.com/powershell/latest/reference/).

**Các API của Amazon SQS với AWS JSON protocol (Amazon SQS APIs with AWS JSON protocol)**

Amazon SQS sử dụng AWS JSON protocol làm cơ chế truyền tải (transport mechanism) cho tất cả các API của Amazon SQS trên các [phiên bản AWS SDK](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-json-faqs.html#json-protocol-getting-started) được chỉ định. AWS JSON protocol mang lại thông lượng (throughput) cao hơn, độ trễ (latency) thấp hơn, và giao tiếp giữa các ứng dụng (application-to-application) nhanh hơn. AWS JSON protocol hiệu quả hơn trong việc serialization/deserialization request và response so với AWS query protocol. Nếu bạn vẫn muốn dùng AWS query protocol với các API của SQS, xem [What languages are supported for AWS JSON protocol used in Amazon SQS APIs?](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-json-faqs.html#json-protocol-supported-languages) để biết các phiên bản AWS SDK hỗ trợ AWS query protocol của Amazon SQS.

Amazon SQS sử dụng AWS JSON protocol để giao tiếp giữa các AWS SDK client (ví dụ Java, Python, Golang, JavaScript) và Amazon SQS server. Một HTTP request của một API operation của Amazon SQS nhận input định dạng JSON. Operation của Amazon SQS được thực thi, và response của việc thực thi được gửi lại cho SDK client dưới định dạng JSON. So với AWS query, AWS JSON đơn giản hơn, nhanh hơn, và hiệu quả hơn trong việc truyền dữ liệu giữa client và server.

- AWS JSON protocol đóng vai trò trung gian (mediator) giữa Amazon SQS client và server.
- Server không hiểu ngôn ngữ lập trình mà operation của Amazon SQS được viết bằng, nhưng nó hiểu AWS JSON protocol.
- AWS JSON protocol sử dụng serialization (chuyển object sang định dạng JSON) và de-serialization (chuyển định dạng JSON sang object) giữa Amazon SQS client và server.

Để biết thêm thông tin về AWS JSON protocol với Amazon SQS, xem [Amazon SQS AWS JSON protocol FAQs](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-json-faqs.html).

AWS JSON protocol khả dụng trên [phiên bản AWS SDK](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-json-faqs.html#json-protocol-getting-started) được chỉ định. Để xem phiên bản SDK và ngày phát hành của các ngôn ngữ, xem [AWS SDKs and Tools version support matrix](https://docs.aws.amazon.com/sdkref/latest/guide/version-support-matrix.html) trong *AWS SDKs and Tools Reference Guide*.

**Các chủ đề (Topics)**

- [Making query API requests using AWS JSON protocol in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-making-api-requests-json.html)
- [Making query API requests using AWS query protocol in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-making-api-requests-xml.html)
- [Authenticating requests for Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-api-request-authentication.html)
- [Amazon SQS batch actions](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-batch-api-actions.html)
- [Using Amazon SQS with an AWS SDK](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sdk-general-information-section.html)
