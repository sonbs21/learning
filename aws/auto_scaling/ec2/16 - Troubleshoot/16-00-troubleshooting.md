# Troubleshoot issues in Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Troubleshoot issues in Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/CHAP_Troubleshooting.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Scaling activity*, *scaling policy*, *scheduled action*, *target tracking*, *predictive scaling*, *forecast only*, tên process, tên lệnh CLI và trường JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lấy thông báo lỗi từ scaling activity](#1-lấy-thông-báo-lỗi-từ-scaling-activity)
2. [Tắt các scaling activity](#2-tắt-các-scaling-activity)
3. [Tài nguyên troubleshoot bổ sung](#3-tài-nguyên-troubleshoot-bổ-sung)
4. [Các trang con](#4-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling cung cấp các thông báo lỗi cụ thể và mô tả rõ ràng để giúp bạn troubleshoot sự cố. Bạn có thể tìm thấy thông báo lỗi trong phần mô tả (description) của các scaling activity.

---

## 1. Lấy thông báo lỗi từ scaling activity

**📘 Theo docs AWS**

Để lấy thông báo lỗi từ phần mô tả của các scaling activity, dùng lệnh [describe-scaling-activities](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-scaling-activities.html). Bạn có bản ghi các scaling activity trong 6 tuần trở lại. Các scaling activity được sắp theo thời điểm bắt đầu, activity mới nhất được liệt kê trước.

> **Lưu ý**
> Các scaling activity cũng được hiển thị trong activity history trên console Amazon EC2 Auto Scaling, ở tab **Activity** của Auto Scaling group.

Để xem các scaling activity của một Auto Scaling group cụ thể, dùng lệnh sau.

```
aws autoscaling describe-scaling-activities --auto-scaling-group-name my-asg
```

Dưới đây là một response mẫu, trong đó `StatusCode` chứa trạng thái hiện tại của activity và `StatusMessage` chứa thông báo lỗi.

```json
{
    "Activities": [
        {
            "ActivityId": "3b05dbf6-037c-b92f-133f-38275269dc0f",
            "AutoScalingGroupName": "my-asg",
            "Description": "Launching a new EC2 instance: i-003a5b3ffe1e9358e.  Status Reason: Instance failed to complete user's Lifecycle Action: Lifecycle Action with token e85eb647-4fe0-4909-b341-a6c42d8aba1f was abandoned: Lifecycle Action Completed with ABANDON Result",
            "Cause": "At 2021-01-11T00:35:52Z a user request created an AutoScalingGroup changing the desired capacity from 0 to 1.  At 2021-01-11T00:35:53Z an instance was started in response to a difference between desired and actual capacity, increasing the capacity from 0 to 1.",
            "StartTime": "2021-01-11T00:35:55.542Z",
            "EndTime": "2021-01-11T01:06:31Z",
            "StatusCode": "Cancelled",
            "StatusMessage": "Instance failed to complete user's Lifecycle Action: Lifecycle Action with token e85eb647-4fe0-4909-b341-a6c42d8aba1f was abandoned: Lifecycle Action Completed with ABANDON Result",
            "Progress": 100,
            "Details": "{\"Subnet ID\":\"subnet-5ea0c127\",\"Availability Zone\":\"us-west-2b\"...}",
            "AutoScalingGroupARN": "arn:aws:autoscaling:us-west-2:123456789012:autoScalingGroup:283179a2-f3ce-423d-93f6-66bb518232f7:autoScalingGroupName/my-asg"
        },
     ...
    ]
}
```

Để xem mô tả các trường trong output, xem [Activity](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_Activity.html) trong *Amazon EC2 Auto Scaling API Reference*.

**Để xem scaling activity của một group đã bị xóa**

Để xem scaling activity sau khi Auto Scaling group đã bị xóa, thêm tùy chọn `--include-deleted-groups` vào lệnh [describe-scaling-activities](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-scaling-activities.html) như sau.

```
aws autoscaling describe-scaling-activities --auto-scaling-group-name my-asg --include-deleted-groups
```

Dưới đây là một response mẫu, với một scaling activity của một group đã bị xóa.

```json
{
    "Activities": [
        {
            "ActivityId": "e1f5de0e-f93e-1417-34ac-092a76fba220",
            "AutoScalingGroupName": "my-asg",
            "Description": "Launching a new EC2 instance.  Status Reason: Your Spot request price of 0.001 is lower than the minimum required Spot request fulfillment price of 0.0031. Launching EC2 instance failed.",
            "Cause": "At 2021-01-13T20:47:24Z a user request update of AutoScalingGroup constraints to min: 1, max: 5, desired: 3 changing the desired capacity from 0 to 3.  At 2021-01-13T20:47:27Z an instance was started in response to a difference between desired and actual capacity, increasing the capacity from 0 to 3.",
            "StartTime": "2021-01-13T20:47:30.094Z",
            "EndTime": "2021-01-13T20:47:30Z",
            "StatusCode": "Failed",
            "StatusMessage": "Your Spot request price of 0.001 is lower than the minimum required Spot request fulfillment price of 0.0031. Launching EC2 instance failed.",
            "Progress": 100,
            "Details": "{\"Subnet ID\":\"subnet-5ea0c127\",\"Availability Zone\":\"us-west-2b\"...}",
            "AutoScalingGroupState": "Deleted",
            "AutoScalingGroupARN": "arn:aws:autoscaling:us-west-2:123456789012:autoScalingGroup:283179a2-f3ce-423d-93f6-66bb518232f7:autoScalingGroupName/my-asg"
        },
     ...
    ]
}
```

**💡 Giải thích thêm**

- Hai trường cần nhìn đầu tiên: `StatusCode` (ví dụ `Cancelled`, `Failed`) và `StatusMessage` (nội dung lỗi). `Cause` cho biết vì sao activity được tạo ra, ví dụ desired capacity thay đổi.
- Lịch sử chỉ giữ 6 tuần. Group đã xóa thì phải thêm `--include-deleted-groups`; khi đó response có thêm `"AutoScalingGroupState": "Deleted"`.

---

## 2. Tắt các scaling activity

**📘 Theo docs AWS**

Bạn có các lựa chọn sau nếu cần điều tra một sự cố mà không bị scaling policy hay scheduled action can thiệp:

- Ngăn mọi dynamic scaling policy và scheduled action thay đổi desired capacity của group bằng cách tạm dừng (suspend) process `AlarmNotification` và `ScheduledActions`. Để biết thêm, xem [Suspend and resume Amazon EC2 Auto Scaling processes](../08%20-%20Scale%20your%20group/08-09-00-as-suspend-resume-processes.md).
- Vô hiệu hóa từng dynamic scaling policy để chúng không thay đổi desired capacity của group khi tải thay đổi. Để biết thêm, xem [Disable a scaling policy for an Auto Scaling group](../08%20-%20Scale%20your%20group/08-06-06-as-enable-disable-scaling-policy.md).
- Cập nhật từng target tracking scaling policy để chỉ scale out (thêm capacity) bằng cách vô hiệu hóa phần scale in của policy. Cách này ngăn desired capacity của group giảm xuống nhưng vẫn cho phép tăng lên khi tải tăng. Để biết thêm, xem [Target tracking scaling policies for Amazon EC2 Auto Scaling](../08%20-%20Scale%20your%20group/08-06-01-00-as-scaling-target-tracking.md).
- Cập nhật predictive scaling policy sang chế độ *forecast only*. Ở chế độ forecast only, predictive scaling vẫn tiếp tục tạo dự báo, nhưng sẽ không tự động tăng capacity. Để biết thêm, xem [Create a predictive scaling policy for an Auto Scaling group](../08%20-%20Scale%20your%20group/08-07-02-predictive-scaling-create-policy.md).

**💡 Giải thích thêm**

| Muốn chặn | Cách theo trang này |
|---|---|
| Toàn bộ dynamic scaling và scheduled action | Suspend `AlarmNotification` và `ScheduledActions` |
| Một dynamic scaling policy cụ thể | Disable policy đó |
| Chỉ chặn giảm capacity của target tracking | Tắt phần scale in |
| Predictive scaling tự tăng capacity | Chuyển sang *forecast only* |

---

## 3. Tài nguyên troubleshoot bổ sung

**📘 Theo docs AWS**

Các trang sau cung cấp thêm thông tin để troubleshoot sự cố với Amazon EC2 Auto Scaling.

- [Verify a scaling activity for an Auto Scaling group](../08%20-%20Scale%20your%20group/08-06-05-as-verify-scaling-activity.md)
- [View monitoring graphs in the Amazon EC2 Auto Scaling console](../10%20-%20Monitor/10-03-01-viewing-monitoring-graphs.md)
- [Health checks for instances in an Auto Scaling group](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md)
- [Considerations and limitations for lifecycle hooks](../07%20-%20Auto%20Scaling%20groups/07-07-00-lifecycle-hooks.md#2-cân-nhắc-và-giới-hạn)
- [Complete a lifecycle action in an Auto Scaling group](../07%20-%20Auto%20Scaling%20groups/07-07-06-completing-lifecycle-hooks.md)
- [Provide network connectivity for your Auto Scaling instances using Amazon VPC](../11%20-%20Work%20with%20other%20services/11-09-asg-in-vpc.md)
- [Temporarily remove instances from your Auto Scaling group](../07%20-%20Auto%20Scaling%20groups/07-12-as-enter-exit-standby.md)
- [Disable a scaling policy for an Auto Scaling group](../08%20-%20Scale%20your%20group/08-06-06-as-enable-disable-scaling-policy.md)
- [Suspend and resume Amazon EC2 Auto Scaling processes](../08%20-%20Scale%20your%20group/08-09-00-as-suspend-resume-processes.md)
- [Control which Auto Scaling instances terminate during scale in](../08%20-%20Scale%20your%20group/08-08-00-as-instance-termination.md)
- [Delete your Auto Scaling infrastructure](../07%20-%20Auto%20Scaling%20groups/07-13-00-as-process-shutdown.md)
- [Quotas for Auto Scaling resources and groups](../01%20-%20What%20is%20Amazon%20EC2%20Auto%20Scaling/01-03-quotas.md)

Các tài nguyên AWS sau cũng có thể hữu ích:

- [Amazon EC2 Auto Scaling topics in the AWS Knowledge Center](https://repost.aws/knowledge-center)
- [Amazon EC2 Auto Scaling questions on AWS re:Post](https://repost.aws/tags/TA5Ef3s6KtTiqT0mCRhR79ig/amazon-ec2-auto-scaling)
- [Amazon EC2 Auto Scaling posts in the AWS Compute Blog](https://aws.amazon.com/blogs/compute/category/compute/auto-scaling/)
- [Troubleshooting CloudFormation](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/troubleshooting.html) trong *CloudFormation User Guide*

Troubleshoot thường đòi hỏi việc truy vấn và tìm hiểu lặp đi lặp lại, bởi một chuyên gia hoặc từ một cộng đồng người hỗ trợ. Nếu bạn vẫn gặp sự cố sau khi thử các gợi ý trong mục này, hãy liên hệ AWS Support (trong AWS Management Console, chọn **Support**, **Support Center**) hoặc đặt câu hỏi trên [AWS re:Post](https://repost.aws/) với tag **Amazon EC2 Auto Scaling**.

---

## 4. Các trang con

- [16-01 — Troubleshoot Amazon EC2 Auto Scaling: EC2 instance launch failures](16-01-ts-as-instancelaunchfailure.md)
- [16-02 — Troubleshoot Amazon EC2 Auto Scaling: AMI issues](16-02-ts-as-ami.md)
- [16-03 — Troubleshoot Amazon EC2 Auto Scaling: Load balancer issues](16-03-ts-as-loadbalancer.md)
- [16-04 — Troubleshoot Amazon EC2 Auto Scaling: Launch templates](16-04-ts-as-launch-template.md)
