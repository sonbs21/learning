# Core concepts

> Nguồn: **AWS Lambda Developer Guide — Core concepts**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-core-concepts.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

Lambda Managed Instances đưa ra một số khái niệm cốt lõi khác với Lambda function truyền thống. Hiểu các khái niệm này là điều thiết yếu để deploy và quản lý hiệu quả các Lambda Event Function của bạn trên hạ tầng EC2.

**Capacity provider** là nền tảng của Lambda Managed Instances. Một capacity provider định nghĩa hạ tầng compute nơi function của bạn thực thi, gồm cấu hình VPC, yêu cầu về instance và scaling policy. Capacity provider cũng đóng vai trò ranh giới bảo mật cho function của bạn, nghĩa là mọi function được gán vào cùng một capacity provider phải tin cậy lẫn nhau.

**Hành vi scaling** khác đáng kể so với Lambda function truyền thống. Thay vì scale theo yêu cầu khi có invocation đến, Managed Instances scale bất đồng bộ dựa trên mức sử dụng CPU. Cách này loại bỏ cold start nhưng đòi hỏi phải lên kế hoạch cho việc tăng traffic. Nếu traffic của bạn tăng hơn gấp đôi trong vòng 5 phút, bạn có thể gặp throttle trong lúc Lambda tăng capacity để đáp ứng nhu cầu.

**Bảo mật và quyền** cần được cân nhắc kỹ. Bạn cần quyền của operator role để cho phép Lambda quản lý EC2 resource trong các capacity provider. Ngoài ra, người dùng cần quyền `lambda:PassCapacityProvider` để gán function vào capacity provider, đóng vai trò một cổng bảo mật để kiểm soát function nào được chạy trên hạ tầng cụ thể nào.

**Thực thi multi-concurrent** là một đặc điểm chủ chốt của Managed Instances. Mỗi execution environment có thể xử lý nhiều invocation đồng thời, tận dụng tối đa tài nguyên cho các ứng dụng nặng về IO. Điều này khác với Lambda truyền thống, nơi mỗi environment xử lý một request tại một thời điểm. Mô hình thực thi này đòi hỏi chú ý tới thread safety, quản lý trạng thái và cô lập context tùy theo runtime của bạn.

Để biết chi tiết về việc publish phiên bản function lên capacity provider, xem [$LATEST.PUBLISHED version in Lambda Managed Instances](03-15-02-08-lambda-managed-instances-version-publishing.md).

Các mục sau cung cấp thông tin chi tiết về từng khái niệm cốt lõi.

**Các trang con**

- [Capacity providers](03-15-02-01-lambda-managed-instances-capacity-providers.md)
- [Tag propagation](03-15-02-02-lambda-managed-instances-tag-propagation.md)
- [Scaling Lambda Managed Instances](03-15-02-03-lambda-managed-instances-scaling.md)
- [Security and permissions](03-15-02-04-lambda-managed-instances-security.md)
- [Lambda operator role for Lambda Managed Instances](03-15-02-05-lambda-managed-instances-operator-role.md)
- [Understanding the Lambda Managed Instances execution environment](03-15-02-06-lambda-managed-instances-execution-environment.md)
- [Lazy-load container images with Seekable OCI (SOCI)](03-15-02-07-lambda-managed-instances-seekable-oci.md)
- [$LATEST.PUBLISHED version in Lambda Managed Instances](03-15-02-08-lambda-managed-instances-version-publishing.md)

**💡 Giải thích thêm**

Quan hệ giữa các thành phần:

```text
Capacity provider (VPC, loại instance, scaling)
└── EC2 instance (nhiều cái)
    └── Execution environment = container (nhiều cái, có thể của nhiều function)
        └── Nhiều invocation chạy đồng thời
```
