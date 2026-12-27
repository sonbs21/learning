# Tham số cấu hình (Configuration Parameters)

> Nguồn: <https://redis.io/docs/latest/develop/data-types/probabilistic/configuration/>
> Các cấu trúc dữ liệu xác suất của Redis hỗ trợ nhiều tham số cấu hình.

> [!NOTE]
> Kể từ Redis 8 trong Redis Open Source (Redis 8), các tham số cấu hình cho cấu trúc dữ liệu xác suất được đặt theo các cách sau:
> * Lúc nạp (load time) thông qua file `redis.conf` của bạn.
> * Lúc chạy (run time, nếu áp dụng được) bằng lệnh [`CONFIG SET`](https://redis.io/docs/latest/commands/config-set).
>
> Ngoài ra, Redis 8 lưu bền (persist) các tham số cấu hình xác suất giống như mọi tham số cấu hình khác (ví dụ bằng lệnh [`CONFIG REWRITE`](https://redis.io/docs/latest/commands/config-rewrite)).


## Các tham số cấu hình cấu trúc dữ liệu xác suất của Redis (Redis probabilistic data structure configuration parameters)

Bảng sau tóm tắt những tham số cấu hình Bloom filter nào có thể đặt lúc chạy, cùng mức tương thích với Redis Software và Redis Cloud.

| Tên tham số<br />(phiên bản < 8.0) | Tên tham số<br />(phiên bản &#8805; 8.0) | Lúc chạy (Run-time) | Redis<br />Software | Redis<br />Cloud |
| :------- | :------- | :------- | :------- | :------- |
| ERROR_RATE         | [bf-error-rate](https://redis.io/docs/latest/develop/data-types/probabilistic/configuration/#bf-error-rate)             | :white_check_mark: | <span title="Supported">&#x2705; Supported</span><br /><span><br /></span> | <span title="Supported">&#x2705; Flexible & Annual</span><br /><span title="Not supported"><nobr>&#x274c; Free & Fixed</nobr></span> |
|                    | [bf-expansion-factor](https://redis.io/docs/latest/develop/data-types/probabilistic/configuration/#bf-expansion-factor) | :white_check_mark: |||
| INITIAL_SIZE       | [bf-initial-size](https://redis.io/docs/latest/develop/data-types/probabilistic/configuration/#bf-initial-size)         | :white_check_mark: | <span title="Supported">&#x2705; Supported</span><br /><span><br /></span> | <span title="Supported">&#x2705; Flexible & Annual</span><br /><span title="Not supported"><nobr>&#x274c; Free & Fixed</nobr></span> |

Bảng sau tóm tắt những tham số cấu hình Cuckoo filter nào có thể đặt lúc chạy, cùng mức tương thích với Redis Software và Redis Cloud.

| Tên tham số<br />(phiên bản < 8.0) | Tên tham số<br />(phiên bản &#8805; 8.0) | Lúc chạy (Run-time) | Redis<br />Software | Redis<br />Cloud |
| :------- | :------- | :------- | :------- | :------- |
|                    | [cf-bucket-size](https://redis.io/docs/latest/develop/data-types/probabilistic/configuration/#cf-bucket-size)           | :white_check_mark: |||
|                    | [cf-initial-size](https://redis.io/docs/latest/develop/data-types/probabilistic/configuration/#cf-initial-size)         | :white_check_mark: |||
|                    | [cf-expansion-factor](https://redis.io/docs/latest/develop/data-types/probabilistic/configuration/#cf-expansion-factor) | :white_check_mark: |||
| CF_MAX_EXPANSIONS  | [cf-max-expansions](https://redis.io/docs/latest/develop/data-types/probabilistic/configuration/#cf-max-expansions)     | :white_check_mark: | <span title="Supported">&#x2705; Supported</span><br /><span><br /></span> | <span title="Supported">&#x2705; Flexible & Annual</span><br /><span title="Not supported"><nobr>&#x274c; Free & Fixed</nobr></span> |
|                    | [cf-max-iterations](https://redis.io/docs/latest/develop/data-types/probabilistic/configuration/#cf-max-iterations)     | :white_check_mark: |||

> [!NOTE]
> Tên tham số của Redis Open Source phiên bản < 8.0, dù đã bị deprecated (không khuyến khích dùng nữa), vẫn sẽ được hỗ trợ trong Redis 8.

Xem thêm [Cấu hình Redis (Redis configuration)](https://redis.io/docs/latest/operate/oss_and_stack/management/config).

---

> [!WARNING]
> Một filter luôn nên được định kích thước theo sức chứa dự kiến và tỷ lệ lỗi mong muốn.
> Việc dùng nhóm lệnh `INSERT` với các giá trị mặc định chỉ nên áp dụng trong trường hợp có nhiều filter nhỏ và dự kiến phần lớn chúng sẽ giữ kích thước quanh mức mặc định.
> Không tối ưu filter cho mục đích sử dụng của nó sẽ dẫn tới suy giảm hiệu năng và hiệu quả sử dụng bộ nhớ.

## Tham số mặc định cho Bloom filter (Default parameters for Bloom filters)

### bf-error-rate

Tỷ lệ false positive mặc định cho Bloom filter.

Kiểu (Type): double

Khoảng hợp lệ (Valid range): `(0 .. 1)`. Dù khoảng hợp lệ là `(0 .. 1)` (tương ứng tỷ lệ false positive từ `> 0%` tới `< 100%`), mọi giá trị lớn hơn `0.25` đều được xử lý như `0.25`.

Mặc định (Default): `0.01`

### bf-expansion-factor

Được thêm từ v8.0.0.

Hệ số mở rộng (expansion factor) cho Bloom filter.

Kiểu (Type): integer

Khoảng hợp lệ (Valid range): `[0 .. 32768]`.

Mặc định (Default): `2`

### bf-initial-size

Sức chứa ban đầu cho Bloom filter.

Kiểu (Type): integer

Khoảng hợp lệ (Valid range): `[1 .. 1048576]`

Mặc định (Default): `100`

## Tham số mặc định cho Cuckoo filter (Default parameters for Cuckoo filters)

### cf-bucket-size

Được thêm từ v8.0.0.

Số phần tử trong mỗi bucket của Cuckoo filter.

Kiểu (Type): integer

Khoảng hợp lệ (Valid range): `[1 .. 255]`

Mặc định (Default): `2`

### cf-initial-size

Được thêm từ v8.0.0.

Sức chứa ban đầu của Cuckoo filter.

Kiểu (Type): integer

Khoảng hợp lệ (Valid range): `[2*cf-bucket-size .. 1048576]`

Mặc định (Default): `1024`

### cf-expansion-factor

Được thêm từ v8.0.0.

Hệ số mở rộng cho Cuckoo filter.

Kiểu (Type): integer

Khoảng hợp lệ (Valid range): `[0 .. 32768]`

Mặc định (Default): `1`

### cf-max-expansions

Số lần mở rộng tối đa cho Cuckoo filter.

Kiểu (Type): integer

Khoảng hợp lệ (Valid range): `[1 .. 65535]`

Mặc định (Default): `32`

### cf-max-iterations

Được thêm từ v8.0.0

Số vòng lặp tối đa cho Cuckoo filter.

Kiểu (Type): integer

Khoảng hợp lệ (Valid range): `[1 .. 65535]`

Mặc định (Default): `20`

## Đặt tham số cấu hình khi nạp module (đã deprecated) (Setting configuration parameters on module load (deprecated))

Các cách này bị deprecated kể từ Redis 8.

Việc đặt tham số cấu hình lúc nạp được thực hiện bằng cách thêm các đối số sau đối số `--loadmodule` khi khởi động server từ dòng lệnh, hoặc sau chỉ thị (directive) `loadmodule` trong file cấu hình Redis. Ví dụ:

Trong [redis.conf](https://redis.io/docs/latest/operate/oss_and_stack/management/config):

```sh
loadmodule ./redisbloom.so [OPT VAL]...
```

Từ [Redis CLI](https://redis.io/docs/latest/develop/tools/cli), dùng lệnh [MODULE LOAD](https://redis.io/docs/latest/commands/module-load):

```
127.0.0.6379> MODULE LOAD redisbloom.so [OPT VAL]...
```

Từ dòng lệnh:

```sh
$ redis-server --loadmodule ./redisbloom.so [OPT VAL]...
```
