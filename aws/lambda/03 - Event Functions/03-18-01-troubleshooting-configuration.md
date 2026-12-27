# Troubleshoot configuration issues in Lambda

> Nguồn: **AWS Lambda Developer Guide — Troubleshoot configuration issues in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/troubleshooting-configuration.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình bộ nhớ](#1-cấu-hình-bộ-nhớ)
2. [Cấu hình khi bị giới hạn bởi CPU](#2-cấu-hình-khi-bị-giới-hạn-bởi-cpu)
3. [Timeout](#3-timeout)
4. [Rò rỉ bộ nhớ giữa các invocation](#4-rò-rỉ-bộ-nhớ-giữa-các-invocation)
5. [Kết quả bất đồng bộ bị trả về trong một invocation sau](#5-kết-quả-bất-đồng-bộ-bị-trả-về-trong-một-invocation-sau)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các cài đặt cấu hình function có thể ảnh hưởng tới hiệu năng và hành vi tổng thể của Lambda Event Function. Chúng có thể không gây ra lỗi function thực sự, nhưng có thể gây ra timeout và kết quả ngoài dự kiến.

Các chủ đề sau đưa ra lời khuyên xử lý sự cố cho những vấn đề thường gặp liên quan tới cài đặt cấu hình Lambda function.

## 1. Cấu hình bộ nhớ

**📘 Theo docs AWS**

Bạn có thể cấu hình một Lambda function dùng từ 128 MB tới 10.240 MB bộ nhớ. Theo mặc định, mọi function tạo trong console được gán lượng bộ nhớ nhỏ nhất. Nhiều Lambda function chạy tốt ở mức thấp nhất này. Tuy nhiên, nếu bạn import các thư viện code lớn hoặc thực hiện các tác vụ tốn bộ nhớ, 128 MB là không đủ.

Nếu function chạy chậm hơn nhiều so với dự kiến, bước đầu tiên là tăng cài đặt bộ nhớ. Với các function bị giới hạn bởi bộ nhớ, việc này giải quyết được điểm nghẽn và có thể cải thiện hiệu năng function.

## 2. Cấu hình khi bị giới hạn bởi CPU

**📘 Theo docs AWS**

Với các thao tác nặng về tính toán, nếu function chạy chậm hơn dự kiến, nguyên nhân có thể là function bị giới hạn bởi CPU. Trong trường hợp này, năng lực tính toán của function không theo kịp khối lượng công việc.

Dù Lambda không cho phép bạn sửa trực tiếp cấu hình CPU, CPU được kiểm soát gián tiếp qua cài đặt bộ nhớ. Lambda service cấp thêm virtual CPU theo tỷ lệ khi bạn cấp thêm bộ nhớ. Ở mức 1,8 GB bộ nhớ, một Lambda function được cấp trọn một vCPU, và trên mức này nó có quyền dùng nhiều hơn một vCPU core. Ở mức 10.240 MB, nó có 6 vCPU. Nói cách khác, bạn có thể cải thiện hiệu năng bằng cách tăng bộ nhớ, ngay cả khi function không dùng hết bộ nhớ đó.

**💡 Giải thích thêm**

Với Java, mức 128 MB hầu như luôn quá thấp: JVM nạp class và biên dịch JIT đều cần CPU, nên ít bộ nhớ làm cold start rất chậm. Hãy thử nhiều mức bộ nhớ rồi so thời lượng và chi phí. Tăng bộ nhớ chưa chắc tốn tiền hơn, vì function có thể chạy xong nhanh hơn.

## 3. Timeout

**📘 Theo docs AWS**

[Timeout](https://docs.aws.amazon.com/lambda/latest/dg/configuration-console.html) của Lambda function có thể đặt từ 1 tới 1.800 giây (30 phút). Với các function dùng AWS Lambda Managed Instances, asynchronous invocation và event source mapping invocation (trừ Amazon MQ và Amazon DocumentDB) hỗ trợ giá trị tối đa 5.400 giây (90 phút). Theo mặc định, Lambda console đặt giá trị này là 3 giây. Giá trị timeout là một van an toàn đảm bảo function không chạy mãi mãi. Sau khi đạt giá trị timeout, Lambda dừng function invocation.

Nếu giá trị timeout được đặt sát với thời lượng trung bình của function, nguy cơ function timeout ngoài dự kiến sẽ tăng. Thời lượng của function có thể thay đổi theo lượng dữ liệu truyền và xử lý, và độ trễ của các service mà function tương tác. Các nguyên nhân timeout phổ biến gồm:

- Khi tải dữ liệu từ S3 bucket hoặc các kho dữ liệu khác, dữ liệu tải về lớn hơn hoặc mất nhiều thời gian hơn trung bình.
- Function gửi request tới một service khác, và service đó phản hồi lâu hơn.
- Các tham số truyền cho function đòi hỏi tính toán phức tạp hơn, khiến invocation lâu hơn.

Khi test ứng dụng, hãy đảm bảo các bài test phản ánh chính xác kích thước và số lượng dữ liệu, cùng các giá trị tham số thực tế. Quan trọng là hãy dùng các bộ dữ liệu ở cận trên của những gì có thể dự kiến hợp lý cho workload của bạn.

Ngoài ra, hãy áp dụng giới hạn trên trong workload ở những nơi khả thi. Trong ví dụ này, ứng dụng có thể dùng một giới hạn kích thước tối đa cho mỗi loại file. Khi đó bạn có thể test hiệu năng ứng dụng với một dải kích thước file dự kiến, tới và bao gồm cả giới hạn tối đa.

## 4. Rò rỉ bộ nhớ giữa các invocation

**📘 Theo docs AWS**

Biến toàn cục và các đối tượng lưu trong giai đoạn INIT của một Lambda invocation giữ nguyên trạng thái giữa các warm invocation. Chúng chỉ được đặt lại hoàn toàn khi execution environment được chạy lần đầu (còn gọi là "cold start"). Mọi biến lưu trong handler bị hủy khi handler thoát. Thực hành tốt nhất là dùng giai đoạn INIT để thiết lập kết nối database, nạp thư viện, tạo cache và nạp các tài nguyên bất biến.

Khi bạn dùng thư viện của bên thứ ba qua nhiều invocation trong cùng một execution environment, hãy kiểm tra tài liệu của chúng về việc dùng trong môi trường tính toán serverless. Một số thư viện kết nối database và logging có thể lưu kết quả invocation trung gian và dữ liệu khác. Điều này khiến mức dùng bộ nhớ của các thư viện này tăng theo các warm invocation sau đó. Trong trường hợp này, bạn có thể thấy Lambda function hết bộ nhớ, ngay cả khi code của bạn giải phóng biến đúng cách.

Vấn đề này ảnh hưởng tới các invocation diễn ra trong execution environment đã warm. Ví dụ, code sau tạo ra một rò rỉ bộ nhớ giữa các invocation. Lambda function tiêu thụ thêm bộ nhớ với mỗi invocation do tăng kích thước của một mảng toàn cục:

```
let a = []

exports.handler = async (event) => {
    a.push(Array(100000).fill(1))
}
```

Được cấu hình với 128 MB bộ nhớ, sau khi invoke function này 1.000 lần, tab **Monitoring** của Lambda function cho thấy những thay đổi điển hình về số invocation, thời lượng và số lỗi khi có rò rỉ bộ nhớ:

![Tab Monitoring trong Lambda console cho thấy số invocation giảm, thời lượng tăng và số lỗi tăng khi rò rỉ bộ nhớ.](https://docs.aws.amazon.com/lambda/latest/dg/images/debugging-ops-figure-4.png)

1. **Invocations** – Tốc độ giao dịch ổn định bị gián đoạn định kỳ khi các invocation mất nhiều thời gian hơn để hoàn tất. Trong trạng thái ổn định, rò rỉ bộ nhớ chưa dùng hết bộ nhớ được cấp cho function. Khi hiệu năng giảm, hệ điều hành phân trang ra bộ nhớ lưu trữ local để đáp ứng lượng bộ nhớ ngày càng tăng mà function cần, khiến ít giao dịch được hoàn tất hơn.
2. **Duration** – Trước khi function hết bộ nhớ, nó hoàn tất các invocation với tốc độ ổn định ở mức hàng chục mili giây. Khi phân trang diễn ra, thời lượng dài hơn khoảng mười lần.
3. **Error count** – Khi rò rỉ bộ nhớ vượt quá bộ nhớ được cấp, cuối cùng function gặp lỗi do việc tính toán vượt timeout, hoặc execution environment dừng function.

Sau lỗi đó, Lambda khởi động lại execution environment, điều này giải thích vì sao cả ba biểu đồ đều trở về trạng thái ban đầu. Mở rộng các CloudWatch metric về thời lượng cho thêm chi tiết về các thống kê thời lượng tối thiểu, tối đa và trung bình:

![CloudWatch metric về thời lượng cho thấy thống kê tối thiểu, tối đa và trung bình, tăng vọt trong giai đoạn rò rỉ bộ nhớ.](https://docs.aws.amazon.com/lambda/latest/dg/images/debugging-ops-figure-5.png)

Để tìm các lỗi phát sinh trong 1.000 invocation, bạn có thể dùng ngôn ngữ truy vấn CloudWatch Insights. Truy vấn sau loại các log thông tin để chỉ báo cáo các lỗi:

```
fields @timestamp, @message
| sort @timestamp desc
| filter @message not like 'EXTENSION'
| filter @message not like 'Lambda Insights'
| filter @message not like 'INFO' 
| filter @message not like 'REPORT'
| filter @message not like 'END'
| filter @message not like 'START'
```

Khi chạy trên log group của function này, kết quả cho thấy timeout là nguyên nhân của các lỗi định kỳ:

![Kết quả truy vấn CloudWatch Logs Insights cho thấy lỗi timeout từ Lambda function.](https://docs.aws.amazon.com/lambda/latest/dg/images/debugging-ops-figure-6.png)

**💡 Giải thích thêm**

Trong Java, "biến toàn cục" chính là field `static` và field của class handler. Rò rỉ tương đương:

```java
private static final List<byte[]> CACHE = new ArrayList<>();

public String handleRequest(Object event, Context context) {
    CACHE.add(new byte[100_000]); // never removed, grows on every warm invocation
    return "done";
}
```

Triệu chứng thường thấy trong Java là `java.lang.OutOfMemoryError: Java heap space`. Nếu cần cache, hãy đặt giới hạn số phần tử hoặc thời gian sống.

## 5. Kết quả bất đồng bộ bị trả về trong một invocation sau

**📘 Theo docs AWS**

Với code function dùng các mẫu bất đồng bộ, kết quả callback của một invocation có thể được trả về trong một invocation tương lai. Ví dụ này dùng Node.js, nhưng logic tương tự có thể áp dụng cho các runtime khác dùng mẫu bất đồng bộ. Function dùng cú pháp callback truyền thống trong JavaScript. Nó gọi một hàm bất đồng bộ với một bộ đếm tăng dần theo dõi số invocation:

```javascript
let seqId = 0

exports.handler = async (event, context) => {
    console.log(`Starting: sequence Id=${++seqId}`)
    doWork(seqId, function(id) {
        console.log(`Work done: sequence Id=${id}`)
    })
}

function doWork(id, callback) {
    setTimeout(() => callback(id), 3000)
}
```

Khi được invoke nhiều lần liên tiếp, kết quả của các callback xuất hiện trong những invocation sau đó:

![CloudWatch log cho thấy kết quả callback của một invocation xuất hiện trong các invocation sau.](https://docs.aws.amazon.com/lambda/latest/dg/images/debugging-ops-figure-7.png)

1. Code gọi hàm `doWork`, truyền một hàm callback làm tham số cuối cùng.
2. Hàm `doWork` mất một khoảng thời gian để hoàn tất trước khi gọi callback.
3. Log của function cho thấy invocation kết thúc trước khi hàm `doWork` thực thi xong. Ngoài ra, sau khi bắt đầu một vòng lặp, callback từ các vòng lặp trước đang được xử lý, như thấy trong log.

Trong JavaScript, các callback bất đồng bộ được xử lý bằng một [event loop](https://developer.mozilla.org/en-US/docs/Web/JavaScript/EventLoop). Các runtime khác dùng cơ chế khác để xử lý đồng thời. Khi execution environment của function kết thúc, Lambda freeze environment cho tới invocation tiếp theo.

Sau khi được tiếp tục, JavaScript tiếp tục xử lý event loop, trong trường hợp này gồm một callback bất đồng bộ từ invocation trước. Nếu không biết ngữ cảnh này, có thể trông như function chạy code vô cớ và trả về dữ liệu tùy tiện. Thực ra, đó là hệ quả của cách runtime xử lý đồng thời và execution environment tương tác với nhau.

Điều này tạo khả năng dữ liệu riêng tư của một invocation trước xuất hiện trong một invocation sau. Có hai cách để ngăn hoặc phát hiện hành vi này. Thứ nhất, JavaScript cung cấp [các từ khóa async và await](https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Statements/async_function) để đơn giản hóa việc lập trình bất đồng bộ và cũng buộc việc thực thi code phải chờ một lời gọi bất đồng bộ hoàn tất. Hàm trên có thể được viết lại theo cách này như sau:

```javascript
let seqId = 0
exports.handler = async (event) => {
    console.log(`Starting: sequence Id=${++seqId}`)
    const result = await doWork(seqId)
    console.log(`Work done: sequence Id=${result}`)
}

function doWork(id) {
  return new Promise(resolve => {
    setTimeout(() => resolve(id), 4000)
  })
}
```

Dùng cú pháp này ngăn handler thoát trước khi hàm bất đồng bộ kết thúc. Trong trường hợp này, nếu callback mất nhiều thời gian hơn timeout của Lambda function, function sẽ ném ra lỗi, thay vì trả kết quả callback trong một invocation sau:

![CloudWatch log cho thấy function bị timeout khi dùng await, ngăn callback rò rỉ sang các invocation sau.](https://docs.aws.amazon.com/lambda/latest/dg/images/debugging-ops-figure-8.png)

1. Code gọi hàm bất đồng bộ `doWork` bằng từ khóa await trong handler.
2. Hàm `doWork` mất một khoảng thời gian để hoàn tất trước khi resolve promise.
3. Function bị timeout vì `doWork` mất nhiều thời gian hơn giới hạn timeout cho phép, và kết quả callback không được trả về trong một invocation sau.

Nhìn chung, bạn nên đảm bảo mọi process chạy nền hoặc callback trong code đã hoàn tất trước khi code thoát. Nếu điều này không thể thực hiện trong trường hợp của bạn, bạn có thể dùng một định danh để đảm bảo callback thuộc về invocation hiện tại. Để làm việc này, bạn có thể dùng *awsRequestId* do đối tượng context cung cấp. Bằng cách truyền giá trị này cho callback bất đồng bộ, bạn có thể so sánh giá trị đã truyền với giá trị hiện tại để phát hiện callback có bắt nguồn từ một invocation khác hay không:

```javascript
let currentContext

exports.handler = async (event, context) => {
    console.log(`Starting: request id=$\{context.awsRequestId}`)
    currentContext = context

    doWork(context.awsRequestId, function(id) {
        if (id != currentContext.awsRequestId) {
            console.info(`This callback is from another invocation.`)
        }
    })

}

function doWork(id, callback) {
    setTimeout(() => callback(id), 3000)

}
```

![CloudWatch log cho thấy function phát hiện và ghi log khi một callback bắt nguồn từ invocation khác.](https://docs.aws.amazon.com/lambda/latest/dg/images/debugging-ops-figure-9.png)

1. Lambda function handler nhận tham số context, cung cấp quyền truy cập tới một invocation request ID duy nhất.
2. `awsRequestId` được truyền cho hàm doWork. Trong callback, ID được so sánh với `awsRequestId` của invocation hiện tại. Nếu các giá trị này khác nhau, code có thể xử lý tương ứng.

**💡 Giải thích thêm**

Java gặp đúng vấn đề này khi bạn tạo thread nền, dùng `ExecutorService` hoặc `CompletableFuture` mà không chờ. Handler trả về, environment bị freeze, và thread chạy tiếp ở invocation sau. Cách sửa là chờ xong rồi mới trả về:

```java
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.util.concurrent.CompletableFuture;

public class WaitForAsyncHandler implements RequestHandler<Object, String> {

    @Override
    public String handleRequest(Object event, Context context) {
        String requestId = context.getAwsRequestId();
        System.out.println("Starting: request id=" + requestId);

        CompletableFuture<Void> work = CompletableFuture.runAsync(() -> doWork(requestId));

        work.join(); // without this line, the work can finish in a later invocation
        return "done";
    }

    private void doWork(String requestId) {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        System.out.println("Work done: request id=" + requestId);
    }
}
```

Khi gọi handler này hai lần liên tiếp với ID `A` và `B` trên cùng một JVM:

| | Thứ tự log |
| --- | --- |
| Có `join()` | Starting A → Work done A → Starting B → Work done B |
| Bỏ `join()` | Starting A → Starting B → Work done A → Work done B |

Ở trường hợp thứ hai, việc của `A` hoàn tất trong lúc `B` đang chạy.

Trong mẫu JavaScript cuối của AWS, `$\{context.awsRequestId}` bị thừa dấu `\`. Đúng ra là `${context.awsRequestId}`.
