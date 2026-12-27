# Deploying runtimes in multiple Regions

> Nguồn: **AWS Lambda Developer Guide — Deploying runtimes in multiple Regions**
> <https://docs.aws.amazon.com/lambda/latest/dg/cmr-multi-region.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Mô hình tài nguyên theo Region](#1-mô-hình-tài-nguyên-theo-region)
2. [Phân phối runtime image tới các Region](#2-phân-phối-runtime-image-tới-các-region)
3. [Dùng tên nhất quán giữa các Region](#3-dùng-tên-nhất-quán-giữa-các-region)
4. [Rollout bản cập nhật từng Region một](#4-rollout-bản-cập-nhật-từng-region-một)
5. [Tự động hóa deployment nhiều Region](#5-tự-động-hóa-deployment-nhiều-region)
6. [Deploy runtime tới nhiều Region](#6-deploy-runtime-tới-nhiều-region)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Customer-managed runtime, runtime version và runtime alias là tài nguyên theo Region. Để Lambda Event Function ở nhiều AWS Region dùng được một runtime, bạn tạo và quản lý runtime ở từng Region. Chủ đề này dành cho runtime publisher. Nó giải thích cách phân phối runtime image tới các Region, giữ tên tài nguyên nhất quán, và rollout bản cập nhật từng Region một.

Để xem tổng quan về customer-managed runtime, xem [Customer-managed runtimes](03-06-00-runtimes-customer-managed.md).

## 1. Mô hình tài nguyên theo Region

**📘 Theo docs AWS**

Một runtime tồn tại ở đúng một AWS Region. Các runtime version và runtime alias của nó ở cùng Region với runtime. Để dùng runtime ở nhiều Region, tạo runtime, các runtime version và các runtime alias của nó ở từng Region.

Lambda quản lý từng Region độc lập. Khi bạn tạo hoặc cập nhật tài nguyên ở một Region, Lambda không copy thay đổi sang các Region khác. Nhờ vậy, bạn kiểm soát được khi nào mỗi Region nhận bản cập nhật.

Mỗi bản của runtime ở một Region có Amazon Resource Name (ARN) riêng. Region là một phần của ARN, như trong định dạng sau:

```text
arn:aws:lambda:region:account-id:runtime/runtime-name
```

Runtime consumer tham chiếu runtime ở cùng Region với function của họ. Ví dụ, một function ở `eu-west-1` dùng runtime ARN có `eu-west-1`. Để biết thêm về cách consumer cấu hình function, xem [Using a customer-managed runtime](03-06-03-cmr-using.md).

Resource-based policy cũng theo Region. Nếu bạn chia sẻ runtime với tài khoản khác, bạn phải cấp quyền truy cập runtime ở từng Region. Xem thêm [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

## 2. Phân phối runtime image tới các Region

**📘 Theo docs AWS**

Mỗi runtime version tham chiếu một container image trong Amazon Elastic Container Registry (Amazon ECR). Image phải ở cùng Region với runtime. Runtime version không tham chiếu được image ở Region khác. Image có thể ở tài khoản AWS khác, miễn là ở cùng Region.

Vì vậy, bạn phải đưa từng runtime image tới mọi Region mà bạn deploy runtime. Bạn có thể dùng một trong các cách sau:

- **Amazon ECR cross-Region replication (khuyến nghị)** – Bạn push mỗi image một lần lên repository ở Region nguồn. Amazon ECR copy image tới các Region đích. Runtime version ở mỗi Region sau đó tham chiếu image bản sao ở Region đó.
- **Push tới từng Region** – Bạn tự push image lên repository ở từng Region, ví dụ từ build pipeline của bạn. Chúng tôi khuyến nghị push cùng một image tới mọi Region, để một tên version ở đâu cũng chỉ cùng một nội dung runtime.

Với cross-Region replication, Amazon ECR copy image tới các repository cùng tên ở các Region đích. Ghi nhớ các hành vi sau của Amazon ECR:

- Amazon ECR chỉ replicate những image bạn push sau khi cấu hình replication. Nó không replicate các image đã có sẵn trong repository.
- Các repository được replicate có cùng tên ở mọi Region.
- Theo mặc định, Amazon ECR không replicate repository policy. Lambda cần quyền đọc image ở từng Region. Bạn có thể tạo trước repository và policy của nó ở từng Region đích. Bạn cũng có thể dùng repository creation template của Amazon ECR để áp dụng policy cho các repository mà replication tạo ra.
- Hầu hết image được replicate trong chưa tới 30 phút, nhưng replication có thể mất lâu hơn. Xác nhận replication đã xong trước khi tạo runtime version ở Region đích.

Xem thêm [Private image replication in Amazon ECR](https://docs.aws.amazon.com/AmazonECR/latest/userguide/replication.html) trong *Amazon Elastic Container Registry User Guide*. Để biết repository policy mà Lambda yêu cầu, xem [Runtime versions](03-06-02-01-cmr-versions.md).

Bạn phải giữ image ở từng Region trong Amazon ECR khi còn runtime version tham chiếu nó. Áp dụng phí lưu trữ Amazon ECR tiêu chuẩn ở từng Region.

Bạn cũng có thể giữ runtime image trong một tài khoản image trung tâm. Khi đó runtime ở các tài khoản khác dùng được các image này, miễn là mỗi runtime ở cùng Region với image. Ví dụ, một tài khoản trung tâm có thể replicate image tới từng Region. Sau đó các tài khoản runtime publisher tạo runtime version từ bản sao ở Region của họ.

## 3. Dùng tên nhất quán giữa các Region

**📘 Theo docs AWS**

Chúng tôi khuyến nghị dùng cùng tên runtime, tên runtime version và tên runtime alias ở mọi Region. Với tên nhất quán, công cụ tự động hóa và runtime consumer của bạn đoán trước được các ARN. Giữa ARN này và ARN khác chỉ khác Region.

Bảng sau cho thấy ARN của alias `prod` của runtime tên `companyphp8` ở ba Region.

**Runtime alias ARN của cùng runtime ở ba Region**

| Region | Runtime alias ARN |
| --- | --- |
| us-east-1 | arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/prod |
| us-west-2 | arn:aws:lambda:us-west-2:123456789012:runtime/companyphp8/alias/prod |
| eu-west-1 | arn:aws:lambda:eu-west-1:123456789012:runtime/companyphp8/alias/prod |

Dùng cùng tên version cho cùng image ở mọi Region. Ví dụ, nếu runtime version `v8.3.2` dùng một image nào đó ở `us-east-1`, tạo `v8.3.2` từ bản sao của image đó ở mỗi Region khác. Khi đó cùng tên alias và version chỉ cùng nội dung runtime ở mọi Region.

Nếu bạn đặt thông tin vòng đời, chúng tôi khuyến nghị đặt cùng giá trị ở từng Region. Xem thêm [Runtime lifecycle](03-06-08-cmr-lifecycle.md).

## 4. Rollout bản cập nhật từng Region một

**📘 Theo docs AWS**

Vì mỗi Region độc lập, bạn có thể giãn cách một bản cập nhật runtime giữa các Region. Rollout giãn cách giới hạn tác động của một runtime version lỗi trong các Region đã nhận nó. Giãn cách theo Region là một trong nhiều cách rollout an toàn. Xem thêm [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).

Một rollout giãn cách thường theo trình tự sau:

1. Tạo runtime version mới ở mọi Region. Runtime version mới không ảnh hưởng tới function nào cho tới khi có alias trỏ tới nó.
2. Cập nhật alias ở Region đầu tiên. Chúng tôi khuyến nghị bắt đầu với một Region có ít traffic hơn.
3. Chờ một bake period, và giám sát runtime ở Region đó.
4. Nếu runtime khỏe mạnh, cập nhật alias ở Region tiếp theo. Lặp lại cho tới khi mọi Region dùng runtime version mới.

Function nhận bản cập nhật alias ở lần cold start tiếp theo, không phải ngay lập tức. Các execution environment đang chạy giữ runtime version trước đó cho tới khi Lambda thay thế chúng. Chọn bake period đủ dài để các function kịp chuyển sang runtime version mới.

Lambda publish runtime metric ở từng Region riêng biệt. Ở mỗi Region, metric gộp mức sử dụng từ mọi tài khoản và tổ chức dùng runtime. Trước khi tiếp tục sang Region tiếp theo, kiểm tra metric `RuntimeInvocations` và `RuntimeInvocationErrors` ở Region hiện tại. Bạn có thể xem các metric này theo tên runtime, runtime version và runtime alias. Xem thêm [Monitoring customer-managed runtimes](03-06-05-cmr-monitoring.md).

Nếu phát hiện vấn đề, dừng rollout. Để roll back một Region, cập nhật alias ở Region đó trỏ tới runtime version trước đó. Các Region bạn chưa cập nhật không bị ảnh hưởng.

Bạn có thể kết hợp giãn cách theo Region với các alias chia giai đoạn, như `dev`, `test` và `prod`. Ví dụ, trước tiên cập nhật alias `test` ở mọi Region. Sau đó cập nhật alias `prod` từng Region một. Xem thêm [Runtime aliases](03-06-02-02-cmr-aliases.md).

## 5. Tự động hóa deployment nhiều Region

**📘 Theo docs AWS**

Quản lý runtime thủ công ở nhiều Region tốn thời gian và có thể dẫn đến sai sót. Chúng tôi khuyến nghị tự động hóa deployment. Bạn có thể dùng các cách sau:

- **CloudFormation StackSets** – Định nghĩa runtime, runtime version và runtime alias trong một CloudFormation template. Sau đó dùng StackSets để deploy template tới nhiều Region. StackSets có thể deploy tới các Region theo trình tự bạn chỉ định. Xem thêm [Managing stacks across accounts and Regions with StackSets](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/what-is-cfnstacksets.html) trong *AWS CloudFormation User Guide*.
- **Deployment pipeline** – Dùng một pipeline, như pipeline xây bằng AWS CodePipeline và AWS CodeBuild, để chạy từng bước của một bản phát hành. Pipeline có thể build và push image, rồi chờ replication. Sau đó nó tạo runtime version ở từng Region và cập nhật alias từng Region một. Thêm bake period và kiểm tra metric giữa các Region để pipeline tự động dừng nếu phát hiện vấn đề.

Bạn cũng có thể viết script từ các lệnh AWS CLI trong chủ đề này. Để xem ví dụ, xem [Bước 3](#63-bước-3-publish-version-và-cập-nhật-alias-từng-region-một).

## 6. Deploy runtime tới nhiều Region

**📘 Theo docs AWS**

Các quy trình trong mục này deploy một runtime tên `companyphp8` tới các Region `us-east-1`, `us-west-2` và `eu-west-1` trong tài khoản `123456789012`. Region nguồn của runtime image là `us-east-1`. Các quy trình deploy runtime version `v8.3.2` thông qua alias tên `prod`.

Trước khi bắt đầu, đảm bảo bạn có:

- Permission IAM để quản lý runtime, runtime version và runtime alias ở từng Region. Để tạo runtime version, bạn còn cần `ecr:BatchGetImage` và `ecr:GetDownloadUrlForLayer` trên Amazon ECR repository chứa image ở từng Region. Để biết các action cần có, xem [Creating a runtime](03-06-02-00-cmr-create.md), [Runtime versions](03-06-02-01-cmr-versions.md) và [Runtime aliases](03-06-02-02-cmr-aliases.md).
- Permission IAM để cấu hình Amazon ECR replication và để tạo, quản lý repository ở từng Region.
- Một runtime image bạn có thể push lên Amazon ECR. Xem thêm [Building runtime images](03-06-01-00-cmr-building-images.md).

### 6.1 Bước 1: Thiết lập Amazon ECR cross-Region replication

Ở bước này, bạn tạo repository ở từng Region, cấp quyền đọc cho Lambda, và bật replication từ Region nguồn. Bạn chỉ cần làm bước này một lần. Nếu bạn tự push image tới từng Region, hãy tạo các repository và policy, push image tới từng Region, rồi tiếp tục sang bước tiếp theo.

#### Thiết lập replication (AWS CLI)

**Để thiết lập cross-Region replication (AWS CLI)**

1. Lưu repository policy sau thành `lambda-ecr-policy.json`. Policy này cấp cho Lambda quyền đọc các runtime image.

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
          "aws:SourceArn": "arn:aws:lambda:*:123456789012:runtime/*"
        }
      }
    }
  ]
}
```

   Các condition giới hạn quyền truy cập cho các runtime trong tài khoản của bạn. Giá trị của `aws:SourceArn` là runtime ARN, không phải runtime version ARN.

2. Để tạo repository với policy này ở từng Region, chạy script sau. Script chạy các lệnh `create-repository` và `set-repository-policy` ở từng Region.

```bash
for region in us-east-1 us-west-2 eu-west-1; do
  aws ecr create-repository \
    --region "$region" \
    --repository-name companyphp8
  aws ecr set-repository-policy \
    --region "$region" \
    --repository-name companyphp8 \
    --policy-text file://lambda-ecr-policy.json
done
```

   Nếu repository đã tồn tại ở một Region, `create-repository` thất bại với Region đó. Script vẫn áp dụng policy cho repository hiện có.

3. Lưu replication configuration sau thành `replication.json`. Cấu hình này replicate các repository có tên bắt đầu bằng `companyphp8` tới `us-west-2` và `eu-west-1`.

```json
{
  "rules": [
    {
      "destinations": [
        {
          "region": "us-west-2",
          "registryId": "123456789012"
        },
        {
          "region": "eu-west-1",
          "registryId": "123456789012"
        }
      ],
      "repositoryFilters": [
        {
          "filter": "companyphp8",
          "filterType": "PREFIX_MATCH"
        }
      ]
    }
  ]
}
```

4. Để bật replication ở Region nguồn, chạy lệnh `put-replication-configuration`.

```bash
aws ecr put-replication-configuration \
  --region us-east-1 \
  --replication-configuration file://replication.json
```

   Output chứa replication configuration bạn đã chỉ định. Replication configuration áp dụng cho toàn bộ private registry của bạn ở Region nguồn. Nếu registry đã có replication configuration, lệnh này thay thế nó. Hãy thêm các rule hiện có vào `replication.json` trước.

5. Push runtime image, gắn tag `v8.3.2`, lên repository `companyphp8` ở `us-east-1`. Xem thêm [Building runtime images](03-06-01-00-cmr-building-images.md).
6. Để xác nhận image đã được replicate, chạy lệnh `describe-image-replication-status`.

```bash
aws ecr describe-image-replication-status \
  --region us-east-1 \
  --repository-name companyphp8 \
  --image-id imageTag=v8.3.2
```

   Bạn sẽ thấy output tương tự như sau:

```json
{
    "repositoryName": "companyphp8",
    "imageId": {
        "imageDigest": "sha256:4b2a9c1e8f3d7a6b5c0e9d8f7a6b5c4d3e2f1a0b9c8d7e6f5a4b3c2d1e0f9a8b",
        "imageTag": "v8.3.2"
    },
    "replicationStatuses": [
        {
            "region": "us-west-2",
            "registryId": "123456789012",
            "status": "COMPLETE"
        },
        {
            "region": "eu-west-1",
            "registryId": "123456789012",
            "status": "COMPLETE"
        }
    ]
}
```

   Chờ tới khi trạng thái của từng Region đích là `COMPLETE` rồi mới tạo runtime version ở các Region đó.

### 6.2 Bước 2: Tạo runtime ở từng Region

Ở bước này, bạn tạo runtime cùng tên ở từng Region. Bạn chỉ cần làm bước này một lần. Để biết chi tiết về các thuộc tính của runtime, xem [Creating a runtime](03-06-02-00-cmr-create.md).

#### Tạo runtime ở từng Region (AWS CLI)

**Để tạo runtime ở từng Region (AWS CLI)**

1. Để tạo runtime ở từng Region, chạy script sau. Script chạy lệnh `create-runtime` ở từng Region với cùng tên và mô tả.

```bash
for region in us-east-1 us-west-2 eu-west-1; do
  aws lambda-core create-runtime \
    --region "$region" \
    --name companyphp8 \
    --description "PHP 8 runtime with company-approved extensions"
done
```

   Output của mỗi Region có runtime ARN của Region đó. Nếu runtime đã tồn tại ở một Region, lệnh thất bại ở Region đó.

2. Để xác nhận runtime tồn tại ở từng Region, chạy lệnh `get-runtime` ở từng Region.

```bash
for region in us-east-1 us-west-2 eu-west-1; do
  aws lambda-core get-runtime \
    --region "$region" \
    --runtime-name companyphp8 \
    --query Arn \
    --output text
done
```

   Bạn sẽ thấy output tương tự như sau:

```text
arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8
arn:aws:lambda:us-west-2:123456789012:runtime/companyphp8
arn:aws:lambda:eu-west-1:123456789012:runtime/companyphp8
```

Để chia sẻ runtime với tài khoản khác, cập nhật resource-based policy ở từng Region. Xem thêm [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

### 6.3 Bước 3: Publish version và cập nhật alias từng Region một

Ở bước này, bạn tạo runtime version `v8.3.2` ở mọi Region. Sau đó bạn trỏ alias `prod` tới version mới, từng Region một. Lặp lại bước này cho mỗi bản phát hành runtime mới.

Việc tạo trước runtime version ở mọi Region không ảnh hưởng tới function nào. Function chỉ bắt đầu dùng version mới sau khi bạn cập nhật alias. Xem thêm [Runtime versions](03-06-02-01-cmr-versions.md) và [Runtime aliases](03-06-02-02-cmr-aliases.md).

#### Publish và rollout version (AWS CLI)

**Để publish và rollout version ở từng Region (AWS CLI)**

1. Để tạo runtime version ở từng Region, chạy script sau. Script tạo version từ image trong repository của Region đó. Sau đó nó chờ tới khi version `ACTIVE`.

```bash
for region in us-east-1 us-west-2 eu-west-1; do
  aws lambda-core create-runtime-version \
    --region "$region" \
    --runtime-name companyphp8 \
    --name v8.3.2 \
    --image-uri "123456789012.dkr.ecr.$region.amazonaws.com/companyphp8:v8.3.2" \
    --release-notes "Updates PHP to 8.3.2."
  aws lambda-core wait runtime-version-active \
    --region "$region" \
    --runtime-name companyphp8 \
    --name v8.3.2
done
```

   Nếu một version chuyển sang trạng thái `FAILED`, waiter thoát với lỗi. Đừng cập nhật alias ở Region đó. Xem thêm [Runtime versions](03-06-02-01-cmr-versions.md).

2. Để xác nhận trạng thái của version ở từng Region, chạy lệnh `get-runtime-version`.

```bash
for region in us-east-1 us-west-2 eu-west-1; do
  echo -n "$region: "
  aws lambda-core get-runtime-version \
    --region "$region" \
    --runtime-name companyphp8 \
    --name v8.3.2 \
    --query State \
    --output text
done
```

   Bạn sẽ thấy output tương tự như sau:

```text
us-east-1: ACTIVE
us-west-2: ACTIVE
eu-west-1: ACTIVE
```

3. Để cập nhật alias `prod` từng Region một, chạy script sau. Sau mỗi Region, script tạm dừng để bạn kiểm tra metric trước khi tiếp tục.

```bash
for region in us-east-1 us-west-2 eu-west-1; do
  echo "Updating alias prod in $region"
  aws lambda-core update-runtime-alias \
    --region "$region" \
    --runtime-name companyphp8 \
    --name prod \
    --runtime-version v8.3.2
  read -p "Check the RuntimeInvocations and RuntimeInvocationErrors metrics in $region. Press Enter to continue, or Ctrl+C to stop. "
done
```

   Với bản phát hành đầu tiên, alias `prod` chưa tồn tại. Dùng lệnh `create-runtime-alias` với cùng các tham số thay thế. Xem thêm [Runtime aliases](03-06-02-02-cmr-aliases.md).

4. Trong khi script tạm dừng, chờ hết bake period của bạn. Sau đó kiểm tra metric `RuntimeInvocations` và `RuntimeInvocationErrors` của runtime alias ở Region đó. Xem thêm [Monitoring customer-managed runtimes](03-06-05-cmr-monitoring.md).
5. Nếu metric khỏe mạnh, nhấn **Enter** để tiếp tục sang Region tiếp theo. Nếu phát hiện vấn đề, nhấn **Ctrl+C** để dừng rollout.

Trong pipeline production, thay việc tạm dừng thủ công bằng bake period và kiểm tra alarm tự động. Xem thêm [mục 5](#5-tự-động-hóa-deployment-nhiều-region).

#### Roll back một Region

Nếu một Region gặp vấn đề sau khi bạn cập nhật alias, trỏ alias ở Region đó về runtime version trước đó. Function nhận version trước đó ở lần cold start tiếp theo. Các Region khác không bị ảnh hưởng.

**Để roll back alias ở một Region (AWS CLI)**

- Để trỏ alias về version trước đó, chạy lệnh `update-runtime-alias` ở Region bị ảnh hưởng. Ví dụ sau roll back alias `prod` ở `us-west-2` về version `v8.3.1`.

```bash
aws lambda-core update-runtime-alias \
  --region us-west-2 \
  --runtime-name companyphp8 \
  --name prod \
  --runtime-version v8.3.1
```

Roll back từng Region bạn đã cập nhật, nếu cần. Để biết thêm về roll back, xem [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).

### 6.4 Bước 4: Tự động hóa deployment nhiều Region

Sau khi thiết lập replication và tạo runtime ở từng Region, bạn có thể tự động hóa phần còn lại của mỗi bản phát hành. Để xem tổng quan các lựa chọn, xem [mục 5](#5-tự-động-hóa-deployment-nhiều-region).

#### Deploy bằng CloudFormation StackSets

Bạn có thể định nghĩa các tài nguyên runtime trong một CloudFormation template và deploy template tới từng Region bằng StackSets. Để giãn cách rollout, deploy tới từng Region một và giới hạn số deployment đồng thời.

#### Deploy bằng pipeline

Một deployment pipeline cho runtime nhiều Region thường gồm các giai đoạn sau:

1. Build runtime image và push nó lên Amazon ECR ở Region nguồn.
2. Chờ tới khi Amazon ECR replicate image tới từng Region đích.
3. Tạo runtime version ở từng Region, và chờ tới khi từng version `ACTIVE`.
4. Cập nhật alias ở một Region.
5. Chờ một bake period, và kiểm tra metric `RuntimeInvocations` và `RuntimeInvocationErrors` ở Region đó.
6. Lặp lại hai giai đoạn trên cho từng Region còn lại. Dừng và roll back nếu một kiểm tra metric không đạt.

**💡 Giải thích thêm**

Việc nào làm một lần, việc nào lặp lại:

| Việc | Tần suất |
| --- | --- |
| Tạo repository, policy và bật replication | Một lần |
| Tạo runtime ở từng Region | Một lần |
| Tạo version ở mọi Region | Mỗi bản phát hành |
| Cập nhật alias từng Region một | Mỗi bản phát hành |
