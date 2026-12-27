# Run inference workloads on GPU-accelerated functions

> Nguồn: **AWS Lambda Developer Guide — Run inference workloads on GPU-accelerated functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-gpu-inference.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần](#1-điều-kiện-cần)
2. [Phục vụ model bằng vLLM hoặc SGLang](#2-phục-vụ-model-bằng-vllm-hoặc-sglang)
   - [2.1. Chọn nơi nạp model](#21-chọn-nơi-nạp-model)
   - [2.2. Cấu hình Dockerfile](#22-cấu-hình-dockerfile)
   - [2.3. Bước 1: Build và push image](#23-bước-1-build-và-push-image)
   - [2.4. Bước 2: Tạo function](#24-bước-2-tạo-function)
   - [2.5. Bước 3: Publish và invoke function](#25-bước-3-publish-và-invoke-function)
3. [Cấu hình](#3-cấu-hình)
4. [Tùy chỉnh việc xử lý request bằng handler của bạn](#4-tùy-chỉnh-việc-xử-lý-request-bằng-handler-của-bạn)
   - [4.1. Dockerfile mẫu](#41-dockerfile-mẫu)
   - [4.2. Handler mẫu](#42-handler-mẫu)
   - [4.3. Bước 4: Build và push image chứa handler tùy chỉnh](#43-bước-4-build-và-push-image-chứa-handler-tùy-chỉnh)
   - [4.4. Bước 5: Cập nhật function và invoke handler mới](#44-bước-5-cập-nhật-function-và-invoke-handler-mới)
5. [Dọn dẹp](#5-dọn-dẹp)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trang này cho thấy cách chạy inference model trên function tăng tốc GPU với base image vLLM hoặc SGLang. Trước tiên bạn deploy một model với handler mặc định và invoke nó qua API tương thích OpenAI của server. Cách nhanh nhất để thử một image là trỏ nó tới một model trên nguồn bên thứ ba (như Hugging Face Hub). Sau đó các ví dụ chuyển sang nạp model từ Amazon S3, là cấu hình nên dùng cho function production. Tiếp theo, bạn thay handler mặc định bằng handler của mình trên cùng function để thêm kiểm tra request và prompt template, trong khi vẫn giữ một inference server cho mỗi execution environment.

## 1. Điều kiện cần

**📘 Theo docs AWS**

Trước khi bắt đầu, hãy đảm bảo bạn có:

- Một GPU capacity provider, một execution role cho function, và đã cài Docker cùng AWS CLI. Để biết cách tạo capacity provider, xem [Getting started](03-15-07-01-lambda-managed-instances-gpu-getting-started.md).
- Ít nhất một GPU instance type trong capacity provider có thể cung cấp 12 GB accelerator memory và 16.384 MB bộ nhớ hệ thống mà các ví dụ yêu cầu, như `g4dn.2xlarge` trở lên (ví dụ, `g6.2xlarge`).
- Các GPU base image, được publish trong ECR gallery công khai của Lambda tại `public.ecr.aws/lambda/deep-learning-containers/<framework>:<tag>`, ví dụ `public.ecr.aws/lambda/deep-learning-containers/vllm:cuda`. Các ví dụ trên trang này dùng bản phát hành 1.x của mỗi image, thể hiện bằng tag `cuda-v1` trên image. Để biết các image và tag có sẵn, xem [GPU base images](03-15-07-04-lambda-managed-instances-gpu-base-images.md).
- Một Amazon ECR repository trong Region nơi bạn build. Các ví dụ push image bạn build lên một repository ở `us-east-2`; hãy thay bằng Region nơi bạn build.

Để biết thêm về function tăng tốc GPU, xem [GPU support for Lambda Managed Instances](03-15-07-00-lambda-managed-instances-gpu.md) và [GPU base images](03-15-07-04-lambda-managed-instances-gpu-base-images.md).

## 2. Phục vụ model bằng vLLM hoặc SGLang

**📘 Theo docs AWS**

Dùng base image vLLM hoặc SGLang để phục vụ một model qua API tương thích OpenAI mà không viết code handler. Mỗi image đóng gói inference server và một handler mặc định. Khi một execution environment khởi động, image khởi động server một lần trong lúc khởi tạo, và mỗi worker process chuyển tiếp invocation của mình tới server đó qua HTTP cục bộ. Một bản sao model phục vụ mọi invocation đồng thời trong execution environment, và server gộp chúng thành batch. Image kiểm tra health của server trong khi execution environment chạy; nếu server thoát hoặc ngừng trả lời, Lambda thay execution environment. Bạn đặt model bằng một biến môi trường rồi deploy.

### 2.1. Chọn nơi nạp model

**📘 Theo docs AWS**

Cách đơn giản nhất để dùng một model là trỏ `MODEL_ID` tới một model ID của Hugging Face. Image tải model từ Hugging Face Hub về `/tmp` trong lúc khởi tạo, việc này cần truy cập internet đi ra từ các subnet của capacity provider và đủ `EphemeralStorage` cho model:

```dockerfile
FROM public.ecr.aws/lambda/deep-learning-containers/vllm:cuda-v1

ENV MODEL_ID=Qwen/Qwen2.5-1.5B-Instruct
```

Nếu bạn trỏ `MODEL_ID` tới một model ID của Hugging Face, chúng tôi khuyến nghị bạn cũng đặt `HF_TOKEN` để tăng giới hạn tốc độ tải và để truy cập các model private hoặc gated. `HF_TOKEN` là một secret, nên hãy đặt nó làm biến môi trường của function thay vì đưa vào image. Với production, lưu nó trong [AWS Secrets Manager](https://docs.aws.amazon.com/secretsmanager/latest/userguide/intro.html) và đọc nó trong code khởi tạo thay vì truyền dưới dạng plaintext.

```bash
aws lambda update-function-configuration \
  --function-name my-gpu-function \
  --environment 'Variables={MODEL_ID=Qwen/Qwen2.5-1.5B-Instruct,HF_TOKEN=<your-hugging-face-token>}'
```

Trỏ `MODEL_ID` tới một model ID của Hugging Face là ổn cho lần thử đầu, nhưng không ổn cho function production. Việc tải từ Hugging Face đi qua internet, phụ thuộc vào tốc độ của Hub và NAT gateway của bạn, và lặp lại ở mỗi execution environment mới, làm chậm scale-out. Phần còn lại của trang này nạp model từ một S3 bucket cùng Region với function thay vào đó. Copy model vào bucket của bạn một lần:

```bash
hf download Qwen/Qwen2.5-1.5B-Instruct --local-dir ./model
aws s3 sync ./model s3://amzn-s3-demo-bucket/models/Qwen2.5-1.5B-Instruct/
```

Execution role của function cần `s3:GetObject` và `s3:ListBucket` trên đường dẫn S3 prefix, và VPC của capacity provider cần một đường đi tới Amazon S3 qua gateway VPC endpoint hoặc NAT gateway.

### 2.2. Cấu hình Dockerfile

**📘 Theo docs AWS**

```dockerfile
FROM public.ecr.aws/lambda/deep-learning-containers/vllm:cuda-v1
```

Entry point của image khởi động Lambda runtime interface client, và `CMD` mặc định của nó nêu tên handler mặc định của image, nên Dockerfile chỉ cần dòng `FROM`. Đặt `MODEL_ID` và `VLLM_LOAD_FORMAT` làm biến môi trường của function ([Bước 2](#24-bước-2-tạo-function)) thay vì đưa chúng vào image, để bạn có thể đổi chúng mà không build lại. `VLLM_LOAD_FORMAT=runai_streamer` đọc một model ở định dạng safetensors theo từng tensor vào bộ nhớ GPU. Với model trong Amazon S3, trọng số đi thẳng từ Amazon S3 vào bộ nhớ GPU, không cần dung lượng `/tmp` cho model, và bỏ qua được việc ghi vào và đọc từ storage cục bộ, điều này đáng kể với các model nặng vài gigabyte. Với một model ID từ nguồn bên thứ ba, vLLM tải repository về `/tmp` trước, bất kể load format, nên hãy đặt kích thước `EphemeralStorage` theo model. Để trống `VLLM_LOAD_FORMAT` với model không ở định dạng safetensors; khi đó vLLM tải nó về `/tmp` và nạp từ đó. Trong cả hai trường hợp, việc nạp diễn ra khi bạn publish phiên bản function, trước khi phiên bản trở thành `Active`. Để đổi model, cập nhật `MODEL_ID` trong biến môi trường của function và publish một phiên bản mới. Không cần build lại image.

### 2.3. Bước 1: Build và push image

**📘 Theo docs AWS**

Tạo image cho function GPU như dưới đây:

Dùng AWS CLI:

```bash
aws ecr create-repository --repository-name my-gpu-function --region us-east-2

aws ecr get-login-password --region us-east-2 | \
  docker login --username AWS --password-stdin 111122223333.dkr.ecr.us-east-2.amazonaws.com

docker build -t my-gpu-function .
docker tag my-gpu-function:latest 111122223333.dkr.ecr.us-east-2.amazonaws.com/my-gpu-function:v1
docker push 111122223333.dkr.ecr.us-east-2.amazonaws.com/my-gpu-function:v1
```

### 2.4. Bước 2: Tạo function

**📘 Theo docs AWS**

Tạo một function trên GPU capacity provider từ image bạn đã push lên Amazon ECR. Đặt `AcceleratorMemorySize` là 12 GB trong `AcceleratorConfig`, `MemorySize` là 16.384 MB, và `ExecutionEnvironmentMemoryGiBPerVCpu` là 4, và để `PerExecutionEnvironmentMaxConcurrency` ở mặc định. 12 GB accelerator memory chứa được model 1,5 tỷ tham số, khoảng 3 GB ở độ chính xác 16-bit, và chừa chỗ cho key-value cache mà vLLM định kích thước từ lượng bộ nhớ nó được phép dùng (`VLLM_GPU_MEM_UTIL`, mặc định 80 phần trăm) để phục vụ các request đồng thời. Concurrency mặc định là 4 gửi bốn request cùng lúc tới một server process, và server xếp vừa chúng trong cache đó. 16.384 MB bộ nhớ đủ cho server process, các thư viện CUDA và trọng số khi chúng đi qua bộ nhớ CPU lúc nạp. vLLM server tự xử lý các request đồng thời, nên concurrency mặc định là phù hợp. Tỷ lệ này quan trọng vì vCPU của execution environment được lấy từ instance: 16.384 MB ở tỷ lệ mặc định 2 GiB mỗi vCPU đòi 8 vCPU, tức mọi vCPU của `g6.2xlarge`. Phiên bản khi đó không kích hoạt được với lỗi `IncompatibleAcceleratorInstanceTypes`. Ở 4 GiB mỗi vCPU, cùng lượng bộ nhớ cần 4 vCPU và vừa.

Dùng AWS CLI:

```bash
aws lambda create-function \
  --function-name my-gpu-function \
  --package-type Image \
  --code ImageUri=111122223333.dkr.ecr.us-east-2.amazonaws.com/my-gpu-function:v1 \
  --role arn:aws:iam::111122223333:role/my-gpu-function-role \
  --memory-size 16384 \
  --timeout 900 \
  --environment 'Variables={MODEL_ID=s3://amzn-s3-demo-bucket/models/Qwen2.5-1.5B-Instruct/,VLLM_LOAD_FORMAT=runai_streamer}' \
  --accelerator-config '{"AcceleratorMemorySize":12}' \
  --capacity-provider-config '{"LambdaManagedInstancesCapacityProviderConfig":{"CapacityProviderArn":"arn:aws:lambda:us-east-2:111122223333:capacity-provider:my-gpu-capacity-provider","ExecutionEnvironmentMemoryGiBPerVCpu":4}}'
```

### 2.5. Bước 3: Publish và invoke function

**📘 Theo docs AWS**

Publish function vào `$LATEST.PUBLISHED`. Việc publish chạy code khởi tạo: Lambda pull image, image khởi động vLLM server, và server nạp model. Phiên bản trở thành `Active` khi server sẵn sàng. Nạp model từ Amazon S3 nhanh hơn tải nó từ nguồn bên thứ ba trong lúc khởi tạo.

Dùng AWS CLI:

```bash
aws lambda publish-version --function-name my-gpu-function --publish-to LATEST_PUBLISHED

aws lambda get-function-configuration \
  --function-name my-gpu-function \
  --qualifier '$LATEST.PUBLISHED' \
  --query State
```

Khi trạng thái là `Active`, invoke function. Tên function không có qualifier sẽ invoke `$LATEST.PUBLISHED`. Event là một chat completion request của OpenAI. Handler chuyển tiếp request có `messages` tới endpoint `/v1/chat/completions` của server, và request có `prompt` tới `/v1/completions`.

```bash
aws lambda invoke \
  --function-name my-gpu-function \
  --cli-binary-format raw-in-base64-out \
  --payload '{"messages":[{"role":"user","content":"Explain what a GPU does in one sentence."}],"max_tokens":64}' \
  response.json

cat response.json
```

Response là response tương thích OpenAI của server. Field `model` của nó là giá trị `MODEL_ID`, ở đây là prefix `s3://`. Để trả về một tên model ổn định, đặt biến môi trường `SERVED_MODEL_NAME`; handler khi đó dùng nó làm mặc định và server báo tên đó.

```json
{
  "id": "chatcmpl-...",
  "model": "s3://amzn-s3-demo-bucket/models/Qwen2.5-1.5B-Instruct/",
  "choices": [
    {
      "message": {"role": "assistant", "content": "A GPU performs many simple calculations in parallel, ..."},
      "finish_reason": "stop"
    }
  ],
  "usage": {"prompt_tokens": 17, "completion_tokens": 24, "total_tokens": 41}
}
```

Nếu request của bạn có tool, server cần một tool call parser để tự chọn tool. Đặt `VLLM_SERVER_ARGS` là `--enable-auto-tool-choice --tool-call-parser <parser>` với parser cho model của bạn, và server chấp nhận `tool_choice` là `auto` hoặc bỏ trống. Không có các flag này, đặt `tool_choice` là `required` hoặc là tên một tool; request có `auto` hoặc không có `tool_choice` sẽ thất bại.

**💡 Giải thích thêm**

**Gọi function GPU từ Java.** Phía gọi chỉ thấy một Lambda function bình thường nên không cần thư viện GPU nào. Class dưới đây đã chạy thử với một server giả trên máy, chưa gọi function GPU thật:

```java
package example;

import java.time.Duration;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.http.apache5.Apache5HttpClient;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;
import software.amazon.awssdk.services.lambda.model.InvokeResponse;

public class GpuModelClient {

    // Generating text can take longer than the default 30-second socket timeout
    private static final Duration MODEL_TIMEOUT = Duration.ofMinutes(5);

    private final LambdaClient lambda;

    public GpuModelClient(LambdaClient lambda) {
        this.lambda = lambda;
    }

    public static LambdaClient createLambdaClient() {
        return LambdaClient.builder()
                .httpClientBuilder(Apache5HttpClient.builder().socketTimeout(MODEL_TIMEOUT))
                .build();
    }

    // requestJson is an OpenAI chat completion request
    public String chat(String requestJson) {
        InvokeResponse response = lambda.invoke(InvokeRequest.builder()
                .functionName("my-gpu-function")
                .payload(SdkBytes.fromUtf8String(requestJson))
                .build());

        String body = response.payload().asUtf8String();
        // A failed function still returns HTTP 200, so check functionError
        if (response.functionError() != null) {
            throw new IllegalStateException("GPU function failed: " + body);
        }
        return body;
    }
}
```

- `requestJson` chính là nội dung `--payload` trong lệnh invoke ở trên.
- Bên gọi cần quyền `lambda:InvokeFunction` trên function GPU.
- Mẫu dùng AWS SDK for Java 2.59.5, có sẵn `apache5-client`. Với phiên bản SDK cũ hơn, dùng `ApacheHttpClient` từ `apache-client`.

## 3. Cấu hình

**📘 Theo docs AWS**

Các image đưa ra cài đặt của server dưới dạng biến môi trường có tiền tố `VLLM_` cho vLLM và `SGLANG_` cho SGLang, ví dụ `VLLM_GPU_MEM_UTIL` và `VLLM_MAX_MODEL_LEN`, hoặc `SGLANG_MEM_FRACTION` và `SGLANG_MAX_TOTAL_TOKENS`. Bảng sau liệt kê các biến phổ biến. Để xem danh sách đầy đủ và các giá trị mặc định, xem mục vLLM và SGLang của [GPU base images](03-15-07-04-lambda-managed-instances-gpu-base-images.md). Để biết các model đã được test với từng image, xem danh sách [vLLM supported models](https://aws.github.io/deep-learning-containers/vllm/models/) và [SGLang supported models](https://aws.github.io/deep-learning-containers/sglang/models/) trên website GitHub. Các model khác mà vLLM hoặc SGLang hỗ trợ, gồm model embedding, audio-language và vision-language, cũng sẽ hoạt động.

| Biến | Mặc định | Mô tả |
| --- | --- | --- |
| MODEL_ID | Qwen/Qwen2.5-0.5B-Instruct | Model ID của Hugging Face, S3 prefix hoặc đường dẫn cục bộ |
| SERVED_MODEL_NAME | Không đặt | Tên model ổn định mà client dùng trong field model của response; được truyền cho server dưới dạng --served-model-name. Mặc định là MODEL_ID. |
| VLLM_LOAD_FORMAT | Không đặt | Đặt là runai_streamer để stream trọng số từ Amazon S3 vào bộ nhớ |
| VLLM_GPU_MEM_UTIL | 0.8 | --gpu-memory-utilization của vLLM |
| VLLM_MAX_MODEL_LEN | Không đặt | --max-model-len của vLLM |
| VLLM_SERVER_PORT | 8000 | Port cục bộ mà vLLM server lắng nghe |
| VLLM_SERVER_TIMEOUT | 600 | Số giây chờ server sẵn sàng |
| VLLM_SERVER_ARGS | Không đặt | Các flag bổ sung của vllm serve, ví dụ --enable-auto-tool-choice --tool-call-parser hermes |
| SGLANG_MEM_FRACTION | 0.8 | --mem-fraction-static của SGLang |
| SGLANG_ATTENTION_BACKEND | flashinfer | --attention-backend của SGLang |
| SGLANG_MAX_TOTAL_TOKENS | Không đặt | --max-total-tokens của SGLang |
| SGLANG_SERVER_TIMEOUT | 600 | Số giây chờ server sẵn sàng |
| SGLANG_SERVER_ARGS | Không đặt | Các flag bổ sung của sglang.launch_server, ví dụ --tool-call-parser qwen |
| ENGINE_EXTENSION | on | Đặt là off để image không khởi động server, dùng cho handler tự khởi động server |
| ENGINE_HEALTH_INTERVAL | 10 | Số giây giữa các lần health check của server đang chạy |
| ENGINE_HEALTH_TIMEOUT | 10 (vLLM), 30 (SGLang) | Số giây chờ mỗi lần health check |
| ENGINE_HEALTH_FAILURES | 3 | Số lần health check thất bại liên tiếp trước khi Lambda thay execution environment |

## 4. Tùy chỉnh việc xử lý request bằng handler của bạn

**📘 Theo docs AWS**

Handler mặc định của các image vLLM và SGLang chuyển tiếp nguyên từng event tới inference server. Để xử lý request trước khi chuyển tiếp chúng cho inference (ví dụ, để chèn system prompt, kiểm tra dữ liệu hoặc giới hạn `max_tokens`), hãy thay handler mặc định bằng `handler.py` của bạn, trong khi giữ nguyên phần thiết lập server. Image vẫn khởi động inference server trong lúc khởi tạo; handler của bạn chỉ chuyển tiếp request tới nó qua HTTP cục bộ, nên một bản sao model phục vụ mọi invocation đồng thời trong execution environment. Đừng khởi động server từ handler: nó sẽ tranh port và bộ nhớ GPU với server mà image đã khởi động. Nếu handler của bạn buộc phải khởi động server riêng, đặt biến môi trường `ENGINE_EXTENSION` là `off`. Các bước sau thay handler trên `my-gpu-function` từ mục trước.

### 4.1. Dockerfile mẫu

**📘 Theo docs AWS**

```dockerfile
FROM public.ecr.aws/lambda/deep-learning-containers/vllm:cuda-v1

COPY handler.py /var/task/
CMD ["handler.handler"]
```

### 4.2. Handler mẫu

**📘 Theo docs AWS**

Handler chuyển tiếp từng request tới server mà image đã khởi động. Trước khi chuyển tiếp, nó giới hạn `max_tokens` và thêm system prompt khi bên gọi không gửi, và nó cho server thời gian trả lời tới ngay trước hạn chót của invocation.

```python
import json
import os

import requests

MODEL_ID = os.environ["MODEL_ID"]
SERVED_MODEL_NAME = os.environ.get("SERVED_MODEL_NAME")
PORT = os.environ.get("VLLM_SERVER_PORT", "8000")
BASE_URL = f"http://127.0.0.1:{PORT}"

SYSTEM_PROMPT = "You are a helpful customer support assistant. Be concise."
MAX_TOKENS_LIMIT = 1024


def _request_timeout(context):
    # Give the server until one second before the invocation deadline.
    return max(0.1, context.get_remaining_time_in_millis() / 1000 - 1)


def handler(event, context):
    if isinstance(event, (bytes, bytearray, str)):
        event = json.loads(event or "{}")
    body = dict(event)
    body["max_tokens"] = min(body.get("max_tokens", 256), MAX_TOKENS_LIMIT)
    if "messages" in body:
        messages = body["messages"]
        if not any(m.get("role") == "system" for m in messages):
            messages.insert(0, {"role": "system", "content": SYSTEM_PROMPT})
    body.setdefault("model", SERVED_MODEL_NAME or MODEL_ID)
    path = "/v1/chat/completions" if "messages" in body else "/v1/completions"
    try:
        response = requests.post(f"{BASE_URL}{path}", json=body, timeout=_request_timeout(context))
    except requests.ConnectionError as e:
        raise RuntimeError(f"vLLM server is not reachable at {BASE_URL}: {e}") from e
    except requests.Timeout as e:
        raise RuntimeError("vLLM server did not answer before the invocation deadline") from e
    if response.status_code >= 400:
        # Surface vLLM's error body instead of a bare HTTPError.
        raise RuntimeError(f"vLLM returned {response.status_code}: {response.text}")
    return response.json()
```

Mỗi worker process import `handler.py` trong lúc khởi tạo và chuyển tiếp invocation của mình tới server qua HTTP cục bộ, nên một bản sao model phục vụ mọi invocation đồng thời. Image khởi động server trước invocation đầu tiên và phiên bản không đạt `Active` cho tới khi server sẵn sàng, nên handler không cần chờ. Nếu server thoát hoặc ngừng trả lời health check trong khi execution environment chạy, Lambda thay execution environment; các invocation đang xử lý trên đó thất bại với lỗi kết nối mà handler ném ra. Để biết thêm về concurrency, xem [Concurrency for Lambda Managed Instances runtimes](03-15-07-02-lambda-managed-instances-gpu-scaling.md).

Với image SGLang, cùng handler đó áp dụng, dùng `SGLANG_SERVER_PORT` thay cho `VLLM_SERVER_PORT`. Để biết các biến mà mỗi image định nghĩa, xem [GPU base images](03-15-07-04-lambda-managed-instances-gpu-base-images.md).

### 4.3. Bước 4: Build và push image chứa handler tùy chỉnh

**📘 Theo docs AWS**

Đóng gói handler ở trên trong container image và push nó lên Amazon ECR với một tag mới.

Dùng AWS CLI:

```bash
docker build -t my-gpu-function .
docker tag my-gpu-function:latest 111122223333.dkr.ecr.us-east-2.amazonaws.com/my-gpu-function:v2
docker push 111122223333.dkr.ecr.us-east-2.amazonaws.com/my-gpu-function:v2
```

### 4.4. Bước 5: Cập nhật function và invoke handler mới

**📘 Theo docs AWS**

Trỏ function tới image mới và publish lại `$LATEST.PUBLISHED`. Cấu hình function, gồm capacity provider, accelerator memory và concurrency, không đổi. Lambda đưa image mới ra theo từng bước: nó khởi động các execution environment với handler mới, chờ từng cái sẵn sàng, rồi gỡ các execution environment chạy image cũ. Function vẫn phục vụ invocation trong lúc rollout.

Dùng AWS CLI:

```bash
aws lambda update-function-code \
  --function-name my-gpu-function \
  --image-uri 111122223333.dkr.ecr.us-east-2.amazonaws.com/my-gpu-function:v2

aws lambda publish-version --function-name my-gpu-function --publish-to LATEST_PUBLISHED

aws lambda get-function-configuration \
  --function-name my-gpu-function \
  --qualifier '$LATEST.PUBLISHED' \
  --query State
```

Khi trạng thái là `Active`, gửi một request có `max_tokens` là 4096. Handler hạ nó xuống `MAX_TOKENS_LIMIT` (1.024) trước khi chuyển tiếp request, nên server dừng sau 1.024 token:

```bash
aws lambda invoke \
  --function-name my-gpu-function \
  --cli-binary-format raw-in-base64-out \
  --payload '{"messages":[{"role":"user","content":"Write a detailed essay of at least 3000 words on the history of GPU computing, with sections and headings."}],"max_tokens":4096}' \
  response.json

cat response.json
```

Trong response, `finish_reason` là `length` và `usage.completion_tokens` là 1.024, xác nhận giới hạn đã được áp dụng. System prompt từ `SYSTEM_PROMPT` cũng được thêm vào request, vì request không có system message.

```json
{
  "choices": [{"message": {"role": "assistant", "content": "..."}, "finish_reason": "length"}],
  "usage": {"prompt_tokens": 38, "completion_tokens": 1024, "total_tokens": 1062}
}
```

Handler tùy chỉnh thay đổi cách xử lý request, không thay đổi cách nạp model, nên `ExecutionEnvironmentGPUMemoryUsed` nằm trong cùng khoảng như trước khi publish lại.

## 5. Dọn dẹp

**📘 Theo docs AWS**

Xóa function, rồi xóa capacity provider nếu bạn không còn cần nó.

Dùng AWS CLI:

```bash
aws lambda delete-function --function-name my-gpu-function
aws lambda delete-capacity-provider --capacity-provider-name my-gpu-capacity-provider
```

**💡 Giải thích thêm**

Lệnh trên chưa xóa Amazon ECR repository `my-gpu-function` và model trong S3 bucket. Cả hai vẫn tính phí lưu trữ cho tới khi bạn xóa.
