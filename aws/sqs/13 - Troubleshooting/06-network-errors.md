# Xử lý lỗi mạng của Amazon SQS (Troubleshoot Amazon SQS network errors)

> Nguồn: [Troubleshoot Amazon SQS network errors](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/troubleshooting-network-errors.html)

Các chủ đề sau đề cập đến những nguyên nhân phổ biến nhất gây ra sự cố mạng trong Amazon SQS, và cách xử lý chúng.

## Lỗi ETIMEOUT (ETIMEOUT error)

Lỗi ETIMEOUT xảy ra khi client không thể thiết lập kết nối TCP tới một Amazon SQS endpoint.

**Xử lý sự cố (Troubleshooting):**

- **Kiểm tra kết nối mạng (Check the network connection)**

  Kiểm tra kết nối mạng của bạn tới Amazon SQS bằng cách chạy các lệnh như `telnet`.

  Ví dụ: `telnet sqs.us-east-1.amazonaws.com 443`

- **Kiểm tra thiết lập mạng (Check network settings)**
  - Đảm bảo các rule firewall cục bộ, route và access control list (ACL) cho phép traffic trên port bạn dùng.
  - Các outbound (egress) rule của security group phải cho phép traffic tới port 80 hoặc 443.
  - Các outbound (egress) rule của network ACL phải cho phép traffic tới TCP port 80 hoặc 443.
  - Các inbound (ingress) rule của network ACL phải cho phép traffic trên các TCP port 1024-65535.
  - Các Amazon Elastic Compute Cloud (Amazon EC2) instance kết nối ra internet công cộng phải có [kết nối internet (internet connectivity)](https://docs.aws.amazon.com/vpc/latest/userguide/VPC_Internet_Gateway.html#vpc-igw-internet-access).

- **Amazon Virtual Private Cloud (Amazon VPC) endpoint**

  Nếu bạn truy cập Amazon SQS qua một Amazon VPC endpoint, thì security group của endpoint phải cho phép inbound traffic tới security group của client trên port 443. Network ACL gắn với subnet của VPC endpoint phải có cấu hình sau:
  - Các outbound (egress) rule của network ACL phải cho phép traffic trên các TCP port 1024-65535 (ephemeral port).
  - Các inbound (ingress) rule của network ACL phải cho phép traffic trên port 443.

  > **Ghi chú của người dịch:** về bản chất, security group của VPC endpoint cần cho phép inbound traffic **đến từ** security group của client trên port 443 (client gọi vào endpoint); cách diễn đạt "tới security group của client" trong bản gốc dễ gây hiểu nhầm.

Ngoài ra, AWS Identity and Access Management (IAM) policy của Amazon SQS VPC endpoint phải cho phép truy cập. Ví dụ VPC endpoint policy sau chỉ định rằng IAM user *MyUser* được phép gửi message tới Amazon SQS queue *MyQueue*. Các action, IAM user và Amazon SQS resource khác đều bị từ chối truy cập qua VPC endpoint.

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

> **Ghi chú của người dịch:** như ở file 01, ARN của IAM user trong ví dụ gốc thiếu một dấu `:`; định dạng đúng là `arn:aws:iam::123456789012:user/MyUser`. Ngoài ra, tên mã lỗi hệ thống thường gặp là `ETIMEDOUT` (ví dụ trong Node.js), bản gốc ghi `ETIMEOUT`.

## Lỗi UnknownHostException (UnknownHostException error)

Lỗi UnknownHostException xảy ra khi không xác định được địa chỉ IP của host.

**Xử lý sự cố (Troubleshooting):**

Dùng tiện ích nslookup để lấy địa chỉ IP gắn với host name:

- Hệ điều hành Windows và Linux

  ```
  nslookup sqs.<region>.amazonaws.com 
  ```

- Các endpoint cũ (legacy endpoint) của AWS CLI hoặc SDK for Python:

  ```
  nslookup <region>.queue.amazonaws.com
  ```

Nếu nhận được output không thành công, hãy làm theo hướng dẫn trong [How does DNS work and how do I troubleshoot partial or intermittent DNS failures?](https://repost.aws/knowledge-center/sqs-connection-error) trong *AWS Knowledge Center Guide*.

Nếu nhận được output hợp lệ, thì nhiều khả năng đây là vấn đề ở cấp ứng dụng (application-level). Để giải quyết các vấn đề ở cấp ứng dụng, hãy thử các cách sau:

- Khởi động lại ứng dụng.
- Xác nhận ứng dụng Java của bạn không có DNS cache bị hỏng. Nếu có thể, hãy cấu hình ứng dụng tuân theo DNS TTL. Để biết thêm thông tin, xem [Setting the JVM TTL for DNS name lookups](https://docs.aws.amazon.com/sdk-for-java/v1/developer-guide/jvm-ttl-dns.html).

Để biết thêm thông tin về cách xử lý lỗi mạng, xem [How do I troubleshoot Amazon SQS "ETIMEOUT" and "UnknownHostException" connection errors?](https://repost.aws/knowledge-center/sqs-connection-error) trong *AWS Knowledge Center Guide*.
