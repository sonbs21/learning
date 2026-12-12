# Đặt mức log của Envoy

> Nguồn: [Set the Envoy log level](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/monitoring-log-level.html)

Mức log của Envoy quyết định proxy ghi log **chi tiết tới mức nào**. Bạn đặt mức log dưới dạng **proxy attribute** — xem [Proxy attribute](../04-proxies/05-proxy-attributes.md).

- Attribute **`envoy.log_level`** nhận các mức: `off`, `critical`, `error`, `warning` (alias `warn`), `info`, `debug`, `trace`.
- Đặt mức theo component bằng attribute **`envoy.component_log_level`**, nhận các cặp `component:level` phân tách bằng dấu phẩy, ví dụ `http:debug,router:debug`.

## Console

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Proxies**.
3. Chọn proxy cần cập nhật, rồi chọn **Edit attributes**.
4. Ở **Envoy log level**, chọn giá trị cho **Log level**.
5. (Tùy chọn) Để đặt mức theo component, thêm mục **Component log level** với **Component name** và **Log level**.
6. Chọn **Save changes**.

## AWS CLI

Đặt mức log toàn cục bằng `update-proxy-attributes` với attribute `envoy.log_level`:

```bash
aws elb-proxy update-proxy-attributes \
    --proxy-identifier <proxy-arn> \
    --attributes key=envoy.log_level,value=debug
```

Thay `<proxy-arn>` bằng ARN của proxy, thay `debug` bằng mức mong muốn.

Đặt mức theo component bằng attribute `envoy.component_log_level`:

```bash
aws elb-proxy update-proxy-attributes \
    --proxy-identifier <proxy-arn> \
    --attributes '[{"key":"envoy.component_log_level","value":"http:debug,router:debug"}]'
```

Thay các cặp `component:level` bằng component và mức mong muốn.

## CloudFormation

Đặt mức log trên resource `AWS::ElasticLoadBalancingProxy::Proxy` rồi update stack. Resource đầy đủ: xem [Tạo proxy](../04-proxies/03-create-proxy.md).

```yaml
Properties:
  Attributes:
    - Key: envoy.log_level
      Value: debug
```
