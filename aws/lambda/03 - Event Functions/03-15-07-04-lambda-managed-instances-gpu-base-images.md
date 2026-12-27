# GPU base images for Lambda Managed Instances

> Nguồn: **AWS Lambda Developer Guide — GPU base images for Lambda Managed Instances**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-gpu-base-images.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các image có sẵn](#1-các-image-có-sẵn)
2. [Base](#2-base)
3. [CuPy](#3-cupy)
4. [PyTorch](#4-pytorch)
5. [vLLM](#5-vllm)
   - [5.1. Tích hợp với model huấn luyện sẵn](#51-tích-hợp-với-model-huấn-luyện-sẵn)
   - [5.2. Stream model và ephemeral storage](#52-stream-model-và-ephemeral-storage)
   - [5.3. Handler tùy chỉnh](#53-handler-tùy-chỉnh)
6. [SGLang](#6-sglang)
7. [Tự build base image](#7-tự-build-base-image)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda cung cấp các container base image mà bạn có thể dùng để build function tăng tốc GPU trên Lambda Managed Instances. Mỗi image gồm các thư viện CUDA runtime, framework mà image mang tên (như PyTorch, vLLM hoặc SGLang) cùng các dependency của nó, và [Lambda runtime interface client](03-05-04-runtimes-open-source.md).

> **Lưu ý**
>
> Các GPU base image của Lambda duy trì tính tương thích với NVIDIA GPU driver trên các instance. Chúng tôi khuyến nghị build function tăng tốc GPU từ các image này, trừ khi workload của bạn dùng ngôn ngữ hoặc framework mà chúng không cung cấp.

**💡 Giải thích thêm**

| Muốn | Chọn image |
| --- | --- |
| Chạy LLM mà không viết code | `vllm:cuda` hoặc `sglang:cuda` |
| Chạy model hình ảnh, âm thanh bằng PyTorch | `pytorch:cuda` |
| Tính toán mảng kiểu NumPy | `cupy:cuda` |
| Thư viện CUDA riêng | `base:cuda` |

## 1. Các image có sẵn

**📘 Theo docs AWS**

Lambda publish các GPU base image trong [Amazon ECR Public Gallery](https://gallery.ecr.aws/lambda) tại `public.ecr.aws/lambda/deep-learning-containers/<framework>:<tag>`.

| Image | Framework : Tag | Bao gồm |
| --- | --- | --- |
| Base | base:cuda | CUDA toolkit |
| CuPy | cupy:cuda | CuPy, CUDA toolkit |
| PyTorch | pytorch:cuda | PyTorch, cuDNN, torchvision, FFmpeg, s3torchconnector, CUDA toolkit |
| vLLM | vllm:cuda | vLLM inference server, PyTorch, Transformers, s3torchconnector, CUDA toolkit |
| SGLang | sglang:cuda | SGLang inference server, PyTorch, Transformers, s3torchconnector, CUDA toolkit |

## 2. Base

**📘 Theo docs AWS**

Image `base:cuda` là một image tối giản gồm CUDA toolkit và Lambda Python runtime. Dùng image này khi bạn dùng các CUDA kernel tùy chỉnh hoặc các framework mà những base image khác của Lambda không có (như GROMACS hoặc Blender). Dockerfile sau cho thấy cách thêm package của bạn vào `base:cuda`.

```dockerfile
FROM public.ecr.aws/lambda/deep-learning-containers/base:cuda

RUN dnf install -y gcc gcc-c++ cmake make && dnf clean all
RUN pip install --no-cache-dir your-custom-package

WORKDIR /var/task
COPY handler.py .
CMD ["handler.handler"]
```

## 3. CuPy

**📘 Theo docs AWS**

Image `cupy:cuda` dành cho tính toán số học tăng tốc GPU với giao diện tương thích NumPy. Dùng image CuPy cho các workload hưởng lợi từ phép toán mảng tăng tốc GPU và không cần một framework ML đầy đủ. Các use case phổ biến gồm tính toán khoa học, xử lý tín hiệu và mô hình tài chính. Dockerfile sau cho thấy cách thêm một handler tùy chỉnh vào base image này.

```dockerfile
FROM public.ecr.aws/lambda/deep-learning-containers/cupy:cuda

WORKDIR /var/task
COPY handler.py .
CMD ["handler.handler"]
```

Code handler sau dùng CuPy để định giá quyền chọn bằng phương pháp Monte Carlo.

```python
import cupy as cp
import math

def handler(event, context):
  # Option parameters from the request
  spot = event.get("spot_price", 100.0)
  strike = event.get("strike_price", 105.0)
  rate = event.get("risk_free_rate", 0.05)
  volatility = event.get("volatility", 0.2)
  expiry = event.get("years_to_expiry", 1.0)
  n_simulations = event.get("simulations", 10_000_000)

  # Monte Carlo simulation on GPU
  z = cp.random.standard_normal(n_simulations, dtype=cp.float32)
  price_at_expiry = spot * cp.exp(
      (rate - 0.5 * volatility ** 2) * expiry + volatility * math.sqrt(expiry) * z
  )

  # European call option payoff
  payoffs = cp.maximum(price_at_expiry - strike, 0)
  call_price = float(cp.exp(-rate * expiry) * cp.mean(payoffs))

  # European put option payoff
  put_payoffs = cp.maximum(strike - price_at_expiry, 0)
  put_price = float(cp.exp(-rate * expiry) * cp.mean(put_payoffs))

  return {
      "call_price": round(call_price, 4),
      "put_price": round(put_price, 4),
      "simulations": n_simulations,
      "spot": spot,
      "strike": strike,
  }
```

## 4. PyTorch

**📘 Theo docs AWS**

Image `pytorch:cuda` có thể dùng cho ML inference đa mục đích với PyTorch và CUDA, như phân loại hình ảnh, phát hiện đối tượng, tổng hợp giọng nói và diffusion model, hoặc cho LLM inference khi bạn cần kiểm soát hoàn toàn pipeline của model. Ví dụ sau phân loại hình ảnh bằng mobilenet. Dockerfile mẫu cài trọng số model lúc build. Đưa trọng số vào image phù hợp với các model nhỏ ít thay đổi, như model trong ví dụ này. Với model lớn, hoặc model bạn cập nhật thường xuyên, hãy stream trọng số từ Amazon S3 lúc khởi tạo thay vì đưa chúng vào image; cách này giữ image nhỏ và cho phép đổi model mà không phải build lại. Để biết thêm về tối ưu thời gian khởi động, xem [Optimizing startup time for GPU-accelerated functions](03-15-07-05-lambda-managed-instances-gpu-startup.md).

```dockerfile
FROM public.ecr.aws/lambda/deep-learning-containers/pytorch:cuda

# Download weights at build time so the function has no runtime internet dependency
RUN python3 -c "from torchvision import models; models.mobilenet_v2(weights=models.MobileNet_V2_Weights.DEFAULT)" \
    && cp /tmp/torch/hub/checkpoints/mobilenet_v2-7ebf99e0.pth /var/task/mobilenet_v2.pth
RUN curl -s https://raw.githubusercontent.com/pytorch/hub/master/imagenet_classes.txt -o /var/task/imagenet_classes.txt

WORKDIR /var/task
COPY handler.py .
CMD ["handler.handler"]
```

Code handler mẫu như dưới đây:

```python
import torch
import io
import base64
import os
from torchvision import models, transforms
from PIL import Image

model = models.mobilenet_v2()
model.load_state_dict(torch.load("/var/task/mobilenet_v2.pth", map_location="cpu", weights_only=True))
model.eval()
preprocess = models.MobileNet_V2_Weights.DEFAULT.transforms()

model.cuda()

with open("/var/task/imagenet_classes.txt") as f:
  labels = f.read().strip().split("\n")

def handler(event, context):
  img_bytes = base64.b64decode(event["image_base64"])
  img = Image.open(io.BytesIO(img_bytes)).convert("RGB")
  tensor = preprocess(img).unsqueeze(0).cuda()

  with torch.inference_mode():
      output = model(tensor)

  probs = torch.softmax(output, dim=1)[0]
  top5 = probs.topk(5)

  return {
      "predictions": [
          {"label": labels[idx], "confidence": round(prob.item(), 4)}
          for prob, idx in zip(top5.values, top5.indices)
      ]
  }
```

## 5. vLLM

### 5.1. Tích hợp với model huấn luyện sẵn

**📘 Theo docs AWS**

Image `vllm:cuda` dùng để phục vụ các large language model phía sau một API tương thích OpenAI. Dùng nó cho các workload chat, completion và embedding khi bạn muốn server lo việc gộp batch và quản lý bộ nhớ GPU. Image có sẵn framework vLLM, bạn có thể dùng nó để phục vụ model trực tiếp mà không viết code nạp model, gộp request hay quản lý bộ nhớ GPU. Cấu hình biến môi trường `MODEL_ID` trỏ tới model của bạn trên file system cục bộ, trong một Amazon S3 bucket, hoặc trong một repository Hugging Face hoặc ModelScope. Khi lấy model từ Hugging Face, chúng tôi khuyến nghị bạn xác thực bằng biến môi trường `HF_TOKEN` để có giới hạn tốc độ tải cao hơn và để truy cập các model private hoặc gated. Mặc định, image phục vụ Qwen/Qwen2.5-0.5B-Instruct.

```dockerfile
FROM public.ecr.aws/lambda/deep-learning-containers/vllm:cuda
```

Để dùng model khác, cập nhật biến môi trường `MODEL_ID` trên function và publish một phiên bản function mới. Bạn không cần build lại image.

```bash
aws lambda update-function-configuration \
    --function-name my-gpu-function \
    --environment 'Variables={MODEL_ID=Qwen/Qwen2.5-1.5B-Instruct,HF_TOKEN=<your-hugging-face-token>}'
```

> **Lưu ý**
>
> `update-function-configuration` thay thế toàn bộ map biến môi trường, nên hãy đưa vào mọi biến bạn đã đặt trước đó (ví dụ `VLLM_LOAD_FORMAT`).

Image khởi động vLLM server trong lúc khởi tạo và kiểm tra health của nó trong khi execution environment chạy. Nếu server thoát hoặc trượt ba lần health check liên tiếp, Lambda thay execution environment.

Image tự động xử lý việc tải model, quản lý bộ nhớ GPU và phục vụ. Payload của invoke theo định dạng tương thích OpenAI. Với model văn bản, cung cấp input như sau:

```json
{
  "prompt": "Explain quantum computing in one sentence.",
  "max_tokens": 256
}
```

### 5.2. Stream model và ephemeral storage

**📘 Theo docs AWS**

Với workload production, chúng tôi khuyến nghị copy model vào một S3 bucket cùng Region với capacity provider và nạp chúng từ đó. Cách này tránh chi phí truyền dữ liệu giữa các Region và tải nhanh hơn Hugging Face Hub.

```bash
huggingface-cli download Qwen/Qwen2.5-1.5B-Instruct --local-dir ./model
aws s3 sync ./model s3://amzn-s3-demo-bucket/models/Qwen2.5-1.5B-Instruct/
```

Sau đó bạn có thể trỏ biến môi trường `MODEL_ID` tới S3 prefix của mình. Mặc định, image `vllm:cuda` tải model về `/tmp`. Chúng tôi khuyến nghị stream model trực tiếp vào bộ nhớ bằng một biến môi trường bổ sung.

```bash
aws lambda update-function-configuration \
    --function-name my-gpu-function \
    --environment 'Variables={MODEL_ID=s3://amzn-s3-demo-bucket/models/Qwen2.5-1.5B-Instruct/,VLLM_LOAD_FORMAT=runai_streamer}'
```

Hoặc bạn có thể tăng cài đặt `EphemeralStorage`.

### 5.3. Handler tùy chỉnh

**📘 Theo docs AWS**

Để dùng một model huấn luyện sẵn với business logic riêng, bạn có thể cung cấp code handler của mình. Code handler nên nạp model vào bộ nhớ một lần, đồng thời tạo nhiều Python process để phục vụ các request multi-concurrent. Để biết thêm về tùy chỉnh việc xử lý request, xem [Customize request handling with your own handler](03-15-07-06-lambda-managed-instances-gpu-inference.md).

## 6. SGLang

**📘 Theo docs AWS**

Image `sglang:cuda`, giống image `vllm:cuda`, có sẵn một framework phục vụ model không cần viết code. Nó cung cấp khả năng sinh có cấu trúc và prefix caching hiệu quả qua RadixAttention. Dùng nó cho các workload LLM hưởng lợi từ output có cấu trúc (JSON mode, sinh theo ràng buộc regex), hội thoại nhiều lượt có chung prefix, hoặc kiểm soát việc sinh chi tiết.

```dockerfile
FROM public.ecr.aws/lambda/deep-learning-containers/sglang:cuda
```

Giống image vLLM, cấu hình nó bằng biến môi trường.

```bash
aws lambda update-function-configuration \
    --function-name my-gpu-function \
    --environment 'Variables={MODEL_ID=Qwen/Qwen2.5-1.5B-Instruct,HF_TOKEN=<your-hugging-face-token>}'
```

> **Lưu ý**
>
> `update-function-configuration` thay thế toàn bộ map biến môi trường, nên hãy đưa vào mọi biến bạn đã đặt trước đó.

Khi ghi đè handler mặc định, cùng pattern handler đó áp dụng cho image `sglang:cuda`. Image khởi động SGLang server trong lúc khởi tạo; handler của bạn chuyển tiếp request tới `http://127.0.0.1:8000`, cùng pattern với handler tùy chỉnh của vLLM. Dùng các biến môi trường `SGLANG_*` (`SGLANG_MEM_FRACTION`, `SGLANG_ATTENTION_BACKEND`, `SGLANG_SERVER_ARGS`) thay cho các biến `VLLM_*`.

## 7. Tự build base image

**📘 Theo docs AWS**

Một function tăng tốc GPU có thể chạy container image được build từ bất kỳ base image nào, bằng bất kỳ ngôn ngữ nào, miễn là image đáp ứng các yêu cầu sau:

- **Runtime interface client** – Image phải có một Lambda runtime interface client hỗ trợ thực thi multi-concurrent trên Lambda Managed Instances. `ENTRYPOINT` và `CMD` của image phải khởi động nó với handler của bạn. Để biết các client được hỗ trợ và cách thêm một client vào image, xem [Lambda Managed Instances runtimes](03-15-05-00-lambda-managed-instances-runtimes.md) và [Create a Lambda Event Function using a container image](03-07-02-images-create.md).
- **Thư viện CUDA runtime** – Cài CUDA runtime 13.x hoặc cũ hơn và các phiên bản framework khớp với nó. Để dùng phiên bản CUDA mới hơn, đóng gói package `cuda-compat` tương ứng trong image. Bạn không cần cài NVIDIA driver trong base image vì Lambda cài và bảo trì chúng trên các GPU instance trong capacity provider. Để biết thêm về tính tương thích của CUDA, xem [CUDA Compatibility](https://docs.nvidia.com/deploy/cuda-compatibility/latest/) trong tài liệu NVIDIA.
- **Đường dẫn ghi được** – `/tmp` là thư mục duy nhất ghi được trong execution environment. Hãy trỏ mọi cache mà framework ghi lúc chạy, như kernel cache, tới một đường dẫn dưới `/tmp`.

**💡 Giải thích thêm**

Đây là đường duy nhất nếu muốn viết handler GPU bằng Java: tự build image có JDK 21 trở lên, runtime interface client của Java và thư viện CUDA. Lambda không có sẵn image GPU cho Java.
