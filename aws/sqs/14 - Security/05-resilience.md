# Khả năng phục hồi trong Amazon SQS (Resilience in Amazon SQS)

> Nguồn: [Resilience in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/disaster-recovery-resiliency.html)

Hạ tầng toàn cầu của AWS được xây dựng xoay quanh các AWS Region và Availability Zone. AWS Region cung cấp nhiều Availability Zone tách biệt và cô lập về mặt vật lý, được kết nối bằng mạng có độ trễ thấp, throughput cao và dự phòng cao. Với Availability Zone, bạn có thể thiết kế và vận hành ứng dụng và database tự động failover giữa các zone mà không bị gián đoạn. Availability Zone có tính sẵn sàng cao, chịu lỗi và khả năng mở rộng tốt hơn hạ tầng một hoặc nhiều data center truyền thống. Để biết thêm về AWS Region và Availability Zone, xem [AWS Global Infrastructure](https://aws.amazon.com/about-aws/global-infrastructure/).

Ngoài hạ tầng toàn cầu của AWS, Amazon SQS còn cung cấp queue phân tán (distributed queue).

## Queue phân tán (Distributed queues)

Có ba phần chính trong một hệ thống messaging phân tán: **các component của hệ thống phân tán**, **queue** (được phân tán trên các server của Amazon SQS), và **các message trong queue**.

Trong kịch bản sau, hệ thống của bạn có nhiều *producer* (component gửi message tới queue) và *consumer* (component nhận message từ queue). Queue (chứa các message từ A tới E) lưu trữ dư thừa (redundantly) các message trên nhiều server Amazon SQS.

![Ba phần chính trong một hệ thống messaging phân tán: các component của hệ thống phân tán, queue (được phân tán trên các server Amazon SQS), và các message trong queue.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/ArchOverview.png)
