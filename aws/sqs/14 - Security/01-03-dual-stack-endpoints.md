# Kết nối tới Amazon SQS bằng dual-stack endpoint (IPv4 và IPv6) (Connect to Amazon SQS using Dual-stack (IPv4 and IPv6) endpoints)

> Nguồn: [Connect to Amazon SQS using Dual-stack (IPv4 and IPv6) endpoints](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-dual-stack.html)

Dual-stack endpoint hỗ trợ cả traffic IPv4 và IPv6. Khi bạn gửi request tới một dual-stack endpoint, URL của endpoint được phân giải (resolve) thành một địa chỉ IPv4 hoặc IPv6. Để biết thêm thông tin về dual-stack endpoint và FIPS endpoint, xem [SDK Reference guide](https://docs.aws.amazon.com/sdkref/latest/guide/feature-endpoints.html).

Amazon SQS hỗ trợ dual-stack endpoint theo Region (Regional), nghĩa là bạn phải chỉ định AWS Region như một phần của tên endpoint. Tên dual-stack endpoint dùng quy ước đặt tên sau: `sqs.Region.amazonaws.com`. Ví dụ, tên dual-stack endpoint cho Region `eu-west-1` là `sqs.eu-west-1.amazonaws.com`.

Để xem danh sách đầy đủ các Amazon SQS endpoint, xem [AWS General Reference](https://docs.aws.amazon.com/general/latest/gr/sqs-service.html).

> **Ghi chú của người dịch:** trang này ghi định dạng dual-stack là `sqs.Region.amazonaws.com`, nhưng trang [Internetwork traffic privacy](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-internetwork-traffic-privacy.html) lại ghi `sqs.Region.api.aws` cho dual-stack endpoint. Hãy đối chiếu với AWS General Reference để chắc chắn endpoint dùng cho region của bạn.
