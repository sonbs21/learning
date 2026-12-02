# Tham số cấu hình (Configuration Parameters)

> Nguồn: <https://redis.io/docs/latest/develop/data-types/timeseries/configuration/>
> Redis time series hỗ trợ nhiều tham số cấu hình.

## Redis Open Source - đặt tham số cấu hình (Redis Open Source - set configuration parameters)

Trước Redis 8 trong Redis Open Source (phiên bản 8.0), mọi tham số cấu hình time series đều là tham số lúc nạp (load-time).
Dùng một trong các cách sau để đặt giá trị cho các tham số cấu hình lúc nạp:

- Truyền chúng làm đối số dòng lệnh sau đối số `loadmodule` khi khởi động `redis-server`:

  `redis-server --loadmodule ./{modulename}.so [OPT VAL]...`

- Thêm chúng làm đối số cho chỉ thị (directive) `loadmodule` trong file cấu hình (ví dụ `redis.conf`):

  `loadmodule ./{modulename}.so [OPT VAL]...`

- Dùng lệnh `MODULE LOAD path [arg [arg ...]]`.

- Dùng lệnh `MODULE LOADEX path [CONFIG name value [CONFIG name value ...]] [ARGS args [args ....]]`.

Kể từ Redis 8.0, phần lớn tham số cấu hình time series là tham số lúc chạy (runtime).
Dù bạn vẫn có thể đặt tham số runtime lúc nạp, dùng lệnh `CONFIG` của Redis dễ hơn và hoạt động giống như với các tham số cấu hình runtime của Redis.

Điều này có nghĩa là:

- `CONFIG SET parameter value [parameter value ...] `

  Đặt một hoặc nhiều tham số cấu hình.

- `CONFIG GET parameter [parameter ...]`

  Đọc giá trị hiện tại của một hoặc nhiều tham số.

- `CONFIG REWRITE`

  Ghi lại file cấu hình Redis (ví dụ file `redis.conf`) để phản ánh các thay đổi cấu hình.

Kể từ Redis 8.0, bạn có thể chỉ định trực tiếp tham số cấu hình time series trong file cấu hình Redis giống như với các tham số cấu hình Redis.

Một khi giá trị được đặt bằng `CONFIG SET` hoặc được thêm thủ công vào file cấu hình, nó sẽ ghi đè các giá trị đặt bằng `--loadmodule`, `loadmodule`, `MODULE LOAD` hoặc `MODULE LOADEX`.

Trong cluster, bạn phải chạy `CONFIG SET` và `CONFIG REWRITE` riêng trên từng node.

Trong Redis 8.0, tên mới cho các tham số cấu hình time series được giới thiệu để thống nhất cách đặt tên với các tham số cấu hình Redis.
Bạn phải dùng tên mới khi dùng lệnh `CONFIG`.

Xem thêm [Cấu hình Redis (Redis configuration)](https://redis.io/docs/latest/operate/oss_and_stack/management/config).

## Các tham số cấu hình time series (Time series configuration parameters)

| Tên tham số<br />(phiên bản < 8.0) | Tên tham số<br />(phiên bản &#8805; 8.0) | Lúc chạy (Run-time) | Redis<br />Software | Redis<br />Cloud |
| :------- | :------- | :------- | :------- | :------- |
| CHUNK_SIZE_BYTES     | [ts-chunk-size-bytes](https://redis.io/docs/latest/develop/data-types/timeseries/configuration/#chunk_size_bytes--ts-chunk-size-bytes)    | :white_check_mark:   | <span title="Supported">&#x2705; Supported</span><br /><span><br /></span> | <span title="Supported">&#x2705; Flexible & Annual</span><br /><span title="Not supported"><nobr>&#x274c; Free & Fixed</nobr></span> |
| COMPACTION_POLICY    | [ts-compaction-policy](https://redis.io/docs/latest/develop/data-types/timeseries/configuration/#compaction_policy--ts-compaction-policy) | :white_check_mark:   | <span title="Supported">&#x2705; Supported</span><br /><span><br /></span> | <span title="Supported">&#x2705; Flexible & Annual</span><br /><span title="Not supported"><nobr>&#x274c; Free & Fixed</nobr></span> |
| DUPLICATE_POLICY     | [ts-duplicate-policy](https://redis.io/docs/latest/develop/data-types/timeseries/configuration/#duplicate_policy--ts-duplicate-policy)    | :white_check_mark:   | <span title="Supported">&#x2705; Supported</span><br /><span><br /></span> | <span title="Supported">&#x2705; Flexible & Annual</span><br /><span title="Not supported"><nobr>&#x274c; Free & Fixed</nobr></span> |
| RETENTION_POLICY     | [ts-retention-policy](https://redis.io/docs/latest/develop/data-types/timeseries/configuration/#retention_policy--ts-retention-policy)    | :white_check_mark:   | <span title="Supported">&#x2705; Supported</span><br /><span><br /></span> | <span title="Supported">&#x2705; Flexible & Annual</span><br /><span title="Not supported"><nobr>&#x274c; Free & Fixed</nobr></span> |
| ENCODING             | [ts-encoding](https://redis.io/docs/latest/develop/data-types/timeseries/configuration/#encoding--ts-encoding)                            | :white_check_mark:   | <span title="Supported">&#x2705; Supported</span><br /><span><br /></span> | <span title="Supported">&#x2705; Flexible & Annual</span><br /><span title="Not supported"><nobr>&#x274c; Free & Fixed</nobr></span> |
| IGNORE_MAX_TIME_DIFF | [ts-ignore-max-time-diff](https://redis.io/docs/latest/develop/data-types/timeseries/configuration/#ignore_max_time_diff--ts-ignore-max-time-diff-and-ignore_max_val_diff--ts-ignore-max-val-diff) | :white_check_mark:   |||
| IGNORE_MAX_VAL_DIFF  | [ts-ignore-max-val-diff](https://redis.io/docs/latest/develop/data-types/timeseries/configuration/#ignore_max_time_diff--ts-ignore-max-time-diff-and-ignore_max_val_diff--ts-ignore-max-val-diff)  | :white_check_mark:   |||
| NUM_THREADS          | [ts-num-threads](https://redis.io/docs/latest/develop/data-types/timeseries/configuration/#num_threads--ts-num-threads)                   | :white_large_square: | <span title="Supported">&#x2705; Supported</span><br /><span><br /></span> | <span title="Not Supported">&#x274c; Flexible & Annual</span><br /><span title="Not supported"><nobr>&#x274c; Free & Fixed</nobr></span> |
| [OSS_GLOBAL_PASSWORD](https://redis.io/docs/latest/develop/data-types/timeseries/configuration/#oss_global_password)  | Deprecated (không dùng nữa) từ v8.0       | :white_check_mark:   |||

---

### CHUNK_SIZE_BYTES / ts-chunk-size-bytes

Kích thước cấp phát ban đầu, tính bằng byte, cho phần dữ liệu của mỗi chunk mới. Các chunk thực tế có thể tiêu tốn nhiều bộ nhớ hơn.
Thay đổi giá trị này không ảnh hưởng tới các chunk đã có.

Kiểu (Type): integer

Khoảng hợp lệ (Valid range): `[48 .. 1048576]`; phải là bội số của 8

#### Thứ tự ưu tiên (Precedence order)

Vì kích thước chunk có thể được cung cấp ở nhiều cấp khác nhau, thứ tự ưu tiên thực tế của kích thước chunk là:

1. Chính sách cấp key, được đặt bằng đối số tuỳ chọn `CHUNK_SIZE` của [`TS.CREATE`](https://redis.io/docs/latest/commands/ts.create) và [`TS.ALTER`](https://redis.io/docs/latest/commands/ts.alter).
1. Tham số cấu hình `ts-chunk-size-bytes`.
1. Giá trị mặc định cố định trong code: `4096`

#### Ví dụ (Example)

Đặt kích thước chunk mặc định là 1024 byte:

Phiên bản < 8.0:

```
$ redis-server --loadmodule ./redistimeseries.so CHUNK_SIZE_BYTES 1024
```

Phiên bản >= 8.0:

```
redis> CONFIG SET ts-chunk-size-bytes 1024
```

### COMPACTION_POLICY / ts-compaction-policy

Các compaction rule mặc định cho các key mới được tạo bằng [`TS.ADD`](https://redis.io/docs/latest/commands/ts.add), [`TS.INCRBY`](https://redis.io/docs/latest/commands/ts.incrby) và [`TS.DECRBY`](https://redis.io/docs/latest/commands/ts.decrby).

Kiểu (Type): string

Lưu ý rằng tham số cấu hình này không ảnh hưởng tới các key bạn tạo bằng [`TS.CREATE`](https://redis.io/docs/latest/commands/ts.create). Để hiểu lý do, hãy xét tình huống sau: Giả sử bạn định nghĩa một chính sách compaction mặc định nhưng sau đó muốn tạo thủ công thêm một compaction rule (bằng [`TS.CREATERULE`](https://redis.io/docs/latest/commands/ts.createrule)), việc này yêu cầu bạn trước tiên phải tạo một key đích rỗng (bằng `TS.CREATE`). Cách làm này tạo ra một vấn đề: chính sách compaction mặc định sẽ khiến Redis tự động tạo các compaction không mong muốn cho key đích.

Mỗi rule được ngăn cách bằng dấu chấm phẩy (`;`), mỗi rule gồm nhiều field được ngăn cách bằng dấu hai chấm (`:`):

* Kiểu tổng hợp (Aggregation type): Một trong các giá trị sau:

  | Aggregator | Mô tả (Description)                                              |
  | ---------- | ---------------------------------------------------------------- |
  | `avg`      | Trung bình cộng của mọi giá trị                                  |
  | `sum`      | Tổng của mọi giá trị                                             |
  | `min`      | Giá trị nhỏ nhất                                                 |
  | `max`      | Giá trị lớn nhất                                                 |
  | `range`    | Hiệu giữa giá trị cao nhất và thấp nhất                          |
  | `count`    | Số giá trị                                                       |
  | `first`    | Giá trị có timestamp nhỏ nhất trong bucket                       |
  | `last`     | Giá trị có timestamp lớn nhất trong bucket                       |
  | `std.p`    | Độ lệch chuẩn tổng thể (population) của các giá trị              |
  | `std.s`    | Độ lệch chuẩn mẫu (sample) của các giá trị                       |
  | `var.p`    | Phương sai tổng thể của các giá trị                              |
  | `var.s`    | Phương sai mẫu của các giá trị                                   |
  | `twa`      | Trung bình có trọng số theo thời gian của mọi giá trị (từ v1.8)  |

* Độ dài của mỗi bucket thời gian - một số kèm đơn vị thời gian (Ví dụ cho một phút: `1M`, `60s` hoặc `60000m`)

    * m - mili giây
    * s - giây
    * M - phút
    * h - giờ
    * d - ngày

* Thời gian lưu giữ (retention) - một số kèm đơn vị thời gian (Ví dụ cho một phút: `1M`, `60s` hoặc `60000m`)

    * m - mili giây
    * s - giây
    * M - phút
    * h - giờ
    * d - ngày

  `0m`, `0s`, `0M`, `0h` hoặc `0d` nghĩa là không hết hạn.

* (Từ v1.8):

  Tuỳ chọn: Căn chỉnh bucket thời gian - một số kèm đơn vị thời gian (Ví dụ cho một phút: `1M`, `60s` hoặc `60000m`)

    * m - mili giây
    * s - giây
    * M - phút
    * h - giờ
    * d - ngày

  Đảm bảo có một bucket bắt đầu đúng tại _alignTimestamp_ sau Epoch và căn chỉnh mọi bucket khác theo đó. Giá trị mặc định: 0 (căn theo Epoch). Ví dụ: nếu _bucketDuration_ là 24 giờ, đặt _alignTimestamp_ là `6h` (6 giờ sau Epoch) sẽ đảm bảo khung thời gian của mỗi bucket là [06:00 .. 06:00).

> [!WARNING]
> Trong môi trường cluster, nếu bạn đặt tham số cấu hình này, bạn phải dùng [hash tag](https://redis.io/docs/latest/operate/oss_and_stack/reference/cluster-spec#hash-tags) cho mọi tên key time series. Điều này đảm bảo Redis sẽ tạo mỗi compaction trong cùng hash slot với key nguồn của nó. Nếu không, hệ thống có thể không nén được dữ liệu mà không hiển thị bất kỳ thông báo lỗi nào.

Khi một chính sách compaction được định nghĩa, các compaction rule được tự động tạo cho các time series mới được tạo, và tên key compaction sẽ là:

* Nếu căn chỉnh bucket thời gian bằng 0:

   _key_agg_dur_ trong đó _key_ là key của time series nguồn, _agg_ là aggregator (viết hoa), và _dur_ là độ dài bucket tính bằng mili giây. Ví dụ: `key_SUM_60000`.

* Nếu căn chỉnh bucket thời gian khác 0:

   _key_agg_dur_aln_ trong đó _key_ là key của time series nguồn, _agg_ là aggregator (viết hoa), _dur_ là độ dài bucket tính bằng mili giây, và _aln_ là căn chỉnh bucket thời gian tính bằng mili giây. Ví dụ: `key_SUM_60000_1000`.

#### Thứ tự ưu tiên (Precedence order)

1. Tham số cấu hình `ts-compaction-policy`.
1. Không có compaction rule nào.

#### Ví dụ về rule (Example rules)

- `max:1M:1h` - Tổng hợp bằng `max` trên các cửa sổ một phút và giữ lại giờ gần nhất
- `twa:1d:0m:360M` - Tổng hợp theo ngày [06:00 .. 06:00) bằng `twa`; không hết hạn

#### Ví dụ (Example)

Đặt một chính sách compaction gồm 5 compaction rule:

Phiên bản < 8.0:

```
$ redis-server --loadmodule ./redistimeseries.so COMPACTION_POLICY max:1m:1h;min:10s:5d:10d;last:5M:10m;avg:2h:10d;avg:3d:100d
```

Phiên bản >= 8.0:

```
redis> CONFIG SET ts-compaction-policy max:1m:1h;min:10s:5d:10d;last:5M:10m;avg:2h:10d;avg:3d:100d
```

### DUPLICATE_POLICY / ts-duplicate-policy

Chính sách mặc định để xử lý việc chèn ([`TS.ADD`](https://redis.io/docs/latest/commands/ts.add) và [`TS.MADD`](https://redis.io/docs/latest/commands/ts.madd)) nhiều mẫu có cùng timestamp, với một trong các giá trị sau:

  | policy     | Mô tả (description)                                              |
  | ---------- | ---------------------------------------------------------------- |
  | `BLOCK`    | Bỏ qua mọi giá trị mới được báo và trả về lỗi                     |
  | `FIRST`    | Bỏ qua mọi giá trị mới được báo                                   |
  | `LAST`     | Ghi đè bằng giá trị mới được báo                                  |
  | `MIN`      | Chỉ ghi đè nếu giá trị nhỏ hơn giá trị hiện có                    |
  | `MAX`      | Chỉ ghi đè nếu giá trị lớn hơn giá trị hiện có                    |
  | `SUM`      | Nếu đã có mẫu trước đó, cộng mẫu mới vào nó để giá trị cập nhật bằng (cũ + mới). Nếu chưa có mẫu trước đó, đặt giá trị cập nhật bằng giá trị mới. |

Giá trị mặc định được áp dụng cho mỗi time series mới lúc tạo.

Kiểu (Type): string

#### Thứ tự ưu tiên (Precedence order)

Vì chính sách trùng lặp có thể được cung cấp ở nhiều cấp khác nhau, thứ tự ưu tiên thực tế của chính sách trùng lặp là:

1. Đối số tuỳ chọn `ON_DUPLICATE_POLICY` của [`TS.ADD`](https://redis.io/docs/latest/commands/ts.add).
1. Chính sách cấp key, được đặt bằng đối số tuỳ chọn `DUPLICATE_POLICY` của [`TS.CREATE`](https://redis.io/docs/latest/commands/ts.create) và [`TS.ALTER`](https://redis.io/docs/latest/commands/ts.alter).
1. Tham số cấu hình `ts-duplicate-policy`.
1. Giá trị mặc định cố định trong code: `BLOCK`

### RETENTION_POLICY / ts-retention-policy

Thời gian lưu giữ mặc định, tính bằng mili giây, cho các key mới được tạo.

Thời gian lưu giữ là tuổi tối đa của các mẫu so với timestamp cao nhất được báo, tính theo từng key. Các mẫu hết hạn chỉ dựa trên chênh lệch giữa timestamp của chúng và các timestamp được truyền vào các lời gọi [`TS.ADD`](https://redis.io/docs/latest/commands/ts.add), [`TS.MADD`](https://redis.io/docs/latest/commands/ts.madd), [`TS.INCRBY`](https://redis.io/docs/latest/commands/ts.incrby) và [`TS.DECRBY`](https://redis.io/docs/latest/commands/ts.decrby) tiếp theo.

Kiểu (Type): integer

Khoảng hợp lệ (Valid range): `[0 .. 9,223,372,036,854,775,807]`

Giá trị `0` nghĩa là không hết hạn.

Khi cả `COMPACTION_POLICY` / `ts-compaction-policy` và `RETENTION_POLICY` / `ts-retention-policy` đều được chỉ định, thời gian lưu giữ của các compaction mới được tạo sẽ theo thời gian lưu giữ chỉ định trong `COMPACTION_POLICY` / `ts-compaction-policy`.

#### Thứ tự ưu tiên (Precedence order)

Vì thời gian lưu giữ có thể được cung cấp ở nhiều cấp khác nhau, thứ tự ưu tiên thực tế của thời gian lưu giữ là:

1. Thời gian lưu giữ cấp key, được đặt bằng đối số tuỳ chọn `RETENTION` của [`TS.CREATE`](https://redis.io/docs/latest/commands/ts.create) và [`TS.ALTER`](https://redis.io/docs/latest/commands/ts.alter).
1. Tham số cấu hình `ts-retention-policy`.
1. Không lưu giữ giới hạn (không hết hạn).

#### Ví dụ (Example)

Đặt thời gian lưu giữ mặc định là 300 ngày:

Phiên bản < 8.0:

```
$ redis-server --loadmodule ./redistimeseries.so RETENTION_POLICY 25920000000
```

Phiên bản >= 8.0:

```
redis> CONFIG SET ts-retention-policy 25920000000
```

### ENCODING / ts-encoding

Lưu ý: Trước v1.6 tham số cấu hình này có tên `CHUNK_TYPE`.

Encoding chunk mặc định cho các compaction được tự động tạo khi [ts-compaction-policy](https://redis.io/docs/latest/develop/data-types/timeseries/configuration/#ts-compaction-policy) được cấu hình.

Kiểu (Type): string

Giá trị hợp lệ (Valid values): `COMPRESSED`, `UNCOMPRESSED`

#### Thứ tự ưu tiên (Precedence order)

1. Tham số cấu hình `ts-encoding`.
1. Giá trị mặc định cố định trong code: `COMPRESSED`

#### Ví dụ (Example)

Đặt encoding mặc định là `UNCOMPRESSED`:

Phiên bản < 8.0:

```
$ redis-server --loadmodule ./redistimeseries.so ENCODING UNCOMPRESSED
```

Phiên bản >= 8.0:

```
redis> CONFIG SET ts-encoding UNCOMPRESSED
```

### IGNORE_MAX_TIME_DIFF / ts-ignore-max-time-diff and IGNORE_MAX_VAL_DIFF / ts-ignore-max-val-diff

Giá trị mặc định cho các key mới được tạo.

Kiểu (Types):
- `ts-ignore-max-time-diff`: integer
- `ts-ignore-max-val-diff`: double

Khoảng hợp lệ (Valid ranges):
- `ts-ignore-max-time-diff`: `[0 .. 9,223,372,036,854,775,807]`
- `ts-ignore-max-val-diff`: `[0 .. 1.7976931348623157e+308]`

Nhiều cảm biến báo dữ liệu theo chu kỳ. Thường thì chênh lệch giữa giá trị đo được và giá trị đo trước đó là không đáng kể, và liên quan tới nhiễu ngẫu nhiên hoặc giới hạn về độ chính xác của phép đo. Trong những tình huống như vậy, có thể tốt hơn là không thêm phép đo mới vào time series.

Một mẫu mới được coi là trùng lặp và bị bỏ qua nếu thoả các điều kiện sau:

1. Time series không phải là một compaction.
1. `ts-duplicate-policy` của time series là `LAST`.
1. Mẫu được thêm theo thứ tự (`timestamp ≥ max_timestamp`).
1. Chênh lệch giữa timestamp hiện tại và timestamp trước đó (`timestamp - max_timestamp`) nhỏ hơn hoặc bằng `ts-ignore-max-time-diff`.
1. Giá trị tuyệt đối của chênh lệch giữa giá trị hiện tại và giá trị tại timestamp lớn nhất trước đó (`abs(value - value_at_max_timestamp`) nhỏ hơn hoặc bằng `ts-ignore-max-val-diff`.

trong đó `max_timestamp` là timestamp của mẫu có timestamp lớn nhất trong time series, và `value_at_max_timestamp` là giá trị tại `max_timestamp`.

#### Thứ tự ưu tiên (Precedence order)

1. Các tham số cấu hình `ts-ignore-max-time-diff` và `ts-ignore-max-val-diff`.
1. Giá trị mặc định cố định trong code: `0` và `0.0`.

#### Ví dụ (Example)

Phiên bản < 8.0:

```
$ redis-server --loadmodule ./redistimeseries.so IGNORE_MAX_TIME_DIFF 10 IGNORE_MAX_VAL_DIFF 0.1
```

Phiên bản >= 8.0:

```
redis> CONFIG SET ts-ignore-max-time-diff 10 ts-ignore-max-val-diff 0.1
```

### NUM_THREADS / ts-num-threads

Số thread tối đa trên mỗi shard cho các truy vấn xuyên key khi dùng chế độ cluster ([`TS.MRANGE`](https://redis.io/docs/latest/commands/ts.mrange), [`TS.MREVRANGE`](https://redis.io/docs/latest/commands/ts.mrevrange), [`TS.MGET`](https://redis.io/docs/latest/commands/ts.mget) và [`TS.QUERYINDEX`](https://redis.io/docs/latest/commands/ts.queryindex)). Giá trị phải lớn hơn hoặc bằng `1`. Lưu ý rằng tăng giá trị này có thể làm tăng hoặc giảm hiệu năng!

Kiểu (Type): integer

Khoảng hợp lệ (Valid range): `[1..16]`

Mặc định trên Redis Open Source: `3`

Mặc định trên Redis Software: Được đặt theo gói (plan), và tự động cập nhật khi bạn thay đổi gói.

Mặc định trên Redis Cloud:
- Flexible & Annual: Được đặt theo gói
- Free & Fixed: `1`

#### Ví dụ (Example)

Phiên bản < 8.0:

```
$ redis-server --loadmodule ./redistimeseries.so NUM_THREADS 3
```

Phiên bản >= 8.0:

```
redis> redis-server --loadmodule ./redistimeseries.so ts-num-threads 3
```

### OSS_GLOBAL_PASSWORD

Trước phiên bản 8.0, khi dùng time series trong cluster, bạn phải đặt tham số cấu hình `OSS_GLOBAL_PASSWORD` trên mọi node của cluster. Kể từ phiên bản 8.0, Redis không còn dùng tham số này và bỏ qua nó nếu có. Redis giờ dùng một cơ chế bí mật dùng chung (shared secret) mới để gửi các lệnh nội bộ giữa các node của cluster.
