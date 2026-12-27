# Delete a subnet

> Nguồn: **Amazon VPC User Guide — Delete a subnet**
> <https://docs.aws.amazon.com/vpc/latest/userguide/subnet-deleting.html>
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

Nếu không còn cần một subnet, bạn có thể xóa nó. Bạn không thể xóa một subnet nếu nó còn chứa network interface. Ví dụ, bạn phải terminate mọi instance trong subnet trước khi xóa được nó.

Khi bạn xóa một subnet, CIDR block liên kết với subnet đó được trả lại pool địa chỉ IP khả dụng của VPC. Nghĩa là các địa chỉ IP trong dải CIDR của subnet có thể được cấp phát lại cho các subnet hoặc tài nguyên khác trong cùng VPC.

Cần lưu ý rằng việc xóa subnet không tự động xóa các tài nguyên bên trong nó. Trước tiên bạn phải terminate các EC2 instance, xóa các network interface và gỡ các tài nguyên khác liên kết với subnet, rồi mới tiến hành xóa subnet được.

Nếu subnet này là subnet cuối cùng liên kết với một route table có các dynamic route từ route server, hãy rút lại các prefix đã quảng bá hoặc tắt route propagation trước, hoặc liên kết route table với một subnet khác. Để biết thêm thông tin, xem [Dynamic routing in your VPC using VPC Route Server](06-05-11-02-00-dynamic-routing-route-server.md).

**Xóa subnet bằng console**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
1. Terminate mọi instance trong subnet. Để biết thêm thông tin, xem [Terminate your instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/terminating-instances.html) trong *Amazon EC2 User Guide*.
1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Subnets**.
1. Chọn subnet rồi chọn **Actions**, **Delete subnet**.
1. Khi được yêu cầu xác nhận, nhập **delete** rồi chọn **Delete**.

**Xóa subnet bằng AWS CLI**

Dùng lệnh [delete-subnet](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-subnet.html).
