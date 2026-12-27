# Bảo mật trong ELB for Envoy

> Nguồn: [Security in ELB for Envoy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/security.html)

ELB for Envoy chạy Envoy proxy của bạn trên hạ tầng do dịch vụ vận hành. Chương này trình bày cách phân chia trách nhiệm bảo mật giữa bạn và AWS, cách dữ liệu proxy được bảo vệ, cách kiểm soát truy cập bằng IAM, và cách ghi log hoạt động API.

**Nội dung:**
- [Mô hình trách nhiệm chung](02-shared-responsibility.md)
- [Bảo vệ dữ liệu](03-data-protection.md)
- [Quản lý danh tính và truy cập (IAM)](04-identity-and-access-management.md)
- [Ghi log API call bằng AWS CloudTrail](05-cloudtrail-logs.md)
