# How an instance refresh works in an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — How an instance refresh works in an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/instance-refresh-overview.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Instance refresh*, *desired configuration*, *skip matching*, *checkpoint*, *bake time*, *rollback*, *minimum/maximum healthy percentage*, *instance warmup*, tên tham số API và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [09-01-00-asg-instance-refresh.md](09-01-00-asg-instance-refresh.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cách hoạt động](#1-cách-hoạt-động)
   - [1.1 Thực hiện instance refresh](#11-thực-hiện-instance-refresh)
2. [Khái niệm cốt lõi](#2-khái-niệm-cốt-lõi)
3. [Health check grace period](#3-health-check-grace-period)
4. [Tương thích instance type](#4-tương-thích-instance-type)
5. [Giới hạn](#5-giới-hạn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề này mô tả cách instance refresh hoạt động và giới thiệu các khái niệm chính bạn cần hiểu để dùng nó hiệu quả.

---

## 1. Cách hoạt động

**📘 Theo docs AWS**

Để refresh instance trong Auto Scaling group, bạn có thể định nghĩa một cấu hình mới chứa phiên bản mới nhất của ứng dụng và bất kỳ cập nhật nào khác bạn muốn thực hiện.

Instance refresh hỗ trợ hai strategy để cập nhật instance:

- **Rolling strategy (mặc định)** — Terminate instance và launch instance mới theo batch dựa trên preference của bạn. Việc này đảm bảo Auto Scaling group duy trì desired capacity và tính khả dụng trong suốt quá trình cập nhật.
- **Replace root volume strategy** — Cập nhật instance bằng cách chỉ thay root volume mà không terminate instance. Việc này giữ lại network interface, các EBS volume không phải root, và dữ liệu instance store của instance.

Yêu cầu cho replace root volume strategy:

- Auto Scaling group phải dùng mixed instances policy
- Mọi override trong mixed instances policy phải chỉ định `ImageId`
- AMI chỉ được chứa một root volume duy nhất
- Mọi instance phải khớp cấu hình launch template của group
- Bạn phải bắt đầu instance refresh với một desired configuration có mixed instances policy chứa các override `ImageId`.

Khi bật skip matching, Auto Scaling so sánh AMI ID hiện tại của mỗi instance với các AMI ID trong desired configuration. Nó chỉ thay các instance có AMI ID không khớp, cho phép bạn bỏ qua các instance đã được cập nhật.

### 1.1 Thực hiện instance refresh

**📘 Theo docs AWS**

Bắt đầu một instance refresh để thay instance hiện có bằng instance mới dựa trên cấu hình đó.

1. Tạo launch template mới hoặc cập nhật template hiện có với các thay đổi cấu hình mong muốn, như một Amazon Machine Image (AMI) mới. Để biết thêm, xem [Create a launch template for an Auto Scaling group](../05%20-%20Launch%20templates/05-01-create-launch-template.md).
2. Bắt đầu instance refresh bằng Amazon EC2 Auto Scaling console, AWS CLI, hoặc SDK:
   - Chỉ định launch template mới hoặc version launch template bạn đã tạo. Nó sẽ được dùng để launch instance mới.
   - Đặt minimum và maximum healthy percentage ưa thích. Việc này kiểm soát bao nhiêu instance được thay cùng lúc và instance mới có được launch trước khi terminate instance cũ hay không.
   - Cấu hình các thiết lập tùy chọn, như:
     - **Checkpoints** – Tạm dừng instance refresh sau một tỉ lệ phần trăm thay thế nhất định để kiểm tra tiến độ.
     - **Bake time** – Tạm dừng ở cuối instance refresh để xác thực health của instance trước khi instance refresh được xem là hoàn tất.
     - **Skip matching** – So sánh instance cũ với cấu hình mới và chỉ thay những instance không khớp. Khi bạn bắt đầu instance refresh từ console, skip matching được bật mặc định.
     - **Multiple instance types** – Áp dụng một [mixed instances policy](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md) mới hoặc đã cập nhật như một phần của desired configuration.

Khi instance refresh đã bắt đầu, Amazon EC2 Auto Scaling sẽ:

- Thay instance theo batch dựa trên minimum và maximum healthy percentage.
- Launch instance mới trước rồi mới terminate instance cũ nếu minimum healthy percentage đặt là 100 phần trăm. Việc này đảm bảo desired capacity luôn được duy trì.
- Kiểm tra health status của instance và cho chúng thời gian warm up trước khi thay thêm instance.
- Terminate và thay các instance bị phát hiện unhealthy.
- Tự động cập nhật thiết lập Auto Scaling group với các thay đổi cấu hình mới sau khi instance refresh thành công.
- Thay instance `InService` trước các instance trong warm pool.

Sơ đồ luồng sau minh họa hành vi launch trước khi terminate khi bạn đặt minimum healthy percentage là 100 phần trăm.

![Sơ đồ cho thấy instance refresh hoạt động thế nào khi minimum healthy percentage đặt là 100 phần trăm.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/instance-refresh-high-level-flowchart-diagram.png)

> **Lưu ý**
> Minimum và maximum healthy percentage cho instance refresh chỉ cần chỉ định nếu bạn chưa đặt instance maintenance policy, hoặc nếu cần ghi đè policy hiện có. Để biết thêm, xem [Instance maintenance policies](../07%20-%20Auto%20Scaling%20groups/07-06-00-ec2-auto-scaling-instance-maintenance-policy.md).
>
> Tương tự, bạn chỉ cần chỉ định instance warmup period cho instance refresh nếu chưa bật default warmup, hoặc nếu cần ghi đè giá trị mặc định. Để biết thêm, xem [Set the default instance warmup for an Auto Scaling group](../08%20-%20Scale%20your%20group/08-03-00-ec2-auto-scaling-default-instance-warmup.md).

**💡 Giải thích thêm**

| | Rolling (mặc định) | Replace root volume |
|---|---|---|
| Cách làm | Terminate + launch theo batch | Chỉ thay root volume, không terminate |
| Giữ lại | — | Network interface, EBS không phải root, instance store |
| Yêu cầu | — | Mixed instances policy, mọi override có `ImageId`, AMI một root volume, instance khớp launch template, desired configuration có override `ImageId` |

```
launch template mới → start instance refresh (min/max healthy %, tùy chọn: checkpoint, bake time, skip matching, mixed instances policy)
  → thay theo batch → health check + warmup → batch tiếp
  → thành công → group được cập nhật theo cấu hình mới
```

---

## 2. Khái niệm cốt lõi

**📘 Theo docs AWS**

Trước khi bắt đầu, hãy làm quen với các khái niệm cốt lõi sau của instance refresh:

**Minimum healthy percentage**

*Minimum healthy percentage* là tỉ lệ phần trăm desired capacity cần giữ in service, healthy, và sẵn sàng dùng trong một instance refresh để refresh có thể tiếp tục. Ví dụ, nếu minimum healthy percentage là 90 phần trăm và maximum healthy percentage là 100 phần trăm, thì 10 phần trăm capacity được thay mỗi lần. Nếu instance mới không qua health check, Amazon EC2 Auto Scaling terminate và thay chúng. Nếu instance refresh không launch được instance healthy nào, cuối cùng nó sẽ thất bại, để nguyên 90 phần trăm còn lại của group. Nếu instance mới vẫn healthy và hoàn tất warmup period, Amazon EC2 Auto Scaling có thể tiếp tục thay các instance khác.

Một instance refresh có thể thay từng instance một, vài instance một lúc, hoặc tất cả cùng lúc. Để thay từng instance một, đặt cả minimum và maximum healthy percentage là 100 phần trăm. Việc này đổi hành vi của instance refresh thành launch trước khi terminate, ngăn capacity của group xuống dưới 100 phần trăm desired capacity. Để thay mọi instance cùng lúc, đặt minimum healthy percentage là 0 phần trăm.

**Maximum healthy percentage**

*Maximum healthy percentage* là tỉ lệ phần trăm desired capacity mà Auto Scaling group có thể tăng lên khi thay instance. Chênh lệch giữa minimum và maximum không được lớn hơn 100. Khoảng lớn hơn làm tăng số instance có thể được thay cùng lúc.

**Instance warmup**

*Instance warmup* là khoảng thời gian từ khi trạng thái của instance mới đổi thành `InService` tới khi nó được xem là đã khởi tạo xong. Trong một instance refresh, nếu instance qua health check, Amazon EC2 Auto Scaling không chuyển ngay sang thay instance tiếp theo sau khi xác định một instance mới launch là healthy. Nó chờ hết warmup period rồi mới chuyển sang thay instance tiếp theo. Việc này hữu ích khi ứng dụng vẫn cần thêm thời gian khởi tạo trước khi phản hồi request.

Instance warmup hoạt động giống default instance warmup. Do đó, các lưu ý về scaling tương tự cũng áp dụng. Để biết thêm, xem [Set the default instance warmup for an Auto Scaling group](../08%20-%20Scale%20your%20group/08-03-00-ec2-auto-scaling-default-instance-warmup.md).

**Desired configuration**

*Desired configuration* là cấu hình mới mà bạn muốn Amazon EC2 Auto Scaling triển khai trên toàn Auto Scaling group. Ví dụ, bạn có thể chỉ định launch template mới và instance type mới cho instance. Trong một instance refresh, Amazon EC2 Auto Scaling cập nhật Auto Scaling group theo desired configuration. Nếu có scale-out event trong một instance refresh, Amazon EC2 Auto Scaling launch instance mới với desired configuration thay vì thiết lập hiện tại của group. Sau khi instance refresh thành công, Amazon EC2 Auto Scaling cập nhật thiết lập Auto Scaling group để phản ánh desired configuration mới bạn đã chỉ định trong instance refresh.

**Skip matching**

Skip matching bảo Amazon EC2 Auto Scaling bỏ qua các instance đã có bản cập nhật mới nhất. Bằng cách này, bạn không thay nhiều instance hơn mức cần. Việc này hữu ích khi bạn muốn đảm bảo Auto Scaling group dùng một version cụ thể của launch template và chỉ thay những instance dùng version khác.

**Checkpoints**

Một *checkpoint* là một thời điểm instance refresh tạm dừng trong một khoảng thời gian chỉ định. Một instance refresh có thể chứa nhiều checkpoint. Amazon EC2 Auto Scaling phát event cho mỗi checkpoint. Do đó, bạn có thể thêm một EventBridge rule để gửi event tới một target, như Amazon SNS, để được thông báo khi tới checkpoint. Sau khi tới checkpoint, bạn có cơ hội kiểm tra việc triển khai. Nếu phát hiện vấn đề, bạn có thể hủy instance refresh hoặc rollback. Khả năng triển khai cập nhật theo giai đoạn là lợi ích chính của checkpoint. Nếu không dùng checkpoint, việc thay thế cuốn chiếu được thực hiện liên tục.

Để tìm hiểu thêm về mọi thiết lập mặc định bạn có thể cấu hình khi bắt đầu instance refresh, xem [Understand the default values for an instance refresh](09-01-02-understand-instance-refresh-default-values.md).

**💡 Giải thích thêm**

| Min healthy | Max healthy | Kết quả (theo trang) |
|---|---|---|
| 90% | 100% | Thay 10% capacity mỗi lần |
| 100% | 100% | Từng instance một, launch trước rồi terminate |
| 0% | — | Thay tất cả cùng lúc |

Ràng buộc: max − min ≤ 100; khoảng càng rộng → càng nhiều instance được thay cùng lúc.

---

## 3. Health check grace period

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling xác định một instance có healthy hay không dựa trên trạng thái của các health check mà Auto Scaling group dùng. Để biết thêm, xem [Health checks for instances in an Auto Scaling group](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md).

Để đảm bảo các health check này bắt đầu sớm nhất có thể, đừng đặt health check grace period của group quá cao, nhưng đủ cao để Elastic Load Balancing health check xác định được target có sẵn sàng xử lý request hay không. Để biết thêm, xem [Set the health check grace period for an Auto Scaling group](../10%20-%20Monitor/10-01-02-health-check-grace-period.md).

---

## 4. Tương thích instance type

**📘 Theo docs AWS**

Trước khi đổi instance type, nên kiểm tra nó có hoạt động với launch template của bạn không. Việc này xác nhận tương thích với AMI bạn đã chỉ định. Ví dụ, giả sử bạn launch các instance ban đầu từ một AMI paravirtual (PV), nhưng muốn đổi sang một instance type thế hệ hiện tại chỉ được hỗ trợ bởi AMI hardware virtual machine (HVM). Trong trường hợp này, bạn phải dùng một AMI HVM trong launch template.

Để xác nhận tương thích của instance type mà không launch instance, dùng lệnh [run-instances](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/run-instances.html) với tùy chọn `--dry-run`, như ví dụ sau.

```bash
aws ec2 run-instances --launch-template LaunchTemplateName=my-template,Version='1' --dry-run
```

Để biết cách xác định tương thích, xem [Compatibility for changing the instance type](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/resize-limitations.html) trong *Amazon EC2 User Guide*.

---

## 5. Giới hạn

**📘 Theo docs AWS**

- **Tổng thời gian** — Thời gian tối đa một instance refresh có thể tiếp tục chủ động thay instance là 14 ngày.
- **Khác biệt hành vi riêng cho group có weight** — Nếu một mixed instances group được cấu hình với instance weight lớn hơn hoặc bằng desired capacity của group, Amazon EC2 Auto Scaling có thể thay mọi instance `InService` cùng lúc. Để tránh tình huống này, làm theo khuyến nghị trong chủ đề [Configure an Auto Scaling group to use instance weights](../07%20-%20Auto%20Scaling%20groups/07-01-03-05-00-instance-weighting.md). Chỉ định desired capacity lớn hơn weight lớn nhất khi bạn dùng weight với Auto Scaling group.
- **Timeout một giờ** — Khi instance refresh không thể tiếp tục thay thế vì đang chờ thay instance ở standby hoặc được bảo vệ khỏi scale in, hoặc instance mới không qua health check, Amazon EC2 Auto Scaling tiếp tục thử lại trong một giờ. Nó cũng cung cấp một status message để giúp bạn xử lý vấn đề. Nếu vấn đề vẫn còn sau một giờ, thao tác thất bại. Mục đích là cho nó thời gian phục hồi nếu là vấn đề tạm thời.
- **Triển khai code qua user data** — Skip matching không kiểm tra thay đổi code được triển khai từ user data script. Nếu bạn dùng user data để kéo code mới và cài các cập nhật này lên instance mới, AWS khuyến nghị tắt skip matching để đảm bảo mọi instance nhận code mới nhất, ngay cả khi không có cập nhật version launch template.
- **Hạn chế cập nhật** — Nếu bạn cố cập nhật launch template, launch configuration hoặc mixed instances policy của Auto Scaling group trong khi một instance refresh có desired configuration đang hoạt động, request sẽ thất bại với validation error sau: `An active instance refresh with a desired configuration exists. All configuration options derived from the desired configuration are not available for update while the instance refresh is active.`
- **Attribute-based instance selection** — Nếu Auto Scaling group dùng attribute-based instance selection (chỉ định `InstanceRequirements` trong mixed instances policy), các tham số instance refresh sau không được hỗ trợ:
  - **SkipMatching** - Instance refresh sẽ thất bại nếu bạn bắt đầu nó với tham số `SkipMatching` trong Auto Scaling group có cấu hình `InstanceRequirements`.
  - **DesiredConfiguration** - Instance refresh sẽ thất bại nếu bạn bắt đầu nó với tham số `DesiredConfiguration` trong Auto Scaling group có cấu hình `InstanceRequirements`.

  Nếu bạn cần thực hiện instance refresh trên Auto Scaling group dùng attribute-based instance selection, hãy bắt đầu instance refresh không kèm các tham số này.
- Thay root volume không hỗ trợ Elastic Load Balancing.

**💡 Giải thích thêm**

| Giới hạn | Giá trị / cách tránh |
|---|---|
| Tổng thời gian | 14 ngày |
| Weight ≥ desired capacity | Có thể thay tất cả cùng lúc → đặt desired > weight lớn nhất |
| Kẹt (standby, scale-in protection, health check) | Thử lại 1 giờ rồi thất bại |
| Code kéo qua user data | Skip matching không thấy → tắt skip matching |
| Đang refresh có desired configuration | Không cập nhật được launch template / launch configuration / mixed instances policy |
| `InstanceRequirements` | Không dùng `SkipMatching`, `DesiredConfiguration` |
| Replace root volume | Không hỗ trợ ELB |
