# Elastic IP address concepts and rules

> Nguồn: **Amazon VPC User Guide — Elastic IP address concepts and rules**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-eip-overview.html>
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

Để dùng một địa chỉ Elastic IP, trước tiên bạn cấp phát (allocate) nó để dùng trong tài khoản. Sau đó, bạn có thể liên kết (associate) nó với một instance hoặc network interface trong VPC. Địa chỉ Elastic IP vẫn được cấp phát cho tài khoản AWS của bạn cho đến khi bạn chủ động giải phóng (release) nó.

Địa chỉ Elastic IP là một thuộc tính của network interface. Bạn có thể liên kết một địa chỉ Elastic IP với một instance bằng cách cập nhật network interface gắn với instance. Lợi thế của việc liên kết địa chỉ Elastic IP với network interface thay vì trực tiếp với instance là bạn có thể chuyển mọi thuộc tính của network interface từ instance này sang instance khác chỉ trong một bước. Để biết thêm thông tin, xem [Elastic network interfaces](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-eni.html) trong *Amazon EC2 User Guide*.

Các quy tắc sau được áp dụng:

- Tại một thời điểm, một địa chỉ Elastic IP chỉ có thể liên kết với một instance hoặc một network interface.
- Bạn có thể chuyển một địa chỉ Elastic IP từ instance hoặc network interface này sang instance hoặc network interface khác.
- Nếu bạn liên kết một địa chỉ Elastic IP với primary network interface của instance, địa chỉ public IPv4 hiện tại của nó (nếu có) được trả về pool địa chỉ public IP. Nếu bạn hủy liên kết địa chỉ Elastic IP, primary network interface tự động được gán một địa chỉ public IPv4 mới trong vòng vài phút. Điều này không áp dụng nếu bạn đã gắn network interface thứ hai vào instance.
- Bạn bị giới hạn ở năm địa chỉ Elastic IP. Để tiết kiệm chúng, bạn có thể dùng thiết bị NAT. Để biết thêm thông tin, xem [Connect to the internet or other networks using NAT devices](07-03-00-vpc-nat.md).
- Không hỗ trợ địa chỉ Elastic IP cho IPv6.
- Bạn có thể gắn tag cho một địa chỉ Elastic IP được cấp phát để dùng trong VPC, tuy nhiên không hỗ trợ cost allocation tag. Nếu bạn khôi phục một địa chỉ Elastic IP, các tag không được khôi phục.
- Bạn có thể truy cập một địa chỉ Elastic IP từ internet khi security group và network ACL cho phép traffic từ địa chỉ IP nguồn. Traffic phản hồi từ trong VPC trở lại internet cần có internet gateway. Để biết thêm thông tin, xem [Security groups](../09%20-%20Security/09-05-00-vpc-security-groups.md) và [Network ACLs](../09%20-%20Security/09-06-00-vpc-network-acls.md).
- Bạn có thể dùng một trong các tùy chọn sau cho địa chỉ Elastic IP:
  - Để Amazon cung cấp địa chỉ Elastic IP. Khi chọn tùy chọn này, bạn có thể liên kết địa chỉ Elastic IP với một network border group. Đây là vị trí mà từ đó AWS quảng bá CIDR block. Đặt network border group sẽ giới hạn CIDR block trong group này.
  - Dùng địa chỉ IP của riêng bạn. Để biết cách mang địa chỉ IP của riêng bạn vào AWS, xem [Bring your own IP addresses (BYOIP)](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-byoip.html) trong *Amazon EC2 User Guide*.
- Địa chỉ public IPv4 hỗ trợ cost allocation tag. Nếu áp dụng tag cho địa chỉ Elastic IP, bạn có thể dùng các tag đó để theo dõi chi phí địa chỉ public IPv4 trong AWS Cost Explorer.

  Trước khi dùng tag làm cost allocation tag, bạn phải kích hoạt (activate) chúng. Để biết thêm thông tin, xem [Activating user-defined cost allocation tags](https://docs.aws.amazon.com/awsaccountbilling/latest/aboutv2/activating-tags.html) trong *AWS Billing User Guide*. Lưu ý rằng sau khi bạn tạo và áp dụng các tag do người dùng định nghĩa cho tài nguyên, có thể mất tới 24 giờ để các tag key xuất hiện trên trang cost allocation tags để kích hoạt.

  Khi các cost allocation tag đã được kích hoạt...
  - Với mọi địa chỉ public IPv4 (gồm địa chỉ public IPv4 gán cho EC2 instance và địa chỉ Elastic IP) liên kết với một elastic network interface, bạn có thể xem chi phí của địa chỉ public IPv4 trong Cost Explorer bằng cách chọn **Usage type** > **PublicIPv4InUseAddress (Hrs)**.
  - Nếu một địa chỉ Elastic IP có tag không liên kết với ENI nào hoặc liên kết với một tài nguyên đã dừng (chẳng hạn EC2 instance đã stop), nó được coi là địa chỉ IPv4 idle. Bạn có thể xem chi phí của các địa chỉ IPv4 idle trong Cost Explorer bằng cách chọn **Usage type** > **PublicIPv4IdleAddress (Hrs)**.

  Để biết thêm về Cost Explorer, xem [Analyzing your costs with AWS Cost Explorer](https://docs.aws.amazon.com/cost-management/latest/userguide/ce-what-is.html) trong *AWS Billing User Guide*.

Địa chỉ Elastic IP thuộc phạm vi Region. Để biết thêm về việc dùng Global Accelerator để cấp phát địa chỉ IP toàn cầu, xem [Using global static IP addresses instead of regional static IP addresses](https://docs.aws.amazon.com/global-accelerator/latest/dg/about-accelerators.eip-accelerator.html) trong *AWS Global Accelerator Developer Guide*.

Để biết thêm về giá của địa chỉ Elastic IP, xem mục *Public IPv4 address* trong [Amazon VPC Pricing](https://aws.amazon.com/vpc/pricing/).

**💡 Giải thích thêm**

- Trang gốc của AWS **tự mâu thuẫn** về cost allocation tag: một gạch đầu dòng nói không hỗ trợ cho Elastic IP, một gạch đầu dòng sau lại nói có và mô tả cả cách dùng. Phần có mô tả chi tiết nhiều khả năng là phần mới hơn, nhưng trang không nói rõ.
- Vòng đời của một Elastic IP: **allocate** (thuộc về tài khoản) → **associate** (gắn vào instance/ENI) → **disassociate** → **release** (trả lại cho AWS).
