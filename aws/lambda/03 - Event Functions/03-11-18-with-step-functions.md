# Orchestrating Lambda Event Functions with Step Functions

> Nguồn: **AWS Lambda Developer Guide — Orchestrating Lambda Event Functions with Step Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-step-functions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Khi nào dùng Step Functions với Lambda](#1-khi-nào-dùng-step-functions-với-lambda)
   - [1.1. Xử lý tuần tự](#11-xử-lý-tuần-tự)
   - [1.2. Xử lý lỗi phức tạp](#12-xử-lý-lỗi-phức-tạp)
   - [1.3. Workflow có điều kiện và cần con người phê duyệt](#13-workflow-có-điều-kiện-và-cần-con-người-phê-duyệt)
   - [1.4. Xử lý song song](#14-xử-lý-song-song)
2. [Khi nào không dùng Step Functions với Lambda](#2-khi-nào-không-dùng-step-functions-với-lambda)
   - [2.1. Ứng dụng đơn giản](#21-ứng-dụng-đơn-giản)
   - [2.2. Xử lý dữ liệu phức tạp](#22-xử-lý-dữ-liệu-phức-tạp)
   - [2.3. Workload dùng nhiều CPU](#23-workload-dùng-nhiều-cpu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Step Functions cung cấp khả năng điều phối (orchestration) workflow trực quan để phối hợp Lambda Event Function với các AWS service khác. Với tích hợp sẵn cho hơn 220 AWS service và hạ tầng được quản lý hoàn toàn, không cần bảo trì, Step Functions là lựa chọn lý tưởng khi bạn cần thiết kế workflow trực quan và các tích hợp service được quản lý hoàn toàn.

Để điều phối bằng ngôn ngữ lập trình thông thường ngay trong Lambda, nơi logic workflow nằm cùng business logic, hãy cân nhắc [Lambda durable functions](03-12-00-durable-functions.md). Để được giúp chọn giữa các tùy chọn này, xem [Durable functions or Step Functions](03-12-04-durable-step-functions.md).

Ví dụ, xử lý một đơn hàng có thể cần kiểm tra thông tin đơn hàng, kiểm tra tồn kho, xử lý thanh toán và tạo hóa đơn. Hãy viết các Lambda Event Function riêng cho từng task và dùng Step Functions để quản lý workflow. Step Functions phối hợp luồng dữ liệu giữa các function và xử lý lỗi ở từng bước. Sự tách biệt này giúp workflow dễ hình dung, sửa đổi và bảo trì hơn khi chúng ngày càng phức tạp.

## 1. Khi nào dùng Step Functions với Lambda

**📘 Theo docs AWS**

Các tình huống sau là ví dụ tốt về lúc Step Functions đặc biệt phù hợp để điều phối các ứng dụng dựa trên Lambda.

- [Xử lý tuần tự](#11-xử-lý-tuần-tự)
- [Xử lý lỗi phức tạp](#12-xử-lý-lỗi-phức-tạp)
- [Workflow có điều kiện và cần con người phê duyệt](#13-workflow-có-điều-kiện-và-cần-con-người-phê-duyệt)
- [Xử lý song song](#14-xử-lý-song-song)

### 1.1. Xử lý tuần tự

**📘 Theo docs AWS**

Xử lý tuần tự là khi một task phải hoàn thành trước khi task tiếp theo có thể bắt đầu. Ví dụ, trong một hệ thống xử lý đơn hàng, việc thanh toán không thể bắt đầu cho tới khi kiểm tra đơn hàng xong, và việc tạo hóa đơn phải chờ xác nhận thanh toán. Hãy viết các Lambda Event Function riêng cho từng task và dùng Step Functions để quản lý trình tự và xử lý luồng dữ liệu giữa các function.

#### Ví dụ anti-pattern

Một Lambda Event Function duy nhất quản lý toàn bộ workflow xử lý đơn hàng bằng cách:

- Gọi các Lambda Event Function khác theo trình tự
- Parse và kiểm tra response từ mỗi function
- Triển khai logic xử lý lỗi và phục hồi
- Quản lý luồng dữ liệu giữa các function

#### Cách tiếp cận khuyến nghị

Dùng hai Lambda Event Function: một để kiểm tra đơn hàng và một để xử lý thanh toán. Step Functions phối hợp các function này bằng cách:

- Chạy các task theo đúng trình tự
- Truyền dữ liệu giữa các function
- Triển khai xử lý lỗi ở từng bước
- Dùng state [Choice](https://docs.aws.amazon.com/step-functions/latest/dg/state-choice.html) để đảm bảo chỉ các đơn hàng hợp lệ mới chuyển sang thanh toán

**Sơ đồ workflow ví dụ**

![Sơ đồ workflow Step Functions gồm bước kiểm tra đơn hàng, một choice state, và bước xử lý thanh toán với nhánh thành công và thất bại.](https://docs.aws.amazon.com/lambda/latest/dg/images/sequential_workflow.png)

> **Lưu ý**
>
> **Lựa chọn thay thế theo hướng code:** Để xử lý tuần tự với checkpoint và retry bằng code, xem [Lambda durable functions steps](03-12-01-durable-basic-concepts.md).

### 1.2. Xử lý lỗi phức tạp

**📘 Theo docs AWS**

Lambda có [khả năng retry cho invocation bất đồng bộ và event source mapping](03-08-07-invocation-retries.md), nhưng Step Functions có khả năng xử lý lỗi tinh vi hơn cho các workflow phức tạp. Bạn có thể [cấu hình retry tự động](https://docs.aws.amazon.com/step-functions/latest/dg/concepts-error-handling.html#error-handling-retrying-after-an-error) với exponential backoff và đặt các chính sách retry khác nhau cho từng loại lỗi. Khi đã hết số lần retry, dùng `Catch` để chuyển lỗi tới một [fallback state](https://docs.aws.amazon.com/step-functions/latest/dg/concepts-error-handling.html#error-handling-fallback-states). Điều này đặc biệt hữu ích khi bạn cần xử lý lỗi ở cấp workflow, phối hợp nhiều function và service.

Để tìm hiểu thêm về cách xử lý lỗi của Lambda Event Function trong một state machine, xem [Handling errors](https://catalog.workshops.aws/stepfunctions/handling-errors) trong *The AWS Step Functions Workshop*.

#### Ví dụ anti-pattern

Một Lambda Event Function duy nhất xử lý tất cả những việc sau:

- Thử gọi một service xử lý thanh toán
- Nếu service thanh toán không sẵn sàng, function chờ rồi thử lại sau.
- Tự triển khai exponential backoff cho thời gian chờ
- Sau khi mọi lần thử đều thất bại, bắt lỗi và chọn một luồng khác

#### Cách tiếp cận khuyến nghị

Dùng một Lambda Event Function chỉ tập trung vào xử lý thanh toán. Step Functions quản lý việc xử lý lỗi bằng cách:

- Tự động [retry các task thất bại với khoảng backoff cấu hình được](https://docs.aws.amazon.com/step-functions/latest/dg/concepts-error-handling.html#error-handling-retrying-after-an-error)
- Áp dụng các chính sách retry khác nhau theo loại lỗi
- Chuyển các loại lỗi khác nhau tới fallback state phù hợp
- Duy trì trạng thái và lịch sử xử lý lỗi

**Sơ đồ workflow ví dụ**

![Sơ đồ workflow Step Functions xử lý thanh toán với ba kết quả: thanh toán thành công, thanh toán không hợp lệ và thanh toán thất bại.](https://docs.aws.amazon.com/lambda/latest/dg/images/error_handling_workflow.png)

> **Lưu ý**
>
> **Lựa chọn thay thế theo hướng code:** Durable functions cung cấp xử lý lỗi kiểu try-catch với chiến lược retry cấu hình được. Xem [Error handling in durable functions](03-12-09-02-durable-execution-sdk-retries.md).

### 1.3. Workflow có điều kiện và cần con người phê duyệt

**📘 Theo docs AWS**

Dùng [Choice state](https://docs.aws.amazon.com/step-functions/latest/dg/state-choice.html) của Step Functions để định tuyến workflow theo output của function, và [hậu tố waitForTaskToken](https://docs.aws.amazon.com/step-functions/latest/dg/connect-to-resource.html#connect-wait-token) để tạm dừng workflow chờ con người quyết định. Ví dụ, để xử lý một yêu cầu tăng hạn mức tín dụng, dùng một Lambda Event Function để đánh giá các yếu tố rủi ro. Sau đó, dùng Step Functions để chuyển các yêu cầu rủi ro cao sang phê duyệt thủ công và các yêu cầu rủi ro thấp sang phê duyệt tự động.

Để deploy một workflow ví dụ dùng mẫu tích hợp callback task token, xem [Callback with Task Token](https://catalog.workshops.aws/stepfunctions/integrating-services/3-callback-token) trong *The AWS Step Functions Workshop*.

#### Ví dụ anti-pattern

Một Lambda Event Function duy nhất quản lý một workflow phê duyệt phức tạp bằng cách:

- Triển khai logic điều kiện lồng nhau để đánh giá các yêu cầu tín dụng
- Gọi các function phê duyệt khác nhau theo số tiền yêu cầu
- Quản lý nhiều luồng phê duyệt và điểm quyết định
- Theo dõi trạng thái của các phê duyệt đang chờ
- Triển khai logic timeout và thông báo cho các phê duyệt

#### Cách tiếp cận khuyến nghị

Dùng ba Lambda Event Function: một để đánh giá rủi ro của từng yêu cầu, một để phê duyệt các yêu cầu rủi ro thấp, và một để chuyển các yêu cầu rủi ro cao tới người quản lý xem xét. Step Functions quản lý workflow bằng cách:

- Dùng state [Choice](https://docs.aws.amazon.com/step-functions/latest/dg/state-choice.html) để định tuyến yêu cầu theo số tiền và mức rủi ro
- Tạm dừng execution trong khi chờ con người phê duyệt
- Quản lý timeout cho các phê duyệt đang chờ
- Cho thấy trạng thái hiện tại của từng yêu cầu

**Sơ đồ workflow ví dụ**

![Sơ đồ workflow Step Functions đánh giá yêu cầu tín dụng, rẽ nhánh sang phê duyệt tự động hoặc phê duyệt bởi quản lý tùy theo rủi ro.](https://docs.aws.amazon.com/lambda/latest/dg/images/conditional_workflow.png)

> **Lưu ý**
>
> **Lựa chọn thay thế theo hướng code:** Durable functions hỗ trợ callback cho các workflow có con người tham gia. Xem [Callbacks in durable functions](03-12-08-00-durable-execution-sdk.md).

### 1.4. Xử lý song song

**📘 Theo docs AWS**

Step Functions cung cấp ba cách để xử lý song song:

- [Parallel state](https://docs.aws.amazon.com/step-functions/latest/dg/state-parallel.html) thực thi nhiều nhánh của workflow cùng lúc. Dùng cách này khi bạn cần chạy các function khác nhau song song, như tạo thumbnail trong khi trích xuất metadata của ảnh.
- [Inline Map state](https://docs.aws.amazon.com/step-functions/latest/dg/state-map-inline.html) xử lý các mảng dữ liệu với tối đa 40 lần lặp đồng thời. Dùng cách này cho dataset nhỏ tới trung bình, khi bạn cần thực hiện cùng một thao tác trên từng item.
- [Distributed Map state](https://docs.aws.amazon.com/step-functions/latest/dg/state-map-distributed.html) xử lý song song quy mô lớn với tối đa 10.000 execution đồng thời, hỗ trợ cả mảng JSON và nguồn dữ liệu Amazon Simple Storage Service (Amazon S3). Dùng cách này khi xử lý dataset lớn hoặc khi bạn cần concurrency cao hơn.

#### Ví dụ anti-pattern

Một Lambda Event Function duy nhất cố quản lý việc xử lý song song bằng cách:

- Gọi nhiều function xử lý ảnh cùng lúc
- Tự triển khai logic thực thi song song
- Quản lý timeout và xử lý lỗi cho từng task song song
- Thu thập và tổng hợp kết quả từ mọi function

#### Cách tiếp cận khuyến nghị

Dùng ba Lambda Event Function: một để tạo ảnh thumbnail, một để thêm watermark, và một để trích xuất metadata. Step Functions quản lý các function này bằng cách:

- Chạy mọi function cùng lúc bằng state [Parallel](https://docs.aws.amazon.com/step-functions/latest/dg/state-parallel.html)
- Thu thập kết quả từ mỗi function vào một mảng có thứ tự
- Quản lý timeout và xử lý lỗi trên mọi execution song song
- Chỉ đi tiếp khi mọi nhánh song song hoàn thành

**Sơ đồ workflow ví dụ**

![Sơ đồ workflow Step Functions với ba Lambda Event Function chạy song song: tạo thumbnail, thêm watermark và trích xuất metadata.](https://docs.aws.amazon.com/lambda/latest/dg/images/parallel_workflow.png)

> **Lưu ý**
>
> **Lựa chọn thay thế theo hướng code:** Durable functions cung cấp các operation `parallel()` và `map()`. Xem [Parallel execution](03-12-08-00-durable-execution-sdk.md).

**💡 Giải thích thêm**

Bốn anti-pattern trên trang này có chung một điểm: một function vừa làm nghiệp vụ, vừa tự lo việc điều phối. Cách khuyến nghị tách hai việc đó ra:

| Nhu cầu | Function tự làm (anti-pattern) | Phần Step Functions đảm nhận |
| --- | --- | --- |
| Chạy theo trình tự | Gọi lần lượt các function khác | Trình tự các bước, truyền dữ liệu |
| Retry | Tự chờ, tự viết backoff | Retry cấu hình được, `Catch` |
| Rẽ nhánh | `if` lồng nhau | `Choice` state |
| Chờ người duyệt | Tự theo dõi trạng thái | `waitForTaskToken` |
| Chạy song song | Tự gọi và gom kết quả | `Parallel`, `Map` state |

Chọn giữa ba cách chạy song song:

| State | Dùng khi | Mức đồng thời tối đa |
| --- | --- | --- |
| Parallel | Các nhánh làm **việc khác nhau** | Trang này không ghi |
| Inline Map | **Cùng một việc** trên từng item, dataset nhỏ tới trung bình | 40 |
| Distributed Map | Cùng một việc, dataset lớn hoặc dữ liệu nằm trong S3 | 10.000 |

## 2. Khi nào không dùng Step Functions với Lambda

**📘 Theo docs AWS**

Không phải ứng dụng dựa trên Lambda nào cũng có lợi khi dùng Step Functions. Hãy cân nhắc các tình huống sau khi chọn kiến trúc ứng dụng.

- [Ứng dụng đơn giản](#21-ứng-dụng-đơn-giản)
- [Xử lý dữ liệu phức tạp](#22-xử-lý-dữ-liệu-phức-tạp)
- [Workload dùng nhiều CPU](#23-workload-dùng-nhiều-cpu)

### 2.1. Ứng dụng đơn giản

**📘 Theo docs AWS**

> **Lưu ý**
>
> Với các workflow không cần thiết kế trực quan hoặc nhiều tích hợp service, [Lambda durable functions](03-12-00-durable-functions.md) có thể là lựa chọn đơn giản hơn, giữ logic workflow trong code bên trong Lambda.

Với các ứng dụng không cần điều phối phức tạp, dùng Step Functions có thể làm tăng độ phức tạp không cần thiết. Ví dụ, nếu bạn chỉ xử lý message từ một Amazon SQS queue hoặc phản hồi Amazon EventBridge event, bạn có thể cấu hình các service này gọi trực tiếp Lambda Event Function. Tương tự, nếu ứng dụng chỉ gồm một hoặc hai Lambda Event Function với cách xử lý lỗi đơn giản, gọi Lambda trực tiếp hoặc dùng kiến trúc hướng sự kiện có thể dễ deploy và bảo trì hơn.

### 2.2. Xử lý dữ liệu phức tạp

**📘 Theo docs AWS**

Bạn có thể dùng state [Distributed Map](https://docs.aws.amazon.com/step-functions/latest/dg/state-map-distributed.html) của Step Functions để xử lý đồng thời các dataset Amazon S3 lớn bằng Lambda Event Function. Cách này hiệu quả cho nhiều workload song song quy mô lớn, gồm cả xử lý dữ liệu bán cấu trúc như file JSON hoặc CSV. Tuy nhiên, với các phép biến đổi dữ liệu phức tạp hơn hoặc phân tích nâng cao, hãy cân nhắc các lựa chọn thay thế sau:

- **Pipeline biến đổi dữ liệu**: Dùng AWS Glue cho các ETL job xử lý dữ liệu có cấu trúc hoặc bán cấu trúc từ nhiều nguồn. AWS Glue đặc biệt hữu ích khi bạn cần khả năng data catalog và quản lý schema có sẵn.
- **Phân tích dữ liệu:** Dùng Amazon EMR để phân tích dữ liệu quy mô petabyte, nhất là khi bạn cần các công cụ trong hệ sinh thái Apache Hadoop, hoặc cho các workload machine learning vượt quá giới hạn [memory](03-07-04-configuration-memory.md) của Lambda.

### 2.3. Workload dùng nhiều CPU

**📘 Theo docs AWS**

Step Functions có thể điều phối các task dùng nhiều CPU, nhưng Lambda Event Function có thể không phù hợp với những workload này do tài nguyên CPU hạn chế. Với các thao tác tính toán nặng trong workflow, hãy cân nhắc các lựa chọn thay thế sau:

- **Điều phối container:** Dùng Step Functions để quản lý các Amazon Elastic Container Service (Amazon ECS) task, để có tài nguyên tính toán ổn định và dễ scale hơn.
- **Xử lý batch:** Tích hợp AWS Batch với Step Functions để quản lý các batch job tính toán nặng, cần dùng CPU liên tục.
