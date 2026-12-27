# AWS managed policies for VPC Flow Logs

> Nguồn: **Amazon VPC User Guide — AWS managed policies for VPC Flow Logs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-managed-policy.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [AWS managed policy: AWSVPCFlowLogsServiceRolePolicy](#1-aws-managed-policy-awsvpcflowlogsservicerolepolicy)
2. [Các cập nhật của AWS managed policy](#2-các-cập-nhật-của-aws-managed-policy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Nếu bạn dùng VPC Flow Logs và tạo một subscription có field tag cùng tham số TagFieldSpecifications đi kèm, managed policy **AWSVPCFlowLogsServiceRolePolicy** được tự động tạo trong tài khoản IAM và gắn vào [service-linked role](08-01-10-01-flow-logs-slr.md) **AWSServiceRoleForVPCFlowLogs**.

Managed policy này cho phép VPC Flow Logs làm các việc sau:

- Tạo và quản lý các EventBridge Managed Rule để gửi event cập nhật tag tới dịch vụ VPC Flow Logs.
- Gọi API thay khách hàng để xác thực độ mới của giá trị tag phục vụ làm giàu log.

Ví dụ sau cho thấy chi tiết của managed policy được tạo.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Sid": "AllowPutRuleOnSpecificSourcesAndDetailTypes",
            "Effect": "Allow",
            "Action": "events:PutRule",
            "Resource": [
                "arn:aws:events:*:*:rule/VPCFlowLogsEC2TagsManagedRule",
                "arn:aws:events:*:*:rule/VPCFlowLogsASGTagsManagedRule"
            ],
            "Condition": {
                "ForAllValues:StringEquals": {
                    "events:source": [
                        "aws.tag",
                        "aws.autoscaling"
                    ],
                    "events:detail-type": [
                        "AWS API Call via CloudTrail",
                        "Tag Change on Resource"
                    ]
                },
                "Null": {
                    "events:source": "false",
                    "events:detail-type": "false"
                },
                "StringEquals": {
                    "aws:ResourceAccount": "${aws:PrincipalAccount}"
                }
            }
        },
        {
            "Sid": "AllowOtherOperationsOnRulesManagedByVPCFlowLogs",
            "Effect": "Allow",
            "Action": [
                "events:DeleteRule",
                "events:DescribeRule",
                "events:PutTargets",
                "events:RemoveTargets"
            ],
            "Resource": [
                "arn:aws:events:*:*:rule/VPCFlowLogsEC2TagsManagedRule",
                "arn:aws:events:*:*:rule/VPCFlowLogsASGTagsManagedRule"
            ],
            "Condition": {
                "StringEquals": {
                    "aws:ResourceAccount": "${aws:PrincipalAccount}"
                }
            }
        },
        {
            "Sid": "AllowDescribeTagsOnAllEC2Resources",
            "Effect": "Allow",
            "Action": [
                "tag:GetResources",
                "autoscaling:DescribeTags"
            ],
            "Resource": "*"
        }
    ]
}
```

Statement thứ nhất trong ví dụ trên cho phép VPC Flow Logs tạo các EventBridge Managed Rule trong tài khoản AWS của bạn cho nguồn `aws.tag` và `aws.autoscaling`, với các detail-type liên quan tới event thay đổi tag.

Statement thứ hai trong ví dụ trên cho phép VPC Flow Logs kiểm soát vòng đời của các Managed Rule đã tạo trong tài khoản AWS của bạn, với các tài nguyên tên `VPCFlowLogsEC2TagsManagedRule` và/hoặc `VPCFlowLogsASGTagsManagedRule`.

Statement thứ ba trong ví dụ trên cho phép VPC Flow Logs gọi các API tag thay khách hàng để xác thực độ mới của giá trị tag phục vụ làm giàu log.

---

<a id="flow-logs-managed-policy-AWSVPCFlowLogsServiceRolePolicy"></a>

## 1. AWS managed policy: AWSVPCFlowLogsServiceRolePolicy

**📘 Theo docs AWS**

Bạn có thể gắn policy `AWSVPCFlowLogsServiceRolePolicy` vào các IAM identity của mình. Policy này cấp quyền cho phép VPC Flow Logs tạo và quản lý các EventBridge Managed Rule và gọi các API DescribeTag thay bạn, để tự động theo dõi các cập nhật giá trị EC2 Tag liên kết với những tài nguyên thuộc Flow Logs subscription có field tag.

Để xem các quyền của policy này, xem [AWSVPCFlowLogsServiceRolePolicy](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSVPCFlowLogsServiceRolePolicy.html) trong *AWS Managed Policy Reference*.

**💡 Giải thích thêm**

- Câu "bạn có thể gắn policy này vào IAM identity" mâu thuẫn với trang [Using service-linked roles for VPC Flow Logs](08-01-10-01-flow-logs-slr.md), nơi AWS nói permissions policy của service-linked role **không thể** gắn vào IAM entity nào khác.

---

<a id="flow-logs-managed-policy-updates"></a>

## 2. Các cập nhật của AWS managed policy

**📘 Theo docs AWS**

Xem chi tiết các cập nhật của AWS managed policy cho VPC Flow Logs kể từ khi dịch vụ này bắt đầu theo dõi các thay đổi.

| Thay đổi | Mô tả | Ngày |
| --- | --- | --- |
| [AWS managed policy: AWSVPCFlowLogsServiceRolePolicy](#flow-logs-managed-policy-AWSVPCFlowLogsServiceRolePolicy) – Policy mới | Policy AWSVPCFlowLogsServiceRolePolicy mới cho phép VPC Flow Logs tạo và quản lý các EventBridge Managed Rule và gọi các API DescribeTag thay bạn, để tự động theo dõi các cập nhật giá trị EC2 Tag liên kết với những tài nguyên thuộc Flow Logs subscription có field tag. | 31 tháng 3, 2026 |
| VPC Flow Logs bắt đầu theo dõi thay đổi | VPC Flow Logs bắt đầu theo dõi các thay đổi của AWS managed policy của nó. | 31 tháng 3, 2026 |
