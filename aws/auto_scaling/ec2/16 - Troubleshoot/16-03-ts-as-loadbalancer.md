# Troubleshoot Amazon EC2 Auto Scaling: Load balancer issues

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Troubleshoot Amazon EC2 Auto Scaling: Load balancer issues**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ts-as-loadbalancer.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thông báo lỗi giữ nguyên tiếng Anh (đặt trong khối code) để bạn tìm kiếm đúng chuỗi. *Load balancer*, *target group*, *Classic Load Balancer*, *Elastic Load Balancing*, *Reachability Analyzer*, tên lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [16-00-troubleshooting.md](16-00-troubleshooting.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Không tìm thấy target group](#1-không-tìm-thấy-target-group)
2. [Không tìm thấy Classic Load Balancer](#2-không-tìm-thấy-classic-load-balancer)
3. [Không có load balancer ACTIVE với tên đã chỉ định](#3-không-có-load-balancer-active-với-tên-đã-chỉ-định)
4. [EC2 instance không nằm trong VPC](#4-ec2-instance-không-nằm-trong-vpc)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trang này cung cấp thông tin về các vấn đề do load balancer gắn với Auto Scaling group gây ra, nguyên nhân có thể có, và các bước bạn có thể làm để xử lý.

Để lấy thông báo lỗi, xem [Lấy thông báo lỗi từ scaling activity](16-00-troubleshooting.md#1-lấy-thông-báo-lỗi-từ-scaling-activity).

Khi EC2 instance của bạn không launch được do vấn đề với load balancer gắn với Auto Scaling group, bạn có thể nhận một hoặc nhiều thông báo lỗi dưới đây (mỗi lỗi là một mục trong Mục lục ở trên).

> **Lưu ý**
> Bạn có thể dùng Reachability Analyzer để troubleshoot vấn đề kết nối, bằng cách kiểm tra xem các instance trong Auto Scaling group có truy cập được thông qua load balancer hay không. Để tìm hiểu các lỗi cấu hình mạng khác nhau mà Reachability Analyzer tự động phát hiện, xem [Reachability Analyzer explanation codes](https://docs.aws.amazon.com/vpc/latest/reachability/explanation-codes.html) trong *Reachability Analyzer User Guide*.

---

## 1. Không tìm thấy target group

**📘 Theo docs AWS**

```
One or more target groups not found. Validating load balancer configuration failed.
```

**Vấn đề**: Khi Auto Scaling group launch instance, Amazon EC2 Auto Scaling cố xác nhận rằng các tài nguyên Elastic Load Balancing gắn với Auto Scaling group có tồn tại. Khi không tìm thấy một target group, scaling activity thất bại và bạn nhận lỗi `One or more target groups not found. Validating load balancer configuration failed.`.

**Nguyên nhân 1**: Một target group được gắn vào Auto Scaling group đã bị xóa.

**Cách xử lý 1**: Bạn có thể tạo Auto Scaling group mới không có target group đó, hoặc gỡ target group không còn dùng khỏi Auto Scaling group bằng console Amazon EC2 Auto Scaling hoặc lệnh [detach-load-balancer-target-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/detach-load-balancer-target-groups.html).

**Nguyên nhân 2**: Target group có tồn tại, nhưng có sự cố khi chỉ định ARN của target group lúc tạo Auto Scaling group. Các tài nguyên không được tạo theo đúng thứ tự.

**Cách xử lý 2**: Tạo Auto Scaling group mới và chỉ định target group ở cuối cùng.

---

## 2. Không tìm thấy Classic Load Balancer

**📘 Theo docs AWS**

```
Cannot find Load Balancer <your load balancer>. Validating load balancer configuration failed.
```

**Vấn đề**: Khi Auto Scaling group launch instance, Amazon EC2 Auto Scaling cố xác nhận rằng các tài nguyên Elastic Load Balancing gắn với Auto Scaling group có tồn tại. Khi không tìm thấy một Classic Load Balancer, scaling activity thất bại và bạn nhận lỗi `Cannot find Load Balancer <your load balancer>. Validating load balancer configuration failed.`.

**Nguyên nhân 1**: Classic Load Balancer đã bị xóa.

**Cách xử lý 1**: Bạn có thể tạo Auto Scaling group mới không có load balancer đó, hoặc gỡ load balancer không còn dùng khỏi Auto Scaling group bằng console Amazon EC2 Auto Scaling hoặc lệnh [detach-load-balancers](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/detach-load-balancers.html).

**Nguyên nhân 2**: Classic Load Balancer có tồn tại, nhưng có sự cố khi chỉ định tên load balancer lúc tạo Auto Scaling group. Các tài nguyên không được tạo theo đúng thứ tự.

**Cách xử lý 2**: Tạo Auto Scaling group mới và chỉ định tên load balancer ở cuối cùng.

**💡 Giải thích thêm**

- Mục 1 và 2 cùng một khuôn: Auto Scaling kiểm tra tài nguyên ELB có tồn tại mỗi lần launch. Nếu tài nguyên đã bị xóa thì gỡ nó khỏi group (target group dùng `detach-load-balancer-target-groups`, Classic Load Balancer dùng `detach-load-balancers`); nếu tài nguyên vẫn còn thì tạo lại group và chỉ định nó ở cuối cùng.

---

## 3. Không có load balancer ACTIVE với tên đã chỉ định

**📘 Theo docs AWS**

```
There is no ACTIVE Load Balancer named <load balancer name>. Updating load balancer configuration failed.
```

**Nguyên nhân**: Load balancer được chỉ định có thể đã bị xóa.

**Cách xử lý**: Bạn có thể tạo load balancer mới rồi tạo Auto Scaling group mới, hoặc tạo Auto Scaling group mới không có load balancer.

---

## 4. EC2 instance không nằm trong VPC

**📘 Theo docs AWS**

```
EC2 instance <instance ID> is not in VPC. Updating load balancer configuration failed.
```

**Nguyên nhân**: Instance được chỉ định không tồn tại trong VPC.

**Cách xử lý**: Bạn có thể xóa load balancer gắn với instance, hoặc tạo Auto Scaling group mới.
