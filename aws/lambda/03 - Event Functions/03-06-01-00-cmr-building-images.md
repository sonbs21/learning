# Building runtime images

> Nguồn: **AWS Lambda Developer Guide — Building runtime images**
> <https://docs.aws.amazon.com/lambda/latest/dg/cmr-building-images.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các cách build runtime image](#1-các-cách-build-runtime-image)
2. [Runtime image gồm những gì](#2-runtime-image-gồm-những-gì)
3. [Bố cục file system](#3-bố-cục-file-system)
4. [Lambda khởi động runtime như thế nào](#4-lambda-khởi-động-runtime-như-thế-nào)
5. [Thêm thư viện code và extension](#5-thêm-thư-viện-code-và-extension)
6. [Kiến trúc và tương thích tính năng](#6-kiến-trúc-và-tương-thích-tính-năng)
7. [Yêu cầu và best practice cho image](#7-yêu-cầu-và-best-practice-cho-image)
8. [Bước tiếp theo](#8-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Mỗi version của một customer-managed runtime tham chiếu tới một container image trong Amazon Elastic Container Registry (Amazon ECR) để định nghĩa nội dung file system của runtime. Image có mọi thứ Lambda cần để chạy code function bằng ngôn ngữ của bạn. Chủ đề này giải thích những gì nằm trong image, Lambda dùng nó thế nào, và cách tổ chức nó.

## 1. Các cách build runtime image

**📘 Theo docs AWS**

Bạn có thể build runtime image bằng một trong các cách sau:

- **Bắt đầu từ một Lambda base image** – Thêm các thành phần của bạn lên trên một image đã có sẵn hệ điều hành (OS), language runtime và runtime interface client (RIC). Mỗi language base image có cùng các thành phần như Lambda-managed runtime của ngôn ngữ đó. Xem thêm [Building a runtime image from a Lambda base image](03-06-01-01-cmr-base-images.md).
- **Build từ đầu với một Lambda runtime interface client** – Bắt đầu từ một base image không có language runtime. Sau đó thêm một language runtime và một trong các RIC mã nguồn mở của Lambda. Để xem danh sách các RIC này, xem [Open-source repositories](03-05-04-runtimes-open-source.md). Xem thêm [Building runtime images from scratch](03-06-01-02-cmr-images-from-scratch.md).
- **Hỗ trợ một ngôn ngữ mới với RIC của riêng bạn** – Bắt đầu từ một base image không có language runtime, và tự viết RIC cho một ngôn ngữ mà Lambda không hỗ trợ. RIC của bạn dùng Lambda runtime API để lấy event và gửi response. Xem thêm [Supporting a new programming language for AWS Lambda Event Functions](03-06-01-03-00-runtimes-custom.md) và [Using the Lambda runtime API](03-06-01-03-01-runtimes-api.md).

Với cách thứ hai và thứ ba, bạn có thể bắt đầu từ một Lambda [OS-only base image](https://gallery.ecr.aws/lambda/provided) như `public.ecr.aws/lambda/provided:al2023`, hoặc một base image do bạn chọn. Các Lambda OS-only base image được cập nhật thường xuyên với các bản vá bảo mật mới nhất. Xem thêm [OS-only runtimes](03-05-00-lambda-runtimes.md).

Bảng sau so sánh ba cách.

**So sánh các cách build runtime image**

| Cách | Công sức | Quyền kiểm soát | Việc vá | Trường hợp thường dùng |
| --- | --- | --- | --- | --- |
| Bắt đầu từ Lambda base image | Thấp. Lambda cung cấp OS, language runtime và RIC. | Bạn kiểm soát những gì bạn thêm. Lambda kiểm soát phần nền. | Lambda vá base image. Bạn build lại để nhận bản vá, và tự vá những gì bạn thêm. | Thêm thư viện, certificate hoặc extension của bạn vào một ngôn ngữ Lambda hỗ trợ. |
| Build từ đầu với một Lambda RIC | Trung bình. Bạn lắp ráp runtime từ base image, thêm language runtime và một trong các RIC mã nguồn mở của Lambda. | Bạn kiểm soát language runtime và việc chọn RIC. Base image (của Lambda hay nơi khác) kiểm soát các thư viện OS. | Bạn vá language runtime và thư viện OS, và giữ RIC luôn mới. Nếu dùng Lambda OS-only base image, build lại để nhận bản vá OS. | Dùng OS hoặc phiên bản ngôn ngữ khác, hoặc đáp ứng quy tắc bảo mật nghiêm ngặt. |
| Hỗ trợ ngôn ngữ mới với RIC của riêng bạn | Cao. Bạn lắp ráp runtime từ base image, thêm language runtime và RIC do chính bạn viết và bảo trì. | Bạn kiểm soát language runtime, RIC, và cách runtime giao tiếp với Lambda. Base image (của Lambda hay nơi khác) kiểm soát các thư viện OS. | Bạn vá language runtime, RIC và thư viện OS. Nếu dùng Lambda OS-only base image, build lại để nhận bản vá OS. | Chạy một ngôn ngữ hoặc framework mà Lambda không hỗ trợ. |

## 2. Runtime image gồm những gì

**📘 Theo docs AWS**

Runtime image chứa mọi thứ function cần để chạy, trừ code function và layer. Nó thường gồm:

- **Thư viện OS** – Các system library và package mà language runtime và code function cần.
- **Language runtime** – Interpreter hoặc virtual machine của ngôn ngữ, nếu ngôn ngữ cần. Ví dụ Node.js, Python hoặc Java.
- **Runtime interface client** – Code nạp function handler. Nó lấy event từ Lambda và gửi lại response.
- **Bootstrap** – File mà Lambda chạy để khởi động runtime. Đây là entrypoint của container image.
- **Package và certificate** – Các package thêm, và các certificate tin cậy mà code dùng cho kết nối bảo mật.
- **Thành phần dùng chung** – Những thứ bạn muốn mọi function đều có, như SDK, công cụ bảo mật và extension của riêng bạn.

Runtime image cũng cần các environment variable, như `PATH`. Các Lambda base image, gồm cả OS-only base image, đã đặt sẵn chúng. Lambda đặt các biến như `LAMBDA_TASK_ROOT` khi khởi động runtime. Nếu bạn dùng base image của riêng mình, xem [Setting environment variables in the runtime image](03-06-01-02-cmr-images-from-scratch.md).

> **Quan trọng**
>
> Đừng đặt secret trong runtime image. Code function có thể đọc mọi thứ trong image. Bất kỳ ai deploy hoặc gọi được một function dùng runtime đều có thể đọc toàn bộ nội dung runtime. Đừng đưa vào mật khẩu, key, token hoặc các thiết lập nhạy cảm.

> **Quan trọng**
>
> Hãy chọn cẩn thận các package đưa vào runtime image. Với mỗi package, kiểm tra những điều sau:
>
> - **Chính sách tương thích ngược** – Function dùng runtime tự động nhận [bản cập nhật runtime](03-06-04-cmr-deploy-updates.md). Các bản cập nhật sau này của mỗi package phải giữ tương thích ngược với code function hiện có. Hãy xét cả tương thích API lẫn tương thích ABI. Tương thích API là về các interface ở mức source mà code function gọi. Tương thích ABI là về các interface nhị phân, ví dụ cho native extension hoặc dependency đã biên dịch.
> - **Thời gian hỗ trợ** – Kiểm tra mỗi package được hỗ trợ bao lâu, hoặc chính sách hết vòng đời của package. Thời điểm một package hết hỗ trợ có thể quyết định khi nào bạn cần [deprecate runtime](03-06-08-cmr-lifecycle.md).

## 3. Bố cục file system

**📘 Theo docs AWS**

Lambda dùng một số thư mục cho code function, layer và lưu trữ tạm. Chỉ đặt các file runtime của bạn trong các thư mục runtime. Bảng sau mô tả từng thư mục.

**Các thư mục trong runtime image**

| Thư mục | Mục đích | Hướng dẫn cho runtime image |
| --- | --- | --- |
| /var/runtime | Code và thư viện của runtime. Trong Lambda base image, thư mục này có bootstrap. | Chúng tôi khuyến nghị đặt bootstrap ở đây. Nếu đặt bootstrap ở nơi khác, trỏ ENTRYPOINT của image tới đó. Chúng tôi cũng khuyến nghị đặt các thư viện code bạn thêm ở đây. Với runtime image build từ Lambda base image, hãy dùng vị trí thư viện mặc định của language runtime thay thế. Xem thêm [Adding your components](03-06-01-01-cmr-base-images.md). |
| /var/runtime-opt/extensions | Các extension ở cấp runtime do bạn quản lý với vai trò runtime publisher. | Đặt ở đây những extension mà mọi function đều cần. Xem thêm [mục 5](#5-thêm-thư-viện-code-và-extension). |
| /opt | Dành riêng cho layer của function. | Đừng đặt gì trong /opt. |
| /var/task | Dành riêng cho code function từ file nén .zip. | Bắt buộc. Tạo /var/task, nhưng để trống. Lambda mount code function vào đó. Xem thêm [mục 3.1](#31-các-đường-dẫn-bắt-buộc). |
| /tmp | Lưu trữ tạm có thể ghi, dành cho function. | Đừng đặt gì trong /tmp. |

Khi chạy, file system là read-only, trừ `/tmp`. Hành vi này giống như với các Lambda Event Function khác. Hãy đảm bảo runtime của bạn không ghi vào các thư mục khác.

### 3.1 Các đường dẫn bắt buộc

Mọi runtime image phải chứa các đường dẫn sau. Lambda mount đè lên các đường dẫn này khi tạo execution environment.

- `/etc/hosts` – Một file. File có thể rỗng. Lambda thêm các entry của nó. Nếu file rỗng, execution environment không có entry cho `localhost`. Chúng tôi khuyến nghị giữ file `/etc/hosts` mặc định của bản phân phối nền.
- `/etc/resolv.conf` – Một file. File có thể rỗng. Lambda cung cấp cấu hình DNS.
- `/var/task` – Một thư mục. Để trống thư mục này. Lambda mount code function vào đó.

Lambda base image có đủ cả ba đường dẫn. Nếu bạn build từ base image khác, như Alpine Linux, hãy đảm bảo image có chúng.

Một số base image không có `/etc/hosts` hoặc `/etc/resolv.conf` trong chính image. Docker chỉ thêm các file này khi container chạy. Vì vậy, file bạn tạo bằng chỉ thị `RUN` không được lưu lại trong image. Thay vào đó, dùng chỉ thị `COPY` để thêm từng file vào image. Các chỉ thị Dockerfile sau thêm các đường dẫn bắt buộc. Trong ví dụ này, `hosts` và `resolv.conf` là các file trong build context.

```dockerfile
COPY hosts /etc/hosts
COPY resolv.conf /etc/resolv.conf
RUN mkdir -p /var/task
```

## 4. Lambda khởi động runtime như thế nào

**📘 Theo docs AWS**

Mọi runtime image phải hoạt động đúng với cách Lambda khởi động runtime. Khi Lambda thiết lập execution environment cho một function, Lambda chạy file thực thi mà `ENTRYPOINT` của image chỉ định. Lambda truyền handler của function cho file thực thi đó làm tham số cuối cùng. Handler là thuộc tính `Handler` trong cấu hình function. Nếu image không đặt `ENTRYPOINT`, Lambda chạy `/var/runtime/bootstrap`. Lambda đặt code function trong `/var/task`. Hãy dùng dạng exec của `ENTRYPOINT`, tức một JSON array, để Lambda truyền được handler cho runtime.

> **Quan trọng**
>
> Customer-managed runtime không dùng `CMD` của image. Hành vi này khác với container image function. Khi bạn đóng gói function dưới dạng container image, bạn đặt handler trong image. Trong một Lambda base image, bạn đặt handler bằng `CMD`, và Docker truyền giá trị `CMD` cho `ENTRYPOINT`. Xem thêm [Create a Lambda Event Function using a container image](03-07-02-images-create.md).
>
> Khi build runtime image, đừng đưa handler vào `ENTRYPOINT` hoặc `CMD`. Function dùng runtime của bạn là function file nén .zip. Lambda cung cấp handler từ cấu hình function, làm tham số cuối cùng truyền cho `ENTRYPOINT`.

Lambda base image thiết lập sẵn việc khởi động runtime cho bạn. Xem thêm [How Lambda base images start the runtime](03-06-01-01-cmr-base-images.md). Nếu bạn build runtime image từ đầu, xem [The runtime startup contract](03-06-01-02-cmr-images-from-scratch.md).

Lambda base image cũng đặt sẵn các environment variable mà Lambda runtime cần. Nếu bạn build runtime image từ đầu, xem [Setting environment variables in the runtime image](03-06-01-02-cmr-images-from-scratch.md).

**💡 Giải thích thêm**

| | Container image function | Runtime image |
| --- | --- | --- |
| Có code function trong image | Có | Không, code nằm trong file .zip |
| Handler đặt ở đâu | `CMD` trong image | Cấu hình của function |
| Dùng cho | Một function | Nhiều function |

## 5. Thêm thư viện code và extension

**📘 Theo docs AWS**

Bạn có thể thêm thư viện và extension vào runtime. Khi đó mọi function dùng runtime đều có chúng. Ví dụ, bạn có thể thêm SDK của riêng mình hoặc một monitoring agent.

- **Thư viện code** – Chúng tôi khuyến nghị đặt thư viện code trong `/var/runtime`. Với runtime image build từ Lambda base image, hãy đặt chúng ở vị trí thư viện mặc định của language runtime, như `site-packages` của Python. Xem thêm [Adding your components](03-06-01-01-cmr-base-images.md). Hãy giải quyết xung đột với các thư viện của chính runtime khi bạn build image.
- **Extension** – Đặt các extension cấp runtime trong `/var/runtime-opt/extensions`. Lambda khởi động từng file trong thư mục này, giống như với `/opt/extensions`. Mỗi extension phải đăng ký với Lambda Extensions API. Xem thêm [Using the Lambda Extensions API to create extensions](03-17-03-runtimes-extensions-api.md).

Các extension trong `/opt/extensions` chạy cùng với extension của runtime. Function và layer có thể ghi đè extension trong runtime của bạn. Nếu `/opt/extensions` và `/var/runtime-opt/extensions` đều có file cùng tên, chỉ file trong `/opt/extensions` chạy, và Lambda ghi một cảnh báo vào log. Vì function có thể thay thế extension của runtime theo cách này, đừng dựa vào runtime extension để áp đặt một biện pháp kiểm soát mà function không được phép vượt qua.

Bạn không thể gắn Lambda layer vào runtime. Hãy thêm mọi thứ runtime cần vào image khi bạn build. Function developer vẫn có thể thêm layer vào function của họ. Xem thêm về layer tại [Managing Lambda Event Function dependencies with layers](03-16-00-chapter-layers.md).

## 6. Kiến trúc và tương thích tính năng

**📘 Theo docs AWS**

Một số tính năng runtime, như hỗ trợ kiến trúc `x86_64` và `arm64` hay Lambda Managed Instances, cần được runtime hỗ trợ. Lambda chặn function dùng những tính năng mà runtime của nó không hỗ trợ.

Lambda đọc các kiến trúc và tính năng được hỗ trợ của một runtime version từ container image của nó. Bạn không thể đặt chúng khi tạo runtime version.

Các kiến trúc và tính năng được phản chiếu từ runtime version sang mọi runtime alias tham chiếu version đó. Để tránh lỗi hồi quy cho function hiện có, bạn không thể cập nhật alias để tham chiếu một runtime version bỏ đi một kiến trúc hoặc tính năng. Xem thêm [Runtime version compatibility](03-06-02-01-cmr-versions.md) và [Alias compatibility](03-06-02-02-cmr-aliases.md).

Lambda theo dõi một số tính năng dưới dạng capability trên mỗi runtime version và alias, và kiểm tra chúng khi consumer tạo hoặc cập nhật function. Lambda xử lý các tính năng khác vào thời điểm khác, hoặc không xử lý. Bảng sau tóm tắt cách Lambda xử lý từng tính năng.

**Các tính năng của runtime và cách Lambda xử lý**

| Tính năng | Được theo dõi như capability? | Cách đặt | Ghi chú |
| --- | --- | --- | --- |
| Integration model | Có | Thêm một label vào image. | Tùy chọn. Khai báo cách runtime kết nối với Lambda. Nếu image không đặt label, Lambda dùng RuntimeAPI. Xem thêm [mục 6.2](#62-label-tương-thích-tính-năng). |
| Kiến trúc | Có | Xác định bởi các platform của image. | Function chỉ dùng được runtime nếu runtime hỗ trợ kiến trúc của function. Xem thêm [mục 6.1](#61-kiến-trúc). |
| Lambda Managed Instances | Có | Thêm một label vào image. | Khai báo function trên Lambda Managed Instances có dùng được runtime không. Nếu image không đặt label thành Supported, function trên Lambda Managed Instances không dùng được runtime. Xem thêm [Lambda Managed Instances](#lambda-managed-instances). |
| Response streaming | Không | Triển khai trong runtime. | Lambda không theo dõi hay áp đặt response streaming. Runtime hỗ trợ nó phải triển khai streaming response mode của Lambda runtime API. Xem thêm [Implementing response streaming in your runtime](03-06-01-03-00-runtimes-custom.md) và [Response streaming for Lambda Event Functions](03-07-17-00-configuration-response-streaming.md). |
| Durable functions | Không | Không cần thay đổi runtime. | Function cần SDK và cấu hình phù hợp. |
| SDK đóng gói sẵn | Không | Không cần thay đổi runtime. | Runtime có thể đóng gói một SDK. Hãy mô tả SDK đó trong mô tả của runtime hoặc alias. |

Lambda kiểm tra tính tương thích về kiến trúc và Lambda Managed Instances khi consumer tạo hoặc cập nhật function, hoặc đặt function về một runtime version cụ thể ở mode **Manual**.

Lambda cũng kiểm tra rằng một runtime version hỗ trợ ít nhất các capability của mọi alias trỏ tới version đó. Xem thêm [How Lambda checks alias compatibility](03-06-02-02-cmr-aliases.md).

### 6.1 Kiến trúc

Lambda xác định các kiến trúc mà runtime hỗ trợ từ các platform trong container image. Không có label cho kiến trúc. Bạn có thể build runtime image cho một kiến trúc, hoặc cho cả hai:

- **Image một kiến trúc** – Image cho `x86_64` hoặc `arm64`. Runtime version chỉ hỗ trợ kiến trúc đó.
- **Image đa kiến trúc** – Một image index (manifest list) có một image cho mỗi kiến trúc. Runtime version hỗ trợ cả hai kiến trúc.

Function chỉ dùng được runtime nếu runtime hỗ trợ kiến trúc của function. Khi function dùng một runtime version đa kiến trúc, Lambda chọn image khớp với kiến trúc của function. Để biết cách Lambda đọc kiến trúc từ image, xem [Supported architectures](03-06-02-01-cmr-versions.md). Để biết về kiến trúc của function, xem [Selecting and configuring an instruction set architecture for your Lambda function](03-07-06-foundation-arch.md).

Để build image đa kiến trúc, dùng lệnh **docker buildx build** và chỉ định cả hai platform:

```bash
docker buildx build \
  --platform linux/amd64,linux/arm64 \
  --tag 123456789012.dkr.ecr.us-east-1.amazonaws.com/companyphp8:v8.3.1 \
  --push .
```

Một runtime version đa kiến trúc phải hỗ trợ cùng các tính năng cho cả hai kiến trúc. Để cung cấp tính năng khác nhau cho từng kiến trúc, publish các version một kiến trúc và cho mỗi version một alias riêng trỏ tới, hoặc tạo các runtime riêng.

### 6.2 Label tương thích tính năng

Để khai báo runtime của bạn hỗ trợ tính năng nào, thêm chỉ thị Docker `LABEL` vào Dockerfile của image. Lambda đọc các label khi bạn publish một runtime version, và đặt capability của version từ chúng. Alias phản ánh capability của version mà nó trỏ tới. Xem thêm [Runtime version compatibility](03-06-02-01-cmr-versions.md) và [Alias compatibility](03-06-02-02-cmr-aliases.md).

Lưu ý những điều sau khi đặt label:

- Label được kế thừa từ base image. Lambda base image đặt sẵn label integration model và Lambda Managed Instances, nên image bạn build từ Lambda base image kế thừa chúng. Bạn có thể ghi đè một label kế thừa bằng chỉ thị `LABEL` của mình.
- Giá trị label không phân biệt hoa thường.
- Trong image đa kiến trúc, label được lưu trong image của từng kiến trúc, không lưu trong image index (manifest list). Vì vậy image cho cả `x86_64` và `arm64` phải có cùng label. Khi bạn build cả hai platform bằng một lệnh **docker buildx build**, như ở [mục 6.1](#61-kiến-trúc), cả hai image nhận cùng label từ cùng Dockerfile. Nếu bạn build riêng từng image rồi gộp thành image index, ví dụ bằng **docker buildx imagetools create**, hãy đảm bảo mỗi image có cùng label.

**Integration model**

Integration model khai báo cách runtime kết nối với Lambda. Giá trị duy nhất được hỗ trợ là `RuntimeAPI`, nghĩa là runtime dùng Lambda runtime API và có thể dùng với Lambda Event Function. Xem thêm [Using the Lambda runtime API](03-06-01-03-01-runtimes-api.md).

Nếu image không đặt label này, Lambda dùng `RuntimeAPI`. Với runtime mà Lambda Event Function dùng, bạn không cần đặt label. Để đặt tường minh, thêm chỉ thị `LABEL` sau:

```dockerfile
LABEL com.amazonaws.lambda.feature.integrationmodel="RuntimeAPI"
```

#### Lambda Managed Instances

Label này khai báo function trên [Lambda Managed Instances](03-15-00-lambda-managed-instances.md) có dùng được runtime không. Để hỗ trợ Lambda Managed Instances, runtime của bạn còn phải xử lý được nhiều invocation cùng lúc trong một execution environment. Xem thêm [Supporting a new programming language for AWS Lambda Event Functions](03-06-01-03-00-runtimes-custom.md).

Trước khi đặt label này, hãy đảm bảo runtime đáp ứng các yêu cầu trong [Supporting Lambda Managed Instances in your runtime](03-06-01-03-00-runtimes-custom.md). Function trên Lambda Managed Instances còn cần Lambda service principal có permission `ecr:DescribeImages` trên repository của bạn. Xem thêm [Grant Lambda access to your Amazon ECR repository](03-06-02-01-cmr-versions.md).

Đặt label thành một trong các giá trị sau:

- `Supported` – Function trên Lambda Managed Instances dùng được runtime.
- `NotSupported` – Function trên Lambda Managed Instances không dùng được runtime.

```dockerfile
LABEL com.amazonaws.lambda.feature.managedinstances="Supported"
```

Để hỗ trợ Lambda Managed Instances, đặt label thành `Supported`. Giá trị không phân biệt hoa thường, nên `supported` cũng được. Lambda coi mọi giá trị khác là `NotSupported`. Nếu image không đặt label này, runtime version không hỗ trợ Lambda Managed Instances. Function trên Lambda Managed Instances không dùng được runtime version đó.

#### Ví dụ kết hợp

Dockerfile sau đặt label Lambda Managed Instances cho một runtime image build từ Lambda base image. Image không đặt label integration model, nên Lambda dùng `RuntimeAPI`.

```dockerfile
FROM public.ecr.aws/lambda/python:3.14

LABEL com.amazonaws.lambda.feature.managedinstances="Supported"
```

Bạn cũng có thể đặt nhiều label trong một chỉ thị `LABEL`. Ví dụ sau còn đặt integration model một cách tường minh:

```dockerfile
LABEL com.amazonaws.lambda.feature.integrationmodel="RuntimeAPI" \
      com.amazonaws.lambda.feature.managedinstances="Supported"
```

## 7. Yêu cầu và best practice cho image

**📘 Theo docs AWS**

Hãy làm theo các yêu cầu và best practice sau khi build và lưu trữ runtime image.

Nên làm:

- **Có đủ các đường dẫn bắt buộc** – Đảm bảo image có các file `/etc/hosts` và `/etc/resolv.conf` và thư mục `/var/task`. Lambda base image có sẵn chúng. Xem thêm [mục 3.1](#31-các-đường-dẫn-bắt-buộc).
- **Không vượt giới hạn kích thước** – Để biết kích thước tối đa của runtime image, xem [Customer-managed runtimes](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) trong [Lambda quotas](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md).
- **Giữ image nhỏ** – Chỉ đưa vào những gì function cần. Image nhỏ hơn giúp giảm thời gian cold start. Lambda cache các runtime image mà nhiều function dùng chung, nên tốc độ cải thiện khi dùng nhiều.
- **Lưu image trong cùng AWS Region** – Push image lên một Amazon ECR repository trong cùng Region với runtime. Repository có thể ở tài khoản AWS khác. Để dùng runtime ở Region khác, replicate image tới từng Region. Xem thêm [Deploying runtimes in multiple Regions](03-06-07-cmr-multi-region.md).
- **Giữ image chừng nào runtime version còn tồn tại** – Bạn phải giữ image trong Amazon ECR chừng nào còn runtime version nào dùng nó. Nếu bạn xóa image, các function dùng runtime version dựa trên image đó chuyển sang `Inactive`. Thay đổi này có thể mất tới 24 giờ. Các execution environment hiện có tiếp tục xử lý invocation, nhưng những invocation cần cold start sẽ thất bại. Xóa repository hoặc gỡ quyền truy cập image của Lambda có tác dụng tương tự. Các function tự động hồi phục sau khi bạn khôi phục image. Runtime version tham chiếu image bằng digest (`ResolvedUri`), nên image được khôi phục phải có digest giống hệt. Áp dụng giá lưu trữ Amazon ECR tiêu chuẩn. Xem thêm [Runtime versions](03-06-02-01-cmr-versions.md).
- **Dùng tag duy nhất hoặc digest** – Gán cho mỗi bản build một tag duy nhất, hoặc tham chiếu image bằng digest. Khi bạn tạo runtime version, Lambda phân giải tag thành digest. Gắn lại tag cho image sau đó không làm thay đổi runtime version.
- **Vá thường xuyên** – Bạn chịu trách nhiệm vá mọi phần của image. Hãy build lại thường xuyên để có các bản sửa bảo mật, và publish runtime version mới. Nếu dùng Lambda base image, build lại để nhận bản cập nhật của nó. Xem thêm [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).
- **Test image ở local** – Test runtime với các function mẫu trước khi publish runtime version.
- **Viết tài liệu cho runtime** – Cho runtime consumer biết định dạng handler, runtime gồm những gì, hỗ trợ những gì, và họ có thể dùng runtime alias nào.

Không nên làm:

- **Đừng đưa vào secret** – Đừng đặt mật khẩu, key, token hoặc thiết lập nhạy cảm khác trong runtime image, kể cả trong environment variable. Xem thêm [mục 2](#2-runtime-image-gồm-những-gì).
- **Đừng dùng các thư mục dành riêng** – Đừng đặt gì trong `/opt` hoặc `/var/task`. Lambda dùng các thư mục này cho layer và code function. Image vẫn phải có thư mục `/var/task`, nên hãy tạo nó nhưng để trống.
- **Đừng dựa vào việc gắn lại tag** – Chuyển tag sang image mới không làm thay đổi runtime version. Để cập nhật runtime, publish một runtime version mới và cập nhật runtime alias.
- **Đừng xóa image mà runtime version đang dùng** – Chỉ xóa image sau khi Lambda xóa vĩnh viễn mọi runtime version dùng image đó. Runtime version đã lên lịch xóa vẫn cần image, để bạn khôi phục được version. Xem thêm [Container images and charges](03-06-09-cmr-delete.md).

## 8. Bước tiếp theo

**📘 Theo docs AWS**

Để build runtime image, xem các chủ đề sau:

- Để bắt đầu từ Lambda base image, xem [Building a runtime image from a Lambda base image](03-06-01-01-cmr-base-images.md).
- Để build từ đầu với một Lambda runtime interface client, xem [Building runtime images from scratch](03-06-01-02-cmr-images-from-scratch.md).
- Để hỗ trợ một ngôn ngữ mới với runtime interface client của riêng bạn, xem [Supporting a new programming language for AWS Lambda Event Functions](03-06-01-03-00-runtimes-custom.md).

Sau khi build và push image, tiếp tục với các chủ đề sau:

- Để tạo runtime, xem [Creating a runtime](03-06-02-00-cmr-create.md).
- Để publish image thành runtime version, xem [Runtime versions](03-06-02-01-cmr-versions.md).
- Để xem tổng quan về customer-managed runtime, xem [Customer-managed runtimes](03-06-00-runtimes-customer-managed.md).
