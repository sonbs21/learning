# Cập nhật cấu hình proxy

> Nguồn: [Update a proxy configuration](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/update-proxy-configuration.html)

Bạn có thể cập nhật **file cấu hình Envoy**, **configuration archive**, hoặc cả hai cho proxy hiện có.
- Phần **không cung cấp** được **giữ nguyên (carry forward)** từ cấu hình hiện tại.
- Phải thay đổi **ít nhất một** trong file cấu hình hoặc archive.

Để đặt hoặc xoay customer managed key khi cập nhật, xem [Mã hóa bằng customer managed key](../04-proxies/06-proxy-encryption.md).

**Trước khi bắt đầu:**
- ARN của proxy đang tồn tại.
- File cấu hình mới, archive mới, hoặc cả hai.

## Console

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Proxies**.
3. Chọn tên proxy cần cập nhật.
4. Chọn **Edit configuration**.
5. Ở **Proxy configuration**, mục **Source**, chọn cách cung cấp file cấu hình: **Select S3 bucket**, **Enter manually**, **Upload local file**, hoặc **Reuse from existing proxy**.
6. (Tùy chọn) Để cập nhật archive, mở **Advanced configurations** và cung cấp archive.
7. Chọn **Save changes**.

## AWS CLI

**Chỉ cập nhật file cấu hình** (archive giữ nguyên) — dùng `--configuration-file`:

```bash
aws elb-proxy update-proxy-configuration \
--proxy-identifier <proxy-arn> \
--configuration-file configurationBytes@=file:///tmp/envoy-updated.yaml
```

**Chỉ cập nhật archive** (file cấu hình giữ nguyên) — dùng `--configuration-archive`:

```bash
aws elb-proxy update-proxy-configuration \
--proxy-identifier <proxy-arn> \
--configuration-archive configurationBytes@=fileb:///tmp/archive-updated.zip
```

**Cập nhật cả hai:**

```bash
aws elb-proxy update-proxy-configuration \
--proxy-identifier <proxy-arn> \
--configuration-file configurationBytes@=file:///tmp/envoy-updated.yaml \
--configuration-archive configurationBytes@=fileb:///tmp/archive-updated.zip
```

**Gỡ archive** và giữ nguyên file cấu hình — dùng `--reset-configuration-archive`:

```bash
aws elb-proxy update-proxy-configuration \
--proxy-identifier <proxy-arn> \
--reset-configuration-archive
```

> **Lưu ý:** Với AWS CLI version 2, có thể cần thêm `--cli-binary-format raw-in-base64-out`.

Response có `configurationMetadata` với **hash** và **timestamp** cho từng phần. Phần được giữ nguyên giữ **hash và timestamp gốc**:

```json
{
    "configurationMetadata": {
        "configFileHash": "2d950007d4f5f50c...",
        "configArchiveHash": "fa56cf18e7b624a9...",
        "configFileLastUpdatedAt": "2026-04-27T21:42:14.074000+00:00",
        "configArchiveLastUpdatedAt": "2026-04-27T21:40:55.917000+00:00"
    }
}
```

## CloudFormation

Đổi thuộc tính `ConfigurationFile` (và `ConfigurationArchive` nếu có) trên resource `AWS::ElasticLoadBalancingProxy::Proxy`, rồi update stack. Để gỡ archive, **bỏ** thuộc tính `ConfigurationArchive`.

## Cập nhật được áp dụng như thế nào

- Dịch vụ **kiểm tra hợp lệ** cấu hình trước khi áp dụng. Cấu hình không hợp lệ **không được áp dụng**, và **cấu hình trước đó tiếp tục phục vụ traffic**. Xem [Kiểm tra hợp lệ cấu hình](02-how-envoy-runs.md#kiểm-tra-hợp-lệ-cấu-hình).
- Cập nhật **file cấu hình** → proxy **restart Envoy**: tiến trình mới tiếp quản listener, tiến trình cũ drain kết nối rồi thoát. Xem [Cập nhật cấu hình và drain kết nối](02-how-envoy-runs.md#cập-nhật-cấu-hình-và-drain-kết-nối).
- **Chỉ cập nhật archive** → proxy đặt file mới vào chỗ **không restart Envoy**.

## Kiểm tra cập nhật

**Console:** ở trang chi tiết proxy, chọn tab **Configuration** để xem cấu hình đang lưu.

**AWS CLI:** chạy `get-proxy-configuration-contents` để lấy cấu hình đang lưu:

```bash
aws elb-proxy get-proxy-configuration-contents \
--proxy-identifier <proxy-arn> \
--include-config-file
```
