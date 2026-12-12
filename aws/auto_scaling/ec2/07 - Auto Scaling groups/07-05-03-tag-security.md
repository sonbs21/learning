# Tags for security

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Tags for security**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/tag-security.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Condition key và IAM policy JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-05-00-ec2-auto-scaling-tagging.md](07-05-00-ec2-auto-scaling-tagging.md)

---

## 1. Dùng tag để kiểm soát quyền trên Auto Scaling group

**📘 Theo docs AWS**

Dùng tag để kiểm tra rằng bên yêu cầu (requester, như một IAM user hoặc role) có quyền tạo, sửa hoặc xóa các Auto Scaling group cụ thể. Cung cấp thông tin tag trong phần tử condition của IAM policy bằng một hoặc nhiều condition key sau:

- Dùng `autoscaling:ResourceTag/tag-key: tag-value` để cho phép (hoặc từ chối) hành động của user trên Auto Scaling group có tag cụ thể.
- Dùng `aws:RequestTag/tag-key: tag-value` để yêu cầu một tag cụ thể phải có mặt (hoặc không có mặt) trong request.
- Dùng `aws:TagKeys [tag-key, ...]` để yêu cầu các tag key cụ thể phải có mặt (hoặc không có mặt) trong request.

Ví dụ, bạn có thể từ chối truy cập mọi Auto Scaling group có tag với key `environment` và value `production`, như trong ví dụ sau.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Deny",
            "Action": [
                "autoscaling:CreateAutoScalingGroup",
                "autoscaling:UpdateAutoScalingGroup",
                "autoscaling:DeleteAutoScalingGroup"
            ],
            "Resource": "*",
            "Condition": {
                "StringEquals": {"autoscaling:ResourceTag/environment": "production"}
            }
        }
    ]
}
```

Để biết thêm về cách dùng condition key để kiểm soát quyền truy cập Auto Scaling group, xem [How Amazon EC2 Auto Scaling works with IAM](../12%20-%20Security/12-04-01-control-access-using-iam.md).

**💡 Giải thích thêm**

Ba condition key nhìn vào **ba chỗ khác nhau**:

| Condition key | Kiểm tra tag ở đâu | Dùng để |
|---|---|---|
| `autoscaling:ResourceTag/<key>` | Trên **Auto Scaling group** đang bị tác động | Cho phép/từ chối hành động trên group có tag đó |
| `aws:RequestTag/<key>` | Trong **request** gửi lên | Bắt buộc (hoặc cấm) một cặp tag cụ thể trong request |
| `aws:TagKeys` | Danh sách **key** trong request | Bắt buộc (hoặc cấm) một tập key, không quan tâm value |

Policy mẫu đọc là: **từ chối** `Create`/`Update`/`DeleteAutoScalingGroup` trên mọi group (`"Resource": "*"`) **nếu** group đó có tag `environment=production`.
