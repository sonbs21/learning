# Control access to tags

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Control access to tags**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/tag-permissions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Condition key và IAM policy JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-05-00-ec2-auto-scaling-tagging.md](07-05-00-ec2-auto-scaling-tagging.md)

---

## 1. Kiểm soát ai được thêm, sửa, xóa tag

**📘 Theo docs AWS**

Dùng tag để kiểm tra rằng bên yêu cầu (requester, như một IAM user hoặc role) có quyền thêm, sửa hoặc xóa tag của Auto Scaling group.

IAM policy mẫu sau cho principal quyền chỉ xóa tag có key `temporary` khỏi Auto Scaling group.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "autoscaling:DeleteTags",
            "Resource": "*",
            "Condition": {
                "ForAllValues:StringEquals": { "aws:TagKeys": ["temporary"] }
            }
        }
    ]
}
```

Để xem thêm ví dụ IAM policy áp ràng buộc lên tag được chỉ định cho Auto Scaling group, xem [Control which tag keys and tag values can be used](../12%20-%20Security/12-04-05-security_iam_id-based-policy-examples.md#2-kiểm-soát-tag-key-và-tag-value-được-dùng).

> **Lưu ý**
> Kể cả khi bạn có policy hạn chế user thực hiện thao tác tag (hoặc untag) trên Auto Scaling group, điều này **không** ngăn họ thay đổi thủ công tag trên instance sau khi instance đã được launch. Để xem ví dụ kiểm soát quyền truy cập tag trên EC2 instance, xem [Example: Tagging resources](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ExamplePolicies_EC2.html#iam-example-taggingresources) trong *Amazon EC2 User Guide*.

**💡 Giải thích thêm**

- Trang trước ([Tags for security](07-05-03-tag-security.md)) dùng tag để kiểm soát quyền trên **group**. Trang này kiểm soát quyền trên chính **tag**.
- Policy mẫu đọc là: được phép `autoscaling:DeleteTags`, nhưng **mọi** key trong request (`ForAllValues`) phải là `temporary`. Nhờ vậy principal chỉ xóa được tag `temporary`.
- Lưu ý quan trọng: policy trên Auto Scaling group **không** bảo vệ tag trên **EC2 instance**. Kiểm soát tag trên instance cần policy phía EC2 (trang trỏ sang ví dụ trong *Amazon EC2 User Guide*).
