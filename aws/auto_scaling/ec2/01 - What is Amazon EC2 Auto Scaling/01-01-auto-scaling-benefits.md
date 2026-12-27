# Auto Scaling benefits for application architecture

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Auto Scaling benefits for application architecture**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/auto-scaling-benefits.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm (Auto Scaling group, Availability Zone, Capacity Rebalancing…) giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [01-00-what-is-amazon-ec2-auto-scaling.md](01-00-what-is-amazon-ec2-auto-scaling.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Ví dụ: Đáp ứng nhu cầu thay đổi](#1-ví-dụ-đáp-ứng-nhu-cầu-thay-đổi)
2. [Ví dụ: Kiến trúc web app](#2-ví-dụ-kiến-trúc-web-app)
3. [Ví dụ: Phân bố instance giữa các Availability Zone](#3-ví-dụ-phân-bố-instance-giữa-các-availability-zone)
   - [3.1 Phân bố instance](#31-phân-bố-instance)
   - [3.2 Các hoạt động rebalancing](#32-các-hoạt-động-rebalancing)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Thêm Amazon EC2 Auto Scaling vào kiến trúc ứng dụng là một cách để tận dụng tối đa lợi ích của AWS Cloud. Khi dùng Amazon EC2 Auto Scaling, ứng dụng của bạn có được các lợi ích sau:

- **Khả năng chịu lỗi (fault tolerance) tốt hơn.** Amazon EC2 Auto Scaling có thể phát hiện khi một instance unhealthy, terminate nó, và launch một instance khác để thay thế. Bạn cũng có thể cấu hình Amazon EC2 Auto Scaling dùng nhiều Availability Zone. Nếu một Availability Zone không khả dụng, Amazon EC2 Auto Scaling có thể launch instance ở zone khác để bù lại.
- **Tính sẵn sàng (availability) tốt hơn.** Amazon EC2 Auto Scaling giúp đảm bảo ứng dụng luôn có đúng lượng capacity để xử lý nhu cầu traffic hiện tại.
- **Quản lý chi phí tốt hơn.** Amazon EC2 Auto Scaling có thể tăng và giảm capacity một cách động khi cần. Vì bạn trả tiền cho các EC2 instance mình dùng, bạn tiết kiệm được tiền bằng cách launch instance khi cần và terminate chúng khi không cần.

---

## 1. Ví dụ: Đáp ứng nhu cầu thay đổi

**📘 Theo docs AWS**

Để minh họa một số lợi ích của Amazon EC2 Auto Scaling, hãy xét một web application cơ bản chạy trên AWS. Ứng dụng này cho phép nhân viên tìm phòng họp mà họ muốn dùng. Vào đầu tuần và cuối tuần, mức sử dụng ứng dụng rất thấp. Vào giữa tuần, nhiều nhân viên đặt lịch họp hơn, nên nhu cầu đối với ứng dụng tăng đáng kể.

Biểu đồ sau cho thấy lượng capacity của ứng dụng được sử dụng trong một tuần.

![Ví dụ về nhu cầu capacity của một ứng dụng.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/capacity-example-diagram.png)

Theo truyền thống, có hai cách để lên kế hoạch cho những thay đổi capacity này. Cách thứ nhất là thêm đủ server để ứng dụng **luôn** có đủ capacity đáp ứng nhu cầu. Tuy nhiên, nhược điểm của cách này là có những ngày ứng dụng không cần nhiều capacity như vậy. Capacity dư thừa bị bỏ không và, về bản chất, làm tăng chi phí duy trì ứng dụng.

![Ví dụ cho thấy mua nhiều capacity hơn mức cần có thể không hiệu quả về chi phí.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/capacity-example-over-diagram.png)

Cách thứ hai là có đủ capacity để xử lý nhu cầu **trung bình** của ứng dụng. Cách này rẻ hơn, vì bạn không mua thiết bị mà chỉ thỉnh thoảng mới dùng. Tuy nhiên, bạn có nguy cơ tạo ra trải nghiệm khách hàng kém khi nhu cầu vượt quá capacity của ứng dụng.

![Ví dụ cho thấy mua ít capacity hơn mức cần có thể gây trải nghiệm khách hàng kém.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/capacity-example-under-diagram.png)

Khi thêm Amazon EC2 Auto Scaling vào ứng dụng này, bạn có thêm lựa chọn thứ ba. Bạn có thể thêm instance mới cho ứng dụng chỉ khi cần thiết, và terminate chúng khi không còn cần. Vì Amazon EC2 Auto Scaling dùng EC2 instance, bạn chỉ phải trả cho những instance bạn dùng, vào lúc bạn dùng. Giờ bạn có một kiến trúc tiết kiệm chi phí, mang lại trải nghiệm khách hàng tốt nhất trong khi giảm thiểu chi phí.

![Ví dụ cho thấy Amazon EC2 Auto Scaling có thể điều chỉnh capacity khi cần.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/capacity-example-with-as-diagram.png)

**💡 Giải thích thêm**

So sánh ba cách trong ví dụ:

| Cách | Ưu điểm | Nhược điểm |
|---|---|---|
| 1. Đủ server cho lúc đỉnh | Luôn đủ capacity | Những ngày thấp điểm capacity bị bỏ không → tốn tiền |
| 2. Đủ server cho mức trung bình | Rẻ hơn | Lúc đỉnh thiếu capacity → trải nghiệm khách hàng kém |
| 3. Dùng Amazon EC2 Auto Scaling | Thêm instance khi cần, terminate khi hết cần; chỉ trả cho lúc dùng | — |

---

## 2. Ví dụ: Kiến trúc web app

**📘 Theo docs AWS**

Trong một kịch bản web app phổ biến, bạn chạy nhiều bản sao của app cùng lúc để đáp ứng lượng traffic của khách hàng. Các bản sao này được host trên các EC2 instance giống hệt nhau (cloud server), mỗi instance xử lý request của khách hàng.

Amazon EC2 Auto Scaling thay bạn quản lý việc launch và terminate các EC2 instance này. Bạn định nghĩa một tập tiêu chí (ví dụ một Amazon CloudWatch alarm) quyết định khi nào Auto Scaling group launch hoặc terminate EC2 instance. Thêm Auto Scaling group vào kiến trúc mạng giúp ứng dụng có tính sẵn sàng cao hơn và chịu lỗi tốt hơn.

![Kiến trúc ba tầng (three tier) cơ bản với một Auto Scaling group.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/sample-3-tier-architecture-auto-scaling-diagram.png)

Bạn có thể tạo bao nhiêu Auto Scaling group tùy nhu cầu. Ví dụ, bạn có thể tạo một Auto Scaling group cho mỗi tầng (tier).

Để phân phối traffic giữa các instance trong Auto Scaling group, bạn có thể đưa một load balancer vào kiến trúc. Để biết thêm, xem [Elastic Load Balancing](../11%20-%20Work%20with%20other%20services/11-06-00-autoscaling-load-balancer.md).

---

## 3. Ví dụ: Phân bố instance giữa các Availability Zone

**📘 Theo docs AWS**

Availability Zone là các địa điểm tách biệt (isolated) bên trong một AWS Region. Mỗi Region có nhiều Availability Zone, được thiết kế để mang lại tính sẵn sàng cao cho Region đó. Các Availability Zone độc lập với nhau, do đó bạn tăng tính sẵn sàng của ứng dụng khi thiết kế ứng dụng dùng nhiều zone. Để biết thêm, xem [Resilience in Amazon EC2 Auto Scaling](../12%20-%20Security/12-02-disaster-recovery-resiliency.md).

Một Availability Zone được xác định bằng mã AWS Region theo sau là một chữ cái định danh (ví dụ `us-east-1a`). Nếu bạn tự tạo VPC và subnet thay vì dùng default VPC, bạn có thể định nghĩa một hoặc nhiều subnet trong mỗi Availability Zone. Mỗi subnet phải nằm trọn trong một Availability Zone và không thể trải qua nhiều zone. Để biết thêm, xem [How Amazon VPC works](https://docs.aws.amazon.com/vpc/latest/userguide/how-it-works.html) trong *Amazon VPC User Guide*.

Khi tạo Auto Scaling group, bạn phải chọn VPC và các subnet nơi bạn sẽ triển khai Auto Scaling group. Amazon EC2 Auto Scaling tạo instance trong các subnet bạn đã chọn. Vì vậy, mỗi instance gắn với một Availability Zone cụ thể do Amazon EC2 Auto Scaling chọn. Khi launch instance, Amazon EC2 Auto Scaling cố gắng phân bố chúng đều giữa các zone để có tính sẵn sàng và độ tin cậy cao.

Hình sau cho thấy tổng quan về kiến trúc nhiều tầng (multi-tier) được triển khai trên ba Availability Zone.

![Một Auto Scaling group điển hình trải trên ba Availability Zone.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/sample-3-tier-architecture-with-azs-diagram.png)

**💡 Giải thích thêm**

Quan hệ chứa nhau theo đoạn trên: **Region** ⊃ nhiều **Availability Zone** (vd `us-east-1a`) ⊃ một hoặc nhiều **subnet** (mỗi subnet chỉ thuộc đúng một zone). Bạn chọn subnet cho Auto Scaling group → zone của mỗi instance được quyết định qua subnet nó được đặt vào.

### 3.1 Phân bố instance

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling tự động cố gắng duy trì số instance **tương đương nhau** ở mỗi Availability Zone đang được bật (enabled). Amazon EC2 Auto Scaling làm điều này bằng cách thử launch instance mới vào Availability Zone có **ít instance nhất**. Nếu Availability Zone đó có nhiều subnet được chọn, Amazon EC2 Auto Scaling thử launch instance vào subnet có **nhiều địa chỉ IP còn trống nhất** trong Availability Zone đó. Tuy nhiên, nếu lần thử thất bại, Amazon EC2 Auto Scaling sẽ thử launch instance ở một Availability Zone khác cho đến khi thành công.

Trong trường hợp một Availability Zone trở nên unhealthy hoặc không khả dụng, việc phân bố instance giữa các Availability Zone có thể bị lệch. Khi Availability Zone đó phục hồi, Amazon EC2 Auto Scaling tự động rebalance (cân bằng lại) Auto Scaling group. Nó làm điều này bằng cách launch instance ở các Availability Zone đang bật có ít instance nhất và terminate instance ở nơi khác.

**💡 Giải thích thêm**

Thứ tự chọn chỗ đặt instance mới, theo đoạn trên:

1. Chọn Availability Zone có ít instance nhất.
2. Trong zone đó, chọn subnet có nhiều IP còn trống nhất.
3. Nếu launch thất bại → thử zone khác cho đến khi thành công.

### 3.2 Các hoạt động rebalancing

**📘 Theo docs AWS**

Các hoạt động rebalancing chia làm hai loại: **Availability Zone rebalancing** và **capacity rebalancing**.

**Availability Zone rebalancing**

Sau khi một số hành động xảy ra, Auto Scaling group của bạn có thể bị mất cân bằng giữa các Availability Zone. Amazon EC2 Auto Scaling bù lại bằng cách rebalance các Availability Zone. Các hành động sau có thể dẫn đến hoạt động rebalancing:

- Bạn thay đổi các Availability Zone gắn với Auto Scaling group.
- Bạn chủ động terminate hoặc detach instance, hoặc đưa instance vào trạng thái standby, và sau đó group bị mất cân bằng.
- Một Availability Zone trước đó thiếu capacity nay đã phục hồi và có thêm capacity.
- Một Availability Zone trước đó có giá Spot cao hơn mức giá tối đa (maximum price) của bạn, nay có giá Spot thấp hơn mức giá tối đa.

Khi rebalance, Amazon EC2 Auto Scaling **launch instance mới trước khi terminate các instance cũ**. Bằng cách này, rebalancing không làm ảnh hưởng đến hiệu năng hay tính sẵn sàng của ứng dụng.

Vì Amazon EC2 Auto Scaling cố launch instance mới trước khi terminate instance cũ, việc group đang ở hoặc gần maximum capacity đã chỉ định có thể cản trở hoặc chặn hoàn toàn các hoạt động rebalancing.

Để tránh vấn đề này, hệ thống có thể **tạm thời vượt quá** maximum capacity đã chỉ định của group trong một hoạt động rebalancing. Mặc định, nó có thể vượt quá một biên độ là **10 phần trăm hoặc một instance, tùy giá trị nào lớn hơn**. Biên độ này chỉ được nới ra nếu group đang ở hoặc gần maximum capacity và cần rebalance. Việc nới chỉ kéo dài trong thời gian cần thiết để rebalance group (thường là vài phút).

Ngoài ra, bạn có thể đặt ngưỡng (threshold) cho Auto Scaling group bằng một **instance maintenance policy**, khi đó group chỉ có thể tăng hoặc giảm capacity trong phạm vi ngưỡng đó. Bằng cách này, bạn kiểm soát được tốc độ group tự rebalance. Để biết thêm, xem [Instance maintenance policies](../07%20-%20Auto%20Scaling%20groups/07-06-00-ec2-auto-scaling-instance-maintenance-policy.md).

**Capacity Rebalancing**

Bạn có thể bật Capacity Rebalancing cho Auto Scaling group khi dùng Spot Instance. Tính năng này cho phép Amazon EC2 Auto Scaling cố launch một Spot Instance mỗi khi Amazon EC2 báo rằng một Spot Instance đang có nguy cơ cao bị gián đoạn. Sau khi launch instance mới, nó mới terminate instance cũ. Để biết thêm, xem [Capacity Rebalancing in Auto Scaling to replace at-risk Spot Instances](../11%20-%20Work%20with%20other%20services/11-01-00-ec2-auto-scaling-capacity-rebalancing.md).

**💡 Giải thích thêm**

| | Availability Zone rebalancing | Capacity Rebalancing |
|---|---|---|
| Kích hoạt bởi | Group bị lệch giữa các zone (đổi zone, terminate/detach/standby, zone hồi phục capacity, giá Spot xuống dưới maximum price) | Amazon EC2 báo một Spot Instance có nguy cơ cao bị gián đoạn |
| Áp dụng cho | Auto Scaling group nói chung | Group dùng Spot Instance, phải bật |
| Thứ tự | Launch mới trước, terminate cũ sau | Launch mới trước, terminate cũ sau |
