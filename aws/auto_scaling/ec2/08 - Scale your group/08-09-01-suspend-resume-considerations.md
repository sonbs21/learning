# Considerations for suspending processes

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Considerations for suspending processes**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/suspend-resume-considerations.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên process (`Launch`, `Terminate`, `AZRebalance`…), *suspend/resume*, tên thiết lập trên console và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-09-00-as-suspend-resume-processes.md](08-09-00-as-suspend-resume-processes.md)

---

**📘 Theo docs AWS**

Cân nhắc những điều sau trước khi suspend process:

- Suspend `AlarmNotification` cho phép bạn tạm dừng các target tracking, step và simple scaling policy của group mà không phải xóa scaling policy hay CloudWatch alarm gắn với chúng. Để tạm dừng từng scaling policy riêng lẻ, xem [Disable a scaling policy for an Auto Scaling group](08-06-06-as-enable-disable-scaling-policy.md).
- Bạn có thể chọn suspend process `HealthCheck` và `ReplaceUnhealthy` để reboot instance mà Amazon EC2 Auto Scaling không terminate instance dựa trên health check. Tuy nhiên, nếu bạn cần Amazon EC2 Auto Scaling tiếp tục health check các instance còn lại, hãy dùng tính năng standby thay thế. Để biết thêm, xem [Temporarily remove instances from your Auto Scaling group](../07%20-%20Auto%20Scaling%20groups/07-12-as-enter-exit-standby.md).
- Nếu bạn suspend process `Launch` và `Terminate`, hoặc `AZRebalance`, rồi thay đổi Auto Scaling group, ví dụ detach instance hoặc đổi các Availability Zone được chỉ định, group có thể mất cân bằng giữa các Availability Zone. Nếu điều đó xảy ra, sau khi bạn resume các process bị suspend, Amazon EC2 Auto Scaling dần phân bố lại instance đều giữa các Availability Zone.
- Nếu bạn suspend process `Terminate`, bạn vẫn có thể buộc terminate instance bằng lệnh [delete-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/delete-auto-scaling-group.html) với tùy chọn force delete.
- Suspend process `Terminate` chỉ áp dụng cho instance đang ở trạng thái `InService`. Nó không ngăn việc terminate instance ở trạng thái khác, như `Pending`, hoặc instance resume từ standby không thành công.
- Process `RemoveFromLoadBalancerLowPriority` có thể bỏ qua khi nó xuất hiện trong các lời gọi describe Auto Scaling group bằng AWS CLI hoặc SDK. Process này đã deprecated và chỉ được giữ để tương thích ngược.

**💡 Giải thích thêm**

| Muốn | Theo trang |
|---|---|
| Tạm dừng mọi scaling policy | Suspend `AlarmNotification` (policy và alarm vẫn còn) |
| Tạm dừng một policy | Disable policy đó |
| Reboot instance không bị thay | Suspend `HealthCheck` + `ReplaceUnhealthy` — hoặc standby nếu vẫn cần health check các instance khác |

- Suspend `Launch`/`Terminate`/`AZRebalance` rồi đổi group → có thể lệch AZ; resume xong mới cân bằng lại dần.
- Suspend `Terminate` chỉ giữ instance `InService`; force delete group vẫn terminate được.
- Thấy `RemoveFromLoadBalancerLowPriority` → bỏ qua (deprecated).
