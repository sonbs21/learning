# Building a runtime image from a Lambda base image

> Nguồn: **AWS Lambda Developer Guide — Building a runtime image from a Lambda base image**
> <https://docs.aws.amazon.com/lambda/latest/dg/cmr-base-images.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Về Lambda base image](#1-về-lambda-base-image)
2. [Lambda base image khởi động runtime như thế nào](#2-lambda-base-image-khởi-động-runtime-như-thế-nào)
3. [Thêm các thành phần của bạn](#3-thêm-các-thành-phần-của-bạn)
4. [Giữ runtime luôn được vá](#4-giữ-runtime-luôn-được-vá)
5. [Các Dockerfile ví dụ](#5-các-dockerfile-ví-dụ)
6. [Build và push runtime image](#6-build-và-push-runtime-image)
7. [(Tùy chọn) Test runtime image ở local](#7-tùy-chọn-test-runtime-image-ở-local)
8. [Bước tiếp theo](#8-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Cách nhanh nhất để build runtime image là bắt đầu từ một Lambda base image. Mỗi language base image đã có sẵn hệ điều hành, language runtime và Lambda runtime interface client (RIC). Bạn thêm các thành phần của mình, như SDK của tổ chức, một extension hoặc một certificate tin cậy. Sau đó bạn push runtime image lên Amazon Elastic Container Registry (Amazon ECR) và publish image thành một runtime version.

Chủ đề này cho thấy cách build runtime image từ một Lambda base image. Để biết các nguyên tắc áp dụng cho mọi runtime image, như bố cục file system và cách Lambda khởi động runtime, xem [Building runtime images](03-06-01-00-cmr-building-images.md).

## 1. Về Lambda base image

**📘 Theo docs AWS**

Lambda publish các base image trong [Amazon ECR Public Gallery](https://gallery.ecr.aws/lambda/). Mỗi image URI có định dạng `public.ecr.aws/lambda/runtime:version`. Bảng sau liệt kê các ví dụ.

**Ví dụ về Lambda base image**

| Base image | Nội dung |
| --- | --- |
| public.ecr.aws/lambda/python:3.14 | Amazon Linux 2023, Python 3.14 và Lambda RIC cho Python |
| public.ecr.aws/lambda/nodejs:24 | Amazon Linux 2023, Node.js 24 và Lambda RIC cho Node.js |
| public.ecr.aws/lambda/java:21 | Amazon Linux 2023, Java 21 và Lambda RIC cho Java |
| public.ecr.aws/lambda/dotnet:8 | Amazon Linux 2023, .NET 8 và Lambda RIC cho .NET |
| public.ecr.aws/lambda/ruby:3.4 | Amazon Linux 2023, Ruby 3.4 và Lambda RIC cho Ruby |
| public.ecr.aws/lambda/provided:al2023 | Chỉ có Amazon Linux 2023, không có language runtime hay RIC |

Mỗi language base image có cùng các thành phần như Lambda-managed runtime của ngôn ngữ đó. Để xem danh sách đầy đủ các base image, xem [Using an AWS base image for Lambda](03-07-02-images-create.md). OS-only base image (`provided:al2023`) chứa Amazon Linux 2023 nhưng không có language runtime. Bạn có thể dùng OS-only base image làm điểm khởi đầu để thêm language runtime của mình. Để biết thêm về OS-only base image, xem [Choosing a base image](03-06-01-02-cmr-images-from-scratch.md).

Lambda base image có cấu hình sau:

- `ENTRYPOINT` là `["/lambda-entrypoint.sh"]`.
- `CMD` không được đặt.
- `WORKDIR` là `/var/task`.

Giữ nguyên `ENTRYPOINT` của base image, trừ khi bạn có lý do cụ thể để đổi. Đừng đặt `CMD`, và đừng đặt function handler trong runtime image. Lambda truyền handler từ cấu hình function cho `/lambda-entrypoint.sh`. Xem thêm [mục 2](#2-lambda-base-image-khởi-động-runtime-như-thế-nào).

## 2. Lambda base image khởi động runtime như thế nào

**📘 Theo docs AWS**

Mọi runtime image phải tuân theo startup contract mô tả trong [How Lambda starts your runtime](03-06-01-00-cmr-building-images.md). Lambda base image triển khai sẵn startup contract này cho bạn.

Lambda base image đặt `ENTRYPOINT` thành `/lambda-entrypoint.sh` và không đặt `CMD`. Thư mục làm việc trong Lambda base image là `/var/task`. Lambda base image khởi động runtime theo thứ tự sau:

1. Lambda chạy `/lambda-entrypoint.sh` với handler là tham số duy nhất. Script thoát với lỗi nếu nhận số tham số khác.
2. Script đặt environment variable `_HANDLER` thành handler, rồi chạy `/var/runtime/bootstrap`.
3. Bootstrap khởi động language runtime, và language runtime chạy Lambda RIC.
4. RIC đọc `_HANDLER` để tìm code function và hàm handler.

Ví dụ, một Python function có thể có handler `lambda_function.lambda_handler`. Lambda chạy một lệnh tương tự như sau:

```bash
/lambda-entrypoint.sh lambda_function.lambda_handler
```

Script đặt `_HANDLER` thành `lambda_function.lambda_handler`, rồi khởi động `/var/runtime/bootstrap`. Trong lúc khởi tạo, RIC nạp module `lambda_function`, tức file `lambda_function.py` trong `/var/task`. Với mỗi invocation, RIC gọi hàm `lambda_handler`. Để biết thêm về định dạng handler của Python, xem [Define Lambda Event Function handler in Python](https://docs.aws.amazon.com/lambda/latest/dg/python-handler.html).

Khi bạn chạy image bên ngoài Lambda, ví dụ trên máy local, environment variable `AWS_LAMBDA_RUNTIME_API` không được đặt. Trong trường hợp này, `/lambda-entrypoint.sh` chạy `/var/runtime/bootstrap` dưới [runtime interface emulator](https://github.com/aws/aws-lambda-runtime-interface-emulator/) (RIE), `/usr/local/bin/aws-lambda-rie`. Bạn có thể dùng RIE để test runtime image ở local.

Vì Lambda base image không đặt `CMD`, runtime image bạn build trên Lambda base image không kế thừa handler nào.

Nếu bạn thay `ENTRYPOINT` trong runtime image build trên Lambda base image, `/lambda-entrypoint.sh` không còn chạy. Khi đó, Lambda không đặt environment variable `_HANDLER`. Chương trình của bạn phải đọc handler từ các tham số Lambda truyền vào, hoặc tự đặt `_HANDLER`.

**💡 Giải thích thêm**

```text
Lambda ──handler──▶ /lambda-entrypoint.sh ──đặt _HANDLER──▶ bootstrap ──▶ language runtime ──▶ RIC ──▶ handler của bạn
```

## 3. Thêm các thành phần của bạn

**📘 Theo docs AWS**

Thêm các thành phần của bạn lên trên base image trong Dockerfile. Mọi function dùng runtime đều có các thành phần này. Bảng sau cho biết nơi đặt từng loại thành phần.

**Nơi đặt các thành phần trong runtime image**

| Thành phần | Vị trí |
| --- | --- |
| Thư viện Python | Cài bằng pip install, không dùng tùy chọn --target. Trong base image Python 3.11 trở lên, pip cài package vào /var/lang/lib/python3.x/site-packages, cùng chỗ với các thư viện có sẵn trong runtime. Nhờ vậy pip báo mọi xung đột với thư viện có sẵn khi bạn build image. Xem thêm [Dependency search path in the base images](https://docs.aws.amazon.com/lambda/latest/dg/python-image.html#python-image-searchpath). |
| Thư viện Node.js | Đặt thư viện trong /var/runtime/node\_modules. Trong Lambda base image, /var/runtime/node\_modules nằm trên search path NODE\_PATH. Bản build Node.js của Lambda base image tìm trong NODE\_PATH cho cả CommonJS module và ES module (ESM). Node.js tiêu chuẩn chỉ tìm trong NODE\_PATH cho CommonJS module. Xem thêm [Dependency search path and runtime-included libraries](https://docs.aws.amazon.com/lambda/latest/dg/nodejs-package.html#nodejs-package-searchpath). |
| Thư viện của ngôn ngữ khác | Đặt thư viện trong /var/runtime, và đảm bảo search path của language runtime có vị trí thư viện đó. Xem thêm [Adding code libraries and extensions](03-06-01-00-cmr-building-images.md). |
| Extension | Copy file thực thi của extension vào /var/runtime-opt/extensions. Lambda khởi động từng file trong thư mục, nên chỉ đặt file thực thi của extension trong đó. Xem thêm [Adding code libraries and extensions](03-06-01-00-cmr-building-images.md). |
| Certificate | Thêm certificate vào trust store của hệ điều hành. Trên Amazon Linux 2023, copy certificate vào /etc/pki/ca-trust/source/anchors, rồi chạy update-ca-trust. |
| File cấu hình | Đặt file cấu hình trong bất kỳ thư mục nào trừ /opt, /var/task và /tmp. Ví dụ, dùng /etc hoặc /var/runtime. |

Code function có thể ghi đè các thư viện trong runtime. Language runtime tìm trong `/var/task` trước, nên một thư viện trong file nén .zip của function được ưu tiên hơn cùng thư viện đó trong runtime image. Layer của function cũng có thể thêm hoặc ghi đè thư viện và extension.

Một số thư viện không dùng trust store của hệ điều hành. Ví dụ, thư viện Python `requests` mặc định dùng certificate từ package `certifi`, và Node.js dùng một certificate store tích hợp sẵn trong Node.js. Hãy kiểm tra cách từng thư viện trong runtime tìm certificate.

Khi thêm thành phần, hãy theo các quy tắc sau:

- Đừng đặt gì trong `/opt`, `/var/task` hoặc `/tmp`. Lambda dùng các thư mục này cho layer, code function và lưu trữ tạm. Xem thêm [File system layout](03-06-01-00-cmr-building-images.md).
- Dùng đường dẫn tuyệt đối trong các chỉ thị `COPY` và `RUN`. Base image đặt `WORKDIR` thành `/var/task`, nên đường dẫn tương đối sẽ đặt file vào `/var/task`.
- Đừng thay language runtime, RIC hoặc `/var/runtime/bootstrap` của base image. Để thay các thành phần này, hãy build từ đầu. Xem thêm [Building runtime images from scratch](03-06-01-02-cmr-images-from-scratch.md).
- Đừng đặt secret trong runtime image. Code function có thể đọc mọi thứ trong runtime image. Xem thêm [What goes into a runtime image](03-06-01-00-cmr-building-images.md).

### 3.1 Chọn kiến trúc

Lambda base image có cho cả kiến trúc x86\_64 và arm64. Để chọn kiến trúc, dùng tùy chọn `--platform` khi build image:

- `--platform linux/amd64` build runtime image x86\_64.
- `--platform linux/arm64` build runtime image arm64.
- `--platform linux/amd64,linux/arm64` với **docker buildx** build runtime image đa kiến trúc, hỗ trợ cả hai kiến trúc.

Nếu bạn thêm file nhị phân, như một native extension, hãy thêm đúng file nhị phân cho từng kiến trúc. Xem thêm [Architectures](03-06-01-00-cmr-building-images.md).

### 3.2 Khai báo capability

Runtime image bạn build từ Lambda base image khai báo capability theo cùng cách như mọi runtime image khác. Ví dụ, để function trên Lambda Managed Instances dùng được runtime, thêm label Lambda Managed Instances vào image. Xem thêm [Lambda Managed Instances](03-06-01-00-cmr-building-images.md). Lambda base image đặt sẵn label integration model và Lambda Managed Instances, và image của bạn kế thừa chúng. Bạn có thể ghi đè một label bằng chỉ thị `LABEL` của mình.

## 4. Giữ runtime luôn được vá

**📘 Theo docs AWS**

Lambda thường xuyên cập nhật các base image với bản vá bảo mật. Tuy nhiên, Lambda không cập nhật runtime image hay runtime version của bạn. Để nhận bản vá, build lại runtime image từ base image đã cập nhật. Sau đó publish runtime image mới thành một runtime version mới, và cập nhật runtime alias. Bạn cũng phải vá các thành phần do bạn thêm vào. Xem thêm [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).

Chỉ thị `FROM` có thể tham chiếu base image theo ba cách. Bạn có thể dùng một mutable tag, một tag theo phiên bản cụ thể, hoặc một digest. Bảng sau so sánh ba lựa chọn.

**Các cách tham chiếu base image trong chỉ thị FROM**

| Lựa chọn | Ví dụ | Đánh đổi |
| --- | --- | --- |
| Mutable tag | FROM public.ecr.aws/lambda/python:3.14 | Lambda chuyển tag sang mỗi base image mới đã vá. Mỗi lần build lại tự động nhận các bản vá mới nhất. Bản build không tái lập được, vì hai lần build cùng một Dockerfile có thể tạo ra runtime image khác nhau. |
| Tag theo phiên bản cụ thể (bất biến) | FROM public.ecr.aws/lambda/python:3.14.2026.02.23.16 | Lambda publish một tag theo phiên bản cho mỗi bản phát hành base image. Tag không đổi, nên bản build tái lập được. Tag cũng dễ đọc hơn digest. Để nhận bản vá, cập nhật tag lên bản phát hành mới hơn. |
| Digest | FROM public.ecr.aws/lambda/python@sha256:digest | Digest không bao giờ đổi, nên bản build tái lập được. Digest khó đọc hơn tag. Để nhận bản vá, cập nhật digest. |

Tag theo phiên bản có định dạng `tag.YYYY.MM.DD.HH`, với hậu tố tùy chọn `-x86_64` hoặc `-arm64`. Ví dụ, `public.ecr.aws/lambda/python:3.14.2026.11.13.18`. Để tìm các tag của một base image, xem tab **Image tags** của image đó trong Amazon ECR Public Gallery. Ví dụ, xem [Python base image](https://gallery.ecr.aws/lambda/python).

Nếu dùng tag theo phiên bản hoặc digest, hãy tự động hóa việc cập nhật. Ví dụ, một job theo lịch hoặc công cụ cập nhật dependency có thể kiểm tra bản phát hành base image mới. Sau đó job hoặc công cụ đó có thể mở một change request để cập nhật tag hoặc digest trong Dockerfile.

Chúng tôi khuyến nghị build lại và publish runtime trong một pipeline tự động. Pipeline khiến việc vá thường xuyên trở nên khả thi, và test mọi bản cập nhật theo cùng một cách. Xem thêm [Building a runtime update pipeline](03-06-04-cmr-deploy-updates.md).

Lambda ngừng cập nhật một base image khi Lambda deprecate runtime tương ứng, nên base image đó không còn nhận bản vá bảo mật. Bạn có các lựa chọn sau:

- Đồng bộ [vòng đời deprecation](03-06-08-cmr-lifecycle.md) của bạn với base image mà bạn build trên đó. Đặt ngày deprecation của runtime, hoặc của alias, trùng với ngày deprecation của Lambda runtime tương ứng.
- Chuyển runtime sang base image của một Lambda runtime được hỗ trợ trước ngày deprecation.
- Tự đảm nhận việc vá base image.

Để biết thêm về chính sách deprecation của Lambda, xem [Runtime deprecation](03-05-02-runtime-support-policy.md).

## 5. Các Dockerfile ví dụ

**📘 Theo docs AWS**

Các ví dụ sau cho thấy Dockerfile của những runtime image bắt đầu từ Lambda base image.

### 5.1 Python 3.14 với SDK của tổ chức và một certificate

Dockerfile sau bắt đầu từ base image Python 3.14. Dockerfile cài SDK của tổ chức từ một file wheel, và thêm một certificate của certificate authority (CA) riêng vào trust store. Tùy chọn `--mount` cung cấp file wheel trong lúc build mà không copy nó vào runtime image.

```dockerfile
FROM public.ecr.aws/lambda/python:3.14

# Install the organization SDK into the runtime's site-packages directory.
RUN --mount=type=bind,source=wheels,target=/wheels \
    pip install --no-cache-dir /wheels/my_org_sdk-2.4.0-py3-none-any.whl

# Add the organization's private CA certificate to the trust store.
COPY certs/my-org-root-ca.pem /etc/pki/ca-trust/source/anchors/my-org-root-ca.pem
RUN update-ca-trust

# Don't set CMD. Lambda passes the handler from the function configuration.
```

Ví dụ cần các file sau trong build context:

- `wheels/my_org_sdk-2.4.0-py3-none-any.whl` – SDK của tổ chức
- `certs/my-org-root-ca.pem` – Certificate CA ở định dạng PEM

Tùy chọn `--mount` cần BuildKit, builder mặc định trong các phiên bản Docker hiện tại.

### 5.2 Node.js 24 với một extension

Dockerfile sau bắt đầu từ base image Node.js 24 và thêm một extension cấp runtime. Dockerfile dùng build argument `TARGETARCH` để copy file nhị phân của extension cho từng kiến trúc. Với cách này, bạn có thể build runtime image đa kiến trúc từ một Dockerfile.

```dockerfile
FROM public.ecr.aws/lambda/nodejs:24

# Docker sets TARGETARCH to amd64 or arm64 for each platform in the build.
ARG TARGETARCH

# Add the telemetry extension as a runtime-level extension.
COPY extensions/${TARGETARCH}/my-telemetry-extension /var/runtime-opt/extensions/my-telemetry-extension
RUN chmod 755 /var/runtime-opt/extensions/my-telemetry-extension

# Don't set CMD. Lambda passes the handler from the function configuration.
```

Ví dụ cần file nhị phân của extension ở `extensions/amd64/my-telemetry-extension` và `extensions/arm64/my-telemetry-extension`. Extension phải đăng ký với Lambda Extensions API. Xem thêm [Using the Lambda Extensions API to create extensions](03-17-03-runtimes-extensions-api.md).

**💡 Giải thích thêm**

Docs không có Dockerfile mẫu cho Java ở trang này. Khung chung vẫn giống: `FROM public.ecr.aws/lambda/java:21`, thêm certificate hoặc extension vào đúng vị trí trong bảng ở [mục 3](#3-thêm-các-thành-phần-của-bạn), và không đặt `CMD`. Thư viện Java thuộc dòng "Thư viện của ngôn ngữ khác".

## 6. Build và push runtime image

**📘 Theo docs AWS**

Build runtime image bằng Docker, và push runtime image lên Amazon ECR. Sau đó tạo một runtime version từ runtime image. Bạn build runtime image bằng công cụ Docker, nên Lambda console không có bước nào cho việc này.

Trước khi bắt đầu, đảm bảo bạn có:

- Docker với plugin **buildx**, hoặc một công cụ tương tự để build container image.
- AWS CLI.
- Dockerfile cho runtime image, như một trong các [Dockerfile ví dụ](#5-các-dockerfile-ví-dụ).
- Một Amazon ECR repository trong cùng AWS Region với runtime. Repository policy phải cho phép Lambda đọc image. Xem hướng dẫn tại [Grant Lambda access to your Amazon ECR repository](03-06-02-01-cmr-versions.md).
- Một runtime. Xem hướng dẫn tại [Creating a runtime](03-06-02-00-cmr-create.md).

Các ví dụ dùng tài khoản `123456789012`, Region `us-east-1`, và một Amazon ECR repository cùng runtime tên `companypython`. Mỗi bản build có một tag duy nhất dựa trên ngày, như `2026-10-08.1`.

**Để build và push runtime image (AWS CLI)**

1. Để xác thực Docker với Amazon ECR registry của bạn, chạy lệnh sau:

```bash
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin 123456789012.dkr.ecr.us-east-1.amazonaws.com
```

2. Trong thư mục chứa Dockerfile, chạy lệnh **docker buildx build**. Tùy chọn `--push` push runtime image lên Amazon ECR sau khi build.

   Để build runtime image một kiến trúc, chỉ định một platform:

```bash
docker buildx build \
  --platform linux/arm64 \
  --tag 123456789012.dkr.ecr.us-east-1.amazonaws.com/companypython:2026-10-08.1 \
  --push .
```

   Để build runtime image đa kiến trúc, chỉ định cả hai platform:

```bash
docker buildx build \
  --platform linux/amd64,linux/arm64 \
  --tag 123456789012.dkr.ecr.us-east-1.amazonaws.com/companypython:2026-10-08.1 \
  --push .
```

3. Để xác nhận Amazon ECR đã có runtime image, chạy lệnh **describe-images**:

```bash
aws ecr describe-images \
  --repository-name companypython \
  --image-ids imageTag=2026-10-08.1 \
  --region us-east-1
```

   Output cho thấy digest, các tag và thời điểm push của image.

Runtime image của bạn giờ đã sẵn sàng. Tiếp theo, [tạo một runtime version](03-06-02-01-cmr-versions.md) từ runtime image. Sau đó rollout runtime version mới tới các function. Xem thêm [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).

## 7. (Tùy chọn) Test runtime image ở local

**📘 Theo docs AWS**

Lambda base image có sẵn runtime interface emulator (RIE). Khi bạn chạy runtime image bên ngoài Lambda, `/lambda-entrypoint.sh` khởi động runtime dưới RIE. Bạn có thể dùng RIE để gọi một function mẫu với runtime image trước khi publish runtime version. Xem thêm [mục 2](#2-lambda-base-image-khởi-động-runtime-như-thế-nào).

**Để test runtime image ở local**

1. Trong một thư mục trống, tạo file tên `lambda_function.py` với code function mẫu. Ví dụ sau import SDK của tổ chức từ Dockerfile Python ví dụ:

```python
import my_org_sdk


def lambda_handler(event, context):
    return {"sdkVersion": my_org_sdk.__version__}
```

2. Từ cùng thư mục, chạy lệnh sau. Lệnh mount thư mục đó thành `/var/task` ở chế độ read-only, và truyền handler làm tham số lệnh.

```bash
docker run --rm --platform linux/arm64 -p 9000:8080 \
  -v "$PWD":/var/task:ro \
  123456789012.dkr.ecr.us-east-1.amazonaws.com/companypython:2026-10-08.1 \
  lambda_function.lambda_handler
```

   Giá trị `--platform` phải khớp với một kiến trúc trong runtime image. Để chạy image cho kiến trúc khác với máy tính của bạn, Docker phải hỗ trợ giả lập (emulation).

3. Từ một cửa sổ terminal mới, gọi function bằng **curl**:

```bash
curl "http://localhost:9000/2015-03-31/functions/function/invocations" -d '{}'
```

   Bạn sẽ thấy output tương tự như sau:

```json
{"sdkVersion": "2.4.0"}
```

4. Để dừng container, nhấn **Ctrl+C** trong cửa sổ terminal đang chạy container.

RIE chỉ khởi động các extension từ `/opt/extensions`. Để test một extension cấp runtime ở local, hãy copy thêm nó vào `/opt/extensions` trong một test image.

## 8. Bước tiếp theo

**📘 Theo docs AWS**

Sau khi push runtime image, tiếp tục với các chủ đề sau:

- Để tạo runtime, xem [Creating a runtime](03-06-02-00-cmr-create.md).
- Để publish runtime image thành runtime version, xem [Runtime versions](03-06-02-01-cmr-versions.md).
