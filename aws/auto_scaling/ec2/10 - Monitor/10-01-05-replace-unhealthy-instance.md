# View the reason for health check failures

> Nguồn: **Amazon EC2 Auto Scaling User Guide — View the reason for health check failures**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/replace-unhealthy-instance.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Scaling activity*, tên cột/tab trên console, lệnh CLI và trường JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [10-01-00-ec2-auto-scaling-health-checks.md](10-01-00-ec2-auto-scaling-health-checks.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xem lý do health check fail (console)](#1-xem-lý-do-health-check-fail-console)
2. [Xem lý do health check fail (AWS CLI)](#2-xem-lý-do-health-check-fail-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bằng quy trình sau, bạn có thể xem thông tin về bất kỳ instance nào đã bị thay thế do health check.

Theo mặc định, Amazon EC2 Auto Scaling tạo một scaling activity mới để terminate instance unhealthy rồi terminate nó. Trong khi instance đang terminate, một scaling activity khác launch một instance mới. Bạn có thể thay đổi hành vi này để bắt đầu launch instance mới sớm nhất có thể bằng cách dùng instance maintenance policy. Để biết thêm thông tin, xem [Instance maintenance policies](../07%20-%20Auto%20Scaling%20groups/07-06-00-ec2-auto-scaling-instance-maintenance-policy.md).

**💡 Giải thích thêm**

```
Mặc định:
  activity 1: terminate instance unhealthy
  activity 2: (trong lúc instance đang terminate) launch instance mới
Dùng instance maintenance policy → có thể launch instance mới sớm nhất có thể
```

---

## 1. Xem lý do health check fail (console)

**📘 Theo docs AWS**

**Xem lý do health check fail**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Đánh dấu ô chọn bên cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang **Auto Scaling groups**.
3. Trên tab **Activity**, dưới **Activity history**, cột **Status** cho biết Auto Scaling group của bạn đã launch hoặc terminate instance thành công hay chưa.

   Nếu nó đã terminate instance unhealthy nào, cột **Cause** cho biết ngày giờ terminate và lý do health check fail. Ví dụ, `At 2022-05-14T20:11:53Z an instance was taken out of service in response to a user health-check`. Thông báo này cho biết một custom health check đã đánh dấu instance là unhealthy.

   Để được trợ giúp về health check fail, xem [Troubleshoot unhealthy instances in Amazon EC2 Auto Scaling](10-01-07-ts-as-healthchecks.md).

---

## 2. Xem lý do health check fail (AWS CLI)

**📘 Theo docs AWS**

**Xem lý do health check fail**
Dùng lệnh [describe-scaling-activities](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-scaling-activities.html) sau.

```
aws autoscaling describe-scaling-activities --auto-scaling-group-name my-asg
```

Sau đây là ví dụ response, trong đó `Cause` chứa lý do health check fail.

```json
{
  "Activities": [
    {
      "ActivityId": "4c65e23d-a35a-4e7d-b6e4-2eaa8753dc12",
      "AutoScalingGroupName": "my-asg",
      "Description": "Terminating EC2 instance: i-04925c838b6438f14",
      "Cause": "At 2021-04-01T21:48:35Z an instance was taken out of service in response to a user health-check.",
      "StartTime": "2021-04-01T21:48:35.859Z",
      "EndTime": "2021-04-01T21:49:18Z",
      "StatusCode": "Successful",
      "Progress": 100,
      "Details": "{\"Subnet ID\":\"subnet-5ea0c127\",\"Availability Zone\":\"us-west-2a\"...}",
      "AutoScalingGroupARN": "arn:aws:autoscaling:us-west-2:123456789012:autoScalingGroup:283179a2-f3ce-423d-93f6-66bb518232f7:autoScalingGroupName/my-asg"
    },
...
  ]
}
```

Để xem mô tả các trường trong output, xem [Activity](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_Activity.html) trong *Amazon EC2 Auto Scaling API Reference*.

Để xem các scaling activity sau khi Auto Scaling group đã bị xóa, thêm tùy chọn `--include-deleted-groups` vào lệnh [describe-scaling-activities](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-scaling-activities.html).

**💡 Giải thích thêm**

| Nơi xem | Lý do fail nằm ở đâu |
|---|---|
| Console | Tab **Activity** → **Activity history** → cột **Cause** |
| CLI | Trường `Cause` trong output của `describe-scaling-activities` |
| Group đã bị xóa | `describe-scaling-activities --include-deleted-groups` |

Cụm `in response to a user health-check` trong `Cause` = instance bị một custom health check đánh dấu unhealthy.
