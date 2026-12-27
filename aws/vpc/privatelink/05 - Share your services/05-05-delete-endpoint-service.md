# Delete an endpoint service

> Nguồn: **AWS PrivateLink Guide — Delete an endpoint service**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/delete-endpoint-service.html>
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

Khi không còn dùng một endpoint service, bạn có thể xóa nó. Bạn không thể xóa endpoint service nếu có endpoint nào đang kết nối tới nó ở trạng thái `available` hoặc `pending-acceptance`.

Xóa endpoint service không xóa load balancer liên kết và không ảnh hưởng tới các application server đã đăng ký với các target group của load balancer.

**Để xóa endpoint service bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoint services**.
1. Chọn endpoint service.
1. Chọn **Actions**, **Delete endpoint services**.
1. Khi được yêu cầu xác nhận, nhập **delete** rồi chọn **Delete**.

**Để xóa endpoint service bằng command line**

- [delete-vpc-endpoint-service-configurations](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-vpc-endpoint-service-configurations.html) (AWS CLI)
- [Remove-EC2EndpointServiceConfiguration](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2EndpointServiceConfiguration.html) (AWS Tools for Windows PowerShell)
