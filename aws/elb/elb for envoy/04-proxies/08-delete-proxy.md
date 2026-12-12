# Xóa proxy

> Nguồn: [Delete a proxy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/delete-proxy.html)

Khi không còn cần proxy, hãy xóa để giải phóng tài nguyên. Trong ELB for Envoy, xóa proxy bằng thao tác `DeleteProxy`. Proxy vào trạng thái **`delete-in-progress`** trong khi tài nguyên được dọn dẹp, sau đó **không còn xuất hiện** trong output của `ListProxies`.

> ⚠️ **Quan trọng:** Xóa proxy là **vĩnh viễn** và **dừng traffic** tới DNS endpoint của proxy. **Không thể khôi phục** proxy đã xóa. Đảm bảo client không còn phụ thuộc vào proxy trước khi xóa.

Nếu **deletion protection** đang bật, phải **tắt trước** khi xóa. Xem [Proxy attribute](05-proxy-attributes.md).

> **Lưu ý:** Xóa proxy **không xóa** web ACL đang gắn. ELB for Envoy **không bao giờ sở hữu** web ACL của bạn, nên xóa proxy chỉ gỡ liên kết; web ACL vẫn còn trong account. Xem [AWS WAF](../07-aws-waf.md).

Trước khi xóa, cần có ARN của proxy.

## Console
1. Mở ELB for Envoy console.
2. Trong thanh điều hướng, chọn **Proxies**.
3. Trong danh sách **Proxies**, chọn proxy cần xóa.
4. Chọn **Delete proxy**.
5. Trong hộp thoại xác nhận, nhập **confirm**.
6. Chọn **Delete**.

## AWS CLI

```bash
aws elb-proxy delete-proxy --proxy-identifier <proxy-arn>
```

Response hiển thị `status` của proxy là `delete-in-progress`.

## CloudFormation
Xóa stack, hoặc xóa resource `AWS::ElasticLoadBalancingProxy::Proxy` khỏi template rồi update stack.

## Kiểm tra việc xóa

Trong khi đang xóa, `get-proxy` hiển thị trạng thái `delete-in-progress`. Sau khi xóa xong, proxy không còn xuất hiện trong `list-proxies`:

```bash
aws elb-proxy list-proxies
```
