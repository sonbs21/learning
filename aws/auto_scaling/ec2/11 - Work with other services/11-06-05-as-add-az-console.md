# Add an Availability Zone

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Add an Availability Zone**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-add-az-console.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Availability Zone*, *subnet*, *load balancer node*, *cross-zone load balancing*, tên thiết lập trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-06-00-autoscaling-load-balancer.md](11-06-00-autoscaling-load-balancer.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Giới hạn](#1-giới-hạn)
2. [Thêm một Availability Zone](#2-thêm-một-availability-zone)
3. [Tài nguyên liên quan](#3-tài-nguyên-liên-quan)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để tận dụng sự an toàn và độ tin cậy của dự phòng địa lý, hãy trải Auto Scaling group qua nhiều Availability Zone của Region bạn đang làm việc và attach một load balancer để phân phối traffic đến qua các Availability Zone đó.

Khi một Availability Zone trở nên unhealthy hoặc không khả dụng, Amazon EC2 Auto Scaling launch instance mới ở một Availability Zone không bị ảnh hưởng. Khi Availability Zone unhealthy trở lại trạng thái healthy, Amazon EC2 Auto Scaling tự động phân bố lại các instance ứng dụng đồng đều qua tất cả Availability Zone của Auto Scaling group. Amazon EC2 Auto Scaling làm việc này bằng cách cố gắng launch instance mới ở Availability Zone có ít instance nhất. Tuy nhiên, nếu lần thử thất bại, Amazon EC2 Auto Scaling cố gắng launch ở các Availability Zone khác cho tới khi thành công.

Elastic Load Balancing tạo một load balancer node cho mỗi Availability Zone bạn bật cho load balancer. Nếu bạn bật cross-zone load balancing cho load balancer, mỗi load balancer node phân phối traffic đồng đều qua các instance đã đăng ký ở tất cả Availability Zone được bật. Nếu cross-zone load balancing bị tắt, mỗi load balancer node chỉ phân phối request đồng đều qua các instance đã đăng ký trong Availability Zone của chính nó.

Bạn phải chỉ định ít nhất một Availability Zone khi tạo Auto Scaling group. Sau đó, bạn có thể mở rộng tính sẵn sàng của ứng dụng bằng cách thêm một Availability Zone vào Auto Scaling group và bật Availability Zone đó cho load balancer (nếu load balancer hỗ trợ).

**💡 Giải thích thêm**

| Tình huống | Hành vi theo trang này |
|---|---|
| Một AZ unhealthy | Auto Scaling launch instance mới ở AZ không bị ảnh hưởng |
| AZ đó healthy trở lại | Auto Scaling phân bố lại: launch ở AZ ít instance nhất, thất bại thì thử AZ khác |
| Cross-zone load balancing bật | Mỗi node chia đều cho instance ở **mọi** AZ được bật |
| Cross-zone load balancing tắt | Mỗi node chỉ chia cho instance trong AZ **của nó** |

---

## 1. Giới hạn

**📘 Theo docs AWS**

Để cập nhật những Availability Zone được bật cho load balancer, bạn cần lưu ý các giới hạn sau:
- Khi bật một Availability Zone cho load balancer, bạn chỉ định một subnet từ Availability Zone đó. Lưu ý rằng bạn chỉ có thể bật tối đa một subnet cho mỗi Availability Zone của load balancer.
- Với load balancer internet-facing, các subnet bạn chỉ định cho load balancer phải có ít nhất tám địa chỉ IP khả dụng.
- Với Application Load Balancer, bạn phải bật ít nhất hai Availability Zone.
- Với Network Load Balancer, bạn không thể tắt các Availability Zone đã bật, nhưng có thể bật thêm.
- Với Gateway Load Balancer, bạn không thể tắt các Availability Zone đã bật, nhưng có thể bật thêm.

**💡 Giải thích thêm**

| Load balancer | Giới hạn về AZ |
|---|---|
| Mọi loại | Tối đa 1 subnet / AZ |
| Internet-facing | Subnet phải có ≥ 8 IP khả dụng |
| Application Load Balancer | Ít nhất 2 AZ |
| Network / Gateway Load Balancer | Chỉ thêm được, không tắt được AZ đã bật |

---

## 2. Thêm một Availability Zone

**📘 Theo docs AWS**

Dùng quy trình sau để mở rộng Auto Scaling group và load balancer sang một subnet ở một Availability Zone bổ sung.

**Thêm một Availability Zone**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Chọn check box bên cạnh một group có sẵn.

   Một split pane mở ra ở cuối trang **Auto Scaling groups**.
3. Trên tab **Details**, chọn **Network**, **Edit**.
4. Trong **Subnets**, chọn subnet tương ứng với Availability Zone bạn muốn thêm vào Auto Scaling group.
5. Chọn **Update**.
6. Để cập nhật Availability Zone cho load balancer sao cho nó dùng chung các Availability Zone với Auto Scaling group, hoàn thành các bước sau:
   1. Trên navigation pane, dưới **Load Balancing**, chọn **Load Balancers**.
   2. Chọn load balancer của bạn.
   3. Làm một trong các việc sau:
      - Với Application Load Balancer và Network Load Balancer:
        1. Trên tab **Description**, ở **Availability Zones**, chọn **Edit subnets**.
        2. Trên trang **Edit subnets**, ở **Availability Zones**, chọn check box của Availability Zone cần thêm. Nếu zone đó chỉ có một subnet, subnet đó được chọn. Nếu zone đó có nhiều hơn một subnet, chọn một trong các subnet.
      - Với Classic Load Balancer trong VPC:
        1. Trên tab **Instances**, chọn **Edit Availability Zones**.
        2. Trên trang **Add and Remove Subnets**, ở **Available subnets**, chọn subnet bằng biểu tượng thêm (+) của nó. Subnet được chuyển xuống dưới **Selected subnets**.
   4. Chọn **Save**.

**💡 Giải thích thêm**

Thứ tự trong quy trình: thêm subnet cho **Auto Scaling group** trước (tab **Details** → **Network**), rồi mới bật cùng AZ đó cho **load balancer** (EC2 console → **Load Balancers**), để hai bên dùng chung các AZ.

---

## 3. Tài nguyên liên quan

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling rebalance group khi bạn thay đổi Availability Zone. Điều này có nghĩa là thay thế và phân bố lại một số instance. Để biết thêm thông tin, xem [Example: Distribute instances across Availability Zones](../01%20-%20What%20is%20Amazon%20EC2%20Auto%20Scaling/01-01-auto-scaling-benefits.md#3-ví-dụ-phân-bố-instance-giữa-các-availability-zone).

Nếu bạn có các target đã đăng ký ở những Availability Zone không được bật cho load balancer, load balancer không định tuyến traffic tới chúng. Để biết thêm thông tin, xem [How Elastic Load Balancing works](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/how-elastic-load-balancing-works.html) trong *Elastic Load Balancing User Guide*.
