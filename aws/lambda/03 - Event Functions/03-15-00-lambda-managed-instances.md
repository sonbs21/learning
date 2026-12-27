# Lambda Managed Instances

> Nguồn: **AWS Lambda Developer Guide — Lambda Managed Instances**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các khả năng chính](#1-các-khả-năng-chính)
2. [Khi nào dùng Lambda Managed Instances](#2-khi-nào-dùng-lambda-managed-instances)
3. [Cách hoạt động](#3-cách-hoạt-động)
4. [Mô hình concurrency](#4-mô-hình-concurrency)
5. [Tenancy và cô lập](#5-tenancy-và-cô-lập)
   - [5.1. Hiểu về managed instance](#51-hiểu-về-managed-instance)
6. [Giá](#6-giá)
7. [Lambda Managed Instances khác compute type Lambda (default) thế nào](#7-lambda-managed-instances-khác-compute-type-lambda-default-thế-nào)
8. [Bước tiếp theo](#8-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với Lambda Managed Instances, bạn có thể chạy Lambda Event Function trên các Amazon EC2 instance thế hệ hiện tại của mình, gồm các instance Graviton và instance tăng tốc GPU mới nhất, các instance tối ưu mạng và các lựa chọn compute chuyên biệt khác. Bạn không cần quản lý vòng đời instance, việc vá hệ điều hành và runtime ngôn ngữ, định tuyến, load balancing hay scaling policy. Với Lambda Managed Instances, bạn hưởng các lợi thế về giá của EC2, gồm EC2 Savings Plans và Reserved Instances. Lambda Managed Instances hiện chỉ hỗ trợ Lambda Event Function.

Để xem danh sách các instance type được hỗ trợ, vào trang [AWS Lambda Pricing](https://aws.amazon.com/lambda/pricing/#:~:text=EPU%20pricing%20applies.-,Management%20Fees,-Pricing%20Example%3A%20High) và chọn AWS Region của bạn.

**💡 Giải thích thêm**

Nói ngắn gọn: vẫn là Lambda (vẫn viết handler, publish phiên bản, dùng event source), nhưng code chạy trên EC2 instance nằm **trong account của bạn** thay vì trên hạ tầng dùng chung của Lambda.

## 1. Các khả năng chính

**📘 Theo docs AWS**

Lambda Managed Instances cung cấp các khả năng sau:

- **Chọn instance phù hợp** - Chọn [instance thích hợp](https://aws.amazon.com/lambda/pricing/#:~:text=EPU%20pricing%20applies.-,Management%20Fees,-Pricing%20Example%3A%20High) dựa trên yêu cầu về hiệu năng và chi phí, gồm quyền dùng các CPU và GPU mới nhất, tỷ lệ bộ nhớ-CPU cấu hình được và mạng băng thông cao.
- **Tự động cấp phát** - AWS tự động cấp phát các instance phù hợp và khởi động các execution environment của function.
- **Scaling động** - Instance scale động theo pattern traffic của function.
- **Trải nghiệm được quản lý toàn bộ** - AWS lo việc quản lý hạ tầng, scaling, vá lỗi và định tuyến, với cùng các tích hợp event source phong phú mà bạn đã quen.

## 2. Khi nào dùng Lambda Managed Instances

**📘 Theo docs AWS**

Hãy cân nhắc Lambda Managed Instances cho các use case sau:

- **Workload khối lượng lớn, dễ dự đoán** - Lý tưởng cho các workload ổn định, không có đợt tăng traffic bất ngờ. Mặc định, Lambda Managed Instances scale để xử lý traffic tăng gấp đôi trong vòng năm phút.
- **Ứng dụng đòi hỏi hiệu năng cao** - Dùng được các CPU và GPU mới nhất, nhiều tỷ lệ bộ nhớ-CPU và thông lượng mạng cao
- **Yêu cầu pháp quy** - Nhu cầu quản trị chi tiết với quyền kiểm soát VPC và vị trí đặt instance
- **Nhiều loại ứng dụng** - Ứng dụng hướng sự kiện, xử lý media/dữ liệu, ứng dụng web và các workload cũ đang chuyển sang serverless

## 3. Cách hoạt động

**📘 Theo docs AWS**

Lambda Managed Instances dùng capacity provider làm nền tảng để chạy function của bạn:

1. **Tạo một capacity provider** - Định nghĩa nơi function của bạn chạy bằng cách chỉ định cấu hình VPC và, tùy chọn, yêu cầu về instance và cấu hình scaling
2. **Tạo function** - Tạo Lambda function như bình thường và gắn chúng vào một capacity provider
3. **Publish một phiên bản function** - Các phiên bản function trở nên active trên các instance của capacity provider sau khi được publish

Khi bạn publish một phiên bản function có capacity provider, Lambda khởi chạy các Managed Instance trong account của bạn. Mặc định, Lambda khởi chạy ba instance để chống chịu lỗi AZ và khởi động ba execution environment trước khi đánh dấu phiên bản function là ACTIVE. Nếu bạn gắn một function vào một capacity provider sẵn có đang chạy các function khác, Lambda có thể không khởi chạy instance mới nếu các instance hiện có còn đủ capacity cho các execution environment của function mới.

## 4. Mô hình concurrency

**📘 Theo docs AWS**

Lambda Managed Instances hỗ trợ multi-concurrent invocation, trong đó một execution environment có thể xử lý nhiều invocation cùng lúc. Điều này khác với compute type Lambda (default), vốn có mô hình single concurrency, trong đó một execution environment chỉ chạy được tối đa một invocation tại một thời điểm. Multi-concurrency tận dụng tốt hơn các EC2 instance bên dưới và đặc biệt có lợi cho các ứng dụng nặng về IO như web service hoặc batch job. Thay đổi này trong mô hình thực thi có nghĩa là thread safety, quản lý trạng thái và cô lập context phải được xử lý khác nhau tùy theo runtime.

**💡 Giải thích thêm**

Với Java, đây là thay đổi quan trọng nhất: nhiều thread cùng gọi `handleRequest` trên **cùng một** đối tượng handler. Các field dùng chung (`static` hoặc field của handler) mà bị sửa trong lúc xử lý request sẽ gây lỗi. Xem chi tiết ở trang [Java runtime](03-15-05-01-lambda-managed-instances-java-runtime.md).

## 5. Tenancy và cô lập

**📘 Theo docs AWS**

Compute type Lambda (default) là multi-tenant, dùng công nghệ Firecracker MicroVM để cô lập các execution environment chạy trên các fleet Lambda dùng chung. Lambda Managed Instances chạy trong account của bạn, cung cấp phần cứng EC2 mới nhất và các lựa chọn về giá. Managed Instances dùng container chạy trên EC2 Nitro instance để cô lập, thay vì Firecracker. Capacity provider đóng vai trò ranh giới bảo mật cho các Lambda function. Function thực thi trong container bên trong instance.

### 5.1. Hiểu về managed instance

**📘 Theo docs AWS**

Các function Lambda Managed Instances chạy trên [EC2 managed instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/amazon-ec2-managed-instances.html) trong account của bạn. Các instance này do Lambda quản lý toàn bộ, nghĩa là quyền của bạn trên chúng bị hạn chế so với EC2 instance tiêu chuẩn. Bạn có thể nhận ra Lambda Managed Instances trong account của mình bằng:

- Sự có mặt của field `Operator` trong output của EC2 `DescribeInstances`
- Tag `aws:lambda:capacity-provider` trên instance

Bạn không thể thực hiện trực tiếp các thao tác EC2 tiêu chuẩn trên các instance này, như terminate chúng thủ công. Để hủy các managed instance, hãy xóa capacity provider tương ứng. Lambda sau đó terminate các instance như một phần của quá trình xóa capacity provider.

Mặc định, managed instance bị ẩn khỏi giao diện EC2 console và các thao tác API liệt kê. Bạn có thể điều chỉnh việc hiển thị bằng [managed resource visibility setting](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/amazon-ec2-managed-instances.html#managed-resource-visibility-settings). Các managed instance vẫn hoạt động đầy đủ và vẫn bị tính phí trong AWS account của bạn.

**💡 Giải thích thêm**

Vì instance bị ẩn mặc định nhưng **vẫn tính tiền**, đừng dựa vào EC2 console để kết luận là không còn gì đang chạy. Hãy kiểm tra danh sách capacity provider.

## 6. Giá

**📘 Theo docs AWS**

Lambda Managed Instances dùng cách tính giá theo EC2, cộng thêm phí quản lý 15% trên chi phí EC2 instance. Mô hình giá này hỗ trợ EC2 Savings Plans, Reserved Instances và mọi giảm giá khác áp dụng cho mức sử dụng EC2 của bạn. Xem trang giá để biết thêm chi tiết: [https://aws.amazon.com/lambda/pricing/](https://aws.amazon.com/lambda/pricing/)

Để so sánh chi phí chạy function trên Lambda default, Lambda Managed Instances và Amazon EC2 tự quản lý, dùng [Lambda Managed Instances pricing calculator](https://aws-samples.github.io/sample-aws-lambda-managed-instances/).

**Quan trọng:** Các giảm giá EC2 chỉ áp dụng cho phần compute EC2 bên dưới, không áp dụng cho phí quản lý.

## 7. Lambda Managed Instances khác compute type Lambda (default) thế nào

**📘 Theo docs AWS**

Lambda Managed Instances thay đổi cách Lambda xử lý request so với Lambda (default).

**Các khác biệt chính:**

|  | Lambda (default) | Lambda Managed Instances |
| --- | --- | --- |
| Mô hình concurrency | Mô hình single concurrency, một execution environment hỗ trợ tối đa một invocation tại một thời điểm | Multi-concurrent invocation, một execution environment xử lý được nhiều invocation đồng thời, tăng thông lượng, đặc biệt với các ứng dụng nặng về IO |
| Tenancy và cô lập | Multi-tenant, dùng công nghệ Firecracker MicroVM để cô lập các execution environment chạy trên các fleet Lambda dùng chung | Chạy trong account của bạn, dùng EC2 Nitro để cô lập. Capacity provider đóng vai trò ranh giới bảo mật, function thực thi trong container bên trong instance |
| Mô hình giá | Tính theo thời lượng của từng request | Tính theo instance với các mô hình giá EC2, gồm On-Demand và Reserved Instances, cùng các lựa chọn tiết kiệm như Compute Savings Plans |
| Hành vi scaling | Scale khi không có execution environment rảnh để xử lý invocation đến (cold start). Scale về 0 khi không có traffic | Scale bất đồng bộ dựa trên mức sử dụng CPU và độ bão hòa multi-concurrency. Khi không có traffic, scale về số execution environment tối thiểu mà bạn cấu hình. |
| Phù hợp nhất với | Function có traffic theo đợt và chấp nhận được một ít thời gian cold start, hoặc ứng dụng không có tải liên tục, hưởng lợi từ scale về 0 | Function có traffic khối lượng lớn, dễ dự đoán, khi bạn muốn sự linh hoạt, các gói giá và lựa chọn phần cứng của EC2 |

## 8. Bước tiếp theo

**📘 Theo docs AWS**

- Tìm hiểu về [các khái niệm cốt lõi của Lambda Managed Instances](03-15-02-00-lambda-managed-instances-core-concepts.md)
- [Bắt đầu với Lambda Managed Instances](03-15-01-lambda-managed-instances-getting-started.md)
- Tìm các ứng viên tối ưu chi phí bằng [khuyến nghị của Trusted Advisor](03-15-03-lambda-managed-instances-trusted-advisor.md)
- Tìm hiểu về [capacity provider cho Lambda Managed Instances](03-15-02-01-lambda-managed-instances-capacity-providers.md)
- Hiểu về [scaling cho Lambda Managed Instances](03-15-02-03-lambda-managed-instances-scaling.md)
- Tìm hiểu về [deploy và cập nhật các function Lambda Managed Instances](03-15-04-lambda-managed-instances-deployments.md)
- Xem lại [các runtime được hỗ trợ](03-15-05-00-lambda-managed-instances-runtimes.md), gồm các runtime do khách hàng quản lý
- Xem lại các hướng dẫn riêng theo runtime cho [Java](03-15-05-01-lambda-managed-instances-java-runtime.md), [Node.js](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-nodejs-runtime.html) và [Python](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-python-runtime.html)
- Cấu hình [kết nối VPC cho capacity provider của bạn](03-15-06-lambda-managed-instances-networking.md)
- Hiểu về [bảo mật và quyền cho Lambda Managed Instances](03-15-02-04-lambda-managed-instances-security.md)
- Xem lại [các quota và giới hạn](03-15-09-lambda-managed-instances-quotas.md)
- [Xử lý sự cố Lambda Managed Instances](03-15-11-lambda-managed-instances-troubleshooting.md)
