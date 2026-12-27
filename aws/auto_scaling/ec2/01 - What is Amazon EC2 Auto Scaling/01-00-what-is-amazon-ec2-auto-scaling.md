# What is Amazon EC2 Auto Scaling?

> Nguồn: **Amazon EC2 Auto Scaling User Guide — What is Amazon EC2 Auto Scaling?**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/what-is-amazon-ec2-auto-scaling.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm (Auto Scaling group, launch template, scaling policy…), tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các tính năng của Amazon EC2 Auto Scaling](#1-các-tính-năng-của-amazon-ec2-auto-scaling)
2. [Giá của Amazon EC2 Auto Scaling](#2-giá-của-amazon-ec2-auto-scaling)
3. [Bắt đầu](#3-bắt-đầu)
4. [Làm việc với Auto Scaling group](#4-làm-việc-với-auto-scaling-group)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling giúp bạn đảm bảo luôn có đúng số lượng Amazon EC2 instance sẵn sàng để xử lý tải cho ứng dụng của bạn. Bạn tạo ra các tập hợp EC2 instance, gọi là *Auto Scaling group*. Bạn có thể chỉ định số instance **tối thiểu** trong mỗi Auto Scaling group, và Amazon EC2 Auto Scaling đảm bảo group của bạn không bao giờ xuống dưới kích thước này. Bạn có thể chỉ định số instance **tối đa** trong mỗi Auto Scaling group, và Amazon EC2 Auto Scaling đảm bảo group của bạn không bao giờ vượt quá kích thước này. Nếu bạn chỉ định **desired capacity** (dung lượng mong muốn), dù là lúc tạo group hay bất kỳ lúc nào sau đó, Amazon EC2 Auto Scaling sẽ đảm bảo group của bạn có đúng số instance đó. Nếu bạn chỉ định **scaling policy**, Amazon EC2 Auto Scaling có thể launch hoặc terminate instance khi nhu cầu đối với ứng dụng của bạn tăng hoặc giảm.

Ví dụ, Auto Scaling group dưới đây có kích thước tối thiểu là bốn instance, desired capacity là sáu instance, và kích thước tối đa là mười hai instance. Các scaling policy mà bạn định nghĩa sẽ điều chỉnh số instance — trong phạm vi số instance tối thiểu và tối đa — dựa trên các tiêu chí bạn chỉ định.

![Sơ đồ kiến trúc cơ bản của một Auto Scaling group bên trong một VPC.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/asg-basic-arch.png)

**💡 Giải thích thêm**

Ba con số của một Auto Scaling group, lấy theo ví dụ trên:

| Tham số | Ý nghĩa | Giá trị trong ví dụ |
|---|---|---|
| **Minimum size** | Group không bao giờ có ít hơn số này | 4 |
| **Desired capacity** | Số instance mà group được giữ ở hiện tại | 6 |
| **Maximum size** | Group không bao giờ có nhiều hơn số này | 12 |

Scaling policy chỉ được phép đẩy số instance lên/xuống **trong khoảng** 4–12; desired capacity là con số mà Auto Scaling sẽ luôn cố giữ đúng.

---

## 1. Các tính năng của Amazon EC2 Auto Scaling

**📘 Theo docs AWS**

Với Amazon EC2 Auto Scaling, các EC2 instance của bạn được tổ chức thành các Auto Scaling group để có thể được xử lý như một **đơn vị logic** cho mục đích scaling và quản lý. Auto Scaling group dùng **launch template** (hoặc **launch configuration**) làm template cấu hình cho các EC2 instance của nó.

Sau đây là các tính năng chính của Amazon EC2 Auto Scaling:

**Giám sát health của các instance đang chạy**
Amazon EC2 Auto Scaling tự động giám sát health (tình trạng sức khỏe) và tính sẵn sàng của các instance bằng EC2 health check, và thay thế các instance đã bị terminate hoặc bị suy giảm (impaired) để duy trì desired capacity của bạn.

**Custom health check**
Ngoài các health check có sẵn, bạn có thể định nghĩa custom health check riêng cho ứng dụng của mình để xác minh rằng ứng dụng đang phản hồi như mong đợi. Nếu một instance không vượt qua custom health check của bạn, nó sẽ tự động được thay thế để duy trì desired capacity.

**Cân bằng capacity giữa các Availability Zone**
Bạn có thể chỉ định nhiều Availability Zone cho Auto Scaling group, và Amazon EC2 Auto Scaling sẽ phân bố instance đều giữa các Availability Zone khi group scale. Điều này mang lại tính sẵn sàng cao (high availability) và khả năng phục hồi (resiliency) bằng cách bảo vệ ứng dụng khỏi sự cố tại một địa điểm duy nhất.

**Nhiều instance type và nhiều purchase option**
Trong cùng một Auto Scaling group, bạn có thể launch nhiều instance type và nhiều purchase option (Spot và On-Demand Instance), cho phép tối ưu chi phí nhờ dùng Spot Instance. Bạn cũng có thể tận dụng chiết khấu của Reserved Instance và Savings Plans bằng cách dùng chúng kết hợp với On-Demand Instance trong group.

**Tự động thay thế Spot Instance**
Nếu group có Spot Instance, Amazon EC2 Auto Scaling có thể tự động yêu cầu Spot capacity thay thế khi Spot Instance của bạn bị gián đoạn (interrupted). Thông qua **Capacity Rebalancing**, Amazon EC2 Auto Scaling cũng có thể giám sát và chủ động thay thế các Spot Instance đang có nguy cơ cao bị gián đoạn.

**Load balancing**
Bạn có thể dùng tính năng load balancing và health check của Elastic Load Balancing để đảm bảo traffic của ứng dụng được phân phối đều đến các instance khỏe mạnh (healthy). Mỗi khi instance được launch hoặc terminate, Amazon EC2 Auto Scaling tự động register và deregister instance đó khỏi load balancer.

**Khả năng mở rộng (Scalability)**
Amazon EC2 Auto Scaling cũng cung cấp nhiều cách để bạn scale Auto Scaling group. Dùng auto scaling cho phép bạn duy trì tính sẵn sàng của ứng dụng và giảm chi phí bằng cách thêm capacity để xử lý tải đỉnh và bớt capacity khi nhu cầu thấp hơn. Bạn cũng có thể điều chỉnh kích thước Auto Scaling group thủ công khi cần.

**Instance refresh**
Tính năng instance refresh cung cấp cơ chế cập nhật instance theo kiểu **cuốn chiếu (rolling)** khi bạn cập nhật AMI hoặc launch template. Bạn cũng có thể dùng cách tiếp cận theo giai đoạn, gọi là **canary deployment**, để thử AMI hoặc launch template mới trên một nhóm nhỏ instance trước khi triển khai ra toàn bộ group.

**Lifecycle hook**
Lifecycle hook hữu ích để định nghĩa các hành động tùy chỉnh được gọi khi instance mới được launch hoặc trước khi instance bị terminate. Tính năng này đặc biệt hữu ích để xây dựng kiến trúc hướng sự kiện (event-driven architecture), nhưng nó cũng giúp bạn quản lý instance trong suốt vòng đời của chúng.

**Hỗ trợ workload có trạng thái (stateful)**
Lifecycle hook cũng cung cấp cơ chế để lưu lại trạng thái (persist state) khi shut down. Để đảm bảo tính liên tục cho ứng dụng stateful, bạn cũng có thể dùng **scale-in protection** hoặc **custom termination policy** để ngăn các instance đang chạy tiến trình dài bị terminate sớm.

Để biết thêm về lợi ích của Amazon EC2 Auto Scaling, xem [Auto Scaling benefits for application architecture](01-01-auto-scaling-benefits.md) (bản dịch: [01-01-auto-scaling-benefits.md](01-01-auto-scaling-benefits.md)).

**💡 Giải thích thêm**

Gom các tính năng trên theo mục đích:

| Mục đích | Tính năng |
|---|---|
| Giữ đủ instance khỏe | Giám sát health, custom health check, tự động thay thế Spot Instance |
| Chịu lỗi theo vị trí | Cân bằng capacity giữa các Availability Zone |
| Tối ưu chi phí | Nhiều instance type / purchase option (Spot, On-Demand, kết hợp Reserved Instance và Savings Plans), scaling |
| Phân phối traffic | Load balancing (tự register/deregister với load balancer) |
| Cập nhật phiên bản | Instance refresh (rolling, canary deployment) |
| Can thiệp vào vòng đời instance | Lifecycle hook, scale-in protection, custom termination policy |

---

## 2. Giá của Amazon EC2 Auto Scaling

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling **không tính thêm phí**, nên rất dễ để dùng thử và xem nó mang lại lợi ích gì cho kiến trúc AWS của bạn. Bạn chỉ trả tiền cho các tài nguyên AWS (ví dụ: EC2 instance, EBS volume và CloudWatch alarm) mà bạn sử dụng.

---

## 3. Bắt đầu

**📘 Theo docs AWS**

Để bắt đầu, hãy hoàn thành tutorial [Create your first Auto Scaling group](../03%20-%20Get%20started/03-01-tutorial-create-your-first-auto-scaling-group.md) để tạo một Auto Scaling group và xem nó phản ứng thế nào khi một instance trong group bị terminate.

---

## 4. Làm việc với Auto Scaling group

**📘 Theo docs AWS**

Bạn có thể tạo, truy cập và quản lý Auto Scaling group bằng bất kỳ giao diện nào sau đây:

- **AWS Management Console** – Cung cấp giao diện web để truy cập Auto Scaling group. Nếu đã đăng ký tài khoản AWS, bạn có thể truy cập Auto Scaling group bằng cách đăng nhập AWS Management Console, dùng ô tìm kiếm trên thanh điều hướng để tìm **Auto Scaling groups**, rồi chọn **Auto Scaling groups**.
- **AWS Command Line Interface (AWS CLI)** – Cung cấp lệnh cho nhiều dịch vụ AWS, hỗ trợ Windows, macOS và Linux. Để bắt đầu, xem [Prepare to use the AWS CLI](../02%20-%20Set%20up/02-00-set-up.md#1-chuẩn-bị-dùng-aws-cli). Để biết thêm, xem [autoscaling](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/) trong *AWS CLI Command Reference*.
- **AWS Tools for Windows PowerShell** – Cung cấp lệnh cho nhiều sản phẩm AWS, dành cho người viết script trong môi trường PowerShell. Để bắt đầu, xem [AWS Tools for PowerShell User Guide](https://docs.aws.amazon.com/powershell/latest/userguide/). Để biết thêm, xem [AWS Tools for PowerShell Cmdlet Reference](https://docs.aws.amazon.com/powershell/latest/reference/Index.html).
- **AWS SDKs** – Cung cấp các API operation theo từng ngôn ngữ và lo giúp nhiều chi tiết kết nối, như tính chữ ký (signature), retry request và xử lý lỗi. Để biết thêm, xem [AWS SDKs](https://aws.amazon.com/developer/tools/#SDKs).
- **Query API** – Cung cấp các API action cấp thấp mà bạn gọi bằng HTTPS request. Dùng Query API là cách trực tiếp nhất để truy cập dịch vụ AWS. Tuy nhiên, ứng dụng của bạn phải tự xử lý các chi tiết cấp thấp như tạo hash để ký request và xử lý lỗi. Để biết thêm, xem [Amazon EC2 Auto Scaling API Reference](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/).
- **CloudFormation** – Hỗ trợ tạo Auto Scaling group bằng CloudFormation template. Để biết thêm, xem [Create Auto Scaling groups with AWS CloudFormation](../11%20-%20Work%20with%20other%20services/11-04-creating-auto-scaling-groups-with-cloudformation.md).

Để kết nối tới một dịch vụ AWS bằng code, bạn dùng một **endpoint**. Thông tin về endpoint cho các lời gọi tới Amazon EC2 Auto Scaling, xem [Amazon EC2 Auto Scaling endpoints and quotas](https://docs.aws.amazon.com/general/latest/gr/as.html) trong *AWS General Reference*.

**💡 Giải thích thêm**

| Giao diện | Khi nào hợp |
|---|---|
| Console | Thao tác tay qua web |
| AWS CLI / PowerShell | Gõ lệnh hoặc viết script |
| AWS SDKs | Gọi từ code ứng dụng; SDK lo phần ký request, retry, xử lý lỗi |
| Query API | Gọi HTTPS trực tiếp; trực tiếp nhất nhưng phải tự ký request và xử lý lỗi |
| CloudFormation | Mô tả Auto Scaling group trong template |
