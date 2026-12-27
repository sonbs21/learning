# Lambda Event Function runtimes

> Nguồn: **AWS Lambda Developer Guide — Lambda Event Function runtimes**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-runtimes.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các runtime được hỗ trợ](#1-các-runtime-được-hỗ-trợ)
2. [Các bản phát hành runtime mới](#2-các-bản-phát-hành-runtime-mới)
3. [OS-only runtime](#3-os-only-runtime)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Lambda Event Function (trước đây gọi là Lambda function) hỗ trợ nhiều ngôn ngữ thông qua *runtime*. Một runtime cung cấp môi trường cho một ngôn ngữ cụ thể. Nó chuyển invocation event, thông tin context và response giữa Lambda và function. Bạn có thể dùng các runtime do Lambda cung cấp, hoặc tự build runtime của mình dưới dạng [customer-managed runtime](03-06-00-runtimes-customer-managed.md). Để biết về các runtime mã nguồn mở, xem [Open-source repositories](03-05-04-runtimes-open-source.md). Để biết về các runtime mà Lambda Web Function dùng, xem [Lambda Web Function runtimes](../04%20-%20Web%20Functions/04-08-00-web-functions-runtimes.md).

Lambda không phân biệt runtime bạn chọn. Với function đơn giản, các ngôn ngữ thông dịch như Python và Node.js cho hiệu năng nhanh nhất. Với function có tính toán phức tạp hơn, các ngôn ngữ biên dịch như Java thường khởi tạo chậm hơn nhưng chạy nhanh trong Lambda handler. Việc chọn runtime cũng chịu ảnh hưởng từ sở thích của developer và mức độ quen thuộc với ngôn ngữ.

Mỗi bản phát hành major của ngôn ngữ lập trình có một runtime riêng, với một *runtime identifier* duy nhất, như `nodejs24.x` hoặc `python3.14`. Để cấu hình function dùng một major version mới của ngôn ngữ, bạn cần đổi runtime identifier. AWS Lambda không thể đảm bảo tương thích ngược giữa các major version. Vì vậy, bạn phải tự thực hiện thay đổi này.

Với [function được định nghĩa dưới dạng container image](03-07-02-images-create.md), bạn chọn runtime và bản phân phối Linux khi tạo container image. Để đổi runtime, bạn tạo một container image mới.

Khi dùng file nén .zip làm deployment package, bạn chọn runtime khi tạo function. Để đổi runtime, bạn có thể [cập nhật cấu hình của function](03-07-01-00-configuration-function-zip.md). Runtime đi kèm với một trong các bản phân phối Amazon Linux. Execution environment bên dưới cung cấp thêm các thư viện và [environment variable](03-07-08-00-configuration-envvars.md) mà bạn có thể truy cập từ code function.

Lambda gọi function trong một [execution environment](03-01-01-02-lambda-runtime-environment.md). Execution environment cung cấp một môi trường runtime an toàn và cô lập, quản lý các tài nguyên cần để chạy function. Lambda tái sử dụng execution environment từ một invocation trước nếu có, hoặc có thể tạo một execution environment mới.

Để dùng các ngôn ngữ biên dịch thành native binary, như [Go](https://docs.aws.amazon.com/lambda/latest/dg/lambda-golang.html) hoặc [Rust](https://docs.aws.amazon.com/lambda/latest/dg/lambda-rust.html), hãy dùng [OS-only runtime](#3-os-only-runtime). Để dùng ngôn ngữ hoặc phiên bản ngôn ngữ khác, hoặc để tùy chỉnh một runtime, chúng tôi khuyến nghị tạo một [customer-managed runtime](03-06-00-runtimes-customer-managed.md). Bạn cũng có thể đưa runtime vào deployment package của function hoặc vào một [layer](03-16-00-chapter-layers.md), dùng cùng OS-only runtime. Cách này gọi là [bring your own language (BYOL)](03-06-01-03-00-runtimes-custom.md). Trong cả hai trường hợp, runtime dùng [Runtime API](03-06-01-03-01-runtimes-api.md) của Lambda để lấy invocation event và gửi response.

**💡 Giải thích thêm**

| Bạn dùng | Chọn |
| --- | --- |
| Java, Python, Node.js, .NET, Ruby ở phiên bản Lambda hỗ trợ | Managed runtime của Lambda |
| Ngôn ngữ biên dịch ra native binary (Go, Rust...) | OS-only runtime |
| Ngôn ngữ hoặc phiên bản khác, hoặc cần tùy chỉnh runtime | Customer-managed runtime (khuyến nghị) hoặc BYOL |

## 1. Các runtime được hỗ trợ

**📘 Theo docs AWS**

Bảng sau liệt kê các Lambda runtime được hỗ trợ cho Event Function và ngày deprecation dự kiến. Sau khi một runtime bị deprecated, bạn vẫn có thể tạo và cập nhật function trong một khoảng thời gian giới hạn. Xem thêm [Runtime use after deprecation](03-05-02-runtime-support-policy.md). Bảng cung cấp các ngày deprecation dự báo hiện tại, dựa trên chính sách [Runtime deprecation](03-05-02-runtime-support-policy.md) của chúng tôi. Các ngày này được cung cấp để lập kế hoạch và có thể thay đổi.

> **Quan trọng**
>
> Amazon Linux 2 đã hết vòng đời theo lịch vào ngày 30/06/2026. Các Lambda runtime và container base image cho Java 8 (AL2), Java 11 (AL2), Java 17 (AL2), Python 3.10, Python 3.11 và provided.al2 sẽ tiếp tục nhận bản vá cho các vấn đề bảo mật Amazon Linux 2 ở mức [critical và một số mức important được chọn](https://alas.aws.amazon.com/faqs.html), cùng với các bản vá language runtime, cho tới các ngày deprecation ghi trong bảng sau và trong bảng [các runtime đã deprecated](03-05-02-runtime-support-policy.md).
>
> Chúng tôi khuyến nghị khách hàng nâng cấp lên runtime dựa trên Amazon Linux 2023 càng sớm càng tốt. Với khách hàng nâng cấp lên Java 21 hoặc Java 25, bạn có thể dùng [AWS Transform custom](https://docs.aws.amazon.com/transform/latest/userguide/custom.html) để hỗ trợ việc nâng cấp. Với khách hàng không thể nâng cấp phiên bản Java, chúng tôi cung cấp các runtime dựa trên Amazon Linux 2023 cho Java 8, Java 11 và Java 17, theo lịch deprecation của AL2023.

| Tên | Identifier | Hệ điều hành | Ngày deprecation | Chặn tạo function | Chặn cập nhật function |
| --- | --- | --- | --- | --- | --- |
| Node.js 26 | `nodejs26.x` | Amazon Linux 2023 | 30/04/2029 | 01/06/2029 | 01/07/2029 |
| Node.js 24 | `nodejs24.x` | Amazon Linux 2023 | 30/04/2028 | 01/06/2028 | 01/07/2028 |
| Node.js 22 | `nodejs22.x` | Amazon Linux 2023 | 30/05/2027 | 29/07/2027 | 31/08/2027 |
| Python 3.15 | `python3.15` | Amazon Linux 2023 | 30/06/2029 | 31/07/2029 | 31/08/2029 |
| Python 3.14 | `python3.14` | Amazon Linux 2023 | 30/06/2029 | 31/07/2029 | 31/08/2029 |
| Python 3.13 | `python3.13` | Amazon Linux 2023 | 30/06/2029 | 31/07/2029 | 31/08/2029 |
| Python 3.12 | `python3.12` | Amazon Linux 2023 | 31/10/2028 | 30/11/2028 | 10/01/2029 |
| Python 3.11 | `python3.11` | Amazon Linux 2 | 30/06/2027 | 29/07/2027 | 31/08/2027 |
| Java 25 | `java25` | Amazon Linux 2023 | 30/06/2029 | 31/07/2029 | 31/08/2029 |
| Java 21 | `java21` | Amazon Linux 2023 | 30/06/2029 | 31/07/2029 | 31/08/2029 |
| Java 17 | `java17.al2023` | Amazon Linux 2023 | 30/06/2029 | 31/07/2029 | 31/08/2029 |
| Java 11 | `java11.al2023` | Amazon Linux 2023 | 30/06/2029 | 31/07/2029 | 31/08/2029 |
| Java 8 | `java8.al2023` | Amazon Linux 2023 | 30/06/2029 | 31/07/2029 | 31/08/2029 |
| Java 17 | `java17` | Amazon Linux 2 | 30/06/2027 | 29/07/2027 | 31/08/2027 |
| Java 11 | `java11` | Amazon Linux 2 | 30/06/2027 | 29/07/2027 | 31/08/2027 |
| Java 8 | `java8.al2` | Amazon Linux 2 | 30/06/2027 | 29/07/2027 | 31/08/2027 |
| .NET 10 | `dotnet10` | Amazon Linux 2023 | 14/11/2028 | 14/12/2028 | 15/01/2029 |
| Ruby 4.0 | `ruby4.0` | Amazon Linux 2023 | 31/03/2029 | 30/04/2029 | 31/05/2029 |
| Ruby 3.4 | `ruby3.4` | Amazon Linux 2023 | 31/03/2028 | 30/04/2028 | 31/05/2028 |
| Ruby 3.3 | `ruby3.3` | Amazon Linux 2023 | 31/03/2027 | 29/07/2027 | 31/08/2027 |
| OS-only Runtime | `provided.al2023` | Amazon Linux 2023 | 30/06/2029 | 31/07/2029 | 31/08/2029 |

> **Lưu ý**
>
> Với các AWS Region mới, Lambda không hỗ trợ những runtime sẽ bị deprecated trong vòng 6 tháng tới.

Lambda giữ cho các managed runtime và container base image tương ứng luôn cập nhật với các bản vá và hỗ trợ cho các bản phát hành minor version. Xem thêm [Understanding how Lambda manages runtime updates](03-05-01-00-runtimes-update.md).

Để tương tác với các dịch vụ và tài nguyên AWS khác từ function, bạn có thể dùng một trong các AWS SDK. Các runtime Node.js, Python và Ruby có kèm một phiên bản AWS SDK. Tuy nhiên, chúng tôi khuyến nghị bạn luôn đưa các SDK module mà code dùng, cùng mọi dependency, vào deployment package của function hoặc vào một [Lambda layer](03-16-00-chapter-layers.md). Cách này cho bạn toàn quyền kiểm soát dependency. Nó cũng tối đa hóa [tương thích ngược](03-05-01-00-runtimes-update.md) trong các lần cập nhật runtime tự động.

Chúng tôi khuyến nghị chỉ dùng phiên bản SDK có sẵn trong runtime khi bạn không thể đưa thêm package vào bản deploy. Ví dụ, khi bạn tạo function bằng code editor của Lambda console, hoặc dùng code function inline trong CloudFormation template.

Lambda định kỳ cập nhật phiên bản AWS SDK có trong các runtime Node.js, Python và Ruby. Để xác định phiên bản AWS SDK có trong runtime bạn đang dùng, xem các phần sau:

- [Runtime-included SDK versions (Node.js)](https://docs.aws.amazon.com/lambda/latest/dg/lambda-nodejs.html#nodejs-sdk-included)
- [Runtime-included SDK versions (Python)](https://docs.aws.amazon.com/lambda/latest/dg/lambda-python.html#python-sdk-included)
- [Runtime-included SDK versions (Ruby)](https://docs.aws.amazon.com/lambda/latest/dg/lambda-ruby.html#ruby-sdk-included)

Lambda tiếp tục hỗ trợ ngôn ngữ Go sau khi runtime Go 1.x bị deprecated. Hãy dùng một [OS-only runtime](#3-os-only-runtime), như `provided.al2023`. Xem thêm [Building Lambda Event Functions with Go](https://docs.aws.amazon.com/lambda/latest/dg/lambda-golang.html) và [Migrating AWS Lambda functions from the Go1.x runtime to the custom runtime on Amazon Linux 2](https://aws.amazon.com/blogs/compute/migrating-aws-lambda-functions-from-the-go1-x-runtime-to-the-custom-runtime-on-amazon-linux-2/) trên *AWS Compute Blog*.

Mọi Lambda runtime được hỗ trợ đều hỗ trợ cả hai kiến trúc x86\_64 và arm64. Với customer-managed runtime, runtime publisher chọn các kiến trúc được hỗ trợ.

**💡 Giải thích thêm**

- Danh sách runtime có kèm sẵn AWS SDK **không có Java**. Với Java, bạn phải tự khai báo AWS SDK trong dependency.
- Java 8, 11 và 17 mỗi phiên bản có hai runtime. Identifier có đuôi `.al2023` được hỗ trợ tới 30/06/2029. Bản Amazon Linux 2 (`java17`, `java11`, `java8.al2`) chỉ tới 30/06/2027.

## 2. Các bản phát hành runtime mới

**📘 Theo docs AWS**

Lambda chỉ cung cấp managed runtime cho phiên bản ngôn ngữ mới khi bản phát hành bước vào giai đoạn long-term support (LTS) trong chu kỳ phát hành của ngôn ngữ. Ví dụ, với [chu kỳ phát hành Node.js](https://nodejs.org/en/about/previous-releases), đó là khi bản phát hành bước vào giai đoạn Active LTS.

Trước khi tới giai đoạn long-term support, bản phát hành vẫn đang được phát triển và vẫn có thể có breaking change. Lambda mặc định tự động áp dụng bản cập nhật runtime, nên breaking change ở một runtime version có thể khiến function ngừng hoạt động như mong đợi.

Lambda không cung cấp managed runtime cho các phiên bản ngôn ngữ không có kế hoạch phát hành LTS.

Để dùng một phiên bản ngôn ngữ trước khi Lambda cung cấp managed runtime cho nó, hoặc một phiên bản mà Lambda không có kế hoạch hỗ trợ, bạn có thể tạo một [customer-managed runtime](03-06-00-runtimes-customer-managed.md).

Danh sách sau cho biết tháng ra mắt dự kiến của các Lambda runtime sắp tới. Các ngày này chỉ mang tính tham khảo và có thể thay đổi.

- **Ruby 4.1** - Tháng 3/2027
- **Java 29** - Tháng 10/2027
- **Node.js 27** - Tháng 11/2027
- **Python 3.16** - Tháng 11/2027
- **.NET 12** - Tháng 12/2027

Để biết cách Lambda deprecate runtime và danh sách các runtime đã deprecated, xem [Runtime deprecation](03-05-02-runtime-support-policy.md).

**💡 Giải thích thêm**

Danh sách sắp ra mắt nhảy từ Java 25 (đang có) thẳng tới Java 29, khớp với quy tắc ở trên: Lambda chỉ làm managed runtime cho bản LTS.

## 3. OS-only runtime

**📘 Theo docs AWS**

Lambda cung cấp [managed runtime](#1-các-runtime-được-hỗ-trợ) cho Java, Python, Node.js, .NET và Ruby. OS-only runtime (họ runtime `provided`) có hệ điều hành nhưng không có language runtime. Lambda vá hệ điều hành trong OS-only runtime theo cùng cách như với các managed runtime khác.

### 3.1 Dùng OS-only runtime cho ngôn ngữ biên dịch

Các ngôn ngữ như Go, Rust, Swift và C++ được biên dịch ahead of time (AOT) thành native executable binary, không cần language runtime riêng. Các ngôn ngữ này chỉ cần một môi trường hệ điều hành để binary chạy được. Bạn cũng có thể dùng OS-only runtime để deploy binary được biên dịch bằng .NET Native AOT và Java GraalVM Native Image.

Bạn phải đưa runtime interface client vào binary. Runtime interface client gọi [Lambda runtime API](03-06-01-03-01-runtimes-api.md) để lấy các function invocation, rồi gọi function handler của bạn. Lambda cung cấp runtime interface client cho [Rust](https://docs.aws.amazon.com/lambda/latest/dg/lambda-rust.html), [Go](https://docs.aws.amazon.com/lambda/latest/dg/golang-package.html#golang-package-mac-linux), [.NET Native AOT](https://docs.aws.amazon.com/lambda/latest/dg/dotnet-native-aot.html), [Swift](https://github.com/awslabs/swift-aws-lambda-runtime) (thử nghiệm) và [C++](https://github.com/awslabs/aws-lambda-cpp) (thử nghiệm).

Bạn phải biên dịch binary cho môi trường Linux và cho đúng kiến trúc tập lệnh mà bạn định dùng cho function (x86\_64 hoặc arm64).

### 3.2 Tùy chỉnh hoặc thêm một language runtime

Để dùng ngôn ngữ hoặc phiên bản ngôn ngữ mà Lambda không cung cấp managed runtime, hoặc để thêm các thành phần dùng chung vào runtime, chúng tôi khuyến nghị tạo một [customer-managed runtime](03-06-00-runtimes-customer-managed.md). Customer-managed runtime có các lợi ích sau:

- **Quản lý runtime tập trung** – Bạn quản lý runtime như một tài nguyên riêng, độc lập với các function dùng nó. Bạn kiểm soát nội dung, việc vá và vòng đời của runtime, gồm cả deprecation.
- **Cập nhật trên quy mô lớn** – Bạn rollout bản cập nhật runtime bằng cách cập nhật một runtime alias. Các function dùng alias đó nhận bản cập nhật ở lần cold start tiếp theo, bạn không cần deploy lại từng function.

Bạn có thể build customer-managed runtime từ một Lambda base image hoặc OS-only base image, hoặc với một runtime bên thứ ba. Xem thêm [Comparing customer-managed runtimes to other deployment models](03-06-00-runtimes-customer-managed.md) và [Building runtime images](03-06-01-00-cmr-building-images.md).

Bạn cũng có thể đưa language runtime vào deployment package của function hoặc vào một [layer](03-16-00-chapter-layers.md), và dùng nó với OS-only runtime. Cách này gọi là bring your own language (BYOL). Với BYOL, bạn cập nhật runtime riêng trong từng function, nên đây có thể là lựa chọn tốt khi bạn chỉ có ít function. Các runtime bên thứ ba như [Bref](https://bref.sh/) cho PHP dùng cách này. Xem thêm [Supporting a new programming language for AWS Lambda Event Functions](03-06-01-03-00-runtimes-custom.md).

### 3.3 Các OS-only runtime được hỗ trợ

Lambda hỗ trợ các OS-only runtime sau:

| Tên | Identifier | Hệ điều hành | Ngày deprecation | Chặn tạo function | Chặn cập nhật function |
| --- | --- | --- | --- | --- | --- |
| OS-only Runtime | `provided.al2023` | Amazon Linux 2023 | 30/06/2029 | 31/07/2029 | 31/08/2029 |

Runtime Amazon Linux 2023 (`provided.al2023`) có một số ưu điểm so với Amazon Linux 2, gồm kích thước deploy nhỏ hơn và phiên bản mới hơn của các thư viện như `glibc`.

Runtime `provided.al2023` dùng `dnf` làm package manager thay cho `yum`, vốn là package manager mặc định trong Amazon Linux 2. Để biết thêm về khác biệt giữa `provided.al2023` và `provided.al2`, xem [Introducing the Amazon Linux 2023 runtime for AWS Lambda](https://aws.amazon.com/blogs/compute/introducing-the-amazon-linux-2023-runtime-for-aws-lambda/) trên AWS Compute Blog.
