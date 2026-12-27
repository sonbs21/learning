# Testing Lambda durable functions

> Nguồn: **AWS Lambda Developer Guide — Testing Lambda durable functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-testing.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quyền IAM để test trên cloud](#1-quyền-iam-để-test-trên-cloud)
2. [Debug khi test thất bại](#2-debug-khi-test-thất-bại)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng các SDK test của Durable Execution để chạy và kiểm tra execution cả ở local lẫn trên cloud. Về cách viết test, assertion, cloud runner, tích hợp SAM CLI và các ví dụ hoàn chỉnh, xem [Testing](https://docs.aws.amazon.com/durable-execution/testing/) trong AWS Durable Execution SDK Developer Guide.

**💡 Giải thích thêm**

Với Java, thêm dependency test:

```xml
<dependency>
    <groupId>software.amazon.lambda.durable</groupId>
    <artifactId>aws-durable-execution-sdk-java-testing</artifactId>
    <version>3.1.1</version>
    <scope>test</scope>
</dependency>
```

Rồi chạy handler `OrderProcessor` ở trang [Creating Lambda durable functions](03-12-02-00-durable-getting-started.md) ngay trên máy, không cần AWS account. `runUntilComplete` tự bỏ qua khoảng wait 10 giây:

```java
var runner = LocalDurableTestRunner
        .create(new TypeToken<Map<String, String>>() {}, new OrderProcessor())
        .withOutputType(new TypeToken<Map<String, Object>>() {});

TestResult<Map<String, Object>> result =
        runner.runUntilComplete(Map.of("orderId", "order-12345"));

result.getStatus();                                                  // SUCCEEDED
result.getResult().get("status");                                    // completed
result.getOperation("validate-order").getStepResult(String.class);   // validated
result.getOperations().size();                                       // 4 (3 step + 1 wait)
```

Các giá trị trong comment là kết quả chạy thật với SDK 3.1.1. Trong test, thay các dòng đó bằng assertion.

## 1. Quyền IAM để test trên cloud

**📘 Theo docs AWS**

Khi bạn dùng cloud runner hoặc `sam remote invoke` để test một durable function đã deploy, principal gọi cần quyền invoke function và đọc lịch sử execution của nó. Gắn các quyền sau cho bên gọi test của bạn:

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "lambda:InvokeFunction",
                "lambda:GetDurableExecution",
                "lambda:GetDurableExecutionHistory"
            ],
            "Resource": [
                "arn:aws:lambda:region:account-id:function:function-name",
                "arn:aws:lambda:region:account-id:function:function-name:*"
            ]
        }
    ]
}
```

Thay *region*, *account-id* và *function-name* bằng giá trị của bạn.

## 2. Debug khi test thất bại

**📘 Theo docs AWS**

Khi test thất bại, hãy xem kết quả execution để hiểu điều gì đã sai. Kiểm tra trạng thái execution để biết function thành công, thất bại hay timeout. Đọc các thông báo lỗi để hiểu nguyên nhân thất bại.

Xem kết quả từng thao tác để tìm chỗ hành vi lệch khỏi kỳ vọng. Kiểm tra kết quả step để biết các giá trị nào đã được tạo ra. Kiểm tra thứ tự các thao tác để xác nhận chúng được thực thi theo trình tự mong đợi. Đếm số thao tác để đảm bảo đúng số step, wait và callback đã được tạo.

Các vấn đề thường gặp gồm code không tất định cho kết quả khác nhau khi replay, trạng thái dùng chung qua biến toàn cục bị hỏng trong lúc replay, và thiếu thao tác do lỗi logic điều kiện. Hãy dùng các trình debug và logging thông thường để đi từng bước qua code function và theo dõi luồng thực thi.

Với các test trên cloud, hãy xem lịch sử execution trong CloudWatch Logs để thấy log thao tác chi tiết. Dùng tracing để theo dõi luồng thực thi qua các service và nhận ra điểm nghẽn.
