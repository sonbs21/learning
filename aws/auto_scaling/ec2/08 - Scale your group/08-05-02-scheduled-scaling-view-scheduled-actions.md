# View scheduled action details

> Nguồn: **Amazon EC2 Auto Scaling User Guide — View scheduled action details**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/scheduled-scaling-view-scheduled-actions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI và output JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-05-00-ec2-auto-scaling-scheduled-scaling.md](08-05-00-ec2-auto-scaling-scheduled-scaling.md)

---

## Mục lục

1. [Console](#1-console)
2. [AWS CLI](#2-aws-cli)
3. [Xác minh scaling activity](#3-xác-minh-scaling-activity)

---

**📘 Theo docs AWS**

Để xem chi tiết các scheduled action sắp tới của Auto Scaling group, dùng một trong các cách sau:

## 1. Console

**📘 Theo docs AWS**

**Để xem chi tiết scheduled action**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn Auto Scaling group.
3. Trên tab **Automatic scaling**, trong phần **Scheduled actions**, bạn có thể xem các scheduled action sắp tới.

Lưu ý rằng console hiển thị giá trị **Start time** và **End time** theo giờ địa phương của bạn, với UTC offset có hiệu lực tại ngày giờ chỉ định. UTC offset là chênh lệch, tính bằng giờ và phút, giữa giờ địa phương và UTC. Giá trị **Time zone** hiển thị time zone bạn đã yêu cầu, ví dụ `America/New_York`.

---

## 2. AWS CLI

**📘 Theo docs AWS**

Dùng lệnh [describe-scheduled-actions](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-scheduled-actions.html) sau.

```bash
aws autoscaling describe-scheduled-actions --auto-scaling-group-name my-asg
```

Nếu thành công, lệnh này trả về output tương tự như sau.

```json
{
  "ScheduledUpdateGroupActions": [
    {
      "AutoScalingGroupName": "my-asg",
      "ScheduledActionName": "my-recurring-action",
      "Recurrence": "30 0 1 1,6,12 *",
      "ScheduledActionARN": "arn:aws:autoscaling:us-west-2:123456789012:scheduledUpdateGroupAction:8e86b655-b2e6-4410-8f29-b4f094d6871c:autoScalingGroupName/my-asg:scheduledActionName/my-recurring-action",
      "StartTime": "2020-12-01T00:30:00Z",
      "Time": "2020-12-01T00:30:00Z",
      "MinSize": 1,
      "MaxSize": 6,
      "DesiredCapacity": 4
    }
  ]
}
```

**💡 Giải thích thêm**

Đọc `Recurrence` `30 0 1 1,6,12 *` theo năm trường cron (Minute Hour Day_of_Month Month_of_Year Day_of_Week) đã nêu ở [trang Scheduled scaling](08-05-00-ec2-auto-scaling-scheduled-scaling.md#2-lịch-lặp-lại): phút 30, 0 giờ, ngày 1, tháng 1, 6 và 12, mọi thứ trong tuần. Khi chạy, action đặt min 1, max 6, desired 4.

---

## 3. Xác minh scaling activity

**📘 Theo docs AWS**

Để xác minh các scaling activity gắn với scheduled scaling, xem [Verify a scaling activity for an Auto Scaling group](08-06-05-as-verify-scaling-activity.md).
