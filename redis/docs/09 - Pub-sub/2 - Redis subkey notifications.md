# Redis subkey notifications (Thông báo subkey)

> Nguồn: <https://redis.io/docs/latest/develop/pubsub/subkeyspace-notifications/>
> Theo dõi thay đổi của từng subkey riêng lẻ theo thời gian thực

Subkey notifications, được bổ sung trong Redis 8.8, mở rộng hệ thống [keyspace notification](https://redis.io/docs/latest/develop/pubsub/keyspace-notifications) sẵn có của Redis để bao gồm cả key, subkey (ví dụ: field đối với hash, member đối với set, path đối với JSON document, và element đối với array) và loại event.

Với keyspace notifications tiêu chuẩn, khi một field của hash bị thay đổi qua [`HSET`](https://redis.io/docs/latest/commands/hset), [`HDEL`](https://redis.io/docs/latest/commands/hdel), hoặc [`HEXPIRE`](https://redis.io/docs/latest/commands/hexpire), subscriber nhận được tên key và loại event nhưng không biết cụ thể những field nào bị ảnh hưởng. Subkey notifications giải quyết vấn đề này bằng cách đưa tên các field bị ảnh hưởng vào payload của message. Điều tương tự cũng áp dụng cho các member của set bị thay đổi bởi các lệnh hết hạn member của set như [`SEXPIRE`](https://redis.io/docs/latest/commands/sexpire).

Subkey notifications được gửi qua các Pub/Sub channel và độc lập với các channel keyspace/keyevent notification tiêu chuẩn. Bật subkey notifications **không** tự động bật keyspace notifications tiêu chuẩn, và ngược lại.

Lưu ý: Redis Pub/Sub là *fire and forget* (bắn rồi quên). Nếu Pub/Sub client của bạn mất kết nối rồi kết nối lại sau đó, tất cả event được gửi trong khoảng thời gian mất kết nối sẽ bị mất.

### Các channel notification (Notification channels)

Có bốn loại channel mới, mỗi loại phù hợp với một kiểu subscribe khác nhau:

| Định dạng channel | Payload |
|---|---|
| `__subkeyspace@<db>__:<key>` | `<event>\|<len>:<subkey>[,...]` |
| `__subkeyevent@<db>__:<event>` | `<key_len>:<key>\|<len>:<subkey>[,...]` |
| `__subkeyspaceitem@<db>__:<key>\n<subkey>` | `<event>` |
| `__subkeyspaceevent@<db>__:<event>\|<key>` | `<len>:<subkey>[,...]` |

**Lý do thiết kế (Design rationale):**

- **Subkeyspace** (`__subkeyspace@<db>__:<key>`): Subscribe vào một key cụ thể; mỗi message chứa loại event và tên các subkey.
- **Subkeyevent** (`__subkeyevent@<db>__:<event>`): Subscribe vào một loại event cụ thể; mỗi message chứa tên key và tên các subkey.
- **Subkeyspaceitem** (`__subkeyspaceitem@<db>__:<key>\n<subkey>`): Subscribe vào một tổ hợp key và tên subkey cụ thể; mỗi message chứa loại event.
- **Subkeyspaceevent** (`__subkeyspaceevent@<db>__:<event>|<key>`): Subscribe vào một tổ hợp event và key cụ thể; mỗi message chứa tên các subkey.

Các subkey trong payload được mã hoá theo định dạng có tiền tố độ dài (length-prefixed) (`<len>:<subkey>`) để hỗ trợ tên subkey binary-safe, có thể chứa các ký tự phân cách.

**Các cơ chế bảo vệ (Safeguards):**

- Các event có tên chứa `|` sẽ bị bỏ qua đối với channel `__subkeyspace` và `__subkeyspaceevent`, để tránh nhập nhằng khi parse.
- Các key chứa `\n` sẽ bị bỏ qua đối với channel `__subkeyspaceitem`, vì ký tự xuống dòng là ký tự phân cách giữa key và subkey.
- Subkey event chỉ được publish khi có ít nhất một subkey.

### Cấu hình (Configuration)

Subkey notifications được điều khiển bởi chuỗi cấu hình `notify-keyspace-events` sẵn có. Bốn ký tự cờ mới được bổ sung:

```
S     Subkeyspace events, publish với tiền tố __subkeyspace@<db>__.
T     Subkeyevent events, publish với tiền tố __subkeyevent@<db>__.
I     Subkeyspaceitem events, publish với tiền tố __subkeyspaceitem@<db>__.
V     Subkeyspaceevent events, publish với tiền tố __subkeyspaceevent@<db>__.
h     Các lệnh Hash.
s     Các lệnh Set.
```

Các cờ này **độc lập** với các cờ ở mức key sẵn có (`K`, `E`, v.v.). Bạn có thể bật bất kỳ tổ hợp nào. Tuy nhiên, Redis chỉ gửi subkey event cho những kiểu dữ liệu mà cờ nhóm (class flag) tương ứng cũng được bật: `h` cho hash, `s` cho set, hoặc `A` cho tất cả các kiểu. Ví dụ, để chỉ bật channel subkeyspace và subkeyevent cho hash:

```
$ redis-cli config set notify-keyspace-events STh
```

Để bật cả bốn loại subkey channel cho hash và set:

```
$ redis-cli config set notify-keyspace-events STIVhs
```

### Các lệnh sinh ra subkey notification (Commands emitting subkey notifications)

Các lệnh hash và set sau sinh ra subkey notification. Các lệnh set khác, bao gồm [`SADD`](https://redis.io/docs/latest/commands/sadd), [`SREM`](https://redis.io/docs/latest/commands/srem), và [`SMOVE`](https://redis.io/docs/latest/commands/smove), chỉ sinh ra event ở mức key.

| Lệnh | Event | Subkey được đưa vào |
|---|---|---|
| [`HSET`](https://redis.io/docs/latest/commands/hset) / [`HMSET`](https://redis.io/docs/latest/commands/hmset) | `hset` | Tất cả các field được set |
| [`HSETNX`](https://redis.io/docs/latest/commands/hsetnx) | `hset` | Field đó (chỉ khi nó thực sự được set) |
| [`HDEL`](https://redis.io/docs/latest/commands/hdel) | `hdel` | Tất cả các field bị xoá |
| [`HGETDEL`](https://redis.io/docs/latest/commands/hgetdel) | `hdel` / `hexpired` | Các field bị xoá hoặc bị hết hạn theo kiểu lazy |
| [`HGETEX`](https://redis.io/docs/latest/commands/hgetex) | `hexpire` / `hpersist` / `hdel` / `hexpired` | Các field bị ảnh hưởng, theo từng loại event |
| [`HINCRBY`](https://redis.io/docs/latest/commands/hincrby) | `hincrby` | Field đó |
| [`HINCRBYFLOAT`](https://redis.io/docs/latest/commands/hincrbyfloat) | `hincrbyfloat` | Field đó |
| [`HEXPIRE`](https://redis.io/docs/latest/commands/hexpire) / [`HPEXPIRE`](https://redis.io/docs/latest/commands/hpexpire) / [`HEXPIREAT`](https://redis.io/docs/latest/commands/hexpireat) / [`HPEXPIREAT`](https://redis.io/docs/latest/commands/hpexpireat) | `hexpire` | Các field có TTL được cập nhật |
| [`HPERSIST`](https://redis.io/docs/latest/commands/hpersist) | `hpersist` | Các field đã được persist |
| [`HSETEX`](https://redis.io/docs/latest/commands/hsetex) | `hset` / `hdel` / `hexpire` / `hexpired` | Các field bị ảnh hưởng, theo từng loại event |
| Subkey hết hạn (active hoặc lazy) | `hexpired` | Tất cả các field đã hết hạn, gom vào một notification duy nhất |
| [`SADDEX`](https://redis.io/docs/latest/commands/saddex) | `sadd` / `srem` / `sexpire` | Các member bị ảnh hưởng, theo từng loại event |
| [`SEXPIRE`](https://redis.io/docs/latest/commands/sexpire) / [`SPEXPIRE`](https://redis.io/docs/latest/commands/spexpire) / [`SEXPIREAT`](https://redis.io/docs/latest/commands/sexpireat) / [`SPEXPIREAT`](https://redis.io/docs/latest/commands/spexpireat) | `sexpire` / `srem` | Các member có TTL được cập nhật, hoặc các member bị xoá do TTL bằng 0 hoặc thời điểm trong quá khứ |
| [`SPERSIST`](https://redis.io/docs/latest/commands/spersist) | `spersist` | Các member đã được persist |
| Member của set hết hạn (active hoặc lazy) | `sexpired` | Các member đã hết hạn |

### Theo dõi event theo thời gian thực (Watching events in real time)

Để quan sát subkey notifications, hãy bật các loại channel mong muốn và dùng `redis-cli` để subscribe bằng một glob pattern:

```
$ redis-cli config set notify-keyspace-events STh
$ redis-cli --csv psubscribe '__subkey*'
Reading messages... (press Ctrl-C to quit)
"psubscribe","__subkey*",1
```

Sau đó, ở một terminal khác, chạy một lệnh:

```
$ redis-cli hset myhash field1 val1 field2 val2
```

Bạn sẽ thấy các message tương tự như sau:

```
"pmessage","__subkey*","__subkeyspace@0__:myhash","hset|6:field1,6:field2"
"pmessage","__subkey*","__subkeyevent@0__:hset","6:myhash|6:field1,6:field2"
```
