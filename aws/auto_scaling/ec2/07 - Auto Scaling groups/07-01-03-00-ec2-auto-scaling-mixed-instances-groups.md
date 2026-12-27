# Auto Scaling groups with multiple instance types and purchase options

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Auto Scaling groups with multiple instance types and purchase options**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-mixed-instances-groups.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ kỹ thuật (On-Demand Instance, Spot Instance, Reserved Instance, Savings Plans…) giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-01-00-create-auto-scaling-groups-launch-template.md](07-01-00-create-auto-scaling-groups-launch-template.md)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể launch và scale tự động một fleet gồm On-Demand Instance và Spot Instance trong **một** Auto Scaling group. Ngoài việc được giảm giá khi dùng Spot Instance, bạn có thể dùng Reserved Instance hoặc Savings Plans để được giảm giá trên giá On-Demand Instance thông thường. Những yếu tố này giúp bạn tối ưu chi phí cho EC2 instance và đạt được quy mô và hiệu năng mong muốn cho ứng dụng.

Spot Instance là capacity dư thừa được bán với mức giảm giá sâu so với giá EC2 On-Demand. Spot Instance là lựa chọn tiết kiệm chi phí nếu bạn linh hoạt được về thời điểm ứng dụng chạy và nếu ứng dụng có thể bị gián đoạn. Chúng có thể dùng cho nhiều loại ứng dụng chịu lỗi (fault-tolerant) và linh hoạt. Ví dụ gồm web server stateless, API endpoint, ứng dụng big data và analytics, workload chạy container, CI/CD pipeline, tính toán hiệu năng cao và thông lượng cao (HPC/HTC), workload rendering, và các workload linh hoạt khác.

Để biết thêm, xem [Instance purchasing options](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/instance-purchasing-options.html) trong *Amazon EC2 User Guide*.

**Các trang con**

- [Setup overview for creating a mixed instances group](07-01-03-01-mixed-instances-groups-set-up-overview.md)
- [Allocation strategies for multiple instance types](07-01-03-02-allocation-strategies.md)
- [Create mixed instances group using attribute-based instance type selection](07-01-03-03-create-mixed-instances-group-attribute-based-instance-type-selection.md)
- [Create a mixed instances group by manually choosing instance types](07-01-03-04-create-mixed-instances-group-manual-instance-type-selection.md)
- [Configure an Auto Scaling group to use instance weights](07-01-03-05-00-instance-weighting.md)
- [Use multiple launch templates](07-01-03-06-use-multiple-launch-templates.md)

**💡 Giải thích thêm**

Các cách giảm chi phí được nhắc tới trên trang này:

| Cách | Áp dụng cho |
|---|---|
| Spot Instance | Capacity dư thừa, giảm sâu; phù hợp workload chịu được gián đoạn |
| Reserved Instance / Savings Plans | Giảm giá trên giá On-Demand thông thường |
