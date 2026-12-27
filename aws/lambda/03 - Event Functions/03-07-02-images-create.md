# Create a Lambda Event Function using a container image

> Nguồn: **AWS Lambda Developer Guide — Create a Lambda Event Function using a container image**
> <https://docs.aws.amazon.com/lambda/latest/dg/images-create.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** trang gốc có hai danh sách link tới trang container image của từng ngôn ngữ (mục 2 và mục 5). Bản dịch chỉ giữ link của Java.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Yêu cầu](#1-yêu-cầu)
2. [Dùng AWS base image cho Lambda](#2-dùng-aws-base-image-cho-lambda)
3. [Dùng AWS OS-only base image](#3-dùng-aws-os-only-base-image)
4. [Dùng base image không phải của AWS](#4-dùng-base-image-không-phải-của-aws)
5. [Runtime interface client](#5-runtime-interface-client)
6. [Permission cho Amazon ECR](#6-permission-cho-amazon-ecr)
7. [Vòng đời của function](#7-vòng-đời-của-function)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Code của AWS Lambda function gồm script hoặc chương trình đã biên dịch cùng các dependency của chúng. Bạn dùng một *deployment package* để deploy code function lên Lambda. Lambda hỗ trợ hai loại deployment package: container image và file nén .zip.

Có ba cách build container image cho Lambda function:

- [Dùng AWS base image cho Lambda](#2-dùng-aws-base-image-cho-lambda)

  Các [AWS base image](#2-dùng-aws-base-image-cho-lambda) có sẵn một language runtime, một runtime interface client để quản lý tương tác giữa Lambda và code function, và một runtime interface emulator để test cục bộ.

- [Dùng AWS OS-only base image](#3-dùng-aws-os-only-base-image)

  Các [AWS OS-only base image](https://gallery.ecr.aws/lambda/provided) chứa một bản phân phối Amazon Linux và [runtime interface emulator](https://github.com/aws/aws-lambda-runtime-interface-emulator/). Các image này thường được dùng để tạo container image cho ngôn ngữ biên dịch, như [Go](https://docs.aws.amazon.com/lambda/latest/dg/go-image.html#go-image-provided) và [Rust](https://docs.aws.amazon.com/lambda/latest/dg/lambda-rust.html), và cho ngôn ngữ hoặc phiên bản ngôn ngữ mà Lambda không cung cấp base image, như Node.js 19. Bạn cũng có thể dùng OS-only base image để triển khai một [custom runtime](03-06-01-03-00-runtimes-custom.md). Để image tương thích với Lambda, bạn phải đưa một [runtime interface client](#5-runtime-interface-client) cho ngôn ngữ của bạn vào image.

- [Dùng base image không phải của AWS](#4-dùng-base-image-không-phải-của-aws)

  Bạn có thể dùng base image khác từ một container registry khác, như Alpine Linux hoặc Debian. Bạn cũng có thể dùng custom image do tổ chức của bạn tạo. Để image tương thích với Lambda, bạn phải đưa một [runtime interface client](#5-runtime-interface-client) cho ngôn ngữ của bạn vào image.

> **Mẹo**
>
> Để giảm thời gian các Lambda container function chuyển sang active, xem [Use multi-stage builds](https://docs.docker.com/build/building/multi-stage/) trong tài liệu Docker. Để build container image hiệu quả, làm theo [Best practices for writing Dockerfiles](https://docs.docker.com/develop/develop-images/dockerfile_best-practices/).

Để tạo Lambda function từ container image, build image trên máy của bạn và upload nó lên một Amazon Elastic Container Registry (Amazon ECR) repository. Nếu bạn dùng container image do một người bán trên [AWS Marketplace](https://docs.aws.amazon.com/marketplace/latest/userguide/container-based-products.html) cung cấp, trước tiên bạn cần clone image về private Amazon ECR repository của mình. Sau đó, chỉ định repository URI khi tạo function. Amazon ECR repository phải ở cùng AWS Region với Lambda function. Bạn có thể tạo function bằng image ở tài khoản AWS khác, miễn là image ở cùng Region với Lambda function. Xem thêm [Permission Amazon ECR khác tài khoản](#62-permission-amazon-ecr-khác-tài-khoản).

> **Lưu ý**
>
> Lambda không hỗ trợ Amazon ECR FIPS endpoint cho container image. Nếu repository URI của bạn có `ecr-fips`, bạn đang dùng FIPS endpoint. Ví dụ: `111122223333.dkr.ecr-fips.us-east-1.amazonaws.com`.

Trang này giải thích các loại base image và yêu cầu để tạo container image tương thích với Lambda.

> **Lưu ý**
>
> Bạn không thể đổi [loại deployment package](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html#lambda-CreateFunction-request-PackageType) (.zip hoặc container image) của function hiện có. Ví dụ, bạn không thể chuyển một function container image sang dùng file nén .zip. Bạn phải tạo function mới.

**💡 Giải thích thêm**

| Loại base image | Có sẵn language runtime | Bạn phải thêm runtime interface client |
| --- | --- | --- |
| AWS base image | Có | Không, đã có sẵn |
| AWS OS-only base image | Không | Có |
| Không phải của AWS | Trang này không nêu | Có |

## 1. Yêu cầu

**📘 Theo docs AWS**

Cài đặt [AWS CLI version 2](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html) và [Docker CLI](https://docs.docker.com/get-docker). Ngoài ra, lưu ý các yêu cầu sau:

- Container image phải triển khai [Lambda runtime API](03-06-01-03-01-runtimes-api.md). Các [runtime interface client](#5-runtime-interface-client) mã nguồn mở của AWS đã triển khai API này. Bạn có thể thêm runtime interface client vào base image bạn thích để nó tương thích với Lambda.
- Container image phải chạy được trên file system read-only. Code function của bạn có thể truy cập một thư mục `/tmp` ghi được, có dung lượng từ 512 MB đến 10.240 MB, theo bước 1 MB.
- User mặc định của Lambda phải đọc được mọi file cần để chạy code function. Lambda tuân theo các best practice bảo mật bằng cách định nghĩa một Linux user mặc định với permission tối thiểu. Nghĩa là bạn không cần chỉ định [USER](https://docs.docker.com/reference/dockerfile/#user) trong Dockerfile. Kiểm tra rằng code ứng dụng của bạn không phụ thuộc vào những file mà các Linux user khác bị hạn chế chạy.
- Lambda chỉ hỗ trợ container image dựa trên Linux.
- Lambda cung cấp base image đa kiến trúc. Tuy nhiên, image bạn build cho function chỉ được nhắm tới một kiến trúc. Lambda không hỗ trợ function dùng container image đa kiến trúc.

## 2. Dùng AWS base image cho Lambda

**📘 Theo docs AWS**

Bạn có thể dùng một trong các [AWS base image](https://gallery.ecr.aws/lambda/) cho Lambda để build container image cho code function. Các base image có sẵn language runtime và các thành phần khác cần để chạy container image trên Lambda. Bạn thêm code function và dependency vào base image rồi đóng gói thành container image.

AWS định kỳ cung cấp bản cập nhật cho các AWS base image cho Lambda. Nếu Dockerfile có tên image trong thuộc tính FROM, Docker client của bạn pull phiên bản mới nhất của image từ [Amazon ECR repository](https://gallery.ecr.aws/lambda/). Để dùng base image đã cập nhật, bạn phải build lại container image và [cập nhật code function](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-code.html).

Các base image Node.js 20, Python 3.12, Java 21, .NET 8, Ruby 3.3 trở lên dựa trên [Amazon Linux 2023 minimal container image](https://docs.aws.amazon.com/linux/al2023/ug/minimal-container.html). Các base image cũ hơn dùng Amazon Linux 2. AL2023 có một số ưu điểm so với Amazon Linux 2, gồm deployment footprint nhỏ hơn và phiên bản mới hơn của các thư viện như `glibc`.

Các image dựa trên AL2023 dùng `microdnf` (symlink thành `dnf`) làm package manager thay cho `yum`, package manager mặc định trong Amazon Linux 2. `microdnf` là một bản triển khai độc lập của `dnf`. Để xem danh sách package có trong các image dựa trên AL2023, xem các cột **Minimal Container** trong [Comparing packages installed on Amazon Linux 2023 Container Images](https://docs.aws.amazon.com/linux/al2023/ug/al2023-container-image-types.html). Để biết thêm về khác biệt giữa AL2023 và Amazon Linux 2, xem [Introducing the Amazon Linux 2023 runtime for AWS Lambda](https://aws.amazon.com/blogs/compute/introducing-the-amazon-linux-2023-runtime-for-aws-lambda/) trên AWS Compute Blog.

> **Lưu ý**
>
> Để chạy image dựa trên AL2023 trên máy của bạn, kể cả với AWS Serverless Application Model (AWS SAM), bạn phải dùng Docker phiên bản 20.10.10 trở lên.

Để build container image bằng AWS base image cho Java, xem [hướng dẫn cho Java](03-04-05-03-java-image.md).

## 3. Dùng AWS OS-only base image

**📘 Theo docs AWS**

Các [AWS OS-only base image](https://gallery.ecr.aws/lambda/provided) chứa một bản phân phối Amazon Linux và [runtime interface emulator](https://github.com/aws/aws-lambda-runtime-interface-emulator/). Các image này thường được dùng để tạo container image cho ngôn ngữ biên dịch, như [Go](https://docs.aws.amazon.com/lambda/latest/dg/go-image.html#go-image-provided) và [Rust](https://docs.aws.amazon.com/lambda/latest/dg/lambda-rust.html), và cho ngôn ngữ hoặc phiên bản ngôn ngữ mà Lambda không cung cấp base image, như Node.js 19. Bạn cũng có thể dùng OS-only base image để triển khai một [custom runtime](03-06-01-03-00-runtimes-custom.md). Để image tương thích với Lambda, bạn phải đưa một [runtime interface client](#5-runtime-interface-client) cho ngôn ngữ của bạn vào image.

| Tag | Runtime | Hệ điều hành | Dockerfile | Deprecation |
| --- | --- | --- | --- | --- |
| al2023 | OS-only Runtime | Amazon Linux 2023 | [Dockerfile cho OS-only Runtime trên GitHub](https://github.com/aws/aws-lambda-base-images/blob/provided.al2023/Dockerfile.provided.al2023) | 30/06/2029 |

Amazon Elastic Container Registry Public Gallery: [gallery.ecr.aws/lambda/provided](https://gallery.ecr.aws/lambda/provided)

## 4. Dùng base image không phải của AWS

**📘 Theo docs AWS**

Lambda hỗ trợ mọi image tuân theo một trong các định dạng image manifest sau:

- Docker image manifest V2, schema 2 (dùng với Docker phiên bản 1.10 trở lên)
- Open Container Initiative (OCI) Specifications (v1.0.0 trở lên)

Lambda hỗ trợ kích thước image chưa nén tối đa 10 GB, gồm mọi layer.

> **Lưu ý**
>
> - Để image tương thích với Lambda, bạn phải đưa một [runtime interface client](#5-runtime-interface-client) cho ngôn ngữ của bạn vào image.
> - Để đạt hiệu năng tối ưu, giữ kích thước image manifest dưới 25.400 byte. Để giảm kích thước image manifest, giảm tối đa số layer trong image và giảm annotation.

## 5. Runtime interface client

**📘 Theo docs AWS**

Nếu bạn dùng [OS-only base image](#3-dùng-aws-os-only-base-image) hoặc một base image khác, bạn phải đưa một runtime interface client vào image. Runtime interface client phải mở rộng [Lambda runtime API](03-06-01-03-01-runtimes-api.md), API quản lý tương tác giữa Lambda và code function. AWS cung cấp runtime interface client mã nguồn mở cho Node.js, Python, [Java](03-04-05-03-java-image.md), .NET, Go, Ruby và Rust.

Nếu bạn dùng ngôn ngữ không có runtime interface client do AWS cung cấp, bạn phải tự tạo.

## 6. Permission cho Amazon ECR

**📘 Theo docs AWS**

Trước khi tạo Lambda function từ container image, bạn phải build image trên máy của bạn và upload nó lên một Amazon ECR repository. Khi tạo function, chỉ định Amazon ECR repository URI.

Đảm bảo permission của user hoặc role tạo function gồm `GetRepositoryPolicy`, `SetRepositoryPolicy`, `BatchGetImage` và `GetDownloadUrlForLayer`.

Ví dụ, dùng IAM console để tạo một role với policy sau:

```json
{
  "Version":"2012-10-17",		 	 	 
  "Statement": [
    {
      "Sid": "VisualEditor0",
      "Effect": "Allow",
      "Action": [
        "ecr:SetRepositoryPolicy",
        "ecr:GetRepositoryPolicy",
        "ecr:BatchGetImage",
        "ecr:GetDownloadUrlForLayer"
      ],
      "Resource": "arn:aws:ecr:us-east-1:111122223333:repository/hello-world"
    }
  ]
}
```

Permission mà Lambda cần để lấy container image của bạn phụ thuộc vào việc Amazon ECR repository ở cùng tài khoản AWS với function hay ở tài khoản khác. Các mục sau giải thích yêu cầu cho từng trường hợp.

> **Lưu ý**
>
> Trong IAM, truy cập cùng tài khoản chỉ cần một bên cấp permission – hoặc identity-based policy (trên role) hoặc resource-based policy (trên Amazon ECR repository). Truy cập khác tài khoản cần cả hai bên cấp permission – identity-based policy trên role ở tài khoản sử dụng VÀ resource-based policy trên Amazon ECR repository ở tài khoản sở hữu đều phải cho phép action đó.

### 6.1 Policy của Amazon ECR repository cùng tài khoản

Với function ở cùng tài khoản với container image trong Amazon ECR, bạn có thể cấp quyền cho Lambda qua identity-based policy trên execution role hoặc resource-based policy trên Amazon ECR repository. Chỉ cần một bên cho phép truy cập.

Nếu bạn chọn dùng Amazon ECR repository policy, thêm các permission `ecr:BatchGetImage` và `ecr:GetDownloadUrlForLayer`. Ví dụ sau cho thấy policy tối thiểu:

```
{
        "Sid": "LambdaECRImageRetrievalPolicy",
        "Effect": "Allow",
        "Principal": {
          "Service": "lambda.amazonaws.com"
        },
        "Action": [
          "ecr:BatchGetImage",
          "ecr:GetDownloadUrlForLayer"
        ]
    }
```

Để biết thêm về permission của Amazon ECR repository, xem [Private repository policies](https://docs.aws.amazon.com/AmazonECR/latest/userguide/repository-policies.html) trong *Amazon Elastic Container Registry User Guide*.

Nếu Amazon ECR repository không có các permission này, Lambda cố tự động thêm chúng. Lambda chỉ thêm được permission nếu principal gọi Lambda có permission `ecr:getRepositoryPolicy` và `ecr:setRepositoryPolicy`.

Để xem hoặc sửa permission của Amazon ECR repository, làm theo hướng dẫn trong [Setting a private repository policy statement](https://docs.aws.amazon.com/AmazonECR/latest/userguide/set-repository-policy.html) trong *Amazon Elastic Container Registry User Guide*.

### 6.2 Permission Amazon ECR khác tài khoản

Khi function ở một tài khoản dùng container image từ Amazon ECR repository ở tài khoản khác, cả hai bên phải cấp quyền truy cập. Identity-based policy trên role ở tài khoản sử dụng phải cho phép `ecr:BatchGetImage` và `ecr:GetDownloadUrlForLayer`, và resource-based policy trên Amazon ECR repository ở tài khoản sở hữu cũng phải cho phép các action này.

Trong ví dụ sau, [Amazon ECR repository permissions policy](https://docs.aws.amazon.com/AmazonECR/latest/userguide/set-repository-policy.html) của bạn cần các statement sau để cấp quyền cho tài khoản số 123456789012.

- **CrossAccountPermission** – Cho phép tài khoản 123456789012 tạo và cập nhật Lambda function dùng image từ ECR repository này.
- **LambdaECRImageCrossAccountRetrievalPolicy** – Lambda cuối cùng sẽ đặt trạng thái của function thành inactive nếu nó không được gọi trong thời gian dài. Statement này cần có để Lambda lấy được container image nhằm tối ưu và cache, thay mặt cho function mà 123456789012 sở hữu.

**Ví dụ — Thêm permission khác tài khoản vào repository**

```json
{
  "Version":"2012-10-17",		 	 	 
  "Statement": [
    {
      "Sid": "CrossAccountPermission",
      "Effect": "Allow",
      "Action": [
        "ecr:BatchGetImage",
        "ecr:GetDownloadUrlForLayer"
      ],
      "Principal": {
        "AWS": "arn:aws:iam::123456789012:root"
      },
      "Resource": "arn:aws:ecr:us-east-1:123456789012:repository/example-lambda-repository"
    },
    {
      "Sid": "LambdaECRImageCrossAccountRetrievalPolicy",
      "Effect": "Allow",
      "Action": [
        "ecr:BatchGetImage",
        "ecr:GetDownloadUrlForLayer"
      ],
      "Principal": {
        "Service": "lambda.amazonaws.com"
      },
      "Condition": {
        "ArnLike": {
          "aws:sourceARN": "arn:aws:lambda:us-east-1:123456789012:function:*"
        }
      },
      "Resource": "arn:aws:ecr:us-east-1:123456789012:repository/example-lambda-repository"
    }
  ]
}
```

Để cấp quyền cho nhiều tài khoản, bạn thêm các account ID vào danh sách Principal trong policy `CrossAccountPermission` và vào danh sách đánh giá Condition trong `LambdaECRImageCrossAccountRetrievalPolicy`.

Nếu bạn làm việc với nhiều tài khoản trong một AWS Organization, chúng tôi khuyến nghị liệt kê từng account ID trong ECR permissions policy. Cách này phù hợp với best practice bảo mật của AWS là đặt permission hẹp trong IAM policy.

Ngoài Amazon ECR repository policy, user hoặc role tạo function cũng phải có permission `BatchGetImage` và `GetDownloadUrlForLayer` trong identity-based policy của họ.

## 7. Vòng đời của function

**📘 Theo docs AWS**

Sau khi bạn upload container image mới hoặc đã cập nhật, Lambda tối ưu image trước khi function xử lý được invocation. Quá trình tối ưu có thể mất vài giây. Function ở trạng thái `Pending` cho tới khi quá trình hoàn thành, rồi trạng thái chuyển sang `Active`. Bạn không thể gọi function cho tới khi nó ở trạng thái `Active`.

Nếu function không được gọi trong nhiều tuần, Lambda thu hồi bản đã tối ưu của nó, và function chuyển sang trạng thái `Inactive`. Để kích hoạt lại function, bạn phải gọi nó. Lambda từ chối invocation đầu tiên và function chuyển sang trạng thái `Pending` cho tới khi Lambda tối ưu lại image. Sau đó function trở lại trạng thái `Active`.

Lambda định kỳ lấy container image tương ứng từ Amazon ECR repository. Nếu container image đó không còn trên Amazon ECR hoặc permission bị thu hồi, function chuyển sang trạng thái `Failed`, và Lambda trả về lỗi cho mọi function invocation.

Bạn có thể dùng Lambda API để lấy thông tin về trạng thái của function. Xem thêm [Lambda Event Function states](03-08-06-functions-states.md).

**💡 Giải thích thêm**

```text
Upload image ──► Pending ──(tối ưu xong)──► Active
                    ▲                          │
                    │ gọi function             │ nhiều tuần không được gọi
                    │ (lần gọi đầu bị từ chối) ▼
                    └────────────────────── Inactive

Image bị xóa hoặc mất permission ──► Failed (mọi invocation đều lỗi)
```
