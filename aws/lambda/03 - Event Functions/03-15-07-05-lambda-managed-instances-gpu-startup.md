# Optimizing startup time for GPU-accelerated functions

> Nguồn: **AWS Lambda Developer Guide — Optimizing startup time for GPU-accelerated functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-gpu-startup.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Phân tích thời gian khởi động](#1-phân-tích-thời-gian-khởi-động)
2. [Đặt timeout phù hợp](#2-đặt-timeout-phù-hợp)
3. [Tối ưu container image](#3-tối-ưu-container-image)
4. [Lưu artifact lớn trong /tmp](#4-lưu-artifact-lớn-trong-tmp)
5. [Dùng SOCI để lazy-load image](#5-dùng-soci-để-lazy-load-image)
6. [Nạp artifact lớn từ Amazon S3](#6-nạp-artifact-lớn-từ-amazon-s3)
   - [6.1. Ví dụ: stream trọng số model lúc khởi tạo](#61-ví-dụ-stream-trọng-số-model-lúc-khởi-tạo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Function tăng tốc GPU thường đóng gói các thư viện GPU như CUDA cùng với framework ML, có thể làm container image tăng thêm vài gigabyte. Một số function còn nạp các artifact như trọng số model, asset để render hoặc dữ liệu tham chiếu, thường có kích thước hàng gigabyte, trước khi có thể phục vụ request đầu tiên. Cả hai đều thêm thời gian giữa lúc Lambda cấp phát một execution environment và lúc function sẵn sàng xử lý invocation. Trang này giải thích những gì góp vào khoảng thời gian đó và cách rút ngắn nó bằng cách tối ưu container image, lazy-load image bằng Seekable OCI, chọn kích thước `/tmp`, và nạp artifact lớn từ Amazon S3.

## 1. Phân tích thời gian khởi động

**📘 Theo docs AWS**

Trước khi một execution environment mới có thể xử lý invocation, Lambda khởi chạy một GPU instance nếu mọi GPU instance đang chạy đều đã đầy, pull container image và chạy code khởi tạo. Best practice chung là đặt việc nạp artifact, import framework và các thiết lập một lần khác trong code khởi tạo thay vì trong handler. Nhờ vậy, chúng chạy khi execution environment khởi động chứ không chạy ở mỗi invocation. Để xem toàn bộ trình tự, xem [Understanding the Lambda Managed Instances execution environment](03-15-02-06-lambda-managed-instances-execution-environment.md). Function tăng tốc GPU mất nhiều thời gian hơn các Event Function khác trên Lambda Managed Instances ở hai trong số các bước này:

- **Pull container image** – Lambda tải các layer của image từ Amazon ECR và giải nén chúng vào storage cục bộ trước khi khởi động container. GPU image thường nặng vài gigabyte, nên bước này thường chiếm phần lớn thời gian khởi động. Việc giải nén tốn nhiều CPU và có thể lâu hơn cả việc tải. Lambda tải các layer đồng thời và giải nén từng layer ngay khi nó tới, nên trải nội dung ra nhiều layer thay vì dồn vào một layer lớn sẽ rút ngắn bước này.
- **Khởi tạo** – Lambda chạy code khởi tạo trước khi execution environment xử lý invocation đầu tiên. Với workload GPU, việc này thường gồm import framework, khởi tạo CUDA, và tải rồi nạp các artifact mà workload cần, như nạp trọng số model vào bộ nhớ GPU hoặc asset của cảnh vào `/tmp`.

## 2. Đặt timeout phù hợp

**📘 Theo docs AWS**

- **Tính cả thời gian khởi tạo.** – Trên Lambda Managed Instances, timeout khởi tạo là giá trị lớn nhất giữa 130 giây và function timeout đã cấu hình, tối đa 900 giây (15 phút). Nếu code khởi tạo tải và nạp artifact lớn, hãy đặt function timeout đủ cao để bao trùm việc đó, và giữ bản thân việc khởi tạo dưới 15 phút. Publish một phiên bản function sẽ khởi động các execution environment, nên khởi tạo lâu cũng làm chậm việc phiên bản đạt trạng thái `Active`. Các base image vLLM và SGLang áp dụng thêm một giới hạn thứ hai: chúng chờ `VLLM_SERVER_TIMEOUT` hoặc `SGLANG_SERVER_TIMEOUT` giây (mặc định 600) để inference server sẵn sàng, độc lập với function timeout. Với model nạp lâu hơn, hãy tăng biến này lên ngay dưới function timeout. Để biết thêm về vòng đời execution environment, xem [Execution environment lifecycle for Lambda Managed Instances](03-15-02-06-lambda-managed-instances-execution-environment.md).
- **Cấu hình function timeout cho invocation đầu tiên.** – Nếu handler tải hoặc nạp artifact ở invocation đầu tiên thay vì trong code khởi tạo, hãy đặt function timeout đủ cao để bao trùm việc nạp đó cộng với thời lượng invocation bình thường. Để biết giới hạn timeout theo loại invocation, xem [Configure Lambda Event Function timeout](03-07-07-configuration-timeout.md).

## 3. Tối ưu container image

**📘 Theo docs AWS**

Function tăng tốc GPU hỗ trợ container image tới 32 GB, so với 10 GB của các Event Function khác. Giới hạn cao hơn cho phép bạn đóng gói các framework GPU và thư viện CUDA mà những workload này cần. Tuy nhiên, image lớn hơn nghĩa là thời gian tải lâu hơn ở mỗi execution environment mới. Trong image, một file đơn lẻ có thể nặng tối đa 10 GB. Nếu image chứa file lớn hơn, việc publish phiên bản function thất bại trong lúc kích hoạt. Nếu một model checkpoint hoặc artifact khác lớn hơn 10 GB, hãy chia nó thành nhiều file, hoặc để nó ngoài image và nạp lúc khởi tạo. Các cách làm sau giữ cho việc pull image ngắn.

- **Để artifact lớn ngoài image.** – Đóng gói code, dependency và framework trong image. Nạp trọng số model, asset để render và các dữ liệu lớn khác từ Amazon S3 lúc khởi tạo, bằng cách tải chúng về `/tmp` hoặc stream chúng trực tiếp vào bộ nhớ với S3 connector for PyTorch hoặc Run:ai Model Streamer. Cách này giữ image nhỏ, cho phép đổi artifact mà không build lại image, và loại các file lớn nhất khỏi quá trình pull image. Các base image vLLM và SGLang của Lambda theo pattern này: bạn đặt model bằng biến môi trường `MODEL_ID`, và image nạp model trong lúc khởi tạo, nên việc nạp diễn ra khi bạn publish phiên bản function chứ không phải ở invocation đầu tiên. Để biết thêm về nạp artifact lớn và các GPU base image, xem [Nạp artifact lớn từ Amazon S3](#6-nạp-artifact-lớn-từ-amazon-s3) và [GPU base images](03-15-07-04-lambda-managed-instances-gpu-base-images.md).
- **Bắt đầu từ base image nhỏ nhất dùng được.** – Chọn base image nhỏ nhất của Lambda dùng được cho ứng dụng. Để xem danh sách image có sẵn, xem [GPU base images](03-15-07-04-lambda-managed-instances-gpu-base-images.md).
- **Trải nội dung ra nhiều layer.** – Lambda tải nhiều layer của image đồng thời và giải nén từng layer, một bước tốn nhiều CPU, ngay khi tải xong. Một image dồn nội dung vào một layer rất lớn được pull chậm hơn cùng nội dung đó chia ra nhiều layer. Lý do là layer lớn phải tải xong rồi mới bắt đầu giải nén được, và trong lúc đó không có layer nào khác giải nén. Mỗi lệnh `COPY`, `ADD` và `RUN` trong Dockerfile tạo ra một layer, nên hãy chia nhỏ các lệnh lớn thay vì gộp chúng. Ví dụ, nếu bạn đóng gói trọng số model đã chia shard, hãy copy từng shard bằng một lệnh riêng thay vì copy cả thư mục trong một lệnh:

```dockerfile
# One layer that holds every shard
COPY models/ /opt/models/

# One layer per shard: shards download concurrently, and each unpacks as soon as it arrives
COPY models/model-00001-of-00004.safetensors /opt/models/
COPY models/model-00002-of-00004.safetensors /opt/models/
COPY models/model-00003-of-00004.safetensors /opt/models/
COPY models/model-00004-of-00004.safetensors /opt/models/
```

  Đừng làm phẳng image thành một layer duy nhất, ví dụ bằng cách export file system của container và import nó thành image mới. Đặt nội dung ít thay đổi nhất, như trọng số, ở các layer trước và code handler ở layer cuối. Nhờ vậy, lần build lại dùng lại được các layer đã cache và chỉ push layer nhỏ trên cùng.

**💡 Giải thích thêm**

Code trên trình bày **hai phương án** để so sánh. Đừng chép cả hai vào một Dockerfile, vì khi đó các shard nằm trong image hai lần.

## 4. Lưu artifact lớn trong /tmp

**📘 Theo docs AWS**

Function tăng tốc GPU có thể cấu hình tới 32 GB ephemeral storage trong `/tmp`, so với 10 GB của các Event Function khác. Các artifact mà code khởi tạo tải về, như asset để render hoặc model ở định dạng mà không công cụ streaming nào đọc được, được ghi vào đây. Tải chúng lúc khởi tạo thay vì đóng gói trong image giữ cho việc pull image ngắn, và một `/tmp` có kích thước vừa với artifact cho phép bạn để chúng ngoài image bất kể kích thước. Trọng số model mà một công cụ streaming đọc trực tiếp vào bộ nhớ hoàn toàn không cần `/tmp`; xem [Nạp artifact lớn từ Amazon S3](#6-nạp-artifact-lớn-từ-amazon-s3).

Bạn cấu hình kích thước `/tmp` bằng cài đặt `EphemeralStorage` của function. Hãy đặt kích thước theo các artifact mà code khởi tạo tải về. Để biết thêm thông tin, xem [Configure ephemeral storage for Lambda Event Functions](03-07-05-configuration-ephemeral-storage.md).

> **Lưu ý**
>
> `/tmp` là thư mục duy nhất ghi được trong execution environment. Nội dung của nó tồn tại suốt vòng đời execution environment và mọi invocation chạy trong đó đều dùng được. Bạn không thể đưa sẵn dữ liệu vào `/tmp` trong Dockerfile, vì nó không hiện diện lúc build image.

Base image PyTorch của Lambda đặt `TORCH_HOME` là một đường dẫn dưới `/tmp` để model cache mặc định của PyTorch hoạt động mà không cần sửa code. Nếu bạn dùng framework khác hoặc base image khác, hãy tự đặt thư mục cache của framework. Ví dụ:

```dockerfile
ENV TORCH_HOME=/tmp/torch
```

## 5. Dùng SOCI để lazy-load image

**📘 Theo docs AWS**

Seekable OCI (SOCI) cho phép một execution environment khởi động trước khi toàn bộ container image được tải về. Lambda Managed Instances chỉ lấy các file mà function đọc, vào lúc nó đọc, thay vì tải và giải nén toàn bộ image trước. GPU image thường có các thư viện và asset lớn mà một function cụ thể không bao giờ đọc. Vì vậy, lazy loading giảm thời gian tới invocation đầu tiên và khiến thời gian khởi động ít phụ thuộc hơn nhiều vào tổng kích thước image. SOCI áp dụng cho mọi container image function trên Lambda Managed Instances. Để biết cách nó hoạt động, cách tạo SOCI index cho image và các giới hạn, xem [Lazy-load container images with Seekable OCI (SOCI)](03-15-02-07-lambda-managed-instances-seekable-oci.md).

## 6. Nạp artifact lớn từ Amazon S3

**📘 Theo docs AWS**

Tải một artifact về `/tmp` rồi nạp nó vào bộ nhớ làm phát sinh thêm việc ghi vào và đọc từ storage cục bộ ngoài việc tải. Với trọng số model, hãy stream chúng từ Amazon S3 trực tiếp vào bộ nhớ, dùng các công cụ mô tả trong mục này. Các artifact khác, như asset để render hoặc dữ liệu tham chiếu, không có công cụ streaming; hãy tải chúng về `/tmp` bằng AWS SDK lúc khởi tạo và đặt kích thước `EphemeralStorage` cho chúng như mô tả ở mục trước.

- **Dùng S3 connector for PyTorch.** – Base image PyTorch của Lambda có `s3torchconnector`, stream trọng số từ Amazon S3 vào bộ nhớ CPU bằng AWS Common Runtime, không ghi trung gian vào `/tmp`.

Dùng streaming khi:

- **Model của bạn lớn.** – Streaming tránh chi phí của storage cục bộ trong pattern tải rồi nạp. Lợi ích tăng theo kích thước model.
- **Model lớn hơn `/tmp` đã cấu hình.** – Streaming là lựa chọn duy nhất khi trọng số không vừa trên đĩa.

### 6.1. Ví dụ: stream trọng số model lúc khởi tạo

**📘 Theo docs AWS**

Ví dụ sau nạp một PyTorch state dictionary từ Amazon S3 trong code khởi tạo, bên ngoài handler, và chuyển model lên GPU ở đó. Mỗi worker process trong execution environment chạy code khởi tạo và giữ bản sao model riêng. Vì vậy, việc đọc S3 diễn ra một lần cho mỗi worker process chứ không phải ở mỗi invocation. Để biết thêm thông tin, xem [Concurrency within an execution environment](03-15-07-02-lambda-managed-instances-gpu-scaling.md).

```python
import os
import torch
from s3torchconnector import S3Checkpoint

MODEL_URI = "s3://amzn-s3-demo-bucket/models/model.pt"

# Initialization code: stream the weights into CPU memory once per worker process.
checkpoint = S3Checkpoint(region="us-west-2")
with checkpoint.reader(MODEL_URI) as reader:
    state_dict = torch.load(reader, map_location="cpu", weights_only=True)

model = MyModel()
model.load_state_dict(state_dict)
model.eval()
model.to("cuda")

def handler(event, context):
    with torch.inference_mode():
        return run_inference(model, event)
```

Để so sánh, pattern tải rồi nạp trông như sau:

```python
import boto3, torch

s3 = boto3.client("s3", region_name="us-west-2")
s3.download_file("amzn-s3-demo-bucket", "models/model.pt", "/tmp/model.pt")
state_dict = torch.load("/tmp/model.pt", map_location="cpu", weights_only=True)
```

Đặt S3 bucket cùng AWS Region với function để giảm thiểu độ trễ mạng khi nạp trọng số. Execution role của function cần quyền `s3:GetObject` trên các object mà nó đọc. Nếu bạn dùng các dataset class của connector để đọc mọi object dưới một prefix, role cũng cần quyền `s3:ListBucket` trên bucket.

- **Stream trọng số vào vLLM và SGLang.** – Các base image vLLM và SGLang của Lambda có Run:ai Model Streamer, stream các shard safetensors từ Amazon S3 trực tiếp vào bộ nhớ GPU. Mặc định các image tải model về `/tmp`; streaming loại bỏ bản copy đó và việc phải chọn kích thước `/tmp` đi kèm.

Đưa model lên S3 dưới dạng safetensors. Đặt các shard *.safetensors, `config.json` và các file tokenizer dưới một S3 prefix cùng Region với function:

```bash
huggingface-cli download Qwen/Qwen2.5-1.5B-Instruct --local-dir ./model
aws s3 sync ./model s3://amzn-s3-demo-bucket/models/Qwen2.5-1.5B-Instruct/
```

Đặt các biến môi trường sau trên function:

```
MODEL_ID=s3://amzn-s3-demo-bucket/models/Qwen2.5-1.5B-Instruct/
VLLM_LOAD_FORMAT=runai_streamer
SERVED_MODEL_NAME=qwen2.5-1.5b-instruct
```

Cấp quyền truy cập và đường mạng. Execution role của function cần `s3:GetObject` và `s3:ListBucket` trên prefix; streamer dùng credential của function. VPC của capacity provider cần một đường đi tới Amazon S3 qua gateway VPC endpoint hoặc NAT gateway.

Để biết thêm về streaming vào vLLM và SGLang, xem [tài liệu vLLM](https://docs.vllm.ai/en/stable/models/extensions/runai_model_streamer/) trên website của vLLM và [tài liệu SGLang](https://lmsysorg.mintlify.app/docs/advanced_features/object_storage) trên website của SGLang. Để biết thêm về các base image, xem [GPU base images](03-15-07-04-lambda-managed-instances-gpu-base-images.md).

**💡 Giải thích thêm**

Thứ tự nên làm khi function GPU khởi động chậm:

1. Chuyển model ra khỏi image, để trên S3 cùng Region.
2. Stream model vào bộ nhớ thay vì tải về `/tmp`.
3. Dùng image có SOCI index.
4. Chia image thành nhiều layer.
