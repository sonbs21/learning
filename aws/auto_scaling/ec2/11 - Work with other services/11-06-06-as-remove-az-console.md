# Remove an Availability Zone

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Remove an Availability Zone**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-remove-az-console.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Availability Zone*, *subnet*, tên thiết lập trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-06-00-autoscaling-load-balancer.md](11-06-00-autoscaling-load-balancer.md)

---

## Mục lục

0. [Gỡ một Availability Zone](#0-gỡ-một-availability-zone)

---

## 0. Gỡ một Availability Zone

**📘 Theo docs AWS**

Để gỡ một Availability Zone khỏi Auto Scaling group và load balancer, dùng quy trình sau.

**Gỡ một Availability Zone**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Chọn check box bên cạnh một group có sẵn.

   Một split pane mở ra ở cuối trang **Auto Scaling groups**.
3. Trên tab **Details**, chọn **Network**, **Edit**.
4. Trong **Subnets**, chọn biểu tượng xóa (X) cho subnet tương ứng với Availability Zone bạn muốn gỡ khỏi Auto Scaling group. Nếu zone đó có nhiều hơn một subnet, chọn biểu tượng xóa (X) cho từng subnet.
5. Chọn **Update**.
6. Để cập nhật Availability Zone cho load balancer sao cho nó dùng chung các Availability Zone với Auto Scaling group, hoàn thành các bước sau:
   1. Trên navigation pane, dưới **Load Balancing**, chọn **Load Balancers**.
   2. Chọn load balancer của bạn.
   3. Làm một trong các việc sau:
      - Với Application Load Balancer:
        1. Trên tab **Description**, ở **Availability Zones**, chọn **Edit subnets**.
        2. Trên trang **Edit subnets**, ở **Availability Zones**, bỏ chọn check box để gỡ subnet của Availability Zone đó.
      - Với Classic Load Balancer trong VPC:
        1. Trên tab **Instances**, chọn **Edit Availability Zones**.
        2. Trên trang **Add and Remove Subnets**, ở **Available subnets**, gỡ subnet bằng biểu tượng xóa (-) của nó. Subnet được chuyển xuống dưới **Available subnets**.
   4. Chọn **Save**.

**💡 Giải thích thêm**

- Thứ tự: gỡ subnet khỏi **Auto Scaling group** trước, rồi mới gỡ AZ đó khỏi **load balancer**.
- Bước 6 chỉ có hướng dẫn cho Application Load Balancer và Classic Load Balancer.
- Ghi chú bản gốc: với Classic Load Balancer, bản gốc ghi gỡ subnet "ở **Available subnets**" rồi subnet "được chuyển xuống dưới **Available subnets**" – cùng một mục ở cả hai vế. Bản dịch giữ nguyên như bản gốc.
