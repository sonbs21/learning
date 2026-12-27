# Configuring CloudWatch log groups

> Nguồn: **AWS Lambda Developer Guide — Configuring CloudWatch log groups**
> <https://docs.aws.amazon.com/lambda/latest/dg/monitoring-cloudwatchlogs-loggroups.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Permission của execution role](#1-permission-của-execution-role)
2. [CloudWatch logging cho Lambda Managed Instances](#2-cloudwatch-logging-cho-lambda-managed-instances)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Mặc định, CloudWatch tự động tạo một log group tên `/aws/lambda/<function name>` cho Lambda Event Function khi nó được gọi lần đầu. Để cấu hình Event Function gửi log tới một log group có sẵn, hoặc để tạo log group mới cho Event Function, bạn có thể dùng Lambda console hoặc AWS CLI. Bạn cũng có thể cấu hình log group tùy chỉnh bằng các lệnh Lambda API [CreateFunction](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html) và [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html), và tài nguyên AWS::Serverless::Function của AWS Serverless Application Model (AWS SAM).

Bạn có thể cấu hình nhiều Lambda Event Function gửi log tới cùng một CloudWatch log group. Ví dụ, bạn có thể dùng một log group duy nhất để lưu log của mọi Lambda Event Function tạo nên một ứng dụng cụ thể. Khi bạn dùng log group tùy chỉnh cho một Lambda Event Function, các log stream Lambda tạo ra có chứa tên và version của Event Function. Điều này bảo đảm giữ được ánh xạ giữa log message và Event Function, kể cả khi bạn dùng cùng một log group cho nhiều Event Function.

Định dạng đặt tên log stream cho log group tùy chỉnh theo quy ước sau:

```
YYYY/MM/DD/<function_name>[<function_version>][<execution_environment_GUID>]
```

Lưu ý khi cấu hình log group tùy chỉnh, tên bạn chọn cho log group phải theo [quy tắc đặt tên của CloudWatch Logs](https://docs.aws.amazon.com/AmazonCloudWatchLogs/latest/APIReference/API_CreateLogGroup.html). Ngoài ra, tên log group tùy chỉnh không được bắt đầu bằng chuỗi `aws/`. Nếu bạn tạo log group tùy chỉnh bắt đầu bằng `aws/`, Lambda sẽ không tạo được log group. Do đó, log của Event Function sẽ không được gửi tới CloudWatch.

**Để đổi log group của function (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một Event Function.
3. Trên trang cấu hình Event Function, chọn **Monitoring and operations tools**.
4. Trong khung **Logging configuration**, chọn **Edit**.
5. Trong khung **Logging group**, ở **CloudWatch log group**, chọn **Custom**.
6. Trong **Custom log group**, nhập tên CloudWatch log group mà bạn muốn function gửi log tới. Nếu bạn nhập tên một log group có sẵn, function sẽ dùng group đó. Nếu không có log group nào mang tên bạn nhập, Lambda sẽ tạo log group mới cho function với tên đó.

**Để đổi log group của Event Function (AWS CLI)**

- Để đổi log group của một Event Function có sẵn, dùng lệnh [update-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-configuration.html).

```
aws lambda update-function-configuration \
  --function-name myFunction \
  --logging-config LogGroup=myLogGroup
```

**Để chỉ định log group tùy chỉnh khi tạo Event Function (AWS CLI)**

- Để chỉ định log group tùy chỉnh khi tạo Lambda Event Function mới bằng AWS CLI, dùng tùy chọn `--logging-config`. Lệnh ví dụ sau tạo một Node.js Lambda Event Function gửi log tới log group tên `myLogGroup`.

```
aws lambda create-function \
  --function-name myFunction \
  --runtime nodejs24.x \
  --handler index.handler \
  --zip-file fileb://function.zip \
  --role arn:aws:iam::123456789012:role/LambdaRole \
  --logging-config LogGroup=myLogGroup
```

## 1. Permission của execution role

**📘 Theo docs AWS**

Để Event Function gửi log tới CloudWatch Logs, nó phải có permission [logs:PutLogEvents](https://docs.aws.amazon.com/AmazonCloudWatchLogs/latest/APIReference/API_PutLogEvents.html). Khi bạn cấu hình log group của Event Function bằng Lambda console, Lambda thêm permission này vào role theo các điều kiện sau:

- Service destination được đặt là CloudWatch Logs
- Execution role của Event Function không có permission tải log lên CloudWatch Logs (destination mặc định)

> **Lưu ý**
>
> Lambda không thêm bất kỳ permission Put nào cho log destination Amazon S3 hoặc Firehose.

Khi Lambda thêm permission này, nó cho phép Event Function gửi log tới bất kỳ CloudWatch Logs log group nào.

Để ngăn Lambda tự động cập nhật execution role của Event Function và tự sửa thủ công, mở rộng **Permissions** và bỏ chọn **Add required permissions**.

Khi bạn cấu hình log group của Event Function bằng AWS CLI, Lambda sẽ không tự động thêm permission `logs:PutLogEvents`. Hãy thêm permission này vào execution role của Event Function nếu role chưa có. Permission này có trong managed policy [AWSLambdaBasicExecutionRole](https://console.aws.amazon.com/iam/home#/policies/arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole$jsonEditor).

## 2. CloudWatch logging cho Lambda Managed Instances

**📘 Theo docs AWS**

Khi dùng [Lambda Managed Instances](03-15-00-lambda-managed-instances.md), có thêm vài điều cần cân nhắc để gửi log tới CloudWatch Logs:

### 2.1 Yêu cầu về VPC networking

**📘 Theo docs AWS**

Lambda Managed Instances chạy trên các EC2 instance do khách hàng sở hữu trong VPC của bạn. Để gửi log tới CloudWatch Logs và trace tới X-Ray, bạn phải bảo đảm định tuyến được tới các AWS API này từ VPC. Bạn có vài lựa chọn:

- **AWS PrivateLink (khuyến nghị)**: Dùng [AWS PrivateLink](https://docs.aws.amazon.com/vpc/latest/privatelink/what-is-privatelink.html) để tạo VPC endpoint cho dịch vụ CloudWatch Logs và X-Ray. Cách này cho phép instance truy cập các dịch vụ đó một cách riêng tư mà không cần internet gateway hay NAT gateway. Xem thêm [Using CloudWatch Logs with interface VPC endpoints](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/cloudwatch-logs-and-interface-VPC.html).
- **NAT Gateway**: Cấu hình NAT gateway để cho phép truy cập internet chiều ra từ private subnet.
- **Internet Gateway**: Với public subnet, bảo đảm VPC có cấu hình internet gateway.

Nếu không định tuyến được tới CloudWatch Logs API hoặc X-Ray API từ VPC, log và trace của Event Function không được gửi đi.

### 2.2 Invocation đồng thời và gán log về đúng invocation

**📘 Theo docs AWS**

Execution environment của Lambda Managed Instances có thể xử lý nhiều invocation đồng thời. Khi nhiều invocation chạy cùng lúc, log entry của chúng xen kẽ nhau trong cùng một log stream. Để lọc và phân tích hiệu quả log từ các invocation đồng thời, bạn nên bảo đảm mỗi log entry có chứa AWS request ID.

Chúng tôi khuyến nghị một trong các cách sau:

- **Dùng logger mặc định của Lambda runtime (khuyến nghị)**: Các thư viện logging mặc định do Lambda managed runtime cung cấp tự động đưa request ID vào mỗi log entry.
- **Tự làm logging JSON có cấu trúc**: Nếu bạn đang xây [custom runtime](03-06-01-03-00-runtimes-custom.md) hoặc cần logging tùy chỉnh, hãy ghi log định dạng JSON có request ID trong mỗi entry. Lambda Managed Instances chỉ hỗ trợ log format JSON. Đưa field `requestId` vào log JSON để lọc được theo invocation:

```json
{
  "timestamp": "2025-01-15T10:30:00.000Z",
  "level": "INFO",
  "requestId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "message": "Processing request"
}
```

Khi log đã gắn request ID, bạn có thể lọc log entry CloudWatch Logs của một invocation cụ thể bằng query CloudWatch Logs Insights. Ví dụ:

```
fields @timestamp, @message
| filter requestId = "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
| sort @timestamp asc
```

Để biết thêm về yêu cầu logging của Lambda Managed Instances, xem [Understanding the Lambda Managed Instances execution environment](03-15-02-06-lambda-managed-instances-execution-environment.md).
