# Run a predefined query

> Nguồn: **Amazon VPC User Guide — Run a predefined query**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-run-athena-query.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các truy vấn dựng sẵn](#1-các-truy-vấn-dựng-sẵn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

CloudFormation template được sinh cung cấp một tập truy vấn dựng sẵn mà bạn có thể chạy để nhanh chóng có thông tin hữu ích về traffic trong mạng AWS. Sau khi tạo stack và xác minh mọi tài nguyên được tạo đúng, bạn có thể chạy một trong các truy vấn dựng sẵn.

**Chạy truy vấn dựng sẵn bằng console**

1. Mở Athena console.
1. Trong thanh điều hướng bên trái, chọn **Query editor**. Ở **Workgroup**, chọn workgroup do CloudFormation template tạo.
1. Chọn **Saved queries**, chọn một truy vấn, sửa tham số khi cần, rồi chạy truy vấn. Để xem danh sách các truy vấn dựng sẵn, xem [Các truy vấn dựng sẵn](#predefined-queries).
1. Ở **Query results**, xem kết quả truy vấn.

---

<a id="predefined-queries"></a>

## 1. Các truy vấn dựng sẵn

**📘 Theo docs AWS**

Sau đây là danh sách đầy đủ các Athena named query. Các truy vấn dựng sẵn được cung cấp khi bạn sinh template phụ thuộc vào các field có trong log record format của flow log. Do đó, template có thể không chứa tất cả các truy vấn này.

- **VpcFlowLogsAcceptedTraffic** – Các kết nối TCP được cho phép theo security group và network ACL của bạn.
- **VpcFlowLogsAdminPortTraffic** – 10 địa chỉ IP có nhiều traffic nhất, theo ghi nhận của các ứng dụng phục vụ request trên các cổng quản trị.
- **VpcFlowLogsIPv4Traffic** – Tổng số byte IPv4 traffic được ghi.
- **VpcFlowLogsIPv6Traffic** – Tổng số byte IPv6 traffic được ghi.
- **VpcFlowLogsRejectedTCPTraffic** – Các kết nối TCP bị từ chối theo security group hoặc network ACL của bạn.
- **VpcFlowLogsRejectedTraffic** – Traffic bị từ chối theo security group hoặc network ACL của bạn.
- **VpcFlowLogsSshRdpTraffic** – SSH và RDP traffic.
- **VpcFlowLogsTopTalkers** – 50 địa chỉ IP có nhiều traffic được ghi nhất.
- **VpcFlowLogsTopTalkersPacketLevel** – 50 địa chỉ IP ở mức gói tin có nhiều traffic được ghi nhất.
- **VpcFlowLogsTopTalkingInstances** – ID của 50 instance có nhiều traffic được ghi nhất.
- **VpcFlowLogsTopTalkingSubnets** – ID của 50 subnet có nhiều traffic được ghi nhất.
- **VpcFlowLogsTopTCPTraffic** – Toàn bộ TCP traffic được ghi của một địa chỉ IP nguồn.
- **VpcFlowLogsTotalBytesTransferred** – 50 cặp địa chỉ IP nguồn và đích có nhiều byte được ghi nhất.
- **VpcFlowLogsTotalBytesTransferredPacketLevel** – 50 cặp địa chỉ IP nguồn và đích ở mức gói tin có nhiều byte được ghi nhất.
- **VpcFlowLogsTrafficFrmSrcAddr** – Traffic được ghi của một địa chỉ IP nguồn cụ thể.
- **VpcFlowLogsTrafficToDstAddr** – Traffic được ghi của một địa chỉ IP đích cụ thể.
