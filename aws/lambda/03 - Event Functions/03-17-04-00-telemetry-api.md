# Accessing real-time telemetry data for extensions using the Telemetry API

> Nguồn: **AWS Lambda Developer Guide — Accessing real-time telemetry data for extensions using the Telemetry API**
> <https://docs.aws.amazon.com/lambda/latest/dg/telemetry-api.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo extension dùng Telemetry API](#1-tạo-extension-dùng-telemetry-api)
2. [Đăng ký extension](#2-đăng-ký-extension)
3. [Tạo một telemetry listener](#3-tạo-một-telemetry-listener)
4. [Chỉ định protocol của đích](#4-chỉ-định-protocol-của-đích)
5. [Cấu hình việc dùng bộ nhớ và buffering](#5-cấu-hình-việc-dùng-bộ-nhớ-và-buffering)
6. [Gửi request subscribe tới Telemetry API](#6-gửi-request-subscribe-tới-telemetry-api)
7. [Các message đi vào từ Telemetry API](#7-các-message-đi-vào-từ-telemetry-api)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Telemetry API cho phép extension nhận dữ liệu telemetry trực tiếp từ Lambda. Trong lúc khởi tạo và invoke function, Lambda tự động thu thập telemetry, gồm log, platform metric và platform trace. Telemetry API cho phép extension truy cập dữ liệu telemetry này trực tiếp từ Lambda gần như theo thời gian thực.

Trong Lambda execution environment, bạn có thể cho Lambda extension subscribe các luồng telemetry. Sau khi subscribe, Lambda tự động gửi mọi dữ liệu telemetry tới extension. Khi đó bạn có thể linh hoạt xử lý, lọc và gửi dữ liệu tới đích ưa dùng, như một Amazon Simple Storage Service (Amazon S3) bucket hoặc một nhà cung cấp công cụ quan sát bên thứ ba.

Sơ đồ sau cho thấy Extensions API và Telemetry API kết nối extension với Lambda từ bên trong execution environment như thế nào. Ngoài ra, Runtime API kết nối runtime và Event Function của bạn với Lambda.

![Các Extensions, Telemetry và Runtime API kết nối tới các process trong execution environment.](https://docs.aws.amazon.com/lambda/latest/dg/images/telemetry-api-concept-diagram.png)

> **Quan trọng**
>
> Lambda Telemetry API thay thế Lambda Logs API. **Dù Logs API vẫn hoạt động đầy đủ, chúng tôi khuyến nghị từ nay chỉ dùng Telemetry API.** Bạn có thể cho extension subscribe một luồng telemetry bằng Telemetry API hoặc Logs API. Sau khi subscribe bằng một trong hai API này, mọi lần subscribe bằng API còn lại sẽ trả về lỗi.

> **Yêu cầu về phiên bản schema của Lambda Managed Instances**
>
> Lambda Managed Instances chỉ hỗ trợ schema version `2025-01-29` của Telemetry API. Khi subscribe luồng telemetry cho các function Managed Instance, bạn **phải** dùng `"schemaVersion": "2025-01-29"` trong request subscribe. Dùng các schema version trước đó khiến sự kiện bị Lambda từ chối.
>
> Schema version `2025-01-29` tương thích ngược và dùng được với cả Lambda Managed Instances và function Lambda (default). Chúng tôi khuyến nghị dùng phiên bản này cho mọi extension mới để đảm bảo tương thích giữa cả hai mô hình deploy.

Extension có thể dùng Telemetry API để subscribe ba luồng telemetry khác nhau:

- **Platform telemetry** – Log, metric và trace, mô tả các sự kiện và lỗi liên quan tới vòng đời runtime của execution environment, vòng đời extension và các function invocation.
- **Function log** – Log tùy chỉnh do code Lambda Event Function tạo ra.
- **Extension log** – Log tùy chỉnh do code Lambda extension tạo ra.

> **Lưu ý**
>
> Lambda gửi log và metric tới CloudWatch, và trace tới X-Ray (nếu bạn đã kích hoạt tracing), ngay cả khi một extension subscribe các luồng telemetry.

**Các trang con**

- [Lambda Telemetry API reference](03-17-04-01-telemetry-api-reference.md)
- [Lambda Telemetry API `Event` schema reference](03-17-04-02-telemetry-schema-reference.md)
- [Converting Lambda Telemetry API `Event` objects to OpenTelemetry Spans](03-17-04-03-telemetry-otel-spans.md)
- [Using the Lambda Logs API](03-17-04-04-runtimes-logs-api.md)

## 1. Tạo extension dùng Telemetry API

**📘 Theo docs AWS**

Lambda extension chạy như các process độc lập trong execution environment. Extension có thể tiếp tục chạy sau khi function invocation hoàn tất. Vì extension là các process riêng, bạn có thể viết chúng bằng ngôn ngữ khác với code function. Chúng tôi khuyến nghị viết extension bằng một ngôn ngữ biên dịch như Golang hoặc Rust. Như vậy, extension là một file binary độc lập có thể tương thích với mọi runtime được hỗ trợ.

Sơ đồ sau minh họa quy trình bốn bước để tạo một extension nhận và xử lý dữ liệu telemetry bằng Telemetry API.

![Đăng ký extension, tạo listener, subscribe một luồng, rồi nhận telemetry.](https://docs.aws.amazon.com/lambda/latest/dg/images/telemetry-api-creation-steps.png)

Đây là chi tiết từng bước:

1. Đăng ký extension bằng [Lambda Extensions API](03-17-03-runtimes-extensions-api.md). Bước này cho bạn một `Lambda-Extension-Identifier`, cần dùng trong các bước sau. Để biết thêm về cách đăng ký extension, xem [Đăng ký extension](#2-đăng-ký-extension).
2. Tạo một telemetry listener. Đây có thể là một HTTP hoặc TCP server cơ bản. Lambda dùng URI của telemetry listener để gửi dữ liệu telemetry tới extension. Để biết thêm thông tin, xem [Tạo một telemetry listener](#3-tạo-một-telemetry-listener).
3. Dùng Subscribe API trong Telemetry API, cho extension subscribe các luồng telemetry mong muốn. Bạn cần URI của telemetry listener cho bước này. Để biết thêm thông tin, xem [Gửi request subscribe tới Telemetry API](#6-gửi-request-subscribe-tới-telemetry-api).
4. Nhận dữ liệu telemetry từ Lambda qua telemetry listener. Bạn có thể xử lý dữ liệu này tùy ý, như gửi dữ liệu tới Amazon S3 hoặc một service quan sát bên ngoài.

> **Lưu ý**
>
> Execution environment của một Event Function có thể khởi động và dừng nhiều lần như một phần của [vòng đời](03-17-03-runtimes-extensions-api.md). Nhìn chung, code extension chạy trong các Event Function invocation, và cả tối đa 2 giây trong giai đoạn tắt. Chúng tôi khuyến nghị gom telemetry thành batch khi nó tới listener. Sau đó, dùng các sự kiện vòng đời `Invoke` và `Shutdown` để gửi từng batch tới đích mong muốn.

## 2. Đăng ký extension

**📘 Theo docs AWS**

Trước khi subscribe được dữ liệu telemetry, bạn phải đăng ký Lambda extension. Việc đăng ký diễn ra trong [giai đoạn khởi tạo extension](03-17-03-runtimes-extensions-api.md). Ví dụ sau cho thấy một HTTP request đăng ký extension.

```
POST http://${AWS_LAMBDA_RUNTIME_API}/2020-01-01/extension/register
 Lambda-Extension-Name: lambda_extension_name
{
    'events': [ 'INVOKE', 'SHUTDOWN']
}
```

Nếu request thành công, subscriber nhận một response thành công HTTP 200. Response header chứa `Lambda-Extension-Identifier`. Response body chứa các thuộc tính khác của function.

```
HTTP/1.1 200 OK
Lambda-Extension-Identifier: a1b2c3d4-5678-90ab-cdef-EXAMPLE11111
{
    "functionName": "lambda_function",
    "functionVersion": "$LATEST",
    "handler": "lambda_handler",
    "accountId": "123456789012"
}
```

Để biết thêm thông tin, xem [Extensions API reference](03-17-03-runtimes-extensions-api.md).

## 3. Tạo một telemetry listener

**📘 Theo docs AWS**

Lambda extension phải có một listener xử lý các request đi vào từ Telemetry API. Code sau cho thấy một hiện thực telemetry listener mẫu bằng Golang:

```
// Starts the server in a goroutine where the log events will be sent
func (s *TelemetryApiListener) Start() (string, error) {
	address := listenOnAddress()
	l.Info("[listener:Start] Starting on address", address)
	s.httpServer = &http.Server{Addr: address}
	http.HandleFunc("/", s.http_handler)
	go func() {
		err := s.httpServer.ListenAndServe()
		if err != http.ErrServerClosed {
			l.Error("[listener:goroutine] Unexpected stop on Http Server:", err)
			s.Shutdown()
		} else {
			l.Info("[listener:goroutine] Http Server closed:", err)
		}
	}()
	return fmt.Sprintf("http://%s/", address), nil
}

// http_handler handles the requests coming from the Telemetry API.
// Everytime Telemetry API sends log events, this function will read them from the response body
// and put into a synchronous queue to be dispatched later.
// Logging or printing besides the error cases below is not recommended if you have subscribed to
// receive extension logs. Otherwise, logging here will cause Telemetry API to send new logs for
// the printed lines which may create an infinite loop.
func (s *TelemetryApiListener) http_handler(w http.ResponseWriter, r *http.Request) {
	body, err := ioutil.ReadAll(r.Body)
	if err != nil {
		l.Error("[listener:http_handler] Error reading body:", err)
		return
	}

	// Parse and put the log messages into the queue
	var slice []interface{}
	_ = json.Unmarshal(body, &slice)

	for _, el := range slice {
		s.LogEventsQueue.Put(el)
	}

	l.Info("[listener:http_handler] logEvents received:", len(slice), " LogEventsQueue length:", s.LogEventsQueue.Len())
	slice = nil
}
```

**💡 Giải thích thêm**

AWS chỉ có ví dụ Go. Dưới đây là một extension Java đầy đủ, chỉ dùng JDK 21, gồm cả bốn bước: đăng ký, mở listener, subscribe, rồi nhận và gửi telemetry.

```java
package example;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class TelemetryExtension {

    // Must match the file name in /opt/extensions
    private static final String NAME = "telemetry-extension";
    private static final String API = "http://" + System.getenv("AWS_LAMBDA_RUNTIME_API");
    private static final HttpClient HTTP =
            HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
    private static final Queue<String> BATCHES = new ConcurrentLinkedQueue<>();

    public static void main(String[] args) throws Exception {
        String id = register();
        HttpServer listener = startListener(); // before subscribing
        subscribe(id);

        boolean running = true;
        while (running) {
            String event = nextEvent(id); // blocks until INVOKE or SHUTDOWN
            running = !event.contains("SHUTDOWN");
            if (!running) {
                listener.stop(1);
            }
            flush();
        }
    }

    private static String register() throws Exception {
        HttpResponse<String> response = send(HttpRequest.newBuilder()
                .uri(URI.create(API + "/2020-01-01/extension/register"))
                .header("Lambda-Extension-Name", NAME)
                .POST(BodyPublishers.ofString("{\"events\": [\"INVOKE\", \"SHUTDOWN\"]}")));
        return response.headers().firstValue("Lambda-Extension-Identifier").orElseThrow();
    }

    private static HttpServer startListener() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", exchange -> {
            BATCHES.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
        });
        server.start();
        return server;
    }

    private static void subscribe(String id) throws Exception {
        String body = """
                {
                  "schemaVersion": "2025-01-29",
                  "types": ["platform", "function"],
                  "buffering": {"maxItems": 1000, "maxBytes": 262144, "timeoutMs": 100},
                  "destination": {"protocol": "HTTP", "URI": "http://sandbox.localdomain:8080"}
                }
                """;
        send(HttpRequest.newBuilder()
                .uri(URI.create(API + "/2022-07-01/telemetry"))
                .header("Lambda-Extension-Identifier", id)
                .header("Content-Type", "application/json")
                .PUT(BodyPublishers.ofString(body)));
    }

    private static String nextEvent(String id) throws Exception {
        return send(HttpRequest.newBuilder() // no timeout on purpose
                .uri(URI.create(API + "/2020-01-01/extension/event/next"))
                .header("Lambda-Extension-Identifier", id)
                .GET()).body();
    }

    private static void flush() {
        String batch;
        while ((batch = BATCHES.poll()) != null) {
            System.out.println("Send to your backend: " + batch);
        }
    }

    private static HttpResponse<String> send(HttpRequest.Builder request) throws Exception {
        HttpResponse<String> response = HTTP.send(request.build(), BodyHandlers.ofString());
        if (response.statusCode() >= 300) {
            throw new IllegalStateException("Extension API error " + response.statusCode() + ": " + response.body());
        }
        return response;
    }
}
```

Những điểm cần nhớ:

- **Mở listener trước khi subscribe**, để không mất những log đầu tiên.
- **Không đặt timeout cho `Next`**, vì extension có thể bị đóng băng rất lâu giữa hai invocation.
- **Không subscribe loại `extension`** trong ví dụ này. Extension tự ghi log ra màn hình, nên nếu nhận lại chính log đó sẽ thành vòng lặp vô hạn.
- Thay phần `System.out.println` trong `flush()` bằng lời gọi tới hệ thống log của bạn.
- Kiểm tra `event.contains("SHUTDOWN")` chỉ để ví dụ ngắn gọn. Trong thực tế nên parse JSON và đọc field `eventType`.

Để chạy trên Lambda, file trong `/opt/extensions/` phải tên là `telemetry-extension` và có quyền thực thi, thường là một shell script gọi `java`.

## 4. Chỉ định protocol của đích

**📘 Theo docs AWS**

Khi subscribe để nhận telemetry bằng Telemetry API, bạn có thể chỉ định protocol của đích cùng với URI của đích:

```
{
    "destination": {
        "protocol": "HTTP",
        "URI": "http://sandbox.localdomain:8080"
    }
}
```

Lambda chấp nhận hai protocol để nhận telemetry:

- **HTTP (khuyến nghị)** – Lambda gửi telemetry tới một HTTP endpoint local (`http://sandbox.localdomain:${PORT}/${PATH}`) dưới dạng một mảng bản ghi ở định dạng JSON. Tham số `$PATH` là tùy chọn. Lambda chỉ hỗ trợ HTTP, không hỗ trợ HTTPS. Lambda gửi telemetry qua các request POST.
- **TCP** – Lambda gửi telemetry tới một cổng TCP theo [định dạng Newline delimited JSON (NDJSON)](https://github.com/ndjson/ndjson-spec).

> **Lưu ý**
>
> Chúng tôi đặc biệt khuyến nghị dùng HTTP thay vì TCP. Với TCP, nền tảng Lambda không thể xác nhận khi nào nó gửi telemetry tới tầng ứng dụng. Do đó, nếu extension bị crash, bạn có thể mất telemetry. HTTP không có hạn chế này.

Trước khi subscribe để nhận telemetry, hãy thiết lập HTTP listener local hoặc cổng TCP. Trong lúc thiết lập, lưu ý những điều sau:

- Lambda chỉ gửi telemetry tới các đích nằm bên trong execution environment.
- Lambda retry việc gửi telemetry (có backoff) khi không có listener, hoặc nếu request POST gặp lỗi. Nếu telemetry listener bị crash, nó tiếp tục nhận telemetry sau khi Lambda khởi động lại execution environment.
- Lambda dành riêng cổng 9001. Không có hạn chế hay khuyến nghị nào khác về số cổng.

## 5. Cấu hình việc dùng bộ nhớ và buffering

**📘 Theo docs AWS**

Mức dùng bộ nhớ trong execution environment tăng tuyến tính theo số subscriber. Các subscription tiêu thụ bộ nhớ vì mỗi subscription mở một vùng đệm mới để lưu dữ liệu telemetry. Bộ nhớ vùng đệm được tính vào mức tiêu thụ bộ nhớ chung của execution environment.

Khi subscribe để nhận telemetry qua Telemetry API, bạn có thể chọn buffer dữ liệu telemetry và gửi nó tới subscriber theo batch. Để tối ưu mức dùng bộ nhớ, bạn có thể chỉ định cấu hình buffering:

```
{
    "buffering": {
        "maxBytes": 256*1024,
        "maxItems": 1000,
        "timeoutMs": 100
    }
}
```

| Tham số | Mô tả | Mặc định và giới hạn |
| --- | --- | --- |
| `maxBytes` | Dung lượng telemetry tối đa (tính bằng byte) được buffer trong bộ nhớ. | Mặc định: 262.144<br />Tối thiểu: 262.144<br />Tối đa: 1.048.576 |
| `maxItems` | Số sự kiện tối đa được buffer trong bộ nhớ. | Mặc định: 10.000<br />Tối thiểu: 1.000<br />Tối đa: 10.000 |
| `timeoutMs` | Thời gian tối đa (tính bằng mili giây) để buffer một batch. | Mặc định: 1.000<br />Tối thiểu: 25<br />Tối đa: 30.000 |

Khi thiết lập buffering, hãy ghi nhớ các điểm sau:

- Nếu bất kỳ luồng đầu vào nào bị đóng, Lambda flush log. Ví dụ, điều này có thể xảy ra nếu runtime bị crash.
- Mỗi subscriber có thể tùy chỉnh cấu hình buffering trong request subscribe của mình.
- Khi xác định kích thước vùng đệm để đọc dữ liệu, hãy dự tính nhận các payload lớn tới `2 * maxBytes + metadataBytes`, trong đó `maxBytes` là một phần của thiết lập buffering. Để ước lượng `metadataBytes`, xem metadata sau. Lambda gắn metadata tương tự thế này vào mỗi bản ghi:

```
{
   "time": "2022-08-20T12:31:32.123Z",
   "type": "function",
   "record": "Hello World"
}
```

- Nếu subscriber không xử lý kịp telemetry đi vào, hoặc nếu code Event Function tạo lượng log rất lớn, Lambda có thể bỏ bớt bản ghi để giữ mức dùng bộ nhớ trong giới hạn. Khi điều này xảy ra, Lambda gửi một sự kiện `platform.logsDropped`.

**💡 Giải thích thêm**

- `256*1024` trong ví dụ không phải JSON hợp lệ. Hãy viết thẳng số `262144`.
- Lambda gửi batch khi chạm **một trong ba** ngưỡng: đủ byte, đủ số sự kiện, hoặc hết thời gian.

## 6. Gửi request subscribe tới Telemetry API

**📘 Theo docs AWS**

Lambda extension có thể subscribe để nhận dữ liệu telemetry bằng cách gửi một request subscribe tới Telemetry API. Request subscribe nên chứa thông tin về các loại sự kiện mà bạn muốn extension subscribe. Ngoài ra, request có thể chứa [thông tin đích gửi](#4-chỉ-định-protocol-của-đích) và [cấu hình buffering](#5-cấu-hình-việc-dùng-bộ-nhớ-và-buffering).

Trước khi gửi request subscribe, bạn phải có một extension ID (`Lambda-Extension-Identifier`). Khi bạn [đăng ký extension với Extensions API](#2-đăng-ký-extension), bạn nhận được extension ID từ API response.

Việc subscribe diễn ra trong [giai đoạn khởi tạo extension](03-17-03-runtimes-extensions-api.md). Ví dụ sau cho thấy một HTTP request subscribe cả ba luồng telemetry: platform telemetry, function log và extension log.

```
PUT http://${AWS_LAMBDA_RUNTIME_API}/2022-07-01/telemetry HTTP/1.1
{
   "schemaVersion": "2025-01-29",
   "types": [
        "platform",
        "function",
        "extension"
   ],
   "buffering": {
        "maxItems": 1000,
        "maxBytes": 256*1024,
        "timeoutMs": 100
   },
   "destination": {
        "protocol": "HTTP",
        "URI": "http://sandbox.localdomain:8080"
   }
}
```

Nếu request thành công, subscriber nhận một response thành công HTTP 200.

```
HTTP/1.1 200 OK
"OK"
```

## 7. Các message đi vào từ Telemetry API

**📘 Theo docs AWS**

Sau khi subscribe bằng Telemetry API, extension tự động bắt đầu nhận telemetry từ Lambda qua các request POST. Mỗi request body của POST chứa một mảng các đối tượng `Event`. Mỗi `Event` có schema sau:

```
{
   time: String,
   type: String,
   record: Object
}
```

- Thuộc tính `time` cho biết khi nào nền tảng Lambda tạo ra sự kiện. Điều này khác với thời điểm sự kiện thực sự xảy ra. Giá trị string của `time` là một timestamp theo định dạng ISO 8601.
- Thuộc tính `type` định nghĩa loại sự kiện. Bảng sau mô tả mọi giá trị có thể có.
- Thuộc tính `record` định nghĩa một đối tượng JSON chứa dữ liệu telemetry. Schema của đối tượng JSON này phụ thuộc vào `type`.

> **Thứ tự sự kiện khi có các invocation đồng thời**
>
> Với [Lambda Managed Instances](03-15-00-lambda-managed-instances.md), nhiều function invocation có thể thực thi đồng thời trong cùng một execution environment. Trong trường hợp này, thứ tự của các sự kiện `platform.start` và `platform.report` không được đảm bảo giữa các invocation đồng thời khác nhau. Extension phải xử lý được sự kiện từ nhiều invocation chạy song song và không nên giả định thứ tự tuần tự.
>
> Để gán đúng sự kiện cho từng invocation, extension nên dùng field `requestId` có trong các platform event này. Mỗi invocation có một request ID duy nhất, giữ nguyên trên mọi sự kiện của invocation đó, cho phép extension liên hệ đúng các sự kiện ngay cả khi chúng tới không theo thứ tự.

Bảng sau tóm tắt mọi loại đối tượng `Event`, và link tới [Telemetry API `Event` schema reference](03-17-04-02-telemetry-schema-reference.md) cho từng loại sự kiện.

| Nhóm | Loại sự kiện | Mô tả | Schema của event record |
| --- | --- | --- | --- |
| Platform event | `platform.initStart` | Việc khởi tạo function bắt đầu. | Schema [`platform.initStart`](03-17-04-02-telemetry-schema-reference.md) |
| Platform event | `platform.initRuntimeDone` | Việc khởi tạo function hoàn tất. | Schema [`platform.initRuntimeDone`](03-17-04-02-telemetry-schema-reference.md) |
| Platform event | `platform.initReport` | Báo cáo về việc khởi tạo function. | Schema [`platform.initReport`](03-17-04-02-telemetry-schema-reference.md) |
| Platform event | `platform.start` | Function invocation bắt đầu. | Schema [`platform.start`](03-17-04-02-telemetry-schema-reference.md) |
| Platform event | `platform.runtimeDone` | Runtime xử lý xong một event, thành công hoặc thất bại. | Schema [`platform.runtimeDone`](03-17-04-02-telemetry-schema-reference.md) |
| Platform event | `platform.report` | Báo cáo về function invocation. | Schema [`platform.report`](03-17-04-02-telemetry-schema-reference.md) |
| Platform event | `platform.restoreStart` | Việc khôi phục runtime bắt đầu. | Schema [`platform.restoreStart`](03-17-04-02-telemetry-schema-reference.md) |
| Platform event | `platform.restoreRuntimeDone` | Việc khôi phục runtime hoàn tất. | Schema [`platform.restoreRuntimeDone`](03-17-04-02-telemetry-schema-reference.md) |
| Platform event | `platform.restoreReport` | Báo cáo về việc khôi phục runtime. | Schema [`platform.restoreReport`](03-17-04-02-telemetry-schema-reference.md) |
| Platform event | `platform.telemetrySubscription` | Extension đã subscribe Telemetry API. | Schema [`platform.telemetrySubscription`](03-17-04-02-telemetry-schema-reference.md) |
| Platform event | `platform.logsDropped` | Lambda đã bỏ bớt log entry. | Schema [`platform.logsDropped`](03-17-04-02-telemetry-schema-reference.md) |
| Function log | `function` | Một dòng log từ code function. | Schema [`function`](03-17-04-02-telemetry-schema-reference.md) |
| Extension log | `extension` | Một dòng log từ code extension. | Schema [`extension`](03-17-04-02-telemetry-schema-reference.md) |
