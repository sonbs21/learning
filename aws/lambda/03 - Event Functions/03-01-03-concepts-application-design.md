# Designing Lambda applications

> Nguồn: **AWS Lambda Developer Guide — Designing Lambda applications**
> <https://docs.aws.amazon.com/lambda/latest/dg/concepts-application-design.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Dùng dịch vụ thay vì tự viết code](#1-dùng-dịch-vụ-thay-vì-tự-viết-code)
2. [Hiểu các mức trừu tượng của Lambda](#2-hiểu-các-mức-trừu-tượng-của-lambda)
3. [Viết function stateless](#3-viết-function-stateless)
4. [Giảm thiểu coupling](#4-giảm-thiểu-coupling)
5. [Xử lý dữ liệu theo nhu cầu thay vì theo batch](#5-xử-lý-dữ-liệu-theo-nhu-cầu-thay-vì-theo-batch)
6. [Chọn phương án điều phối cho workflow phức tạp](#6-chọn-phương-án-điều-phối-cho-workflow-phức-tạp)
7. [Triển khai idempotency](#7-triển-khai-idempotency)
8. [Dùng nhiều tài khoản AWS để quản lý quota](#8-dùng-nhiều-tài-khoản-aws-để-quản-lý-quota)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Một ứng dụng event-driven có kiến trúc tốt dùng kết hợp các dịch vụ AWS và code tự viết để xử lý và quản lý request cùng dữ liệu. Chương này tập trung vào các chủ đề thiết kế ứng dụng dành riêng cho Lambda. Có nhiều điểm quan trọng mà serverless architect cần cân nhắc khi thiết kế ứng dụng cho các hệ thống production bận rộn.

Nhiều best practice áp dụng cho phát triển phần mềm và hệ thống phân tán cũng áp dụng cho phát triển ứng dụng serverless. Mục tiêu chung là phát triển các workload:

- **Đáng tin cậy (reliable)** – mang lại tính sẵn sàng cao cho người dùng cuối. Các dịch vụ serverless của AWS đáng tin cậy vì chúng cũng được thiết kế để đối phó với lỗi.
- **Bền vững (durable)** – cung cấp các lựa chọn lưu trữ đáp ứng nhu cầu về độ bền dữ liệu của workload.
- **An toàn (secure)** – theo best practice và dùng các công cụ được cung cấp để bảo vệ quyền truy cập workload và giới hạn phạm vi ảnh hưởng (blast radius).
- **Hiệu năng tốt (performant)** – dùng tài nguyên tính toán hiệu quả và đáp ứng nhu cầu hiệu năng của người dùng cuối.
- **Tiết kiệm chi phí (cost-efficient)** – thiết kế kiến trúc tránh chi phí không cần thiết, có thể scale mà không chi quá tay, và có thể ngừng sử dụng mà không tốn nhiều công sức.

Các nguyên tắc thiết kế sau có thể giúp bạn xây dựng workload đạt các mục tiêu này. Không phải nguyên tắc nào cũng áp dụng cho mọi kiến trúc, nhưng chúng nên định hướng cho các quyết định kiến trúc nói chung.

## 1. Dùng dịch vụ thay vì tự viết code

**📘 Theo docs AWS**

Ứng dụng serverless thường gồm nhiều dịch vụ AWS, tích hợp với code tự viết chạy trong Lambda function. Lambda có thể tích hợp với hầu hết dịch vụ AWS, nhưng các dịch vụ dùng phổ biến nhất trong ứng dụng serverless là:

| Nhóm | Dịch vụ AWS |
| --- | --- |
| Compute | AWS Lambda |
| Lưu trữ dữ liệu | Amazon S3<br />Amazon DynamoDB<br />Amazon RDS |
| API | Amazon API Gateway |
| Tích hợp ứng dụng | Amazon EventBridge<br />Amazon SNS<br />Amazon SQS |
| Điều phối (orchestration) | Lambda durable functions<br />AWS Step Functions |
| Dữ liệu streaming và phân tích | Amazon Data Firehose |

> **Lưu ý**
>
> Nhiều dịch vụ serverless cung cấp khả năng nhân bản và hỗ trợ nhiều Region, trong đó có DynamoDB và Amazon S3. Lambda function có thể được deploy ở nhiều Region như một phần của deployment pipeline, và API Gateway có thể được cấu hình để hỗ trợ cấu hình này. Xem [kiến trúc ví dụ](https://d1.awsstatic.com/architecture-diagrams/ArchitectureDiagrams/serverless-architecture-for-global-applications-ra.pdf?did=wp_card&trk=wp_card) cho thấy cách thực hiện.

Có nhiều pattern phổ biến, đã được khẳng định trong kiến trúc phân tán mà bạn có thể tự xây dựng hoặc triển khai bằng dịch vụ AWS. Với phần lớn khách hàng, việc đầu tư thời gian phát triển các pattern này từ đầu mang lại rất ít giá trị thương mại. Khi ứng dụng cần một trong các pattern này, hãy dùng dịch vụ AWS tương ứng:

| Pattern | Dịch vụ AWS |
| --- | --- |
| Queue | Amazon SQS |
| Event bus | Amazon EventBridge |
| Publish/subscribe (fan-out) | Amazon SNS |
| Điều phối (orchestration) | Lambda durable functions<br />AWS Step Functions |
| API | Amazon API Gateway |
| Event stream | Amazon Kinesis |

Các dịch vụ này được thiết kế để tích hợp với Lambda, và bạn có thể dùng infrastructure as code (IaC) để tạo và hủy tài nguyên trong các dịch vụ đó. Bạn có thể dùng bất kỳ dịch vụ nào ở trên qua [AWS SDK](https://aws.amazon.com/tools/) mà không cần cài ứng dụng hay cấu hình server. Thành thạo việc dùng các dịch vụ này bằng code trong Lambda function là một bước quan trọng để tạo ra ứng dụng serverless được thiết kế tốt.

## 2. Hiểu các mức trừu tượng của Lambda

**📘 Theo docs AWS**

Dịch vụ Lambda giới hạn quyền truy cập của bạn tới hệ điều hành, hypervisor và phần cứng bên dưới đang chạy Lambda function. Dịch vụ liên tục cải tiến và thay đổi hạ tầng để thêm tính năng, giảm chi phí và tăng hiệu năng. Code của bạn không nên giả định gì về cách Lambda được kiến trúc, và không nên giả định có sự gắn kết với phần cứng (hardware affinity).

Tương tự, việc tích hợp giữa Lambda và các dịch vụ khác do AWS quản lý, chỉ một số ít tùy chọn cấu hình được mở ra cho bạn. Ví dụ, khi API Gateway và Lambda tương tác, không có khái niệm load balancing vì nó hoàn toàn do các dịch vụ quản lý. Bạn cũng không trực tiếp kiểm soát được các dịch vụ dùng [Availability Zone](https://aws.amazon.com/about-aws/global-infrastructure/regions_az/) nào khi gọi function tại một thời điểm, hay cách Lambda quyết định khi nào tăng hoặc giảm số execution environment.

Sự trừu tượng này giúp bạn tập trung vào khía cạnh tích hợp của ứng dụng, luồng dữ liệu, và business logic, nơi workload mang lại giá trị cho người dùng cuối. Để các dịch vụ quản lý phần cơ chế bên dưới giúp bạn phát triển ứng dụng nhanh hơn, với ít code tự viết phải bảo trì hơn.

## 3. Viết function stateless

**📘 Theo docs AWS**

Với Lambda function, bạn nên giả định rằng environment chỉ tồn tại cho một invocation duy nhất. Function nên khởi tạo mọi state cần thiết khi nó mới khởi động. Ví dụ, function có thể cần lấy dữ liệu từ bảng DynamoDB. Trước khi thoát, nó nên commit mọi thay đổi dữ liệu lâu dài vào một nơi lưu trữ bền vững như Amazon S3, DynamoDB hoặc Amazon SQS. Nó không nên dựa vào bất kỳ cấu trúc dữ liệu hay file tạm nào đã có sẵn, hay bất kỳ state nội bộ nào do nhiều invocation cùng quản lý.

Để khởi tạo kết nối database và thư viện, hoặc nạp state, bạn có thể tận dụng [static initialization](03-01-01-02-lambda-runtime-environment.md). Vì execution environment được tái sử dụng khi có thể để cải thiện hiệu năng, thời gian khởi tạo các tài nguyên này được chia đều cho nhiều invocation. Tuy nhiên, bạn không nên lưu biến hay dữ liệu nào dùng trong function vào global scope này.

## 4. Giảm thiểu coupling

**📘 Theo docs AWS**

Hầu hết kiến trúc nên ưu tiên nhiều function ngắn hơn là ít function lớn. Mục đích của mỗi function nên là xử lý event được truyền vào, không cần biết hay kỳ vọng gì về workflow tổng thể hoặc lượng transaction. Nhờ vậy function không phụ thuộc vào nguồn của event, và chỉ ràng buộc tối thiểu với các dịch vụ khác.

Mọi hằng số ở global scope ít thay đổi nên được triển khai dưới dạng environment variable, để cập nhật được mà không cần deploy. Mọi secret hoặc thông tin nhạy cảm nên được lưu trong [AWS Systems Manager Parameter Store](https://docs.aws.amazon.com/systems-manager/latest/userguide/systems-manager-parameter-store.html) hoặc [AWS Secrets Manager](https://aws.amazon.com/secrets-manager/) và được function nạp vào. Vì các tài nguyên này gắn với từng tài khoản, bạn có thể tạo build pipeline trên nhiều tài khoản. Pipeline nạp các secret phù hợp cho từng môi trường, mà không để lộ chúng cho developer hay đòi hỏi thay đổi code.

## 5. Xử lý dữ liệu theo nhu cầu thay vì theo batch

**📘 Theo docs AWS**

Nhiều hệ thống truyền thống được thiết kế để chạy định kỳ và xử lý các batch transaction tích tụ theo thời gian. Ví dụ, một ứng dụng ngân hàng có thể chạy mỗi giờ để đưa các transaction ATM vào sổ cái trung tâm. Trong ứng dụng dùng Lambda, phần xử lý nên được kích hoạt bởi từng event, cho phép dịch vụ tăng concurrency khi cần, để xử lý transaction gần thời gian thực.

Một invocation của function có thể chạy tới 30 phút. Trên Lambda Managed Instances, các invocation bất đồng bộ và invocation qua event source mapping (ESM) có thể chạy tới 90 phút. Với việc xử lý lâu hơn, durable functions checkpoint tiến độ qua nhiều invocation. Khi được gọi bất đồng bộ, một durable execution có thể chạy tới một năm. Tuy vậy, bạn vẫn nên ưu tiên xử lý event-driven hơn xử lý batch khi có thể.

Tuy bạn có thể chạy các tác vụ [cron](https://en.wikipedia.org/wiki/Cron) trong ứng dụng serverless [bằng scheduled expression](https://docs.aws.amazon.com/eventbridge/latest/userguide/scheduled-events.html) cho các rule trong Amazon EventBridge, chúng nên được dùng hạn chế hoặc là giải pháp cuối cùng. Ở mọi tác vụ theo lịch có xử lý batch, lượng transaction có khả năng tăng vượt quá mức xử lý được trong giới hạn thời lượng của Lambda. Nếu hạn chế của hệ thống bên ngoài buộc bạn dùng scheduler, nhìn chung bạn nên đặt lịch với chu kỳ lặp ngắn nhất hợp lý.

Ví dụ, dùng một quy trình batch kích hoạt Lambda function để lấy danh sách các object Amazon S3 mới không phải là best practice. Lý do là giữa hai batch, dịch vụ có thể nhận nhiều object mới hơn mức xử lý được trong giới hạn thời lượng của Lambda.

![Sơ đồ mẫu poll Amazon S3 bucket, tạo tải không cần thiết lên hệ thống.](https://docs.aws.amazon.com/lambda/latest/dg/images/event-driven-architectures-figure-10.png)

Thay vào đó, Amazon S3 nên gọi Lambda function mỗi khi có object mới được đưa vào bucket. Cách này scale tốt hơn đáng kể và hoạt động gần thời gian thực.

![Sơ đồ Amazon S3 gọi Lambda function mỗi khi có object mới được thêm vào bucket.](https://docs.aws.amazon.com/lambda/latest/dg/images/event-driven-architectures-figure-11.png)

## 6. Chọn phương án điều phối cho workflow phức tạp

**📘 Theo docs AWS**

Các workflow có logic rẽ nhánh, nhiều loại mô hình lỗi và logic retry thường dùng một orchestrator để theo dõi trạng thái của toàn bộ quá trình thực thi. Đừng tự chế phần điều phối trong Lambda function. Cách đó dẫn tới coupling chặt, code định tuyến phức tạp và không có khả năng tự phục hồi state.

Thay vào đó, hãy dùng một trong các phương án điều phối chuyên dụng sau:

- **[Lambda durable functions](03-12-00-durable-functions.md):** Điều phối lấy ứng dụng làm trung tâm, dùng ngôn ngữ lập trình thông thường, với checkpoint tự động, retry có sẵn và khả năng phục hồi thực thi. Lý tưởng cho developer thích giữ logic workflow trong code, cạnh business logic, ngay trong Lambda.
- **[AWS Step Functions](03-11-18-with-step-functions.md):** Điều phối workflow trực quan, tích hợp sẵn với hơn 220 dịch vụ AWS. Lý tưởng cho việc điều phối nhiều dịch vụ, hạ tầng không cần bảo trì và thiết kế workflow trực quan.

Để được hướng dẫn chọn giữa hai phương án này, xem [Durable functions or Step Functions](03-12-04-durable-step-functions.md).

Với [Step Functions](https://aws.amazon.com/step-functions/), bạn dùng state machine để quản lý việc điều phối. Cách này tách logic xử lý lỗi, định tuyến và rẽ nhánh ra khỏi code, thay bằng các state machine khai báo bằng JSON. Ngoài việc giúp workflow vững chắc và dễ quan sát hơn, bạn còn có thể thêm versioning cho workflow và biến state machine thành một tài nguyên dạng code để đưa vào code repository.

Các workflow đơn giản trong Lambda function thường trở nên phức tạp hơn theo thời gian. Khi vận hành ứng dụng serverless ở production, cần nhận ra khi nào điều này đang xảy ra, để bạn có thể chuyển logic đó sang state machine hoặc durable function.

## 7. Triển khai idempotency

**📘 Theo docs AWS**

Các dịch vụ serverless của AWS, bao gồm Lambda, có khả năng chịu lỗi và được thiết kế để xử lý lỗi. Ví dụ, nếu một dịch vụ gọi Lambda function và có gián đoạn dịch vụ, Lambda gọi function của bạn ở một Availability Zone khác. Nếu function ném lỗi, Lambda thử lại invocation.

Vì cùng một event có thể được nhận nhiều hơn một lần, function nên được thiết kế [idempotent](https://en.wikipedia.org/wiki/Idempotence). Nghĩa là việc nhận cùng một event nhiều lần không làm thay đổi kết quả so với lần nhận đầu tiên.

Bạn có thể triển khai idempotency trong Lambda function bằng cách dùng một bảng DynamoDB để theo dõi các identifier đã xử lý gần đây, từ đó xác định transaction đã được xử lý trước đó hay chưa. Bảng DynamoDB này thường đặt giá trị [Time To Live (TTL)](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/TTL.html) để item hết hạn, nhằm giới hạn dung lượng lưu trữ sử dụng.

**💡 Giải thích thêm**

Luồng xử lý theo cách docs gợi ý: nhận event → tra identifier trong bảng DynamoDB → **đã có** thì không xử lý lại, **chưa có** thì xử lý và ghi identifier lại. TTL tự xóa các identifier cũ để bảng không phình mãi.

## 8. Dùng nhiều tài khoản AWS để quản lý quota

**📘 Theo docs AWS**

Nhiều [service quota](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) trong AWS được đặt ở cấp tài khoản. Nghĩa là khi thêm workload, bạn có thể nhanh chóng dùng hết giới hạn.

Một cách hiệu quả để giải quyết vấn đề này là dùng nhiều tài khoản AWS, dành riêng cho mỗi workload một tài khoản. Cách này tránh việc quota bị chia sẻ với các workload khác hoặc với tài nguyên không phải production.

Ngoài ra, bằng cách dùng [AWS Organizations](https://aws.amazon.com/organizations/), bạn có thể quản lý tập trung việc thanh toán, tuân thủ và bảo mật của các tài khoản này. Bạn có thể gắn policy vào các nhóm tài khoản để tránh phải viết script và làm thủ công.

Một cách tiếp cận phổ biến là cấp cho mỗi developer một tài khoản AWS, rồi dùng các tài khoản riêng cho giai đoạn deploy beta và production:

![Sơ đồ tài khoản AWS riêng cho từng developer, với tài nguyên cô lập và giới hạn concurrency riêng.](https://docs.aws.amazon.com/lambda/latest/dg/images/application-design-figure-3.png)

Trong mô hình này, mỗi developer có bộ giới hạn riêng cho tài khoản của mình, nên mức sử dụng của họ không ảnh hưởng tới môi trường production. Cách này cũng cho phép developer test Lambda function local trên máy phát triển của họ, với các tài nguyên cloud thật trong tài khoản riêng.
