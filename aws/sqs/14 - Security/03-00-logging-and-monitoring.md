# Logging và monitoring trong Amazon SQS (Logging and monitoring in Amazon SQS)

> Nguồn: [Logging and monitoring in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/logging-and-monitoring.html)

Amazon Simple Queue Service được tích hợp với [AWS CloudTrail](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-user-guide.html), một service ghi lại các action do user, role hoặc AWS service thực hiện. CloudTrail ghi lại tất cả API call tới Amazon SQS dưới dạng event. Các call được ghi lại bao gồm call từ Amazon SQS console và call từ code tới các Amazon SQS API operation. Dùng thông tin CloudTrail thu thập được, bạn có thể xác định request nào đã được gửi tới Amazon SQS, địa chỉ IP gửi request, thời điểm gửi, và các chi tiết khác.

Mỗi event hoặc log entry chứa thông tin về ai đã tạo request. Thông tin danh tính giúp bạn xác định:

- Request được thực hiện bằng credentials của root user hay của user.
- Request có được thực hiện thay mặt cho một IAM Identity Center user hay không.
- Request có được thực hiện bằng security credentials tạm thời của một role hoặc federated user hay không.
- Request có được thực hiện bởi một AWS service khác hay không.

CloudTrail được kích hoạt trong AWS account ngay khi bạn tạo account, và bạn tự động có quyền truy cập **Event history** của CloudTrail. **Event history** cung cấp bản ghi có thể xem, tìm kiếm, tải xuống và không thể thay đổi (immutable) của các management event được ghi lại trong 90 ngày gần nhất trong một AWS Region. Để biết thêm thông tin, xem [Working with CloudTrail Event history](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/view-cloudtrail-events.html) trong *AWS CloudTrail User Guide*. Không mất phí CloudTrail khi xem **Event history**.

Để có bản ghi liên tục các event trong AWS account vượt quá 90 ngày, hãy tạo một trail hoặc một event data store của [CloudTrail Lake](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-lake.html).

**Amazon CloudWatch Alarms**

Theo dõi một metric trong khoảng thời gian bạn chỉ định, và thực hiện một hoặc nhiều action dựa trên giá trị của metric so với một ngưỡng (threshold) xác định qua nhiều chu kỳ (period). Ví dụ, bạn có thể cấu hình CloudWatch alarm gửi thông báo tới một Amazon SNS topic hoặc kích hoạt action gửi message tới một Amazon SQS queue. CloudWatch alarm không thực hiện action chỉ vì chúng đang ở một trạng thái nào đó; trạng thái phải thay đổi và duy trì ở trạng thái đó trong một số chu kỳ xác định.

Để biết thêm thông tin, xem [Creating CloudWatch alarms for Amazon SQS metrics](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/set-cloudwatch-alarms-for-metrics.html) và [Creating alarms for dead-letter queues using Amazon CloudWatch](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/dead-letter-queues-alarms-cloudwatch.html).

**Amazon CloudWatch Logs**

Theo dõi, lưu trữ và truy cập các file log liên quan tới Amazon SQS bằng cách cấu hình ứng dụng hoặc Lambda function xử lý message gửi log tới CloudWatch Logs. Bạn có thể dùng các log này để phân tích việc xử lý message, debug sự cố, và theo dõi hiệu năng của các workflow Amazon SQS.

Để biết thêm thông tin, xem [Logging Amazon Simple Queue Service API calls using AWS CloudTrail](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/logging-using-cloudtrail.html).

**Amazon CloudWatch Events**

Dùng Amazon CloudWatch Events để phát hiện thay đổi hoặc event cụ thể trong môi trường AWS và định tuyến chúng tới một Amazon SQS queue. Điều này cho phép bạn thu thập dữ liệu event, kích hoạt workflow, hoặc lưu event để xử lý sau.

Để biết thêm thông tin, xem [Automating notifications from AWS services to Amazon SQS using Amazon EventBridge](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-automating-using-eventbridge.html) trong guide này và [EventBridge is the evolution of Amazon CloudWatch Events](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-cwe-now-eb.html) trong *Amazon EventBridge User Guide*.

**AWS CloudTrail Logs**

CloudTrail ghi lại bản ghi chi tiết các action được thực hiện trên Amazon SQS bởi user, role hoặc AWS service. Các log này cho phép bạn theo dõi các API call như [`SendMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessage.html), [`ReceiveMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html), hoặc [`DeleteQueue`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_DeleteQueue.html), và cung cấp các chi tiết quan trọng như ai gửi request, khi nào, và địa chỉ IP nguồn.

Để biết thêm thông tin, xem [Logging Amazon Simple Queue Service API calls using AWS CloudTrail](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/logging-using-cloudtrail.html).

**AWS Trusted Advisor**

Trusted Advisor dùng các best practice được đúc kết từ việc phục vụ khách hàng AWS để giúp tối ưu việc sử dụng Amazon SQS. Nó rà soát các Amazon SQS queue và đưa ra khuyến nghị có thể hành động để tăng cường bảo mật, cải thiện độ tin cậy xử lý message, và giảm chi phí. Ví dụ, nó có thể gợi ý bật dead-letter queue hoặc cải thiện queue access policy để đảm bảo vận hành an toàn.

Để biết thêm thông tin, xem [AWS Trusted Advisor](https://docs.aws.amazon.com/awssupport/latest/user/getting-started.html#trusted-advisor) trong *Support User Guide*.

**CloudTrail trail**

Một *trail* cho phép CloudTrail gửi các file log tới một Amazon S3 bucket. Tất cả trail tạo bằng AWS Management Console đều là multi-Region. Bạn có thể tạo trail single-Region hoặc multi-Region bằng AWS CLI. Nên tạo trail multi-Region vì bạn sẽ ghi lại hoạt động ở tất cả AWS Region trong account. Nếu tạo trail single-Region, bạn chỉ xem được các event được ghi trong AWS Region của trail. Để biết thêm về trail, xem [Creating a trail for your AWS account](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-create-and-update-a-trail.html) và [Creating a trail for an organization](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/creating-trail-organization.html) trong *AWS CloudTrail User Guide*.

Bạn có thể gửi miễn phí một bản sao các management event liên tục tới Amazon S3 bucket bằng cách tạo một trail, tuy nhiên sẽ có phí lưu trữ Amazon S3. Để biết thêm về giá CloudTrail, xem [AWS CloudTrail Pricing](https://aws.amazon.com/cloudtrail/pricing/). Về giá Amazon S3, xem [Amazon S3 Pricing](https://aws.amazon.com/s3/pricing/).

**CloudTrail Lake event data store**

*CloudTrail Lake* cho phép bạn chạy query dựa trên SQL trên các event. CloudTrail Lake chuyển các event hiện có từ định dạng JSON theo hàng (row-based) sang định dạng [Apache ORC](https://orc.apache.org/). ORC là định dạng lưu trữ theo cột (columnar) được tối ưu cho việc truy xuất dữ liệu nhanh. Các event được gom vào *event data store* — tập hợp event không thể thay đổi dựa trên tiêu chí bạn chọn bằng cách áp dụng [advanced event selector](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-lake-concepts.html#adv-event-selectors). Các selector áp dụng cho một event data store quyết định event nào được lưu lại và có thể query. Để biết thêm về CloudTrail Lake, xem [Working with AWS CloudTrail Lake](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-lake.html) trong *AWS CloudTrail User Guide*.

Event data store và query của CloudTrail Lake có tính phí. Khi tạo một event data store, bạn chọn [pricing option](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-lake-manage-costs.html#cloudtrail-lake-manage-costs-pricing-option) muốn dùng. Pricing option quyết định chi phí ingest và lưu trữ event, cũng như thời gian lưu giữ (retention) mặc định và tối đa của event data store. Để biết thêm về giá CloudTrail, xem [AWS CloudTrail Pricing](https://aws.amazon.com/cloudtrail/pricing/).

> **Ghi chú của người dịch:** ở mục **Amazon CloudWatch Logs**, bản gốc dẫn link tới trang CloudTrail ("Logging ... using AWS CloudTrail") — có vẻ là nhầm link, vì nội dung mục nói về CloudWatch Logs.
