# Redis sets

> Nguồn: <https://redis.io/docs/latest/develop/data-types/sets/>
> Giới thiệu về Redis sets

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


### Tóm tắt các lệnh set (Set command summary)

**29 lệnh trong nhóm này:**

[Xem tất cả các lệnh set](https://redis.io/commands/?group=set)

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [SADD](https://redis.io/commands/sadd/) | Thêm một hoặc nhiều member vào một set. Tạo key nếu chưa tồn tại. | O(1) cho mỗi phần tử được thêm, nên O(N) để thêm N phần... | 1.0.0 |
| [SADDEX](https://redis.io/commands/saddex/) | Thêm một hoặc nhiều member vào một key set, và tuỳ chọn đặt thời gian hết hạn cho chúng. | O(N) với N là số member được thêm. | 8.12.0 |
| [SCARD](https://redis.io/commands/scard/) | Trả về số member trong một set. | O(1) | 1.0.0 |
| [SDIFF](https://redis.io/commands/sdiff/) | Trả về hiệu (difference) của nhiều set. | O(N) với N là tổng số phần tử trong... | 1.0.0 |
| [SDIFFCARD](https://redis.io/commands/sdiffcard/) | Trả về số member của hiệu giữa set đầu tiên và tất cả các set theo sau. | O(N) với N là tổng số phần tử trong... | 8.10.0 |
| [SDIFFSTORE](https://redis.io/commands/sdiffstore/) | Lưu hiệu của nhiều set vào một key. | O(N) với N là tổng số phần tử trong... | 1.0.0 |
| [SEXPIRE](https://redis.io/commands/sexpire/) | Đặt thời hạn cho member của set bằng thời gian tương đối tới lúc hết hạn (giây) | O(N) với N là số member được chỉ định | 8.12.0 |
| [SEXPIREAT](https://redis.io/commands/sexpireat/) | Đặt thời hạn cho member của set bằng một Unix timestamp tuyệt đối (giây) | O(N) với N là số member được chỉ định | 8.12.0 |
| [SEXPIRETIME](https://redis.io/commands/sexpiretime/) | Trả về thời điểm hết hạn của một member trong set dưới dạng Unix timestamp, tính bằng giây. | O(N) với N là số member được chỉ định | 8.12.0 |
| [SINTER](https://redis.io/commands/sinter/) | Trả về giao (intersect) của nhiều set. | O(N*M) trường hợp xấu nhất, với N là cardinality của... | 1.0.0 |

#### Tóm tắt các lệnh set — phần 2 (Set command summary (part 2))

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [SINTERCARD](https://redis.io/commands/sintercard/) | Trả về số member của giao của nhiều set. | O(N*M) trường hợp xấu nhất, với N là cardinality của... | 7.0.0 |
| [SINTERSTORE](https://redis.io/commands/sinterstore/) | Lưu giao của nhiều set vào một key. | O(N*M) trường hợp xấu nhất, với N là cardinality của... | 1.0.0 |
| [SISMEMBER](https://redis.io/commands/sismember/) | Xác định một member có thuộc một set hay không. | O(1) | 1.0.0 |
| [SMEMBERS](https://redis.io/commands/smembers/) | Trả về tất cả member của một set. | O(N) với N là cardinality của set. | 1.0.0 |
| [SMISMEMBER](https://redis.io/commands/smismember/) | Xác định nhiều member có thuộc một set hay không. | O(N) với N là số phần tử được kiểm... | 6.2.0 |
| [SMOVE](https://redis.io/commands/smove/) | Chuyển một member từ một set sang set khác. | O(1) | 1.0.0 |
| [SPERSIST](https://redis.io/commands/spersist/) | Xoá thời gian hết hạn của mỗi member được chỉ định | O(N) với N là số member được chỉ định | 8.12.0 |
| [SPEXPIRE](https://redis.io/commands/spexpire/) | Đặt thời hạn cho member của set bằng thời gian tương đối tới lúc hết hạn (mili giây) | O(N) với N là số member được chỉ định | 8.12.0 |
| [SPEXPIREAT](https://redis.io/commands/spexpireat/) | Đặt thời hạn cho member của set bằng một Unix timestamp tuyệt đối (mili giây) | O(N) với N là số member được chỉ định | 8.12.0 |
| [SPEXPIRETIME](https://redis.io/commands/spexpiretime/) | Trả về thời điểm hết hạn của một member trong set dưới dạng Unix timestamp, tính bằng mili giây. | O(N) với N là số member được chỉ định | 8.12.0 |

#### Tóm tắt các lệnh set — phần 3 (Set command summary (part 3))

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [SPOP](https://redis.io/commands/spop/) | Trả về một hoặc nhiều member ngẫu nhiên từ một set sau khi xoá chúng. Xoá set nếu member cuối cùng đã bị lấy ra. | Không có đối số count thì O(1), ngược lại O(N)... | 1.0.0 |
| [SPTTL](https://redis.io/commands/spttl/) | Trả về TTL tính bằng mili giây của một member trong set. | O(N) với N là số member được chỉ định | 8.12.0 |
| [SRANDMEMBER](https://redis.io/commands/srandmember/) | Lấy một hoặc nhiều member ngẫu nhiên từ một set | Không có đối số count thì O(1), ngược lại O(N)... | 1.0.0 |
| [SREM](https://redis.io/commands/srem/) | Xoá một hoặc nhiều member khỏi một set. Xoá set nếu member cuối cùng đã bị xoá. | O(N) với N là số member cần xoá... | 1.0.0 |
| [SSCAN](https://redis.io/commands/sscan/) | Duyệt qua các member của một set. | O(1) cho mỗi lần gọi. O(N) cho một lượt duyệt trọn... | 2.8.0 |
| [STTL](https://redis.io/commands/sttl/) | Trả về TTL tính bằng giây của một member trong set. | O(N) với N là số member được chỉ định | 8.12.0 |
| [SUNION](https://redis.io/commands/sunion/) | Trả về hợp (union) của nhiều set. | O(N) với N là tổng số phần tử trong... | 1.0.0 |
| [SUNIONCARD](https://redis.io/commands/sunioncard/) | Trả về số member của hợp của nhiều set. | O(N) với N là tổng số phần tử trong... | 8.10.0 |
| [SUNIONSTORE](https://redis.io/commands/sunionstore/) | Lưu hợp của nhiều set vào một key. | O(N) với N là tổng số phần tử trong... | 1.0.0 |



Một Redis set là một tập hợp không có thứ tự gồm các string duy nhất (member).
Bạn có thể dùng Redis set để làm hiệu quả các việc sau:

* Theo dõi các phần tử duy nhất (ví dụ: theo dõi mọi địa chỉ IP phân biệt truy cập một bài blog nhất định).
* Biểu diễn quan hệ (ví dụ: tập hợp mọi user có một vai trò nhất định).
* Thực hiện các phép toán tập hợp phổ biến như giao (intersection), hợp (union) và hiệu (difference).



## Ví dụ (Examples)

* Lưu các set gồm những chiếc xe đạp đua ở Pháp và ở Mỹ. Lưu ý rằng nếu bạn thêm một member đã tồn tại, nó sẽ bị bỏ qua.
*Nền tảng: Thêm member vào set bằng SADD khi bạn cần lưu các phần tử duy nhất (phần tử trùng sẽ bị bỏ qua một cách im lặng)*

**Độ khó (Difficulty):** Cơ bản (Beginner)

**Lệnh (Commands):** SADD

**Độ phức tạp (Complexity):**
- SADD: O(1)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> SADD bikes:racing:france bike:1
(integer) 1
> SADD bikes:racing:france bike:1
(integer) 0
> SADD bikes:racing:france bike:2 bike:3
(integer) 2
> SADD bikes:racing:usa bike:1 bike:4
(integer) 2
```

##### C#

```csharp
        long res1 = db.SetAdd("bikes:racing:france", ["bike:1"]);
        Console.WriteLine(res1);    // >>> 1

        long res2 = db.SetAdd("bikes:racing:france", ["bike:1"]);
        Console.WriteLine(res2);    // >>> 0

        long res3 = db.SetAdd("bikes:racing:france", ["bike:2", "bike:3"]);
        Console.WriteLine(res3);    // >>> 2

        long res4 = db.SetAdd("bikes:racing:usa", ["bike:1", "bike:4"]);
        Console.WriteLine(res4);    // >>> 2
```

##### Go

```go
	res1, err := rdb.SAdd(ctx, "bikes:racing:france", "bike:1").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res1) // >>> 1

	res2, err := rdb.SAdd(ctx, "bikes:racing:france", "bike:1").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res2) // >>> 0

	res3, err := rdb.SAdd(ctx, "bikes:racing:france", "bike:2", "bike:3").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res3) // >>> 2

	res4, err := rdb.SAdd(ctx, "bikes:racing:usa", "bike:1", "bike:4").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res4) // >>> 2
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> sAdd = asyncCommands.sadd("bikes:racing:france", "bike:1").thenCompose(res1 -> {
                System.out.println(res1); // >>> 1
                return asyncCommands.sadd("bikes:racing:france", "bike:1");
            }).thenCompose(res2 -> {
                System.out.println(res2); // >>> 0
                return asyncCommands.sadd("bikes:racing:france", "bike:2", "bike:3");
            }).thenCompose(res3 -> {
                System.out.println(res3); // >>> 2
                return asyncCommands.sadd("bikes:racing:usa", "bike:1", "bike:4");
            }).thenAccept(res4 -> {
                System.out.println(res4); // >>> 2
            }).toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Void> sAdd = reactiveCommands.sadd("bikes:racing:france", "bike:1").doOnNext(result -> {
                System.out.println(result); // >>> 1
            }).flatMap(v -> reactiveCommands.sadd("bikes:racing:france", "bike:1")).doOnNext(result -> {
                System.out.println(result); // >>> 0
            }).flatMap(v -> reactiveCommands.sadd("bikes:racing:france", "bike:2", "bike:3")).doOnNext(result -> {
                System.out.println(result); // >>> 2
            }).flatMap(v -> reactiveCommands.sadd("bikes:racing:usa", "bike:1", "bike:4")).doOnNext(result -> {
                System.out.println(result); // >>> 2
            }).then();
```

##### Java (Synchronous - Jedis)

```java
        long res1 = jedis.sadd("bikes:racing:france", "bike:1");
        System.out.println(res1);  // >>> 1

        long res2 = jedis.sadd("bikes:racing:france", "bike:1");
        System.out.println(res2);  // >>> 0

        long res3 = jedis.sadd("bikes:racing:france", "bike:2", "bike:3");
        System.out.println(res3);  // >>> 2

        long res4 = jedis.sadd("bikes:racing:usa", "bike:1", "bike:4");
        System.out.println(res4);  // >>> 2
```

##### JavaScript (Node.js)

```javascript
const res1 = await client.sAdd('bikes:racing:france', 'bike:1')
console.log(res1)  // >>> 1

const res2 = await client.sAdd('bikes:racing:france', 'bike:1')
console.log(res2)  // >>> 0
const res3 = await client.sAdd('bikes:racing:france', ['bike:2', 'bike:3'])
console.log(res3)  // >>> 2
const res4 = await client.sAdd('bikes:racing:usa', ['bike:1', 'bike:4'])
console.log(res4)  // >>> 2
```

##### PHP

```php
        $res1 = $r->sadd('bikes:racing:france', ['bike:1']);
        echo $res1 . PHP_EOL;
        // >>> 1

        $res2 = $r->sadd('bikes:racing:france', ['bike:1']);
        echo $res2 . PHP_EOL;
        // >>> 0

        $res3 = $r->sadd('bikes:racing:france', ['bike:2', 'bike:3']);
        echo $res3 . PHP_EOL;
        // >>> 2

        $res4 = $r->sadd('bikes:racing:usa', ['bike:1', 'bike:4']);
        echo $res4 . PHP_EOL;
        // >>> 2
```

##### Python

```python
res1 = r.sadd("bikes:racing:france", "bike:1")
print(res1)  # >>> 1

res2 = r.sadd("bikes:racing:france", "bike:1")
print(res2)  # >>> 0

res3 = r.sadd("bikes:racing:france", "bike:2", "bike:3")
print(res3)  # >>> 2

res4 = r.sadd("bikes:racing:usa", "bike:1", "bike:4")
print(res4)  # >>> 2
```

##### Ruby

```ruby
res1 = r.sadd('bikes:racing:france', ['bike:1'])
puts res1 # >>> 1

res2 = r.sadd('bikes:racing:france', ['bike:1'])
puts res2 # >>> 0

res3 = r.sadd('bikes:racing:france', ['bike:2', 'bike:3'])
puts res3 # >>> 2

res4 = r.sadd('bikes:racing:usa', ['bike:1', 'bike:4'])
puts res4 # >>> 2
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.sadd("bikes:racing:france", "bike:1").await {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }

        if let Ok(res) = r.sadd("bikes:racing:france", "bike:1").await {
            let res: usize = res;
            println!("{res}"); // >>> 0
        }

        if let Ok(res) = r.sadd("bikes:racing:france", &["bike:2", "bike:3"]).await {
            let res: usize = res;
            println!("{res}"); // >>> 2
        }

        if let Ok(res) = r.sadd("bikes:racing:usa", &["bike:1", "bike:4"]).await {
            let res: usize = res;
            println!("{res}"); // >>> 2
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.sadd("bikes:racing:france", "bike:1") {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }

        if let Ok(res) = r.sadd("bikes:racing:france", "bike:1") {
            let res: usize = res;
            println!("{res}"); // >>> 0
        }

        if let Ok(res) = r.sadd("bikes:racing:france", &["bike:2", "bike:3"]) {
            let res: usize = res;
            println!("{res}"); // >>> 2
        }

        if let Ok(res) = r.sadd("bikes:racing:usa", &["bike:1", "bike:4"]) {
            let res: usize = res;
            println!("{res}"); // >>> 2
        }
```



* Kiểm tra xem bike:1 hoặc bike:2 có đang đua ở Mỹ không.
*Nền tảng: Kiểm tra thành viên của set bằng SISMEMBER khi bạn cần tra cứu O(1) (nhanh hơn nhiều so với kiểm tra trong một list)*

**Độ khó (Difficulty):** Cơ bản (Beginner)

**Dựa trên (Builds upon):** sadd

**Lệnh (Commands):** SISMEMBER

**Độ phức tạp (Complexity):**
- SISMEMBER: O(1)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> SISMEMBER bikes:racing:usa bike:1
(integer) 1
> SISMEMBER bikes:racing:usa bike:2
(integer) 0
```

##### C#

```csharp
        bool res5 = db.SetContains("bikes:racing:france", "bike:1");
        Console.WriteLine(res5);    // >>> True

        bool res6 = db.SetContains("bikes:racing:usa", "bike:2");
        Console.WriteLine(res6);    // >>> False
```

##### Go

```go
	res5, err := rdb.SIsMember(ctx, "bikes:racing:usa", "bike:1").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res5) // >>> true

	res6, err := rdb.SIsMember(ctx, "bikes:racing:usa", "bike:2").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res6) // >>> false
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> sIsMember = asyncCommands.sismember("bikes:racing:usa", "bike:1").thenCompose(res5 -> {
                System.out.println(res5); // >>> true
                return asyncCommands.sismember("bikes:racing:usa", "bike:2");
            }).thenAccept(res6 -> {
                System.out.println(res6); // >>> false
            }).toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Boolean> sIsMember1 = reactiveCommands.sismember("bikes:racing:usa", "bike:1").doOnNext(result -> {
                System.out.println(result); // >>> true
            });

            Mono<Boolean> sIsMember2 = reactiveCommands.sismember("bikes:racing:usa", "bike:2").doOnNext(result -> {
                System.out.println(result); // >>> false
            });
```

##### Java (Synchronous - Jedis)

```java
        jedis.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3");
        jedis.sadd("bikes:racing:usa", "bike:1", "bike:4");

        boolean res5 = jedis.sismember("bikes:racing:usa", "bike:1");
        System.out.println(res5);  // >>> true

        boolean res6 = jedis.sismember("bikes:racing:usa", "bike:2");
        System.out.println(res6);  // >>> false
```

##### JavaScript (Node.js)

```javascript
await client.del('bikes:racing:france')
await client.del('bikes:racing:usa')
await client.sAdd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3'])
await client.sAdd('bikes:racing:usa', ['bike:1', 'bike:4'])
const res5 = await client.sIsMember('bikes:racing:usa', 'bike:1')
console.log(res5)  // >>> 1

const res6 = await client.sIsMember('bikes:racing:usa', 'bike:2')
console.log(res6)  // >>> 0
```

##### PHP

```php
        $res5 = $r->sismember('bikes:racing:usa', 'bike:1');
        echo $res5 . PHP_EOL;
        // >>> 1

        $res6 = $r->sismember('bikes:racing:usa', 'bike:2');
        echo $res6 . PHP_EOL;
        // >>> 0
```

##### Python

```python
r.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3")
r.sadd("bikes:racing:usa", "bike:1", "bike:4")
res5 = r.sismember("bikes:racing:usa", "bike:1")
print(res5)  # >>> 1

res6 = r.sismember("bikes:racing:usa", "bike:2")
print(res6)  # >>> 0
```

##### Ruby

```ruby
r.del('bikes:racing:france', 'bikes:racing:usa')
r.sadd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3'])
r.sadd('bikes:racing:usa', ['bike:1', 'bike:4'])
res5 = r.sismember('bikes:racing:usa', 'bike:1')
puts res5 # >>> true

res6 = r.sismember('bikes:racing:usa', 'bike:2')
puts res6 # >>> false
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.sismember("bikes:racing:usa", "bike:1").await {
            let res: bool = res;
            println!("{}", i32::from(res)); // >>> 1
        }

        if let Ok(res) = r.sismember("bikes:racing:usa", "bike:2").await {
            let res: bool = res;
            println!("{}", i32::from(res)); // >>> 0
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.sismember("bikes:racing:usa", "bike:1") {
            let res: bool = res;
            println!("{}", i32::from(res)); // >>> 1
        }

        if let Ok(res) = r.sismember("bikes:racing:usa", "bike:2") {
            let res: bool = res;
            println!("{}", i32::from(res)); // >>> 0
        }
```



* Những chiếc xe nào đang thi đấu ở cả hai giải?
*Giao của set: Tìm các member chung giữa nhiều set bằng SINTER khi bạn cần xác định các phần tử dùng chung (ví dụ: user thuộc nhiều nhóm)*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Dựa trên (Builds upon):** sadd

**Lệnh (Commands):** SINTER

**Độ phức tạp (Complexity):**
- SINTER: O(N*M)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> SINTER bikes:racing:france bikes:racing:usa
1) "bike:1"
```

##### C#

```csharp
        long res7 = db.SetAdd("{bikes:racing}:france", ["bike:1", "bike:2", "bike:3"]);
        long res8 = db.SetAdd("{bikes:racing}:usa", ["bike:1", "bike:4"]);

        RedisValue[] res9 = db.SetCombine(SetOperation.Intersect, ["{bikes:racing}:france", "{bikes:racing}:usa"]);
        Console.WriteLine(string.Join(", ", res9)); // >>> bike:1
```

##### Go

```go
	res7, err := rdb.SInter(ctx, "bikes:racing:france", "bikes:racing:usa").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res7) // >>> [bike:1]
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> sInter = asyncCommands.sinter("bikes:racing:france", "bikes:racing:usa")
                    .thenAccept(res7 -> {
                        System.out.println(res7); // >>> [bike:1]
                    }).toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            Mono<List<String>> sInter = reactiveCommands.sinter("bikes:racing:france", "bikes:racing:usa").collectList()
                    .doOnNext(result -> {
                        System.out.println(result); // >>> [bike:1]
                    });
```

##### Java (Synchronous - Jedis)

```java
        jedis.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3");
        jedis.sadd("bikes:racing:usa", "bike:1", "bike:4");

        Set<String> res7 = jedis.sinter("bikes:racing:france", "bikes:racing:usa");
        System.out.println(res7);  // >>> [bike:1]
```

##### JavaScript (Node.js)

```javascript
await client.del('bikes:racing:france')
await client.del('bikes:racing:usa')
await client.sAdd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3'])
await client.sAdd('bikes:racing:usa', ['bike:1', 'bike:4'])
const res7 = await client.sInter(['bikes:racing:france', 'bikes:racing:usa'])
console.log(res7)  // >>> ['bike:1']
```

##### PHP

```php
        $res7 = $r->sinter(['bikes:racing:france', 'bikes:racing:usa']);
        echo json_encode($res7) . PHP_EOL;
        // >>> ["bike:1"]
```

##### Python

```python
r.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3")
r.sadd("bikes:racing:usa", "bike:1", "bike:4")
res7 = r.sinter("bikes:racing:france", "bikes:racing:usa")
print(res7)  # >>> {'bike:1'}
```

##### Ruby

```ruby
r.del('bikes:racing:france', 'bikes:racing:usa')
r.sadd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3'])
r.sadd('bikes:racing:usa', ['bike:1', 'bike:4'])
res7 = r.sinter('bikes:racing:france', 'bikes:racing:usa')
puts res7.inspect # >>> ["bike:1"]
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.sinter(&["bikes:racing:france", "bikes:racing:usa"]).await {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> ["bike:1"]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.sinter(&["bikes:racing:france", "bikes:racing:usa"]) {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> ["bike:1"]
        }
```



* Có bao nhiêu chiếc xe đang đua ở Pháp?
*Nền tảng: Lấy cardinality (số phần tử) của một set bằng SCARD khi bạn cần đếm các phần tử duy nhất một cách hiệu quả*

**Độ khó (Difficulty):** Cơ bản (Beginner)

**Dựa trên (Builds upon):** sadd

**Lệnh (Commands):** SCARD

**Độ phức tạp (Complexity):**
- SCARD: O(1)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> SCARD bikes:racing:france
(integer) 3
```

##### C#

```csharp
        long res10 = db.SetAdd("bikes:racing:france", ["bike:1", "bike:2", "bike:3"]);
        long res11 = db.SetLength("bikes:racing:france");
        Console.WriteLine(res11);   // >>> 3
```

##### Go

```go
	res8, err := rdb.SCard(ctx, "bikes:racing:france").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res8) // >>> 3
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> sCard = asyncCommands.scard("bikes:racing:france").thenAccept(res8 -> {
                System.out.println(res8); // >>> 3
            }).toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Long> sCard = reactiveCommands.scard("bikes:racing:france").doOnNext(result -> {
                System.out.println(result); // >>> 3
            });
```

##### Java (Synchronous - Jedis)

```java
        jedis.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3");

        long res8 = jedis.scard("bikes:racing:france");
        System.out.println(res8);  // >>> 3
```

##### JavaScript (Node.js)

```javascript
await client.del('bikes:racing:france')
await client.sAdd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3'])
const res8 = await client.sCard('bikes:racing:france')
console.log(res8)  // >>> 3
```

##### PHP

```php
        $res8 = $r->scard('bikes:racing:france');
        echo $res8 . PHP_EOL;
        // >>> 3
```

##### Python

```python
r.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3")
res8 = r.scard("bikes:racing:france")
print(res8)  # >>> 3
```

##### Ruby

```ruby
r.del('bikes:racing:france')
r.sadd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3'])
res8 = r.scard('bikes:racing:france')
puts res8 # >>> 3
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.scard("bikes:racing:france").await {
            let res: usize = res;
            println!("{res}"); // >>> 3
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.scard("bikes:racing:france") {
            let res: usize = res;
            println!("{res}"); // >>> 3
        }
```



## Hướng dẫn (Tutorial)

Lệnh [`SADD`](https://redis.io/docs/latest/commands/sadd) thêm phần tử mới vào một set. Cũng có thể thực hiện nhiều thao tác khác trên set như kiểm tra một phần tử đã tồn tại chưa, tính giao, hợp hoặc hiệu giữa nhiều set, v.v.

*Nền tảng: Lấy tất cả member của một set bằng SMEMBERS khi bạn cần toàn bộ set (lưu ý: thứ tự không được đảm bảo)*

**Độ khó (Difficulty):** Cơ bản (Beginner)

**Dựa trên (Builds upon):** sadd

**Lệnh (Commands):** DEL, SADD, SMEMBERS

**Độ phức tạp (Complexity):**
- DEL: O(N)
- SADD: O(1)
- SMEMBERS: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> DEL bikes:racing:france
(integer) 1
> SADD bikes:racing:france bike:1 bike:2 bike:3
(integer) 3
> SMEMBERS bikes:racing:france
1) "bike:3"
2) "bike:1"
3) "bike:2"
```

##### C#

```csharp
        db.KeyDelete("bikes:racing:france");

        long res12 = db.SetAdd("bikes:racing:france", ["bike:1", "bike:2", "bike:3"]);
        RedisValue[] res13 = db.SetMembers("bikes:racing:france");
        Console.WriteLine(string.Join(", ", res13));    // >>> bike:3, bike:2, bike:1
```

##### Go

```go
	rdb.Del(ctx, "bikes:racing:france")

	res9, err := rdb.SAdd(ctx, "bikes:racing:france", "bike:1", "bike:2", "bike:3").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res9) // >>> 3

	res10, err := rdb.SMembers(ctx, "bikes:racing:france").Result()

	if err != nil {
		panic(err)
	}

	// Sort the strings in the slice to make sure the output is lexicographical
	sort.Strings(res10)

	fmt.Println(res10) // >>> [bike:1 bike:2 bike:3]
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> sAddSMembers = asyncCommands.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3")
                    .thenCompose(res9 -> {
                        System.out.println(res9); // >>> 3
                        return asyncCommands.smembers("bikes:racing:france");
                    }).thenAccept(res10 -> {
                        System.out.println(res10); // >>> [bike:1, bike:2, bike:3]
                    }).toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Void> sAddSMembers = reactiveCommands.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3")
                    .doOnNext(result -> {
                        System.out.println(result); // >>> 3
                    }).flatMap(v -> reactiveCommands.smembers("bikes:racing:france").collectList()).doOnNext(result -> {
                        System.out.println(result); // >>> [bike:1, bike:2, bike:3]
                    }).then();
```

##### Java (Synchronous - Jedis)

```java
        jedis.del("bikes:racing:france");

        long res9 = jedis.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3");
        System.out.println(res9);  // >>> 3

        Set<String> res10 = jedis.smembers("bikes:racing:france");
        System.out.println(res10);  // >>> [bike:1, bike:2, bike:3]
```

##### JavaScript (Node.js)

```javascript
await client.del('bikes:racing:france')

const res9 = await client.sAdd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3'])
console.log(res9)  // >>> 3

const res10 = await client.sMembers('bikes:racing:france')
console.log(res10)  // >>> ['bike:1', 'bike:2', 'bike:3']
```

##### PHP

```php
        $r->del('bikes:racing:france');

        $res9 = $r->sadd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3']);
        echo $res9 . PHP_EOL;
        // >>> 3

        $res10 = $r->smembers('bikes:racing:france');
        sort($res10);
        echo json_encode($res10) . PHP_EOL;
        // >>> ["bike:1","bike:2","bike:3"]
```

##### Python

```python
r.delete("bikes:racing:france")

res9 = r.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3")
print(res9)  # >>> 3

res10 = r.smembers("bikes:racing:france")
print(res10)  # >>> {'bike:1', 'bike:2', 'bike:3'}
```

##### Ruby

```ruby
r.del('bikes:racing:france')

res9 = r.sadd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3'])
puts res9 # >>> 3

res10 = r.smembers('bikes:racing:france')
puts res10.sort.inspect # >>> ["bike:1", "bike:2", "bike:3"]
```

##### Rust (Asynchronous)

```rust
        let _: usize = r.del("bikes:racing:france").await.unwrap_or(0);

        if let Ok(res) = r.sadd("bikes:racing:france", &["bike:1", "bike:2", "bike:3"]).await {
            let res: usize = res;
            println!("{res}"); // >>> 3
        }

        if let Ok(res) = r.smembers("bikes:racing:france").await {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> ["bike:1", "bike:2", "bike:3"]
        }
```

##### Rust (Synchronous)

```rust
        let _: usize = r.del("bikes:racing:france").unwrap_or(0);

        if let Ok(res) = r.sadd("bikes:racing:france", &["bike:1", "bike:2", "bike:3"]) {
            let res: usize = res;
            println!("{res}"); // >>> 3
        }

        if let Ok(res) = r.smembers("bikes:racing:france") {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> ["bike:1", "bike:2", "bike:3"]
        }
```



Ở đây tôi đã thêm ba phần tử vào set và bảo Redis trả về tất cả các phần tử. Set không đảm bảo thứ tự. Redis có thể tự do trả về các phần tử theo bất kỳ thứ tự nào ở mỗi lần gọi.

Redis có các lệnh để kiểm tra thành viên của set. Các lệnh này có thể dùng cho một phần tử cũng như nhiều phần tử:

*Kiểm tra thành viên theo lô: Kiểm tra nhiều phần tử cùng lúc bằng SMISMEMBER khi bạn cần giảm số lượt round trip tới server*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Dựa trên (Builds upon):** sismember

**Lệnh (Commands):** DEL, SADD, SISMEMBER, SMISMEMBER

**Độ phức tạp (Complexity):**
- DEL: O(N)
- SADD: O(1)
- SISMEMBER: O(1)
- SMISMEMBER: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
# Recreate the France racing set so this example runs on its own.
> DEL bikes:racing:france
(integer) 1
> SADD bikes:racing:france bike:1 bike:2 bike:3
(integer) 3
> SISMEMBER bikes:racing:france bike:1
(integer) 1
> SMISMEMBER bikes:racing:france bike:2 bike:3 bike:4
1) (integer) 1
2) (integer) 1
3) (integer) 0
```

##### C#

```csharp
        // Recreate the set so this example runs on its own.
        db.KeyDelete("bikes:racing:france");
        db.SetAdd("bikes:racing:france", ["bike:1", "bike:2", "bike:3"]);

        bool res14 = db.SetContains("bikes:racing:france", "bike:1");
        Console.WriteLine(res14);   // >>> true

        bool[] res15 = db.SetContains("bikes:racing:france", ["bike:2", "bike:3", "bike:4"]);
        Console.WriteLine(string.Join(", ", res15));    // >>> True, True, False
```

##### Go

```go
	res11, err := rdb.SIsMember(ctx, "bikes:racing:france", "bike:1").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res11) // >>> true

	res12, err := rdb.SMIsMember(ctx, "bikes:racing:france", "bike:2", "bike:3", "bike:4").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res12) // >>> [true true false]
```

##### Java (Asynchronous - Lettuce)

```java
            // Recreate the set so this example runs on its own. The chain is
            // ordered, so the DEL + SADD complete before the reads below.
            CompletableFuture<Void> sMIsMember = asyncCommands.del("bikes:racing:france")
                    .thenCompose(d -> asyncCommands.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3"))
                    .thenCompose(a -> asyncCommands.sismember("bikes:racing:france", "bike:1")).thenCompose(res11 -> {
                        System.out.println(res11); // >>> true
                        return asyncCommands.smismember("bikes:racing:france", "bike:2", "bike:3", "bike:4");
                    }).thenAccept(res12 -> {
                        System.out.println(res12); // >>> [true, true, false]
                    }).toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            // Recreate the set so this example runs on its own. Block it
            // sequentially: a DEL inside the shared Mono.when() below would
            // race the sibling reads on the same key.
            reactiveCommands.del("bikes:racing:france")
                    .then(reactiveCommands.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3"))
                    .block();

            Mono<Boolean> sIsMember3 = reactiveCommands.sismember("bikes:racing:france", "bike:1").doOnNext(result -> {
                System.out.println(result); // >>> true
            });

            Mono<List<Boolean>> sMIsMember = reactiveCommands.smismember("bikes:racing:france", "bike:2", "bike:3", "bike:4")
                    .collectList().doOnNext(result -> {
                        System.out.println(result); // >>> [true, true, false]
                    });
```

##### Java (Synchronous - Jedis)

```java
        // Recreate the set so this example runs on its own.
        jedis.del("bikes:racing:france");
        jedis.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3");

        boolean res11 = jedis.sismember("bikes:racing:france", "bike:1");
        System.out.println(res11);  // >>> true

        List<Boolean> res12 = jedis.smismember("bikes:racing:france", "bike:2", "bike:3", "bike:4");
        System.out.println(res12);  // >>> [true,true,false]
```

##### JavaScript (Node.js)

```javascript
// Recreate the set so this example runs on its own.
await client.del('bikes:racing:france')
await client.sAdd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3'])

const res11 = await client.sIsMember('bikes:racing:france', 'bike:1')
console.log(res11)  // >>> 1

const res12 = await client.smIsMember('bikes:racing:france', ['bike:2', 'bike:3', 'bike:4'])
console.log(res12)  // >>> [1, 1, 0]
```

##### PHP

```php
        // Recreate the set so this example runs on its own.
        $r->del('bikes:racing:france');
        $r->sadd('bikes:racing:france', 'bike:1', 'bike:2', 'bike:3');

        $res11 = $r->sismember('bikes:racing:france', 'bike:1');
        echo $res11 . PHP_EOL;
        // >>> 1

        $res12 = $r->smismember('bikes:racing:france', 'bike:2', 'bike:3', 'bike:4');
        echo json_encode($res12) . PHP_EOL;
        // >>> [1,1,0]
```

##### Python

```python
# Recreate the set so this example runs on its own.
r.delete("bikes:racing:france")
r.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3")

res11 = r.sismember("bikes:racing:france", "bike:1")
print(res11)  # >>> 1

res12 = r.smismember("bikes:racing:france", "bike:2", "bike:3", "bike:4")
print(res12)  # >>> [1, 1, 0]
```

##### Ruby

```ruby
# Recreate the set so this example runs on its own.
r.del('bikes:racing:france')
r.sadd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3'])

res11 = r.sismember('bikes:racing:france', 'bike:1')
puts res11 # >>> true

res12 = r.smismember('bikes:racing:france', 'bike:2', 'bike:3', 'bike:4')
puts res12.inspect # >>> [true, true, false]
```

##### Rust (Asynchronous)

```rust
        // Recreate the set so this example runs on its own.
        let _: usize = r.del("bikes:racing:france").await.unwrap_or(0);
        let _: usize = r
            .sadd("bikes:racing:france", &["bike:1", "bike:2", "bike:3"])
            .await
            .unwrap_or(0);

        if let Ok(res) = r.sismember("bikes:racing:france", "bike:1").await {
            let res: bool = res;
            println!("{}", i32::from(res)); // >>> 1
        }

        if let Ok(res) = r
            .smismember("bikes:racing:france", &["bike:2", "bike:3", "bike:4"])
            .await
        {
            let res: Vec<bool> = res;
            let res: Vec<i32> = res.into_iter().map(i32::from).collect();
            println!("{res:?}"); // >>> [1, 1, 0]
        }
```

##### Rust (Synchronous)

```rust
        // Recreate the set so this example runs on its own.
        let _: usize = r.del("bikes:racing:france").unwrap_or(0);
        let _: usize = r
            .sadd("bikes:racing:france", &["bike:1", "bike:2", "bike:3"])
            .unwrap_or(0);

        if let Ok(res) = r.sismember("bikes:racing:france", "bike:1") {
            let res: bool = res;
            println!("{}", i32::from(res)); // >>> 1
        }

        if let Ok(res) = r.smismember("bikes:racing:france", &["bike:2", "bike:3", "bike:4"]) {
            let res: Vec<bool> = res;
            let res: Vec<i32> = res.into_iter().map(i32::from).collect();
            println!("{res:?}"); // >>> [1, 1, 0]
        }
```



Ta cũng có thể tìm hiệu giữa hai set. Ví dụ, ta có thể muốn biết những chiếc xe nào đang đua ở Pháp nhưng không đua ở Mỹ:

*Hiệu của set: Tìm các member có trong một set nhưng không có trong các set khác bằng SDIFF khi bạn cần loại trừ phần tử (cảnh báo: thứ tự đối số có ý nghĩa)*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Dựa trên (Builds upon):** sadd

**Lệnh (Commands):** DEL, SADD, SDIFF

**Độ phức tạp (Complexity):**
- DEL: O(N)
- SADD: O(1)
- SDIFF: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> DEL bikes:racing:usa
(integer) 1
> SADD bikes:racing:usa bike:1 bike:4
(integer) 2
> SDIFF bikes:racing:france bikes:racing:usa
1) "bike:3"
2) "bike:2"
```

##### C#

```csharp
        long res16 = db.SetAdd("{bikes:racing}:france", ["bike:1", "bike:2", "bike:3"]);
        long res17 = db.SetAdd("{bikes:racing}:usa", ["bike:1", "bike:4"]);
        RedisValue[] res18 = db.SetCombine(SetOperation.Difference, ["{bikes:racing}:france", "{bikes:racing}:usa"]);
        Console.WriteLine(string.Join(", ", res18));    // >>> bike:2, bike:3
```

##### Go

```go
	_, err := rdb.SAdd(ctx, "bikes:racing:france", "bike:1", "bike:2", "bike:3").Result()

	if err != nil {
		panic(err)
	}

	_, err = rdb.SAdd(ctx, "bikes:racing:usa", "bike:1", "bike:4").Result()

	res13, err := rdb.SDiff(ctx, "bikes:racing:france", "bikes:racing:usa").Result()

	if err != nil {
		panic(err)
	}

	// Sort the strings in the slice to make sure the output is lexicographical
	sort.Strings(res13)

	fmt.Println(res13) // >>> [bike:2 bike:3]
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> sDiff = asyncCommands.sdiff("bikes:racing:france", "bikes:racing:usa")
                    .thenAccept(res13 -> {
                        System.out.println(res13); // >>> [bike:2, bike:3]
                    }).toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            Mono<List<String>> sDiff = reactiveCommands.sdiff("bikes:racing:france", "bikes:racing:usa").collectList()
                    .doOnNext(result -> {
                        System.out.println(result); // >>> [bike:2, bike:3]
                    });
```

##### Java (Synchronous - Jedis)

```java
        jedis.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3");
        jedis.sadd("bikes:racing:usa", "bike:1", "bike:4");

        Set<String> res13 = jedis.sdiff("bikes:racing:france", "bikes:racing:usa");
        System.out.println(res13);  // >>> [bike:2, bike:3]

```

##### JavaScript (Node.js)

```javascript
await client.del('bikes:racing:france')
await client.del('bikes:racing:usa')

await client.sAdd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3'])
await client.sAdd('bikes:racing:usa', ['bike:1', 'bike:4'])
const res13 = await client.sDiff(['bikes:racing:france', 'bikes:racing:usa'])
console.log(res13)  // >>> [ 'bike:2', 'bike:3' ]
```

##### PHP

```php
        $r->sadd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3']);
        $r->sadd('bikes:racing:usa', ['bike:1', 'bike:4']);

        $res13 = $r->sdiff(['bikes:racing:france', 'bikes:racing:usa']);
        sort($res13);
        echo json_encode($res13) . PHP_EOL;
        // >>> ["bike:2","bike:3"]
```

##### Python

```python
r.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3")
r.sadd("bikes:racing:usa", "bike:1", "bike:4")

res13 = r.sdiff("bikes:racing:france", "bikes:racing:usa")
print(res13)  # >>> {'bike:2', 'bike:3'}
```

##### Ruby

```ruby
r.sadd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3'])
r.sadd('bikes:racing:usa', ['bike:1', 'bike:4'])

res13 = r.sdiff('bikes:racing:france', 'bikes:racing:usa')
puts res13.sort.inspect # >>> ["bike:2", "bike:3"]
```

##### Rust (Asynchronous)

```rust
        let _: usize = r.del("bikes:racing:france").await.unwrap_or(0);
        let _: usize = r.del("bikes:racing:usa").await.unwrap_or(0);
        let _: usize = r
            .sadd("bikes:racing:france", &["bike:1", "bike:2", "bike:3"])
            .await
            .unwrap_or(0);
        let _: usize = r
            .sadd("bikes:racing:usa", &["bike:1", "bike:4"])
            .await
            .unwrap_or(0);

        if let Ok(res) = r.sdiff(&["bikes:racing:france", "bikes:racing:usa"]).await {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> ["bike:2", "bike:3"]
        }
```

##### Rust (Synchronous)

```rust
        let _: usize = r.del("bikes:racing:france").unwrap_or(0);
        let _: usize = r.del("bikes:racing:usa").unwrap_or(0);
        let _: usize = r.sadd("bikes:racing:france", &["bike:1", "bike:2", "bike:3"]).unwrap_or(0);
        let _: usize = r.sadd("bikes:racing:usa", &["bike:1", "bike:4"]).unwrap_or(0);

        if let Ok(res) = r.sdiff(&["bikes:racing:france", "bikes:racing:usa"]) {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> ["bike:2", "bike:3"]
        }
```



Có những thao tác không tầm thường khác nhưng vẫn dễ hiện thực khi dùng đúng lệnh Redis. Ví dụ, ta có thể muốn một danh sách mọi chiếc xe đang đua ở Pháp, Mỹ và một số giải khác. Ta có thể làm điều này bằng lệnh [`SINTER`](https://redis.io/docs/latest/commands/sinter), lệnh thực hiện phép giao giữa các set khác nhau. Ngoài phép giao, bạn cũng có thể thực hiện phép hợp, phép hiệu, và nhiều hơn nữa. Ví dụ, nếu thêm một giải đua thứ ba, ta có thể thấy một số lệnh này hoạt động:

*Pattern nâng cao: Kết hợp SINTER, SUNION và SDIFF để phân tích các quan hệ phức tạp khi bạn cần tính trước các phép toán tập hợp trên nhiều tập dữ liệu*

**Độ khó (Difficulty):** Nâng cao (Advanced)

**Dựa trên (Builds upon):** sinter, sdiff

**Lệnh (Commands):** DEL, SADD, SINTER, SUNION, SDIFF

**Độ phức tạp (Complexity):**
- DEL: O(N)
- SADD: O(1)
- SINTER: O(N*M)
- SUNION: O(N)
- SDIFF: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> DEL bikes:racing:france bikes:racing:usa bikes:racing:italy
(integer) 2
> SADD bikes:racing:france bike:1 bike:2 bike:3
(integer) 3
> SADD bikes:racing:usa bike:1 bike:4
(integer) 2
> SADD bikes:racing:italy bike:1 bike:2 bike:3 bike:4
(integer) 4
> SINTER bikes:racing:france bikes:racing:usa bikes:racing:italy
1) "bike:1"
> SUNION bikes:racing:france bikes:racing:usa bikes:racing:italy
1) "bike:2"
2) "bike:1"
3) "bike:4"
4) "bike:3"
> SDIFF bikes:racing:france bikes:racing:usa bikes:racing:italy
(empty array)
> SDIFF bikes:racing:france bikes:racing:usa
1) "bike:3"
2) "bike:2"
> SDIFF bikes:racing:usa bikes:racing:france
1) "bike:4"
```

##### C#

```csharp
        db.KeyDelete("{bikes:racing}:france");
        db.KeyDelete("{bikes:racing}:usa");
        db.KeyDelete("{bikes:racing}:italy");

        long res19 = db.SetAdd("{bikes:racing}:france", ["bike:1", "bike:2", "bike:3"]);
        long res20 = db.SetAdd("{bikes:racing}:usa", ["bike:1", "bike:4"]);
        long res21 = db.SetAdd("{bikes:racing}:italy", ["bike:1", "bike:2", "bike:3", "bike:4"]);

        RedisValue[] res22 = db.SetCombine(SetOperation.Intersect, ["{bikes:racing}:france", "{bikes:racing}:usa", "{bikes:racing}:italy"
        ]);
        Console.WriteLine(string.Join(", ", res22));    // >>> bike:1

        RedisValue[] res23 = db.SetCombine(SetOperation.Union, ["{bikes:racing}:france", "{bikes:racing}:usa", "{bikes:racing}:italy"
        ]);
        Console.WriteLine(string.Join(", ", res23));    // >>> bike:1, bike:2, bike:3, bike:4

        RedisValue[] res24 = db.SetCombine(SetOperation.Difference, ["{bikes:racing}:france", "{bikes:racing}:usa", "{bikes:racing}:italy"
        ]);
        Console.WriteLine(string.Join(", ", res24));    // >>> <empty set>

        RedisValue[] res25 = db.SetCombine(SetOperation.Difference, ["{bikes:racing}:usa", "{bikes:racing}:france"]);
        Console.WriteLine(string.Join(", ", res25));    // >>> bike:4

        RedisValue[] res26 = db.SetCombine(SetOperation.Difference, ["{bikes:racing}:france", "{bikes:racing}:usa"]);
        Console.WriteLine(string.Join(", ", res26));    // >>> bike:2, bike:3
```

##### Go

```go
	rdb.Del(ctx, "bikes:racing:france")
	rdb.Del(ctx, "bikes:racing:usa")
	rdb.Del(ctx, "bikes:racing:italy")

	_, err := rdb.SAdd(ctx, "bikes:racing:france", "bike:1", "bike:2", "bike:3").Result()

	if err != nil {
		panic(err)
	}

	_, err = rdb.SAdd(ctx, "bikes:racing:usa", "bike:1", "bike:4").Result()

	if err != nil {
		panic(err)
	}

	_, err = rdb.SAdd(ctx, "bikes:racing:italy", "bike:1", "bike:2", "bike:3", "bike:4").Result()

	if err != nil {
		panic(err)
	}

	res14, err := rdb.SInter(ctx, "bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res14) // >>> [bike:1]

	res15, err := rdb.SUnion(ctx, "bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy").Result()

	if err != nil {
		panic(err)
	}

	// Sort the strings in the slice to make sure the output is lexicographical
	sort.Strings(res15)

	fmt.Println(res15) // >>> [bike:1 bike:2 bike:3 bike:4]

	res16, err := rdb.SDiff(ctx, "bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res16) // >>> []

	res17, err := rdb.SDiff(ctx, "bikes:racing:usa", "bikes:racing:france").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res17) // >>> [bike:4]

	res18, err := rdb.SDiff(ctx, "bikes:racing:france", "bikes:racing:usa").Result()

	if err != nil {
		panic(err)
	}

	// Sort the strings in the slice to make sure the output is lexicographical
	sort.Strings(res18)

	fmt.Println(res18) // >>> [bike:2 bike:3]
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> multisets = asyncCommands.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3")
                    .thenCompose(res14 -> {
                        System.out.println(res14); // >>> 0
                        return asyncCommands.sadd("bikes:racing:usa", "bike:1", "bike:4");
                    }).thenCompose(res15 -> {
                        System.out.println(res15); // >>> 0
                        return asyncCommands.sadd("bikes:racing:italy", "bike:1", "bike:2", "bike:3", "bike:4");
                    }).thenCompose(res16 -> {
                        System.out.println(res16); // >>> 4
                        return asyncCommands.sinter("bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy");
                    }).thenCompose(res17 -> {
                        System.out.println(res17); // >>> [bike:1]
                        return asyncCommands.sunion("bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy");
                    }).thenCompose(res18 -> {
                        System.out.println(res18); // >>> [bike:1, bike:2, bike:3, bike:4]
                        return asyncCommands.sdiff("bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy");
                    }).thenCompose(res19 -> {
                        System.out.println(res19); // >>> []
                        return asyncCommands.sdiff("bikes:racing:usa", "bikes:racing:france");
                    }).thenCompose(res20 -> {
                        System.out.println(res20); // >>> [bike:4]
                        return asyncCommands.sdiff("bikes:racing:france", "bikes:racing:usa");
                    }).thenAccept(res21 -> {
                        System.out.println(res21); // >>> [bike:2, bike:3]
                    }).toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Void> add3sets = reactiveCommands.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3")
                    .doOnNext(result -> {
                        System.out.println(result); // >>> 0
                    }).flatMap(v -> reactiveCommands.sadd("bikes:racing:usa", "bike:1", "bike:4")).doOnNext(result -> {
                        System.out.println(result); // >>> 0
                    }).flatMap(v -> reactiveCommands.sadd("bikes:racing:italy", "bike:1", "bike:2", "bike:3", "bike:4"))
                    .doOnNext(result -> {
                        System.out.println(result); // >>> 4,
                    }).then();
            add3sets.block();

            Mono<List<String>> multisets1 = reactiveCommands
                    .sinter("bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy").collectList().doOnNext(result -> {
                        System.out.println(result); // >>> [bike:1]
                    });

            Mono<List<String>> multisets2 = reactiveCommands
                    .sunion("bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy").collectList().doOnNext(result -> {
                        System.out.println(result); // >>> [bike:1, bike:2, bike:3, bike:4]
                    });

            Mono<List<String>> multisets3 = reactiveCommands
                    .sdiff("bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy").collectList().doOnNext(result -> {
                        System.out.println(result); // >>> []
                    });

            Mono<List<String>> multisets4 = reactiveCommands.sdiff("bikes:racing:usa", "bikes:racing:france").collectList()
                    .doOnNext(result -> {
                        System.out.println(result); // >>> [bike:4]
                    });

            Mono<List<String>> multisets5 = reactiveCommands.sdiff("bikes:racing:france", "bikes:racing:usa").collectList()
                    .doOnNext(result -> {
                        System.out.println(result); // >>> [bike:2, bike:3]
                    });
```

##### Java (Synchronous - Jedis)

```java
        jedis.del("bikes:racing:france");
        jedis.del("bikes:racing:usa");
        jedis.del("bikes:racing:italy");

        jedis.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3");
        jedis.sadd("bikes:racing:usa", "bike:1", "bike:4");
        jedis.sadd("bikes:racing:italy", "bike:1", "bike:2", "bike:3", "bike:4");

        Set<String> res14 = jedis.sinter("bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy");
        System.out.println(res14);  // >>> [bike:1]

        Set<String> res15 = jedis.sunion("bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy");
        System.out.println(res15);  // >>> [bike:1, bike:2, bike:3, bike:4]

        Set<String> res16 = jedis.sdiff("bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy");
        System.out.println(res16);  // >>> []

        Set<String> res17 = jedis.sdiff("bikes:racing:usa", "bikes:racing:france");
        System.out.println(res17);  // >>> [bike:4]

        Set<String> res18 = jedis.sdiff("bikes:racing:france", "bikes:racing:usa");
        System.out.println(res18);  // >>> [bike:2, bike:3]

```

##### JavaScript (Node.js)

```javascript
await client.del('bikes:racing:france')
await client.del('bikes:racing:usa')
await client.del('bikes:racing:italy')

await client.sAdd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3'])
await client.sAdd('bikes:racing:usa', ['bike:1', 'bike:4'])
await client.sAdd('bikes:racing:italy', ['bike:1', 'bike:2', 'bike:3', 'bike:4'])

const res14 = await client.sInter(
  ['bikes:racing:france', 'bikes:racing:usa', 'bikes:racing:italy']
)
console.log(res14)  // >>> ['bike:1']

const res15 = await client.sUnion(
  ['bikes:racing:france', 'bikes:racing:usa', 'bikes:racing:italy']
)
console.log(res15)  // >>> ['bike:1', 'bike:2', 'bike:3', 'bike:4']

const res16 = await client.sDiff(['bikes:racing:france', 'bikes:racing:usa', 'bikes:racing:italy'])
console.log(res16)  // >>> []

const res17 = await client.sDiff(['bikes:racing:usa', 'bikes:racing:france'])
console.log(res17)  // >>> ['bike:4']

const res18 = await client.sDiff(['bikes:racing:france', 'bikes:racing:usa'])
console.log(res18)  // >>> ['bike:2', 'bike:3']
```

##### PHP

```php
        $r->del('bikes:racing:france');
        $r->del('bikes:racing:usa');
        $r->del('bikes:racing:italy');
            
        $r->sadd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3']);
        $r->sadd('bikes:racing:usa', ['bike:1', 'bike:4']);
        $r->sadd('bikes:racing:italy', ['bike:1', 'bike:2', 'bike:3', 'bike:4']);

        $res14 = $r->sinter(['bikes:racing:france', 'bikes:racing:usa', 'bikes:racing:italy']);
        echo json_encode($res14) . PHP_EOL;
        // >>> ["bike:1"]

        $res15 = $r->sunion(['bikes:racing:france', 'bikes:racing:usa', 'bikes:racing:italy']);
        sort($res15);
        echo json_encode($res15) . PHP_EOL;
        // >>> ["bike:1","bike:2","bike:3","bike:4"]

        $res16 = $r->sdiff(['bikes:racing:france', 'bikes:racing:usa', 'bikes:racing:italy']);
        echo json_encode($res16) . PHP_EOL;
        // >>> []

        $res17 = $r->sdiff(['bikes:racing:usa', 'bikes:racing:france']);
        echo json_encode($res17) . PHP_EOL;
        // >>> ["bike:4"]

        $res18 = $r->sdiff(['bikes:racing:france', 'bikes:racing:usa']);
        sort($res18);
        echo json_encode($res18) . PHP_EOL;
        // >>> ["bike:2","bike:3"]
```

##### Python

```python
r.delete("bikes:racing:france")
r.delete("bikes:racing:usa")
r.delete("bikes:racing:italy")

r.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3")
r.sadd("bikes:racing:usa", "bike:1", "bike:4")
r.sadd("bikes:racing:italy", "bike:1", "bike:2", "bike:3", "bike:4")

res13 = r.sinter("bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy")
print(res13)  # >>> {'bike:1'}

res14 = r.sunion("bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy")
print(res14)  # >>> {'bike:1', 'bike:2', 'bike:3', 'bike:4'}

res15 = r.sdiff("bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy")
print(res15)  # >>> set()

res16 = r.sdiff("bikes:racing:usa", "bikes:racing:france")
print(res16)  # >>> {'bike:4'}

res17 = r.sdiff("bikes:racing:france", "bikes:racing:usa")
print(res17)  # >>> {'bike:2', 'bike:3'}
```

##### Ruby

```ruby
r.del('bikes:racing:france', 'bikes:racing:usa', 'bikes:racing:italy')

r.sadd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3'])
r.sadd('bikes:racing:usa', ['bike:1', 'bike:4'])
r.sadd('bikes:racing:italy', ['bike:1', 'bike:2', 'bike:3', 'bike:4'])

res14 = r.sinter('bikes:racing:france', 'bikes:racing:usa', 'bikes:racing:italy')
puts res14.inspect # >>> ["bike:1"]

res15 = r.sunion('bikes:racing:france', 'bikes:racing:usa', 'bikes:racing:italy')
puts res15.sort.inspect # >>> ["bike:1", "bike:2", "bike:3", "bike:4"]

res16 = r.sdiff('bikes:racing:france', 'bikes:racing:usa', 'bikes:racing:italy')
puts res16.inspect # >>> []

res17 = r.sdiff('bikes:racing:france', 'bikes:racing:usa')
puts res17.sort.inspect # >>> ["bike:2", "bike:3"]

res18 = r.sdiff('bikes:racing:usa', 'bikes:racing:france')
puts res18.inspect # >>> ["bike:4"]
```

##### Rust (Asynchronous)

```rust
        let _: usize = r
            .del(&["bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy"])
            .await
            .unwrap_or(0);
        let _: usize = r
            .sadd("bikes:racing:france", &["bike:1", "bike:2", "bike:3"])
            .await
            .unwrap_or(0);
        let _: usize = r
            .sadd("bikes:racing:usa", &["bike:1", "bike:4"])
            .await
            .unwrap_or(0);
        let _: usize = r
            .sadd("bikes:racing:italy", &["bike:1", "bike:2", "bike:3", "bike:4"])
            .await
            .unwrap_or(0);

        if let Ok(res) = r
            .sinter(&["bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy"])
            .await
        {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> ["bike:1"]
        }

        if let Ok(res) = r
            .sunion(&["bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy"])
            .await
        {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> ["bike:1", "bike:2", "bike:3", "bike:4"]
        }

        if let Ok(res) = r
            .sdiff(&["bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy"])
            .await
        {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> []
        }

        if let Ok(res) = r.sdiff(&["bikes:racing:france", "bikes:racing:usa"]).await {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> ["bike:2", "bike:3"]
        }

        if let Ok(res) = r.sdiff(&["bikes:racing:usa", "bikes:racing:france"]).await {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> ["bike:4"]
        }
```

##### Rust (Synchronous)

```rust
        let _: usize = r.del(&["bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy"]).unwrap_or(0);
        let _: usize = r.sadd("bikes:racing:france", &["bike:1", "bike:2", "bike:3"]).unwrap_or(0);
        let _: usize = r.sadd("bikes:racing:usa", &["bike:1", "bike:4"]).unwrap_or(0);
        let _: usize = r.sadd("bikes:racing:italy", &["bike:1", "bike:2", "bike:3", "bike:4"]).unwrap_or(0);

        if let Ok(res) =
            r.sinter(&["bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy"])
        {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> ["bike:1"]
        }

        if let Ok(res) =
            r.sunion(&["bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy"])
        {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> ["bike:1", "bike:2", "bike:3", "bike:4"]
        }

        if let Ok(res) =
            r.sdiff(&["bikes:racing:france", "bikes:racing:usa", "bikes:racing:italy"])
        {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> []
        }

        if let Ok(res) = r.sdiff(&["bikes:racing:france", "bikes:racing:usa"]) {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> ["bike:2", "bike:3"]
        }

        if let Ok(res) = r.sdiff(&["bikes:racing:usa", "bikes:racing:france"]) {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> ["bike:4"]
        }
```



Bạn sẽ để ý rằng lệnh [`SDIFF`](https://redis.io/docs/latest/commands/sdiff) trả về một mảng rỗng khi hiệu giữa tất cả các set là rỗng. Bạn cũng sẽ để ý rằng thứ tự các set truyền vào [`SDIFF`](https://redis.io/docs/latest/commands/sdiff) có ý nghĩa, vì phép hiệu không có tính giao hoán.

Khi muốn xoá phần tử khỏi một set, bạn có thể dùng lệnh [`SREM`](https://redis.io/docs/latest/commands/srem) để xoá một hoặc nhiều phần tử khỏi set, hoặc dùng lệnh [`SPOP`](https://redis.io/docs/latest/commands/spop) để xoá một phần tử ngẫu nhiên khỏi set. Bạn cũng có thể _trả về_ một phần tử ngẫu nhiên từ set mà không xoá nó bằng lệnh [`SRANDMEMBER`](https://redis.io/docs/latest/commands/srandmember):

*Các chiến lược xoá: Dùng SREM để xoá có chủ đích, SPOP để xoá ngẫu nhiên, hoặc SRANDMEMBER để xem mà không sửa đổi khi bạn cần các pattern xoá linh hoạt*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Dựa trên (Builds upon):** sadd

**Lệnh (Commands):** DEL, SADD, SREM, SPOP, SMEMBERS, SRANDMEMBER

**Độ phức tạp (Complexity):**
- DEL: O(N)
- SADD: O(1)
- SREM: O(N)
- SMEMBERS: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> DEL bikes:racing:france
(integer) 1
> SADD bikes:racing:france bike:1 bike:2 bike:3 bike:4 bike:5
(integer) 5
> SREM bikes:racing:france bike:1
(integer) 1
> SPOP bikes:racing:france
"bike:3"
> SMEMBERS bikes:racing:france
1) "bike:2"
2) "bike:4"
3) "bike:5"
> SRANDMEMBER bikes:racing:france
"bike:2"
```

##### C#

```csharp
        db.KeyDelete("bikes:racing:france");

        long res27 = db.SetAdd("bikes:racing:france", ["bike:1", "bike:2", "bike:3", "bike:4", "bike:5"]);

        bool res28 = db.SetRemove("bikes:racing:france", "bike:1");
        Console.WriteLine(res28);   // >>> True

        RedisValue res29 = db.SetPop("bikes:racing:france");
        Console.WriteLine(res29);   // >>> bike:3

        RedisValue[] res30 = db.SetMembers("bikes:racing:france");
        Console.WriteLine(string.Join(", ", res30));    // >>> bike:2, bike:4, bike:5

        RedisValue res31 = db.SetRandomMember("bikes:racing:france");
        Console.WriteLine(res31);   // >>> bike:4
```

##### Go

```go
	rdb.Del(ctx, "bikes:racing:france")

	_, err := rdb.SAdd(ctx, "bikes:racing:france", "bike:1", "bike:2", "bike:3", "bike:4", "bike:5").Result()

	if err != nil {
		panic(err)
	}

	res19, err := rdb.SRem(ctx, "bikes:racing:france", "bike:1").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res19) // >>> 1

	res20, err := rdb.SPop(ctx, "bikes:racing:france").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res20) // >>> <random element>

	res21, err := rdb.SMembers(ctx, "bikes:racing:france").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res21) // >>> <remaining elements>

	res22, err := rdb.SRandMember(ctx, "bikes:racing:france").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res22) // >>> <random element>
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> sRem = asyncCommands
                    .sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3", "bike:4", "bike:5").thenCompose(res22 -> {
                        System.out.println(res22); // >>> 2
                        return asyncCommands.srem("bikes:racing:france", "bike:1");
                    }).thenCompose(res23 -> {
                        System.out.println(res23); // >>> 1
                        return asyncCommands.spop("bikes:racing:france");
                    }).thenCompose(res24 -> {
                        System.out.println(res24); // >>> bike:3 (for example)
                        return asyncCommands.smembers("bikes:racing:france");
                    }).thenCompose(res25 -> {
                        System.out.println(res25); // >>> [bike:2, bike:4, bike:5] (for example)
                        return asyncCommands.srandmember("bikes:racing:france");
                    }).thenAccept(res26 -> {
                        System.out.println(res26); // >>> bike:4 (for example)
                    }).toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Void> sRem = reactiveCommands.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3", "bike:4", "bike:5")
                    .doOnNext(result -> {
                        System.out.println(result); // >>> 2
                    }).flatMap(v -> reactiveCommands.srem("bikes:racing:france", "bike:1")).doOnNext(result -> {
                        System.out.println(result); // >>> 1
                    }).flatMap(v -> reactiveCommands.spop("bikes:racing:france")).doOnNext(result -> {
                        System.out.println(result); // >>> bike:3 (for example)
                    }).flatMap(v -> reactiveCommands.smembers("bikes:racing:france").collectList()).doOnNext(result -> {
                        System.out.println(result); // >>> [bike:2, bike:4, bike:5] (for example)
                    }).flatMap(v -> reactiveCommands.srandmember("bikes:racing:france")).doOnNext(result -> {
                        System.out.println(result); // >>> bike:4 (for example)
                    }).then();
```

##### Java (Synchronous - Jedis)

```java
        jedis.del("bikes:racing:france");
        jedis.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3", "bike:4", "bike:5");

        long res19 = jedis.srem("bikes:racing:france", "bike:1");
        System.out.println(res18);  // >>> 1

        String res20 = jedis.spop("bikes:racing:france");
        System.out.println(res20);  // >>> bike:3

        Set<String> res21 = jedis.smembers("bikes:racing:france");
        System.out.println(res21);  // >>> [bike:2, bike:4, bike:5]

        String res22 = jedis.srandmember("bikes:racing:france");
        System.out.println(res22);  // >>> bike:4
```

##### JavaScript (Node.js)

```javascript
await client.del('bikes:racing:france')

await client.sAdd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3', 'bike:4', 'bike:5'])

const res19 = await client.sRem('bikes:racing:france', 'bike:1')
console.log(res19)  // >>> 1

const res20 = await client.sPop('bikes:racing:france')
console.log(res20)  // >>> bike:3 or other random value

const res21 = await client.sMembers('bikes:racing:france')
console.log(res21)  // >>> ['bike:2', 'bike:4', 'bike:5']; depends on previous result

const res22 = await client.sRandMember('bikes:racing:france')
console.log(res22)  // >>> bike:4 or other random value
```

##### PHP

```php
        $r->del('bikes:racing:france');

        $r->sadd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3', 'bike:4', 'bike:5']);

        $res19 = $r->srem('bikes:racing:france', ['bike:1']);
        echo $res19 . PHP_EOL;
        // >>> 1

        $res20 = $r->spop('bikes:racing:france');
        echo $res20 . PHP_EOL;
        // >>> bike:3 (for example)

        $res21 = $r->smembers('bikes:racing:france');
        sort($res21);
        echo json_encode($res21) . PHP_EOL;
        // >>> ["bike:2","bike:4","bike:5"]

        $res22 = $r->srandmember('bikes:racing:france');
        echo $res22 . PHP_EOL;
        // >>> bike:4 (for example)

```

##### Python

```python
r.delete("bikes:racing:france")

r.sadd("bikes:racing:france", "bike:1", "bike:2", "bike:3", "bike:4", "bike:5")

res18 = r.srem("bikes:racing:france", "bike:1")
print(res18)  # >>> 1

res19 = r.spop("bikes:racing:france")
print(res19)  # >>> bike:3

res20 = r.smembers("bikes:racing:france")
print(res20)  # >>> {'bike:2', 'bike:4', 'bike:5'}

res21 = r.srandmember("bikes:racing:france")
print(res21)  # >>> bike:4
```

##### Ruby

```ruby
r.del('bikes:racing:france')

r.sadd('bikes:racing:france', ['bike:1', 'bike:2', 'bike:3', 'bike:4', 'bike:5'])

res19 = r.srem('bikes:racing:france', ['bike:1'])
puts res19 # >>> 1

res20 = r.spop('bikes:racing:france')
puts res20 # >>> bike:3, for example

res21 = r.smembers('bikes:racing:france')
puts res21.sort.inspect # >>> Remaining members, in no particular order

res22 = r.srandmember('bikes:racing:france')
puts res22 # >>> bike:4, for example
```

##### Rust (Asynchronous)

```rust
        let _: usize = r.del("bikes:racing:france").await.unwrap_or(0);
        let _: usize = r
            .sadd(
                "bikes:racing:france",
                &["bike:1", "bike:2", "bike:3", "bike:4", "bike:5"],
            )
            .await
            .unwrap_or(0);

        if let Ok(res) = r.srem("bikes:racing:france", "bike:1").await {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }

        if let Ok(res) = r.spop("bikes:racing:france").await {
            let res: Option<String> = res;
            match res {
                Some(res) => println!("{res}"), // >>> bike:3 (for example)
                None => println!("(nil)"),
            }
        }

        if let Ok(res) = r.smembers("bikes:racing:france").await {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> ["bike:2", "bike:4", "bike:5"] (for example)
        }

        if let Ok(res) = r.srandmember("bikes:racing:france").await {
            let res: Option<String> = res;
            match res {
                Some(res) => println!("{res}"), // >>> bike:4 (for example)
                None => println!("(nil)"),
            }
        }
```

##### Rust (Synchronous)

```rust
        let _: usize = r.del("bikes:racing:france").unwrap_or(0);
        let _: usize = r
            .sadd(
                "bikes:racing:france",
                &["bike:1", "bike:2", "bike:3", "bike:4", "bike:5"],
            )
            .unwrap_or(0);

        if let Ok(res) = r.srem("bikes:racing:france", "bike:1") {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }

        if let Ok(res) = r.spop("bikes:racing:france") {
            let res: Option<String> = res;
            match res {
                Some(res) => println!("{res}"), // >>> bike:3 (for example)
                None => println!("(nil)"),
            }
        }

        if let Ok(res) = r.smembers("bikes:racing:france") {
            let res: HashSet<String> = res;
            let res = sorted_set(res);
            println!("{res:?}"); // >>> ["bike:2", "bike:4", "bike:5"] (for example)
        }

        if let Ok(res) = r.srandmember("bikes:racing:france") {
            let res: Option<String> = res;
            match res {
                Some(res) => println!("{res}"), // >>> bike:4 (for example)
                None => println!("(nil)"),
            }
        }
```



## Hết hạn member (Member expiration)

Redis 8.12 bổ sung khả năng chỉ định thời điểm hết hạn hoặc thời gian sống (time to live — TTL) cho từng member riêng lẻ của set.
Redis tự động xoá mỗi member khỏi set khi TTL của nó hết hạn.
Khả năng này tương tự [hết hạn key (key expiration)](https://redis.io/docs/latest/develop/using-commands/keyspace#key-expiration) và [hết hạn field của hash (hash field expiration)](https://redis.io/docs/latest/develop/data-types/hashes#field-expiration), và dùng một bộ lệnh tương tự.

Dùng các lệnh sau để chỉ định thời điểm hết hạn chính xác hoặc TTL cho các member cụ thể:

* [`SEXPIRE`](https://redis.io/docs/latest/commands/sexpire): đặt TTL còn lại tính bằng giây.
* [`SPEXPIRE`](https://redis.io/docs/latest/commands/spexpire): đặt TTL còn lại tính bằng mili giây.
* [`SEXPIREAT`](https://redis.io/docs/latest/commands/sexpireat): đặt thời điểm hết hạn là một timestamp[^1] tính bằng giây.
* [`SPEXPIREAT`](https://redis.io/docs/latest/commands/spexpireat): đặt thời điểm hết hạn là một timestamp tính bằng mili giây.
* [`SADDEX`](https://redis.io/docs/latest/commands/saddex): thêm member vào set và tuỳ chọn chỉ định thời điểm hết hạn hoặc TTL của chúng ngay trong cùng một lệnh.

[^1]: Mọi timestamp đều được chỉ định bằng giây hoặc mili giây tính từ [Unix epoch](https://en.wikipedia.org/wiki/Unix_time).

Dùng các lệnh sau để lấy thời điểm chính xác mà các member cụ thể sẽ hết hạn hoặc TTL còn lại của chúng:

* [`SEXPIRETIME`](https://redis.io/docs/latest/commands/sexpiretime): lấy thời điểm hết hạn dưới dạng timestamp tính bằng giây.
* [`SPEXPIRETIME`](https://redis.io/docs/latest/commands/spexpiretime): lấy thời điểm hết hạn dưới dạng timestamp tính bằng mili giây.
* [`STTL`](https://redis.io/docs/latest/commands/sttl): lấy TTL còn lại tính bằng giây.
* [`SPTTL`](https://redis.io/docs/latest/commands/spttl): lấy TTL còn lại tính bằng mili giây.

Dùng lệnh sau để xoá thời hạn của các member cụ thể:

* [`SPERSIST`](https://redis.io/docs/latest/commands/spersist): xoá thời hạn.

Các lệnh set khác coi một member đã hết TTL là không tồn tại, kể cả trước khi Redis thực sự thu hồi nó.
[`SCARD`](https://redis.io/docs/latest/commands/scard) là ngoại lệ: nó có thể đếm cả các member đã hết hạn nhưng chưa bị xoá.
[`SINTERSTORE`](https://redis.io/docs/latest/commands/sinterstore), [`SUNIONSTORE`](https://redis.io/docs/latest/commands/sunionstore) và [`SDIFFSTORE`](https://redis.io/docs/latest/commands/sdiffstore) sao chép thời hạn của member sang set đích.
[`SMOVE`](https://redis.io/docs/latest/commands/smove) chuyển một member cùng với thời hạn của nó.
Các lệnh sorted set nhận set làm đầu vào, như [`ZUNION`](https://redis.io/docs/latest/commands/zunion), sẽ trả về lỗi nếu một set đầu vào có member mang thời hạn.

### Các use case phổ biến của hết hạn member (Common member expiration use cases)

1. **Theo dõi session đang hoạt động (Active session tracking)**: Lưu ID của các session đang hoạt động trong một set. Đặt TTL cho mỗi member để nó hết hạn sau một khoảng thời gian không hoạt động, và làm mới TTL ở mỗi request. Khi đó set chỉ chứa các session còn sống.

1. **Cửa sổ chống trùng lặp (Deduplication windows)**: Thêm mỗi ID sự kiện bằng `SADDEX` với tuỳ chọn `MNX`, dùng TTL bằng độ dài cửa sổ. Phản hồi `0` nghĩa là ID đó đã được thấy trong cửa sổ.

1. **Tag ngắn hạn (Short-lived tags)**: Gắn tag cho một item, như "new" hoặc "on sale", bằng cách thêm nó vào một set với TTL. Tag tự biến mất khi TTL hết hạn.

### Ví dụ về hết hạn member (Member expiration examples)

Các ví dụ sau dùng một set gồm các xe đạp đã được đặt trước, trong đó mỗi lượt đặt trước hết hạn sau một khoảng thời gian.
Vì các member sẽ hết hạn, mỗi ví dụ đều tạo lại set `bikes:reserved` trước để có thể chạy độc lập.

Thêm hai member với TTL 15 phút, thêm member thứ ba không có thời hạn, rồi lấy TTL còn lại của từng member:

*Hết hạn member: Thêm member vào set kèm TTL bằng SADDEX, rồi đọc TTL còn lại của từng member bằng STTL*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Dựa trên (Builds upon):** sadd

**Lệnh (Commands):** DEL, SADDEX, SADD, STTL

**Độ phức tạp (Complexity):**
- DEL: O(N)
- SADDEX: O(N)
- SADD: O(1)
- STTL: O(N)

**Có sẵn trong (Available in):** Redis CLI, Go, Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby

##### Redis CLI

```
> DEL bikes:reserved
(integer) 0
> SADDEX bikes:reserved EX 900 MEMBERS 2 bike:1 bike:2
(integer) 1
> SADD bikes:reserved bike:3
(integer) 1
> STTL bikes:reserved MEMBERS 3 bike:1 bike:2 bike:3
1) (integer) 900
2) (integer) 900
3) (integer) -1
```

##### Go

```go
	rdb.Del(ctx, "bikes:reserved")

	res22, err := rdb.SAddEXWithArgs(ctx, "bikes:reserved", &redis.SAddEXOptions{
		ExpirationType: redis.SAddEXExpirationEX,
		ExpirationVal:  900,
	}, "bike:1", "bike:2").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res22) // >>> 1

	res23, err := rdb.SAdd(ctx, "bikes:reserved", "bike:3").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res23) // >>> 1

	res24, err := rdb.STTL(ctx, "bikes:reserved", "bike:1", "bike:2", "bike:3").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res24) // >>> [900 900 -1]
```

##### Java (Synchronous - Jedis)

```java
        jedis.del("bikes:reserved");

        long res23 = jedis.saddex("bikes:reserved", SAddExParams.sAddExParams().ex(900), "bike:1", "bike:2");
        System.out.println(res23);  // >>> 1

        long res24 = jedis.sadd("bikes:reserved", "bike:3");
        System.out.println(res24);  // >>> 1

        List<Long> res25 = jedis.sttl("bikes:reserved", "bike:1", "bike:2", "bike:3");
        System.out.println(res25);  // >>> [900, 900, -1]
```

##### JavaScript (Node.js)

```javascript
await client.del('bikes:reserved')

const res23 = await client.sAddEx('bikes:reserved', ['bike:1', 'bike:2'], { expiration: { type: 'EX', value: 900 } })
console.log(res23)  // >>> 1

const res24 = await client.sAdd('bikes:reserved', 'bike:3')
console.log(res24)  // >>> 1

const res25 = await client.sTTL('bikes:reserved', ['bike:1', 'bike:2', 'bike:3'])
console.log(res25)  // >>> [ 900, 900, -1 ]
```

##### PHP

```php
        $r->del('bikes:reserved');

        $res23 = $r->saddex('bikes:reserved', ['bike:1', 'bike:2'], '', 'ex', 900);
        echo $res23 . PHP_EOL;
        // >>> 1

        $res24 = $r->sadd('bikes:reserved', ['bike:3']);
        echo $res24 . PHP_EOL;
        // >>> 1

        $res25 = $r->sttl('bikes:reserved', ['bike:1', 'bike:2', 'bike:3']);
        echo json_encode($res25) . PHP_EOL;
        // >>> [900,900,-1]
```

##### Python

```python
r.delete("bikes:reserved")

res22 = r.saddex("bikes:reserved", "bike:1", "bike:2", ex=900)
print(res22)  # >>> 1

res23 = r.sadd("bikes:reserved", "bike:3")
print(res23)  # >>> 1

res24 = r.sttl("bikes:reserved", "bike:1", "bike:2", "bike:3")
print(res24)  # >>> [900, 900, -1]
```

##### Ruby

```ruby
r.del('bikes:reserved')

res23 = r.saddex('bikes:reserved', 'bike:1', 'bike:2', ex: 900)
puts res23 # >>> 1

res24 = r.sadd('bikes:reserved', 'bike:3')
puts res24 # >>> 1

res25 = r.sttl('bikes:reserved', 'bike:1', 'bike:2', 'bike:3')
puts res25.inspect # >>> [900, 900, -1]
```



Đặt TTL của một member tính bằng mili giây, lấy TTL còn lại tính bằng mili giây, rồi xoá thời hạn:

*Hết hạn member theo mili giây: Đặt TTL của member bằng SPEXPIRE, đọc nó bằng SPTTL, rồi xoá nó bằng SPERSIST*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Dựa trên (Builds upon):** member_expiration

**Lệnh (Commands):** DEL, SADD, SPEXPIRE, SPTTL, SPERSIST

**Độ phức tạp (Complexity):**
- DEL: O(N)
- SADD: O(1)
- SPEXPIRE: O(N)
- SPTTL: O(N)
- SPERSIST: O(N)

**Có sẵn trong (Available in):** Redis CLI, Go, Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby

##### Redis CLI

```
> DEL bikes:reserved
(integer) 1
> SADD bikes:reserved bike:1 bike:2
(integer) 2
> SPEXPIRE bikes:reserved 60000 MEMBERS 1 bike:1
1) (integer) 1
> SPTTL bikes:reserved MEMBERS 2 bike:1 bike:2
1) (integer) 59994
2) (integer) -1
> SPERSIST bikes:reserved MEMBERS 1 bike:1
1) (integer) 1
> SPTTL bikes:reserved MEMBERS 1 bike:1
1) (integer) -1
```

##### Go

```go
	rdb.Del(ctx, "bikes:reserved")
	rdb.SAdd(ctx, "bikes:reserved", "bike:1", "bike:2")

	res25, err := rdb.SPExpire(ctx, "bikes:reserved", 60000*time.Millisecond, "bike:1").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res25) // >>> [1]

	res26, err := rdb.SPTTL(ctx, "bikes:reserved", "bike:1", "bike:2").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res26) // >>> [59994 -1] (for example)

	res27, err := rdb.SPersist(ctx, "bikes:reserved", "bike:1").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res27) // >>> [1]

	res28, err := rdb.SPTTL(ctx, "bikes:reserved", "bike:1").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res28) // >>> [-1]
```

##### Java (Synchronous - Jedis)

```java
        jedis.del("bikes:reserved");
        jedis.sadd("bikes:reserved", "bike:1", "bike:2");

        long res26 = jedis.spexpire("bikes:reserved", 60000, "bike:1");
        System.out.println(res26);  // >>> 1

        List<Long> res27 = jedis.spttl("bikes:reserved", "bike:1", "bike:2");
        System.out.println(res27);  // >>> [59994, -1] (for example)

        long res28 = jedis.spersist("bikes:reserved", "bike:1");
        System.out.println(res28);  // >>> 1

        long res29 = jedis.spttl("bikes:reserved", "bike:1");
        System.out.println(res29);  // >>> -1
```

##### JavaScript (Node.js)

```javascript
await client.del('bikes:reserved')
await client.sAdd('bikes:reserved', ['bike:1', 'bike:2'])

const res26 = await client.spExpire('bikes:reserved', 'bike:1', 60000)
console.log(res26)  // >>> [ 1 ]

const res27 = await client.spTTL('bikes:reserved', ['bike:1', 'bike:2'])
console.log(res27)  // >>> [ 59994, -1 ] (for example)

const res28 = await client.sPersist('bikes:reserved', 'bike:1')
console.log(res28)  // >>> [ 1 ]

const res29 = await client.spTTL('bikes:reserved', 'bike:1')
console.log(res29)  // >>> [ -1 ]
```

##### PHP

```php
        $r->del('bikes:reserved');
        $r->sadd('bikes:reserved', ['bike:1', 'bike:2']);

        $res26 = $r->spexpire('bikes:reserved', 60000, ['bike:1']);
        echo json_encode($res26) . PHP_EOL;
        // >>> [1]

        $res27 = $r->spttl('bikes:reserved', ['bike:1', 'bike:2']);
        echo json_encode($res27) . PHP_EOL;
        // >>> [59994,-1] (for example)

        $res28 = $r->spersist('bikes:reserved', ['bike:1']);
        echo json_encode($res28) . PHP_EOL;
        // >>> [1]

        $res29 = $r->spttl('bikes:reserved', ['bike:1']);
        echo json_encode($res29) . PHP_EOL;
        // >>> [-1]
```

##### Python

```python
r.delete("bikes:reserved")
r.sadd("bikes:reserved", "bike:1", "bike:2")

res25 = r.spexpire("bikes:reserved", 60000, "bike:1")
print(res25)  # >>> [1]

res26 = r.spttl("bikes:reserved", "bike:1", "bike:2")
print(res26)  # >>> [59994, -1] (for example)

res27 = r.spersist("bikes:reserved", "bike:1")
print(res27)  # >>> [1]

res28 = r.spttl("bikes:reserved", "bike:1")
print(res28)  # >>> [-1]
```

##### Ruby

```ruby
r.del('bikes:reserved')
r.sadd('bikes:reserved', ['bike:1', 'bike:2'])

res26 = r.spexpire('bikes:reserved', 60000, 'bike:1')
puts res26.inspect # >>> [1]

res27 = r.spttl('bikes:reserved', 'bike:1', 'bike:2')
puts res27.inspect # >>> [59994, -1] (for example)

res28 = r.spersist('bikes:reserved', 'bike:1')
puts res28.inspect # >>> [1]

res29 = r.spttl('bikes:reserved', 'bike:1')
puts res29.inspect # >>> [-1]
```



Đặt thời hạn của một member tới một timestamp cụ thể rồi lấy lại thời điểm hết hạn đó (cả hai đều dưới dạng Unix time tính bằng giây):

*Hết hạn member tại một timestamp: Đặt thời điểm hết hạn chính xác bằng SEXPIREAT, rồi đọc lại bằng SEXPIRETIME*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Dựa trên (Builds upon):** member_expiration

**Lệnh (Commands):** DEL, SADD, SEXPIREAT, SEXPIRETIME

**Độ phức tạp (Complexity):**
- DEL: O(N)
- SADD: O(1)
- SEXPIREAT: O(N)
- SEXPIRETIME: O(N)

**Có sẵn trong (Available in):** Redis CLI, Go, Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby

##### Redis CLI

```
> DEL bikes:reserved
(integer) 1
> SADD bikes:reserved bike:1 bike:2
(integer) 2
# Set the expiration to a Unix time in the future
# (4102444800 is an example; use a timestamp appropriate for your use case).
> SEXPIREAT bikes:reserved 4102444800 MEMBERS 1 bike:1
1) (integer) 1
> SEXPIRETIME bikes:reserved MEMBERS 2 bike:1 bike:2
1) (integer) 4102444800
2) (integer) -1
```

##### Go

```go
	rdb.Del(ctx, "bikes:reserved")
	rdb.SAdd(ctx, "bikes:reserved", "bike:1", "bike:2")

	// 4102444800 is an example Unix time in the future.
	res29, err := rdb.SExpireAt(ctx, "bikes:reserved", time.Unix(4102444800, 0), "bike:1").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res29) // >>> [1]

	res30, err := rdb.SExpireTime(ctx, "bikes:reserved", "bike:1", "bike:2").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res30) // >>> [4102444800 -1]
```

##### Java (Synchronous - Jedis)

```java
        jedis.del("bikes:reserved");
        jedis.sadd("bikes:reserved", "bike:1", "bike:2");

        // 4102444800 is an example Unix time in the future.
        long res30 = jedis.sexpireAt("bikes:reserved", 4102444800L, "bike:1");
        System.out.println(res30);  // >>> 1

        List<Long> res31 = jedis.sexpireTime("bikes:reserved", "bike:1", "bike:2");
        System.out.println(res31);  // >>> [4102444800, -1]
```

##### JavaScript (Node.js)

```javascript
await client.del('bikes:reserved')
await client.sAdd('bikes:reserved', ['bike:1', 'bike:2'])

// 4102444800 is an example Unix time in the future.
const res30 = await client.sExpireAt('bikes:reserved', 'bike:1', 4102444800)
console.log(res30)  // >>> [ 1 ]

const res31 = await client.sExpireTime('bikes:reserved', ['bike:1', 'bike:2'])
console.log(res31)  // >>> [ 4102444800, -1 ]
```

##### PHP

```php
        $r->del('bikes:reserved');
        $r->sadd('bikes:reserved', ['bike:1', 'bike:2']);

        // 4102444800 is an example Unix time in the future.
        $res30 = $r->sexpireat('bikes:reserved', 4102444800, ['bike:1']);
        echo json_encode($res30) . PHP_EOL;
        // >>> [1]

        $res31 = $r->sexpiretime('bikes:reserved', ['bike:1', 'bike:2']);
        echo json_encode($res31) . PHP_EOL;
        // >>> [4102444800,-1]
```

##### Python

```python
r.delete("bikes:reserved")
r.sadd("bikes:reserved", "bike:1", "bike:2")

# 4102444800 is an example Unix time in the future.
res29 = r.sexpireat("bikes:reserved", 4102444800, "bike:1")
print(res29)  # >>> [1]

res30 = r.sexpiretime("bikes:reserved", "bike:1", "bike:2")
print(res30)  # >>> [4102444800, -1]
```

##### Ruby

```ruby
r.del('bikes:reserved')
r.sadd('bikes:reserved', ['bike:1', 'bike:2'])

# 4102444800 is an example Unix time in the future.
res30 = r.sexpireat('bikes:reserved', 4102444800, 'bike:1')
puts res30.inspect # >>> [1]

res31 = r.sexpiretime('bikes:reserved', 'bike:1', 'bike:2')
puts res31.inspect # >>> [4102444800, -1]
```



## Giới hạn (Limits)

Kích thước tối đa của một Redis set là 2^32 - 1 (4,294,967,295) member.

## Hiệu năng (Performance)

Hầu hết các thao tác trên set, bao gồm thêm, xoá và kiểm tra một phần tử có phải member của set hay không, đều là O(1).
Điều này có nghĩa là chúng rất hiệu quả.
Tuy nhiên, với các set lớn có hàng trăm nghìn member trở lên, bạn nên thận trọng khi chạy lệnh [`SMEMBERS`](https://redis.io/docs/latest/commands/smembers).
Lệnh này là O(n) và trả về toàn bộ set trong một phản hồi duy nhất.
Để thay thế, hãy cân nhắc [`SSCAN`](https://redis.io/docs/latest/commands/sscan), lệnh cho phép bạn lấy tất cả member của một set theo kiểu lặp dần (iteratively).

## Các lựa chọn thay thế (Alternatives)

Kiểm tra thành viên bằng set trên các tập dữ liệu lớn (hoặc trên dữ liệu streaming) có thể tốn nhiều bộ nhớ.
Nếu bạn lo ngại về mức sử dụng bộ nhớ và không cần độ chính xác tuyệt đối, hãy cân nhắc [Bloom filter hoặc Cuckoo filter](https://redis.io/docs/latest/develop/data-types/probabilistic/bloom-filter) như một lựa chọn thay thế cho set.

Redis set thường được dùng như một dạng index.
Nếu bạn cần đánh index và truy vấn dữ liệu, hãy cân nhắc kiểu dữ liệu [JSON](https://redis.io/docs/latest/develop/data-types/json) và các tính năng [Redis Search](https://redis.io/docs/latest/develop/ai/search-and-query).

## Tìm hiểu thêm (Learn more)

* [Redis Sets Explained](https://www.youtube.com/watch?v=PKdCppSNTGQ) và [Redis Sets Elaborated](https://www.youtube.com/watch?v=aRw5ME_5kMY) là hai video giải thích ngắn nhưng kỹ lưỡng về Redis set.
* [RU101 của Redis University](https://university.redis.com/courses/ru101/) tìm hiểu chi tiết về Redis set.

