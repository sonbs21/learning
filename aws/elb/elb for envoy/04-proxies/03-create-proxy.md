# Tạo proxy

> Nguồn: [Create a proxy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/create-proxy.html)

**Proxy** là tài nguyên ELB for Envoy chạy cấu hình Envoy của bạn trên các ELB for Envoy node do AWS quản lý. Khi tạo proxy, ELB for Envoy khởi tạo một **DNS endpoint riêng** trong VPC bạn chỉ định và chạy cấu hình bạn cung cấp.

Bài này trình bày mọi tùy chọn khi tạo proxy. Hướng dẫn từng bước: xem [Get started](../03-get-started.md). Cách proxy chạy cấu hình: xem [Proxy hoạt động như thế nào](02-how-proxies-work.md).

## Điều kiện tiên quyết

- Một **VPC có ít nhất 2 subnet ở các AZ khác nhau**. **Mỗi subnet phải có ít nhất 8 địa chỉ IPv4 trống** để proxy co giãn.
- **Một hoặc nhiều security group** trong VPC đó, cho phép traffic client bạn mong đợi.
- Một **proxy role** — IAM role truyền vào `roleArn`. Trust policy phải cho phép service principal `elasticloadbalancing.amazonaws.com` gọi `sts:AssumeRole`, và role phải có quyền ghi log. Xem [Thiết lập ELB for Envoy](../02-set-up.md).
- Một **file cấu hình Envoy** (bootstrap YAML). Xem [Envoy configuration](../05-envoy-configuration/01-envoy-configuration-overview.md).

Các tùy chọn sau cần thêm tài nguyên:
- **Bảo vệ bằng AWS WAF:** tạo web ACL trước. Xem [AWS WAF](../07-aws-waf.md).
- **Mã hóa cấu hình bằng key riêng:** tạo customer managed key trong AWS KMS trước. Xem [Mã hóa bằng customer managed key](06-proxy-encryption.md).
- **Terminate TLS bằng ACM:** request hoặc import certificate trước. Xem [TLS với ACM](../06-tls-acm-certificate.md).

### Quyền của proxy role

Trust policy phải cho phép ELB for Envoy assume role:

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

Tối thiểu, cấp quyền đẩy log tiến trình Envoy lên CloudWatch Logs:

```json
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
```

Thêm các quyền khác mà cấu hình Envoy cần khi filter và extension của nó gọi dịch vụ AWS.

## Input của CreateProxy

Bảng mô tả input của thao tác `CreateProxy`. Console và AWS CLI đặt cùng các input này.

| Input | Kiểu | Bắt buộc | Mô tả |
|---|---|---|---|
| `name` | String | Có | Phải **duy nhất** trong account cho Region. Ký tự hợp lệ: a-z, A-Z, 0-9, dấu gạch ngang. **1–32 ký tự**. Không bắt đầu hoặc kết thúc bằng dấu gạch ngang. |
| `type` | String | Có | Giá trị duy nhất: `envoy`. |
| `proxyVersion` | String | Có | Phiên bản phần mềm dạng major.minor (ví dụ `1.40`). |
| `roleArn` | String | Có | ARN của proxy IAM role. Cấp quyền cho code mà cấu hình Envoy chạy (filter, extension) khi gọi dịch vụ AWS. |
| `configuration` | Object | Có | Chứa `configurationFile` và `configurationArchive` (tùy chọn). |
| `configuration.configurationFile` | Blob (YAML) | Có | File cấu hình Envoy (bootstrap YAML). |
| `configuration.configurationArchive` | Blob (ZIP) | Không | File ZIP chứa các file mà file cấu hình tham chiếu. Bỏ qua nếu không có file ngoài. |
| `networkConfiguration.ipConfiguration.ipAddressingConfiguration.ipv4Addressability` | String | Có | `off`, `internet-facing` hoặc `internal`. |
| `networkConfiguration.ipConfiguration.ipAddressingConfiguration.ipv6Addressability` | String | Có | `off`, `internet-facing` hoặc `internal`. |
| `networkConfiguration.vpcConfiguration.subnets` | List | Có | Mỗi phần tử là một `subnetId`. Ít nhất một. |
| `networkConfiguration.vpcConfiguration.securityGroups` | List | Có | Mỗi phần tử là một `securityGroupId`. Ít nhất một. |
| `attributes` | List | Không | Các proxy attribute dạng key-value. Attribute không đặt dùng mặc định; đổi được sau khi tạo. Xem [Proxy attribute](05-proxy-attributes.md). |
| `customerKmsKeyArn` | String | Không | ARN của customer managed KMS key để mã hóa cấu hình. Không đặt → dùng **AWS owned key** mặc định. Xem [Mã hóa](06-proxy-encryption.md). |
| `tags` | Map | Không | Các cặp key-value. Tag key 1–128 ký tự; tag value 0–256 ký tự. Xem [Tag proxy](07-tag-proxy.md). |
| `clientToken` | String | Không | Định danh duy nhất, phân biệt hoa thường, giúp request tạo **idempotent**. |

> **Lưu ý:**
> - **Không** được đặt `off` cho cả `ipv4Addressability` và `ipv6Addressability`, và **không** được trộn `internal` với `internet-facing` giữa hai loại. Ít nhất một loại phải bật, và cả hai phải dùng cùng scheme. Xem [Proxy hoạt động như thế nào](02-how-proxies-work.md).
> - Giới hạn kích thước file cấu hình và archive: xem [Giới hạn cấu hình Envoy](../05-envoy-configuration/04-envoy-limits.md).

## Tạo proxy

Tạo bằng Console, AWS CLI hoặc CloudFormation.

### Cách 1: Console

Wizard gồm 3 bước và một trang review.

**Mở wizard:**
1. Mở ELB for Envoy console.
2. Trong thanh điều hướng, chọn **Proxies**.
3. Chọn **Create proxy**.

**Cài đặt cơ bản (Step 1: Create proxy):**
1. **Name**: nhập tên. **Không đổi được sau khi tạo.**
2. (Tùy chọn) **Tags**: chọn **Add new tag**, nhập **Key** và **Value** cho từng tag.
3. **IP addresses**: chọn một tùy chọn **IPv4 addressing** và một tùy chọn **IPv6 addressing** — mỗi cái là **Internet-facing**, **Internal** hoặc **Off**.
4. **Network mapping**: chọn **VPC**, chọn ít nhất 2 AZ, và chọn **Subnet** cho mỗi zone.
5. **Security groups**: chọn một hoặc nhiều.
6. **Identity and Access Management (IAM) role**: chọn proxy role. Chỉ chọn được role **tin tưởng** `elasticloadbalancing.amazonaws.com`.
7. Chọn **Next**.

> - Ở **Proxy type and version control**, **Type** là **Envoy** và **Version** hiển thị phiên bản được hỗ trợ — cả hai **chỉ đọc**.
> - Để đặt hành vi phụ ngay khi tạo, mở **Attributes** và đổi **WAF fail open**, **SYN cookie mode**, **Deletion protection** hoặc **Envoy log level**. Attribute không đổi dùng mặc định. Xem [Proxy attribute](05-proxy-attributes.md).
> - Để gắn ACM certificate, chọn chúng ở **Certificates** trong bước này. Xem [TLS với ACM](../06-tls-acm-certificate.md).

**Cung cấp cấu hình (Step 2: Configure proxy):**
1. Ở **Proxy configuration**, chọn **Source**: **Select S3 bucket**, **Enter manually**, **Upload local file**, hoặc **Reuse from existing proxy**.
2. Cung cấp YAML cấu hình Envoy theo nguồn đã chọn.
3. (Tùy chọn) Ở **Advanced configurations**, mục **Proxy configuration archive**, upload file `.zip` chứa các file mà cấu hình tham chiếu.
4. Chọn **Next**.

> Ở **Advanced configurations** có thể chọn **Encryption type**. Muốn dùng key riêng, chọn tùy chọn customer managed key và chọn **AWS KMS key**. Key policy phải tin tưởng `elasticloadbalancing.amazonaws.com`. Xem [Mã hóa](06-proxy-encryption.md).

**Thêm tích hợp dịch vụ (Step 3: Add service integrations):**
1. Ở **AWS Web Application Firewall (WAF)**, chọn **Apply application layer security protections** để gắn web ACL.
2. Ở **Web ACL**, chọn một web ACL có sẵn.
3. Chọn **Next**.

> Tích hợp dịch vụ là **tùy chọn**; có thể thêm/đổi WAF sau. Xem [AWS WAF](../07-aws-waf.md).

**Review và tạo:**
1. Xem lại **Step 1**, **Step 2** và **Step 3**.
2. Muốn đổi, chọn **Edit** ở bước đó.
3. Chọn **Create proxy**.

Proxy bắt đầu ở trạng thái `create-in-progress`, chuyển sang `active` khi khởi tạo xong.

### Cách 2: AWS CLI

1. Tạo proxy bằng `create-proxy`. Cài đặt đặt trong `--cli-input-json`; nội dung cấu hình đặt trong `--configuration`.

   ```bash
   aws elb-proxy create-proxy \
     --cli-input-json '{
       "name": "my-proxy",
       "type": "envoy",
       "proxyVersion": "1.40",
       "roleArn": "arn:aws:iam::<account-id>:role/<proxy-role-name>",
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
     --configuration configurationFile={configurationBytes@=file:///tmp/config.yaml},configurationArchive={configurationBytes@=fileb:///tmp/archive.zip}
   ```

   Thay `<account-id>`, `<proxy-role-name>`, `<subnet-id-1>`, `<subnet-id-2>`, `<security-group-id>`, đường dẫn `/tmp/config.yaml` và `/tmp/archive.zip` bằng giá trị của bạn.

   > - `configurationArchive` là **tùy chọn**. Không có file ngoài thì bỏ phần `configurationArchive={...}`.
   > - Với **AWS CLI v2**, thêm `--cli-binary-format raw-in-base64-out` để truyền byte thô.

2. (Tùy chọn) Gắn web ACL khi tạo bằng attribute `waf.web_acl_arn`:

   ```bash
     --attributes key=waf.web_acl_arn,value=<web-acl-arn>
   ```

   Xem [AWS WAF](../07-aws-waf.md).

3. (Tùy chọn) Mã hóa bằng key riêng: thêm `"customerKmsKeyArn": "<kms-key-arn>"` vào object `--cli-input-json`. Xem [Mã hóa](06-proxy-encryption.md).

### Cách 3: CloudFormation

Resource type: [`AWS::ElasticLoadBalancingProxy::Proxy`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/).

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
          # Your Envoy configuration
      IpAddressingConfiguration:
        Ipv4Addressability: internet-facing
        Ipv6Addressability: "off"
      Subnets:
        - subnet-0123456789abcdef0
        - subnet-0fedcba9876543210
      SecurityGroups:
        - sg-0123456789abcdef0
```

Thay: `Name`; `RoleArn` (từ phần Thiết lập); `Subnets` (ít nhất 2, ở các AZ khác nhau); `SecurityGroups` (một hoặc nhiều trong VPC); `ConfigurationBytes` (cấu hình Envoy).

> **Lưu ý:** Thay đổi `IpAddressingConfiguration` sau khi tạo sẽ **thay thế (replace) proxy**.

## Kiểm tra proxy đã active

Xác nhận khởi tạo xong trước khi gửi traffic.

1. Chạy:

   ```bash
   aws elb-proxy get-proxy --proxy-identifier <proxy-arn>
   ```

   Proxy ARN có dạng `arn:aws:elasticloadbalancing:<region>:<account-id>:proxy/...`.

2. Lặp lại cho tới khi `status` là `active`. Response còn có `dnsName` — client dùng DNS name này.

Trên Console: proxy xuất hiện ở trang **Proxies**; trạng thái chuyển từ `create-in-progress` sang `active`.

## Dọn dẹp

Để xóa proxy, xem [Xóa proxy](08-delete-proxy.md).
