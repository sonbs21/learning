# HyperLogLog

> Nguồn: <https://redis.io/docs/latest/develop/data-types/probabilistic/hyperloglogs/>
> HyperLogLog là một cấu trúc dữ liệu xác suất ước lượng cardinality (số phần tử) của một tập hợp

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


### Tóm tắt các lệnh HyperLogLog (HyperLogLog command summary)

**5 lệnh trong nhóm này:**

[Xem tất cả các lệnh hyperloglog](https://redis.io/commands/?group=hyperloglog)

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [PFADD](https://redis.io/commands/pfadd/) | Thêm phần tử vào một key HyperLogLog. Tạo key nếu chưa tồn tại. | O(1) cho mỗi phần tử được thêm. | 2.8.9 |
| [PFCOUNT](https://redis.io/commands/pfcount/) | Trả về cardinality xấp xỉ của (các) tập hợp được quan sát bởi (các) key HyperLogLog. | O(1) với hằng số thời gian trung bình rất nhỏ khi... | 2.8.9 |
| [PFDEBUG](https://redis.io/commands/pfdebug/) | Các lệnh nội bộ để debug giá trị HyperLogLog. | N/A | 2.8.9 |
| [PFMERGE](https://redis.io/commands/pfmerge/) | Gộp một hoặc nhiều giá trị HyperLogLog vào một key duy nhất. | O(N) để gộp N HyperLogLog, nhưng với hằng số cao... | 2.8.9 |
| [PFSELFTEST](https://redis.io/commands/pfselftest/) | Một lệnh nội bộ để kiểm thử giá trị HyperLogLog. | N/A | 2.8.9 |



HyperLogLog là một cấu trúc dữ liệu xác suất ước lượng cardinality (số phần tử phân biệt) của một tập hợp, đánh đổi độ chính xác tuyệt đối để lấy hiệu quả sử dụng bộ nhớ. Bản hiện thực của Redis dùng tối đa 12 KB bộ nhớ và có sai số chuẩn (standard error) 0.81%.

Đếm các phần tử phân biệt (unique) thường đòi hỏi một lượng bộ nhớ
tỷ lệ với số phần tử bạn muốn đếm, vì bạn cần
nhớ các phần tử đã thấy trước đó để tránh
đếm chúng nhiều lần. Tuy nhiên, có một nhóm thuật toán đánh đổi
bộ nhớ lấy độ chính xác: chúng trả về một giá trị ước lượng kèm sai số chuẩn,
mà trong trường hợp bản hiện thực HyperLogLog của Redis là dưới 1%.
Điều kỳ diệu của thuật toán này là bạn không còn cần dùng lượng bộ nhớ
tỷ lệ với số phần tử được đếm nữa, mà thay vào đó có thể dùng
một lượng bộ nhớ không đổi; 12k byte trong trường hợp xấu nhất, hoặc ít hơn nhiều nếu
HyperLogLog của bạn (từ giờ ta sẽ gọi tắt là HLL) mới thấy rất ít phần tử.

HLL trong Redis, dù về mặt kỹ thuật là một cấu trúc dữ liệu khác, được mã hoá
dưới dạng một Redis string, nên bạn có thể gọi [`GET`](https://redis.io/docs/latest/commands/get) để tuần tự hoá (serialize) một HLL, và [`SET`](https://redis.io/docs/latest/commands/set)
để giải tuần tự hoá (deserialize) nó trở lại server.

Về mặt khái niệm, API của HLL giống như dùng Set để làm cùng việc đó. Bạn sẽ
[`SADD`](https://redis.io/docs/latest/commands/sadd) mọi phần tử quan sát được vào một set, và dùng [`SCARD`](https://redis.io/docs/latest/commands/scard) để kiểm tra
số phần tử bên trong set, các phần tử này là duy nhất vì [`SADD`](https://redis.io/docs/latest/commands/sadd) sẽ không
thêm lại một phần tử đã tồn tại.

Dù bạn không thực sự *thêm phần tử* vào HLL, vì cấu trúc dữ liệu này
chỉ chứa một trạng thái không bao gồm các phần tử thực tế, API vẫn
giống vậy:

* Mỗi khi thấy một phần tử mới, bạn thêm nó vào bộ đếm bằng [`PFADD`](https://redis.io/docs/latest/commands/pfadd).
* Khi muốn lấy giá trị xấp xỉ hiện tại của số phần tử phân biệt đã được thêm bằng lệnh [`PFADD`](https://redis.io/docs/latest/commands/pfadd), bạn có thể dùng lệnh [`PFCOUNT`](https://redis.io/docs/latest/commands/pfcount). Nếu cần gộp hai HLL khác nhau, có sẵn lệnh [`PFMERGE`](https://redis.io/docs/latest/commands/pfmerge). Vì HLL cho số đếm xấp xỉ các phần tử phân biệt, kết quả của phép gộp sẽ cho bạn giá trị xấp xỉ của số phần tử phân biệt trên cả hai HLL nguồn.



## Ví dụ (Examples)

*Các thao tác HyperLogLog: Dùng PFADD để thêm phần tử vào HyperLogLog, PFCOUNT để ước lượng cardinality, và PFMERGE để kết hợp các HyperLogLog khi bạn cần ước lượng cardinality một cách tiết kiệm bộ nhớ*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** PFADD, PFCOUNT, PFMERGE

**Độ phức tạp (Complexity):**
- PFADD: O(1)
- PFCOUNT: O(1)
- PFMERGE: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> PFADD bikes Hyperion Deimos Phoebe Quaoar
(integer) 1
> PFCOUNT bikes
(integer) 4
> PFADD commuter_bikes Salacia Mimas Quaoar
(integer) 1
> PFMERGE all_bikes bikes commuter_bikes
OK
> PFCOUNT all_bikes
(integer) 6
```

##### C#

```csharp
        bool res1 = db.HyperLogLogAdd("{bikes}", ["Hyperion", "Deimos", "Phoebe", "Quaoar"]);
        Console.WriteLine(res1);    // >>> True

        long res2 = db.HyperLogLogLength("{bikes}");
        Console.WriteLine(res2);    // >>> 4

        bool res3 = db.HyperLogLogAdd("commuter_{bikes}", ["Salacia", "Mimas", "Quaoar"]);
        Console.WriteLine(res3);    // >>> True

        db.HyperLogLogMerge("all_{bikes}", "{bikes}", "commuter_{bikes}");
        long res4 = db.HyperLogLogLength("all_{bikes}");
        Console.WriteLine(res4);    // >>> 6
```

##### Go

```go
	res1, err := rdb.PFAdd(ctx, "bikes", "Hyperion", "Deimos", "Phoebe", "Quaoar").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res1) // 1

	res2, err := rdb.PFCount(ctx, "bikes").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res2) // 4

	res3, err := rdb.PFAdd(ctx, "commuter_bikes", "Salacia", "Mimas", "Quaoar").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res3) // 1

	res4, err := rdb.PFMerge(ctx, "all_bikes", "bikes", "commuter_bikes").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res4) // OK

	res5, err := rdb.PFCount(ctx, "all_bikes").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res5) // 6
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> pfaddExample = asyncCommands
                    .pfadd("bikes", "Hyperion", "Deimos", "Phoebe", "Quaoar")
                    .thenCompose(res1 -> {
                        System.out.println(res1);
                        // >>> 1
                        return asyncCommands.pfcount("bikes");
                    })
                    .thenCompose(res2 -> {
                        System.out.println(res2);
                        // >>> 4
                        return asyncCommands.pfadd("commuter_bikes", "Salacia", "Mimas", "Quaoar");
                    })
                    .thenCompose(res3 -> {
                        System.out.println(res3);
                        // >>> 1
                        return asyncCommands.pfmerge("all_bikes", "bikes", "commuter_bikes");
                    })
                    .thenCompose(res4 -> {
                        System.out.println(res4);
                        // >>> OK
                        return asyncCommands.pfcount("all_bikes");
                    })
                    .thenAccept(res5 -> {
                        System.out.println(res5);
                        // >>> 6
                    })
                    .toCompletableFuture();

            pfaddExample.join();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Void> pfaddExample = reactiveCommands
                    .pfadd("bikes", "Hyperion", "Deimos", "Phoebe", "Quaoar")
                    .doOnNext(res1 -> {
                        System.out.println(res1);
                        // >>> 1
                    })
                    .then(reactiveCommands.pfcount("bikes"))
                    .doOnNext(res2 -> {
                        System.out.println(res2);
                        // >>> 4
                    })
                    .then(reactiveCommands.pfadd("commuter_bikes", "Salacia", "Mimas", "Quaoar"))
                    .doOnNext(res3 -> {
                        System.out.println(res3);
                        // >>> 1
                    })
                    .then(reactiveCommands.pfmerge("all_bikes", "bikes", "commuter_bikes"))
                    .doOnNext(res4 -> {
                        System.out.println(res4);
                        // >>> OK
                    })
                    .then(reactiveCommands.pfcount("all_bikes"))
                    .doOnNext(res5 -> {
                        System.out.println(res5);
                        // >>> 6
                    })
                    .then();

            pfaddExample.block();
```

##### Java (Synchronous - Jedis)

```java
        long res1 = jedis.pfadd("bikes", "Hyperion", "Deimos", "Phoebe", "Quaoar");
        System.out.println(res1); // >>> 1

        long res2 = jedis.pfcount("bikes");
        System.out.println(res2); // >>> 4

        long res3 = jedis.pfadd("commuter_bikes", "Salacia", "Mimas", "Quaoar");
        System.out.println(res3); // >>> 1

        String res4 = jedis.pfmerge("all_bikes", "bikes", "commuter_bikes");
        System.out.println(res4); // >>> OK


        long res5 = jedis.pfcount("all_bikes");
        System.out.println(res5); // >>> 6
```

##### JavaScript (Node.js)

```javascript
const res1 = await client.pfAdd('bikes', ['Hyperion', 'Deimos', 'Phoebe', 'Quaoar']);
console.log(res1);  // >>> 1

const res2 = await client.pfCount('bikes');
console.log(res2);  // >>> 4

const res3 = await client.pfAdd('commuter_bikes', ['Salacia', 'Mimas', 'Quaoar']);
console.log(res3);  // >>> 1

const res4 = await client.pfMerge('all_bikes', ['bikes', 'commuter_bikes']);
console.log(res4);  // >>> OK

const res5 = await client.pfCount('all_bikes');
console.log(res5);  // >>> 6
```

##### PHP

```php
        $res1 = $r->pfadd('bikes', ['Hyperion', 'Deimos', 'Phoebe', 'Quaoar']);
        echo $res1 . PHP_EOL;
        // >>> 1

        $res2 = $r->pfcount('bikes');
        echo $res2 . PHP_EOL;
        // >>> 4

        $res3 = $r->pfadd('commuter_bikes', ['Salacia', 'Mimas', 'Quaoar']);
        echo $res3 . PHP_EOL;
        // >>> 1

        $res4 = $r->pfmerge('all_bikes', 'bikes', 'commuter_bikes');
        echo $res4 . PHP_EOL;
        // >>> OK

        $res5 = $r->pfcount('all_bikes');
        echo $res5 . PHP_EOL;
        // >>> 6
```

##### Python

```python
res1 = r.pfadd("bikes", "Hyperion", "Deimos", "Phoebe", "Quaoar")
print(res1)  # >>> 1

res2 = r.pfcount("bikes")
print(res2)  # >>> 4

res3 = r.pfadd("commuter_bikes", "Salacia", "Mimas", "Quaoar")
print(res3)  # >>> 1

res4 = r.pfmerge("all_bikes", "bikes", "commuter_bikes")
print(res4)  # >>> True

res5 = r.pfcount("all_bikes")
print(res5)  # >>> 6
```

##### Ruby

```ruby
res1 = r.pfadd('bikes', ['Hyperion', 'Deimos', 'Phoebe', 'Quaoar'])
puts res1 # >>> true

res2 = r.pfcount('bikes')
puts res2 # >>> 4

res3 = r.pfadd('commuter_bikes', ['Salacia', 'Mimas', 'Quaoar'])
puts res3 # >>> true

res4 = r.pfmerge('all_bikes', 'bikes', 'commuter_bikes')
puts res4 # >>> true

res5 = r.pfcount('all_bikes')
puts res5 # >>> 6
```

##### Rust (Asynchronous)

```rust
        let res1: bool = r
            .pfadd("bikes", &["Hyperion", "Deimos", "Phoebe", "Quaoar"])
            .await
            .expect("Failed to add bikes");
        println!("{res1}"); // >>> true

        let res2: usize = r.pfcount("bikes").await.expect("Failed to count bikes");
        println!("{res2}"); // >>> 4

        let res3: bool = r
            .pfadd("commuter_bikes", &["Salacia", "Mimas", "Quaoar"])
            .await
            .expect("Failed to add commuter bikes");
        println!("{res3}"); // >>> true

        let _: () = r
            .pfmerge("all_bikes", &["bikes", "commuter_bikes"])
            .await
            .expect("Failed to merge HyperLogLogs");
        println!("OK"); // >>> OK

        let res5: usize = r
            .pfcount("all_bikes")
            .await
            .expect("Failed to count all bikes");
        println!("{res5}"); // >>> 6

```

##### Rust (Synchronous)

```rust
        let res1: bool = r
            .pfadd("bikes", &["Hyperion", "Deimos", "Phoebe", "Quaoar"])
            .expect("Failed to add bikes");
        println!("{res1}"); // >>> true

        let res2: usize = r.pfcount("bikes").expect("Failed to count bikes");
        println!("{res2}"); // >>> 4

        let res3: bool = r
            .pfadd("commuter_bikes", &["Salacia", "Mimas", "Quaoar"])
            .expect("Failed to add commuter bikes");
        println!("{res3}"); // >>> true

        let _: () = r
            .pfmerge("all_bikes", &["bikes", "commuter_bikes"])
            .expect("Failed to merge HyperLogLogs");
        println!("OK"); // >>> OK

        let res5: usize = r.pfcount("all_bikes").expect("Failed to count all bikes");
        println!("{res5}"); // >>> 6

```



Một số ví dụ use case cho cấu trúc dữ liệu này là đếm số truy vấn phân biệt
mà user thực hiện trong một form tìm kiếm mỗi ngày, số khách truy cập phân biệt của một trang web, và các trường hợp tương tự.

Redis cũng có thể thực hiện phép hợp (union) các HLL, hãy xem
[tài liệu đầy đủ](https://redis.io/commands/?group=hyperloglog) để biết thêm thông tin.

## Các trường hợp sử dụng (Use cases)

**Lượt truy cập phân biệt ẩn danh của một trang web (SaaS, công cụ phân tích) — Anonymous unique visits of a web page (SaaS, analytics tools)**

Ứng dụng này trả lời các câu hỏi:

- Trang này có bao nhiêu lượt truy cập phân biệt trong ngày này?
- Có bao nhiêu user phân biệt đã nghe bài hát này?
- Có bao nhiêu user phân biệt đã xem video này?

> [!NOTE]
>
> Lưu trữ địa chỉ IP hoặc bất kỳ loại định danh cá nhân nào khác là trái luật ở một số quốc gia, điều này khiến việc thống kê khách truy cập phân biệt trên website của bạn trở nên bất khả thi.

Mỗi trang (video/bài hát) mỗi kỳ được tạo một HyperLogLog, và mọi IP/định danh được thêm vào nó ở mỗi lượt truy cập.

## Hiệu năng (Performance)

Ghi ([`PFADD`](https://redis.io/docs/latest/commands/pfadd)) vào và đọc ([`PFCOUNT`](https://redis.io/docs/latest/commands/pfcount)) từ HyperLogLog được thực hiện trong thời gian và không gian hằng số.
Gộp các HLL là O(n), với _n_ là số sketch.

## Giới hạn (Limits)

HyperLogLog có thể ước lượng cardinality của các tập hợp có tới 18,446,744,073,709,551,616 (2^64) phần tử.

## Tìm hiểu thêm (Learn more)

* [Redis new data structure: the HyperLogLog](http://antirez.com/news/75) có rất nhiều chi tiết về cấu trúc dữ liệu này và cách nó được hiện thực trong Redis.
* [Redis HyperLogLog Explained](https://www.youtube.com/watch?v=MunL8nnwscQ) hướng dẫn bạn cách dùng cấu trúc dữ liệu Redis HyperLogLog để xây dựng một bản đồ nhiệt (heat map) lưu lượng truy cập.
