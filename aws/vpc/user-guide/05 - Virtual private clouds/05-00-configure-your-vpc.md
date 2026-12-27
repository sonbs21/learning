# Configure a virtual private cloud

> Nguồn: **Amazon VPC User Guide — Configure a virtual private cloud**
> <https://docs.aws.amazon.com/vpc/latest/userguide/configure-your-vpc.html>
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

Amazon Virtual Private Cloud (VPC) là một khối xây dựng nền tảng, cho phép bạn cấp phát một mạng ảo được cô lập về mặt logic trong AWS cloud. Khi tạo VPC của riêng mình, bạn có toàn quyền kiểm soát môi trường mạng, gồm khả năng định nghĩa dải địa chỉ IP, subnet, route table và các tùy chọn kết nối.

Tài khoản AWS của bạn có một default VPC cho mỗi AWS Region. Default VPC này được cấu hình sẵn, nên là lựa chọn tiện lợi để khởi chạy tài nguyên nhanh chóng. Tuy nhiên, default VPC không phải lúc nào cũng phù hợp với nhu cầu mạng lâu dài của bạn. Đây là lúc việc tạo thêm VPC trở nên có lợi.

Tạo thêm VPC mang lại nhiều ưu điểm so với việc dựa vào default VPC có sẵn trong mỗi tài khoản AWS mới. Với VPC tự quản lý, bạn có thể thiết kế topology mạng khớp chính xác với yêu cầu cụ thể của mình, dù là triển khai ứng dụng nhiều tầng, kết nối tới tài nguyên on-premises, hay tách biệt workload theo phòng ban hoặc đơn vị kinh doanh.

Ngoài ra, việc tạo nhiều VPC có thể tăng cường bảo mật và sự cô lập giữa các ứng dụng hoặc đơn vị kinh doanh khác nhau. Mỗi VPC hoạt động như một mạng ảo riêng biệt, cho phép bạn áp dụng chính sách bảo mật, kiểm soát truy cập và cấu hình định tuyến riêng, phù hợp với từng môi trường.

Cuối cùng, quyết định dùng default VPC hay tạo một (hoặc nhiều) VPC tùy chỉnh nên dựa trên yêu cầu ứng dụng, nhu cầu bảo mật và mục tiêu mở rộng lâu dài của bạn. Đầu tư thời gian để thiết kế hạ tầng VPC một cách cẩn thận sẽ mang lại một nền tảng mạng cloud vững chắc, an toàn và dễ thích ứng.

**Các chủ đề**

- [VPC basics](05-01-vpc-subnet-basics.md)
- [VPC configuration options](05-02-create-vpc-options.md)
- [Default VPCs](05-03-00-default-vpc.md)
- [Create a VPC](05-04-create-vpc.md)
- [Visualize the resources in your VPC](05-05-view-vpc-resource-map.md)
- [Add or remove CIDR block](05-06-add-ipv4-cidr.md)
- [DHCP option sets](05-07-00-VPC_DHCP_Options.md)
- [DNS attributes](05-08-00-vpc-dns.md)
- [Network Address Usage](05-09-network-address-usage.md)
- [Share a VPC subnet](05-10-00-vpc-sharing.md)
- [Extend a VPC to other Zones](05-11-00-Extend_VPCs.md)
- [Delete your VPC](05-12-delete-vpc.md)
- [Generate IaC from console actions](05-13-vpcs-automate-c2c.md)
