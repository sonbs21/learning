# Resilience in AWS Lambda

> Nguồn: **AWS Lambda Developer Guide — Resilience in AWS Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/security-resilience.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

Hạ tầng toàn cầu của AWS được xây dựng xoay quanh các AWS Region và Availability Zone. AWS Region cung cấp nhiều Availability Zone tách biệt và cô lập về mặt vật lý, được kết nối bằng mạng độ trễ thấp, thông lượng cao và dự phòng cao. Với Availability Zone, bạn có thể thiết kế và vận hành các ứng dụng và database tự động failover giữa các Availability Zone mà không bị gián đoạn. Availability Zone có tính sẵn sàng, khả năng chịu lỗi và khả năng mở rộng cao hơn hạ tầng một hoặc nhiều trung tâm dữ liệu truyền thống.

Để biết thêm về AWS Region và Availability Zone, xem [AWS global infrastructure](https://aws.amazon.com/about-aws/global-infrastructure/).

Ngoài hạ tầng toàn cầu của AWS, Lambda cung cấp một số tính năng giúp hỗ trợ nhu cầu về khả năng phục hồi và sao lưu dữ liệu của bạn.

- **Versioning** – Bạn có thể dùng versioning trong Lambda để lưu code và cấu hình của function trong quá trình phát triển. Cùng với alias, bạn có thể dùng versioning để thực hiện blue/green deployment và rolling deployment. Để biết chi tiết, xem [Manage Lambda Event Function versions](../03%20-%20Event%20Functions/03-07-15-configuration-versions.md).
- **Scale** – Khi function nhận một request trong lúc đang xử lý một request trước đó, Lambda khởi chạy một instance khác của function để xử lý lượng tải tăng lên. Lambda tự động scale để xử lý 1.000 lần thực thi đồng thời mỗi Region, một [quota](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) có thể được tăng nếu cần. Để biết chi tiết, xem [Understanding Lambda Event Function scaling](../03%20-%20Event%20Functions/03-09-00-lambda-concurrency.md).
- **Tính sẵn sàng cao** – Lambda chạy function của bạn ở nhiều Availability Zone để đảm bảo nó sẵn sàng xử lý event trong trường hợp gián đoạn dịch vụ ở một zone. Nếu bạn cấu hình function kết nối tới một virtual private cloud (VPC) trong account, hãy chỉ định các subnet ở nhiều Availability Zone để đảm bảo tính sẵn sàng cao. Để biết chi tiết, xem [Giving Lambda Event Functions access to resources in an Amazon VPC](../03%20-%20Event%20Functions/03-07-09-configuration-vpc.md).
- **Reserved concurrency** – Để đảm bảo function luôn có thể scale để xử lý thêm request, bạn có thể dành riêng concurrency cho nó. Đặt reserved concurrency cho một function đảm bảo nó có thể scale tới, nhưng không vượt quá, một số lần invoke đồng thời được chỉ định. Điều này đảm bảo bạn không mất request do các function khác tiêu thụ hết concurrency có sẵn. Để biết chi tiết, xem [Configuring reserved concurrency for an Event Function](../03%20-%20Event%20Functions/03-09-01-configuration-concurrency.md).
- **Retry** – Với các lần invoke bất đồng bộ và một phần các lần invoke do dịch vụ khác kích hoạt, Lambda tự động retry khi có lỗi, có khoảng chờ giữa các lần retry. Các client và dịch vụ AWS khác invoke function đồng bộ chịu trách nhiệm tự thực hiện retry. Để biết chi tiết, xem [Understanding retry behavior in Lambda Event Functions](../03%20-%20Event%20Functions/03-08-07-invocation-retries.md).
- **Dead-letter queue** – Với các lần invoke bất đồng bộ, bạn có thể cấu hình Lambda gửi request tới một dead-letter queue nếu mọi lần retry đều thất bại. Dead-letter queue là một Amazon SNS topic hoặc Amazon SQS queue nhận các event để xử lý sự cố hoặc xử lý lại. Để biết chi tiết, xem [Adding a dead-letter queue](../03%20-%20Event%20Functions/03-08-02-03-invocation-async-retain-records.md).

Để biết thêm về hạ tầng mạng và vật lý bảo vệ Lambda, xem [Infrastructure security in AWS Lambda](06-07-security-infrastructure.md).

**💡 Giải thích thêm**

| Sự cố | Tính năng giúp |
| --- | --- |
| Bản mới bị lỗi, cần quay lại bản cũ | Versioning và alias |
| Một Availability Zone hỏng | Tính sẵn sàng cao (nhớ chọn nhiều subnet nếu dùng VPC) |
| Function khác chiếm hết concurrency | Reserved concurrency |
| Lỗi tạm thời khi xử lý event | Retry |
| Lỗi mãi không hết | Dead-letter queue, để event không bị mất |

Vì Lambda retry, một event có thể được xử lý nhiều lần. Code của bạn cần cho kết quả đúng ngay cả khi nhận lại cùng một event (idempotent).
