# Design your applications to gracefully handle instance termination

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Design your applications to gracefully handle instance termination**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/gracefully-handle-instance-termination.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Graceful shutdown*, *stateful workload*, *termination lifecycle hook*, *instance lifecycle policy*, *retained state*, *drain*, tên API, process và metric giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-08-00-as-instance-termination.md](08-08-00-as-instance-termination.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Termination lifecycle hook](#1-termination-lifecycle-hook)
2. [Instance scale-in protection](#2-instance-scale-in-protection)
3. [Custom termination policy](#3-custom-termination-policy)
4. [Instance lifecycle policy](#4-instance-lifecycle-policy)
5. [Suspend hoàn toàn việc terminate](#5-suspend-hoàn-toàn-việc-terminate)
6. [Giới hạn](#6-giới-hạn)
7. [Kịch bản ví dụ](#7-kịch-bản-ví-dụ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề này mô tả các tính năng bạn có thể dùng để ngăn Amazon EC2 Auto Scaling group terminate các Amazon EC2 instance chưa sẵn sàng để terminate. Mặc định, Auto Scaling không nhìn thấy các ứng dụng chạy trên instance. Nó có thể terminate instance trước khi ứng dụng kịp tắt một cách êm (graceful shutdown) hoặc hoàn thành công việc được giao. Các tính năng này cho ứng dụng thời gian để hoàn thành công việc đang dở, chuyển state, hoặc dọn dẹp trước khi instance bị terminate. Bạn có thể dùng chúng riêng lẻ hoặc kết hợp tùy yêu cầu ứng dụng.

Các tính năng này đặc biệt hữu ích cho stateful workload, nơi mỗi instance trong fleet giữ dữ liệu, job hoặc state khác với các instance khác. Terminate các stateful instance mà không graceful shutdown có thể khiến các job chạy lâu phải bắt đầu lại từ đầu, giảm dữ liệu dự phòng hoặc mất dữ liệu, và làm gián đoạn các transaction hoặc phép tính đang dở. Để graceful shutdown một stateful instance, workload của nó nên được drain (hoàn thành mọi job đang được giao) hoặc transfer (chuyển job, dữ liệu, hoặc cấu hình sang một instance đang hoạt động khác).

**💡 Giải thích thêm**

Hai cách graceful shutdown một stateful instance theo trang: **drain** (làm xong việc đang có) hoặc **transfer** (chuyển việc/dữ liệu sang instance khác). Trang giới thiệu 5 công cụ ở mục 1–5.

---

## 1. Termination lifecycle hook

**📘 Theo docs AWS**

Một termination lifecycle hook kéo dài vòng đời của Amazon EC2 instance đã được chọn để terminate. Nó cung cấp thêm thời gian để hoàn thành công việc đang dở được giao cho instance, hoặc lưu tiến độ và chuyển công việc sang instance khác.

Với nhiều workload, một termination lifecycle hook có thể đủ để graceful shutdown ứng dụng trên instance đã được chọn để terminate. Đây là cách tiếp cận best-effort và không thể dùng để ngăn việc terminate nếu một termination lifecycle action bị abandon. Nếu workload của bạn có mức chịu đựng thấp với lỗi termination lifecycle action, hãy cấu hình [instance lifecycle policy](../07%20-%20Auto%20Scaling%20groups/07-07-03-00-instance-lifecycle-policy.md) kết hợp với termination lifecycle hook để giữ lại instance.

Để dùng termination lifecycle hook, bạn cần biết khi nào một instance được chọn để terminate. Bạn có hai cách để biết điều này:

| Tùy chọn | Mô tả | Phù hợp nhất cho | Link tài liệu |
|---|---|---|---|
| Bên trong instance | Instance Metadata Service (IMDS) là một endpoint an toàn mà bạn có thể poll để lấy trạng thái của instance trực tiếp từ instance. Nếu metadata trả về Terminated, instance của bạn được lên lịch terminate. | Ứng dụng mà bạn phải thực hiện một hành động trên instance trước khi instance bị terminate. | [Retrieve the target lifecycle state](../07%20-%20Auto%20Scaling%20groups/07-07-04-retrieving-target-lifecycle-state-through-imds.md) |
| Bên ngoài instance | Khi một instance đang terminate, một event notification được tạo. Bạn có thể tạo rule bằng Amazon EventBridge, Amazon SQS, Amazon SNS, hoặc AWS Lambda để bắt các event này, và kích hoạt phản hồi như với một Lambda function. | Ứng dụng cần hành động bên ngoài instance. | [Configure a notification target](../07%20-%20Auto%20Scaling%20groups/07-07-02-prepare-for-lifecycle-notifications.md#1-cấu-hình-notification-target-cho-lifecycle-notification) |

Để dùng lifecycle hook, bạn cũng cần biết khi nào instance sẵn sàng để terminate hoàn toàn. Amazon EC2 Auto Scaling sẽ không terminate instance cho tới khi nhận được lời gọi API [CompleteLifecycleAction](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_CompleteLifecycleAction.html) hoặc hết timeout, tùy cái nào xảy ra trước.

Mặc định, một instance có thể tiếp tục chạy một giờ (heartbeat timeout) do termination lifecycle hook. Bạn có thể cấu hình timeout mặc định nếu một giờ không đủ để hoàn thành lifecycle action. Khi một lifecycle action đang diễn ra, bạn có thể kéo dài timeout bằng các lời gọi API [RecordLifecycleActionHeartbeat](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_RecordLifecycleActionHeartbeat.html).

Để biết thêm, xem [Amazon EC2 Auto Scaling lifecycle hooks](../07%20-%20Auto%20Scaling%20groups/07-07-00-lifecycle-hooks.md).

**💡 Giải thích thêm**

```
instance bị chọn terminate → termination lifecycle hook giữ lại (mặc định 1 giờ)
   biết qua: IMDS (trong instance) hoặc event notification (ngoài instance)
   cần thêm giờ: RecordLifecycleActionHeartbeat
   xong: CompleteLifecycleAction → terminate
Best-effort: action bị abandon → vẫn terminate (trừ khi có instance lifecycle policy)
```

---

## 2. Instance scale-in protection

**📘 Theo docs AWS**

Bạn có thể dùng instance scale-in protection để kiểm soát instance nào được chọn terminate trong scale-in event, đặc biệt để ngăn một instance đang tích cực xử lý một job chạy lâu bị terminate. Ví dụ, khi chạy workload dạng container, thường muốn bảo vệ mọi instance và chỉ gỡ bảo vệ cho các instance không có task hiện tại hoặc đã lên lịch. Các instance có thể tiếp tục poll job mới và bật lại bảo vệ khi có job mới được giao.

Bạn có thể bật scale-in protection ở cấp Auto Scaling group và cấp instance. Khi bạn bật scale-in protection ở cấp Auto Scaling group, chỉ các instance mới được bảo vệ khi chúng được tạo. Với instance hiện có, bạn có thể bật bảo vệ riêng lẻ.

Ứng dụng có thể đặt bảo vệ từ chính các instance, hoặc từ một control plane tập trung quản lý việc mỗi instance có thể terminate hay không. AWS khuyến nghị cách tập trung cho fleet lớn hoặc khi cần bật tắt bảo vệ thường xuyên, vì nó cho phép bạn gom (batch) các lời gọi [SetInstanceProtection](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_SetInstanceProtection.html) và tránh vấn đề API throttling.

Để biết thêm, xem [Use instance scale-in protection to control instance termination](08-08-03-ec2-auto-scaling-instance-protection.md).

**💡 Giải thích thêm**

Mẫu dùng cho container theo trang: bảo vệ tất cả → gỡ bảo vệ khi instance rảnh → bật lại khi nhận job mới. Fleet lớn → đặt bảo vệ từ control plane tập trung để batch `SetInstanceProtection`.

---

## 3. Custom termination policy

**📘 Theo docs AWS**

Giống instance scale-in protection, custom termination policy giúp bạn ngăn Amazon EC2 Auto Scaling group terminate các EC2 instance cụ thể. Instance unhealthy vẫn có thể bị terminate bất kể custom termination policy.

Auto Scaling group dùng default termination policy để xác định Amazon EC2 instance nào bị terminate trước. Nếu bạn muốn kiểm soát nhiều hơn instance nào bị terminate trước, bạn có thể triển khai custom termination policy bằng một Lambda function. Auto Scaling gọi function này bất cứ khi nào nó cần chọn instance để terminate, và sẽ chỉ terminate các instance mà function trả về. Nếu function lỗi, timeout, hoặc trả về danh sách rỗng, Auto Scaling không terminate instance nào trừ khi instance unhealthy.

Custom termination policy hữu ích khi ứng dụng có thể xác định instance nào đang rảnh hoặc an toàn để terminate. Việc này thường cần một control plane theo dõi workload trên toàn group.

Để biết thêm, xem [Create a custom termination policy with Lambda](08-08-02-lambda-custom-termination-policy.md).

---

## 4. Instance lifecycle policy

**📘 Theo docs AWS**

Instance lifecycle policy cung cấp bảo vệ khỏi việc Amazon EC2 Auto Scaling terminate khi một termination lifecycle action bị abandon. Khác với chỉ dùng lifecycle hook, instance lifecycle policy được thiết kế để đảm bảo instance chuyển sang retained state khi quy trình graceful shutdown không hoàn tất thành công.

Khi Auto Scaling chọn một instance để terminate, các termination lifecycle hook bạn đã cấu hình được kích hoạt và ứng dụng bắt đầu quy trình graceful shutdown. Nếu termination lifecycle action hoàn tất thành công với `CONTINUE`, instance terminate bình thường. Tuy nhiên, nếu một termination lifecycle action bị abandon vì bất kỳ lý do gì, instance lifecycle policy chuyển instance sang retained state thay vì terminate nó. Retained instance không được tính vào desired capacity của Auto Scaling group, nên instance thay thế được launch tự động. Bạn sẽ chịu phí Amazon EC2 tiêu chuẩn cho cả retained instance và instance thay thế cho tới khi bạn tự terminate retained instance bằng API [TerminateInstanceInAutoScalingGroup](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_TerminateInstanceInAutoScalingGroup.html).

Để dùng tính năng này, bạn phải cấu hình cả instance lifecycle policy với retention trigger `TerminateHookAbandon` đặt là `retain`, lẫn ít nhất một termination lifecycle hook. Vì retained instance phát sinh chi phí Amazon EC2 liên tục và cần hành động thủ công, việc theo dõi là rất quan trọng. Bạn nên bật CloudWatch metric như `GroupTerminatingRetainedInstances` và tạo CloudWatch alarm để cảnh báo khi instance vào retained state.

Để biết thêm, xem [Control instance retention with instance lifecycle policies](../07%20-%20Auto%20Scaling%20groups/07-07-03-00-instance-lifecycle-policy.md).

**💡 Giải thích thêm**

| Kết quả termination lifecycle action | Chỉ có hook | Hook + instance lifecycle policy (`TerminateHookAbandon` = `retain`) |
|---|---|---|
| `CONTINUE` | Terminate | Terminate |
| Abandon | Terminate ngay | **Retained** — không tính vào desired, có instance thay thế, tính phí cả hai tới khi bạn tự terminate |

Theo dõi bằng `GroupTerminatingRetainedInstances` + alarm.

---

## 5. Suspend hoàn toàn việc terminate

**📘 Theo docs AWS**

Nếu bạn cần kiểm soát hoàn toàn mọi việc terminate EC2 instance trong Amazon EC2 Auto Scaling group, hãy suspend process `Terminate`. AWS chỉ khuyến nghị dùng tùy chọn này nếu các tùy chọn trên không cho bạn mức kiểm soát cần cho dịch vụ. Bằng cách gọi [SuspendProcesses](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_SuspendProcesses.html) để suspend process `Terminate`, bạn ngăn Auto Scaling cố terminate vì bất kỳ lý do gì, trừ những lần terminate do người dùng yêu cầu qua API [TerminateInstanceInAutoScalingGroup](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_TerminateInstanceInAutoScalingGroup.html).

Để biết thêm, xem [Suspend and resume Amazon EC2 Auto Scaling processes](08-09-00-as-suspend-resume-processes.md).

---

## 6. Giới hạn

**📘 Theo docs AWS**

> **Quan trọng**
> Khi thiết kế ứng dụng trên Amazon EC2 Auto Scaling để xử lý êm việc terminate instance, hãy nhớ các giới hạn sau.

### 6.1 Instance unhealthy bỏ qua một số cơ chế bảo vệ

**📘 Theo docs AWS**

Nếu một instance unhealthy, Amazon EC2 Auto Scaling sẽ bắt đầu terminate nó ngay cả khi bạn có custom termination policy hoặc scale-in protection. Cách duy nhất để ngăn Auto Scaling thay thế instance unhealthy là suspend process `HealthCheck`, `ReplaceUnhealthy` hoặc `Terminate`. Bạn có thể dùng lifecycle hook và instance lifecycle policy để cho ứng dụng tắt êm hoặc sao chép dữ liệu cần khôi phục trước khi instance unhealthy bị terminate.

| Tính năng | Kiểm soát instance healthy | Kiểm soát instance unhealthy |
|---|---|---|
| Custom termination policy | ✅ Có | ❌ Không |
| Scale-in protection | ✅ Có | ❌ Không |
| Suspend process HealthCheck, ReplaceUnhealthy hoặc Terminate | ✅ Có | ✅ Có |
| Lifecycle hook | ✅ Có | ✅ Có |
| Instance lifecycle policy | ✅ Có | ✅ Có |

### 6.2 Chỉ lifecycle hook không đảm bảo graceful shutdown

**📘 Theo docs AWS**

Mặc định, termination lifecycle hook hoạt động theo kiểu best-effort. Nếu một termination lifecycle action bị abandon, Amazon EC2 Auto Scaling tiến hành terminate instance ngay. Bạn có thể kết hợp termination lifecycle hook với instance lifecycle policy để giữ lại instance khi termination lifecycle action bị abandon. Với tổ hợp này:

- Termination lifecycle hook cố graceful shutdown ứng dụng sau khi Auto Scaling kích hoạt việc terminate instance và việc draining từ mọi Elastic Load Balancing load balancer đã cấu hình hoàn tất.
- Nếu một termination lifecycle action bị abandon vì bất kỳ lý do gì, instance chuyển sang retained state thay vì bị terminate.
- Retained instance giữ nguyên trạng thái Amazon EC2 hiện tại, cho phép bạn tự hoàn tất quy trình shutdown hoặc điều tra lỗi.
- Bạn có thể tự terminate retained instance bằng cách gọi API [TerminateInstanceInAutoScalingGroup](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_TerminateInstanceInAutoScalingGroup.html) sau khi hoàn tất các hành động cần thiết.

Để biết thêm, xem [Control instance retention with instance lifecycle policies](../07%20-%20Auto%20Scaling%20groups/07-07-03-00-instance-lifecycle-policy.md).

### 6.3 Một số instance market option có thể bị gián đoạn với thông báo hạn chế

**📘 Theo docs AWS**

Nếu bạn dùng instance market option như Spot Instance và interruptible capacity reservation trong Auto Scaling group, Amazon EC2 có thể gián đoạn và thu hồi instance bất cứ lúc nào. Các gián đoạn này bỏ qua mọi cơ chế bảo vệ của Amazon EC2 Auto Scaling, gồm:

- Termination lifecycle hook
- Instance scale-in protection
- Custom termination policy
- Instance lifecycle policy
- Process bị suspend

Khi một Spot Instance nhận được interruption notice, bạn có khoảng hai phút để thực hiện các tác vụ graceful shutdown. Dù bạn có thể dùng termination lifecycle hook để phản ứng với Spot Instance interruption, instance sẽ bị terminate cưỡng bức khi hết cửa sổ hai phút, ngay cả khi lifecycle hook vẫn đang diễn ra. Instance lifecycle policy cũng không thể ngăn Spot Instance interruption.

Để biết thêm về việc xử lý Spot Instance interruption, xem [Spot Instance interruptions](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/spot-interruptions.html) và [Best practices for Amazon EC2 Spot](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/spot-best-practices.html) trong *Amazon EC2 User Guide*.

### 6.4 Terminate trực tiếp qua Amazon EC2 bỏ qua mọi cơ chế bảo vệ

**📘 Theo docs AWS**

Nếu bạn terminate một instance trong Auto Scaling group trực tiếp bằng API Amazon EC2 [TerminateInstances](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_TerminateInstances.html), việc terminate bỏ qua mọi cơ chế bảo vệ của Amazon EC2 Auto Scaling.

Để terminate instance trong Auto Scaling group mà vẫn tôn trọng các cơ chế bảo vệ đã cấu hình, hãy dùng API [TerminateInstanceInAutoScalingGroup](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_TerminateInstanceInAutoScalingGroup.html) thay thế.

**💡 Giải thích thêm**

| Nguồn terminate | Cơ chế bảo vệ của Auto Scaling có tác dụng? |
|---|---|
| Scale in / rebalance / instance refresh | Có (tùy cơ chế, xem bảng 6.1) |
| Instance unhealthy | Chỉ lifecycle hook, instance lifecycle policy, suspend process |
| Spot interruption / interruptible capacity reservation | **Không** — chỉ có ~2 phút |
| EC2 `TerminateInstances` | **Không** — dùng `TerminateInstanceInAutoScalingGroup` thay thế |

---

## 7. Kịch bản ví dụ

**📘 Theo docs AWS**

Khi dùng Amazon EC2 Auto Scaling, bạn có thể chọn bao nhiêu phần quản lý fleet để Auto Scaling xử lý thay bạn, so với bao nhiêu quyền kiểm soát trực tiếp bạn giữ lại với quyết định terminate EC2 instance. Workload càng nhạy cảm với việc terminate instance, bạn càng có thể muốn giữ nhiều quyền kiểm soát hơn. Các ví dụ sau mô tả workload với mức chịu đựng khác nhau và cấu hình được khuyến nghị:

### 7.1 Ví dụ 1: Node của cơ sở dữ liệu phân tán (chịu đựng thấp)

**📘 Theo docs AWS**

Bạn chạy một cơ sở dữ liệu phân tán, trong đó mỗi EC2 instance giữ một partition dữ liệu với replication factor 3. Mất nhiều instance giữ replica của cùng một partition có thể gây mất dữ liệu hoặc làm partition đó không khả dụng.

**Thách thức:** Auto Scaling có thể terminate instance nhanh hơn tốc độ dữ liệu được re-replicate sang các node khác, và việc terminate có thể giảm capacity xuống dưới mức cần để duy trì replication factor.

Cân nhắc các cấu hình sau:

- Bật [instance scale-in protection](08-08-03-ec2-auto-scaling-instance-protection.md) trên mọi database instance; chỉ gỡ bằng chương trình sau khi xác nhận dữ liệu đã được replicate an toàn ở nơi khác.
- Cấu hình [termination lifecycle hook](../07%20-%20Auto%20Scaling%20groups/07-07-00-lifecycle-hooks.md) với timeout kéo dài kết hợp với instance lifecycle policy để cho việc chuyển dữ liệu hoàn tất.
- Đặt [instance maintenance policy](../07%20-%20Auto%20Scaling%20groups/07-06-00-ec2-auto-scaling-instance-maintenance-policy.md) với minimum healthy percentage 100% để duy trì capacity cần thiết.

### 7.2 Ví dụ 2: Xử lý job chạy lâu (chịu đựng trung bình)

**📘 Theo docs AWS**

Bạn có một Amazon SQS queue thu thập các message đến cho các job chạy lâu. Khi một message mới đến, một EC2 instance lấy message và bắt đầu một job mất 3 giờ để xử lý. Khi queue tăng, Auto Scaling thêm instance dựa trên scaling policy. Khi queue giảm, Auto Scaling terminate instance.

**Thách thức:** Auto Scaling có thể terminate một instance đã xử lý job được 3 giờ thay vì một instance đang rảnh. Job có thể được chạy lại trên instance khác, nhưng bạn mất tiến độ đáng kể.

Cân nhắc các cấu hình sau:

- Cấu hình một [custom termination policy](08-08-02-lambda-custom-termination-policy.md) ưu tiên terminate instance rảnh trước.
- Dùng [termination lifecycle hook](../07%20-%20Auto%20Scaling%20groups/07-07-00-lifecycle-hooks.md) để cho job đang dở hoàn tất.
- Bật [instance scale-in protection](08-08-03-ec2-auto-scaling-instance-protection.md) bằng chương trình khi instance bắt đầu một job, và gỡ khi job hoàn tất.

### 7.3 Ví dụ 3: Worker fleet cho môi trường test (chịu đựng cao)

**📘 Theo docs AWS**

Bạn chạy một fleet EC2 instance thực thi automated test, job của CI/CD pipeline, hoặc workload phát triển. Các worker instance này lấy task từ một queue, và kết quả test có thể được tạo lại nếu một job thất bại.

**Thách thức:** Job test có thể bị gián đoạn trong scale-in event, nhưng vì test có thể chạy lại mà không ảnh hưởng gì, bạn muốn tối ưu chi phí và sự đơn giản hơn là tính khả dụng không gián đoạn.

Cân nhắc các cấu hình sau:

- Dùng [termination lifecycle hook](../07%20-%20Auto%20Scaling%20groups/07-07-00-lifecycle-hooks.md) để cho các request đang xử lý hoàn tất.
- Cân nhắc dùng [Spot Instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-spot-instances.html) với allocation strategy capacity-optimized để giảm chi phí thêm nữa.

**💡 Giải thích thêm**

| Ví dụ | Mức chịu đựng | Scale-in protection | Lifecycle hook | Khác |
|---|---|---|---|---|
| 1. Database phân tán | Thấp | Bật cho mọi instance, gỡ khi đã replicate | Timeout dài + instance lifecycle policy | Instance maintenance policy, min healthy 100% |
| 2. Job 3 giờ từ SQS | Trung bình | Bật khi bắt đầu job, gỡ khi xong | Cho job dở hoàn tất | Custom termination policy: terminate instance rảnh trước |
| 3. Worker test/CI | Cao | — | Cho request đang chạy hoàn tất | Spot + capacity-optimized |
