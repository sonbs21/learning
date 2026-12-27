# What is AWS Lambda?

> Nguồn: **AWS Lambda Developer Guide — What is AWS Lambda?**
> <https://docs.aws.amazon.com/lambda/latest/dg/welcome.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm (Event Function, Web Function, MicroVM, execution environment, handler…), tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [So sánh các compute primitive của Lambda](#1-so-sánh-các-compute-primitive-của-lambda)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Lambda là một dịch vụ compute **serverless**. Với Lambda, bạn có thể chạy code mà không cần cấp phát (provision) hay quản lý server. Lambda tự động quản lý hạ tầng bên dưới — bao gồm bảo trì server, cấp phát dung lượng, scaling và vá lỗi (patching) — để bạn tập trung vào logic của ứng dụng.

Lambda cung cấp ba **compute primitive** (khối compute cơ bản), mỗi loại được thiết kế cho một kiểu workload khác nhau:

- **[Lambda Event Functions](../03%20-%20Event%20Functions/03-00-lambda-functions-chapter.md)** – Chạy code để phản hồi các event hoặc lời gọi API mà không cần quản lý server. Bạn viết một handler function, kết nối nó với một trigger (API Gateway, Amazon S3, Amazon SQS, EventBridge và hơn 200 dịch vụ AWS khác), và Lambda sẽ thực thi nó. Mỗi invocation (lần gọi) chạy độc lập, không có state dùng chung, và scale theo chiều ngang để đáp ứng nhu cầu. Lambda quản lý các execution environment, việc scaling, định tuyến (routing) và khả năng chịu lỗi (fault tolerance).
- **[Lambda Web Functions](../04%20-%20Web%20Functions/04-00-web-functions.md)** – Chạy ứng dụng web và API backend dưới dạng HTTP server. Code Node.js của bạn lắng nghe trên một port và xử lý trực tiếp các HTTP request, dùng các web framework như Express, Hono hoặc React Router mà không cần adapter. Mỗi execution environment phục vụ nhiều request đồng thời. Lambda cung cấp một HTTPS endpoint, scale ứng dụng của bạn dựa trên traffic (kể cả về 0), và có thể nhân bản (replicate) ứng dụng qua nhiều AWS Region.
- **[Lambda MicroVMs](https://docs.aws.amazon.com/lambda/latest/dg/lambda-microvms-guide.html)** – Các môi trường compute được cô lập, khởi động gần như tức thì và có tổng thời gian sống tối đa 8 giờ (tính cả thời gian chạy lẫn thời gian bị suspend). Được thiết kế cho các workload cần một môi trường compute riêng cho từng user hoặc từng job. Lambda quản lý việc cô lập, dung lượng và networking. Ứng dụng của bạn dùng các API và HTTPS endpoint của Lambda MicroVMs để kết nối mỗi user/job với môi trường compute của họ.

> **Lưu ý**
>
> **Event Functions** là tên gọi của loại Lambda function ban đầu, loại chạy code của bạn để phản hồi các event và lời gọi API. Tên này giúp phân biệt loại function này với [Lambda Web Functions](../04%20-%20Web%20Functions/04-00-web-functions.md) và [Lambda MicroVMs](https://docs.aws.amazon.com/lambda/latest/dg/lambda-microvms-guide.html), và Lambda console gắn nhãn cho nó là **Event function**. Resource bên dưới không thay đổi: các API operation (như `CreateFunction` và `Invoke`), các AWS SDK, AWS CLI, loại resource `AWS::Lambda::Function` và các ARN vẫn tiếp tục dùng từ *function*, nên bạn không cần thay đổi code, infrastructure template hay IAM permission nào.

Để biết thông tin về giá, xem [AWS Lambda Pricing](https://aws.amazon.com/lambda/pricing/).

**💡 Giải thích thêm**

- **"Serverless"** ở đây không có nghĩa là không có server, mà là **bạn không phải lo** về server: bảo trì, dung lượng, scaling và vá lỗi đều do Lambda làm.
- Cách phân biệt nhanh ba loại, dựa vào **thứ bạn đưa cho Lambda**:

| Loại | Bạn đưa cho Lambda | Lambda làm gì với nó |
| --- | --- | --- |
| Event Functions | Một **handler function** + một trigger | Gọi handler mỗi khi có event |
| Web Functions | Một **HTTP server** Node.js lắng nghe trên port | Cấp HTTPS endpoint và chuyển request vào server đó |
| MicroVMs | Một **ứng dụng** cần môi trường riêng cho từng user/job | Cấp cho mỗi user/job một môi trường cô lập |

- **"Không có state dùng chung"**: mỗi invocation của Event Function chạy độc lập, nên có thể chạy thêm nhiều bản song song khi nhu cầu tăng. Đó chính là *scale theo chiều ngang*.
- **Phần Lưu ý nói gọn lại**: "Event Functions" chỉ là **tên mới của Lambda function quen thuộc** trước giờ. Những gì bạn đã viết vẫn chạy như cũ.

---

## 1. So sánh các compute primitive của Lambda

**📘 Theo docs AWS**

Lambda Event Functions, Lambda Web Functions và Lambda MicroVMs có chung một nền tảng serverless:

- **Không cần quản lý server** – AWS quản lý hạ tầng bên dưới, việc vá lỗi instance và dung lượng.
- **Tính tiền theo mức sử dụng** – Không có cam kết trả trước. Bạn chỉ trả tiền cho tài nguyên đã dùng.
- **Managed networking** – Cả ba đều cung cấp kết nối mạng inbound và outbound do dịch vụ quản lý.
- **Ảo hóa bằng Firecracker** – Cô lập giữa các workload ở cấp độ VM.

Tuy có chung nền tảng này, chúng phục vụ các use case khác nhau:

| | **[Lambda Event Functions](../03%20-%20Event%20Functions/03-00-lambda-functions-chapter.md)** | **[Lambda Web Functions](../04%20-%20Web%20Functions/04-00-web-functions.md)** | **[Lambda MicroVMs](https://docs.aws.amazon.com/lambda/latest/dg/lambda-microvms-guide.html)** |
| --- | --- | --- | --- |
| **Phù hợp nhất cho** | Workload kiểu request-response hoặc event-driven (API, xử lý dữ liệu, tự động hóa) | Ứng dụng web và API backend phục vụ trực tiếp HTTP traffic | Môi trường lâu dài (persistent) chạy code không đáng tin cậy do user hoặc AI tạo ra |
| **Mô hình lập trình** | Function handler được gọi trong một runtime được hỗ trợ | HTTP server lắng nghe trên một port, dùng các web framework tiêu chuẩn | Bất kỳ ứng dụng nào – chạy binary của riêng bạn, lắng nghe trên các port, dùng các khả năng của hệ điều hành Linux |
| **Thời lượng** | Tối đa 30 phút mỗi invocation; tối đa 90 phút mỗi invocation bất đồng bộ hoặc invocation qua event source mapping trên Lambda Managed Instances; workflow nhiều bước kéo dài tới một năm với Lambda Durable Functions | Tối đa 15 phút mỗi HTTP request (mặc định 30 giây) | Tối đa 8 giờ mỗi session; suspend và resume qua các session |
| **Môi trường runtime** | Các language runtime do dịch vụ cung cấp; hỗ trợ runtime do khách hàng cung cấp | Các runtime Node.js do dịch vụ cung cấp | MicroVM image do khách hàng cung cấp |
| **Inbound networking** | Gọi trực tiếp (direct invocation) hoặc tích hợp event source với các dịch vụ AWS | HTTPS endpoint có TLS do dịch vụ cung cấp; tùy chọn định tuyến theo độ trễ (latency-based routing) giữa các AWS Region | Truy cập inbound tới bất kỳ port nào bằng các giao thức tầng 7 (Layer 7) của mô hình OSI |
| **Concurrency** | Mặc định mỗi execution environment xử lý một request tại một thời điểm; nhiều request đồng thời trên mỗi execution environment đối với Lambda Managed Instances | Nhiều request đồng thời trên mỗi execution environment | Nhiều kết nối đồng thời trên mỗi MicroVM |
| **State của môi trường** | Execution environment có thể được tái sử dụng (warm start), nhưng state có thể không được giữ lại giữa các invocation | Execution environment có thể được tái sử dụng (warm start), nhưng state có thể không được giữ lại giữa các invocation | State trong memory và trên disk được giữ lại khi suspend; được khôi phục khi resume |
| **Scaling** | Tự động – Lambda tạo và hủy các execution environment theo traffic | Tự động – Lambda tạo và hủy các execution environment theo traffic, scale về 0 khi không có hoạt động | Do developer kiểm soát – bạn tạo, suspend, resume và terminate các MicroVM thông qua API |
| **Vòng đời** | Lambda quản lý hoàn toàn | Lambda quản lý hoàn toàn | Do developer kiểm soát; có tùy chọn idle policy để tự động suspend-resume |
| **Giá** | Theo request + GB-giây thời gian thực thi | Theo request, cộng với thời gian CPU hoạt động (active CPU time, tính theo đơn vị 1 ms) và memory trong suốt thời gian sống của mỗi execution environment | Theo giây compute khi đang chạy + lưu trữ snapshot khi đang suspend |

**💡 Giải thích thêm**

- Bảng trên có thể tóm lại thành **ai là người kiểm soát**: với Event Functions và Web Functions, Lambda tự tạo và hủy môi trường theo traffic. Với MicroVMs, **chính bạn** gọi API để tạo, suspend, resume và terminate.
- **Warm start và state**: môi trường *có thể* được dùng lại, nhưng docs nói state *có thể không* được giữ. Vì vậy với Event Functions và Web Functions, đừng dựa vào việc dữ liệu của lần gọi trước vẫn còn đó. Trong ba loại, chỉ MicroVMs được mô tả là giữ lại memory và disk khi suspend.
- **Concurrency**: Event Functions mặc định là "một môi trường – một request tại một thời điểm", nên nhiều request đồng thời cần nhiều môi trường. Web Functions để một môi trường xử lý nhiều request cùng lúc.
- **GB-giây** là đơn vị kết hợp lượng memory (GB) với thời gian thực thi (giây).
- Chọn loại nào, theo dòng "Phù hợp nhất cho":
  - Phản hồi event, xử lý dữ liệu, tự động hóa → **Event Functions**.
  - Ứng dụng web hoặc API backend nhận HTTP trực tiếp → **Web Functions** (runtime do dịch vụ cung cấp là Node.js).
  - Chạy code không đáng tin cậy, cần môi trường riêng và giữ được state → **MicroVMs**.
