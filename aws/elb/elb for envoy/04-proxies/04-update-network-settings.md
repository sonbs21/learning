# Cập nhật cài đặt mạng của proxy

> Nguồn: [Update proxy network settings](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/update-network-settings.html)

Sau khi tạo proxy, bạn có thể đổi **subnet** và **security group** mà proxy dùng:
- **Subnet** quyết định các AZ mà proxy chạy.
- **Security group** kiểm soát traffic nào tới được proxy và traffic nào proxy được gửi.

Cả hai được cập nhật bằng thao tác `UpdateProxyNetworkConfiguration`. Phải cung cấp **ít nhất một** trong `subnets` hoặc `securityGroups`. Giá trị bạn cung cấp **thay thế hoàn toàn** giá trị hiện tại của trường đó.

> ⚠️ **Cảnh báo:** **Không thể đổi cấu hình địa chỉ IP** (IPv4/IPv6 addressability) sau khi tạo. Muốn đổi → **tạo proxy mới**.

**Điều kiện:**
- ARN của proxy đang tồn tại.
- **Subnet:** ít nhất 2, ở các AZ khác nhau, tất cả cùng VPC.
- **Security group:** ít nhất 1, cùng VPC với subnet.
- Với proxy IPv6 hoặc dualstack: subnet có IPv6 CIDR block. Với proxy IPv6-only (IPv4 `off`): subnet `ipv6Native`. Mọi cấu hình khác: subnet không phải `ipv6Native`.

## Console

1. Mở ELB for Envoy console.
2. Trong thanh điều hướng, chọn **Proxies**.
3. Chọn proxy để mở trang chi tiết, hoặc chọn nó trong danh sách **Proxies**.
4. Chọn **Edit network settings**.
5. Trên trang **Edit network settings**, ở **Subnets**, chọn các subnet.
6. Ở **Security groups**, chọn các security group.
7. Chọn **Save changes**.

## AWS CLI

Chạy `update-proxy-network-configuration`; cung cấp subnet, security group hoặc cả hai:

```bash
aws elb-proxy update-proxy-network-configuration \
    --cli-input-json '{
        "proxyIdentifier": "<proxy-arn>",
        "vpcConfiguration": {
            "subnets": [
                { "subnetId": "subnet-ac32c587" },
                { "subnetId": "subnet-bd43d698" }
            ],
            "securityGroups": [
                { "securityGroupId": "sg-00281fc98f42f773e" }
            ]
        }
    }'
```

Thay `<proxy-arn>` bằng ARN của proxy, ví dụ `arn:aws:elasticloadbalancing:us-east-1:123456789012:proxy/my-proxy:01f705a93c276c01`. Thay subnet ID và security group ID bằng giá trị mong muốn.

## CloudFormation

Đặt subnet và security group trên resource `AWS::ElasticLoadBalancingProxy::Proxy` rồi update stack. Resource đầy đủ: xem [Tạo proxy](03-create-proxy.md).

```yaml
Properties:
  Subnets:
    - subnet-0123456789abcdef0
    - subnet-0fedcba9876543210
  SecurityGroups:
    - sg-0123456789abcdef0
```

- Cập nhật `Subnets` hoặc `SecurityGroups` → thay đổi **tại chỗ (in place)**.
- Thay đổi `IpAddressingConfiguration` → **thay thế proxy** và proxy nhận **DNS name mới**.

## Kiểm tra cập nhật

Chạy `get-proxy` và xem `networkConfiguration.vpcConfiguration` trong response:

```bash
aws elb-proxy get-proxy --proxy-identifier <proxy-arn>
```

Response hiển thị các security group hiện tại và các AZ tương ứng với subnet.
