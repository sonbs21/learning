# Proxy attribute

> Nguồn: [Proxy attributes](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/proxy-attributes.html)

**Proxy attribute** là các cài đặt key-value cho **hành vi phụ** của proxy. Hành vi cốt lõi (mạng, cấu hình Envoy) được đặt dưới dạng thuộc tính của resource; còn attribute dành cho tính năng tùy chọn và tham số tinh chỉnh.

Mỗi attribute có **giá trị mặc định**, áp dụng nếu bạn không ghi đè.
- Đặt khi tạo: tham số `--attributes` của `aws elb-proxy create-proxy`.
- Xem: `aws elb-proxy get-proxy-attributes`.
- Đổi: `aws elb-proxy update-proxy-attributes`.

## Bảng attribute

| Attribute key | Mô tả | Mặc định | Đổi được sau khi tạo? | Giá trị hợp lệ |
|---|---|---|---|---|
| `waf.web_acl_arn` | ARN của AWS WAF web ACL gắn với proxy. Rỗng = không có web ACL. | `""` (rỗng) | Có, nhưng **chỉ qua AWS WAF** (`aws wafv2 associate-web-acl` và `aws wafv2 disassociate-web-acl`), **không** qua `update-proxy-attributes`. | ARN của regional AWS WAF web ACL, hoặc rỗng. |
| `waf.fail_open.enabled` | Có cho traffic đi qua khi AWS WAF không khả dụng không. `false` → request bị **chặn** khi WAF không khả dụng. | `false` | Có, qua `update-proxy-attributes`. | `true` hoặc `false`. |
| `envoy.log_level` | Mức log của tiến trình Envoy. | `warn` | Có, qua `update-proxy-attributes`. | `off`, `critical`, `error`, `warning` (alias `warn`), `info`, `debug`, `trace`. |
| `envoy.component_log_level` | Ghi đè mức log theo từng component, dạng các cặp `component:level` phân tách bằng dấu phẩy (ví dụ `http:debug,router:debug`). | (rỗng) | Có, qua `update-proxy-attributes`. | Các cặp `component:level`; level như `envoy.log_level`. |
| `ddos_protection.syn_cookie.mode` | Cách proxy áp dụng **SYN cookie** để chống **SYN flood**. Tên trên Console: *SYN cookie mode*. | `reactive` | Có. | `reactive` (chỉ bật khi phát hiện SYN flood), `continuous` (luôn bật), `off`. |
| `deletion_protection.enabled` | **Chống xóa nhầm**. Nếu bật, phải tắt trước khi xóa proxy. Tên trên Console: *Deletion protection*. | `false` | Có. | `true`, `false`. |

## Xem và thay đổi attribute

Để xem, đọc danh sách attribute. Để đổi attribute có thể thay đổi, đặt giá trị mới. Thay đổi `waf.web_acl_arn` được thực hiện qua AWS WAF, không qua `update-proxy-attributes` — xem [AWS WAF](../07-aws-waf.md).

### Console
1. Mở ELB for Envoy console.
2. Trong thanh điều hướng, chọn **Proxies**.
3. Chọn proxy.
4. Chọn **Edit attributes**.
5. Đổi các giá trị cần cập nhật.
6. Chọn **Save changes**.

### AWS CLI

Xem mọi attribute:

```bash
aws elb-proxy get-proxy-attributes \
  --proxy-identifier <proxy-arn>
```

Response liệt kê từng attribute với giá trị hiện tại và mặc định, ví dụ:

```json
{
    "attributes": [
        {
            "value": "",
            "key": "waf.web_acl_arn"
        },
        {
            "defaultValue": "false",
            "value": "false",
            "key": "waf.fail_open.enabled"
        },
        {
            "defaultValue": "false",
            "value": "false",
            "key": "deletion_protection.enabled"
        }
    ]
}
```

Đổi một hoặc nhiều attribute (attribute không chỉ định giữ nguyên):

```bash
aws elb-proxy update-proxy-attributes \
  --proxy-identifier <proxy-arn> \
  --attributes key=envoy.log_level,value=debug
```

Response trả về các attribute sau khi cập nhật.

### CloudFormation

Đặt attribute trên resource rồi update stack. `Attributes` là danh sách các cặp `Key`/`Value`. Resource đầy đủ: xem [Tạo proxy](03-create-proxy.md).

```yaml
Properties:
  Attributes:
    - Key: deletion_protection.enabled
      Value: "true"
```

> Hai attribute `waf.*` được đặt **khi tạo** và **không đổi được bằng update stack**. Xem [Gắn web ACL khi tạo proxy](../07-aws-waf.md#gắn-web-acl-khi-tạo-proxy).
