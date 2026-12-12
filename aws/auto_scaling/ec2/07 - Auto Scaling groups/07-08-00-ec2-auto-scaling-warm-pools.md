# Decrease latency for applications with long boot times using warm pools

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Decrease latency for applications with long boot times using warm pools**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-warm-pools.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ *warm pool*, *warm start*, *cold start*, *instance reuse policy* và tên tham số (`MaxGroupPreparedCapacity`, `MinSize`…) giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-00-auto-scaling-groups.md](07-00-auto-scaling-groups.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Khái niệm cốt lõi](#1-khái-niệm-cốt-lõi)
2. [Điều kiện tiên quyết](#2-điều-kiện-tiên-quyết)
3. [Cập nhật instance trong warm pool](#3-cập-nhật-instance-trong-warm-pool)
4. [Tài nguyên liên quan](#4-tài-nguyên-liên-quan)
5. [Giới hạn](#5-giới-hạn)
6. [Các trang con](#6-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Warm pool cho bạn khả năng giảm độ trễ cho các ứng dụng có thời gian khởi động đặc biệt dài, ví dụ vì instance cần ghi một lượng dữ liệu rất lớn xuống đĩa. Với warm pool, bạn không còn phải over-provision Auto Scaling group để kiểm soát độ trễ nhằm cải thiện hiệu năng ứng dụng. Để biết thêm, xem bài blog [Scaling your applications faster with EC2 Auto Scaling Warm Pools](https://aws.amazon.com/blogs/compute/scaling-your-applications-faster-with-ec2-auto-scaling-warm-pools/).

> **Quan trọng**
> Tạo warm pool khi không cần thiết có thể dẫn tới chi phí không cần thiết. Nếu thời gian khởi động lần đầu không gây vấn đề độ trễ đáng kể cho ứng dụng, có lẽ bạn không cần dùng warm pool.

**💡 Giải thích thêm**

- Vấn đề warm pool giải quyết: instance khởi động **rất lâu** → scale out chậm.
- Cách cũ trang nhắc tới: over-provision group (giữ dư instance) để bù độ trễ.
- Cảnh báo của trang: boot lần đầu không chậm đáng kể thì **không cần** dùng, vì tốn tiền.

---

## 1. Khái niệm cốt lõi

**📘 Theo docs AWS**

Trước khi bắt đầu, hãy làm quen với các khái niệm cốt lõi sau:

**Warm pool**

Warm pool là một pool các EC2 instance đã được khởi tạo trước, nằm bên cạnh một Auto Scaling group. Bất cứ khi nào ứng dụng cần scale out, Auto Scaling group có thể lấy từ warm pool để đáp ứng desired capacity mới. Điều này giúp đảm bảo instance sẵn sàng nhanh chóng phục vụ traffic ứng dụng, tăng tốc phản ứng với sự kiện scale out. Khi instance rời warm pool, chúng được tính vào desired capacity của group. Việc này gọi là *warm start*.

Trong khi có instance trong warm pool, scaling policy của bạn chỉ scale out nếu giá trị metric từ các instance ở trạng thái `InService` lớn hơn ngưỡng alarm high của scaling policy (bằng với target utilization của target tracking scaling policy).

**Kích thước warm pool**

Mặc định, kích thước warm pool được tính bằng hiệu giữa maximum capacity và desired capacity của Auto Scaling group. Ví dụ, nếu desired capacity của Auto Scaling group là 6 và maximum capacity là 10, kích thước warm pool sẽ là 4 khi bạn thiết lập warm pool lần đầu và pool đang khởi tạo.

Để chỉ định maximum capacity của warm pool riêng, dùng tùy chọn custom specification (`MaxGroupPreparedCapacity`) và đặt một giá trị tùy chỉnh lớn hơn capacity hiện tại của group. Nếu bạn cung cấp giá trị tùy chỉnh, kích thước warm pool được tính bằng hiệu giữa giá trị tùy chỉnh và desired capacity hiện tại của group. Ví dụ, nếu desired capacity của Auto Scaling group là 6, maximum capacity là 20, và giá trị tùy chỉnh là 8, kích thước warm pool sẽ là 2 khi bạn thiết lập warm pool lần đầu và pool đang khởi tạo.

Có lẽ bạn chỉ cần dùng tùy chọn custom specification (`MaxGroupPreparedCapacity`) khi làm việc với Auto Scaling group lớn, để quản lý lợi ích chi phí của việc có warm pool. Ví dụ, một Auto Scaling group có 1.000 instance, maximum capacity 1.500 (để có capacity dư cho các đợt traffic tăng đột biến khẩn cấp), và warm pool 100 instance có thể giúp bạn đạt mục tiêu tốt hơn so với giữ 500 instance dự trữ cho tương lai trong warm pool.

**Kích thước warm pool tối thiểu**

Cân nhắc dùng thiết lập kích thước tối thiểu (`MinSize`) để đặt tĩnh số instance tối thiểu cần duy trì trong warm pool. Mặc định không có kích thước tối thiểu. Thiết lập `MinSize` hữu ích khi bạn chỉ định `MaxGroupPreparedCapacity`, để đảm bảo một số instance tối thiểu được duy trì trong warm pool ngay cả khi desired capacity của Auto Scaling group cao hơn `MaxGroupPreparedCapacity`.

**Trạng thái instance trong warm pool**

Bạn có thể giữ instance trong warm pool ở một trong ba trạng thái: `Stopped`, `Running` hoặc `Hibernated`. Giữ instance ở trạng thái `Stopped` là cách hiệu quả để giảm thiểu chi phí. Với instance đã stop, bạn chỉ trả tiền cho volume đang dùng và Elastic IP address gắn với instance.

Ngoài ra, bạn có thể giữ instance ở trạng thái `Hibernated` để stop instance mà không xóa nội dung bộ nhớ (RAM). Khi instance được hibernate, hệ điều hành được báo để lưu nội dung RAM vào Amazon EBS root volume. Khi instance được start lại, root volume được khôi phục về trạng thái trước đó và nội dung RAM được nạp lại. Trong khi instance đang hibernate, bạn chỉ trả tiền cho EBS volume, gồm cả dung lượng lưu nội dung RAM, và Elastic IP address gắn với instance.

Giữ instance ở trạng thái `Running` bên trong warm pool cũng được, nhưng **rất không khuyến khích** để tránh phát sinh chi phí không cần thiết. Khi instance được stop hoặc hibernate, bạn tiết kiệm được chi phí của chính instance. Bạn chỉ trả tiền instance khi nó đang chạy.

**Lifecycle hook**

Bạn dùng [lifecycle hook](07-08-01-warm-pool-instance-lifecycle.md) để đưa instance vào wait state nhằm thực hiện hành động tùy chỉnh trên instance. Hành động tùy chỉnh được thực hiện khi instance launch hoặc trước khi terminate.

Trong cấu hình warm pool, lifecycle hook trì hoãn việc instance bị stop hoặc hibernate, và việc instance được đưa vào phục vụ trong sự kiện scale out, cho tới khi chúng khởi tạo xong. Nếu bạn thêm warm pool vào Auto Scaling group mà không có lifecycle hook, các instance mất nhiều thời gian để khởi tạo xong có thể bị stop hoặc hibernate rồi được đưa vào phục vụ trong sự kiện scale out trước khi chúng sẵn sàng.

**Instance reuse policy**

Mặc định, Amazon EC2 Auto Scaling terminate instance khi Auto Scaling group scale in. Sau đó, nó launch instance mới vào warm pool để thay cho các instance đã bị terminate.

Nếu bạn muốn trả instance về warm pool thay vì vậy, bạn có thể chỉ định một instance reuse policy. Việc này cho phép bạn tái sử dụng instance đã được cấu hình để phục vụ traffic ứng dụng. Để đảm bảo warm pool không bị over-provision, Amazon EC2 Auto Scaling có thể terminate instance trong warm pool để giảm kích thước khi nó lớn hơn mức cần thiết theo các thiết lập. Khi terminate instance trong warm pool, nó dùng [default termination policy](../08%20-%20Scale%20your%20group/08-08-01-00-ec2-auto-scaling-termination-policies.md#1-default-termination-policy-hoạt-động-thế-nào) để chọn instance nào terminate trước.

Nếu bạn muốn hibernate instance khi scale in và đã có instance trong Auto Scaling group, chúng phải đáp ứng các yêu cầu về instance hibernation. Nếu không, khi instance quay về warm pool, chúng sẽ fallback sang bị stop thay vì hibernate.

Bạn có thể chỉ định instance reuse policy khi tạo hoặc cập nhật warm pool bằng AWS Management Console, AWS Command Line Interface (AWS CLI) hoặc AWS SDK. Để biết thêm, xem [Create a warm pool for an Auto Scaling group](07-08-02-create-warm-pool.md).

**💡 Giải thích thêm**

Cách tính kích thước warm pool, dùng đúng hai ví dụ của trang:

| Trường hợp | Công thức | Ví dụ của trang | Kích thước pool |
|---|---|---|---|
| Mặc định | max capacity − desired capacity | max 10, desired 6 | 4 |
| Có `MaxGroupPreparedCapacity` | `MaxGroupPreparedCapacity` − desired capacity | max 20, desired 6, custom 8 | 2 |

`MinSize`: số instance tối thiểu luôn giữ trong pool (mặc định không có), hữu ích khi desired capacity vượt `MaxGroupPreparedCapacity`.

Ba trạng thái instance trong pool và tiền phải trả:

| Trạng thái | Trả tiền cho | Ghi chú của trang |
|---|---|---|
| `Stopped` | Volume + Elastic IP | Cách hiệu quả để giảm chi phí |
| `Hibernated` | EBS volume (gồm phần lưu RAM) + Elastic IP | Giữ nội dung RAM, nạp lại khi start |
| `Running` | Cả instance | Rất không khuyến khích |

Khi scale in:

| Có instance reuse policy? | Hành vi |
|---|---|
| Không (mặc định) | Terminate instance, rồi launch instance mới vào warm pool |
| Có | Trả instance về warm pool (không đủ điều kiện hibernate → bị stop thay vì hibernate) |

---

## 2. Điều kiện tiên quyết

**📘 Theo docs AWS**

Trước khi tạo warm pool cho Auto Scaling group, hãy quyết định cách bạn sẽ dùng lifecycle hook để khởi tạo instance mới với trạng thái ban đầu phù hợp.

Để thực hiện hành động tùy chỉnh trên instance khi chúng ở wait state do lifecycle hook, bạn có hai lựa chọn:

- Với kịch bản đơn giản, khi bạn muốn chạy lệnh trên instance lúc launch, bạn có thể đưa user data script vào khi tạo launch template hoặc launch configuration cho Auto Scaling group. User data script chỉ là shell script bình thường hoặc chỉ thị cloud-init, được cloud-init chạy khi instance khởi động. Script cũng có thể điều khiển thời điểm instance chuyển sang trạng thái kế tiếp bằng ID của instance mà nó chạy trên đó. Nếu chưa làm, hãy cập nhật script để lấy instance ID của instance từ instance metadata. Để biết thêm, xem [Access instance metadata](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/instancedata-data-retrieval.html) trong *Amazon EC2 User Guide*.

  > **Mẹo**
  > Để chạy user data script khi instance khởi động lại, user data phải ở định dạng MIME multi-part và chỉ định nội dung sau trong phần `#cloud-config` của user data:
  >
  > ```yaml
  > #cloud-config
  > cloud_final_modules:
  >  - [scripts-user, always]
  > ```
- Với kịch bản nâng cao, khi bạn cần một dịch vụ như AWS Lambda làm gì đó lúc instance vào hoặc rời warm pool, bạn có thể tạo lifecycle hook cho Auto Scaling group và cấu hình dịch vụ target thực hiện hành động tùy chỉnh dựa trên lifecycle notification. Để biết thêm, xem [Supported notification targets](07-08-01-warm-pool-instance-lifecycle.md#2-các-notification-target-được-hỗ-trợ).

**Chuẩn bị instance cho hibernation**

Để chuẩn bị instance Auto Scaling dùng trạng thái pool `Hibernated`, hãy tạo một launch template hoặc launch configuration mới được thiết lập đúng để hỗ trợ instance hibernation, như mô tả ở chủ đề [Hibernation prerequisites](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/hibernating-prerequisites.html) trong *Amazon EC2 User Guide*. Sau đó, gắn launch template hoặc launch configuration mới với Auto Scaling group và bắt đầu một instance refresh để thay các instance gắn với launch template hoặc launch configuration trước đó. Để biết thêm, xem [Use an instance refresh to update instances in an Auto Scaling group](../09%20-%20Replace%20your%20instances/09-01-00-asg-instance-refresh.md).

**💡 Giải thích thêm**

| Kịch bản | Cách làm |
|---|---|
| Đơn giản: chạy lệnh lúc launch | User data script (lấy instance ID từ metadata để tự điều khiển chuyển trạng thái) |
| Nâng cao: cần dịch vụ như Lambda | Lifecycle hook + notification target |

Mẹo `cloud_final_modules: [scripts-user, always]` là để user data chạy **cả khi instance khởi động lại**, không chỉ lần đầu.

---

## 3. Cập nhật instance trong warm pool

**📘 Theo docs AWS**

Để cập nhật instance trong warm pool, bạn tạo một launch template hoặc launch configuration mới và gắn nó với Auto Scaling group. Mọi instance mới đều được launch bằng AMI mới và các cập nhật khác chỉ định trong launch template hoặc launch configuration, nhưng instance hiện có không bị ảnh hưởng.

Để buộc launch các instance warm pool thay thế dùng launch template hoặc launch configuration mới, bạn có thể bắt đầu một instance refresh để rolling update group. Instance refresh thay instance `InService` trước. Sau đó nó thay instance trong warm pool. Để biết thêm, xem [Use an instance refresh to update instances in an Auto Scaling group](../09%20-%20Replace%20your%20instances/09-01-00-asg-instance-refresh.md).

**💡 Giải thích thêm**

- Đổi launch template/configuration → chỉ instance **mới** dùng cấu hình mới.
- Muốn thay cả instance cũ → instance refresh, thứ tự: `InService` trước, warm pool sau.

---

## 4. Tài nguyên liên quan

**📘 Theo docs AWS**

Bạn có thể xem [GitHub repository](https://github.com/aws-samples/amazon-ec2-auto-scaling-group-examples) của AWS để có ví dụ về lifecycle hook cho warm pool.

---

## 5. Giới hạn

**📘 Theo docs AWS**

- Giới hạn warm pool cho Auto Scaling group có mixed instance types:
  - Warm pool không được hỗ trợ với weighted mixed instance group. Nếu Auto Scaling group dùng instance weighting, bạn không thể thêm warm pool.
  - Warm pool không hỗ trợ Spot Instance trong mixed instance group. Mixed instances policy phải được cấu hình chỉ cho On-Demand instance khi dùng warm pool.
  - Khi dùng warm pool với mixed instance group ở trạng thái hibernated, bạn phải cấu hình `HibernationOptions` trong launch template.
- Amazon EC2 Auto Scaling chỉ có thể đưa instance vào trạng thái `Stopped` hoặc `Hibernated` nếu instance có Amazon EBS volume làm root device. Instance dùng instance store làm root device không thể bị stop hay hibernate.
- Amazon EC2 Auto Scaling chỉ có thể đưa instance vào trạng thái `Hibernated` nếu nó đáp ứng mọi yêu cầu liệt kê ở chủ đề [Hibernation prerequisites](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/hibernating-prerequisites.html) trong *Amazon EC2 User Guide*.
- Nếu warm pool cạn khi có sự kiện scale out, instance sẽ launch thẳng vào Auto Scaling group (một *cold start*). Bạn cũng có thể gặp cold start nếu một Availability Zone hết capacity.
- Nếu một instance trong warm pool gặp vấn đề trong quá trình launch, khiến nó không tới được trạng thái `InService`, instance sẽ bị coi là launch thất bại và bị terminate. Điều này áp dụng bất kể nguyên nhân gốc, như lỗi không đủ capacity hay bất kỳ yếu tố nào khác.
- Amazon EC2 Auto Scaling stop hoặc hibernate instance khi chúng vào warm pool, và không chờ user data chạy xong. Do đó, hành động stop hoặc hibernate có thể làm gián đoạn user data chạy lâu. Để biết thêm, xem [Use lifecycle hooks with a warm pool in Auto Scaling group](07-08-01-warm-pool-instance-lifecycle.md).
- Nếu bạn thử dùng warm pool với Amazon ECS cluster, instance có thể đăng ký với cluster trước khi khởi tạo xong. Để giải quyết vấn đề này, bạn phải cấu hình launch template hoặc launch configuration có một biến cấu hình agent đặc biệt trong user data. Để biết thêm, xem [Using a warm pool for your Auto Scaling group](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/asg-capacity-providers.html#using-warm-pool) trong *Amazon Elastic Container Service Developer Guide*.

**💡 Giải thích thêm**

| Nhóm | Giới hạn |
|---|---|
| Mixed instances | Không dùng được với instance weighting; không có Spot; hibernated → cần `HibernationOptions` trong launch template |
| Root device | Phải là EBS mới stop/hibernate được (instance store thì không) |
| Hibernate | Phải đạt đủ Hibernation prerequisites |
| Pool cạn / AZ hết capacity | Cold start: launch thẳng vào group |
| Launch lỗi | Không tới được `InService` → coi là launch thất bại, bị terminate |
| User data chạy lâu | Có thể bị cắt ngang vì stop/hibernate không chờ user data |
| ECS | Instance có thể đăng ký vào cluster trước khi khởi tạo xong → cần biến cấu hình agent trong user data |

---

## 6. Các trang con

- [07-08-01 — Use lifecycle hooks](07-08-01-warm-pool-instance-lifecycle.md)
- [07-08-02 — Create a warm pool for an Auto Scaling group](07-08-02-create-warm-pool.md)
- [07-08-03 — View health check status](07-08-03-warm-pools-health-checks-monitor-view-status.md)
- [07-08-04 — AWS CLI examples for working with warm pools](07-08-04-examples-warm-pools-aws-cli.md)
