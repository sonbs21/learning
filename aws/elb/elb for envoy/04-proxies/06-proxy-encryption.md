# Mã hóa cấu hình proxy bằng customer managed key

> Nguồn: [Encrypt a proxy configuration with a customer managed key](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/proxy-encryption.html)

ELB for Envoy **luôn mã hóa** file cấu hình và configuration archive khi lưu trữ (at rest). Có hai lựa chọn key:

- **AWS owned key** (mặc định) — không cần thiết lập; bạn **không xem, quản lý hay kiểm toán** được key này.
- **Customer managed key** — key trong **AWS KMS** do bạn tạo và sở hữu. **Key policy** của bạn kiểm soát quyền truy cập, và việc sử dụng key **kiểm toán được qua AWS CloudTrail**.

> **Metadata** của proxy (tên, tag, attribute) **không** được mã hóa bằng customer managed key.

## Cơ chế mã hóa bằng customer managed key

ELB for Envoy dùng **envelope encryption**. Với mỗi phiên bản cấu hình:
1. Gọi `GenerateDataKey` trên key của bạn.
2. Mã hóa cấu hình bằng **data key** được trả về.
3. Lưu cấu hình đã mã hóa cùng **data key đã mã hóa**.

Để đọc, ELB for Envoy gọi `Decrypt` trên key của bạn để giải mã data key.

Các lời gọi KMS diễn ra theo hai cách:
- **Bằng thông tin đăng nhập của bạn**, qua *forward access sessions*, khi gọi `CreateProxy`, `UpdateProxyConfiguration` hoặc `GetProxyConfigurationContents`.
- **Dưới danh nghĩa service principal `elasticloadbalancing.amazonaws.com`**, để gửi cấu hình tới các node của proxy.

Mọi lời gọi đều dùng **encryption context** ràng buộc data key với **một proxy duy nhất**:
- Key: `aws:elasticloadbalancing:proxy-arn`
- Value: ARN của proxy

→ Data key của proxy này **không giải mã được** cấu hình của proxy khác.

ELB for Envoy **không tạo grant** trên key, **không yêu cầu role do khách hàng cung cấp**, và **không cache data key**.

## Yêu cầu về key

Key phải thỏa mãn **tất cả**:
- **Symmetric key** (key spec `SYMMETRIC_DEFAULT`, key usage `ENCRYPT_DECRYPT`).
- **Đang bật (enabled)**.
- **Cùng AWS account và Region** với proxy. **Không hỗ trợ multi-Region key.**

Phải chỉ định **ARN đầy đủ** của key. **Không chấp nhận** key ID hoặc alias.

Khi request đặt key, hoặc khi cập nhật giữ nguyên key hiện tại, ELB for Envoy gọi `DescribeKey` và `Decrypt` với `DryRun` để kiểm tra key và key policy. Nếu một trong hai thất bại, request thất bại. Xem [Lỗi](#lỗi).

## Key policy

Key policy phải cho phép **hai principal**:
- **Role gọi ELB for Envoy API** — cần `kms:DescribeKey`, `kms:GenerateDataKey`, `kms:Decrypt`.
- **Service principal `elasticloadbalancing.amazonaws.com`** — giải mã cấu hình để gửi tới các node.

Ví dụ:

```json
{
  "Version": "2012-10-17",
  "Id": "elb-for-envoy-proxy-configuration-key-policy",
  "Statement": [
    {
      "Sid": "EnableKeyAdministration",
      "Effect": "Allow",
      "Principal": { "AWS": "arn:aws:iam::123456789012:root" },
      "Action": "kms:*",
      "Resource": "*"
    },
    {
      "Sid": "AllowElbForEnvoyToDescribeKey",
      "Effect": "Allow",
      "Principal": { "AWS": "arn:aws:iam::123456789012:role/ProxyAdminRole" },
      "Action": "kms:DescribeKey",
      "Resource": "*",
      "Condition": {
        "StringEquals": {
          "kms:ViaService": "elasticloadbalancing.us-east-1.amazonaws.com",
          "kms:CallerAccount": "123456789012"
        }
      }
    },
    {
      "Sid": "AllowElbForEnvoyToEncryptAndDecryptProxyConfiguration",
      "Effect": "Allow",
      "Principal": { "AWS": "arn:aws:iam::123456789012:role/ProxyAdminRole" },
      "Action": ["kms:GenerateDataKey", "kms:Decrypt"],
      "Resource": "*",
      "Condition": {
        "StringEquals": {
          "kms:ViaService": "elasticloadbalancing.us-east-1.amazonaws.com",
          "kms:CallerAccount": "123456789012"
        },
        "StringLike": {
          "kms:EncryptionContext:aws:elasticloadbalancing:proxy-arn": "arn:aws:elasticloadbalancing:us-east-1:123456789012:proxy/*"
        }
      }
    },
    {
      "Sid": "AllowElbForEnvoyToDecryptForProxyNodes",
      "Effect": "Allow",
      "Principal": { "Service": "elasticloadbalancing.amazonaws.com" },
      "Action": "kms:Decrypt",
      "Resource": "*",
      "Condition": {
        "StringEquals": { "aws:SourceAccount": "123456789012" },
        "ArnLike": { "aws:SourceArn": "arn:aws:elasticloadbalancing:us-east-1:123456789012:proxy/*" },
        "StringLike": {
          "kms:EncryptionContext:aws:elasticloadbalancing:proxy-arn": "arn:aws:elasticloadbalancing:us-east-1:123456789012:proxy/*"
        }
      }
    }
  ]
}
```

Thay `123456789012` bằng account ID, `us-east-1` bằng Region của proxy, `ProxyAdminRole` bằng role gọi ELB for Envoy API.

Mục đích từng statement:
- **`EnableKeyAdministration`** — toàn quyền cho account của bạn. Hãy thu hẹp cho các quản trị viên key theo quy trình của bạn.
- **`AllowElbForEnvoyToDescribeKey`** — kiểm tra key khi request chỉ định key.
- **`AllowElbForEnvoyToEncryptAndDecryptProxyConfiguration`** — tạo data key, chạy `DryRun`, mã hóa lại khi đổi key, và trả cấu hình cho `GetProxyConfigurationContents`.
- **`AllowElbForEnvoyToDecryptForProxyNodes`** — giải mã data key để gửi cấu hình tới các node.

## Thu hẹp quyền truy cập key

Các điều kiện dùng trong ví dụ:
- **`kms:ViaService`** (`elasticloadbalancing.<region>.amazonaws.com`) — chỉ cho phép lời gọi bằng credential đi qua ELB for Envoy.
- **Encryption context `aws:elasticloadbalancing:proxy-arn`** — được đặt trên mọi `GenerateDataKey` và `Decrypt`; dùng để giới hạn cho tất cả hoặc một số proxy cụ thể.
- **`aws:SourceArn` và `aws:SourceAccount`** trên lời gọi của service principal — chống vấn đề [confused deputy](https://docs.aws.amazon.com/IAM/latest/UserGuide/confused-deputy.html).

Để giới hạn cho **một proxy**, thay mọi `proxy/*` trong key policy bằng (thay `my-proxy` bằng tên proxy):

```json
"arn:aws:elasticloadbalancing:us-east-1:123456789012:proxy/my-proxy/*"
```

Các điều kiện này áp dụng cho statement trong key policy. Nếu bạn cấp quyền qua **IAM policy**, hãy thêm cùng các điều kiện `kms:ViaService` và encryption context vào đó.

## Tạo customer managed key

### Console
1. Mở [AWS KMS console](https://console.aws.amazon.com/kms/home).
2. Chọn **Create key**.
3. **Key type**: chọn **Symmetric**.
4. **Key usage**: chọn **Encrypt and decrypt**.
5. Nhập alias, ví dụ `my-proxy-key`.
6. Ở trang key policy, thay policy bằng policy trong mục [Key policy](#key-policy).
7. Hoàn tất tạo key và ghi lại **key ARN**.

### AWS CLI
1. Lưu key policy thành `key-policy.json`.
2. Tạo key:

   ```bash
   aws kms create-key \
       --key-spec SYMMETRIC_DEFAULT \
       --key-usage ENCRYPT_DECRYPT \
       --policy file://key-policy.json
   ```

3. Ghi lại key ARN trong trường `KeyMetadata.Arn` của output.

### CloudFormation
Dùng [`AWS::KMS::Key`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-kms-key.html). Đặt `KeySpec` là `SYMMETRIC_DEFAULT`, `KeyUsage` là `ENCRYPT_DECRYPT`, và `KeyPolicy` là key policy.

```yaml
Resources:
  ProxyKey:
    Type: AWS::KMS::Key
    Properties:
      KeySpec: SYMMETRIC_DEFAULT
      KeyUsage: ENCRYPT_DECRYPT
      KeyPolicy: # xem key policy ở trên
```

## Tạo proxy với customer managed key

### Console
1. Bắt đầu tạo proxy như trong [Tạo proxy](03-create-proxy.md).
2. Ở bước **Configure proxy**, mở **Advanced configurations**.
3. **Encryption type**: chọn **Server-side encryption with customer-managed key from AWS Key Management Service**.
4. **AWS KMS key**: chọn key của bạn.
5. Hoàn tất các bước còn lại và chọn **Create proxy**.

### AWS CLI
Đặt `customerKmsKeyArn` trong `--cli-input-json` (bắt buộc ARN đầy đủ):

```bash
aws elb-proxy create-proxy \
  --cli-input-json '{
    "name": "my-proxy",
    "type": "envoy",
    "proxyVersion": "1.40",
    "roleArn": "arn:aws:iam::<account-id>:role/<proxy-role-name>",
    "customerKmsKeyArn": "arn:aws:kms:<region>:<account-id>:key/<key-id>",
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

Thay `<account-id>`, `<proxy-role-name>`, `<region>` và `<key-id>` (lấy từ key ARN), `<subnet-id-1>`, `<subnet-id-2>`, `<security-group-id>`, đường dẫn `/tmp/config.yaml` và `/tmp/archive.zip`. Các input khác: xem [Tạo proxy](03-create-proxy.md).

> `configurationArchive` là tùy chọn. Với CLI v2, thêm `--cli-binary-format raw-in-base64-out`.

- Khi có `customerKmsKeyArn`, ELB for Envoy kiểm tra key, tạo data key theo encryption context của proxy, rồi mã hóa cấu hình. Proxy ở `create-in-progress` cho tới khi chạy, rồi chuyển `active`.
- Muốn dùng AWS owned key → **bỏ** `customerKmsKeyArn`.
- `CreateProxy` và `GetProxy` trả về `customerKmsKeyArn`.

### CloudFormation
Đặt `CustomerKmsKeyArn` (ARN đầy đủ) trên resource proxy trong [Tạo proxy](03-create-proxy.md):

```yaml
Properties:
  CustomerKmsKeyArn: arn:aws:kms:us-east-1:123456789012:key/1234abcd-12ab-34cd-56ef-1234567890ab
```

## Kiểm tra key mà proxy đang dùng

### Console
1. Mở Amazon EC2 console, chọn **Proxies** ở thanh điều hướng.
2. Chọn tên proxy.
3. Ở trang chi tiết, xem **Encryption type**. Proxy dùng key của bạn hiển thị **Server-side encryption with customer-managed key** và ARN của key.

### AWS CLI
Chạy `get-proxy`; nếu dùng customer managed key, output có `customerKmsKeyArn`:

```bash
aws elb-proxy get-proxy --proxy-identifier <proxy-arn>
```

`get-proxy-configuration-contents` cũng trả về `customerKmsKeyArn`:

```bash
aws elb-proxy get-proxy-configuration-contents \
    --proxy-identifier <proxy-arn> \
    --include-config-file
```

Proxy dùng AWS owned key sẽ **không có** trường `customerKmsKeyArn`. (Việc xem là thao tác đọc nên không có cách làm bằng CloudFormation.)

## Đổi hoặc gỡ key

Bạn có thể đặt key cho proxy hiện có, **xoay (rotate)** sang key khác, hoặc chuyển về AWS owned key.

### Console
1. Trong Amazon EC2 console, chọn **Proxies**, rồi chọn tên proxy.
2. Chọn **Edit configuration**.
3. Ở **Encryption type**, làm một trong hai:
   - **Đặt hoặc xoay key:** chọn **Server-side encryption with customer-managed key from AWS Key Management Service**, rồi chọn key ở **AWS KMS key**.
   - **Chuyển về AWS owned key:** chọn **Server-side encryption with Amazon-managed key**.
4. Chọn **Save changes**.

### AWS CLI
`UpdateProxyConfiguration` điều khiển key qua `customerKmsKeyArn` và `resetCustomerKmsKeyArn`:

| Mục đích | Dùng |
|---|---|
| Giữ key hiện tại | Bỏ cả `--customer-kms-key-arn` và `--reset-customer-kms-key-arn` |
| Đặt hoặc xoay sang customer managed key | `--customer-kms-key-arn` với ARN key mới |
| Gỡ key, dùng AWS owned key | `--reset-customer-kms-key-arn` |

- Không chỉ định key → proxy **giữ key hiện tại**.
- Nếu request **không có cấu hình mới**, ELB for Envoy **mã hóa lại cấu hình hiện tại**: nó giải mã bằng key hiện tại, nên hãy giữ key cũ **còn dùng được cho tới khi cập nhật xong**.

Đặt hoặc xoay key:

```bash
aws elb-proxy update-proxy-configuration \
    --proxy-identifier <proxy-arn> \
    --customer-kms-key-arn <key-arn>
```

Gỡ key và dùng AWS owned key:

```bash
aws elb-proxy update-proxy-configuration \
    --proxy-identifier <proxy-arn> \
    --reset-customer-kms-key-arn
```

### CloudFormation
- Đặt/xoay key: đổi `CustomerKmsKeyArn` rồi update stack.
- Chuyển về AWS owned key: **xóa** thuộc tính `CustomerKmsKeyArn` rồi update stack.

### Các phiên bản cấu hình trước

- ELB for Envoy **không mã hóa lại** các phiên bản cấu hình trước. Mỗi phiên bản vẫn được mã hóa bằng key đang dùng khi nó được tạo.
- Các phiên bản trước bị **xóa sau khoảng 4 ngày**. Nếu phiên bản trước gần nhất dùng **cùng key** với phiên bản hiện tại, nó được giữ lại để ELB for Envoy có thể **rollback**.
- Bạn **không đọc được** các phiên bản trước qua ELB for Envoy API. Nếu disable hoặc xóa key cũ, bạn **không giải mã được** các phiên bản đã mã hóa bằng key đó.

## Khi ELB for Envoy không dùng được key

Nếu bạn disable hoặc xóa key, hoặc gỡ các quyền ELB for Envoy cần:

- Trạng thái proxy chuyển thành **`action-required`**, với lý do **`CustomerKmsKeyInaccessible`**. Thông điệp nêu tên key và lỗi AWS KMS.
- **Node đang chạy vẫn phục vụ cấu hình hiện tại**, nhưng phiên bản cấu hình mới và node mới **không lấy được cấu hình**.
- Nếu key bị disable hoặc xóa: `GetProxyConfigurationContents` và các cập nhật thất bại với **`ValidationException`**. Nếu quyền của principal của bạn bị gỡ: thất bại với **`AccessDeniedException`**. Nếu chỉ quyền của **service principal** bị gỡ: các lời gọi này vẫn thành công, nhưng **node không giải mã được cấu hình mới**.

Khi quyền truy cập được khôi phục, lý do tự xóa và proxy quay lại trạng thái trước đó.

> Nếu bạn **xóa key**, cấu hình mã hóa bằng key đó **không khôi phục được**. Hãy cập nhật proxy với cấu hình mới và key khác, hoặc không dùng key.

## Lỗi

| Lỗi | Nguyên nhân | Cách khắc phục |
|---|---|---|
| `ValidationException`: key not usable | Key không tồn tại, bị disable, hoặc đang chờ xóa. | Kiểm tra key ARN và Region; đảm bảo key đang bật. |
| `ValidationException`: key not symmetric | Key là asymmetric. | Dùng key `SYMMETRIC_DEFAULT`. |
| `ValidationException`: wrong key usage | Key usage không phải encrypt and decrypt. | Tạo key với usage `ENCRYPT_DECRYPT`. |
| `ValidationException`: multi-Region key | Key là multi-Region. | Dùng key single-Region. |
| `AccessDeniedException` khi `GenerateDataKey` hoặc `Decrypt` | Key policy không cấp quyền cho bên gọi hoặc service principal. | Áp dụng key policy trong mục [Key policy](#key-policy). |
| Proxy ở `action-required` với lý do `CustomerKmsKeyInaccessible` | Key bị disable/xóa, hoặc key policy không còn cấp quyền cho role của bạn hoặc service principal. | Khôi phục key hoặc statement `AllowElbForEnvoyToDecryptForProxyNodes`. Xem [mục trên](#khi-elb-for-envoy-không-dùng-được-key). |

## Giám sát việc dùng key bằng AWS CloudTrail

Bạn có thể kiểm toán cách ELB for Envoy dùng key trong AWS CloudTrail. Xem [Logging AWS KMS API calls with AWS CloudTrail](https://docs.aws.amazon.com/kms/latest/developerguide/logging-using-cloudtrail.html).

| eventName | Khi nào | Bên gọi |
|---|---|---|
| `DescribeKey` và `Decrypt` (dryRun) | `CreateProxy` hoặc `UpdateProxyConfiguration` có đặt key, hoặc cập nhật giữ nguyên key hiện tại | Principal của bạn |
| `GenerateDataKey` | `CreateProxy`, `UpdateProxyConfiguration` | Principal của bạn |
| `Decrypt` | `GetProxyConfigurationContents` — một lần cho mỗi thành phần trả về; `UpdateProxyConfiguration` — một lần cho mỗi thành phần được giữ lại từ cấu hình hiện tại | Principal của bạn |
| `Decrypt` | Mỗi lần một node lấy cấu hình | `elasticloadbalancing.amazonaws.com`, kèm `sourceArn` và `sourceAccount` |

Trường `encryptionContext` của mỗi event được đặt là ARN của proxy:

```json
{"aws:elasticloadbalancing:proxy-arn": "arn:aws:elasticloadbalancing:us-east-1:123456789012:proxy/my-proxy/0123456789abcdef"}
```
