# Cross-service confused deputy prevention

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Cross-service confused deputy prevention**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/cross-service-confused-deputy-prevention.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Confused deputy*, *calling service*, *called service*, *service principal*, *trust policy*, *service role*, tên condition key và trường JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [12-04-00-security-iam.md](12-04-00-security-iam.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Ví dụ: Dùng condition key aws:SourceArn và aws:SourceAccount](#1-ví-dụ-dùng-condition-key-awssourcearn-và-awssourceaccount)
2. [Thông tin thêm](#2-thông-tin-thêm)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Confused deputy problem là một vấn đề bảo mật trong đó một entity không có quyền thực hiện một action có thể ép một entity có đặc quyền cao hơn thực hiện action đó.

Trong AWS, việc mạo danh giữa các service (cross-service impersonation) có thể dẫn tới confused deputy problem. Cross-service impersonation có thể xảy ra khi một service (*calling service* – service gọi) gọi một service khác (*called service* – service bị gọi). Calling service có thể bị thao túng để dùng quyền của nó tác động lên tài nguyên của một khách hàng khác theo cách mà lẽ ra nó không có quyền truy cập.

Để ngăn điều này, AWS cung cấp các công cụ giúp bạn bảo vệ dữ liệu cho mọi service có service principal đã được cấp quyền truy cập tài nguyên trong account của bạn. AWS khuyến nghị dùng các global condition context key [`aws:SourceArn`](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-sourcearn) và [`aws:SourceAccount`](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-sourceaccount) trong trust policy của các service role của Amazon EC2 Auto Scaling. Các key này giới hạn quyền mà Amazon EC2 Auto Scaling cấp cho service khác đối với tài nguyên.

Giá trị của các trường `SourceArn` và `SourceAccount` được đặt khi Amazon EC2 Auto Scaling dùng AWS Security Token Service (AWS STS) để assume một role thay mặt bạn.

Để dùng global condition key `aws:SourceArn` hoặc `aws:SourceAccount`, đặt giá trị là Amazon Resource Name (ARN) hoặc account của tài nguyên mà Amazon EC2 Auto Scaling lưu trữ. Bất cứ khi nào có thể, hãy dùng `aws:SourceArn`, vì nó cụ thể hơn. Đặt giá trị là ARN hoặc một mẫu ARN có wildcard (`*`) cho những phần chưa biết của ARN. Nếu bạn không biết ARN của tài nguyên, hãy dùng `aws:SourceAccount` thay thế.

Ví dụ sau cho thấy cách bạn có thể dùng các global condition context key `aws:SourceArn` và `aws:SourceAccount` trong Amazon EC2 Auto Scaling để ngăn confused deputy problem.

**💡 Giải thích thêm**

| Condition key | Độ cụ thể | Khi nào dùng |
|---|---|---|
| `aws:SourceArn` | Cao (đúng tài nguyên, có thể dùng `*` cho phần chưa biết) | Ưu tiên dùng |
| `aws:SourceAccount` | Thấp hơn (cả account) | Khi không biết ARN tài nguyên |

---

## 1. Ví dụ: Dùng condition key aws:SourceArn và aws:SourceAccount

**📘 Theo docs AWS**

Một role mà service assume để thực hiện action thay mặt bạn được gọi là [service role](12-04-01-control-access-using-iam.md#9-service-role-cho-amazon-ec2-auto-scaling). Trong trường hợp bạn muốn tạo lifecycle hook gửi notification tới bất kỳ đâu khác ngoài Amazon EventBridge, bạn phải tạo một service role để cho phép Amazon EC2 Auto Scaling gửi notification tới Amazon SNS topic hoặc Amazon SQS queue thay mặt bạn. Nếu bạn chỉ muốn một Auto Scaling group được gắn với quyền truy cập cross-service, bạn có thể chỉ định trust policy của service role như sau.

Trust policy mẫu này dùng các câu lệnh điều kiện để giới hạn khả năng `AssumeRole` trên service role chỉ cho các action tác động lên Auto Scaling group được chỉ định trong account được chỉ định. Các điều kiện `aws:SourceArn` và `aws:SourceAccount` được đánh giá độc lập. Mọi request dùng service role phải thỏa mãn cả hai điều kiện.

Trước khi dùng policy này, hãy thay Region, account ID, UUID và tên group bằng giá trị hợp lệ từ account của bạn.

```json
{
    "Version":"2012-10-17",
    "Statement": {
        "Sid": "ConfusedDeputyPreventionExamplePolicy",
        "Effect": "Allow",
        "Principal": {
            "Service": "autoscaling.amazonaws.com"
        },
        "Action": "sts:AssumeRole",
        "Condition": {
            "ArnLike": {
                "aws:SourceArn": "arn:aws:autoscaling:us-east-1:111122223333:autoScalingGroup:uuid:autoScalingGroupName/my-asg"
            },
            "StringEquals": {
                "aws:SourceAccount": "111122223333"
            }
        }
    }
}
```

Trong ví dụ trên:

- Phần tử `Principal` chỉ định service principal của service (`autoscaling.amazonaws.com`).
- Phần tử `Action` chỉ định action `sts:AssumeRole`.
- Phần tử `Condition` chỉ định các global condition key `aws:SourceArn` và `aws:SourceAccount`. ARN của nguồn đã bao gồm account ID, nên không cần dùng `aws:SourceAccount` cùng với `aws:SourceArn`.

**💡 Giải thích thêm**

```
autoscaling.amazonaws.com muốn assume service role (để gửi SNS/SQS cho lifecycle hook)
   ├─ aws:SourceArn khớp ARN của my-asg?            ─┐
   └─ aws:SourceAccount = 111122223333?              ─┴─ cả hai đúng → cho assume
```

Nhờ vậy, Auto Scaling chỉ dùng được role này khi hành động **vì group my-asg của bạn**, không thể bị lợi dụng cho tài nguyên của người khác.

---

## 2. Thông tin thêm

**📘 Theo docs AWS**

Để biết thêm, xem [AWS global condition context keys](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html), [The confused deputy problem](https://docs.aws.amazon.com/IAM/latest/UserGuide/confused-deputy.html) và [Update a role trust policy](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_update-role-trust-policy.html) trong *IAM User Guide*.
