# Data Buffer và Codec (Data Buffers and Codecs)

> Nguồn: [Data Buffers and Codecs](https://docs.spring.io/spring-framework/reference/core/databuffer-codec.html) (Spring Framework 7.1.0)

Java NIO cung cấp `ByteBuffer`, nhưng nhiều thư viện xây dựng API byte buffer riêng bên trên, đặc biệt cho các thao tác mạng, nơi việc tái sử dụng buffer và/hoặc dùng direct buffer có lợi cho hiệu năng. Ví dụ Netty có cây phân cấp `ByteBuf`, Jetty dùng các byte buffer được pool kèm một callback để giải phóng, v.v. Module `spring-core` cung cấp một tập các abstraction để làm việc với nhiều API byte buffer khác nhau như sau:

* [`DataBufferFactory`](#databuffers-factory) trừu tượng hóa việc tạo data buffer.
* [`DataBuffer`](#databuffers-buffer) biểu diễn một byte buffer, có thể được [pool](#databuffers-buffer-pooled).
* [`DataBufferUtils`](#databuffers-utils) cung cấp các method tiện ích cho data buffer.
* [Codec](#codecs) giải mã (decode) hoặc mã hóa (encode) các luồng data buffer thành các object ở mức cao hơn.

<a id="databuffers-factory"></a>
## `DataBufferFactory`

`DataBufferFactory` được dùng để tạo data buffer theo một trong hai cách:

* Cấp phát một data buffer mới, tùy chọn chỉ định trước dung lượng nếu biết, cách này hiệu quả hơn dù các implementation của `DataBuffer` có thể tăng và giảm kích thước theo nhu cầu.
* Bọc một `byte[]` hoặc `java.nio.ByteBuffer` đã có, cách này bọc dữ liệu cho trước bằng một implementation `DataBuffer` và không liên quan tới việc cấp phát.

Lưu ý rằng các ứng dụng WebFlux không tạo `DataBufferFactory` trực tiếp mà truy cập nó thông qua `ServerHttpResponse`, hoặc `ClientHttpRequest` ở phía client. Kiểu của factory phụ thuộc vào client hoặc server bên dưới, ví dụ `NettyDataBufferFactory` cho Reactor Netty, `DefaultDataBufferFactory` cho các trường hợp khác.

<a id="databuffers-buffer"></a>
## `DataBuffer`

Interface `DataBuffer` cung cấp các thao tác tương tự `java.nio.ByteBuffer` nhưng cũng mang lại một vài lợi ích bổ sung, một số được lấy cảm hứng từ `ByteBuf` của Netty. Dưới đây là danh sách một phần các lợi ích:

* Đọc và ghi với các vị trí độc lập, tức là không cần gọi `flip()` để chuyển đổi giữa đọc và ghi.
* Dung lượng được mở rộng theo nhu cầu như với `java.lang.StringBuilder`.
* Buffer được pool và đếm tham chiếu (reference counting) qua [`PooledDataBuffer`](#databuffers-buffer-pooled).
* Xem một buffer dưới dạng `java.nio.ByteBuffer`, `InputStream` hoặc `OutputStream`.
* Xác định chỉ số, hoặc chỉ số cuối cùng, của một byte cho trước.

<a id="databuffers-buffer-pooled"></a>
## `PooledDataBuffer`

Như được giải thích trong Javadoc của [ByteBuffer](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/nio/ByteBuffer.html), byte buffer có thể là direct hoặc non-direct. Direct buffer có thể nằm ngoài Java heap, loại bỏ nhu cầu sao chép cho các thao tác I/O native. Điều đó khiến direct buffer đặc biệt hữu ích cho việc nhận và gửi dữ liệu qua socket, nhưng chúng cũng tốn kém hơn khi tạo và giải phóng, dẫn tới ý tưởng pool các buffer.

`PooledDataBuffer` là một phần mở rộng của `DataBuffer` giúp đếm tham chiếu, điều thiết yếu cho việc pool byte buffer. Nó hoạt động thế nào? Khi một `PooledDataBuffer` được cấp phát, số tham chiếu là 1. Các lời gọi `retain()` tăng số đếm, còn các lời gọi `release()` giảm nó. Chừng nào số đếm còn lớn hơn 0, buffer được đảm bảo không bị giải phóng. Khi số đếm giảm về 0, buffer được pool có thể được giải phóng, trong thực tế có thể nghĩa là bộ nhớ dành cho buffer được trả lại cho memory pool.

Lưu ý rằng thay vì thao tác trực tiếp trên `PooledDataBuffer`, trong hầu hết trường hợp tốt hơn nên dùng các method tiện ích trong `DataBufferUtils`, vốn chỉ áp dụng release hoặc retain cho một `DataBuffer` nếu nó là instance của `PooledDataBuffer`.

<a id="databuffers-utils"></a>
## `DataBufferUtils`

`DataBufferUtils` cung cấp một số method tiện ích để thao tác trên data buffer:

* Gộp một luồng data buffer thành một buffer duy nhất, có thể không cần sao chép (zero copy), ví dụ qua composite buffer, nếu API byte buffer bên dưới hỗ trợ.
* Chuyển `InputStream` hoặc NIO `Channel` thành `Flux<DataBuffer>`, và ngược lại, một `Publisher<DataBuffer>` thành `OutputStream` hoặc NIO `Channel`.
* Các method để release hoặc retain một `DataBuffer` nếu buffer là instance của `PooledDataBuffer`.
* Bỏ qua (skip) hoặc lấy (take) từ một luồng byte cho tới một số lượng byte cụ thể.

<a id="codecs"></a>
## Codec (Codecs)

Package `org.springframework.core.codec` cung cấp các strategy interface sau:

* `Encoder` để mã hóa `Publisher<T>` thành một luồng data buffer.
* `Decoder` để giải mã `Publisher<DataBuffer>` thành một luồng các object ở mức cao hơn.

Module `spring-core` cung cấp các implementation encoder và decoder cho `byte[]`, `ByteBuffer`, `DataBuffer`, `Resource` và `String`. Module `spring-web` bổ sung Jackson JSON, Jackson Smile, JAXB2, Protocol Buffers và các encoder, decoder khác. Xem [Codecs](https://docs.spring.io/spring-framework/reference/web/webflux/reactive-spring.html#webflux-codecs) trong phần WebFlux.

<a id="databuffers-using"></a>
## Dùng `DataBuffer` (Using `DataBuffer`)

Khi làm việc với data buffer, cần đặc biệt cẩn thận để đảm bảo buffer được giải phóng, vì chúng có thể được [pool](#databuffers-buffer-pooled). Ta sẽ dùng codec để minh họa cách điều đó hoạt động, nhưng các khái niệm áp dụng rộng hơn. Hãy xem codec phải làm gì bên trong để quản lý data buffer.

Một `Decoder` là bên cuối cùng đọc các data buffer đầu vào, trước khi tạo các object mức cao hơn, và do đó nó phải giải phóng chúng như sau:

* Nếu một `Decoder` chỉ đơn giản đọc từng buffer đầu vào và sẵn sàng giải phóng nó ngay lập tức, nó có thể làm vậy qua `DataBufferUtils.release(dataBuffer)`.
* Nếu một `Decoder` dùng các toán tử `Flux` hoặc `Mono` như `flatMap`, `reduce` và các toán tử khác prefetch và cache các phần tử dữ liệu bên trong, hoặc dùng các toán tử như `filter`, `skip` và các toán tử khác bỏ qua phần tử, thì phải thêm `doOnDiscard(DataBuffer.class, DataBufferUtils::release)` vào chuỗi kết hợp để đảm bảo các buffer đó được giải phóng trước khi bị loại bỏ, có thể cũng do kết quả của một tín hiệu lỗi hoặc hủy (cancellation).
* Nếu một `Decoder` giữ một hoặc nhiều data buffer theo bất kỳ cách nào khác, nó phải đảm bảo chúng được giải phóng khi đã đọc xong, hoặc trong trường hợp có tín hiệu lỗi hoặc hủy xảy ra trước khi các data buffer đã cache được đọc và giải phóng.

Lưu ý rằng `DataBufferUtils#join` cung cấp một cách an toàn và hiệu quả để gộp một luồng data buffer thành một data buffer duy nhất. Tương tự, `skipUntilByteCount` và `takeUntilByteCount` là các method an toàn bổ sung mà decoder có thể dùng.

Một `Encoder` cấp phát các data buffer mà bên khác phải đọc (và giải phóng). Vì vậy một `Encoder` không có nhiều việc phải làm. Tuy nhiên một `Encoder` phải cẩn thận giải phóng data buffer nếu xảy ra lỗi tuần tự hóa (serialization) trong khi điền dữ liệu vào buffer. Ví dụ:

**Java**

```java
DataBuffer buffer = factory.allocateBuffer();
boolean release = true;
try {
	// serialize and populate buffer..
	release = false;
}
finally {
	if (release) {
		DataBufferUtils.release(buffer);
	}
}
return buffer;
```

**Kotlin**

```kotlin
val buffer = factory.allocateBuffer()
var release = true
try {
	// serialize and populate buffer..
	release = false
} finally {
	if (release) {
		DataBufferUtils.release(buffer)
	}
}
return buffer
```

Bên tiêu thụ (consumer) của một `Encoder` chịu trách nhiệm giải phóng các data buffer mà nó nhận được. Trong một ứng dụng WebFlux, output của `Encoder` được dùng để ghi vào HTTP server response, hoặc vào client HTTP request, khi đó việc giải phóng data buffer là trách nhiệm của code ghi vào server response, hoặc vào client request.

Lưu ý rằng khi chạy trên Netty, có các tùy chọn debug để [xử lý sự cố rò rỉ buffer](https://github.com/netty/netty/wiki/Reference-counted-objects#troubleshooting-buffer-leaks).
