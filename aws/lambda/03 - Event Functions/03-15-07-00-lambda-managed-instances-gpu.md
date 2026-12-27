# Run GPU-accelerated Event Functions on Lambda Managed Instances

> Nguồn: **AWS Lambda Developer Guide — Run GPU-accelerated Event Functions on Lambda Managed Instances**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-gpu.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các khả năng chính](#1-các-khả-năng-chính)
2. [Khi nào dùng function tăng tốc GPU](#2-khi-nào-dùng-function-tăng-tốc-gpu)
3. [Cách hoạt động](#3-cách-hoạt-động)
4. [Các GPU instance được hỗ trợ](#4-các-gpu-instance-được-hỗ-trợ)
5. [Gán GPU](#5-gán-gpu)
6. [Hiểu về accelerator memory](#6-hiểu-về-accelerator-memory)
7. [Giới hạn](#7-giới-hạn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với AWS Lambda Managed Instances, bạn có thể chạy Event Function trên các Amazon EC2 instance có GPU. Giống mọi Event Function, bạn có thể invoke các function tăng tốc GPU đồng bộ, bất đồng bộ hoặc qua [event source mapping (ESM)](03-08-03-00-invocation-eventsourcemapping.md) từ hơn 200 AWS service. Lambda quản lý các GPU instance bên dưới, gồm auto-scaling, định tuyến request và load balancing.

Lambda cũng quản lý GPU driver trên các instance này và cung cấp các base container image chứa những framework và thư viện GPU phổ biến (vLLM, SGLang và PyTorch) để bạn bắt đầu. Bạn có thể dùng nguyên các base image này, mở rộng chúng bằng chức năng của mình, hoặc dùng container image riêng. Để tối ưu việc sử dụng tài nguyên GPU, Lambda chạy nhiều invocation đồng thời trong mỗi execution environment và scale ngang các instance bên dưới dựa trên mức sử dụng GPU, mức sử dụng CPU và concurrency.

**Các trang con**

- [Getting started with GPU-accelerated Event Functions](03-15-07-01-lambda-managed-instances-gpu-getting-started.md)
- [Understanding scaling and concurrency for GPU-accelerated Event Functions](03-15-07-02-lambda-managed-instances-gpu-scaling.md)
- [Monitoring GPU-accelerated Event Functions](03-15-07-03-lambda-managed-instances-gpu-monitoring.md)
- [GPU base images for Lambda Managed Instances](03-15-07-04-lambda-managed-instances-gpu-base-images.md)
- [Optimizing startup time for GPU-accelerated functions](03-15-07-05-lambda-managed-instances-gpu-startup.md)
- [Run inference workloads on GPU-accelerated functions](03-15-07-06-lambda-managed-instances-gpu-inference.md)
- [Run media and graphics workloads on GPU-accelerated functions](03-15-07-07-lambda-managed-instances-gpu-media.md)
- [Best practices for GPU-accelerated functions on Lambda Managed Instances](03-15-07-08-lambda-managed-instances-gpu-best-practices.md)
- [Troubleshooting GPU-accelerated functions on Lambda Managed Instances](03-15-07-09-lambda-managed-instances-gpu-troubleshooting.md)

**💡 Giải thích thêm**

Với người viết Java: mọi base image GPU và mọi mẫu trong phần này đều dùng Python. Cách dùng thực tế nhất là để function GPU chạy bằng image có sẵn, còn ứng dụng Java **gọi** nó như một Lambda function bình thường. Có mẫu Java ở trang [Run inference workloads](03-15-07-06-lambda-managed-instances-gpu-inference.md).

## 1. Các khả năng chính

**📘 Theo docs AWS**

Lambda Event Function tăng tốc GPU cung cấp các khả năng sau:

- **Hạ tầng GPU được quản lý** – Lambda khởi chạy các GPU instance trong account của bạn và quản lý vòng đời, việc vá hệ điều hành và GPU driver, health check và scaling của chúng.
- **Base image dựng sẵn** – Lambda cung cấp các GPU base image có CUDA, PyTorch, CuPy, và các inference server vLLM và SGLang. Các thư viện trong mỗi image tương thích với GPU driver mà Lambda cài, nên bạn không cần tự khớp phiên bản thư viện với driver. Bạn cũng có thể mở rộng các base image này bằng thư viện khác, hoặc tự build image từ đầu. Để biết thêm thông tin, xem [GPU base images for Lambda Managed Instances](03-15-07-04-lambda-managed-instances-gpu-base-images.md).
- **Scaling dựa trên GPU** – Các capacity provider có GPU instance type scale theo mức sử dụng GPU, bên cạnh mức sử dụng CPU và concurrency. Để tránh trả tiền cho GPU capacity nhàn rỗi, bạn có thể bật [scale về 0](03-15-02-03-lambda-managed-instances-scaling.md). Để biết thêm thông tin, xem [How scaling works for GPU-accelerated Event Functions](03-15-07-02-lambda-managed-instances-gpu-scaling.md).
- **Concurrency trong một execution environment** – Mỗi execution environment xử lý nhiều invocation cùng lúc. Bạn kiểm soát điều này bằng cài đặt `PerExecutionEnvironmentMaxConcurrency`. Để biết thêm thông tin, xem [How concurrency works for GPU-accelerated Event Functions](03-15-07-02-lambda-managed-instances-gpu-scaling.md).
- **Image và ephemeral storage lớn hơn** – Function tăng tốc GPU hỗ trợ container image và ephemeral storage lớn hơn các Event Function khác. Để biết các giá trị, xem [Giới hạn](#7-giới-hạn).
- **Tối ưu việc khởi động execution environment** – Để giảm thời gian khởi động với image lớn, dùng lazy loading với Seekable OCI (SOCI), và nạp trọng số model từ Amazon S3 bằng Amazon S3 Connector for PyTorch hoặc Run:ai Model Streamer có sẵn trong các base image. Các GPU base image của Lambda có hậu tố tag `-soci` (ví dụ, `base:cuda-v1-soci`) có sẵn SOCI index, nên lazy loading hoạt động mà không cần thiết lập thêm. Để biết thêm thông tin, xem [Optimizing startup time](03-15-07-05-lambda-managed-instances-gpu-startup.md).
- **GPU compute hướng sự kiện** – Function tăng tốc GPU hỗ trợ cùng các event source như Event Function chạy trên x86 và Arm. Để biết thêm về event source, xem [Invoking Lambda with events from other AWS services](03-11-00-lambda-services.md).
- **Khả năng quan sát GPU tích hợp sẵn** – Lambda publish các metric về mức sử dụng GPU, mức sử dụng bộ nhớ GPU, lượng bộ nhớ GPU đã dùng và mức sử dụng điện năng GPU lên Amazon CloudWatch Metrics và hiển thị chúng trong Lambda console, ở cả mức capacity provider và mức function. Để biết thêm thông tin, xem [Monitoring GPU-accelerated functions](03-15-07-03-lambda-managed-instances-gpu-monitoring.md).
- **Mô hình giá EC2** – Function tăng tốc GPU dùng cùng mô hình giá như các function khác trên Lambda Managed Instances. Để biết chi tiết, xem [AWS Lambda pricing](https://aws.amazon.com/lambda/pricing/).

## 2. Khi nào dùng function tăng tốc GPU

**📘 Theo docs AWS**

Function tăng tốc GPU phù hợp với các workload AI và không phải AI dựa vào tính toán song song cao, như các phép toán ma trận lớn hoặc xử lý theo từng pixel và từng frame. Dùng khả năng này khi:

- **Workload của bạn hướng sự kiện** – GPU compute chạy như một bước trong ứng dụng. Nó được kích hoạt bởi event từ Amazon Simple Storage Service, Amazon Simple Queue Service, Amazon API Gateway hoặc các AWS service khác, không cần code tích hợp riêng.
- **Bạn không muốn quản lý hạ tầng GPU** – Bạn muốn chạy code GPU mà không phải quản lý AMI, driver hoặc phiên bản CUDA. Ngoài ra bạn muốn Lambda quản lý việc scale và mức sử dụng instance.

Hãy cân nhắc dùng [Amazon Bedrock](https://docs.aws.amazon.com/bedrock/latest/userguide/what-is-bedrock.html) khi bạn muốn làm việc với foundation model. Để huấn luyện model hoặc kiểm soát vòng đời của model machine learning, hãy cân nhắc dùng [Amazon SageMaker AI](https://docs.aws.amazon.com/sagemaker/latest/dg/whatis.html).

Các use case phổ biến cho function tăng tốc GPU chạy trên Lambda Managed Instances gồm:

- **Inference với model tùy chỉnh** – Các model inference cho việc ra quyết định, computer vision, chuyển giọng nói thành văn bản và ngược lại, gợi ý, phân tích tài liệu, và các language model cỡ nhỏ đến vừa được deploy như một phần của ứng dụng
- **Xử lý media** – Transcode, encode và decode video và hình ảnh bằng các bộ encoder và decoder phần cứng của GPU
- **Rendering** – Frame, cảnh và bản xem trước được render bằng OpenGL hoặc Vulkan
- **Tính toán khoa học và số học** – Các phép toán mảng, mô phỏng và xử lý dữ liệu tăng tốc GPU, được kích hoạt bởi event

## 3. Cách hoạt động

**📘 Theo docs AWS**

Function tăng tốc GPU dùng cùng các thành phần như những Event Function khác trên Lambda Managed Instances:

> **Lưu ý**
>
> Function tăng tốc GPU chạy trên các Amazon EC2 On-Demand instance có bộ tăng tốc, và quota Amazon EC2 On-Demand instance tương ứng mặc định là 0 vCPU. Hãy yêu cầu tăng quota trước khi deploy một function tăng tốc GPU. Để biết thêm thông tin, xem mục [Giới hạn](#7-giới-hạn) trên trang này.

1. **Tạo một GPU capacity provider** – Chỉ liệt kê các GPU instance type từ [Các GPU instance được hỗ trợ](#4-các-gpu-instance-được-hỗ-trợ) trong `AllowedInstanceTypes`.
2. **Build container image** – Dùng trực tiếp một GPU base image của Lambda, mở rộng nó bằng handler và dependency của bạn, hoặc dùng GPU base image riêng. Để biết thêm thông tin, xem [GPU base images](03-15-07-04-lambda-managed-instances-gpu-base-images.md).
3. **Tạo function tăng tốc GPU** – Tạo một function từ container image, gắn nó vào capacity provider, và đặt `AcceleratorConfig` theo accelerator memory mà workload cần.
4. **Publish một phiên bản function** – Khi bạn publish một phiên bản, Lambda khởi chạy các GPU instance trong account của bạn, pull image bạn đã chỉ định, khởi động các execution environment trên GPU, và đánh dấu phiên bản là `ACTIVE`.

Để xem hướng dẫn chi tiết, xem [Getting started with GPU-accelerated Event Functions](03-15-07-01-lambda-managed-instances-gpu-getting-started.md).

## 4. Các GPU instance được hỗ trợ

**📘 Theo docs AWS**

Function tăng tốc GPU chạy trên các họ Amazon EC2 instance sau. Mọi kích thước trong mỗi họ đều được hỗ trợ, trừ `g4dn.metal`.

| Họ instance | GPU | Accelerator memory mỗi GPU |
| --- | --- | --- |
| G4dn | NVIDIA T4 | 16 GB |
| G5 | NVIDIA A10G | 24 GB |
| G6 | NVIDIA L4 | 24 GB |
| Gr6 | NVIDIA L4 | 24 GB |
| G6e | NVIDIA L40S | 48 GB |
| G6f | NVIDIA L4 (một phần) | 3, 6 hoặc 12 GB, tùy kích thước instance |
| Gr6f | NVIDIA L4 (một phần) | 12 GB |

Để biết giá và các Region có sẵn, xem trang [AWS Lambda Pricing](https://aws.amazon.com/lambda/pricing/).

## 5. Gán GPU

**📘 Theo docs AWS**

Lambda gán GPU cho execution environment theo các quy tắc sau:

- **Một GPU cho mỗi execution environment** – Trên các GPU instance type có GPU nguyên (như G4dn, G5, G6, Gr6 và G6e), Lambda gán đúng một GPU cho mỗi execution environment. Trên các instance type có nhiều hơn một GPU, Lambda chạy nhiều execution environment, mỗi GPU một cái.
- **GPU một phần (fractional)** – Trên các instance type có GPU một phần (như G6f và Gr6f), Amazon EC2 cung cấp quyền truy cập một phần của GPU vật lý dưới dạng một virtual GPU đầy đủ, và Lambda gán virtual GPU đó cho một execution environment. Mỗi phần GPU phục vụ một execution environment.

Để đảm bảo bạn có đủ GPU capacity cho workload, bạn có thể mua EC2 On-Demand Capacity Reservation (ODCR). Nếu bạn tạo một ODCR cho instance type và Availability Zone khớp với cấu hình capacity provider, Lambda tự động dùng capacity đã đặt trước đó. Để biết thêm thông tin, xem [Reserve compute capacity with Amazon EC2 On-Demand Capacity Reservations](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-capacity-reservations.html).

## 6. Hiểu về accelerator memory

**📘 Theo docs AWS**

Bạn chỉ định accelerator memory (GPU VRAM) mà function cần bằng field `AcceleratorMemorySize` của `AcceleratorConfig`. Vì mỗi execution environment chạy trên đúng một GPU, hoặc một phần GPU trên các instance có GPU một phần, Lambda chọn một instance type từ danh sách GPU instance type bạn cung cấp sao cho bộ nhớ GPU của instance đáp ứng accelerator memory mà function chỉ định.

Bạn đặt `AcceleratorMemorySize` trong `AcceleratorConfig` khi tạo hoặc cập nhật function.

- Giá trị hợp lệ: 3, 6, 12, 16, 24, 48 (GB)
- `AcceleratorMemorySize` là mức tối thiểu. Lambda khởi chạy các instance có accelerator với ít nhất chừng đó bộ nhớ và, khi nhiều instance type trong capacity provider đủ điều kiện, chọn thế hệ mới nhất có bộ nhớ GPU thấp nhất mà vẫn đáp ứng yêu cầu bộ nhớ GPU của function.
- Khi capacity provider có nhiều instance type và loại phù hợp nhất không đủ capacity, Lambda chuyển sang một instance type được phép khác. Khi chuyển như vậy, Lambda có thể đặt execution environment lên một GPU có nhiều bộ nhớ hơn bạn yêu cầu. Để biết thêm thông tin, xem [Instance type selection](03-15-07-02-lambda-managed-instances-gpu-scaling.md).
- Capacity provider phải có ít nhất một instance type với accelerator có chừng đó bộ nhớ. Nếu không, các API action `CreateFunction` và `UpdateFunctionConfiguration` trả về `InvalidParameterValueException`, yêu cầu bạn dùng capacity provider có GPU instance lớn hơn hoặc giảm accelerator memory. Function không được tạo hoặc cập nhật.

**💡 Giải thích thêm**

Hai loại bộ nhớ dễ nhầm:

| Cài đặt | Là gì | Đơn vị |
| --- | --- | --- |
| `MemorySize` | RAM của máy, cho code và thư viện | MB |
| `AcceleratorMemorySize` | VRAM trên GPU, cho model và dữ liệu tính toán | GB |

## 7. Giới hạn

**📘 Theo docs AWS**

Hai điều khiển chi phối việc sử dụng GPU instance:

- **Quota vCPU EC2 On-Demand** – Function tăng tốc GPU chạy trên các EC2 On-Demand GPU instance trong account của bạn. Service quota của EC2 tên Running On-Demand G and VT instances kiểm soát số vCPU của các instance họ G mà account được chạy. Giá trị mặc định của quota này là 0 vCPU cho các On-Demand G và VT instance, nên bạn phải yêu cầu tăng quota trước khi có thể deploy function tăng tốc GPU. Để yêu cầu tăng, mở [Service Quotas console for Amazon EC2](https://console.aws.amazon.com/servicequotas/home/services/ec2/quotas/) và gửi yêu cầu cho quota Running On-Demand G and VT instances. Để biết thêm về quota On-Demand Instance, xem [Amazon EC2 On-Demand Instance quotas](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-on-demand-instances.html#ec2-on-demand-instances-limits).
- **MaxVCpuCount của capacity provider (không bắt buộc)** – Để giới hạn mức dùng GPU của một capacity provider cụ thể, đặt `MaxVCpuCount` để hạn chế tổng vCPU mà Lambda có thể khởi chạy. Mỗi GPU instance type dùng một số vCPU cố định (ví dụ, `g6.4xlarge` dùng 16 vCPU), nên cài đặt này kiểm soát số instance có thể chạy trong một capacity provider.

Bảng sau so sánh giới hạn của function tăng tốc GPU với các Event Function khác trên Lambda Managed Instances.

| Tài nguyên | Function tăng tốc GPU | Event Function khác trên Lambda Managed Instances |
| --- | --- | --- |
| Deployment package | Chỉ container image | File .zip hoặc container image |
| Runtime | Do container image của bạn cung cấp | Managed runtime hoặc container image |
| Kích thước container image | 32 GB | 10 GB |
| Kích thước tối đa của một file trong container image | 10 GB | 10 GB |
| Ephemeral storage (/tmp) | 512 MB đến 32.768 MB | 512 MB đến 10.240 MB |
| MemorySize | 2.048 MB đến 32.768 MB | 2.048 MB đến 32.768 MB |
| AcceleratorMemorySize | 3 GB đến 48 GB (giá trị hợp lệ: 3, 6, 12, 16, 24, 48) | Không áp dụng |
| PerExecutionEnvironmentMaxConcurrency | Mặc định 4, tối đa 48 | Xem các hướng dẫn runtime trong [Lambda Managed Instances runtimes](03-15-05-00-lambda-managed-instances-runtimes.md) |
| MinExecutionEnvironments mặc định | 1 | 3 |
| Số GPU mỗi execution environment | 1 | Không áp dụng |

**💡 Giải thích thêm**

Ví dụ tính quota: muốn chạy tối đa 2 instance `g6.4xlarge` (16 vCPU mỗi cái), cần quota ít nhất 32 vCPU.
