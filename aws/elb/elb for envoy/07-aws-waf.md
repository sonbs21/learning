# Bảo vệ proxy bằng AWS WAF

> Nguồn: [Protect a proxy with AWS WAF](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/waf.html)

ELB for Envoy có thể kiểm tra traffic đi qua proxy bằng **AWS WAF web ACL**. Bạn **mang web ACL của mình** và gắn vào proxy. ELB for Envoy **không bao giờ tạo, sở hữu hay xóa** web ACL thay bạn.

Gắn web ACL là **tùy chọn** — proxy chạy không có web ACL cho tới khi bạn gắn. Trên Console, gắn/đổi web ACL ở bước **Add service integrations** của wizard tạo proxy, hoặc sau đó ở tab **Integrations** của proxy. Chương này trình bày vòng đời liên kết, cách kiểm tra hoạt động và các attribute điều khiển nó.

**Nội dung:**
- [Chạy proxy không có web ACL](#chạy-proxy-không-có-web-acl)
- [Gắn web ACL khi tạo proxy](#gắn-web-acl-khi-tạo-proxy)
- [Gắn hoặc đổi web ACL sau khi tạo](#gắn-hoặc-đổi-web-acl-sau-khi-tạo)
- [Xem web ACL của proxy](#xem-web-acl-của-proxy)
- [Liệt kê các proxy dùng một web ACL](#liệt-kê-các-proxy-dùng-một-web-acl)
- [Gỡ web ACL khỏi proxy](#gỡ-web-acl-khỏi-proxy)
- [Cho traffic qua khi AWS WAF không khả dụng](#cho-traffic-qua-khi-aws-waf-không-khả-dụng)
- [Cách AWS WAF kiểm tra traffic](#cách-aws-waf-kiểm-tra-traffic)
- [Giới hạn kiểm tra của AWS WAF](#giới-hạn-kiểm-tra-của-aws-waf)
- [Bảng attribute AWS WAF](#bảng-attribute-aws-waf)

## Chạy proxy không có web ACL

- Proxy không có web ACL chuyển sang `active` khi hạ tầng khởi tạo xong. AWS WAF **không ảnh hưởng** tới trạng thái.
- Để xác nhận proxy không có web ACL, đọc attribute và kiểm tra `waf.web_acl_arn` **rỗng**:

```bash
aws elb-proxy get-proxy-attributes --proxy-identifier <proxy-arn>
```

```json
{
    "attributes": [
        {
            "key": "waf.web_acl_arn",
            "value": ""
        },
        {
            "key": "waf.fail_open.enabled",
            "value": "false",
            "defaultValue": "false"
        },
        {
            "key": "deletion_protection.enabled",
            "value": "false",
            "defaultValue": "false"
        },
        ...
    ]
}
```

Response liệt kê mọi proxy attribute, **không theo thứ tự cố định**. Các ví dụ trong trang này chỉ hiển thị attribute AWS WAF.

## Gắn web ACL khi tạo proxy

- Để bảo vệ proxy ngay từ đầu, truyền ARN web ACL qua attribute **`waf.web_acl_arn`** khi tạo. ELB for Envoy gắn web ACL **đồng bộ** bằng credential của bạn.
- Bạn phải có quyền **`wafv2:AssociateWebACL`** trên web ACL.

### Console
1. Trong wizard tạo proxy, tới bước **Add service integrations**. Quy trình đầy đủ: xem [Tạo proxy](04-proxies/03-create-proxy.md).
2. Ở **AWS WAF**, chọn **Apply application layer security protections**.
3. Ở **Web ACL**, chọn web ACL.
4. Chọn **Next**, xem lại và chọn **Create proxy**.

### AWS CLI
Thêm tùy chọn `--attributes` vào lệnh `create-proxy`:

```bash
  --attributes key=waf.web_acl_arn,value=<web-acl-arn>
```

Lệnh `create-proxy` **thất bại ngay** nếu ARN không hợp lệ, web ACL không tồn tại trong Region, hoặc bạn thiếu quyền.

### CloudFormation
Đặt attribute `waf.web_acl_arn` trên resource `AWS::ElasticLoadBalancingProxy::Proxy`:

```yaml
Properties:
  Attributes:
    - Key: waf.web_acl_arn
      Value: arn:aws:wafv2:us-east-1:123456789012:regional/webacl/my-acl/abc-123
```

## Gắn hoặc đổi web ACL sau khi tạo

Gắn web ACL bằng lệnh **`associate-web-acl` của AWS WAF**, truyền ARN của proxy. ELB for Envoy cập nhật `waf.web_acl_arn` thành ARN mới. Cách này hoạt động dù proxy đang không có web ACL hay đã có — liên kết cũ được **thay thế nguyên tử (atomic)**.

### Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Proxies**.
3. Chọn tên proxy để mở trang chi tiết.
4. Chọn tab **Integrations**.
5. Chọn **Associate a WAF resource**.
6. Ở **Web ACL**, chọn web ACL rồi chọn **Confirm**. **Mỗi proxy chỉ có một web ACL**; gắn cái mới sẽ thay cái hiện tại.

### AWS CLI

```bash
aws wafv2 associate-web-acl \
  --web-acl-arn arn:aws:wafv2:us-east-1:<account-id>:regional/webacl/my-new-acl/abc-123 \
  --resource-arn <proxy-arn> \
  --region us-east-1
```

Lời gọi trả về response rỗng khi thành công. Sau đó `get-proxy-attributes` hiển thị web ACL mới:

```json
{
    "key": "waf.web_acl_arn",
    "value": "arn:aws:wafv2:us-east-1:<account-id>:regional/webacl/my-new-acl/abc-123"
}
```

- Gắn lại web ACL **đang được gắn** → thành công và không thay đổi gì.
- Web ACL không tồn tại → thất bại với **`WAFNonexistentItemException`**, liên kết hiện tại **được giữ nguyên**.

Web ACL **luôn là của bạn**. ELB for Envoy chỉ ghi nhận liên kết, không bao giờ sửa hay xóa nó.

### CloudFormation
Attribute `waf.web_acl_arn` **không đổi được bằng update stack**. Để đổi web ACL sau khi tạo, dùng Console hoặc lệnh `associate-web-acl` của AWS WAF, rồi đồng bộ lại template.

## Xem web ACL của proxy

### Console
1. Mở Amazon EC2 console, chọn **Proxies**.
2. Chọn tên proxy để mở trang chi tiết.
3. Chọn tab **Integrations**. Trường **AWS WAF web ACL** hiển thị web ACL đang gắn; để trống nếu không có.

### AWS CLI
Từ phía proxy: đọc attribute và tìm `waf.web_acl_arn` (rỗng = không có web ACL):

```bash
aws elb-proxy get-proxy-attributes --proxy-identifier <proxy-arn>
```

Từ phía AWS WAF: dùng `get-web-acl-for-resource`:

```bash
aws wafv2 get-web-acl-for-resource \
  --resource-arn <proxy-arn> \
  --region us-east-1
```

```json
{
    "WebACL": {
        "Name": "my-acl",
        "Id": "abc-123",
        "ARN": "arn:aws:wafv2:us-east-1:<account-id>:regional/webacl/my-acl/abc-123",
        "DefaultAction": {
            "Allow": {}
        },
        "Rules": [ ... ],
        ...
    }
}
```

Khi không có web ACL, response **không có trường `WebACL`**.

## Liệt kê các proxy dùng một web ACL

Liệt kê từ phía AWS WAF bằng `list-resources-for-web-acl`:

```bash
aws wafv2 list-resources-for-web-acl \
  --web-acl-arn <web-acl-arn> \
  --resource-type ELB_PROXY \
  --region us-east-1
```

```json
{
    "ResourceArns": [
        "arn:aws:elasticloadbalancing:us-east-1:<account-id>:proxy/my-proxy:03cb30ca67c0385a"
    ]
}
```

> Resource type của proxy là **`ELB_PROXY`**. Nếu **không** truyền `--resource-type`, AWS WAF chỉ liệt kê **Application Load Balancer**, nên proxy sẽ không xuất hiện.

## Gỡ web ACL khỏi proxy

**Console của proxy không có thao tác gỡ web ACL.** Gỡ liên kết từ **AWS WAF console**, hoặc bằng lệnh `disassociate-web-acl`. ELB for Envoy xóa giá trị `waf.web_acl_arn`; web ACL của bạn không bị ảnh hưởng.

```bash
aws wafv2 disassociate-web-acl \
  --resource-arn <proxy-arn> \
  --region us-east-1
```

Lời gọi trả về response rỗng khi thành công, và `waf.web_acl_arn` rỗng trở lại. Gọi `disassociate-web-acl` trên proxy không có web ACL cũng thành công.

- **Xóa proxy không ảnh hưởng web ACL** — ELB for Envoy chỉ gỡ liên kết, web ACL vẫn còn trong account.
- **Chiều ngược lại bị chặn:** khi web ACL đang gắn với proxy, AWS WAF **từ chối xóa** web ACL (`WAFAssociatedItemException`). Phải gỡ khỏi proxy trước.

## Cho traffic qua khi AWS WAF không khả dụng

Mặc định, proxy **chặn request** khi AWS WAF không khả dụng. Để cho traffic đi qua, đặt attribute **`waf.fail_open.enabled`** là `true`.

> **Lưu ý:** Khi bật fail open, request sẽ **đi qua mà không được kiểm tra** nếu AWS WAF không khả dụng.

### Console
1. Mở Amazon EC2 console, chọn **Proxies**.
2. Chọn proxy, rồi chọn **Edit attributes**.
3. Bật **WAF fail open**.
4. Chọn **Save changes**.

### AWS CLI

```bash
aws elb-proxy update-proxy-attributes \
  --proxy-identifier <proxy-arn> \
  --attributes key=waf.fail_open.enabled,value=true
```

## Cách AWS WAF kiểm tra traffic

Khi gắn web ACL, ELB for Envoy thực hiện kiểm tra AWS WAF **ngay trong Envoy data plane** của bạn. Bạn **không cần sửa cấu hình**. ELB for Envoy làm các thay đổi sau:

- Chèn **AWS WAF filter** vào chuỗi `http_filters` của **mọi** `HttpConnectionManager`, **ngay trước router filter cuối cùng**. Filter kiểm tra request **sau khi các HTTP filter của bạn chạy**. Áp dụng cho cả connection manager trong bootstrap và connection manager nhận qua xDS.
- Thêm một **cluster cho AWS WAF data plane** vào static resources.
- Đặt **TLS inspector** listener filter, có bật **fingerprint JA3 và JA4**, ở đầu filter chain của mọi listener. Nếu cấu hình đã có TLS inspector, ELB for Envoy thay bằng bản có fingerprinting. ELB for Envoy gửi fingerprint JA3/JA4 kèm mỗi request kiểm tra, nên rule trong web ACL có thể dùng chúng làm **match key** và **aggregation key**.

Với mỗi HTTP request, filter gửi **request header** và tối đa **64 KB đầu tiên của request body** tới AWS WAF để đánh giá, rồi thực thi quyết định **allow** hoặc **block**. Nếu AWS WAF không khả dụng, proxy **mặc định chặn** request — xem [mục trên](#cho-traffic-qua-khi-aws-waf-không-khả-dụng).

Khi không có web ACL, filter **không hoạt động** và không thêm bước kiểm tra nào vào traffic.

## Giới hạn kiểm tra của AWS WAF

- Kiểm tra AWS WAF chỉ áp dụng cho traffic **HTTP và HTTPS** được xử lý bởi `HttpConnectionManager`. Traffic qua network filter khác (ví dụ `tcp_proxy` thuần) **không được kiểm tra**.
- Traffic **HTTP/3 (QUIC)** **không dùng được** fingerprint JA3/JA4 với AWS WAF — TLS inspector chỉ thấy kết nối TCP.
- Kiểm tra request body giới hạn ở **64 KB đầu tiên**.

## Bảng attribute AWS WAF

Cách xem và đổi attribute: xem [Proxy attribute](04-proxies/05-proxy-attributes.md).

| Attribute | Mặc định | Mô tả |
|---|---|---|
| `waf.web_acl_arn` | `""` | ARN của web ACL đang gắn. Rỗng = không có web ACL. Đặt khi tạo, hoặc đổi bằng lệnh AWS WAF `associate-web-acl` / `disassociate-web-acl`, **không** bằng `update-proxy-attributes`. |
| `waf.fail_open.enabled` | `false` | Cho traffic qua khi AWS WAF không khả dụng. Đổi bằng `update-proxy-attributes`. |
