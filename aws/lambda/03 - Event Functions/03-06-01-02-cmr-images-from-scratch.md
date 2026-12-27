# Building runtime images from scratch

> Nguồn: **AWS Lambda Developer Guide — Building runtime images from scratch**
> <https://docs.aws.amazon.com/lambda/latest/dg/cmr-images-from-scratch.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Chọn base image](#1-chọn-base-image)
2. [Runtime startup contract](#2-runtime-startup-contract)
3. [Thêm language runtime](#3-thêm-language-runtime)
4. [Thêm Lambda runtime interface client](#4-thêm-lambda-runtime-interface-client)
5. [Đặt environment variable trong runtime image](#5-đặt-environment-variable-trong-runtime-image)
6. [Khai báo capability](#6-khai-báo-capability)
7. [Ví dụ: Python runtime từ OS-only base image](#7-ví-dụ-python-runtime-từ-os-only-base-image)
8. [Build và push runtime image](#8-build-và-push-runtime-image)
9. [(Tùy chọn) Test runtime image ở local](#9-tùy-chọn-test-runtime-image-ở-local)
10. [Giữ runtime luôn được vá](#10-giữ-runtime-luôn-được-vá)
11. [Bước tiếp theo](#11-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để build runtime image từ đầu, bạn bắt đầu từ một base image không có language runtime. Sau đó bạn thêm language runtime, một trong các Lambda runtime interface client (RIC) mã nguồn mở, và một bootstrap để khởi động runtime. Bạn push runtime image lên Amazon Elastic Container Registry (Amazon ECR), rồi publish runtime image thành một runtime version.

Hãy build runtime image từ đầu trong các trường hợp sau:

- Bạn cần một phiên bản hoặc bản phân phối ngôn ngữ mà không Lambda base image nào có. Ví dụ, bạn cần một minor version khác, hoặc bản build với tùy chọn biên dịch khác.
- Bạn cần một hệ điều hành (OS) khác Amazon Linux 2023.
- Bạn cần kiểm soát chặt chẽ mọi thành phần trong runtime image, ví dụ để đáp ứng quy tắc bảo mật hoặc tuân thủ.

Khi build từ đầu, bạn sở hữu nhiều phần của runtime image hơn so với khi bắt đầu từ Lambda base image. Bạn chọn, cài và vá language runtime cùng RIC. Nếu dùng base image của riêng mình, bạn cũng sở hữu và vá các thư viện OS. Nếu bạn chỉ cần thêm thư viện, extension hoặc certificate vào một ngôn ngữ Lambda hỗ trợ, hãy bắt đầu từ Lambda base image. Xem thêm [Building a runtime image from a Lambda base image](03-06-01-01-cmr-base-images.md).

Để hỗ trợ một ngôn ngữ chưa có Lambda RIC, bạn tự viết RIC. Xem thêm [Supporting a new programming language for AWS Lambda Event Functions](03-06-01-03-00-runtimes-custom.md).

Chủ đề này trình bày các bước thực hiện. Để biết các nguyên tắc áp dụng cho mọi runtime image, như bố cục file system và best practice cho image, xem [Building runtime images](03-06-01-00-cmr-building-images.md).

> **Lưu ý**
>
> Nếu bạn đã từng build container image function, Dockerfile của runtime image trông sẽ quen thuộc. Tuy nhiên, runtime image không chứa code function hay `CMD`. Function dùng runtime của bạn là function file nén .zip. Để biết thêm về container image function, xem [Create a Lambda Event Function using a container image](03-07-02-images-create.md).

## 1. Chọn base image

**📘 Theo docs AWS**

Runtime image build từ đầu bắt đầu từ một trong các loại base image sau:

- **Lambda OS-only base image** – [OS-only base image](https://gallery.ecr.aws/lambda/provided), `public.ecr.aws/lambda/provided:al2023`, không có language runtime hay RIC. OS-only base image chứa:
  - Amazon Linux 2023
  - `/lambda-entrypoint.sh`, là `ENTRYPOINT` của image
  - Runtime interface emulator (RIE), để test ở local
  - Các [environment variable](#5-đặt-environment-variable-trong-runtime-image) mà Lambda runtime cần
  - `/var/task` làm thư mục làm việc

  Lambda vá OS trong OS-only base image. Để nhận bản vá OS, build lại runtime image. Xem thêm [OS-only runtimes](03-05-00-lambda-runtimes.md).

- **Base image của riêng bạn** – Base image do bạn chọn, như image với bản phân phối Linux khác. Bạn cung cấp mọi thành phần, gồm cả các file khởi động và environment variable mà OS-only base image có sẵn. Bạn cũng vá mọi thành phần. Để biết các environment variable cần đặt, và các biến Lambda đặt cho bạn, xem [mục 5](#5-đặt-environment-variable-trong-runtime-image).

Chúng tôi khuyến nghị bắt đầu từ Lambda OS-only base image. OS-only base image đã hoạt động đúng với cách Lambda khởi động runtime, và Lambda giữ cho OS luôn được vá.

## 2. Runtime startup contract

**📘 Theo docs AWS**

Runtime image build từ đầu phải khởi động runtime theo cách Lambda mong đợi. Khi Lambda thiết lập execution environment cho một function, Lambda chạy file thực thi mà `ENTRYPOINT` của image chỉ định. Lambda truyền handler của function cho file thực thi đó làm tham số cuối cùng. Handler là thuộc tính `Handler` trong cấu hình function. Nếu `ENTRYPOINT` có tham số riêng, Lambda nối handler vào sau chúng. Ví dụ, với `ENTRYPOINT ["/var/runtime/bootstrap", "--flag"]`, bootstrap nhận `--flag` rồi tới handler.

Nếu image không đặt `ENTRYPOINT`, Lambda chạy `/var/runtime/bootstrap` với handler làm tham số. Nếu image không đặt `ENTRYPOINT` và cũng không có `/var/runtime/bootstrap`, invocation thất bại với loại lỗi `Runtime.InvalidEntrypoint`. Lambda không dùng `CMD` của image, nên đừng đặt handler trong `ENTRYPOINT` hoặc `CMD`. Lambda đặt code function trong `/var/task`. Để xem tóm tắt áp dụng cho mọi runtime image, xem [How Lambda starts your runtime](03-06-01-00-cmr-building-images.md).

Lambda không đặt environment variable `_HANDLER` cho runtime build từ đầu. Runtime của bạn phải đọc handler từ các tham số, hoặc tự đặt `_HANDLER`. Lambda base image đặt `_HANDLER` cho bạn vì script `/lambda-entrypoint.sh` copy handler vào biến này.

Runtime của bạn chịu trách nhiệm về các việc sau:

- Trong lúc khởi tạo, dùng handler để tìm và nạp code function từ `/var/task`.
- Với mỗi invocation, gọi handler.
- Dùng Lambda runtime API để lấy event và gửi response cùng lỗi. Xem thêm [Using the Lambda runtime API](03-06-01-03-01-runtimes-api.md).

Khi bạn dùng một Lambda RIC, RIC làm các việc này cho bạn. Runtime của bạn định nghĩa định dạng handler. Định dạng handler thường theo quy ước của ngôn ngữ lập trình mà runtime dùng. Với ngôn ngữ biên dịch, file thực thi mà `ENTRYPOINT` chỉ định có thể chứa luôn RIC.

### 2.1 Chọn entrypoint

Bạn có thể khởi động runtime bằng một trong các cách sau:

- **Dùng lại `/lambda-entrypoint.sh`** – Nếu bạn bắt đầu từ OS-only base image, giữ `ENTRYPOINT` được kế thừa. Script `/lambda-entrypoint.sh` đặt environment variable `_HANDLER` thành handler, rồi chạy `/var/runtime/bootstrap`. Bạn cung cấp bootstrap. Bên ngoài Lambda, script chạy bootstrap dưới RIE, nên bạn có thể test runtime image ở local. Xem thêm [How Lambda base images start the runtime](03-06-01-01-cmr-base-images.md).
- **Tự viết entrypoint** – Đặt `ENTRYPOINT` thành file thực thi của bạn. File thực thi nhận handler làm tham số cuối cùng. Nếu cả base image lẫn Dockerfile đều không đặt `ENTRYPOINT`, Lambda chạy `/var/runtime/bootstrap`. Để test ở local, chạy entrypoint của bạn dưới RIE. Xem thêm [mục 9](#9-tùy-chọn-test-runtime-image-ở-local).

Chúng tôi khuyến nghị dùng lại `/lambda-entrypoint.sh` khi bạn bắt đầu từ OS-only base image.

Dùng dạng exec của `ENTRYPOINT`, tức một JSON array, để Lambda truyền được handler cho runtime. Với dạng shell, Docker lưu entrypoint thành `/bin/sh -c`, và runtime không bao giờ nhận được handler. Ví dụ sau cho thấy cả hai dạng:

```dockerfile
# Correct: exec form. Lambda passes the handler to the entrypoint.
ENTRYPOINT ["/var/runtime/bootstrap"]

# Wrong: shell form. The runtime never receives the handler.
# ENTRYPOINT /var/runtime/bootstrap
```

### 2.2 Viết bootstrap

Bootstrap khởi động language runtime, và language runtime chạy RIC. Bootstrap truyền handler cho RIC. Bootstrap thường là một shell script ngắn. Khi viết bootstrap, hãy theo các hướng dẫn sau:

- Cho bootstrap quyền thực thi, ví dụ bằng **chmod 755**.
- Đặt các search path của ngôn ngữ trước khi bootstrap khởi động language runtime. Xem thêm [mục 3](#3-thêm-language-runtime).
- Khởi động language runtime bằng **exec**. Khi đó process của language runtime thay thế process của shell.
- Tùy chọn, hỗ trợ wrapper script. Nếu function đặt environment variable `AWS_LAMBDA_EXEC_WRAPPER`, chạy wrapper script, truyền cho nó lệnh language runtime và các tham số của lệnh. Xem thêm [Wrapper scripts](03-05-03-runtimes-modify.md).

Để xem một bootstrap ví dụ, xem [mục 7](#7-ví-dụ-python-runtime-từ-os-only-base-image).

## 3. Thêm language runtime

**📘 Theo docs AWS**

Thêm interpreter hoặc virtual machine của ngôn ngữ vào runtime image. Hãy cân nhắc những điều sau khi thêm language runtime:

- **Cài language runtime ở đâu** – Lambda base image cài language runtime trong `/var/lang`. Giá trị mặc định của `PATH` và `LD_LIBRARY_PATH` có `/var/lang/bin` và `/var/lang/lib`. Nếu bạn cài language runtime từ package manager của OS, package manager chọn vị trí, như `/usr/bin`. Đừng cài language runtime trong `/opt`, `/var/task` hoặc `/tmp`. Xem thêm [File system layout](03-06-01-00-cmr-building-images.md).
- **Cài phiên bản nào** – Chọn phiên bản còn nhận cập nhật bảo mật trong suốt thời gian bạn định hỗ trợ runtime. Thời điểm phiên bản ngôn ngữ hết hỗ trợ có thể quyết định khi nào bạn deprecate runtime. Xem thêm [Runtime lifecycle](03-06-08-cmr-lifecycle.md).
- **Search path của ngôn ngữ** – Cấu hình language runtime để tìm code function trong `/var/task`, thư viện từ layer trong `/opt`, và thư viện của bạn trong `/var/runtime`. Ví dụ, đặt `PYTHONPATH` cho Python hoặc `NODE_PATH` cho Node.js. Đặt các search path trong bootstrap hoặc bằng chỉ thị `ENV` trong Dockerfile.

Để khớp với hành vi của Lambda-managed runtime, hãy dùng cùng thứ tự search path. Ví dụ, xem [Dependency search path and runtime-included libraries (Python)](https://docs.aws.amazon.com/lambda/latest/dg/python-package.html#python-package-searchpath) và [Dependency search path and runtime-included libraries (Node.js)](https://docs.aws.amazon.com/lambda/latest/dg/nodejs-package.html#nodejs-package-searchpath).

Lambda base image tìm code function (`/var/task`) trước, rồi tới các đường dẫn layer, rồi tới thư viện của chính runtime. Với Python, các đường dẫn layer là `/opt/python/lib/pythonX.Y/site-packages` và `/opt/python`. Với Node.js, chúng là `/opt/nodejs/nodeNN/node_modules` và `/opt/nodejs/node_modules`.

## 4. Thêm Lambda runtime interface client

**📘 Theo docs AWS**

RIC nạp function handler, lấy event từ Lambda và gửi lại response. Lambda publish RIC cho một số ngôn ngữ dưới dạng mã nguồn mở. Để xem danh sách RIC, package và repository source code của chúng, xem [Open-source repositories](03-05-04-runtimes-open-source.md).

Cài RIC trong `/var/runtime`, hoặc ở vị trí khác nằm trong search path của ngôn ngữ. Giữ RIC luôn mới. Các bản phát hành RIC mới có thể có bản sửa lỗi và hỗ trợ cho tính năng Lambda mới.

Trong bootstrap, truyền handler cho RIC. Với `/lambda-entrypoint.sh`, handler nằm trong environment variable `_HANDLER`. Nếu tự viết entrypoint, đọc handler từ các tham số Lambda truyền vào. Để biết định dạng handler của từng ngôn ngữ, xem [Programming languages](03-04-00-lambda-programming-languages.md).

## 5. Đặt environment variable trong runtime image

**📘 Theo docs AWS**

Runtime, code function và layer cần các environment variable, như `PATH` và `LAMBDA_TASK_ROOT`, để hoạt động như mong đợi. Một số biến đến từ runtime image, và Lambda đặt các biến khác khi khởi động runtime. Bạn đặt environment variable trong runtime image bằng chỉ thị `ENV` của Dockerfile. Runtime và code function có thể đọc các biến này khi chạy.

> **Lưu ý**
>
> Nếu bạn build từ Lambda base image, gồm cả OS-only base image, runtime image kế thừa các environment variable trong bảng sau. Bạn không cần đặt chúng.

Nếu dùng base image của riêng mình, hãy đặt các environment variable sau:

- **`PATH`** – Đưa vào các thư mục của language runtime và công cụ. Runtime của bạn dùng giá trị `PATH` từ image.
- **Biến dành riêng cho ngôn ngữ** – Đặt mọi biến mà language runtime cần, như `PYTHONPATH` cho Python hoặc `NODE_PATH` cho Node.js. Đặt chúng trong bootstrap hoặc bằng `ENV`. Lambda base image đặt search path của ngôn ngữ trong bootstrap, không đặt bằng `ENV`. Xem thêm [mục 3](#3-thêm-language-runtime).

Khi khởi động runtime, Lambda luôn đặt `LAMBDA_TASK_ROOT` và `LAMBDA_RUNTIME_DIR`. Nó chỉ đặt `LANG`, `TZ` và `LD_LIBRARY_PATH` nếu image không đặt chúng. Ví dụ, nếu image không đặt `TZ`, Lambda đặt nó thành `:UTC`. Bạn không cần đặt các biến này trong image. RIE không đặt các biến này. Để test runtime image ở local, hãy truyền chúng khi chạy container. Xem thêm [mục 9](#9-tùy-chọn-test-runtime-image-ở-local).

Lambda không đặt `_HANDLER` cho runtime build từ đầu. Trừ khi entrypoint của bạn đặt `_HANDLER`, bootstrap phải đọc handler từ các tham số của nó. Xem thêm [mục 2](#2-runtime-startup-contract).

Bảng sau liệt kê các environment variable mà Lambda base image đặt. Với `LAMBDA_TASK_ROOT` và `LAMBDA_RUNTIME_DIR`, bảng cũng cho thấy giá trị Lambda dùng khi khởi động runtime.

**Environment variable trong Lambda base image**

| Biến | Mục đích | Giá trị trong Lambda base image |
| --- | --- | --- |
| LANG | Đặt locale, gồm cả bảng mã ký tự mặc định. | en\_US.UTF-8 |
| TZ | Đặt múi giờ từ file múi giờ hệ thống, /etc/localtime. | :/etc/localtime (UTC) |
| PATH | Liệt kê các thư mục để tìm file thực thi. Danh sách có language runtime (/var/lang/bin) và file thực thi từ layer (/opt/bin). | /var/lang/bin:/usr/local/bin:/usr/bin/:/bin:/opt/bin |
| LD\_LIBRARY\_PATH | Liệt kê các thư mục mà dynamic linker tìm shared library (file .so) trước các vị trí mặc định của hệ thống. Danh sách có thư viện của language runtime (/var/lang/lib) và của runtime (/var/runtime). Danh sách cũng có native library trong code function (/var/task/lib) và trong layer (/opt/lib). | /var/lang/lib:/lib64:/usr/lib64:/var/runtime:/var/runtime/lib:/var/task:/var/task/lib:/opt/lib |
| LAMBDA\_TASK\_ROOT | Đặt đường dẫn tới code function. Lambda runtime dùng giá trị này để tìm và nạp code function. Ví dụ, Python runtime thêm giá trị này vào module search path. | /var/task |
| LAMBDA\_RUNTIME\_DIR | Đặt đường dẫn tới các file runtime. | /var/runtime |

Lambda cũng đặt các environment variable dành riêng khi chạy, như `AWS_REGION`, `AWS_LAMBDA_FUNCTION_NAME` và `AWS_LAMBDA_RUNTIME_API`. Đừng đặt các environment variable dành riêng trong runtime image. Để xem danh sách, xem [Defined runtime environment variables](03-07-08-00-configuration-envvars.md).

Runtime của bạn cũng có thể đọc các environment variable trong cấu hình function. Xem thêm [Working with Lambda environment variables](03-07-08-00-configuration-envvars.md).

Environment variable của function ghi đè các biến cùng tên trong runtime image.

Đừng đặt secret trong environment variable của runtime image. Code function có thể đọc mọi environment variable mà image đặt. Xem thêm [What goes into a runtime image](03-06-01-00-cmr-building-images.md).

## 6. Khai báo capability

**📘 Theo docs AWS**

Runtime image build từ đầu khai báo capability theo cùng cách như mọi runtime image khác. Ví dụ, để function trên Lambda Managed Instances dùng được runtime, thêm label Lambda Managed Instances vào image. Runtime của bạn còn phải xử lý được nhiều invocation cùng lúc trong một execution environment. Xem thêm [Lambda Managed Instances](03-06-01-00-cmr-building-images.md).

## 7. Ví dụ: Python runtime từ OS-only base image

**📘 Theo docs AWS**

Ví dụ sau build một Python runtime image từ OS-only base image. Dockerfile cài Python 3.14, phiên bản Python mới nhất trong các package repository của Amazon Linux 2023. Sau đó Dockerfile cài Python RIC trong `/var/runtime`, và thêm một bootstrap. Để xem package Python RIC, xem [Open-source repositories](03-05-04-runtimes-open-source.md). Runtime image giữ `ENTRYPOINT` được kế thừa, `/lambda-entrypoint.sh`.

Ví dụ cần các file sau trong build context:

- `Dockerfile` – Các chỉ thị để build runtime image
- `bootstrap` – Script khởi động Python RIC

Ví dụ sau cho thấy `Dockerfile`:

```dockerfile
FROM public.ecr.aws/lambda/provided:al2023

# Install the Python interpreter and pip from the Amazon Linux 2023 repositories.
RUN dnf install -y python3.14 python3.14-pip && dnf clean all

# Install the Lambda runtime interface client for Python in /var/runtime.
RUN python3.14 -m pip install --no-cache-dir --target /var/runtime awslambdaric

# Add the bootstrap. /lambda-entrypoint.sh runs /var/runtime/bootstrap.
COPY bootstrap /var/runtime/bootstrap
RUN chmod 755 /var/runtime/bootstrap

# Keep the inherited ENTRYPOINT. Don't set CMD.
# Lambda passes the handler from the function configuration.
```

Ví dụ sau cho thấy script `bootstrap`. `/lambda-entrypoint.sh` đặt `_HANDLER` trước khi script chạy. Script đặt search path của Python, rồi khởi động Python RIC với handler. Nếu function đặt `AWS_LAMBDA_EXEC_WRAPPER`, script chạy Python RIC thông qua wrapper script.

```bash
#!/bin/sh
# Function code first, then layers, then the runtime's own libraries.
export PYTHONPATH="/var/task:/opt/python/lib/python3.14/site-packages:/opt/python:/var/runtime"

if [ -n "$AWS_LAMBDA_EXEC_WRAPPER" ]; then
  exec "$AWS_LAMBDA_EXEC_WRAPPER" /usr/bin/python3.14 -m awslambdaric "$_HANDLER"
fi

exec /usr/bin/python3.14 -m awslambdaric "$_HANDLER"
```

Lưu file `bootstrap` với ký tự kết thúc dòng kiểu Unix (LF). Script có ký tự kết thúc dòng kiểu Windows (CRLF) sẽ không chạy được.

Function dùng runtime này đặt handler theo định dạng Python, ví dụ `lambda_function.lambda_handler`. Xem thêm [Define Lambda Event Function handler in Python](https://docs.aws.amazon.com/lambda/latest/dg/python-handler.html).

## 8. Build và push runtime image

**📘 Theo docs AWS**

Bạn build và push runtime image từ đầu theo cùng cách như runtime image từ Lambda base image. Để xem quy trình, xem [Build and push a runtime image](03-06-01-01-cmr-base-images.md). Dùng tên Amazon ECR repository và image tag của bạn trong các lệnh.

Nếu build runtime image đa kiến trúc, hãy đảm bảo mọi thành phần hoạt động trên cả hai kiến trúc. Hầu hết package OS và package RIC có cho cả hai kiến trúc. Mọi file nhị phân bạn copy vào image phải khớp với từng kiến trúc. Xem thêm [Architectures](03-06-01-00-cmr-building-images.md).

Sau khi push runtime image, [tạo một runtime version](03-06-02-01-cmr-versions.md) từ runtime image. Sau đó rollout runtime version mới tới các function. Xem thêm [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).

## 9. (Tùy chọn) Test runtime image ở local

**📘 Theo docs AWS**

OS-only base image có sẵn [runtime interface emulator](https://github.com/aws/aws-lambda-runtime-interface-emulator/) (RIE). Nếu runtime image giữ `/lambda-entrypoint.sh` làm `ENTRYPOINT`, script khởi động runtime dưới RIE khi bạn chạy runtime image bên ngoài Lambda.

**Để test ở local một runtime image từ OS-only base image**

1. Trong một thư mục trống, tạo file tên `lambda_function.py` với code function mẫu. Ví dụ sau trả về phiên bản Python của runtime:

```python
import platform


def lambda_handler(event, context):
    return {"pythonVersion": platform.python_version()}
```

2. Từ cùng thư mục, chạy lệnh sau. Lệnh dùng image URI ví dụ từ [Build and push a runtime image](03-06-01-01-cmr-base-images.md). Lệnh mount thư mục đó thành `/var/task` ở chế độ read-only, và truyền handler làm tham số lệnh.

```bash
docker run --rm --platform linux/arm64 -p 9000:8080 \
  -v "$PWD":/var/task:ro \
  123456789012.dkr.ecr.us-east-1.amazonaws.com/companypython:2026-10-08.1 \
  lambda_function.lambda_handler
```

   Giá trị `--platform` phải khớp với một kiến trúc trong runtime image.

3. Từ một cửa sổ terminal mới, gọi function bằng **curl**:

```bash
curl "http://localhost:9000/2015-03-31/functions/function/invocations" -d '{}'
```

   Bạn sẽ thấy output tương tự như sau:

```json
{"pythonVersion": "3.14.8"}
```

4. Để dừng container, nhấn **Ctrl+C** trong cửa sổ terminal đang chạy container.

Nếu bạn dùng entrypoint của riêng mình, RIE không tự khởi động. Để test ở local, tải RIE và chạy entrypoint của bạn dưới nó. Bạn có thể [build emulator vào image](https://github.com/aws/aws-lambda-runtime-interface-emulator/?tab=readme-ov-file#build-rie-into-your-base-image) hoặc [cài emulator trên máy local](https://github.com/aws/aws-lambda-runtime-interface-emulator/?tab=readme-ov-file#test-an-image-without-adding-rie-to-the-image).

Nếu base image của bạn copy `/lambda-entrypoint.sh` từ một Lambda base image, script khởi động RIE khi bạn chạy image bên ngoài Lambda. Script chạy RIE từ `/usr/local/bin/aws-lambda-rie`, và image của bạn không có RIE trừ khi bạn thêm vào. Để test ở local, thêm RIE vào image tại đường dẫn đó. Hoặc mount nó khi chạy container, ví dụ bằng `-v ./aws-lambda-rie:/usr/local/bin/aws-lambda-rie`. Lambda không cần RIE trong runtime image.

RIE không đặt các environment variable của Lambda như `LAMBDA_TASK_ROOT`. Trong Lambda, dịch vụ đặt chúng, và Lambda base image cũng đặt chúng bằng `ENV`. Để test ở local một runtime image từ base image của riêng bạn, hãy truyền các biến này khi chạy container. Ví dụ, truyền `-e LAMBDA_TASK_ROOT=/var/task` cho **docker run**. Nếu bootstrap dùng `LAMBDA_RUNTIME_DIR`, truyền thêm `-e LAMBDA_RUNTIME_DIR=/var/runtime`.

## 10. Giữ runtime luôn được vá

**📘 Theo docs AWS**

Lambda không cập nhật runtime image hay runtime version của bạn. Bạn chịu trách nhiệm vá mọi thành phần trong runtime image. Những gì bạn phải vá phụ thuộc vào base image:

- **Lambda OS-only base image** – Lambda vá OS. Để nhận bản vá OS, build lại runtime image từ OS-only base image đã cập nhật. Bạn vá language runtime, RIC và mọi thứ khác bạn thêm vào.
- **Base image của riêng bạn** – Bạn vá mọi thành phần, gồm cả các thư viện OS.

Sau mỗi lần build lại, publish runtime image mới thành một runtime version mới, và cập nhật runtime alias. Chúng tôi khuyến nghị build lại, test và publish runtime trong một pipeline tự động. Xem thêm [Building a runtime update pipeline](03-06-04-cmr-deploy-updates.md).

Để bản build tái lập được, tham chiếu base image bằng tag theo phiên bản cụ thể hoặc digest, và cố định (pin) phiên bản của language runtime và RIC. Sau đó cập nhật các phiên bản đã cố định để nhận bản vá. Để biết thêm về các đánh đổi, xem [Keeping your runtime patched](03-06-01-01-cmr-base-images.md).

## 11. Bước tiếp theo

**📘 Theo docs AWS**

Sau khi push runtime image, tiếp tục với các chủ đề sau:

- Để tạo runtime, xem [Creating a runtime](03-06-02-00-cmr-create.md).
- Để publish runtime image thành runtime version, xem [Runtime versions](03-06-02-01-cmr-versions.md).
- Để rollout runtime version tới các function, xem [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).

**💡 Giải thích thêm**

Tóm tắt ai cung cấp phần nào:

| Thành phần | Từ OS-only base image | Từ base image của riêng bạn |
| --- | --- | --- |
| OS và bản vá OS | Lambda vá, bạn build lại | Bạn |
| `/lambda-entrypoint.sh`, RIE, environment variable | Có sẵn | Bạn |
| Language runtime, RIC, bootstrap | Bạn | Bạn |
