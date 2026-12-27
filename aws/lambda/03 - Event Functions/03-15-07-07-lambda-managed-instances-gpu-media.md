# Run media and graphics workloads on GPU-accelerated functions

> Nguồn: **AWS Lambda Developer Guide — Run media and graphics workloads on GPU-accelerated functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-gpu-media.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Ví dụ 1: Transcode video bằng encoder và decoder của GPU](#1-ví-dụ-1-transcode-video-bằng-encoder-và-decoder-của-gpu)
   - [1.1. Bước 1: Build và push image](#11-bước-1-build-và-push-image)
   - [1.2. Bước 2: Tạo function](#12-bước-2-tạo-function)
   - [1.3. Bước 3: Publish và invoke function](#13-bước-3-publish-và-invoke-function)
   - [1.4. Bước 4: Transcode nhiều file song song](#14-bước-4-transcode-nhiều-file-song-song)
   - [1.5. Dọn dẹp](#15-dọn-dẹp)
2. [Ví dụ 2: Render hình ảnh bằng OpenGL không cần màn hình](#2-ví-dụ-2-render-hình-ảnh-bằng-opengl-không-cần-màn-hình)
   - [2.1. Bước 1: Build và push image](#21-bước-1-build-và-push-image)
   - [2.2. Bước 2: Tạo function](#22-bước-2-tạo-function)
   - [2.3. Bước 3: Publish và invoke function](#23-bước-3-publish-và-invoke-function)
   - [2.4. Dọn dẹp](#24-dọn-dẹp)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

GPU trong các họ instance mà Lambda Managed Instances hỗ trợ có các engine encode và decode video bằng phần cứng (NVENC và NVDEC) và hỗ trợ render bằng OpenGL và Vulkan. Các engine này tách biệt với các lõi CUDA, nên một function transcode hoặc render dùng GPU mà không cần code CUDA nào. Trang này trình bày một function transcode video dùng encoder và decoder phần cứng, và một function render dùng OpenGL không cần màn hình. Mỗi ví dụ giả định bạn đã có một GPU capacity provider. Các resource bạn tạo trong những ví dụ này có thể phát sinh phí cho AWS account. Để biết thêm về hỗ trợ GPU và các base image, xem [GPU support for Lambda Managed Instances](03-15-07-00-lambda-managed-instances-gpu.md) và [GPU base images](03-15-07-04-lambda-managed-instances-gpu-base-images.md).

Codec là định dạng nén của một luồng video, như H.264, HEVC hoặc AV1. NVDEC decode video đã nén thành các frame và NVENC encode các frame thành video nén. Các codec mà mỗi engine xử lý phụ thuộc vào thế hệ GPU:

| GPU (họ instance) | Decode | Encode |
| --- | --- | --- |
| T4 (G4dn) | H.264, HEVC | H.264, HEVC |
| A10G (G5) | H.264, HEVC, AV1 | H.264, HEVC |
| L4 (G6, Gr6, G6f, Gr6f) | H.264, HEVC, AV1 | H.264, HEVC, AV1 |
| L40S (G6e) | H.264, HEVC, AV1 | H.264, HEVC, AV1 |

Để xem danh sách đầy đủ, gồm VP9 và các codec cũ hơn, xem [NVIDIA video encode and decode GPU support matrix](https://developer.nvidia.com/video-encode-decode-support-matrix) trên website của NVIDIA.

Các GPU base image được publish trong ECR gallery công khai của Lambda tại `public.ecr.aws/lambda/deep-learning-containers/<framework>:<tag>`, ví dụ `public.ecr.aws/lambda/deep-learning-containers/pytorch:cuda-v1`. Các ví dụ trên trang này ghim tag `cuda-v1` của image PyTorch và image base, tag này theo bản phát hành 1.x mới nhất của mỗi image. Để biết các image và tag có sẵn, xem [GPU base images](03-15-07-04-lambda-managed-instances-gpu-base-images.md). Các ví dụ push image bạn build lên Amazon ECR repository của bạn ở us-east-2. Hãy thay bằng Region nơi bạn build.

Dùng các GPU instance type có GPU nguyên cho function media và render. Trên các instance type có GPU một phần (G6f và Gr6f), các engine encoder, decoder và đồ họa được dùng chung với các instance khác trên cùng GPU vật lý, nên thông lượng của function thay đổi theo tải của chúng. Trên các họ instance được hỗ trợ khác, mỗi execution environment có riêng cả GPU và các engine của nó. Cả hai ví dụ yêu cầu 16 GB accelerator memory, nên chúng được đặt trên một GPU nguyên.

## 1. Ví dụ 1: Transcode video bằng encoder và decoder của GPU

**📘 Theo docs AWS**

Trong ví dụ này, bạn xây dựng một function tải một file video từ Amazon S3, decode nó bằng NVDEC, encode lại thành H.264 bằng NVENC, và upload kết quả. Function chạy FFmpeg, thực hiện việc decode và encode với các engine GPU được chọn. Base image PyTorch có sẵn FFmpeg được build với tăng tốc phần cứng NVIDIA, nên không cần cài đặt. Ví dụ này yêu cầu file video nguồn là H.264 hoặc HEVC. Với codec nguồn mà NVDEC không decode được, như ProRes, FFmpeg decode trên CPU và chỉ phần encode chạy trên GPU, nên invocation lâu hơn. Để biết các codec mà mỗi GPU decode được, xem [bảng codec được hỗ trợ](#0-phần-mở-đầu).

> **Lưu ý**
>
> Function đọc và ghi vào một Amazon S3 bucket cùng Region, nên execution role của nó cần `s3:GetObject` trên các object đầu vào và `s3:PutObject` trên prefix đầu ra, và các subnet của capacity provider cần một đường đi tới Amazon S3 qua gateway endpoint hoặc NAT gateway.

### 1.1. Bước 1: Build và push image

**📘 Theo docs AWS**

Tạo một thư mục với hai file sau.

Dockerfile:

```dockerfile
FROM public.ecr.aws/lambda/deep-learning-containers/pytorch:cuda-v1

COPY handler.py /var/task/
CMD ["handler.handler"]
```

handler.py:

```python
import os
import subprocess
import tempfile

import boto3

s3 = boto3.client("s3")

def handler(event, context):
    bucket = event["bucket"]
    key = event["key"]
    output_key = event.get("output_key", "output/" + os.path.basename(key))

    # Concurrent invocations in the same execution environment share /tmp, so each
    # invocation works in its own directory, which is removed when the invocation ends.
    with tempfile.TemporaryDirectory(dir="/tmp") as workdir:
        src = os.path.join(workdir, "input" + os.path.splitext(key)[1])
        dst = os.path.join(workdir, "output.mp4")

        s3.download_file(bucket, key, src)

        subprocess.run(
            [
                "ffmpeg", "-y",
                "-hwaccel", "cuda", "-hwaccel_output_format", "cuda",
                "-i", src,
                "-c:v", "h264_nvenc", "-preset", "p4", "-b:v", "5M",
                "-c:a", "aac",
                dst,
            ],
            check=True,
        )

        s3.upload_file(dst, bucket, output_key)

    return {"bucket": bucket, "output_key": output_key}
```

Handler tuân theo các cách làm sau:

- **Decode và encode trên GPU** – `-hwaccel cuda` decode đầu vào bằng NVDEC và `-hwaccel_output_format cuda` giữ các frame đã decode trong bộ nhớ GPU. Nhờ vậy, các frame đi thẳng tới encoder `h264_nvenc` mà không phải đi vòng qua bộ nhớ CPU.
- **Dùng một thư mục làm việc riêng cho mỗi invocation** – `/tmp` là thư mục duy nhất ghi được trong execution environment, và mọi invocation đồng thời trong execution environment đó dùng chung nó. Một thư mục tạm cho mỗi invocation giữ các file tách biệt và được xóa khi kết thúc, nên các invocation lặp lại không làm đầy storage.
- **Encode audio bằng AAC** – `-c:a aac` encode lại audio trên CPU; việc encode audio không được GPU tăng tốc. Copy nguyên audio nguồn bằng `-c:a copy` bỏ qua công việc đó, nhưng chỉ tạo ra MP4 phát được khi audio nguồn đã ở codec mà các trình phát MP4 mong đợi, như AAC. Các nguồn có audio PCM, như bản master ProRes hoặc MXF, cần encode lại.

Build image và push nó lên Amazon ECR.

Dùng AWS CLI:

```bash
aws ecr create-repository --repository-name my-transcode-function --region us-east-2

aws ecr get-login-password --region us-east-2 | \
  docker login --username AWS --password-stdin 111122223333.dkr.ecr.us-east-2.amazonaws.com

docker build -t my-transcode-function .
docker tag my-transcode-function:latest 111122223333.dkr.ecr.us-east-2.amazonaws.com/my-transcode-function:v1
docker push 111122223333.dkr.ecr.us-east-2.amazonaws.com/my-transcode-function:v1
```

### 1.2. Bước 2: Tạo function

**📘 Theo docs AWS**

Tạo một function từ image bạn đã push, dùng GPU capacity provider của bạn. Đặt ephemeral storage đủ lớn cho các file đầu vào và đầu ra, và `PerExecutionEnvironmentMaxConcurrency` là 1, để mỗi file có riêng các engine encoder và decoder và lần chạy đầu cho bạn biết thời gian transcode của một file. Bước 4 tăng concurrency để xử lý nhiều file cùng lúc; handler đã giữ thư mục làm việc riêng cho mỗi invocation nên hoạt động được ở cả hai cài đặt. Ví dụ này invoke function đồng bộ. Với các video mất nhiều thời gian transcode hơn mức một invocation đồng bộ cho phép, hãy invoke function bất đồng bộ, ví dụ từ một event của Amazon S3. Đặt timeout tương ứng. Để biết giới hạn timeout theo loại invocation, xem [Configure Lambda Event Function timeout](03-07-07-configuration-timeout.md).

Dùng AWS CLI:

```bash
aws lambda create-function \
  --function-name my-transcode-function \
  --package-type Image \
  --code ImageUri=111122223333.dkr.ecr.us-east-2.amazonaws.com/my-transcode-function:v1 \
  --role arn:aws:iam::111122223333:role/my-transcode-function-role \
  --memory-size 8192 \
  --timeout 900 \
  --ephemeral-storage '{"Size":10240}' \
  --accelerator-config '{"AcceleratorMemorySize":16}' \
  --capacity-provider-config '{"LambdaManagedInstancesCapacityProviderConfig":{"CapacityProviderArn":"arn:aws:lambda:us-east-2:111122223333:capacity-provider:my-gpu-capacity-provider","PerExecutionEnvironmentMaxConcurrency":1,"ExecutionEnvironmentMemoryGiBPerVCpu":4}}'
```

**💡 Giải thích thêm**

Nếu kích hoạt bằng event của Amazon S3, lưu ý hai điều:

- Handler mẫu đọc `event["bucket"]` và `event["key"]`, còn event của S3 đặt chúng ở `Records[0].s3.bucket.name` và `Records[0].s3.object.key`. Phải sửa handler.
- Kết quả được ghi vào cùng bucket. Hãy giới hạn trigger ở prefix `input/`, nếu không file đầu ra lại kích hoạt function và tạo vòng lặp vô tận.

### 1.3. Bước 3: Publish và invoke function

**📘 Theo docs AWS**

Publish function vào `$LATEST.PUBLISHED` và chờ nó trở thành `Active`.

Dùng AWS CLI:

```bash
aws lambda publish-version --function-name my-transcode-function --publish-to LATEST_PUBLISHED

aws lambda get-function-configuration \
  --function-name my-transcode-function \
  --qualifier '$LATEST.PUBLISHED' \
  --query State
```

Khi trạng thái là Active, invoke function với bucket và key của video mẫu.

```bash
aws lambda invoke \
  --function-name my-transcode-function \
  --cli-binary-format raw-in-base64-out \
  --payload '{"bucket":"amzn-s3-demo-bucket","key":"input/sample.mp4"}' \
  response.json

cat response.json
aws s3 ls s3://amzn-s3-demo-bucket/output/
```

File đã transcode nằm ở output/sample.mp4.

> **Lưu ý**
>
> Các metric GPUUtilization và ExecutionEnvironmentGPUUtilization đo hoạt động trên các lõi tính toán của GPU. Encoder và decoder là các engine riêng, nên một function transcode giữ các metric này ở mức thấp ngay cả khi đang dùng hết NVENC và NVDEC. Hãy dùng metric Duration của function để hiểu thông lượng transcode.

### 1.4. Bước 4: Transcode nhiều file song song

**📘 Theo docs AWS**

Tăng `PerExecutionEnvironmentMaxConcurrency` lên 4 và publish lại `$LATEST.PUBLISHED` để một execution environment xử lý bốn file cùng lúc. Các engine encoder và decoder nhận việc từ các session đồng thời qua hàng đợi phần cứng, nên concurrency không nhân thông lượng encode lên theo tỷ lệ thuận. Mức tăng phụ thuộc vào số engine encoder trên GPU: T4 (G4dn) và A10G (G5) có một, L4 (G6, Gr6, G6f và Gr6f) có hai, và L40S (G6e) có ba. Concurrency cũng cho phép việc tải về, upload và phần việc CPU của một số invocation chạy chồng lên việc encode của các invocation khác. Điều này tăng mức sử dụng engine và rút ngắn tổng thời gian cho một lô file.

Dùng AWS CLI:

```bash
aws lambda update-function-configuration \
  --function-name my-transcode-function \
  --capacity-provider-config '{"LambdaManagedInstancesCapacityProviderConfig":{"CapacityProviderArn":"arn:aws:lambda:us-east-2:111122223333:capacity-provider:my-gpu-capacity-provider","PerExecutionEnvironmentMaxConcurrency":4,"ExecutionEnvironmentMemoryGiBPerVCpu":4}}'

aws lambda publish-version --function-name my-transcode-function --publish-to LATEST_PUBLISHED
```

Mỗi invocation đồng thời chạy một tiến trình FFmpeg riêng, nên hãy đặt MemorySize và ephemeral storage theo số file được xử lý cùng lúc. Mỗi worker cũng khởi tạo module handler, gồm cả client của AWS SDK, trước khi phiên bản trở thành Active. Vì vậy, concurrency cao hơn cần nhiều bộ nhớ hơn cho việc khởi tạo ngay cả khi bản thân các invocation nhỏ.

GPU trong các họ instance được hỗ trợ là GPU data center, không giới hạn số session encoder đồng thời. Mức trần về số file mà một execution environment transcode cùng lúc là thông lượng của các engine encoder và decoder cùng phần việc CPU xung quanh. Mức trần này không phải là một con số session.

### 1.5. Dọn dẹp

**📘 Theo docs AWS**

Xóa function, rồi xóa capacity provider nếu bạn không còn cần nó.

Dùng AWS CLI:

```bash
aws lambda delete-function --function-name my-transcode-function
aws lambda delete-capacity-provider --capacity-provider-name my-gpu-capacity-provider
```

## 2. Ví dụ 2: Render hình ảnh bằng OpenGL không cần màn hình

**📘 Theo docs AWS**

Trong ví dụ này, bạn xây dựng một function render một frame bằng OpenGL trên GPU và ghi nó vào Amazon S3 dưới dạng PNG. Function không gắn với màn hình nào, nên nó tạo OpenGL context qua EGL trực tiếp trên thiết bị GPU. Cách tiếp cận này cũng áp dụng cho mọi renderer hoặc game engine có thể nhắm tới EGL, và cho các ứng dụng Vulkan, vốn cũng không cần display server. Function ghi vào một Amazon S3 bucket cùng Region, nên execution role của nó cần quyền `s3:PutObject` trên bucket. Các subnet của capacity provider cần một đường đi tới Amazon S3 qua gateway endpoint hoặc NAT gateway.

### 2.1. Bước 1: Build và push image

**📘 Theo docs AWS**

Tạo một thư mục với hai file sau. Image bắt đầu từ base image, có Lambda runtime và các thư viện CUDA nhưng không có framework ML. Nó thêm thư viện OpenGL dispatch và các binding Python.

Dockerfile:

```dockerfile
FROM public.ecr.aws/lambda/deep-learning-containers/base:cuda-v1

RUN dnf install -y libglvnd-egl libglvnd-opengl libX11 && dnf clean all
RUN pip install --no-cache-dir PyOpenGL numpy pillow boto3

# PyOpenGL defaults to the GLX platform on Linux. Select EGL so that it resolves
# EGL entry points through eglGetProcAddress and needs no X server.
ENV PYOPENGL_PLATFORM=egl

COPY handler.py /var/task/
CMD ["handler.handler"]
```

handler.py:

```python
import io
import os

import boto3
import numpy as np
from OpenGL import EGL, GL
from OpenGL.EGL.EXT.device_base import eglQueryDevicesEXT
from OpenGL.EGL.EXT.platform_base import eglGetPlatformDisplayEXT
from OpenGL.EGL.EXT.platform_device import EGL_PLATFORM_DEVICE_EXT
from OpenGL.raw.EGL._types import EGLDeviceEXT
from PIL import Image

WIDTH, HEIGHT = 1024, 1024
s3 = boto3.client("s3")
_context_pid = None

def create_context():
    # Enumerate GPUs as EGL devices and open the first one, without a display server.
    devices = (EGLDeviceEXT * 8)()
    num_devices = EGL.EGLint()
    eglQueryDevicesEXT(8, devices, num_devices)
    if num_devices.value == 0:
        raise RuntimeError("No EGL devices found")
    display = eglGetPlatformDisplayEXT(EGL_PLATFORM_DEVICE_EXT, devices[0], None)
    if not EGL.eglInitialize(display, None, None):
        raise RuntimeError(f"eglInitialize failed: {hex(EGL.eglGetError())}")

    config_attribs = np.array([
        EGL.EGL_SURFACE_TYPE, EGL.EGL_PBUFFER_BIT,
        EGL.EGL_RENDERABLE_TYPE, EGL.EGL_OPENGL_BIT,
        EGL.EGL_RED_SIZE, 8, EGL.EGL_GREEN_SIZE, 8, EGL.EGL_BLUE_SIZE, 8,
        EGL.EGL_NONE,
    ], dtype=np.int32)
    configs = (EGL.EGLConfig * 1)()
    num_configs = EGL.EGLint()
    EGL.eglChooseConfig(display, config_attribs, configs, 1, num_configs)
    if num_configs.value == 0:
        raise RuntimeError("No matching EGL config")

    surface_attribs = np.array([EGL.EGL_WIDTH, WIDTH, EGL.EGL_HEIGHT, HEIGHT, EGL.EGL_NONE], dtype=np.int32)
    surface = EGL.eglCreatePbufferSurface(display, configs[0], surface_attribs)
    EGL.eglBindAPI(EGL.EGL_OPENGL_API)
    context = EGL.eglCreateContext(display, configs[0], EGL.EGL_NO_CONTEXT, None)
    if not EGL.eglMakeCurrent(display, surface, surface, context):
        raise RuntimeError(f"eglMakeCurrent failed: {hex(EGL.eglGetError())}")


def ensure_context():
    # An EGL context belongs to the process that created it. Create one in each
    # worker process on its first invocation and reuse it afterwards.
    global _context_pid
    if _context_pid != os.getpid():
        create_context()
        _context_pid = os.getpid()


def handler(event, context):
    ensure_context()

    # Draw a color gradient triangle.
    GL.glViewport(0, 0, WIDTH, HEIGHT)
    GL.glClearColor(0.1, 0.1, 0.1, 1.0)
    GL.glClear(GL.GL_COLOR_BUFFER_BIT)
    GL.glBegin(GL.GL_TRIANGLES)
    GL.glColor3f(1.0, 0.0, 0.0); GL.glVertex2f(-0.8, -0.8)
    GL.glColor3f(0.0, 1.0, 0.0); GL.glVertex2f(0.8, -0.8)
    GL.glColor3f(0.0, 0.0, 1.0); GL.glVertex2f(0.0, 0.8)
    GL.glEnd()
    GL.glFinish()

    pixels = GL.glReadPixels(0, 0, WIDTH, HEIGHT, GL.GL_RGB, GL.GL_UNSIGNED_BYTE)
    image = Image.frombytes("RGB", (WIDTH, HEIGHT), pixels).transpose(Image.FLIP_TOP_BOTTOM)

    buffer = io.BytesIO()
    image.save(buffer, format="PNG")
    buffer.seek(0)
    key = event.get("output_key", "renders/frame.png")
    s3.upload_fileobj(buffer, event["bucket"], key)
    return {"bucket": event["bucket"], "output_key": key, "renderer": GL.glGetString(GL.GL_RENDERER).decode()}
```

Handler tuân theo các cách làm sau:

- **Tạo OpenGL context một lần cho mỗi worker process** – Một EGL context thuộc về process tạo ra nó. Vì vậy handler tạo context ở invocation đầu tiên trong mỗi worker process và dùng lại nó cho các invocation sau. Phép kiểm tra `_context_pid` tạo context mới nếu handler chạy trong một process không sở hữu context nào. Với `PerExecutionEnvironmentMaxConcurrency` đặt là 1, chỉ có một worker process, và context được tạo một lần cho mỗi execution environment.
- **Liệt kê GPU qua các EGL device extension** – EGL_EXT_device_enumeration và EGL_EXT_platform_device cung cấp một display cho chính GPU. Không cần X server hay Wayland compositor. EGL pbuffer surface thay cho một cửa sổ.
- **Kiểm tra renderer** – Response có GL_RENDERER, nêu tên GPU khi render phần cứng đang hoạt động, ví dụ NVIDIA L4/PCIe/SSE2. Nếu nó nêu tên một software renderer như llvmpipe, GPU không được sử dụng.

Build image và push nó lên Amazon ECR.

Dùng AWS CLI:

```bash
aws ecr create-repository --repository-name my-render-function --region us-east-2

aws ecr get-login-password --region us-east-2 | \
  docker login --username AWS --password-stdin 111122223333.dkr.ecr.us-east-2.amazonaws.com

docker build -t my-render-function .
docker tag my-render-function:latest 111122223333.dkr.ecr.us-east-2.amazonaws.com/my-render-function:v1
docker push 111122223333.dkr.ecr.us-east-2.amazonaws.com/my-render-function:v1
```

### 2.2. Bước 2: Tạo function

**📘 Theo docs AWS**

Dùng AWS CLI:

```bash
aws lambda create-function \
  --function-name my-render-function \
  --package-type Image \
  --code ImageUri=111122223333.dkr.ecr.us-east-2.amazonaws.com/my-render-function:v1 \
  --role arn:aws:iam::111122223333:role/my-render-function-role \
  --memory-size 4096 \
  --timeout 60 \
  --accelerator-config '{"AcceleratorMemorySize":16}' \
  --capacity-provider-config '{"LambdaManagedInstancesCapacityProviderConfig":{"CapacityProviderArn":"arn:aws:lambda:us-east-2:111122223333:capacity-provider:my-gpu-capacity-provider","PerExecutionEnvironmentMaxConcurrency":1,"ExecutionEnvironmentMemoryGiBPerVCpu":4}}'
```

### 2.3. Bước 3: Publish và invoke function

**📘 Theo docs AWS**

Dùng AWS CLI:

```bash
aws lambda publish-version --function-name my-render-function --publish-to LATEST_PUBLISHED

aws lambda get-function-configuration \
  --function-name my-render-function \
  --qualifier '$LATEST.PUBLISHED' \
  --query State
```

Khi trạng thái là Active, invoke function và tải frame đã render về.

```bash
aws lambda invoke \
  --function-name my-render-function \
  --cli-binary-format raw-in-base64-out \
  --payload '{"bucket":"amzn-s3-demo-bucket"}' \
  response.json

cat response.json
aws s3 cp s3://amzn-s3-demo-bucket/renders/frame.png .
```

Response nêu tên GPU trong field renderer, ví dụ {"bucket": "amzn-s3-demo-bucket", "output_key": "renders/frame.png", "renderer": "NVIDIA L4/PCIe/SSE2"}, và frame.png hiển thị một tam giác chuyển màu.

### 2.4. Dọn dẹp

**📘 Theo docs AWS**

Xóa function, rồi xóa capacity provider nếu bạn không còn cần nó.

Dùng AWS CLI:

```bash
aws lambda delete-function --function-name my-render-function
aws lambda delete-capacity-provider --capacity-provider-name my-gpu-capacity-provider
```

**💡 Giải thích thêm**

Các lệnh dọn dẹp trong trang này chưa xóa Amazon ECR repository. Nếu không dùng nữa, xóa thêm `my-transcode-function` và `my-render-function` bằng `aws ecr delete-repository --force --repository-name ...`, vì image lưu trong ECR vẫn tính phí.
