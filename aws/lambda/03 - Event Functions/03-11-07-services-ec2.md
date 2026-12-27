# Process Amazon EC2 lifecycle events with a Lambda Event Function

> Nguồn: **AWS Lambda Developer Guide — Process Amazon EC2 lifecycle events with a Lambda Event Function**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-ec2.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấp permission cho EventBridge (CloudWatch Events)](#1-cấp-permission-cho-eventbridge-cloudwatch-events)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng AWS Lambda để xử lý các lifecycle event từ Amazon Elastic Compute Cloud và quản lý các Amazon EC2 resource. Amazon EC2 gửi event tới [Amazon EventBridge (CloudWatch Events)](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-what-is.html) cho các [lifecycle event](https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-lifecycle.html), chẳng hạn khi một instance đổi trạng thái, khi một Amazon Elastic Block Store volume snapshot hoàn tất, hoặc khi một Spot Instance được lên lịch terminate. Bạn cấu hình EventBridge (CloudWatch Events) để chuyển tiếp các event đó tới một Lambda Event Function để xử lý.

EventBridge (CloudWatch Events) gọi Lambda Event Function của bạn theo kiểu bất đồng bộ, với event document từ Amazon EC2.

**Ví dụ instance lifecycle event**

```json
{
    "version": "0",
    "id": "b6ba298a-7732-2226-xmpl-976312c1a050",
    "detail-type": "EC2 Instance State-change Notification",
    "source": "aws.ec2",
    "account": "111122223333",
    "time": "2019-10-02T17:59:30Z",
    "region": "us-east-1",
    "resources": [
        "arn:aws:ec2:us-east-1:111122223333:instance/i-0c314xmplcd5b8173"
    ],
    "detail": {
        "instance-id": "i-0c314xmplcd5b8173",
        "state": "running"
    }
}
```

Để biết chi tiết về cách cấu hình event, xem [Invoke a Lambda Event Function on a schedule](03-11-09-with-eventbridge-scheduler.md). Để xem function ví dụ xử lý các thông báo Amazon EBS snapshot, xem [EventBridge Scheduler for Amazon EBS](https://docs.aws.amazon.com/ebs/latest/userguide/ebs-cloud-watch-events.html).

Bạn cũng có thể dùng AWS SDK để quản lý instance và các resource khác bằng Amazon EC2 API.

**💡 Giải thích thêm**

Đường đi của event: EC2 → EventBridge → Lambda. EC2 không gọi thẳng function, nên bên cần được cấp permission gọi function là EventBridge, không phải EC2.

## 1. Cấp permission cho EventBridge (CloudWatch Events)

**📘 Theo docs AWS**

Để xử lý lifecycle event từ Amazon EC2, EventBridge (CloudWatch Events) cần permission gọi function của bạn. Permission này đến từ [resource-based policy](03-23-02-02-00-access-control-resource-based.md) của function. Nếu bạn dùng EventBridge (CloudWatch Events) console để cấu hình event trigger, console cập nhật resource-based policy thay cho bạn. Nếu không, thêm một statement như sau:

**Ví dụ resource-based policy statement cho thông báo Amazon EC2 lifecycle**

```
{
  "Sid": "ec2-events",
  "Effect": "Allow",
  "Principal": {
    "Service": "events.amazonaws.com"
  },
  "Action": "lambda:InvokeFunction",
  "Resource": "arn:aws:lambda:us-east-1:12456789012:function:my-function",
  "Condition": {
    "ArnLike": {
      "AWS:SourceArn": "arn:aws:events:us-east-1:12456789012:rule/*"
    }
  }
}
```

Để thêm một statement, dùng lệnh AWS CLI `add-permission`.

```
aws lambda add-permission --action lambda:InvokeFunction --statement-id ec2-events \
--principal events.amazonaws.com --function-name my-function --source-arn 'arn:aws:events:us-east-1:12456789012:rule/*'
```

Nếu function dùng AWS SDK để quản lý các Amazon EC2 resource, thêm các permission của Amazon EC2 vào [execution role](03-23-01-00-lambda-intro-execution-role.md) của function.

**💡 Giải thích thêm**

Hai loại permission khác nhau:

| Permission | Đặt ở đâu | Cho phép |
| --- | --- | --- |
| EventBridge gọi function | Resource-based policy của function | `events.amazonaws.com` gọi `lambda:InvokeFunction` |
| Function thao tác với EC2 | Execution role của function | Code của bạn gọi Amazon EC2 API |

Account ID trong mẫu (`12456789012`) chỉ có 11 chữ số, trong khi account ID thật có 12. Hãy thay bằng account ID của bạn.
