# Implementing SnapStart hooks for container images

> Nguồn: **AWS Lambda Developer Guide — Implementing SnapStart hooks for container images**
> <https://docs.aws.amazon.com/lambda/latest/dg/snapstart-runtime-hooks-custom.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

1. [Tổng quan](#1-tổng-quan)
2. [Điều kiện cần](#2-điều-kiện-cần)
3. [Tổng quan vòng đời](#3-tổng-quan-vòng-đời)
4. [Hiện thực các lifecycle hook của SnapStart](#4-hiện-thực-các-lifecycle-hook-của-snapstart)
5. [Xử lý lỗi](#5-xử-lý-lỗi)

---

## 1. Tổng quan

**📘 Theo docs AWS**

Khi dùng SnapStart với một [container image](03-07-02-images-create.md) function, runtime cần điều phối vòng đời của function và gọi các hook trước snapshot và sau khôi phục trong các giai đoạn vòng đời thích hợp. Các hook này cho phép bạn chạy logic tùy chỉnh (như làm mới credential hoặc đặt lại seed cho bộ sinh số ngẫu nhiên) tại các điểm trong vòng đời snapshot-và-khôi phục. Nếu bạn dùng một managed runtime có hỗ trợ SnapStart hoặc các base image tương ứng của các runtime đó (Java phiên bản 11+, Python phiên bản 3.12+ và .NET phiên bản 8+), Lambda điều phối vòng đời thay bạn. Hãy đăng ký hook của bạn thông qua API mô tả ở [Implement code before or after Lambda Event Function snapshots](03-13-03-00-snapstart-runtime-hooks.md).

Nếu bạn dùng base container image của riêng mình, Runtime Interface Client (RIC), hoặc các base image của Lambda cho provided.al2023, Node.js hoặc Ruby, hãy làm theo các bước ở trang này để dùng SnapStart.

**💡 Giải thích thêm**

Với Java: nếu Dockerfile bắt đầu từ `public.ecr.aws/lambda/java:11` trở lên thì **không cần** trang này, chỉ cần hook CRaC ở trang [Java](03-13-03-01-snapstart-runtime-hooks-java.md). Trang này dành cho image Java tự dựng từ base image khác.

## 2. Điều kiện cần

**📘 Theo docs AWS**

Khi Lambda khôi phục một function từ snapshot, mọi trạng thái được định nghĩa trong lúc khởi tạo, như bộ sinh số ngẫu nhiên, ID duy nhất và credential đã cache, được dùng chung cho mọi execution environment khôi phục từ snapshot đó. Trước khi dùng SnapStart với Lambda Event Function dựa trên container image, hãy xem lại [Handling uniqueness with Lambda SnapStart](03-13-02-snapstart-uniqueness.md) và đảm bảo đáp ứng các yêu cầu nêu ở [Use cryptographically secure pseudorandom number generators (CSPRNGs)](03-13-02-snapstart-uniqueness.md).

Sau khi xác nhận các yêu cầu đã được đáp ứng, hãy chọn một trong hai lựa chọn sau:

1. **Lựa chọn 1:** Nếu bạn cần các hook trước snapshot và sau khôi phục để chạy logic tùy chỉnh khi snapshot của function được khôi phục, hãy làm theo hướng dẫn ở phần [Hiện thực các lifecycle hook của SnapStart](#4-hiện-thực-các-lifecycle-hook-của-snapstart).
2. **Lựa chọn 2:** Nếu bạn không cần các hook này, hãy bật SnapStart cho container image này bằng cách chỉ định label sau trong Dockerfile:

```
LABEL com.amazonaws.lambda.feature.snapstart="Allow"
```

Nếu container image của bạn không hiện thực API `/restore/next` và cũng không có label này, việc publish phiên bản sẽ thất bại.

> **Lưu ý**
>
> Các điều kiện này không bắt buộc nếu bạn dùng các base image do Lambda quản lý cho Java (phiên bản 11+), Python (phiên bản 3.12+) và .NET (phiên bản 8+), vì chúng đã điều phối vòng đời SnapStart và đáp ứng các yêu cầu về tính duy nhất.

## 3. Tổng quan vòng đời

**📘 Theo docs AWS**

Sơ đồ sau cho thấy thứ tự các lời gọi Runtime API mà một custom runtime dùng SnapStart phải thực hiện. Mọi lời gọi đều thuộc hợp đồng Runtime API; riêng các lời gọi #3, #4, #5 và #6 là dành riêng cho SnapStart.

![Sơ đồ tuần tự cho thấy thứ tự các lời gọi Runtime API của một custom runtime dùng SnapStart: init, hook trước snapshot, GET /runtime/restore/next, hook sau khôi phục và vòng lặp invoke thông thường.](https://docs.aws.amazon.com/lambda/latest/dg/images/snapstart-custom-runtime-lifecycle.png)

## 4. Hiện thực các lifecycle hook của SnapStart

**📘 Theo docs AWS**

Để dùng SnapStart với các container image function của bạn, làm theo các bước sau:

1. **Chạy các hook trước snapshot và kích hoạt quá trình chụp snapshot:** Ở bước cuối của code khởi tạo function, hãy thực thi các hook trước snapshot nếu cần và kích hoạt quá trình chụp snapshot. Chỉ thực hiện các bước này nếu SnapStart được bật, bằng cách kiểm tra giá trị của biến môi trường `AWS_LAMBDA_INITIALIZATION_TYPE` có phải `snap-start` không. Chạy các hook trước snapshot đã đăng ký, rồi gọi `GET /runtime/restore/next` để kích hoạt quá trình chụp snapshot. Nếu một hook trước snapshot ném hoặc trả về lỗi, runtime gửi lỗi tới endpoint `/runtime/init/error`. Xem mẫu mã giả sau:

```
# After all initialization code has finished:

    READ initialization_type FROM environment variable "AWS_LAMBDA_INITIALIZATION_TYPE"

    IF initialization_type IS "snap-start" THEN

        TRY
            EXECUTE registered before-snapshot hooks
        ON ERROR
            POST error to /runtime/init/error
                SET header  Lambda-Runtime-Function-Error-Type  TO  <Category.Reason>
                SET body    TO  { errorMessage, errorType, stackTrace }
            EXIT process with non-zero code

        # Signal readiness for snapshot
        SEND GET request to /runtime/restore/next
        # The request blocks until Lambda restores the execution environment from the snapshot, then returns HTTP 200.

    END IF
```

> **Lưu ý**
>
> Giai đoạn init và các hook trước snapshot dùng chung một timeout là `max(function_timeout, 130 seconds)`. Nếu vượt giới hạn này, Lambda làm request PublishVersion thất bại. Ngoài ra, giống như `/runtime/invocation/next`, lời gọi `/runtime/restore/next` là lời gọi chặn (blocking). Nó chặn cho tới khi Lambda khôi phục execution environment từ snapshot.

2. **Chạy các hook sau khôi phục, rồi vào vòng lặp invoke.** Khi `GET /runtime/restore/next` trả về 200, runtime của bạn phải thực thi mọi hook sau khôi phục đã đăng ký trước khi vào vòng lặp invoke. Nếu một hook sau khôi phục thất bại, hãy báo lỗi tới `/runtime/restore/error`. Sau khi các hook sau khôi phục hoàn thành, vào vòng lặp invoke thông thường bằng cách gọi `GET /runtime/invocation/next`. Từ điểm này trở đi, hành vi giống hệt một function không dùng SnapStart. Xem mẫu mã giả sau:

```
# After the snapshot has been restored
# (i.e., GET /runtime/restore/next has returned HTTP 200):

    TRY
        EXECUTE registered after-restore hooks
    ON ERROR
        POST error to /runtime/restore/error
            SET header  Lambda-Runtime-Function-Error-Type  TO  <Category.Reason>
            SET body    TO  { errorMessage, errorType, stackTrace }

# Proceed to the invoke loop
       GET /runtime/invocation/next
```

## 5. Xử lý lỗi

**📘 Theo docs AWS**

Nếu một hook thất bại, runtime phải báo lỗi tới API endpoint thích hợp và thoát tiến trình. Bảng dưới đây tóm tắt hành vi của từng giai đoạn:

| Giai đoạn | API endpoint báo lỗi | Điều gì xảy ra khi thất bại |
| --- | --- | --- |
| Init / trước snapshot | POST /runtime/init/error | Lambda làm request PublishVersion thất bại. Thoát tiến trình. |
| Sau khôi phục | POST /runtime/restore/error | Lambda làm invocation đang xử lý thất bại và gỡ bỏ execution environment. Thoát tiến trình. |

Với cả hai API endpoint, đặt header `Lambda-Runtime-Function-Error-Type` là một giá trị theo định dạng `<Category.Reason>` (ví dụ, `Runtime.BeforeSnapshotError` hoặc `Runtime.AfterRestoreError`). Kèm một error body có `errorMessage`, `errorType` và `stackTrace` (không bắt buộc).

Để xem đặc tả đầy đủ của API endpoint và các response code, xem [Initialization error](03-06-01-03-01-runtimes-api.md) và [Restore error (only applicable for SnapStart)](03-06-01-03-01-runtimes-api.md) trong tài liệu tham khảo Runtime API.

**💡 Giải thích thêm**

Mã giả ở bước 2 báo lỗi tới `/runtime/restore/error` rồi đi tiếp tới vòng lặp invoke, thiếu bước thoát tiến trình. Theo mục này, runtime phải **thoát** sau khi báo lỗi, giống mã giả ở bước 1.
