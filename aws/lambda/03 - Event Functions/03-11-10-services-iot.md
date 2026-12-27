# Using AWS Lambda with AWS IoT

> Nguồn: **AWS Lambda Developer Guide — Using AWS Lambda with AWS IoT**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-iot.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

AWS IoT cung cấp giao tiếp an toàn giữa các thiết bị kết nối internet (như cảm biến) và AWS Cloud. Nhờ đó, bạn có thể thu thập, lưu trữ và phân tích dữ liệu telemetry từ nhiều thiết bị.

Bạn có thể tạo các AWS IoT rule để thiết bị tương tác với các AWS service. [Rules Engine](https://docs.aws.amazon.com/iot/latest/developerguide/iot-rules.html) của AWS IoT cung cấp một ngôn ngữ dựa trên SQL để chọn dữ liệu từ message payload và gửi dữ liệu tới các service khác, như Amazon S3, Amazon DynamoDB và AWS Lambda. Bạn định nghĩa một rule gọi Lambda Event Function khi muốn gọi một AWS service khác hoặc một service của bên thứ ba.

Khi một IoT message đến kích hoạt rule, AWS IoT gọi Lambda Event Function của bạn theo kiểu [bất đồng bộ](03-08-02-00-invocation-async.md) và truyền dữ liệu từ IoT message tới function.

Ví dụ sau cho thấy một số đo độ ẩm từ cảm biến trong nhà kính. Các giá trị **row** và **pos** xác định vị trí của cảm biến. Event ví dụ này dựa trên loại greenhouse trong [AWS IoT Rules tutorials](https://docs.aws.amazon.com/iot/latest/developerguide/iot-rules-tutorial.html).

**Ví dụ AWS IoT message event**

```
{
    "row" : "10",
    "pos" : "23",
    "moisture" : "75"
}
```

Với asynchronous invocation, Lambda đưa message vào queue và [retry](03-08-07-invocation-retries.md) nếu function trả về lỗi. Cấu hình function với một [destination](03-08-02-03-invocation-async-retain-records.md) để giữ lại các event mà function không xử lý được.

Bạn cần cấp permission cho AWS IoT service gọi Lambda Event Function. Dùng lệnh `add-permission` để thêm một permission statement vào resource-based policy của function.

> **Quan trọng**
>
> Nếu bạn thêm permission cho một AWS IoT principal mà không cung cấp `source-arn` hoặc `source-account`, bất kỳ AWS account nào tạo một rule với AWS Lambda action của bạn đều có thể kích hoạt rule để gọi AWS Lambda Event Function của bạn từ AWS IoT. Để biết thêm thông tin, xem [AWS Lambda permissions](03-23-02-02-00-access-control-resource-based.md).

```
aws lambda add-permission --function-name my-function \
--statement-id iot-events --action "lambda:InvokeFunction" --principal iot.amazonaws.com \
--source-arn arn:aws:iot:us-east-1:123456789012:rule/my-rule \
--source-account 123456789012
```

Bạn sẽ thấy output sau:

```
{
    "Statement": "{\"Sid\":\"iot-events\",\"Effect\":\"Allow\",\"Principal\":{\"Service\":\"iot.amazonaws.com\"},\"Action\":\"lambda:InvokeFunction\",\"Resource\":\"arn:aws:lambda:us-east-1:123456789012:function:my-function\",\"Condition\":{\"ArnLike\":{\"AWS:SourceArn\":\"arn:aws:iot:us-east-1:123456789012:rule/my-rule\"},\"StringEquals\":{\"AWS:SourceAccount\":\"123456789012\"}}}"
}
```

Để biết thêm thông tin về cách dùng Lambda với AWS IoT, xem [Creating an AWS Lambda rule](https://docs.aws.amazon.com/iot/latest/developerguide/iot-lambda-rule.html).
