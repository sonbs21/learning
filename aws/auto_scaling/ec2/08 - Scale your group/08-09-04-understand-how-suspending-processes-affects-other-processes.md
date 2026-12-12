# How suspended processes affect other processes

> Nguồn: **Amazon EC2 Auto Scaling User Guide — How suspended processes affect other processes**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/understand-how-suspending-processes-affects-other-processes.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên process (`Launch`, `Terminate`, `AZRebalance`…), *suspend/resume*, tên thiết lập trên console và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-09-00-as-suspend-resume-processes.md](08-09-00-as-suspend-resume-processes.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [`Launch` bị suspend](#1-launch-bị-suspend)
2. [`Terminate` bị suspend](#2-terminate-bị-suspend)
3. [`AddToLoadBalancer` bị suspend](#3-addtoloadbalancer-bị-suspend)
4. [`AlarmNotification` bị suspend](#4-alarmnotification-bị-suspend)
5. [`AZRebalance` bị suspend](#5-azrebalance-bị-suspend)
6. [`HealthCheck` bị suspend](#6-healthcheck-bị-suspend)
7. [`InstanceRefresh` bị suspend](#7-instancerefresh-bị-suspend)
8. [`ReplaceUnhealthy` bị suspend](#8-replaceunhealthy-bị-suspend)
9. [`ScheduledActions` bị suspend](#9-scheduledactions-bị-suspend)
10. [Lưu ý bổ sung](#10-lưu-ý-bổ-sung)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các phần sau mô tả điều gì xảy ra khi từng process khác nhau bị suspend riêng lẻ.

---

## 1. `Launch` bị suspend

**📘 Theo docs AWS**

- `AlarmNotification` vẫn hoạt động, nhưng Auto Scaling group không thể khởi động scale-out activity cho các alarm đang vượt ngưỡng.
- `ScheduledActions` hoạt động, nhưng Auto Scaling group không thể khởi động scale-out activity cho bất kỳ scheduled action nào xảy ra.
- `AZRebalance` ngừng cân bằng lại group.
- `ReplaceUnhealthy` tiếp tục terminate instance unhealthy, nhưng không launch instance thay thế. Khi bạn resume process `Launch`, Amazon EC2 Auto Scaling lập tức thay thế mọi instance nó đã terminate trong thời gian `Launch` bị suspend.
- `InstanceRefresh` không thay thế instance.

---

## 2. `Terminate` bị suspend

**📘 Theo docs AWS**

- `AlarmNotification` vẫn hoạt động, nhưng Auto Scaling group không thể khởi động scale in activity cho các alarm đang vượt ngưỡng.
- `ScheduledActions` hoạt động, nhưng Auto Scaling group không thể khởi động scale in activity cho bất kỳ scheduled action nào xảy ra.
- `AZRebalance` vẫn hoạt động nhưng không chạy đúng. Nó có thể launch instance mới mà không terminate instance cũ. Việc này có thể khiến Auto Scaling group lớn hơn maximum size tới 10 phần trăm, vì điều này được cho phép tạm thời trong các hoạt động cân bằng lại. Auto Scaling group có thể vẫn ở trên maximum size cho tới khi bạn resume process `Terminate`.
- `ReplaceUnhealthy` không hoạt động nhưng `HealthCheck` thì có. Khi `Terminate` được resume, process `ReplaceUnhealthy` lập tức bắt đầu chạy. Nếu có instance nào bị đánh dấu unhealthy trong khi `Terminate` bị suspend, chúng được thay thế ngay.
- `InstanceRefresh` không thay thế instance.

---

## 3. `AddToLoadBalancer` bị suspend

**📘 Theo docs AWS**

- Amazon EC2 Auto Scaling launch instance nhưng không thêm chúng vào target group của load balancer hoặc Classic Load Balancer. Khi bạn resume process `AddToLoadBalancer`, nó tiếp tục thêm instance vào load balancer khi chúng được launch. Tuy nhiên, nó không thêm các instance đã được launch trong khi process này bị suspend. Bạn phải đăng ký các instance đó thủ công.

---

## 4. `AlarmNotification` bị suspend

**📘 Theo docs AWS**

- Amazon EC2 Auto Scaling không gọi scaling policy khi ngưỡng của CloudWatch alarm bị vượt. Khi bạn resume `AlarmNotification`, Amazon EC2 Auto Scaling xét các policy có ngưỡng alarm đang bị vượt tại thời điểm đó.

---

## 5. `AZRebalance` bị suspend

**📘 Theo docs AWS**

- Amazon EC2 Auto Scaling không cố phân bố lại instance sau một số sự kiện. Tuy nhiên, nếu có scale-out hoặc scale in event, scaling process vẫn cố cân bằng các Availability Zone. Ví dụ, khi scale out, nó launch instance ở Availability Zone có ít instance nhất. Nếu group mất cân bằng trong khi `AZRebalance` bị suspend và bạn resume nó, Amazon EC2 Auto Scaling cố cân bằng lại group. Nó gọi `Launch` trước rồi đến `Terminate`.
- Warm pool không bị ảnh hưởng khi `AZRebalance` bị suspend.

---

## 6. `HealthCheck` bị suspend

**📘 Theo docs AWS**

- Amazon EC2 Auto Scaling ngừng đánh dấu instance unhealthy dựa trên EC2 và Elastic Load Balancing health check. Custom health check của bạn tiếp tục hoạt động bình thường. Sau khi suspend `HealthCheck`, nếu cần, bạn có thể đặt health state của instance trong group thủ công và để `ReplaceUnhealthy` thay thế chúng.

---

## 7. `InstanceRefresh` bị suspend

**📘 Theo docs AWS**

- Amazon EC2 Auto Scaling ngừng thay thế instance do instance refresh. Nếu đang có một instance refresh diễn ra, việc này tạm dừng thao tác mà không hủy nó.

---

## 8. `ReplaceUnhealthy` bị suspend

**📘 Theo docs AWS**

- Amazon EC2 Auto Scaling ngừng thay thế instance bị đánh dấu unhealthy. Instance không qua EC2 hoặc Elastic Load Balancing health check vẫn bị đánh dấu unhealthy. Ngay khi bạn resume process `ReplaceUnhealthy`, Amazon EC2 Auto Scaling thay thế các instance bị đánh dấu unhealthy trong khi process này bị suspend. Process `ReplaceUnhealthy` gọi `Terminate` trước rồi đến `Launch`.

---

## 9. `ScheduledActions` bị suspend

**📘 Theo docs AWS**

- Amazon EC2 Auto Scaling không chạy các scheduled action được lên lịch chạy trong thời gian suspend. Khi bạn resume `ScheduledActions`, Amazon EC2 Auto Scaling chỉ xét các scheduled action mà thời gian lên lịch chưa qua.

**💡 Giải thích thêm**

Điều gì xảy ra khi **resume**, theo mục 1–9:

| Process được resume | Việc bị bỏ lỡ có được bù? |
|---|---|
| `Launch` | Có — thay ngay instance mà `ReplaceUnhealthy` đã terminate |
| `Terminate` | Có — `ReplaceUnhealthy` chạy ngay, thay instance unhealthy |
| `AddToLoadBalancer` | **Không** — instance launch lúc suspend phải tự đăng ký |
| `AlarmNotification` | Chỉ xét alarm **đang** vượt ngưỡng |
| `AZRebalance` | Có — cân bằng lại (`Launch` rồi `Terminate`) |
| `ReplaceUnhealthy` | Có — thay instance đã bị đánh dấu (`Terminate` rồi `Launch`) |
| `ScheduledActions` | **Không** — chỉ xét action chưa tới giờ |
| `InstanceRefresh` | Instance refresh chỉ bị tạm dừng, không bị hủy |

---

## 10. Lưu ý bổ sung

**📘 Theo docs AWS**

Ngoài ra, khi `Launch` hoặc `Terminate` bị suspend, các tính năng sau có thể không hoạt động đúng:

- **Maximum instance lifetime** – Khi `Launch` hoặc `Terminate` bị suspend, tính năng maximum instance lifetime không thể thay thế instance nào.
- **Spot Instance interruption** – Nếu `Terminate` bị suspend và Auto Scaling group có Spot Instance, chúng vẫn có thể bị terminate khi Spot capacity không còn khả dụng. Trong khi `Launch` bị suspend, Amazon EC2 Auto Scaling không thể launch instance thay thế từ một Spot Instance pool khác, hoặc từ cùng Spot Instance pool khi nó khả dụng trở lại.
- **Capacity Rebalancing** – Nếu `Terminate` bị suspend và bạn dùng Capacity Rebalancing để xử lý Spot Instance interruption, dịch vụ Amazon EC2 Spot vẫn có thể terminate instance khi Spot capacity không còn khả dụng. Nếu `Launch` bị suspend, Amazon EC2 Auto Scaling không thể launch instance thay thế từ một Spot Instance pool khác, hoặc từ cùng Spot Instance pool khi nó khả dụng trở lại.
- **Attach và detach instance** – Khi `Launch` và `Terminate` bị suspend, bạn có thể detach instance đang attach vào Auto Scaling group, nhưng trong khi `Launch` bị suspend, bạn không thể attach instance mới vào group.
- **Standby instance** – Khi `Launch` và `Terminate` bị suspend, bạn có thể đưa instance vào trạng thái `Standby`, nhưng trong khi `Launch` bị suspend, bạn không thể đưa instance ở trạng thái `Standby` trở lại phục vụ.

**💡 Giải thích thêm**

| Tính năng | `Launch` bị suspend | `Terminate` bị suspend |
|---|---|---|
| Maximum instance lifetime | Không thay được | Không thay được |
| Spot interruption / Capacity Rebalancing | Không launch được thay thế | Spot vẫn bị terminate |
| Attach / detach | Không attach được; detach được | Detach được |
| Standby | Vào được, **không** ra được | Vào được |
