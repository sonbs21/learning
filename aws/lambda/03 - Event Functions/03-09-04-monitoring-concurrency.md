# Monitoring concurrency

> Nguồn: **AWS Lambda Developer Guide — Monitoring concurrency**
> <https://docs.aws.amazon.com/lambda/latest/dg/monitoring-concurrency.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các concurrency metric chung](#1-các-concurrency-metric-chung)
2. [Các provisioned concurrency metric](#2-các-provisioned-concurrency-metric)
3. [Làm việc với metric ClaimedAccountConcurrency](#3-làm-việc-với-metric-claimedaccountconcurrency)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda phát ra các Amazon CloudWatch metric để giúp bạn giám sát concurrency của Lambda Event Function. Chủ đề này giải thích các metric đó và cách diễn giải chúng.

## 1. Các concurrency metric chung

**📘 Theo docs AWS**

Dùng các metric sau để giám sát concurrency của Lambda Event Function. Độ chi tiết của mỗi metric là 1 phút.

- `ConcurrentExecutions` – Số concurrent invocation đang hoạt động tại một thời điểm. Lambda phát ra metric này cho mọi Event Function, version và alias. Với bất kỳ Event Function nào trong Lambda console, Lambda hiển thị sẵn đồ thị `ConcurrentExecutions` trong tab **Monitoring**, ở mục **Metrics**. Xem metric này bằng **MAX**.
- `UnreservedConcurrentExecutions` – Số concurrent invocation đang hoạt động có dùng unreserved concurrency. Lambda phát ra metric này tính trên mọi Event Function trong một region. Xem metric này bằng **MAX**.
- `ClaimedAccountConcurrency` – Lượng concurrency không còn dùng được cho on-demand invocation. `ClaimedAccountConcurrency` bằng `UnreservedConcurrentExecutions` cộng lượng concurrency đã cấp phát (tức tổng reserved concurrency cộng tổng provisioned concurrency). Nếu `ClaimedAccountConcurrency` vượt giới hạn concurrency của account, bạn có thể [yêu cầu giới hạn concurrency cao hơn cho account](https://aws.amazon.com/premiumsupport/knowledge-center/lambda-concurrency-limit-increase/).

  Xem metric này bằng **MAX**. Xem thêm [Làm việc với metric `ClaimedAccountConcurrency`](#3-làm-việc-với-metric-claimedaccountconcurrency).

## 2. Các provisioned concurrency metric

**📘 Theo docs AWS**

Dùng các metric sau để giám sát các Lambda Event Function dùng provisioned concurrency. Độ chi tiết của mỗi metric là 1 phút.

- `ProvisionedConcurrentExecutions` – Số instance execution environment đang xử lý một invocation trên provisioned concurrency. Lambda phát ra metric này cho mỗi Event Function version và alias có cấu hình provisioned concurrency. Xem metric này bằng **MAX**.

`ProvisionedConcurrentExecutions` không giống với tổng số provisioned concurrency bạn đã cấp. Ví dụ, giả sử bạn cấp 100 đơn vị provisioned concurrency cho một Event Function version. Trong một phút bất kỳ, nếu có nhiều nhất 50 trong 100 execution environment đó xử lý invocation cùng lúc, thì giá trị **MAX**(`ProvisionedConcurrentExecutions`) là 50.

- `ProvisionedConcurrencyInvocations` – Số lần Lambda gọi code Event Function bằng provisioned concurrency. Lambda phát ra metric này cho mỗi Event Function version và alias có cấu hình provisioned concurrency. Xem metric này bằng **SUM**.

`ProvisionedConcurrencyInvocations` khác `ProvisionedConcurrentExecutions` ở chỗ `ProvisionedConcurrencyInvocations` đếm tổng số invocation, còn `ProvisionedConcurrentExecutions` đếm số environment đang hoạt động. Để hiểu khác biệt này, xét kịch bản sau:

![So sánh ProvisionedConcurrencyInvocations và ProvisionedConcurrentExecutions.](https://docs.aws.amazon.com/lambda/latest/dg/images/concurrency-metrics-pc-executions-vs-invocations.png)

Trong ví dụ này, giả sử bạn nhận 1 invocation mỗi phút, và mỗi invocation mất 2 phút để hoàn tất. Mỗi thanh ngang màu cam biểu diễn một request. Giả sử bạn cấp 10 đơn vị provisioned concurrency cho Event Function này, để mọi request đều chạy trên provisioned concurrency.

Giữa phút 0 và phút 1, `Request 1` đến. **Tại phút 1**, giá trị **MAX**(`ProvisionedConcurrentExecutions`) là 1, vì có nhiều nhất 1 execution environment hoạt động trong phút vừa qua. Giá trị **SUM**(`ProvisionedConcurrencyInvocations`) cũng là 1, vì có 1 request mới đến trong phút vừa qua.

Giữa phút 1 và phút 2, `Request 2` đến, và `Request 1` tiếp tục chạy. **Tại phút 2**, giá trị **MAX**(`ProvisionedConcurrentExecutions`) là 2, vì có nhiều nhất 2 execution environment hoạt động trong phút vừa qua. Tuy nhiên, giá trị **SUM**(`ProvisionedConcurrencyInvocations`) là 1, vì chỉ có 1 request mới đến trong phút vừa qua. Hành vi metric này tiếp diễn cho tới hết ví dụ.

- `ProvisionedConcurrencySpilloverInvocations` – Số lần Lambda gọi Event Function trên standard concurrency (reserved hoặc unreserved) khi toàn bộ provisioned concurrency đang được dùng. Lambda phát ra metric này cho mỗi Event Function version và alias có cấu hình provisioned concurrency. Xem metric này bằng **SUM**. Giá trị `ProvisionedConcurrencyInvocations` + `ProvisionedConcurrencySpilloverInvocations` phải bằng tổng số Event Function invocation (tức metric `Invocations`).

  `ProvisionedConcurrencyUtilization` – Tỷ lệ phần trăm provisioned concurrency đang được dùng (tức giá trị `ProvisionedConcurrentExecutions` chia cho tổng provisioned concurrency đã cấp). Lambda phát ra metric này cho mỗi Event Function version và alias có cấu hình provisioned concurrency. Xem metric này bằng **MAX**.

Ví dụ, giả sử bạn cấp 100 đơn vị provisioned concurrency cho một Event Function version. Trong một phút bất kỳ, nếu có nhiều nhất 60 trong 100 execution environment đó xử lý invocation cùng lúc, thì giá trị **MAX**(`ProvisionedConcurrentExecutions`) là 60, và giá trị **MAX**(`ProvisionedConcurrencyUtilization`) là 0,6.

Giá trị `ProvisionedConcurrencySpilloverInvocations` cao có thể cho biết bạn cần cấp thêm provisioned concurrency cho Event Function. Hoặc bạn có thể [cấu hình Application Auto Scaling để tự động scale provisioned concurrency](03-09-02-provisioned-concurrency.md) dựa trên các ngưỡng định trước.

Ngược lại, giá trị `ProvisionedConcurrencyUtilization` thấp liên tục có thể cho biết bạn đã cấp dư provisioned concurrency cho Event Function.

**💡 Giải thích thêm**

| Bạn thấy | Có thể nghĩa là |
| --- | --- |
| `ProvisionedConcurrencySpilloverInvocations` cao | Cấp thiếu, nhiều request phải chạy trên standard concurrency |
| `ProvisionedConcurrencyUtilization` thấp liên tục | Cấp dư |

## 3. Làm việc với metric `ClaimedAccountConcurrency`

**📘 Theo docs AWS**

Lambda dùng metric `ClaimedAccountConcurrency` để xác định account của bạn còn bao nhiêu concurrency cho on-demand invocation. Lambda tính `ClaimedAccountConcurrency` bằng công thức sau:

```
ClaimedAccountConcurrency = UnreservedConcurrentExecutions + (allocated concurrency)
```

`UnreservedConcurrentExecutions` là số concurrent invocation đang hoạt động có dùng unreserved concurrency. Allocated concurrency (concurrency đã cấp phát) là tổng của hai phần sau (viết tắt `RC` là "reserved concurrency" và `PC` là "provisioned concurrency"):

- Tổng `RC` trên mọi Event Function trong một Region.
- Tổng `PC` trên mọi Event Function có dùng `PC` trong một Region, trừ các Event Function dùng `RC`.

> **Lưu ý**
>
> Bạn không thể cấp `PC` nhiều hơn `RC` cho một Event Function. Vì vậy, `RC` của một Event Function luôn lớn hơn hoặc bằng `PC` của nó. Để tính phần đóng góp vào allocated concurrency của các Event Function có cả `PC` lẫn `RC`, Lambda chỉ xét `RC`, là giá trị lớn hơn trong hai giá trị.

Lambda dùng metric `ClaimedAccountConcurrency`, thay vì `ConcurrentExecutions`, để xác định còn bao nhiêu concurrency cho on-demand invocation. Metric `ConcurrentExecutions` hữu ích để theo dõi số concurrent invocation đang hoạt động, nhưng không phải lúc nào nó cũng phản ánh đúng lượng concurrency thực sự còn lại. Lý do là Lambda cũng xét cả reserved concurrency và provisioned concurrency để xác định lượng còn lại.

Để minh họa `ClaimedAccountConcurrency`, xét một kịch bản mà bạn cấu hình nhiều reserved concurrency và provisioned concurrency trên các Event Function nhưng phần lớn không được dùng tới. Trong ví dụ sau, giả sử giới hạn concurrency của account là 1.000, và bạn có hai Event Function chính trong account: `function-orange` và `function-blue`. Bạn cấp 600 đơn vị reserved concurrency cho `function-orange`. Bạn cấp 200 đơn vị provisioned concurrency cho `function-blue`. Giả sử theo thời gian, bạn deploy thêm các Event Function và thấy traffic như sau:

![Đồ thị cho thấy cách Lambda xác định ClaimedAccountConcurrency.](https://docs.aws.amazon.com/lambda/latest/dg/images/claimed-account-concurrency.png)

Trong sơ đồ trên, các đường màu đen cho biết mức dùng concurrency thực tế theo thời gian, và đường màu đỏ cho biết giá trị `ClaimedAccountConcurrency` theo thời gian. Trong suốt kịch bản này, `ClaimedAccountConcurrency` thấp nhất là 800, dù mức dùng concurrency thực tế trên các Event Function thấp. Lý do là bạn đã cấp tổng cộng 800 đơn vị concurrency cho `function-orange` và `function-blue`. Theo góc nhìn của Lambda, bạn đã "claim" phần concurrency này để dùng, nên thực chất bạn chỉ còn 200 đơn vị concurrency cho các Event Function khác.

Trong kịch bản này, allocated concurrency là 800 trong công thức `ClaimedAccountConcurrency`. Từ đó ta suy ra giá trị `ClaimedAccountConcurrency` tại các điểm khác nhau trong sơ đồ:

- Tại `t1`, `ClaimedAccountConcurrency` là 800 (800 + 0 `UnreservedConcurrentExecutions`).
- Tại `t2`, `ClaimedAccountConcurrency` là 900 (800 + 100 `UnreservedConcurrentExecutions`).
- Tại `t3`, `ClaimedAccountConcurrency` lại là 900 (800 + 100 `UnreservedConcurrentExecutions`).

**💡 Giải thích thêm**

`ConcurrentExecutions` cho biết bạn *đang dùng* bao nhiêu. `ClaimedAccountConcurrency` cho biết bạn *đã giữ chỗ* bao nhiêu. Function mới có thể bị throttle dù `ConcurrentExecutions` rất thấp, vì phần lớn chỗ đã được giữ cho function khác.

### 3.1 Thiết lập metric `ClaimedAccountConcurrency` trong CloudWatch

**📘 Theo docs AWS**

Lambda phát ra metric `ClaimedAccountConcurrency` trong CloudWatch. Dùng metric này cùng giá trị `SERVICE_QUOTA(ConcurrentExecutions)` để có tỷ lệ phần trăm sử dụng concurrency trong account, theo công thức sau:

```
Utilization = (ClaimedAccountConcurrency/SERVICE_QUOTA(ConcurrentExecutions)) * 100%
```

Ảnh chụp màn hình sau minh họa cách bạn vẽ đồ thị công thức này trong CloudWatch. Đường màu xanh lá `claim_utilization` biểu diễn mức sử dụng concurrency trong account này, vào khoảng 40%:

![Dùng metric ClaimedAccountConcurrency trong CloudWatch.](https://docs.aws.amazon.com/lambda/latest/dg/images/claimed-account-concurrency-cloudwatch-graph.png)

Ảnh chụp màn hình trên cũng có một CloudWatch alarm chuyển sang state `ALARM` khi mức sử dụng concurrency vượt 70%. Bạn có thể dùng metric `ClaimedAccountConcurrency` cùng các alarm tương tự để chủ động xác định khi nào bạn có thể cần yêu cầu giới hạn concurrency cao hơn cho account.
