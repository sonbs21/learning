# Redis Streams

> Nguồn: <https://redis.io/docs/latest/develop/data-types/streams/>
> Giới thiệu về Redis streams

## Chú giải các ví dụ code (Code Examples Legend)

Các ví dụ code bên dưới cho thấy cách thực hiện cùng một thao tác trong các ngôn ngữ lập trình và thư viện client khác nhau:

- **Redis CLI**: Giao diện dòng lệnh (command-line interface) cho Redis
- **C# (Synchronous)**: client đồng bộ StackExchange.Redis
- **C# (Asynchronous)**: client bất đồng bộ StackExchange.Redis
- **Go**: client go-redis
- **Java (Synchronous - Jedis)**: client đồng bộ Jedis
- **Java (Asynchronous - Lettuce)**: client bất đồng bộ Lettuce
- **Java (Reactive - Lettuce)**: client reactive/streaming Lettuce
- **JavaScript (Node.js)**: client node-redis
- **PHP**: client Predis
- **Python**: client redis-py
- **Rust (Synchronous)**: client đồng bộ redis-rs
- **Rust (Asynchronous)**: client bất đồng bộ redis-rs

Mỗi ví dụ code minh họa cùng một thao tác cơ bản trên các ngôn ngữ khác nhau. Cú pháp và pattern cụ thể thay đổi tùy theo ngôn ngữ và thư viện client, nhưng các lệnh Redis bên dưới và hành vi của chúng vẫn nhất quán.

---


### Tóm tắt các lệnh stream (Stream command summary)

**30 lệnh trong nhóm này:**

[Xem tất cả các lệnh stream](https://redis.io/commands/?group=stream)

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [XACK](https://redis.io/commands/xack/) | Trả về số message đã được member của consumer group trong một stream xác nhận (acknowledge) thành công. | O(1) cho mỗi message ID được xử lý. | 5.0.0 |
| [XACKDEL](https://redis.io/commands/xackdel/) | Xác nhận và xoá một hoặc nhiều message cho một consumer group của stream. | O(1) cho mỗi message ID được xử lý. | 8.2.0 |
| [XADD](https://redis.io/commands/xadd/) | Nối (append) một message mới vào stream. Tạo key nếu chưa tồn tại. | O(1) khi thêm một entry mới, O(N) khi trim... | 5.0.0 |
| [XAUTOCLAIM](https://redis.io/commands/xautoclaim/) | Thay đổi, hoặc giành, quyền sở hữu các message trong một consumer group, như thể các message đó được giao cho một member của consumer group. | O(1) nếu COUNT nhỏ. | 6.2.0 |
| [XCFGSET](https://redis.io/commands/xcfgset/) | Đặt các tham số cấu hình IDMP cho một stream. | O(1) | 8.6.0 |
| [XCLAIM](https://redis.io/commands/xclaim/) | Thay đổi, hoặc giành, quyền sở hữu một message trong consumer group, như thể message đó được giao cho một member của consumer group. | O(log N) với N là số message trong... | 5.0.0 |
| [XDEL](https://redis.io/commands/xdel/) | Trả về số message sau khi xoá chúng khỏi stream. | O(1) cho mỗi phần tử cần xoá trong stre... | 5.0.0 |
| [XDELEX](https://redis.io/commands/xdelex/) | Xoá một hoặc nhiều entry khỏi stream. | O(1) cho mỗi phần tử cần xoá trong stre... | 8.2.0 |
| [XGROUP](https://redis.io/commands/xgroup/) | Lệnh chứa (container) cho các lệnh consumer group. | Tùy theo subcommand. | 5.0.0 |
| [XGROUP CREATE](https://redis.io/commands/xgroup-create/) | Tạo một consumer group. | O(1) | 5.0.0 |

#### Tóm tắt các lệnh stream — phần 2 (Stream command summary (part 2))

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [XGROUP CREATECONSUMER](https://redis.io/commands/xgroup-createconsumer/) | Tạo một consumer trong một consumer group. | O(1) | 6.2.0 |
| [XGROUP DELCONSUMER](https://redis.io/commands/xgroup-delconsumer/) | Xoá một consumer khỏi consumer group. | O(1) | 5.0.0 |
| [XGROUP DESTROY](https://redis.io/commands/xgroup-destroy/) | Huỷ một consumer group. | O(N) với N là số entry trong gr... | 5.0.0 |
| [XGROUP HELP](https://redis.io/commands/xgroup-help/) | Trả về văn bản trợ giúp về các subcommand khác nhau. | O(1) | 5.0.0 |
| [XGROUP SETID](https://redis.io/commands/xgroup-setid/) | Đặt ID được giao cuối cùng (last-delivered ID) của một consumer group. | O(1) | 5.0.0 |
| [XIDMPRECORD](https://redis.io/commands/xidmprecord/) | Một lệnh nội bộ để đặt metadata IDMP trên một message đã có trong stream. | O(1) | 8.6.2 |
| [XINFO](https://redis.io/commands/xinfo/) | Lệnh chứa cho các lệnh xem thông tin nội bộ (introspection) của stream. | Tùy theo subcommand. | 5.0.0 |
| [XINFO CONSUMERS](https://redis.io/commands/xinfo-consumers/) | Trả về danh sách các consumer trong một consumer group. | O(1) | 5.0.0 |
| [XINFO GROUPS](https://redis.io/commands/xinfo-groups/) | Trả về danh sách các consumer group của một stream. | O(1) | 5.0.0 |
| [XINFO HELP](https://redis.io/commands/xinfo-help/) | Trả về văn bản trợ giúp về các subcommand khác nhau. | O(1) | 5.0.0 |

#### Tóm tắt các lệnh stream — phần 3 (Stream command summary (part 3))

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [XINFO STREAM](https://redis.io/commands/xinfo-stream/) | Trả về thông tin về một stream. | O(1) | 5.0.0 |
| [XLEN](https://redis.io/commands/xlen/) | Trả về số message trong một stream. | O(1) | 5.0.0 |
| [XNACK](https://redis.io/commands/xnack/) | Trả các message đã nhận (claimed) về lại PEL của group mà không xác nhận chúng, để chúng có thể được giao lại. | O(1) cho mỗi message ID được xử lý. | 8.8.0 |
| [XPENDING](https://redis.io/commands/xpending/) | Trả về thông tin và các entry từ danh sách entry đang chờ (pending entries list) của một consumer group. | O(N) với N là số phần tử được trả... | 5.0.0 |
| [XRANGE](https://redis.io/commands/xrange/) | Trả về các message từ một stream nằm trong một khoảng ID. | O(N) với N là số phần tử được... | 5.0.0 |
| [XREAD](https://redis.io/commands/xread/) | Trả về các message từ nhiều stream có ID lớn hơn ID được yêu cầu. Nếu không có message thì block cho tới khi có. | N/A | 5.0.0 |
| [XREADGROUP](https://redis.io/commands/xreadgroup/) | Trả về các message mới hoặc message trong lịch sử từ một stream cho một consumer trong group. Nếu không có message thì block cho tới khi có. | Với mỗi stream được nêu: O(M) với M là... | 5.0.0 |
| [XREVRANGE](https://redis.io/commands/xrevrange/) | Trả về các message từ một stream nằm trong một khoảng ID, theo thứ tự ngược. | O(N) với N là số phần tử được trả... | 5.0.0 |
| [XSETID](https://redis.io/commands/xsetid/) | Một lệnh nội bộ để nhân bản (replicate) giá trị stream. | O(1) | 5.0.0 |
| [XTRIM](https://redis.io/commands/xtrim/) | Xoá các message từ đầu stream. | O(N) với N là số entry bị loại bỏ... | 5.0.0 |



Một Redis stream là một cấu trúc dữ liệu hoạt động giống như một log chỉ ghi nối thêm (append-only log), nhưng cũng hiện thực một số thao tác để vượt qua vài giới hạn của một append-only log thông thường. Chúng gồm truy cập ngẫu nhiên trong thời gian O(1) và các chiến lược tiêu thụ phức tạp, như consumer group.
Bạn có thể dùng stream để ghi lại và đồng thời phân phối (syndicate) các sự kiện theo thời gian thực.
Ví dụ về các use case của Redis stream gồm:

* Event sourcing (ví dụ: theo dõi hành động của user, lượt click, v.v.)
* Giám sát cảm biến (ví dụ: số đo từ các thiết bị ngoài hiện trường)
* Thông báo (ví dụ: lưu bản ghi thông báo của mỗi user trong một stream riêng)

Redis sinh ra một ID duy nhất cho mỗi entry của stream.
Bạn có thể dùng các ID này để lấy lại entry tương ứng sau này, hoặc để đọc và xử lý mọi entry tiếp theo trong stream. Lưu ý rằng vì các ID này liên quan tới thời gian, các ID hiển thị ở đây có thể khác và sẽ khác với các ID bạn thấy trong instance Redis của mình.

Redis stream hỗ trợ nhiều chiến lược trim (cắt bớt, để ngăn stream tăng trưởng vô hạn) và nhiều hơn một chiến lược tiêu thụ (xem [`XREAD`](https://redis.io/docs/latest/commands/xread), [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) và [`XRANGE`](https://redis.io/docs/latest/commands/xrange)). Kể từ Redis 8.2, các lệnh `XACKDEL`, `XDELEX`, `XADD` và `XTRIM` cung cấp khả năng kiểm soát chi tiết cách các thao tác stream tương tác với nhiều consumer group, giúp đơn giản hoá việc phối hợp xử lý message giữa các ứng dụng khác nhau.

Kể từ Redis 8.6, Redis stream hỗ trợ xử lý message lũy đẳng (idempotent — sản xuất at-most-once) để ngăn entry trùng lặp khi dùng các pattern giao hàng at-least-once. Tính năng này cho phép gửi message tin cậy với cơ chế tự động khử trùng lặp. Xem [Xử lý message lũy đẳng (Idempotent Message Processing)](https://redis.io/docs/latest/develop/data-types/streams/idempotency) để biết thêm thông tin.



## Ví dụ (Examples)

* Khi các tay đua đi qua một trạm kiểm soát (checkpoint), ta thêm một entry vào stream cho mỗi tay đua, gồm tên, tốc độ, vị trí và ID địa điểm của tay đua:
*Nền tảng: Thêm entry vào stream bằng XADD với ID tự sinh (tạo entry mới với các cặp field-value)*

**Lệnh (Commands):** XADD

**Độ phức tạp (Complexity):**
- XADD: O(1)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XADD race:france * rider Castilla speed 30.2 position 1 location_id 1
"1692632086370-0"
> XADD race:france * rider Norem speed 28.8 position 3 location_id 1
"1692632094485-0"
> XADD race:france * rider Prickett speed 29.7 position 2 location_id 1
"1692632102976-0"
```

##### C#

```csharp
        RedisValue res1 = db.StreamAdd(
            "race:france",
            [
                new("rider", "Castilla"),
                new("speed", 30.2),
                new("position", 1),
                new("location_id", 1)
            ]
        );
        Console.WriteLine(res1);    // >>> 1712668482289-0

        RedisValue res2 = db.StreamAdd(
            "race:france",
            [
                new("rider", "Norem"),
                new("speed", 28.8),
                new("position", 3),
                new("location_id", 1)
            ]
        );
        Console.WriteLine(res2);    // >>> 1712668766534-1

        RedisValue res3 = db.StreamAdd(
            "race:france",
            [
                new("rider", "Prickett"),
                new("speed", 29.7),
                new("position", 2),
                new("location_id", 1)
            ]
        );
        Console.WriteLine(res3);    // >>> 1712669055705-0

```

##### Go

```go
	res1, err := rdb.XAdd(ctx, &redis.XAddArgs{
		Stream: "race:france",
		Values: map[string]interface{}{
			"rider":       "Castilla",
			"speed":       30.2,
			"position":    1,
			"location_id": 1,
		},
	}).Result()

	if err != nil {
		panic(err)
	}

	// fmt.Println(res1) // >>> 1692632086370-0

	res2, err := rdb.XAdd(ctx, &redis.XAddArgs{
		Stream: "race:france",
		Values: map[string]interface{}{
			"rider":       "Norem",
			"speed":       28.8,
			"position":    3,
			"location_id": 1,
		},
	}).Result()

	if err != nil {
		panic(err)
	}

	// fmt.PrintLn(res2) // >>> 1692632094485-0

	res3, err := rdb.XAdd(ctx, &redis.XAddArgs{
		Stream: "race:france",
		Values: map[string]interface{}{
			"rider":       "Prickett",
			"speed":       29.7,
			"position":    2,
			"location_id": 1,
		},
	}).Result()

	if err != nil {
		panic(err)
	}

	// fmt.Println(res3) // >>> 1692632102976-0
```

##### Java (Synchronous - Jedis)

```java
    StreamEntryID res1 = jedis.xadd("race:france",new HashMap<String,String>(){{put("rider","Castilla");put("speed","30.2");put("position","1");put("location_id","1");}} , XAddParams.xAddParams());

    System.out.println(res1); // >>> 1701760582225-0

    StreamEntryID res2 = jedis.xadd("race:france",new HashMap<String,String>(){{put("rider","Norem");put("speed","28.8");put("position","3");put("location_id","1");}} , XAddParams.xAddParams());

    System.out.println(res2); // >>> 1701760582225-1

    StreamEntryID res3 = jedis.xadd("race:france",new HashMap<String,String>(){{put("rider","Prickett");put("speed","29.7");put("position","2");put("location_id","1");}} , XAddParams.xAddParams());

    System.out.println(res3); // >>> 1701760582226-0
```

##### JavaScript (Node.js)

```javascript
const res1 = await client.xAdd(
  'race:france', '*', {
    'rider': 'Castilla',
    'speed': '30.2',
    'position': '1',
    'location_id': '1'
  }
);
console.log(res1); // >>> 1700073067968-0 N.B. actual values will differ from these examples

const res2 = await client.xAdd(
  'race:france', '*', {
    'rider': 'Norem',
    'speed': '28.8',
    'position': '3',
    'location_id': '1'
  },
);
console.log(res2); // >>> 1692629594113-0

const res3 = await client.xAdd(
  'race:france', '*', {
    'rider': 'Prickett',
    'speed': '29.7',
    'position': '2',
    'location_id': '1'
  },
);
console.log(res3); // >>> 1692629613374-0
```

##### Python

```python
res1 = r.xadd(
    "race:france",
    {"rider": "Castilla", "speed": 30.2, "position": 1, "location_id": 1},
)
print(res1)  # >>> 1692629576966-0

res2 = r.xadd(
    "race:france",
    {"rider": "Norem", "speed": 28.8, "position": 3, "location_id": 1},
)
print(res2)  # >>> 1692629594113-0

res3 = r.xadd(
    "race:france",
    {"rider": "Prickett", "speed": 29.7, "position": 2, "location_id": 1},
)
print(res3)  # >>> 1692629613374-0
```

##### Ruby

```ruby
res1 = r.xadd('race:france', {
  'rider' => 'Castilla',
  'speed' => 30.2,
  'position' => 1,
  'location_id' => 1
})
puts res1 # >>> 1692632086370-0, for example

res2 = r.xadd('race:france', {
  'rider' => 'Norem',
  'speed' => 28.8,
  'position' => 3,
  'location_id' => 1
})
puts res2 # >>> 1692632094485-0, for example

res3 = r.xadd('race:france', {
  'rider' => 'Prickett',
  'speed' => 29.7,
  'position' => 2,
  'location_id' => 1
})
puts res3 # >>> 1692632102976-0, for example
```

##### Rust (Asynchronous)

```rust
        let res1: Option<String> = r
            .xadd(
                "race:france",
                "*",
                &[
                    ("rider", "Castilla"),
                    ("speed", "30.2"),
                    ("position", "1"),
                    ("location_id", "1"),
                ],
            )
            .await
            .expect("xadd 1");
        let res1 = res1.expect("missing stream id");
        println!("{res1}"); // >>> 1692632086370-0

        let res2: Option<String> = r
            .xadd(
                "race:france",
                "*",
                &[
                    ("rider", "Norem"),
                    ("speed", "28.8"),
                    ("position", "3"),
                    ("location_id", "1"),
                ],
            )
            .await
            .expect("xadd 2");
        let res2 = res2.expect("missing stream id");
        println!("{res2}"); // >>> 1692632094485-0

        let res3: Option<String> = r
            .xadd(
                "race:france",
                "*",
                &[
                    ("rider", "Prickett"),
                    ("speed", "29.7"),
                    ("position", "2"),
                    ("location_id", "1"),
                ],
            )
            .await
            .expect("xadd 3");
        let res3 = res3.expect("missing stream id");
        println!("{res3}"); // >>> 1692632102976-0
```

##### Rust (Synchronous)

```rust
        let res1 = {
            let res: Option<String> = r
                .xadd(
                    "race:france",
                    "*",
                    &[
                        ("rider", "Castilla"),
                        ("speed", "30.2"),
                        ("position", "1"),
                        ("location_id", "1"),
                    ],
                )
                .expect("xadd 1");
            res.expect("missing stream id")
        };
        println!("{res1}"); // >>> 1692632086370-0

        let res2 = {
            let res: Option<String> = r
                .xadd(
                    "race:france",
                    "*",
                    &[
                        ("rider", "Norem"),
                        ("speed", "28.8"),
                        ("position", "3"),
                        ("location_id", "1"),
                    ],
                )
                .expect("xadd 2");
            res.expect("missing stream id")
        };
        println!("{res2}"); // >>> 1692632094485-0

        let res3 = {
            let res: Option<String> = r
                .xadd(
                    "race:france",
                    "*",
                    &[
                        ("rider", "Prickett"),
                        ("speed", "29.7"),
                        ("position", "2"),
                        ("location_id", "1"),
                    ],
                )
                .expect("xadd 3");
            res.expect("missing stream id")
        };
        println!("{res3}"); // >>> 1692632102976-0
```



* Đọc hai entry của stream bắt đầu từ ID `1692632086370-0`:
*Nền tảng: Lấy các entry của stream nằm trong một khoảng ID bằng XRANGE khi bạn cần truy cập dữ liệu lịch sử*

**Lệnh (Commands):** XRANGE

**Độ phức tạp (Complexity):**
- XRANGE: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XRANGE race:france 1692632086370-0 + COUNT 2
1) 1) "1692632086370-0"
   2) 1) "rider"
      2) "Castilla"
      3) "speed"
      4) "30.2"
      5) "position"
      6) "1"
      7) "location_id"
      8) "1"
2) 1) "1692632094485-0"
   2) 1) "rider"
      2) "Norem"
      3) "speed"
      4) "28.8"
      5) "position"
      6) "3"
      7) "location_id"
      8) "1"
```

##### C#

```csharp
        StreamEntry[] res4 = db.StreamRange("race:france", "1712668482289-0", "+", 2);

        foreach (StreamEntry entry in res4)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }

        // >>> 1712668482289-0: [rider: Castilla, speed: 30.199999999999999, position: 1, location_id: 1]
        // >>> 1712668766534-1: [rider: Norem, speed: 28.800000000000001, position: 3, location_id: 1]
```

##### Go

```go
	res4, err := rdb.XRangeN(ctx, "race:france", "1691765278160-0", "+", 2).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res4)
	// >>> [{1692632086370-0 map[location_id:1 position:1 rider:Castilla...
```

##### Java (Synchronous - Jedis)

```java
    List<StreamEntry> res4 = jedis.xrange("race:france","1701760582225-0","+",2);

    System.out.println(res4); // >>> [1701760841292-0 {rider=Castilla, speed=30.2, location_id=1, position=1}, 1701760841292-1 {rider=Norem, speed=28.8, location_id=1, position=3}]
```

##### JavaScript (Node.js)

```javascript
const res4 = await client.xRange('race:france', '1691765278160-0', '+', {COUNT: 2});
console.log(res4); // >>> [{ id: '1692629576966-0', message: { rider: 'Castilla', speed: '30.2', position: '1', location_id: '1' } }, { id: '1692629594113-0', message: { rider: 'Norem', speed: '28.8', position: '3', location_id: '1' } }]
```

##### Python

```python
res4 = r.xrange("race:france", "1691765278160-0", "+", 2)
print(
    res4
)  # >>> [
#   ('1692629576966-0',
#       {'rider': 'Castilla', 'speed': '30.2', 'position': '1', 'location_id': '1'}
#   ),
#   ('1692629594113-0',
#       {'rider': 'Norem', 'speed': '28.8', 'position': '3', 'location_id': '1'}
#   )
# ]
```

##### Ruby

```ruby
r.del('race:france')
r.xadd('race:france', {
  'rider' => 'Castilla',
  'speed' => '30.2',
  'position' => '1',
  'location_id' => '1'
}, id: '1692632086370-0')
r.xadd('race:france', {
  'rider' => 'Norem',
  'speed' => '28.8',
  'position' => '3',
  'location_id' => '1'
}, id: '1692632094485-0')
r.xadd('race:france', {
  'rider' => 'Prickett',
  'speed' => '29.7',
  'position' => '2',
  'location_id' => '1'
}, id: '1692632102976-0')
r.xadd('race:france', {
  'rider' => 'Castilla',
  'speed' => '29.9',
  'position' => '1',
  'location_id' => '2'
}, id: '1692632147973-0')
res4 = r.xrange('race:france', '1692632086370-0', '+', count: 2)
puts res4.inspect
# >>> [["1692632086370-0", {"rider" => "Castilla", "speed" => "30.2", "position" => "1", "location_id" => "1"}],
#  ["1692632094485-0", {"rider" => "Norem", "speed" => "28.8", "position" => "3", "location_id" => "1"}]]
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.xrange_count("race:france", "1692632086370-0", "+", 2).await {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![
                            ("rider".to_string(), entry.get::<String>("rider").expect("missing rider")),
                            ("speed".to_string(), entry.get::<String>("speed").expect("missing speed")),
                            ("position".to_string(), entry.get::<String>("position").expect("missing position")),
                            (
                                "location_id".to_string(),
                                entry.get::<String>("location_id").expect("missing location_id"),
                            ),
                        ],
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("1692632086370-0", [("rider", "Castilla"), ("speed", "30.2"), ("position", "1"), ("location_id", "1")]), ("1692632094485-0", [("rider", "Norem"), ("speed", "28.8"), ("position", "3"), ("location_id", "1")])]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xrange_count("race:france", "1692632086370-0", "+", 2) {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![
                            ("rider".to_string(), entry.get::<String>("rider").expect("missing rider")),
                            ("speed".to_string(), entry.get::<String>("speed").expect("missing speed")),
                            ("position".to_string(), entry.get::<String>("position").expect("missing position")),
                            (
                                "location_id".to_string(),
                                entry.get::<String>("location_id").expect("missing location_id"),
                            ),
                        ],
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("1692632086370-0", [("rider", "Castilla"), ("speed", "30.2"), ("position", "1"), ("location_id", "1")]), ("1692632094485-0", [("rider", "Norem"), ("speed", "28.8"), ("position", "3"), ("location_id", "1")])]
        }
```



* Đọc tối đa 100 entry mới của stream, bắt đầu từ cuối stream, và block tối đa 300 ms nếu không có entry nào đang được ghi:
*Dùng XREAD với BLOCK để chờ entry mới khi bạn cần tiêu thụ message ngay khi chúng tới*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** XREAD

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XREAD COUNT 100 BLOCK 300 STREAMS race:france $
(nil)
```

##### C#

```csharp
        StreamEntry[] res5 = db.StreamRead("race:france", 0, 100);

        foreach (StreamEntry entry in res4)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }

        // >>> 1712668482289-0: [rider: Castilla, speed: 30.199999999999999, position: 1, location_id: 1]
        // >>> 1712668766534-1: [rider: Norem, speed: 28.800000000000001, position: 3, location_id: 1]
        // >>> 1712669055705-0: [rider: Prickett, speed: 29.699999999999999, position: 2, location_id: 1]
```

##### Go

```go
	res5, err := rdb.XRead(ctx, &redis.XReadArgs{
		Streams: []string{"race:france", "0"},
		Count:   100,
		Block:   300,
	}).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res5)
	// >>> // [{race:france [{1692632086370-0 map[location_id:1 position:1...
```

##### Java (Synchronous - Jedis)

```java
    List<Map.Entry<String, List<StreamEntry>>> res5= jedis.xread(XReadParams.xReadParams().block(300).count(100),new HashMap<String,StreamEntryID>(){{put("race:france",new StreamEntryID());}});
    System.out.println(
      res5
    ); // >>> [race:france=[1701761996660-0 {rider=Castilla, speed=30.2, location_id=1, position=1}, 1701761996661-0 {rider=Norem, speed=28.8, location_id=1, position=3}, 1701761996661-1 {rider=Prickett, speed=29.7, location_id=1, position=2}]]
```

##### JavaScript (Node.js)

```javascript
const res5 = await client.xRead({
  key: 'race:france',
  id: '0-0'
}, {
  COUNT: 100,
  BLOCK: 300
});
console.log(res5); // >>> [{ name: 'race:france', messages: [{ id: '1692629576966-0', message: { rider: 'Castilla', speed: '30.2', position: '1', location_id: '1' } }, { id: '1692629594113-0', message: { rider: 'Norem', speed: '28.8', position: '3', location_id: '1' } }, { id: '1692629613374-0', message: { rider: 'Prickett', speed: '29.7', position: '2', location_id: '1' } }] }]
```

##### Python

```python
res5 = r.xread(streams={"race:france": 0}, count=100, block=300)
print(
    res5
)
# >>> [
#   ['race:france',
#       [('1692629576966-0',
#           {'rider': 'Castilla', 'speed': '30.2', 'position': '1', 'location_id': '1'}
#       ),
#       ('1692629594113-0',
#           {'rider': 'Norem', 'speed': '28.8', 'position': '3', 'location_id': '1'}
#       ),
#       ('1692629613374-0',
#           {'rider': 'Prickett', 'speed': '29.7', 'position': '2', 'location_id': '1'}
#       )]
# ]
# ]
```

##### Ruby

```ruby
r.del('race:france')
r.xadd('race:france', {'rider' => 'Castilla'}, id: '1692632086370-0')
res5 = r.xread(['race:france'], ['$'], count: 100, block: 300)
puts res5.inspect # >>> {}
```

##### Rust (Asynchronous)

```rust
        let opts = StreamReadOptions::default().count(100).block(300);
        if let Ok(res) = r.xread_options(&["race:france"], &["$"], &opts).await {
            let res: Option<StreamReadReply> = res;
            println!("{res:?}"); // >>> None
        }
```

##### Rust (Synchronous)

```rust
        let opts = StreamReadOptions::default().count(100).block(300);
        if let Ok(res) = r.xread_options(&["race:france"], &["$"], &opts) {
            let res: Option<StreamReadReply> = res;
            println!("{res:?}"); // >>> None
        }
```



## Hiệu năng (Performance)

Thêm một entry vào stream là O(1).
Truy cập một entry bất kỳ là O(n), với _n_ là độ dài của ID.
Vì ID của stream thường ngắn và có độ dài cố định, điều này thực chất rút gọn thành tra cứu thời gian hằng số.
Để biết chi tiết lý do, lưu ý rằng stream được hiện thực dưới dạng [radix tree](https://en.wikipedia.org/wiki/Radix_tree).

Nói đơn giản, Redis stream cung cấp thao tác chèn và đọc rất hiệu quả.
Xem độ phức tạp thời gian của từng lệnh để biết chi tiết.

## Cơ bản về stream (Streams basics)

Stream là một cấu trúc dữ liệu chỉ ghi nối thêm. Lệnh ghi cơ bản, gọi là [`XADD`](https://redis.io/docs/latest/commands/xadd), nối một entry mới vào stream được chỉ định.

Mỗi entry của stream gồm một hoặc nhiều cặp field-value, phần nào giống một dictionary hoặc một Redis hash:

*Nền tảng: Thêm một entry duy nhất với nhiều cặp field-value vào stream bằng XADD*

**Lệnh (Commands):** XADD

**Độ phức tạp (Complexity):**
- XADD: O(1)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XADD race:france * rider Castilla speed 29.9 position 1 location_id 2
"1692632147973-0"
```

##### C#

```csharp
        RedisValue res6 = db.StreamAdd(
            "race:france",
            [
                new("rider", "Castilla"),
                new("speed", 29.9),
                new("position", 1),
                new("location_id", 2)
            ]
        );

        Console.WriteLine(res6);    // >>> 1712675674750-0
```

##### Go

```go
	res6, err := rdb.XAdd(ctx, &redis.XAddArgs{
		Stream: "race:france",
		Values: map[string]interface{}{
			"rider":       "Castilla",
			"speed":       29.9,
			"position":    1,
			"location_id": 2,
		},
	}).Result()

	if err != nil {
		panic(err)
	}

	//fmt.Println(res6) // >>> 1692632147973-0
```

##### Java (Synchronous - Jedis)

```java
    StreamEntryID res6 = jedis.xadd("race:france",new HashMap<String,String>(){{put("rider","Castilla");put("speed","29.9");put("position","2");put("location_id","1");}} , XAddParams.xAddParams());
    System.out.println(res6); // >>> 1701762285679-0
```

##### JavaScript (Node.js)

```javascript
const res6 = await client.xAdd(
  'race:france', '*', {
    'rider': 'Castilla',
    'speed': '29.9',
    'position': '1',
    'location_id': '2'
  }
);
console.log(res6); // >>> 1692629676124-0
```

##### Python

```python
res6 = r.xadd(
    "race:france",
    {"rider": "Castilla", "speed": 29.9, "position": 1, "location_id": 2},
)
print(res6)  # >>> 1692629676124-0
```

##### Ruby

```ruby
res6 = r.xadd('race:france', {
  'rider' => 'Castilla',
  'speed' => 29.9,
  'position' => 1,
  'location_id' => 2
})
puts res6 # >>> 1692632147973-0, for example
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r
            .xadd(
                "race:france",
                "*",
                &[
                    ("rider", "Castilla"),
                    ("speed", "29.9"),
                    ("position", "1"),
                    ("location_id", "2"),
                ],
            )
            .await
        {
            let res: Option<String> = res;
            let res = res.expect("missing stream id");
            println!("{res}"); // >>> 1692632147973-0
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xadd(
            "race:france",
            "*",
            &[
                ("rider", "Castilla"),
                ("speed", "29.9"),
                ("position", "1"),
                ("location_id", "2"),
            ],
        ) {
            let res: Option<String> = res;
            let res = res.expect("missing stream id");
            println!("{res}"); // >>> 1692632147973-0
        }
```



Lời gọi lệnh [`XADD`](https://redis.io/docs/latest/commands/xadd) ở trên thêm một entry `rider: Castilla, speed: 29.9, position: 1, location_id: 2` vào stream ở key `race:france`, dùng một ID entry tự sinh, chính là ID được lệnh trả về, cụ thể là `1692632147973-0`. Lệnh nhận đối số đầu tiên là tên key `race:france`, đối số thứ hai là ID entry dùng để định danh mỗi entry bên trong stream. Tuy nhiên, trong trường hợp này ta truyền `*` vì muốn server sinh ID mới cho ta. Mọi ID mới đều tăng đơn điệu (monotonically increasing), nói đơn giản hơn, mọi entry mới được thêm vào sẽ có ID cao hơn tất cả các entry trước đó. Để server tự sinh ID gần như luôn là điều bạn muốn, và lý do để chỉ định ID tường minh là rất hiếm. Ta sẽ nói thêm về điều này sau. Việc mỗi entry của Stream có một ID là một điểm tương đồng khác với file log, nơi số dòng, hoặc offset byte bên trong file, có thể dùng để định danh một entry nhất định. Quay lại ví dụ [`XADD`](https://redis.io/docs/latest/commands/xadd), sau tên key và ID, các đối số tiếp theo là các cặp field-value tạo nên entry của stream.

Có thể lấy số phần tử bên trong một Stream chỉ bằng lệnh [`XLEN`](https://redis.io/docs/latest/commands/xlen):

*Nền tảng: Lấy tổng số entry trong một stream bằng XLEN*

**Lệnh (Commands):** XLEN

**Độ phức tạp (Complexity):**
- XLEN: O(1)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XLEN race:france
(integer) 4
```

##### C#

```csharp
        long res7 = db.StreamLength("race:france");
        Console.WriteLine(res7);    // >>> 4
```

##### Go

```go
	res7, err := rdb.XLen(ctx, "race:france").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res7) // >>> 4
```

##### Java (Synchronous - Jedis)

```java
    long res7 = jedis.xlen("race:france");
    System.out.println(res7); // >>> 4
```

##### JavaScript (Node.js)

```javascript
const res7 = await client.xLen('race:france');
console.log(res7); // >>> 4
```

##### Python

```python
res7 = r.xlen("race:france")
print(res7)  # >>> 4
```

##### Ruby

```ruby
r.del('race:france')
r.xadd('race:france', {'rider' => 'Castilla'}, id: '1692632086370-0')
r.xadd('race:france', {'rider' => 'Norem'}, id: '1692632094485-0')
r.xadd('race:france', {'rider' => 'Prickett'}, id: '1692632102976-0')
r.xadd('race:france', {'rider' => 'Castilla'}, id: '1692632147973-0')
res7 = r.xlen('race:france')
puts res7 # >>> 4
```

##### Rust (Asynchronous)

```rust
        add_france_fixed(&mut r).await;
        if let Ok(res) = r.xlen("race:france").await {
            let res: usize = res;
            println!("{res}"); // >>> 4
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xlen("race:france") {
            let res: usize = res;
            println!("{res}"); // >>> 4
        }
```



### ID của entry (Entry IDs)

ID của entry được lệnh [`XADD`](https://redis.io/docs/latest/commands/xadd) trả về, dùng để định danh duy nhất mỗi entry bên trong một stream, gồm hai phần:

```
<millisecondsTime>-<sequenceNumber>
```

Phần thời gian tính bằng mili giây thực ra là giờ cục bộ trên node Redis đang sinh ID của stream, tuy nhiên nếu thời gian mili giây hiện tại nhỏ hơn thời gian của entry trước đó, thì thời gian của entry trước đó sẽ được dùng thay thế, nên nếu đồng hồ nhảy lùi thì tính chất ID tăng đơn điệu vẫn được giữ. Số thứ tự (sequence number) được dùng cho các entry được tạo trong cùng một mili giây. Vì số thứ tự rộng 64 bit, trên thực tế không có giới hạn về số entry có thể sinh ra trong cùng một mili giây.

Định dạng của các ID như vậy thoạt nhìn có thể lạ, và bạn đọc có thể thắc mắc tại sao thời gian lại là một phần của ID. Lý do là Redis stream hỗ trợ truy vấn theo khoảng ID. Vì ID liên quan tới thời điểm entry được sinh, điều này cho khả năng truy vấn theo khoảng thời gian về cơ bản là miễn phí. Ta sẽ sớm thấy điều này khi tìm hiểu lệnh [`XRANGE`](https://redis.io/docs/latest/commands/xrange).

Nếu vì lý do nào đó user cần các ID tăng dần không liên quan tới thời gian mà gắn với ID của một hệ thống bên ngoài, như đã đề cập, lệnh [`XADD`](https://redis.io/docs/latest/commands/xadd) có thể nhận một ID tường minh thay cho ID wildcard `*` (vốn kích hoạt việc tự sinh), như trong các ví dụ sau:

*Chỉ định ID entry tường minh thay cho ID tự sinh khi bạn cần dùng ID của hệ thống bên ngoài*

**Độ khó (Difficulty):** Nâng cao (Advanced)

**Lệnh (Commands):** XADD

**Độ phức tạp (Complexity):**
- XADD: O(1)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XADD race:usa 0-1 racer Castilla
0-1
> XADD race:usa 0-2 racer Norem
0-2
```

##### C#

```csharp
        RedisValue res8 = db.StreamAdd(
            "race:usa",
            [
                new("racer", "Castilla")
            ],
            "0-1"
        );
        Console.WriteLine(res8);    // >>> 0-1

        RedisValue res9 = db.StreamAdd(
            "race:usa",
            [
                new("racer", "Norem")
            ],
            "0-2"
        );
        Console.WriteLine(res9);    // >>> 0-2
```

##### Go

```go
	res8, err := rdb.XAdd(ctx, &redis.XAddArgs{
		Stream: "race:usa",
		Values: map[string]interface{}{
			"racer": "Castilla",
		},
		ID: "0-1",
	}).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res8) // >>> 0-1

	res9, err := rdb.XAdd(ctx, &redis.XAddArgs{
		Stream: "race:usa",
		Values: map[string]interface{}{
			"racer": "Norem",
		},
		ID: "0-2",
	}).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res9) // >>> 0-2
```

##### Java (Synchronous - Jedis)

```java
    StreamEntryID res8 = jedis.xadd("race:usa", new HashMap<String,String>(){{put("racer","Castilla");}},XAddParams.xAddParams().id("0-1"));
    System.out.println(res8); // >>> 0-1

    StreamEntryID res9 = jedis.xadd("race:usa", new HashMap<String,String>(){{put("racer","Norem");}},XAddParams.xAddParams().id("0-2"));
    System.out.println(res9); // >>> 0-2
```

##### JavaScript (Node.js)

```javascript
const res8 = await client.xAdd('race:usa', '0-1', {
  'racer': 'Castilla'
});
console.log(res8); // >>> 0-1

const res9 = await client.xAdd('race:usa', '0-2', {
  'racer': 'Norem'
});
console.log(res9); // >>> 0-2
```

##### Python

```python
res8 = r.xadd("race:usa", {"racer": "Castilla"}, id="0-1")
print(res8)  # >>> 0-1

res9 = r.xadd("race:usa", {"racer": "Norem"}, id="0-2")
print(res9)  # >>> 0-2
```

##### Ruby

```ruby
r.del('race:usa')
res8 = r.xadd('race:usa', {'racer' => 'Castilla'}, id: '0-1')
puts res8 # >>> 0-1

res9 = r.xadd('race:usa', {'racer' => 'Norem'}, id: '0-2')
puts res9 # >>> 0-2
```

##### Rust (Asynchronous)

```rust
        delete_keys(&mut r, &["race:usa"]).await;
        if let Ok(res) = r.xadd("race:usa", "0-1", &[("racer", "Castilla")]).await {
            let res: Option<String> = res;
            let res = res.expect("missing stream id");
            println!("{res}"); // >>> 0-1
        }
        if let Ok(res) = r.xadd("race:usa", "0-2", &[("racer", "Norem")]).await {
            let res: Option<String> = res;
            let res = res.expect("missing stream id");
            println!("{res}"); // >>> 0-2
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xadd("race:usa", "0-1", &[("racer", "Castilla")]) {
            let res: Option<String> = res;
            let res = res.expect("missing stream id");
            println!("{res}"); // >>> 0-1
        }

        if let Ok(res) = r.xadd("race:usa", "0-2", &[("racer", "Norem")]) {
            let res: Option<String> = res;
            let res = res.expect("missing stream id");
            println!("{res}"); // >>> 0-2
        }
```



Lưu ý rằng trong trường hợp này, ID tối thiểu là 0-1, và lệnh sẽ không chấp nhận một ID bằng hoặc nhỏ hơn ID trước đó:

*Hiểu cơ chế kiểm tra ID - XADD từ chối các ID không tăng đơn điệu*

**Độ khó (Difficulty):** Nâng cao (Advanced)

**Lệnh (Commands):** XADD

**Độ phức tạp (Complexity):**
- XADD: O(1)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XADD race:usa 0-1 racer Prickett
(error) ERR The ID specified in XADD is equal or smaller than the target stream top item
```

##### C#

```csharp
        try
        {
            RedisValue res10 = db.StreamAdd(
                "race:usa",
                [
                    new("racer", "Prickett")
                ],
                "0-1"
            );
        }
        catch (RedisServerException ex)
        {
            Console.WriteLine(ex);  // >>> ERR The ID specified in XADD is equal or smaller than the target stream top item
        }
```

##### Go

```go
	res10, err := rdb.XAdd(ctx, &redis.XAddArgs{
		Values: map[string]interface{}{
			"racer": "Prickett",
		},
		ID: "0-1",
	}).Result()

	if err != nil {
		// fmt.Println(err)
		// >>> ERR The ID specified in XADD is equal or smaller than the target stream top item
	}
```

##### Java (Synchronous - Jedis)

```java
    try {
      StreamEntryID res10 = jedis.xadd("race:usa", new HashMap<String,String>(){{put("racer","Prickett");}},XAddParams.xAddParams().id("0-1"));
      System.out.println(res10); // >>> 0-1
    }
    catch (JedisDataException e){
      System.out.println(e); // >>> ERR The ID specified in XADD is equal or smaller than the target stream top item
    }
```

##### JavaScript (Node.js)

```javascript
try {
  const res10 = await client.xAdd('race:usa', '0-1', {
    'racer': 'Prickett'
  });
  console.log(res10); // >>> 0-1
} catch (error) {
  console.error(error); // >>> [SimpleError: ERR The ID specified in XADD is equal or smaller than the target stream top item]
}
```

##### Python

```python
try:
    res10 = r.xadd("race:usa", {"racer": "Prickett"}, id="0-1")
    print(res10)  # >>> 0-1
except redis.exceptions.ResponseError as e:
    print(e)  # >>> WRONGID
```

##### Ruby

```ruby
begin
  r.xadd('race:usa', {'racer' => 'Prickett'}, id: '0-1')
rescue Redis::CommandError => e
  puts e.message
  # >>> ERR The ID specified in XADD is equal or smaller than the target stream top item
end
```

##### Rust (Asynchronous)

```rust
        let res: redis::RedisResult<Option<String>> =
            r.xadd("race:usa", "0-1", &[("racer", "Prickett")]).await;
        match res {
            Ok(_) => {}
            Err(e) => {
                let msg = e.to_string();
                println!("{msg}");
                // >>> An error was signalled by the server - ResponseError: The ID specified in XADD is equal or smaller than the target stream top item
            }
        }
```

##### Rust (Synchronous)

```rust
        let res: redis::RedisResult<Option<String>> =
            r.xadd("race:usa", "0-1", &[("racer", "Prickett")]);
        match res {
            Ok(_) => {}
            Err(e) => {
                let msg = e.to_string();
                println!("{msg}");
                // >>> An error was signalled by the server - ResponseError: The ID specified in XADD is equal or smaller than the target stream top item
            }
        }
```



Nếu bạn đang chạy Redis 7 trở lên, bạn cũng có thể cung cấp một ID tường minh chỉ gồm phần mili giây. Khi đó, phần số thứ tự của ID sẽ được tự động sinh. Để làm vậy, dùng cú pháp bên dưới:

*Dùng ID tường minh một phần với XADD để chỉ định phần mili giây trong khi để Redis tự sinh số thứ tự*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** XADD

**Độ phức tạp (Complexity):**
- XADD: O(1)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XADD race:usa 0-* racer Prickett
0-3
```

##### C#

```csharp
        RedisValue res11 = "";
        Version version = muxer.GetServer("localhost:6379").Version;
        if (version.Major >= 7)
        {
            res11 = db.StreamAdd(
                "race:usa",
                [
                    new("rider", "Norem")
                ],
                "0-*"
            );

            Console.WriteLine(res11);   // >>> "0-3"
        }
```

##### Go

```go
	res11, err := rdb.XAdd(ctx, &redis.XAddArgs{
		Stream: "race:usa",
		Values: map[string]interface{}{
			"racer": "Prickett",
		},
		ID: "0-*",
	}).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res11) // >>> 0-3
```

##### Java (Synchronous - Jedis)

```java
    StreamEntryID res11 = jedis.xadd("race:usa", new HashMap<String,String>(){{put("racer","Norem");}},XAddParams.xAddParams().id("0-*"));
    System.out.println(res11);
```

##### JavaScript (Node.js)

```javascript
const res11a = await client.xAdd('race:usa', '0-*', { racer: 'Norem' });
console.log(res11a); // >>> 0-3
```

##### Python

```python
# Not yet implemented
```

##### Ruby

```ruby
r.del('race:usa')
r.xadd('race:usa', {'racer' => 'Castilla'}, id: '0-1')
r.xadd('race:usa', {'racer' => 'Norem'}, id: '0-2')
res10 = r.xadd('race:usa', {'racer' => 'Prickett'}, id: '0-*')
puts res10 # >>> 0-3
```

##### Rust (Asynchronous)

```rust
        seed_usa_fixed(&mut r).await;
        if let Ok(res) = r.xadd("race:usa", "0-*", &[("racer", "Prickett")]).await {
            let res: Option<String> = res;
            let res = res.expect("missing stream id");
            println!("{res}"); // >>> 0-3
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xadd("race:usa", "0-*", &[("racer", "Prickett")]) {
            let res: Option<String> = res;
            let res = res.expect("missing stream id");
            println!("{res}"); // >>> 0-3
        }
```



## Lấy dữ liệu từ Stream (Getting data from Streams)

Giờ cuối cùng ta đã có thể nối entry vào stream bằng [`XADD`](https://redis.io/docs/latest/commands/xadd). Tuy nhiên, trong khi việc nối dữ liệu vào stream khá hiển nhiên, cách truy vấn stream để lấy dữ liệu ra lại không hiển nhiên như vậy. Nếu tiếp tục với phép so sánh file log, một cách hiển nhiên là bắt chước điều ta thường làm với lệnh Unix `tail -f`, tức là ta có thể bắt đầu lắng nghe để nhận các message mới được nối vào stream. Lưu ý rằng khác với các thao tác list blocking của Redis, nơi một phần tử nhất định sẽ tới một client duy nhất đang block trong một thao tác *kiểu pop* như [`BLPOP`](https://redis.io/docs/latest/commands/blpop), với stream ta muốn nhiều consumer thấy các message mới được nối vào stream (giống cách nhiều tiến trình `tail -f` có thể thấy những gì được thêm vào một log). Theo thuật ngữ truyền thống, ta muốn stream có thể *fan out* (phát tán) message tới nhiều client.

Tuy nhiên, đây chỉ là một chế độ truy cập khả dĩ. Ta cũng có thể nhìn stream theo cách khá khác: không phải như một hệ thống nhắn tin, mà như một *kho chuỗi thời gian (time series store)*. Trong trường hợp này, có thể việc lấy các message mới được nối vào cũng hữu ích, nhưng một chế độ truy vấn tự nhiên khác là lấy message theo khoảng thời gian, hoặc duyệt các message bằng một cursor để kiểm tra dần toàn bộ lịch sử. Đây chắc chắn là một chế độ truy cập hữu ích khác.

Cuối cùng, nếu nhìn stream từ góc độ consumer, ta có thể muốn truy cập stream theo một cách khác nữa, tức là như một luồng message có thể được chia (partition) cho nhiều consumer đang xử lý các message đó, để các nhóm consumer chỉ thấy một tập con các message đến trong một stream duy nhất. Bằng cách này, có thể mở rộng việc xử lý message qua nhiều consumer khác nhau mà không consumer nào phải xử lý tất cả message: mỗi consumer chỉ nhận các message khác nhau để xử lý. Về cơ bản đây là điều Kafka (TM) làm với consumer group. Đọc message qua consumer group là một chế độ đọc thú vị khác từ một Redis Stream.

Redis Stream hỗ trợ cả ba chế độ truy vấn mô tả ở trên thông qua các lệnh khác nhau. Các phần tiếp theo sẽ trình bày tất cả, bắt đầu từ chế độ đơn giản và trực tiếp nhất: truy vấn theo khoảng.

### Truy vấn theo khoảng: XRANGE và XREVRANGE (Querying by range: XRANGE and XREVRANGE)

Để truy vấn stream theo khoảng, ta chỉ cần chỉ định hai ID, *start* và *end*. Khoảng trả về sẽ bao gồm các phần tử có ID là start hoặc end, nên khoảng là bao gồm hai đầu (inclusive). Hai ID đặc biệt `-` và `+` lần lượt nghĩa là ID nhỏ nhất và lớn nhất có thể.

*Nền tảng: Lấy tất cả entry trong một stream bằng XRANGE với các ID đặc biệt - và +*

**Lệnh (Commands):** XRANGE

**Độ phức tạp (Complexity):**
- XRANGE: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XRANGE race:france - +
1) 1) "1692632086370-0"
   2) 1) "rider"
      2) "Castilla"
      3) "speed"
      4) "30.2"
      5) "position"
      6) "1"
      7) "location_id"
      8) "1"
... output truncated for AI-facing Markdown ...
   2) 1) "rider"
      2) "Castilla"
      3) "speed"
      4) "29.9"
      5) "position"
      6) "1"
      7) "location_id"
      8) "2"
```

##### C#

```csharp
        StreamEntry[] res12 = db.StreamRange("race:france", "-", "+");

        foreach (StreamEntry entry in res12)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }
        // >>> 1712668482289-0: [rider: Castilla, speed: 30.199999999999999, position: 1, location_id: 1]
        // >>> 1712668766534-1: [rider: Norem, speed: 28.800000000000001, position: 3, location_id: 1]
        // >>> 1712669055705-0: [rider: Prickett, speed: 29.699999999999999, position: 2, location_id: 1]
        // >>> 1712675674750-0: [rider: Castilla, speed: 29.899999999999999, position: 1, location_id: 2]
```

##### Go

```go
	res12, err := rdb.XRange(ctx, "race:france", "-", "+").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res12)
	// >>> [{1692632086370-0 map[location_id:1 position:1 rider:Castilla...
```

##### Java (Synchronous - Jedis)

```java
    List<StreamEntry> res12 = jedis.xrange("race:france","-","+");
    System.out.println(
      res12
    ); // >>> [1701764734160-0 {rider=Castilla, speed=30.2, location_id=1, position=1}, 1701764734160-1 {rider=Norem, speed=28.8, location_id=1, position=3}, 1701764734161-0 {rider=Prickett, speed=29.7, location_id=1, position=2}, 1701764734162-0 {rider=Castilla, speed=29.9, location_id=1, position=2}]
```

##### JavaScript (Node.js)

```javascript
const res11 = await client.xRange('race:france', '-', '+');
console.log(res11); // >>> [{ id: '1692629576966-0', message: { rider: 'Castilla', speed: '30.2', position: '1', location_id: '1' } }, { id: '1692629594113-0', message: { rider: 'Norem', speed: '28.8', position: '3', location_id: '1' } }, { id: '1692629613374-0', message: { rider: 'Prickett', speed: '29.7', position: '2', location_id: '1' } }, { id: '1692629676124-0', message: { rider: 'Castilla', speed: '29.9', position: '1', location_id: '2' } }]
```

##### Python

```python
res11 = r.xrange("race:france", "-", "+")
print(
    res11
)
# >>> [
#   ('1692629576966-0',
#       {'rider': 'Castilla', 'speed': '30.2', 'position': '1', 'location_id': '1'}
#   ),
#   ('1692629594113-0',
#       {'rider': 'Norem', 'speed': '28.8', 'position': '3', 'location_id': '1'}
#   ),
#   ('1692629613374-0',
#       {'rider': 'Prickett', 'speed': '29.7', 'position': '2', 'location_id': '1'}
#   ),
#   ('1692629676124-0',
#       {'rider': 'Castilla', 'speed': '29.9', 'position': '1', 'location_id': '2'}
#   )
# ]
```

##### Ruby

```ruby
r.del('race:france')
r.xadd('race:france', {'rider' => 'Castilla', 'speed' => '30.2', 'position' => '1', 'location_id' => '1'}, id: '1692632086370-0')
r.xadd('race:france', {'rider' => 'Norem', 'speed' => '28.8', 'position' => '3', 'location_id' => '1'}, id: '1692632094485-0')
r.xadd('race:france', {'rider' => 'Prickett', 'speed' => '29.7', 'position' => '2', 'location_id' => '1'}, id: '1692632102976-0')
r.xadd('race:france', {'rider' => 'Castilla', 'speed' => '29.9', 'position' => '1', 'location_id' => '2'}, id: '1692632147973-0')
res11 = r.xrange('race:france', '-', '+')
puts res11.inspect
# >>> [["1692632086370-0", {"rider" => "Castilla", "speed" => "30.2", "position" => "1", "location_id" => "1"}],
#  ["1692632094485-0", {"rider" => "Norem", "speed" => "28.8", "position" => "3", "location_id" => "1"}],
#  ["1692632102976-0", {"rider" => "Prickett", "speed" => "29.7", "position" => "2", "location_id" => "1"}],
#  ["1692632147973-0", {"rider" => "Castilla", "speed" => "29.9", "position" => "1", "location_id" => "2"}]]
```

##### Rust (Asynchronous)

```rust
        add_france_fixed(&mut r).await;
        if let Ok(res) = r.xrange_all("race:france").await {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![
                            ("rider".to_string(), entry.get::<String>("rider").expect("missing rider")),
                            ("speed".to_string(), entry.get::<String>("speed").expect("missing speed")),
                            ("position".to_string(), entry.get::<String>("position").expect("missing position")),
                            (
                                "location_id".to_string(),
                                entry.get::<String>("location_id").expect("missing location_id"),
                            ),
                        ],
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("1692632086370-0", [("rider", "Castilla"), ("speed", "30.2"), ("position", "1"), ("location_id", "1")]), ("1692632094485-0", [("rider", "Norem"), ("speed", "28.8"), ("position", "3"), ("location_id", "1")]), ("1692632102976-0", [("rider", "Prickett"), ("speed", "29.7"), ("position", "2"), ("location_id", "1")]), ("1692632147973-0", [("rider", "Castilla"), ("speed", "29.9"), ("position", "1"), ("location_id", "2")])]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xrange_all("race:france") {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![
                            ("rider".to_string(), entry.get::<String>("rider").expect("missing rider")),
                            ("speed".to_string(), entry.get::<String>("speed").expect("missing speed")),
                            ("position".to_string(), entry.get::<String>("position").expect("missing position")),
                            (
                                "location_id".to_string(),
                                entry.get::<String>("location_id").expect("missing location_id"),
                            ),
                        ],
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("1692632086370-0", [("rider", "Castilla"), ("speed", "30.2"), ("position", "1"), ("location_id", "1")]), ("1692632094485-0", [("rider", "Norem"), ("speed", "28.8"), ("position", "3"), ("location_id", "1")]), ("1692632102976-0", [("rider", "Prickett"), ("speed", "29.7"), ("position", "2"), ("location_id", "1")]), ("1692632147973-0", [("rider", "Castilla"), ("speed", "29.9"), ("position", "1"), ("location_id", "2")])]
        }
```



Mỗi entry trả về là một mảng gồm hai phần tử: ID và danh sách các cặp field-value. Ta đã nói rằng ID của entry có liên hệ với thời gian, vì phần bên trái ký tự `-` là Unix time tính bằng mili giây của node cục bộ đã tạo entry, tại thời điểm entry được tạo (tuy nhiên lưu ý rằng stream được nhân bản bằng các lệnh [`XADD`](https://redis.io/docs/latest/commands/xadd) đã được chỉ định đầy đủ, nên các replica sẽ có ID giống hệt master). Điều này có nghĩa là tôi có thể truy vấn một khoảng thời gian bằng [`XRANGE`](https://redis.io/docs/latest/commands/xrange). Tuy nhiên, để làm vậy, tôi có thể muốn bỏ phần số thứ tự của ID: nếu bỏ, ở đầu khoảng nó sẽ được coi là 0, còn ở cuối khoảng nó sẽ được coi là số thứ tự lớn nhất có thể. Bằng cách này, chỉ cần truy vấn bằng hai Unix time tính bằng mili giây, ta lấy được mọi entry được sinh ra trong khoảng thời gian đó, theo kiểu bao gồm hai đầu. Ví dụ, nếu muốn truy vấn một khoảng hai mili giây, tôi có thể dùng:

*Truy vấn entry của stream theo khoảng thời gian bằng timestamp mili giây thay cho ID đầy đủ*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** XRANGE

**Độ phức tạp (Complexity):**
- XRANGE: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XRANGE race:france 1692632086369 1692632086371
1) 1) "1692632086370-0"
   2) 1) "rider"
      2) "Castilla"
      3) "speed"
      4) "30.2"
      5) "position"
      6) "1"
      7) "location_id"
      8) "1"
```

##### C#

```csharp
        StreamEntry[] res13 = db.StreamRange("race:france", 1712668482289, 1712668482291);

        foreach (StreamEntry entry in res13)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }
        // >>> 1712668482289-0: [rider: Castilla, speed: 30.199999999999999, position: 1, location_id: 1]
```

##### Go

```go
	res13, err := rdb.XRange(ctx, "race:france",
		"1692632086369", "1692632086371",
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res13)
	// >>> [{1692632086370-0 map[location_id:1 position:1 rider:Castilla speed:30.2] 0 0}]
```

##### Java (Synchronous - Jedis)

```java
    List<StreamEntry> res13 = jedis.xrange("race:france",String.valueOf(System.currentTimeMillis()-1000),String.valueOf(System.currentTimeMillis()+1000));
    System.out.println(
      res13
    ); // >>> [1701764734160-0 {rider=Castilla, speed=30.2, location_id=1, position=1}, 1701764734160-1 {rider=Norem, speed=28.8, location_id=1, position=3}, 1701764734161-0 {rider=Prickett, speed=29.7, location_id=1, position=2}, 1701764734162-0 {rider=Castilla, speed=29.9, location_id=1, position=2}]
```

##### JavaScript (Node.js)

```javascript
const res12 = await client.xRange('race:france', '1692629576965', '1692629576967');
console.log(res12); // >>> [{ id: '1692629576966-0', message: { rider: 'Castilla', speed: '30.2', position: '1', location_id: '1' } }]
```

##### Python

```python
res12 = r.xrange("race:france", 1692629576965, 1692629576967)
print(
    res12
)
# >>> [
#       ('1692629576966-0',
#           {'rider': 'Castilla', 'speed': '30.2', 'position': '1', 'location_id': '1'}
#       )
# ]
```

##### Ruby

```ruby
r.del('race:france')
r.xadd('race:france', {'rider' => 'Castilla', 'speed' => '30.2', 'position' => '1', 'location_id' => '1'}, id: '1692632086370-0')
r.xadd('race:france', {'rider' => 'Norem', 'speed' => '28.8', 'position' => '3', 'location_id' => '1'}, id: '1692632094485-0')
res12 = r.xrange('race:france', '1692632086369', '1692632086371')
puts res12.inspect
# >>> [["1692632086370-0", {"rider" => "Castilla", "speed" => "30.2", "position" => "1", "location_id" => "1"}]]
```

##### Rust (Asynchronous)

```rust
        add_france_fixed(&mut r).await;
        if let Ok(res) = r.xrange("race:france", "1692632086369", "1692632086371").await {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![
                            ("rider".to_string(), entry.get::<String>("rider").expect("missing rider")),
                            ("speed".to_string(), entry.get::<String>("speed").expect("missing speed")),
                            ("position".to_string(), entry.get::<String>("position").expect("missing position")),
                            (
                                "location_id".to_string(),
                                entry.get::<String>("location_id").expect("missing location_id"),
                            ),
                        ],
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("1692632086370-0", [("rider", "Castilla"), ("speed", "30.2"), ("position", "1"), ("location_id", "1")])]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xrange("race:france", "1692632086369", "1692632086371") {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![
                            ("rider".to_string(), entry.get::<String>("rider").expect("missing rider")),
                            ("speed".to_string(), entry.get::<String>("speed").expect("missing speed")),
                            ("position".to_string(), entry.get::<String>("position").expect("missing position")),
                            (
                                "location_id".to_string(),
                                entry.get::<String>("location_id").expect("missing location_id"),
                            ),
                        ],
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("1692632086370-0", [("rider", "Castilla"), ("speed", "30.2"), ("position", "1"), ("location_id", "1")])]
        }
```



Tôi chỉ có một entry trong khoảng này. Tuy nhiên với tập dữ liệu thực tế, tôi có thể truy vấn các khoảng hàng giờ, hoặc có thể có rất nhiều phần tử chỉ trong hai mili giây, và kết quả trả về có thể rất lớn. Vì lý do này, [`XRANGE`](https://redis.io/docs/latest/commands/xrange) hỗ trợ tuỳ chọn **COUNT** ở cuối. Bằng cách chỉ định count, tôi chỉ lấy *N* phần tử đầu tiên. Nếu muốn thêm, tôi có thể lấy ID cuối cùng được trả về, tăng phần số thứ tự thêm một, và truy vấn lại. Hãy xem điều này trong ví dụ sau. Giả sử stream `race:france` đã được nạp 4 phần tử. Để bắt đầu duyệt, lấy 2 phần tử mỗi lệnh, tôi bắt đầu với toàn bộ khoảng nhưng với count bằng 2.

*Pattern thực tế: Phân trang entry của stream bằng XRANGE với COUNT để lấy kết quả theo lô*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** XRANGE

**Độ phức tạp (Complexity):**
- XRANGE: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XRANGE race:france - + COUNT 2
1) 1) "1692632086370-0"
   2) 1) "rider"
      2) "Castilla"
      3) "speed"
      4) "30.2"
      5) "position"
      6) "1"
      7) "location_id"
      8) "1"
2) 1) "1692632094485-0"
   2) 1) "rider"
      2) "Norem"
      3) "speed"
      4) "28.8"
      5) "position"
      6) "3"
      7) "location_id"
      8) "1"
```

##### C#

```csharp
        StreamEntry[] res14 = db.StreamRange("race:france", "-", "+", 2);

        foreach (StreamEntry entry in res14)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }
        // >>> 1712668482289-0: [rider: Castilla, speed: 30.199999999999999, position: 1, location_id: 1]
        // >>> 1712668766534-1: [rider: Norem, speed: 28.800000000000001, position: 3, location_id: 1]
```

##### Go

```go
	res14, err := rdb.XRangeN(ctx, "race:france", "-", "+", 2).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res14)
	// >>> [{1692632086370-0 map[location_id:1 position:1 rider:Castilla speed:30.2] 0 0} {1692632094485-0 map[location_id:1 position:3 rider:Norem speed:28.8] 0 0}]
```

##### Java (Synchronous - Jedis)

```java
    List<StreamEntry> res14 = jedis.xrange("race:france","-","+",2);
    System.out.println(res14); // >>> [1701764887638-0 {rider=Castilla, speed=30.2, location_id=1, position=1}, 1701764887638-1 {rider=Norem, speed=28.8, location_id=1, position=3}]
```

##### JavaScript (Node.js)

```javascript
const res13 = await client.xRange('race:france', '-', '+', {COUNT: 2});
console.log(res13); // >>> [{ id: '1692629576966-0', message: { rider: 'Castilla', speed: '30.2', position: '1', location_id: '1' } }, { id: '1692629594113-0', message: { rider: 'Norem', speed: '28.8', position: '3', location_id: '1' } }]
```

##### Python

```python
res13 = r.xrange("race:france", "-", "+", 2)
print(
    res13
)
# >>> [
#   ('1692629576966-0',
#       {'rider': 'Castilla', 'speed': '30.2', 'position': '1', 'location_id': '1'}
#   ),
#   ('1692629594113-0',
#       {'rider': 'Norem', 'speed': '28.8', 'position': '3', 'location_id': '1'}
#   )
# ]
```

##### Ruby

```ruby
r.del('race:france')
r.xadd('race:france', {'rider' => 'Castilla', 'speed' => '30.2', 'position' => '1', 'location_id' => '1'}, id: '1692632086370-0')
r.xadd('race:france', {'rider' => 'Norem', 'speed' => '28.8', 'position' => '3', 'location_id' => '1'}, id: '1692632094485-0')
r.xadd('race:france', {'rider' => 'Prickett', 'speed' => '29.7', 'position' => '2', 'location_id' => '1'}, id: '1692632102976-0')
r.xadd('race:france', {'rider' => 'Castilla', 'speed' => '29.9', 'position' => '1', 'location_id' => '2'}, id: '1692632147973-0')
res13 = r.xrange('race:france', '-', '+', count: 2)
puts res13.inspect
# >>> [["1692632086370-0", {"rider" => "Castilla", "speed" => "30.2", "position" => "1", "location_id" => "1"}],
#  ["1692632094485-0", {"rider" => "Norem", "speed" => "28.8", "position" => "3", "location_id" => "1"}]]
```

##### Rust (Asynchronous)

```rust
        add_france_fixed(&mut r).await;
        if let Ok(res) = r.xrange_count("race:france", "-", "+", 2).await {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![
                            ("rider".to_string(), entry.get::<String>("rider").expect("missing rider")),
                            ("speed".to_string(), entry.get::<String>("speed").expect("missing speed")),
                            ("position".to_string(), entry.get::<String>("position").expect("missing position")),
                            (
                                "location_id".to_string(),
                                entry.get::<String>("location_id").expect("missing location_id"),
                            ),
                        ],
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("1692632086370-0", [("rider", "Castilla"), ("speed", "30.2"), ("position", "1"), ("location_id", "1")]), ("1692632094485-0", [("rider", "Norem"), ("speed", "28.8"), ("position", "3"), ("location_id", "1")])]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xrange_count("race:france", "-", "+", 2) {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![
                            ("rider".to_string(), entry.get::<String>("rider").expect("missing rider")),
                            ("speed".to_string(), entry.get::<String>("speed").expect("missing speed")),
                            ("position".to_string(), entry.get::<String>("position").expect("missing position")),
                            (
                                "location_id".to_string(),
                                entry.get::<String>("location_id").expect("missing location_id"),
                            ),
                        ],
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("1692632086370-0", [("rider", "Castilla"), ("speed", "30.2"), ("position", "1"), ("location_id", "1")]), ("1692632094485-0", [("rider", "Norem"), ("speed", "28.8"), ("position", "3"), ("location_id", "1")])]
        }
```



Để tiếp tục duyệt với hai phần tử tiếp theo, tôi phải lấy ID cuối cùng được trả về, tức là `1692632094485-0`, và thêm tiền tố `(` vào nó. Khoảng không bao gồm đầu mút (exclusive) thu được, trong trường hợp này là `(1692632094485-0`, giờ có thể dùng làm đối số *start* mới cho lời gọi [`XRANGE`](https://redis.io/docs/latest/commands/xrange) tiếp theo:

*Pattern thực tế: Tiếp tục phân trang bằng cú pháp khoảng exclusive với tiền tố ( để bỏ qua entry đã lấy cuối cùng*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** XRANGE

**Độ phức tạp (Complexity):**
- XRANGE: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XRANGE race:france (1692632094485-0 + COUNT 2
1) 1) "1692632102976-0"
   2) 1) "rider"
      2) "Prickett"
      3) "speed"
      4) "29.7"
      5) "position"
      6) "2"
      7) "location_id"
      8) "1"
2) 1) "1692632147973-0"
   2) 1) "rider"
      2) "Castilla"
      3) "speed"
      4) "29.9"
      5) "position"
      6) "1"
      7) "location_id"
      8) "2"
```

##### C#

```csharp
        StreamEntry[] res15 = db.StreamRange("race:france", "(1712668766534-1", "+", 2);

        foreach (StreamEntry entry in res15)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }
        // >>> 1712669055705-0: [rider: Prickett, speed: 29.699999999999999, position: 2, location_id: 1]
        // >>> 1712675674750-0: [rider: Castilla, speed: 29.899999999999999, position: 1, location_id: 2]
```

##### Go

```go
	res15, err := rdb.XRangeN(ctx, "race:france",
		"(1692632094485-0", "+", 2,
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res15)
	// >>> [{1692632102976-0 map[location_id:1 position:2 rider:Prickett speed:29.7] 0 0} {1692632147973-0 map[location_id:2 position:1 rider:Castilla speed:29.9] 0 0}]
```

##### Java (Synchronous - Jedis)

```java
    List<StreamEntry> res15 = jedis.xrange("race:france",String.valueOf(System.currentTimeMillis()-1000)+"-0","+",2);
    System.out.println(res15); // >>> [1701764887638-0 {rider=Castilla, speed=30.2, location_id=1, position=1}, 1701764887638-1 {rider=Norem, speed=28.8, location_id=1, position=3}]
```

##### JavaScript (Node.js)

```javascript
const res14 = await client.xRange('race:france', '(1692629594113-0', '+', {COUNT: 2});
console.log(res14); // >>> [{ id: '1692629613374-0', message: { rider: 'Prickett', speed: '29.7', position: '2', location_id: '1' } }, { id: '1692629676124-0', message: { rider: 'Castilla', speed: '29.9', position: '1', location_id: '2' } }]
```

##### Python

```python
res14 = r.xrange("race:france", "(1692629594113-0", "+", 2)
print(
    res14
)
# >>> [
#   ('1692629613374-0',
#       {'rider': 'Prickett', 'speed': '29.7', 'position': '2', 'location_id': '1'}
#   ),
#   ('1692629676124-0',
#       {'rider': 'Castilla', 'speed': '29.9', 'position': '1', 'location_id': '2'}
#   )
# ]
```

##### Ruby

```ruby
r.del('race:france')
r.xadd('race:france', {'rider' => 'Castilla', 'speed' => '30.2', 'position' => '1', 'location_id' => '1'}, id: '1692632086370-0')
r.xadd('race:france', {'rider' => 'Norem', 'speed' => '28.8', 'position' => '3', 'location_id' => '1'}, id: '1692632094485-0')
r.xadd('race:france', {'rider' => 'Prickett', 'speed' => '29.7', 'position' => '2', 'location_id' => '1'}, id: '1692632102976-0')
r.xadd('race:france', {'rider' => 'Castilla', 'speed' => '29.9', 'position' => '1', 'location_id' => '2'}, id: '1692632147973-0')
res14 = r.xrange('race:france', '(1692632094485-0', '+', count: 2)
puts res14.inspect
# >>> [["1692632102976-0", {"rider" => "Prickett", "speed" => "29.7", "position" => "2", "location_id" => "1"}],
#  ["1692632147973-0", {"rider" => "Castilla", "speed" => "29.9", "position" => "1", "location_id" => "2"}]]
```

##### Rust (Asynchronous)

```rust
        add_france_fixed(&mut r).await;
        if let Ok(res) = r.xrange_count("race:france", "(1692632094485-0", "+", 2).await {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![
                            ("rider".to_string(), entry.get::<String>("rider").expect("missing rider")),
                            ("speed".to_string(), entry.get::<String>("speed").expect("missing speed")),
                            ("position".to_string(), entry.get::<String>("position").expect("missing position")),
                            (
                                "location_id".to_string(),
                                entry.get::<String>("location_id").expect("missing location_id"),
                            ),
                        ],
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("1692632102976-0", [("rider", "Prickett"), ("speed", "29.7"), ("position", "2"), ("location_id", "1")]), ("1692632147973-0", [("rider", "Castilla"), ("speed", "29.9"), ("position", "1"), ("location_id", "2")])]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xrange_count("race:france", "(1692632094485-0", "+", 2) {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![
                            ("rider".to_string(), entry.get::<String>("rider").expect("missing rider")),
                            ("speed".to_string(), entry.get::<String>("speed").expect("missing speed")),
                            ("position".to_string(), entry.get::<String>("position").expect("missing position")),
                            (
                                "location_id".to_string(),
                                entry.get::<String>("location_id").expect("missing location_id"),
                            ),
                        ],
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("1692632102976-0", [("rider", "Prickett"), ("speed", "29.7"), ("position", "2"), ("location_id", "1")]), ("1692632147973-0", [("rider", "Castilla"), ("speed", "29.9"), ("position", "1"), ("location_id", "2")])]
        }
```



Giờ ta đã lấy được 4 phần tử từ một stream chỉ có 4 entry, nếu cố lấy thêm phần tử, ta sẽ nhận một mảng rỗng:

*Pattern thực tế: Xử lý kết quả rỗng khi phân trang tới cuối stream*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** XRANGE

**Độ phức tạp (Complexity):**
- XRANGE: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XRANGE race:france (1692632147973-0 + COUNT 2
(empty array)
```

##### C#

```csharp
        StreamEntry[] res16 = db.StreamRange("race:france", "(1712675674750-0", "+", 2);

        foreach (StreamEntry entry in res16)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }
        // >>> <empty array>
```

##### Go

```go
	res16, err := rdb.XRangeN(ctx, "race:france",
		"(1692632147973-0", "+", 2,
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res16)
	// >>> []
```

##### Java (Synchronous - Jedis)

```java
    List<StreamEntry> res16 = jedis.xrange("race:france",String.valueOf(System.currentTimeMillis()+1000)+"-0","+",2);
    System.out.println(res16); // >>> []
```

##### JavaScript (Node.js)

```javascript
const res15 = await client.xRange('race:france', '(1692629676124-0', '+', {COUNT: 2});
console.log(res15); // >>> []
```

##### Python

```python
res15 = r.xrange("race:france", "(1692629676124-0", "+", 2)
print(res15)  # >>> []
```

##### Ruby

```ruby
res15 = r.xrange('race:france', '(1692632147973-0', '+', count: 2)
puts res15.inspect # >>> []
```

##### Rust (Asynchronous)

```rust
        add_france_fixed(&mut r).await;
        if let Ok(res) = r.xrange_count("race:france", "(1692632147973-0", "+", 2).await {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![
                            ("rider".to_string(), entry.get::<String>("rider").expect("missing rider")),
                            ("speed".to_string(), entry.get::<String>("speed").expect("missing speed")),
                            ("position".to_string(), entry.get::<String>("position").expect("missing position")),
                            (
                                "location_id".to_string(),
                                entry.get::<String>("location_id").expect("missing location_id"),
                            ),
                        ],
                    )
                })
                .collect();
            println!("{view:?}"); // >>> []
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xrange_count("race:france", "(1692632147973-0", "+", 2) {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![
                            ("rider".to_string(), entry.get::<String>("rider").expect("missing rider")),
                            ("speed".to_string(), entry.get::<String>("speed").expect("missing speed")),
                            ("position".to_string(), entry.get::<String>("position").expect("missing position")),
                            (
                                "location_id".to_string(),
                                entry.get::<String>("location_id").expect("missing location_id"),
                            ),
                        ],
                    )
                })
                .collect();
            println!("{view:?}"); // >>> []
        }
```



Vì độ phức tạp của [`XRANGE`](https://redis.io/docs/latest/commands/xrange) là *O(log(N))* để tìm vị trí, rồi *O(M)* để trả về M phần tử, với count nhỏ lệnh có độ phức tạp thời gian logarit, nghĩa là mỗi bước duyệt đều nhanh. Vì vậy [`XRANGE`](https://redis.io/docs/latest/commands/xrange) cũng là *bộ duyệt stream (streams iterator)* trên thực tế và không cần một lệnh **XSCAN**.

Lệnh [`XREVRANGE`](https://redis.io/docs/latest/commands/xrevrange) tương đương [`XRANGE`](https://redis.io/docs/latest/commands/xrange) nhưng trả về các phần tử theo thứ tự đảo ngược, nên một cách dùng thực tế của [`XREVRANGE`](https://redis.io/docs/latest/commands/xrevrange) là kiểm tra phần tử cuối cùng trong một Stream:

*Nền tảng: Lấy entry của stream theo thứ tự ngược bằng XREVRANGE khi bạn cần các entry mới nhất trước*

**Lệnh (Commands):** XREVRANGE

**Độ phức tạp (Complexity):**
- XREVRANGE: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XREVRANGE race:france + - COUNT 1
1) 1) "1692632147973-0"
   2) 1) "rider"
      2) "Castilla"
      3) "speed"
      4) "29.9"
      5) "position"
      6) "1"
      7) "location_id"
      8) "2"
```

##### C#

```csharp
        StreamEntry[] res17 = db.StreamRange("race:france", "+", "-", 1, Order.Descending);

        foreach (StreamEntry entry in res17)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }
        // >>> 1712675674750-0: [rider: Castilla, speed: 29.899999999999999, position: 1, location_id: 2]
```

##### Go

```go
	res17, err := rdb.XRevRangeN(ctx, "race:france", "+", "-", 1).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res17)
	// >>> [{1692632147973-0 map[location_id:2 position:1 rider:Castilla speed:29.9] 0 0}]
```

##### Java (Synchronous - Jedis)

```java
    List<StreamEntry> res17 = jedis.xrevrange("race:france","+","-",1);
    System.out.println(res17); // >>> [1701765218592-0 {rider=Castilla, speed=29.9, location_id=1, position=2}]
```

##### JavaScript (Node.js)

```javascript
const res16 = await client.xRevRange('race:france', '+', '-', {COUNT: 1});
console.log(
  res16
); // >>> [{ id: '1692629676124-0', message: { rider: 'Castilla', speed: '29.9', position: '1', location_id: '2' } }]
```

##### Python

```python
res16 = r.xrevrange("race:france", "+", "-", 1)
print(
    res16
)
# >>> [
#       ('1692629676124-0',
#           {'rider': 'Castilla', 'speed': '29.9', 'position': '1', 'location_id': '2'}
#       )
# ]
```

##### Ruby

```ruby
res16 = r.xrevrange('race:france', '+', '-', count: 1)
puts res16.inspect
# >>> [["1692632147973-0", {"rider" => "Castilla", "speed" => "29.9", "position" => "1", "location_id" => "2"}]]
```

##### Rust (Asynchronous)

```rust
        add_france_fixed(&mut r).await;
        if let Ok(res) = r.xrevrange_count("race:france", "+", "-", 1).await {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![
                            ("rider".to_string(), entry.get::<String>("rider").expect("missing rider")),
                            ("speed".to_string(), entry.get::<String>("speed").expect("missing speed")),
                            ("position".to_string(), entry.get::<String>("position").expect("missing position")),
                            (
                                "location_id".to_string(),
                                entry.get::<String>("location_id").expect("missing location_id"),
                            ),
                        ],
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("1692632147973-0", [("rider", "Castilla"), ("speed", "29.9"), ("position", "1"), ("location_id", "2")])]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xrevrange_count("race:france", "+", "-", 1) {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![
                            ("rider".to_string(), entry.get::<String>("rider").expect("missing rider")),
                            ("speed".to_string(), entry.get::<String>("speed").expect("missing speed")),
                            ("position".to_string(), entry.get::<String>("position").expect("missing position")),
                            (
                                "location_id".to_string(),
                                entry.get::<String>("location_id").expect("missing location_id"),
                            ),
                        ],
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("1692632147973-0", [("rider", "Castilla"), ("speed", "29.9"), ("position", "1"), ("location_id", "2")])]
        }
```



Lưu ý rằng lệnh [`XREVRANGE`](https://redis.io/docs/latest/commands/xrevrange) nhận các đối số *start* và *stop* theo thứ tự ngược.

## Lắng nghe phần tử mới với XREAD (Listening for new items with XREAD)

Khi không muốn truy cập phần tử theo khoảng trong stream, thường thì điều ta muốn là *đăng ký (subscribe)* nhận các phần tử mới đến stream. Khái niệm này có vẻ liên quan tới Redis Pub/Sub, nơi bạn subscribe một channel, hoặc tới Redis blocking list, nơi bạn chờ một key có phần tử mới để lấy, nhưng có những khác biệt căn bản trong cách bạn tiêu thụ một stream:

1. Một stream có thể có nhiều client (consumer) đang chờ dữ liệu. Mặc định, mọi phần tử mới sẽ được giao tới *mọi consumer* đang chờ dữ liệu trong stream đó. Hành vi này khác với blocking list, nơi mỗi consumer sẽ nhận một phần tử khác nhau. Tuy nhiên, khả năng *fan out* tới nhiều consumer thì giống Pub/Sub.
2. Trong khi ở Pub/Sub message là *fire and forget* (gửi rồi quên) và không bao giờ được lưu, và khi dùng blocking list, message mà client nhận được sẽ bị *pop* (thực chất là bị xoá) khỏi list, thì stream hoạt động theo cách khác căn bản. Mọi message được nối vào stream vô thời hạn (trừ khi user yêu cầu xoá entry một cách tường minh): các consumer khác nhau sẽ biết đâu là message mới theo góc nhìn của mình bằng cách nhớ ID của message cuối cùng đã nhận.
3. Consumer Group của Stream cung cấp một mức kiểm soát mà Pub/Sub hay blocking list không đạt được, với các group khác nhau cho cùng một stream, xác nhận tường minh các phần tử đã xử lý, khả năng xem các phần tử đang chờ, nhận (claim) các message chưa được xử lý, và khả năng nhìn thấy lịch sử nhất quán cho từng client, client chỉ có thể thấy lịch sử message riêng của mình.

Lệnh cung cấp khả năng lắng nghe message mới đến stream có tên là [`XREAD`](https://redis.io/docs/latest/commands/xread). Nó phức tạp hơn [`XRANGE`](https://redis.io/docs/latest/commands/xrange) một chút, nên ta sẽ bắt đầu bằng các dạng đơn giản, và sau đó sẽ trình bày bố cục đầy đủ của lệnh.

*Nền tảng: Đọc entry từ một stream bắt đầu từ một ID cụ thể bằng XREAD (dạng non-blocking)*

**Lệnh (Commands):** XREAD

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XREAD COUNT 2 STREAMS race:france 0
1) 1) "race:france"
   2) 1) 1) "1692632086370-0"
         2) 1) "rider"
            2) "Castilla"
            3) "speed"
            4) "30.2"
            5) "position"
            6) "1"
            7) "location_id"
... output truncated for AI-facing Markdown ...
         2) 1) "rider"
            2) "Norem"
            3) "speed"
            4) "28.8"
            5) "position"
            6) "3"
            7) "location_id"
            8) "1"
```

##### C#

```csharp
        StreamEntry[] res18 = db.StreamRead("race:france", 0, 2);

        foreach (StreamEntry entry in res18)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }
        // >>> 1712668482289-0: [rider: Castilla, speed: 30.199999999999999, position: 1, location_id: 1]
        // >>> 1712668766534-1: [rider: Norem, speed: 28.800000000000001, position: 3, location_id: 1]
```

##### Go

```go
	res18, err := rdb.XRead(ctx, &redis.XReadArgs{
		Streams: []string{"race:france", "0"},
		Count:   2,
	}).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res18)
	// >>> [{race:france [{1692632086370-0 map[location_id:1 position:1 rider:Castilla speed:30.2] 0 0} {1692632094485-0 map[location_id:1 position:3 rider:Norem speed:28.8] 0 0}]}]
```

##### Java (Synchronous - Jedis)

```java
    List<Map.Entry<String, List<StreamEntry>>> res18= jedis.xread(XReadParams.xReadParams().count(2),new HashMap<String,StreamEntryID>(){{put("race:france",new StreamEntryID());}});
    System.out.println(
      res18
    ); // >>> [race:france=[1701765384638-0 {rider=Castilla, speed=30.2, location_id=1, position=1}, 1701765384638-1 {rider=Norem, speed=28.8, location_id=1, position=3}]]
```

##### JavaScript (Node.js)

```javascript
const res17 = await client.xRead({
  key: 'race:france',
  id: '0-0'
}, {
  COUNT: 2
});
console.log(res17); // >>> [{ name: 'race:france', messages: [{ id: '1692629576966-0', message: { rider: 'Castilla', speed: '30.2', position: '1', location_id: '1' } }, { id: '1692629594113-0', message: { rider: 'Norem', speed: '28.8', position: '3', location_id: '1' } }] }]
```

##### Python

```python
res17 = r.xread(streams={"race:france": 0}, count=2)
print(
    res17
)
# >>> [
#       ['race:france', [
#       ('1692629576966-0',
#           {'rider': 'Castilla', 'speed': '30.2', 'position': '1', 'location_id': '1'}
#       ),
#       ('1692629594113-0',
#           {'rider': 'Norem', 'speed': '28.8', 'position': '3', 'location_id': '1'}
#       )
#       ]
#       ]
#   ]
```

##### Ruby

```ruby
res17 = r.xread(['race:france'], ['0'], count: 2)
puts res17.inspect
# >>> {"race:france"=>[["1692632086370-0", {"rider" => "Castilla", "speed" => "30.2", "position" => "1", "location_id" => "1"}],
#                  ["1692632094485-0", {"rider" => "Norem", "speed" => "28.8", "position" => "3", "location_id" => "1"}]]}
```

##### Rust (Asynchronous)

```rust
        add_france_fixed(&mut r).await;
        let opts = StreamReadOptions::default().count(2);
        if let Ok(res) = r.xread_options(&["race:france"], &["0"], &opts).await {
            let res: Option<StreamReadReply> = res;
            let view: Vec<_> = res
                .expect("xread should return data")
                .keys
                .iter()
                .map(|stream| {
                    (
                        stream.key.clone(),
                        stream
                            .ids
                            .iter()
                            .map(|entry| {
                                (
                                    entry.id.clone(),
                                    vec![
                                        ("rider".to_string(), entry.get::<String>("rider").expect("missing rider")),
                                        ("speed".to_string(), entry.get::<String>("speed").expect("missing speed")),
                                        ("position".to_string(), entry.get::<String>("position").expect("missing position")),
                                        (
                                            "location_id".to_string(),
                                            entry.get::<String>("location_id").expect("missing location_id"),
                                        ),
                                    ],
                                )
                            })
                            .collect::<Vec<_>>(),
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("race:france", [("1692632086370-0", [("rider", "Castilla"), ("speed", "30.2"), ("position", "1"), ("location_id", "1")]), ("1692632094485-0", [("rider", "Norem"), ("speed", "28.8"), ("position", "3"), ("location_id", "1")])])]
        }
```

##### Rust (Synchronous)

```rust
        let opts = StreamReadOptions::default().count(2);
        if let Ok(res) = r.xread_options(&["race:france"], &["0"], &opts) {
            let res: Option<StreamReadReply> = res;
            let reply = res.expect("xread should return data");
            let view: Vec<_> = reply
                .keys
                .iter()
                .map(|stream| {
                    (
                        stream.key.clone(),
                        stream
                            .ids
                            .iter()
                            .map(|entry| {
                                (
                                    entry.id.clone(),
                                    vec![
                                        ("rider".to_string(), entry.get::<String>("rider").expect("missing rider")),
                                        ("speed".to_string(), entry.get::<String>("speed").expect("missing speed")),
                                        ("position".to_string(), entry.get::<String>("position").expect("missing position")),
                                        (
                                            "location_id".to_string(),
                                            entry.get::<String>("location_id").expect("missing location_id"),
                                        ),
                                    ],
                                )
                            })
                            .collect::<Vec<_>>(),
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("race:france", [("1692632086370-0", [("rider", "Castilla"), ("speed", "30.2"), ("position", "1"), ("location_id", "1")]), ("1692632094485-0", [("rider", "Norem"), ("speed", "28.8"), ("position", "3"), ("location_id", "1")])])]
        }
```



Trên đây là dạng non-blocking của [`XREAD`](https://redis.io/docs/latest/commands/xread). Lưu ý rằng tuỳ chọn **COUNT** không bắt buộc, thực tế tuỳ chọn bắt buộc duy nhất của lệnh là **STREAMS**, chỉ định một danh sách key cùng ID lớn nhất tương ứng mà consumer gọi lệnh đã thấy ở mỗi stream, để lệnh chỉ cung cấp cho client các message có ID lớn hơn ID ta chỉ định.

Trong lệnh trên ta viết `STREAMS race:france 0`, nghĩa là ta muốn mọi message trong Stream `race:france` có ID lớn hơn `0-0`. Như bạn thấy trong ví dụ trên, lệnh trả về tên key, vì thực tế có thể gọi lệnh này với nhiều key để đọc từ các stream khác nhau cùng lúc. Ví dụ, tôi có thể viết: `STREAMS race:france race:italy 0 0`. Lưu ý rằng sau tuỳ chọn **STREAMS** ta cần cung cấp các tên key, rồi mới tới các ID. Vì lý do này, tuỳ chọn **STREAMS** luôn phải là tuỳ chọn cuối cùng.
Mọi tuỳ chọn khác phải đứng trước tuỳ chọn **STREAMS**.

Ngoài việc [`XREAD`](https://redis.io/docs/latest/commands/xread) có thể truy cập nhiều stream cùng lúc, và ta có thể chỉ định ID cuối cùng mình có để chỉ lấy các message mới hơn, ở dạng đơn giản này lệnh không làm gì quá khác so với [`XRANGE`](https://redis.io/docs/latest/commands/xrange). Tuy nhiên, phần thú vị là ta có thể dễ dàng biến [`XREAD`](https://redis.io/docs/latest/commands/xread) thành một *lệnh blocking*, bằng cách chỉ định đối số **BLOCK**:

```
> XREAD BLOCK 0 STREAMS race:france $
```

Lưu ý rằng trong ví dụ trên, ngoài việc bỏ **COUNT**, tôi chỉ định tuỳ chọn mới **BLOCK** với timeout 0 mili giây (nghĩa là không bao giờ timeout). Hơn nữa, thay vì truyền một ID bình thường cho stream `race:france`, tôi truyền ID đặc biệt `$`. ID đặc biệt này nghĩa là [`XREAD`](https://redis.io/docs/latest/commands/xread) nên dùng ID lớn nhất đã được lưu trong stream `race:france` làm ID cuối cùng, để ta chỉ nhận các message *mới*, bắt đầu từ lúc ta bắt đầu lắng nghe. Theo một cách nào đó, điều này giống lệnh Unix `tail -f`.

Lưu ý rằng khi dùng tuỳ chọn **BLOCK**, ta không bắt buộc phải dùng ID đặc biệt `$`. Ta có thể dùng bất kỳ ID hợp lệ nào. Nếu lệnh có thể phục vụ yêu cầu ngay mà không cần block, nó sẽ làm vậy, ngược lại nó sẽ block. Thông thường nếu muốn tiêu thụ stream bắt đầu từ các entry mới, ta bắt đầu với ID `$`, và sau đó tiếp tục dùng ID của message nhận được cuối cùng cho lời gọi tiếp theo, và cứ thế.

Dạng blocking của [`XREAD`](https://redis.io/docs/latest/commands/xread) cũng có thể lắng nghe nhiều Stream, chỉ bằng cách chỉ định nhiều tên key. Nếu yêu cầu có thể được phục vụ đồng bộ vì có ít nhất một stream có phần tử lớn hơn ID tương ứng mà ta chỉ định, nó trả về kết quả. Ngược lại, lệnh sẽ block và trả về các phần tử của stream đầu tiên có dữ liệu mới (theo ID được chỉ định).

Tương tự các thao tác list blocking, việc đọc stream blocking là *công bằng (fair)* từ góc nhìn của các client đang chờ dữ liệu, vì ngữ nghĩa theo kiểu FIFO. Client đầu tiên block trên một stream sẽ là client đầu tiên được bỏ block khi có phần tử mới.

[`XREAD`](https://redis.io/docs/latest/commands/xread) không có tuỳ chọn nào khác ngoài **COUNT** và **BLOCK**, nên nó là một lệnh khá cơ bản với mục đích cụ thể là gắn consumer vào một hoặc nhiều stream. Các tính năng mạnh hơn để tiêu thụ stream có sẵn qua API consumer group, tuy nhiên việc đọc qua consumer group được hiện thực bằng một lệnh khác gọi là [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup), được trình bày ở phần tiếp theo của hướng dẫn này.

## Consumer group (Consumer groups)

Khi nhiệm vụ là tiêu thụ cùng một stream từ các client khác nhau, thì [`XREAD`](https://redis.io/docs/latest/commands/xread) đã cung cấp cách *fan-out* tới N client, có thể dùng thêm replica để tăng khả năng mở rộng việc đọc. Tuy nhiên, trong một số bài toán, điều ta muốn không phải là cung cấp cùng một luồng message cho nhiều client, mà là cung cấp *các tập con khác nhau* của message từ cùng một stream cho nhiều client. Một trường hợp hiển nhiên mà điều này hữu ích là các message xử lý chậm: khả năng có N worker khác nhau nhận các phần khác nhau của stream cho phép ta mở rộng việc xử lý message, bằng cách định tuyến các message khác nhau tới các worker khác nhau sẵn sàng làm thêm việc.

Trên thực tế, nếu ta hình dung có ba consumer C1, C2, C3, và một stream chứa các message 1, 2, 3, 4, 5, 6, 7, thì điều ta muốn là phục vụ message theo sơ đồ sau:

```
1 -> C1
2 -> C2
3 -> C3
4 -> C1
5 -> C2
6 -> C3
7 -> C1
```

Để đạt được điều này, Redis dùng một khái niệm gọi là *consumer group*. Rất quan trọng cần hiểu rằng, xét về mặt hiện thực, Redis consumer group không liên quan gì tới consumer group của Kafka (TM). Nhưng chúng giống nhau về chức năng, nên tôi quyết định giữ thuật ngữ của Kafka (TM), vì nó là nơi ban đầu đã phổ biến ý tưởng này.

Một consumer group giống như một *consumer giả (pseudo consumer)* lấy dữ liệu từ stream, và thực ra phục vụ nhiều consumer, đồng thời cung cấp một số đảm bảo:

1. Mỗi message được phục vụ cho một consumer khác nhau, nên không thể có chuyện cùng một message được giao cho nhiều consumer.
2. Trong một consumer group, consumer được định danh bằng một tên, là một string phân biệt hoa thường mà các client hiện thực consumer phải tự chọn. Điều này có nghĩa là ngay cả sau khi mất kết nối, consumer group của stream vẫn giữ toàn bộ trạng thái, vì client sẽ lại khai báo mình là cùng một consumer. Tuy nhiên, điều này cũng có nghĩa là client có trách nhiệm cung cấp một định danh duy nhất.
3. Mỗi consumer group có khái niệm *ID đầu tiên chưa bao giờ được tiêu thụ*, để khi một consumer yêu cầu message mới, nó có thể chỉ cung cấp các message chưa từng được giao trước đó.
4. Tuy nhiên, tiêu thụ một message đòi hỏi một xác nhận (acknowledgment) tường minh bằng một lệnh cụ thể. Redis hiểu xác nhận đó là: message này đã được xử lý đúng nên có thể được loại khỏi consumer group.
5. Một consumer group theo dõi mọi message đang chờ (pending), tức là các message đã được giao cho một consumer nào đó của consumer group nhưng chưa được xác nhận là đã xử lý. Nhờ tính năng này, khi truy cập lịch sử message của một stream, mỗi consumer *sẽ chỉ thấy các message đã được giao cho nó*.

Theo một cách nào đó, có thể hình dung consumer group như một *lượng trạng thái* nào đó về một stream:

```
+----------------------------------------+
| consumer_group_name: mygroup           |
| consumer_group_stream: somekey         |
| last_delivered_id: 1292309234234-92    |
|                                        |
| consumers:                             |
|    "consumer-1" with pending messages  |
|       1292309234234-4                  |
|       1292309234232-8                  |
|    "consumer-42" with pending messages |
|       ... (and so forth)               |
+----------------------------------------+
```

Nếu nhìn từ góc độ này, rất đơn giản để hiểu consumer group có thể làm gì, làm sao nó có thể chỉ cung cấp cho consumer lịch sử message đang chờ của chúng, và làm sao các consumer yêu cầu message mới sẽ chỉ được phục vụ các message ID lớn hơn `last_delivered_id`. Đồng thời, nếu xem consumer group như một cấu trúc dữ liệu phụ trợ cho Redis stream, hiển nhiên một stream có thể có nhiều consumer group, với các tập consumer khác nhau. Thực tế, cùng một stream thậm chí có thể có client đọc không qua consumer group bằng [`XREAD`](https://redis.io/docs/latest/commands/xread), và client đọc bằng [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) trong các consumer group khác nhau.

Giờ là lúc đi sâu vào các lệnh consumer group cơ bản. Chúng gồm:

* [`XGROUP`](https://redis.io/docs/latest/commands/xgroup) dùng để tạo, huỷ và quản lý consumer group.
* [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) dùng để đọc từ một stream thông qua một consumer group.
* [`XACK`](https://redis.io/docs/latest/commands/xack) là lệnh cho phép consumer đánh dấu một message đang chờ là đã được xử lý đúng.
* [`XNACK`](https://redis.io/docs/latest/commands/xnack) là lệnh cho phép consumer trả các message đang chờ về lại group mà không xác nhận chúng, khiến chúng ngay lập tức có thể được giao lại cho consumer khác.
* [`XACKDEL`](https://redis.io/docs/latest/commands/xackdel) kết hợp xác nhận và xoá trong một thao tác nguyên tử duy nhất, với khả năng kiểm soát tốt hơn các tham chiếu của consumer group.

## Tạo một consumer group (Creating a consumer group)

Giả sử tôi đã có một key `race:france` kiểu stream, để tạo một consumer group tôi chỉ cần làm như sau:

*Nền tảng: Tạo một consumer group cho stream bằng XGROUP CREATE để cho phép tiêu thụ message có phối hợp*

**Lệnh (Commands):** XGROUP

**Độ phức tạp (Complexity):**
- XGROUP: Tùy theo subcommand

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XGROUP CREATE race:france france_riders $
OK
```

##### C#

```csharp
        bool res19 = db.StreamCreateConsumerGroup("race:france", "france_riders", "$");
        Console.WriteLine(res19);   // >>> true
```

##### Go

```go
	res19, err := rdb.XGroupCreate(ctx, "race:france", "france_riders", "$").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res19) // >>> OK
```

##### Java (Synchronous - Jedis)

```java
    String res19 = jedis.xgroupCreate("race:france","france_riders",StreamEntryID.LAST_ENTRY,false);
    System.out.println(res19); // >>> OK
```

##### JavaScript (Node.js)

```javascript
const res18 = await client.xGroupCreate('race:france', 'france_riders', '$');
console.log(res18); // >>> OK
```

##### Python

```python
res18 = r.xgroup_create("race:france", "france_riders", "$")
print(res18)  # >>> True
```

##### Ruby

```ruby
r.del('race:france')
r.xadd('race:france', {'rider' => 'Castilla'}, id: '1692632086370-0')
res18 = r.xgroup(:create, 'race:france', 'france_riders', '$')
puts res18 # >>> OK
```

##### Rust (Asynchronous)

```rust
        add_france_fixed(&mut r).await;
        if let Ok(res) = r.xgroup_create("race:france", "france_riders", "$").await {
            let res: () = res;
            let _ = res;
            println!("OK"); // >>> OK
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xgroup_create("race:france", "france_riders", "$") {
            let res: () = res;
            let _ = res;
            println!("OK"); // >>> OK
        }
```



Như bạn thấy trong lệnh trên, khi tạo consumer group ta phải chỉ định một ID, trong ví dụ chỉ là `$`. Điều này cần thiết vì consumer group, ngoài các trạng thái khác, phải biết message nào cần phục vụ tiếp theo cho consumer đầu tiên kết nối, tức là *message ID cuối cùng* lúc group vừa được tạo là gì. Nếu ta cung cấp `$` như đã làm, thì chỉ các message mới đến stream kể từ giờ mới được cung cấp cho các consumer trong group. Nếu ta chỉ định `0` thay vào đó, consumer group sẽ tiêu thụ *tất cả* message trong lịch sử của stream ngay từ đầu. Tất nhiên, bạn có thể chỉ định bất kỳ ID hợp lệ nào khác. Điều bạn biết là consumer group sẽ bắt đầu giao các message lớn hơn ID bạn chỉ định. Vì `$` nghĩa là ID lớn nhất hiện tại trong stream, chỉ định `$` sẽ có tác dụng chỉ tiêu thụ các message mới.

[`XGROUP CREATE`](https://redis.io/docs/latest/commands/xgroup-create) cũng hỗ trợ tự động tạo stream nếu nó chưa tồn tại, bằng subcommand tuỳ chọn `MKSTREAM` làm đối số cuối:

*Tạo consumer group và stream một cách nguyên tử bằng XGROUP CREATE với tuỳ chọn MKSTREAM*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** XGROUP

**Độ phức tạp (Complexity):**
- XGROUP: Tùy theo subcommand

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XGROUP CREATE race:italy italy_riders $ MKSTREAM
OK
```

##### C#

```csharp
        bool res20 = db.StreamCreateConsumerGroup("race:italy", "italy_riders", "$", true);
        Console.WriteLine(res20);   // >>> true
```

##### Go

```go
	res20, err := rdb.XGroupCreateMkStream(ctx,
		"race:italy", "italy_riders", "$",
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res20) // >>> OK
```

##### Java (Synchronous - Jedis)

```java
    String res20 = jedis.xgroupCreate("race:italy","italy_riders",StreamEntryID.LAST_ENTRY,true);
    System.out.println(res20); // >>> OK
```

##### JavaScript (Node.js)

```javascript
const res19 = await client.xGroupCreate('race:italy', 'italy_riders', '$', {
  MKSTREAM: true
});
console.log(res19); // >>> OK
```

##### Python

```python
res19 = r.xgroup_create("race:italy", "italy_riders", "$", mkstream=True)
print(res19)  # >>> True
```

##### Ruby

```ruby
r.del('race:italy')
res19 = r.xgroup(:create, 'race:italy', 'italy_riders', '$', mkstream: true)
puts res19 # >>> OK
```

##### Rust (Asynchronous)

```rust
        delete_keys(&mut r, &["race:italy"]).await;
        if let Ok(res) = r.xgroup_create_mkstream("race:italy", "italy_riders", "$").await {
            let res: () = res;
            let _ = res;
            println!("OK"); // >>> OK
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xgroup_create_mkstream("race:italy", "italy_riders", "$") {
            let res: () = res;
            let _ = res;
            println!("OK"); // >>> OK
        }
```



Giờ consumer group đã được tạo, ta có thể ngay lập tức thử đọc message qua consumer group bằng lệnh [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup). Ta sẽ đọc từ các consumer, gọi là Alice và Bob, để xem hệ thống trả về các message khác nhau cho Alice hoặc Bob như thế nào.

[`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) rất giống [`XREAD`](https://redis.io/docs/latest/commands/xread) và cung cấp cùng tuỳ chọn **BLOCK**, còn lại nó là một lệnh đồng bộ. Tuy nhiên có một tuỳ chọn *bắt buộc* luôn phải chỉ định, đó là **GROUP**, với hai đối số: tên consumer group, và tên consumer đang cố đọc. Tuỳ chọn **COUNT** cũng được hỗ trợ và giống hệt trong [`XREAD`](https://redis.io/docs/latest/commands/xread).

Ta sẽ thêm các tay đua vào stream race:italy và thử đọc gì đó bằng consumer group:
Lưu ý: *ở đây rider là tên field, và tên tay đua là giá trị đi kèm. Hãy nhớ rằng các phần tử của stream là các dictionary nhỏ.*

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
special ID" try_it="false" runnable="false" >}}
> XADD race:italy * rider Castilla
"1692632639151-0"
> XADD race:italy * rider Royce
"1692632647899-0"
> XADD race:italy * rider Sam-Bodden
"1692632662819-0"
> XADD race:italy * rider Prickett
"1692632670501-0"
> XADD race:italy * rider Norem
"1692632678249-0"
> XREADGROUP GROUP italy_riders Alice COUNT 1 STREAMS race:italy >
1) 1) "race:italy"
   2) 1) 1) "1692632639151-0"
         2) 1) "rider"
            2) "Castilla"
```

##### C#

```csharp
        RedisValue groupRes = db.StreamAdd(
            "race:italy",
            [new("rider", "Castilla")]
        ); // 1712744323758-0

        groupRes = db.StreamAdd(
            "race:italy",
            [new("rider", "Royce")]
        ); // 1712744358384-0

        groupRes = db.StreamAdd(
            "race:italy",
            [new("rider", "Sam-Bodden")]
        ); // 1712744379676-0

        groupRes = db.StreamAdd(
            "race:italy",
            [new("rider", "Prickett")]
        ); // 1712744399401-0

        groupRes = db.StreamAdd(
            "race:italy",
            [new("rider", "Norem")]
        ); // 1712744413117-0

        StreamEntry[] res21 = db.StreamReadGroup("race:italy", "italy_riders", "Alice", ">", 1);

        foreach (StreamEntry entry in res21)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }
        // >>> 1712744323758-0: [rider: Castilla]
```

##### Go

```go
	_, err = rdb.XAdd(ctx, &redis.XAddArgs{
		Stream: "race:italy",
		Values: map[string]interface{}{"rider": "Castilla"},
	}).Result()
	// >>> 1692632639151-0

	if err != nil {
		panic(err)
	}

	_, err = rdb.XAdd(ctx, &redis.XAddArgs{
		Stream: "race:italy",
		Values: map[string]interface{}{"rider": "Royce"},
	}).Result()
	// >>> 1692632647899-0

	if err != nil {
		panic(err)
	}

	_, err = rdb.XAdd(ctx, &redis.XAddArgs{
		Stream: "race:italy",
		Values: map[string]interface{}{"rider": "Sam-Bodden"},
	}).Result()
	// >>> 1692632662819-0

	if err != nil {
		panic(err)
	}

	_, err = rdb.XAdd(ctx, &redis.XAddArgs{
		Stream: "race:italy",
		Values: map[string]interface{}{"rider": "Prickett"},
	}).Result()
	// >>> 1692632670501-0

	if err != nil {
		panic(err)
	}

	_, err = rdb.XAdd(ctx, &redis.XAddArgs{
		Stream: "race:italy",
		Values: map[string]interface{}{"rider": "Norem"},
	}).Result()
	// >>> 1692632678249-0

	if err != nil {
		panic(err)
	}

	// fmt.Println(res25)

	res21, err := rdb.XReadGroup(ctx, &redis.XReadGroupArgs{
		Streams:  []string{"race:italy", ">"},
		Group:    "italy_riders",
		Consumer: "Alice",
		Count:    1,
	}).Result()

	if err != nil {
		panic(err)
	}

	// fmt.Println(res21)
	// >>> [{race:italy [{1692632639151-0 map[rider:Castilla] 0 0}]}]
```

##### Java (Synchronous - Jedis)

```java
    StreamEntryID id1 = jedis.xadd("race:italy", new HashMap<String,String>(){{put("rider","Castilaa");}},XAddParams.xAddParams());
    StreamEntryID id2 = jedis.xadd("race:italy", new HashMap<String,String>(){{put("rider","Royce");}},XAddParams.xAddParams());
    StreamEntryID id3 = jedis.xadd("race:italy", new HashMap<String,String>(){{put("rider","Sam-Bodden");}},XAddParams.xAddParams());
    StreamEntryID id4 = jedis.xadd("race:italy", new HashMap<String,String>(){{put("rider","Prickett");}},XAddParams.xAddParams());
    StreamEntryID id5 = jedis.xadd("race:italy", new HashMap<String,String>(){{put("rider","Norem");}},XAddParams.xAddParams());

    List<Map.Entry<String, List<StreamEntry>>> res21 = jedis.xreadGroup("italy_riders","Alice", XReadGroupParams.xReadGroupParams().count(1),new HashMap<String,StreamEntryID>(){{put("race:italy",StreamEntryID.UNRECEIVED_ENTRY);}});
    System.out.println(res21); // >>> [race:italy=[1701766299006-0 {rider=Castilaa}]]
```

##### JavaScript (Node.js)

```javascript
await client.xAdd('race:italy', '*', {
  'rider': 'Castilla'
});
await client.xAdd('race:italy', '*', {
  'rider': 'Royce'
});
await client.xAdd('race:italy', '*', {
  'rider': 'Sam-Bodden'
});
await client.xAdd('race:italy', '*', {
  'rider': 'Prickett'
});
await client.xAdd('race:italy', '*', {
  'rider': 'Norem'
});

const res20 = await client.xReadGroup(
  'italy_riders',
  'Alice', {
    key: 'race:italy',
    id: '>'
  }, {
    COUNT: 1
  }
);
console.log(res20); // >>> [{ name: 'race:italy', messages: [{ id: '1692629925771-0', message: { rider: 'Castilla' } }] }]
```

##### Python

```python
r.xadd("race:italy", {"rider": "Castilla"})
r.xadd("race:italy", {"rider": "Royce"})
r.xadd("race:italy", {"rider": "Sam-Bodden"})
r.xadd("race:italy", {"rider": "Prickett"})
r.xadd("race:italy", {"rider": "Norem"})

res20 = r.xreadgroup(
    streams={"race:italy": ">"},
    consumername="Alice",
    groupname="italy_riders",
    count=1,
)
print(res20)  # >>> [['race:italy', [('1692629925771-0', {'rider': 'Castilla'})]]]
```

##### Ruby

```ruby
r.del('race:italy')
r.xgroup(:create, 'race:italy', 'italy_riders', '$', mkstream: true)
r.xadd('race:italy', {'rider' => 'Castilla'}, id: '1692632639151-0')
r.xadd('race:italy', {'rider' => 'Royce'}, id: '1692632647899-0')
r.xadd('race:italy', {'rider' => 'Sam-Bodden'}, id: '1692632662819-0')
r.xadd('race:italy', {'rider' => 'Prickett'}, id: '1692632670501-0')
r.xadd('race:italy', {'rider' => 'Norem'}, id: '1692632678249-0')

res20 = r.xreadgroup('italy_riders', 'Alice', ['race:italy'], ['>'], count: 1)
puts res20.inspect
# >>> {"race:italy"=>[["1692632639151-0", {"rider" => "Castilla"}]]}
```

##### Rust (Asynchronous)

```rust
        let italy_1: Option<String> = r
            .xadd("race:italy", "1692632639151-0", &[("rider", "Castilla")])
            .await
            .expect("italy1");
        let italy_1 = italy_1.expect("missing stream id");
        println!("{italy_1}"); // >>> 1692632639151-0
        let italy_2: Option<String> = r
            .xadd("race:italy", "1692632647899-0", &[("rider", "Royce")])
            .await
            .expect("italy2");
        let italy_2 = italy_2.expect("missing stream id");
        println!("{italy_2}"); // >>> 1692632647899-0
        let italy_3: Option<String> = r
            .xadd("race:italy", "1692632662819-0", &[("rider", "Sam-Bodden")])
            .await
            .expect("italy3");
        let italy_3 = italy_3.expect("missing stream id");
        println!("{italy_3}"); // >>> 1692632662819-0
        let italy_4: Option<String> = r
            .xadd("race:italy", "1692632670501-0", &[("rider", "Prickett")])
            .await
            .expect("italy4");
        let italy_4 = italy_4.expect("missing stream id");
        println!("{italy_4}"); // >>> 1692632670501-0
        let italy_5: Option<String> = r
            .xadd("race:italy", "1692632678249-0", &[("rider", "Norem")])
            .await
            .expect("italy5");
        let italy_5 = italy_5.expect("missing stream id");
        println!("{italy_5}"); // >>> 1692632678249-0
        let opts = StreamReadOptions::default().group("italy_riders", "Alice").count(1);
        if let Ok(res) = r.xread_options(&["race:italy"], &[">"], &opts).await {
            let res: Option<StreamReadReply> = res;
            let view: Vec<_> = res
                .expect("xgroup read should return data")
                .keys
                .iter()
                .map(|stream| {
                    (
                        stream.key.clone(),
                        stream
                            .ids
                            .iter()
                            .map(|entry| {
                                (
                                    entry.id.clone(),
                                    vec![(
                                        "rider".to_string(),
                                        entry.get::<String>("rider").expect("missing rider"),
                                    )],
                                )
                            })
                            .collect::<Vec<_>>(),
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("race:italy", [("1692632639151-0", [("rider", "Castilla")])])]
        }
```

##### Rust (Synchronous)

```rust
        let italy_1: Option<String> = r
            .xadd("race:italy", "1692632639151-0", &[("rider", "Castilla")])
            .expect("italy1");
        let italy_1 = italy_1.expect("missing stream id");
        println!("{italy_1}"); // >>> 1692632639151-0
        let italy_2: Option<String> = r
            .xadd("race:italy", "1692632647899-0", &[("rider", "Royce")])
            .expect("italy2");
        let italy_2 = italy_2.expect("missing stream id");
        println!("{italy_2}"); // >>> 1692632647899-0
        let italy_3: Option<String> = r
            .xadd("race:italy", "1692632662819-0", &[("rider", "Sam-Bodden")])
            .expect("italy3");
        let italy_3 = italy_3.expect("missing stream id");
        println!("{italy_3}"); // >>> 1692632662819-0
        let italy_4: Option<String> = r
            .xadd("race:italy", "1692632670501-0", &[("rider", "Prickett")])
            .expect("italy4");
        let italy_4 = italy_4.expect("missing stream id");
        println!("{italy_4}"); // >>> 1692632670501-0
        let italy_5: Option<String> = r
            .xadd("race:italy", "1692632678249-0", &[("rider", "Norem")])
            .expect("italy5");
        let italy_5 = italy_5.expect("missing stream id");
        println!("{italy_5}"); // >>> 1692632678249-0

        let opts = StreamReadOptions::default().group("italy_riders", "Alice").count(1);
        if let Ok(res) = r.xread_options(&["race:italy"], &[">"], &opts) {
            let res: Option<StreamReadReply> = res;
            let view: Vec<_> = res
                .expect("xgroup read should return data")
                .keys
                .iter()
                .map(|stream| {
                    (
                        stream.key.clone(),
                        stream
                            .ids
                            .iter()
                            .map(|entry| {
                                (
                                    entry.id.clone(),
                                    vec![(
                                        "rider".to_string(),
                                        entry.get::<String>("rider").expect("missing rider"),
                                    )],
                                )
                            })
                            .collect::<Vec<_>>(),
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("race:italy", [("1692632639151-0", [("rider", "Castilla")])])]
        }
```



Phản hồi của [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) giống hệt phản hồi của [`XREAD`](https://redis.io/docs/latest/commands/xread). Tuy nhiên hãy để ý `GROUP <group-name> <consumer-name>` được cung cấp ở trên. Nó nói rằng tôi muốn đọc từ stream bằng consumer group `mygroup` và tôi là consumer `Alice`. Mỗi khi một consumer thực hiện thao tác với consumer group, nó phải chỉ định tên của mình, để định danh duy nhất consumer này bên trong group.

Có một chi tiết rất quan trọng khác trong dòng lệnh trên: sau tuỳ chọn bắt buộc **STREAMS**, ID được yêu cầu cho key `race:italy` là ID đặc biệt `>`. ID đặc biệt này chỉ hợp lệ trong ngữ cảnh consumer group, và nó có nghĩa là: **các message cho tới giờ chưa từng được giao cho consumer nào khác**.

Đây gần như luôn là điều bạn muốn, tuy nhiên cũng có thể chỉ định một ID thực, như `0` hoặc bất kỳ ID hợp lệ nào khác; tuy nhiên trong trường hợp này, điều xảy ra là ta yêu cầu [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) chỉ cung cấp **lịch sử các message đang chờ**, và khi đó sẽ không bao giờ thấy message mới trong group. Vì vậy về cơ bản [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) có hành vi sau tùy theo ID ta chỉ định:

* Nếu ID là ID đặc biệt `>` thì lệnh sẽ chỉ trả về các message mới chưa từng được giao cho consumer nào khác, và như một tác dụng phụ, sẽ cập nhật *ID cuối cùng (last ID)* của consumer group.
* Nếu ID là bất kỳ ID số hợp lệ nào khác, thì lệnh sẽ cho ta truy cập *lịch sử các message đang chờ* của mình. Tức là tập các message đã được giao cho consumer được chỉ định này (định danh bằng tên được cung cấp), và cho tới giờ chưa từng được xác nhận bằng [`XACK`](https://redis.io/docs/latest/commands/xack).

Ta có thể kiểm tra hành vi này ngay bằng cách chỉ định ID 0, không có tuỳ chọn **COUNT** nào: ta sẽ chỉ thấy message đang chờ duy nhất, tức là message về Castilla:

*Truy cập lịch sử message đang chờ bằng XREADGROUP với một ID cụ thể để lấy các message chưa được xác nhận*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** XREADGROUP

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XREADGROUP GROUP italy_riders Alice STREAMS race:italy 0
1) 1) "race:italy"
   2) 1) 1) "1692632639151-0"
         2) 1) "rider"
            2) "Castilla"
```

##### C#

```csharp
        StreamEntry[] res22 = db.StreamReadGroup("race:italy", "italy_riders", "Alice", "0");

        foreach (StreamEntry entry in res22)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
            // >>> 1712744323758-0: [rider: Castilla]
        }
```

##### Go

```go
	res22, err := rdb.XReadGroup(ctx, &redis.XReadGroupArgs{
		Streams:  []string{"race:italy", "0"},
		Group:    "italy_riders",
		Consumer: "Alice",
	}).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res22)
	// >>> [{race:italy [{1692632639151-0 map[rider:Castilla] 0 0}]}]
```

##### Java (Synchronous - Jedis)

```java
    List<Map.Entry<String, List<StreamEntry>>> res22 = jedis.xreadGroup("italy_riders","Alice", XReadGroupParams.xReadGroupParams().count(1),new HashMap<String,StreamEntryID>(){{put("race:italy",new StreamEntryID());}});
    System.out.println(res22); // >>> [race:italy=[1701766299006-0 {rider=Castilaa}]]
```

##### JavaScript (Node.js)

```javascript
const res21 = await client.xReadGroup(
  'italy_riders',
  'Alice', {
    key: 'race:italy',
    id: '0'
  }, {
    COUNT: 1
  }
);
console.log(res21); // >>> [{ name: 'race:italy', messages: [{ id: '1692629925771-0', message: { rider: 'Castilla' } }] }]
```

##### Python

```python
res21 = r.xreadgroup(
    streams={"race:italy": 0},
    consumername="Alice",
    groupname="italy_riders",
    count=1,
)
print(res21)  # >>> [['race:italy', [('1692629925771-0', {'rider': 'Castilla'})]]]
```

##### Ruby

```ruby
res21 = r.xreadgroup('italy_riders', 'Alice', ['race:italy'], ['0'], count: 1)
puts res21.inspect
# >>> {"race:italy"=>[["1692632639151-0", {"rider" => "Castilla"}]]}
```

##### Rust (Asynchronous)

```rust
        let opts = StreamReadOptions::default().group("italy_riders", "Alice");
        if let Ok(res) = r.xread_options(&["race:italy"], &["0"], &opts).await {
            let res: Option<StreamReadReply> = res;
            let view: Vec<_> = res
                .expect("xgroup history")
                .keys
                .iter()
                .map(|stream| {
                    (
                        stream.key.clone(),
                        stream
                            .ids
                            .iter()
                            .map(|entry| {
                                (
                                    entry.id.clone(),
                                    vec![(
                                        "rider".to_string(),
                                        entry.get::<String>("rider").expect("missing rider"),
                                    )],
                                )
                            })
                            .collect::<Vec<_>>(),
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("race:italy", [("1692632639151-0", [("rider", "Castilla")])])]
        }
```

##### Rust (Synchronous)

```rust
        let opts = StreamReadOptions::default().group("italy_riders", "Alice");
        if let Ok(res) = r.xread_options(&["race:italy"], &["0"], &opts) {
            let res: Option<StreamReadReply> = res;
            let view: Vec<_> = res
                .expect("xgroup history")
                .keys
                .iter()
                .map(|stream| {
                    (
                        stream.key.clone(),
                        stream
                            .ids
                            .iter()
                            .map(|entry| {
                                (
                                    entry.id.clone(),
                                    vec![(
                                        "rider".to_string(),
                                        entry.get::<String>("rider").expect("missing rider"),
                                    )],
                                )
                            })
                            .collect::<Vec<_>>(),
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("race:italy", [("1692632639151-0", [("rider", "Castilla")])])]
        }
```



Tuy nhiên, nếu ta xác nhận message là đã xử lý, nó sẽ không còn là một phần của lịch sử message đang chờ, nên hệ thống sẽ không báo gì nữa:

*Nền tảng: Xác nhận message đã xử lý bằng XACK để đánh dấu chúng đã được consumer xử lý*

**Lệnh (Commands):** XACK, XREADGROUP

**Độ phức tạp (Complexity):**
- XACK: O(1)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XACK race:italy italy_riders 1692632639151-0
(integer) 1
> XREADGROUP GROUP italy_riders Alice STREAMS race:italy 0
1) 1) "race:italy"
   2) (empty array)
```

##### C#

```csharp
        long res23 = db.StreamAcknowledge("race:italy", "italy_riders", "1712744323758-0");
        Console.WriteLine(res23);   // >>> 1

        StreamEntry[] res24 = db.StreamReadGroup("race:italy", "italy_riders", "Alice", "0");

        foreach (StreamEntry entry in res24)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }
        // >>> <empty array>
```

##### Go

```go
	res23, err := rdb.XAck(ctx,
		"race:italy", "italy_riders", "1692632639151-0",
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res23) // >>> 1

	res24, err := rdb.XReadGroup(ctx, &redis.XReadGroupArgs{
		Streams:  []string{"race:italy", "0"},
		Group:    "italy_riders",
		Consumer: "Alice",
	}).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res24)
	// >>> [{race:italy []}]
```

##### Java (Synchronous - Jedis)

```java
    long res23 = jedis.xack("race:italy","italy_riders",id1);
    System.out.println(res23); // >>> 1

    List<Map.Entry<String, List<StreamEntry>>> res24 = jedis.xreadGroup("italy_riders","Alice", XReadGroupParams.xReadGroupParams().count(1),new HashMap<String,StreamEntryID>(){{put("race:italy",new StreamEntryID());}});
    System.out.println(res24); // >>> [race:italy=[]]
```

##### JavaScript (Node.js)

```javascript
const res22 = await client.xAck('race:italy', 'italy_riders', '1692629925771-0')
console.log(res22); // >>> 1

const res23 = await client.xReadGroup(
  'italy_riders',
  'Alice', {
    key: 'race:italy',
    id: '0'
  }, {
    COUNT: 1
  }
);
console.log(res23); // >>> [{ name: 'race:italy', messages: [] }]
```

##### Python

```python
res22 = r.xack("race:italy", "italy_riders", "1692629925771-0")
print(res22)  # >>> 1

res23 = r.xreadgroup(
    streams={"race:italy": 0},
    consumername="Alice",
    groupname="italy_riders",
    count=1,
)
print(res23)  # >>> [['race:italy', []]]
```

##### Ruby

```ruby
res22 = r.xack('race:italy', 'italy_riders', '1692632639151-0')
puts res22 # >>> 1

res23 = r.xreadgroup('italy_riders', 'Alice', ['race:italy'], ['0'])
puts res23.inspect
# >>> {"race:italy"=>[]}
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.xack("race:italy", "italy_riders", &["1692632639151-0"]).await {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }
        let opts = StreamReadOptions::default().group("italy_riders", "Alice");
        if let Ok(res) = r.xread_options(&["race:italy"], &["0"], &opts).await {
            let res: Option<StreamReadReply> = res;
            let view: Vec<_> = res
                .expect("xgroup history")
                .keys
                .iter()
                .map(|stream| {
                    (
                        stream.key.clone(),
                        stream
                            .ids
                            .iter()
                            .map(|entry| {
                                (
                                    entry.id.clone(),
                                    vec![(
                                        "rider".to_string(),
                                        entry.get::<String>("rider").expect("missing rider"),
                                    )],
                                )
                            })
                            .collect::<Vec<_>>(),
                    )
                })
                .collect();
            println!("{view:?}"); // >>> [("race:italy", [])]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xack("race:italy", "italy_riders", &["1692632639151-0"]) {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }

        let opts = StreamReadOptions::default().group("italy_riders", "Alice");
        if let Ok(res) = r.xread_options(&["race:italy"], &["0"], &opts) {
            let res: Option<StreamReadReply> = res;
            let view: Vec<_> = res
                .expect("xgroup history")
                .keys
                .iter()
                .map(|stream| {
                    (
                        stream.key.clone(),
                        stream
                            .ids
                            .iter()
                            .map(|entry| {
                                (
                                    entry.id.clone(),
                                    vec![(
                                        "rider".to_string(),
                                        entry.get::<String>("rider").expect("missing rider"),
                                    )],
                                )
                            })
                            .collect::<Vec<_>>(),
                    )
                })
                .collect();
            println!("{view:?}"); // >>> [("race:italy", [])]
        }
```



Đừng lo nếu bạn chưa biết [`XACK`](https://redis.io/docs/latest/commands/xack) hoạt động thế nào, ý tưởng chỉ là các message đã xử lý không còn là một phần của lịch sử mà ta có thể truy cập.

Giờ tới lượt Bob đọc gì đó:

*Pattern thực tế: Minh hoạ cân bằng tải (load balancing) của consumer group, trong đó các consumer khác nhau nhận các message khác nhau từ cùng một stream*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** XREADGROUP

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XREADGROUP GROUP italy_riders Bob COUNT 2 STREAMS race:italy >
1) 1) "race:italy"
   2) 1) 1) "1692632647899-0"
         2) 1) "rider"
            2) "Royce"
      2) 1) "1692632662819-0"
         2) 1) "rider"
            2) "Sam-Bodden"
```

##### C#

```csharp
        StreamEntry[] res25 = db.StreamReadGroup("race:italy", "italy_riders", "Bob", ">", 2);

        foreach (StreamEntry entry in res25)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }
        // >>> 1712744358384-0: [rider: Royce]
        // >>> 1712744379676-0: [rider: Sam-Bodden]
```

##### Go

```go
	res25, err := rdb.XReadGroup(ctx, &redis.XReadGroupArgs{
		Streams:  []string{"race:italy", ">"},
		Group:    "italy_riders",
		Consumer: "Bob",
		Count:    2,
	}).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res25)
	// >>> [{race:italy [{1692632647899-0 map[rider:Royce] 0 0} {1692632662819-0 map[rider:Sam-Bodden] 0 0}]}]

```

##### Java (Synchronous - Jedis)

```java
    List<Map.Entry<String, List<StreamEntry>>> res25 = jedis.xreadGroup("italy_riders","Bob", XReadGroupParams.xReadGroupParams().count(2),new HashMap<String,StreamEntryID>(){{put("race:italy",StreamEntryID.UNRECEIVED_ENTRY);}});
    System.out.println(res25); // >>> [race:italy=[1701767632261-1 {rider=Royce}, 1701767632262-0 {rider=Sam-Bodden}]]
```

##### JavaScript (Node.js)

```javascript
const res24 = await client.xReadGroup(
  'italy_riders',
  'Bob', {
    key: 'race:italy',
    id: '>'
  }, {
    COUNT: 2
  }
);
console.log(res24); // >>> [{ name: 'race:italy', messages: [{ id: '1692629925789-0', message: { rider: 'Royce' } }, { id: '1692629925790-0', message: { rider: 'Sam-Bodden' } }] }]
```

##### Python

```python
res24 = r.xreadgroup(
    streams={"race:italy": ">"},
    consumername="Bob",
    groupname="italy_riders",
    count=2,
)
print(
    res24
)
# >>> [
#       ['race:italy', [
#           ('1692629925789-0',
#               {'rider': 'Royce'}
#           ),
#           ('1692629925790-0',
#               {'rider': 'Sam-Bodden'}
#           )
#       ]
#       ]
# ]
```

##### Ruby

```ruby
res24 = r.xreadgroup('italy_riders', 'Bob', ['race:italy'], ['>'], count: 2)
puts res24.inspect
# >>> {"race:italy"=>[["1692632647899-0", {"rider" => "Royce"}],
#                 ["1692632662819-0", {"rider" => "Sam-Bodden"}]]}
```

##### Rust (Asynchronous)

```rust
        let opts = StreamReadOptions::default().group("italy_riders", "Bob").count(2);
        if let Ok(res) = r.xread_options(&["race:italy"], &[">"], &opts).await {
            let res: Option<StreamReadReply> = res;
            let view: Vec<_> = res
                .expect("bob should receive data")
                .keys
                .iter()
                .map(|stream| {
                    (
                        stream.key.clone(),
                        stream
                            .ids
                            .iter()
                            .map(|entry| {
                                (
                                    entry.id.clone(),
                                    vec![(
                                        "rider".to_string(),
                                        entry.get::<String>("rider").expect("missing rider"),
                                    )],
                                )
                            })
                            .collect::<Vec<_>>(),
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("race:italy", [("1692632647899-0", [("rider", "Royce")]), ("1692632662819-0", [("rider", "Sam-Bodden")])])]
        }
```

##### Rust (Synchronous)

```rust
        let opts = StreamReadOptions::default().group("italy_riders", "Bob").count(2);
        if let Ok(res) = r.xread_options(&["race:italy"], &[">"], &opts) {
            let res: Option<StreamReadReply> = res;
            let view: Vec<_> = res
                .expect("bob should receive data")
                .keys
                .iter()
                .map(|stream| {
                    (
                        stream.key.clone(),
                        stream
                            .ids
                            .iter()
                            .map(|entry| {
                                (
                                    entry.id.clone(),
                                    vec![(
                                        "rider".to_string(),
                                        entry.get::<String>("rider").expect("missing rider"),
                                    )],
                                )
                            })
                            .collect::<Vec<_>>(),
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("race:italy", [("1692632647899-0", [("rider", "Royce")]), ("1692632662819-0", [("rider", "Sam-Bodden")])])]
        }
```



Bob yêu cầu tối đa hai message và đang đọc qua cùng group `mygroup`. Vì vậy điều xảy ra là Redis chỉ báo các message *mới*. Như bạn thấy, message "Castilla" không được giao, vì nó đã được giao cho Alice, nên Bob nhận Royce và Sam-Bodden, và cứ thế.

Bằng cách này Alice, Bob và bất kỳ consumer nào khác trong group đều có thể đọc các message khác nhau từ cùng một stream, đọc lịch sử các message chưa xử lý của mình, hoặc đánh dấu message là đã xử lý. Điều này cho phép tạo ra các topology và ngữ nghĩa khác nhau để tiêu thụ message từ một stream.

Có một vài điều cần ghi nhớ:

* Consumer được tự động tạo lần đầu tiên chúng được nhắc tới, không cần tạo tường minh.
* Ngay cả với [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) bạn cũng có thể đọc từ nhiều key cùng lúc, tuy nhiên để làm vậy, bạn cần tạo một consumer group cùng tên trong mỗi stream. Đây không phải nhu cầu phổ biến, nhưng đáng nhắc tới rằng về mặt kỹ thuật tính năng này có sẵn.
* [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) là một *lệnh ghi (write command)* vì dù nó đọc từ stream, consumer group bị sửa đổi như một tác dụng phụ của việc đọc, nên nó chỉ có thể được gọi trên instance master.

Một ví dụ hiện thực consumer dùng consumer group, viết bằng ngôn ngữ Ruby, có thể như sau. Code Ruby được viết để hầu như bất kỳ lập trình viên có kinh nghiệm nào cũng đọc được, kể cả khi không biết Ruby:

```ruby
require 'redis'

if ARGV.length == 0
    puts "Please specify a consumer name"
    exit 1
end

ConsumerName = ARGV[0]
GroupName = "mygroup"
r = Redis.new

def process_message(id,msg)
    puts "[#{ConsumerName}] #{id} = #{msg.inspect}"
end

$lastid = '0-0'

puts "Consumer #{ConsumerName} starting..."
check_backlog = true
while true
    # Pick the ID based on the iteration: the first time we want to
    # read our pending messages, in case we crashed and are recovering.
    # Once we consumed our history, we can start getting new messages.
    if check_backlog
        myid = $lastid
    else
        myid = '>'
    end

    items = r.xreadgroup('GROUP',GroupName,ConsumerName,'BLOCK','2000','COUNT','10','STREAMS',:my_stream_key,myid)

    if items == nil
        puts "Timeout!"
        next
    end

    # If we receive an empty reply, it means we were consuming our history
    # and that the history is now empty. Let's start to consume new messages.
    check_backlog = false if items[0][1].length == 0

    items[0][1].each{|i|
        id,fields = i

        # Process the message
        process_message(id,fields)

        # Acknowledge the message as processed
        r.xack(:my_stream_key,GroupName,id)

        $lastid = id
    }
end
```

Như bạn thấy, ý tưởng ở đây là bắt đầu bằng việc tiêu thụ lịch sử, tức là danh sách message đang chờ của ta. Điều này hữu ích vì consumer có thể đã bị crash trước đó, nên khi khởi động lại ta muốn đọc lại các message đã được giao cho mình mà chưa được xác nhận. Lưu ý rằng ta có thể xử lý một message nhiều lần hoặc một lần (ít nhất là trong trường hợp consumer bị lỗi, nhưng còn có cả các giới hạn của cơ chế lưu bền và nhân bản của Redis, xem phần riêng về chủ đề này).

Khi đã tiêu thụ xong lịch sử, và ta nhận được một danh sách message rỗng, ta có thể chuyển sang dùng ID đặc biệt `>` để tiêu thụ các message mới.

## Phục hồi sau lỗi vĩnh viễn (Recovering from permanent failures)

Ví dụ trên cho phép ta viết các consumer tham gia cùng một consumer group, mỗi consumer nhận một tập con message để xử lý, và khi phục hồi sau lỗi thì đọc lại các message đang chờ chỉ được giao cho mình. Tuy nhiên trong thực tế, consumer có thể hỏng vĩnh viễn và không bao giờ phục hồi. Điều gì xảy ra với các message đang chờ của consumer không bao giờ phục hồi sau khi dừng vì bất kỳ lý do gì?

Redis consumer group cung cấp một tính năng dùng trong các tình huống này để *nhận (claim)* các message đang chờ của một consumer nhất định, để các message đó đổi chủ sở hữu và được giao lại cho một consumer khác. Tính năng này rất tường minh. Một consumer phải xem danh sách message đang chờ, và phải claim các message cụ thể bằng một lệnh đặc biệt, nếu không server sẽ để các message ở trạng thái chờ mãi mãi và gán cho consumer cũ. Bằng cách này, các ứng dụng khác nhau có thể chọn có dùng tính năng này hay không, và dùng chính xác như thế nào.

Bước đầu tiên của quy trình này chỉ là một lệnh cung cấp khả năng quan sát các entry đang chờ trong consumer group, gọi là [`XPENDING`](https://redis.io/docs/latest/commands/xpending).
Đây là lệnh chỉ đọc, luôn an toàn để gọi và sẽ không thay đổi chủ sở hữu của bất kỳ message nào.
Ở dạng đơn giản nhất, lệnh được gọi với hai đối số, là tên stream và tên consumer group.

*Xem tóm tắt message đang chờ của một consumer group bằng XPENDING để giám sát các message chưa được xác nhận*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** XPENDING

**Độ phức tạp (Complexity):**
- XPENDING: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XPENDING race:italy italy_riders
1) (integer) 2
2) "1692632647899-0"
3) "1692632662819-0"
4) 1) 1) "Bob"
      2) "2"
```

##### C#

```csharp
        StreamPendingInfo res26 = db.StreamPending("race:italy", "italy_riders");
        Console.WriteLine($"pending: {res26.PendingMessageCount}, min: {res26.LowestPendingMessageId}, max: {res26.HighestPendingMessageId}, consumers:[{string.Join(", ", res26.Consumers.Select(c => $"{c.Name}: {c.PendingMessageCount}"))}]");
        // >>> pending: 2, min: 1712747506906-0, max: 1712747506907-0, consumers:[name: Bob, pending:2]
```

##### Go

```go
	res26, err := rdb.XPending(ctx, "race:italy", "italy_riders").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res26)
	// >>> &{2 1692632647899-0 1692632662819-0 map[Bob:2]}
```

##### Java (Synchronous - Jedis)

```java
    StreamPendingSummary res26 = jedis.xpending("race:italy","italy_riders");
    System.out.println(res26.getConsumerMessageCount()); // >>> {Bob=2}
```

##### JavaScript (Node.js)

```javascript
const res25 = await client.xPending('race:italy', 'italy_riders');
console.log(res25); // >>> {'pending': 2, 'firstId': '1692629925789-0', 'lastId': '1692629925790-0', 'consumers': [{'name': 'Bob', 'deliveriesCounter': 2}]}
```

##### Python

```python
res25 = r.xpending("race:italy", "italy_riders")
print(
    res25
)
# >>> {
#       'pending': 2, 'min': '1692629925789-0', 'max': '1692629925790-0',
#       'consumers': [{'name': 'Bob', 'pending': 2}]
# }
```

##### Ruby

```ruby
res25 = r.xpending('race:italy', 'italy_riders')
puts res25.inspect
# >>> {"size"=>2, "min_entry_id" => "1692632647899-0", "max_entry_id" => "1692632662819-0", "consumers"=>{"Bob" => "2"}}
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.xpending("race:italy", "italy_riders").await {
            let res: StreamPendingReply = res;
            let view = match res {
                StreamPendingReply::Empty => None,
                StreamPendingReply::Data(data) => Some((
                    data.count,
                    data.start_id.clone(),
                    data.end_id.clone(),
                    data.consumers
                        .iter()
                        .map(|consumer| (consumer.name.clone(), consumer.pending))
                        .collect::<Vec<_>>(),
                )),
            }
            .expect("pending summary");
            println!("{view:?}");
            // >>> (2, "1692632647899-0", "1692632662819-0", [("Bob", 2)])
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xpending("race:italy", "italy_riders") {
            let res: StreamPendingReply = res;
            let view = match res {
                StreamPendingReply::Empty => None,
                StreamPendingReply::Data(data) => Some((
                    data.count,
                    data.start_id.clone(),
                    data.end_id.clone(),
                    data.consumers
                        .iter()
                        .map(|consumer| (consumer.name.clone(), consumer.pending))
                        .collect::<Vec<_>>(),
                )),
            }
            .expect("pending summary");
            println!("{view:?}");
            // >>> (2, "1692632647899-0", "1692632662819-0", [("Bob", 2)])
        }
```



Khi được gọi theo cách này, lệnh xuất ra tổng số message đang chờ trong consumer group (trong trường hợp này là hai), message ID thấp nhất và cao nhất trong các message đang chờ, và cuối cùng là danh sách các consumer cùng số message đang chờ của chúng.
Ta chỉ có Bob với hai message đang chờ, vì message duy nhất mà Alice yêu cầu đã được xác nhận bằng [`XACK`](https://redis.io/docs/latest/commands/xack).

Ta có thể yêu cầu thêm thông tin bằng cách đưa thêm đối số cho [`XPENDING`](https://redis.io/docs/latest/commands/xpending), vì chữ ký đầy đủ của lệnh như sau:

```
XPENDING <key> <groupname> [[IDLE <min-idle-time>] <start-id> <end-id> <count> [<consumer-name>]]
```

Bằng cách cung cấp ID start và end (có thể chỉ là `-` và `+` như trong [`XRANGE`](https://redis.io/docs/latest/commands/xrange)) và một count để kiểm soát lượng thông tin lệnh trả về, ta có thể biết thêm về các message đang chờ. Đối số tuỳ chọn cuối cùng, tên consumer, được dùng nếu ta muốn giới hạn output chỉ ở các message đang chờ của một consumer nhất định, nhưng ta sẽ không dùng tính năng này trong ví dụ sau.

*Lấy thông tin chi tiết về message đang chờ, gồm thời gian nhàn rỗi (idle time) và số lần giao, bằng XPENDING với khoảng ID*

**Độ khó (Difficulty):** Nâng cao (Advanced)

**Lệnh (Commands):** XPENDING

**Độ phức tạp (Complexity):**
- XPENDING: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XPENDING race:italy italy_riders - + 10
1) 1) "1692632647899-0"
   2) "Bob"
   3) (integer) 74642
   4) (integer) 1
2) 1) "1692632662819-0"
   2) "Bob"
   3) (integer) 74642
   4) (integer) 1
```

##### C#

```csharp
        StreamPendingMessageInfo[] res27 = db.StreamPendingMessages(
            "race:italy", "italy_riders", 10, "", "-", "+"
        );

        foreach (StreamPendingMessageInfo info in res27)
        {
            Console.WriteLine($"message_id: {info.MessageId}, consumer: {info.ConsumerName}, time_since_delivered: {info.IdleTimeInMilliseconds}, times_delivered: {info.DeliveryCount}");
        }
        // >>> message_id: min: 1712747506906-0, consumer: Bob, time_since_delivered: 31084, times_delivered: 1
        // >>> message_id: min: 1712747506907-0, consumer: Bob, time_since_delivered: 31084, times_delivered: 1
```

##### Go

```go
	res27, err := rdb.XPendingExt(ctx, &redis.XPendingExtArgs{
		Stream: "race:italy",
		Group:  "italy_riders",
		Start:  "-",
		End:    "+",
		Count:  10,
	}).Result()

	if err != nil {
		panic(err)
	}

	// fmt.Println(res27)
	// >>> [{1692632647899-0 Bob 0s 1} {1692632662819-0 Bob 0s 1}]
```

##### Java (Synchronous - Jedis)

```java
    List<StreamPendingEntry> res27 = jedis.xpending("race:italy","italy_riders",XPendingParams.xPendingParams().start(StreamEntryID.MINIMUM_ID).end(StreamEntryID.MAXIMUM_ID).count(10));
    System.out.println(res27); // >>> [1701768567412-1 Bob idle:0 times:1, 1701768567412-2 Bob idle:0 times:1]
```

##### JavaScript (Node.js)

```javascript
const res26 = await client.xPendingRange('race:italy', 'italy_riders', '-', '+', 10);
console.log(res26); // >>> [{'id': '1692629925789-0', 'consumer': 'Bob', 'millisecondsSinceLastDelivery': 31084, 'deliveriesCounter:': 1}, {'id': '1692629925790-0', 'consumer': 'Bob', 'millisecondsSinceLastDelivery': 31084, 'deliveriesCounter': 1}]
```

##### Python

```python
res26 = r.xpending_range("race:italy", "italy_riders", "-", "+", 10)
print(
    res26
)
# >>> [
#       {
#           'message_id': '1692629925789-0', 'consumer': 'Bob',
#           'time_since_delivered': 31084, 'times_delivered': 1
#       },
#       {
#           'message_id': '1692629925790-0', 'consumer': 'Bob',
#           'time_since_delivered': 31084, 'times_delivered': 1
#       }
# ]
```

##### Ruby

```ruby
res26 = r.xpending('race:italy', 'italy_riders', '-', '+', 10)
puts res26.inspect
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.xpending_count("race:italy", "italy_riders", "-", "+", 10).await {
            let res: StreamPendingCountReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        entry.consumer.clone(),
                        entry.last_delivered_ms,
                        entry.times_delivered,
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("1692632647899-0", "Bob", 5, 1), ("1692632662819-0", "Bob", 5, 1)]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xpending_count("race:italy", "italy_riders", "-", "+", 10) {
            let res: StreamPendingCountReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        entry.consumer.clone(),
                        entry.last_delivered_ms,
                        entry.times_delivered,
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("1692632647899-0", "Bob", 5, 1), ("1692632662819-0", "Bob", 5, 1)]
        }
```



Giờ ta có chi tiết của từng message: ID, tên consumer, *thời gian nhàn rỗi (idle time)* tính bằng mili giây, tức là số mili giây đã trôi qua kể từ lần cuối message được giao cho một consumer nào đó, và cuối cùng là số lần message đó đã được giao.
Ta có hai message của Bob, và chúng đã nhàn rỗi hơn 60000 mili giây, khoảng một phút.

Lưu ý rằng không gì ngăn ta kiểm tra nội dung của message đầu tiên chỉ bằng [`XRANGE`](https://redis.io/docs/latest/commands/xrange).

*Lấy nội dung của các message đang chờ bằng XRANGE để xem những gì cần được xử lý*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** XRANGE

**Độ phức tạp (Complexity):**
- XRANGE: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XRANGE race:italy 1692632647899-0 1692632647899-0
1) 1) "1692632647899-0"
   2) 1) "rider"
      2) "Royce"
```

##### C#

```csharp
        StreamEntry[] res28 = db.StreamRange("race:italy", "1712744358384-0", "1712744358384-0");

        foreach (StreamEntry entry in res28)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }
        // >>> 1712744358384-0: [rider: Royce]
```

##### Go

```go
	res28, err := rdb.XRange(ctx, "race:italy",
		"1692632647899-0", "1692632647899-0",
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res28) // >>> [{1692632647899-0 map[rider:Royce] 0 0}]
```

##### Java (Synchronous - Jedis)

```java
    List<StreamEntry> res28 = jedis.xrange("race:italy",id2.toString(),id2.toString());
    System.out.println(res28); // >>> [1701768744819-1 {rider=Royce}]
```

##### JavaScript (Node.js)

```javascript
const res27 = await client.xRange('race:italy', '1692629925789-0', '1692629925789-0');
console.log(res27); // >>> [{ id: '1692629925789-0', message: { rider: 'Royce' } }]
```

##### Python

```python
res27 = r.xrange("race:italy", "1692629925789-0", "1692629925789-0")
print(res27)  # >>> [('1692629925789-0', {'rider': 'Royce'})]
```

##### Ruby

```ruby
res27 = r.xrange('race:italy', '1692632647899-0', '1692632647899-0')
puts res27.inspect
# >>> [["1692632647899-0", {"rider" => "Royce"}]]
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.xrange("race:italy", "1692632647899-0", "1692632647899-0").await {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![(
                            "rider".to_string(),
                            entry.get::<String>("rider").expect("missing rider"),
                        )],
                    )
                })
                .collect();
            println!("{view:?}"); // >>> [("1692632647899-0", [("rider", "Royce")])]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xrange("race:italy", "1692632647899-0", "1692632647899-0") {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![(
                            "rider".to_string(),
                            entry.get::<String>("rider").expect("missing rider"),
                        )],
                    )
                })
                .collect();
            println!("{view:?}"); // >>> [("1692632647899-0", [("rider", "Royce")])]
        }
```



Ta chỉ cần lặp lại cùng một ID hai lần trong các đối số. Giờ ta đã có vài ý tưởng, Alice có thể quyết định rằng sau 1 phút không xử lý message, Bob có lẽ sẽ không phục hồi nhanh, và đã đến lúc *claim* các message đó và tiếp tục xử lý thay cho Bob. Để làm vậy, ta dùng lệnh [`XCLAIM`](https://redis.io/docs/latest/commands/xclaim).

Lệnh này rất phức tạp và có đầy tuỳ chọn ở dạng đầy đủ, vì nó được dùng để nhân bản các thay đổi của consumer group, nhưng ta sẽ chỉ dùng các đối số thường cần. Trong trường hợp này nó đơn giản như sau:

```
XCLAIM <key> <group> <consumer> <min-idle-time> <ID-1> <ID-2> ... <ID-N>
```

Về cơ bản ta nói: với key và group cụ thể này, tôi muốn các message ID được chỉ định đổi chủ sở hữu và được gán cho tên consumer được chỉ định `<consumer>`. Tuy nhiên, ta cũng cung cấp một thời gian nhàn rỗi tối thiểu, để thao tác chỉ có hiệu lực nếu thời gian nhàn rỗi của các message được nêu lớn hơn thời gian nhàn rỗi được chỉ định. Điều này hữu ích vì có thể hai client cùng lúc thử claim một message:

```
Client 1: XCLAIM race:italy italy_riders Alice 60000 1692632647899-0
Client 2: XCLAIM race:italy italy_riders Lora 60000 1692632647899-0
```

Tuy nhiên, như một tác dụng phụ, việc claim một message sẽ đặt lại thời gian nhàn rỗi của nó và tăng bộ đếm số lần giao, nên client thứ hai sẽ claim thất bại. Bằng cách này ta tránh việc xử lý lại message một cách tầm thường (dù trong trường hợp tổng quát bạn không thể đạt được xử lý đúng một lần — exactly once).

Đây là kết quả thực thi lệnh:

*Claim các message đang chờ từ consumer khác bằng XCLAIM khi một consumer không xử lý được message*

**Độ khó (Difficulty):** Nâng cao (Advanced)

**Lệnh (Commands):** XCLAIM

**Độ phức tạp (Complexity):**
- XCLAIM: O(log N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XCLAIM race:italy italy_riders Alice 60000 1692632647899-0
1) 1) "1692632647899-0"
   2) 1) "rider"
      2) "Royce"
```

##### C#

```csharp
        StreamEntry[] res29 = db.StreamClaim(
            "race:italy", "italy_riders", "Alice", 60000, [1712744358384 - 0]
        );

        foreach (StreamEntry entry in res29)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }
        // >>> 1712744358384-0: [rider: Royce]
```

##### Go

```go
	res29, err := rdb.XClaim(ctx, &redis.XClaimArgs{
		Stream:   "race:italy",
		Group:    "italy_riders",
		Consumer: "Alice",
		MinIdle:  0,
		Messages: []string{"1692632647899-0"},
	}).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res29)
```

##### Java (Synchronous - Jedis)

```java
    List<StreamEntry> res29 = jedis.xclaim("race:italy","italy_riders","Alice", 0L, XClaimParams.xClaimParams().time(60000),id2);
    System.out.println(res29); // >>> [1701769004195-1 {rider=Royce}]
```

##### JavaScript (Node.js)

```javascript
const res28 = await client.xClaim(
  'race:italy', 'italy_riders', 'Alice', 60000, ['1692629925789-0']
);
console.log(res28); // >>> [{ id: '1692629925789-0', message: { rider: 'Royce' } }]
```

##### Python

```python
res28 = r.xclaim("race:italy", "italy_riders", "Alice", 60000, ["1692629925789-0"])
print(res28)  # >>> [('1692629925789-0', {'rider': 'Royce'})]
```

##### Ruby

```ruby
res28 = r.xclaim('race:italy', 'italy_riders', 'Alice', 0, '1692632647899-0')
puts res28.inspect
# >>> [["1692632647899-0", {"rider" => "Royce"}]]
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r
            .xclaim("race:italy", "italy_riders", "Alice", 1, &["1692632647899-0"])
            .await
        {
            let res: redis::streams::StreamClaimReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![(
                            "rider".to_string(),
                            entry.get::<String>("rider").expect("missing rider"),
                        )],
                    )
                })
                .collect();
            println!("{view:?}"); // >>> [("1692632647899-0", [("rider", "Royce")])]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xclaim("race:italy", "italy_riders", "Alice", 1, &["1692632647899-0"]) {
            let res: redis::streams::StreamClaimReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![(
                            "rider".to_string(),
                            entry.get::<String>("rider").expect("missing rider"),
                        )],
                    )
                })
                .collect();
            println!("{view:?}"); // >>> [("1692632647899-0", [("rider", "Royce")])]
        }
```



Message đã được Alice claim thành công, giờ Alice có thể xử lý và xác nhận message, và đẩy mọi thứ tiến lên ngay cả khi consumer ban đầu không phục hồi.

Từ ví dụ trên có thể thấy rõ rằng, như một tác dụng phụ của việc claim thành công một message, lệnh [`XCLAIM`](https://redis.io/docs/latest/commands/xclaim) cũng trả về message đó. Tuy nhiên điều này không bắt buộc. Tuỳ chọn **JUSTID** có thể dùng để chỉ trả về ID của các message được claim thành công. Điều này hữu ích nếu bạn muốn giảm băng thông dùng giữa client và server (và cả chi phí thực thi lệnh) và không quan tâm tới message vì consumer của bạn được hiện thực theo cách định kỳ quét lại lịch sử message đang chờ.

Việc claim cũng có thể được hiện thực bởi một tiến trình riêng: một tiến trình chỉ kiểm tra danh sách message đang chờ, và gán các message nhàn rỗi cho các consumer có vẻ đang hoạt động. Có thể lấy danh sách consumer đang hoạt động bằng một trong các tính năng quan sát của Redis stream. Đây là chủ đề của phần tiếp theo.

## Claim tự động (Automatic claiming)

Lệnh [`XAUTOCLAIM`](https://redis.io/docs/latest/commands/xautoclaim), được thêm vào từ Redis 6.2, hiện thực quy trình claim mà ta đã mô tả ở trên.
[`XPENDING`](https://redis.io/docs/latest/commands/xpending) và [`XCLAIM`](https://redis.io/docs/latest/commands/xclaim) cung cấp các khối xây dựng cơ bản cho nhiều loại cơ chế phục hồi khác nhau.
Lệnh này tối ưu quy trình tổng quát bằng cách để Redis quản lý nó, và đưa ra một giải pháp đơn giản cho hầu hết nhu cầu phục hồi.

[`XAUTOCLAIM`](https://redis.io/docs/latest/commands/xautoclaim) xác định các message đang chờ bị nhàn rỗi và chuyển quyền sở hữu chúng cho một consumer.
Chữ ký của lệnh trông như sau:

```
XAUTOCLAIM <key> <group> <consumer> <min-idle-time> <start> [COUNT count] [JUSTID]
```

Vì vậy, trong ví dụ trên, tôi đã có thể dùng claim tự động để claim một message duy nhất như thế này:

*Pattern thực tế: Tự động claim các message đang chờ bị nhàn rỗi bằng XAUTOCLAIM để đơn giản hoá việc phục hồi khi consumer gặp lỗi*

**Độ khó (Difficulty):** Nâng cao (Advanced)

**Lệnh (Commands):** XAUTOCLAIM

**Độ phức tạp (Complexity):**
- XAUTOCLAIM: O(1)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XAUTOCLAIM race:italy italy_riders Alice 60000 0-0 COUNT 1
1) "0-0"
2) 1) 1) "1692632662819-0"
      2) 1) "rider"
         2) "Sam-Bodden"
```

##### C#

```csharp
        StreamAutoClaimResult res30 = db.StreamAutoClaim(
            "race:italy", "italy_riders", "Alice", 1, "0-0", 1
        );

        Console.WriteLine($"{res30.NextStartId}, ({string.Join(", ", res30.ClaimedEntries.Select(entry => $"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]"))})");
        // >>> 1712744379676-0, (1712744358384-0: [rider: Royce])
```

##### Go

```go
	res30, res30a, err := rdb.XAutoClaim(ctx, &redis.XAutoClaimArgs{
		Stream:   "race:italy",
		Group:    "italy_riders",
		Consumer: "Alice",
		Start:    "0-0",
		Count:    1,
	}).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res30)  // >>> [{1692632647899-0 map[rider:Royce] 0 0}]
	fmt.Println(res30a) // >>> 1692632662819-0
```

##### Java (Synchronous - Jedis)

```java
    Map.Entry<StreamEntryID, List<StreamEntry>> res30 = jedis.xautoclaim("race:italy","italy_riders","Alice",1L,new StreamEntryID("0-0"),XAutoClaimParams.xAutoClaimParams().count(1));
    System.out.println(res30); // >>> [1701769266831-2=[1701769266831-1 {rider=Royce}]
```

##### JavaScript (Node.js)

```javascript
const res29 = await client.xAutoClaim('race:italy', 'italy_riders', 'Alice', 1, '0-0', {
  COUNT: 1
});
console.log(res29); // >>> { nextId: '1692629925790-0', messages: [{ id: '1692629925789-0', message: { rider: 'Royce' } }], deletedMessages: [] }
```

##### Python

```python
res29 = r.xautoclaim("race:italy", "italy_riders", "Alice", 1, "0-0", 1)
print(res29)  # >>> ['1692629925790-0', [('1692629925789-0', {'rider': 'Royce'})]]
```

##### Ruby

```ruby
res29 = r.xautoclaim('race:italy', 'italy_riders', 'Alice', 0, '0-0', count: 1)
puts res29.inspect
# >>> {"next" => "1692632662819-0", "entries"=>[["1692632647899-0", {"rider" => "Royce"}]]}
```

##### Rust (Asynchronous)

```rust
        let opts = StreamAutoClaimOptions::default().count(1);
        if let Ok(res) = r
            .xautoclaim_options("race:italy", "italy_riders", "Alice", 1, "0-0", opts)
            .await
        {
            let res: redis::streams::StreamAutoClaimReply = res;
            let claimed: Vec<_> = res
                .claimed
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![(
                            "rider".to_string(),
                            entry.get::<String>("rider").expect("missing rider"),
                        )],
                    )
                })
                .collect();
            println!("{:?}", (res.next_stream_id.clone(), &claimed));
            // >>> ("1692632662819-0", [("1692632647899-0", [("rider", "Royce")])])
        }
```

##### Rust (Synchronous)

```rust
        let opts = StreamAutoClaimOptions::default().count(1);
        if let Ok(res) = r.xautoclaim_options("race:italy", "italy_riders", "Alice", 1, "0-0", opts) {
            let res: redis::streams::StreamAutoClaimReply = res;
            let claimed: Vec<_> = res
                .claimed
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![(
                            "rider".to_string(),
                            entry.get::<String>("rider").expect("missing rider"),
                        )],
                    )
                })
                .collect();
            println!("{:?}", (res.next_stream_id.clone(), &claimed));
            // >>> ("1692632662819-0", [("1692632647899-0", [("rider", "Royce")])])
        }
```



Giống [`XCLAIM`](https://redis.io/docs/latest/commands/xclaim), lệnh trả về một mảng các message đã được claim, nhưng nó cũng trả về một stream ID cho phép duyệt qua các entry đang chờ.
Stream ID đó là một cursor, và tôi có thể dùng nó trong lời gọi tiếp theo để tiếp tục claim các message đang chờ bị nhàn rỗi:

*Tiếp tục claim tự động bằng cursor do XAUTOCLAIM trả về để duyệt qua các message đang chờ*

**Độ khó (Difficulty):** Nâng cao (Advanced)

**Lệnh (Commands):** XAUTOCLAIM

**Độ phức tạp (Complexity):**
- XAUTOCLAIM: O(1)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XAUTOCLAIM race:italy italy_riders Lora 60000 (1692632662819-0 COUNT 1
1) "1692632662819-0"
2) 1) 1) "1692632647899-0"
      2) 1) "rider"
         2) "Royce"
```

##### C#

```csharp
        StreamAutoClaimResult res31 = db.StreamAutoClaim(
            "race:italy", "italy_riders", "Alice", 1, "(1712744358384-0", 1
        );

        Console.WriteLine($"{res31.NextStartId}, ({string.Join(", ", res31.ClaimedEntries.Select(entry => $"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]"))})");
        // >>> 0-0, (1712744379676-0: [rider: Sam-Bodden])
```

##### Go

```go
	res31, res31a, err := rdb.XAutoClaim(ctx, &redis.XAutoClaimArgs{
		Stream:   "race:italy",
		Group:    "italy_riders",
		Consumer: "Lora",
		Start:    "(1692632662819-0",
		Count:    1,
	}).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res31)  // >>> []
	fmt.Println(res31a) // >>> 0-0
```

##### Java (Synchronous - Jedis)

```java
    Map.Entry<StreamEntryID, List<StreamEntry>> res31 = jedis.xautoclaim("race:italy","italy_riders","Alice",1L,new StreamEntryID(id2.toString()),XAutoClaimParams.xAutoClaimParams().count(1));
    System.out.println(res31); // >>> [0-0=[1701769605847-2 {rider=Sam-Bodden}]
```

##### JavaScript (Node.js)

```javascript
const res30 = await client.xAutoClaim(
  'race:italy', 'italy_riders', 'Alice', 1, '(1692629925789-0',
  {
    COUNT: 1
  }
);
console.log(res30); // >>> { nextId: '0-0', messages: [{ id: '1692629925790-0', message: { rider: 'Sam-Bodden' } }], deletedMessages: [] }
```

##### Python

```python
res30 = r.xautoclaim("race:italy", "italy_riders", "Alice", 1, "(1692629925789-0", 1)
print(res30)  # >>> ['0-0', [('1692629925790-0', {'rider': 'Sam-Bodden'})]]
```

##### Ruby

```ruby
res30 = r.xautoclaim('race:italy', 'italy_riders', 'Lora', 0, res29['next'], count: 1)
puts res30.inspect
# >>> {"next" => "0-0", "entries"=>[["1692632662819-0", {"rider" => "Sam-Bodden"}]]}
```

##### Rust (Asynchronous)

```rust
        let next_opts = StreamAutoClaimOptions::default().count(1);
        if let Ok(res) = r
            .xautoclaim_options(
                "race:italy",
                "italy_riders",
                "Lora",
                1,
                "(1692632647899-0",
                next_opts,
            )
            .await
        {
            let res: redis::streams::StreamAutoClaimReply = res;
            let claimed: Vec<_> = res
                .claimed
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![(
                            "rider".to_string(),
                            entry.get::<String>("rider").expect("missing rider"),
                        )],
                    )
                })
                .collect();
            println!("{:?}", (res.next_stream_id.clone(), &claimed));
            // >>> ("0-0", [("1692632662819-0", [("rider", "Sam-Bodden")])])
        }
```

##### Rust (Synchronous)

```rust
        let next_opts = StreamAutoClaimOptions::default().count(1);
        if let Ok(res) = r.xautoclaim_options(
            "race:italy",
            "italy_riders",
            "Lora",
            1,
            "(1692632647899-0",
            next_opts,
        ) {
            let res: redis::streams::StreamAutoClaimReply = res;
            let claimed: Vec<_> = res
                .claimed
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![(
                            "rider".to_string(),
                            entry.get::<String>("rider").expect("missing rider"),
                        )],
                    )
                })
                .collect();
            println!("{:?}", (res.next_stream_id.clone(), &claimed));
            // >>> ("0-0", [("1692632662819-0", [("rider", "Sam-Bodden")])])
        }
```



Khi [`XAUTOCLAIM`](https://redis.io/docs/latest/commands/xautoclaim) trả về stream ID "0-0" làm cursor, điều đó có nghĩa là nó đã tới cuối danh sách entry đang chờ của consumer group.
Điều đó không có nghĩa là không có message đang chờ bị nhàn rỗi mới, nên quy trình tiếp tục bằng cách gọi [`XAUTOCLAIM`](https://redis.io/docs/latest/commands/xautoclaim) từ đầu stream.

## Claim và bộ đếm số lần giao (Claiming and the delivery counter)

Bộ đếm mà bạn thấy trong output của [`XPENDING`](https://redis.io/docs/latest/commands/xpending) là số lần giao của mỗi message. Bộ đếm được tăng theo hai cách: khi một message được claim thành công qua [`XCLAIM`](https://redis.io/docs/latest/commands/xclaim), hoặc khi một lời gọi [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) được dùng để truy cập lịch sử message đang chờ.

Khi có lỗi, việc message được giao nhiều lần là bình thường, nhưng cuối cùng chúng thường được xử lý và xác nhận. Tuy nhiên có thể có vấn đề khi xử lý một message cụ thể nào đó, vì nó bị hỏng hoặc được tạo ra theo cách kích hoạt một bug trong code xử lý. Trong trường hợp đó, điều xảy ra là các consumer sẽ liên tục thất bại khi xử lý message này. Vì ta có bộ đếm số lần giao, ta có thể dùng nó để phát hiện các message vì lý do nào đó không thể xử lý được. Vì vậy khi bộ đếm số lần giao đạt tới một số lớn mà bạn chọn, có lẽ khôn ngoan hơn là đưa các message đó vào một stream khác và gửi thông báo cho quản trị viên hệ thống. Về cơ bản đây là cách Redis Stream hiện thực khái niệm *dead letter*.

## Trả message về lại group: XNACK (Releasing messages back to the group: XNACK)

Kể từ Redis 8.8, lệnh [`XNACK`](https://redis.io/docs/latest/commands/xnack) cung cấp cách để consumer trả các message đang chờ về lại group một cách tường minh mà không xác nhận chúng. Đây là chiều ngược lại của việc claim — thay vì giành quyền sở hữu message từ consumer khác, một consumer có thể trả các message của chính nó về lại group để được giao lại ngay lập tức.

Khả năng này giải quyết một số tình huống phổ biến:

1. **Tắt máy êm (graceful shutdown)**: Khi một consumer đang tắt, nó có thể trả lại tất cả message đang chờ của mình để các consumer khác có thể nhận chúng ngay mà không phải chờ timeout nhàn rỗi.

2. **Lỗi phía consumer (consumer-side failures)**: Khi một consumer gặp vấn đề phía consumer (như mất kết nối mạng hoặc hạn chế tài nguyên), nó có thể trả lại các message mà nó không xử lý được thay vì để chúng nằm nhàn rỗi.

3. **Quản lý tài nguyên (resource management)**: Một consumer đang chịu áp lực tài nguyên có thể trả lại các message phức tạp hoặc lớn mà nó không xử lý nổi, để các consumer có nhiều tài nguyên hơn xử lý chúng.

4. **Xử lý message độc (poison message handling)**: Một consumer có thể đánh dấu message là thất bại vĩnh viễn khi phát hiện nội dung không hợp lệ hoặc độc hại.

Lệnh cung cấp ba chế độ kiểm soát cách điều chỉnh bộ đếm số lần giao:

- **SILENT**: Giảm bộ đếm số lần giao, về cơ bản là "hoàn tác" lần giao đó. Dùng chế độ này khi tắt máy êm hoặc khi lỗi không liên quan tới nội dung message.
- **FAIL**: Giữ nguyên bộ đếm số lần giao. Dùng chế độ này khi consumer hiện tại không xử lý được message nhưng các consumer khác có thể xử lý được.
- **FATAL**: Đặt bộ đếm số lần giao lên giá trị tối đa, đánh dấu message là thất bại vĩnh viễn để xử lý dead letter.

Các message được trả lại sẽ được đặt vào một "vùng NACK" đặc biệt ở đầu PEL của consumer group, đảm bảo chúng được ưu tiên giao lại trước các message đang chờ bị nhàn rỗi khác. Điều này giúp phục hồi nhanh hơn nhiều so với các cơ chế claim truyền thống dựa vào timeout nhàn rỗi.

```
> XNACK mystream mygroup FAIL IDS 1 1526569498055-0
(integer) 1
```

Sau khi NACK, message xuất hiện với consumer rỗng trong output của [`XPENDING`](https://redis.io/docs/latest/commands/xpending) và ngay lập tức có thể được claim hoặc tiêu thụ qua [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) với tuỳ chọn CLAIM.

## Làm việc với nhiều consumer group (Working with multiple consumer groups)

Redis Stream có thể gắn với nhiều consumer group, trong đó mỗi entry được giao tới tất cả consumer group của stream. Trong mỗi consumer group, các consumer cùng nhau xử lý một phần các entry. Thiết kế này cho phép các ứng dụng hoặc service khác nhau xử lý cùng dữ liệu stream một cách độc lập.

Theo cách truyền thống, khi một consumer xử lý một message, nó xác nhận message bằng lệnh [`XACK`](https://redis.io/docs/latest/commands/xack), lệnh này xoá tham chiếu tới entry khỏi Danh sách entry đang chờ (Pending Entries List — PEL) của consumer group đó. Tuy nhiên, entry vẫn còn trong stream và trong PEL của các consumer group khác cho tới khi chúng cũng xác nhận. Các ứng dụng cần hiện thực logic phức tạp để chỉ xoá entry khỏi stream sau khi tất cả consumer group đã xác nhận. Việc phối hợp này khó hiện thực một cách đúng đắn và hiệu quả.

### Kiểm soát xoá nâng cao trong Redis 8.2 (Enhanced deletion control in Redis 8.2)

Kể từ Redis 8.2, một số lệnh cung cấp khả năng kiểm soát nâng cao về cách xử lý entry liên quan tới nhiều consumer group:

* [`XADD`](https://redis.io/docs/latest/commands/xadd) với các tuỳ chọn trim giờ hỗ trợ các chế độ `KEEPREF`, `DELREF` và `ACKED`
* [`XTRIM`](https://redis.io/docs/latest/commands/xtrim) hỗ trợ cùng các tuỳ chọn xử lý tham chiếu
* [`XDELEX`](https://redis.io/docs/latest/commands/xdelex) cung cấp khả năng kiểm soát xoá chi tiết
* [`XACKDEL`](https://redis.io/docs/latest/commands/xackdel) kết hợp xác nhận và xoá một cách nguyên tử

Các tuỳ chọn này kiểm soát cách xử lý tham chiếu của consumer group:

- **KEEPREF** (mặc định): Giữ lại các tham chiếu hiện có tới entry trong PEL của tất cả consumer group, duy trì tính tương thích ngược
- **DELREF**: Xoá mọi tham chiếu tới entry khỏi PEL của tất cả consumer group, thực chất là dọn sạch mọi dấu vết của message
- **ACKED**: Chỉ xử lý các entry đã được tất cả consumer group xác nhận

Tuỳ chọn `ACKED` đặc biệt hữu ích vì nó tự động hoá logic phức tạp của việc phối hợp xoá giữa nhiều consumer group, đảm bảo entry chỉ bị xoá khi tất cả group đã xử lý xong.

## Khả năng quan sát stream (Streams observability)

Các hệ thống nhắn tin thiếu khả năng quan sát rất khó làm việc. Không biết ai đang tiêu thụ message, message nào đang chờ, tập consumer group đang hoạt động trong một stream nhất định, khiến mọi thứ trở nên mờ mịt. Vì lý do này, Redis Stream và consumer group có nhiều cách để quan sát những gì đang xảy ra. Ta đã tìm hiểu [`XPENDING`](https://redis.io/docs/latest/commands/xpending), lệnh cho phép xem danh sách message đang được xử lý tại một thời điểm, cùng thời gian nhàn rỗi và số lần giao của chúng.

Tuy nhiên ta có thể muốn làm nhiều hơn thế, và lệnh [`XINFO`](https://redis.io/docs/latest/commands/xinfo) là một giao diện quan sát có thể dùng với các subcommand để lấy thông tin về stream hoặc consumer group.

Lệnh này dùng các subcommand để hiển thị các thông tin khác nhau về trạng thái của stream và các consumer group của nó. Ví dụ **XINFO STREAM <key>** báo thông tin về chính stream đó.

*Lấy thông tin chi tiết về stream, gồm độ dài, encoding và các consumer group, bằng XINFO STREAM*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** XINFO

**Độ phức tạp (Complexity):**
- XINFO: Tùy theo subcommand

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XINFO STREAM race:italy
 1) "length"
 2) (integer) 5
 3) "radix-tree-keys"
 4) (integer) 1
 5) "radix-tree-nodes"
 6) (integer) 2
 7) "last-generated-id"
 8) "1692632678249-0"
 9) "groups"
10) (integer) 1
11) "first-entry"
12) 1) "1692632639151-0"
    2) 1) "rider"
       2) "Castilla"
13) "last-entry"
14) 1) "1692632678249-0"
    2) 1) "rider"
       2) "Norem"
```

##### C#

```csharp
        StreamInfo res32 = db.StreamInfo("race:italy");
        Console.WriteLine($"length: {res32.Length}, radix-tree-keys: {res32.RadixTreeKeys}, radix-tree-nodes: {res32.RadixTreeNodes}, last-generated-id: {res32.LastGeneratedId}, first-entry: {$"{res32.FirstEntry.Id}: [{string.Join(", ", res32.FirstEntry.Values.Select(b => $"{b.Name}: {b.Value}"))}]"}, last-entry: {$"{res32.LastEntry.Id}: [{string.Join(", ", res32.LastEntry.Values.Select(b => $"{b.Name}: {b.Value}"))}]"}");
        // >>> length: 5, radix-tree-keys: 1, radix-tree-nodes: 2, last-generated-id: 1712756762686-1, first-entry: 1712756762685-0: [rider: Castilla], last-entry: 1712756762686-1: [rider: Norem]
```

##### Go

```go
	res33, err := rdb.XInfoStream(ctx, "race:italy").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res33.Length)
	// >>> 5
	fmt.Println(res33.FirstEntry)
	// >>> {1692632639151-0 map[rider:Castilla] 0 0}
```

##### Java (Synchronous - Jedis)

```java
    StreamInfo res32 = jedis.xinfoStream("race:italy");
    System.out.println(
      res32.getStreamInfo()
    ); // >>> {radix-tree-keys=1, radix-tree-nodes=2, entries-added=5, length=5, groups=1, max-deleted-entry-id=0-0, first-entry=1701769637612-0 {rider=Castilaa}, last-generated-id=1701769637612-4, last-entry=1701769637612-4 {rider=Norem}, recorded-first-entry-id=1701769637612-0}
```

##### JavaScript (Node.js)

```javascript
const res31 = await client.xInfoStream('race:italy');
console.log(res31); // >>> { length: 5, 'radix-tree-keys': 1, 'radix-tree-nodes': 2, 'last-generated-id': '1692629926436-0', 'max-deleted-entry-id': '0-0', 'entries-added': 5, 'recorded-first-entry-id': '1692629925771-0', groups: 1, 'first-entry': { id: '1692629925771-0', message: { rider: 'Castilla' } }, 'last-entry': { id: '1692629926436-0', message: { rider: 'Norem' } } }
```

##### Python

```python
res31 = r.xinfo_stream("race:italy")
print(
    res31
)
# >>> {
#       'length': 5, 'radix-tree-keys': 1, 'radix-tree-nodes': 2,
#       'last-generated-id': '1692629926436-0', 'groups': 1,
#       'first-entry': ('1692629925771-0', {'rider': 'Castilla'}),
#       'last-entry': ('1692629926436-0', {'rider': 'Norem'})
# }
```

##### Ruby

```ruby
res31 = r.xinfo(:stream, 'race:italy')
puts res31.inspect
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.xinfo_stream("race:italy").await {
            let res: StreamInfoStreamReply = res;
            let view = (
                res.length,
                res.radix_tree_keys,
                res.groups,
                res.last_generated_id.clone(),
                res.first_entry.id.clone(),
                res.last_entry.id.clone(),
            );
            println!("{view:?}");
            // >>> (5, 1, 1, "1692632678249-0", "1692632639151-0", "1692632678249-0")
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xinfo_stream("race:italy") {
            let res: StreamInfoStreamReply = res;
            let view = (
                res.length,
                res.radix_tree_keys,
                res.groups,
                res.last_generated_id.clone(),
                res.first_entry.id.clone(),
                res.last_entry.id.clone(),
            );
            println!("{view:?}");
            // >>> (5, 1, 1, "1692632678249-0", "1692632639151-0", "1692632678249-0")
        }
```



Output cho thấy thông tin về cách stream được mã hoá (encode) bên trong, và cũng cho thấy message đầu tiên và cuối cùng trong stream. Một thông tin khác có sẵn là số consumer group gắn với stream này. Ta có thể đào sâu hơn bằng cách yêu cầu thêm thông tin về các consumer group.

*Liệt kê tất cả consumer group của một stream bằng XINFO GROUPS để xem trạng thái group và số message đang chờ*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** XINFO

**Độ phức tạp (Complexity):**
- XINFO: Tùy theo subcommand

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XINFO GROUPS race:italy
1) 1) "name"
   2) "italy_riders"
   3) "consumers"
   4) (integer) 3
   5) "pending"
   6) (integer) 2
   7) "last-delivered-id"
   8) "1692632662819-0"
```

##### C#

```csharp
        StreamGroupInfo[] res33 = db.StreamGroupInfo("race:italy");

        foreach (StreamGroupInfo info in res33)
        {
            Console.WriteLine($"name: {info.Name}, consumers: {info.ConsumerCount}, pending: {info.PendingMessageCount}, last-delivered-id: {info.LastDeliveredId}");
        }
        // >>> name: italy_riders, consumers: 2, pending: 2, last-delivered-id: 1712757192730-2
```

##### Go

```go
	res34, err := rdb.XInfoGroups(ctx, "race:italy").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res34)
	// >>> [{italy_riders 3 2 1692632662819-0 3 2}]
```

##### Java (Synchronous - Jedis)

```java
    List<StreamGroupInfo> res33 = jedis.xinfoGroups("race:italy");
    for (StreamGroupInfo a : res33){
      System.out.println(
        a.getGroupInfo()
      ); // >>> {last-delivered-id=1701770253659-0, lag=2, pending=2, name=italy_riders, consumers=2, entries-read=3}
    }
```

##### JavaScript (Node.js)

```javascript
const res32 = await client.xInfoGroups('race:italy');
console.log(res32); // >>> [{ name: 'italy_riders', consumers: 2, pending: 3, 'last-delivered-id': '1692629925790-0', 'entries-read': 3, lag: 2 }]
```

##### Python

```python
res32 = r.xinfo_groups("race:italy")
print(
    res32
)
# >>> [
#       {
#           'name': 'italy_riders', 'consumers': 2, 'pending': 2,
#           'last-delivered-id': '1692629925790-0'
#       }
# ]
```

##### Ruby

```ruby
res32 = r.xinfo(:groups, 'race:italy')
puts res32.inspect
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.xinfo_groups("race:italy").await {
            let res: StreamInfoGroupsReply = res;
            let view: Vec<_> = res
                .groups
                .iter()
                .map(|group| {
                    (
                        group.name.clone(),
                        group.consumers,
                        group.pending,
                        group.last_delivered_id.clone(),
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("italy_riders", 3, 2, "1692632662819-0")]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xinfo_groups("race:italy") {
            let res: StreamInfoGroupsReply = res;
            let view: Vec<_> = res
                .groups
                .iter()
                .map(|group| {
                    (
                        group.name.clone(),
                        group.consumers,
                        group.pending,
                        group.last_delivered_id.clone(),
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("italy_riders", 3, 2, "1692632662819-0")]
        }
```



Như bạn thấy trong output này và output trước đó, lệnh [`XINFO`](https://redis.io/docs/latest/commands/xinfo) xuất ra một chuỗi các mục field-value. Vì là một lệnh quan sát, điều này cho phép người dùng hiểu ngay thông tin nào đang được báo, và cho phép lệnh báo thêm thông tin trong tương lai bằng cách thêm field mà không phá vỡ tương thích với các client cũ. Các lệnh khác cần tiết kiệm băng thông hơn, như [`XPENDING`](https://redis.io/docs/latest/commands/xpending), chỉ báo thông tin mà không kèm tên field.

Output của ví dụ trên, nơi subcommand **GROUPS** được dùng, sẽ rõ ràng khi nhìn vào tên các field. Ta có thể kiểm tra chi tiết hơn trạng thái của một consumer group cụ thể bằng cách xem các consumer đã đăng ký trong group.

*Lấy thông tin chi tiết về consumer của một group bằng XINFO CONSUMERS để giám sát trạng thái từng consumer*

**Độ khó (Difficulty):** Nâng cao (Advanced)

**Lệnh (Commands):** XINFO

**Độ phức tạp (Complexity):**
- XINFO: Tùy theo subcommand

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XINFO CONSUMERS race:italy italy_riders
1) 1) "name"
   2) "Alice"
   3) "pending"
   4) (integer) 1
   5) "idle"
   6) (integer) 177546
2) 1) "name"
   2) "Bob"
   3) "pending"
   4) (integer) 0
   5) "idle"
   6) (integer) 424686
3) 1) "name"
   2) "Lora"
   3) "pending"
   4) (integer) 1
   5) "idle"
   6) (integer) 72241
```

##### C#

```csharp
        StreamConsumerInfo[] res34 = db.StreamConsumerInfo("race:italy", "italy_riders");

        foreach (StreamConsumerInfo info in res34)
        {
            Console.WriteLine($"name: {info.Name}, pending: {info.PendingMessageCount}, idle: {info.IdleTimeInMilliseconds}");
        }
        // >>> name: Alice, pending: 1, idle: 7717
        // >>> name: Bob, pending: 0, idle: 7722
```

##### Go

```go
	res35, err := rdb.XInfoConsumers(ctx, "race:italy", "italy_riders").Result()

	if err != nil {
		panic(err)
	}

	// fmt.Println(res35)
	// >>> [{Alice 1 1ms 1ms} {Bob 1 2ms 2ms} {Lora 0 1ms -1ms}]
```

##### Java (Synchronous - Jedis)

```java
    List<StreamConsumersInfo> res34 = jedis.xinfoConsumers("race:italy","italy_riders");
    for (StreamConsumerInfo a : res34){
      System.out.println(
        a.getConsumerInfo()
      ); // {inactive=1, idle=1, pending=1, name=Alice} , {inactive=3, idle=3, pending=1, name=Bob}
    }
```

##### JavaScript (Node.js)

```javascript
const res33 = await client.xInfoConsumers('race:italy', 'italy_riders');
console.log(res33); // >>> [{ name: 'Alice', pending: 3, idle: 170582, inactive: 170582 }, { name: 'Bob', pending: 0, idle: 489404, inactive: 489404 }]
```

##### Python

```python
res33 = r.xinfo_consumers("race:italy", "italy_riders")
print(
    res33
)
# >>> [
#       {'name': 'Alice', 'pending': 2, 'idle': 199332},
#       {'name': 'Bob', 'pending': 0, 'idle': 489170}
# ]
```

##### Ruby

```ruby
res33 = r.xinfo(:consumers, 'race:italy', 'italy_riders')
puts res33.inspect
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.xinfo_consumers("race:italy", "italy_riders").await {
            let res: StreamInfoConsumersReply = res;
            let mut view: Vec<_> = res
                .consumers
                .iter()
                .map(|consumer| (consumer.name.clone(), consumer.pending, consumer.idle))
                .collect();
            view.sort_by(|a, b| a.0.cmp(&b.0));
            println!("{view:?}");
            // >>> [("Alice", 1, 5), ("Bob", 0, 5), ("Lora", 1, 5)]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.xinfo_consumers("race:italy", "italy_riders") {
            let res: StreamInfoConsumersReply = res;
            let mut view: Vec<_> = res
                .consumers
                .iter()
                .map(|consumer| (consumer.name.clone(), consumer.pending, consumer.idle))
                .collect();
            view.sort_by(|a, b| a.0.cmp(&b.0));
            println!("{view:?}");
            // >>> [("Alice", 1, 5), ("Bob", 0, 5), ("Lora", 1, 5)]
        }
```



Nếu bạn không nhớ cú pháp của lệnh, cứ hỏi chính lệnh đó để được trợ giúp:

```
> XINFO HELP
1) XINFO <subcommand> [<arg> [value] [opt] ...]. Subcommands are:
2) CONSUMERS <key> <groupname>
3)     Show consumers of <groupname>.
4) GROUPS <key>
5)     Show the stream consumer groups.
6) STREAM <key> [FULL [COUNT <count>]
7)     Show information about the stream.
8) HELP
9)     Prints this help.
```

Nếu bạn muốn một góc nhìn trên toàn bộ dataset thay vì theo từng stream, phần `keysizes` của lệnh [`INFO`](https://redis.io/docs/latest/commands/info) báo các histogram về số entry và kích thước bộ nhớ trên tất cả stream trong một database. Kể từ Redis 8.12, phần `streams` của `INFO` cũng báo các histogram về số consumer group mỗi stream, số entry đang chờ mỗi group, và số consumer mỗi group khi chỉ thị cấu hình `stream-stats` được bật.

## Khác biệt với partition của Kafka (TM) (Differences with Kafka (TM) partitions)

Consumer group trong Redis stream có thể giống ở một số mặt với consumer group dựa trên partition của Kafka (TM), tuy nhiên lưu ý rằng trên thực tế Redis stream rất khác. Các partition chỉ là *logic* và các message chỉ được đặt vào một Redis key duy nhất, nên cách phục vụ các client khác nhau dựa trên việc ai sẵn sàng xử lý message mới, chứ không phải client đang đọc từ partition nào. Ví dụ, nếu consumer C3 tại một thời điểm nào đó hỏng vĩnh viễn, Redis sẽ tiếp tục phục vụ C1 và C2 mọi message mới đến, như thể giờ chỉ có hai partition *logic*.

Tương tự, nếu một consumer xử lý message nhanh hơn nhiều so với các consumer khác, consumer này sẽ nhận nhiều message hơn theo tỷ lệ trong cùng một đơn vị thời gian. Điều này khả thi vì Redis theo dõi tường minh mọi message chưa được xác nhận, và nhớ ai đã nhận message nào cùng ID của message đầu tiên chưa từng được giao cho consumer nào.

Tuy nhiên, điều này cũng có nghĩa là trong Redis, nếu bạn thực sự muốn chia các message trong cùng một stream ra nhiều instance Redis, bạn phải dùng nhiều key và một hệ thống sharding như Redis Cluster hoặc một hệ thống sharding riêng của ứng dụng. Một Redis stream đơn lẻ không tự động được chia ra nhiều instance.

Có thể nói một cách sơ đồ rằng các điều sau là đúng:

* Nếu bạn dùng 1 stream -> 1 consumer, bạn đang xử lý message theo thứ tự.
* Nếu bạn dùng N stream với N consumer, sao cho mỗi consumer chỉ đụng tới một tập con của N stream, bạn có thể mở rộng mô hình 1 stream -> 1 consumer ở trên.
* Nếu bạn dùng 1 stream -> N consumer, bạn đang cân bằng tải tới N consumer, tuy nhiên trong trường hợp đó, các message về cùng một đối tượng logic có thể được tiêu thụ không theo thứ tự, vì một consumer có thể xử lý message 3 nhanh hơn một consumer khác đang xử lý message 4.

Vì vậy về cơ bản, partition của Kafka giống với việc dùng N Redis key khác nhau hơn, còn Redis consumer group là một hệ thống cân bằng tải phía server các message từ một stream tới N consumer khác nhau.

## Stream có giới hạn (Capped Streams)

Nhiều ứng dụng không muốn thu thập dữ liệu vào một stream mãi mãi. Đôi khi hữu ích khi có tối đa một số phần tử nhất định trong stream, những lúc khác khi đạt một kích thước nhất định, hữu ích khi chuyển dữ liệu từ Redis sang một kho lưu trữ không nằm trong bộ nhớ và không nhanh bằng nhưng phù hợp để lưu lịch sử, có thể trong hàng thập kỷ tới. Redis stream có một số hỗ trợ cho việc này. Một là tuỳ chọn **MAXLEN** của lệnh [`XADD`](https://redis.io/docs/latest/commands/xadd). Tuỳ chọn này rất dễ dùng:

*Giới hạn kích thước stream bằng tuỳ chọn MAXLEN với XADD để tự động loại bỏ entry cũ và duy trì mức sử dụng bộ nhớ không đổi*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** XADD, XLEN, XRANGE

**Độ phức tạp (Complexity):**
- XADD: O(1)
- XLEN: O(1)
- XRANGE: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XADD race:italy MAXLEN 2 * rider Jones
"1692633189161-0"
> XADD race:italy MAXLEN 2 * rider Wood
"1692633198206-0"
> XADD race:italy MAXLEN 2 * rider Henshaw
"1692633208557-0"
> XLEN race:italy
(integer) 2
> XRANGE race:italy - +
1) 1) "1692633198206-0"
   2) 1) "rider"
      2) "Wood"
2) 1) "1692633208557-0"
   2) 1) "rider"
      2) "Henshaw"
```

##### C#

```csharp
        db.StreamAdd(
            "race:italy", [new("rider", "Jones")], null, 2, true
        );

        db.StreamAdd(
            "race:italy", [new("rider", "Wood")], null, 2, true
        );

        db.StreamAdd(
            "race:italy", [new("rider", "Henshaw")], null, 2, true
        );

        long res35 = db.StreamLength("race:italy");
        Console.WriteLine(res35); // >>> 8

        StreamEntry[] res36 = db.StreamRange("race:italy", "-", "+");

        foreach (StreamEntry entry in res36)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }
        // >>> 1712758336128-0: [rider: Castilla]
        // >>> 1712758336128-1: [rider: Royce]
        // >>> 1712758336128-2: [rider: Sam-Bodden]
        // >>> 1712758336129-0: [rider: Prickett]
        // >>> 1712758336139-0: [rider: Norem]
        // >>> 1712758340854-0: [rider: Jones]
        // >>> 1712758341645-0: [rider: Wood]
        // >>> 1712758342134-0: [rider: Henshaw]

        db.StreamAdd(
            "race:italy", [new("rider", "Smith")], null, 2, false
        );

        StreamEntry[] res37 = db.StreamRange("race:italy", "-", "+");

        foreach (StreamEntry entry in res37)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }
        // 1712758746476-1: [rider: Henshaw]
        // 1712758746477-0: [rider: Smith]
```

##### Go

```go
	_, err = rdb.XAdd(ctx, &redis.XAddArgs{
		Stream: "race:italy",
		MaxLen: 2,
		Values: map[string]interface{}{"rider": "Jones"},
	},
	).Result()

	if err != nil {
		panic(err)
	}

	_, err = rdb.XAdd(ctx, &redis.XAddArgs{
		Stream: "race:italy",
		MaxLen: 2,
		Values: map[string]interface{}{"rider": "Wood"},
	},
	).Result()

	if err != nil {
		panic(err)
	}

	_, err = rdb.XAdd(ctx, &redis.XAddArgs{
		Stream: "race:italy",
		MaxLen: 2,
		Values: map[string]interface{}{"rider": "Henshaw"},
	},
	).Result()

	if err != nil {
		panic(err)
	}

	res36, err := rdb.XLen(ctx, "race:italy").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res36) // >>> 2

	res37, err := rdb.XRange(ctx, "race:italy", "-", "+").Result()

	if err != nil {
		panic(err)
	}

	// fmt.Println(res37)
	// >>> [{1726649529170-1 map[rider:Wood] 0 0} {1726649529171-0 map[rider:Henshaw] 0 0}]
```

##### Java (Synchronous - Jedis)

```java
    jedis.xadd("race:italy", new HashMap<String,String>(){{put("rider","Jones");}},XAddParams.xAddParams().maxLen(10));
    jedis.xadd("race:italy", new HashMap<String,String>(){{put("rider","Wood");}},XAddParams.xAddParams().maxLen(10));
    jedis.xadd("race:italy", new HashMap<String,String>(){{put("rider","Henshaw");}},XAddParams.xAddParams().maxLen(10));
    long res35 = jedis.xlen("race:italy");
    System.out.println(res35); // >>> 8

    List<StreamEntry> res36 = jedis.xrange("race:italy","-","+");
    System.out.println(res36); // >>> [1701771219852-0 {rider=Castilaa}, 1701771219852-1 {rider=Royce}, 1701771219853-0 {rider=Sam-Bodden}, 1701771219853-1 {rider=Prickett}, 1701771219853-2 {rider=Norem}, 1701771219858-0 {rider=Jones}, 1701771219858-1 {rider=Wood}, 1701771219859-0 {rider=Henshaw}]

    StreamEntryID id6 = jedis.xadd("race:italy", new HashMap<String,String>(){{put("rider","Smith");}},XAddParams.xAddParams().maxLen(2));

    List<StreamEntry> res37 = jedis.xrange("race:italy","-","+");
    System.out.println(res37); // >>> [1701771067332-1 {rider=Henshaw}, 1701771067332-2 {rider=Smith}]
```

##### JavaScript (Node.js)

```javascript
await client.xAdd('race:italy', '*', {
  'rider': 'Jones'
}, {
  TRIM: {
    strategy: 'MAXLEN',
    strategyModifier: '~',
    threshold: 2
  }
});
await client.xAdd('race:italy', '*', {
  'rider': 'Wood'
}, {
  TRIM: {
    strategy: 'MAXLEN',
    strategyModifier: '~',
    threshold: 2
  }
});
await client.xAdd('race:italy', '*', {
  'rider': 'Henshaw'
}, {
  TRIM: {
    strategy: 'MAXLEN',
    strategyModifier: '~',
    threshold: 2
  }
});

const res34 = await client.xLen('race:italy');
console.log(res34); // >>> 8

const res35 = await client.xRange('race:italy', '-', '+');
console.log(res35); // >>> [{ id: '1692629925771-0', message: { rider: 'Castilla' } }, { id: '1692629925789-0', message: { rider: 'Royce' } }, { id: '1692629925790-0', message: { rider: 'Sam-Bodden' } }, { id: '1692629925791-0', message: { rider: 'Prickett' } }, { id: '1692629926436-0', message: { rider: 'Norem' } }, { id: '1692630612602-0', message: { rider: 'Jones' } }, { id: '1692630641947-0', message: { rider: 'Wood' } }, { id: '1692630648281-0', message: { rider: 'Henshaw' } }]

await client.xAdd('race:italy', '*', {
  'rider': 'Smith'
}, {
  TRIM: {
    strategy: 'MAXLEN',
    strategyModifier: '=',
    threshold: 2
  }
});

const res36 = await client.xRange('race:italy', '-', '+');
console.log(res36); // >>> [{ id: '1692630648281-0', message: { rider: 'Henshaw' } }, { id: '1692631018238-0', message: { rider: 'Smith' } }]
```

##### Python

```python
r.xadd("race:italy", {"rider": "Jones"}, maxlen=2)
r.xadd("race:italy", {"rider": "Wood"}, maxlen=2)
r.xadd("race:italy", {"rider": "Henshaw"}, maxlen=2)

res34 = r.xlen("race:italy")
print(res34)  # >>> 8

res35 = r.xrange("race:italy", "-", "+")
print(
    res35
)
# >>> [
#       ('1692629925771-0', {'rider': 'Castilla'}),
#       ('1692629925789-0', {'rider': 'Royce'}),
#       ('1692629925790-0', {'rider': 'Sam-Bodden'}),
#       ('1692629925791-0', {'rider': 'Prickett'}),
#       ('1692629926436-0', {'rider': 'Norem'}),
#       ('1692630612602-0', {'rider': 'Jones'}),
#       ('1692630641947-0', {'rider': 'Wood'}),
#       ('1692630648281-0', {'rider': 'Henshaw'})
# ]

r.xadd("race:italy", {"rider": "Smith"}, maxlen=2, approximate=False)

res36 = r.xrange("race:italy", "-", "+")
print(
    res36
)
# >>> [
#       ('1692630648281-0', {'rider': 'Henshaw'}),
#       ('1692631018238-0', {'rider': 'Smith'})
# ]
```

##### Ruby

```ruby
r.del('race:italy')
r.xadd('race:italy', {'rider' => 'Castilla'}, id: '1692632639151-0')
r.xadd('race:italy', {'rider' => 'Royce'}, id: '1692632647899-0')
r.xadd('race:italy', {'rider' => 'Sam-Bodden'}, id: '1692632662819-0')
r.xadd('race:italy', {'rider' => 'Prickett'}, id: '1692632670501-0')
r.xadd('race:italy', {'rider' => 'Norem'}, id: '1692632678249-0')
r.xadd('race:italy', {'rider' => 'Jones'}, id: '1692633189161-0', maxlen: 2)
r.xadd('race:italy', {'rider' => 'Wood'}, id: '1692633198206-0', maxlen: 2)
r.xadd('race:italy', {'rider' => 'Henshaw'}, id: '1692633208557-0', maxlen: 2)

res34 = r.xlen('race:italy')
puts res34 # >>> 2

res35 = r.xrange('race:italy', '-', '+')
puts res35.inspect
# >>> [["1692633198206-0", {"rider" => "Wood"}], ["1692633208557-0", {"rider" => "Henshaw"}]]
```

##### Rust (Asynchronous)

```rust
        delete_keys(&mut r, &["race:italy"]).await;
        let max1: Option<String> = r
            .xadd_maxlen("race:italy", StreamMaxlen::Equals(2), "1-0", &[("rider", "Jones")])
            .await
            .expect("maxlen add 1");
        let max1 = max1.expect("missing stream id");
        println!("{max1}"); // >>> 1-0
        let max2: Option<String> = r
            .xadd_maxlen("race:italy", StreamMaxlen::Equals(2), "2-0", &[("rider", "Wood")])
            .await
            .expect("maxlen add 2");
        let max2 = max2.expect("missing stream id");
        println!("{max2}"); // >>> 2-0
        let max3: Option<String> = r
            .xadd_maxlen("race:italy", StreamMaxlen::Equals(2), "3-0", &[("rider", "Henshaw")])
            .await
            .expect("maxlen add 3");
        let max3 = max3.expect("missing stream id");
        println!("{max3}"); // >>> 3-0
        if let Ok(res) = r.xlen("race:italy").await {
            let res: usize = res;
            println!("{res}"); // >>> 2
        }
        if let Ok(res) = r.xrange_all("race:italy").await {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![(
                            "rider".to_string(),
                            entry.get::<String>("rider").expect("missing rider"),
                        )],
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("2-0", [("rider", "Wood")]), ("3-0", [("rider", "Henshaw")])]
        }
```

##### Rust (Synchronous)

```rust
        delete_keys(&mut r, &["race:italy"]);
        let max1: Option<String> = r
            .xadd_maxlen("race:italy", StreamMaxlen::Equals(2), "1-0", &[("rider", "Jones")])
            .expect("maxlen add 1");
        let max1 = max1.expect("missing stream id");
        println!("{max1}"); // >>> 1-0
        let max2: Option<String> = r
            .xadd_maxlen("race:italy", StreamMaxlen::Equals(2), "2-0", &[("rider", "Wood")])
            .expect("maxlen add 2");
        let max2 = max2.expect("missing stream id");
        println!("{max2}"); // >>> 2-0
        let max3: Option<String> = r
            .xadd_maxlen("race:italy", StreamMaxlen::Equals(2), "3-0", &[("rider", "Henshaw")])
            .expect("maxlen add 3");
        let max3 = max3.expect("missing stream id");
        println!("{max3}"); // >>> 3-0

        if let Ok(res) = r.xlen("race:italy") {
            let res: usize = res;
            println!("{res}"); // >>> 2
        }

        if let Ok(res) = r.xrange_all("race:italy") {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![(
                            "rider".to_string(),
                            entry.get::<String>("rider").expect("missing rider"),
                        )],
                    )
                })
                .collect();
            println!("{view:?}");
            // >>> [("2-0", [("rider", "Wood")]), ("3-0", [("rider", "Henshaw")])]
        }
```



Khi dùng **MAXLEN**, các entry cũ tự động bị loại bỏ khi đạt độ dài được chỉ định, để stream được giữ ở kích thước không đổi. Hiện không có tuỳ chọn để bảo stream chỉ giữ các phần tử không cũ hơn một khoảng thời gian nhất định, vì một lệnh như vậy, để chạy nhất quán, có thể phải block rất lâu để loại bỏ phần tử. Hãy hình dung điều gì xảy ra nếu có một đợt chèn tăng vọt, rồi một khoảng dừng dài, rồi một lần chèn khác, tất cả với cùng một thời gian tối đa. Stream sẽ block để loại bỏ dữ liệu trở nên quá cũ trong khoảng dừng. Vì vậy user phải tự lên kế hoạch và hiểu độ dài stream tối đa mong muốn là bao nhiêu. Hơn nữa, trong khi độ dài stream tỷ lệ với bộ nhớ sử dụng, việc trim theo thời gian khó kiểm soát và dự đoán hơn: nó phụ thuộc vào tốc độ chèn vốn thường thay đổi theo thời gian (và khi nó không thay đổi, thì chỉ cần trim theo kích thước là đơn giản).

Tuy nhiên việc trim với **MAXLEN** có thể tốn kém: stream được biểu diễn bằng các macro node trong một radix tree, để tiết kiệm bộ nhớ tối đa. Việc sửa một macro node đơn lẻ, gồm vài chục phần tử, không tối ưu. Vì vậy có thể dùng lệnh ở dạng đặc biệt sau:

```
XADD race:italy MAXLEN ~ 1000 * ... entry fields here ...
```

Đối số `~` giữa tuỳ chọn **MAXLEN** và con số thực nghĩa là: tôi không thực sự cần đúng chính xác 1000 phần tử. Có thể là 1000 hoặc 1010 hoặc 1030, chỉ cần đảm bảo giữ ít nhất 1000 phần tử. Với đối số này, việc trim chỉ được thực hiện khi ta có thể xoá cả một node. Điều này hiệu quả hơn nhiều, và thường là điều bạn muốn. Bạn sẽ để ý rằng các thư viện client có nhiều cách hiện thực khác nhau cho việc này. Ví dụ, client Python mặc định dùng dạng xấp xỉ và phải được đặt tường minh để dùng độ dài chính xác.

Còn có lệnh [`XTRIM`](https://redis.io/docs/latest/commands/xtrim), thực hiện điều rất giống với tuỳ chọn **MAXLEN** ở trên, ngoại trừ việc nó có thể được chạy riêng:

*Trim stream về một độ dài tối đa bằng XTRIM MAXLEN để xoá các entry cũ*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** XTRIM

**Độ phức tạp (Complexity):**
- XTRIM: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XTRIM race:italy MAXLEN 10
(integer) 0
```

##### C#

```csharp
        long res38 = db.StreamTrim("race:italy", 10, false);
        Console.WriteLine(res38);   // >>> 0
```

##### Go

```go
	res38, err := rdb.XTrimMaxLen(ctx, "race:italy", 10).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res38) // >>> 0
```

##### Java (Synchronous - Jedis)

```java
    long res38 = jedis.xtrim("race:italy",XTrimParams.xTrimParams().maxLen(10).exactTrimming());
    System.out.println(res38); /// >>> 0
```

##### JavaScript (Node.js)

```javascript
const res37 = await client.xTrim('race:italy', 'MAXLEN', 10, {
  strategyModifier: '=',
});
console.log(res37); // >>> 0
```

##### Python

```python
res37 = r.xtrim("race:italy", maxlen=10, approximate=False)
print(res37)  # >>> 0
```

##### Ruby

```ruby
res36 = r.xtrim('race:italy', 10, approximate: false)
puts res36 # >>> 0
```

##### Rust (Asynchronous)

```rust
        delete_keys(&mut r, &["race:italy"]).await;
        let _: Option<String> = r.xadd("race:italy", "1-0", &[("rider", "Wood")]).await.expect("trim seed 1");
        let _: Option<String> = r.xadd("race:italy", "2-0", &[("rider", "Henshaw")]).await.expect("trim seed 2");
        if let Ok(res) = r.xtrim("race:italy", StreamMaxlen::Equals(10)).await {
            let res: usize = res;
            println!("{res}"); // >>> 0
        }
```

##### Rust (Synchronous)

```rust
        delete_keys(&mut r, &["race:italy"]);
        let _: Option<String> = r.xadd("race:italy", "1-0", &[("rider", "Wood")]).expect("trim seed 1");
        let _: Option<String> = r.xadd("race:italy", "2-0", &[("rider", "Henshaw")]).expect("trim seed 2");
        if let Ok(res) = r.xtrim("race:italy", StreamMaxlen::Equals(10)) {
            let res: usize = res;
            println!("{res}"); // >>> 0
        }
```



Hoặc, như với tuỳ chọn của [`XADD`](https://redis.io/docs/latest/commands/xadd):

*Dùng trim xấp xỉ với XTRIM MAXLEN ~ để quản lý bộ nhớ hiệu quả hơn*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** XTRIM

**Độ phức tạp (Complexity):**
- XTRIM: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XTRIM mystream MAXLEN ~ 10
(integer) 0
```

##### C#

```csharp
        long res39 = db.StreamTrim("race:italy", 10, true);
        Console.WriteLine(res39);   // >>> 0
```

##### Go

```go
	res39, err := rdb.XTrimMaxLenApprox(ctx, "race:italy", 10, 20).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res39) // >>> 0
```

##### Java (Synchronous - Jedis)

```java
    long res39 = jedis.xtrim("race:italy",XTrimParams.xTrimParams().maxLen(10));
    System.out.println(res39); /// >>> 0
```

##### JavaScript (Node.js)

```javascript
const res38 = await client.xTrim('race:italy', "MAXLEN", 10);
console.log(res38); // >>> 0
```

##### Python

```python
res38 = r.xtrim("race:italy", maxlen=10)
print(res38)  # >>> 0
```

##### Ruby

```ruby
r.del('mystream')
1.upto(10) do |n|
  r.xadd('mystream', {'field' => 'value'}, id: "#{n}-0")
end
res37 = r.xtrim('mystream', 10, approximate: true)
puts res37 # >>> 0
```

##### Rust (Asynchronous)

```rust
        seed_trim_stream(&mut r).await;
        if let Ok(res) = r
            .xtrim_options(
                "mystream",
                &StreamTrimOptions::maxlen(StreamTrimmingMode::Approx, 10),
            )
            .await
        {
            let res: usize = res;
            println!("{res}"); // >>> 0
        }
```

##### Rust (Synchronous)

```rust
        seed_trim_stream(&mut r);
        if let Ok(res) = r.xtrim_options(
            "mystream",
            &StreamTrimOptions::maxlen(StreamTrimmingMode::Approx, 10),
        ) {
            let res: usize = res;
            println!("{res}"); // >>> 0
        }
```



Tuy nhiên, [`XTRIM`](https://redis.io/docs/latest/commands/xtrim) được thiết kế để nhận các chiến lược trim khác nhau. Một chiến lược trim khác là **MINID**, loại bỏ các entry có ID thấp hơn ID được chỉ định.

Vì [`XTRIM`](https://redis.io/docs/latest/commands/xtrim) là một lệnh tường minh, user được kỳ vọng là biết về các nhược điểm có thể có của các chiến lược trim khác nhau.

### Trim có tính tới consumer group (Trimming with consumer group awareness)

Kể từ Redis 8.2, cả [`XADD`](https://redis.io/docs/latest/commands/xadd) với các tuỳ chọn trim và [`XTRIM`](https://redis.io/docs/latest/commands/xtrim) đều hỗ trợ kiểm soát nâng cao về cách việc trim tương tác với consumer group thông qua các tuỳ chọn `KEEPREF`, `DELREF` và `ACKED`:

```
XADD mystream KEEPREF MAXLEN 1000 * field value
XTRIM mystream ACKED MAXLEN 1000
```

- **KEEPREF** (mặc định): Trim entry theo chiến lược nhưng giữ lại tham chiếu trong PEL của consumer group
- **DELREF**: Trim entry và xoá mọi tham chiếu khỏi PEL của consumer group
- **ACKED**: Chỉ trim các entry đã được tất cả consumer group xác nhận

Tuỳ chọn `ACKED` đặc biệt hữu ích để duy trì tính toàn vẹn dữ liệu giữa nhiều consumer group, đảm bảo entry chỉ bị xoá khi tất cả group đã xử lý xong.

Một chiến lược loại bỏ hữu ích khác có thể được thêm vào [`XTRIM`](https://redis.io/docs/latest/commands/xtrim) trong tương lai là xoá theo một khoảng ID, để dễ dùng [`XRANGE`](https://redis.io/docs/latest/commands/xrange) và [`XTRIM`](https://redis.io/docs/latest/commands/xtrim) chuyển dữ liệu từ Redis sang hệ thống lưu trữ khác nếu cần.

## Các ID đặc biệt trong API stream (Special IDs in the streams API)

Có thể bạn đã để ý rằng có một số ID đặc biệt có thể dùng trong API Redis. Đây là phần tóm tắt ngắn, để chúng dễ hiểu hơn về sau.

Hai ID đặc biệt đầu tiên là `-` và `+`, được dùng trong truy vấn theo khoảng với lệnh [`XRANGE`](https://redis.io/docs/latest/commands/xrange). Hai ID này lần lượt nghĩa là ID nhỏ nhất có thể (về cơ bản là `0-1`) và ID lớn nhất có thể (là `18446744073709551615-18446744073709551615`). Như bạn thấy, viết `-` và `+` gọn gàng hơn nhiều so với các con số đó.

Rồi có những API mà ta muốn nói: ID của phần tử có ID lớn nhất bên trong stream. Đó là ý nghĩa của `$`. Ví dụ, nếu tôi chỉ muốn các entry mới với [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup), tôi dùng ID này để biểu thị rằng tôi đã có tất cả entry hiện có, nhưng chưa có các entry mới sẽ được chèn trong tương lai. Tương tự, khi tạo hoặc đặt ID của một consumer group, tôi có thể đặt phần tử được giao cuối cùng là `$` để chỉ giao các entry mới cho các consumer trong group.

Như bạn thấy, `$` không có nghĩa là `+`, chúng là hai thứ khác nhau, vì `+` là ID lớn nhất có thể trong mọi stream khả dĩ, còn `$` là ID lớn nhất trong một stream cụ thể chứa các entry cụ thể. Hơn nữa, các API thường chỉ hiểu `+` hoặc `$`, nhưng việc tránh gán nhiều ý nghĩa cho cùng một ký hiệu vẫn hữu ích.

Một ID đặc biệt khác là `>`, có ý nghĩa đặc biệt chỉ liên quan tới consumer group và chỉ khi dùng lệnh [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup). ID đặc biệt này nghĩa là ta chỉ muốn các entry cho tới giờ chưa từng được giao cho consumer nào khác. Vì vậy về cơ bản ID `>` là *ID được giao cuối cùng (last delivered ID)* của một consumer group.

Cuối cùng là ID đặc biệt `*`, chỉ có thể dùng với lệnh [`XADD`](https://redis.io/docs/latest/commands/xadd), nghĩa là tự động chọn một ID cho entry mới.

Vậy ta có `-`, `+`, `$`, `>` và `*`, tất cả đều có ý nghĩa khác nhau, và phần lớn thời gian được dùng trong các ngữ cảnh khác nhau.

## Lưu bền, nhân bản và an toàn message (Persistence, replication and message safety)

Một Stream, giống mọi cấu trúc dữ liệu Redis khác, được nhân bản bất đồng bộ sang các replica và được lưu bền vào file AOF và RDB. Tuy nhiên điều có thể không hiển nhiên lắm là toàn bộ trạng thái của consumer group cũng được truyền sang AOF, RDB và replica, nên nếu một message đang chờ ở master thì replica cũng sẽ có cùng thông tin. Tương tự, sau khi khởi động lại, AOF sẽ khôi phục trạng thái của các consumer group.

Tuy nhiên lưu ý rằng Redis stream và consumer group được lưu bền và nhân bản bằng cơ chế nhân bản mặc định của Redis, nên:

* AOF phải được dùng với chính sách fsync mạnh nếu việc lưu bền message quan trọng với ứng dụng của bạn.
* Mặc định, nhân bản bất đồng bộ sẽ không đảm bảo rằng các lệnh [`XADD`](https://redis.io/docs/latest/commands/xadd) hoặc các thay đổi trạng thái consumer group được nhân bản: sau khi failover, có thể thiếu thứ gì đó tùy theo khả năng replica nhận được dữ liệu từ master.
* Lệnh [`WAIT`](https://redis.io/docs/latest/commands/wait) có thể được dùng để ép truyền các thay đổi tới một tập replica. Tuy nhiên lưu ý rằng dù điều này khiến việc mất dữ liệu rất khó xảy ra, quy trình failover của Redis do Sentinel hoặc Redis Cluster vận hành chỉ thực hiện kiểm tra *best effort* (cố gắng hết mức) để failover sang replica được cập nhật nhất, và trong một số điều kiện lỗi cụ thể có thể nâng cấp một replica bị thiếu một số dữ liệu.

Vì vậy khi thiết kế một ứng dụng dùng Redis stream và consumer group, hãy đảm bảo hiểu các tính chất ngữ nghĩa mà ứng dụng của bạn cần có khi xảy ra lỗi, và cấu hình mọi thứ tương ứng, đánh giá xem nó có đủ an toàn cho use case của bạn không.

## Xoá từng phần tử khỏi stream (Removing single items from a stream)

Stream cũng có một lệnh đặc biệt để xoá phần tử ở giữa stream, chỉ bằng ID. Thông thường với một cấu trúc dữ liệu chỉ ghi nối thêm, đây có vẻ là một tính năng kỳ lạ, nhưng thực ra nó hữu ích cho các ứng dụng liên quan tới, chẳng hạn, các quy định về quyền riêng tư. Lệnh có tên [`XDEL`](https://redis.io/docs/latest/commands/xdel) và nhận tên stream theo sau là các ID cần xoá:

*Xoá các entry cụ thể khỏi stream theo ID bằng XDEL cho mục đích quyền riêng tư hoặc dọn dẹp dữ liệu*

**Độ khó (Difficulty):** Nâng cao (Advanced)

**Lệnh (Commands):** XRANGE, XDEL

**Độ phức tạp (Complexity):**
- XRANGE: O(N)
- XDEL: O(1)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Synchronous - Jedis), JavaScript (Node.js), Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> XRANGE race:italy - + COUNT 2
1) 1) "1692633198206-0"
   2) 1) "rider"
      2) "Wood"
2) 1) "1692633208557-0"
   2) 1) "rider"
      2) "Henshaw"
> XDEL race:italy 1692633208557-0
(integer) 1
> XRANGE race:italy - + COUNT 2
1) 1) "1692633198206-0"
   2) 1) "rider"
      2) "Wood"
```

##### C#

```csharp
        StreamEntry[] res40 = db.StreamRange("race:italy", "-", "+");

        foreach (StreamEntry entry in res40)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");
        }
        // >>> 1712759694003-0: [rider: Henshaw]
        // >>> 1712759694003-1: [rider: Smith]

        long res41 = db.StreamDelete("race:italy", ["1712759694003-1"]);
        Console.WriteLine(res41);   // >>> 1

        StreamEntry[] res42 = db.StreamRange("race:italy", "-", "+");

        foreach (StreamEntry entry in res42)
        {
            Console.WriteLine($"{entry.Id}: [{string.Join(", ", entry.Values.Select(b => $"{b.Name}: {b.Value}"))}]");

        }
        // >>> 1712759694003-0: [rider: Henshaw]
```

##### Go

```go
	res39, err := rdb.XRangeN(ctx, "race:italy", "-", "+", 2).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res39)
	// >>> [{1692633198206-0 map[rider:Wood] 0 0} {1692633208557-0 map[rider:Henshaw] 0 0}]

	res40, err := rdb.XDel(ctx, "race:italy", "1692633208557-0").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res40) // 1

	res41, err := rdb.XRangeN(ctx, "race:italy", "-", "+", 2).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res41)
	// >>> [{1692633198206-0 map[rider:Wood] 0 0}]
```

##### Java (Synchronous - Jedis)

```java
    List<StreamEntry> res40 = jedis.xrange("race:italy","-","+");
    System.out.println(res40); // >>> [1701771356428-2 {rider=Henshaw}, 1701771356429-0 {rider=Smith}]

    long res41 = jedis.xdel("race:italy",id6);
    System.out.println(res41); // >>> 1

    List<StreamEntry> res42 = jedis.xrange("race:italy","-","+");
    System.out.println(res42); // >>> [1701771517639-1 {rider=Henshaw}]
```

##### JavaScript (Node.js)

```javascript
const res39 = await client.xRange('race:italy', '-', '+');
console.log(res39); // >>> [{ id: '1692630648281-0', message: { rider: 'Henshaw' } }, { id: '1692631018238-0', message: { rider: 'Smith' } }]

const res40 = await client.xDel('race:italy', '1692631018238-0');
console.log(res40); // >>> 1

const res41 = await client.xRange('race:italy', '-', '+');
console.log(res41); // >>> [{ id: '1692630648281-0', message: { rider: 'Henshaw' } }]
```

##### Python

```python
res39 = r.xrange("race:italy", "-", "+")
print(
    res39
)
# >>> [
#       ('1692630648281-0', {'rider': 'Henshaw'}),
#       ('1692631018238-0', {'rider': 'Smith'})
# ]

res40 = r.xdel("race:italy", "1692631018238-0")
print(res40)  # >>> 1

res41 = r.xrange("race:italy", "-", "+")
print(res41)  # >>> [('1692630648281-0', {'rider': 'Henshaw'})]
```

##### Ruby

```ruby
r.del('race:italy')
r.xadd('race:italy', {'rider' => 'Wood'}, id: '1692633198206-0')
r.xadd('race:italy', {'rider' => 'Henshaw'}, id: '1692633208557-0')
res38 = r.xrange('race:italy', '-', '+', count: 2)
puts res38.inspect
# >>> [["1692633198206-0", {"rider" => "Wood"}], ["1692633208557-0", {"rider" => "Henshaw"}]]

res39 = r.xdel('race:italy', '1692633208557-0')
puts res39 # >>> 1

res40 = r.xrange('race:italy', '-', '+', count: 2)
puts res40.inspect
# >>> [["1692633198206-0", {"rider" => "Wood"}]]
```

##### Rust (Asynchronous)

```rust
        delete_keys(&mut r, &["race:italy"]).await;
        let _: Option<String> = r.xadd("race:italy", "2-0", &[("rider", "Wood")]).await.expect("xdel seed 1");
        let _: Option<String> = r.xadd("race:italy", "3-0", &[("rider", "Henshaw")]).await.expect("xdel seed 2");
        if let Ok(res) = r.xrange_count("race:italy", "-", "+", 2).await {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![(
                            "rider".to_string(),
                            entry.get::<String>("rider").expect("missing rider"),
                        )],
                    )
                })
                .collect();
            println!("{view:?}"); // >>> [("2-0", [("rider", "Wood")]), ("3-0", [("rider", "Henshaw")])]
        }
        if let Ok(res) = r.xdel("race:italy", &["3-0"]).await {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }
        if let Ok(res) = r.xrange_count("race:italy", "-", "+", 2).await {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![(
                            "rider".to_string(),
                            entry.get::<String>("rider").expect("missing rider"),
                        )],
                    )
                })
                .collect();
            println!("{view:?}"); // >>> [("2-0", [("rider", "Wood")])]
        }
```

##### Rust (Synchronous)

```rust
        delete_keys(&mut r, &["race:italy"]);
        let _: Option<String> = r.xadd("race:italy", "2-0", &[("rider", "Wood")]).expect("xdel seed 1");
        let _: Option<String> = r.xadd("race:italy", "3-0", &[("rider", "Henshaw")]).expect("xdel seed 2");
        if let Ok(res) = r.xrange_count("race:italy", "-", "+", 2) {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![(
                            "rider".to_string(),
                            entry.get::<String>("rider").expect("missing rider"),
                        )],
                    )
                })
                .collect();
            println!("{view:?}"); // >>> [("2-0", [("rider", "Wood")]), ("3-0", [("rider", "Henshaw")])]
        }

        if let Ok(res) = r.xdel("race:italy", &["3-0"]) {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }

        if let Ok(res) = r.xrange_count("race:italy", "-", "+", 2) {
            let res: StreamRangeReply = res;
            let view: Vec<_> = res
                .ids
                .iter()
                .map(|entry| {
                    (
                        entry.id.clone(),
                        vec![(
                            "rider".to_string(),
                            entry.get::<String>("rider").expect("missing rider"),
                        )],
                    )
                })
                .collect();
            println!("{view:?}"); // >>> [("2-0", [("rider", "Wood")])]
        }
```



### Xoá nâng cao với XDELEX (Enhanced deletion with XDELEX)

Kể từ Redis 8.2, lệnh [`XDELEX`](https://redis.io/docs/latest/commands/xdelex) cung cấp khả năng kiểm soát nâng cao việc xoá entry, đặc biệt khi làm việc với consumer group. Giống các lệnh nâng cao khác, nó hỗ trợ các tuỳ chọn `KEEPREF`, `DELREF` và `ACKED`:

```
XDELEX mystream ACKED IDS 2 1692633198206-0 1692633208557-0
```

Điều này cho phép bạn chỉ xoá entry khi chúng đã được tất cả consumer group xác nhận (`ACKED`), xoá mọi tham chiếu của consumer group (`DELREF`), hoặc giữ lại các tham chiếu hiện có (`KEEPREF`).

## Stream có độ dài bằng 0 (Zero length streams)

Một khác biệt giữa stream và các cấu trúc dữ liệu Redis khác là khi các cấu trúc dữ liệu khác không còn phần tử nào, như một tác dụng phụ của việc gọi các lệnh xoá phần tử, thì chính key đó sẽ bị xoá. Ví dụ, một sorted set sẽ bị xoá hoàn toàn khi một lời gọi [`ZREM`](https://redis.io/docs/latest/commands/zrem) xoá phần tử cuối cùng trong sorted set. Ngược lại, stream được phép tồn tại với 0 phần tử, hoặc do dùng tuỳ chọn **MAXLEN** với count bằng 0 (lệnh [`XADD`](https://redis.io/docs/latest/commands/xadd) và [`XTRIM`](https://redis.io/docs/latest/commands/xtrim)), hoặc do [`XDEL`](https://redis.io/docs/latest/commands/xdel) được gọi.

Lý do có sự bất đối xứng này là vì Stream có thể có các consumer group đi kèm, và ta không muốn mất trạng thái mà các consumer group đã xác định chỉ vì stream không còn phần tử nào. Hiện tại stream không bị xoá ngay cả khi nó không có consumer group nào đi kèm.

## Tổng độ trễ khi tiêu thụ một message (Total latency of consuming a message)

Các lệnh stream non-blocking như [`XRANGE`](https://redis.io/docs/latest/commands/xrange) và [`XREAD`](https://redis.io/docs/latest/commands/xread) hoặc [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) không có tuỳ chọn BLOCK được phục vụ đồng bộ như mọi lệnh Redis khác, nên bàn về độ trễ của các lệnh như vậy là vô nghĩa: thú vị hơn là xem độ phức tạp thời gian của các lệnh trong tài liệu Redis. Chỉ cần nói rằng các lệnh stream ít nhất nhanh như các lệnh sorted set khi lấy các khoảng, và [`XADD`](https://redis.io/docs/latest/commands/xadd) rất nhanh, có thể dễ dàng chèn từ nửa triệu tới một triệu phần tử mỗi giây trên một máy trung bình nếu dùng pipelining.

Tuy nhiên độ trễ trở thành một tham số thú vị nếu ta muốn hiểu độ trễ xử lý một message, trong bối cảnh các consumer blocking trong một consumer group, từ lúc message được tạo ra qua [`XADD`](https://redis.io/docs/latest/commands/xadd), tới lúc consumer nhận được message vì [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) trả về cùng message đó.

## Cách phục vụ các consumer đang bị block (How serving blocked consumers works)

Trước khi đưa ra kết quả của các bài kiểm thử đã thực hiện, thú vị khi hiểu Redis dùng mô hình nào để định tuyến các message của stream (và nói chung thực ra là cách mọi thao tác blocking chờ dữ liệu được quản lý).

* Client bị block được tham chiếu trong một bảng băm, ánh xạ các key có ít nhất một consumer đang block tới danh sách các consumer đang chờ key đó. Bằng cách này, với một key vừa nhận dữ liệu, ta có thể xác định mọi client đang chờ dữ liệu đó.
* Khi có một thao tác ghi, trong trường hợp này là khi lệnh [`XADD`](https://redis.io/docs/latest/commands/xadd) được gọi, nó gọi hàm `signalKeyAsReady()`. Hàm này sẽ đưa key vào danh sách các key cần được xử lý, vì các key đó có thể có dữ liệu mới cho các consumer đang bị block. Lưu ý rằng các *ready key* như vậy sẽ được xử lý sau, nên trong cùng một chu kỳ event loop, key có thể nhận thêm các thao tác ghi khác.
* Cuối cùng, trước khi quay lại event loop, các *ready key* sẽ được xử lý. Với mỗi key, danh sách các client đang chờ dữ liệu được quét, và nếu phù hợp, các client đó sẽ nhận dữ liệu mới đã đến. Với stream, dữ liệu là các message trong khoảng phù hợp mà consumer yêu cầu.

Như bạn thấy, về cơ bản, trước khi quay lại event loop, cả client gọi [`XADD`](https://redis.io/docs/latest/commands/xadd) lẫn các client đang block chờ tiêu thụ message đều đã có phản hồi trong output buffer, nên bên gọi [`XADD`](https://redis.io/docs/latest/commands/xadd) sẽ nhận phản hồi từ Redis vào khoảng cùng thời điểm các consumer nhận message mới.

Mô hình này là *dựa trên đẩy (push-based)*, vì việc thêm dữ liệu vào buffer của consumer được thực hiện trực tiếp bởi hành động gọi [`XADD`](https://redis.io/docs/latest/commands/xadd), nên độ trễ có xu hướng khá dễ đoán.

## Kết quả kiểm thử độ trễ (Latency tests results)

Để kiểm tra các đặc tính độ trễ này, một bài kiểm thử đã được thực hiện bằng nhiều instance chương trình Ruby đẩy message có thêm một field là thời gian mili giây của máy tính, và các chương trình Ruby đọc message từ consumer group và xử lý chúng. Bước xử lý message gồm so sánh thời gian hiện tại của máy với timestamp của message, để biết tổng độ trễ.

Kết quả thu được:

```
Processed between 0 and 1 ms -> 74.11%
Processed between 1 and 2 ms -> 25.80%
Processed between 2 and 3 ms -> 0.06%
Processed between 3 and 4 ms -> 0.01%
Processed between 4 and 5 ms -> 0.02%
```

Vậy 99.9% request có độ trễ <= 2 mili giây, với các giá trị ngoại lai vẫn rất gần mức trung bình.

Thêm vài triệu message chưa được xác nhận vào stream không thay đổi bản chất của benchmark, với phần lớn truy vấn vẫn được xử lý với độ trễ rất ngắn.

Một vài nhận xét:

* Ở đây ta xử lý tới 10k message mỗi lượt lặp, nghĩa là tham số `COUNT` của [`XREADGROUP`](https://redis.io/docs/latest/commands/xreadgroup) được đặt là 10000. Điều này thêm rất nhiều độ trễ nhưng cần thiết để các consumer chậm có thể theo kịp luồng message. Vì vậy bạn có thể kỳ vọng độ trễ thực tế nhỏ hơn nhiều.
* Hệ thống dùng cho benchmark này rất chậm so với tiêu chuẩn ngày nay.

## Tìm hiểu thêm (Learn more)

* [Redis Streams Explained](https://www.youtube.com/watch?v=Z8qcpXyMAiA) là một phần giới thiệu thú vị về stream trong Redis.
* [RU202 của Redis University](https://university.redis.com/courses/ru202/) là một khoá học online miễn phí dành riêng cho Redis Streams.

