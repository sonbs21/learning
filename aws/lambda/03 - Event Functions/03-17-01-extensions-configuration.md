# Configuring Lambda extensions

> Nguồn: **AWS Lambda Developer Guide — Configuring Lambda extensions**
> <https://docs.aws.amazon.com/lambda/latest/dg/extensions-configuration.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

1. [Cấu hình extension (file .zip)](#1-cấu-hình-extension-file-zip)
2. [Dùng extension trong container image](#2-dùng-extension-trong-container-image)
   - [2.1. Ví dụ: Thêm một external extension](#21-ví-dụ-thêm-một-external-extension)
3. [Các bước tiếp theo](#3-các-bước-tiếp-theo)

---

## 1. Cấu hình extension (file .zip)

**📘 Theo docs AWS**

Bạn có thể thêm một extension vào Lambda Event Function dưới dạng một [Lambda layer](03-16-00-chapter-layers.md). Dùng layer, bạn có thể chia sẻ extension trong toàn tổ chức hoặc cho cả cộng đồng lập trình viên Lambda. Bạn có thể thêm một hoặc nhiều extension vào một layer. Bạn có thể đăng ký tối đa 10 extension cho một Event Function.

Bạn thêm extension vào Event Function theo cùng cách như với mọi layer. Để biết thêm thông tin, xem [Managing Lambda Event Function dependencies with layers](03-16-00-chapter-layers.md).

**Để thêm một extension vào Event Function (console), làm theo:**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một Event Function.
3. Chọn tab **Code** nếu nó chưa được chọn.
4. Trong **Layers**, chọn **Edit**.
5. Với **Choose a layer**, chọn **Specify an ARN**.
6. Với **Specify an ARN**, nhập Amazon Resource Name (ARN) của một extension layer.
7. Chọn **Add**.

## 2. Dùng extension trong container image

**📘 Theo docs AWS**

Bạn có thể thêm extension vào [container image](03-07-02-images-create.md). Cài đặt ENTRYPOINT của container image chỉ định process chính cho Event Function. Cấu hình ENTRYPOINT trong Dockerfile, hoặc ghi đè trong cấu hình Event Function.

Bạn có thể chạy nhiều process trong một container. Lambda quản lý vòng đời của process chính và mọi process bổ sung. Lambda dùng [Extensions API](03-17-03-runtimes-extensions-api.md) để quản lý vòng đời extension.

### 2.1. Ví dụ: Thêm một external extension

**📘 Theo docs AWS**

External extension chạy trong một process riêng với Lambda Event Function. Lambda khởi động một process cho mỗi extension trong thư mục `/opt/extensions/`. Lambda dùng Extensions API để quản lý vòng đời extension. Sau khi Event Function chạy xong, Lambda gửi một sự kiện `Shutdown` tới từng external extension.

**Ví dụ thêm một external extension vào Python base image**

```dockerfile
FROM public.ecr.aws/lambda/python:3.11

# Copy and install the app
COPY /app /app
WORKDIR /app
RUN pip install -r requirements.txt

# Add an extension from the local directory into /opt/extensions
ADD my-extension.zip /opt/extensions
CMD python ./my-function.py
```

**💡 Giải thích thêm**

Ví dụ của AWS có hai điểm không đúng nếu chép nguyên:

- `ADD` chỉ tự giải nén file tar, **không** giải nén file .zip. File `my-extension.zip` sẽ nằm nguyên trong `/opt/extensions`. Hãy giải nén trước rồi `COPY`.
- Với Lambda base image, `CMD` phải là tên handler, không phải lệnh chạy script.

Bản tương ứng cho Java, với các extension đã giải nén sẵn trong thư mục `extensions/`:

```dockerfile
FROM public.ecr.aws/lambda/java:21

# Copy function code and runtime dependencies from Maven layout
COPY target/classes ${LAMBDA_TASK_ROOT}
COPY target/dependency/* ${LAMBDA_TASK_ROOT}/lib/

# Every file directly in this folder must be executable
COPY extensions/ /opt/extensions/

CMD [ "example.MyHandler::handleRequest" ]
```

## 3. Các bước tiếp theo

**📘 Theo docs AWS**

Để tìm hiểu thêm về extension, chúng tôi khuyến nghị các tài nguyên sau:

- Để xem một ví dụ cơ bản chạy được, xem [Building Extensions for AWS Lambda](https://aws.amazon.com/blogs/compute/building-extensions-for-aws-lambda-in-preview/) trên AWS Compute Blog.
- Để biết về các extension do AWS Lambda Partner cung cấp, xem [Introducing AWS Lambda Extensions](https://aws.amazon.com/blogs/compute/introducing-aws-lambda-extensions-in-preview/) trên AWS Compute Blog.
- Để xem các extension và wrapper script mẫu, xem [AWS Lambda Extensions](https://github.com/aws-samples/aws-lambda-extensions) trên GitHub repository AWS Samples.
