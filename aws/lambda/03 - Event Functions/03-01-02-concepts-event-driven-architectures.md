# Creating event-driven architectures with Lambda

> Nguồn: **AWS Lambda Developer Guide — Creating event-driven architectures with Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/concepts-event-driven-architectures.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lợi ích của kiến trúc event-driven](#1-lợi-ích-của-kiến-trúc-event-driven)
2. [Đánh đổi của kiến trúc event-driven](#2-đánh-đổi-của-kiến-trúc-event-driven)
3. [Anti-pattern trong ứng dụng event-driven dùng Lambda](#3-anti-pattern-trong-ứng-dụng-event-driven-dùng-lambda)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Event là bất cứ thứ gì kích hoạt một Lambda function chạy. Event có thể kích hoạt Lambda function theo hai cách: gọi trực tiếp (push) và event source mapping (pull).

Nhiều dịch vụ AWS có thể gọi trực tiếp Lambda function của bạn. Các dịch vụ này *đẩy* (push) event tới function. Event kích hoạt function có thể là gần như bất cứ thứ gì: một HTTP request qua API Gateway, một lịch chạy do EventBridge Scheduler quản lý, một event của AWS IoT, hoặc một event của Amazon S3. Với event source mapping, Lambda chủ động lấy (hay *kéo*, pull) event từ một queue hoặc stream. Bạn cấu hình Lambda kiểm tra event từ một dịch vụ được hỗ trợ, và Lambda lo việc poll và gọi function của bạn.

Khi được truyền vào function, event có cấu trúc ở định dạng JSON. Cấu trúc JSON khác nhau tùy dịch vụ tạo ra nó và loại event. Tuy invocation của Lambda function có thể kéo dài tới 30 phút, Lambda phù hợp nhất với các invocation ngắn, từ một giây trở xuống. Điều này đặc biệt đúng với kiến trúc event-driven, nơi mỗi Lambda function được xem như một microservice chịu trách nhiệm thực hiện một tập chỉ thị hẹp và cụ thể.

> **Lưu ý**
>
> Kiến trúc event-driven giao tiếp giữa các hệ thống khác nhau qua mạng, nên độ trễ sẽ biến động. Với các workload cần độ trễ rất thấp, như hệ thống giao dịch thời gian thực, thiết kế này có thể không phải lựa chọn tốt nhất. Tuy nhiên, với các workload cần khả năng mở rộng và tính sẵn sàng cao, hoặc có traffic khó dự đoán, kiến trúc event-driven có thể là cách hiệu quả để đáp ứng những yêu cầu đó.

## 1. Lợi ích của kiến trúc event-driven

**📘 Theo docs AWS**

Lambda hỗ trợ hai phương thức invocation trong kiến trúc event-driven:

1. Gọi trực tiếp (phương thức push): Các dịch vụ AWS kích hoạt Lambda function trực tiếp. Ví dụ:
   - Amazon S3 kích hoạt function khi có file được upload
   - API Gateway kích hoạt function khi nhận được HTTP request
2. Event source mapping (phương thức pull): Lambda lấy event về và gọi function. Ví dụ:
   - Lambda lấy message từ Amazon SQS queue và gọi function
   - Lambda đọc record từ DynamoDB stream và gọi function

Cả hai phương thức đều góp phần tạo nên lợi ích của kiến trúc event-driven, như mô tả dưới đây.

### Thay polling và webhook bằng event

Nhiều kiến trúc truyền thống dùng cơ chế polling và webhook để truyền trạng thái giữa các thành phần. Polling có thể rất kém hiệu quả khi lấy cập nhật, vì có độ trễ giữa lúc dữ liệu mới xuất hiện và lúc đồng bộ với các dịch vụ downstream. Webhook không phải lúc nào cũng được các microservice bạn muốn tích hợp hỗ trợ. Chúng cũng có thể đòi hỏi cấu hình authorization và authentication riêng. Trong cả hai trường hợp, các cách tích hợp này khó scale theo nhu cầu nếu đội phát triển không làm thêm việc.

![Sơ đồ các lời gọi trực tiếp giữa dịch vụ được thay bằng định tuyến dựa trên event trong kiến trúc event-driven.](https://docs.aws.amazon.com/lambda/latest/dg/images/event-driven-architectures-figure-7.png)

Cả hai cơ chế này đều có thể được thay bằng event. Event có thể được lọc, định tuyến và đẩy xuống các microservice tiêu thụ. Cách này có thể giúp giảm băng thông, giảm mức dùng CPU và có khả năng giảm chi phí. Các kiến trúc này cũng có thể giảm độ phức tạp, vì mỗi đơn vị chức năng nhỏ hơn và thường có ít code hơn.

![Sơ đồ event được lọc, định tuyến và đẩy tới nhiều đích mà không ràng buộc các dịch vụ với nhau.](https://docs.aws.amazon.com/lambda/latest/dg/images/event-driven-architectures-figure-8.png)

Kiến trúc event-driven cũng giúp thiết kế hệ thống gần thời gian thực dễ hơn, giúp các tổ chức rời khỏi cách xử lý theo batch. Event được sinh ra vào lúc state trong ứng dụng thay đổi, nên code của một microservice nên được thiết kế để xử lý một event đơn lẻ. Vì việc scaling do dịch vụ Lambda đảm nhiệm, kiến trúc này có thể xử lý traffic tăng mạnh mà không cần đổi code. Khi lượng event tăng, tầng compute xử lý event cũng tăng theo.

### Giảm độ phức tạp

Microservice cho phép developer và architect đơn giản hóa các workflow phức tạp. Ví dụ, một ứng dụng ecommerce monolith có thể được tách thành quy trình nhận đơn hàng và quy trình thanh toán, cùng các dịch vụ kho, giao hàng và kế toán riêng. Những gì phức tạp để quản lý và điều phối trong monolith trở thành một chuỗi dịch vụ tách rời, giao tiếp bất đồng bộ bằng event.

![Sơ đồ các dịch vụ xử lý dữ liệu ở tốc độ khác nhau, dùng event queue làm bộ đệm.](https://docs.aws.amazon.com/lambda/latest/dg/images/event-driven-architectures-figure-9.png)

Cách tiếp cận này cũng cho phép ghép các dịch vụ xử lý dữ liệu ở tốc độ khác nhau. Trong trường hợp này, microservice nhận đơn hàng có thể lưu lượng lớn đơn hàng đến bằng cách đệm (buffer) các message trong Amazon SQS queue.

Dịch vụ xử lý thanh toán thường chậm hơn do việc thanh toán phức tạp. Nó có thể nhận một dòng message đều đặn từ Amazon SQS queue. Nó có thể điều phối logic retry và xử lý lỗi phức tạp bằng AWS Step Functions, và điều phối các workflow thanh toán đang hoạt động cho hàng trăm nghìn đơn hàng.

**Cách tiếp cận khác:** Để điều phối bằng ngôn ngữ lập trình thông thường, bạn có thể dùng [Lambda durable functions](03-12-00-durable-functions.md). Durable functions cho phép bạn viết logic nhận đơn hàng, xử lý thanh toán và gửi thông báo bằng code, với checkpoint và retry tự động. Cách này phù hợp khi workflow chủ yếu gồm các Lambda function và bạn thích giữ logic điều phối trong code.

### Cải thiện khả năng scale và khả năng mở rộng

Microservice sinh ra các event, thường được publish tới các dịch vụ messaging như Amazon SNS và Amazon SQS. Các dịch vụ này đóng vai trò như bộ đệm co giãn giữa các microservice và giúp xử lý scaling khi traffic tăng. Sau đó, các dịch vụ như Amazon EventBridge có thể lọc và định tuyến message dựa trên nội dung event, theo định nghĩa trong các rule. Nhờ vậy, ứng dụng dựa trên event có thể scale tốt hơn và có độ dự phòng cao hơn ứng dụng monolith.

Hệ thống này cũng rất dễ mở rộng, cho phép các đội khác mở rộng tính năng và thêm chức năng mà không ảnh hưởng tới microservice xử lý đơn hàng và thanh toán. Bằng cách publish event qua EventBridge, ứng dụng này tích hợp với các hệ thống hiện có, như microservice kho, đồng thời cho phép mọi ứng dụng trong tương lai tích hợp với vai trò event consumer. Bên tạo event (producer) không biết gì về bên tiêu thụ event (consumer), nhờ đó logic của microservice có thể đơn giản hơn.

**💡 Giải thích thêm**

| | Push (gọi trực tiếp) | Pull (event source mapping) |
| --- | --- | --- |
| Ai chủ động? | Dịch vụ AWS gọi function | Lambda đi lấy event rồi gọi function |
| Ví dụ trong trang | S3, API Gateway | SQS, DynamoDB stream |

**Queue làm bộ đệm**: bên nhận đơn hàng chạy nhanh, bên thanh toán chạy chậm. Queue giữ message ở giữa, nên mỗi bên chạy theo tốc độ của mình.

## 2. Đánh đổi của kiến trúc event-driven

**📘 Theo docs AWS**

### Độ trễ biến động

Ứng dụng monolith có thể xử lý mọi thứ trong cùng một không gian memory trên một thiết bị. Ứng dụng event-driven thì giao tiếp qua mạng. Thiết kế này khiến độ trễ biến động. Tuy có thể thiết kế ứng dụng để giảm thiểu độ trễ, ứng dụng monolith gần như luôn có thể được tối ưu để có độ trễ thấp hơn, đổi lại là khả năng mở rộng và tính sẵn sàng.

Các workload cần hiệu năng độ trễ thấp ổn định, như ứng dụng giao dịch tần suất cao trong ngân hàng hoặc tự động hóa robot dưới mili giây trong nhà kho, không phù hợp với kiến trúc event-driven.

### Eventual consistency

Một event thể hiện một thay đổi về state. Khi có nhiều event chảy qua các dịch vụ khác nhau trong kiến trúc tại bất kỳ thời điểm nào, các workload như vậy thường là [eventually consistent](https://en.wikipedia.org/wiki/Eventual_consistency) (nhất quán sau cùng). Điều này khiến việc xử lý transaction, xử lý trùng lặp hoặc xác định chính xác trạng thái tổng thể của hệ thống phức tạp hơn.

Một số workload kết hợp cả yêu cầu eventually consistent (ví dụ, tổng số đơn hàng trong giờ hiện tại) và strongly consistent (ví dụ, tồn kho hiện tại). Với các workload cần tính nhất quán dữ liệu mạnh, có các architecture pattern hỗ trợ. Ví dụ:

- DynamoDB có thể cung cấp [strongly consistent read](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/HowItWorks.ReadConsistency.html), đôi khi với độ trễ cao hơn và tiêu tốn throughput nhiều hơn chế độ mặc định. DynamoDB cũng có thể [hỗ trợ transaction](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/transactions.html) để giúp duy trì tính nhất quán dữ liệu.
- Bạn có thể dùng Amazon RDS cho các tính năng cần [thuộc tính ACID](https://en.wikipedia.org/wiki/ACID), tuy database quan hệ nhìn chung scale kém hơn database NoSQL như DynamoDB. [Amazon RDS Proxy](https://aws.amazon.com/rds/proxy/) có thể giúp quản lý connection pooling và scaling từ các consumer ngắn hạn như Lambda function.

Kiến trúc dựa trên event thường được thiết kế quanh từng event riêng lẻ thay vì các batch dữ liệu lớn. Nhìn chung, workflow được thiết kế để quản lý các bước của một event hoặc một luồng thực thi riêng lẻ, thay vì xử lý nhiều event cùng lúc. Trong serverless, xử lý event thời gian thực được ưu tiên hơn xử lý batch: batch nên được thay bằng nhiều cập nhật tăng dần nhỏ hơn. Cách này có thể giúp workload sẵn sàng hơn và scale tốt hơn, nhưng cũng khiến các event khó biết về nhau hơn.

### Trả giá trị về cho bên gọi

Trong nhiều trường hợp, ứng dụng dựa trên event là bất đồng bộ. Nghĩa là dịch vụ gọi không chờ request từ dịch vụ khác rồi mới làm tiếp việc khác. Đây là đặc điểm cơ bản của kiến trúc event-driven, giúp có khả năng mở rộng và tính linh hoạt. Điều này có nghĩa là việc truyền giá trị trả về hoặc kết quả của workflow phức tạp hơn so với luồng thực thi đồng bộ.

Phần lớn invocation của Lambda trong hệ thống production là [bất đồng bộ](03-08-02-00-invocation-async.md), phản hồi event từ các dịch vụ như Amazon S3 hoặc Amazon SQS. Trong những trường hợp này, việc xử lý event thành công hay thất bại thường quan trọng hơn việc trả về một giá trị. Các tính năng như [dead letter queue](03-08-02-00-invocation-async.md) (DLQ) trong Lambda được cung cấp để đảm bảo bạn có thể xác định và thử lại các event bị lỗi, mà không cần thông báo cho bên gọi.

### Debug qua nhiều dịch vụ và function

Debug hệ thống event-driven cũng khác so với ứng dụng monolith. Khi các hệ thống và dịch vụ khác nhau truyền event cho nhau, không thể ghi lại và tái hiện chính xác trạng thái của nhiều dịch vụ khi lỗi xảy ra. Vì mỗi dịch vụ và mỗi lần gọi function có file log riêng, việc xác định chuyện gì đã xảy ra với một event cụ thể gây ra lỗi có thể phức tạp hơn.

Có ba yêu cầu quan trọng để xây dựng cách debug thành công trong hệ thống event-driven. Thứ nhất, một hệ thống logging vững chắc là tối quan trọng. Amazon CloudWatch cung cấp điều này trên khắp các dịch vụ AWS và được tích hợp sẵn trong Lambda function. Thứ hai, trong các hệ thống này, cần đảm bảo mọi event có một transaction identifier được ghi log ở từng bước trong suốt transaction, để hỗ trợ khi tìm log.

Cuối cùng, rất nên tự động hóa việc phân tích cú pháp và phân tích log bằng một dịch vụ debug và giám sát như AWS X-Ray. Dịch vụ này có thể tiêu thụ log từ nhiều Lambda invocation và nhiều dịch vụ, giúp xác định nguyên nhân gốc của vấn đề dễ hơn nhiều. Xem [Troubleshooting walkthrough](03-18-00-lambda-troubleshooting.md) để tìm hiểu sâu về việc dùng X-Ray để xử lý sự cố.

**💡 Giải thích thêm**

**Eventual consistency** theo ví dụ của docs: "tổng số đơn trong giờ này" trễ một chút vẫn chấp nhận được. "Tồn kho hiện tại" thì phải đúng ngay, nên cần **strong consistency**.

## 3. Anti-pattern trong ứng dụng event-driven dùng Lambda

**📘 Theo docs AWS**

Khi xây dựng kiến trúc event-driven với Lambda, hãy tránh các anti-pattern phổ biến sau. Chúng vẫn chạy được nhưng có thể làm tăng chi phí và độ phức tạp.

### Lambda monolith

Trong nhiều ứng dụng được chuyển từ server truyền thống, như Amazon EC2 instance hoặc ứng dụng Elastic Beanstalk, developer "lift and shift" (bê nguyên) code hiện có. Kết quả thường là một Lambda function duy nhất chứa toàn bộ logic ứng dụng, được kích hoạt cho mọi event. Với một ứng dụng web cơ bản, một Lambda function monolith sẽ xử lý mọi route của API Gateway và tích hợp với mọi tài nguyên downstream cần thiết.

![Sơ đồ mẫu điều phối đồng bộ, trong đó một function gọi tuần tự nhiều dịch vụ.](https://docs.aws.amazon.com/lambda/latest/dg/images/event-driven-architectures-figure-13.png)

Cách tiếp cận này có một số nhược điểm:

- **Kích thước package** – Lambda function có thể lớn hơn nhiều vì chứa toàn bộ code cho mọi nhánh, khiến dịch vụ Lambda chạy nó chậm hơn.
- **Khó thực thi đặc quyền tối thiểu** – [Execution role](03-23-01-00-lambda-intro-execution-role.md) của function phải cho phép truy cập mọi tài nguyên cần cho mọi nhánh, khiến permission rất rộng. Đây là một vấn đề bảo mật. Nhiều nhánh trong monolith không cần tất cả permission đã được cấp.
- **Khó nâng cấp hơn** – Trong hệ thống production, mọi nâng cấp lên function duy nhất này đều rủi ro hơn và có thể làm hỏng toàn bộ ứng dụng. Nâng cấp một nhánh trong Lambda function là nâng cấp cả function.
- **Khó bảo trì hơn** – Việc nhiều developer cùng làm trên dịch vụ khó hơn vì đó là một code repository nguyên khối. Nó cũng tăng gánh nặng nhận thức cho developer và khiến việc tạo test coverage phù hợp khó hơn.
- **Khó tái sử dụng code hơn** – Khó tách thư viện dùng lại được ra khỏi monolith, khiến tái sử dụng code khó hơn. Khi bạn phát triển và hỗ trợ nhiều dự án hơn, điều này có thể khiến việc hỗ trợ code và tăng tốc độ của đội khó hơn.
- **Khó test hơn** – Khi số dòng code tăng, việc unit test mọi tổ hợp input và entry point trong codebase trở nên khó hơn. Nhìn chung, unit test cho các dịch vụ nhỏ hơn với ít code hơn sẽ dễ hơn.

Phương án được ưu tiên là tách Lambda function monolith thành các microservice riêng lẻ, ánh xạ mỗi Lambda function với một tác vụ duy nhất, được định nghĩa rõ ràng. Trong ứng dụng web đơn giản với vài API endpoint này, kiến trúc microservice thu được có thể dựa trên các route của API Gateway.

![Sơ đồ mẫu event-driven bất đồng bộ, tách rời các dịch vụ qua một event bus.](https://docs.aws.amazon.com/lambda/latest/dg/images/event-driven-architectures-figure-14.png)

### Mẫu đệ quy khiến Lambda function chạy mất kiểm soát

Các dịch vụ AWS sinh ra event gọi Lambda function, và Lambda function có thể gửi message tới các dịch vụ AWS. Nhìn chung, dịch vụ hoặc tài nguyên gọi Lambda function nên khác với dịch vụ hoặc tài nguyên mà function ghi output ra. Nếu không quản lý điều này, có thể xảy ra vòng lặp vô hạn.

Ví dụ, một Lambda function ghi một object vào Amazon S3, và việc này lại gọi chính Lambda function đó qua một put event. Invocation này khiến object thứ hai được ghi vào bucket, rồi lại gọi cùng Lambda function đó:

![Sơ đồ vòng lặp vô hạn, trong đó Lambda function ghi vào Amazon S3 và liên tục tự kích hoạt chính nó.](https://docs.aws.amazon.com/lambda/latest/dg/images/event-driven-architectures-figure-15.png)

Khả năng xảy ra vòng lặp vô hạn tồn tại trong hầu hết ngôn ngữ lập trình, nhưng anti-pattern này có thể tiêu tốn nhiều tài nguyên hơn trong ứng dụng serverless. Cả Lambda và Amazon S3 đều tự động scale theo traffic, nên vòng lặp có thể khiến Lambda scale tới mức dùng hết concurrency khả dụng, còn Amazon S3 tiếp tục ghi object và sinh thêm event cho Lambda.

Ví dụ này dùng S3, nhưng nguy cơ vòng lặp đệ quy cũng tồn tại ở Amazon SNS, Amazon SQS, DynamoDB và các dịch vụ khác. Bạn có thể dùng [recursive loop detection](03-08-08-invocation-recursion.md) để tìm và tránh anti-pattern này.

### Lambda function gọi Lambda function

Function cho phép đóng gói và tái sử dụng code. Hầu hết ngôn ngữ lập trình hỗ trợ việc code gọi đồng bộ các function trong cùng codebase. Khi đó, bên gọi chờ tới khi function trả về response.

> **Lưu ý**
>
> Việc Lambda function gọi trực tiếp Lambda function khác nhìn chung là một anti-pattern do vấn đề chi phí và độ phức tạp. Tuy nhiên, điều này không áp dụng cho [durable functions](03-12-00-durable-functions.md), vốn được thiết kế riêng để điều phối workflow nhiều bước bằng cách gọi các function khác.

Khi điều này xảy ra trên server truyền thống hoặc virtual instance, bộ lập lịch của hệ điều hành chuyển sang công việc khác đang có. CPU chạy 0% hay 100% không ảnh hưởng tới chi phí tổng thể của ứng dụng, vì bạn trả chi phí cố định cho việc sở hữu và vận hành server.

Mô hình này thường không thích ứng tốt với phát triển serverless. Ví dụ, xét một ứng dụng ecommerce đơn giản gồm ba Lambda function xử lý một đơn hàng:

![Sơ đồ chuỗi function đồng bộ, trong đó một function gọi trực tiếp function khác.](https://docs.aws.amazon.com/lambda/latest/dg/images/event-driven-architectures-figure-16.png)

Trong trường hợp này, function *Create order* gọi function *Process payment*, rồi function này lại gọi function *Create invoice*. Luồng đồng bộ này có thể hoạt động trong một ứng dụng đơn lẻ trên server, nhưng gây ra một số vấn đề có thể tránh được trong kiến trúc serverless phân tán:

- **Chi phí** – Với Lambda, bạn trả tiền cho thời lượng của invocation. Trong ví dụ này, khi function *Create invoice* chạy, hai function kia cũng đang chạy ở trạng thái chờ, được tô đỏ trên sơ đồ.
- **Xử lý lỗi** – Trong các invocation lồng nhau, xử lý lỗi có thể phức tạp hơn nhiều. Ví dụ, một lỗi ở *Create invoice* có thể đòi hỏi function *Process payment* hoàn lại khoản tiền đã thu, hoặc thay vào đó là thử lại quy trình *Create invoice*.
- **Ràng buộc chặt (tight coupling)** – Xử lý thanh toán thường lâu hơn tạo hóa đơn. Trong mô hình này, tính sẵn sàng của toàn bộ workflow bị giới hạn bởi function chậm nhất.
- **Scaling** – [Concurrency](03-09-00-lambda-concurrency.md) của cả ba function phải bằng nhau. Trong hệ thống bận rộn, cách này dùng nhiều concurrency hơn mức cần thiết.

Trong ứng dụng serverless, có hai cách phổ biến để tránh mẫu này. Thứ nhất, dùng Amazon SQS queue giữa các Lambda function. Nếu quy trình downstream chậm hơn quy trình upstream, queue lưu message bền vững và tách rời hai function. Trong ví dụ này, function *Create order* sẽ publish một message vào Amazon SQS queue, và function *Process payment* tiêu thụ message từ queue.

Cách thứ hai là dùng AWS Step Functions. Với các quy trình phức tạp có nhiều loại lỗi và logic retry, Step Functions có thể giúp giảm lượng code tự viết cần để điều phối workflow. Kết quả là Step Functions điều phối công việc và xử lý lỗi, retry một cách vững chắc, còn các Lambda function chỉ chứa business logic.

### Chờ đồng bộ trong một Lambda function

Hãy đảm bảo mọi hoạt động có khả năng chạy đồng thời không bị xếp lịch đồng bộ trong cùng một Lambda function. Ví dụ, một Lambda function có thể ghi vào S3 bucket rồi sau đó ghi vào bảng DynamoDB:

![Sơ đồ xử lý tuần tự với thời gian chờ cộng dồn qua nhiều lời gọi.](https://docs.aws.amazon.com/lambda/latest/dg/images/event-driven-architectures-figure-17.png)

Trong thiết kế này, thời gian chờ bị cộng dồn vì các hoạt động diễn ra tuần tự. Trong trường hợp tác vụ thứ hai phụ thuộc vào việc hoàn thành tác vụ thứ nhất, bạn có thể giảm tổng thời gian chờ và chi phí thực thi bằng cách dùng hai Lambda function riêng:

![Sơ đồ xử lý bất đồng bộ, trong đó function thứ nhất phản hồi ngay sau khi ghi vào Amazon S3.](https://docs.aws.amazon.com/lambda/latest/dg/images/event-driven-architectures-figure-19.png)

Trong thiết kế này, Lambda function thứ nhất phản hồi ngay sau khi đưa object vào Amazon S3 bucket. Dịch vụ S3 gọi Lambda function thứ hai, và function này ghi dữ liệu vào bảng DynamoDB. Cách này giảm thiểu tổng thời gian chờ trong các lần thực thi Lambda function.

**💡 Giải thích thêm**

| Anti-pattern | Vấn đề chính | Cách thay thế theo docs |
| --- | --- | --- |
| Lambda monolith | Package lớn, permission quá rộng, khó test | Mỗi function một tác vụ |
| Đệ quy | Vòng lặp vô hạn, dùng hết concurrency | Nguồn gọi và đích ghi phải khác nhau; recursive loop detection |
| Lambda gọi Lambda | Trả tiền cho cả thời gian chờ | SQS queue ở giữa, hoặc Step Functions |
| Chờ đồng bộ | Thời gian chờ cộng dồn | Tách thành hai function |

Hai anti-pattern cuối có chung gốc rễ: Lambda **tính tiền theo thời lượng**, nên thời gian đứng chờ cũng mất tiền.
