# Best practices for GPU-accelerated functions on Lambda Managed Instances

> Nguồn: **AWS Lambda Developer Guide — Best practices for GPU-accelerated functions on Lambda Managed Instances**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-gpu-best-practices.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình capacity provider](#1-cấu-hình-capacity-provider)
2. [Chọn instance type](#2-chọn-instance-type)
3. [Deploy](#3-deploy)
4. [Concurrency và trạng thái GPU](#4-concurrency-và-trạng-thái-gpu)
5. [Container image và thời gian khởi động](#5-container-image-và-thời-gian-khởi-động)
6. [Cấu hình scaling](#6-cấu-hình-scaling)
7. [Tối ưu chi phí](#7-tối-ưu-chi-phí)
8. [Giám sát và khả năng quan sát](#8-giám-sát-và-khả-năng-quan-sát)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trang này mô tả các best practice cho function tăng tốc GPU. Function tăng tốc GPU là Event Function trên Lambda Managed Instances, nên các cách làm trong [Best practices for Lambda Managed Instances](03-15-10-lambda-managed-instances-best-practices.md) cũng áp dụng cho chúng. Để xem tổng quan, xem [GPU support for Lambda Managed Instances](03-15-07-00-lambda-managed-instances-gpu.md).

**💡 Giải thích thêm**

Năm việc đáng làm trước tiên:

1. Liệt kê nhiều instance type thuộc nhiều thế hệ (mục 1).
2. Chọn `AcceleratorMemorySize` nhỏ nhất dùng được (mục 2).
3. Để model trên S3, không để trong image (mục 5).
4. Bắt đầu với concurrency 4 rồi chỉnh theo metric (mục 4).
5. Xóa phiên bản cũ để không trả tiền GPU nhàn rỗi (mục 7).

## 1. Cấu hình capacity provider

**📘 Theo docs AWS**

- **Chỉ định GPU instance type từ nhiều thế hệ nếu workload hỗ trợ.** – Lambda cố khởi chạy thế hệ mới nhất trong danh sách `AllowedInstanceTypes` có GPU nhỏ nhất đáp ứng accelerator memory, và chuyển sang thế hệ cũ hơn khi instance type đó không có sẵn. Danh sách chỉ có một instance type thì không có gì để chuyển sang và ngừng scale out khi loại đó khan hiếm trong các Availability Zone của bạn. Hãy chỉ định `g6.4xlarge`, `g5.4xlarge` và `g4dn.4xlarge` cùng nhau thay vì chỉ `g6.4xlarge` khi code chạy được trên mọi GPU của chúng. Tốc độ thực thi khác nhau giữa các instance type. Để biết thêm về việc chọn instance type, xem [Instance Type Selection](03-15-07-02-lambda-managed-instances-gpu-scaling.md).
- **Đưa vào các instance type có CPU và bộ nhớ ít nhất bằng cấu hình function.** – Một instance type phải đáp ứng `MemorySize` và số vCPU của function, không chỉ `AcceleratorMemorySize`. Số vCPU mà một execution environment cần là `MemorySize` chia cho `ExecutionEnvironmentMemoryGiBPerVCpu` (mặc định 2 GiB mỗi vCPU), và Lambda dành một phần bộ nhớ hệ thống của instance cho việc quản lý, nên function không dùng được toàn bộ bộ nhớ instance. Một kích thước quá nhỏ ở một trong hai chiều sẽ không đủ điều kiện ngay cả khi GPU đủ lớn. Ví dụ, một function 16.384 MB cần 8 vCPU ở tỷ lệ mặc định, tức mọi vCPU của `g6.2xlarge`, nên hãy liệt kê kích thước 4xlarge của mỗi thế hệ thay vì 2xlarge, hoặc tăng `ExecutionEnvironmentMemoryGiBPerVCpu` để cùng lượng bộ nhớ cần ít vCPU hơn. Để biết thêm về các accelerator instance type không tương thích, xem [mục xử lý sự cố IncompatibleAcceleratorInstanceTypes](03-15-07-09-lambda-managed-instances-gpu-troubleshooting.md).
- **Chọn instance có đủ accelerator memory.** – Lambda từ chối một cấu hình function có `AcceleratorMemorySize` mà không instance type nào trong capacity provider đáp ứng được, nên khi các function có accelerator memory khác nhau dùng chung một capacity provider, hãy đảm bảo danh sách `AllowedInstanceTypes` có một instance type cho từng function.
- **Đặt trước GPU capacity cho workload production.** – GPU capacity thay đổi theo Region và Availability Zone nhiều hơn CPU capacity. Nếu bạn mua một Amazon EC2 On-Demand Capacity Reservation (ODCR) với instance eligibility là open cho instance type và Availability Zone khớp với capacity provider, Lambda tự động dùng capacity đã đặt trước. Lambda khởi chạy instance mà không nhắm tới một reservation cụ thể, nên targeted reservation không được dùng. Để biết thêm thông tin, xem [Reserve compute capacity with Amazon EC2 On-Demand Capacity Reservations](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-capacity-reservations.html).

## 2. Chọn instance type

**📘 Theo docs AWS**

- **Yêu cầu accelerator memory nhỏ nhất vừa một bản sao workload.** – `AcceleratorMemorySize` là mức tối thiểu, và Lambda đặt execution environment lên GPU có ít bộ nhớ nhất đáp ứng được nó, nên giá trị lớn hơn mức cần sẽ chuyển function sang GPU lớn hơn và đắt hơn. Hãy đo lượng bộ nhớ GPU mà một bản sao model hoặc dữ liệu làm việc chiếm, chừa chỗ cho CUDA context và cho phần mà các invocation đồng thời cấp phát thêm, rồi chọn giá trị được hỗ trợ kế tiếp (3, 6, 12, 16, 24 hoặc 48 GB). Để biết thêm về accelerator memory, xem [Understanding accelerator memory](03-15-07-00-lambda-managed-instances-gpu.md).
- **Không dùng instance type có GPU một phần cho workload encoder, decoder và đồ họa.** – Trên các instance G6f và Gr6f, GPU là một phần của một L4 vật lý có các engine encoder, decoder và đồ họa dùng chung với các EC2 instance khác, nên thông lượng thay đổi theo tải của chúng. Một function transcode hoặc render có thể cần ít bộ nhớ GPU hơn mức một GPU nguyên cung cấp, nhưng loại G6f và Gr6f khỏi `AllowedInstanceTypes` sẽ đặt execution environment lên một GPU nguyên và cho function dùng riêng các engine đó.
- **Không định kích thước workload theo bộ nhớ GPU mà driver báo.** – Khi chuyển instance type dự phòng, Lambda có thể đặt execution environment lên một GPU có nhiều bộ nhớ hơn bạn yêu cầu, nên hãy coi `AcceleratorMemorySize` là ngân sách bộ nhớ GPU mà function phải nằm trong đó, và nó sẽ hoạt động giống nhau trên mọi instance type trong capacity provider.

## 3. Deploy

**📘 Theo docs AWS**

- **Ưu tiên `$LATEST.PUBLISHED` cho hầu hết workload.** – Publish lại `$LATEST.PUBLISHED` là cách deploy đơn giản nhất vì Lambda đưa code mới ra và thu hồi các execution environment cũ trong quá trình đó, nên bạn không phải quản lý hay dọn các phiên bản đánh số. Đây là mặc định đúng khi timeout của invocation là 15 phút trở xuống.
- **Giữ GPU capacity dự phòng cho việc deploy.** – Trong lúc deploy `$LATEST.PUBLISHED`, Lambda cố khởi động execution environment cho phiên bản mới trước khi gỡ các cái cũ. Nếu bạn publish một phiên bản mới và Lambda không khởi chạy được execution environment mới, nó thực hiện deploy tại chỗ. Với deploy tại chỗ, Lambda thay các execution environment hiện có ngay tại chỗ, theo từng lô. Function chạy với capacity giảm cho tới khi deploy xong và throttle các invocation mà nó không phục vụ được. Lambda cũng tạm dừng việc scale của capacity provider trong lúc deploy. Nếu bạn publish một phiên bản đánh số thay vào đó, nó cần thêm capacity để kích hoạt, vì chế độ tại chỗ không có khi publish phiên bản đánh số. Với workload production, dùng EC2 On-Demand Capacity Reservation (ODCR) và đặt kích thước reservation bằng capacity của function cộng một lô execution environment. Để biết thêm thông tin, xem [Deploying and updating Lambda Managed Instances functions](03-15-04-lambda-managed-instances-deployments.md).
- **Dùng phiên bản đánh số và weighted alias cho invocation chạy lâu.** – Nếu timeout của invocation dài hơn 15 phút, dùng phiên bản đánh số với weighted alias thay vì `$LATEST.PUBLISHED`. Một lần deploy cuốn chiếu `$LATEST.PUBLISHED` thu hồi capacity bằng cách thay execution environment, nhưng không ngắt một invocation đang chạy. Với function chạy lâu, việc deploy có thể không hoàn tất trước khi chạm giới hạn deploy 2 giờ; khi đó bản cập nhật thất bại và Lambda quay lui về phiên bản thành công gần nhất. Nếu deploy chạy tại chỗ, các invocation dài cũng kéo dài thời gian function chạy với capacity giảm. Với các workload này, hãy publish phiên bản đánh số và chuyển traffic bằng weighted alias. AWS CodeDeploy hỗ trợ các lần deploy chuyển alias tới 50 giờ, hoặc bạn có thể tự chuyển trọng số dần dần. Để biết thêm thông tin, xem [Deploying and updating Lambda Managed Instances functions](03-15-04-lambda-managed-instances-deployments.md).

## 4. Concurrency và trạng thái GPU

**📘 Theo docs AWS**

- **Bắt đầu với concurrency mặc định và điều chỉnh bằng GPU metric.** – `PerExecutionEnvironmentMaxConcurrency` mặc định cho function tăng tốc GPU là 4. Publish phiên bản, gửi tới nó traffic có tính đại diện, và điều chỉnh cài đặt dựa trên `ExecutionEnvironmentGPUMemoryUsed`:
  - Giảm concurrency nếu lượng bộ nhớ GPU dùng tiến gần accelerator memory bạn yêu cầu, hoặc invocation thất bại khi cấp phát bộ nhớ GPU
  - Tăng concurrency nếu lượng bộ nhớ GPU dùng thấp hơn nhiều so với accelerator memory và `ExecutionEnvironmentGPUUtilization` thấp khi có tải

  Khi tăng concurrency, hãy tăng `MemorySize` cùng với nó. Mỗi worker process khởi tạo module handler trước khi phiên bản trở thành `Active`, nên lượng bộ nhớ dùng khi khởi tạo tăng theo concurrency, và một function kích hoạt được ở concurrency thấp có thể thất bại với `FunctionError.InitResourceExhausted` ở concurrency cao hơn, ngay cả khi mỗi invocation nhỏ. Để biết thêm về concurrency, xem [Concurrency](03-15-07-02-lambda-managed-instances-gpu-scaling.md).
- **Khởi tạo model một lần cho mỗi worker.** – Mỗi worker import handler và khởi tạo độc lập, nên hãy nạp trọng số (từ image hoặc Amazon S3) và chuyển model lên GPU trong code khởi tạo; mỗi worker dùng lại nó qua các invocation của mình
- **Phục vụ một bản sao của model lớn từ một process riêng.** – Nếu một bản sao model chiếm phần lớn accelerator memory, đừng để mỗi worker nạp bản sao riêng. Hoặc đặt `PerExecutionEnvironmentMaxConcurrency` là 1, hoặc khởi động một inference server để mọi worker gửi request tới cùng một bản sao qua HTTP cục bộ, như cách các base image vLLM và SGLang hoạt động. Để biết thêm về phục vụ một bản sao của model lớn, xem [Serve one copy of a large model](03-15-07-02-lambda-managed-instances-gpu-scaling.md).
- **Chọn concurrency cho workload media theo thời gian xử lý cả lô.** – Mỗi invocation transcode hoặc render đồng thời chạy một session encoder, decoder hoặc đồ họa riêng, và các engine phần cứng xử lý session từ hàng đợi, nên concurrency cho phép việc tải về, upload và phần việc CPU của một số invocation chạy chồng lên việc GPU của các invocation khác, chứ không nhân thông lượng encode lên. Hãy đo tổng thời gian cho một lô file thay vì thời lượng của một invocation khi chọn concurrency.

## 5. Container image và thời gian khởi động

**📘 Theo docs AWS**

- **Để trọng số model và các artifact lớn khác ngoài image.** – Đóng gói code, dependency và framework trong image, và nạp trọng số model, asset để render và dữ liệu tham chiếu từ Amazon S3 cùng Region trong code khởi tạo. Image PyTorch có Amazon S3 Connector for PyTorch, còn các image vLLM và SGLang có Run:ai Model Streamer; cả hai stream trọng số vào bộ nhớ mà không ghi vào `/tmp`, nên việc pull image ngắn và bạn có thể đổi artifact mà không build lại image. VPC của capacity provider cần một đường đi tới Amazon S3; để biết thêm thông tin, xem [Networking for Lambda Managed Instances](03-15-06-lambda-managed-instances-networking.md).
- **Không tải model từ repository công khai bên ngoài trong production.** – Đặt `MODEL_ID` là một model ID trên kho model công khai như Hugging Face Hub là cách nhanh nhất để thử một image, nhưng việc tải đi qua internet, phụ thuộc vào tốc độ của repository và NAT gateway của bạn, và lặp lại ở mỗi execution environment mới, làm chậm scale-out. Hãy copy model vào một S3 bucket trong Region của function một lần và nạp nó từ đó.
- **Trải nội dung image ra nhiều layer và giữ mỗi file dưới 10 GB.** – Lambda tải các layer đồng thời và giải nén từng layer ngay khi nó tới, nên một image có một layer rất lớn khởi động chậm hơn cùng nội dung đó chia ra nhiều layer, và bạn không nên làm phẳng image thành một layer duy nhất. Sắp thứ tự layer theo tần suất thay đổi: đặt trọng số và các nội dung lớn, ổn định khác ở các layer trước và code handler ở layer cuối, để lần build lại dùng lại các layer đã cache và một lần deploy chỉ đổi code thì chỉ pull layer đó. Một file đơn lẻ trong image có thể tới 10 GB, và image có file lớn hơn sẽ thất bại trong lúc kích hoạt, nên hãy chia các checkpoint lớn thành shard hoặc nạp chúng từ Amazon S3.
- **Dùng SOCI cho image lớn, và test có và không có index.** – Với một Seekable OCI (SOCI) index, Lambda khởi động execution environment trước khi toàn bộ image được tải về và lấy các file khi chúng được đọc lần đầu. Điều này rút ngắn thời gian tới invocation đầu tiên cho các image vài gigabyte, nhưng các invocation đọc nội dung image mà code khởi tạo chưa chạm tới sẽ lâu hơn so với image đã tải đầy đủ, nên hãy import các thư viện mà handler dùng trong code khởi tạo và so sánh thời gian khởi động cùng thời lượng invocation khi có và không có index. Để biết thêm thông tin, xem [Lazy-load container images with Seekable OCI (SOCI)](03-15-02-07-lambda-managed-instances-seekable-oci.md).
- **Ghim tag của base image.** – Các GPU base image được publish tại `public.ecr.aws/lambda/deep-learning-containers/<framework>:<tag>`, và tag cuda di chuyển theo từng bản phát hành. Ghim `cuda-v1` để theo một phiên bản major, hoặc một tag bất biến `cuda-v1.0.<patch>` (ví dụ `pytorch:cuda-v1.0.20`) để build tái lập được, sao cho một bản phát hành base image không làm đổi hành vi của function cho tới khi bạn chọn build lại. Để biết các image và tag có sẵn, xem [GPU base images](03-15-07-04-lambda-managed-instances-gpu-base-images.md).
- **Khớp thư viện với GPU driver khi build từ base image của riêng bạn.** – Lambda cài và bảo trì NVIDIA driver 580 trở lên trên các instance, và các thư viện trong GPU base image của Lambda tương thích với nó. Nếu bạn build từ base image riêng, đừng cài driver. Thay vào đó, dùng CUDA runtime 13.x hoặc cũ hơn và các bản build framework khớp với nó. Để dùng phiên bản CUDA mới hơn, đóng gói package `cuda-compat` tương ứng. Image cũng phải có một runtime interface client hỗ trợ chế độ multi-concurrent. Để biết thêm về tự build base image, xem [Build your own base image](03-15-07-04-lambda-managed-instances-gpu-base-images.md).

## 6. Cấu hình scaling

**📘 Theo docs AWS**

- **Đặt mục tiêu sử dụng GPU khớp với workload.** – Mặc định, Lambda duy trì một mục tiêu sử dụng GPU chừa phần dư để traffic tăng gấp đôi trong vòng năm phút mà không bị throttle. Ghi đè nó bằng một `TargetTrackingScalingPolicy` trên capacity provider dựa trên đặc điểm workload:
  - Với workload tăng giảm đột ngột và nhạy với độ trễ, chọn mục tiêu thấp để giữ thêm phần dư
  - Với workload ổn định chấp nhận được throttle, chọn mục tiêu cao để đạt mức sử dụng cao hơn và chi phí thấp hơn

  Để biết thêm về cách scaling GPU hoạt động, xem [How GPU scaling works](03-15-07-02-lambda-managed-instances-gpu-scaling.md).
- **Lên kế hoạch cho việc scale-out chậm hơn function CPU.** – Một GPU execution environment mới trên một instance mới phải chờ khởi chạy instance, pull image và code khởi tạo, mà với model vài tỷ tham số thì gồm cả việc nạp trọng số. Hãy rút ngắn việc khởi tạo như mô tả trong [Optimizing startup time for GPU-accelerated functions](03-15-07-05-lambda-managed-instances-gpu-startup.md), và với các đợt tăng traffic đã lên kế hoạch, làm nóng trước capacity như mô tả trong [Scaling Lambda Managed Instances](03-15-02-03-lambda-managed-instances-scaling.md).
- **Giám sát các metric GPU capacity để hiểu phần dư.** – `GPUAllocated` cho thấy bao nhiêu GPU trong capacity provider đang phục vụ execution environment, và `GPUAvailable` cho thấy bao nhiêu GPU đang rảnh và có thể nhận execution environment mới mà không cần khởi chạy instance. Khi `GPUAvailable` luôn bằng 0 lúc có tải, các execution environment mới phải chờ khởi chạy instance.

## 7. Tối ưu chi phí

**📘 Theo docs AWS**

- **Dọn các phiên bản đánh số bạn không còn dùng.** – Mỗi phiên bản function ở trạng thái `Active` giữ ít nhất `MinExecutionEnvironments` của nó chạy trên GPU instance và tính phí dù có nhận traffic hay không. Đặt `MinExecutionEnvironments` là 0 bằng `PutFunctionScalingConfig` để một phiên bản nhàn rỗi scale về 0, hoặc xóa các phiên bản không còn dùng. Nếu bạn deploy bằng cách publish lại `$LATEST.PUBLISHED` (đường rolling update mặc định), Lambda thu hồi các execution environment của phiên bản cũ khi đưa phiên bản mới ra, nên các phiên bản không chồng chất và không có gì phải dọn. Nếu bạn dùng phiên bản đánh số với weighted alias hoặc AWS CodeDeploy để kiểm soát rõ ràng việc chuyển traffic hoặc có metric theo từng phiên bản, hãy xóa các phiên bản đã bị thay thế sau khi chuyển xong, hoặc vô hiệu hóa phiên bản bạn muốn giữ để quay lui bằng cách đặt `MinExecutionEnvironments` và `MaxExecutionEnvironments` là 0 với `put-function-scaling-config`.
- **Dùng GPU nhỏ nhất vừa đủ.** – `AcceleratorMemorySize` thấp hơn cho phép Lambda đặt function lên các instance type nhỏ và rẻ hơn, gồm các phần GPU G6f và Gr6f, khi workload vừa trong 3, 6 hoặc 12 GB. Để biết giá instance trong Region của bạn, xem [AWS Lambda pricing](https://aws.amazon.com/lambda/pricing/).

## 8. Giám sát và khả năng quan sát

**📘 Theo docs AWS**

- **Dùng metric Duration cho workload encoder, decoder và đồ họa.** – `GPUUtilization` và `ExecutionEnvironmentGPUUtilization` đo các lõi tính toán của GPU, còn encoder và decoder video và pipeline đồ họa là các engine riêng, nên một function transcode hoặc render giữ các metric này ở mức thấp trong khi đang dùng hết GPU. Metric `Duration` của function mới phản ánh thông lượng của các workload này.
- **Thiết lập CloudWatch alarm cho GPU metric.** – Ngoài các alarm được khuyến nghị cho mọi Event Function trên Lambda Managed Instances, hãy tạo các Amazon CloudWatch alarm để bạn biết về áp lực bộ nhớ GPU và việc thiếu GPU capacity trước khi chúng gây ra invocation thất bại hoặc throttle:
  - `ExecutionEnvironmentGPUMemoryUsed` tiến gần accelerator memory bạn yêu cầu
  - `GPUAvailable` luôn bằng 0 khi có tải

  Để biết thêm về giám sát function tăng tốc GPU, xem [Monitoring GPU-accelerated functions](03-15-07-03-lambda-managed-instances-gpu-monitoring.md).
