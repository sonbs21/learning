# Amazon EC2 Auto Scaling lifecycle hooks

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Amazon EC2 Auto Scaling lifecycle hooks**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/lifecycle-hooks.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ *lifecycle hook*, *lifecycle action*, *wait state*, *heartbeat timeout* và tên API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-00-auto-scaling-groups.md](07-00-auto-scaling-groups.md)

---

## Mục lục

0. [Phần mở đầu: lifecycle hook là gì](#0-phần-mở-đầu-lifecycle-hook-là-gì)
1. [Lifecycle hook có trong những tình huống nào](#1-lifecycle-hook-có-trong-những-tình-huống-nào)
2. [Cân nhắc và giới hạn](#2-cân-nhắc-và-giới-hạn)
3. [Tài nguyên liên quan](#3-tài-nguyên-liên-quan)
4. [Các trang con](#4-các-trang-con)

---

## 0. Phần mở đầu: lifecycle hook là gì

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling cho phép bạn thêm lifecycle hook vào Auto Scaling group. Các hook này cho phép bạn xây dựng giải pháp nhận biết được các sự kiện trong vòng đời instance của Auto Scaling, rồi thực hiện một hành động tùy chỉnh (custom action) trên instance khi sự kiện vòng đời tương ứng xảy ra. Lifecycle hook cung cấp một khoảng thời gian xác định (mặc định **một giờ**) để chờ hành động hoàn tất trước khi instance chuyển sang trạng thái tiếp theo.

Ví dụ về cách dùng lifecycle hook với instance của Auto Scaling:

- Khi có sự kiện scale out, instance mới launch hoàn tất quá trình khởi động và chuyển sang trạng thái chờ (wait state). Trong khi instance ở wait state, nó chạy một script để tải và cài các gói phần mềm cần cho ứng dụng, đảm bảo instance sẵn sàng hoàn toàn trước khi bắt đầu nhận traffic. Khi script cài phần mềm xong, nó gửi lệnh **complete-lifecycle-action** để tiếp tục.
- Khi có sự kiện scale in, lifecycle hook tạm dừng instance trước khi nó bị terminate và gửi cho bạn thông báo qua Amazon EventBridge. Trong khi instance ở wait state, bạn có thể gọi một AWS Lambda function hoặc kết nối vào instance để tải log hay dữ liệu khác trước khi instance bị terminate hẳn.

Một cách dùng lifecycle hook phổ biến là kiểm soát thời điểm instance được đăng ký với Elastic Load Balancing. Bằng cách thêm một launch lifecycle hook vào Auto Scaling group, bạn có thể đảm bảo bootstrap script đã chạy thành công và ứng dụng trên instance đã sẵn sàng nhận traffic trước khi instance được đăng ký vào load balancer ở cuối lifecycle hook.

**💡 Giải thích thêm**

- Lifecycle hook = một **điểm dừng** chèn vào lúc instance đang launch hoặc đang terminate. Instance đứng ở wait state để bạn làm việc riêng, rồi mới đi tiếp.
- Thời gian chờ mặc định: **1 giờ**.
- Hai ví dụ trong trang:

| Lúc | Instance dừng để | Kết thúc bằng |
|---|---|---|
| Scale out (launch) | Chạy script cài phần mềm, sẵn sàng rồi mới nhận traffic | Script gửi `complete-lifecycle-action` |
| Scale in (terminate) | Gọi Lambda hoặc vào instance lấy log/dữ liệu trước khi instance bị terminate hẳn | Hoàn tất action |

- Cách dùng phổ biến: dùng launch hook để chắc chắn app đã sẵn sàng **trước** khi instance được đăng ký vào load balancer.

---

## 1. Lifecycle hook có trong những tình huống nào

**📘 Theo docs AWS**

Bảng sau liệt kê các lifecycle hook có sẵn cho các tình huống khác nhau.

| Sự kiện | Launch hoặc terminate instance¹ | [Maximum Instance Lifetime](../09%20-%20Replace%20your%20instances/09-02-asg-max-instance-lifetime.md): instance thay thế | [Instance Refresh](../09%20-%20Replace%20your%20instances/09-01-00-asg-instance-refresh.md): instance thay thế | [Capacity Rebalancing](../11%20-%20Work%20with%20other%20services/11-01-00-ec2-auto-scaling-capacity-rebalancing.md): instance thay thế | [Warm Pools](07-08-00-ec2-auto-scaling-warm-pools.md): instance vào và ra khỏi warm pool |
|---|---|---|---|---|---|
| Instance launching | ✓ | ✓ | ✓ | ✓ | ✓ |
| Instance terminating | ✓ | ✓ | ✓ | ✓ | ✓ |

¹ Áp dụng cho mọi lần launch và terminate, dù được khởi tạo tự động hay thủ công, ví dụ khi bạn gọi thao tác `SetDesiredCapacity` hoặc `TerminateInstanceInAutoScalingGroup`. **Không** áp dụng khi bạn attach hoặc detach instance, đưa instance vào và ra khỏi chế độ standby, hoặc xóa group với tùy chọn force delete.

**💡 Giải thích thêm**

- Hook launch và hook terminate chạy trong **mọi** tình huống ở bảng, cả tự động lẫn thủ công.
- Ngoại lệ (hook **không** chạy): attach/detach instance, vào/ra standby, force delete group.

---

## 2. Cân nhắc và giới hạn

**📘 Theo docs AWS**

Khi làm việc với lifecycle hook, hãy lưu ý các điểm và giới hạn sau:

- Amazon EC2 Auto Scaling có vòng đời riêng để hỗ trợ quản lý Auto Scaling group. Vòng đời này khác với vòng đời của các EC2 instance khác. Để biết thêm, xem [Amazon EC2 Auto Scaling instance lifecycle](../01%20-%20What%20is%20Amazon%20EC2%20Auto%20Scaling/01-02-instance-lifecycle.md). Instance trong warm pool cũng có vòng đời riêng, như mô tả trong [Lifecycle state transitions for instances in a warm pool](07-08-01-warm-pool-instance-lifecycle.md#1-chuyển-trạng-thái-vòng-đời-của-instance-trong-warm-pool).
- Nếu bạn cấu hình warm pool cho Auto Scaling group, Amazon EC2 Auto Scaling stop hoặc hibernate từng instance khi nó vào warm pool. Hành động stop hoặc hibernate **không** chờ user data chạy xong. Để giữ instance lại cho tới khi bootstrap script hoàn tất, hãy dùng lifecycle hook cho lifecycle action `EC2_INSTANCE_LAUNCHING`. Để biết thêm, xem [Use lifecycle hooks with a warm pool in Auto Scaling group](07-08-01-warm-pool-instance-lifecycle.md).
- Mặc định, termination lifecycle hook hoạt động theo kiểu **best-effort**. Nếu một termination lifecycle hook bị timeout hoặc bị abandon, Amazon EC2 Auto Scaling tiếp tục terminate instance ngay lập tức. Bạn có thể kết hợp termination lifecycle hook với instance lifecycle policy để giữ lại instance (instance retention). Để biết thêm, xem [Control instance retention with instance lifecycle policies](07-07-03-00-instance-lifecycle-policy.md).
- Bạn có thể dùng lifecycle hook với Spot Instance, nhưng lifecycle hook không ngăn được instance bị terminate khi capacity không còn, điều có thể xảy ra bất kỳ lúc nào với thông báo interruption trước hai phút. Để biết thêm, xem [Spot Instance interruptions](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/spot-interruptions.html) trong *Amazon EC2 User Guide*. Tuy nhiên, bạn có thể bật Capacity Rebalancing để chủ động thay các Spot Instance đã nhận rebalance recommendation từ dịch vụ Amazon EC2 Spot, một tín hiệu được gửi khi Spot Instance có nguy cơ bị interrupt cao. Để biết thêm, xem [Capacity Rebalancing in Auto Scaling to replace at-risk Spot Instances](../11%20-%20Work%20with%20other%20services/11-01-00-ec2-auto-scaling-capacity-rebalancing.md).
- Instance chỉ có thể ở wait state trong một khoảng thời gian hữu hạn. Timeout mặc định của lifecycle hook là **một giờ** (heartbeat timeout). Cũng có một global timeout xác định thời gian tối đa bạn có thể giữ instance ở wait state. Global timeout là **48 giờ hoặc 100 lần heartbeat timeout**, lấy giá trị **nhỏ hơn**.
- Kết quả của lifecycle hook có thể là **abandon** hoặc **continue**. Nếu instance đang launch, continue nghĩa là các hành động của bạn đã thành công, và Amazon EC2 Auto Scaling có thể đưa instance vào hoạt động (in service). Ngược lại, abandon nghĩa là các hành động tùy chỉnh của bạn không thành công, và AWS có thể terminate rồi thay thế instance. Nếu instance đang terminate, cả abandon lẫn continue đều cho phép instance terminate. Tuy nhiên, abandon dừng mọi hành động còn lại, như các lifecycle hook khác, còn continue cho phép các lifecycle hook khác hoàn tất.
- Amazon EC2 Auto Scaling giới hạn tốc độ cho phép launch instance nếu lifecycle hook liên tục thất bại, vì vậy hãy kiểm thử và sửa mọi lỗi lâu dài trong lifecycle action.
- Tạo và cập nhật lifecycle hook bằng AWS CLI, CloudFormation hoặc SDK có những tùy chọn không có khi tạo lifecycle hook từ AWS Management Console. Ví dụ, trường để chỉ định ARN của SNS topic hoặc SQS queue không xuất hiện trên console, vì Amazon EC2 Auto Scaling đã gửi sự kiện tới Amazon EventBridge. Các sự kiện này có thể được lọc và chuyển tới các dịch vụ AWS như Lambda, Amazon SNS và Amazon SQS khi cần.
- Bạn có thể thêm nhiều lifecycle hook vào Auto Scaling group ngay lúc tạo, bằng cách gọi API [CreateAutoScalingGroup](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_CreateAutoScalingGroup.html) qua AWS CLI, CloudFormation hoặc SDK. Tuy nhiên, mọi hook phải có cùng notification target và IAM role, nếu có chỉ định. Để tạo lifecycle hook với notification target khác nhau và role khác nhau, hãy tạo từng lifecycle hook một trong các lời gọi riêng tới API [PutLifecycleHook](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_PutLifecycleHook.html).
- Nếu bạn thêm lifecycle hook cho instance launch, health check grace period bắt đầu ngay khi instance đạt trạng thái `InService`. Để biết thêm, xem [Set the health check grace period for an Auto Scaling group](../10%20-%20Monitor/10-01-02-health-check-grace-period.md).

**Cân nhắc về scaling**

- Dynamic scaling policy scale in và scale out để phản ứng với dữ liệu metric CloudWatch, như CPU và network I/O, được tổng hợp trên nhiều instance. Khi scale out, Amazon EC2 Auto Scaling không tính ngay instance mới vào các metric tổng hợp của Auto Scaling group. Nó chờ tới khi instance đạt trạng thái `InService` và instance warmup đã kết thúc. Để biết thêm, xem [Scaling performance considerations](../08%20-%20Scale%20your%20group/08-03-00-ec2-auto-scaling-default-instance-warmup.md#1-cân-nhắc-về-hiệu-năng-scaling) trong chủ đề default instance warmup.
- Khi scale in, các metric tổng hợp có thể không phản ánh ngay việc loại bỏ instance đang terminate. Instance đang terminate thôi được tính vào metric tổng hợp của group ngay sau khi quy trình terminate của Amazon EC2 Auto Scaling bắt đầu.
- Trong hầu hết trường hợp khi lifecycle hook được gọi, các scaling activity do simple scaling policy gây ra bị tạm dừng cho tới khi lifecycle action hoàn tất và cooldown period hết hạn. Đặt cooldown period dài nghĩa là sẽ mất lâu hơn để scaling tiếp tục. Để biết thêm, xem [Lifecycle hooks can cause additional delays](../08%20-%20Scale%20your%20group/08-06-03-ec2-auto-scaling-scaling-cooldowns.md#2-lifecycle-hook-có-thể-gây-thêm-độ-trễ) trong chủ đề cooldown. Nhìn chung, AWS khuyến nghị **không** dùng simple scaling policy nếu bạn có thể dùng step scaling hoặc target tracking scaling policy thay thế.

**💡 Giải thích thêm**

Các con số và quy tắc cần nhớ:

| Mục | Giá trị / quy tắc |
|---|---|
| Heartbeat timeout mặc định | 1 giờ |
| Global timeout (tối đa ở wait state) | min(48 giờ, 100 × heartbeat timeout) |
| Termination hook | Best-effort: timeout hoặc abandon → terminate ngay |
| Hook liên tục lỗi | Auto Scaling **giới hạn tốc độ launch** |
| Nhiều hook lúc `CreateAutoScalingGroup` | Phải cùng notification target và IAM role; khác thì tạo từng cái bằng `PutLifecycleHook` |
| Grace period với launch hook | Bắt đầu khi instance đạt `InService` |

Ý nghĩa của kết quả hook:

| Kết quả | Instance đang launch | Instance đang terminate |
|---|---|---|
| continue | Thành công → đưa vào in service | Terminate; các hook khác vẫn chạy nốt |
| abandon | Thất bại → terminate và thay instance | Terminate; **dừng** các hook còn lại |

Hai điều hook **không** làm được: không chặn được Spot interruption, và việc stop/hibernate khi vào warm pool không chờ user data (phải dùng hook `EC2_INSTANCE_LAUNCHING` để giữ instance).

---

## 3. Tài nguyên liên quan

**📘 Theo docs AWS**

Video giới thiệu: xem [AWS re:Invent 2018: Capacity Management Made Easy with Amazon EC2 Auto Scaling](https://youtu.be/PideBMIcwBQ?t=469) trên *YouTube*.

AWS cung cấp một số đoạn template JSON và YAML để bạn hiểu cách khai báo lifecycle hook trong CloudFormation stack template. Để biết thêm, xem tham chiếu [AWS::AutoScaling::LifecycleHook](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-autoscaling-lifecyclehook.html) trong *AWS CloudFormation User Guide*.

Bạn cũng có thể vào [GitHub repository](https://github.com/aws-samples/amazon-ec2-auto-scaling-group-examples) để tải template mẫu và user data script cho lifecycle hook.

Để xem ví dụ dùng lifecycle hook, xem các bài blog sau:

- [Building a Backup System for Scaled Instances using Lambda and Amazon EC2 Run Command](https://aws.amazon.com/blogs/compute/building-a-backup-system-for-scaled-instances-using-aws-lambda-and-amazon-ec2-run-command/)
- [Run code before terminating an EC2 Auto Scaling instance](https://aws.amazon.com/blogs/infrastructure-and-automation/run-code-before-terminating-an-ec2-auto-scaling-instance/)

---

## 4. Các trang con

**📘 Theo docs AWS**

- [How lifecycle hooks work in Auto Scaling groups](07-07-01-lifecycle-hooks-overview.md)
- [Prepare to add a lifecycle hook](07-07-02-prepare-for-lifecycle-notifications.md)
- [Control instance retention with instance lifecycle policies](07-07-03-00-instance-lifecycle-policy.md)
- [Retrieve the target lifecycle state](07-07-04-retrieving-target-lifecycle-state-through-imds.md)
- [Add lifecycle hooks to your Auto Scaling group](07-07-05-adding-lifecycle-hooks.md)
- [Complete a lifecycle action in an Auto Scaling group](07-07-06-completing-lifecycle-hooks.md)
- [Tutorial: Use instance metadata to retrieve lifecycle state](07-07-07-tutorial-lifecycle-hook-instance-metadata.md)
- [Tutorial: Configure a lifecycle hook that invokes a Lambda function](07-07-08-tutorial-lifecycle-hook-lambda.md)
