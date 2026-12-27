# Lazy-load container images with Seekable OCI (SOCI)

> Nguồn: **AWS Lambda Developer Guide — Lazy-load container images with Seekable OCI (SOCI)**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-seekable-oci.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cách SOCI hoạt động trên Lambda Managed Instances](#1-cách-soci-hoạt-động-trên-lambda-managed-instances)
2. [Tạo SOCI index cho image](#2-tạo-soci-index-cho-image)
3. [Yêu cầu và giới hạn](#3-yêu-cầu-và-giới-hạn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với các Lambda Event Function được deploy dưới dạng container image trên Lambda Managed Instances, Lambda tải và giải nén image trên mỗi instance trước khi khởi động một execution environment. Với các image lớn, việc pull này là phần lớn nhất trong khoảng thời gian từ khi publish một phiên bản function hoặc scale out cho tới khi execution environment xử lý invocation đầu tiên. Với Seekable OCI (SOCI), Lambda có thể khởi động execution environment trước khi toàn bộ image được tải về.

SOCI là một [công nghệ mã nguồn mở](https://github.com/awslabs/soci-snapshotter) do AWS phát triển. Nó dùng một index ánh xạ mỗi file trong image tới vị trí của file đó trong các layer của image. Lambda dùng index để chỉ lấy các file cần thiết khi function của bạn đọc chúng, thay vì tải và giải nén toàn bộ image trước khi khởi động container. Container image thường đóng gói nhiều thư viện và dependency, trong đó không phải tất cả đều được đọc lúc khởi động hay trong một invocation. Lazy loading tận dụng điều này bằng cách chỉ lấy những gì function của bạn thực sự đọc, giảm thời gian tới invocation đầu tiên và khiến thời gian khởi động ít phụ thuộc hơn nhiều vào tổng kích thước image. Lợi ích lớn nhất với các image nhiều gigabyte mà function chỉ đọc một phần nội dung trong mỗi invocation, như các image đóng gói framework machine learning.

## 1. Cách SOCI hoạt động trên Lambda Managed Instances

**📘 Theo docs AWS**

1. Bạn tạo một SOCI index cho image và push nó lên Amazon ECR cùng với image. Kết quả là một image index theo chuẩn Open Container Initiative (OCI) tham chiếu tới hai artifact: image manifest gốc của bạn và SOCI index.
2. Bạn tạo hoặc cập nhật function với một image URI trỏ tới image index. Lambda phát hiện SOCI index và bật lazy loading cho các execution environment của function đó. Bạn không cần đổi cấu hình function nào khác.
3. Lambda lấy nội dung image theo nhu cầu. Các file mà code khởi tạo đọc được lấy trong lúc khởi tạo. Các file mà handler đọc lần đầu được lấy trong invocation đó. Lambda không tải phần còn lại của image ở nền.

> **Lưu ý**
>
> Nếu function của bạn đọc một file lần đầu trong một invocation thay vì trong lúc khởi tạo, Lambda lấy file đó ở invocation đầu tiên, làm tăng thời lượng của invocation đó. Để giữ thời lượng invocation ổn định, hãy import mọi thư viện và đọc mọi file mà function cần trong code khởi tạo, không phải trong handler. Chúng tôi khuyến nghị test function của bạn có và không có SOCI để so sánh thời gian khởi động và thời lượng invocation cho workload của bạn.

**💡 Giải thích thêm**

| | Không có SOCI | Có SOCI |
| --- | --- | --- |
| Trước khi khởi động | Tải và giải nén cả image | Chỉ cần index |
| Khi đọc một file lần đầu | Đọc từ đĩa cục bộ | Tải file đó về (chậm hơn) |
| Hợp với | Image nhỏ | Image nhiều GB, chỉ dùng một phần |

## 2. Tạo SOCI index cho image

**📘 Theo docs AWS**

Ví dụ sau chạy trên Amazon Linux 2023. Nó cài SOCI snapshotter, containerd và nerdctl, rồi tạo một SOCI index cho một image có sẵn trong Amazon ECR và push kết quả. Thay các giá trị giữ chỗ bằng giá trị của bạn. Để biết các cách khác để tạo và push SOCI index, xem [Getting started with the SOCI snapshotter](https://github.com/awslabs/soci-snapshotter/blob/main/docs/getting-started.md) trên GitHub.

```bash
sudo yum install -y soci-snapshotter containerd nerdctl
sudo systemctl start soci-snapshotter
sudo systemctl restart containerd

ACCOUNT_ID="111122223333"
REGION="us-east-2"
REPOSITORY_NAME="my-function"
ORIGINAL_IMAGE_TAG="v1"
SOCI_IMAGE_TAG="v1-soci"
REGISTRY="$ACCOUNT_ID.dkr.ecr.$REGION.amazonaws.com"

aws ecr get-login-password --region $REGION | sudo nerdctl login -u AWS --password-stdin $REGISTRY

sudo nerdctl pull $REGISTRY/$REPOSITORY_NAME:$ORIGINAL_IMAGE_TAG
sudo nerdctl image convert --soci $REGISTRY/$REPOSITORY_NAME:$ORIGINAL_IMAGE_TAG $REGISTRY/$REPOSITORY_NAME:$SOCI_IMAGE_TAG
sudo nerdctl push --platform linux/arm64 $REGISTRY/$REPOSITORY_NAME:$SOCI_IMAGE_TAG
```

> **Lưu ý**
>
> Ví dụ này build một image `arm64` (AWS Graviton). Lambda chỉ hỗ trợ container image một kiến trúc, nên image của bạn phải nhắm tới một kiến trúc tập lệnh duy nhất, và giá trị `--platform` phải khớp với kiến trúc của function. Để biết thêm thông tin, xem [Selecting and configuring an instruction set architecture for your Lambda function](03-07-06-foundation-arch.md).

Dùng `$REGISTRY/$REPOSITORY_NAME:$SOCI_IMAGE_TAG` làm image URI khi tạo hoặc cập nhật function. Sau đó publish một phiên bản function. Lambda phân giải phiên bản function tới image index và bật lazy loading.

## 3. Yêu cầu và giới hạn

**📘 Theo docs AWS**

**Phiên bản SOCI index**

Lambda chỉ hỗ trợ SOCI Index Manifest v2 (media type `application/vnd.amazon.soci.index.v2+json`). Lambda không hỗ trợ các index SOCI Index Manifest v1. Lệnh `nerdctl image convert --soci` ở mục trước tạo ra index v2.

**Định dạng image index**

Image index phải chứa đúng hai mục: SOCI index và một OCI image manifest.

**Image URI**

Trỏ image URI của function tới tag đã có SOCI index (ví dụ, `my-function:v1-soci`), không phải tag của image gốc. Lambda phân giải phiên bản function tới image index. Để thay đổi image hoặc index, push một tag mới có SOCI index và cập nhật image URI của function sang tag đó.

**Tính sẵn có**

SOCI chỉ có cho các container image function chạy trên Lambda Managed Instances.
