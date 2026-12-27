# Policy (Policies)

> Nguồn: <https://www.rabbitmq.com/docs/policies>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Phần lớn cấu hình của RabbitMQ nằm trong [file cấu hình](../02-configuration/02-00-configure.md), nhưng một số thứ không hợp với việc dùng file cấu hình:

 * Nếu chúng cần giống nhau trên mọi node trong cluster
 * Nếu chúng dễ thay đổi lúc chạy

Trong RabbitMQ, các giá trị như vậy được lưu dưới dạng [tham số runtime](./04-02-parameters.md). Policy là một ví dụ về cách dùng tham số runtime.

Hướng dẫn này tập trung vào policy và operator policy.

<a id="why"></a>
## Vì sao có policy (Why Policies Exist)

> **Mẹo (tip)**
>
> Policy là cơ chế khai báo (declarative) để cấu hình một số thuộc tính nhất định cho các nhóm queue, stream, exchange. Chúng được thiết kế cho các tham số có thể thay đổi lúc chạy.

> **Lưu ý (note)**
>
> Vì loại queue (stream) được đặt lúc khai báo và không đổi được, theo thiết kế không thể dùng policy để cấu hình loại queue. Để chỉ định loại queue (stream), dùng [đối số tùy chọn](../../how-to-use-rabbitmq/03-queues/03-00-queues.md#optional-arguments).

Policy là cơ chế khai báo, có phạm vi [virtual host](../02-configuration/02-03-vhosts.md), để cấu hình (và cấu hình lại) động các [đối số tùy chọn](../../how-to-use-rabbitmq/03-queues/03-00-queues.md#optional-arguments) cho queue, exchange, stream và một số plugin (cụ thể là [federation](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md)).

### Policy so với đối số tùy chọn do ứng dụng đặt (Policies vs. The Optional Arguments Set by Applications)

Trước khi giải thích policy là gì và dùng thế nào, nên giải thích vì sao chúng được đưa vào RabbitMQ.

Ngoài các thuộc tính bắt buộc (vd. `durable` hoặc `exclusive`), queue và exchange trong RabbitMQ có các [đối số tùy chọn](../../how-to-use-rabbitmq/03-queues/03-00-queues.md#optional-arguments), đôi khi gọi là `x-arguments`.

Các đối số đó do client cung cấp khi khai báo queue (exchange) và điều khiển nhiều tính năng tùy chọn, như [giới hạn độ dài queue](../../how-to-use-rabbitmq/03-queues/03-04-maxlength.md) hoặc [TTL](../../how-to-use-rabbitmq/03-queues/03-03-ttl.md).

Các thuộc tính do client điều khiển ở một số giao thức mà RabbitMQ hỗ trợ nhìn chung hoạt động tốt, nhưng có thể thiếu linh hoạt: cập nhật giá trị TTL hoặc tham số mirroring theo cách đó đòi hỏi thay đổi ứng dụng, triển khai lại và khai báo lại queue (kéo theo việc xóa queue). Ngoài ra, không có cách nào điều khiển các đối số bổ sung cho cả nhóm queue và exchange. Policy được đưa vào để giải quyết các vấn đề trên.

Một policy khớp với một hoặc nhiều queue theo tên (bằng một mẫu biểu thức chính quy) và nối định nghĩa của nó (một map các đối số tùy chọn) vào x-arguments của các queue khớp. Nói cách khác, có thể cấu hình x-arguments cho nhiều queue cùng lúc bằng một policy, và cập nhật tất cả cùng lúc bằng cách cập nhật định nghĩa policy.

Trong các phiên bản RabbitMQ hiện đại, tập tính năng điều khiển được bằng policy không giống với tập tính năng điều khiển được bằng đối số do client cung cấp.

<a id="how-policies-work"></a>
### Policy hoạt động thế nào (How Policies Work)

Các thuộc tính chính của policy là

* name: có thể là bất cứ thứ gì, nhưng nên dùng tên ASCII không có dấu cách
* pattern: biểu thức chính quy khớp với một hoặc nhiều tên queue (exchange). Có thể dùng biểu thức chính quy bất kỳ.
* definition: tập các cặp khóa/giá trị (hình dung như tài liệu JSON) sẽ được đưa vào map đối số tùy chọn của các queue và exchange khớp
* [độ ưu tiên của policy](#priorities) dùng để xác định policy nào được áp dụng cho một queue hoặc exchange nếu nhiều policy khớp tên của nó

Policy tự động khớp với exchange và queue, và góp phần quyết định hành vi của chúng. Mỗi exchange hoặc queue có tối đa một policy khớp (xem [Kết hợp định nghĩa policy](#combining-policy-definitions) dưới đây), và mỗi policy khi đó đưa một tập cặp khóa-giá trị (định nghĩa policy) vào các queue (exchange) khớp.

Policy có thể chỉ khớp queue thuộc một loại cụ thể, mọi queue, chỉ exchange, hoặc mọi queue và exchange. Điều này được điều khiển bằng cờ `apply-to` khi tạo policy.

Policy có thể thay đổi bất cứ lúc nào. Khi định nghĩa policy được cập nhật, tác dụng của nó lên các exchange và queue khớp được áp dụng lại. Thường việc này xảy ra tức thì, nhưng với queue rất bận có thể mất một chút thời gian (chẳng hạn vài giây).

Policy được khớp và áp dụng mỗi khi một exchange hoặc queue được tạo, không chỉ khi policy được tạo.

Có thể dùng policy để cấu hình

 * [federation](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md)
 * [alternate exchange](../../how-to-use-rabbitmq/01-publishing-messages/01-07-ae.md)
 * [dead lettering](../../how-to-use-rabbitmq/03-queues/03-06-dlx.md),
 * [TTL cho từng queue](../../how-to-use-rabbitmq/03-queues/03-03-ttl.md)
 * [giới hạn độ dài queue](../../how-to-use-rabbitmq/03-queues/03-04-maxlength.md)

 và các tính năng khác.

### Những gì không thể đặt bằng policy (What Cannot Be Set Using a Policy)

Một số đối số tùy chọn không cấu hình được bằng policy. Chúng điều khiển các thiết lập không đổi được lúc chạy. Hai ví dụ chính là:

 * Loại của queue
 * [Số mức ưu tiên tối đa](../../how-to-use-rabbitmq/03-queues/03-07-priority.md) của classic queue (quorum queue luôn có dải cố định 32 mức, cũng không cấu hình được bằng policy)

Các giá trị đó cố ý không cấu hình được bằng policy: giá trị của chúng được cố định lúc khai báo queue.

<a id="defining"></a>
## Cách định nghĩa policy (How to Define a Policy)

Ví dụ định nghĩa một policy:

**rabbitmqctl với bash**

```bash
rabbitmqctl set_policy federate-me \
    "^federated\." '{"federation-upstream-set":"all"}' \
    --priority 1 \
    --apply-to exchanges
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin policies declare \
    --name "federate-me" \
    --pattern "^federated\." \
    --definition '{"federation-upstream-set":"all"}' \
    --priority 1 \
    --apply-to "exchanges"
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat set_policy federate-me ^
    "^federated\." "{""federation-upstream-set"":""all""}" ^
    --priority 1 ^
    --apply-to exchanges
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe policies declare ^
    --name "federate-me" ^
    --pattern "^federated\." ^
    --definition "{""federation-upstream-set"":""all""}" ^
    --priority 1 ^
    --apply-to "exchanges"
```

**HTTP API**

```ini
PUT /api/policies/%2f/federate-me
    {"pattern": "^federated\.",
     "definition": {"federation-upstream-set":"all"},
     "priority": 1,
    "apply-to": "exchanges"}
```

**Management UI**

1. Vào `Admin` > `Policies` > `Add / update a policy`.
2. Nhập tên policy (như "federated") ở ô Name, mẫu (như "^federated\\.") ở ô Pattern, và chọn loại thực thể (trong ví dụ này là exchange) mà policy áp dụng bằng danh sách thả xuống `Apply to`.
3. Nhập "federation-upstream-set" = "all" (hoặc tên một upstream cụ thể) ở dòng đầu cạnh `Policy`.
4. Bấm `Add policy`.

> **Nguy hiểm (danger)**
>
> Khi nhiều policy khớp một thực thể và đều có độ ưu tiên bằng nhau, policy có hiệu lực được chọn không xác định trước. **Nên tránh các trường hợp như vậy** bằng cách chú ý tới độ ưu tiên mà các policy dùng.

Ví dụ này khớp giá trị `"all"` với khóa `"federation-upstream-set"` cho mọi exchange có tên bắt đầu bằng `"federated."` trong virtual host `"/"`.

Đối số `"pattern"` là biểu thức chính quy dùng để khớp tên exchange hoặc queue.

Trường hợp có hơn một policy khớp được một exchange hoặc queue, policy có độ ưu tiên lớn nhất được áp dụng.

Đối số `"apply-to"` có thể là một trong các giá trị sau:

* `"exchanges"`, chỉ áp dụng cho exchange
* `"queues"`, áp dụng cho mọi loại queue, gồm cả stream
* `"classic_queues"`, chỉ áp dụng cho classic queue
* `"quorum_queues"`, chỉ áp dụng cho quorum queue
* `"streams"`, chỉ áp dụng cho stream
* `"all"`, áp dụng cho mọi exchange và queue (gồm cả stream)

Thiết lập `"apply-to"` và `"priority"` là tùy chọn. Giá trị mặc định lần lượt là `"all"` và `"0"`.

<a id="priorities"></a>
### Độ ưu tiên của policy (Policy Priorities)

**Mẫu** của policy được khớp với **tên** exchange và queue để xác định policy nào (nếu có) sẽ đưa một tập cặp khóa-giá trị (định nghĩa của policy đó) vào [đối số tùy chọn](../../how-to-use-rabbitmq/03-queues/03-00-queues.md#optional-arguments) của các queue (exchange) khớp.

**Tối đa một policy khớp** với một queue hoặc exchange. Vì nhiều policy có thể khớp cùng một tên, cần một cơ chế để giải quyết xung đột giữa các policy. Cơ chế này gọi là độ ưu tiên của policy. Mỗi policy có một độ ưu tiên bằng số đi kèm. Có thể chỉ định độ ưu tiên khi khai báo policy. Nếu không cung cấp tường minh, dùng độ ưu tiên 0 (rất thấp).

> **Quan trọng (important)**
>
> **Tối đa một policy khớp** với một queue hoặc exchange. Các policy khớp được sắp xếp theo độ ưu tiên và policy có độ ưu tiên cao nhất sẽ có hiệu lực.
>
> Giá trị cao hơn nghĩa là ưu tiên cao hơn: policy có độ ưu tiên 10 lấn át policy có độ ưu tiên 8, và cả hai lấn át độ ưu tiên mặc định 0.

> **Nguy hiểm (danger)**
>
> Khi nhiều policy khớp một thực thể và đều có độ ưu tiên bằng nhau, policy có hiệu lực được chọn không xác định trước. **Nên tránh các trường hợp như vậy** bằng cách chú ý tới độ ưu tiên mà các policy dùng.

Các policy khớp được sắp xếp theo độ ưu tiên và policy có độ ưu tiên cao nhất sẽ có hiệu lực.

Khi nhiều policy khớp một thực thể và đều có độ ưu tiên bằng nhau, policy có hiệu lực được chọn không xác định trước. **Nên tránh các trường hợp như vậy** bằng cách chú ý tới độ ưu tiên mà các policy dùng.

<a id="combining-policy-definitions"></a>
### Kết hợp định nghĩa policy (Combining Policy Definitions)

Trong một số trường hợp, ta có thể muốn áp dụng hơn một định nghĩa policy cho một tài nguyên. Ví dụ ta cần một queue vừa được federate vừa có TTL cho message. Tại một thời điểm, tối đa một policy áp dụng cho một tài nguyên, nhưng ta có thể áp dụng nhiều định nghĩa trong policy đó.

> **Mẹo (tip)**
>
> Xem thêm [Cập nhật policy](#updating) dưới đây.

Định nghĩa policy federation đòi hỏi chỉ định một *upstream set*, nên ta cần khóa `federation-upstream-set` trong định nghĩa. Mặt khác, để định nghĩa một số queue có bật TTL, ta cũng cần định nghĩa các khóa liên quan tới TTL cho policy. Định nghĩa policy chỉ là một đối tượng JSON và có thể kết hợp nhiều khóa trong cùng một định nghĩa policy.

Ví dụ:

**rabbitmqctl với bash**

```bash
rabbitmqctl set_policy ttl-fed \
    "^tf\." '{"federation-upstream-set":"all", "message-ttl":60000}' \
    --priority 1 \
    --apply-to queues
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin policies declare \
    --name 'ttl-fed' \
    --definition '{"federation-upstream-set":"all", "message-ttl":60000}' \
    --pattern '^tf\.' \
    --priority 1 \
    --apply-to 'queues'
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl set_policy ttl-fed ^
    "^tf\." "{""federation-upstream-set"":""all"", ""message-ttl"":60000}" ^
    --priority 1 ^
    --apply-to queues
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe policies declare ^
    --name "ttl-fed" ^
    --definition "{""federation-upstream-set"":""all"", ""message-ttl"":60000}" ^
    --pattern "^tf\." ^
    --priority 1 ^
    --apply-to "queues"
```

**HTTP API**

```ini
PUT /api/policies/%2f/ttl-fed
    {"pattern": "^tf\.",
    "definition": {"federation-upstream-set":"all", "message-ttl":60000},
    "priority": 1,
    "apply-to": "queues"}
```

**Management UI**

1. Vào `Admin` > `Policies` > `Add / update a policy`.
2. Nhập tên policy (như "federated") ở ô Name, mẫu (như "^federated\\.") ở ô Pattern, và chọn loại thực thể (trong ví dụ này là queue) mà policy áp dụng bằng danh sách thả xuống `Apply to`.
3. Nhập "federation-upstream-set" = "all" (hoặc tên một upstream cụ thể) ở dòng đầu cạnh `Policy`.
4. Bấm `Add policy`.

Khi làm vậy, mọi queue khớp mẫu "^tf\\\\." sẽ được áp dụng `"federation-upstream-set"` và các định nghĩa policy còn lại.

<a id="deleting"></a>
## Xóa policy (Deleting a Policy)

Có thể xóa policy bằng `rabbitmqctl clear_policy` hoặc `rabbitmqadmin policies delete`.

**rabbitmqctl với bash**

```bash
rabbitmqctl clear_policy --vhost "vh.1" "policy.name"
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin --vhost "vh.1" policies delete --name "policy.name"
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat clear_policy --vhost "vh.1" "policy.name"
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe --vhost "vh.1" policies delete --name "policy.name"
```

**HTTP API**

```ini
DELETE /api/policies/vh.1/policy.name
```

**Management UI**

1. Vào `Admin` > `Policies` > bấm vào policy cần xóa.
2. Bấm "Delete this policy"
3. Xác nhận thao tác.

<a id="override"></a>
## Khai báo override (policy ghi đè tạm thời) (Declaring an Override (a Temporary Overriding Policy))

Có thể dùng [`rabbitmqadmin`](../01-cli/01-01-management-cli.md) để khai báo một override, tức policy ghi đè.

Đây là policy áp dụng cho cùng tập đối tượng (vd. queue) như một policy hiện có, nhưng chứa định nghĩa khác và có độ ưu tiên cao hơn (chính xác là cao hơn 100).

Policy ghi đè được thiết kế để tồn tại ngắn hạn, ví dụ để bật queue federation ở giai đoạn cuối của một cuộc [di chuyển cluster Blue/Green](https://www.rabbitmq.com/docs/blue-green-upgrade).

Ví dụ sau dùng `rabbitmqadmin policies declare_override` để ghi đè policy tên "pol.1" và đưa vào một khóa liên quan tới [queue federation](../../how-to-use-rabbitmq/06-plugins/06-03-federated-queues.md).

**rabbitmqadmin với bash**

```bash
rabbitmqadmin --vhost 'vh.1' policies declare_override --name 'pol.1' --definition '{"federation-upstream-set": "all"}'
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe --vhost "vh.1" policies declare_override --name "pol.1" --definition "{""federation-upstream-set"": ""all""}"
```

Override thêm tiền tố `"overrides."` vào tên policy gốc và cắt kết quả ở 255 byte, là giới hạn độ dài tên policy.

Xóa policy ghi đè không khác gì xóa policy bất kỳ. Dùng `rabbitmqadmin policies delete --name [override policy name]`

**rabbitmqadmin với bash**

```bash
rabbitmqadmin --vhost 'vh.1' policies delete --name 'overrides.pol.1'
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe --vhost "vh.1" policies delete --name "overrides.pol.1"
```

<a id="blanket"></a>
## Khai báo policy bao trùm (Declaring a Blanket Policy)

Policy bao trùm là policy áp dụng cho mọi queue không được policy khác áp dụng. Theo định nghĩa, các policy như vậy khớp mọi tên.

Để bảo đảm nó không ảnh hưởng tới policy khác, policy bao trùm dùng độ ưu tiên âm.

Có thể khai báo policy bao trùm bằng `rabbitmqctl` với mẫu `.*` và độ ưu tiên âm, nhưng [`rabbitmqadmin` v2](../01-cli/01-01-management-cli.md) có lệnh riêng để khai báo các policy chuyên biệt này:

**rabbitmqadmin với bash**

```bash
# This queue will match all objects in the vh.1 virtual host, that are not matched by another policy.
# To that end, it uses a negative priority and '.*' for the pattern.
rabbitmqadmin --vhost 'vh.1' policies declare_blanket \
    --name 'blanket.queues' \
    --apply-to 'queues' \
    --definition '{"federation-upstream-set": "all"}'
```

**rabbitmqadmin với PowerShell**

```PowerShell
# This queue will match all objects in the vh.1 virtual host, that are not matched by another policy.
# To that end, it uses a negative priority and '.*' for the pattern.
rabbitmqadmin.exe --vhost "vh.1" policies declare_blanket ^
    --name "blanket.queues" ^
    --apply-to "queues" ^
    --definition "{""federation-upstream-set"": ""all""}"
```

Policy bao trùm thường mang tính tạm thời và dùng cho mục đích cụ thể, như bật [queue federation](../../how-to-use-rabbitmq/06-plugins/06-03-federated-queues.md) trong lúc di chuyển [kiểu Blue-Green Deployment](https://www.rabbitmq.com/docs/blue-green-upgrade) từ cluster này sang cluster khác.

<a id="updating"></a>
## Cập nhật policy (Updating Policies)

Có thể cập nhật policy bằng cách khai báo lại nó với định nghĩa, độ ưu tiên, v.v. khác. Việc này đòi hỏi người vận hành có định nghĩa đầy đủ của policy.

Cách khác, [`rabbitmqadmin` v2](../01-cli/01-01-management-cli.md) có các lệnh sửa được định nghĩa policy, khai báo policy ghi đè và policy bao trùm.

<a id="redefining"></a>
### Định nghĩa lại policy (Policy Redefinition)

Nếu biết định nghĩa đầy đủ của policy, [định nghĩa lại](#defining) nó với định nghĩa đã cập nhật và (tùy chọn) độ ưu tiên mới nhưng giữ nguyên tên gốc sẽ cập nhật policy đó.

> **Quan trọng (important)**
>
> Các thiết lập mới sẽ mất một lát mới có tác dụng lên queue, stream và exchange, nhất là với cluster có số lượng lớn thực thể (chẳng hạn hàng nghìn).

<a id="deleting-keys"></a>
### Xóa khóa khỏi định nghĩa policy (Deleting Policy Definition Keys)

Để xóa một hoặc nhiều khóa khỏi định nghĩa policy, dùng [`rabbitmqadmin policies delete_definition_keys`](../01-cli/01-01-management-cli.md):

**rabbitmqadmin với bash**

```bash
# removes all keys related to classic queue mirroring (that feature was removed in RabbitMQ 4.x)
# from the definition of a policy named "cq.policies.1" in virtual host vh-1
rabbitmqadmin --vhost "vh-1" policies delete_definition_keys --name "cq.policies.1" --definition-keys "ha-mode,ha-params,ha-promote-on-shutdown,ha-promote-on-failure,ha-sync-mode,ha-sync-batch-size"
```

**rabbitmqadmin với PowerShell**

```PowerShell
# removes all keys related to classic queue mirroring (that feature was removed in RabbitMQ 4.x)
# from the definition of a policy named "cq.policies.1" in virtual host vh-1
rabbitmqadmin.exe --vhost "vh-1" policies delete_definition_keys --name "cq.policies.1" --definition-keys "ha-mode,ha-params,ha-promote-on-shutdown,ha-promote-on-failure,ha-sync-mode,ha-sync-batch-size"
```

Tham số `--definitions-keys` nhận một khóa định nghĩa hoặc danh sách khóa phân cách bằng dấu phẩy.

Để thực hiện cùng thao tác trên mọi policy trong một virtual host, dùng [`rabbitmqadmin policies delete_definition_keys_from_all_in`](../01-cli/01-01-management-cli.md):

```bash
# removes all keys related to classic queue mirroring (that feature was removed in RabbitMQ 4.x)
# from all policy definitions in virtual host vh-1
rabbitmqadmin --vhost "vh-1" policies delete_definition_keys_from_all_in --definition-keys "ha-mode,ha-params,ha-promote-on-shutdown,ha-promote-on-failure,ha-sync-mode,ha-sync-batch-size"
```

<a id="patching"></a>
### Cập nhật một phần định nghĩa policy (Partially Updating Policy Definition)

[`rabbitmqadmin policies patch`](../01-cli/01-01-management-cli.md) là lệnh cập nhật được policy bằng một định nghĩa không đầy đủ, ví dụ để thêm [khóa `max-length`](../../how-to-use-rabbitmq/03-queues/03-04-maxlength.md) vào một policy hiện có:

**rabbitmqadmin với bash**

```bash
rabbitmqadmin policies patch \
    --name "cq.pol.1" \
    --definition '{"max-length": 1000000}'
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe policies patch ^
    --name "cq.pol.1" ^
    --definition "{""max-length"": 1000000}"
```

Đối tượng `--definition` mới được gộp vào định nghĩa policy hiện có.

Trong ví dụ sau, policy hiện có tên `queues.pol.1` trong virtual host mặc định (`/`) được cập nhật để bật [queue federation](../../how-to-use-rabbitmq/06-plugins/06-03-federated-queues.md) tới mọi upstream đã cấu hình cho các queue khớp, mà không ảnh hưởng tới phần còn lại của định nghĩa policy:

**rabbitmqadmin với bash**

```bash
rabbitmqadmin policies patch \
    --name "queues.pol.1" \
    --definition '{"federation-upstream-set":"all"}'
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe policies patch ^
    --name "cq.pol.1" ^
    --definition '{"federation-upstream-set":"all""}"
```

<a id="operator-policies"></a>
## Operator policy (Operator Policies)

<a id="why-operator-policies-exist"></a>
### Khác biệt so với policy thông thường (Difference From Regular Policies)

Đôi khi người vận hành cần áp đặt một số policy nhất định. Ví dụ, có thể muốn bắt buộc [TTL của queue](../../how-to-use-rabbitmq/03-queues/03-03-ttl.md) mà vẫn để user khác quản lý policy. Operator policy cho phép điều đó.

Operator policy rất giống policy thông thường nhưng định nghĩa của chúng được dùng khác đi. Chúng được gộp với định nghĩa policy thông thường trước khi kết quả được áp dụng cho các queue khớp.

Vì operator policy có thể bất ngờ thay đổi thuộc tính queue, kéo theo các giả định và ngữ nghĩa của ứng dụng, chúng bị giới hạn chỉ ở một số đối số:

| | Classic | Quorum | Stream |
|---|:---:|:---:|:---:|
| **delivery-limit** | | ✓ | |
| **expires** | ✓ | ✓ | |
| **max-in-memory-bytes** | | ✓ | |
| **max-in-memory-length** | | ✓ | |
| **max-length** | ✓ | ✓ | |
| **max-length-bytes** | ✓ | ✓ | ✓ |
| **message-ttl** | ✓ | ✓ | |
| **overflow** | ✓ | ✓ | |
| **target-group-size** | | ✓ | |

<a id="operator-policy-conflicts"></a>
### Giải quyết xung đột với policy thông thường (Conflict Resolution with Regular Policies)

Một operator policy và một policy thông thường có thể chứa cùng khóa trong định nghĩa. Khi đó, giá trị thận trọng hơn được chọn làm giá trị có hiệu lực. Ví dụ, nếu định nghĩa operator policy khớp đặt `max-length` là 50 và định nghĩa policy thông thường khớp dùng giá trị 100, giá trị 50 được dùng. Tuy nhiên nếu giá trị của policy thông thường là 20, nó được dùng. Vì vậy operator policy không đơn thuần ghi đè giá trị của policy thông thường. Chúng áp đặt giới hạn nhưng cố gắng không ghi đè policy do user cung cấp khi có thể.

| | Classic | Quorum | Stream |
|---|---|---|---|
| **delivery-limit** | | giá trị nhỏ hơn | |
| **expires** | giá trị nhỏ hơn | giá trị nhỏ hơn trong hai policy; policy được ưu tiên hơn đối số của queue | |
| **max-in-memory-bytes** | | giá trị nhỏ hơn | |
| **max-in-memory-length** | | giá trị nhỏ hơn | |
| **max-length** | giá trị nhỏ hơn | giá trị nhỏ hơn | |
| **max-length-bytes** | giá trị nhỏ hơn | giá trị nhỏ hơn | giá trị nhỏ hơn trong hai policy; policy được ưu tiên hơn đối số của queue |
| **message-ttl** | giá trị nhỏ hơn | giá trị nhỏ hơn | |
| **overflow** | giá trị của operator policy | giá trị của operator policy | |
| **target-group-size** | | giá trị lớn hơn | |

Khi cùng một khóa được cung cấp bởi cả [`x-arguments` do client cung cấp](../../how-to-use-rabbitmq/03-queues/03-00-queues.md#optional-arguments) và policy của user, giá trị của client được ưu tiên. Ngoại lệ của quy tắc này là mọi thiết lập cấu hình stream cũng như `(x-)overflow` cho quorum queue, khi đó policy được ưu tiên.

Tuy nhiên nếu có dùng operator policy, nó được ưu tiên hơn cả đối số do client cung cấp. Operator policy là cơ chế bảo vệ và ghi đè giá trị do client cung cấp cũng như giá trị policy của user.

Hãy dùng operator policy để đặt rào chắn cho các tham số do ứng dụng điều khiển liên quan tới việc dùng tài nguyên (vd. mức dùng disk space cao nhất).

<a id="operator-policy-definition"></a>
### Định nghĩa operator policy (Defining Operator Policies)

Operator policy được định nghĩa rất giống policy thông thường (của user). Khi dùng `rabbitmqctl`, tên lệnh là `set_operator_policy` thay vì `set_policy`. Trong HTTP API, `/api/policies/` trong đường dẫn request trở thành `/api/operator-policies/`:

**rabbitmqctl với bash**

```bash
rabbitmqctl set_operator_policy transient-queue-ttl \
    "^amq\." '{"expires":1800000}' \
    --priority 1 \
    --apply-to queues
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin operator_policies declare \
    --name 'transient-queue-ttl' \
    --apply-to 'queues' \
    --definition '{"expires":1800000}' \
    --pattern '^amq\.' \
    --priority 1
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat set_operator_policy transient-queue-ttl ^
    "^amq\." "{""expires"": 1800000}" ^
    --priority 1 ^
    --apply-to queues
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe operator_policies declare ^
    --name "transient-queue-ttl" ^
    --apply-to "queues" ^
    --definition "{""expires"": 1800000}" ^
    --pattern "^amq\." ^
    --priority 1
```

**HTTP API**

```ini
PUT /api/operator-policies/%2f/transient-queue-ttl
                {"pattern": "^amq\.",
                 "definition": {"expires": 1800000},
                 "priority": 1,
                 "apply-to": "queues"}
```

**Management UI**

1. Vào `Admin` > `Policies` > `Add / update an operator policy`.
2. Nhập tên ("transient-queue-ttl" trong ví dụ này) ở ô Name, mẫu ("^amq\\." trong ví dụ này) ở ô `Pattern`, và chọn loại thực thể (trong ví dụ này là queue) mà policy áp dụng bằng danh sách thả xuống `Apply to`.
3. Nhập "expires" = 1800000 ở dòng đầu cạnh `Policy`.
4. Bấm `Add policy`.

> **Nguy hiểm (danger)**
>
> Khi nhiều policy khớp một thực thể và đều có độ ưu tiên bằng nhau, policy có hiệu lực được chọn không xác định trước. **Nên tránh các trường hợp như vậy** bằng cách chú ý tới độ ưu tiên mà các policy dùng.

<a id="disable-operator-policy-changes"></a>
### Cách tắt việc thay đổi operator policy (How to Disable Operator Policy Changes)

Có thể tắt việc sửa operator policy qua HTTP API và Web UI trong cấu hình. Khi đó operator policy là chỉ đọc với mọi user qua HTTP API và Web UI.

```ini
management.restrictions.operator_policy_changes.disabled = true
```

<a id="default-operator-policies"></a>
### Cấu hình sẵn operator policy mặc định cho virtual host mới (Pre-configuring Default Operator Policies for New Virtual Hosts)

Có thể cấu hình sẵn operator policy trong `rabbitmq.conf` cho các nhóm virtual host có tên khớp một mẫu. Điều này hữu ích khi virtual host được tạo động (vd. theo yêu cầu) nhưng phải có [rào chắn](../08-resource-management/08-01-limits.md) nhất quán.

```ini
## When a new virtual host with a name matching ^prod-.* is created,
## an operator policy named 'limits` will be added to it automatically.

## In this example, "limits" is the operator policy name.
default_policies.operator.limits.vhost_pattern = ^prod-.*
default_policies.operator.limits.queue_pattern = .*
default_policies.operator.limits.apply_to = queues
default_policies.operator.limits.max_length = 10000
default_policies.operator.limits.message_ttl = 86400000
```

<a id="operator-policy-updating"></a>
## Cập nhật operator policy (Updating Operator Policies)

> **Mẹo (tip)**
>
> Có thể sửa operator policy theo nhiều cách, rất giống [policy thông thường](#updating).

Có thể cập nhật operator policy bằng cách khai báo lại nó với định nghĩa, độ ưu tiên, v.v. khác. Việc này đòi hỏi người vận hành có định nghĩa đầy đủ của policy.

Cách khác, [`rabbitmqadmin` v2](../01-cli/01-01-management-cli.md) có các lệnh sửa được định nghĩa operator policy.

<a id="operator-policy-redefining"></a>
### Định nghĩa lại operator policy (Operator Policy Redefinition)

Nếu biết định nghĩa đầy đủ của policy, [định nghĩa lại](#operator-policy-definition) nó với định nghĩa đã cập nhật và (tùy chọn) độ ưu tiên mới nhưng giữ nguyên tên gốc sẽ cập nhật policy đó.

> **Quan trọng (important)**
>
> Các thiết lập mới sẽ mất một lát mới có tác dụng lên queue, stream và exchange, nhất là với cluster có số lượng lớn thực thể (chẳng hạn hàng nghìn).

<a id="operator-policy-deleting-keys"></a>
### Xóa khóa khỏi định nghĩa operator policy (Deleting Operator Policy Definition Keys)

Để xóa một hoặc nhiều khóa khỏi định nghĩa policy, dùng [`rabbitmqadmin policies delete_definition_keys`](../01-cli/01-01-management-cli.md):

**rabbitmqadmin với bash**

```bash
# removes all keys related to classic queue mirroring (that feature was removed in RabbitMQ 4.x)
# from the definition of an operator policy named "cq.policies.1" in virtual host vh-1
rabbitmqadmin --vhost "vh-1" operator_policies delete_definition_keys \
    --name "cq.op-policies.1" \
    --definition-keys "ha-mode,ha-params,ha-promote-on-shutdown,ha-promote-on-failure,ha-sync-mode,ha-sync-batch-size"
```

**rabbitmqadmin với PowerShell**

```PowerShell
# removes all keys related to classic queue mirroring (that feature was removed in RabbitMQ 4.x)
# from the definition of an operator policy named "cq.policies.1" in virtual host vh-1
rabbitmqadmin.exe --vhost "vh-1" operator_policies delete_definition_keys ^
    --name "cq.op-policies.1" ^
    --definition-keys "ha-mode,ha-params,ha-promote-on-shutdown,ha-promote-on-failure,ha-sync-mode,ha-sync-batch-size"
```

Tham số `--definitions-keys` nhận một khóa định nghĩa hoặc danh sách khóa phân cách bằng dấu phẩy.

Để thực hiện cùng thao tác trên mọi policy trong một virtual host, dùng [`rabbitmqadmin operator_policies delete_definition_keys_from_all_in`](../01-cli/01-01-management-cli.md):

```bash
# removes all keys related to classic queue mirroring (that feature was removed in RabbitMQ 4.x)
# from all operator policy definitions in virtual host vh-1
rabbitmqadmin --vhost "vh-1" operator_policies delete_definition_keys_from_all_in --definition-keys "ha-mode,ha-params,ha-promote-on-shutdown,ha-promote-on-failure,ha-sync-mode,ha-sync-batch-size"
```

<a id="operator-policy-patching"></a>
### Cập nhật một phần định nghĩa operator policy (Partially Updating Operator Policy Definition)

[`rabbitmqadmin operator_policies patch`](../01-cli/01-01-management-cli.md) là lệnh cập nhật được policy bằng một định nghĩa không đầy đủ, ví dụ để thêm [khóa `max-length`](../../how-to-use-rabbitmq/03-queues/03-04-maxlength.md) vào một policy hiện có:

**rabbitmqadmin với bash**

```bash
rabbitmqadmin operator_policies patch --name "cq.op-pol.1" --definition '{"max-length": 1000000}'
```

**rabbitmqadmin với PowerShell**

```bash
rabbitmqadmin.exe operator_policies patch --name "cq.op-pol.1" --definition "{""max-length"": 1000000}"
```

Đối tượng `--definition` mới được gộp vào định nghĩa policy hiện có.

Trong ví dụ sau, operator policy hiện có tên `queues.op-pol.1` trong virtual host mặc định (`/`) được cập nhật để đặt [khóa `message-ttl`](../../how-to-use-rabbitmq/03-queues/03-03-ttl.md) cho mọi queue khớp, mà không ảnh hưởng tới phần còn lại của định nghĩa policy:

**rabbitmqadmin với bash**

```bash
rabbitmqadmin operator_policies patch --name "queues.op-pol.1" --definition '{"message-ttl": 3600000}'
```

**rabbitmqadmin với PowerShell**

```bash
rabbitmqadmin.exe operator_policies patch --name "queues.op-pol.1" --definition "{""message-ttl"": 3600000}"
```

<a id="operator-policy-deleting"></a>
## Xóa operator policy (Deleting an Operator Policy)

Có thể xóa operator policy bằng `rabbitmqctl clear_operator_policy` hoặc `rabbitmqadmin operator_policies delete`.

**rabbitmqctl với bash**

```bash
rabbitmqctl clear_operator_policy --vhost "vh.1" "policy.name"
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin --vhost "vh.1" operator_policies delete --name "policy.name"
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat clear_operator_policy --vhost "vh.1" "policy.name"
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe --vhost "vh.1" operator_policies delete --name "policy.name"
```

**HTTP API**

```ini
DELETE /api/operator-policies/vh.1/policy.name
```

**Management UI**

1. Vào `Admin` > `Policies` > tìm operator policy cần xóa
2. Bấm "Clear" cạnh operator policy đó để xóa

<a id="troubleshooting"></a>
## Xử lý sự cố (Troubleshooting)

### Nhiều policy có độ ưu tiên xung đột (Multiple Policies Have Conflicting Priorities)

[`rabbitmqadmin` v2](../01-cli/01-01-management-cli.md) có thể liệt kê các policy có độ ưu tiên xung đột trong một virtual host cụ thể hoặc trên mọi virtual host:

**rabbitmqadmin với bash**

```bash
# lists policies with conflicting priorities in a specific virtual host
rabbitmqadmin --vhost "target.vhost" policies list_conflicting_in
```

```bash
# lists policies with conflicting priorities across all virtual hosts
rabbitmqadmin policies list_conflicting
```

**rabbitmqadmin với PowerShell**

```PowerShell
# lists policies with conflicting priorities in a specific virtual host
rabbitmqadmin.exe --vhost "target.vhost" policies list_conflicting_in
```

```PowerShell
# lists policies with conflicting priorities across all virtual hosts
rabbitmqadmin.exe policies list_conflicting
```

Cách khác, liệt kê mọi policy trong một virtual host và tự tìm các độ ưu tiên bằng nhau:

**rabbitmqctl với bash**

```bash
rabbitmqctl --vhost "target.vhost" list_policies --formatter=pretty_table
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin --vhost "target.vhost" policies list_in
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat --vhost "target.vhost" list_policies --formatter=pretty_table
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe --vhost "target.vhost" policies list_in
```

Để thu hẹp xem policy nào ảnh hưởng tới một đối tượng cụ thể, dùng `list_matching_object`:

**rabbitmqadmin với bash**

```bash
rabbitmqadmin --vhost "target.vhost" policies list_matching_object \
    --name "a.queue" \
    --type "queues"
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe --vhost "target.vhost" policies list_matching_object ^
    --name "a.queue" ^
    --type "queues"
```

Tìm mọi policy có độ ưu tiên bằng nhau. Chỉ một trong số đó áp dụng cho đối tượng khớp (queue, stream, exchange), và nên coi việc chọn là không xác định (ngẫu nhiên).

### Mẫu hoặc loại đích của policy không khớp tên hoặc loại của đối tượng (Policy Pattern or Target Type Does Not Match Object's Name or Type)

Để kiểm tra giả thuyết này, liệt kê các policy khớp với đối tượng (vd. queue) đang xét bằng [`rabbitmqadmin` v2](../01-cli/01-01-management-cli.md).

**rabbitmqadmin với bash**

```bash
# lists all policies that match a queue named "a.queue" in a virtual host named "target.vhost"
rabbitmqadmin --vhost "target.vhost" policies list_matching_object \
    --name "a.queue" \
    --type "queues"
```

**rabbitmqadmin với PowerShell**

```PowerShell
# lists all policies that match a queue named "a.queue" in a virtual host named "target.vhost"
rabbitmqadmin.exe --vhost "target.vhost" policies list_matching_object ^
    --name "a.queue" ^
    --type "queues"
```

Nếu kết quả rỗng, nghĩa là không có policy nào trong virtual host đích khớp với đối tượng đích (queue, stream, exchange).

### Policy được khai báo sai virtual host (Policy Declared in the Wrong Virtual Host)

Policy có phạm vi virtual host, tức thuộc về một virtual host cụ thể và chỉ áp dụng cho các đối tượng (queue, stream, exchange) trong virtual host đó.

Có thể vô tình khai báo policy trong virtual host mặc định. Để kiểm tra giả thuyết này, chỉ liệt kê các policy trong virtual host đích.

**rabbitmqctl với bash**

```bash
rabbitmqctl --vhost "target.vhost" list_policies --formatter=pretty_table
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin --vhost "target.vhost" policies list_in
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat --vhost "target.vhost" list_policies --formatter=pretty_table
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe --vhost "target.vhost" policies list_in
```

Nếu kết quả rỗng, nghĩa là không có policy nào được định nghĩa trong virtual host đích.
