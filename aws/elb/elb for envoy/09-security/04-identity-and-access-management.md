# Quản lý danh tính và truy cập (IAM) cho ELB for Envoy

> Nguồn: [Identity and access management for ELB for Envoy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/security-iam.html)

**AWS IAM** kiểm soát **ai** trong account được tạo và quản lý proxy, và **role nào** mỗi proxy dùng để chạy thay bạn.

## Cấp quyền quản lý proxy

- Để cho phép user, group hoặc role quản lý proxy, gắn **identity-based IAM policy** cho phép các thao tác ELB for Envoy API.
- Chỉ cấp các thao tác mà danh tính đó cần (**least privilege**).

## Proxy role

- Mỗi proxy dùng một IAM role mà bạn truyền vào trường **`roleArn`** khi tạo proxy.
- Trust policy của role cho phép service principal **`elasticloadbalancing.amazonaws.com`** assume role, để ELB for Envoy chạy proxy thay bạn.
- Cách tạo role: xem [Tạo proxy role](../02-set-up.md#tạo-proxy-role).
