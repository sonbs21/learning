# Getting started with GPU-accelerated Event Functions

> Nguồn: **AWS Lambda Developer Guide — Getting started with GPU-accelerated Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-gpu-getting-started.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bước 1: Tạo một capacity provider dùng GPU instance](#1-bước-1-tạo-một-capacity-provider-dùng-gpu-instance)
2. [Bước 2: Build và push container image của function](#2-bước-2-build-và-push-container-image-của-function)
3. [Bước 3: Tạo Lambda Event Function tăng tốc GPU](#3-bước-3-tạo-lambda-event-function-tăng-tốc-gpu)
4. [Bước 4: Publish và invoke](#4-bước-4-publish-và-invoke)
5. [Dọn dẹp](#5-dọn-dẹp)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để chạy Event Function tăng tốc GPU trên AWS Lambda Managed Instances, bạn tạo một capacity provider với các GPU instance type, build một container image từ một GPU base image, tạo một function có accelerator memory trên capacity provider đó, và publish một phiên bản. Trang này hướng dẫn qua bốn bước đó.

**💡 Giải thích thêm**

Trước khi làm, kiểm tra quota EC2 "Running On-Demand G and VT instances": mặc định là 0 nên bước publish sẽ thất bại nếu chưa xin tăng (xem trang [GPU acceleration](03-15-07-00-lambda-managed-instances-gpu.md)).

## 1. Bước 1: Tạo một capacity provider dùng GPU instance

**📘 Theo docs AWS**

> **Lưu ý**
>
> Hướng dẫn này giả định bạn đã có operator role của capacity provider và các VPC resource (subnet và security group). Để tạo chúng, xem [Getting started with Lambda Managed Instances](03-15-01-lambda-managed-instances-getting-started.md).

Tạo một capacity provider cho các function tăng tốc GPU bằng cách liệt kê ít nhất một [GPU instance type được hỗ trợ](03-15-07-00-lambda-managed-instances-gpu.md) trong `AllowedInstanceTypes`. Một capacity provider không thể trộn instance type có GPU và không có GPU, nên hãy dùng một capacity provider riêng cho các function tăng tốc GPU. Để có tính sẵn sàng cao nhất, chỉ định nhiều GPU instance type thuộc nhiều thế hệ. Lambda cố dùng các thế hệ mới hơn và chuyển sang các thế hệ cũ hơn nếu capacity của thế hệ mới không có sẵn.

```bash
aws lambda create-capacity-provider \
  --capacity-provider-name my-gpu-capacity-provider \
  --vpc-config SubnetIds=[$SUBNET_ID],SecurityGroupIds=[$SECURITY_GROUP_ID] \
  --permissions-config CapacityProviderOperatorRoleArn=arn:aws:iam::${ACCOUNT_ID}:role/MyOperatorRole \
  --instance-requirements '{
    "Architectures": ["x86_64"],
    "AllowedInstanceTypes": ["g6.4xlarge", "g5.4xlarge", "g4dn.4xlarge"]
  }'
```

**💡 Giải thích thêm**

Nếu dùng **zsh**, phải đặt giá trị của `--vpc-config` trong dấu nháy kép. Không có nháy, zsh hiểu `[...]` là ký tự đại diện và báo `no matches found`:

```bash
  --vpc-config "SubnetIds=[$SUBNET_ID],SecurityGroupIds=[$SECURITY_GROUP_ID]" \
```

## 2. Bước 2: Build và push container image của function

**📘 Theo docs AWS**

Function tăng tốc GPU cần deployment package dạng container image. Lambda cung cấp các container base image hỗ trợ GPU trong [Amazon ECR Public Gallery](https://gallery.ecr.aws/lambda), có cài sẵn các thư viện GPU gồm CUDA, PyTorch, vLLM và SGLang. Bạn có thể bắt đầu từ một GPU base image của Lambda rồi thêm code handler và dependency, hoặc tự build image từ đầu bằng Lambda runtime interface client. Để biết thêm thông tin, xem [GPU base images](03-15-07-04-lambda-managed-instances-gpu-base-images.md).

Dockerfile sau dùng base image PyTorch, tải trọng số model ResNet-18 lúc build, và copy handler vào. Dockerfile lưu trọng số vào image tại `/opt/model`, nên function nạp chúng từ đó và không tải gì khi khởi động. Image ở chế độ chỉ đọc khi function chạy, và `/tmp` là thư mục duy nhất ghi được. Hãy để mọi thứ mà code ghi lúc chạy, như model cache, dưới `/tmp`.

Để giảm thời gian khởi động, chúng tôi khuyến nghị lưu các artifact lớn, như trọng số model, bên ngoài container image. Để biết thêm thông tin, xem [Optimizing startup time for GPU-accelerated functions](03-15-07-05-lambda-managed-instances-gpu-startup.md).

Dockerfile:

```dockerfile
FROM public.ecr.aws/lambda/deep-learning-containers/pytorch:cuda

RUN mkdir -p /opt/model && python3 -c "import torch; from torchvision import models; \
    torch.save(models.resnet18(weights=models.ResNet18_Weights.DEFAULT).state_dict(), '/opt/model/resnet18.pth')" \
    && rm -rf /tmp/torch

COPY handler.py /var/task/
CMD ["handler.handler"]
```

File `handler.py` nạp trọng số ResNet-18 từ image lên GPU trong lúc khởi tạo và chạy một lần inference cho mỗi invocation trên một tensor mẫu:

```python
import torch
from torchvision import models

model = models.resnet18()
model.load_state_dict(torch.load("/opt/model/resnet18.pth", map_location="cpu", weights_only=True))
model = model.cuda().eval()

def handler(event, context):
    x = torch.randn(1, 3, 224, 224, device="cuda")   # image-shaped tensor
    with torch.inference_mode():
        logits = model(x)
    return {"device": str(logits.device), "top_class_index": int(logits.argmax(1))}
```

Sau đó, làm theo các lệnh dưới đây để tạo một Amazon Elastic Container Registry (Amazon ECR) repository, build image và push nó lên repository.

```bash
aws ecr create-repository --repository-name my-gpu-image --region ${REGION}

aws ecr get-login-password --region ${REGION} | \
  docker login --username AWS --password-stdin ${ACCOUNT_ID}.dkr.ecr.${REGION}.amazonaws.com

docker build -t my-gpu-image .
docker tag my-gpu-image:latest ${ACCOUNT_ID}.dkr.ecr.${REGION}.amazonaws.com/my-gpu-image:latest
docker push ${ACCOUNT_ID}.dkr.ecr.${REGION}.amazonaws.com/my-gpu-image:latest
```

**💡 Giải thích thêm**

Image ở đây là x86_64. Nếu build trên máy Arm (như Mac dòng M), thêm `--platform linux/amd64` vào `docker build`.

## 3. Bước 3: Tạo Lambda Event Function tăng tốc GPU

**📘 Theo docs AWS**

Khi tạo một function tăng tốc GPU, chỉ định accelerator memory (GPU VRAM) mà workload cần bằng field `AcceleratorConfig`:

```bash
aws lambda create-function \
  --function-name my-gpu-function \
  --package-type Image \
  --code ImageUri=${ACCOUNT_ID}.dkr.ecr.${REGION}.amazonaws.com/my-gpu-image:latest \
  --role arn:aws:iam::${ACCOUNT_ID}:role/MyLambdaExecutionRole \
  --architectures x86_64 \
  --memory-size 10240 \
  --timeout 900 \
  --ephemeral-storage Size=32768 \
  --accelerator-config '{"AcceleratorMemorySize":16}' \
  --capacity-provider-config LambdaManagedInstancesCapacityProviderConfig={CapacityProviderArn=arn:aws:lambda:${REGION}:${ACCOUNT_ID}:capacity-provider:my-gpu-capacity-provider}
```

Khi đặt các tham số này, hãy lưu ý các điểm sau:

- **Timeout** – `--timeout` đặt thời lượng tối đa của một invocation. Trên Lambda Managed Instances, nó cũng quyết định timeout khởi tạo, là giá trị lớn hơn giữa 130 giây và function timeout, tối đa 15 phút. Hãy đặt đủ dài cho việc khởi tạo và invocation của workload. Để biết thêm thông tin, xem [Understanding the Lambda Managed Instances execution environment](03-15-02-06-lambda-managed-instances-execution-environment.md).
- **Ephemeral storage** – Đặt `--ephemeral-storage` (`/tmp`) đủ lớn cho nhu cầu lưu trữ của workload. Function tăng tốc GPU chạy trên các EC2 instance có storage NVMe, đi kèm không tính thêm phí. Mặc định là 512 MB và tối đa là 32.768 MB. Để biết thêm thông tin, xem mục [Limits](03-15-07-00-lambda-managed-instances-gpu.md).
- **Kích thước bộ nhớ** – Đặt `--memory-size` theo bộ nhớ máy chủ mà function cần. Lambda dành một phần bộ nhớ hệ thống của mỗi instance cho các thao tác quản lý. Hãy chọn instance type có đủ bộ nhớ cho function cộng với phần dành riêng này.

**💡 Giải thích thêm**

AWS CLI 2.32.21 chưa có `--accelerator-config`. Nếu CLI báo tùy chọn không hợp lệ, hãy cập nhật AWS CLI.

## 4. Bước 4: Publish và invoke

**📘 Theo docs AWS**

Giống các function khác trên Lambda Managed Instances, hãy publish một phiên bản để deploy function tăng tốc GPU lên capacity provider. Ví dụ này dùng `$LATEST.PUBLISHED`, deploy code mới nhất của bạn mà không cần phiên bản đánh số. Với các workload cần rollout có kiểm soát, hoặc có invocation chạy nhiều phút, bạn có thể dùng phiên bản đánh số với [weighted alias](03-07-14-02-configuring-alias-routing.md) để chuyển traffic giữa các phiên bản. Để biết thêm về best practice khi deploy, xem [Deployment best practices for GPU-accelerated functions](03-15-07-08-lambda-managed-instances-gpu-best-practices.md).

> **Lưu ý**
>
> Lambda duy trì GPU capacity cho từng phiên bản active. Để giải phóng capacity cho phiên bản mới, hãy xóa hoặc vô hiệu hóa các phiên bản bạn không còn dùng.

```bash
aws lambda publish-version --function-name my-gpu-function --publish-to LATEST_PUBLISHED
```

Sau khi thao tác publish hoàn tất và phiên bản đã active, invoke function:

```bash
aws lambda invoke \
  --function-name my-gpu-function \
  --cli-binary-format raw-in-base64-out \
  --payload '{}' \
  response.json
```

> **Lưu ý**
>
> Lệnh này không chỉ định phiên bản. Khi bạn invoke một function trên Lambda Managed Instances mà không có phiên bản hoặc alias, Lambda invoke phiên bản `$LATEST.PUBLISHED`.

## 5. Dọn dẹp

**📘 Theo docs AWS**

Để tránh phát sinh phí, hãy xóa các resource bạn đã tạo:

1. Xóa function:

```bash
aws lambda delete-function --function-name my-gpu-function
```

2. Xóa capacity provider:

```bash
aws lambda delete-capacity-provider --capacity-provider-name my-gpu-capacity-provider
```

3. Xóa Amazon ECR repository:

```bash
aws ecr delete-repository --repository-name my-gpu-image --force --region ${REGION}
```

**💡 Giải thích thêm**

GPU instance đắt hơn instance thường nhiều lần và tính tiền cả khi không có request, nên hãy xác nhận capacity provider đã xóa xong bằng `aws lambda list-capacity-providers`.
