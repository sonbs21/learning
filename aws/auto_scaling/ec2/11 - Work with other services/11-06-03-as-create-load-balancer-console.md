# Configure an Application Load Balancer or Network Load Balancer from the console

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Configure an Application Load Balancer or Network Load Balancer from the console**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-create-load-balancer-console.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Load balancer*, *target group*, *listener*, tên thiết lập trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-06-00-autoscaling-load-balancer.md](11-06-00-autoscaling-load-balancer.md)

---

## Mục lục

0. [Tạo và attach load balancer mới khi tạo group](#0-tạo-và-attach-load-balancer-mới-khi-tạo-group)

---

## 0. Tạo và attach load balancer mới khi tạo group

**📘 Theo docs AWS**

Dùng quy trình sau để tạo và attach một Application Load Balancer hoặc Network Load Balancer khi bạn tạo Auto Scaling group.

**Tạo và attach load balancer mới khi tạo Auto Scaling group mới**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Chọn **Create Auto Scaling group**.
3. Ở bước 1 và 2, chọn các tùy chọn theo ý muốn và chuyển tới **Step 3: Configure advanced options**.
4. Ở **Load balancing**, chọn **Attach to a new load balancer**.
   1. Dưới **Attach to a new load balancer**, ở **Load balancer type**, chọn tạo Application Load Balancer hay Network Load Balancer.
   2. Ở **Load balancer name**, nhập tên cho load balancer, hoặc giữ tên mặc định.
   3. Ở **Load balancer scheme**, chọn tạo load balancer public internet-facing, hoặc giữ mặc định là internal load balancer.
   4. Ở **Availability Zones and subnets**, chọn public subnet cho mỗi Availability Zone mà bạn đã chọn để launch EC2 instance. (Các giá trị này được điền sẵn từ bước 2.)
   5. Ở **Listeners and routing**, cập nhật số port cho listener (nếu cần), và dưới **Default routing**, chọn **Create a target group**. Hoặc, bạn có thể chọn một target group có sẵn từ danh sách thả xuống.
   6. Nếu bạn đã chọn **Create a target group** ở bước trước, thì ở **New target group name**, nhập tên cho target group, hoặc giữ tên mặc định.
   7. Để thêm tag cho load balancer, chọn **Add tag**, và nhập tag key và value cho mỗi tag.
5. (Tùy chọn) Ở **Health checks**, **Additional health check types**, chọn **Turn on Elastic Load Balancing health checks**.
6. (Tùy chọn) Ở **Health check grace period**, nhập khoảng thời gian, tính bằng giây. Đây là thời gian Amazon EC2 Auto Scaling cần chờ trước khi kiểm tra health status của một instance sau khi nó vào trạng thái `InService`. Để biết thêm thông tin, xem [Set the health check grace period for an Auto Scaling group](../10%20-%20Monitor/10-01-02-health-check-grace-period.md).
7. Tiếp tục tạo Auto Scaling group. Các instance sẽ được tự động đăng ký với load balancer sau khi Auto Scaling group được tạo.

> **Note**
> Sau khi tạo Auto Scaling group, bạn có thể dùng Elastic Load Balancing console để tạo thêm listener. Việc này hữu ích nếu bạn cần tạo listener với giao thức bảo mật, chẳng hạn HTTPS, hoặc một UDP listener. Bạn có thể thêm listener vào load balancer có sẵn, miễn là dùng các port khác nhau.

**💡 Giải thích thêm**

| Thiết lập | Lựa chọn / mặc định theo trang này |
|---|---|
| Loại | Chỉ Application Load Balancer hoặc Network Load Balancer |
| Tên | Tự nhập hoặc giữ mặc định |
| Scheme | Mặc định internal; có thể chọn internet-facing |
| Subnet | Public subnet ở mỗi AZ đã chọn (điền sẵn từ bước 2) |
| Target group | Tạo mới hoặc chọn có sẵn |
| Listener HTTPS / UDP | Thêm sau qua Elastic Load Balancing console, mỗi listener một port riêng |
