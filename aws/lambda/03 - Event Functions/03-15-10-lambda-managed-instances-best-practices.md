# Best practices for Lambda Managed Instances

> Nguồn: **AWS Lambda Developer Guide — Best practices for Lambda Managed Instances**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-best-practices.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

1. [Cấu hình capacity provider](#1-cấu-hình-capacity-provider)
2. [Chọn instance type](#2-chọn-instance-type)
3. [Cấu hình function](#3-cấu-hình-function)
4. [Function chạy lâu](#4-function-chạy-lâu)
5. [Cấu hình scaling](#5-cấu-hình-scaling)
6. [Bảo mật](#6-bảo-mật)
7. [Tối ưu chi phí](#7-tối-ưu-chi-phí)
8. [Giám sát và khả năng quan sát](#8-giám-sát-và-khả-năng-quan-sát)
9. [Cân nhắc riêng theo ngôn ngữ](#9-cân-nhắc-riêng-theo-ngôn-ngữ)
10. [Các bước tiếp theo](#10-các-bước-tiếp-theo)

---

## 1. Cấu hình capacity provider

**📘 Theo docs AWS**

**Tách capacity provider theo mức tin cậy.** Tạo các capacity provider khác nhau cho các workload có yêu cầu bảo mật khác nhau. Mọi Lambda Event Function được gán vào cùng một capacity provider phải tin cậy lẫn nhau, vì capacity provider đóng vai trò ranh giới bảo mật.

**Dùng tên có tính mô tả.** Đặt tên capacity provider để thể hiện rõ mục đích sử dụng và mức tin cậy (ví dụ, `production-trusted`, `dev-sandbox`). Điều này giúp các team hiểu mục đích và mức bảo mật của từng capacity provider.

**Dùng nhiều Availability Zone.** Chỉ định subnet ở nhiều Availability Zone khi tạo capacity provider. Mặc định Lambda khởi chạy ba instance để chống chịu lỗi AZ, đảm bảo tính sẵn sàng cao cho function.

## 2. Chọn instance type

**📘 Theo docs AWS**

**Để Lambda chọn instance type.** Mặc định, Lambda chọn các instance type tốt nhất cho workload. Chúng tôi khuyến nghị để Lambda Managed Instances chọn instance type thay bạn, vì hạn chế số instance type có thể dùng có thể làm giảm tính sẵn sàng.

**Chỉ định instance type cho yêu cầu cụ thể.** Nếu bạn có yêu cầu phần cứng cụ thể, đặt danh sách instance type được phép là các instance tương thích. Ví dụ:

- Với ứng dụng cần băng thông mạng cao, chọn một số instance type dòng n
- Với môi trường test hoặc phát triển bị giới hạn chi phí, chọn các instance type nhỏ hơn như m7a.large

## 3. Cấu hình function

**📘 Theo docs AWS**

**Chọn cài đặt bộ nhớ và vCPU phù hợp.** Chọn cấu hình bộ nhớ và vCPU hỗ trợ được việc thực thi multi-concurrent của function. Kích thước function nhỏ nhất được hỗ trợ là 2 GB và 1 vCPU.

- Với ứng dụng Python, chọn tỷ lệ bộ nhớ trên vCPU cao hơn (như 4:1 hoặc 8:1) vì cách Python xử lý multi-concurrency
- Với các thao tác nặng về CPU hoặc function ít IO, chọn nhiều hơn một vCPU
- Với các ứng dụng nặng về IO như web service hoặc batch job, multi-concurrency mang lại lợi ích lớn nhất

**Cấu hình concurrency tối đa phù hợp.** Lambda chọn các giá trị mặc định hợp lý cho concurrency tối đa, cân bằng giữa việc tiêu thụ tài nguyên và thông lượng. Điều chỉnh cài đặt này dựa trên mức dùng tài nguyên của function:

- Tăng concurrency tối đa (lên tới 64 mỗi vCPU) nếu các function invocation dùng rất ít CPU
- Giảm concurrency tối đa nếu ứng dụng tiêu thụ nhiều bộ nhớ và rất ít CPU

Lưu ý rằng các execution environment có concurrency rất thấp có thể gặp throttle và khó scale.

## 4. Function chạy lâu

**📘 Theo docs AWS**

Function trên AWS Lambda Managed Instances có thể chạy tới 90 phút (5.400 giây) mỗi invocation với invocation bất đồng bộ và invocation từ event source mapping, trừ event source mapping của Amazon MQ và Amazon DocumentDB, vốn vẫn bị giới hạn ở 15 phút. Invocation đồng bộ bị giới hạn ở 30 phút, và giai đoạn khởi tạo function vẫn bị giới hạn ở 15 phút. Để biết thêm về đặt timeout, xem [Configure Lambda function timeout](03-07-07-configuration-timeout.md). Vì function có thể chạy lâu hơn, hãy xem lại các cân nhắc sau cho những thành phần có tính tạm thời, như kết nối mạng và credential.

**Tính đến idle timeout của kết nối.** Đảm bảo idle timeout của kết nối trên các service downstream như Amazon RDS, Amazon ElastiCache và API bên ngoài đủ cho toàn bộ thời lượng function. Nếu function định tuyến traffic qua NAT gateway, hãy gửi các gói keep-alive để kết nối nhàn rỗi không bị ngắt sau idle timeout 350 giây của NAT gateway.

**Tôn trọng giá trị DNS TTL.** Tôn trọng giá trị DNS TTL khi bạn phân giải hostname bên ngoài. Các AWS SDK tự động xử lý việc này, nhưng HTTP client tùy chỉnh có thể cache kết quả phân giải DNS quá TTL.

**Làm mới credential tạm thời.** Nếu function lấy credential hoặc token tạm thời, hãy xác minh rằng chúng còn hiệu lực trong toàn bộ thời lượng thực thi, hoặc làm mới chúng ở nền.

**Thiết kế cho idempotency.** Lambda không đảm bảo xử lý đúng một lần. Khi function chạy lâu hơn, khoảng thời gian có thể xảy ra retry và gửi trùng cũng tăng. Dùng Powertools for AWS Lambda để hiện thực idempotency cho các thao tác như thanh toán hoặc ghi database, để chúng cho cùng kết quả ngay cả khi chạy nhiều hơn một lần. Nếu bạn dùng Lambda durable function, các step có ngữ nghĩa thực thi at-least-once: durable execution SDK bỏ qua các step đã hoàn thành khi replay, nhưng các step thất bại trước khi checkpoint có thể chạy lại. Bạn có thể dùng execution name làm idempotency key.

**Điều chỉnh event source mapping cho việc xử lý lâu hơn.** Với Amazon SQS, đặt visibility timeout của queue ít nhất bằng sáu lần function timeout, để Lambda có đủ thời gian retry một batch nếu function bị throttle. Lambda kiểm tra điều này khi bạn tạo event source mapping, nhưng không ngăn các thay đổi sau đó trên queue hoặc function làm chúng không khớp. Với Amazon Kinesis Data Streams và Amazon DynamoDB Streams, cấu hình maximum batching window và parallelization factor để tính tới thời gian xử lý lâu hơn cho mỗi batch, và bật báo cáo partial batch failure để chỉ các bản ghi thất bại được retry thay vì toàn bộ batch.

**💡 Giải thích thêm**

| | Lambda (default) | Managed Instances |
| --- | --- | --- |
| Gọi đồng bộ | 15 phút | 30 phút |
| Gọi bất đồng bộ, event source mapping | 15 phút | 90 phút (trừ Amazon MQ và DocumentDB: 15 phút) |

Ví dụ SQS: function timeout 60 phút thì visibility timeout phải ít nhất 6 giờ. Mức tối đa của SQS là 12 giờ, nên quy tắc này vẫn đáp ứng được tới function timeout 90 phút (9 giờ).

## 5. Cấu hình scaling

**📘 Theo docs AWS**

**Đặt mục tiêu sử dụng tài nguyên phù hợp.** Mặc định, Lambda duy trì đủ phần dư để traffic tăng gấp đôi trong vòng 5 phút mà không bị throttle. Điều chỉnh dựa trên đặc điểm workload:

- Với workload rất ổn định hoặc ứng dụng không nhạy với throttle, đặt mục tiêu cao để đạt mức sử dụng cao hơn và chi phí thấp hơn
- Với workload có thể có đợt tăng traffic, đặt mục tiêu tài nguyên thấp để duy trì thêm phần dư

**Lên kế hoạch cho việc tăng traffic.** Nếu traffic tăng hơn gấp đôi trong vòng 5 phút, bạn có thể thấy throttle trong lúc Lambda tăng số instance và execution environment. Hãy thiết kế ứng dụng xử lý được khả năng bị throttle trong các giai đoạn scale lên nhanh.

## 6. Bảo mật

**📘 Theo docs AWS**

**Áp dụng quyền tối thiểu cho PassCapacityProvider.** Chỉ cấp quyền `lambda:PassCapacityProvider` cho các capacity provider cần thiết. Dùng quyền ở mức resource để hạn chế người dùng được gán function vào capacity provider nào.

**Giám sát việc sử dụng capacity provider.** Dùng AWS CloudTrail để giám sát việc gán capacity provider và các pattern truy cập. Điều này giúp phát hiện các lần truy cập trái phép và đảm bảo tuân thủ chính sách bảo mật.

**Tách các workload không tin cậy.** Đừng dựa vào container để cô lập bảo mật giữa các workload không tin cậy. Dùng các capacity provider khác nhau để tách các workload không tin cậy lẫn nhau.

## 7. Tối ưu chi phí

**📘 Theo docs AWS**

**Dùng các lựa chọn giá của EC2.** Tận dụng EC2 Savings Plans và Reserved Instances để giảm chi phí. Các lựa chọn giá này áp dụng cho phần compute EC2 bên dưới (phí quản lý 15% không được giảm giá).

**Tối ưu cho workload ổn định.** Lambda Managed Instances phù hợp nhất với các function ổn định có traffic khối lượng lớn, dễ dự đoán. Với pattern traffic theo đợt, Lambda (default) có thể tiết kiệm hơn.

**Giám sát mức sử dụng tài nguyên.** Theo dõi CloudWatch metric để hiểu mức sử dụng CPU và bộ nhớ. Điều chỉnh mức cấp bộ nhớ của function và việc chọn instance type dựa trên pattern sử dụng thực tế để tối ưu chi phí.

## 8. Giám sát và khả năng quan sát

**📘 Theo docs AWS**

**Giám sát metric của capacity provider.** Theo dõi các metric ở mức capacity provider, gồm CPUUtilization, MemoryUtilization, vCPUAvailable và MemoryAvailable, để xác minh có đủ tài nguyên cho workload.

**Giám sát metric của execution environment.** Theo dõi các metric ở mức execution environment, gồm ExecutionEnvironmentConcurrency và ExecutionEnvironmentConcurrencyLimit, để hiểu hành vi scaling và phát hiện khả năng bị throttle.

**Thiết lập CloudWatch alarm.** Tạo CloudWatch alarm cho các metric chính để chủ động phát hiện vấn đề:

- Mức sử dụng CPU hoặc bộ nhớ cao
- Capacity còn trống thấp
- Tiến gần giới hạn concurrency

## 9. Cân nhắc riêng theo ngôn ngữ

**📘 Theo docs AWS**

**Theo các best practice riêng của ngôn ngữ.** Mỗi ngôn ngữ lập trình xử lý multi-concurrency khác nhau. Xem lại các hướng dẫn riêng theo ngôn ngữ để có khuyến nghị chi tiết:

- **Java:** Dùng collection thread-safe, `AtomicInteger`, và `ThreadLocal` cho trạng thái riêng của request
- **Node.js:** Dùng InvokeStore cho mọi trạng thái riêng của request và tránh biến toàn cục
- **Python:** Dùng tên file riêng trong `/tmp` với request ID và cân nhắc việc cô lập bộ nhớ theo process
- **Rust:** Dùng `run_concurrent` thay vì `run`, với feature `concurrency-tokio` được bật. Handler phải là `Clone` + `Send`.

**Test thread safety và các vấn đề về concurrency.** Trước khi deploy lên production, hãy test kỹ function về thread safety, race condition và việc cô lập trạng thái đúng cách dưới tải đồng thời.

**💡 Giải thích thêm**

`ThreadLocal` trong Java có một cái bẫy: thread được dùng lại cho request sau, nên phải gọi `remove()` khi xong. Xem ví dụ chạy được ở trang [Troubleshooting](03-15-11-lambda-managed-instances-troubleshooting.md).

## 10. Các bước tiếp theo

**📘 Theo docs AWS**

- Tìm hiểu về [capacity provider cho Lambda Managed Instances](03-15-02-01-lambda-managed-instances-capacity-providers.md)
- Hiểu về [scaling cho Lambda Managed Instances](03-15-02-03-lambda-managed-instances-scaling.md)
- Xem lại các hướng dẫn riêng theo runtime cho [Java](03-15-05-01-lambda-managed-instances-java-runtime.md), [Node.js](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-nodejs-runtime.html) và [Python](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-python-runtime.html)
- Cấu hình [kết nối VPC cho capacity provider của bạn](03-15-06-lambda-managed-instances-networking.md)
- Giám sát Lambda Managed Instances bằng [CloudWatch metric](03-15-08-00-lambda-managed-instances-monitoring.md)
