# Mô hình bảo mật (Security Model)

> Các giả định tin cậy, ranh giới mạng, xác thực, phân quyền, mã hóa, kiểm toán và phạm vi báo cáo lỗ hổng trong mô hình bảo mật của Apache Kafka.
>
> Nguồn: <https://kafka.apache.org/44/security/security-model/> (Apache Kafka 4.4, Apache License 2.0)

## Những điều bạn cần biết (Things You Need To Know)

- **Bảo mật mặc định bị tắt.** Một Apache Kafka cluster vừa cài đặt chấp nhận các kết nối `PLAINTEXT` không xác thực trên mọi listener và không áp dụng phân quyền nào. Điều này chỉ phù hợp với các môi trường kiểm thử khép kín. Các triển khai production **bắt buộc** phải cấu hình tường minh xác thực (authentication), phân quyền (authorization) và mã hóa đường truyền trước khi được mở ra bất kỳ mạng không tin cậy nào.
- **Apache Kafka giả định người vận hành là đáng tin cậy.** Bất kỳ ai có quyền truy cập shell vào broker, controller, hoặc các ổ đĩa bên dưới đều có thể đọc mọi topic, giả mạo bất kỳ principal nào và viết lại ACL. Mô hình bảo mật bảo vệ message trên đường truyền và phân xử quyền truy cập của client — nó không bảo vệ broker khỏi chính người quản trị của chúng.
- **Apache Kafka giả định tập broker là đáng tin cậy.** Broker và KRaft controller trao đổi record, trạng thái replication và metadata qua các listener inter-broker và controller. Bất kỳ host nào xác thực được trên các listener đó thực chất đều nằm trong ranh giới tin cậy (trust boundary) của cluster.
- **Apache Kafka tin tưởng JVM và classpath của nó.** Các JAR trên classpath của một tiến trình chạy với đầy đủ quyền hạn của tiến trình đó. Đặt code lên classpath — hoặc cấu hình một thành phần để nạp nó — tương đương với việc tin tưởng code đó; mô hình giả định không có JAR độc hại nào.
- **Các interface dạng plugin đồng nghĩa với quyền thực thi code.** Mọi thành phần của Apache Kafka đều cung cấp các interface dạng plugin (authorizer, (de)serializer, connector, transform, config provider, và tương tự), được nạp theo tên lớp và chạy với quyền hạn của tiến trình chủ. Cấu hình một plugin tương đương với việc chạy code của nó, vì vậy chỉ cài đặt và sử dụng những plugin mà bạn hoàn toàn tin tưởng.
- **Data plane và control plane có mức độ phơi nhiễm khác nhau.** Lưu lượng producer/consumer (data plane — mặt phẳng dữ liệu), Admin API và JMX mỗi thứ có câu chuyện xác thực và phân quyền riêng. Người vận hành phải cấu hình chúng độc lập — bảo mật cái này không bảo mật được các cái khác.
- **Apache Kafka không mã hóa dữ liệu lưu trữ (data at rest).** Log segment, file index và snapshot được ghi dưới dạng byte thô. Tính bảo mật của dữ liệu lưu trữ là trách nhiệm của hệ thống file, thiết bị khối (block device) bên dưới, hoặc của việc mã hóa ở mức message do producer thực hiện.
- **Báo cáo lỗ hổng.** Các vấn đề bảo mật nghi ngờ nên được báo cáo riêng tư tới `security@kafka.apache.org` theo [quy trình bảo mật của ASF](https://www.apache.org/security/). Không tạo ticket JIRA công khai, issue GitHub, hay bài đăng trên mailing list cho các lỗ hổng chưa được vá.

## Listener và ranh giới mạng (Listeners and the Network Boundary)

Apache Kafka broker mở một hoặc nhiều **listener**, mỗi listener có cấu hình bảo mật độc lập được chọn qua `listener.security.protocol.map`. Bốn giao thức là:

| Giao thức        | Xác thực                    | Mã hóa     |
|------------------|-----------------------------|------------|
| `PLAINTEXT`      | Không                       | Không      |
| `SSL`            | mTLS tùy chọn               | TLS        |
| `SASL_PLAINTEXT` | SASL                        | Không      |
| `SASL_SSL`       | SASL (+ mTLS tùy chọn)      | TLS        |

`inter.broker.listener.name` và `controller.listener.names` chọn listener nào mang lưu lượng replication và lưu lượng KRaft tương ứng. Một mẫu phổ biến là đặt chúng trên một listener nội bộ chuyên dụng (`SASL_SSL` hoặc `SSL`) được tường lửa ngăn cách khỏi client, để việc một listener hướng client bị xâm phạm không thể dùng để mạo danh broker.

Người vận hành nên:

1. Chỉ gắn (bind) các listener bên ngoài vào những interface mà client dự kiến có thể truy cập.
2. Coi `advertised.listeners` là một phần của cấu hình bảo mật — client kết nối tới bất cứ địa chỉ nào broker quảng bá (advertise) sau lần fetch metadata đầu tiên.
3. Không bao giờ mở controller listener ra mạng của client.

## Xác thực (Authentication)

Apache Kafka hỗ trợ hai cơ chế xác thực bổ trợ cho nhau; có thể dùng một trong hai, và có thể kết hợp cả hai trên một listener `SASL_SSL`.

### Xác thực client bằng TLS (TLS Client Authentication — mTLS)

Khi `ssl.client.auth` là `required` trên một listener TLS, certificate X.509 của client được xác minh dựa trên truststore của broker. Principal đã xác thực được suy ra từ distinguished name của certificate thông qua `ssl.principal.mapping.rules` (hoặc một `KafkaPrincipalBuilder` tùy chỉnh).

mTLS (mutual TLS — TLS hai chiều) là cơ chế được khuyến nghị cho lưu lượng broker-broker và controller-broker, vì nó không cần tài liệu mật khẩu dùng chung và được xoay vòng cùng phần còn lại của PKI.

### SASL

Apache Kafka đi kèm năm cơ chế SASL, được bật theo từng listener qua `sasl.enabled.mechanisms`:

- **`GSSAPI`** — Kerberos. Được khuyến nghị cho các môi trường đã vận hành sẵn một KDC; principal và credential được quản lý bên ngoài.
- **`SCRAM-SHA-256` / `SCRAM-SHA-512`** — Challenge/response có salt, với credential được lưu trong metadata của cluster. Credential được quản lý bằng `kafka-configs.sh --alter --add-config 'SCRAM-SHA-512=...'`.
- **`OAUTHBEARER`** — Bearer token OAuth 2.0, phù hợp để tích hợp với một identity provider. Hiện thực mặc định không bảo mật chỉ dành cho kiểm thử; các triển khai production phải cấu hình JWKS endpoint và validator.
- **`PLAIN`** — Username/password được gửi dạng rõ (cleartext) qua kênh SASL. Chỉ chấp nhận được bên trong listener `SASL_SSL`; không bao giờ dùng nó với `SASL_PLAINTEXT`.

#### Delegation Token

Sau khi client đã xác thực qua SASL hoặc mTLS, nó có thể yêu cầu một **delegation token** ngắn hạn, sau đó được dùng như một credential `SCRAM-SHA-256` cho các kết nối tiếp theo. Delegation token dành cho các framework phân tán (Spark, Flink, Connect worker) cần phân tán ra nhiều task mà không phải phân phối credential gốc. Token kế thừa principal và ACL của người yêu cầu, hết hạn theo lịch cố định (`delegation.token.expiry.time.ms`), và có thể bị chủ sở hữu vô hiệu hóa.

## Phân quyền (Authorization)

Xác thực thiết lập một `KafkaPrincipal`; phân quyền quyết định principal đó được làm gì. Việc phân quyền được thực hiện bởi `authorizer.class.name` được cấu hình. Apache Kafka đi kèm `org.apache.kafka.metadata.authorizer.StandardAuthorizer` cho KRaft cluster.

ACL là các bộ `(principal, host, operation, resource pattern, permission)`. Resource có kiểu (`Topic`, `Group`, `Cluster`, `TransactionalId`, `DelegationToken`, `User`) và pattern có thể là `LITERAL` hoặc `PREFIXED`.

Các giá trị mặc định đáng hiểu rõ:

- Nếu không cấu hình authorizer nào, **mọi principal đã xác thực đều có toàn quyền**. Cấu hình xác thực mà không có authorizer chỉ cung cấp danh tính chứ không có phân quyền.
- Nếu đã cấu hình authorizer nhưng không ACL nào khớp, truy cập bị **từ chối**. Ngoại lệ là các principal được liệt kê trong `super.users`, bỏ qua hoàn toàn việc kiểm tra ACL; hãy đối xử với danh sách đó như với mật khẩu root.
- `allow.everyone.if.no.acl.found=true` đảo ngược hành vi từ-chối-mặc-định đối với các resource hoàn toàn không có ACL. Đây là công cụ hỗ trợ chuyển tiếp để bổ sung phân quyền cho cluster hiện có và không nên giữ nguyên khi hệ thống đã ổn định.

ACL được quản lý bằng `kafka-acls.sh` hoặc các API `createAcls`/`deleteAcls` của AdminClient, bản thân các API này cũng được kiểm soát bởi ACL trên resource `Cluster`.

## Mã hóa trên đường truyền (Encryption in Transit)

TLS được cấu hình theo từng listener qua các thuộc tính `ssl.*` chuẩn (`ssl.keystore.*`, `ssl.truststore.*`, `ssl.protocol`, `ssl.cipher.suites`, `ssl.enabled.protocols`). Khuyến nghị:

- Tắt các phiên bản TLS dưới 1.2; ưu tiên 1.3 khi JDK hỗ trợ.
- Dùng các keystore riêng biệt cho inter-broker listener và mọi listener hướng client, để một khóa hướng client bị lộ không thể dùng để mạo danh broker.
- Đặt `ssl.endpoint.identification.algorithm=https` trên client (mặc định kể từ 2.0) để certificate của broker bắt buộc phải khớp với hostname của nó.
- Xoay vòng keystore bằng cơ chế cấu hình broker động (`kafka-configs.sh --entity-type brokers --alter --add-config ...`) để tránh phải khởi động lại.

Kafka Connect, MirrorMaker 2 và Kafka Streams đều dùng cùng các cấu hình client `ssl.*` và `sasl.*` — bảo mật broker là cần thiết nhưng chưa đủ.

## Mã hóa dữ liệu lưu trữ (Encryption at Rest)

Apache Kafka không mã hóa log segment, index, snapshot hay metadata của controller trên đĩa. Người vận hành cần tính bảo mật cho dữ liệu lưu trữ có ba lựa chọn, theo thứ tự chi phí tăng dần:

1. **Mã hóa hệ thống file hoặc thiết bị khối** Trong suốt với Kafka; bảo vệ trước việc trộm đĩa và các bản sao lưu bị gửi nhầm chỗ, nhưng không bảo vệ được trước bất kỳ ai có quyền đăng nhập broker.
2. **Mã hóa ở mức message.** Producer mã hóa payload (và tùy chọn cả header) trước khi `send()`; consumer giải mã. Khóa được quản lý bởi một KMS bên ngoài. Đây là lựa chọn duy nhất bảo vệ record khỏi người vận hành broker, nhưng nó loại trừ các tính năng phía broker cần đọc payload (ví dụ các phép aggregation của Streams trên trường đã mã hóa).
3. **Tiered storage** với một remote store tự thực hiện mã hóa.

## Ghi log kiểm toán (Audit Logging)

Apache Kafka ghi các quyết định của authorizer ra log4j logger `kafka.authorizer.logger`. Đặt logger này ở mức `INFO` sẽ ghi lại mọi request bị từ chối; `DEBUG` ghi lại cả mọi request được cho phép. Trong các môi trường chịu quản lý pháp lý, log này nên được chuyển ra một kho lưu trữ bền vững, chỉ-ghi-thêm (append-only), nằm ngoài broker. Kafka không có sẵn dấu vết kiểm toán chống giả mạo (tamper-evident audit trail).

Request log (`kafka.request.logger`) cung cấp chi tiết hơn về từng lời gọi API và hữu ích cho điều tra pháp chứng (forensic), nhưng nó rất dài dòng và không được bật mặc định.

## Bí mật trong cấu hình (Secrets in Configuration)

Các file properties của broker, client và Connect chứa mật khẩu keystore, credential SASL và các bí mật tương tự. Apache Kafka hỗ trợ tham chiếu gián tiếp thông qua các hiện thực `ConfigProvider` (`FileConfigProvider`, `DirectoryConfigProvider`, hoặc provider tùy chỉnh). Hãy dùng chúng thay vì nhúng bí mật dạng rõ vào cấu hình được quản lý phiên bản. Với các provider dựa trên file, đặt `allowed.paths` thành các thư mục cụ thể chứa những bí mật đó, để một cấu hình độc hại hoặc nhầm lẫn không thể ép provider đọc các file tùy ý ở chỗ khác trên host. Các cấu hình broker động nhạy cảm được mã hóa khi lưu trong metadata log bằng `password.encoder.secret`; việc xoay vòng secret đó cần `password.encoder.old.secret` và một lần khởi động lại lần lượt (rolling restart).

## Ghi chú cho từng thành phần (Component-Specific Notes)

- **JMX.** Các tiến trình Kafka, như broker, client, Connect và Streams, cung cấp metric vận hành qua JMX. JMX là interface chỉ dành cho quản trị viên/người vận hành và không bao giờ được mở cho người dùng thực tế. Mặc định nó không có xác thực và nên được tắt, hoặc gắn vào localhost kèm một exporter chạy bên cạnh, hoặc được cấu hình với `com.sun.management.jmxremote.authenticate=true` và TLS.

Các thành phần xây dựng trên Kafka client có mô hình bảo mật riêng, được trình bày ở các trang riêng:

- [Kafka Connect](09-security-model-connect.md)
- [Kafka Streams](10-security-model-streams.md)

## Công cụ phát triển và kiểm thử (Development and Test Tooling)

Không phải mọi thứ đi kèm trong cây mã nguồn Apache Kafka đều là một phần của bề mặt tấn công (attack surface) production. Một số thành phần chỉ tồn tại để phát triển, kiểm thử và phát hành chính Kafka, và nằm ngoài phạm vi của mô hình bảo mật một cách tường minh — chúng được kỳ vọng chỉ chạy trong các môi trường phát triển và CI đáng tin cậy, và các vấn đề trong chúng nói chung không được coi là lỗ hổng bảo mật.

- **Trogdor.** Trogdor là một framework kiểm thử theo thiết kế sẽ chèn lỗi (inject fault) và chạy các workload, bao gồm cả các lệnh tùy ý do người dùng cung cấp. Nó chỉ nhằm chạy trong môi trường phát triển; dự án không coi việc thực thi lệnh qua Trogdor là vấn đề bảo mật.
- **System test và công cụ phát hành.** Bộ khung system test `tests/` và các script trong `release/` là công cụ của người vận hành/nhà phát triển để build, kiểm thử và phát hành Kafka. Chúng không phải là thành phần của một cluster đang chạy.

Khi đánh giá bề mặt tấn công của một cluster đã triển khai, hãy giới hạn phạm vi ở broker, KRaft controller, các listener client và inter-broker/controller, Admin API và JMX — không bao gồm các công cụ phát triển ở trên.

## Phiên bản và sản phẩm được hỗ trợ (Supported Versions and Artifacts)

Chỉ các bản phát hành đang được hỗ trợ và `trunk` nằm trong phạm vi của báo cáo bảo mật; các vấn đề chỉ tái hiện được trên một bản phát hành đã hết vòng đời (end-of-life) cần được tái hiện trên một phiên bản đang được hỗ trợ trước.

Các Docker image đã phát hành là một trường hợp đặc biệt. Chúng không có CVE nào đã biết vào ngày phát hành, nhưng dự án không build lại các image đã phát hành, nên theo thời gian các lớp base và dependency đi kèm sẽ tích lũy những CVE không đặc thù cho Apache Kafka. Vì vậy các CVE tích lũy đó nằm ngoài phạm vi; người vận hành được kỳ vọng tự build lại hoặc vá image cho các triển khai chạy lâu dài.

## Phân loại báo cáo (Classifying Reports)

Để việc phân loại (triage) nhất quán, một vấn đề được báo cáo sẽ được xếp vào đúng một trong các loại sau:

- **Lỗ hổng (vulnerability)** — nó phá vỡ một trong các thuộc tính bảo mật ở trên đối với một đối thủ (adversary) nằm trong phạm vi, như một network client chưa được xác thực hoặc chưa được phân quyền.
- **Đề xuất gia cố (hardening suggestion)** — không thuộc tính nào đã nêu bị phá vỡ, nhưng một giá trị mặc định an toàn hơn hoặc thêm một lớp bảo vệ sẽ giảm phạm vi ảnh hưởng (blast radius) của việc dùng sai.
- **Ngoài phạm vi (out of scope)** — nó đòi hỏi những năng lực mà mô hình đã coi là đáng tin cậy (cấu hình do người vận hành cung cấp, keystore, quản trị ACL), một đối thủ mà mô hình không bao quát (người vận hành, broker ngang hàng hoặc controller đáng tin cậy), hoặc một thành phần không được hỗ trợ (xem mục Công cụ phát triển và kiểm thử ở trên).
- **Theo thiết kế (by design)** — nó liên quan tới một thuộc tính mà mô hình đã tường minh từ chối đảm bảo, như tính bảo mật của dữ liệu lưu trữ hay sự cô lập khỏi một người vận hành đáng tin cậy.

## Những trường hợp đã biết không phải lỗ hổng (Known Non-Findings)

Những điều sau đây là hệ quả trực tiếp của mô hình ở trên và, tự bản thân chúng, không phải là lỗ hổng bảo mật:

- **Truy cập không xác thực hoặc không mã hóa vào một cluster mặc định.** Bảo mật mặc định bị tắt; một listener `PLAINTEXT` mở mà không có authorizer là một lựa chọn triển khai, không phải lỗi.
- **Một principal đáng tin cậy thực hiện một thao tác được phép.** Các hành động quản trị và inter-broker bởi một principal có ACL tương ứng — hoặc bởi một mục trong `super.users` — là hành vi được kỳ vọng.
- **Phát hiện trong công cụ phát triển và kiểm thử.** Các vấn đề trong `tools`, `bin`, Trogdor, `tests` và tương tự nằm ngoài phạm vi (xem mục Công cụ phát triển và kiểm thử ở trên).
- **Các vấn đề ở mức ứng dụng của Kafka Streams.** Streams chạy bên trong ứng dụng của người dùng, nên ranh giới bảo mật của nó là của ứng dụng, không phải của broker (xem [mô hình bảo mật của Kafka Streams](10-security-model-streams.md)).

## Báo cáo vấn đề bảo mật (Reporting Security Issues)

Các lỗ hổng nghi ngờ nên được gửi tới `security@kafka.apache.org`. Vui lòng không công bố vấn đề ra công chúng cho đến khi PMC có thời gian điều tra, chuẩn bị bản sửa và điều phối một bản phát hành. Danh sách hiện tại các CVE đã công bố và các khoảng phiên bản bị ảnh hưởng được công bố tại [kafka.apache.org/cve-list](https://kafka.apache.org/cve-list).

---

Trang trước: [Bổ sung bảo mật vào cluster đang chạy](06-incorporating-security-features-in-a-running-cluster.md) · Trang tiếp theo: [Mô hình bảo mật của Kafka Connect](09-security-model-connect.md)
