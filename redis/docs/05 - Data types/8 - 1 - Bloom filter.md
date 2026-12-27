# Bloom filter

> Nguồn: <https://redis.io/docs/latest/develop/data-types/probabilistic/bloom-filter/>
> Bloom filter là một cấu trúc dữ liệu xác suất kiểm tra sự có mặt của một phần tử trong một tập hợp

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


### Tóm tắt các lệnh Bloom filter (Bloom filter command summary)

**11 lệnh trong nhóm này:**

[Xem tất cả các lệnh bf](https://redis.io/commands/?group=bf)

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [BF.ADD](https://redis.io/commands/bf.add/) | Thêm một phần tử vào Bloom Filter | O(k) với k là số hàm băm được dùng... | 1.0.0 |
| [BF.CARD](https://redis.io/commands/bf.card/) | Trả về cardinality (số phần tử) của một Bloom filter | O(1) | 2.4.4 |
| [BF.DEBUG](https://redis.io/commands/bf.debug/) | Trả về thông tin debug nội bộ của một Bloom Filter | O(n) với n là số sub-filter | 1.0.0 |
| [BF.EXISTS](https://redis.io/commands/bf.exists/) | Kiểm tra xem một phần tử có tồn tại trong Bloom Filter hay không | O(k) với k là số hàm băm được dùng... | 1.0.0 |
| [BF.INFO](https://redis.io/commands/bf.info/) | Trả về thông tin về một Bloom Filter | O(1) | 1.0.0 |
| [BF.INSERT](https://redis.io/commands/bf.insert/) | Thêm một hoặc nhiều phần tử vào Bloom Filter. Filter sẽ được tạo nếu chưa tồn tại | O(k * n) với k là số hàm băm... | 1.0.0 |
| [BF.LOADCHUNK](https://redis.io/commands/bf.loadchunk/) | Khôi phục một filter đã được lưu trước đó bằng SCANDUMP | O(n) với n là capacity (sức chứa) | 1.0.0 |
| [BF.MADD](https://redis.io/commands/bf.madd/) | Thêm một hoặc nhiều phần tử vào Bloom Filter. Filter sẽ được tạo nếu chưa tồn tại | O(k * n) với k là số hàm băm... | 1.0.0 |
| [BF.MEXISTS](https://redis.io/commands/bf.mexists/) | Kiểm tra xem một hoặc nhiều phần tử có tồn tại trong Bloom Filter hay không | O(k * n) với k là số hàm băm... | 1.0.0 |
| [BF.RESERVE](https://redis.io/commands/bf.reserve/) | Tạo một Bloom Filter mới | O(1) | 1.0.0 |

#### Tóm tắt các lệnh Bloom filter — phần 2 (Bloom filter command summary (part 2))

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [BF.SCANDUMP](https://redis.io/commands/bf.scandump/) | Bắt đầu một lượt lưu tăng dần (incremental save) của bloom filter | O(n) với n là capacity (sức chứa) | 1.0.0 |



Bloom filter là một cấu trúc dữ liệu xác suất trong Redis Open Source, cho phép bạn kiểm tra xem một phần tử có nằm trong một tập hợp hay không bằng một vùng bộ nhớ rất nhỏ với kích thước cố định.

Thay vì lưu tất cả các phần tử của tập hợp, Bloom Filter chỉ lưu dạng biểu diễn đã băm (hashed) của các phần tử, do đó hy sinh một phần độ chính xác. Đổi lại, Bloom Filter rất tiết kiệm bộ nhớ và rất nhanh.

Bloom filter có thể đảm bảo một phần tử *không* có trong tập hợp, nhưng chỉ có thể đưa ra một ước lượng về việc phần tử đó *có* mặt. Vì vậy khi nó trả lời rằng một phần tử không có trong tập hợp (câu trả lời phủ định), bạn có thể chắc chắn điều đó đúng. Nhưng cứ N câu trả lời khẳng định thì sẽ có một câu sai. Dù thoạt nhìn có vẻ lạ, kiểu bất định này vẫn có chỗ đứng trong khoa học máy tính. Có rất nhiều trường hợp mà một câu trả lời phủ định sẽ giúp tránh được các thao tác tốn kém hơn, ví dụ kiểm tra một username đã bị dùng chưa, một thẻ tín dụng đã bị báo mất cắp chưa, một user đã xem một quảng cáo chưa, và nhiều hơn nữa.

## Các trường hợp sử dụng (Use cases)

**Phát hiện gian lận tài chính (tài chính) — Financial fraud detection (finance)**

Ứng dụng này trả lời câu hỏi "User đã từng thanh toán từ địa điểm này chưa?", qua đó kiểm tra hoạt động đáng ngờ trong thói quen mua sắm của user.

Dùng một Bloom filter cho mỗi user, kiểm tra ở mỗi giao dịch. Cho phản hồi cực nhanh (độ trễ cục bộ). Nhân bản (replicate) ở các region khác nhau phòng khi user di chuyển. Tránh suy giảm hiệu năng khi quy mô tăng.

Dùng Redis Bloom filter cho loại ứng dụng này mang lại các lợi ích sau:

- Hoàn tất giao dịch nhanh
- Giảm khả năng giao dịch bị đứt khi mạng bị phân mảnh (network partition) (kết nối chỉ cần giữ mở trong thời gian ngắn hơn)
- Thêm một lớp bảo mật cho cả chủ thẻ tín dụng lẫn nhà bán lẻ

Các câu hỏi khác mà Bloom filter có thể giúp trả lời trong ngành tài chính:

- User đã từng mua hàng trong danh mục sản phẩm/dịch vụ này chưa?
- Có cần bỏ qua một số bước bảo mật khi user mua từ một cửa hàng online đã được xác minh (các nhà bán lẻ lớn như Amazon, Apple app store...) không?
- Thẻ tín dụng này đã bị báo mất/mất cắp chưa? Một lợi ích bổ sung của việc dùng Bloom filter trong trường hợp cuối là các tổ chức tài chính có thể trao đổi danh sách số thẻ bị đánh cắp/bị khoá mà không phải tiết lộ chính các con số đó.

**Đặt quảng cáo (bán lẻ, quảng cáo) — Ad placement (retail, advertising)**

Ứng dụng này trả lời các câu hỏi:

- User đã xem quảng cáo này chưa?
- User đã mua sản phẩm này chưa?

Dùng một Bloom filter cho mỗi user, lưu mọi sản phẩm đã mua. Recommendation engine gợi ý một sản phẩm mới và kiểm tra xem sản phẩm đó có trong Bloom filter của user hay không.

- Nếu không, quảng cáo được hiển thị cho user và sản phẩm được thêm vào Bloom filter.
- Nếu có, quy trình bắt đầu lại và lặp cho tới khi tìm được một sản phẩm không có trong filter.

Dùng Redis Bloom filter cho loại ứng dụng này mang lại các lợi ích sau:

- Cách tiết kiệm chi phí để có trải nghiệm cá nhân hoá gần thời gian thực
- Không cần đầu tư vào hạ tầng đắt đỏ

**Kiểm tra username đã bị dùng chưa (SaaS, nền tảng xuất bản nội dung) — Check if a username is taken (SaaS, content publishing platforms)**

Ứng dụng này trả lời câu hỏi: Username/email/tên miền/slug này đã được dùng chưa?

Dùng một Bloom filter chứa mọi username đã đăng ký. Một user mới gõ username mong muốn. Ứng dụng kiểm tra xem username đó có trong Bloom filter không.

- Nếu không, user được tạo và username được thêm vào Bloom filter.
- Nếu có, ứng dụng có thể chọn hoặc kiểm tra database chính, hoặc từ chối username đó.

Thời gian truy vấn giữ nguyên khi quy mô tăng.

Dùng Redis Bloom filter cho loại ứng dụng này mang lại các lợi ích sau:

- Cách rất nhanh và hiệu quả để thực hiện một thao tác phổ biến
- Không cần đầu tư vào hạ tầng đắt đỏ

## Ví dụ (Example)

Giả sử một nhà sản xuất xe đạp làm ra một triệu loại xe khác nhau và bạn muốn tránh dùng trùng tên model cho các model mới. Bloom filter có thể được dùng để phát hiện trùng lặp. Trong ví dụ dưới đây, bạn sẽ tạo một filter có chỗ cho một triệu entry với tỷ lệ lỗi 0.1%. Thêm một tên model và kiểm tra xem nó có tồn tại không. Sau đó thêm nhiều tên model và kiểm tra xem chúng có tồn tại không.


*Các thao tác Bloom filter: Dùng BF.RESERVE để tạo filter, BF.ADD và BF.MADD để thêm phần tử, và BF.EXISTS và BF.MEXISTS để kiểm tra sự có mặt khi bạn cần kiểm tra thành viên tập hợp theo xác suất một cách tiết kiệm bộ nhớ*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** BF.RESERVE, BF.ADD, BF.EXISTS, BF.MADD, BF.MEXISTS

**Độ phức tạp (Complexity):**
- BF.RESERVE: O(1)
- BF.ADD: O(k)
- BF.EXISTS: O(k)
- BF.MADD: O(k * n)
- BF.MEXISTS: O(k * n)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> BF.RESERVE bikes:models 0.001 1000000
OK
> BF.ADD bikes:models "Smoky Mountain Striker"
(integer) 1
> BF.EXISTS bikes:models "Smoky Mountain Striker"
(integer) 1
> BF.MADD bikes:models "Rocky Mountain Racer" "Cloudy City Cruiser" "Windy City Wippet"
1) (integer) 1
2) (integer) 1
3) (integer) 1
> BF.MEXISTS bikes:models "Rocky Mountain Racer" "Cloudy City Cruiser" "Windy City Wippet"
1) (integer) 1
2) (integer) 1
3) (integer) 1
```

##### C#

```csharp
        bool res1 = db.BF().Reserve("bikes:models", 0.01, 1000);
        Console.WriteLine(res1);    // >>> True

        bool res2 = db.BF().Add("bikes:models", "Smoky Mountain Striker");
        Console.WriteLine(res2);    // >>> True

        bool res3 = db.BF().Exists("bikes:models", "Smoky Mountain Striker");
        Console.WriteLine(res3);    // >>> True

        bool[] res4 = db.BF().MAdd("bikes:models", new RedisValue[]{
            "Rocky Mountain Racer",
            "Cloudy City Cruiser",
            "Windy City Wippet"
        });
        Console.WriteLine(string.Join(", ", res4)); // >>> True, True, True

        bool[] res5 = db.BF().MExists("bikes:models", [
            "Rocky Mountain Racer",
            "Cloudy City Cruiser",
            "Windy City Wippet"
        ]);
        Console.WriteLine(string.Join(", ", res5)); // >>> True, True, True
```

##### Go

```go
	res1, err := rdb.BFReserve(ctx, "bikes:models", 0.01, 1000).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res1) // >>> OK

	res2, err := rdb.BFAdd(ctx, "bikes:models", "Smoky Mountain Striker").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res2) // >>> true

	res3, err := rdb.BFExists(ctx, "bikes:models", "Smoky Mountain Striker").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res3) // >>> true

	res4, err := rdb.BFMAdd(ctx, "bikes:models",
		"Rocky Mountain Racer",
		"Cloudy City Cruiser",
		"Windy City Wippet",
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res4) // >>> [true true true]

	res5, err := rdb.BFMExists(ctx, "bikes:models",
		"Rocky Mountain Racer",
		"Cloudy City Cruiser",
		"Windy City Wippet",
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res5) // >>> [true true true]
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> bloomExample = asyncCommands
                    .bfReserve("bikes:models", 0.01, 1000)
                    .thenCompose(res1 -> {
                        System.out.println(res1);
                        // >>> OK
                        return asyncCommands.bfAdd("bikes:models", "Smoky Mountain Striker");
                    })
                    .thenCompose(res2 -> {
                        System.out.println(res2);
                        // >>> true
                        return asyncCommands.bfExists("bikes:models", "Smoky Mountain Striker");
                    })
                    .thenCompose(res3 -> {
                        System.out.println(res3);
                        // >>> true
                        return asyncCommands.bfMAdd("bikes:models",
                                "Rocky Mountain Racer",
                                "Cloudy City Cruiser",
                                "Windy City Wippet");
                    })
                    .thenCompose(res4 -> {
                        System.out.println(res4);
                        // >>> [true, true, true]
                        return asyncCommands.bfMExists("bikes:models",
                                "Rocky Mountain Racer",
                                "Cloudy City Cruiser",
                                "Windy City Wippet");
                    })
                    .thenAccept(res5 -> {
                        System.out.println(res5);
                        // >>> [true, true, true]
                    })
                    .toCompletableFuture();

            bloomExample.join();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Void> bloomExample = reactiveCommands
                    .bfReserve("bikes:models", 0.01, 1000)
                    .doOnNext(res1 -> {
                        System.out.println(res1);
                        // >>> OK
                    })
                    .then(reactiveCommands.bfAdd("bikes:models", "Smoky Mountain Striker"))
                    .doOnNext(res2 -> {
                        System.out.println(res2);
                        // >>> true
                    })
                    .then(reactiveCommands.bfExists("bikes:models", "Smoky Mountain Striker"))
                    .doOnNext(res3 -> {
                        System.out.println(res3);
                        // >>> true
                    })
                    .thenMany(reactiveCommands.bfMAdd("bikes:models",
                            "Rocky Mountain Racer",
                            "Cloudy City Cruiser",
                            "Windy City Wippet"))
                    .map(Value::getValue)
                    .collectList()
                    .doOnNext(res4 -> {
                        System.out.println(res4);
                        // >>> [true, true, true]
                    })
                    .thenMany(reactiveCommands.bfMExists("bikes:models",
                            "Rocky Mountain Racer",
                            "Cloudy City Cruiser",
                            "Windy City Wippet"))
                    .collectList()
                    .doOnNext(res5 -> {
                        System.out.println(res5);
                        // >>> [true, true, true]
                    })
                    .then();

            bloomExample.block();
```

##### Java (Synchronous - Jedis)

```java
        String res1 = jedis.bfReserve("bikes:models", 0.01, 1000);
        System.out.println(res1); // >>> OK


        boolean res2 = jedis.bfAdd("bikes:models", "Smoky Mountain Striker");
        System.out.println(res2); // >>> True

        boolean res3 = jedis.bfExists("bikes:models", "Smoky Mountain Striker");
        System.out.println(res3); // >>> True

        List<Boolean> res4 = jedis.bfMAdd("bikes:models",
                "Rocky Mountain Racer",
                "Cloudy City Cruiser",
                "Windy City Wippet");
        System.out.println(res4); // >>> [True, True, True]

        List<Boolean> res5 = jedis.bfMExists("bikes:models",
                "Rocky Mountain Racer",
                "Cloudy City Cruiser",
                "Windy City Wippet");
        System.out.println(res5); // >>> [True, True, True]
```

##### JavaScript (Node.js)

```javascript
const res1 = await client.bf.reserve('bikes:models', 0.01, 1000);
console.log(res1);  // >>> OK

const res2 = await client.bf.add('bikes:models', 'Smoky Mountain Striker');
console.log(res2);  // >>> true

const res3 = await client.bf.exists('bikes:models', 'Smoky Mountain Striker');
console.log(res3);  // >>> true

const res4 = await client.bf.mAdd('bikes:models', [
  'Rocky Mountain Racer',
  'Cloudy City Cruiser',
  'Windy City Wippet'
]);
console.log(res4);  // >>> [true, true, true]

const res5 = await client.bf.mExists('bikes:models', [
  'Rocky Mountain Racer',
  'Cloudy City Cruiser',
  'Windy City Wippet'
]);
console.log(res5);  // >>> [true, true, true]
```

##### PHP

```php
        $res1 = $r->bfreserve('bikes:models', 0.01, 1000);
        echo $res1 . PHP_EOL;
        // >>> OK

        $res2 = $r->bfadd('bikes:models', 'Smoky Mountain Striker');
        echo $res2 . PHP_EOL;
        // >>> 1

        $res3 = $r->bfexists('bikes:models', 'Smoky Mountain Striker');
        echo $res3 . PHP_EOL;
        // >>> 1

        $res4 = $r->bfmadd(
            'bikes:models',
            'Rocky Mountain Racer',
            'Cloudy City Cruiser',
            'Windy City Wippet'
        );
        echo json_encode($res4) . PHP_EOL;
        // >>> [1,1,1]

        $res5 = $r->bfmexists(
            'bikes:models',
            'Rocky Mountain Racer',
            'Cloudy City Cruiser',
            'Windy City Wippet'
        );
        echo json_encode($res5) . PHP_EOL;
        // >>> [1,1,1]
```

##### Python

```python
res1 = r.bf().reserve("bikes:models", 0.01, 1000)
print(res1)  # >>> True

res2 = r.bf().add("bikes:models", "Smoky Mountain Striker")
print(res2)  # >>> True

res3 = r.bf().exists("bikes:models", "Smoky Mountain Striker")
print(res3)  # >>> True

res4 = r.bf().madd(
    "bikes:models",
    "Rocky Mountain Racer",
    "Cloudy City Cruiser",
    "Windy City Wippet",
)
print(res4)  # >>> [True, True, True]

res5 = r.bf().mexists(
    "bikes:models",
    "Rocky Mountain Racer",
    "Cloudy City Cruiser",
    "Windy City Wippet",
)
print(res5)  # >>> [True, True, True]
```

##### Rust (Asynchronous)

```rust
        let _: () = r
            .bf_reserve("bikes:models", 0.001, 1_000_000)
            .await
            .expect("Failed to reserve Bloom filter");
        println!("OK"); // >>> OK

        let res1: bool = r
            .bf_add("bikes:models", "Smoky Mountain Striker")
            .await
            .expect("Failed to add item to Bloom filter");
        println!("{res1}"); // >>> true

        let res2: bool = r
            .bf_exists("bikes:models", "Smoky Mountain Striker")
            .await
            .expect("Failed to check item in Bloom filter");
        println!("{res2}"); // >>> true

        let res3: Vec<bool> = r
            .bf_madd(
                "bikes:models",
                &[
                    "Rocky Mountain Racer",
                    "Cloudy City Cruiser",
                    "Windy City Wippet",
                ],
            )
            .await
            .expect("Failed to add items to Bloom filter");
        println!("{res3:?}"); // >>> [true, true, true]

        let res4: Vec<bool> = r
            .bf_mexists(
                "bikes:models",
                &[
                    "Rocky Mountain Racer",
                    "Cloudy City Cruiser",
                    "Windy City Wippet",
                ],
            )
            .await
            .expect("Failed to check items in Bloom filter");
        println!("{res4:?}"); // >>> [true, true, true]
```

##### Rust (Synchronous)

```rust
        let _: () = r
            .bf_reserve("bikes:models", 0.001, 1_000_000)
            .expect("Failed to reserve Bloom filter");
        println!("OK"); // >>> OK

        let res1: bool = r
            .bf_add("bikes:models", "Smoky Mountain Striker")
            .expect("Failed to add item to Bloom filter");
        println!("{res1}"); // >>> true

        let res2: bool = r
            .bf_exists("bikes:models", "Smoky Mountain Striker")
            .expect("Failed to check item in Bloom filter");
        println!("{res2}"); // >>> true

        let res3: Vec<bool> = r
            .bf_madd(
                "bikes:models",
                &[
                    "Rocky Mountain Racer",
                    "Cloudy City Cruiser",
                    "Windy City Wippet",
                ],
            )
            .expect("Failed to add items to Bloom filter");
        println!("{res3:?}"); // >>> [true, true, true]

        let res4: Vec<bool> = r
            .bf_mexists(
                "bikes:models",
                &[
                    "Rocky Mountain Racer",
                    "Cloudy City Cruiser",
                    "Windy City Wippet",
                ],
            )
            .expect("Failed to check items in Bloom filter");
        println!("{res4:?}"); // >>> [true, true, true]
```



Lưu ý: luôn có khả năng, kể cả khi chỉ có vài phần tử, xảy ra một false positive (dương tính giả), nghĩa là một phần tử có thể "tồn tại" dù nó chưa từng được thêm vào Bloom filter một cách tường minh. Để hiểu sâu hơn về bản chất xác suất của Bloom filter, hãy xem các bài blog được liệt kê ở cuối trang này.

## Đặt trước Bloom filter (Reserving Bloom filters)
Với Redis Bloom filter, phần lớn việc tính toán kích thước đã được làm sẵn cho bạn:

```
BF.RESERVE {key} {error_rate} {capacity} [EXPANSION expansion] [NONSCALING]
```

#### 1. Tỷ lệ false positive (`error_rate`)
Tỷ lệ là một số thập phân nằm giữa 0 và 1. Ví dụ, với tỷ lệ false positive mong muốn là 0.1% (1 trên 1000), `error_rate` nên được đặt là 0.001.

#### 2. Sức chứa dự kiến (`capacity`)
Đây là tổng số phần tử bạn dự kiến có trong filter. Việc này đơn giản khi bạn có một tập hợp tĩnh, nhưng trở nên khó hơn khi tập hợp tăng dần theo thời gian. Điều quan trọng là phải chọn đúng con số, vì nếu bạn **đặt quá lớn** (oversize) thì sẽ lãng phí bộ nhớ. Nếu bạn **đặt quá nhỏ** (undersize), filter sẽ đầy và một filter mới sẽ phải được xếp chồng lên trên nó (xếp chồng sub-filter — sub-filter stacking). Trong trường hợp một filter gồm nhiều sub-filter xếp chồng lên nhau, độ trễ khi thêm vẫn giữ nguyên, nhưng độ trễ khi kiểm tra sự có mặt sẽ tăng lên. Lý do nằm ở cách việc kiểm tra hoạt động: một lượt kiểm tra thông thường sẽ được thực hiện trước trên filter trên cùng (mới nhất), và nếu nhận câu trả lời phủ định thì kiểm tra tiếp filter kế tiếp, cứ thế. Độ trễ tăng thêm đến từ đó.

#### 3. Mở rộng (`EXPANSION`)
Việc thêm một phần tử vào Bloom filter không bao giờ thất bại vì cấu trúc dữ liệu bị "đầy". Thay vào đó, tỷ lệ lỗi bắt đầu tăng lên. Để giữ tỷ lệ lỗi gần với giá trị đặt lúc khởi tạo filter, Bloom filter sẽ tự động mở rộng (auto-scale), nghĩa là khi đạt tới capacity, một sub-filter bổ sung sẽ được tạo.
 Kích thước của sub-filter mới bằng kích thước của sub-filter cuối cùng nhân với `EXPANSION`. Nếu không biết trước số phần tử sẽ được lưu trong filter, chúng tôi khuyến nghị dùng expansion từ 2 trở lên để giảm số lượng sub-filter. Ngược lại, chúng tôi khuyến nghị dùng expansion bằng 1 để giảm mức tiêu thụ bộ nhớ. Giá trị expansion mặc định là 2.

 Filter sẽ tiếp tục thêm nhiều hàm băm hơn cho mỗi sub-filter mới để giữ được tỷ lệ lỗi mong muốn.

Có thể bạn đang tự hỏi "Tại sao tôi lại tạo một filter nhỏ hơn với tỷ lệ mở rộng cao nếu tôi biết đằng nào nó cũng sẽ mở rộng?"; câu trả lời là: dành cho các trường hợp bạn cần giữ nhiều filter (giả sử mỗi user hoặc mỗi sản phẩm một filter) và phần lớn chúng sẽ vẫn nhỏ, nhưng một số filter có nhiều hoạt động hơn sẽ phải mở rộng.

#### 4. `NONSCALING`
Nếu bạn biết mình sẽ không cần mở rộng, hãy dùng cờ `NONSCALING`, vì như vậy filter sẽ dùng ít hơn một hàm băm. Chỉ cần nhớ rằng nếu bạn chạm tới capacity được gán ban đầu, tỷ lệ lỗi sẽ bắt đầu tăng.


### Tổng kích thước của một Bloom filter (Total size of a Bloom filter)
Bộ nhớ thực tế mà một Bloom filter dùng là một hàm của tỷ lệ lỗi được chọn:

Số hàm băm tối ưu là `ceil(-ln(error_rate) / ln(2))`.

Số bit cần cho mỗi phần tử, với `error_rate` mong muốn và số hàm băm tối ưu, là `-ln(error_rate) / ln(2)^2`. Do đó, số bit cần cho filter là `capacity * -ln(error_rate) / ln(2)^2`.

* Tỷ lệ lỗi **1%** cần 7 hàm băm và 9.585 bit cho mỗi phần tử.
* Tỷ lệ lỗi **0.1%** cần 10 hàm băm và 14.378 bit cho mỗi phần tử.
* Tỷ lệ lỗi **0.01%** cần 14 hàm băm và 19.170 bit cho mỗi phần tử.

Để so sánh, khi dùng một Redis set để kiểm tra thành viên, bộ nhớ cần là:

```
memory_with_sets = capacity*(192b + value)
```

Ví dụ với một tập địa chỉ IP, chúng ta sẽ có khoảng 40 byte (320 bit) cho mỗi phần tử — cao hơn đáng kể so với 19.170 bit cần cho một Bloom filter với tỷ lệ false positive 0.01%.


## Bloom so với Cuckoo filter (Bloom vs. Cuckoo filters)
Bloom filter thường thể hiện hiệu năng và khả năng mở rộng tốt hơn khi chèn
phần tử (nên nếu bạn thường xuyên thêm phần tử vào tập dữ liệu, Bloom filter có thể là lựa chọn lý tưởng).
Cuckoo filter nhanh hơn ở thao tác kiểm tra và còn cho phép xoá phần tử.


## Hiệu năng (Performance)

Chèn vào Bloom filter là O(K), với `k` là số hàm băm.

Kiểm tra một phần tử là O(K), hoặc O(K*n) với các filter xếp chồng, trong đó n là số filter được xếp chồng.


## Nguồn học thuật (Academic sources)
- [Space/Time Trade-offs in Hash Coding with Allowable Errors](http://www.dragonwins.com/domains/getteched/bbc/literature/Bloom70.pdf) của Burton H. Bloom.
- [Scalable Bloom Filters](https://gsd.di.uminho.pt/members/cbm/ps/dbloom.pdf)

## Tài liệu tham khảo (References)
### Webinar (Webinars)
1. [Probabilistic Data Structures - The most useful thing in Redis you probably aren't using](https://youtu.be/dq-0xagF7v8?t=102)

### Bài blog (Blog posts)
1. [RedisBloom Quick Start Tutorial](https://docs.redis.com/latest/modules/redisbloom/redisbloom-quickstart/)
1. [Developing with Bloom Filters](https://redis.io/blog/bloom-filter/)
1. [RedisBloom on Redis Software](https://redis.com/redis-enterprise/redis-bloom/)
1. [Probably and No: Redis, RedisBloom, and Bloom Filters](https://redis.com/blog/redis-redisbloom-bloom-filters/)
