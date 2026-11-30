# Mô hình bảo mật của Kafka Connect (Kafka Connect Security Model)

> Mở rộng mô hình bảo mật của Apache Kafka cho Kafka Connect: REST API, xác thực, phân quyền, mã hóa, bí mật trong cấu hình, plugin và những trường hợp không phải lỗ hổng.
>
> Nguồn: <https://kafka.apache.org/44/security/security-model-connect/> (Apache Kafka 4.4, Apache License 2.0)

Trang này mở rộng [mô hình bảo mật của Apache Kafka](08-security-model.md) cho Kafka Connect. Một worker xác thực với Kafka cluster qua một listener `SASL_SSL`/`SSL` đã cấu hình, giống hệt mọi client khác, nên mọi điều mô hình cốt lõi nói về xác thực, phân quyền và mã hóa đường truyền tới broker đều áp dụng nguyên vẹn. Phần sau chỉ đề cập những gì Connect bổ sung thêm — chủ yếu là control plane riêng của nó, REST API, và thực tế rằng nó chạy code do người dùng cung cấp.

## Những điều bạn cần biết (Things You Need To Know)

- **Connect kế thừa mô hình bảo mật client của broker.** Việc xác thực tới broker, phân quyền phía broker và mã hóa đường truyền hoàn toàn như mô tả trong [mô hình bảo mật cốt lõi](08-security-model.md). Trang này chỉ mô tả những gì Connect xếp thêm lên trên.
- **REST API mặc định không có xác thực.** Với cấu hình mặc định, bất kỳ ai truy cập được port REST đều có thể tạo, cấu hình lại, dừng hoặc xóa bất kỳ connector nào. Vì connector và plugin chạy code tùy ý, quyền truy cập REST cho phép bên gọi chạy bất cứ thứ gì mà các plugin được cài trên worker cho phép.
- **Plugin của Connect chạy code tùy ý.** Connector, converter, transformation, predicate và REST extension được nạp từ `plugin.path` thực thi trong JVM của worker với quyền hạn của nó. Chỉ cài các plugin bạn tin tưởng.
- **REST API là một control plane dùng chung, không có cô lập theo từng connector.** Không có khái niệm sở hữu connector: bất kỳ bên gọi nào được phép vào API đều có thể thao tác trên mọi connector và đọc cấu hình của nó.
- **Một worker xác thực với Kafka dưới một principal duy nhất.** Mặc định, mọi connector trên một worker dùng chung danh tính và ACL của principal đó; Connect không cấp cho mỗi connector một danh tính Kafka riêng. Một connector có thể ghi đè cấu hình của các client nội bộ — bao gồm cả credential — trừ khi `connector.client.config.override.policy` hạn chế điều đó (xem mục Phân quyền bên dưới).
- **Ở chế độ distributed, Connect lưu trạng thái của nó trong các Kafka topic.** Cấu hình connector (bao gồm mọi bí mật được nhúng trực tiếp), source offset và trạng thái nằm trong `config.storage.topic`, `offset.storage.topic` và `status.storage.topic`; hãy bảo vệ chúng bằng ACL như với mọi topic nhạy cảm. Ở chế độ standalone, offset được lưu trong một file cục bộ (`offset.storage.file.filename`), nên việc bảo vệ nó là trách nhiệm của hệ thống file trên host.

## REST API và ranh giới mạng (The REST API and the Network Boundary)

REST API được cấu hình bằng thuộc tính `listeners` (ví dụ `http://host:port` hoặc `https://host:port`); nếu không đặt, mặc định là `http` trên port 8083. Ở chế độ distributed, REST API *đồng thời* là kênh truyền giữa các worker — một request mà follower nhận được sẽ được chuyển tiếp tới leader — nên nó vừa là interface quản lý hướng người dùng, vừa là kênh điều khiển nội bộ. `rest.advertised.host.name`, `rest.advertised.port` và `rest.advertised.listener` điều khiển URL mà các worker khác dùng để truy cập một node.

Người vận hành nên:

1. Không bao giờ mở REST API ra các mạng hoặc người dùng không tin cậy; gắn nó vào một mạng quản trị hoặc đặt một reverse proxy phía trước.
2. Dùng `admin.listeners` để tách các endpoint admin khỏi các listener thông thường, hoặc đặt nó thành rỗng để tắt chúng ở những nơi không cần. Nếu `admin.listeners` không được đặt, các endpoint `/admin` được gắn vào các listener mặc định.
3. Ưu tiên listener `https` để cả lưu lượng của người dùng lẫn việc chuyển tiếp giữa các worker đều được mã hóa.

## Xác thực (Authentication)

Mặc định Connect không bật xác thực nào trên REST API. Có hai cách phổ biến để bổ sung:

- **Reverse proxy.** Thực hiện xác thực (mTLS, OIDC, basic auth, v.v.) tại một proxy đặt trước các worker và chỉ cho phép proxy truy cập port REST.
- **REST extension.** Đăng ký một extension xác thực qua `rest.extension.classes`. `BasicAuthSecurityRestExtension` có sẵn thực hiện xác thực HTTP basic dựa trên JAAS với một `LoginModule` được cấu hình. `PropertyFileLoginModule` dùng làm mẫu tham khảo **không** dành cho production, vì nó lưu credential dạng rõ; các triển khai production nên cấu hình một `LoginModule` xác thực với một kho credential thật.

Xác thực REST chỉ xác định *ai đang gọi*; tự nó không phân quyền cho bên gọi đó theo từng connector (xem mục Phân quyền bên dưới). Ngoài ra, việc worker xác thực *tới Kafka broker* dùng các cấu hình client `ssl.*`/`sasl.*` chuẩn được mô tả trong [mô hình cốt lõi](08-security-model.md).

## Phân quyền (Authorization)

Đây là phần yếu nhất trong tư thế bảo mật của Connect, và người vận hành phải lên kế hoạch xoay quanh nó:

- **Không có phân quyền theo từng connector trên REST API.** Một khi bên gọi được phép vào REST API, nó có thể thao tác trên *bất kỳ* connector nào — đọc cấu hình của connector khác, dừng hoặc xóa nó. Các extension xác thực kiểm soát quyền truy cập vào API như một tổng thể, không phải vào từng connector riêng lẻ.
- **Ghi đè cấu hình client được bật mặc định.** `connector.client.config.override.policy` mặc định là `All`, nên cấu hình của một connector có thể ghi đè các thiết lập Kafka client nội bộ của worker. Kể từ 4.2.0, khuyến nghị đặt giá trị này thành `Allowlist` (sẽ trở thành mặc định trong 5.0) và chỉ cho phép những khóa bạn thực sự cần. Các override nạp lớp — như `sasl.jaas.config` và `sasl.login.class` — theo thiết kế là một đường thực thi code, vì vậy chỉ cho phép chúng khi chỉ người dùng đáng tin cậy mới truy cập được REST API.
- **Một principal cho mọi connector.** Vì worker xác thực với Kafka dưới một principal duy nhất, ACL không thể phân biệt connector này với connector khác. Hãy chia ACL của principal đó theo tiền tố topic cho từng connector và chỉ cấp cho nó những quyền mà các connector của nó cần.

Hệ quả thực tế là bạn không thể cấp quyền truy cập Connect REST API cho bất kỳ ai mà bạn không tin tưởng như một quản trị viên cluster, và nếu nhiều người dùng hoặc nhóm không tin tưởng lẫn nhau cần dùng Connect, bạn nên cho mỗi bên một Connect cluster riêng thay vì dùng chung một cluster.

## Mã hóa trên đường truyền (Encryption in Transit)

Hai kênh độc lập cần TLS:

- **Worker tới Kafka.** Được cấu hình bằng các thuộc tính client `ssl.*` chuẩn, giống hệt trong [mô hình cốt lõi](08-security-model.md).
- **REST API (và giữa các worker).** Bật một listener `https`. Mặc định REST server dùng lại các thiết lập `ssl.*` của worker; để cấu hình REST endpoint độc lập với Kafka client, dùng các thuộc tính có tiền tố `listeners.https.*` (khi dùng tiền tố này, các thiết lập `ssl.*` không có tiền tố sẽ bị bỏ qua đối với REST server). Các thiết lập này cũng bảo mật việc chuyển tiếp giữa các worker ở chế độ distributed.

## Bí mật trong cấu hình (Secrets in Configuration)

Cấu hình connector thường chứa credential cho các hệ thống bên ngoài. Như trong [mô hình cốt lõi](08-security-model.md), hãy tham chiếu chúng gián tiếp qua một `ConfigProvider` thay vì nhúng trực tiếp, và đặt `allowed.paths` trên các provider dựa trên file để giới hạn những thư mục chúng được đọc. Hai lưu ý riêng cho Connect:

- **Config provider được phân giải thông qua REST API dùng chung.** Một bên gọi đoán được hoặc liệt kê được alias của một provider có thể phân giải ra toàn bộ giá trị của nó, nên một provider chỉ được cô lập ở mức tương đương REST API đứng trước nó.
- **Những gì nằm trong config topic phụ thuộc vào cách cung cấp bí mật.** Một bí mật đặt trực tiếp trong cấu hình connector được ghi vào `config.storage.topic` như một Kafka record thông thường, và do đó chỉ được bảo vệ ở mức ACL của topic đó và cách broker xử lý dữ liệu lưu trữ. Một tham chiếu `ConfigProvider` giữ bản thân bí mật ngoài topic — chỉ chuỗi template (`${alias:fields}`) được lưu, không phải giá trị đã phân giải. Tuy nhiên lưu ý rằng điều này không che giấu bí mật khỏi các bên gọi REST API: bất kỳ ai biết một chuỗi template hợp lệ thường có thể lấy được giá trị đã phân giải thông qua REST API.

## Plugin

Connect nạp connector, converter, single-message transform, predicate, `ConfigProvider` và REST extension từ `plugin.path`. Tất cả chúng chạy trong JVM của worker với đầy đủ quyền hạn của nó, nên cài một plugin tương đương với việc cho nó quyền thực thi code tùy ý trên worker. Chỉ cài plugin từ những nguồn bạn tin tưởng, và coi khả năng tác động tới việc nạp plugin nào — hoặc đặt các cấu hình connector có nạp lớp — là quyền truy cập cấp quản trị viên.

## Những trường hợp đã biết không phải lỗ hổng (Known Non-Findings)

Phù hợp với [cách phân loại của mô hình cốt lõi](08-security-model.md), những điều sau đây là hệ quả từ thiết kế của Connect và, tự bản thân chúng, không phải là lỗ hổng bảo mật:

- **Connector dạng file cấp quyền truy cập đĩa.** Thêm các file connector vào một worker thực chất cấp quyền đọc/ghi đĩa cục bộ của worker. Đây là chức năng dự kiến của connector, không phải lỗi.
- **Điểm yếu chỉ liên quan đến đĩa cục bộ trong các config provider dựa trên file.** Các vấn đề đòi hỏi kẻ tấn công đã có sẵn quyền truy cập đĩa cục bộ trên một Connect worker — ví dụ khả năng tạo file hoặc symlink tùy ý — không phải là vấn đề bảo mật, vì quyền truy cập như vậy nằm ngoài ranh giới tin cậy của Connect. Độ chắc chắn của việc kiểm tra đường dẫn trong các provider này vẫn có thể được gia cố độc lập.
- **`PropertyFileLoginModule` lưu credential dạng rõ.** `PropertyFileLoginModule` mẫu đi kèm basic auth extension được ghi rõ là chỉ dùng cho kiểm thử; các triển khai production được kỳ vọng cung cấp một `LoginModule` thật. Do đó việc nó lưu dạng rõ là hành vi được kỳ vọng chứ không phải lỗi.

---

Trang trước: [Mô hình bảo mật](08-security-model.md) · Trang tiếp theo: [Mô hình bảo mật của Kafka Streams](10-security-model-streams.md)
