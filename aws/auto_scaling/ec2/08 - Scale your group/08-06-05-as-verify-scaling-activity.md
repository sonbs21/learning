# Verify a scaling activity for an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Verify a scaling activity for an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-verify-scaling-activity.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Activity history*, tên tab/cột trên console, lệnh CLI và output JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-06-00-as-scale-based-on-demand.md](08-06-00-as-scale-based-on-demand.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Console](#1-console)
2. [AWS CLI](#2-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong phần Amazon EC2 Auto Scaling của Amazon EC2 console, **Activity history** của một Auto Scaling group cho phép bạn xem trạng thái hiện tại của một scaling activity đang diễn ra. Khi scaling activity kết thúc, bạn có thể thấy nó thành công hay không. Điều này đặc biệt hữu ích khi bạn đang tạo Auto Scaling group hoặc đang thêm điều kiện scaling vào group hiện có.

Khi bạn thêm một target tracking, step hoặc simple scaling policy vào Auto Scaling group, Amazon EC2 Auto Scaling ngay lập tức bắt đầu đánh giá policy theo metric. Metric alarm chuyển sang trạng thái ALARM khi metric vượt ngưỡng trong một số evaluation period chỉ định. Nghĩa là một scaling policy có thể dẫn tới scaling activity ngay sau khi được tạo. Sau khi Amazon EC2 Auto Scaling điều chỉnh desired capacity để phản ứng với một scaling policy, bạn có thể xác minh scaling activity trong account của mình. Nếu muốn nhận email thông báo từ Amazon EC2 Auto Scaling về một scaling activity, làm theo hướng dẫn trong [Amazon SNS notification options for Amazon EC2 Auto Scaling](../10%20-%20Monitor/10-05-ec2-auto-scaling-sns-notifications.md).

> **Mẹo**
> Trong quy trình sau, bạn xem các phần **Activity history** và **Instances** của Auto Scaling group. Ở cả hai, các cột được nêu tên lẽ ra đã hiển thị sẵn. Để hiển thị cột ẩn hoặc đổi số dòng hiển thị, chọn biểu tượng bánh răng ở góc trên bên phải của mỗi phần để mở preferences modal, cập nhật thiết lập khi cần, và chọn **Confirm**.

**💡 Giải thích thêm**

Policy được đánh giá **ngay** khi thêm vào group, nên có thể có scaling activity ngay sau khi tạo policy. Cách theo dõi trang nêu: **Activity history** (console), `describe-scaling-activities` (CLI), hoặc nhận email qua SNS.

---

## 1. Console

**📘 Theo docs AWS**

**Để xem scaling activity của Auto Scaling group (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Ở navigation bar trên cùng màn hình, chọn Region nơi Auto Scaling group của bạn nằm.
3. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
4. Trên tab **Activity**, dưới **Activity history**, cột **Status** cho biết Auto Scaling group đã launch hoặc terminate instance thành công hay chưa, hoặc scaling activity vẫn đang diễn ra.
5. (Tùy chọn) Nếu có nhiều scaling activity, bạn có thể chọn biểu tượng **>** ở mép trên của activity history để xem trang scaling activity kế tiếp.
6. Trên tab **Instance management**, dưới **Instances**, cột **Lifecycle** chứa trạng thái của instance. Sau khi instance khởi động và mọi lifecycle hook đã kết thúc, lifecycle state của nó chuyển thành `InService`. Cột **Health status** cho thấy kết quả EC2 instance health check trên instance.

**💡 Giải thích thêm**

| Tab | Phần | Cột | Cho biết |
|---|---|---|---|
| **Activity** | **Activity history** | **Status** | Launch/terminate thành công, thất bại hay đang diễn ra |
| **Instance management** | **Instances** | **Lifecycle** | Trạng thái instance (`InService` khi khởi động xong và lifecycle hook đã xong) |
| **Instance management** | **Instances** | **Health status** | Kết quả EC2 health check |

---

## 2. AWS CLI

**📘 Theo docs AWS**

**Để xem scaling activity của Auto Scaling group (AWS CLI)**

Dùng lệnh [describe-scaling-activities](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-scaling-activities.html) sau.

```bash
aws autoscaling describe-scaling-activities --auto-scaling-group-name my-asg
```

Sau đây là output mẫu.

Các scaling activity được sắp theo start time. Các activity đang diễn ra được mô tả trước.

```json
{
  "Activities": [
    {
      "ActivityId": "5e3a1f47-2309-415c-bfd8-35aa06300799",
      "AutoScalingGroupName": "my-asg",
      "Description": "Terminating EC2 instance: i-06c4794c2499af1df",
      "Cause": "At 2020-02-11T18:34:10Z a monitor alarm TargetTracking-my-asg-AlarmLow-b9376cab-18a7-4385-920c-dfa3f7783f82 in state ALARM triggered policy my-target-tracking-policy changing the desired capacity from 3 to 2.  At 2020-02-11T18:34:31Z an instance was taken out of service in response to a difference between desired and actual capacity, shrinking the capacity from 3 to 2.  At 2020-02-11T18:34:31Z instance i-06c4794c2499af1df was selected for termination.",
      "StartTime": "2020-02-11T18:34:31.268Z",
      "EndTime": "2020-02-11T18:34:53Z",
      "StatusCode": "Successful",
      "Progress": 100,
      "Details": "{\"Subnet ID\":\"subnet-5ea0c127\",\"Availability Zone\":\"us-west-2a\"...}",
      "AutoScalingGroupARN": "arn"
    },
...
  ]
}
```

Để xem mô tả các trường trong output, xem [Activity](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_Activity.html) trong *Amazon EC2 Auto Scaling API Reference*.

Để được trợ giúp lấy scaling activity của một group đã bị xóa, và để biết các loại lỗi bạn có thể gặp cùng cách xử lý, xem [Troubleshoot issues in Amazon EC2 Auto Scaling](../16%20-%20Troubleshoot/16-00-troubleshooting.md).

**💡 Giải thích thêm**

Trường `Cause` của output mẫu kể lại chuỗi sự kiện:

```
18:34:10  alarm TargetTracking-my-asg-AlarmLow-... ở ALARM
          → policy my-target-tracking-policy đổi desired capacity 3 → 2
18:34:31  một instance bị đưa ra khỏi service vì desired ≠ actual
          → instance i-06c4794c2499af1df được chọn để terminate
18:34:53  kết thúc, StatusCode "Successful", Progress 100
```
