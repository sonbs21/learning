# Bắt đầu: tạo proxy đầu tiên

> Nguồn: [Get started: create your first proxy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/getting-started.html)

Trong tutorial này, bạn tạo proxy đầu tiên với ELB for Envoy: tạo proxy chạy một cấu hình Envoy mẫu, xác nhận proxy chuyển sang `active`, gửi request tới proxy, rồi xóa nó. **Mất khoảng 20 phút.**

**Nội dung:**
- [Điều kiện tiên quyết](#điều-kiện-tiên-quyết)
- [Bước 1: Lưu cấu hình Envoy mẫu](#bước-1-lưu-cấu-hình-envoy-mẫu)
- [Bước 2: Tạo proxy](#bước-2-tạo-proxy)
- [Bước 3: Chờ và xem proxy](#bước-3-chờ-và-xem-proxy)
- [Bước 4: Gửi request thử tới proxy](#bước-4-gửi-request-thử-tới-proxy)
- [Bước 5: Dọn dẹp](#bước-5-dọn-dẹp)
- [Bước tiếp theo](#bước-tiếp-theo)

## Điều kiện tiên quyết

Hoàn thành [Thiết lập ELB for Envoy](02-set-up.md) trước. Bạn cần:

- **ARN của proxy role** mà ELB for Envoy có thể assume để đẩy log và truy cập dịch vụ AWS.
- Một **VPC có ít nhất 2 subnet ở các AZ khác nhau**, và một **security group cho phép inbound trên port `80`**.
- **AWS CLI** đã cài đặt và cấu hình.

## Bước 1: Lưu cấu hình Envoy mẫu

Tạo file cấu hình Envoy cho proxy. Cấu hình sau lắng nghe trên **port `80`** và trả về một thông điệp ngắn cho mọi request. Lưu thành file `config.yaml`:

```yaml
admin:
  address:
    socket_address:
      address: 127.0.0.1
      port_value: 9901

static_resources:
  listeners:
  - name: listener_0
    address:
      socket_address:
        address: 0.0.0.0
        port_value: 80
    filter_chains:
    - filters:
      - name: envoy.filters.network.http_connection_manager
        typed_config:
          "@type": type.googleapis.com/envoy.extensions.filters.network.http_connection_manager.v3.HttpConnectionManager
          stat_prefix: ingress_http
          route_config:
            name: local_route
            virtual_hosts:
            - name: local_service
              domains: ["*"]
              routes:
              - match:
                  prefix: "/"
                direct_response:
                  status: 200
                  body:
                    inline_string: "Your proxy is running\n"
          http_filters:
          - name: envoy.filters.http.router
            typed_config:
              "@type": type.googleapis.com/envoy.extensions.filters.http.router.v3.Router
```

## Bước 2: Tạo proxy

Tạo proxy bằng Console, AWS CLI hoặc AWS CloudFormation.

### Cách 1: Console

**Mở wizard tạo proxy:**
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Proxies**.
3. Chọn **Create proxy**.

**Cấu hình và tạo proxy:**
1. Ở **Step 1: Create proxy**, cấu hình các cài đặt cơ bản:
   - **Identifiers**: nhập **Name** cho proxy.
   - **IP addresses**: chọn **IPv4 addressing**, **IPv6 addressing**, hoặc cả hai. Phải bật ít nhất một.
   - **Network mapping**: chọn VPC. Sau đó ở **Availability Zones and subnets**, chọn ít nhất 2 AZ và một subnet trong mỗi zone.
   - **Security groups**: chọn ít nhất một security group trong VPC của proxy.
   - Chọn IAM role cho proxy.
   - **Proxy type and version**: giữ **Type** là **Envoy**, rồi chọn **Version**.
   - Các cài đặt bạn không thay đổi (như **Certificates** và **Attributes**) dùng giá trị mặc định. Có thể sửa attribute sau khi tạo.
2. Ở **Step 2: Configure proxy**, mục **Proxy configuration**, chọn **Source** cho cấu hình. Với tutorial này, upload file `config.yaml` từ Bước 1 hoặc dán nội dung YAML. Loại mã hóa và configuration archive dùng mặc định.
3. (Tùy chọn) Ở **Step 3: Add service integrations**, bỏ qua AWS WAF.
4. Ở **Review and create**, xem lại cấu hình và chọn **Create proxy**.
5. Xác nhận proxy hiển thị trạng thái `create-in-progress`. Proxy chuyển sang `active` khi khởi tạo xong.

### Cách 2: AWS CLI

Tạo proxy bằng lệnh `create-proxy`. Bạn chỉ định loại proxy, phiên bản, địa chỉ IP, mạng VPC, proxy role và file cấu hình:

```bash
aws elb-proxy create-proxy \
--cli-input-json \
'{
    "name": "my-proxy",
    "type": "envoy",
    "proxyVersion": "1.40",
    "roleArn": "arn:aws:iam::<account-id>:role/<your-proxy-role>",
    "networkConfiguration": {
        "ipConfiguration": {
            "ipAddressingConfiguration": {
                "ipv4Addressability": "internet-facing",
                "ipv6Addressability": "off"
            }
        },
        "vpcConfiguration": {
            "subnets": [
                { "subnetId": "<subnet-id-1>" },
                { "subnetId": "<subnet-id-2>" }
            ],
            "securityGroups": [
                { "securityGroupId": "<security-group-id>" }
            ]
        }
    }
}' \
--configuration configurationFile={configurationBytes@=file:///tmp/config.yaml}
```

Thay thế:
- `<account-id>`: AWS account ID của bạn.
- `<your-proxy-role>`: tên proxy role đã tạo ở phần Thiết lập.
- `<subnet-id-1>`, `<subnet-id-2>`: ID của 2 subnet ở các AZ khác nhau.
- `<security-group-id>`: ID của security group cho phép inbound trên port `80`.

Đặt đường dẫn `file://` tới vị trí bạn lưu `config.yaml`.

> **Lưu ý:** Với **AWS CLI version 2**, có thể cần thêm cờ `--cli-binary-format raw-in-base64-out` vì phiên bản này mặc định nhận input base64.

Lệnh trả về thông tin proxy, gồm **proxy ARN** và **DNS name**. Ghi lại proxy ARN để dùng trong các lệnh sau.

### Cách 3: CloudFormation

Tạo proxy bằng resource CloudFormation [`AWS::ElasticLoadBalancingProxy::Proxy`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/):

```yaml
Resources:
  MyProxy:
    Type: AWS::ElasticLoadBalancingProxy::Proxy
    Properties:
      Name: my-proxy
      Type: envoy
      ProxyVersion: "1.40"
      RoleArn: arn:aws:iam::123456789012:role/my-proxy-role
      ConfigurationFile:
        ConfigurationBytes: |
          # Contents of config.yaml from Step 1
      IpAddressingConfiguration:
        Ipv4Addressability: internet-facing
        Ipv6Addressability: "off"
      Subnets:
        - subnet-0123456789abcdef0
        - subnet-0fedcba9876543210
      SecurityGroups:
        - sg-0123456789abcdef0
```

Thay thế:
- `RoleArn`: ARN của proxy role đã tạo.
- `Subnets`: ID của 2 subnet ở các AZ khác nhau.
- `SecurityGroups`: ID security group cho phép inbound trên port `80`.
- `ConfigurationBytes`: nội dung file `config.yaml` ở Bước 1.

## Bước 3: Chờ và xem proxy

Proxy mới bắt đầu ở trạng thái `create-in-progress`. Khi khởi tạo xong, proxy chuyển sang `active`.

### Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Proxies**.
3. Tìm proxy trên trang **Proxies**. Danh sách có các cột **Name**, **Status**, **Type**, **VPC ID**, **Date created**. Proxy mới có **Status** là **Create in progress**, chuyển sang **Active** khi khởi tạo xong.
4. Đợi tới khi **Status** là **Active**, rồi chọn **Name** của proxy để mở trang chi tiết và xem **DNS name**. Dùng DNS name để gửi request tới proxy.

### AWS CLI
Dùng lệnh `get-proxy` để kiểm tra trạng thái hiện tại:

```bash
aws elb-proxy get-proxy --proxy-identifier <proxy-arn>
```

Thay `<proxy-arn>` bằng proxy ARN trả về ở Bước 2.

Liệt kê mọi proxy trong account và Region bằng `list-proxies`:

```bash
aws elb-proxy list-proxies
```

Đợi tới khi `get-proxy` báo trạng thái `active` rồi mới gửi traffic. Ghi lại DNS name trong output cho bước tiếp theo.

## Bước 4: Gửi request thử tới proxy

Khi proxy đã `active`, dùng DNS name để xác nhận proxy phản hồi. Dùng `dig` để kiểm tra DNS name phân giải được, và `curl` để gửi request:

```bash
dig A <dns-name>
curl http://<dns-name>/
```

Thay `<dns-name>` bằng DNS name của proxy. Lệnh `curl` trả về thông điệp từ file cấu hình:

```
Your proxy is running
```

## Bước 5: Dọn dẹp

Xong tutorial, xóa proxy đã tạo bằng Console, AWS CLI hoặc CloudFormation.

> ⚠️ **Cảnh báo:** Xóa proxy là **vĩnh viễn**. Sau khi xóa xong, proxy và DNS name của nó **biến mất và không khôi phục được**.

### Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Proxies**.
3. Chọn proxy cần xóa.
4. Chọn **Delete proxy**.
5. Trong hộp thoại xác nhận, nhập **confirm**, rồi chọn **Delete**.
6. Proxy hiển thị **Delete in progress** cho tới khi xóa xong, sau đó biến mất khỏi danh sách.

### AWS CLI

```bash
aws elb-proxy delete-proxy --proxy-identifier <proxy-arn>
```

Proxy bị xóa ở trạng thái `delete-in-progress` cho tới khi xóa xong; sau đó không còn xuất hiện trong output của `list-proxies`.

### CloudFormation
Xóa stack đã tạo ở Bước 2.

## Bước tiếp theo

- Tìm hiểu về mạng, trạng thái, attribute và DNS name của proxy: [Proxies](04-proxies/01-proxies-overview.md).
- Cách viết cấu hình Envoy cho proxy: [Envoy configuration](05-envoy-configuration/01-envoy-configuration-overview.md).
- Cập nhật cấu hình proxy hiện có: [Update a proxy configuration](05-envoy-configuration/03-update-proxy-configuration.md).
