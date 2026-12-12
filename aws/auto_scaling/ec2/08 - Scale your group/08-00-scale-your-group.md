# Increase or decrease compute capacity of your application with scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Increase or decrease compute capacity of your application with scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/scale-your-group.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ kỹ thuật (scaling, scaling action, desired capacity…) giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các trang con](#1-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

*Scaling* là khả năng tăng hoặc giảm compute capacity của ứng dụng. Scaling bắt đầu bằng một sự kiện, hay scaling action, ra lệnh cho Auto Scaling group launch hoặc terminate Amazon EC2 instance.

Amazon EC2 Auto Scaling cung cấp nhiều cách điều chỉnh scaling để đáp ứng tốt nhất nhu cầu của ứng dụng. Vì vậy, điều quan trọng là bạn hiểu rõ ứng dụng của mình. Hãy lưu ý những cân nhắc sau:

- Amazon EC2 Auto Scaling nên đóng vai trò gì trong kiến trúc ứng dụng? Người ta thường nghĩ automatic scaling chủ yếu là cách tăng và giảm capacity, nhưng nó cũng hữu ích để duy trì một số server ổn định.
- Ràng buộc chi phí nào quan trọng với bạn? Vì Amazon EC2 Auto Scaling dùng EC2 instance, bạn chỉ trả tiền cho tài nguyên bạn dùng. Biết ràng buộc chi phí giúp bạn quyết định khi nào scale ứng dụng, và scale bao nhiêu.
- Metric nào quan trọng với ứng dụng? Amazon CloudWatch hỗ trợ nhiều metric khác nhau mà bạn có thể dùng với Auto Scaling group.

**💡 Giải thích thêm**

| Câu hỏi trang đặt ra | Vì sao cần |
|---|---|
| Vai trò của Auto Scaling trong kiến trúc | Không chỉ tăng/giảm capacity, còn để giữ số server ổn định |
| Ràng buộc chi phí | Quyết định khi nào scale và scale bao nhiêu |
| Metric quan trọng | CloudWatch có nhiều metric dùng được với group |

---

## 1. Các trang con

- [08-01 — Choose your scaling method](08-01-scaling-overview.md)
- [08-02 — Set scaling limits](08-02-asg-capacity-limits.md)
- [08-03 — Set the default instance warmup](08-03-00-ec2-auto-scaling-default-instance-warmup.md)
- [08-04 — Manual scaling](08-04-ec2-auto-scaling-scaling-manually.md)
- [08-05 — Scheduled scaling](08-05-00-ec2-auto-scaling-scheduled-scaling.md)
- [08-06 — Dynamic scaling](08-06-00-as-scale-based-on-demand.md)
- [08-07 — Predictive scaling](08-07-00-ec2-auto-scaling-predictive-scaling.md)
- [08-08 — Control instance termination](08-08-00-as-instance-termination.md)
- [08-09 — Suspend-resume processes](08-09-00-as-suspend-resume-processes.md)
