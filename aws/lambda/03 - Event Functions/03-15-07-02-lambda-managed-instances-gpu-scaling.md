# Understanding scaling and concurrency for GPU-accelerated Event Functions

> Nguồn: **AWS Lambda Developer Guide — Understanding scaling and concurrency for GPU-accelerated Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-gpu-scaling.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Hành vi scaling GPU](#1-hành-vi-scaling-gpu)
   - [1.1. Ghi đè mục tiêu sử dụng GPU](#11-ghi-đè-mục-tiêu-sử-dụng-gpu)
2. [Chọn instance type](#2-chọn-instance-type)
3. [Concurrency trong một execution environment](#3-concurrency-trong-một-execution-environment)
4. [Chạy một model server cho mọi worker process](#4-chạy-một-model-server-cho-mọi-worker-process)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Lambda Managed Instances scale các Event Function tăng tốc GPU bằng cách thêm hoặc bớt execution environment dựa trên mức sử dụng GPU, mức sử dụng CPU và concurrency. Trong mỗi execution environment, `PerExecutionEnvironmentMaxConcurrency` kiểm soát số invocation chạy đồng thời. Điều chỉnh các cài đặt này cùng nhau giúp bạn tối ưu mức sử dụng GPU và giảm chi phí cho workload.

Để tránh trả tiền cho GPU capacity nhàn rỗi, bạn có thể cấu hình function scale về 0 bằng cách đặt `MinExecutionEnvironments` là 0 và `MaxExecutionEnvironments` là một giá trị lớn hơn 0. Khi traffic trở lại, việc scale từ 0 có thể mất vài phút trong lúc Lambda cấp phát GPU instance mới, và request có thể thất bại nếu không có sẵn GPU capacity. Để biết thêm thông tin, xem [Scaling to zero](03-15-02-03-lambda-managed-instances-scaling.md).

## 1. Hành vi scaling GPU

**📘 Theo docs AWS**

Event Function tăng tốc GPU scale theo mức sử dụng GPU, bên cạnh các metric mức sử dụng CPU và concurrency mà mọi function trên Lambda Managed Instances dùng. Lambda giám sát các metric này trên các execution environment của bạn, thêm capacity khi bất kỳ metric nào vượt mục tiêu và bớt capacity khi mọi metric xuống dưới mục tiêu. Mục tiêu sử dụng GPU mặc định là 40%, được thiết kế để chừa phần dư cho traffic tăng gấp đôi trong vòng năm phút.

### 1.1. Ghi đè mục tiêu sử dụng GPU

**📘 Theo docs AWS**

Bạn có thể đặt mục tiêu sử dụng GPU của riêng mình bằng một `TargetTrackingScalingPolicy` trong cấu hình capacity provider. Giá trị mục tiêu có thể nằm trong khoảng từ 0 đến 100. Chọn mục tiêu thấp cho các workload tăng giảm đột ngột và nhạy với độ trễ. Ngược lại, chọn mục tiêu cao để giảm chi phí, với đánh đổi là có thể nhiều invocation bị throttle hơn nếu traffic tăng đột ngột.

```bash
aws lambda update-capacity-provider \
  --capacity-provider-name my-gpu-capacity-provider \
  --capacity-provider-scaling-config '{
    "ScalingMode": "Manual",
    "ScalingPolicies": [
      {
        "PredefinedMetricType": "LambdaCapacityProviderAverageGPUUtilization",
        "TargetValue": 70
      }
    ]
  }'
```

## 2. Chọn instance type

**📘 Theo docs AWS**

Khi scale out, Lambda chọn instance type theo quy trình sau:

1. Lambda bắt đầu với thế hệ mới nhất trong danh sách `AllowedInstanceTypes` có GPU nhỏ nhất đáp ứng yêu cầu `AcceleratorMemorySize` của function.
2. Nếu không có sẵn capacity cho instance type đó (`InsufficientCapacityException`), Lambda chuyển sang thế hệ mới kế tiếp trong danh sách.
3. Lambda lặp lại quy trình này qua các instance type trong danh sách cho tới khi khởi chạy được một instance. Nếu không có instance type nào trong danh sách có sẵn, việc khởi chạy thất bại với `InsufficientCapacityException`, và Lambda thử lại khi có capacity. Để biết thêm thông tin, xem [Troubleshooting GPU-accelerated functions on Lambda Managed Instances](03-15-07-09-lambda-managed-instances-gpu-troubleshooting.md).
4. Lambda tiếp tục yêu cầu thêm instance chừng nào còn bất kỳ metric được giám sát nào (mức sử dụng CPU, mức sử dụng GPU hoặc concurrency) vượt mục tiêu scaling.

Nếu bạn liên tục gặp `InsufficientCapacityException`, bạn có thể mua On-Demand Capacity Reservation (ODCR) cho các instance type trong capacity provider. Để chống chịu lỗi Availability Zone, bạn có thể mua ODCR ở nhiều Availability Zone. Xem [Reserve compute capacity with Amazon EC2 On-Demand Capacity Reservations](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-capacity-reservations.html). Đảm bảo các ODCR bạn mua khớp với instance type và Availability Zone đã cấu hình trong capacity provider, và tạo chúng với instance eligibility là open. Lambda khi đó tự động dùng capacity đã đặt trước. Lambda Managed Instances không hỗ trợ targeted ODCR.

## 3. Concurrency trong một execution environment

**📘 Theo docs AWS**

Trên Lambda Managed Instances, mỗi execution environment có thể xử lý nhiều hơn một invocation tại một thời điểm. Với function tăng tốc GPU, `PerExecutionEnvironmentMaxConcurrency` có một giá trị mặc định và một giá trị tối đa. Để biết các giá trị này, xem mục [Limits](03-15-07-00-lambda-managed-instances-gpu.md).

Mỗi execution environment có thể chạy nhiều worker process, mỗi invocation đồng thời một process, tối đa bằng `PerExecutionEnvironmentMaxConcurrency`. Mọi invocation trong execution environment dùng chung một GPU vật lý. Cách các worker process đó dùng GPU phụ thuộc vào cách bạn tổ chức code. Bạn có hai lựa chọn:

- **Mỗi worker process nạp bản sao model riêng (mặc định).** – Với lựa chọn này, mỗi worker process import handler và chạy code khởi tạo một cách độc lập, giữ CUDA context riêng và bản sao model riêng trong bộ nhớ GPU, nên lượng bộ nhớ GPU dùng tăng theo concurrency. Dùng lựa chọn này khi `PerExecutionEnvironmentMaxConcurrency` bản sao của model và dữ liệu làm việc vừa trong accelerator memory.
- **Mọi worker process dùng chung một bản sao model.** – Với lựa chọn này, một inference server process duy nhất giữ model, và mỗi worker process chuyển tiếp request tới server đó qua HTTP cục bộ, nên một bản sao phục vụ mọi invocation đồng thời và bộ nhớ GPU không tăng theo concurrency. Dùng lựa chọn này khi một bản sao model chiếm phần lớn accelerator memory. Các base image vLLM và SGLang của Lambda hoạt động theo cách này: image khởi động server một lần cho mỗi execution environment và server gộp các request đồng thời thành batch. Để thêm logic riêng như kiểm tra request, thay handler mặc định bằng `handler.py` của bạn, chuyển tiếp tới cùng server đó. Để biết thêm về các base image vLLM và SGLang, xem [GPU base images](03-15-07-04-lambda-managed-instances-gpu-base-images.md). Với framework khác, hãy tự khởi động server từ code khởi tạo và chuyển tiếp tới nó từ handler, như mô tả trong [Chạy một model server cho mọi worker process](#4-chạy-một-model-server-cho-mọi-worker-process).

> **Lưu ý**
>
> Bắt đầu với concurrency mặc định và giám sát metric `ExecutionEnvironmentGPUMemoryUsed`. Nếu lượng bộ nhớ GPU dùng tiến gần accelerator memory bạn yêu cầu, hoặc invocation thất bại vì lỗi hết bộ nhớ GPU (ví dụ, `CUDA out of memory`), hãy giảm `PerExecutionEnvironmentMaxConcurrency`. Nếu lượng bộ nhớ GPU dùng thấp hơn nhiều so với accelerator memory và `ExecutionEnvironmentGPUUtilization` thấp khi có tải, hãy tăng nó.

**💡 Giải thích thêm**

Ví dụ model chiếm 5 GB VRAM, concurrency 4:

| Cách | VRAM cho model | Vừa GPU 16 GB? |
| --- | --- | --- |
| Mỗi worker một bản sao | 4 × 5 = 20 GB | Không |
| Dùng chung một server | 5 GB | Có |

Việc mỗi invocation là một process riêng là cách của Python. Runtime Java dùng nhiều thread trong một process (xem [Java runtime](03-15-05-01-lambda-managed-instances-java-runtime.md)).

## 4. Chạy một model server cho mọi worker process

**📘 Theo docs AWS**

Các base image vLLM và SGLang của Lambda khởi động sẵn một inference server cho mỗi execution environment, nên với các image đó bạn chỉ viết một handler chuyển tiếp tới nó. Với framework hoặc base image khác, bạn tự khởi động server. Mỗi worker process import handler và nạp bản sao model riêng, nên bộ nhớ GPU tăng theo concurrency. Với model lớn, hãy chạy một server process sở hữu GPU và model, và cho mọi worker process chuyển tiếp request tới nó qua HTTP cục bộ, để một bản sao phục vụ mọi invocation đồng thời. Vì mỗi worker process khởi tạo độc lập, hãy dùng một lock file trong `/tmp` để chỉ một worker process khởi động server. Các process còn lại chờ tới khi server sẵn sàng.

Ví dụ này dùng một file `model_server.py`.

load_model() và run() là chỗ giữ sẵn cho phần nạp model và inference của bạn. Nếu bạn dùng pattern này trên image vLLM hoặc SGLang, đặt `ENGINE_EXTENSION=off` để image không khởi động server riêng của nó. Để xem một handler chuyển tiếp tới server do image vLLM khởi động, xem [Customize request handling with your own handler](03-15-07-06-lambda-managed-instances-gpu-inference.md).

```python
import torch, uvicorn
from fastapi import FastAPI, Request
app = FastAPI()
model = load_model().to("cuda").eval()          # one process, one copy in VRAM
@app.post("/infer")
async def infer(r: Request):
    with torch.no_grad():
        return {"result": run(model, await r.json())}
uvicorn.run(app, host="127.0.0.1", port=8000)
```

Một file `app.py` định nghĩa code handler và chỉ khởi động model server một lần.

```python
import os, sys, time, socket, subprocess, fcntl, json, urllib.request
PORT, LOCK = 8000, "/tmp/model_server.lock"

def _up():
    with socket.socket() as s:
        s.settimeout(0.2); return s.connect_ex(("127.0.0.1", PORT)) == 0

# Runs once per worker at init. The /tmp lock elects a single worker to start the
# server; the others wait for it to be healthy, then share it.
fd = os.open(LOCK, os.O_CREAT | os.O_RDWR)
fcntl.flock(fd, fcntl.LOCK_EX)
try:
    if not _up():
        subprocess.Popen([sys.executable, "model_server.py"])
        end = time.time() + 600
        while not _up():
            if time.time() > end:
                raise RuntimeError("model server did not start")
            time.sleep(1)
finally:
    fcntl.flock(fd, fcntl.LOCK_UN); os.close(fd)

def handler(event, context):
    req = urllib.request.Request(f"http://127.0.0.1:{PORT}/infer",
        data=json.dumps(event).encode(), headers={"Content-Type": "application/json"})
    with urllib.request.urlopen(req) as r:
        return json.load(r)
```
