# Tag proxy

> Nguồn: [Tag a proxy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/tag-proxy.html)

**Tag** là cặp key-value gắn vào proxy để phân loại, ví dụ theo mục đích, chủ sở hữu hoặc môi trường. Trong ELB for Envoy, bạn có thể thêm, xóa và xem tag của proxy:
- Thêm/xóa: thao tác `TagResource` và `UntagResource`.
- Xem: thao tác `ListTagsForResource`.

**Ràng buộc của tag:**
- Tag key: **1–128 ký tự**.
- Tag value: **0–256 ký tự**.
- Tag key **không được bắt đầu bằng `aws:`**.
- Ký tự hợp lệ: chữ cái, số, khoảng trắng và `_ . : / = + - @`.
- Mỗi proxy tối đa **50 tag**.

Trước khi tag, cần có ARN của proxy.

## Thêm tag

### Console
1. Mở ELB for Envoy console.
2. Trong thanh điều hướng, chọn **Proxies**.
3. Chọn proxy để mở trang chi tiết, rồi chọn tab **Tags** (hoặc chọn proxy trong danh sách **Proxies**).
4. Chọn **Manage user tags** để mở trang **Manage user tags**.
5. Thêm tag: nhập key và value (tùy chọn).
6. Chọn **Save changes**.

### AWS CLI

```bash
aws elb-proxy tag-resource \
    --cli-input-json '{
        "resourceArn": "<proxy-arn>",
        "tags": {
            "environment": "production",
            "team": "platform"
        }
    }'
```

Thay `<proxy-arn>` bằng ARN của proxy, và thay các key/value trong `tags`.

### CloudFormation
Đặt tag trên resource `AWS::ElasticLoadBalancingProxy::Proxy` rồi update stack. Thuộc tính `Tags` là **map** từ key sang value. Resource đầy đủ: xem [Tạo proxy](03-create-proxy.md).

```yaml
Properties:
  Tags:
    team: networking
    environment: production
```

## Xóa tag

### Console
1. Mở ELB for Envoy console.
2. Trong thanh điều hướng, chọn **Proxies**.
3. Chọn proxy để mở trang chi tiết, rồi chọn tab **Tags** (hoặc chọn proxy trong danh sách).
4. Chọn **Manage user tags**.
5. Xóa tag không còn cần.
6. Chọn **Save changes**.

### AWS CLI
Chạy `untag-resource`, chỉ định các tag key cần xóa:

```bash
aws elb-proxy untag-resource \
    --cli-input-json '{
        "resourceArn": "<proxy-arn>",
        "tagKeys": ["environment", "team"]
    }'
```

### CloudFormation
Xóa key khỏi map `Tags` trên resource `AWS::ElasticLoadBalancingProxy::Proxy` rồi update stack.

## Xem tag

### Console
1. Mở ELB for Envoy console.
2. Trong thanh điều hướng, chọn **Proxies**.
3. Chọn proxy để mở trang chi tiết.
4. Chọn tab **Tags**.

### AWS CLI

```bash
aws elb-proxy list-tags-for-resource --resource-arn <proxy-arn>
```

Response liệt kê các tag của proxy dạng cặp key-value.
