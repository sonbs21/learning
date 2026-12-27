# Understanding Lambda Event Function scaling

> Nguồn: **AWS Lambda Developer Guide — Understanding Lambda Event Function scaling**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-concurrency.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Hiểu và hình dung concurrency](#1-hiểu-và-hình-dung-concurrency)
2. [Tính concurrency cho Event Function](#2-tính-concurrency-cho-event-function)
3. [Hiểu reserved concurrency và provisioned concurrency](#3-hiểu-reserved-concurrency-và-provisioned-concurrency)
4. [Hiểu concurrency và số request mỗi giây](#4-hiểu-concurrency-và-số-request-mỗi-giây)
5. [Concurrency quota](#5-concurrency-quota)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

**Concurrency** là số request đang được xử lý dở (in-flight) mà AWS Lambda Event Function xử lý cùng một lúc. Với mỗi request đồng thời, Lambda cấp phát một instance riêng của execution environment. Khi Event Function nhận thêm request, Lambda tự động scale số execution environment cho tới khi bạn chạm giới hạn concurrency của account. Mặc định, Lambda cho account của bạn tổng giới hạn concurrency là 1.000 concurrent execution trên mọi Event Function trong một AWS Region. Để đáp ứng nhu cầu cụ thể của account, bạn có thể [yêu cầu tăng quota](https://aws.amazon.com/premiumsupport/knowledge-center/lambda-concurrency-limit-increase/) và cấu hình kiểm soát concurrency ở cấp function để các Event Function quan trọng không bị throttle.

Chủ đề này giải thích các khái niệm về concurrency và cách Event Function scale trong Lambda. Khi đọc xong, bạn sẽ hiểu cách tính concurrency, hình dung được hai tùy chọn kiểm soát concurrency chính (reserved và provisioned), ước lượng được thiết lập kiểm soát concurrency phù hợp, và xem được metric để tối ưu thêm.

**Các trang con**

- [Configuring reserved concurrency for an Event Function](03-09-01-configuration-concurrency.md)
- [Configuring provisioned concurrency for an Event Function](03-09-02-provisioned-concurrency.md)
- [Event Function scaling behavior](03-09-03-scaling-behavior.md)
- [Monitoring concurrency](03-09-04-monitoring-concurrency.md)

## 1. Hiểu và hình dung concurrency

**📘 Theo docs AWS**

Lambda gọi Event Function trong một [execution environment](03-01-01-02-lambda-runtime-environment.md) an toàn và cô lập. Để xử lý một request, trước tiên Lambda phải khởi tạo một execution environment ([Init phase](03-01-01-02-lambda-runtime-environment.md)), rồi mới dùng nó để gọi Event Function ([Invoke phase](03-01-01-02-lambda-runtime-environment.md)):

![Vòng đời điển hình của một execution environment, gồm Init phase và Invoke phase.](https://docs.aws.amazon.com/lambda/latest/dg/images/concurrency-1-environment.png)

> **Lưu ý**
>
> Thời gian Init và Invoke thực tế có thể khác nhau tùy nhiều yếu tố, như runtime bạn chọn và code của Lambda Event Function. Sơ đồ trên không nhằm thể hiện tỷ lệ chính xác giữa thời gian Init phase và Invoke phase.

Sơ đồ trên dùng một hình chữ nhật để biểu diễn một execution environment. Khi Event Function nhận request đầu tiên (biểu diễn bằng hình tròn vàng có nhãn `1`), Lambda tạo một execution environment mới và chạy code nằm ngoài main handler trong Init phase. Sau đó, Lambda chạy code main handler của Event Function trong Invoke phase. Trong suốt quá trình này, execution environment đó bận và không thể xử lý request khác.

Khi Lambda xử lý xong request đầu tiên, execution environment này có thể xử lý thêm request cho cùng Event Function đó. Với các request tiếp theo, Lambda không cần khởi tạo lại environment.

![Một execution environment xử lý hai request liên tiếp.](https://docs.aws.amazon.com/lambda/latest/dg/images/concurrency-2-two-requests.png)

Trong sơ đồ trên, Lambda dùng lại execution environment để xử lý request thứ hai (biểu diễn bằng hình tròn vàng có nhãn `2`).

Tới đây, chúng ta mới chỉ tập trung vào một instance duy nhất của execution environment (tức concurrency bằng 1). Trong thực tế, Lambda có thể cần cấp phát song song nhiều instance execution environment để xử lý mọi request đến. Khi Event Function nhận một request mới, một trong hai điều sau có thể xảy ra:

- Nếu có sẵn một instance execution environment đã khởi tạo trước, Lambda dùng nó để xử lý request.
- Nếu không, Lambda tạo một instance execution environment mới để xử lý request.

Ví dụ, hãy xem điều gì xảy ra khi Event Function nhận 10 request:

![Một Lambda Event Function cấp phát nhiều environment để xử lý 10 request.](https://docs.aws.amazon.com/lambda/latest/dg/images/concurrency-3-ten-requests.png)

Trong sơ đồ trên, mỗi mặt phẳng ngang biểu diễn một instance execution environment (gắn nhãn từ `A` tới `F`). Lambda xử lý từng request như sau:

| Request | Hành vi của Lambda | Lý do |
| --- | --- | --- |
| 1 | Cấp phát environment mới **A** | Đây là request đầu tiên; chưa có instance execution environment nào. |
| 2 | Cấp phát environment mới **B** | Instance execution environment hiện có **A** đang bận. |
| 3 | Cấp phát environment mới **C** | Các instance execution environment hiện có **A** và **B** đều bận. |
| 4 | Cấp phát environment mới **D** | Các instance execution environment hiện có **A**, **B** và **C** đều bận. |
| 5 | Cấp phát environment mới **E** | Các instance execution environment hiện có **A**, **B**, **C** và **D** đều bận. |
| 6 | Dùng lại environment **A** | Instance execution environment **A** đã xử lý xong request **1** và giờ đang rảnh. |
| 7 | Dùng lại environment **B** | Instance execution environment **B** đã xử lý xong request **2** và giờ đang rảnh. |
| 8 | Dùng lại environment **C** | Instance execution environment **C** đã xử lý xong request **3** và giờ đang rảnh. |
| 9 | Cấp phát environment mới **F** | Các instance execution environment hiện có **A**, **B**, **C**, **D** và **E** đều bận. |
| 10 | Dùng lại environment **D** | Instance execution environment **D** đã xử lý xong request **4** và giờ đang rảnh. |

Khi Event Function nhận nhiều request đồng thời hơn, Lambda tăng số instance execution environment để đáp ứng. Ảnh động sau theo dõi số request đồng thời theo thời gian:

![Ảnh động minh họa số request đồng thời theo thời gian.](https://docs.aws.amazon.com/lambda/latest/dg/images/concurrency-4-animation.gif)

Khi dừng ảnh động trên tại sáu thời điểm khác nhau, ta có sơ đồ sau:

![Concurrency của Event Function tại sáu thời điểm khác nhau.](https://docs.aws.amazon.com/lambda/latest/dg/images/concurrency-5-animation-summary.png)

Trong sơ đồ trên, ta có thể kẻ một đường dọc tại bất kỳ thời điểm nào và đếm số environment cắt đường này. Kết quả là số request đồng thời tại thời điểm đó. Ví dụ, tại thời điểm `t1`, có ba environment đang hoạt động phục vụ ba request đồng thời. Số request đồng thời lớn nhất trong mô phỏng này xảy ra tại thời điểm `t4`, khi có sáu environment đang hoạt động phục vụ sáu request đồng thời.

Tóm lại, concurrency của Event Function là số request đồng thời mà nó đang xử lý cùng lúc. Khi concurrency của Event Function tăng, Lambda cấp phát thêm instance execution environment để đáp ứng nhu cầu request.

**💡 Giải thích thêm**

Mỗi environment chỉ xử lý một request tại một thời điểm. Vì vậy số environment đang bận chính là concurrency: 10 request trong ví dụ trên chỉ cần 6 environment, vì có 4 request tới lúc đã có environment rảnh.

## 2. Tính concurrency cho Event Function

**📘 Theo docs AWS**

Nói chung, concurrency của một hệ thống là khả năng xử lý nhiều hơn một tác vụ cùng lúc. Trong Lambda, concurrency là số request in-flight mà Event Function đang xử lý cùng lúc. Một cách nhanh và thực tế để đo concurrency của Lambda Event Function là dùng công thức sau:

```
Concurrency = (average requests per second) * (average request duration in seconds)
```

**Concurrency khác với số request mỗi giây.** Ví dụ, giả sử Event Function nhận trung bình 100 request mỗi giây. Nếu thời gian xử lý trung bình của một request là một giây, thì đúng là concurrency cũng bằng 100:

```
Concurrency = (100 requests/second) * (1 second/request) = 100
```

Tuy nhiên, nếu thời gian xử lý trung bình của một request là 500 ms, thì concurrency là 50:

```
Concurrency = (100 requests/second) * (0.5 second/request) = 50
```

Concurrency bằng 50 có nghĩa gì trong thực tế? Nếu thời gian xử lý trung bình của một request là 500 ms, bạn có thể coi một instance của function xử lý được hai request mỗi giây. Khi đó, cần 50 instance của function để xử lý tải 100 request mỗi giây. Concurrency bằng 50 nghĩa là Lambda phải cấp phát 50 instance execution environment để xử lý hiệu quả workload này mà không bị throttle. Biểu diễn dưới dạng phương trình như sau:

```
Concurrency = (100 requests/second) / (2 requests/second) = 50
```

Nếu Event Function nhận gấp đôi số request (200 request mỗi giây), nhưng chỉ cần một nửa thời gian để xử lý mỗi request (250 ms), thì concurrency vẫn là 50:

```
Concurrency = (200 requests/second) * (0.25 second/request) = 50
```

### 2.1 Kiểm tra hiểu biết của bạn về concurrency

**📘 Theo docs AWS**

Giả sử bạn có một Event Function chạy trung bình mất 200 ms. Lúc tải cao điểm, bạn thấy 5.000 request mỗi giây. Concurrency của Event Function lúc cao điểm là bao nhiêu?

#### Đáp án

Thời gian chạy trung bình của Event Function là 200 ms, tức 0,2 giây. Dùng công thức concurrency, bạn thay số vào và được concurrency bằng 1.000:

```
Concurrency = (5,000 requests/second) * (0.2 seconds/request) = 1,000
```

Nói cách khác, thời gian chạy trung bình 200 ms nghĩa là Event Function xử lý được 5 request mỗi giây. Để xử lý workload 5.000 request mỗi giây, bạn cần 1.000 instance execution environment. Vậy concurrency là 1.000:

```
Concurrency = (5,000 requests/second) / (5 requests/second) = 1,000
```

## 3. Hiểu reserved concurrency và provisioned concurrency

**📘 Theo docs AWS**

Mặc định, account của bạn có giới hạn 1.000 concurrent execution trên mọi Event Function trong một Region. Các Event Function dùng chung pool 1.000 concurrency này theo kiểu on-demand. Event Function sẽ bị throttle (tức bắt đầu bỏ request) nếu bạn hết concurrency có sẵn.

Một số Event Function có thể quan trọng hơn những function khác. Vì vậy, bạn có thể muốn cấu hình thiết lập concurrency để bảo đảm các Event Function quan trọng có đủ concurrency cần thiết. Có hai loại kiểm soát concurrency: reserved concurrency và provisioned concurrency.

- Dùng **reserved concurrency** để đặt cả số concurrent instance tối đa lẫn tối thiểu, nhằm dành riêng một phần concurrency của account cho một Event Function. Điều này hữu ích nếu bạn không muốn Event Function khác chiếm hết concurrency không được reserve. Khi một Event Function có reserved concurrency, không Event Function nào khác dùng được phần concurrency đó.
- Dùng **provisioned concurrency** để khởi tạo trước một số instance environment cho một Event Function. Điều này hữu ích để giảm độ trễ cold start.

### 3.1 Reserved concurrency

**📘 Theo docs AWS**

Nếu bạn muốn bảo đảm lúc nào cũng có một lượng concurrency nhất định cho Event Function, dùng reserved concurrency.

Reserved concurrency đặt số concurrent instance tối đa và tối thiểu mà bạn muốn cấp cho Event Function. Khi bạn dành reserved concurrency cho một Event Function, không Event Function nào khác dùng được phần concurrency đó. Nói cách khác, đặt reserved concurrency có thể ảnh hưởng tới pool concurrency có sẵn cho các Event Function khác. Các Event Function không có reserved concurrency dùng chung pool unreserved concurrency còn lại.

Reserved concurrency đã cấu hình được tính vào tổng giới hạn concurrency của account. Cấu hình reserved concurrency cho Event Function không mất phí.

Để hiểu rõ hơn về reserved concurrency, xét sơ đồ sau:

![Hành vi scaling của Event Function khi bạn cấu hình reserved concurrency cho các Event Function quan trọng.](https://docs.aws.amazon.com/lambda/latest/dg/images/concurrency-6-reserved-concurrency.png)

Trong sơ đồ này, giới hạn concurrency của account cho mọi Event Function trong Region này là mức mặc định 1.000. Giả sử bạn có hai Event Function quan trọng, `function-blue` và `function-orange`, thường xuyên có lượng invocation cao. Bạn quyết định dành 400 đơn vị reserved concurrency cho `function-blue`, và 400 đơn vị reserved concurrency cho `function-orange`. Trong ví dụ này, mọi Event Function khác trong account phải dùng chung 200 đơn vị unreserved concurrency còn lại.

Sơ đồ có năm điểm cần chú ý:

- Tại `t1`, cả `function-orange` lẫn `function-blue` bắt đầu nhận request. Mỗi Event Function bắt đầu dùng phần reserved concurrency được cấp cho nó.
- Tại `t2`, `function-orange` và `function-blue` nhận request tăng đều. Cùng lúc, bạn deploy một số Lambda Event Function khác, và chúng bắt đầu nhận request. Bạn không cấp reserved concurrency cho các Event Function khác này. Chúng bắt đầu dùng 200 đơn vị unreserved concurrency còn lại.
- Tại `t3`, `function-orange` chạm mức concurrency tối đa 400. Dù trong account vẫn còn concurrency chưa dùng ở chỗ khác, `function-orange` không dùng được. Đường màu đỏ cho biết `function-orange` đang bị throttle, và Lambda có thể bỏ request.
- Tại `t4`, `function-orange` bắt đầu nhận ít request hơn và không còn bị throttle. Tuy nhiên, các Event Function khác gặp traffic tăng đột biến và bắt đầu bị throttle. Dù trong account vẫn còn concurrency chưa dùng ở chỗ khác, các Event Function khác này không dùng được. Đường màu đỏ cho biết các Event Function khác đang bị throttle.
- Tại `t5`, các Event Function khác bắt đầu nhận ít request hơn và không còn bị throttle.

Từ ví dụ này, có thể thấy reserve concurrency có các tác dụng sau:

- **Event Function của bạn scale độc lập với các Event Function khác trong account.** Mọi Event Function của account trong cùng Region mà không có reserved concurrency thì dùng chung pool unreserved concurrency. Nếu không có reserved concurrency, các Event Function khác có thể dùng hết concurrency có sẵn. Điều này ngăn các Event Function quan trọng scale lên khi cần.
- **Event Function của bạn không thể scale mất kiểm soát.** Reserved concurrency giới hạn concurrency tối đa và tối thiểu của Event Function. Nghĩa là Event Function không dùng được concurrency reserve cho Event Function khác, hay concurrency từ pool unreserved. Ngoài ra, reserved concurrency đóng vai trò vừa là cận dưới vừa là cận trên: nó dành riêng capacity đã chỉ định cho Event Function, đồng thời ngăn function scale vượt giới hạn đó. Bạn có thể reserve concurrency để ngăn Event Function dùng hết concurrency có sẵn trong account, hoặc làm quá tải tài nguyên downstream.
- **Bạn có thể không dùng được hết concurrency có sẵn của account.** Concurrency đã reserve được tính vào giới hạn concurrency của account, nhưng điều này cũng có nghĩa là các Event Function khác không dùng được phần reserved concurrency đó. Nếu Event Function không dùng hết concurrency bạn reserve cho nó, thực chất bạn đang lãng phí phần concurrency đó. Đây không phải vấn đề, trừ khi các Event Function khác trong account có thể hưởng lợi từ phần bị lãng phí.

Để biết cách quản lý thiết lập reserved concurrency cho Event Function, xem [Configuring reserved concurrency for an Event Function](03-09-01-configuration-concurrency.md).

### 3.2 Provisioned concurrency

**📘 Theo docs AWS**

Bạn dùng reserved concurrency để định nghĩa số execution environment tối đa dành riêng cho một Lambda Event Function. Tuy nhiên, không environment nào trong số này được khởi tạo trước. Vì vậy, các Event Function invocation có thể mất nhiều thời gian hơn, vì Lambda phải khởi tạo environment mới trước rồi mới dùng được nó để gọi Event Function. Khi Lambda phải khởi tạo một environment mới để thực hiện một invocation, đó gọi là [cold start](03-01-01-02-lambda-runtime-environment.md). Để giảm cold start, bạn có thể dùng provisioned concurrency.

Provisioned concurrency là số execution environment được khởi tạo trước mà bạn muốn cấp cho Event Function. Nếu bạn đặt provisioned concurrency trên một Event Function, Lambda khởi tạo đúng số execution environment đó để chúng sẵn sàng phản hồi ngay các request tới Event Function.

> **Lưu ý**
>
> Dùng provisioned concurrency phát sinh thêm phí cho account. Nếu bạn dùng runtime Java 11 hoặc Java 17, bạn cũng có thể dùng Lambda SnapStart để giảm vấn đề cold start mà không mất thêm phí. SnapStart dùng snapshot được cache của execution environment để cải thiện đáng kể hiệu năng khởi động. Bạn không thể dùng cả SnapStart lẫn provisioned concurrency trên cùng một Event Function version. Để biết thêm về tính năng, giới hạn và các Region hỗ trợ SnapStart, xem [Improving startup performance with Lambda SnapStart](03-13-00-snapstart.md).

Khi dùng provisioned concurrency, Lambda vẫn tái chế execution environment trong nền. Ví dụ, việc này có thể xảy ra [sau khi một invocation thất bại](03-01-01-02-lambda-runtime-environment.md). Tuy nhiên, tại bất kỳ thời điểm nào, Lambda luôn bảo đảm số environment khởi tạo trước bằng giá trị provisioned concurrency đã đặt cho Event Function. Điều quan trọng là kể cả khi dùng provisioned concurrency, bạn vẫn có thể gặp độ trễ cold start nếu Lambda phải đặt lại execution environment.

Ngược lại, khi dùng reserved concurrency, Lambda có thể kết thúc hẳn một environment sau một thời gian không hoạt động. Sơ đồ sau minh họa điều này bằng cách so sánh vòng đời của một execution environment khi bạn cấu hình Event Function dùng reserved concurrency và khi dùng provisioned concurrency.

![So sánh hành vi của reserved concurrency và provisioned concurrency.](https://docs.aws.amazon.com/lambda/latest/dg/images/concurrency-7-reserved-vs-provisioned.png)

Sơ đồ có bốn điểm cần chú ý:

| Thời điểm | Reserved concurrency | Provisioned concurrency |
| --- | --- | --- |
| t1 | Không có gì xảy ra. | Lambda khởi tạo trước một instance execution environment. |
| t2 | Request 1 đến. Lambda phải khởi tạo một instance execution environment mới. | Request 1 đến. Lambda dùng instance environment đã khởi tạo trước. |
| t3 | Sau một thời gian không hoạt động, Lambda kết thúc instance environment đang hoạt động. | Không có gì xảy ra. |
| t4 | Request 2 đến. Lambda phải khởi tạo một instance execution environment mới. | Request 2 đến. Lambda dùng instance environment đã khởi tạo trước. |

Để hiểu rõ hơn về provisioned concurrency, xét sơ đồ sau:

![Hành vi scaling của Event Function khi bạn cấu hình provisioned concurrency cho một Event Function quan trọng.](https://docs.aws.amazon.com/lambda/latest/dg/images/concurrency-8-provisioned-concurrency.png)

Trong sơ đồ này, bạn có giới hạn concurrency của account là 1.000. Bạn quyết định dành 400 đơn vị provisioned concurrency cho `function-orange`. Mọi Event Function trong account, *kể cả* `function-orange`, dùng được 600 đơn vị unreserved concurrency còn lại.

Sơ đồ có năm điểm cần chú ý:

- Tại `t1`, `function-orange` bắt đầu nhận request. Vì Lambda đã khởi tạo trước 400 instance execution environment, `function-orange` sẵn sàng được gọi ngay.
- Tại `t2`, `function-orange` đạt 400 request đồng thời. Do đó, `function-orange` hết provisioned concurrency. Tuy nhiên, vì vẫn còn unreserved concurrency, Lambda có thể dùng phần này để xử lý thêm request tới `function-orange` (không có throttling). Lambda phải tạo instance mới để phục vụ các request này, và Event Function có thể gặp độ trễ cold start.
- Tại `t3`, `function-orange` quay về 400 request đồng thời sau một đợt traffic tăng ngắn. Lambda lại xử lý được mọi request mà không có độ trễ cold start.
- Tại `t4`, các Event Function trong account gặp một đợt traffic tăng vọt. Đợt tăng này có thể đến từ `function-orange` hoặc bất kỳ Event Function nào khác trong account. Lambda dùng unreserved concurrency để xử lý các request này.
- Tại `t5`, các Event Function trong account đạt giới hạn concurrency tối đa 1.000 và bị throttle.

Ví dụ trên chỉ xét provisioned concurrency. Trong thực tế, bạn có thể đặt cả provisioned concurrency lẫn reserved concurrency trên một Event Function. Bạn có thể làm vậy nếu có một Event Function xử lý lượng invocation ổn định vào ngày thường, nhưng thường xuyên gặp traffic tăng đột biến vào cuối tuần. Khi đó, bạn có thể dùng provisioned concurrency để đặt số environment nền xử lý request trong ngày thường, và dùng reserved concurrency để xử lý các đợt tăng cuối tuần. Xét sơ đồ sau:

![Hành vi scaling của Event Function khi bạn dùng cả reserved concurrency lẫn provisioned concurrency.](https://docs.aws.amazon.com/lambda/latest/dg/images/concurrency-9-reserved-and-provisioned.png)

Trong sơ đồ này, giả sử bạn cấu hình 200 đơn vị provisioned concurrency và 400 đơn vị reserved concurrency cho `function-orange`. Vì bạn đã cấu hình reserved concurrency, `function-orange` không dùng được bất kỳ đơn vị nào trong 600 đơn vị unreserved concurrency.

Sơ đồ này có năm điểm cần chú ý:

- Tại `t1`, `function-orange` bắt đầu nhận request. Vì Lambda đã khởi tạo trước 200 instance execution environment, `function-orange` sẵn sàng được gọi ngay.
- Tại `t2`, `function-orange` dùng hết provisioned concurrency của nó. `function-orange` có thể tiếp tục phục vụ request bằng reserved concurrency, nhưng các request này có thể gặp độ trễ cold start.
- Tại `t3`, `function-orange` đạt 400 request đồng thời. Do đó, `function-orange` dùng hết reserved concurrency của nó. Vì `function-orange` không dùng được unreserved concurrency, request bắt đầu bị throttle.
- Tại `t4`, `function-orange` bắt đầu nhận ít request hơn và không còn bị throttle.
- Tại `t5`, `function-orange` giảm xuống 200 request đồng thời, nên mọi request lại dùng được provisioned concurrency (tức không có độ trễ cold start).

Cả reserved concurrency lẫn provisioned concurrency đều được tính vào giới hạn concurrency của account và [Regional quota](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md). Nói cách khác, cấp reserved concurrency và provisioned concurrency có thể ảnh hưởng tới pool concurrency có sẵn cho các Event Function khác. Cấu hình provisioned concurrency phát sinh phí cho AWS account.

> **Lưu ý**
>
> Nếu tổng provisioned concurrency trên các version và alias của một Event Function bằng reserved concurrency của Event Function đó, thì mọi invocation chạy trên provisioned concurrency. Cấu hình này cũng có tác dụng throttle version chưa publish của Event Function (`$LATEST`), khiến nó không chạy được. Bạn không thể cấp provisioned concurrency nhiều hơn reserved concurrency cho một Event Function.

Để quản lý thiết lập provisioned concurrency cho Event Function, xem [Configuring provisioned concurrency for an Event Function](03-09-02-provisioned-concurrency.md). Để tự động scale provisioned concurrency theo lịch hoặc theo mức sử dụng của ứng dụng, xem [Using Application Auto Scaling to automate provisioned concurrency management](03-09-02-provisioned-concurrency.md).

### 3.3 Lambda cấp phát provisioned concurrency như thế nào

**📘 Theo docs AWS**

Provisioned concurrency không có hiệu lực ngay sau khi bạn cấu hình. Lambda bắt đầu cấp phát provisioned concurrency sau một hoặc hai phút chuẩn bị. Với mỗi Event Function, Lambda có thể cấp phát tối đa 6.000 execution environment mỗi phút, bất kể AWS Region nào. Con số này đúng bằng [concurrency scaling rate](03-09-03-scaling-behavior.md) của Event Function.

Khi bạn gửi yêu cầu cấp phát provisioned concurrency, bạn không dùng được environment nào trong số đó cho tới khi Lambda cấp phát xong hoàn toàn. Ví dụ, nếu bạn yêu cầu 5.000 provisioned concurrency, không request nào của bạn dùng được provisioned concurrency cho tới khi Lambda cấp phát xong cả 5.000 execution environment.

### 3.4 So sánh reserved concurrency và provisioned concurrency

**📘 Theo docs AWS**

Bảng sau tóm tắt và so sánh reserved concurrency và provisioned concurrency.

| Chủ đề | Reserved concurrency | Provisioned concurrency |
| --- | --- | --- |
| Định nghĩa | Số instance execution environment tối đa cho Event Function. | Số instance execution environment cố định được cấp phát trước cho Event Function. |
| Cách cấp phát | Lambda cấp phát instance mới theo kiểu on-demand. | Lambda cấp phát instance trước (tức trước khi Event Function bắt đầu nhận request). |
| Cold start | Có thể có độ trễ cold start, vì Lambda phải tạo instance mới theo kiểu on-demand. | Không thể có độ trễ cold start, vì Lambda không phải tạo instance theo kiểu on-demand. |
| Throttling | Event Function bị throttle khi đạt giới hạn reserved concurrency. | Nếu không đặt reserved concurrency: Event Function dùng unreserved concurrency khi đạt giới hạn provisioned concurrency.<br>Nếu có đặt reserved concurrency: Event Function bị throttle khi đạt giới hạn reserved concurrency. |
| Hành vi mặc định nếu không đặt | Event Function dùng unreserved concurrency có sẵn trong account. | Lambda không cấp phát trước instance nào. Thay vào đó, nếu không đặt reserved concurrency: Event Function dùng unreserved concurrency có sẵn trong account.<br>Nếu có đặt reserved concurrency: Event Function dùng reserved concurrency. |
| Giá | Không thêm phí. | Phát sinh thêm phí. |

**💡 Giải thích thêm**

- Reserved concurrency trả lời câu hỏi "function này được dùng tối đa bao nhiêu, và ai không được đụng vào phần đó". Provisioned concurrency trả lời câu hỏi "bao nhiêu environment phải nóng sẵn".
- Bảng trên ghi provisioned concurrency không thể có cold start. Mục 3.2 nói chi tiết hơn: vẫn có thể có cold start khi request vượt phần provisioned, hoặc khi Lambda phải đặt lại environment.

## 4. Hiểu concurrency và số request mỗi giây

**📘 Theo docs AWS**

Như đã nêu ở mục trước, concurrency khác với số request mỗi giây. Phân biệt này đặc biệt quan trọng khi làm việc với các Event Function có thời gian xử lý request trung bình dưới 100 ms.

Trên mọi Event Function trong account, Lambda áp dụng giới hạn số request mỗi giây bằng 10 lần concurrency của account. Ví dụ, vì giới hạn concurrency mặc định của account là 1.000, các Event Function trong account xử lý được tối đa 10.000 request mỗi giây.

Ví dụ, xét một Event Function có thời gian xử lý request trung bình là 50 ms. Ở mức 20.000 request mỗi giây, concurrency của Event Function này là:

```
Concurrency = (20,000 requests/second) * (0.05 second/request) = 1,000
```

Dựa vào kết quả này, bạn có thể nghĩ giới hạn concurrency 1.000 của account là đủ để xử lý tải này. Tuy nhiên, vì giới hạn 10.000 request mỗi giây, Event Function chỉ xử lý được 10.000 request mỗi giây trong tổng số 20.000 request. Event Function này bị throttle.

Bài học là bạn phải xét cả concurrency lẫn số request mỗi giây khi cấu hình thiết lập concurrency cho Event Function. Trong trường hợp này, bạn cần yêu cầu tăng giới hạn concurrency của account lên 2.000, vì việc này sẽ tăng tổng giới hạn request mỗi giây lên 20.000.

> **Lưu ý**
>
> Từ giới hạn request mỗi giây này, sẽ là sai nếu nói mỗi Lambda execution environment chỉ xử lý được tối đa 10 request mỗi giây. Thay vì quan sát tải trên từng execution environment riêng lẻ, Lambda chỉ xét tổng concurrency và tổng số request mỗi giây khi tính quota của bạn.

### 4.1 Kiểm tra hiểu biết của bạn về concurrency (Event Function dưới 100 ms)

**📘 Theo docs AWS**

Giả sử bạn có một Event Function chạy trung bình mất 20 ms. Lúc tải cao điểm, bạn thấy 30.000 request mỗi giây. Concurrency của Event Function lúc cao điểm là bao nhiêu?

#### Đáp án

Thời gian chạy trung bình của Event Function là 20 ms, tức 0,02 giây. Dùng công thức concurrency, bạn thay số vào và được concurrency bằng 600:

```
Concurrency = (30,000 requests/second) * (0.02 seconds/request) = 600
```

Mặc định, giới hạn concurrency 1.000 của account có vẻ đủ để xử lý tải này. Tuy nhiên, giới hạn 10.000 request mỗi giây không đủ để xử lý 30.000 request đến mỗi giây. Để đáp ứng đầy đủ 30.000 request, bạn cần yêu cầu tăng giới hạn concurrency của account lên 3.000 hoặc cao hơn.

Giới hạn request mỗi giây áp dụng cho mọi quota trong Lambda có liên quan tới concurrency. Nói cách khác, nó áp dụng cho các Event Function on-demand đồng bộ, các Event Function dùng provisioned concurrency, và [hành vi scaling concurrency](03-09-03-scaling-behavior.md). Ví dụ, đây là một kịch bản mà bạn phải xét kỹ cả giới hạn concurrency lẫn giới hạn request mỗi giây:

Giả sử bạn có một Event Function được cấp provisioned concurrency là 10. Event Function này tràn sang on-demand concurrency sau khi đạt concurrency 10 hoặc 100 request mỗi giây, tùy điều nào xảy ra trước.

**💡 Giải thích thêm**

Concurrency cần xin là số lớn hơn trong hai số: concurrency theo công thức, và số request mỗi giây chia 10.

| Ví dụ trên trang | Theo công thức | Số request mỗi giây chia 10 | Cần |
| --- | --- | --- | --- |
| 5.000 request mỗi giây, 200 ms | 1.000 | 500 | 1.000 |
| 20.000 request mỗi giây, 50 ms | 1.000 | 2.000 | 2.000 |
| 30.000 request mỗi giây, 20 ms | 600 | 3.000 | 3.000 |

Hai cột bằng nhau khi mỗi request mất đúng 100 ms. Vì vậy với function chạy dưới 100 ms, giới hạn request mỗi giây chạm trước.

## 5. Concurrency quota

**📘 Theo docs AWS**

Lambda đặt quota cho tổng lượng concurrency mà bạn dùng được trên mọi Event Function trong một Region. Các quota này có ở hai cấp:

- **Ở cấp account**, các Event Function mặc định có tối đa 1.000 đơn vị concurrency. Để tăng giới hạn này, xem [Requesting a quota increase](https://docs.aws.amazon.com/servicequotas/latest/userguide/request-quota-increase.html) trong *Service Quotas User Guide*.
- **Ở cấp function**, mặc định bạn có thể reserve tối đa 900 đơn vị concurrency trên mọi Event Function. Bất kể tổng giới hạn concurrency của account là bao nhiêu, Lambda luôn giữ lại 100 đơn vị concurrency cho các Event Function không reserve concurrency rõ ràng. Ví dụ, nếu bạn đã tăng giới hạn concurrency của account lên 2.000, bạn có thể reserve tối đa 1.900 đơn vị concurrency ở cấp function.
- Ở cả cấp account lẫn cấp function, Lambda cũng áp dụng giới hạn request mỗi giây bằng 10 lần concurrency quota tương ứng. Chẳng hạn, điều này áp dụng cho concurrency cấp account, các Event Function dùng on-demand concurrency, các Event Function dùng provisioned concurrency, và [hành vi scaling concurrency](03-09-03-scaling-behavior.md). Xem thêm [Hiểu concurrency và số request mỗi giây](#4-hiểu-concurrency-và-số-request-mỗi-giây).

Để kiểm tra concurrency quota cấp account hiện tại, dùng AWS Command Line Interface (AWS CLI) chạy lệnh sau:

```
aws lambda get-account-settings
```

Bạn sẽ thấy output tương tự như sau:

```
{
    "AccountLimit": {
        "TotalCodeSize": 80530636800,
        "CodeSizeUnzipped": 262144000,
        "CodeSizeZipped": 52428800,
        "ConcurrentExecutions": 1000,
        "UnreservedConcurrentExecutions": 900
    },
    "AccountUsage": {
        "TotalCodeSize": 410759889,
        "FunctionCount": 8
    }
}
```

`ConcurrentExecutions` là tổng concurrency quota cấp account của bạn. `UnreservedConcurrentExecutions` là lượng reserved concurrency mà bạn vẫn còn cấp được cho các Event Function.

Khi Event Function nhận thêm request, Lambda tự động tăng số execution environment để xử lý các request này cho tới khi account đạt concurrency quota. Tuy nhiên, để tránh scale quá mức khi traffic tăng vọt đột ngột, Lambda giới hạn tốc độ scale của function. **Concurrency scaling rate** này là tốc độ tối đa mà các Event Function trong account có thể scale khi request tăng. (Tức là Lambda tạo được execution environment mới nhanh tới đâu.) Concurrency scaling rate khác với giới hạn concurrency cấp account, vốn là tổng lượng concurrency có sẵn cho các Event Function.

**Trong mỗi AWS Region, và với mỗi Event Function, concurrency scaling rate của bạn là 1.000 instance execution environment mỗi 10 giây (hoặc 10.000 request mỗi giây mỗi 10 giây).** Nói cách khác, cứ mỗi 10 giây, Lambda có thể cấp thêm tối đa 1.000 instance execution environment, hoặc đáp ứng thêm 10.000 request mỗi giây, cho từng function của bạn.

Thường thì bạn không cần lo về giới hạn này. Tốc độ scale của Lambda đủ cho hầu hết use case.

Điều quan trọng là concurrency scaling rate là giới hạn ở cấp function. Nghĩa là mỗi Event Function trong account scale độc lập với các Event Function khác.

Để biết thêm về hành vi scaling, xem [Event Function scaling behavior](03-09-03-scaling-behavior.md).
