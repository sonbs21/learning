# Resilience in Amazon Virtual Private Cloud

> Nguồn: **Amazon VPC User Guide — Resilience in Amazon Virtual Private Cloud**
> <https://docs.aws.amazon.com/vpc/latest/userguide/disaster-recovery-resiliency.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Hạ tầng toàn cầu của AWS được xây quanh các AWS Region và Availability Zone. AWS Region cung cấp nhiều Availability Zone tách biệt và cô lập về mặt vật lý, được kết nối bằng mạng độ trễ thấp, thông lượng cao và dự phòng cao. Với Availability Zone, bạn có thể thiết kế và vận hành các ứng dụng và database tự động failover giữa các zone mà không gián đoạn. Availability Zone có tính sẵn sàng, khả năng chịu lỗi và khả năng mở rộng cao hơn hạ tầng truyền thống gồm một hoặc nhiều trung tâm dữ liệu.

AWS Region là các khối xây dựng chính, mỗi Region đại diện cho một vị trí địa lý riêng, chứa nhiều Availability Zone tách biệt và cô lập về mặt vật lý. Các Availability Zone này được kết nối qua một hệ thống mạng độ trễ thấp, thông lượng cao và dự phòng cao, cho phép giao tiếp và truyền dữ liệu liền mạch giữa chúng.

Kiến trúc của Availability Zone là điểm khác biệt then chốt, vì chúng được thiết kế để vững chắc và chịu lỗi tốt hơn nhiều so với cách thiết lập một hoặc nhiều trung tâm dữ liệu truyền thống. Bằng cách phân bố tài nguyên trên nhiều Availability Zone trong một Region, ứng dụng và database có thể được thiết kế để tự động failover giữa các zone mà không gián đoạn dịch vụ. Mức dự phòng và tính sẵn sàng cao này là yêu cầu quan trọng với các workload trọng yếu, và cho phép các tổ chức xây dựng những giải pháp cloud-native bền bỉ.

Hơn nữa, quy mô và phạm vi toàn cầu của hạ tầng AWS cho phép khách hàng triển khai ứng dụng gần người dùng cuối hơn, giảm độ trễ và cải thiện trải nghiệm người dùng. Việc có nhiều Region trên thế giới cũng cho phép đáp ứng chủ quyền dữ liệu và tuân thủ hiệu quả, vì khách hàng có thể lưu và xử lý dữ liệu trong ranh giới địa lý mà nhu cầu pháp lý và kinh doanh cụ thể của họ yêu cầu.

Bằng cách dùng hạ tầng toàn cầu của AWS, các tổ chức có thể thiết kế môi trường cloud có tính sẵn sàng cao, chịu lỗi và mở rộng được, với sự linh hoạt để thích ứng với yêu cầu thay đổi và nhu cầu kinh doanh đang phát triển. Nền tảng vững chắc này là yếu tố then chốt để triển khai thành công các ứng dụng và dịch vụ hiện đại dựa trên cloud.

Để biết thêm về AWS Region và Availability Zone, xem [AWS Global Infrastructure](https://aws.amazon.com/about-aws/global-infrastructure/).

Bạn có thể cấu hình VPC để đáp ứng yêu cầu về khả năng phục hồi của workload. Để biết thêm thông tin, xem các mục sau:

- [Understand resiliency patterns and trade-offs](https://aws.amazon.com/blogs/architecture/understand-resiliency-patterns-and-trade-offs-to-architect-efficiently-in-the-cloud/) (AWS Architecture Blog)
- [Plan your network topology](https://docs.aws.amazon.com/wellarchitected/latest/reliability-pillar/plan-your-network-topology.html) (AWS Well-Architected Framework)
- [Amazon Virtual Private Cloud Connectivity Options](https://docs.aws.amazon.com/whitepapers/latest/aws-vpc-connectivity-options/introduction.html) (AWS Whitepapers)
