# Thiết lập ELB for Envoy

> Nguồn: [Set up ELB for Envoy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/setting-up.html)

Trước khi tạo proxy đầu tiên với ELB for Envoy, hãy hoàn thành các điều kiện về account, quyền, AWS CLI, proxy role và mạng trong phần này. **Proxy role chỉ cần tạo một lần cho mỗi account và Region.**

Sau khi xong, xem [Get started: tạo proxy đầu tiên](03-get-started.md), hoặc [Create a proxy](04-proxies/03-create-proxy.md) để biết mọi tùy chọn khi tạo proxy.

**Nội dung:**
- [Điều kiện tiên quyết](#điều-kiện-tiên-quyết)
- [Tạo proxy role](#tạo-proxy-role)
- [Điều kiện về mạng](#điều-kiện-về-mạng)

## Điều kiện tiên quyết

- Một **AWS account**. Nếu chưa có, [tạo AWS account](https://aws.amazon.com/).
- Một **IAM principal** (user hoặc role) có quyền tạo IAM role (`iam:CreateRole` và `iam:PutRolePolicy`) và gọi các thao tác ELB for Envoy trong namespace `elasticloadbalancing`.
- Một **VPC** có **ít nhất 2 subnet ở các AZ khác nhau** và **ít nhất 1 security group**. Xem [Điều kiện về mạng](#điều-kiện-về-mạng).

## Tạo proxy role

Khi tạo proxy, bạn chỉ định một **proxy role** — IAM role mà ELB for Envoy assume để **đẩy log Envoy lên Amazon CloudWatch Logs** và **truy cập dịch vụ AWS thay bạn**. Bạn truyền ARN của role vào input `roleArn` khi tạo proxy.

ELB for Envoy assume role qua service principal **`elasticloadbalancing.amazonaws.com`** với action **`sts:AssumeRole`**. Trust policy sau cấp quyền này:

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Principal": {
                "Service": "elasticloadbalancing.amazonaws.com"
            },
            "Action": "sts:AssumeRole"
        }
    ]
}
```

Để ELB for Envoy đẩy được log Envoy, cấp cho role **tối thiểu** các quyền CloudWatch Logs sau:

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "logs:CreateLogGroup",
                "logs:CreateLogStream",
                "logs:PutLogEvents"
            ],
            "Resource": [
                "arn:*:logs:*:*:log-group:/aws/elb-proxy/*",
                "arn:*:logs:*:*:log-group:/aws/elb-proxy/*:log-stream:*"
            ]
        }
    ]
}
```

Tạo role bằng AWS CLI. Cài đặt và cấu hình AWS CLI trước — xem [Installing or updating to the latest version of the AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html).

**Các bước tạo proxy role:**

1. Lưu trust policy ở trên thành file `trust-policy.json`.
2. Lưu policy quyền CloudWatch Logs ở trên thành file `logs-policy.json`.
3. Tạo role với trust policy:

   ```bash
   aws iam create-role \
       --role-name aws-elb-proxy-role \
       --assume-role-policy-document file://trust-policy.json
   ```

4. Gắn quyền ghi log vào role:

   ```bash
   aws iam put-role-policy \
       --role-name aws-elb-proxy-role \
       --policy-name aws-elb-proxy-logs \
       --policy-document file://logs-policy.json
   ```

5. Kiểm tra role đã tồn tại:

   ```bash
   aws iam get-role --role-name aws-elb-proxy-role
   ```

   Lệnh trả về thông tin role, gồm cả **ARN**. Ghi lại ARN này — bạn dùng nó cho input `roleArn` khi tạo proxy.

## Điều kiện về mạng

Proxy chạy trong VPC bạn chỉ định. Trước khi tạo proxy, chuẩn bị các tài nguyên mạng sau. Muốn thay đổi sau khi tạo, xem [Update proxy network settings](04-proxies/04-update-network-settings.md).

**Subnet và Availability Zone**
- Cung cấp **ít nhất 2 subnet ở các AZ khác nhau** để có tính sẵn sàng cao. Tất cả subnet phải **cùng một VPC**.
- Với địa chỉ **IPv6 hoặc dualstack**, mỗi subnet phải được gắn **IPv6 CIDR block**. Kiểm tra trường `ipv6CidrBlockAssociationSet` bằng lệnh `aws ec2 describe-subnets`.
- Với **IPv6-only** (IPv4 đặt `off`), bắt buộc dùng subnet **`ipv6Native`**. Mọi cấu hình khác yêu cầu subnet **không phải** `ipv6Native`.

**Security group**
- Cung cấp **ít nhất 1 security group** cùng VPC với subnet. Rule của security group kiểm soát traffic nào được tới proxy và traffic nào proxy được gửi đi.
- Với cấu hình **IPv4**: thêm inbound rule cho phép traffic IPv4 trên **các port proxy lắng nghe**.
- Với cấu hình **IPv6 hoặc dualstack**: thêm inbound rule cho phép cả traffic IPv6. Ví dụ dùng source `::/0` cho proxy internet-facing, hoặc IPv6 CIDR của VPC cho proxy internal.

Thông tin thêm về địa chỉ IP, DNS name và cách proxy dùng mạng: xem [Proxies](04-proxies/01-proxies-overview.md).
