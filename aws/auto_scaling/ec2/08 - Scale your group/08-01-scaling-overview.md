# Choose your scaling method

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Choose your scaling method**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/scaling-overview.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên các phương pháp scaling giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-00-scale-your-group.md](08-00-scale-your-group.md)

---

## 1. Các phương pháp scaling

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling cung cấp nhiều cách để scale Auto Scaling group.

**Duy trì số instance cố định**

Mặc định, một Auto Scaling group không gắn scaling policy hay scheduled action nào, nên nó duy trì kích thước cố định. Sau khi tạo Auto Scaling group, group bắt đầu bằng việc launch đủ instance để đạt desired capacity. Nếu không có điều kiện scaling nào gắn với group, nó tiếp tục duy trì desired capacity ngay cả khi một instance trở nên unhealthy. Amazon EC2 Auto Scaling theo dõi health của từng instance trong Auto Scaling group. Khi phát hiện một instance unhealthy, nó thay instance đó bằng một instance mới. Bạn có thể đọc mô tả chi tiết hơn về quy trình này ở [Health checks for instances in an Auto Scaling group](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md).

**Scale thủ công**

Manual scaling là cách cơ bản nhất để scale Auto Scaling group. Bạn có thể cập nhật desired capacity của Auto Scaling group hoặc terminate instance trong group. Để biết thêm, xem [Manual scaling for Amazon EC2 Auto Scaling](08-04-ec2-auto-scaling-scaling-manually.md).

**Scale theo lịch**

Scale theo lịch nghĩa là scaling action được thực hiện tự động theo ngày và giờ. Cách này hữu ích khi bạn biết chính xác khi nào cần tăng hoặc giảm số instance trong group, đơn giản vì nhu cầu phát sinh theo một lịch có thể dự đoán được. Để biết thêm, xem [Scheduled scaling for Amazon EC2 Auto Scaling](08-05-00-ec2-auto-scaling-scheduled-scaling.md).

**Scale động theo nhu cầu**

Một cách nâng cao hơn để scale tài nguyên, dùng dynamic scaling, cho phép bạn định nghĩa scaling policy tự động thay đổi kích thước Auto Scaling group để đáp ứng thay đổi của nhu cầu. Ví dụ, giả sử bạn có một web application hiện chạy trên hai instance và bạn muốn CPU utilization của Auto Scaling group ở quanh mức 50% khi tải của ứng dụng thay đổi. Phương pháp này hữu ích để scale khi traffic thay đổi mà bạn không biết khi nào traffic sẽ thay đổi. Bạn có thể cấu hình scaling policy phản ứng thay bạn. Có nhiều loại policy (hoặc kết hợp chúng) mà bạn có thể dùng để scale theo thay đổi traffic. Để biết thêm, xem [Dynamic scaling for Amazon EC2 Auto Scaling](08-06-00-as-scale-based-on-demand.md).

**Scale chủ động**

Bạn cũng có thể kết hợp predictive scaling và dynamic scaling (lần lượt là cách tiếp cận chủ động và phản ứng) để scale EC2 capacity nhanh hơn. Dùng predictive scaling để tăng số EC2 instance trong Auto Scaling group **trước** các mẫu traffic theo ngày và theo tuần. Để biết thêm, xem [Predictive scaling for Amazon EC2 Auto Scaling](08-07-00-ec2-auto-scaling-predictive-scaling.md).

**💡 Giải thích thêm**

| Phương pháp | Dùng khi | Cơ chế |
|---|---|---|
| Số instance cố định (mặc định) | Muốn giữ đúng desired capacity | Không có policy/scheduled action; instance unhealthy được thay |
| Manual scaling | Cách cơ bản nhất | Sửa desired capacity hoặc terminate instance |
| Scheduled scaling | Biết **trước** thời điểm nhu cầu thay đổi | Scaling action theo ngày giờ |
| Dynamic scaling | **Không biết** khi nào traffic đổi | Scaling policy phản ứng (ví dụ giữ CPU ~50%) |
| Predictive + dynamic | Traffic có mẫu theo ngày/tuần | Predictive tăng trước (chủ động), dynamic phản ứng |
