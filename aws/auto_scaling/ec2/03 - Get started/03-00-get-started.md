# Get started with Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Get started with Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/get-started-with-ec2-auto-scaling.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên khái niệm giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Phần mở đầu

**📘 Theo docs AWS**

Để bắt đầu với Amazon EC2 Auto Scaling, bạn có thể làm theo các tutorial giới thiệu dịch vụ.

**Các chủ đề**

- [Tutorial: Create your first Auto Scaling group](03-01-tutorial-create-your-first-auto-scaling-group.md)
- [Tutorial: Set up a scaled and load-balanced application](03-02-tutorial-scaled-and-load-balanced-application.md)

Với các tutorial khác tập trung vào những công cụ cụ thể để quản lý vòng đời instance trong Auto Scaling group, xem các chủ đề sau:

- [Tutorial: Configure a lifecycle hook that invokes a Lambda function](../07%20-%20Auto%20Scaling%20groups/07-07-08-tutorial-lifecycle-hook-lambda.md). Tutorial này hướng dẫn cách dùng Amazon EventBridge để tạo rule gọi Lambda function dựa trên các sự kiện xảy ra với instance trong Auto Scaling group.
- [Tutorial: Use data script and instance metadata to retrieve lifecycle state](../07%20-%20Auto%20Scaling%20groups/07-07-07-tutorial-lifecycle-hook-instance-metadata.md). Tutorial này hướng dẫn cách dùng Instance Metadata Service (IMDS) để gọi một hành động từ bên trong chính instance.

Trước khi tạo Auto Scaling group cho ứng dụng, hãy xem xét kỹ ứng dụng của bạn khi nó chạy trên AWS Cloud. Cân nhắc những điều sau:

- Auto Scaling group nên trải qua bao nhiêu Availability Zone.
- Những tài nguyên có sẵn nào có thể dùng được, như security group hoặc Amazon Machine Image (AMI).
- Bạn muốn scale để tăng hoặc giảm capacity, hay chỉ muốn đảm bảo luôn có một số server cụ thể đang chạy. Lưu ý rằng Amazon EC2 Auto Scaling có thể làm **cả hai cùng lúc**.
- Những metric nào liên quan nhất đến hiệu năng ứng dụng của bạn.
- Mất bao lâu để launch và provision một server.

Bạn càng hiểu ứng dụng của mình, bạn càng có thể làm kiến trúc Auto Scaling hiệu quả hơn.

**💡 Giải thích thêm**

Năm câu hỏi cần trả lời trước khi tạo group, theo trang này:

| Câu hỏi | Liên quan đến |
|---|---|
| Bao nhiêu Availability Zone? | Tính sẵn sàng |
| Dùng lại được security group / AMI nào? | Chuẩn bị launch template |
| Scale theo nhu cầu, giữ số server cố định, hay cả hai? | Cách dùng Auto Scaling |
| Metric nào phản ánh hiệu năng? | Tiêu chí scale |
| Launch + provision một server mất bao lâu? | Tốc độ phản ứng khi scale |
