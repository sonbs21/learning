# Khả năng phục hồi (Resilience) trong Elastic Load Balancing

> Nguồn: [Resilience in Elastic Load Balancing](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/disaster-recovery-resiliency.html)

Hạ tầng toàn cầu của AWS được xây dựng quanh **Region** và **Availability Zone (AZ)**:

- Mỗi Region có **nhiều AZ tách biệt và cô lập về mặt vật lý**, kết nối với nhau bằng mạng **độ trễ thấp, thông lượng cao, dự phòng cao**.
- Với AZ, bạn có thể thiết kế ứng dụng và database **tự động failover** giữa các zone **mà không bị gián đoạn**.
- AZ có **tính sẵn sàng, khả năng chịu lỗi và khả năng mở rộng cao hơn** so với hạ tầng một hoặc nhiều data center truyền thống.

Xem [AWS Global Infrastructure](https://aws.amazon.com/about-aws/global-infrastructure/).

Ngoài hạ tầng toàn cầu của AWS, ELB còn cung cấp các tính năng sau để hỗ trợ khả năng phục hồi dữ liệu:

- **Phân phối traffic** tới nhiều instance trong **một AZ hoặc nhiều AZ**.
- Dùng **AWS Global Accelerator** với **Application Load Balancer** để phân phối traffic tới nhiều load balancer ở **một hoặc nhiều Region**. Xem [AWS Global Accelerator Developer Guide](https://docs.aws.amazon.com/global-accelerator/latest/dg/).
- **Amazon ECS** chạy, dừng và quản lý Docker container trên cụm EC2 instance. Có thể cấu hình **ECS service** dùng load balancer để phân phối traffic tới các service trong cluster. Xem [Amazon ECS Developer Guide](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/).
