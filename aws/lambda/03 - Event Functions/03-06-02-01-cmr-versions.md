# Runtime versions

> Nguồn: **AWS Lambda Developer Guide — Runtime versions**
> <https://docs.aws.amazon.com/lambda/latest/dg/cmr-versions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Runtime version hoạt động như thế nào](#1-runtime-version-hoạt-động-như-thế-nào)
2. [Tên version](#2-tên-version)
3. [Lambda xử lý container image như thế nào](#3-lambda-xử-lý-container-image-như-thế-nào)
4. [Các kiến trúc được hỗ trợ](#4-các-kiến-trúc-được-hỗ-trợ)
5. [Tính tương thích của runtime version](#5-tính-tương-thích-của-runtime-version)
6. [Các trạng thái của runtime version](#6-các-trạng-thái-của-runtime-version)
7. [Yêu cầu về Amazon ECR](#7-yêu-cầu-về-amazon-ecr)
8. [Permission cần có](#8-permission-cần-có)
9. [Điều kiện tiên quyết](#9-điều-kiện-tiên-quyết)
10. [Cấp cho Lambda quyền truy cập Amazon ECR repository](#10-cấp-cho-lambda-quyền-truy-cập-amazon-ecr-repository)
11. [Tạo runtime version](#11-tạo-runtime-version)
12. [Xem runtime version](#12-xem-runtime-version)
13. [Cập nhật release notes](#13-cập-nhật-release-notes)
14. [Xóa runtime version](#14-xóa-runtime-version)
15. [Bước tiếp theo](#15-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Runtime version giữ nội dung của một customer-managed runtime. Bạn publish nó từ một container image trong Amazon Elastic Container Registry (Amazon ECR). Mỗi lần cập nhật runtime, ví dụ để áp dụng bản vá, bạn publish một runtime version mới. Chủ đề này dành cho runtime publisher. Nó giải thích runtime version hoạt động thế nào và cách quản lý chúng.

Để xem tổng quan về customer-managed runtime, xem [Customer-managed runtimes](03-06-00-runtimes-customer-managed.md).

## 1. Runtime version hoạt động như thế nào

**📘 Theo docs AWS**

Runtime version là con của một runtime. Một image trong Amazon ECR định nghĩa nội dung của mỗi version. Version là bất biến. Sau khi tạo version, bạn không thể đổi image hay capability của nó. Để thay đổi runtime, bạn tạo version mới.

Mỗi version có hai định danh:

- **Tên version** – Tên do bạn chọn khi tạo version, như `v8.3.1`. Xem thêm [Tên version](#2-tên-version).
- **Version ARN** – Amazon Resource Name (ARN) mà Lambda dựng từ runtime ARN và tên version. Định dạng là `arn:aws:lambda:region:account-id:runtime/runtime-name/version/version-name`.

  Ví dụ: `arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.1`

Không function nào dùng version mới cho tới khi bạn trỏ một runtime alias tới nó. Nhờ vậy, bạn có thể test version mới trước khi phát hành. Cách test phụ thuộc vào việc đây có phải version đầu tiên của runtime không:

- **Version đầu tiên** – Mọi function dùng customer-managed runtime đều phải chỉ định một runtime alias. Trước khi test được version đầu tiên, tạo một alias test, như `dev`, trỏ tới nó. Sau đó tạo một function test dùng alias đó, và gọi function. Xem thêm [Create a runtime alias](03-06-02-02-cmr-aliases.md) và [Create a function that uses a customer-managed runtime](03-06-03-cmr-using.md).
- **Các version sau** – Đặt một function test về version mới bằng runtime update mode **Manual**. Bạn cũng có thể trỏ một alias test mà chỉ các function test của bạn dùng, như `dev`, tới version mới. Xem thêm [Using a customer-managed runtime](03-06-03-cmr-using.md) và [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).

Để phát hành version, trỏ một alias tới nó. Xem thêm [Runtime aliases](03-06-02-02-cmr-aliases.md).

Sau khi tạo runtime version, bạn chỉ đổi được release notes của nó. Xem thêm [Cập nhật release notes](#13-cập-nhật-release-notes).

## 2. Tên version

**📘 Theo docs AWS**

Bạn chọn tên cho mỗi runtime version. Tên là một phần của version ARN. Tên phải đáp ứng các yêu cầu sau:

- Có 1–128 ký tự
- Chỉ gồm chữ hoa, chữ thường, chữ số, dấu gạch dưới (`_`), dấu chấm (`.`) và dấu gạch ngang (`-`)
- Bắt đầu và kết thúc bằng chữ cái, chữ số hoặc dấu gạch dưới
- Là duy nhất trong runtime

Chúng tôi khuyến nghị đặt tên thể hiện thứ tự các bản phát hành. Các cách đặt phổ biến gồm:

- **Semantic versioning** – Ví dụ `v8.3.1`. Dùng cách này khi tên bám theo số phiên bản của ngôn ngữ hoặc của chính bạn.
- **Đánh phiên bản theo ngày** – Ví dụ `2026-01-25.1`. Dùng cách này khi bạn build lại runtime theo lịch, chẳng hạn để có bản vá bảo mật.

## 3. Lambda xử lý container image như thế nào

**📘 Theo docs AWS**

Khi tạo version, bạn đưa URI của một image trong Amazon ECR. URI có thể dùng tag, như `companyphp8:v8.3.1`, hoặc digest. Sau đó Lambda làm các việc sau:

1. Phân giải URI thành image digest, và trả về trong trường `ResolvedUri`. Version luôn dùng digest này. Nếu sau đó bạn chuyển tag sang image mới, version không đổi.
2. Đọc các platform từ image manifest, và trả về trong trường `Platforms`. Lambda dùng chúng để tìm các kiến trúc được hỗ trợ.
3. Đọc các thiết lập tương thích từ image. Xem thêm [Tính tương thích của runtime version](#5-tính-tương-thích-của-runtime-version).
4. Nạp và tối ưu image để dùng với function. Trong bước này, version ở trạng thái `CREATING`. Khi xong, version chuyển sang `ACTIVE` hoặc `FAILED`.

Các trường `ResolvedUri`, `Platforms` và `Compatibility` xuất hiện ngay khi bạn tạo version. Chúng không đổi khi version chuyển sang `ACTIVE`.

## 4. Các kiến trúc được hỗ trợ

**📘 Theo docs AWS**

Lambda đọc các [instruction set architecture](03-07-06-foundation-arch.md) được hỗ trợ từ image. Bạn không tự đặt chúng.

- **Image một kiến trúc** – Version hỗ trợ một kiến trúc: `x86_64` hoặc `arm64`.
- **Image đa kiến trúc** – Nếu URI trỏ tới một manifest list (image index) có cả hai kiến trúc, version hỗ trợ `x86_64` và `arm64`. Lambda dùng image khớp với kiến trúc của từng function.

Version hiển thị kiến trúc trong hai trường, với tên gọi khác nhau:

- `Platforms` – Liệt kê từng platform trong image manifest. Giá trị `Architecture` dùng tên theo Open Container Initiative (OCI), như `amd64` và `arm64`.
- `Compatibility.Architectures` – Liệt kê các kiến trúc theo cách gọi của Lambda, như `x86_64` và `arm64`. Tên OCI `amd64` chính là `x86_64` trong Lambda.

Version mới có thể hỗ trợ kiến trúc khác với các version trước. Ví dụ, bạn có thể thêm `arm64` bằng cách publish một version đa kiến trúc. Tuy nhiên, bạn chỉ trỏ được alias tới một version nếu version đó hỗ trợ ít nhất các kiến trúc mà alias khai báo. Xem thêm [Alias compatibility](03-06-02-02-cmr-aliases.md). Để biết cách build image đa kiến trúc, xem [Building runtime images](03-06-01-00-cmr-building-images.md).

## 5. Tính tương thích của runtime version

**📘 Theo docs AWS**

Mỗi version có một object `Compatibility`. Nó cho biết version hoạt động với những tính năng và kiến trúc nào, như integration model, các kiến trúc được hỗ trợ, và function trên [Lambda Managed Instances](03-15-00-lambda-managed-instances.md) có dùng được version không. Lambda đọc các giá trị này từ label và platform trong container image của version. Nếu image không khai báo integration model, Lambda dùng `RuntimeAPI`. Để biết thêm về các label đặt tính tương thích của runtime, xem [Architectures and feature compatibility](03-06-01-00-cmr-building-images.md).

Bạn không thể đặt object `Compatibility` trong request `CreateRuntimeVersion`, và không thể đổi nó sau khi tạo version. Object `Compatibility` là read-only trên version. Để đổi tính tương thích của version, build image mới và publish version mới.

Để xem tính tương thích của version, dùng lệnh `get-runtime-version` và xem trường `Compatibility`. Xem thêm [Xem runtime version](#12-xem-runtime-version).

## 6. Các trạng thái của runtime version

**📘 Theo docs AWS**

Trường `State` cho biết trạng thái của version. Bảng sau mô tả từng trạng thái.

**Các trạng thái của runtime version**

| Trạng thái | Mô tả |
| --- | --- |
| CREATING | Lambda đang xử lý image. Bạn chưa trỏ được alias tới version hoặc sửa release notes của nó. |
| ACTIVE | Version đã sẵn sàng. Bạn có thể trỏ alias tới nó, đặt function dùng nó, và sửa release notes của nó. |
| FAILED | Lambda không xử lý được image. Bạn không dùng được version. Xem thêm [Nếu version thất bại](#113-nếu-version-thất-bại). |
| PENDING\_DELETION | Version đã được lên lịch xóa. Function không dùng được nó, và bạn không sửa được nó. Bạn có thể khôi phục nó cho tới khi hết thời gian chờ. Xem thêm [Resources scheduled for deletion](03-06-09-cmr-delete.md). |
| DELETING | Lambda đang xóa version. |

Alias chỉ trỏ được tới version `ACTIVE`. Hãy chờ version chuyển sang `ACTIVE` trước khi trỏ alias tới nó.

Khi bạn xóa version, Lambda lên lịch xóa và xóa vĩnh viễn nó sau một thời gian chờ do bạn chọn, từ 7 đến 30 ngày. Mặc định là 30 ngày. Xem thêm [Deleting and restoring runtimes](03-06-09-cmr-delete.md).

## 7. Yêu cầu về Amazon ECR

**📘 Theo docs AWS**

Image cho runtime version phải đáp ứng các yêu cầu sau:

- **Vị trí repository** – Amazon ECR repository phải ở cùng AWS Region với runtime. Repository có thể ở tài khoản AWS khác. Để dùng runtime ở nhiều Region, replicate image tới một repository ở từng Region. Xem thêm [Deploying runtimes in multiple Regions](03-06-07-cmr-multi-region.md).
- **Quyền truy cập của Lambda** – Repository policy phải cấp cho Lambda service principal permission đọc image. Xem hướng dẫn ở [mục 10](#10-cấp-cho-lambda-quyền-truy-cập-amazon-ecr-repository).
- **Giữ image** – Bạn phải giữ image trong Amazon ECR khi version còn tồn tại. Nếu bạn xóa image, các function dùng version chuyển sang `Inactive`. Thay đổi này có thể mất tới 24 giờ. Các execution environment hiện có tiếp tục xử lý invocation, nhưng những invocation cần cold start sẽ thất bại. Xóa repository hoặc gỡ quyền truy cập image của Lambda có tác dụng tương tự. Các function tự động hồi phục sau khi bạn khôi phục image. Version tham chiếu image bằng digest (`ResolvedUri`), nên image được khôi phục phải có digest giống hệt. Xem thêm [Container images and charges](03-06-09-cmr-delete.md). Áp dụng phí lưu trữ Amazon ECR tiêu chuẩn. Lambda không tính phí runtime version. Xem thêm [Amazon ECR pricing](https://aws.amazon.com/ecr/pricing/).
- **Kích thước image** – Để biết kích thước tối đa của runtime image, xem [Customer-managed runtimes](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) trong [Lambda quotas](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md).

Runtime consumer không cần quyền truy cập các image Amazon ECR của bạn. Họ chỉ cần permission dùng runtime. Xem thêm [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

## 8. Permission cần có

**📘 Theo docs AWS**

Để quản lý runtime version, IAM identity của bạn cần các permission sau:

- `lambda:CreateRuntimeVersion` – Tạo runtime version.
- `ecr:BatchGetImage` và `ecr:GetDownloadUrlForLayer` trên Amazon ECR repository chứa image – Tạo runtime version từ image. Resource là repository ARN, ví dụ `arn:aws:ecr:us-east-1:123456789012:repository/companyphp8`.
- `lambda:GetRuntimeVersion` – Xem một runtime version.
- `lambda:ListRuntimeVersions` – Liệt kê các version của runtime.
- `lambda:UpdateRuntimeVersion` – Sửa release notes của version.
- `lambda:DeleteRuntimeVersion` – Xóa runtime version.

Để tạo runtime version, bạn cần cả hai action của Amazon ECR, ngoài `lambda:CreateRuntimeVersion`. Yêu cầu này cũng áp dụng cho dry run. Identity của bạn cần các permission Amazon ECR này ngay cả khi bạn đã cấp quyền cho Lambda trong repository policy. Nếu identity thiếu một trong hai action của Amazon ECR, request thất bại.

Để cấp cho Lambda quyền truy cập repository, bạn còn cần `ecr:SetRepositoryPolicy`. Để biết thêm về permission, xem [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

**💡 Giải thích thêm**

Có **hai bên** cùng phải đọc được image, và cấp cho bên này không thay cho bên kia:

| Ai đọc image | Cấp quyền ở đâu |
| --- | --- |
| IAM identity của bạn, lúc tạo version | IAM policy của bạn |
| Dịch vụ Lambda | Repository policy trong Amazon ECR |

## 9. Điều kiện tiên quyết

**📘 Theo docs AWS**

Trước khi bắt đầu, bạn cần:

- Một runtime. Xem hướng dẫn tại [Creating a runtime](03-06-02-00-cmr-create.md).
- Một runtime image đã push lên Amazon ECR repository. Xem hướng dẫn tại [Building runtime images](03-06-01-00-cmr-building-images.md).
- AWS CLI, nếu bạn dùng dòng lệnh. Các ví dụ dùng một runtime và một Amazon ECR repository tên `companyphp8` ở `us-east-1`.

## 10. Cấp cho Lambda quyền truy cập Amazon ECR repository

**📘 Theo docs AWS**

Lambda phải đọc được runtime image của bạn từ Amazon ECR. Để cho phép việc này, thêm một repository policy cho Lambda service principal. Bạn chỉ làm việc này một lần cho mỗi repository.

Lambda dùng `ecr:BatchGetImage` và `ecr:GetDownloadUrlForLayer` để đọc image. Lambda còn cần `ecr:DescribeImages` khi các function dùng runtime chạy trên [Lambda Managed Instances](03-15-00-lambda-managed-instances.md).

**Để cấp cho Lambda quyền truy cập Amazon ECR repository (AWS CLI)**

1. Tạo file tên `ecr-policy.json` với nội dung sau:

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Sid": "LambdaReadAccess",
      "Effect": "Allow",
      "Principal": {
        "Service": "lambda.amazonaws.com"
      },
      "Action": [
        "ecr:BatchGetImage",
        "ecr:DescribeImages",
        "ecr:GetDownloadUrlForLayer"
      ],
      "Condition": {
        "StringEquals": {
          "aws:SourceAccount": "123456789012"
        },
        "ArnLike": {
          "aws:SourceArn": "arn:aws:lambda:us-east-1:123456789012:runtime/*"
        }
      }
    }
  ]
}
```

   Các condition giới hạn quyền truy cập cho các runtime trong tài khoản của bạn. Giá trị của `aws:SourceArn` là runtime ARN, không phải runtime version ARN.

2. Chạy lệnh sau để áp dụng policy cho repository:

```bash
aws ecr set-repository-policy \
  --repository-name companyphp8 \
  --policy-text file://ecr-policy.json \
  --region us-east-1
```

Lệnh trả về tên repository và policy. Nếu repository đã có policy, lệnh này thay thế nó. Để giữ các statement hiện tại, hãy thêm statement `LambdaReadAccess` vào policy của bạn thay vì chạy như trên. Xem thêm [Setting a private repository policy statement](https://docs.aws.amazon.com/AmazonECR/latest/userguide/set-repository-policy.html) trong *Amazon Elastic Container Registry User Guide*.

## 11. Tạo runtime version

**📘 Theo docs AWS**

Bạn có thể tạo runtime version bằng Lambda console hoặc AWS CLI. Trước khi dùng version, chờ tới khi nó `ACTIVE`.

### 11.1 Tạo runtime version (console)

**Để tạo runtime version (console)**

1. Mở [trang Runtimes](https://console.aws.amazon.com/lambda/home#/runtimes) của Lambda console.
2. Chọn runtime, rồi chọn tab **Versions**.
3. Chọn **Create version**.
4. Ở **Runtime version name**, nhập tên cho version. Tên version phải là duy nhất trong runtime này.
5. Ở **Image source**, làm một trong các việc sau:
   - Để dùng image trong tài khoản của bạn, đảm bảo **Owned by you** đang được chọn. Chọn **Browse ECR**, rồi chọn Amazon ECR repository và runtime version image.
   - Để dùng image mà tài khoản khác chia sẻ với bạn, chọn **Shared with you**, rồi dán URI của container image.
6. Tùy chọn, nhập **Release notes** cho runtime version.
7. Chọn **Create version**.

Runtime version mới bắt đầu ở trạng thái `CREATING`. Sau khi Lambda nạp và xử lý image Amazon ECR, version chuyển sang trạng thái `ACTIVE` và sẵn sàng để dùng.

### 11.2 Tạo runtime version (AWS CLI)

**Để tạo runtime version (AWS CLI)**

1. (Tùy chọn) Để kiểm tra request mà không tạo version, thêm tùy chọn `--dry-run`:

```bash
aws lambda-core create-runtime-version \
  --runtime-name companyphp8 \
  --name v8.3.1 \
  --image-uri 123456789012.dkr.ecr.us-east-1.amazonaws.com/companyphp8:v8.3.1 \
  --dry-run
```

   Dry run kiểm tra image URI, image có tồn tại không, Lambda có truy cập được nó không, và tên version có hợp lệ và chưa được dùng không. Nếu các kiểm tra đều đạt, lệnh trả về chi tiết của version mà Lambda sẽ tạo, nhưng không tạo version. Dry run không kiểm tra runtime có tồn tại hay không.

2. Để tạo version, chạy lệnh `create-runtime-version`:

```bash
aws lambda-core create-runtime-version \
  --runtime-name companyphp8 \
  --name v8.3.1 \
  --image-uri 123456789012.dkr.ecr.us-east-1.amazonaws.com/companyphp8:v8.3.1 \
  --release-notes "Updates PHP to 8.3.1 and applies the latest OS security patches."
```

   Lệnh dùng các tùy chọn sau:

   - `--runtime-name` – Tên hoặc ARN của runtime.
   - `--name` – Tên của version mới.
   - `--image-uri` – Image URI trong Amazon ECR, có tag hoặc digest.
   - `--release-notes` – (Tùy chọn) Version này thay đổi những gì.

   Ví dụ sau cho thấy output của một image đa kiến trúc. Version đang ở `CREATING`.

```json
{
    "Name": "v8.3.1",
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.1",
    "ResolvedUri": "123456789012.dkr.ecr.us-east-1.amazonaws.com/companyphp8@sha256:9b2c4e7a1d3f5a8c6e0b2d4f6a8c0e2b4d6f8a0c2e4b6d8f0a2c4e6b8d0f2a4c",
    "State": "CREATING",
    "ReleaseNotes": "Updates PHP to 8.3.1 and applies the latest OS security patches.",
    "Platforms": [
        {
            "Architecture": "amd64",
            "Os": "linux",
            "Digest": "sha256:3e5a7c9b1d2f4a6c8e0b1d3f5a7c9e1b3d5f7a9c1e3b5d7f9a1c3e5b7d9f1a3e"
        },
        {
            "Architecture": "arm64",
            "Os": "linux",
            "Digest": "sha256:7c1e3a5b9d2f4c6e8a0b2d4f6c8e0a2b4d6f8c0e2a4b6d8f0c2e4a6b8d0f2c4e"
        }
    ],
    "Compatibility": {
        "IntegrationModels": [
            "RuntimeAPI"
        ],
        "Architectures": [
            "x86_64",
            "arm64"
        ],
        "ManagedInstances": "Supported"
    },
    "Created": "2026-10-05T10:53:38.719Z",
    "LastModified": "2026-10-05T10:53:39.260Z"
}
```

3. Để chờ tới khi version sẵn sàng, chạy lệnh sau:

```bash
aws lambda-core wait runtime-version-active \
  --runtime-name companyphp8 \
  --name v8.3.1
```

   Lệnh kết thúc khi version `ACTIVE`. Nếu version thất bại, lệnh trả về lỗi.

4. Để xác nhận trạng thái, chạy lệnh `get-runtime-version`:

```bash
aws lambda-core get-runtime-version \
  --runtime-name companyphp8 \
  --name v8.3.1 \
  --query State
```

   Bạn sẽ thấy output sau:

```json
"ACTIVE"
```

Khi version `ACTIVE`, bạn có thể test nó bằng một function dùng nó ở mode **Manual**, rồi trỏ alias tới nó. Xem thêm [Bước tiếp theo](#15-bước-tiếp-theo).

### 11.3 Nếu version thất bại

Nếu Lambda không xử lý được image, version chuyển sang trạng thái `FAILED`. Bạn không dùng được version thất bại. Để khắc phục, kiểm tra các điều sau:

- Repository policy cấp cho Lambda permission đọc image. Xem thêm [mục 10](#10-cấp-cho-lambda-quyền-truy-cập-amazon-ecr-repository).
- Image đáp ứng [các yêu cầu về Amazon ECR](#7-yêu-cầu-về-amazon-ecr).
- Image là một runtime image hợp lệ. Xem thêm [Building runtime images](03-06-01-00-cmr-building-images.md).

Sau khi khắc phục, tạo version mới với tên mới. Bạn có thể xóa version thất bại. Tên của nó vẫn bị giữ cho tới khi Lambda xóa vĩnh viễn. Sau đó bạn có thể dùng lại tên. Xem thêm [Deleting and restoring runtimes](03-06-09-cmr-delete.md).

## 12. Xem runtime version

**📘 Theo docs AWS**

Để xem một version, gồm cả các platform của nó, chạy lệnh `get-runtime-version`:

```bash
aws lambda-core get-runtime-version \
  --runtime-name companyphp8 \
  --name v8.3.1
```

Output có cùng các trường như output của `create-runtime-version`.

Để liệt kê mọi version của runtime, chạy lệnh `list-runtime-versions`:

```bash
aws lambda-core list-runtime-versions \
  --runtime-name companyphp8
```

Bạn sẽ thấy output tương tự như sau:

```json
{
    "Items": [
        {
            "Name": "v8.3.1",
            "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.1",
            "ResolvedUri": "123456789012.dkr.ecr.us-east-1.amazonaws.com/companyphp8@sha256:9b2c4e7a1d3f5a8c6e0b2d4f6a8c0e2b4d6f8a0c2e4b6d8f0a2c4e6b8d0f2a4c",
            "State": "ACTIVE",
            "ReleaseNotes": "Updates PHP to 8.3.1 and applies the latest OS security patches.",
            "Compatibility": {
                "IntegrationModels": [
                    "RuntimeAPI"
                ],
                "Architectures": [
                    "x86_64",
                    "arm64"
                ],
                "ManagedInstances": "Supported"
            },
            "Created": "2026-10-05T10:53:38.719Z",
            "LastModified": "2026-10-05T10:53:46.031Z"
        }
    ]
}
```

Output dạng danh sách không có trường `Platforms`. Để xem các platform của một version, dùng `get-runtime-version`.

## 13. Cập nhật release notes

**📘 Theo docs AWS**

Bạn chỉ đổi được release notes của version. Version phải đang `ACTIVE`. Release notes mới thay thế bản cũ.

### Console

**Để cập nhật release notes (console)**

1. Mở [trang Runtimes](https://console.aws.amazon.com/lambda/home#/runtimes) của Lambda console.
2. Chọn runtime, rồi chọn tab **Versions**.
3. Chọn hộp kiểm cạnh runtime version cần cập nhật.
4. Chọn **Version actions**, rồi chọn **Edit release notes**.
5. Trong hộp thoại **Edit release notes for version**, sửa release notes.
6. Chọn **Save**.

### AWS CLI

Để cập nhật release notes, chạy lệnh `update-runtime-version`:

```bash
aws lambda-core update-runtime-version \
  --runtime-name companyphp8 \
  --name v8.3.1 \
  --release-notes "Updates PHP to 8.3.1 and applies OS security patches from October 2026."
```

Output hiển thị release notes mới trong trường `ReleaseNotes`.

## 14. Xóa runtime version

**📘 Theo docs AWS**

Bạn có thể xóa các version không cần. Bạn không thể xóa version khi còn runtime alias trỏ tới nó. Xem thêm [Deleting and restoring runtimes](03-06-09-cmr-delete.md).

## 15. Bước tiếp theo

**📘 Theo docs AWS**

Sau khi runtime version `ACTIVE`, xem các chủ đề sau:

- Để test version bằng một function dùng nó ở mode **Manual**, xem [Using a customer-managed runtime](03-06-03-cmr-using.md).
- Để trỏ runtime alias tới version, xem [Runtime aliases](03-06-02-02-cmr-aliases.md).
- Để rollout version và giám sát nó, xem [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).
