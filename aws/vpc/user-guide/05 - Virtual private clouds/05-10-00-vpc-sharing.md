# Share your VPC subnets with other accounts

> Nguồn: **Amazon VPC User Guide — Share your VPC subnets with other accounts**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-sharing.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chia sẻ VPC subnet cho phép nhiều tài khoản AWS tạo tài nguyên ứng dụng của mình, chẳng hạn Amazon EC2 instance, database Amazon Relational Database Service (RDS), Amazon Redshift cluster và AWS Lambda function, vào các virtual private cloud (VPC) dùng chung, được quản lý tập trung. Trong mô hình này, tài khoản sở hữu VPC (owner) chia sẻ một hoặc nhiều subnet với các tài khoản khác (participant) thuộc cùng một tổ chức trong AWS Organizations. Sau khi một subnet được chia sẻ, participant có thể xem, tạo, sửa và xóa tài nguyên ứng dụng của mình trong các subnet được chia sẻ. Participant không thể xem, sửa hay xóa tài nguyên của các participant khác hoặc của VPC owner.

Bạn có thể chia sẻ VPC subnet để dùng định tuyến ngầm định bên trong VPC cho những ứng dụng cần mức độ liên kết cao và nằm trong cùng ranh giới tin cậy. Điều này giảm số VPC bạn phải tạo và quản lý, trong khi vẫn dùng các tài khoản riêng cho việc thanh toán và kiểm soát truy cập. Bạn có thể đơn giản hóa topology mạng bằng cách kết nối các Amazon VPC subnet dùng chung thông qua các tính năng kết nối như AWS PrivateLink, transit gateway và VPC peering. Để biết thêm về lợi ích của việc chia sẻ VPC subnet, xem [VPC sharing: A new approach to multiple accounts and VPC management](https://aws.amazon.com/blogs/networking-and-content-delivery/vpc-sharing-a-new-approach-to-multiple-accounts-and-vpc-management/).

Có các quota liên quan đến chia sẻ VPC subnet. Để biết thêm thông tin, xem [VPC subnet sharing](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-share-limits).

**Các chủ đề**

- [Shared subnet prerequisites](05-10-01-vpc-share-prerequisites.md)
- [Working with shared subnets](05-10-02-vpc-sharing-share-subnet-working-with.md)
- [Billing and metering for owner and participants](05-10-03-vpc-share-billing.md)
- [Responsibilities and permissions for owners and participants](05-10-04-vpc-share-limitations.md)
- [AWS resources and shared VPC subnets](05-10-05-vpc-sharing-service-behavior.md)

**💡 Giải thích thêm**

- **Owner** lo phần mạng (VPC, subnet). **Participant** chỉ đặt tài nguyên ứng dụng của mình vào subnet được chia sẻ, và không nhìn thấy tài nguyên của nhau.
