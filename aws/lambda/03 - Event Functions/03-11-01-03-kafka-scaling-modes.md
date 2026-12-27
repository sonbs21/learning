# Apache Kafka event poller scaling modes in Lambda

> Nguồn: **AWS Lambda Developer Guide — Apache Kafka event poller scaling modes in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/kafka-scaling-modes.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [On-demand mode (mặc định)](#1-on-demand-mode-mặc-định)
2. [Provisioned mode](#2-provisioned-mode)
3. [Các tính năng nâng cao về xử lý lỗi và hiệu năng](#3-các-tính-năng-nâng-cao-về-xử-lý-lỗi-và-hiệu-năng)
4. [Best practice và điểm cần cân nhắc khi dùng provisioned mode](#4-best-practice-và-điểm-cần-cân-nhắc-khi-dùng-provisioned-mode)
5. [Tối ưu chi phí cho Provisioned mode](#5-tối-ưu-chi-phí-cho-provisioned-mode)
   - [5.1. Giá của Provisioned mode](#51-giá-của-provisioned-mode)
   - [5.2. Tận dụng EPU tốt hơn](#52-tận-dụng-epu-tốt-hơn)
   - [5.3. Gom nhóm ESM](#53-gom-nhóm-esm)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể chọn giữa hai mode scale event poller cho Amazon MSK và self-managed Apache Kafka event source mapping:

- [On-demand mode (mặc định)](#1-on-demand-mode-mặc-định)
- [Provisioned mode](#2-provisioned-mode)

## 1. On-demand mode (mặc định)

**📘 Theo docs AWS**

Khi bạn tạo Kafka event source lần đầu, Lambda cấp một số event poller mặc định để xử lý mọi partition trong Kafka topic. Lambda tự động tăng hoặc giảm số [event poller](03-08-03-00-invocation-eventsourcemapping.md) dựa trên tải message.

Theo chu kỳ một phút, Lambda đánh giá offset lag của mọi partition trong topic. Nếu offset lag quá cao, partition đang nhận message nhanh hơn tốc độ Lambda xử lý được. Khi cần, Lambda thêm hoặc bớt event poller khỏi topic. Quá trình autoscaling thêm hoặc bớt event poller này diễn ra trong vòng ba phút kể từ lúc đánh giá.

Nếu Lambda Event Function đích bị throttle, Lambda giảm số event poller. Hành động này giảm tải cho function bằng cách giảm số message mà event poller có thể lấy và gửi tới function.

## 2. Provisioned mode

**📘 Theo docs AWS**

Với các workload cần tinh chỉnh throughput của event source mapping, bạn có thể dùng provisioned mode. Ở provisioned mode, bạn định nghĩa giới hạn tối thiểu và tối đa cho số event poller được cấp sẵn. Các event poller này dành riêng cho event source mapping của bạn, và có thể xử lý các đợt tăng message bất ngờ nhờ autoscaling phản ứng nhanh. Chúng tôi khuyến nghị dùng provisioned mode cho các Kafka workload có yêu cầu hiệu năng nghiêm ngặt.

Trong Lambda, một event poller là một đơn vị tính toán có khả năng throughput khác nhau tùy loại event source. Với Amazon MSK và self-managed Apache Kafka, mỗi event poller xử lý được tối đa 5 MB/giây throughput hoặc tối đa 5 invocation đồng thời. Ví dụ, nếu event source tạo ra payload trung bình 1 MB và function chạy trung bình 1 giây, một Kafka event poller hỗ trợ được 5 MB/giây throughput và 5 Lambda invocation đồng thời (giả định không có payload transformation). Với Amazon SQS, mỗi event poller xử lý được tối đa 1 MB/giây throughput hoặc tối đa 10 invocation đồng thời. Dùng provisioned mode phát sinh thêm chi phí theo mức sử dụng event poller. Để biết chi tiết giá, xem [AWS Lambda pricing](https://aws.amazon.com/lambda/pricing/).

> **Lưu ý**
>
> Khi dùng provisioned mode, bạn không cần tạo AWS PrivateLink VPC endpoint hay cấp các permission liên quan trong cấu hình mạng.

Ở provisioned mode, khoảng giá trị hợp lệ cho số event poller tối thiểu (`MinimumPollers`) là từ 1 tới 200, tính cả hai đầu. Khoảng giá trị hợp lệ cho số event poller tối đa (`MaximumPollers`) là từ 1 tới 2.000, tính cả hai đầu. `MaximumPollers` phải lớn hơn hoặc bằng `MinimumPollers`. Ngoài ra, để giữ thứ tự xử lý trong từng partition, Lambda giới hạn `MaximumPollers` ở số partition của topic.

Để biết thêm chi tiết về cách chọn giá trị phù hợp cho số event poller tối thiểu và tối đa, xem [Best practice](#4-best-practice-và-điểm-cần-cân-nhắc-khi-dùng-provisioned-mode).

Bạn có thể cấu hình provisioned mode cho Kafka event source mapping bằng console hoặc Lambda API.

**Để cấu hình provisioned mode cho một event source mapping đã có (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function có event source mapping bạn muốn cấu hình provisioned mode.
3. Chọn **Configuration**, rồi chọn **Triggers**.
4. Chọn event source mapping bạn muốn cấu hình provisioned mode, rồi chọn **Edit**.
5. Trong **Provisioned mode**, chọn **Configure**.
   - Với **Minimum event pollers**, nhập một giá trị từ 1 tới 200. Nếu bạn không chỉ định, Lambda chọn giá trị mặc định là 1.
   - Với **Maximum event pollers**, nhập một giá trị từ 1 tới 2.000. Giá trị này phải lớn hơn hoặc bằng giá trị của **Minimum event pollers**. Nếu bạn không chỉ định, Lambda chọn giá trị mặc định là 200.
6. Chọn **Save**.

Bạn có thể cấu hình provisioned mode bằng code qua object [ProvisionedPollerConfig](https://docs.aws.amazon.com/lambda/latest/api/API_ProvisionedPollerConfig.html) trong [EventSourceMappingConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_EventSourceMappingConfiguration.html). Ví dụ, lệnh CLI [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html) sau cấu hình `MinimumPollers` là 5 và `MaximumPollers` là 100.

```
aws lambda update-event-source-mapping \
    --uuid a1b2c3d4-5678-90ab-cdef-EXAMPLE11111 \
    --provisioned-poller-config '{"MinimumPollers": 5, "MaximumPollers": 100}'
```

Sau khi cấu hình provisioned mode, bạn có thể quan sát mức sử dụng event poller của workload bằng cách theo dõi metric `ProvisionedPollers`. Để biết thêm thông tin, xem [Event source mapping metrics](03-10-01-02-monitoring-metrics-types.md).

Để tắt provisioned mode và quay về mode mặc định (on-demand), bạn có thể dùng lệnh CLI [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html) sau:

```
aws lambda update-event-source-mapping \
    --uuid a1b2c3d4-5678-90ab-cdef-EXAMPLE11111 \
    --provisioned-poller-config '{}'
```

**💡 Giải thích thêm**

| | On-demand mode | Provisioned mode |
| --- | --- | --- |
| Ai quyết định số poller | Lambda, dựa trên offset lag | Lambda tự scale trong khoảng min/max bạn đặt |
| Tốc độ phản ứng | Đánh giá mỗi phút, scale trong vòng ba phút | Poller dành riêng, phản ứng nhanh với đợt tăng đột ngột |
| Chi phí thêm | Không nêu | Có, theo mức dùng event poller |

Nếu topic chỉ có 10 partition thì đặt `MaximumPollers` là 100 cũng chỉ lên được 10.

## 3. Các tính năng nâng cao về xử lý lỗi và hiệu năng

**📘 Theo docs AWS**

Với các Kafka event source mapping đã bật provisioned mode, bạn có thể cấu hình thêm các tính năng để cải thiện xử lý lỗi và hiệu năng:

- [Cấu hình retry](03-11-01-10-kafka-retry-configurations.md) – Kiểm soát cách Lambda xử lý record thất bại bằng số lần retry tối đa, giới hạn tuổi của record, tách batch và partial batch response.
- [Kafka on-failure destination](03-11-01-12-kafka-on-failure-destination.md) – Gửi các record thất bại tới một Kafka topic để xử lý hoặc phân tích sau.

## 4. Best practice và điểm cần cân nhắc khi dùng provisioned mode

**📘 Theo docs AWS**

Cấu hình tối ưu cho số event poller tối thiểu và tối đa của event source mapping phụ thuộc vào yêu cầu hiệu năng của ứng dụng. Chúng tôi khuyến nghị bạn bắt đầu với số event poller tối thiểu mặc định để có mốc so sánh cho hồ sơ hiệu năng. Điều chỉnh cấu hình dựa trên kiểu xử lý message quan sát được và hồ sơ hiệu năng bạn mong muốn.

Với các workload có traffic tăng đột biến và yêu cầu hiệu năng nghiêm ngặt, hãy tăng số event poller tối thiểu để xử lý các đợt tăng message đột ngột. Để xác định số event poller tối thiểu cần có, hãy xét số message mỗi giây và kích thước payload trung bình của workload, và dùng khả năng throughput của một event poller (tối đa 5 MBps) làm tham chiếu.

Để giữ thứ tự xử lý trong một partition, Lambda giới hạn số event poller tối đa ở số partition của topic. Ngoài ra, số event poller tối đa mà event source mapping có thể scale tới phụ thuộc vào cài đặt concurrency của function.

Khi bật provisioned mode, hãy cập nhật cài đặt mạng để gỡ các AWS PrivateLink VPC endpoint và các permission liên quan.

## 5. Tối ưu chi phí cho Provisioned mode

### 5.1. Giá của Provisioned mode

**📘 Theo docs AWS**

Provisioned mode được tính phí dựa trên số event poller tối thiểu được cấp sẵn và số event poller tiêu thụ trong lúc autoscaling. Phí được tính bằng một đơn vị gọi là Event Poller Unit (EPU). Bạn trả tiền cho số lượng và thời lượng EPU đã dùng, tính theo Event-Poller-Unit-hour.

Bạn có thể dùng Provisioned mode với một ESM đơn lẻ cho các ứng dụng nhạy về hiệu năng, hoặc gom nhiều ESM trong cùng VPC để chia sẻ công suất và chi phí EPU. Các phần sau mô tả hai khả năng giúp bạn tối ưu chi phí Provisioned mode. Để biết chi tiết giá, xem [AWS Lambda pricing](https://aws.amazon.com/lambda/pricing/).

### 5.2. Tận dụng EPU tốt hơn

**📘 Theo docs AWS**

Mỗi EPU hỗ trợ tối đa 20 MB/s throughput cho việc poll event và mặc định hỗ trợ 10 event poller. Khi bạn tạo Provisioned mode cho Kafka ESM bằng cách đặt số poller tối thiểu và tối đa, nó dùng số poller tối thiểu để cấp EPU, dựa trên mặc định 10 event poller mỗi EPU. Tuy nhiên, mỗi event poller có thể scale độc lập để hỗ trợ tối đa 5 MB/s throughput, điều này có thể đòi hỏi mật độ event poller thấp hơn trên một EPU cụ thể và có thể kích hoạt việc scale EPU. Số event poller được cấp trên một EPU phụ thuộc vào công suất tính toán mà mỗi event poller tiêu thụ. Cách tận dụng EPU này cho phép các event poller có yêu cầu throughput khác nhau dùng công suất EPU hiệu quả, giảm chi phí cho mọi ESM.

### 5.3. Gom nhóm ESM

**📘 Theo docs AWS**

Để tối ưu thêm chi phí Provisioned mode, bạn có thể gom nhiều Kafka ESM để chia sẻ công suất EPU. Với việc gom nhóm ESM và tận dụng EPU tốt hơn, bạn có thể giảm tới 90% chi phí Provisioned mode cho các workload throughput thấp so với chạy ở chế độ ESM đơn lẻ. Mọi ESM cần ít hơn công suất 1 EPU đều có lợi khi gom nhóm. Những ESM như vậy thường chỉ cần ít event poller tối thiểu để đáp ứng nhu cầu throughput. Với khả năng này, bạn có thể dùng Provisioned mode cho mọi Kafka workload và hưởng lợi từ các tính năng như schema validation, lọc event Avro/Protobuf, invocation độ trễ thấp và xử lý lỗi nâng cao, vốn chỉ có ở Provisioned mode.

Khi bạn cấu hình tham số `PollerGroupName` với cùng một giá trị cho nhiều ESM trong cùng Amazon VPC, các ESM đó chia sẻ tài nguyên EPU thay vì mỗi ESM cần công suất EPU riêng. Bạn có thể gom tối đa 100 ESM cho mỗi poller group, và tổng số poller tối đa của mọi ESM trong một group không được vượt quá 2.000.

**Để cấu hình gom nhóm ESM (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function của bạn.
3. Chọn **Configuration**, rồi chọn **Triggers**.
4. Khi tạo một Kafka event source mapping mới, hoặc sửa một mapping đã có, chọn **Configure** trong **Provisioned mode**.
5. Với **Minimum event pollers**, nhập một giá trị từ 1 tới 200.
6. Với **Maximum event pollers**, nhập một giá trị từ 1 tới 2.000.
7. Với **Poller group name**, nhập một định danh cho group. Dùng cùng tên này cho các ESM khác bạn muốn gom chung.
8. Chọn **Save**.

**Để cấu hình gom nhóm ESM (AWS CLI)**

Ví dụ sau tạo một ESM với poller group tên `production-app-group`:

```bash
aws lambda create-event-source-mapping \
  --function-name myFunction1 \
  --event-source-arn arn:aws:kafka:us-east-1:123456789012:cluster/MyCluster/abcd1234 \
  --topics topic1 \
  --starting-position LATEST \
  --provisioned-poller-config '{
    "MinimumPollers": 1, 
    "MaximumPollers": 10, 
    "PollerGroupName": "production-app-group"
  }'
```

Để thêm một ESM khác vào cùng group (chia sẻ công suất EPU), dùng cùng PollerGroupName:

```bash
aws lambda create-event-source-mapping \
  --function-name myFunction2 \
  --event-source-arn arn:aws:kafka:us-east-1:123456789012:cluster/MyCluster/abcd1234 \
  --topics topic2 \
  --starting-position LATEST \
  --provisioned-poller-config '{
    "MinimumPollers": 1, 
    "MaximumPollers": 10, 
    "PollerGroupName": "production-app-group"
  }'
```

> **Lưu ý**
>
> Bạn có thể cập nhật `PollerGroupName` để chuyển một ESM sang group khác, hoặc đưa một ESM ra khỏi group bằng cách truyền chuỗi rỗng ("") cho `PollerGroupName`:

```bash
# Move ESM to a different group
aws lambda update-event-source-mapping \
  --uuid a1b2c3d4-5678-90ab-cdef-EXAMPLE11111 \
  --provisioned-poller-config '{
    "MinimumPollers": 1, 
    "MaximumPollers": 10, 
    "PollerGroupName": "new-group-name"
  }'

# Remove ESM from group (use dedicated resources)
aws lambda update-event-source-mapping \
  --uuid a1b2c3d4-5678-90ab-cdef-EXAMPLE11111 \
  --provisioned-poller-config '{
    "MinimumPollers": 1, 
    "MaximumPollers": 10, 
    "PollerGroupName": ""
  }'
```

**Các điểm cần cân nhắc về chiến lược gom nhóm**

- **Ranh giới ứng dụng** – Gom các ESM thuộc cùng ứng dụng hoặc service để phân bổ và quản lý chi phí tốt hơn. Cân nhắc dùng quy ước đặt tên như `app-name-environment` (ví dụ `order-processor-prod`).
- **Kiểu traffic** – Tránh gom các ESM có throughput cao và traffic tăng đột biến, vì có thể dẫn tới tranh chấp tài nguyên.
- **Phạm vi ảnh hưởng (blast radius)** – Xét tác động nếu hạ tầng dùng chung gặp sự cố. Mọi ESM trong cùng group đều bị ảnh hưởng bởi giới hạn tài nguyên dùng chung. Với các workload tối quan trọng, bạn có thể muốn dùng các group riêng hoặc ESM dành riêng.

**Ví dụ tối ưu chi phí**

Xét kịch bản bạn có 10 ESM, mỗi ESM cấu hình 1 event poller và throughput dưới 2 MB/s:

**Không gom nhóm:**

- Mỗi ESM cần EPU riêng
- Tổng số EPU cần: 10
- Chi phí mỗi EPU: $0.185/giờ tại US East (N. Virginia)
- Chi phí EPU hằng tháng (720 giờ): 10 × 720 × $0.185 = $1,332

**Có gom nhóm:**

- Cả 10 ESM chia sẻ công suất EPU
- 10 event poller vừa trong 1 EPU (với hỗ trợ mới 10 poller mỗi EPU)
- Tổng số EPU cần: 1
- Chi phí EPU hằng tháng (720 giờ): 1 × 720 × $0.185 = $133.20
- **Tiết kiệm chi phí: 90%** (tiết kiệm $1,198.80 mỗi tháng)

**💡 Giải thích thêm**

Phân biệt hai đơn vị: **event poller** là thứ bạn cấu hình (min/max), còn **EPU** là thứ bạn trả tiền. Mặc định một EPU chứa 10 poller, nhưng một ESM đứng riêng với 1 poller vẫn chiếm trọn một EPU. Gom nhóm chính là lấp đầy phần chỗ trống đó.
