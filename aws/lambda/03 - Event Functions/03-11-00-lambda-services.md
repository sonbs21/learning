# Invoking Lambda with events from other AWS services

> Nguồn: **AWS Lambda Developer Guide — Invoking Lambda with events from other AWS services**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-services.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo trigger](#1-tạo-trigger)
2. [Thời gian chờ response của các bên gọi đồng bộ](#2-thời-gian-chờ-response-của-các-bên-gọi-đồng-bộ)
3. [Các service có thể gọi Lambda Event Function](#3-các-service-có-thể-gọi-lambda-event-function)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Một số AWS service có thể gọi trực tiếp Lambda Event Function bằng *trigger*. Các service này đẩy (push) event tới Lambda, và function được gọi ngay khi event đã chỉ định xảy ra. Trigger phù hợp với các event rời rạc và xử lý thời gian thực. Khi bạn [tạo trigger bằng Lambda console](#1-tạo-trigger), console tương tác với AWS service tương ứng để cấu hình event notification trên service đó. Trigger thực chất được lưu và quản lý bởi service sinh ra event, không phải bởi Lambda.

Event là dữ liệu có cấu trúc ở định dạng JSON. Cấu trúc JSON khác nhau tùy service sinh ra nó và loại event, nhưng tất cả đều chứa dữ liệu mà function cần để xử lý event.

Ngoài các invocation hướng sự kiện (event-driven), bạn có thể dùng Lambda với [Amazon EC2](03-11-07-services-ec2.md), [self-managed Apache Kafka](03-11-01-00-with-kafka-esm.md) và [Kubernetes](03-11-12-with-kubernetes.md).

Một Event Function có thể có nhiều trigger. Mỗi trigger hoạt động như một client gọi function của bạn một cách độc lập, và mỗi event mà Lambda truyền cho function chỉ có dữ liệu từ một trigger. Lambda chuyển event document thành một object và truyền nó cho function handler của bạn.

Tùy service, invocation hướng sự kiện có thể là [đồng bộ](03-08-01-invocation-sync.md) hoặc [bất đồng bộ](03-08-02-00-invocation-async.md).

- Với synchronous invocation, service sinh ra event chờ response từ function của bạn. Service đó định nghĩa dữ liệu mà function cần trả về trong response. Service kiểm soát chiến lược xử lý lỗi, chẳng hạn có retry khi có lỗi hay không.
- Với asynchronous invocation, Lambda đưa event vào hàng đợi trước khi truyền cho function. Khi Lambda đưa event vào hàng đợi, nó lập tức gửi response thành công cho service sinh ra event. Sau khi function xử lý event, Lambda không trả response về cho service sinh ra event.

**💡 Giải thích thêm**

| | Đồng bộ | Bất đồng bộ |
| --- | --- | --- |
| Service gọi có chờ function không | Có, chờ response | Không, nhận "thành công" ngay khi event vào hàng đợi |
| Kết quả function trả về đi đâu | Về service gọi | Không được trả về service gọi |
| Ai quyết định chiến lược lỗi | Service gọi | Trang này chỉ nói Lambda xếp hàng event, không mô tả thêm |

## 1. Tạo trigger

**📘 Theo docs AWS**

Cách dễ nhất để tạo trigger là dùng Lambda console. Khi bạn tạo trigger bằng console, Lambda tự động thêm các permission cần thiết vào [resource-based policy](03-23-02-02-00-access-control-resource-based.md) của Event Function.

**Để tạo trigger bằng Lambda console**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function bạn muốn tạo trigger.
3. Trong khung **Function overview**, chọn **Add trigger**.
4. Chọn AWS service mà bạn muốn dùng để gọi function.
5. Điền các tùy chọn trong khung **Trigger configuration** và chọn **Add**. Tùy AWS service bạn chọn để gọi function, các tùy chọn cấu hình trigger sẽ khác nhau.

## 2. Thời gian chờ response của các bên gọi đồng bộ

**📘 Theo docs AWS**

Một Event Function có thể chạy tới 30 phút. Khi một service gọi function của bạn theo kiểu đồng bộ, service đó có thể ngừng chờ response trước khi function chạy xong. Function của bạn vẫn tiếp tục chạy cho tới khi trả về hoặc chạm timeout, và bạn bị tính phí cho khoảng thời gian đó. Bảng sau cho biết một số service chờ response trong bao lâu.

| Bên gọi | Bên gọi chờ bao lâu |
| --- | --- |
| [Amazon API Gateway](03-11-02-00-services-apigateway.md) REST API | Mặc định 29 giây (integration timeout) |
| [Amazon API Gateway](03-11-02-00-services-apigateway.md) HTTP API | 30 giây (integration timeout tối đa) |
| [Amazon Cognito user pool trigger](https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-working-with-lambda-triggers.html) | 5 giây |
| [AWS Step Functions](03-11-18-with-step-functions.md) | Cho tới khi function trả về |
| [Lambda function URL](03-08-09-00-urls-configuration.md) | Cho tới khi function trả về |

**💡 Giải thích thêm**

Ví dụ đọc từ bảng: REST API mặc định bỏ cuộc sau 29 giây, nhưng function đứng sau vẫn chạy tiếp tới khi xong hoặc timeout, và phần chạy thêm đó vẫn tính tiền.

## 3. Các service có thể gọi Lambda Event Function

**📘 Theo docs AWS**

Bảng sau liệt kê các service có thể gọi Lambda Event Function.

| Service | Cách gọi |
| --- | --- |
| [Amazon Managed Streaming for Apache Kafka](03-11-01-01-00-with-msk.md) | [Event source mapping](03-08-03-00-invocation-eventsourcemapping.md) |
| [Self-managed Apache Kafka](03-11-01-02-00-with-kafka.md) | [Event source mapping](03-08-03-00-invocation-eventsourcemapping.md) |
| [Amazon API Gateway](03-11-02-00-services-apigateway.md) | Hướng sự kiện; synchronous invocation |
| [AWS CloudFormation](03-11-04-services-cloudformation.md) | Hướng sự kiện; asynchronous invocation |
| [Amazon CloudWatch Logs](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/SubscriptionFilters.html#LambdaFunctionExample) | Hướng sự kiện; asynchronous invocation |
| [AWS CodeCommit](https://docs.aws.amazon.com/codecommit/latest/userguide/how-to-notify-lambda-cc.html) | Hướng sự kiện; asynchronous invocation |
| [AWS CodePipeline](https://docs.aws.amazon.com/codepipeline/latest/userguide/actions-invoke-lambda-function.html) | Hướng sự kiện; asynchronous invocation |
| [Amazon Cognito](https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-events.html) | Hướng sự kiện; synchronous invocation |
| [AWS Config](../06%20-%20Security/06-04-02-governance-config.md) | Hướng sự kiện; asynchronous invocation |
| [Connect Customer](https://docs.aws.amazon.com/connect/latest/adminguide/connect-lambda-functions.html) | Hướng sự kiện; synchronous invocation |
| [Amazon DocumentDB](03-11-05-00-with-documentdb.md) | [Event source mapping](03-08-03-00-invocation-eventsourcemapping.md) |
| [Amazon DynamoDB](03-11-06-00-with-ddb.md) | [Event source mapping](03-08-03-00-invocation-eventsourcemapping.md) |
| [Elastic Load Balancing (Application Load Balancer)](03-11-08-services-alb.md) | Hướng sự kiện; synchronous invocation |
| [EventBridge](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-what-is.html) | Hướng sự kiện; asynchronous invocation (event bus và rule), synchronous hoặc asynchronous invocation (pipe) |
| [Amazon EventBridge Scheduler](03-11-09-with-eventbridge-scheduler.md) | Hướng sự kiện (theo thời gian); asynchronous invocation |
| [AWS IoT](03-11-10-services-iot.md) | Hướng sự kiện; asynchronous invocation |
| [Amazon Kinesis](03-11-11-00-with-kinesis.md) | [Event source mapping](03-08-03-00-invocation-eventsourcemapping.md) |
| [Amazon Data Firehose](https://docs.aws.amazon.com/firehose/latest/dev/data-transformation.html) | Hướng sự kiện; synchronous invocation |
| [Amazon Lex](https://docs.aws.amazon.com/lexv2/latest/dg/lambda.html) | Hướng sự kiện; synchronous invocation |
| [Amazon MQ](03-11-13-00-with-mq.md) | [Event source mapping](03-08-03-00-invocation-eventsourcemapping.md) |
| [Amazon Simple Email Service](https://docs.aws.amazon.com/ses/latest/dg/receiving-email-action-lambda.html) | Hướng sự kiện; asynchronous invocation |
| [Amazon Simple Notification Service](03-11-20-00-with-sns.md) | Hướng sự kiện; asynchronous invocation |
| [Amazon Simple Queue Service](03-11-17-00-with-sqs.md) | [Event source mapping](03-08-03-00-invocation-eventsourcemapping.md) |
| [Amazon Simple Storage Service (Amazon S3)](03-11-15-00-with-s3.md) | Hướng sự kiện; asynchronous invocation |
| [Amazon Simple Storage Service Batch](03-11-19-services-s3-batch.md) | Hướng sự kiện; synchronous invocation |
| [Secrets Manager](https://docs.aws.amazon.com/secretsmanager/latest/userguide/rotate-secrets_lambda.html) | Secret rotation |
| [AWS Step Functions](https://docs.aws.amazon.com/step-functions/latest/dg/connect-lambda.html) | Hướng sự kiện; synchronous hoặc asynchronous invocation |
| [Amazon VPC Lattice](https://docs.aws.amazon.com/vpc-lattice/latest/ug/lambda-functions.html) | Hướng sự kiện; synchronous invocation |

**💡 Giải thích thêm**

Bảng trên gom lại thành ba nhóm chính:

| Nhóm | Ví dụ |
| --- | --- |
| Event source mapping | Kafka, DynamoDB, Kinesis, SQS, Amazon MQ, DocumentDB |
| Gọi đồng bộ | API Gateway, ALB, Cognito, Firehose |
| Gọi bất đồng bộ | S3, SNS, SES, EventBridge Scheduler, IoT |
