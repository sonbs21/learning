# Redis sorted sets

> Nguồn: <https://redis.io/docs/latest/develop/data-types/sorted-sets/>
> Giới thiệu về Redis sorted sets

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


### Tóm tắt các lệnh sorted set (Sorted set command summary)

**38 lệnh trong nhóm này:**

[Xem tất cả các lệnh sorted-set](https://redis.io/commands/?group=sorted-set)

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [BZMOVE](https://redis.io/commands/bzmove/) | Chuyển các member có score cao nhất hoặc thấp nhất từ một sorted set sang sorted set khác, giữ nguyên score. Nếu không có member thì block cho tới khi có. Xoá sorted set nguồn nếu member cuối cùng đã bị chuyển đi. | O(K*(log(N)+log(M))) với K là số m... | 8.12.0 |
| [BZMPOP](https://redis.io/commands/bzmpop/) | Xoá và trả về một member theo score từ một hoặc nhiều sorted set. Nếu không có member thì block cho tới khi có. Xoá sorted set nếu phần tử cuối cùng đã bị lấy ra. | O(K) + O(M*log(N)) với K là số ... | 7.0.0 |
| [BZPOPMAX](https://redis.io/commands/bzpopmax/) | Xoá và trả về member có score cao nhất từ một hoặc nhiều sorted set. Nếu không có member thì block cho tới khi có. Xoá sorted set nếu phần tử cuối cùng đã bị lấy ra. | O(log(N)) với N là số phần tử trong... | 5.0.0 |
| [BZPOPMIN](https://redis.io/commands/bzpopmin/) | Xoá và trả về member có score thấp nhất từ một hoặc nhiều sorted set. Nếu không có member thì block cho tới khi có. Xoá sorted set nếu phần tử cuối cùng đã bị lấy ra. | O(log(N)) với N là số phần tử trong... | 5.0.0 |
| [ZADD](https://redis.io/commands/zadd/) | Thêm một hoặc nhiều member vào một sorted set, hoặc cập nhật score của chúng. Tạo key nếu chưa tồn tại. | O(log(N)) cho mỗi phần tử được thêm, với N là số... | 1.2.0 |
| [ZCARD](https://redis.io/commands/zcard/) | Trả về số member trong một sorted set. | O(1) | 1.2.0 |
| [ZCOUNT](https://redis.io/commands/zcount/) | Trả về số member trong một sorted set có score nằm trong một khoảng. | O(log(N)) với N là số phần tử trong... | 2.0.0 |
| [ZDIFF](https://redis.io/commands/zdiff/) | Trả về hiệu giữa nhiều sorted set. | O(L + (N-K)log(N)) trường hợp xấu nhất, với L là tổng... | 6.2.0 |
| [ZDIFFSTORE](https://redis.io/commands/zdiffstore/) | Lưu hiệu của nhiều sorted set vào một key. | O(L + (N-K)log(N)) trường hợp xấu nhất, với L là tổng... | 6.2.0 |
| [ZINCRBY](https://redis.io/commands/zincrby/) | Tăng score của một member trong sorted set. | O(log(N)) với N là số phần tử trong... | 1.2.0 |

#### Tóm tắt các lệnh sorted set — phần 2 (Sorted set command summary (part 2))

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [ZINTER](https://redis.io/commands/zinter/) | Trả về giao của nhiều sorted set. | O(N*K)+O(M*log(M)) trường hợp xấu nhất, với N là... | 6.2.0 |
| [ZINTERCARD](https://redis.io/commands/zintercard/) | Trả về số member của giao của nhiều sorted set. | O(N*K) trường hợp xấu nhất, với N là đầu vào nhỏ nhất... | 7.0.0 |
| [ZINTERSTORE](https://redis.io/commands/zinterstore/) | Lưu giao của nhiều sorted set vào một key. | O(N*K)+O(M*log(M)) trường hợp xấu nhất, với N là... | 2.0.0 |
| [ZLEXCOUNT](https://redis.io/commands/zlexcount/) | Trả về số member trong một sorted set nằm trong một khoảng theo thứ tự từ điển (lexicographical). | O(log(N)) với N là số phần tử trong... | 2.8.9 |
| [ZMOVE](https://redis.io/commands/zmove/) | Chuyển các member có score cao nhất hoặc thấp nhất, hoặc các member trong một khoảng score, từ một sorted set sang sorted set khác, giữ nguyên score. Xoá sorted set nguồn nếu member cuối cùng đã bị chuyển đi. | O(log(N) + K*(log(N)+log(M))) với N và M là... | 8.12.0 |
| [ZMOVEMEMBER](https://redis.io/commands/zmovemember/) | Chuyển các member được chỉ định từ một sorted set sang sorted set khác, giữ nguyên score. Có thể giới hạn chỉ chuyển các member chưa có hoặc đã có ở đích. Xoá sorted set nguồn nếu member cuối cùng đã bị chuyển đi. | O(K*(log(N)+log(M))) với K là số... | 8.12.0 |
| [ZMPOP](https://redis.io/commands/zmpop/) | Trả về các member có score cao nhất hoặc thấp nhất từ một hoặc nhiều sorted set sau khi xoá chúng. Xoá sorted set nếu member cuối cùng đã bị lấy ra. | O(K) + O(M*log(N)) với K là số ... | 7.0.0 |
| [ZMSCORE](https://redis.io/commands/zmscore/) | Trả về score của một hoặc nhiều member trong sorted set. | O(N) với N là số member được yêu cầu... | 6.2.0 |
| [ZPOPMAX](https://redis.io/commands/zpopmax/) | Trả về các member có score cao nhất từ một sorted set sau khi xoá chúng. Xoá sorted set nếu member cuối cùng đã bị lấy ra. | O(log(N)*M) với N là số phần tử... | 5.0.0 |
| [ZPOPMIN](https://redis.io/commands/zpopmin/) | Trả về các member có score thấp nhất từ một sorted set sau khi xoá chúng. Xoá sorted set nếu member cuối cùng đã bị lấy ra. | O(log(N)*M) với N là số phần tử... | 5.0.0 |

#### Tóm tắt các lệnh sorted set — phần 3 (Sorted set command summary (part 3))

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [ZRANDMEMBER](https://redis.io/commands/zrandmember/) | Trả về một hoặc nhiều member ngẫu nhiên từ một sorted set. | O(N) với N là số member được trả về | 6.2.0 |
| [ZRANGE](https://redis.io/commands/zrange/) | Trả về các member trong sorted set nằm trong một khoảng index. | O(log(N)+M) với N là số phần tử... | 1.2.0 |
| [ZRANGEBYLEX](https://redis.io/commands/zrangebylex/) | Trả về các member trong sorted set nằm trong một khoảng theo thứ tự từ điển. | O(log(N)+M) với N là số phần tử... | 2.8.9 |
| [ZRANGEBYSCORE](https://redis.io/commands/zrangebyscore/) | Trả về các member trong sorted set nằm trong một khoảng score. | O(log(N)+M) với N là số phần tử... | 1.0.5 |
| [ZRANGESTORE](https://redis.io/commands/zrangestore/) | Lưu một khoảng member từ sorted set vào một key. | O(log(N)+M) với N là số phần tử... | 6.2.0 |
| [ZRANK](https://redis.io/commands/zrank/) | Trả về index của một member trong sorted set được sắp theo score tăng dần. | O(log(N)) | 2.0.0 |
| [ZREM](https://redis.io/commands/zrem/) | Xoá một hoặc nhiều member khỏi sorted set. Xoá sorted set nếu mọi member đã bị xoá. | O(M*log(N)) với N là số phần tử... | 1.2.0 |
| [ZREMRANGEBYLEX](https://redis.io/commands/zremrangebylex/) | Xoá các member trong sorted set nằm trong một khoảng theo thứ tự từ điển. Xoá sorted set nếu mọi member đã bị xoá. | O(log(N)+M) với N là số phần tử... | 2.8.9 |
| [ZREMRANGEBYRANK](https://redis.io/commands/zremrangebyrank/) | Xoá các member trong sorted set nằm trong một khoảng index. Xoá sorted set nếu mọi member đã bị xoá. | O(log(N)+M) với N là số phần tử... | 2.0.0 |
| [ZREMRANGEBYSCORE](https://redis.io/commands/zremrangebyscore/) | Xoá các member trong sorted set nằm trong một khoảng score. Xoá sorted set nếu mọi member đã bị xoá. | O(log(N)+M) với N là số phần tử... | 1.2.0 |

#### Tóm tắt các lệnh sorted set — phần 4 (Sorted set command summary (part 4))

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [ZREVRANGE](https://redis.io/commands/zrevrange/) | Trả về các member trong sorted set nằm trong một khoảng index theo thứ tự ngược. | O(log(N)+M) với N là số phần tử... | 1.2.0 |
| [ZREVRANGEBYLEX](https://redis.io/commands/zrevrangebylex/) | Trả về các member trong sorted set nằm trong một khoảng theo thứ tự từ điển, theo thứ tự ngược. | O(log(N)+M) với N là số phần tử... | 2.8.9 |
| [ZREVRANGEBYSCORE](https://redis.io/commands/zrevrangebyscore/) | Trả về các member trong sorted set nằm trong một khoảng score theo thứ tự ngược. | O(log(N)+M) với N là số phần tử... | 2.2.0 |
| [ZREVRANK](https://redis.io/commands/zrevrank/) | Trả về index của một member trong sorted set được sắp theo score giảm dần. | O(log(N)) | 2.0.0 |
| [ZSCAN](https://redis.io/commands/zscan/) | Duyệt qua các member và score của một sorted set. | O(1) cho mỗi lần gọi. O(N) cho một lượt duyệt trọn... | 2.8.0 |
| [ZSCORE](https://redis.io/commands/zscore/) | Trả về score của một member trong sorted set. | O(1) | 1.2.0 |
| [ZUNION](https://redis.io/commands/zunion/) | Trả về hợp của nhiều sorted set. | O(N)+O(M*log(M)) với N là tổng kích thước... | 6.2.0 |
| [ZUNIONSTORE](https://redis.io/commands/zunionstore/) | Lưu hợp của nhiều sorted set vào một key. | O(N)+O(M log(M)) với N là tổng kích thước... | 2.0.0 |



Một Redis sorted set là một tập hợp các string duy nhất (member) được sắp thứ tự theo một score đi kèm.
Khi có nhiều string cùng score, các string được sắp theo thứ tự từ điển (lexicographically).
Một số use case của sorted set gồm:

* Bảng xếp hạng (leaderboard). Ví dụ, bạn có thể dùng sorted set để dễ dàng duy trì danh sách có thứ tự các điểm số cao nhất trong một game online quy mô lớn.
* Bộ giới hạn tốc độ (rate limiter). Cụ thể, bạn có thể dùng sorted set để xây dựng một rate limiter kiểu cửa sổ trượt (sliding-window) nhằm ngăn số lượng request API quá mức.

Bạn có thể nghĩ về sorted set như sự kết hợp giữa Set và Hash. Giống set, sorted set gồm các phần tử string duy nhất, không lặp lại, nên theo một nghĩa nào đó sorted set cũng là một set. Tuy nhiên, trong khi các phần tử bên trong set không có thứ tự, mỗi phần tử trong sorted set được gắn với một giá trị số thực (floating point), gọi là *score* (đây là lý do kiểu này cũng giống hash, vì mỗi phần tử được ánh xạ tới một giá trị).


Hơn nữa, các phần tử trong sorted set *luôn được giữ theo thứ tự* (nghĩa là chúng không được sắp khi có yêu cầu, thứ tự là một đặc tính của cấu trúc dữ liệu dùng để biểu diễn sorted set). Chúng được sắp theo quy tắc sau:

* Nếu B và A là hai phần tử có score khác nhau, thì A > B nếu A.score > B.score.
* Nếu B và A có score giống hệt nhau, thì A > B nếu string A lớn hơn string B theo thứ tự từ điển. String B và A không thể bằng nhau vì sorted set chỉ chứa các phần tử duy nhất.



## Ví dụ (Examples)

Hãy bắt đầu với một ví dụ đơn giản: ta sẽ thêm tất cả các tay đua cùng điểm số họ đạt được trong chặng đua đầu tiên:

*Nền tảng: Thêm member vào sorted set kèm score của chúng (tạo member mới hoặc cập nhật member đã có)*

**Lệnh (Commands):** ZADD

**Độ phức tạp (Complexity):**
- ZADD: O(log(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> ZADD racer_scores 10 "Norem"
(integer) 1
> ZADD racer_scores 12 "Castilla"
(integer) 1
> ZADD racer_scores 8 "Sam-Bodden" 10 "Royce" 6 "Ford" 14 "Prickett"
(integer) 4
```

##### C#

```csharp
        bool res1 = db.SortedSetAdd("racer_scores", "Norem", 10);
        Console.WriteLine(res1); // >>> True

        bool res2 = db.SortedSetAdd("racer_scores", "Castilla", 12);
        Console.WriteLine(res2); // >>> True

        long res3 = db.SortedSetAdd("racer_scores", [
            new("Sam-Bodden", 8),
            new("Royce", 10),
            new("Ford", 6),
            new("Prickett", 14),
            new("Castilla", 12)
        ]);
        Console.WriteLine(res3); // >>> 4
```

##### Go

```go
	res1, err := rdb.ZAdd(ctx, "racer_scores",
		redis.Z{Member: "Norem", Score: 10},
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res1) // >>> 1

	res2, err := rdb.ZAdd(ctx, "racer_scores",
		redis.Z{Member: "Castilla", Score: 12},
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res2) // >>> 1

	res3, err := rdb.ZAdd(ctx, "racer_scores",
		redis.Z{Member: "Norem", Score: 10},
		redis.Z{Member: "Sam-Bodden", Score: 8},
		redis.Z{Member: "Royce", Score: 10},
		redis.Z{Member: "Ford", Score: 6},
		redis.Z{Member: "Prickett", Score: 14},
		redis.Z{Member: "Castilla", Score: 12},
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res3) // >>> 4
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> zadd = asyncCommands.zadd("racer_scores", ScoredValue.just(10d, "Norem"))
                    .thenCompose(res1 -> {
                        System.out.println(res1); // >>> 1

                        return asyncCommands.zadd("racer_scores", ScoredValue.just(12d, "Castilla"));
                    }).thenCompose(res2 -> {
                        System.out.println(res2); // >>> 1

                        return asyncCommands.zadd("racer_scores", ScoredValue.just(8d, "Sam-Bodden"),
                                ScoredValue.just(10d, "Royce"), ScoredValue.just(6d, "Ford"),
                                ScoredValue.just(14d, "Prickett"));
                    })
                    .thenAccept(System.out::println) // >>> 4
                    .toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Void> zadd = reactiveCommands.zadd("racer_scores", ScoredValue.just(10d, "Norem")).doOnNext(result -> {
                System.out.println(result); // >>> 1
            }).flatMap(v -> reactiveCommands.zadd("racer_scores", ScoredValue.just(12d, "Castilla"))).doOnNext(result -> {
                System.out.println(result); // >>> 1
            }).flatMap(v -> reactiveCommands.zadd("racer_scores", ScoredValue.just(8d, "Sam-Bodden"),
                    ScoredValue.just(10d, "Royce"), ScoredValue.just(6d, "Ford"),
                    ScoredValue.just(14d, "Prickett"))).doOnNext(result -> {
                        System.out.println(result); // >>> 4
                    }).then();
```

##### Java (Synchronous - Jedis)

```java
    long res1 = jedis.zadd("racer_scores", 10d, "Norem");
    System.out.println(res1); // >>> 1

    long res2 = jedis.zadd("racer_scores", 12d, "Castilla");
    System.out.println(res2); // >>> 1

    long res3 = jedis.zadd("racer_scores", new HashMap<String,Double>() {{
      put("Sam-Bodden", 8d);
      put("Royce", 10d);
      put("Ford", 6d);
      put("Prickett", 14d);
      put("Castilla", 12d);
    }});
    System.out.println(res3); // >>> 4
```

##### JavaScript (Node.js)

```javascript
const res1 = await client.zAdd('racer_scores', { score: 10, value: 'Norem' });
console.log(res1);  // >>> 1

const res2 = await client.zAdd('racer_scores', { score: 12, value: 'Castilla' });
console.log(res2);  // >>> 1

const res3 = await client.zAdd('racer_scores', [
  { score: 8, value: 'Sam-Bodden' },
  { score: 10, value: 'Royce' },
  { score: 6, value: 'Ford' },
  { score: 14, value: 'Prickett' },
  { score: 12, value: 'Castilla' }
]);
console.log(res3);  // >>> 4
```

##### PHP

```php
        $res1 = $r->zadd('racer_scores', ['Norem' => 10]);
        echo $res1 . PHP_EOL;
        // >>> 1

        $res2 = $r->zadd('racer_scores', ['Castilla' => 12]);
        echo $res2 . PHP_EOL;
        // >>> 1

        $res3 = $r->zadd('racer_scores', [
            'Sam-Bodden' => 8,
            'Royce' => 10,
            'Ford' => 6,
            'Prickett' => 14,
            'Castilla' => 12,
        ]);
        echo $res3 . PHP_EOL;
        // >>> 4
```

##### Python

```python
res1 = r.zadd("racer_scores", {"Norem": 10})
print(res1)  # >>> 1

res2 = r.zadd("racer_scores", {"Castilla": 12})
print(res2)  # >>> 1

res3 = r.zadd(
    "racer_scores",
    {"Sam-Bodden": 8, "Royce": 10, "Ford": 6, "Prickett": 14, "Castilla": 12},
)
print(res3)  # >>> 4
```

##### Ruby

```ruby
res1 = r.zadd('racer_scores', [[10, 'Norem']])
puts res1 # >>> 1

res2 = r.zadd('racer_scores', [[12, 'Castilla']])
puts res2 # >>> 1

res3 = r.zadd('racer_scores', [
  [8, 'Sam-Bodden'],
  [10, 'Royce'],
  [6, 'Ford'],
  [14, 'Prickett'],
  [12, 'Castilla']
])
puts res3 # >>> 4
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.zadd("racer_scores", "Norem", 10).await {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }

        if let Ok(res) = r.zadd("racer_scores", "Castilla", 12).await {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }

        if let Ok(res) = r
            .zadd_multiple(
                "racer_scores",
                &[
                    (8, "Sam-Bodden"),
                    (10, "Royce"),
                    (6, "Ford"),
                    (14, "Prickett"),
                    (12, "Castilla"),
                ],
            )
            .await
        {
            let res: usize = res;
            println!("{res}"); // >>> 4
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.zadd("racer_scores", "Norem", 10) {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }

        if let Ok(res) = r.zadd("racer_scores", "Castilla", 12) {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }

        if let Ok(res) = r.zadd_multiple(
            "racer_scores",
            &[
                (8, "Sam-Bodden"),
                (10, "Royce"),
                (6, "Ford"),
                (14, "Prickett"),
                (12, "Castilla"),
            ],
        ) {
            let res: usize = res;
            println!("{res}"); // >>> 4
        }
```




Như bạn thấy, [`ZADD`](https://redis.io/docs/latest/commands/zadd) giống [`SADD`](https://redis.io/docs/latest/commands/sadd), nhưng nhận thêm một đối số (đặt trước phần tử cần thêm) chính là score. [`ZADD`](https://redis.io/docs/latest/commands/zadd) cũng là variadic (nhận số lượng tham số thay đổi), nên bạn có thể tự do chỉ định nhiều cặp score-giá trị, như trong ví dụ trên.

Với sorted set, việc trả về danh sách tay đua được sắp theo score là chuyện đơn giản, vì thực ra *chúng đã được sắp sẵn*.

Ghi chú hiện thực: Sorted set được hiện thực bằng một cấu trúc dữ liệu kép gồm cả skip list lẫn hash table, nên mỗi lần ta thêm một phần tử, Redis thực hiện một thao tác O(log(N)). Điều đó tốt, vì khi ta yêu cầu các phần tử đã sắp, Redis không phải làm gì cả, chúng đã được sắp sẵn. Lưu ý rằng thứ tự của [`ZRANGE`](https://redis.io/docs/latest/commands/zrange) là từ thấp tới cao, còn thêm đối số `REV` sẽ cho thứ tự từ cao tới thấp:

*Lấy member theo thứ tự tăng dần hoặc giảm dần bằng ZRANGE và ZRANGE với REV (không cần sắp xếp, đã có thứ tự sẵn)*

**Dựa trên (Builds upon):** zadd

**Lệnh (Commands):** ZRANGE

**Độ phức tạp (Complexity):**
- ZRANGE: O(log(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> ZRANGE racer_scores 0 -1
1) "Ford"
2) "Sam-Bodden"
3) "Norem"
4) "Royce"
5) "Castilla"
6) "Prickett"
> ZRANGE racer_scores 0 -1 REV
1) "Prickett"
2) "Castilla"
3) "Royce"
4) "Norem"
5) "Sam-Bodden"
6) "Ford"
```

##### C#

```csharp
        RedisValue[] res4 = db.SortedSetRangeByRank("racer_scores", 0, -1);
        Console.WriteLine(string.Join(", ", res4)); // >>> Ford, Sam-Bodden, Norem, Royce, Castilla, Prickett

        RedisValue[] res5 = db.SortedSetRangeByRank("racer_scores", 0, -1, Order.Descending);
        Console.WriteLine(string.Join(", ", res5)); // >>> Prickett, Castilla, Royce, Norem, Sam-Bodden, Ford
```

##### Go

```go
	res4, err := rdb.ZRange(ctx, "racer_scores", 0, -1).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res4)
	// >>> [Ford Sam-Bodden Norem Royce Castilla Prickett]

	res5, err := rdb.ZRangeArgs(ctx, redis.ZRangeArgs{
		Key:   "racer_scores",
		Start: 0,
		Stop:  -1,
		Rev:   true,
	}).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res5)
	// >>> [Prickett Castilla Royce Norem Sam-Bodden Ford]
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> zrange = asyncCommands.zrange("racer_scores", 0, -1).thenCompose(res3 -> {
                System.out.println(res3);
                // >>> [Ford, Sam-Bodden, Norem, Royce, Castilla, Prickett]

                return asyncCommands.zrange("racer_scores", ZRange.byIndex(0, -1).rev());
            })
                    .thenAccept(System.out::println)
                    // >>> [Prickett, Castilla, Royce, Norem, Sam-Bodden, Ford]
                    .toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Void> zrange = reactiveCommands.zrange("racer_scores", 0, -1).collectList().doOnNext(result -> {
                System.out.println(result);
                // >>> [Ford, Sam-Bodden, Norem, Royce, Castilla, Prickett]
            }).flatMap(v -> reactiveCommands.zrange("racer_scores", ZRange.byIndex(0, -1).rev()).collectList()).doOnNext(result -> {
                System.out.println(result);
                // >>> [Prickett, Castilla, Royce, Norem, Sam-Bodden, Ford]
            }).then();
```

##### Java (Synchronous - Jedis)

```java
    List<String> res4 = jedis.zrange("racer_scores", 0, -1);
    System.out.println(res4); // >>> [Ford, Sam-Bodden, Norem, Royce, Castil, Castilla, Prickett]

    List<String> res5 = jedis.zrange("racer_scores", ZRangeParams.zrangeParams(0, -1).rev());
    System.out.println(res5); // >>> [Prickett, Castilla, Castil, Royce, Norem, Sam-Bodden, Ford]
```

##### JavaScript (Node.js)

```javascript
const res4 = await client.zRange('racer_scores', 0, -1);
console.log(res4);  // >>> ['Ford', 'Sam-Bodden', 'Norem', 'Royce', 'Castilla', 'Prickett']
```

##### PHP

```php
        $res4 = $r->zrange('racer_scores', 0, -1);
        echo json_encode($res4) . PHP_EOL;
        // >>> ["Ford","Sam-Bodden","Norem","Royce","Castilla","Prickett"]

        $res5 = $r->zrevrange('racer_scores', 0, -1);
        echo json_encode($res5) . PHP_EOL;
        // >>> ["Prickett","Castilla","Royce","Norem","Sam-Bodden","Ford"]
```

##### Python

```python
res4 = r.zrange("racer_scores", 0, -1)
print(res4)  # >>> ['Ford', 'Sam-Bodden', 'Norem', 'Royce', 'Castilla', 'Prickett']

res5 = r.zrevrange("racer_scores", 0, -1)
print(res5)  # >>> ['Prickett', 'Castilla', 'Royce', 'Norem', 'Sam-Bodden', 'Ford']
```

##### Ruby

```ruby
res4 = r.zrange('racer_scores', 0, -1)
puts res4.inspect # >>> ["Ford", "Sam-Bodden", "Norem", "Royce", "Castilla", "Prickett"]

res5 = r.zrange('racer_scores', 0, -1, rev: true)
puts res5.inspect # >>> ["Prickett", "Castilla", "Royce", "Norem", "Sam-Bodden", "Ford"]
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.zrange("racer_scores", 0, -1).await {
            let res: Vec<String> = res;
            println!("{res:?}");
            // >>> ["Ford", "Sam-Bodden", "Norem", "Royce", "Castilla", "Prickett"]
        }

        if let Ok(res) = r.zrevrange("racer_scores", 0, -1).await {
            let res: Vec<String> = res;
            println!("{res:?}");
            // >>> ["Prickett", "Castilla", "Royce", "Norem", "Sam-Bodden", "Ford"]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.zrange("racer_scores", 0, -1) {
            let res: Vec<String> = res;
            println!("{res:?}");
            // >>> ["Ford", "Sam-Bodden", "Norem", "Royce", "Castilla", "Prickett"]
        }

        if let Ok(res) = r.zrevrange("racer_scores", 0, -1) {
            let res: Vec<String> = res;
            println!("{res:?}");
            // >>> ["Prickett", "Castilla", "Royce", "Norem", "Sam-Bodden", "Ford"]
        }
```



Lưu ý: 0 và -1 nghĩa là từ phần tử có index 0 tới phần tử cuối cùng (-1 ở đây hoạt động giống như trong lệnh [`LRANGE`](https://redis.io/docs/latest/commands/lrange)).

Cũng có thể trả về cả score, bằng đối số `WITHSCORES`:

*Lấy member kèm score bằng WITHSCORES khi bạn cần cả member lẫn giá trị score đi kèm*

**Dựa trên (Builds upon):** zrange

**Lệnh (Commands):** ZRANGE

**Độ phức tạp (Complexity):**
- ZRANGE: O(log(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> ZRANGE racer_scores 0 -1 withscores
 1) "Ford"
 2) "6"
 3) "Sam-Bodden"
 4) "8"
 5) "Norem"
 6) "10"
 7) "Royce"
 8) "10"
 9) "Castilla"
10) "12"
11) "Prickett"
12) "14"
```

##### C#

```csharp
        SortedSetEntry[] res6 = db.SortedSetRangeByRankWithScores("racer_scores", 0, -1);
        Console.WriteLine(string.Join(", ", res6)); // >>> Ford: 6, Sam-Bodden: 8, Norem: 10, Royce: 10, Castilla: 12, Prickett: 14
```

##### Go

```go
	res6, err := rdb.ZRangeWithScores(ctx, "racer_scores", 0, -1).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res6)
	// >>> [{6 Ford} {8 Sam-Bodden} {10 Norem} {10 Royce} {12 Castilla} {14 Prickett}]
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> zrangeWithScores = asyncCommands.zrangeWithScores("racer_scores", 0, -1)
                    .thenAccept(System.out::println)
                    // >>> [ScoredValue[6.000000, Ford], ScoredValue[8.000000, Sam-Bodden]...
                    .toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Void> zrangeWithScores = reactiveCommands.zrangeWithScores("racer_scores", 0, -1).collectList()
                    .doOnNext(result -> {
                        System.out.println(result);
                        // >>> [ScoredValue[6.000000, Ford], ScoredValue[8.000000, Sam-Bodden]...
                    }).then();
```

##### Java (Synchronous - Jedis)

```java
    List<Tuple> res6 = jedis.zrangeWithScores("racer_scores", 0, -1);
    System.out.println(res6); // >>> [[Ford,6.0], [Sam-Bodden,8.0], [Norem,10.0], [Royce,10.0], [Castil,12.0], [Castilla,12.0], [Prickett,14.0]]
```

##### JavaScript (Node.js)

```javascript
const res6 = await client.zRangeWithScores('racer_scores', 0, -1);
console.log(res6);
// >>> [
//       { value: 'Ford', score: 6 }, { value: 'Sam-Bodden', score: 8 },
//       { value: 'Norem', score: 10 }, { value: 'Royce', score: 10 },
//       { value: 'Castilla', score: 12 }, { value: 'Prickett', score: 14 }
// ]
```

##### PHP

```php
        $res6 = $r->zrange('racer_scores', 0, -1,[
            'withscores' => true,
        ]);
        echo json_encode($res6) . PHP_EOL;
        // >>> {"Ford":"6","Sam-Bodden":"8","Norem":"10","Royce":"10","Castilla":"12","Prickett":"14"}
```

##### Python

```python
res6 = r.zrange("racer_scores", 0, -1, withscores=True)
print(
    res6
)
# >>> [
#       ('Ford', 6.0), ('Sam-Bodden', 8.0), ('Norem', 10.0), ('Royce', 10.0),
#       ('Castilla', 12.0), ('Prickett', 14.0)
# ]
```

##### Ruby

```ruby
res6 = r.zrange('racer_scores', 0, -1, with_scores: true)
puts res6.inspect
# >>> [["Ford", 6.0], ["Sam-Bodden", 8.0], ["Norem", 10.0], ["Royce", 10.0],
#  ["Castilla", 12.0], ["Prickett", 14.0]]
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.zrange_withscores("racer_scores", 0, -1).await {
            let res: Vec<(String, f64)> = res;
            println!("{res:?}");
            // >>> [("Ford", 6.0), ("Sam-Bodden", 8.0), ("Norem", 10.0), ("Royce", 10.0), ("Castilla", 12.0), ("Prickett", 14.0)]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.zrange_withscores("racer_scores", 0, -1) {
            let res: Vec<(String, f64)> = res;
            println!("{res:?}");
            // >>> [("Ford", 6.0), ("Sam-Bodden", 8.0), ("Norem", 10.0), ("Royce", 10.0), ("Castilla", 12.0), ("Prickett", 14.0)]
        }
```



## Thao tác trên các khoảng (Operating on ranges)

Sorted set còn mạnh hơn thế. Chúng có thể thao tác trên các khoảng. Hãy lấy tất cả tay đua có từ 10 điểm trở xuống. Ta dùng lệnh [`ZRANGE`](https://redis.io/docs/latest/commands/zrange) với đối số `BYSCORE` để làm việc này:

*Truy vấn theo khoảng score: Lấy các member nằm trong một khoảng score bằng ZRANGE với BYSCORE khi bạn cần lọc theo giá trị số*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Dựa trên (Builds upon):** zadd

**Lệnh (Commands):** ZRANGE

**Độ phức tạp (Complexity):**
- ZRANGE: O(log(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> ZRANGE racer_scores -inf 10 BYSCORE
1) "Ford"
2) "Sam-Bodden"
3) "Norem"
4) "Royce"
```

##### C#

```csharp
        RedisValue[] res7 = db.SortedSetRangeByScore("racer_scores", double.NegativeInfinity, 10);
        Console.WriteLine(string.Join(", ", res7)); // >>> Ford, Sam-Bodden, Norem, Royce
```

##### Go

```go
	res7, err := rdb.ZRangeArgs(ctx, redis.ZRangeArgs{
		Key:     "racer_scores",
		Start:   "-inf",
		Stop:    10,
		ByScore: true,
	}).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res7)
	// >>> [Ford Sam-Bodden Norem Royce]
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> zrangebyscore = asyncCommands
                    .zrange("racer_scores", ZRange.byScore(Range.create(Double.NEGATIVE_INFINITY, 10)))
                    .thenAccept(System.out::println)
                    // >>> [Ford, Sam-Bodden, Norem, Royce]
                    .toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Void> zrangebyscore = reactiveCommands
                    .zrange("racer_scores", ZRange.byScore(Range.create(Double.NEGATIVE_INFINITY, 10))).collectList().doOnNext(result -> {
                        System.out.println(result); // >>> [Ford, Sam-Bodden, Norem, Royce]
                    }).then();
```

##### Java (Synchronous - Jedis)

```java
    List<String> res7 = jedis.zrange("racer_scores", ZRangeParams.zrangeByScoreParams(Double.NEGATIVE_INFINITY, 10d));
    System.out.println(res7); // >>> [Ford, Sam-Bodden, Norem, Royce]
```

##### JavaScript (Node.js)

```javascript
const res7 = await client.zRange('racer_scores', '-inf', 10, { BY: 'SCORE' });
console.log(res7);  // >>> ['Ford', 'Sam-Bodden', 'Norem', 'Royce']
```

##### PHP

```php
        $res7 = $r->zrangebyscore('racer_scores', '-inf', 10);
        echo json_encode($res7) . PHP_EOL;
        // >>> ["Ford","Sam-Bodden","Norem","Royce"]
```

##### Python

```python
res7 = r.zrange("racer_scores", "-inf", 10, byscore=True)
print(res7)  # >>> ['Ford', 'Sam-Bodden', 'Norem', 'Royce']
```

##### Ruby

```ruby
res7 = r.zrange('racer_scores', '-inf', 10, byscore: true)
puts res7.inspect # >>> ["Ford", "Sam-Bodden", "Norem", "Royce"]
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.zrangebyscore("racer_scores", "-inf", 10).await {
            let res: Vec<String> = res;
            println!("{res:?}"); // >>> ["Ford", "Sam-Bodden", "Norem", "Royce"]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.zrangebyscore("racer_scores", "-inf", 10) {
            let res: Vec<String> = res;
            println!("{res:?}"); // >>> ["Ford", "Sam-Bodden", "Norem", "Royce"]
        }
```



Ta đã yêu cầu Redis trả về tất cả các phần tử có score nằm giữa âm vô cùng và 10 (bao gồm cả hai đầu mút).

Để xoá một phần tử, ta chỉ cần gọi [`ZREM`](https://redis.io/docs/latest/commands/zrem) với tên tay đua. Cũng có thể xoá cả một khoảng phần tử. Hãy xoá tay đua Castilla cùng với tất cả tay đua có ít hơn hẳn 10 điểm:

*Xoá member bằng ZREM cho từng phần tử hoặc ZREMRANGEBYSCORE cho các khoảng score khi bạn cần xoá dữ liệu*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Dựa trên (Builds upon):** zadd

**Lệnh (Commands):** ZREM, ZREMRANGEBYSCORE, ZRANGE

**Độ phức tạp (Complexity):**
- ZREM: O(M*log(N)
- ZREMRANGEBYSCORE: O(log(N)
- ZRANGE: O(log(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> ZREM racer_scores "Castilla"
(integer) 1
> ZREMRANGEBYSCORE racer_scores -inf 9
(integer) 2
> ZRANGE racer_scores 0 -1
1) "Norem"
2) "Royce"
3) "Prickett"
```

##### C#

```csharp
        bool res8 = db.SortedSetRemove("racer_scores", "Castilla");
        Console.WriteLine(res8); // >>> True

        long res9 = db.SortedSetRemoveRangeByScore("racer_scores", double.NegativeInfinity, 9);
        Console.WriteLine(res9); // >>> 2

        RedisValue[] res10 = db.SortedSetRangeByRank("racer_scores", 0, -1);
        Console.WriteLine(string.Join(", ", res10)); // >>> Norem, Royce, Prickett
```

##### Go

```go
	res8, err := rdb.ZRem(ctx, "racer_scores", "Castilla").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res8) // >>> 1

	res9, err := rdb.ZRemRangeByScore(ctx, "racer_scores", "-inf", "9").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res9) // >>> 2

	res10, err := rdb.ZRange(ctx, "racer_scores", 0, -1).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res10)
	// >>> [Norem Royce Prickett]
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> zremrangebyscore = asyncCommands.zrem("racer_scores", "Castilla").thenCompose(res4 -> {
                System.out.println(res4); // >>> 1

                return asyncCommands.zremrangebyscore("racer_scores", Range.create(Double.NEGATIVE_INFINITY, 9));
            }).thenCompose(res5 -> {
                System.out.println(res5); // >>> 2

                return asyncCommands.zrange("racer_scores", 0, -1);
            })
                    .thenAccept(System.out::println)
                    // >>> [Norem, Royce, Prickett]
                    .toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Void> zremrangebyscore = reactiveCommands.zrem("racer_scores", "Castilla").doOnNext(result -> {
                System.out.println(result); // >>> 1
            }).flatMap(v -> reactiveCommands.zremrangebyscore("racer_scores", Range.create(Double.NEGATIVE_INFINITY, 9)))
                    .doOnNext(result -> {
                        System.out.println(result); // >>> 2
                    }).flatMap(v -> reactiveCommands.zrange("racer_scores", 0, -1).collectList()).doOnNext(result -> {
                        System.out.println(result); // >>> [Norem, Royce, Prickett]
                    }).then();
```

##### Java (Synchronous - Jedis)

```java
    long res8 = jedis.zrem("racer_scores", "Castilla");
    System.out.println(res8); // >>> 1

    long res9 = jedis.zremrangeByScore("racer_scores", Double.NEGATIVE_INFINITY, 9d);
    System.out.println(res9); // >>> 2

    List<String> res10 = jedis.zrange("racer_scores", 0, -1);
    System.out.println(res10); // >>> [Norem, Royce, Prickett]
```

##### JavaScript (Node.js)

```javascript
const res8 = await client.zRem('racer_scores', 'Castilla');
console.log(res8);  // >>> 1

const res9 = await client.zRemRangeByScore('racer_scores', '-inf', 9);
console.log(res9);  // >>> 2


const res10 = await client.zRange('racer_scores', 0, -1);
console.log(res10);  // >>> ['Norem', 'Royce', 'Prickett']
```

##### PHP

```php
        $res8 = $r->zrem('racer_scores', 'Castilla');
        echo $res8 . PHP_EOL;
        // >>> 1

        $res9 = $r->zremrangebyscore('racer_scores', '-inf', 9);
        echo $res9 . PHP_EOL;
        // >>> 2

        $res10 = $r->zrange('racer_scores', 0, -1);
        echo json_encode($res10) . PHP_EOL;
        // >>> ["Norem","Royce","Prickett"]
```

##### Python

```python
res8 = r.zrem("racer_scores", "Castilla")
print(res8)  # >>> 1

res9 = r.zremrangebyscore("racer_scores", "-inf", 9)
print(res9)  # >>> 2

res10 = r.zrange("racer_scores", 0, -1)
print(res10)  # >>> ['Norem', 'Royce', 'Prickett']
```

##### Ruby

```ruby
res8 = r.zrem('racer_scores', ['Castilla'])
puts res8 # >>> 1

res9 = r.zremrangebyscore('racer_scores', '-inf', 9)
puts res9 # >>> 2

res10 = r.zrange('racer_scores', 0, -1)
puts res10.inspect # >>> ["Norem", "Royce", "Prickett"]
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.zrem("racer_scores", "Castilla").await {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }

        if let Ok(res) = r.zrembyscore("racer_scores", "-inf", 9).await {
            let res: usize = res;
            println!("{res}"); // >>> 2
        }

        if let Ok(res) = r.zrange("racer_scores", 0, -1).await {
            let res: Vec<String> = res;
            println!("{res:?}"); // >>> ["Norem", "Royce", "Prickett"]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.zrem("racer_scores", "Castilla") {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }

        if let Ok(res) = r.zrembyscore("racer_scores", "-inf", 9) {
            let res: usize = res;
            println!("{res}"); // >>> 2
        }

        if let Ok(res) = r.zrange("racer_scores", 0, -1) {
            let res: Vec<String> = res;
            println!("{res:?}"); // >>> ["Norem", "Royce", "Prickett"]
        }
```



[`ZREMRANGEBYSCORE`](https://redis.io/docs/latest/commands/zremrangebyscore) có lẽ không phải tên lệnh hay nhất, nhưng nó có thể rất hữu ích, và trả về số phần tử đã bị xoá.

Một thao tác cực kỳ hữu ích khác được định nghĩa cho phần tử của sorted set là thao tác lấy thứ hạng (get-rank). Có thể hỏi vị trí của một phần tử trong tập các phần tử đã sắp. Lệnh [`ZREVRANK`](https://redis.io/docs/latest/commands/zrevrank) cũng có sẵn để lấy thứ hạng khi coi các phần tử được sắp theo thứ tự giảm dần.

*Lấy vị trí member: Dùng ZRANK và ZREVRANK để tìm vị trí của một member trong sorted set (hữu ích cho bảng xếp hạng)*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Dựa trên (Builds upon):** zadd

**Lệnh (Commands):** DEL, ZADD, ZRANK, ZREVRANK

**Độ phức tạp (Complexity):**
- DEL: O(N)
- ZADD: O(log(N)
- ZRANK: O(log(N)
- ZREVRANK: O(log(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
# Recreate the three remaining racers so this example runs on its own.
> DEL racer_scores
(integer) 1
> ZADD racer_scores 10 "Norem" 10 "Royce" 14 "Prickett"
(integer) 3
> ZRANK racer_scores "Norem"
(integer) 0
> ZREVRANK racer_scores "Norem"
(integer) 2
```

##### C#

```csharp
        // Recreate the three remaining racers so this example runs on its own.
        db.KeyDelete("racer_scores");
        db.SortedSetAdd("racer_scores", [
            new("Norem", 10),
            new("Royce", 10),
            new("Prickett", 14)
        ]);

        long? res11 = db.SortedSetRank("racer_scores", "Norem");
        Console.WriteLine(res11); // >>> 0

        long? res12 = db.SortedSetRank("racer_scores", "Norem", Order.Descending);
        Console.WriteLine(res12); // >>> 2
```

##### Go

```go
	// Recreate the three remaining racers so this example runs on its own.
	rdb.Del(ctx, "racer_scores")
	rdb.ZAdd(ctx, "racer_scores",
		redis.Z{Member: "Norem", Score: 10},
		redis.Z{Member: "Royce", Score: 10},
		redis.Z{Member: "Prickett", Score: 14},
	)

	res11, err := rdb.ZRank(ctx, "racer_scores", "Norem").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res11) // >>> 0

	res12, err := rdb.ZRevRank(ctx, "racer_scores", "Norem").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res12) // >>> 2
```

##### Java (Asynchronous - Lettuce)

```java
            // Recreate the three remaining racers so this example runs on its own.
            CompletableFuture<Void> zrank = asyncCommands.del("racer_scores")
                    .thenCompose(delRes -> asyncCommands.zadd("racer_scores", ScoredValue.just(10d, "Norem"),
                            ScoredValue.just(10d, "Royce"), ScoredValue.just(14d, "Prickett")))
                    .thenCompose(addRes -> asyncCommands.zrank("racer_scores", "Norem"))
                    .thenCompose(res6 -> {
                        System.out.println(res6); // >>> 0

                        return asyncCommands.zrevrank("racer_scores", "Norem");
                    })
                    .thenAccept(System.out::println) // >>> 2
                    .toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            // Recreate the three remaining racers so this example runs on its own.
            Mono<Void> zrank = reactiveCommands.del("racer_scores")
                    .flatMap(v -> reactiveCommands.zadd("racer_scores", ScoredValue.just(10d, "Norem"),
                            ScoredValue.just(10d, "Royce"), ScoredValue.just(14d, "Prickett")))
                    .flatMap(v -> reactiveCommands.zrank("racer_scores", "Norem")).doOnNext(result -> {
                        System.out.println(result); // >>> 0
                    }).flatMap(v -> reactiveCommands.zrevrank("racer_scores", "Norem")).doOnNext(result -> {
                        System.out.println(result); // >>> 2
                    }).then();
```

##### Java (Synchronous - Jedis)

```java
    // Recreate the three remaining racers so this example runs on its own.
    jedis.del("racer_scores");
    jedis.zadd("racer_scores", new HashMap<String,Double>() {{
      put("Norem", 10d);
      put("Royce", 10d);
      put("Prickett", 14d);
    }});

    long res11 = jedis.zrank("racer_scores", "Norem");
    System.out.println(res11); // >>> 0

    long res12 = jedis.zrevrank("racer_scores", "Norem");
    System.out.println(res12); // >>> 2
```

##### JavaScript (Node.js)

```javascript
// Recreate the three remaining racers so this example runs on its own.
await client.del('racer_scores');
await client.zAdd('racer_scores', [
  { score: 10, value: 'Norem' },
  { score: 10, value: 'Royce' },
  { score: 14, value: 'Prickett' }
]);

const res11 = await client.zRank('racer_scores', 'Norem');
console.log(res11);  // >>> 0

const res12 = await client.zRevRank('racer_scores', 'Norem');
console.log(res12);  // >>> 2
```

##### PHP

```php
        // Recreate the three remaining racers so this example runs on its own.
        $r->del('racer_scores');
        $r->zadd('racer_scores', [
            'Norem' => 10,
            'Royce' => 10,
            'Prickett' => 14,
        ]);

        $res11 = $r->zrank('racer_scores', 'Norem');
        echo $res11 . PHP_EOL;
        // >>> 0

        $res12 = $r->zrevrank('racer_scores', 'Norem');
        echo $res12 . PHP_EOL;
        // >>> 2
```

##### Python

```python
# Recreate the three remaining racers so this example runs on its own.
r.delete("racer_scores")
r.zadd(
    "racer_scores",
    {"Norem": 10, "Royce": 10, "Prickett": 14},
)

res11 = r.zrank("racer_scores", "Norem")
print(res11)  # >>> 0

res12 = r.zrevrank("racer_scores", "Norem")
print(res12)  # >>> 2
```

##### Ruby

```ruby
# Recreate the three remaining racers so this example runs on its own.
r.del('racer_scores')
r.zadd('racer_scores', [[10, 'Norem'], [10, 'Royce'], [14, 'Prickett']])

res11 = r.zrank('racer_scores', 'Norem')
puts res11 # >>> 0

res12 = r.zrevrank('racer_scores', 'Norem')
puts res12 # >>> 2
```

##### Rust (Asynchronous)

```rust
        // Recreate the three remaining racers so this example runs on its own.
        let _: () = r.del("racer_scores").await.expect("Failed to del");
        let _: usize = r
            .zadd_multiple(
                "racer_scores",
                &[(10, "Norem"), (10, "Royce"), (14, "Prickett")],
            )
            .await
            .expect("Failed to zadd");

        if let Ok(res) = r.zrank("racer_scores", "Norem").await {
            let res: Option<usize> = res;
            if let Some(res) = res {
                println!("{res}"); // >>> 0
            }
        }

        if let Ok(res) = r.zrevrank("racer_scores", "Norem").await {
            let res: Option<usize> = res;
            if let Some(res) = res {
                println!("{res}"); // >>> 2
            }
        }
```

##### Rust (Synchronous)

```rust
        // Recreate the three remaining racers so this example runs on its own.
        let _: () = r.del("racer_scores").expect("Failed to del");
        let _: usize = r
            .zadd_multiple(
                "racer_scores",
                &[(10, "Norem"), (10, "Royce"), (14, "Prickett")],
            )
            .expect("Failed to zadd");

        if let Ok(res) = r.zrank("racer_scores", "Norem") {
            let res: Option<usize> = res;
            if let Some(res) = res {
                println!("{res}"); // >>> 0
            }
        }

        if let Ok(res) = r.zrevrank("racer_scores", "Norem") {
            let res: Option<usize> = res;
            if let Some(res) = res {
                println!("{res}"); // >>> 2
            }
        }
```



## Chuyển member giữa các sorted set (Move members between sorted sets)

Kể từ Redis 8.12, dùng [`ZMOVE`](https://redis.io/docs/latest/commands/zmove) để chuyển member giữa các sorted set một cách nguyên tử (atomic) mà vẫn giữ nguyên score:

- `MIN` hoặc `MAX` chuyển các member có score thấp nhất hoặc cao nhất. Thêm `COUNT count` để chuyển nhiều hơn một; không có nó thì chỉ một member được chuyển.
- `BYSCORE score-min score-max` chuyển một khoảng score. Thêm `COUNT count` để giới hạn kích thước lô (batch); không có nó thì mọi member khớp đều được chuyển.

Dùng [`ZMOVEMEMBER`](https://redis.io/docs/latest/commands/zmovemember) với một khối có đếm `MEMBERS num-members member [member ...]` để chuyển các member được chỉ đích danh. Bạn có thể đặt một điều kiện về sự có mặt ở đích `NX` hoặc `XX` trước hoặc sau khối đó. Dùng [`BZMOVE`](https://redis.io/docs/latest/commands/bzmove) để chờ cho tới khi có member có score thấp nhất hoặc cao nhất.

Ví dụ, một consumer có thể nhận (claim) tối đa 500 bookmark được cập nhật trước một mốc thời gian (cutoff) trong khi các writer vẫn tiếp tục cập nhật nguồn:

*Chuyển một khoảng score: Dùng ZMOVE với BYSCORE để nhận một lô member từ sorted set này sang sorted set khác một cách nguyên tử khi bạn cần xử lý chúng mà không mất các cập nhật đồng thời*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Dựa trên (Builds upon):** zadd

**Lệnh (Commands):** DEL, ZADD, ZMOVE, ZRANGE

**Độ phức tạp (Complexity):**
- DEL: O(N)
- ZADD: O(log(N)
- ZMOVE: O(log(N)
- ZRANGE: O(log(N)

**Có sẵn trong (Available in):** Redis CLI, Java (Synchronous - Jedis), PHP

##### Redis CLI

```
> DEL bookmarks:{user:42} batch:{user:42}:001
(integer) 0
> ZADD bookmarks:{user:42} 1699990000 page:1 1699995000 page:2 1700000500 page:3
(integer) 3
> ZMOVE bookmarks:{user:42} batch:{user:42}:001 BYSCORE -inf (1700000000 COUNT 500
1) 1) "page:1"
   2) "1699990000"
2) 1) "page:2"
   2) "1699995000"
> ZRANGE bookmarks:{user:42} 0 -1 WITHSCORES
1) "page:3"
2) "1700000500"
> ZRANGE batch:{user:42}:001 0 -1 WITHSCORES
1) "page:1"
2) "1699990000"
3) "page:2"
4) "1699995000"
```

##### Java (Synchronous - Jedis)

```java
    jedis.del("bookmarks:{user:42}", "batch:{user:42}:001");

    long res21 = jedis.zadd("bookmarks:{user:42}", new HashMap<String, Double>() {{
      put("page:1", 1699990000d);
      put("page:2", 1699995000d);
      put("page:3", 1700000500d);
    }});
    System.out.println(res21); // >>> 3

    List<Tuple> res22 = jedis.zmoveByScore("bookmarks:{user:42}", "batch:{user:42}:001", "-inf", "(1700000000", 500);
    System.out.println(res22); // >>> [[page:1,1.69999E9], [page:2,1.699995E9]]

    List<Tuple> res23 = jedis.zrangeWithScores("bookmarks:{user:42}", 0, -1);
    System.out.println(res23); // >>> [[page:3,1.7000005E9]]

    List<Tuple> res24 = jedis.zrangeWithScores("batch:{user:42}:001", 0, -1);
    System.out.println(res24); // >>> [[page:1,1.69999E9], [page:2,1.699995E9]]
```

##### PHP

```php
        $r->del('bookmarks:{user:42}', 'batch:{user:42}:001');

        $res21 = $r->zadd('bookmarks:{user:42}', [
            'page:1' => 1699990000,
            'page:2' => 1699995000,
            'page:3' => 1700000500,
        ]);
        echo $res21 . PHP_EOL;
        // >>> 3

        $res22 = $r->zmove('bookmarks:{user:42}', 'batch:{user:42}:001', ['-inf', '(1700000000'], 500);
        echo json_encode($res22) . PHP_EOL;
        // >>> {"page:1":1699990000,"page:2":1699995000}

        $res23 = $r->zrange('bookmarks:{user:42}', 0, -1, ['withscores' => true]);
        echo json_encode($res23) . PHP_EOL;
        // >>> {"page:3":"1700000500"}

        $res24 = $r->zrange('batch:{user:42}:001', 0, -1, ['withscores' => true]);
        echo json_encode($res24) . PHP_EOL;
        // >>> {"page:1":"1699990000","page:2":"1699995000"}
```



Dấu `(` làm mốc cutoff trở thành không bao gồm (exclusive). Các member được chọn theo thứ tự score tăng dần, các member bằng score thì theo thứ tự từ điển. Cả ba lệnh chuyển đều trả về một mảng các cặp member/score, lồng nhau kể cả khi chỉ có một member, hoặc null nếu không có gì được chuyển. Khi được chỉ định, `COUNT` phải là số nguyên dương.

Hãy cho mỗi lô một key đích riêng. Xử lý và lưu bền các member của nó, rồi xoá key của lô sau khi thành công. Một cập nhật về sau cho member ở nguồn vẫn nằm lại ở nguồn khi key của lô bị xoá. Việc chuyển không cung cấp xác nhận (acknowledgment), tự động thử lại, hay snapshot của các giá trị lưu ở các key khác; ứng dụng của bạn phải tự khôi phục các lô chưa hoàn tất.

Score ở nguồn của một member được chuyển sẽ ghi đè score của nó nếu member đó đã tồn tại ở đích, trừ khi bạn dùng một điều kiện của `ZMOVEMEMBER` để bỏ qua nó. Các member khác ở đích được giữ nguyên. Trong Redis Open Source Cluster, cả hai key phải cùng một hash slot; hash tag dùng chung `{user:42}` trong ví dụ này đảm bảo điều đó.

## Score theo thứ tự từ điển (Lexicographical scores)

Ở phiên bản Redis 2.8, một tính năng mới được giới thiệu cho phép lấy các khoảng theo thứ tự từ điển, với giả định mọi phần tử trong sorted set đều được chèn với cùng một score giống hệt nhau (các phần tử được so sánh bằng hàm C `memcmp`, nên đảm bảo không có collation, và mọi instance Redis sẽ trả lời cùng một kết quả).

Các lệnh chính để thao tác với các khoảng theo thứ tự từ điển là [`ZRANGE`](https://redis.io/docs/latest/commands/zrange) với đối số `BYLEX` (thêm `REV` để có thứ tự ngược), [`ZREMRANGEBYLEX`](https://redis.io/docs/latest/commands/zremrangebylex) và [`ZLEXCOUNT`](https://redis.io/docs/latest/commands/zlexcount).

Ví dụ, hãy thêm lại danh sách các tay đua nổi tiếng, nhưng lần này dùng score bằng 0 cho mọi phần tử. Ta sẽ thấy rằng do quy tắc sắp thứ tự của sorted set, chúng đã được sắp theo thứ tự từ điển. Dùng [`ZRANGE`](https://redis.io/docs/latest/commands/zrange) với `BYLEX`, ta có thể yêu cầu các khoảng theo thứ tự từ điển:

*Truy vấn theo thứ tự từ điển: Thêm member với score giống nhau và dùng ZRANGE với BYLEX để truy vấn theo khoảng string (cho phép đánh index tổng quát)*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Dựa trên (Builds upon):** zadd

**Lệnh (Commands):** ZADD, ZRANGE

**Độ phức tạp (Complexity):**
- ZADD: O(log(N)
- ZRANGE: O(log(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> ZADD racer_scores 0 "Norem" 0 "Sam-Bodden" 0 "Royce" 0 "Castilla" 0 "Prickett" 0 "Ford"
(integer) 3
> ZRANGE racer_scores 0 -1
1) "Castilla"
2) "Ford"
3) "Norem"
4) "Prickett"
5) "Royce"
6) "Sam-Bodden"
> ZRANGE racer_scores [A [L BYLEX
1) "Castilla"
2) "Ford"
```

##### C#

```csharp
        long res13 = db.SortedSetAdd("racer_scores", [
            new("Norem", 0),
            new("Sam-Bodden", 0),
            new("Royce", 0),
            new("Ford", 0),
            new("Prickett", 0),
            new("Castilla", 0)
        ]);
        Console.WriteLine(res13); // >>> 3

        RedisValue[] res14 = db.SortedSetRangeByRank("racer_scores", 0, -1);
        Console.WriteLine(string.Join(", ", res14)); // >>> Castilla, Ford, Norem, Pricket, Royce, Sam-Bodden

        RedisValue[] res15 = db.SortedSetRangeByValue("racer_scores", "A", "L", Exclude.None);
        Console.WriteLine(string.Join(", ", res15)); // >>> Castilla, Ford
```

##### Go

```go
	res13, err := rdb.ZAdd(ctx, "racer_scores",
		redis.Z{Member: "Norem", Score: 0},
		redis.Z{Member: "Sam-Bodden", Score: 0},
		redis.Z{Member: "Royce", Score: 0},
		redis.Z{Member: "Ford", Score: 0},
		redis.Z{Member: "Prickett", Score: 0},
		redis.Z{Member: "Castilla", Score: 0},
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res13) // >>> 3

	res14, err := rdb.ZRange(ctx, "racer_scores", 0, -1).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res14)
	// >>> [Castilla Ford Norem Prickett Royce Sam-Bodden]

	res15, err := rdb.ZRangeArgs(ctx, redis.ZRangeArgs{
		Key:   "racer_scores",
		Start: "[A",
		Stop:  "[L",
		ByLex: true,
	}).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res15) // >>> [Castilla Ford]
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> zaddLex = asyncCommands.zadd("racer_scores", ScoredValue.just(0d, "Norem"),
                    ScoredValue.just(0d, "Sam-Bodden"), ScoredValue.just(0d, "Royce"), ScoredValue.just(0d, "Castilla"),
                    ScoredValue.just(0d, "Prickett"), ScoredValue.just(0d, "Ford")).thenCompose(res7 -> {
                        System.out.println(res7); // >>> 3

                        return asyncCommands.zrange("racer_scores", 0, -1);
                    }).thenCompose(res8 -> {
                        System.out.println(res8);
                        // >>> [Castilla, Ford, Norem, Prickett, Royce, Sam-Bodden]

                        return asyncCommands.zrange("racer_scores", ZRange.byLex(Range.create("A", "L")));
                    })
                    .thenAccept(System.out::println)
                    // >>> [Castilla, Ford]
                    .toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Void> zaddLex = reactiveCommands
                    .zadd("racer_scores", ScoredValue.just(0d, "Norem"), ScoredValue.just(0d, "Sam-Bodden"),
                            ScoredValue.just(0d, "Royce"), ScoredValue.just(0d, "Castilla"),
                            ScoredValue.just(0d, "Prickett"), ScoredValue.just(0d, "Ford"))
                    .doOnNext(result -> {
                        System.out.println(result); // >>> 3
                    }).flatMap(v -> reactiveCommands.zrange("racer_scores", 0, -1).collectList()).doOnNext(result -> {
                        System.out.println(result);
                        // >>> [Castilla, Ford, Norem, Prickett, Royce, Sam-Bodden]
                    }).flatMap(v -> reactiveCommands.zrange("racer_scores", ZRange.byLex(Range.create("A", "L"))).collectList())
                    .doOnNext(result -> {
                        System.out.println(result); // >>> [Castilla, Ford]
                    }).then();
```

##### Java (Synchronous - Jedis)

```java
    long res13 = jedis.zadd("racer_scores", new HashMap<String,Double>() {{
      put("Norem", 0d);
      put("Sam-Bodden", 0d);
      put("Royce", 0d);
      put("Ford", 0d);
      put("Prickett", 0d);
      put("Castilla", 0d);
    }});
    System.out.println(res13); // >>> 3

    List<String> res14 = jedis.zrange("racer_scores", 0, -1);
    System.out.println(res14); // >>> [Castilla, Ford, Norem, Prickett, Royce, Sam-Bodden]

    List<String> res15 = jedis.zrange("racer_scores", ZRangeParams.zrangeByLexParams("[A", "[L"));
    System.out.println(res15); // >>> [Castilla, Ford]
```

##### JavaScript (Node.js)

```javascript
const res13 = await client.zAdd('racer_scores', [
  { score: 0, value: 'Norem' },
  { score: 0, value: 'Sam-Bodden' },
  { score: 0, value: 'Royce' },
  { score: 0, value: 'Ford' },
  { score: 0, value: 'Prickett' },
  { score: 0, value: 'Castilla' }
]);
console.log(res13);  // >>> 3


const res14 = await client.zRange('racer_scores', 0, -1);
console.log(res14);  // >>> ['Castilla', 'Ford', 'Norem', 'Prickett', 'Royce', 'Sam-Bodden']

const res15 = await client.zRange('racer_scores', '[A', '[L', { BY: 'LEX' });
console.log(res15);  // >>> ['Castilla', 'Ford']
```

##### PHP

```php
        $res13 = $r->zadd('racer_scores', [
            'Norem' => 0,
            'Sam-Bodden' => 0,
            'Royce' => 0,
            'Ford' => 0,
            'Prickett' => 0,
            'Castilla' => 0,
        ]);
        echo $res13 . PHP_EOL;
        // >>> 3

        $res14 = $r->zrange('racer_scores', 0, -1);
        echo json_encode($res14) . PHP_EOL;
        // >>> ["Castilla","Ford","Norem","Prickett","Royce","Sam-Bodden"]

        $res15 = $r->zrangebylex('racer_scores', '[A', '[L');
        echo json_encode($res15) . PHP_EOL;
        // >>> ["Castilla","Ford"]
```

##### Python

```python
res13 = r.zadd(
    "racer_scores",
    {
        "Norem": 0,
        "Sam-Bodden": 0,
        "Royce": 0,
        "Ford": 0,
        "Prickett": 0,
        "Castilla": 0,
    },
)
print(res13)  # >>> 3

res14 = r.zrange("racer_scores", 0, -1)
print(res14)  # >>> ['Castilla', 'Ford', 'Norem', 'Prickett', 'Royce', 'Sam-Bodden']

res15 = r.zrange("racer_scores", "[A", "[L", bylex=True)
print(res15)  # >>> ['Castilla', 'Ford']
```

##### Ruby

```ruby
res13 = r.zadd('racer_scores', [
  [0, 'Norem'],
  [0, 'Sam-Bodden'],
  [0, 'Royce'],
  [0, 'Ford'],
  [0, 'Prickett'],
  [0, 'Castilla']
])
puts res13 # >>> 3

res14 = r.zrange('racer_scores', 0, -1)
puts res14.inspect # >>> ["Castilla", "Ford", "Norem", "Prickett", "Royce", "Sam-Bodden"]

res15 = r.zrange('racer_scores', '[A', '[L', bylex: true)
puts res15.inspect # >>> ["Castilla", "Ford"]
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r
            .zadd_multiple(
                "racer_scores",
                &[
                    (0, "Norem"),
                    (0, "Sam-Bodden"),
                    (0, "Royce"),
                    (0, "Ford"),
                    (0, "Prickett"),
                    (0, "Castilla"),
                ],
            )
            .await
        {
            let res: usize = res;
            println!("{res}"); // >>> 3
        }

        if let Ok(res) = r.zrange("racer_scores", 0, -1).await {
            let res: Vec<String> = res;
            println!("{res:?}");
            // >>> ["Castilla", "Ford", "Norem", "Prickett", "Royce", "Sam-Bodden"]
        }

        if let Ok(res) = r.zrangebylex("racer_scores", "[A", "[L").await {
            let res: Vec<String> = res;
            println!("{res:?}"); // >>> ["Castilla", "Ford"]
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.zadd_multiple(
            "racer_scores",
            &[
                (0, "Norem"),
                (0, "Sam-Bodden"),
                (0, "Royce"),
                (0, "Ford"),
                (0, "Prickett"),
                (0, "Castilla"),
            ],
        ) {
            let res: usize = res;
            println!("{res}"); // >>> 3
        }

        if let Ok(res) = r.zrange("racer_scores", 0, -1) {
            let res: Vec<String> = res;
            println!("{res:?}");
            // >>> ["Castilla", "Ford", "Norem", "Prickett", "Royce", "Sam-Bodden"]
        }

        if let Ok(res) = r.zrangebylex("racer_scores", "[A", "[L") {
            let res: Vec<String> = res;
            println!("{res:?}"); // >>> ["Castilla", "Ford"]
        }
```



Các khoảng có thể bao gồm hoặc không bao gồm đầu mút (tùy theo ký tự đầu tiên), ngoài ra dương vô cùng và âm vô cùng của string được chỉ định lần lượt bằng string `+` và `-`. Xem tài liệu để biết thêm thông tin.

Tính năng này quan trọng vì nó cho phép ta dùng sorted set như một index tổng quát. Ví dụ, nếu bạn muốn đánh index các phần tử theo một số nguyên không dấu 128-bit, tất cả những gì bạn cần làm là thêm các phần tử vào một sorted set với cùng một score (ví dụ 0) nhưng có một tiền tố 16 byte gồm **số 128 bit ở dạng big endian**. Vì các số ở dạng big endian, khi được sắp theo thứ tự từ điển (theo thứ tự byte thô), thực ra cũng được sắp theo giá trị số, nên bạn có thể yêu cầu các khoảng trong không gian 128 bit, và lấy giá trị của phần tử sau khi bỏ tiền tố

Cập nhật score: bảng xếp hạng (Updating the score: leaderboards)
---

Một ghi chú cuối về sorted set trước khi chuyển sang chủ đề tiếp theo. Score của sorted set có thể được cập nhật bất cứ lúc nào. Chỉ cần gọi [`ZADD`](https://redis.io/docs/latest/commands/zadd) với một phần tử đã có trong sorted set là sẽ cập nhật score (và vị trí) của nó với độ phức tạp thời gian O(log(N)). Do đó, sorted set phù hợp khi có rất nhiều cập nhật.

Nhờ đặc điểm này, một use case phổ biến là bảng xếp hạng. Ứng dụng điển hình là một game Facebook, nơi bạn kết hợp khả năng lấy user được sắp theo điểm cao, cộng với thao tác lấy thứ hạng, để hiển thị top-N user và thứ hạng của user trên bảng xếp hạng (ví dụ: "bạn có điểm cao thứ #4932 ở đây").

* Có hai cách dùng sorted set để biểu diễn bảng xếp hạng. Nếu biết điểm mới của một tay đua, ta có thể cập nhật trực tiếp bằng lệnh [`ZADD`](https://redis.io/docs/latest/commands/zadd). Còn nếu muốn cộng thêm điểm vào điểm hiện có, ta có thể dùng lệnh [`ZINCRBY`](https://redis.io/docs/latest/commands/zincrby).
*Pattern thực tế: Dùng ZADD để đặt score và ZINCRBY để tăng score khi bạn cần cập nhật bảng xếp hạng bằng các thao tác nguyên tử*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Dựa trên (Builds upon):** zadd

**Lệnh (Commands):** ZADD, ZINCRBY

**Độ phức tạp (Complexity):**
- ZADD: O(log(N)
- ZINCRBY: O(log(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> ZADD racer_scores 100 "Wood"
(integer) 1
> ZADD racer_scores 100 "Henshaw"
(integer) 1
> ZADD racer_scores 150 "Henshaw"
(integer) 0
> ZINCRBY racer_scores 50 "Wood"
"150"
> ZINCRBY racer_scores 50 "Henshaw"
"200"
```

##### C#

```csharp
        bool res16 = db.SortedSetAdd("racer_scores", "Wood", 100);
        Console.WriteLine(res16); // >>> True

        bool res17 = db.SortedSetAdd("racer_scores", "Henshaw", 100);
        Console.WriteLine(res17); // >>> True

        bool res18 = db.SortedSetAdd("racer_scores", "Henshaw", 150);
        Console.WriteLine(res18); // >>> False

        double res19 = db.SortedSetIncrement("racer_scores", "Wood", 50);
        Console.WriteLine(res19); // >>> 150.0

        double res20 = db.SortedSetIncrement("racer_scores", "Henshaw", 50);
        Console.WriteLine(res20); // >>> 200.0
```

##### Go

```go
	res16, err := rdb.ZAdd(ctx, "racer_scores",
		redis.Z{Member: "Wood", Score: 100},
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res16) // >>> 1

	res17, err := rdb.ZAdd(ctx, "racer_scores",
		redis.Z{Member: "Henshaw", Score: 100},
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res17) // >>> 1

	res18, err := rdb.ZAdd(ctx, "racer_scores",
		redis.Z{Member: "Henshaw", Score: 150},
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res18) // >>> 0

	res19, err := rdb.ZIncrBy(ctx, "racer_scores", 50, "Wood").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res19) // >>> 150

	res20, err := rdb.ZIncrBy(ctx, "racer_scores", 50, "Henshaw").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res20) // >>> 200
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> leaderboard = asyncCommands.zadd("racer_scores", ScoredValue.just(100, "Wood"))
                    .thenCompose(res9 -> {
                        System.out.println(res9); // >>> 1

                        return asyncCommands.zadd("racer_scores", ScoredValue.just(100, "Henshaw"));
                    }).thenCompose(res10 -> {
                        System.out.println(res10); // >>> 1

                        return asyncCommands.zadd("racer_scores", ScoredValue.just(150, "Henshaw"));
                    }).thenCompose(res11 -> {
                        System.out.println(res11); // >>> 0

                        return asyncCommands.zincrby("racer_scores", 50, "Wood");
                    }).thenCompose(res12 -> {
                        System.out.println(res12); // >>> 150

                        return asyncCommands.zincrby("racer_scores", 50, "Henshaw");
                    })
                    .thenAccept(System.out::println) // >>> 200
                    .toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Void> leaderboard = reactiveCommands.zadd("racer_scores", ScoredValue.just(100, "Wood"))
                    .doOnNext(result -> {
                        System.out.println(result); // >>> 1
                    }).flatMap(v -> reactiveCommands.zadd("racer_scores", ScoredValue.just(100, "Henshaw")))
                    .doOnNext(result -> {
                        System.out.println(result); // >>> 1
                    }).flatMap(v -> reactiveCommands.zadd("racer_scores", ScoredValue.just(150, "Henshaw")))
                    .doOnNext(result -> {
                        System.out.println(result); // >>> 0
                    }).flatMap(v -> reactiveCommands.zincrby("racer_scores", 50, "Wood")).doOnNext(result -> {
                        System.out.println(result); // >>> 150
                    }).flatMap(v -> reactiveCommands.zincrby("racer_scores", 50, "Henshaw")).doOnNext(result -> {
                        System.out.println(result); // >>> 200
                    }).then();
```

##### Java (Synchronous - Jedis)

```java
    long res16 = jedis.zadd("racer_scores", 100d, "Wood");
    System.out.println(res16); // >>> 1

    long res17 = jedis.zadd("racer_scores", 100d, "Henshaw");
    System.out.println(res17); // >>> 1

    long res18 = jedis.zadd("racer_scores", 150d, "Henshaw");
    System.out.println(res18); // >>> 0

    double res19 = jedis.zincrby("racer_scores", 50d, "Wood");
    System.out.println(res19); // >>> 150.0

    double res20 = jedis.zincrby("racer_scores", 50d, "Henshaw");
    System.out.println(res20); // >>> 200.0
```

##### JavaScript (Node.js)

```javascript
const res16 = await client.zAdd('racer_scores', { score: 100, value: 'Wood' });
console.log(res16);  // >>> 1

const res17 = await client.zAdd('racer_scores', { score: 100, value: 'Henshaw' });
console.log(res17);  // >>> 1

const res18 = await client.zAdd('racer_scores', { score: 150, value: 'Henshaw' }, { nx: true });
console.log(res18);  // >>> 0

const res19 = await client.zIncrBy('racer_scores', 50, 'Wood');
console.log(res19);  // >>> 150.0

const res20 = await client.zIncrBy('racer_scores', 50, 'Henshaw');
console.log(res20);  // >>> 200.0
```

##### PHP

```php
        $res16 = $r->zadd('racer_scores', ['Wood' => 100]);
        echo $res16 . PHP_EOL;
        // >>> 1

        $res17 = $r->zadd('racer_scores', ['Henshaw' => 100]);
        echo $res17 . PHP_EOL;
        // >>> 1

        $res18 = $r->zadd('racer_scores', ['Henshaw' => 150]);
        echo $res18 . PHP_EOL;
        // >>> 0

        $res19 = $r->zincrby('racer_scores', 50, 'Wood');
        echo $res19 . PHP_EOL;
        // >>> 150

        $res20 = $r->zincrby('racer_scores', 50, 'Henshaw');
        echo $res20 . PHP_EOL;
        // >>> 200
```

##### Python

```python
res16 = r.zadd("racer_scores", {"Wood": 100})
print(res16)  # >>> 1

res17 = r.zadd("racer_scores", {"Henshaw": 100})
print(res17)  # >>> 1

res18 = r.zadd("racer_scores", {"Henshaw": 150})
print(res18)  # >>> 0

res19 = r.zincrby("racer_scores", 50, "Wood")
print(res19)  # >>> 150.0

res20 = r.zincrby("racer_scores", 50, "Henshaw")
print(res20)  # >>> 200.0
```

##### Ruby

```ruby
res16 = r.zadd('racer_scores', [[100, 'Wood']])
puts res16 # >>> 1

res17 = r.zadd('racer_scores', [[100, 'Henshaw']])
puts res17 # >>> 1

res18 = r.zadd('racer_scores', [[150, 'Henshaw']])
puts res18 # >>> 0

res19 = r.zincrby('racer_scores', 50, 'Wood')
puts res19 # >>> 150.0

res20 = r.zincrby('racer_scores', 50, 'Henshaw')
puts res20 # >>> 200.0
```

##### Rust (Asynchronous)

```rust
        if let Ok(res) = r.zadd("racer_scores", "Wood", 100).await {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }

        if let Ok(res) = r.zadd("racer_scores", "Henshaw", 100).await {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }

        if let Ok(res) = r.zadd("racer_scores", "Henshaw", 150).await {
            let res: usize = res;
            println!("{res}"); // >>> 0
        }

        if let Ok(res) = r.zincr("racer_scores", "Wood", 50).await {
            let res: f64 = res;
            println!("{res}"); // >>> 150
        }

        if let Ok(res) = r.zincr("racer_scores", "Henshaw", 50).await {
            let res: f64 = res;
            println!("{res}"); // >>> 200
        }
```

##### Rust (Synchronous)

```rust
        if let Ok(res) = r.zadd("racer_scores", "Wood", 100) {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }

        if let Ok(res) = r.zadd("racer_scores", "Henshaw", 100) {
            let res: usize = res;
            println!("{res}"); // >>> 1
        }

        if let Ok(res) = r.zadd("racer_scores", "Henshaw", 150) {
            let res: usize = res;
            println!("{res}"); // >>> 0
        }

        if let Ok(res) = r.zincr("racer_scores", "Wood", 50) {
            let res: f64 = res;
            println!("{res}"); // >>> 150
        }

        if let Ok(res) = r.zincr("racer_scores", "Henshaw", 50) {
            let res: f64 = res;
            println!("{res}"); // >>> 200
        }
```



Bạn sẽ thấy [`ZADD`](https://redis.io/docs/latest/commands/zadd) trả về 0 khi member đã tồn tại (score được cập nhật), còn [`ZINCRBY`](https://redis.io/docs/latest/commands/zincrby) trả về score mới. Score của tay đua Henshaw ban đầu là 100, được đổi thành 150 mà không quan tâm score trước đó là bao nhiêu, rồi được tăng thêm 50 thành 200.

## Hiệu năng (Performance)

Hầu hết các thao tác trên sorted set là O(log(n)), với _n_ là số member.

Hãy thận trọng khi chạy lệnh [`ZRANGE`](https://redis.io/docs/latest/commands/zrange) với lượng giá trị trả về lớn (ví dụ, hàng chục nghìn trở lên).
Độ phức tạp thời gian của lệnh này là O(log(n) + m), với _m_ là số kết quả được trả về.

## Các lựa chọn thay thế (Alternatives)

Redis sorted set đôi khi được dùng để đánh index cho các cấu trúc dữ liệu Redis khác.
Nếu bạn cần đánh index và truy vấn dữ liệu, hãy cân nhắc kiểu dữ liệu [JSON](https://redis.io/docs/latest/develop/data-types/json) và các tính năng [Redis Search](https://redis.io/docs/latest/develop/ai/search-and-query).

## Tìm hiểu thêm (Learn more)

* [Redis Sorted Sets Explained](https://www.youtube.com/watch?v=MUKlxdBQZ7g) là một phần giới thiệu thú vị về sorted set trong Redis.
* [RU101 của Redis University](https://university.redis.com/courses/ru101/) tìm hiểu chi tiết về Redis sorted set.

