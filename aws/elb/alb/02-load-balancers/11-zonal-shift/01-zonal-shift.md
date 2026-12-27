# Zonal shift cho ALB

> Nguồn: [Zonal shift for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/zonal-shift.html)

- **Zonal shift** và **zonal autoshift** là tính năng của **Amazon Application Recovery Controller (ARC)**. Với zonal shift, bạn **chuyển traffic khỏi một AZ bị suy giảm chỉ bằng một thao tác**, tiếp tục vận hành từ các AZ khỏe khác trong Region.
- Với **zonal autoshift**, bạn **ủy quyền cho AWS** tự chuyển traffic của ứng dụng khỏi một AZ khi có sự cố, nhằm rút ngắn thời gian phục hồi. AWS bắt đầu autoshift khi giám sát nội bộ cho thấy AZ bị suy giảm có thể ảnh hưởng khách hàng.
- Khi bắt đầu zonal shift, load balancer **ngừng gửi traffic mới** tới AZ bị ảnh hưởng. ARC tạo zonal shift **ngay lập tức**, nhưng các kết nối **đang diễn ra** trong AZ cần một thời gian ngắn để hoàn tất, tùy hành vi client và việc tái sử dụng kết nối. Tùy cài đặt DNS và các yếu tố khác, kết nối hiện có có thể xong trong vài phút hoặc lâu hơn. Xem [Limit the time that clients stay connected to your endpoints](https://docs.aws.amazon.com/r53recovery/latest/dg/route53-arc-best-practices.zonal-shifts.html#arc-zonal-shift.existing-connections).

**Nội dung:**
- [Trước khi bắt đầu](#trước-khi-bắt-đầu-zonal-shift)
- [Cross-zone load balancing](#cross-zone-load-balancing)
- [Administrative override](#administrative-override-của-zonal-shift)
- [Bật zonal shift](02-enable-zonal-shift.md) · [Bắt đầu](03-start-zonal-shift.md) · [Cập nhật](04-update-zonal-shift.md) · [Hủy](05-cancel-zonal-shift.md)

## Trước khi bắt đầu zonal shift

- Zonal shift **tắt mặc định** và phải **bật trên từng ALB**. Xem [Bật zonal shift](02-enable-zonal-shift.md).
- Mỗi lần chỉ bắt đầu zonal shift cho **một AZ** của một load balancer; **không** bắt đầu cho nhiều AZ.
- AWS **chủ động gỡ IP zonal** của load balancer khỏi DNS khi nhiều sự cố hạ tầng ảnh hưởng dịch vụ. **Luôn kiểm tra capacity hiện tại của AZ** trước khi bắt đầu zonal shift. Nếu load balancer **tắt cross-zone** và bạn dùng zonal shift để gỡ IP zonal, AZ bị shift cũng **mất capacity target**.
- Xem [Best practices for zonal shifts in ARC](https://docs.aws.amazon.com/r53recovery/latest/dg/route53-arc-best-practices.zonal-shifts.html).

## Cross-zone load balancing

Khi bắt đầu zonal shift trên ALB **bật cross-zone load balancing**, mọi traffic tới target trong AZ bị ảnh hưởng **bị chặn**, và IP zonal **bị gỡ khỏi DNS**.

**Lợi ích:**
- Phục hồi nhanh hơn khi AZ gặp sự cố.
- Chuyển traffic sang AZ khỏe khi phát hiện lỗi ở một AZ.
- Kiểm tra tính toàn vẹn ứng dụng bằng cách giả lập và xác định lỗi, tránh downtime ngoài kế hoạch.

## Administrative override của zonal shift

- Target của ALB có thêm trạng thái **`AdministrativeOverride`**, **độc lập** với trạng thái `TargetHealth`.
- Khi bắt đầu zonal shift, mọi target trong zone bị shift được coi là **administratively overridden**. ALB **ngừng định tuyến traffic mới** tới chúng. Kết nối hiện có vẫn giữ cho tới khi **tự đóng**.
- Các trạng thái `AdministrativeOverride`:

| Trạng thái | Ý nghĩa |
|---|---|
| `unknown` | Không lan truyền được trạng thái do lỗi nội bộ. |
| `no_override` | Không có override nào đang hoạt động trên target. |
| `zonal_shift_active` | Zonal shift đang hoạt động ở AZ của target. |
