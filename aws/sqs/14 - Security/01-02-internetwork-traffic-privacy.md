# Quyền riêng tư của traffic liên mạng trong Amazon SQS (Internetwork traffic privacy in Amazon SQS)

> Nguồn: [Internetwork traffic privacy in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-internetwork-traffic-privacy.html)

Một Amazon Virtual Private Cloud (Amazon VPC) endpoint cho Amazon SQS là một thực thể logic bên trong VPC, chỉ cho phép kết nối tới Amazon SQS. VPC định tuyến (route) request tới Amazon SQS và định tuyến response trở lại VPC. Các phần sau cung cấp thông tin về làm việc với VPC endpoint và tạo VPC endpoint policy.

## Amazon Virtual Private Cloud endpoint cho Amazon SQS (Amazon Virtual Private Cloud endpoints for Amazon SQS)

Nếu bạn dùng Amazon VPC để chứa các AWS resource, bạn có thể thiết lập kết nối giữa VPC và Amazon SQS. Bạn có thể dùng kết nối này để gửi message tới các Amazon SQS queue mà không đi qua internet công cộng.

Amazon VPC cho phép bạn khởi chạy các AWS resource trong một mạng ảo tùy chỉnh. Bạn có thể dùng VPC để kiểm soát các thiết lập mạng, như dải địa chỉ IP, subnet, route table, và network gateway. Để biết thêm thông tin về VPC, xem *[Amazon VPC User Guide](https://docs.aws.amazon.com/vpc/latest/userguide/)*.

Để kết nối VPC tới Amazon SQS, trước tiên bạn phải định nghĩa một *interface VPC endpoint*, cho phép bạn kết nối VPC tới các AWS service khác. Endpoint cung cấp kết nối tin cậy, có thể mở rộng tới Amazon SQS mà không cần internet gateway, network address translation (NAT) instance, hay kết nối VPN. Để biết thêm thông tin, xem [Tutorial: Sending a message to an Amazon SQS queue from Amazon Virtual Private Cloud](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-sending-messages-from-vpc.html) và [Example 5: Deny access if it isn't from a VPC endpoint](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies-access-policy-examples.html#deny-not-from-vpc) trong guide này, và [Interface VPC Endpoints (AWS PrivateLink)](https://docs.aws.amazon.com/vpc/latest/userguide/vpce-interface.html) trong *Amazon VPC User Guide*.

> **Quan trọng (Important)**
>
> Bạn chỉ có thể dùng Amazon Virtual Private Cloud với các endpoint HTTPS của Amazon SQS.
>
> Khi cấu hình Amazon SQS để gửi message từ Amazon VPC, bạn phải bật private DNS và chỉ định endpoint theo định dạng `sqs.us-east-2.amazonaws.com`, hoặc `sqs.us-east-2.api.aws` cho dual-stack endpoint.
>
> Amazon SQS cũng hỗ trợ FIPS endpoint thông qua PrivateLink bằng endpoint service `com.amazonaws.region.sqs-fips`. Bạn có thể kết nối tới FIPS endpoint theo định dạng `sqs-fips.region.amazonaws.com`.
>
> Khi dùng dual-stack endpoint trong Amazon Virtual Private Cloud, request sẽ được gửi bằng cả IPv4 và IPv6.
>
> Private DNS không hỗ trợ các endpoint cũ (legacy) như `queue.amazonaws.com` hoặc `us-east-2.queue.amazonaws.com`.

## Tạo một Amazon VPC endpoint policy cho Amazon SQS (Creating an Amazon VPC endpoint policy for Amazon SQS)

Bạn có thể tạo một policy cho các Amazon VPC endpoint dành cho Amazon SQS, trong đó bạn chỉ định:

- Principal có thể thực hiện các action.
- Các action có thể được thực hiện.
- Các resource mà action có thể được thực hiện trên đó.

Để biết thêm thông tin, xem [Controlling Access to Services with VPC Endpoints](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-endpoints-access.html) trong *Amazon VPC User Guide*.

Ví dụ VPC endpoint policy sau chỉ định rằng user `MyUser` được phép gửi message tới Amazon SQS queue `MyQueue`.

```json
{
   "Statement": [{
      "Action": ["sqs:SendMessage"],
      "Effect": "Allow",
      "Resource": "arn:aws:sqs:us-east-2:123456789012:MyQueue",
      "Principal": {
        "AWS": "arn:aws:iam:123456789012:user/MyUser"
      }
   }]
}
```

> **Ghi chú của người dịch:** ARN của IAM user trong ví dụ gốc thiếu một dấu `:`; định dạng đúng là `arn:aws:iam::123456789012:user/MyUser`.

Những thứ sau bị từ chối (denied):

- Các Amazon SQS API action khác, như `sqs:CreateQueue` và `sqs:DeleteQueue`.
- Các user và rule khác cố gắng dùng VPC endpoint này.
- `MyUser` gửi message tới một Amazon SQS queue khác.

> **Lưu ý (Note)**
>
> User vẫn có thể dùng các Amazon SQS API action khác từ *bên ngoài* VPC. Để biết thêm thông tin, xem [Example 5: Deny access if it isn't from a VPC endpoint](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies-access-policy-examples.html#deny-not-from-vpc).
