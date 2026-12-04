# Các câu hỏi thường gặp về AWS JSON protocol của Amazon SQS (Amazon SQS AWS JSON protocol FAQs)

> Nguồn: [Amazon SQS AWS JSON protocol FAQs](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-json-faqs.html)

Chủ đề này đề cập đến các câu hỏi thường gặp về việc sử dụng AWS JSON protocol với Amazon SQS.

## AWS JSON protocol là gì, và nó khác gì so với các request và response hiện có của Amazon SQS API? (What is AWS JSON protocol, and how does it differ from existing Amazon SQS API requests and responses?)

JSON là một trong những phương thức truyền dữ liệu (wiring method) được sử dụng và chấp nhận rộng rãi nhất để giao tiếp giữa các hệ thống không đồng nhất (heterogeneous). Amazon SQS sử dụng JSON làm phương tiện giao tiếp giữa một AWS SDK client (ví dụ Java, Python, Golang, JavaScript) và Amazon SQS server. Một HTTP request của một API operation của Amazon SQS nhận input dưới dạng JSON. Operation của Amazon SQS được thực thi và response của việc thực thi được gửi lại cho SDK client dưới dạng JSON. So với AWS query, JSON hiệu quả hơn trong việc truyền dữ liệu giữa client và server.

- AWS JSON protocol của Amazon SQS đóng vai trò trung gian (mediator) giữa Amazon SQS client và server.
- Server không hiểu ngôn ngữ lập trình mà operation của Amazon SQS được viết bằng, nhưng nó hiểu AWS JSON protocol.
- AWS JSON protocol của Amazon SQS sử dụng serialization (chuyển object sang định dạng JSON) và deserialization (chuyển định dạng JSON sang object) giữa Amazon SQS client và server.

## Làm thế nào để bắt đầu với AWS JSON protocol cho Amazon SQS? (How do I get started with AWS JSON protocols for Amazon SQS?)

Để bắt đầu với phiên bản AWS SDK mới nhất nhằm đạt được tốc độ nhắn tin (messaging) nhanh hơn cho Amazon SQS, hãy nâng cấp AWS SDK của bạn lên phiên bản được chỉ định hoặc bất kỳ phiên bản nào sau đó. Để tìm hiểu thêm về các SDK client, xem cột Guide trong bảng dưới đây.

Sau đây là danh sách các phiên bản SDK theo từng ngôn ngữ hỗ trợ AWS JSON protocol để sử dụng với các API của Amazon SQS:

| Ngôn ngữ (Language) | SDK client repository | Phiên bản SDK client yêu cầu (Required SDK client version) | Hướng dẫn (Guide) |
| --- | --- | --- | --- |
| C++ | [aws/aws-sdk-cpp](https://github.com/aws/aws-sdk-cpp) | [1.11.98](https://github.com/aws/aws-sdk-cpp/releases/tag/1.11.198) | [AWS SDK for C++](https://aws.amazon.com/sdk-for-cpp/) |
| Golang 1.x | [aws/aws-sdk-go](https://github.com/aws/aws-sdk-go) | [v1.47.7](https://github.com/aws/aws-sdk-go/releases/tag/v1.47.7) | [AWS SDK for Go](https://aws.amazon.com/sdk-for-go/) |
| Golang 2.x | [aws/aws-sdk-go-v2](https://github.com/aws/aws-sdk-go-v2) | [v1.28.0](https://github.com/aws/aws-sdk-go-v2/blob/release-2023-11-09/service/sqs/CHANGELOG.md#v1270-2023-11-09) | [AWS SDK for Go V2](https://aws.github.io/aws-sdk-go-v2/docs/) |
| Java 1.x | [aws/aws-sdk-java](https://github.com/aws/aws-sdk-java) | [1.12.585](https://github.com/aws/aws-sdk-java/releases/tag/1.12.585) | [AWS SDK for Java](https://aws.amazon.com/sdk-for-java/) |
| Java 2.x | [aws/aws-sdk-java-v2](https://github.com/aws/aws-sdk-java-v2) | [2.21.19](https://github.com/aws/aws-sdk-java-v2/releases/tag/2.21.19) | [AWS SDK for Java](https://aws.amazon.com/sdk-for-java/) |
| JavaScript v2.x | [aws/aws-sdk-js](https://github.com/aws/aws-sdk-js) | [JavaScript on AWS](https://aws.amazon.com/developer/language/javascript/) | |
| JavaScript v3.x | [aws/aws-sdk-js-v3](https://github.com/aws/aws-sdk-js-v3) | [v3.447.0](https://github.com/aws/aws-sdk-js-v3/releases/tag/v3.447.0) | [JavaScript on AWS](https://aws.amazon.com/developer/language/javascript/) |
| .NET | [aws/aws-sdk-net](https://github.com/aws/aws-sdk-net) | [3.7.681.0](https://github.com/aws/aws-sdk-net/releases/tag/3.7.681.0) | [AWS SDK for .NET](https://aws.amazon.com/sdk-for-net/) |
| PHP | [aws/aws-sdk-php](https://github.com/aws/aws-sdk-php) | [3.285.2](https://github.com/aws/aws-sdk-php/releases/tag/3.285.2) | [AWS SDK for PHP](https://aws.amazon.com/sdk-for-php/) |
| Python-boto3 | [boto/boto3](https://github.com/boto/boto3) | [1.28.82](https://github.com/boto/boto3/releases/tag/1.28.82) | [AWS SDK for Python (Boto3)](https://aws.amazon.com/sdk-for-python/) |
| Python-botocore | [boto/botocore](https://github.com/boto/botocore/) | [1.31.82](https://github.com/boto/botocore/releases/tag/1.31.82) | [AWS SDK for Python (Boto3)](https://aws.amazon.com/sdk-for-python/) |
| awscli | [AWS CLI](https://github.com/aws/aws-cli) | [1.29.82](https://github.com/aws/aws-cli/releases/tag/1.29.82) | [AWS Command Line Interface](https://aws.amazon.com/cli/) |
| Ruby | [aws/aws-sdk-ruby](https://github.com/aws/aws-sdk-ruby) | [1.67.0](https://rubygems.org/gems/aws-sdk-sqs/versions/1.67.0) | [AWS SDK for Ruby](https://aws.amazon.com/sdk-for-ruby/) |

> **Ghi chú của người dịch:** bảng gốc của AWS có vài chỗ không khớp: dòng C++ hiển thị `1.11.98` nhưng link trỏ tới release `1.11.198`; dòng Golang 2.x ghi `v1.28.0` nhưng link trỏ tới changelog `v1.27.0`; dòng JavaScript v2.x bị lệch cột (không có phiên bản cụ thể).

## Rủi ro khi bật JSON protocol cho các workload Amazon SQS của tôi là gì? (What are the risks of enabling JSON protocol for my Amazon SQS workloads?)

Nếu bạn đang dùng một bản triển khai tùy chỉnh (custom implementation) của AWS SDK, hoặc kết hợp các client tùy chỉnh với AWS SDK để tương tác với Amazon SQS mà sinh ra các response dựa trên AWS Query (hay còn gọi là dựa trên XML), nó có thể không tương thích với AWS JSON protocol. Nếu gặp bất kỳ vấn đề nào, hãy liên hệ AWS Support.

## Nếu tôi đã dùng phiên bản AWS SDK mới nhất, nhưng giải pháp mã nguồn mở (open source) của tôi không hỗ trợ JSON thì sao? (What if I am already on the latest AWS SDK version, but my open sourced solution does not support JSON?)

Bạn phải đổi phiên bản SDK về phiên bản trước phiên bản bạn đang dùng. Xem [How do I get started with AWS JSON protocols for Amazon SQS?](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-json-faqs.html#json-protocol-getting-started) để biết thêm thông tin. Các phiên bản AWS SDK được liệt kê trong [How do I get started with AWS JSON protocols for Amazon SQS?](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-json-faqs.html#json-protocol-getting-started) dùng JSON wire protocol cho các API của Amazon SQS. Nếu bạn đổi AWS SDK về phiên bản trước đó, các API của Amazon SQS sẽ dùng AWS query.

## Những ngôn ngữ nào được hỗ trợ cho AWS JSON protocol dùng trong các API của Amazon SQS? (What languages are supported for AWS JSON protocol used in Amazon SQS APIs?)

Amazon SQS hỗ trợ tất cả các ngôn ngữ mà AWS SDK đã ở trạng thái khả dụng chung (generally available – GA). Hiện tại, chúng tôi không hỗ trợ Kotlin, Rust hoặc Swift. Để tìm hiểu thêm về các ngôn ngữ khác, xem [Tools to Build on AWS](https://aws.amazon.com/developer/tools/).

## Những region nào được hỗ trợ cho AWS JSON protocol dùng trong các API của Amazon SQS? (What regions are supported for AWS JSON protocol used in Amazon SQS APIs)

Amazon SQS hỗ trợ AWS JSON protocol trong tất cả các [AWS region](https://docs.aws.amazon.com/general/latest/gr/sqs-service.html) mà Amazon SQS có mặt.

## Tôi có thể kỳ vọng cải thiện độ trễ ra sao khi nâng cấp lên các phiên bản AWS SDK được chỉ định cho Amazon SQS dùng AWS JSON protocol? (What latency improvements can I expect when upgrading to the specified AWS SDK versions for Amazon SQS using the AWS JSON protocol?)

AWS JSON protocol hiệu quả hơn trong việc serialization và deserialization request và response so với AWS query protocol. Dựa trên các bài kiểm thử hiệu năng của AWS với payload message 5 KB, JSON protocol cho Amazon SQS giảm độ trễ xử lý message đầu-cuối (end-to-end) tới 23%, đồng thời giảm mức sử dụng CPU và bộ nhớ phía client của ứng dụng.

## AWS query protocol có bị ngừng hỗ trợ (deprecated) không? (Will AWS query protocol be deprecated?)

AWS query protocol sẽ tiếp tục được hỗ trợ. Bạn có thể tiếp tục dùng AWS query protocol chừng nào phiên bản AWS SDK của bạn được đặt ở bất kỳ phiên bản nào trước các phiên bản được liệt kê trong [How do I get started with AWS JSON protocols for Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-json-faqs.html#json-protocol-getting-started).

## Tôi có thể tìm thêm thông tin về AWS JSON protocol ở đâu? (Where can I find more information about AWS JSON protocol?)

Bạn có thể tìm thêm thông tin về JSON protocol tại [AWS JSON 1.0 protocol](https://smithy.io/2.0/aws/protocols/aws-json-1_0-protocol.html) trong tài liệu *Smithy*. Để biết thêm về các API request của Amazon SQS dùng AWS JSON protocol, xem [Making query API requests using AWS JSON protocol in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-making-api-requests-json.html).
