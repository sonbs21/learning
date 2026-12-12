# Bảo vệ dữ liệu trong ELB for Envoy

> Nguồn: [Data protection in ELB for Envoy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/security-data-protection.html)

ELB for Envoy bảo vệ cấu hình proxy cả **khi lưu trữ (at rest)** và **khi truyền (in transit)**.

## Khi lưu trữ (At rest)

- ELB for Envoy **mã hóa** file cấu hình và configuration archive của proxy.
- Mặc định dùng **AWS owned key** — không cần thiết lập.
- Muốn tự kiểm soát key, cung cấp **customer managed key** trong AWS KMS. Xem [Mã hóa bằng customer managed key](../04-proxies/06-proxy-encryption.md).

> **Metadata** của proxy (tên, tag, attribute) **không** được mã hóa bằng customer managed key.

## Khi truyền (In transit)

- Bạn **terminate TLS trong cấu hình Envoy** — bạn kiểm soát certificate và protocol mà proxy trình cho client.
- Để dùng certificate từ AWS Certificate Manager (ACM), xem [Terminate TLS bằng ACM certificate](../06-tls-acm-certificate.md).
