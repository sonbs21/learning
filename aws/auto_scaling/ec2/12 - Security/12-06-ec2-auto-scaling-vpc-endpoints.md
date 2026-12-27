# Amazon EC2 Auto Scaling and interface VPC endpoints

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Amazon EC2 Auto Scaling and interface VPC endpoints**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-vpc-endpoints.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Interface VPC endpoint*, *AWS PrivateLink*, *internet gateway*, *NAT device*, *virtual private gateway*, *endpoint policy*, *principal* và trường JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [12-00-security.md](12-00-security.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo interface VPC endpoint](#1-tạo-interface-vpc-endpoint)
2. [Tạo VPC endpoint policy](#2-tạo-vpc-endpoint-policy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể cải thiện mức độ bảo mật cho VPC của mình bằng cách cấu hình Amazon EC2 Auto Scaling dùng interface VPC endpoint. Interface endpoint chạy trên AWS PrivateLink, một công nghệ cho phép bạn truy cập private vào API của Amazon EC2 Auto Scaling bằng cách giới hạn toàn bộ network traffic giữa VPC của bạn và Amazon EC2 Auto Scaling bên trong mạng AWS. Với interface endpoint, bạn cũng không cần internet gateway, NAT device hay virtual private gateway.

Bạn không bắt buộc phải cấu hình AWS PrivateLink, nhưng nên làm. Để biết thêm về AWS PrivateLink và VPC endpoint, xem [What is AWS PrivateLink?](https://docs.aws.amazon.com/vpc/latest/privatelink/what-is-privatelink.html) trong *AWS PrivateLink Guide*.

**💡 Giải thích thêm**

- Interface endpoint giúp lời gọi API Auto Scaling từ VPC không phải đi ra ngoài mạng AWS, nên không cần internet gateway, NAT device hay virtual private gateway cho việc này.
- Đây là tùy chọn được khuyến nghị, không bắt buộc.

---

## 1. Tạo interface VPC endpoint

**📘 Theo docs AWS**

Tạo endpoint cho Amazon EC2 Auto Scaling bằng service name sau:

```
com.amazonaws.region.autoscaling
```

Để biết thêm, xem [Access an AWS service using an interface VPC endpoint](https://docs.aws.amazon.com/vpc/latest/privatelink/create-interface-endpoint.html) trong *AWS PrivateLink Guide*.

Bạn không cần thay đổi bất kỳ thiết lập nào của Amazon EC2 Auto Scaling. Amazon EC2 Auto Scaling gọi các AWS service khác bằng service endpoint hoặc private interface VPC endpoint, tùy cái nào đang được dùng.

**💡 Giải thích thêm**

- Service name có dạng `com.amazonaws.region.autoscaling`, trong đó `region` là Region của bạn.

---

## 2. Tạo VPC endpoint policy

**📘 Theo docs AWS**

Bạn có thể gắn một policy vào VPC endpoint để kiểm soát quyền truy cập API của Amazon EC2 Auto Scaling. Policy chỉ định:

- Principal được thực hiện action.
- Các action được thực hiện.
- Tài nguyên mà action được thực hiện trên đó.

Ví dụ sau là một VPC endpoint policy từ chối quyền xóa scaling policy qua endpoint với mọi người. Policy mẫu cũng cấp cho mọi người quyền thực hiện mọi action khác.

```json
{
   "Statement": [
        {
            "Action": "*",
            "Effect": "Allow",
            "Resource": "*",
            "Principal": "*"
        },
        {
            "Action": "autoscaling:DeletePolicy",
            "Effect": "Deny",
            "Resource": "*",
            "Principal": "*"
        }
    ]
}
```

Để biết thêm, xem [Control access to VPC endpoints using endpoint policies](https://docs.aws.amazon.com/vpc/latest/privatelink/vpc-endpoints-access.html) trong *AWS PrivateLink Guide*.

**💡 Giải thích thêm**

- Policy mẫu có hai statement: một `Allow` cho mọi action (`"Action": "*"`), và một `Deny` cho `autoscaling:DeletePolicy`. Kết quả như trang mô tả: qua endpoint này, mọi người làm được mọi action, trừ việc xóa scaling policy.
- Endpoint policy chỉ áp dụng cho request đi qua endpoint đó.
