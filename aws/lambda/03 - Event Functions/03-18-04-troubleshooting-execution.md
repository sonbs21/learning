# Troubleshoot execution issues in Lambda

> Nguồn: **AWS Lambda Developer Guide — Troubleshoot execution issues in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/troubleshooting-execution.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** mục "Python: Libraries load incorrectly"; các link phiên bản SDK và cách đóng gói của Node.js, Python, Ruby, Go, C# và PowerShell ở mục 12.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lambda: Remote debugging bằng Visual Studio Code](#1-lambda-remote-debugging-bằng-visual-studio-code)
2. [Lambda: Thực thi mất quá nhiều thời gian](#2-lambda-thực-thi-mất-quá-nhiều-thời-gian)
3. [Lambda: Event payload ngoài dự kiến](#3-lambda-event-payload-ngoài-dự-kiến)
4. [Lambda: Kích thước payload lớn ngoài dự kiến](#4-lambda-kích-thước-payload-lớn-ngoài-dự-kiến)
5. [Lambda: Lỗi mã hóa và giải mã JSON](#5-lambda-lỗi-mã-hóa-và-giải-mã-json)
6. [Lambda: Log hoặc trace không xuất hiện](#6-lambda-log-hoặc-trace-không-xuất-hiện)
7. [Lambda: Không phải mọi log của function đều xuất hiện](#7-lambda-không-phải-mọi-log-của-function-đều-xuất-hiện)
8. [Lambda: Function trả về trước khi thực thi xong](#8-lambda-function-trả-về-trước-khi-thực-thi-xong)
9. [Lambda: Chạy nhầm phiên bản hoặc alias của function](#9-lambda-chạy-nhầm-phiên-bản-hoặc-alias-của-function)
10. [Lambda: Phát hiện vòng lặp vô hạn](#10-lambda-phát-hiện-vòng-lặp-vô-hạn)
11. [General: Service phía sau không khả dụng](#11-general-service-phía-sau-không-khả-dụng)
12. [AWS SDK: Phiên bản và cập nhật](#12-aws-sdk-phiên-bản-và-cập-nhật)
13. [Java: Function xử lý event lâu hơn sau khi cập nhật từ Java 11 lên Java 17](#13-java-function-xử-lý-event-lâu-hơn-sau-khi-cập-nhật-từ-java-11-lên-java-17)
14. [Kafka: Vấn đề về xử lý lỗi và cấu hình retry](#14-kafka-vấn-đề-về-xử-lý-lỗi-và-cấu-hình-retry)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi Lambda runtime chạy code function, event có thể được xử lý trên một instance của Lambda Event Function vốn đã xử lý event được một thời gian, hoặc có thể cần khởi tạo một instance mới. Lỗi có thể xảy ra trong lúc khởi tạo function, khi code handler xử lý event, hoặc khi function trả về (hoặc không trả về được) response.

Lỗi thực thi function có thể do vấn đề với code, cấu hình function, tài nguyên phía sau, hoặc quyền. Nếu bạn invoke function trực tiếp, bạn thấy lỗi function trong response từ Lambda. Nếu bạn invoke function bất đồng bộ, bằng một event source mapping, hoặc qua một service khác, bạn có thể tìm thấy lỗi trong log, dead-letter queue, hoặc on-failure destination. Các tùy chọn xử lý lỗi và hành vi retry khác nhau tùy theo cách bạn invoke function và loại lỗi.

Khi code function hoặc Lambda runtime trả về lỗi, status code trong response từ Lambda là 200 OK. Sự có mặt của lỗi trong response được chỉ ra bằng một header tên `X-Amz-Function-Error`. Các status code 400 và 500 được dành cho [lỗi invocation](03-18-03-troubleshooting-invocation.md).

**💡 Giải thích thêm**

Khi gọi function bằng AWS SDK for Java, đừng chỉ kiểm tra status code hay chờ exception. Function ném exception thì lời gọi `invoke` vẫn "thành công"; hãy kiểm tra `response.functionError() != null`.

## 1. Lambda: Remote debugging bằng Visual Studio Code

**📘 Theo docs AWS**

**Vấn đề:** *Khó xử lý sự cố với hành vi phức tạp của Lambda function trong môi trường AWS thực tế*

Lambda cung cấp tính năng remote debugging qua AWS Toolkit for Visual Studio Code. Để biết cách thiết lập và hướng dẫn chung, xem [Remotely debug Lambda Event Functions with Visual Studio Code](03-10-09-debugging.md).

Để có hướng dẫn chi tiết về xử lý sự cố, các use case nâng cao và các Region khả dụng, xem [Remote debugging Lambda functions](https://docs.aws.amazon.com/toolkit-for-vscode/latest/userguide/lambda-remote-debug.html) trong AWS Toolkit for Visual Studio Code User Guide.

## 2. Lambda: Thực thi mất quá nhiều thời gian

**📘 Theo docs AWS**

**Vấn đề:** *Function thực thi mất quá nhiều thời gian.*

Nếu code chạy trong Lambda lâu hơn nhiều so với trên máy local, nó có thể bị hạn chế bởi bộ nhớ hoặc năng lực xử lý dành cho function. [Cấu hình function với nhiều bộ nhớ hơn](03-07-04-configuration-memory.md) để tăng cả bộ nhớ và CPU.

## 3. Lambda: Event payload ngoài dự kiến

**📘 Theo docs AWS**

**Vấn đề:** *Lỗi function liên quan tới JSON sai định dạng hoặc kiểm tra dữ liệu không đầy đủ.*

Mọi Lambda function nhận một event payload ở tham số đầu tiên của handler. Event payload là một cấu trúc JSON có thể chứa mảng và các phần tử lồng nhau.

JSON sai định dạng có thể xuất hiện khi được cung cấp bởi các service phía trước không có quy trình chặt chẽ để kiểm tra cấu trúc JSON. Điều này xảy ra khi các service nối chuỗi văn bản hoặc nhúng dữ liệu người dùng nhập chưa được làm sạch. JSON cũng thường được serialize để truyền giữa các service. Hãy luôn parse cấu trúc JSON ở cả vai trò bên tạo và bên nhận JSON để đảm bảo cấu trúc hợp lệ.

Tương tự, không kiểm tra khoảng giá trị trong event payload có thể gây ra lỗi. Ví dụ này cho thấy một function tính thuế khấu trừ:

```javascript
exports.handler = async (event) => {
    let pct = event.taxPct
    let salary = event.salary

    // Calculate % of paycheck for taxes
    return (salary * pct)
}
```

Function này dùng lương và thuế suất từ event payload để tính toán. Tuy nhiên, code không kiểm tra các thuộc tính có tồn tại hay không. Nó cũng không kiểm tra kiểu dữ liệu, hoặc đảm bảo các giới hạn, như đảm bảo thuế suất nằm giữa 0 và 1. Do đó, các giá trị ngoài giới hạn này tạo ra kết quả vô nghĩa. Sai kiểu hoặc thiếu thuộc tính gây ra lỗi runtime.

Hãy tạo các bài test để đảm bảo function xử lý được các kích thước payload lớn hơn. Kích thước tối đa của một Lambda event payload là 1 MB. Tùy vào nội dung, payload lớn hơn có thể nghĩa là nhiều item được truyền cho function hơn, hoặc nhiều dữ liệu nhị phân được nhúng trong một thuộc tính JSON hơn. Trong cả hai trường hợp, điều này có thể khiến Lambda function phải xử lý nhiều hơn.

Payload lớn hơn cũng có thể gây timeout. Ví dụ, một Lambda function xử lý một bản ghi mỗi 100 ms và có timeout 3 giây. Việc xử lý thành công với 0-29 item trong payload. Tuy nhiên, khi payload chứa hơn 30 item, function bị timeout và ném ra lỗi. Để tránh điều này, hãy đảm bảo timeout được đặt để xử lý được thời gian xử lý thêm cho số item tối đa dự kiến.

**💡 Giải thích thêm**

Bản Java có kiểm tra đủ ba điều mà AWS nêu: thiếu field, sai kiểu, và ngoài khoảng cho phép:

```java
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.util.Map;

public class TaxHandler implements RequestHandler<Map<String, Object>, Double> {

    @Override
    public Double handleRequest(Map<String, Object> event, Context context) {
        double salary = requireNumber(event, "salary");
        double taxPct = requireNumber(event, "taxPct");
        if (salary < 0 || taxPct < 0 || taxPct > 1) {
            throw new IllegalArgumentException("salary must be >= 0 and taxPct must be between 0 and 1");
        }
        return salary * taxPct;
    }

    private static double requireNumber(Map<String, Object> event, String name) {
        if (event.get(name) instanceof Number number) {
            return number.doubleValue();
        }
        throw new IllegalArgumentException("Missing or non-numeric field: " + name);
    }
}
```

Con số 1 MB là giới hạn cho asynchronous invocation. Synchronous invocation cho phép tới 6 MB, xem [Lambda quotas](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md).

## 4. Lambda: Kích thước payload lớn ngoài dự kiến

**📘 Theo docs AWS**

**Vấn đề:** *Function bị timeout hoặc gây lỗi do payload lớn.*

Payload lớn hơn có thể gây timeout và lỗi. Chúng tôi khuyến nghị tạo các bài test để đảm bảo function xử lý được payload lớn nhất bạn dự kiến, và đảm bảo timeout của function được đặt đúng.

Ngoài ra, một số event payload có thể chứa con trỏ tới các tài nguyên khác. Ví dụ, một Lambda function có 128 MB bộ nhớ có thể xử lý ảnh trên một file JPG lưu dưới dạng object trong S3. Function hoạt động như mong đợi với các file ảnh nhỏ.

Tuy nhiên, khi đầu vào là một file JPG lớn hơn, Lambda function ném ra lỗi do hết bộ nhớ. Để tránh điều này, các test case nên có ví dụ ở cận trên của kích thước dữ liệu dự kiến. Code cũng nên kiểm tra kích thước payload.

## 5. Lambda: Lỗi mã hóa và giải mã JSON

**📘 Theo docs AWS**

**Vấn đề:** *Exception NoSuchKey khi parse JSON đầu vào.*

Kiểm tra để đảm bảo bạn đang xử lý đúng các thuộc tính JSON. Ví dụ, với các event do S3 tạo ra, thuộc tính `s3.object.key` chứa một tên object key đã được mã hóa URL. Nhiều function xử lý thuộc tính này như văn bản để nạp S3 object được tham chiếu:

**Ví dụ**

```
const originalText = await s3.getObject({
  Bucket: event.Records[0].s3.bucket.name,
  Key: event.Records[0].s3.object.key
}).promise()
```

Code này hoạt động với tên key `james.jpg` nhưng ném ra lỗi `NoSuchKey` khi tên là `james beswick.jpg`. Vì mã hóa URL chuyển đổi khoảng trắng và các ký tự khác trong tên key, bạn phải đảm bảo function giải mã key trước khi dùng dữ liệu này:

**Ví dụ**

```
const originalText = await s3.getObject({
  Bucket: event.Records[0].s3.bucket.name,
  Key: decodeURIComponent(event.Records[0].s3.object.key.replace(/\+/g, " "))
}).promise()
```

**💡 Giải thích thêm**

Trong Java, `URLDecoder` xử lý luôn cả dấu `+`:

```java
String key = URLDecoder.decode(rawKey, StandardCharsets.UTF_8);
// "james+beswick%2B1.jpg" -> "james beswick+1.jpg"
```

Nếu dùng class `S3Event` của thư viện `aws-lambda-java-events`, gọi `record.getS3().getObject().getUrlDecodedKey()` thay cho `getKey()`.

## 6. Lambda: Log hoặc trace không xuất hiện

**📘 Theo docs AWS**

**Vấn đề:** *Log không xuất hiện trong CloudWatch Logs.*

**Vấn đề:** *Trace không xuất hiện trong AWS X-Ray.*

Function cần quyền gọi CloudWatch Logs và X-Ray. Cập nhật [execution role](03-23-01-00-lambda-intro-execution-role.md) của nó để cấp quyền. Thêm các managed policy sau để bật log và tracing.

- **AWSLambdaBasicExecutionRole**
- **AWSXRayDaemonWriteAccess**

Khi thêm quyền cho function, hãy thực hiện cả một cập nhật nhỏ với code hoặc cấu hình của nó. Việc này buộc các instance đang chạy của function, vốn có credential cũ, phải dừng và được thay thế.

> **Lưu ý**
>
> Có thể mất 5 tới 10 phút để log xuất hiện sau một function invocation.

## 7. Lambda: Không phải mọi log của function đều xuất hiện

**📘 Theo docs AWS**

**Vấn đề:** *Log của function bị thiếu trong CloudWatch Logs, dù quyền đã đúng*

Nếu AWS account đạt [các giới hạn quota của CloudWatch Logs](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/cloudwatch_limits_cwl.html), CloudWatch throttle việc logging của function. Khi điều này xảy ra, một số log do function xuất ra có thể không xuất hiện trong CloudWatch Logs.

Nếu function xuất log với tốc độ quá cao để Lambda xử lý, điều này cũng có thể khiến output log không xuất hiện trong CloudWatch Logs. Khi Lambda không gửi được log tới CloudWatch theo kịp tốc độ function tạo ra, nó bỏ bớt log để tránh làm chậm việc thực thi function. Dự kiến sẽ thường xuyên thấy log bị bỏ khi throughput log vượt 2 MB/s cho một log stream.

Nếu function được cấu hình dùng [log định dạng JSON](03-10-02-01-monitoring-cloudwatchlogs-logformat.md), Lambda cố gửi một sự kiện [`logsDropped`](03-17-04-02-telemetry-schema-reference.md) tới CloudWatch Logs khi nó bỏ log. Tuy nhiên, khi CloudWatch throttle việc logging của function, sự kiện này có thể không tới được CloudWatch Logs, nên không phải lúc nào bạn cũng thấy bản ghi khi Lambda bỏ log.

Để kiểm tra AWS account đã đạt giới hạn quota của CloudWatch Logs hay chưa, làm theo:

1. Mở [Service Quotas console](https://console.aws.amazon.com/servicequotas).
2. Trong navigation pane, chọn **AWS services**.
3. Từ danh sách **AWS services**, tìm Amazon CloudWatch Logs.
4. Trong danh sách **Service quotas**, chọn các quota `CreateLogGroup throttle limit in transactions per second`, `CreateLogStream throttle limit in transactions per second` và `PutLogEvents throttle limit in transactions per second` để xem mức sử dụng.

Bạn cũng có thể đặt CloudWatch alarm để cảnh báo khi mức sử dụng của account vượt giới hạn bạn chỉ định cho các quota này. Xem [Create a CloudWatch alarm based on a static threshold](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/ConsoleAlarms.html) để tìm hiểu thêm.

Nếu các giới hạn quota mặc định của CloudWatch Logs không đủ cho use case của bạn, bạn có thể [yêu cầu tăng quota](https://docs.aws.amazon.com/servicequotas/latest/userguide/request-quota-increase.html).

## 8. Lambda: Function trả về trước khi thực thi xong

**📘 Theo docs AWS**

**Vấn đề: (Node.js)** *Function trả về trước khi code thực thi xong*

Nhiều thư viện, gồm cả AWS SDK, hoạt động bất đồng bộ. Khi bạn gọi mạng hoặc thực hiện một thao tác khác cần chờ response, các thư viện trả về một đối tượng gọi là promise, theo dõi tiến độ của thao tác ở chế độ nền.

Để chờ promise resolve thành response, dùng từ khóa `await`. Việc này chặn code handler thực thi cho tới khi promise được resolve thành một đối tượng chứa response. Nếu bạn không cần dùng dữ liệu từ response trong code, bạn có thể trả promise trực tiếp cho runtime.

Một số thư viện không trả về promise nhưng có thể được bọc trong code có trả về. Để biết thêm thông tin, xem [Define Lambda Event Function handler in Node.js](https://docs.aws.amazon.com/lambda/latest/dg/nodejs-handler.html).

**💡 Giải thích thêm**

Trong Java, client đồng bộ như `S3Client` không gặp vấn đề này. Client bất đồng bộ như `S3AsyncClient` trả về `CompletableFuture`, nên bạn phải gọi `join()` trước khi handler trả về. Ví dụ đầy đủ ở mục "Kết quả bất đồng bộ" của trang [Troubleshoot configuration issues in Lambda](03-18-01-troubleshooting-configuration.md).

## 9. Lambda: Chạy nhầm phiên bản hoặc alias của function

**📘 Theo docs AWS**

**Vấn đề:** *Phiên bản hoặc alias của function không được invoke*

Khi bạn publish Lambda function mới trong console hoặc bằng AWS SAM, phiên bản code mới nhất được biểu diễn bằng `$LATEST`. Theo mặc định, các invocation không chỉ định phiên bản hoặc alias tự động nhắm tới phiên bản `$LATEST` của code function.

Nếu bạn dùng các phiên bản hoặc alias cụ thể, đây là các phiên bản đã publish và bất biến của function, bên cạnh `$LATEST`. Khi xử lý sự cố với các function này, trước tiên hãy xác định bên gọi đã invoke đúng phiên bản hoặc alias mong muốn. Bạn có thể làm việc này bằng cách kiểm tra log của function. Phiên bản function được invoke luôn hiển thị trong dòng log START:

![CloudWatch log cho thấy dòng START với số phiên bản function được làm nổi bật.](https://docs.aws.amazon.com/lambda/latest/dg/images/debugging-ops-figure-1.png)

## 10. Lambda: Phát hiện vòng lặp vô hạn

**📘 Theo docs AWS**

**Vấn đề:** *Các mẫu vòng lặp vô hạn liên quan tới Lambda function*

Có hai loại vòng lặp vô hạn trong Lambda function. Loại thứ nhất nằm trong chính function, do một vòng lặp không bao giờ thoát. Invocation chỉ kết thúc khi function bị timeout. Bạn có thể nhận ra chúng bằng cách theo dõi timeout, rồi sửa hành vi lặp.

Loại thứ hai là vòng lặp giữa Lambda function và các tài nguyên AWS khác. Chúng xảy ra khi một event từ một tài nguyên như S3 bucket invoke một Lambda function, function này lại tương tác với chính tài nguyên nguồn đó để kích hoạt một event khác. Việc này invoke lại function, tạo ra một tương tác khác với cùng S3 bucket, và cứ thế tiếp diễn. Các loại vòng lặp này có thể do nhiều AWS event source khác nhau gây ra, gồm Amazon SQS queue và DynamoDB table. Bạn có thể dùng [recursive loop detection](03-08-08-invocation-recursion.md) để nhận ra các mẫu này.

![Sơ đồ vòng lặp vô hạn giữa một Lambda function và một S3 bucket, trong đó mỗi invocation kích hoạt một event khác.](https://docs.aws.amazon.com/lambda/latest/dg/images/debugging-ops-figure-2.png)

Bạn có thể tránh các vòng lặp này bằng cách đảm bảo Lambda function ghi vào các tài nguyên khác với tài nguyên mà nó nhận event. Nếu bạn buộc phải ghi dữ liệu ngược lại tài nguyên đó, hãy đảm bảo dữ liệu mới không kích hoạt cùng event. Hoặc dùng [event filtering](03-08-04-invocation-eventfiltering.md). Ví dụ, đây là hai giải pháp đề xuất cho vòng lặp vô hạn với tài nguyên S3 và DynamoDB:

- Nếu bạn ghi ngược lại cùng S3 bucket, dùng một prefix hoặc suffix khác với event trigger.
- Nếu bạn ghi item vào cùng DynamoDB table, thêm một thuộc tính mà Lambda function nhận event có thể lọc theo. Nếu Lambda tìm thấy thuộc tính đó, nó sẽ không dẫn tới một invocation khác.

## 11. General: Service phía sau không khả dụng

**📘 Theo docs AWS**

**Vấn đề:** *Các service phía sau mà Lambda function phụ thuộc không khả dụng*

Với các Lambda function gọi ra endpoint của bên thứ ba hoặc các tài nguyên phía sau khác, hãy đảm bảo chúng xử lý được lỗi service và timeout. Các tài nguyên phía sau này có thể có thời gian phản hồi thay đổi, hoặc trở nên không khả dụng do gián đoạn dịch vụ. Tùy cách hiện thực, các lỗi phía sau này có thể xuất hiện dưới dạng Lambda timeout hoặc exception nếu response lỗi của service không được xử lý trong code function.

Bất cứ khi nào một function phụ thuộc vào một service phía sau, như một lời gọi API, hãy hiện thực logic xử lý lỗi và retry phù hợp. Với các service trọng yếu, Lambda function nên publish metric hoặc log tới CloudWatch. Ví dụ, nếu API thanh toán của bên thứ ba trở nên không khả dụng, Lambda function có thể ghi log thông tin này. Sau đó bạn có thể thiết lập CloudWatch alarm để gửi thông báo liên quan tới các lỗi này.

Vì Lambda có thể scale nhanh, các service phía sau không phải serverless có thể gặp khó khăn khi xử lý traffic tăng đột biến. Có ba cách phổ biến để xử lý:

- **Caching** – Cân nhắc cache kết quả của các giá trị do service bên thứ ba trả về nếu chúng không thay đổi thường xuyên. Bạn có thể lưu các giá trị này trong biến toàn cục của function, hoặc một service khác. Ví dụ, kết quả truy vấn danh sách sản phẩm từ một Amazon RDS instance có thể được lưu một thời gian trong function để tránh các truy vấn dư thừa.
- **Queuing** – Khi lưu hoặc cập nhật dữ liệu, thêm một Amazon SQS queue giữa Lambda function và tài nguyên. Queue lưu dữ liệu bền vững trong khi service phía sau xử lý message.
- **Proxies** – Ở những nơi thường dùng kết nối tồn tại lâu, như với Amazon RDS instance, dùng một lớp proxy để gom và tái sử dụng các kết nối đó. Với relational database, [Amazon RDS Proxy](https://github.com/aws-samples/s3-to-lambda-patterns/tree/master/docrepository) là một service được thiết kế để giúp cải thiện khả năng scale và khả năng phục hồi trong các ứng dụng dựa trên Lambda.

**💡 Giải thích thêm**

- Trong Java, luôn đặt timeout cho lời gọi ra ngoài và để nó ngắn hơn timeout của function. Với `java.net.http.HttpClient`, dùng `connectTimeout(...)` trên client và `timeout(...)` trên từng request. Mặc định cả hai đều chờ vô hạn.
- Link "Amazon RDS Proxy" của AWS trỏ nhầm tới một repository mẫu. Tài liệu đúng nằm trong Amazon RDS User Guide.

## 12. AWS SDK: Phiên bản và cập nhật

**📘 Theo docs AWS**

**Vấn đề:** *AWS SDK có sẵn trên runtime không phải phiên bản mới nhất*

**Vấn đề:** *AWS SDK có sẵn trên runtime tự động cập nhật*

Runtime cho các ngôn ngữ thông dịch có kèm một phiên bản AWS SDK. Lambda định kỳ cập nhật các runtime này để dùng phiên bản SDK mới nhất.

Để dùng một phiên bản AWS SDK mới hơn, hoặc để khóa function ở một phiên bản cụ thể, bạn có thể đóng gói thư viện cùng code function, hoặc [tạo một Lambda layer](03-16-00-chapter-layers.md). Để biết chi tiết về cách tạo deployment package có dependency, xem chủ đề sau:

- [Deploy Java Lambda Event Functions with .zip or JAR file archives](03-04-05-02-java-package.md)

**💡 Giải thích thêm**

Runtime Java **không** kèm AWS SDK, nên bạn luôn tự đóng gói và tự quyết định phiên bản. Hai vấn đề trên không xảy ra với Java, đổi lại bạn phải tự cập nhật SDK.

## 13. Java: Function xử lý event lâu hơn sau khi cập nhật từ Java 11 lên Java 17

**📘 Theo docs AWS**

**Vấn đề:** (Java) *Function xử lý event lâu hơn sau khi cập nhật từ Java 11 lên Java 17*

Tinh chỉnh compiler bằng tham số `JAVA_TOOL_OPTIONS`. Lambda runtime cho Java 17 và các phiên bản Java sau đó thay đổi các tùy chọn compiler mặc định. Thay đổi này cải thiện thời gian cold start cho các function chạy ngắn, nhưng hành vi trước đây phù hợp hơn với các function nặng về tính toán và chạy lâu. Đặt `JAVA_TOOL_OPTIONS` thành `-XX:-TieredCompilation` để quay về hành vi của Java 11. Để biết thêm về tham số `JAVA_TOOL_OPTIONS`, xem [Understanding the `JAVA_TOOL_OPTIONS` environment variable](03-04-05-06-java-customization.md).

**💡 Giải thích thêm**

JVM có hai compiler: C1 biên dịch nhanh nhưng code chạy chậm hơn, C2 biên dịch lâu nhưng code chạy nhanh hơn. Từ Java 17, Lambda mặc định dừng ở C1, trừ khi function dùng SnapStart, provisioned concurrency hoặc Lambda Managed Instances. Function ngắn thì có lợi, còn function tính toán nặng thì mất phần tối ưu của C2.

Hãy đo trước và sau khi đổi, vì cold start có thể tăng.

## 14. Kafka: Vấn đề về xử lý lỗi và cấu hình retry

**📘 Theo docs AWS**

**Vấn đề:** *Kafka event source mapping không cấu hình được cài đặt retry hoặc on-failure destination*

Cấu hình retry và on-failure destination của Kafka chỉ có cho các event source mapping bật provisioned mode. Đảm bảo bạn đã cấu hình `MinimumPollers` trong `ProvisionedPollerConfig` trước khi cố đặt cấu hình retry.

Các lỗi cấu hình thường gặp:

- **Retry vô hạn cùng bisect batch** – Bạn không thể bật `BisectBatchOnFunctionError` khi `MaximumRetryAttempts` được đặt là -1 (vô hạn). Đặt một giới hạn retry hữu hạn hoặc tắt bisect batch.
- **Đệ quy trên cùng topic** – Kafka on-failure destination topic không được trùng với bất kỳ source topic nào. Chọn một tên topic khác cho dead letter topic.
- **Định dạng đích Kafka không hợp lệ** – Dùng định dạng `kafka://<topic-name>` khi chỉ định một Kafka topic làm on-failure destination.
- **Vấn đề quyền kafka:WriteData** – Đảm bảo execution role có quyền `kafka-cluster:WriteData` cho topic đích. Các exception timeout do topic không tồn tại hoặc vấn đề throttle API ghi có thể cần tăng giới hạn của account.
