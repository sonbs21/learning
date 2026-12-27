# Launch instances synchronously

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Launch instances synchronously**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/launch-instances-synchronously.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên API (`LaunchInstances`, `CreateFleet`…) và tham số giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-00-auto-scaling-groups.md](07-00-auto-scaling-groups.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Synchronous provisioning và asynchronous scaling](#1-synchronous-provisioning-và-asynchronous-scaling)
2. [Giới hạn và lưu ý](#2-giới-hạn-và-lưu-ý)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling cung cấp hai phương thức để launch instance trong Auto Scaling group: hành vi scale bất đồng bộ (asynchronous) và provisioning đồng bộ (synchronous) bằng API LaunchInstances.

Với synchronous provisioning, bạn dùng API LaunchInstances để yêu cầu một số instance cụ thể ở một Availability Zone cụ thể. Synchronous provisioning mang lại các lợi ích sau:

- Phản hồi tức thì về khả năng sẵn có của capacity ở các Availability Zone cụ thể
- Kiểm soát chính xác instance được launch ở Availability Zone nào
- Có instance ID xác định để dùng ngay trong các hệ thống orchestration
- Quyết định scale theo thời gian thực dựa trên ràng buộc capacity thực tế
- Scale nhanh hơn nhờ loại bỏ thời gian chờ của việc launch bất đồng bộ của Auto Scaling

Với asynchronous Auto Scaling, khi bạn đổi desired capacity hoặc khi một scaling policy được kích hoạt, Amazon EC2 Auto Scaling xử lý scaling request và launch instance ở chế độ nền. Bạn phải theo dõi scaling activity hoặc describe Auto Scaling group để xác định khi nào instance được launch thành công.

> **Lưu ý**
> - API LaunchInstances **chỉ** hoạt động với Auto Scaling group dùng launch template. Auto Scaling group dùng launch configuration không được hỗ trợ. Nếu Auto Scaling group của bạn dùng launch configuration, bạn phải migrate sang launch template trước khi dùng synchronous provisioning.
> - API LaunchInstances hỗ trợ mixed instances policy chỉ với purchase option **toàn On-Demand** hoặc **toàn Spot**. Không hỗ trợ policy trộn cả On-Demand lẫn Spot Instance.
> - Với Auto Scaling group trải trên nhiều Availability Zone, bạn phải chỉ định Availability Zone hoặc subnet đích. Với group một AZ, tham số này là tùy chọn.

---

## 1. Synchronous provisioning và asynchronous scaling

### 1.1 Synchronous provisioning

**📘 Theo docs AWS**

Khi bạn dùng API LaunchInstances, Amazon EC2 Auto Scaling:

- Lập tức cố launch các instance được yêu cầu bằng CreateFleet
- Chờ CreateFleet trả về instance ID rồi mới phản hồi
- Trả về instance ID, instance type và thông tin Availability Zone khi thành công
- Trả về mã lỗi và chi tiết cụ thể khi thất bại
- Cung cấp phản hồi tức thì, cho phép ra quyết định scale theo thời gian thực

### 1.2 Asynchronous scaling

**📘 Theo docs AWS**

Khi bạn dùng các phương thức Auto Scaling bất đồng bộ như đổi desired capacity hay dùng scaling policy, Amazon EC2 Auto Scaling:

- Cập nhật desired capacity trong API nhưng không trả về instance ngay
- Tự động lên kế hoạch launch instance qua các Availability Zone
- Launch instance qua các workflow chạy nền
- Tự động phân bố capacity qua nhiều Availability Zone để cân bằng
- Xử lý lỗi launch bằng logic retry tích hợp sẵn

Bạn phải poll scaling activity hoặc describe Auto Scaling group để kiểm tra trạng thái của các thao tác launch.

**💡 Giải thích thêm**

| | Synchronous (`LaunchInstances`) | Asynchronous (desired capacity / scaling policy) |
|---|---|---|
| Kết quả trả về | Instance ID, type, AZ ngay trong response | Không trả instance ngay; phải poll |
| Chọn AZ | Bạn chỉ định (một AZ mỗi lần gọi) | Auto Scaling tự phân bố, cân bằng |
| Khi lỗi | Trả mã lỗi cụ thể | Retry tích hợp sẵn |
| Yêu cầu | Launch template; không trộn On-Demand + Spot | — |

---

## 2. Giới hạn và lưu ý

**📘 Theo docs AWS**

Khi làm việc với synchronous provisioning, lưu ý các điểm và giới hạn sau:

- **Trạng thái instance sau khi launch**: Instance do API trả về đang ở trạng thái pending. Chúng vẫn có thể thất bại trong các quá trình workflow sau đó hoặc ở lifecycle hook. Response API thành công nghĩa là EC2 đã chấp nhận launch request và trả về instance ID. Instance không tự động được coi là sẵn sàng hoàn toàn cho workload và phải hoàn tất các quá trình lifecycle chuẩn của EC2 và Auto Scaling.
- **Giới hạn với warm pool**: Auto Scaling group có warm pool hiện **không được hỗ trợ**. Nếu bạn gọi API LaunchInstances trên một Auto Scaling group có cấu hình warm pool, API thực hiện cold start thay vì dùng instance từ warm pool và trả về lỗi UnsupportedOperation. Để biết thêm về cold start, xem [Limitations of warm pools](07-08-00-ec2-auto-scaling-warm-pools.md#5-giới-hạn).
- **Timeout và retry của API**: Nếu thao tác CreateFleet bên dưới mất lâu hơn dự kiến, API có thể timeout và trả về một idempotency token. Bạn có thể retry với cùng ClientToken để theo dõi thao tác launch ban đầu, hoặc dùng describe-instances với client token để kiểm tra các instance đã được launch.
- **Ràng buộc Availability Zone**: Nếu Auto Scaling group trải trên nhiều Availability Zone và bật Availability Zone rebalancing, việc launch instance đồng bộ có thể gây xung đột vận hành:
  - Giới hạn một AZ mỗi lần gọi: Mỗi lần gọi API LaunchInstances chỉ nhắm được một Availability Zone, kể cả khi Auto Scaling group trải trên nhiều zone.
  - Xung đột với AZ rebalancing: Nếu Auto Scaling group bật AZ rebalancing, các lần gọi tuần tự ở các AZ khác nhau có thể kích hoạt thêm các lần launch bất đồng bộ, dẫn tới nhiều instance hơn dự định. Cân nhắc tạm dừng AZ rebalancing để kiểm soát capacity chính xác. Để biết thêm, xem [Suspend and resume Amazon EC2 Auto Scaling processes](../08%20-%20Scale%20your%20group/08-09-00-as-suspend-resume-processes.md).
- **Thành công một phần**: API `LaunchInstances` có thể trả về thành công một phần nếu chỉ một phần capacity được yêu cầu có sẵn, đây là hành vi bình thường của EC2. API trả về các instance launch thành công cùng chi tiết lỗi cho các lần launch thất bại. Với các use case cần mọi instance launch cùng lúc (như ứng dụng cần mọi instance ở cùng AZ để có độ trễ thấp), bạn sẽ cần terminate các instance đã launch một phần và retry ở AZ khác. Cân nhắc hành vi này khi thiết kế logic retry cho các workload nhạy cảm về capacity.
- **Instance weight**: Nếu Auto Scaling group dùng instance weight, tham số RequestedCapacity biểu thị số đơn vị capacity có trọng số, không phải số instance. Số instance thực tế được launch phụ thuộc vào instance type được chọn và weight đã cấu hình của chúng. EC2 Auto Scaling giới hạn **100 instance mỗi lần gọi API**, bất kể weighted capacity được yêu cầu.
- **Nhiều instance type**: API LaunchInstances dùng mixed instances policy hiện có của Auto Scaling group để xác định launch instance type nào. API launch instance theo allocation strategy và thứ tự ưu tiên instance type của group.

**Các trang con**

- [Launching instances with synchronous provisioning](07-03-01-launching-instances-synchronous-provisioning.md)
