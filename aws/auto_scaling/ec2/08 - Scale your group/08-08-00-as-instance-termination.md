# Control which Auto Scaling instances terminate during scale in

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Control which Auto Scaling instances terminate during scale in**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-instance-termination.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Termination policy*, *scale in event*, *instance refresh*, *rebalancing*, *instance scale-in protection* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-00-scale-your-group.md](08-00-scale-your-group.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Khi nào Amazon EC2 Auto Scaling dùng termination policy](#1-khi-nào-amazon-ec2-auto-scaling-dùng-termination-policy)
   - [1.1 Scale in event](#11-scale-in-event)
   - [1.2 Instance refresh](#12-instance-refresh)
   - [1.3 Cân bằng lại Availability Zone](#13-cân-bằng-lại-availability-zone)
2. [Các trang con](#2-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling dùng termination policy để quyết định thứ tự terminate instance. Bạn có thể dùng policy định sẵn hoặc tạo custom policy để đáp ứng yêu cầu cụ thể. Bằng cách dùng custom policy hoặc instance scale in protection, bạn cũng có thể ngăn Auto Scaling group terminate các instance chưa sẵn sàng để terminate.

---

## 1. Khi nào Amazon EC2 Auto Scaling dùng termination policy

**📘 Theo docs AWS**

Các phần sau mô tả những kịch bản Amazon EC2 Auto Scaling dùng termination policy.

### 1.1 Scale in event

**📘 Theo docs AWS**

Một scale in event xảy ra khi có giá trị desired capacity mới của Auto Scaling group thấp hơn current capacity của group.

Scale in event xảy ra trong các kịch bản sau:

- Khi dùng dynamic scaling policy và kích thước group giảm do thay đổi giá trị của metric
- Khi dùng scheduled scaling và kích thước group giảm do một scheduled action
- Khi bạn giảm kích thước group thủ công

Ví dụ sau cho thấy cách termination policy hoạt động khi có scale in event.

1. Auto Scaling group trong ví dụ này có một instance type, hai Availability Zone, và desired capacity là hai instance. Nó cũng có một dynamic scaling policy thêm và gỡ instance khi mức sử dụng tài nguyên tăng hoặc giảm. Hai instance trong group này được phân bố qua hai Availability Zone như sơ đồ sau.

   ![Một Auto Scaling group cơ bản với hai instance.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/termination-policy-default-diagram.png)
2. Khi Auto Scaling group scale out, Amazon EC2 Auto Scaling launch một instance mới. Auto Scaling group giờ có ba instance, phân bố qua hai Availability Zone như sơ đồ sau.

   ![Một Auto Scaling group sau khi scale out thêm một instance.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/termination-policy-default-2-diagram.png)
3. Khi Auto Scaling group scale in, Amazon EC2 Auto Scaling terminate một trong các instance.
4. Nếu bạn không gán termination policy cụ thể cho group, Amazon EC2 Auto Scaling dùng default termination policy. Nó chọn Availability Zone có hai instance, và terminate instance được launch từ launch configuration, từ launch template khác, hoặc từ version cũ nhất của launch template hiện tại. Nếu các instance được launch từ cùng launch template và version, Amazon EC2 Auto Scaling chọn instance gần giờ tính tiền kế tiếp nhất và terminate nó.

   ![Một Auto Scaling group sau khi scale in bớt một instance.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/termination-policy-default-3-diagram.png)

**💡 Giải thích thêm**

```
AZ-a: 1 instance, AZ-b: 1 instance          (desired 2)
scale out → AZ-a: 2, AZ-b: 1                (desired 3)
scale in  → chọn AZ có nhiều instance hơn (AZ-a)
          → trong AZ đó: instance cấu hình cũ (launch configuration / launch template khác / version cũ nhất)
          → nếu như nhau: instance gần giờ tính tiền kế tiếp nhất
```

### 1.2 Instance refresh

**📘 Theo docs AWS**

Bạn có thể bắt đầu instance refresh để cập nhật các instance trong Auto Scaling group. Trong quá trình instance refresh, Amazon EC2 Auto Scaling terminate các instance trong group rồi launch instance thay thế cho các instance đã bị terminate. Termination policy của Auto Scaling group kiểm soát instance nào được thay thế trước.

### 1.3 Cân bằng lại Availability Zone

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling cân bằng capacity đều giữa các Availability Zone được bật cho Auto Scaling group. Việc này giúp giảm tác động khi một Availability Zone gặp sự cố. Nếu phân bố capacity giữa các Availability Zone mất cân bằng, Amazon EC2 Auto Scaling cân bằng lại Auto Scaling group bằng cách launch instance ở các Availability Zone được bật có ít instance nhất và terminate instance ở nơi khác. Termination policy kiểm soát instance nào được ưu tiên terminate trước.

Có một số lý do khiến phân bố instance giữa các Availability Zone có thể mất cân bằng.

**Gỡ instance**

Nếu bạn detach instance khỏi Auto Scaling group, đưa instance vào standby, hoặc terminate instance một cách tường minh và giảm desired capacity (việc này ngăn launch instance thay thế), group có thể trở nên mất cân bằng. Nếu điều này xảy ra, Amazon EC2 Auto Scaling bù lại bằng cách cân bằng lại các Availability Zone.

**Dùng Availability Zone khác với chỉ định ban đầu**

Nếu bạn mở rộng Auto Scaling group để bao gồm thêm Availability Zone, hoặc thay đổi Availability Zone được dùng, Amazon EC2 Auto Scaling launch instance ở các Availability Zone mới và terminate instance ở các zone khác để giúp đảm bảo Auto Scaling group trải đều qua các Availability Zone.

**Sự cố về tính khả dụng**

Sự cố về tính khả dụng rất hiếm. Tuy nhiên, nếu một Availability Zone trở nên không khả dụng rồi phục hồi sau đó, Auto Scaling group có thể mất cân bằng giữa các Availability Zone. Amazon EC2 Auto Scaling cố gắng cân bằng lại group dần dần, và việc cân bằng lại có thể terminate instance ở các zone khác.

Ví dụ, hãy tưởng tượng bạn có một Auto Scaling group có một instance type, hai Availability Zone, và desired capacity là hai instance. Trong tình huống một Availability Zone hỏng, Amazon EC2 Auto Scaling tự động launch một instance mới ở Availability Zone khỏe mạnh để thay thế instance ở Availability Zone không khỏe mạnh. Sau đó, khi Availability Zone không khỏe mạnh trở lại trạng thái khỏe mạnh, Amazon EC2 Auto Scaling tự động launch một instance mới ở zone này, và đến lượt nó terminate một instance ở zone không bị ảnh hưởng.

> **Lưu ý**
> Khi cân bằng lại, Amazon EC2 Auto Scaling launch instance mới **trước** khi terminate instance cũ, để việc cân bằng lại không làm ảnh hưởng hiệu năng hay tính khả dụng của ứng dụng.
>
> Vì Amazon EC2 Auto Scaling cố launch instance mới trước khi terminate instance cũ, việc đang ở hoặc gần maximum capacity chỉ định có thể cản trở hoặc dừng hoàn toàn các hoạt động cân bằng lại. Để tránh vấn đề này, hệ thống có thể tạm thời vượt maximum capacity chỉ định của group một biên độ 10% (hoặc một biên độ một instance, tùy cái nào lớn hơn) trong một hoạt động cân bằng lại. Biên độ chỉ được mở rộng nếu group ở hoặc gần maximum capacity và cần cân bằng lại, do người dùng yêu cầu đổi zone hoặc để bù cho vấn đề tính khả dụng của zone. Việc mở rộng chỉ kéo dài trong thời gian cần để cân bằng lại group.

**💡 Giải thích thêm**

| Nguyên nhân mất cân bằng | Ví dụ của trang |
|---|---|
| Gỡ instance | Detach, standby, terminate kèm giảm desired capacity |
| Đổi/thêm Availability Zone | Mở rộng group sang zone mới |
| Sự cố zone | Zone hỏng → thay instance sang zone khỏe; zone phục hồi → launch lại ở đó, terminate ở zone kia |

Cân bằng lại = **launch trước, terminate sau**; được tạm vượt max thêm max(10%, 1 instance) nếu đang ở/gần max.

---

## 2. Các trang con

- [08-08-01 — Configure termination policies for Amazon EC2 Auto Scaling](08-08-01-00-ec2-auto-scaling-termination-policies.md)
- [08-08-02 — Create a custom termination policy with Lambda](08-08-02-lambda-custom-termination-policy.md)
- [08-08-03 — Use instance scale-in protection to control instance termination](08-08-03-ec2-auto-scaling-instance-protection.md)
- [08-08-04 — Design your applications to gracefully handle instance termination](08-08-04-gracefully-handle-instance-termination.md)
