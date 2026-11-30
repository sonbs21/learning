# Phân quyền và ACL (Authorization and ACLs)

> Framework phân quyền của Kafka, cách dùng ACL (Access Control List — danh sách kiểm soát truy cập), công cụ `kafka-acls.sh`, và bảng các operation/resource cần cho từng API.
>
> Nguồn: <https://kafka.apache.org/44/security/authorization-and-acls/> (Apache Kafka 4.4, Apache License 2.0)

Kafka đi kèm một framework phân quyền (authorization) dạng plugin, được cấu hình bằng thuộc tính `authorizer.class.name` trong cấu hình server. Các hiện thực được cấu hình phải kế thừa `org.apache.kafka.server.authorizer.Authorizer`. Kafka cung cấp một hiện thực mặc định lưu các ACL trong metadata của cluster (KRaft metadata log). Với KRaft cluster, hãy dùng cấu hình sau trên tất cả các node (broker, controller, hoặc node kết hợp broker/controller):

```java-properties
authorizer.class.name=org.apache.kafka.metadata.authorizer.StandardAuthorizer
```

Kafka ACL được định nghĩa theo định dạng tổng quát "Principal {P} được [Cho phép|Từ chối] (Allowed|Denied) thực hiện Operation {O} từ Host {H} trên mọi Resource {R} khớp với ResourcePattern {RP}". Bạn có thể đọc thêm về cấu trúc ACL trong [KIP-11](https://cwiki.apache.org/confluence/x/XIUWAw) và về resource pattern trong [KIP-290](https://cwiki.apache.org/confluence/x/QpvLB). Để thêm, xóa hoặc liệt kê ACL, bạn có thể dùng Kafka ACL CLI `kafka-acls.sh`.

### _Hành vi khi không có ACL (Behavior Without ACLs):_

Nếu một resource (R) không có ACL nào được định nghĩa, nghĩa là không ACL nào khớp với resource đó, Kafka sẽ hạn chế truy cập vào resource đó. Trong tình huống này, chỉ super user (người dùng siêu quyền) mới được phép truy cập.

### _Thay đổi hành vi mặc định (Changing the Default Behavior):_

Nếu bạn muốn các resource không có ACL nào có thể được mọi user truy cập (thay vì chỉ super user), bạn có thể thay đổi hành vi mặc định. Để làm vậy, thêm dòng sau vào file server.properties:

```java-properties
allow.everyone.if.no.acl.found=true
```

Khi bật thiết lập này, nếu một resource không có ACL nào được định nghĩa, Kafka sẽ cho phép mọi người truy cập. Nếu một resource có một hoặc nhiều ACL được định nghĩa, các quy tắc ACL đó sẽ được thực thi như bình thường, bất kể thiết lập này.

**Lưu ý:** Flag này chỉ thay đổi hành vi khi **không có** ACL nào khớp với resource. Nó không làm yếu đi hay bỏ qua việc kiểm tra ACL khi có bất kỳ ACL nào tồn tại cho resource đó. Vì bất kỳ resource nào vẫn chưa có ACL thực chất đều mở cho mọi principal, `allow.everyone.if.no.acl.found=true` chủ yếu hữu ích cho phát triển, kiểm thử, hoặc triển khai theo từng giai đoạn trong lúc bạn bổ sung ACL. Với các cluster production, hãy giữ giá trị mặc định (`false`) trừ khi bạn thường xuyên đảm bảo mọi resource nhạy cảm đều đã có ACL tường minh, kể cả các topic mới và resource khác được tạo sau khi bạn bật thiết lập này.

Cũng có thể thêm super user trong server.properties như sau (lưu ý rằng ký tự phân cách là dấu chấm phẩy vì tên user SSL có thể chứa dấu phẩy). Chuỗi PrincipalType mặc định "User" phân biệt hoa thường.

```java-properties
super.users=User:Bob;User:Alice
```

### Chuyển tiếp principal trong KRaft (KRaft Principal Forwarding)

Trong KRaft cluster, các request quản trị như `CreateTopics` và `DeleteTopics` được client gửi tới các listener của broker. Sau đó broker chuyển tiếp (forward) request tới controller đang hoạt động thông qua listener đầu tiên được cấu hình trong `controller.listener.names`. Việc phân quyền cho các request này được thực hiện trên node controller. Điều này đạt được nhờ một request `Envelope`, đóng gói cả request gốc từ client lẫn principal của client. Khi controller nhận request `Envelope` được broker chuyển tiếp, trước tiên nó phân quyền cho request `Envelope` bằng principal đã xác thực của broker. Sau đó nó phân quyền cho request gốc bằng principal được chuyển tiếp.   
Tất cả điều này ngụ ý rằng Kafka phải biết cách serialize và deserialize principal của client. Framework xác thực cho phép tùy biến principal bằng cách ghi đè cấu hình `principal.builder.class`. Để principal tùy biến hoạt động được với KRaft, lớp được cấu hình phải hiện thực `org.apache.kafka.common.security.auth.KafkaPrincipalSerde` để Kafka biết cách serialize và deserialize các principal. Hiện thực mặc định `org.apache.kafka.common.security.authenticator.DefaultKafkaPrincipalBuilder` dùng định dạng Kafka RPC được định nghĩa trong mã nguồn: `clients/src/main/resources/common/message/DefaultPrincipalData.json`.

### Tùy biến tên user SSL (Customizing SSL User Name)

Mặc định, tên user SSL sẽ có dạng "CN=writeuser,OU=Unknown,O=Unknown,L=Unknown,ST=Unknown,C=Unknown". Có thể thay đổi điều đó bằng cách đặt `ssl.principal.mapping.rules` thành một quy tắc tùy chỉnh trong server.properties. Cấu hình này cho phép một danh sách quy tắc để ánh xạ distinguished name (DN — tên phân biệt) X.500 sang tên ngắn. Các quy tắc được đánh giá theo thứ tự và quy tắc đầu tiên khớp với một distinguished name sẽ được dùng để ánh xạ nó sang tên ngắn. Mọi quy tắc phía sau trong danh sách bị bỏ qua.   
Định dạng của `ssl.principal.mapping.rules` là một danh sách, trong đó mỗi quy tắc bắt đầu bằng "RULE:" và chứa một biểu thức theo các định dạng sau. Quy tắc mặc định sẽ trả về chuỗi biểu diễn distinguished name của certificate X.500. Nếu distinguished name khớp với pattern, lệnh thay thế sẽ được chạy trên tên đó. Cấu hình này cũng hỗ trợ các tùy chọn chữ thường/chữ hoa, để buộc kết quả chuyển đổi hoàn toàn là chữ thường/chữ hoa. Việc này được thực hiện bằng cách thêm "/L" hoặc "/U' vào cuối quy tắc.

```text
RULE:pattern/replacement/
RULE:pattern/replacement/[LU]
```

Ví dụ các giá trị `ssl.principal.mapping.rules`:

```text
RULE:^CN=(.*?),OU=ServiceUsers.*$/$1/,
RULE:^CN=(.*?),OU=(.*?),O=(.*?),L=(.*?),ST=(.*?),C=(.*?)$/$1@$2/L,
RULE:^.*[Cc][Nn]=([a-zA-Z0-9.]*).*$/$1/L,
DEFAULT
```

Các quy tắc trên chuyển distinguished name "CN=serviceuser,OU=ServiceUsers,O=Unknown,L=Unknown,ST=Unknown,C=Unknown" thành "serviceuser" và "CN=adminUser,OU=Admin,O=Unknown,L=Unknown,ST=Unknown,C=Unknown" thành "adminuser@admin".   
Với các trường hợp nâng cao, có thể tùy biến tên bằng cách đặt một PrincipalBuilder tùy chỉnh trong server.properties như sau.

```java-properties
principal.builder.class=CustomizedPrincipalBuilderClass
```

### Tùy biến tên user SASL (Customizing SASL User Name)

Mặc định, tên user SASL sẽ là phần chính (primary) của Kerberos principal. Có thể thay đổi điều đó bằng cách đặt `sasl.kerberos.principal.to.local.rules` thành một quy tắc tùy chỉnh trong server.properties. Định dạng của `sasl.kerberos.principal.to.local.rules` là một danh sách, trong đó mỗi quy tắc hoạt động giống như auth_to_local trong [file cấu hình Kerberos (krb5.conf)](https://web.mit.edu/Kerberos/krb5-latest/doc/admin/conf_files/krb5_conf.html). Cấu hình này cũng hỗ trợ quy tắc chữ thường/chữ hoa bổ sung, để buộc kết quả chuyển đổi hoàn toàn là chữ thường/chữ hoa. Việc này được thực hiện bằng cách thêm "/L" hoặc "/U" vào cuối quy tắc. Xem các định dạng bên dưới để biết cú pháp. Mỗi quy tắc bắt đầu bằng RULE: và chứa một biểu thức theo các định dạng sau. Xem tài liệu kerberos để biết thêm chi tiết.

```text
RULE:[n:string](regexp)s/pattern/replacement/
RULE:[n:string](regexp)s/pattern/replacement/g
RULE:[n:string](regexp)s/pattern/replacement//L
RULE:[n:string](regexp)s/pattern/replacement/g/L
RULE:[n:string](regexp)s/pattern/replacement//U
RULE:[n:string](regexp)s/pattern/replacement/g/U
```

Ví dụ thêm một quy tắc để chuyển đúng user@MYDOMAIN.COM thành user trong khi vẫn giữ quy tắc mặc định:

```java-properties
sasl.kerberos.principal.to.local.rules=RULE:[1:$1@$0](.*@MYDOMAIN.COM)s/@.*//,DEFAULT
```

## Giao diện dòng lệnh (Command Line Interface)

CLI quản lý phân quyền của Kafka nằm trong thư mục bin cùng với tất cả các CLI khác. Script CLI có tên **kafka-acls.sh**. Sau đây là danh sách tất cả tùy chọn mà script hỗ trợ:

| Tùy chọn | Mô tả | Mặc định | Loại tùy chọn |
|---|---|---|---|
| \--add | Báo cho script biết người dùng đang muốn thêm một acl. |  | Hành động (Action) |
| \--remove | Báo cho script biết người dùng đang muốn xóa một acl. |  | Hành động (Action) |
| \--list | Báo cho script biết người dùng đang muốn liệt kê các acl. |  | Hành động (Action) |
| \--bootstrap-server | Danh sách các cặp host/port dùng để thiết lập kết nối tới broker của Kafka cluster. Phải chỉ định đúng một trong hai tùy chọn --bootstrap-server hoặc --bootstrap-controller. |  | Cấu hình (Configuration) |
| \--bootstrap-controller | Danh sách các cặp host/port dùng để thiết lập kết nối tới controller của Kafka cluster. Phải chỉ định đúng một trong hai tùy chọn --bootstrap-server hoặc --bootstrap-controller. |  | Cấu hình (Configuration) |
| \--command-config | Một file property chứa các cấu hình sẽ được truyền cho Admin Client. Tùy chọn này chỉ dùng được cùng tùy chọn --bootstrap-server. |  | Cấu hình (Configuration) |
| \--cluster | Báo cho script biết người dùng đang muốn thao tác với các acl trên resource cluster (duy nhất). |  | ResourcePattern |
| \--topic [topic-name] | Báo cho script biết người dùng đang muốn thao tác với các acl trên (các) resource pattern của topic. |  | ResourcePattern |
| \--group [group-name] | Báo cho script biết người dùng đang muốn thao tác với các acl trên (các) resource pattern của consumer group |  | ResourcePattern |
| \--transactional-id [transactional-id] | transactionalId mà các ACL sẽ được thêm vào hoặc xóa khỏi. Giá trị * nghĩa là các ACL áp dụng cho mọi transactionalId. |  | ResourcePattern |
| \--delegation-token [delegation-token] | Delegation token mà các ACL sẽ được thêm vào hoặc xóa khỏi. Giá trị * nghĩa là ACL áp dụng cho mọi token. |  | ResourcePattern |
| \--user-principal [user-principal] | Một resource user mà các ACL sẽ được thêm vào hoặc xóa khỏi. Hiện được hỗ trợ trong phạm vi liên quan đến delegation token. Giá trị * nghĩa là ACL áp dụng cho mọi user. |  | ResourcePattern |
| \--resource-pattern-type [pattern-type] | Báo cho script biết loại resource pattern (với --add), hoặc bộ lọc resource pattern (với --list và --remove), mà người dùng muốn dùng. Khi thêm acl, đây phải là một loại pattern cụ thể, ví dụ 'literal' hoặc 'prefixed'. Khi liệt kê hoặc xóa acl, có thể dùng bộ lọc loại pattern cụ thể để liệt kê hoặc xóa các acl thuộc một loại resource pattern nhất định, hoặc dùng các giá trị lọc 'any' hay 'match', trong đó 'any' khớp với mọi loại pattern nhưng khớp chính xác tên resource, còn 'match' sẽ thực hiện so khớp pattern để liệt kê hoặc xóa tất cả acl ảnh hưởng tới (các) resource được cung cấp. CẢNH BÁO: 'match', khi dùng kết hợp với switch '--remove', cần được dùng thận trọng. | literal | Cấu hình (Configuration) |
| \--allow-principal | Principal ở định dạng PrincipalType:name sẽ được thêm vào ACL với quyền Allow (cho phép). Chuỗi PrincipalType mặc định "User" phân biệt hoa thường. Có thể chỉ định nhiều --allow-principal trong một lệnh. |  | Principal |
| \--deny-principal | Principal ở định dạng PrincipalType:name sẽ được thêm vào ACL với quyền Deny (từ chối). Chuỗi PrincipalType mặc định "User" phân biệt hoa thường. Có thể chỉ định nhiều --deny-principal trong một lệnh. |  | Principal |
| \--principal | Principal ở định dạng PrincipalType:name sẽ được dùng cùng tùy chọn --list. Chuỗi PrincipalType mặc định "User" phân biệt hoa thường. Lệnh sẽ liệt kê các ACL của principal được chỉ định. Có thể chỉ định nhiều --principal trong một lệnh. |  | Principal |
| \--allow-host | Địa chỉ IP mà từ đó các principal liệt kê trong --allow-principal sẽ có quyền truy cập. | nếu --allow-principal được chỉ định thì mặc định là *, nghĩa là "mọi host" | Host |
| \--deny-host | Địa chỉ IP mà từ đó các principal liệt kê trong --deny-principal sẽ bị từ chối truy cập. | nếu --deny-principal được chỉ định thì mặc định là *, nghĩa là "mọi host" | Host |
| \--operation | Operation sẽ được cho phép hoặc từ chối. Các giá trị hợp lệ là: * Read * Write * Create * Delete * Alter * Describe * ClusterAction * DescribeConfigs * AlterConfigs * IdempotentWrite * CreateTokens * DescribeTokens * All | All | Operation |
| \--producer | Tùy chọn tiện ích để thêm/xóa acl cho vai trò producer. Lệnh sẽ sinh các acl cho phép WRITE, DESCRIBE và CREATE trên topic. |  | Tiện ích (Convenience) |
| \--consumer | Tùy chọn tiện ích để thêm/xóa acl cho vai trò consumer. Lệnh sẽ sinh các acl cho phép READ, DESCRIBE trên topic và READ trên consumer group. |  | Tiện ích (Convenience) |
| \--idempotent | Bật idempotence (tính lũy đẳng) cho producer. Nên dùng kết hợp với tùy chọn --producer. Lưu ý rằng idempotence được bật tự động nếu producer được phân quyền cho một transactional-id cụ thể. |  | Tiện ích (Convenience) |
| \--force | Tùy chọn tiện ích để mặc định trả lời yes cho mọi câu hỏi và không hỏi lại. |  | Tiện ích (Convenience) |

## Ví dụ (Examples)

  * **Thêm Acl (Adding Acls)**  
Giả sử bạn muốn thêm một acl "Các principal User:Bob và User:Alice được phép thực hiện Operation Read và Write trên Topic Test-Topic từ IP 198.51.100.0 và IP 198.51.100.1". Bạn có thể làm điều đó bằng cách chạy CLI với các tùy chọn sau:

```bash
$ bin/kafka-acls.sh --bootstrap-server localhost:9092 --add --allow-principal User:Bob --allow-principal User:Alice --allow-host 198.51.100.0 --allow-host 198.51.100.1 --operation Read --operation Write --topic Test-topic
```

Mặc định, mọi principal không có acl tường minh cho phép truy cập một operation trên một resource đều bị từ chối. Trong những trường hợp hiếm hoi khi định nghĩa một acl allow cho phép mọi principal trừ một số principal, ta sẽ phải dùng các tùy chọn --deny-principal và --deny-host. Ví dụ, nếu muốn cho phép mọi user Read từ Test-topic nhưng chỉ từ chối User:BadBob từ IP 198.51.100.3, ta có thể dùng các lệnh sau:

```bash
$ bin/kafka-acls.sh --bootstrap-server localhost:9092 --add --allow-principal User:'*' --allow-host '*' --deny-principal User:BadBob --deny-host 198.51.100.3 --operation Read --topic Test-topic
```

Lưu ý rằng `--allow-host` và `--deny-host` chỉ hỗ trợ địa chỉ IP (không hỗ trợ hostname). Các ví dụ trên thêm acl vào một topic bằng cách chỉ định --topic [topic-name] làm tùy chọn resource pattern. Tương tự, người dùng có thể thêm acl vào cluster bằng cách chỉ định --cluster và vào một consumer group bằng cách chỉ định --group [group-name]. Bạn có thể thêm acl trên bất kỳ resource nào thuộc một loại nhất định; ví dụ, giả sử bạn muốn thêm một acl "Principal User:Peter được phép produce vào bất kỳ Topic nào từ IP 198.51.200.0". Bạn có thể làm điều đó bằng resource wildcard '*', ví dụ bằng cách chạy CLI với các tùy chọn sau:

```bash
$ bin/kafka-acls.sh --bootstrap-server localhost:9092 --add --allow-principal User:Peter --allow-host 198.51.200.1 --producer --topic '*'
```

Bạn có thể thêm acl trên các resource pattern dạng prefixed (theo tiền tố); ví dụ, giả sử bạn muốn thêm một acl "Principal User:Jane được phép produce vào bất kỳ Topic nào có tên bắt đầu bằng 'Test-' từ bất kỳ host nào". Bạn có thể làm điều đó bằng cách chạy CLI với các tùy chọn sau:

```bash
$ bin/kafka-acls.sh --bootstrap-server localhost:9092 --add --allow-principal User:Jane --producer --topic Test- --resource-pattern-type prefixed
```

Lưu ý, --resource-pattern-type mặc định là 'literal', chỉ ảnh hưởng tới các resource có tên giống hệt hoặc, trong trường hợp tên resource wildcard '*', một resource có bất kỳ tên nào.
  * **Xóa Acl (Removing Acls)**  
Việc xóa acl gần như giống hệt. Khác biệt duy nhất là thay vì tùy chọn --add, người dùng sẽ phải chỉ định tùy chọn --remove. Để xóa các acl được thêm ở ví dụ đầu tiên phía trên, ta có thể chạy CLI với các tùy chọn sau:

```bash
$ bin/kafka-acls.sh --bootstrap-server localhost:9092 --remove --allow-principal User:Bob --allow-principal User:Alice --allow-host 198.51.100.0 --allow-host 198.51.100.1 --operation Read --operation Write --topic Test-topic
```

Nếu muốn xóa acl đã thêm vào resource pattern dạng prefixed ở trên, ta có thể chạy CLI với các tùy chọn sau:

```bash
$ bin/kafka-acls.sh --bootstrap-server localhost:9092 --remove --allow-principal User:Jane --producer --topic Test- --resource-pattern-type Prefixed
```

  * **Liệt kê Acl (List Acls)**  
Ta có thể liệt kê acl của bất kỳ resource nào bằng cách chỉ định tùy chọn --list cùng với resource. Để liệt kê tất cả acl trên resource pattern literal Test-topic, ta có thể chạy CLI với các tùy chọn sau:

```bash
$ bin/kafka-acls.sh --bootstrap-server localhost:9092 --list --topic Test-topic
```

Tuy nhiên, lệnh này chỉ trả về các acl đã được thêm vào đúng resource pattern này. Có thể tồn tại các acl khác ảnh hưởng tới quyền truy cập topic, ví dụ mọi acl trên topic wildcard '*', hoặc mọi acl trên các resource pattern dạng prefixed. Có thể truy vấn tường minh các acl trên resource pattern wildcard:

```bash
$ bin/kafka-acls.sh --bootstrap-server localhost:9092 --list --topic '*'
```

Tuy nhiên, không phải lúc nào cũng truy vấn tường minh được các acl trên những resource pattern dạng prefixed khớp với Test-topic, vì có thể không biết tên của các pattern đó. Ta có thể liệt kê _tất cả_ acl ảnh hưởng tới Test-topic bằng cách dùng '--resource-pattern-type match', ví dụ:

```bash
$ bin/kafka-acls.sh --bootstrap-server localhost:9092 --list --topic Test-topic --resource-pattern-type match
```

Lệnh này sẽ liệt kê acl trên tất cả resource pattern literal, wildcard và prefixed khớp.
  * **Thêm hoặc xóa một principal với vai trò producer hoặc consumer (Adding or removing a principal as producer or consumer)**  
Trường hợp phổ biến nhất của việc quản lý acl là thêm/xóa một principal với vai trò producer hoặc consumer, vì vậy chúng tôi đã thêm các tùy chọn tiện ích để xử lý những trường hợp này. Để thêm User:Bob làm producer của Test-topic, ta có thể chạy lệnh sau:

```bash
$ bin/kafka-acls.sh --bootstrap-server localhost:9092 --add --allow-principal User:Bob --producer --topic Test-topic
```

Tương tự, để thêm Alice làm consumer của Test-topic với consumer group Group-1, ta chỉ cần truyền tùy chọn --consumer:

```bash
$ bin/kafka-acls.sh --bootstrap-server localhost:9092 --add --allow-principal User:Bob --consumer --topic Test-topic --group Group-1
```

Lưu ý rằng với tùy chọn consumer, ta cũng phải chỉ định consumer group. Để xóa một principal khỏi vai trò producer hoặc consumer, ta chỉ cần truyền tùy chọn --remove.

## Các thành phần cơ bản của phân quyền (Authorization Primitives)

Các lời gọi protocol thường thực hiện một số operation (thao tác) trên những resource (tài nguyên) nhất định trong Kafka. Cần biết các operation và resource để thiết lập cơ chế bảo vệ hiệu quả. Trong phần này, chúng tôi sẽ liệt kê các operation và resource này, rồi liệt kê sự kết hợp giữa chúng với các protocol để thấy các kịch bản hợp lệ.

### Các operation trong Kafka (Operations in Kafka)

Có một số operation cơ bản có thể dùng để xây dựng quyền hạn (privilege). Chúng có thể được kết hợp với các resource nhất định để cho phép một user cụ thể thực hiện các lời gọi protocol cụ thể. Các operation đó là:

  * Read
  * Write
  * Create
  * Delete
  * Alter
  * Describe
  * ClusterAction
  * DescribeConfigs
  * AlterConfigs
  * IdempotentWrite
  * CreateTokens
  * DescribeTokens
  * All

### Các resource trong Kafka (Resources in Kafka)

Các operation ở trên có thể được áp dụng trên một số resource nhất định, được mô tả dưới đây.

  * **Topic:** đơn giản là đại diện cho một Topic. Mọi lời gọi protocol tác động lên topic (như đọc, ghi) đều cần được cấp quyền tương ứng. Nếu có lỗi phân quyền với một resource topic, TOPIC_AUTHORIZATION_FAILED (mã lỗi: 29) sẽ được trả về.
  * **Group:** đại diện cho các consumer group trong broker. Mọi lời gọi protocol làm việc với consumer group, như tham gia một group, đều phải có quyền trên group liên quan. Nếu không được cấp quyền, GROUP_AUTHORIZATION_FAILED (mã lỗi: 30) sẽ được trả về trong response của protocol.
  * **Cluster:** resource này đại diện cho cluster. Các operation ảnh hưởng tới toàn bộ cluster, như controlled shutdown (tắt có kiểm soát), được bảo vệ bởi quyền trên resource Cluster. Nếu có vấn đề phân quyền trên một resource cluster, CLUSTER_AUTHORIZATION_FAILED (mã lỗi: 31) sẽ được trả về.
  * **TransactionalId:** resource này đại diện cho các hành động liên quan đến transaction, như commit. Nếu có bất kỳ lỗi nào xảy ra, broker sẽ trả về TRANSACTIONAL_ID_AUTHORIZATION_FAILED (mã lỗi: 53).
  * **DelegationToken:** đại diện cho các delegation token trong cluster. Các hành động, như describe delegation token, có thể được bảo vệ bởi quyền trên resource DelegationToken. Vì các đối tượng này có hành vi hơi đặc biệt trong Kafka, nên đọc [KIP-48](https://cwiki.apache.org/confluence/x/tfmnAw) và tài liệu liên quan tại mục Xác thực bằng Delegation Token.
  * **User:** các operation CreateToken và DescribeToken có thể được cấp trên resource User để cho phép tạo và describe token cho user khác. Xem thêm thông tin trong [KIP-373](https://cwiki.apache.org/confluence/x/cwOQBQ).

### Operation và resource trên các protocol (Operations and Resources on Protocols)

Trong bảng dưới đây, chúng tôi liệt kê các operation hợp lệ trên các resource được thực thi bởi các protocol API của Kafka.

| Protocol (API key) | Operation | Resource | Ghi chú |
|---|---|---|---|
| PRODUCE (0) | Write | TransactionalId | Một transactional producer đã đặt transactional.id cần quyền này. |
| PRODUCE (0) | IdempotentWrite | Cluster | Một hành động produce idempotent cần quyền này. |
| PRODUCE (0) | Write | Topic | Áp dụng cho hành động produce thông thường. |
| FETCH (1) | ClusterAction | Cluster | Follower phải có ClusterAction trên resource Cluster để fetch dữ liệu partition. |
| FETCH (1) | Read | Topic | Các Kafka consumer thông thường cần quyền READ trên mỗi partition mà chúng fetch. |
| LIST_OFFSETS (2) | Describe | Topic |  |
| METADATA (3) | Describe | Topic |  |
| METADATA (3) | Create | Cluster | Nếu tính năng tự tạo topic (auto-creation) được bật, API phía broker sẽ kiểm tra sự tồn tại của một quyền ở cấp Cluster. Nếu có, nó sẽ cho phép tạo topic, nếu không nó sẽ duyệt qua các quyền ở cấp Topic (xem dòng tiếp theo). |
| METADATA (3) | Create | Topic | Dòng này cho phép tự tạo topic nếu tính năng được bật nhưng user không có quyền ở cấp cluster (dòng trên). |
| LEADER_AND_ISR (4) | ClusterAction | Cluster |  |
| STOP_REPLICA (5) | ClusterAction | Cluster |  |
| UPDATE_METADATA (6) | ClusterAction | Cluster |  |
| CONTROLLED_SHUTDOWN (7) | ClusterAction | Cluster |  |
| OFFSET_COMMIT (8) | Read | Group | Chỉ có thể commit một offset nếu được phân quyền trên cả group lẫn topic (xem bên dưới). Quyền truy cập Group được kiểm tra trước, sau đó đến Topic. |
| OFFSET_COMMIT (8) | Read | Topic | Vì commit offset là một phần của quá trình consume, nó cần quyền cho hành động read. |
| OFFSET_FETCH (9) | Describe | Group | Tương tự OFFSET_COMMIT, ứng dụng cũng phải có quyền ở cả cấp group và topic mới có thể fetch. Tuy nhiên trong trường hợp này cần quyền describe thay vì read. Quyền truy cập Group được kiểm tra trước, sau đó đến Topic. |
| OFFSET_FETCH (9) | Describe | Topic |  |
| FIND_COORDINATOR (10) | Describe | Group | Request FIND_COORDINATOR có thể thuộc loại "Group", khi đó nó tìm coordinator của consumer group. Quyền này đại diện cho chế độ Group. |
| FIND_COORDINATOR (10) | Describe | TransactionalId | Chỉ áp dụng cho transactional producer và được kiểm tra khi producer cố tìm transaction coordinator. |
| JOIN_GROUP (11) | Read | Group |  |
| HEARTBEAT (12) | Read | Group |  |
| LEAVE_GROUP (13) | Read | Group |  |
| SYNC_GROUP (14) | Read | Group |  |
| DESCRIBE_GROUPS (15) | Describe | Group |  |
| LIST_GROUPS (16) | Describe | Cluster | Khi broker kiểm tra phân quyền cho request list_groups, trước tiên nó kiểm tra quyền ở cấp cluster này. Nếu không có, nó tiếp tục kiểm tra từng group riêng lẻ. Thao tác này không trả về CLUSTER_AUTHORIZATION_FAILED. |
| LIST_GROUPS (16) | Describe | Group | Nếu không group nào được phân quyền, một response rỗng sẽ được gửi về thay vì lỗi. Thao tác này không trả về CLUSTER_AUTHORIZATION_FAILED. Áp dụng từ bản phát hành 2.1. |
| SASL_HANDSHAKE (17) |  |  | SASL handshake là một phần của quá trình xác thực, vì vậy không thể áp dụng bất kỳ hình thức phân quyền nào ở đây. |
| API_VERSIONS (18) |  |  | Request API_VERSIONS là một phần của quá trình bắt tay giao thức Kafka và diễn ra khi kết nối, trước mọi bước xác thực. Vì vậy không thể kiểm soát nó bằng phân quyền. |
| CREATE_TOPICS (19) | Create | Cluster | Nếu không có quyền ở cấp cluster, nó sẽ không trả về CLUSTER_AUTHORIZATION_FAILED mà chuyển sang dùng cấp topic, ngay bên dưới. Cấp đó sẽ báo lỗi nếu có vấn đề. |
| CREATE_TOPICS (19) | Create | Topic | Áp dụng từ bản phát hành 2.0. |
| DELETE_TOPICS (20) | Delete | Topic |  |
| DELETE_RECORDS (21) | Delete | Topic |  |
| INIT_PRODUCER_ID (22) | Write | TransactionalId |  |
| INIT_PRODUCER_ID (22) | IdempotentWrite | Cluster |  |
| OFFSET_FOR_LEADER_EPOCH (23) | ClusterAction | Cluster | Nếu không có quyền ở cấp cluster cho thao tác này, nó sẽ kiểm tra quyền ở cấp topic. |
| OFFSET_FOR_LEADER_EPOCH (23) | Describe | Topic | Áp dụng từ bản phát hành 2.1. |
| ADD_PARTITIONS_TO_TXN (24) | Write | TransactionalId | API này chỉ áp dụng cho các request transactional. Trước tiên nó kiểm tra hành động Write trên resource TransactionalId, sau đó kiểm tra Topic liên quan (bên dưới). |
| ADD_PARTITIONS_TO_TXN (24) | Write | Topic |  |
| ADD_OFFSETS_TO_TXN (25) | Write | TransactionalId | Tương tự ADD_PARTITIONS_TO_TXN, API này chỉ áp dụng cho các request transactional. Trước tiên nó kiểm tra hành động Write trên resource TransactionalId, sau đó kiểm tra xem có thể Read trên group đã cho hay không (bên dưới). |
| ADD_OFFSETS_TO_TXN (25) | Read | Group |  |
| END_TXN (26) | Write | TransactionalId |  |
| WRITE_TXN_MARKERS (27) | Alter | Cluster |  |
| WRITE_TXN_MARKERS (27) | ClusterAction | Cluster |  |
| TXN_OFFSET_COMMIT (28) | Write | TransactionalId |  |
| TXN_OFFSET_COMMIT (28) | Read | Group |  |
| TXN_OFFSET_COMMIT (28) | Read | Topic |  |
| DESCRIBE_ACLS (29) | Describe | Cluster |  |
| CREATE_ACLS (30) | Alter | Cluster |  |
| DELETE_ACLS (31) | Alter | Cluster |  |
| DESCRIBE_CONFIGS (32) | DescribeConfigs | Cluster | Nếu yêu cầu cấu hình broker, broker sẽ kiểm tra quyền ở cấp cluster. |
| DESCRIBE_CONFIGS (32) | DescribeConfigs | Topic | Nếu yêu cầu cấu hình topic, broker sẽ kiểm tra quyền ở cấp topic. |
| ALTER_CONFIGS (33) | AlterConfigs | Cluster | Nếu thay đổi cấu hình broker, broker sẽ kiểm tra quyền ở cấp cluster. |
| ALTER_CONFIGS (33) | AlterConfigs | Topic | Nếu thay đổi cấu hình topic, broker sẽ kiểm tra quyền ở cấp topic. |
| ALTER_REPLICA_LOG_DIRS (34) | Alter | Cluster |  |
| DESCRIBE_LOG_DIRS (35) | Describe | Cluster | Một response rỗng sẽ được trả về khi phân quyền thất bại. |
| SASL_AUTHENTICATE (36) |  |  | SASL_AUTHENTICATE là một phần của quá trình xác thực, vì vậy không thể áp dụng bất kỳ hình thức phân quyền nào ở đây. |
| CREATE_PARTITIONS (37) | Alter | Topic |  |
| CREATE_DELEGATION_TOKEN (38) |  |  | Việc tạo delegation token có quy tắc riêng, xem mục Xác thực bằng Delegation Token. |
| CREATE_DELEGATION_TOKEN (38) | CreateTokens | User | Cho phép tạo delegation token cho resource User. |
| RENEW_DELEGATION_TOKEN (39) |  |  | Việc gia hạn delegation token có quy tắc riêng, xem mục Xác thực bằng Delegation Token. |
| EXPIRE_DELEGATION_TOKEN (40) |  |  | Việc làm hết hạn delegation token có quy tắc riêng, xem mục Xác thực bằng Delegation Token. |
| DESCRIBE_DELEGATION_TOKEN (41) | Describe | DelegationToken | Việc describe delegation token có quy tắc riêng, xem mục Xác thực bằng Delegation Token. |
| DESCRIBE_DELEGATION_TOKEN (41) | DescribeTokens | User | Cho phép describe các delegation token của resource User. |
| DELETE_GROUPS (42) | Delete | Group |  |
| ELECT_PREFERRED_LEADERS (43) | ClusterAction | Cluster |  |
| INCREMENTAL_ALTER_CONFIGS (44) | AlterConfigs | Cluster | Nếu thay đổi cấu hình broker, broker sẽ kiểm tra quyền ở cấp cluster. |
| INCREMENTAL_ALTER_CONFIGS (44) | AlterConfigs | Topic | Nếu thay đổi cấu hình topic, broker sẽ kiểm tra quyền ở cấp topic. |
| ALTER_PARTITION_REASSIGNMENTS (45) | Alter | Cluster |  |
| LIST_PARTITION_REASSIGNMENTS (46) | Describe | Cluster |  |
| OFFSET_DELETE (47) | Delete | Group |  |
| OFFSET_DELETE (47) | Read | Topic |  |
| DESCRIBE_CLIENT_QUOTAS (48) | DescribeConfigs | Cluster |  |
| ALTER_CLIENT_QUOTAS (49) | AlterConfigs | Cluster |  |
| DESCRIBE_USER_SCRAM_CREDENTIALS (50) | Describe | Cluster |  |
| ALTER_USER_SCRAM_CREDENTIALS (51) | Alter | Cluster |  |
| VOTE (52) | ClusterAction | Cluster |  |
| BEGIN_QUORUM_EPOCH (53) | ClusterAction | Cluster |  |
| END_QUORUM_EPOCH (54) | ClusterAction | Cluster |  |
| DESCRIBE_QUORUM (55) | Describe | Cluster |  |
| ALTER_PARTITION (56) | ClusterAction | Cluster |  |
| UPDATE_FEATURES (57) | Alter | Cluster |  |
| ENVELOPE (58) | ClusterAction | Cluster |  |
| FETCH_SNAPSHOT (59) | ClusterAction | Cluster |  |
| DESCRIBE_CLUSTER (60) | Describe | Cluster |  |
| DESCRIBE_PRODUCERS (61) | Read | Topic |  |
| BROKER_REGISTRATION (62) | ClusterAction | Cluster |  |
| BROKER_HEARTBEAT (63) | ClusterAction | Cluster |  |
| UNREGISTER_BROKER (64) | Alter | Cluster |  |
| DESCRIBE_TRANSACTIONS (65) | Describe | TransactionalId |  |
| LIST_TRANSACTIONS (66) | Describe | TransactionalId |  |
| ALLOCATE_PRODUCER_IDS (67) | ClusterAction | Cluster |  |
| CONSUMER_GROUP_HEARTBEAT (68) | Read | Group |  |
| CONSUMER_GROUP_DESCRIBE (69) | Describe | Group |  |
| CONTROLLER_REGISTRATION (70) | ClusterAction | Cluster |  |
| GET_TELEMETRY_SUBSCRIPTIONS (71) |  |  | Không thực hiện kiểm tra phân quyền nào cho request này. |
| PUSH_TELEMETRY (72) |  |  | Không thực hiện kiểm tra phân quyền nào cho request này. |
| ASSIGN_REPLICAS_TO_DIRS (73) | ClusterAction | Cluster |  |
| LIST_CONFIG_RESOURCES (74) | DescribeConfigs | Cluster |  |
| DESCRIBE_TOPIC_PARTITIONS (75) | Describe | Topic |  |
| SHARE_GROUP_HEARTBEAT (76) | Read | Group |  |
| SHARE_GROUP_DESCRIBE (77) | Describe | Group |  |
| SHARE_FETCH (78) | Read | Group |  |
| SHARE_FETCH (78) | Read | Topic |  |
| SHARE_ACKNOWLEDGE (79) | Read | Group |  |
| SHARE_ACKNOWLEDGE (79) | Read | Topic |  |
| INITIALIZE_SHARE_GROUP_STATE (83) | ClusterAction | Cluster |  |
| READ_SHARE_GROUP_STATE (84) | ClusterAction | Cluster |  |
| WRITE_SHARE_GROUP_STATE (85) | ClusterAction | Cluster |  |
| DELETE_SHARE_GROUP_STATE (86) | ClusterAction | Cluster |  |
| READ_SHARE_GROUP_STATE_SUMMARY (87) | ClusterAction | Cluster |  |
| STREAMS_GROUP_HEARTBEAT (88) | Read | Group |  |
| STREAMS_GROUP_HEARTBEAT (88) | Describe | Topic | Bắt buộc với tất cả source topic và internal topic được dùng trong topology của group. |
| STREAMS_GROUP_HEARTBEAT (88) | Create | Topic | Bắt buộc với tất cả internal topic, để broker tự động tạo internal topic. Không bắt buộc nếu internal topic đã tồn tại. |
| STREAMS_GROUP_DESCRIBE (89) | Describe | Group |  |
| STREAMS_GROUP_DESCRIBE (89) | Describe | Topic | Bắt buộc với tất cả source topic và internal topic được dùng trong topology của group. |
| DESCRIBE_SHARE_GROUP_OFFSETS (90) | Describe | Group | Để describe thông tin offset của một partition trong share group, ứng dụng phải có quyền trên group và topic. Quyền truy cập Group được kiểm tra trước, sau đó đến topic. |
| DESCRIBE_SHARE_GROUP_OFFSETS (90) | Describe | Topic |  |
| ALTER_SHARE_GROUP_OFFSETS (91) | Read | Group | Để thay đổi thông tin offset của một partition trong share group, ứng dụng phải có quyền trên group và topic. Quyền truy cập Group được kiểm tra trước, sau đó đến topic. |
| ALTER_SHARE_GROUP_OFFSETS (91) | Read | Topic |  |
| DELETE_SHARE_GROUP_OFFSETS (92) | Delete | Group | Để xóa thông tin offset của một topic trong share group, ứng dụng phải có quyền trên group và topic. Quyền truy cập Group được kiểm tra trước, sau đó đến topic. |
| DELETE_SHARE_GROUP_OFFSETS (92) | Read | Topic |  |
| UNREGISTER_CONTROLLER (94) | Alter | Cluster |  |

---

Trang trước: [Xác thực bằng SASL](04-authentication-using-sasl.md) · Trang tiếp theo: [Bổ sung bảo mật vào cluster đang chạy](06-incorporating-security-features-in-a-running-cluster.md)
