# Attach an Elastic Load Balancing load balancer to your Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Attach an Elastic Load Balancing load balancer to your Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/attach-load-balancer-asg.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Load balancer*, *target group*, *health check*, tên thiết lập trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-06-00-autoscaling-load-balancer.md](11-06-00-autoscaling-load-balancer.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Attach target group hoặc Classic Load Balancer](#1-attach-target-group-hoặc-classic-load-balancer)
2. [Detach target group hoặc Classic Load Balancer](#2-detach-target-group-hoặc-classic-load-balancer)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề này mô tả cách attach một Elastic Load Balancing load balancer vào Auto Scaling group. Nó cũng mô tả cách bật Elastic Load Balancing health check để Amazon EC2 Auto Scaling thay thế các instance mà Elastic Load Balancing báo là unhealthy.

Theo mặc định, Amazon EC2 Auto Scaling chỉ thay thế các instance unhealthy hoặc không truy cập được dựa trên Amazon EC2 health check. Nếu bạn bật Elastic Load Balancing health check, Amazon EC2 Auto Scaling có thể thay thế một instance đang chạy nếu bất kỳ Elastic Load Balancing load balancer nào bạn attach vào Auto Scaling group báo nó là unhealthy.

Để xem tutorial về attach Application Load Balancer vào Auto Scaling group, xem [Tutorial: Set up a scaled and load-balanced application](../03%20-%20Get%20started/03-02-tutorial-scaled-and-load-balanced-application.md).

> **Important**
> Trước khi tiếp tục, hãy hoàn thành mọi [điều kiện tiên quyết](11-06-01-getting-started-elastic-load-balancing.md) trong phần trước.

**Nội dung**
- [Attach target group hoặc Classic Load Balancer](#1-attach-target-group-hoặc-classic-load-balancer)
- [Detach target group hoặc Classic Load Balancer](#2-detach-target-group-hoặc-classic-load-balancer)

---

## 1. Attach target group hoặc Classic Load Balancer

**📘 Theo docs AWS**

Khi tạo hoặc cập nhật Auto Scaling group, bạn có thể attach một hoặc nhiều target group hoặc Classic Load Balancer. Khi attach Application Load Balancer, Network Load Balancer hoặc Gateway Load Balancer, bạn attach target group chứ không phải bản thân load balancer.

Làm theo các bước trong phần này để dùng console:
- Attach target group hoặc Classic Load Balancer vào Auto Scaling group
- Bật health check cho Elastic Load Balancing

**Attach load balancer có sẵn khi tạo Auto Scaling group mới**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Trên navigation bar ở đầu màn hình, chọn AWS Region nơi bạn đã tạo load balancer.
3. Chọn **Create Auto Scaling group**.
4. Ở bước 1 và 2, chọn các tùy chọn theo ý muốn và chuyển tới **Step 3: Configure advanced options**.
5. Ở **Load balancing**, chọn **Attach to an existing load balancer**.
6. Dưới **Attach to an existing load balancer**, làm một trong các việc sau:
   1. Với Application Load Balancer, Network Load Balancer và Gateway Load Balancer:

      Chọn **Choose from your load balancer target groups**, rồi chọn một target group trong trường **Existing load balancer target groups**.
   2. Với Classic Load Balancer:

      Chọn **Choose from Classic Load Balancers**, rồi chọn load balancer trong trường **Classic Load Balancers**.
7. (Tùy chọn) Ở **Health checks**, **Additional health check types**, chọn **Turn on Elastic Load Balancing health checks**.
8. (Tùy chọn) Ở **Health check grace period**, nhập khoảng thời gian, tính bằng giây. Đây là thời gian Amazon EC2 Auto Scaling cần chờ trước khi kiểm tra health status của một instance sau khi nó vào trạng thái `InService`. Để biết thêm thông tin, xem [Set the health check grace period for an Auto Scaling group](../10%20-%20Monitor/10-01-02-health-check-grace-period.md).
9. Tiếp tục tạo Auto Scaling group. Các instance sẽ được tự động đăng ký với load balancer sau khi Auto Scaling group được tạo.

**Attach load balancer có sẵn vào Auto Scaling group sau khi group đã được tạo**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Chọn check box bên cạnh Auto Scaling group của bạn.

   Một split pane mở ra ở cuối trang **Auto Scaling groups**.
3. Trên tab **Integrations**, chọn **Load balancing**, **Edit**.
4. Dưới **Load balancing**, làm một trong các việc sau:
   1. Với **Application, Network or Gateway Load Balancer target groups**, chọn check box của nó và chọn một target group.
   2. Với **Classic Load Balancers**, chọn check box của nó và chọn load balancer.
5. Chọn **Update**.

Khi attach xong load balancer, bạn có thể tùy chọn bật các health check dùng nó.

**Bật Elastic Load Balancing health check**

1. Trên tab **Details**, chọn **Health checks**, **Edit**.
2. Ở **Health checks**, **Additional health check types**, chọn **Turn on Elastic Load Balancing health checks**.
3. Ở **Health check grace period**, nhập khoảng thời gian, tính bằng giây. Đây là thời gian Amazon EC2 Auto Scaling cần chờ trước khi kiểm tra health status của một instance sau khi nó vào trạng thái `InService`. Để biết thêm thông tin, xem [Set the health check grace period for an Auto Scaling group](../10%20-%20Monitor/10-01-02-health-check-grace-period.md).
4. Chọn **Update**.

> **Note**
> Bạn có thể theo dõi trạng thái của load balancer trong lúc nó đang được attach bằng AWS CLI. Khi Amazon EC2 Auto Scaling đã đăng ký thành công các instance và ít nhất một instance đã đăng ký vượt qua health check, bạn nhận được trạng thái `InService`. Để biết thêm thông tin, xem [Verify the attachment status of your load balancer](11-06-04-load-balancer-status.md).

**💡 Giải thích thêm**

| Loại load balancer | Bạn attach cái gì vào group |
|---|---|
| Application / Network / Gateway Load Balancer | Target group |
| Classic Load Balancer | Chính load balancer |

| Thời điểm | Nơi thao tác trên console |
|---|---|
| Khi tạo group | **Step 3: Configure advanced options** → **Load balancing** → **Attach to an existing load balancer** |
| Sau khi tạo group | Tab **Integrations** → **Load balancing**, **Edit** |
| Bật ELB health check sau khi tạo | Tab **Details** → **Health checks**, **Edit** |

---

## 2. Detach target group hoặc Classic Load Balancer

**📘 Theo docs AWS**

Khi không còn cần load balancer, hãy dùng quy trình sau để detach nó khỏi Auto Scaling group.

**Detach load balancer khỏi group**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Chọn check box bên cạnh một group có sẵn.

   Một split pane mở ra ở cuối trang **Auto Scaling groups**.
3. Trên tab **Details**, chọn **Load balancing**, **Edit**.
4. Dưới **Load balancing**, làm một trong các việc sau:
   1. Với **Application, Network or Gateway Load Balancer target groups**, chọn biểu tượng xóa (X) bên cạnh target group.
   2. Với **Classic Load Balancers**, chọn biểu tượng xóa (X) bên cạnh load balancer.
5. Chọn **Update**.

Khi detach xong target group, bạn có thể tắt Elastic Load Balancing health check.

**Tắt Elastic Load Balancing health check**

1. Trên tab **Details**, chọn **Health checks**, **Edit**.
2. Ở **Health checks**, **Additional health check types**, bỏ chọn **Turn on Elastic Load Balancing health checks**.
3. Chọn **Update**.

**💡 Giải thích thêm**

Ghi chú bản gốc: khi attach sau khi tạo group, trang này hướng dẫn vào tab **Integrations** → **Load balancing**; còn khi detach thì lại ghi tab **Details** → **Load balancing**. Bản dịch giữ nguyên như bản gốc.
