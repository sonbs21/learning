# t-digest

> Nguồn: <https://redis.io/docs/latest/develop/data-types/probabilistic/t-digest/>
> t-digest là một cấu trúc dữ liệu xác suất cho phép bạn ước lượng phân vị (percentile) của một luồng dữ liệu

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


### Tóm tắt các lệnh t-digest (t-digest command summary)

**14 lệnh trong nhóm này:**

[Xem tất cả các lệnh tdigest](https://redis.io/commands/?group=tdigest)

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [TDIGEST.ADD](https://redis.io/commands/tdigest.add/) | Thêm một hoặc nhiều quan sát (observation) vào một sketch t-digest | O(N) với N là số mẫu được thêm | 2.4.0 |
| [TDIGEST.BYRANK](https://redis.io/commands/tdigest.byrank/) | Với mỗi rank (thứ hạng) đầu vào, trả về giá trị ước lượng (số thực) có rank đó | O(N) với N là số rank được chỉ định | 2.4.0 |
| [TDIGEST.BYREVRANK](https://redis.io/commands/tdigest.byrevrank/) | Với mỗi rank ngược (reverse rank) đầu vào, trả về giá trị ước lượng (số thực) có rank ngược đó | O(N) với N là số rank ngược được chỉ... | 2.4.0 |
| [TDIGEST.CDF](https://redis.io/commands/tdigest.cdf/) | Với mỗi giá trị đầu vào, trả về ước lượng tỷ lệ (số thực) của (số quan sát nhỏ hơn giá trị đã cho + một nửa số quan sát bằng giá trị đã cho). Có thể lấy nhiều tỷ lệ trong một lời gọi. | O(N) với N là số giá trị được chỉ định. | 2.4.0 |
| [TDIGEST.CREATE](https://redis.io/commands/tdigest.create/) | Cấp phát bộ nhớ và khởi tạo một sketch t-digest mới | O(1) | 2.4.0 |
| [TDIGEST.INFO](https://redis.io/commands/tdigest.info/) | Trả về thông tin và thống kê về một sketch t-digest | O(1) | 2.4.0 |
| [TDIGEST.MAX](https://redis.io/commands/tdigest.max/) | Trả về giá trị quan sát lớn nhất từ một sketch t-digest | O(1) | 2.4.0 |
| [TDIGEST.MERGE](https://redis.io/commands/tdigest.merge/) | Gộp nhiều sketch t-digest thành một sketch duy nhất | O(N*K) với N là số centroid và... | 2.4.0 |
| [TDIGEST.MIN](https://redis.io/commands/tdigest.min/) | Trả về giá trị quan sát nhỏ nhất từ một sketch t-digest | O(1) | 2.4.0 |
| [TDIGEST.QUANTILE](https://redis.io/commands/tdigest.quantile/) | Với mỗi tỷ lệ (fraction) đầu vào, trả về giá trị ước lượng (số thực) nhỏ hơn tỷ lệ quan sát đã cho | O(N) với N là số quantile được chỉ định. | 2.4.0 |

#### Tóm tắt các lệnh t-digest — phần 2 (t-digest command summary (part 2))

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [TDIGEST.RANK](https://redis.io/commands/tdigest.rank/) | Với mỗi giá trị đầu vào (số thực), trả về rank ước lượng của giá trị đó (số quan sát trong sketch nhỏ hơn giá trị + một nửa số quan sát bằng giá trị) | O(N) với N là số giá trị được chỉ định. | 2.4.0 |
| [TDIGEST.RESET](https://redis.io/commands/tdigest.reset/) | Đặt lại một sketch t-digest: làm rỗng sketch và khởi tạo lại nó. | O(1) | 2.4.0 |
| [TDIGEST.REVRANK](https://redis.io/commands/tdigest.revrank/) | Với mỗi giá trị đầu vào (số thực), trả về rank ngược ước lượng của giá trị đó (số quan sát trong sketch lớn hơn giá trị + một nửa số quan sát bằng giá trị) | O(N) với N là số giá trị được chỉ định. | 2.4.0 |
| [TDIGEST.TRIMMED_MEAN](https://redis.io/commands/tdigest.trimmed_mean/) | Trả về giá trị trung bình ước lượng từ sketch, loại trừ các giá trị quan sát nằm ngoài các quantile cắt thấp và cắt cao | O(N) với N là số centroid | 2.4.0 |



t-digest là một cấu trúc dữ liệu dạng sketch trong Redis Open Source, dùng để ước lượng phân vị (percentile) từ một luồng dữ liệu hoặc một tập dữ liệu lớn bằng một sketch gọn nhẹ.

Nó có thể trả lời các câu hỏi như:
- Tỷ lệ bao nhiêu giá trị trong luồng dữ liệu nhỏ hơn một giá trị cho trước?
- Có bao nhiêu giá trị trong luồng dữ liệu nhỏ hơn một giá trị cho trước?
- Giá trị cao nhất nhỏ hơn *p* phần trăm các giá trị trong luồng dữ liệu là bao nhiêu? (giá trị phân vị thứ p là gì)?


## t-digest là gì? (What is t-digest?)

t-digest là một cấu trúc dữ liệu ước lượng một điểm phân vị mà không cần lưu trữ và sắp xếp mọi điểm dữ liệu trong một tập hợp. Ví dụ: để trả lời câu hỏi "Độ trễ trung bình của 99% thao tác database của tôi là bao nhiêu", ta sẽ phải lưu độ trễ trung bình cho mọi user, sắp xếp các giá trị, cắt bỏ 1% cuối và chỉ khi đó mới tìm được giá trị trung bình của phần còn lại. Quy trình kiểu này tốn kém không chỉ về xử lý cần thiết để sắp xếp các giá trị mà còn về không gian cần để lưu chúng. Đó chính xác là những vấn đề mà t-digest giải quyết.

t-digest cũng có thể dùng để ước lượng các giá trị khác liên quan tới phân vị, như trung bình cắt (trimmed mean).

> **Trung bình cắt (trimmed mean)** là giá trị trung bình từ sketch, loại trừ các giá trị quan sát nằm ngoài các phân vị cắt thấp và cắt cao. Ví dụ, trung bình cắt 0.1 là giá trị trung bình của sketch, loại trừ 10% giá trị thấp nhất và 10% giá trị cao nhất.

## Các trường hợp sử dụng (Use cases)

**Giám sát phần cứng/phần mềm (Hardware/software monitoring)**

Bạn đo độ trễ phản hồi của server online, và muốn truy vấn:

- Các phân vị thứ 50, 90 và 99 của các độ trễ đo được là bao nhiêu?

- Tỷ lệ bao nhiêu độ trễ đo được nhỏ hơn 25 mili giây?

- Độ trễ trung bình là bao nhiêu nếu bỏ qua các giá trị ngoại lai (outlier)? hoặc Độ trễ trung bình giữa phân vị thứ 10 và thứ 90 là bao nhiêu?

**Game online (Online gaming)**

Hàng triệu người đang chơi một game trên nền tảng game online của bạn, và bạn muốn đưa thông tin sau cho mỗi người chơi?

- Điểm của bạn tốt hơn x phần trăm số phiên chơi.

- Có khoảng y phiên chơi mà người khác ghi điểm cao hơn bạn.

- Để có điểm tốt hơn 90% số ván đã chơi, điểm của bạn cần là z.

**Giám sát lưu lượng mạng (Network traffic monitoring)**

Bạn đo số gói IP được truyền qua mạng mỗi giây và cố phát hiện các cuộc tấn công từ chối dịch vụ (denial-of-service) bằng cách hỏi:

- Số gói tin trong giây vừa qua có vượt quá 99% các giá trị đã quan sát trước đó không?

- Tôi dự kiến thấy bao nhiêu gói tin trong điều kiện mạng _bình thường_?
(Trả lời: trong khoảng x và y, với x là phân vị thứ 1 và y là phân vị thứ 99).

**Bảo trì dự đoán (Predictive maintenance)**

- Tham số đo được (mức ồn, dòng điện tiêu thụ, v.v.) có bất thường không? (không nằm trong khoảng [phân vị thứ 1...phân vị thứ 99])?

- Tôi nên đặt cảnh báo ở những giá trị nào?




## Ví dụ (Examples)

Trong ví dụ sau, bạn sẽ tạo một t-digest với compression bằng 100 và thêm phần tử vào nó. Tham số `COMPRESSION` dùng để chỉ định sự đánh đổi giữa độ chính xác và mức tiêu thụ bộ nhớ. Giá trị mặc định là 100. Giá trị cao hơn nghĩa là chính xác hơn. Lưu ý: khác với một số cấu trúc dữ liệu xác suất khác, lệnh [`TDIGEST.ADD`](https://redis.io/docs/latest/commands/tdigest.add) sẽ không tạo cấu trúc mới nếu key chưa tồn tại.

*Tạo t-digest và thêm dữ liệu: Dùng TDIGEST.CREATE để khởi tạo sketch và TDIGEST.ADD để chèn giá trị khi bạn cần xây dựng một cấu trúc dữ liệu ước lượng phân vị*

**Lệnh (Commands):** TDIGEST.CREATE, TDIGEST.ADD

**Độ phức tạp (Complexity):**
- TDIGEST.CREATE: O(1)
- TDIGEST.ADD: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python

##### Redis CLI

```
> TDIGEST.CREATE bikes:sales COMPRESSION 100
OK
> TDIGEST.ADD bikes:sales 21
OK
> TDIGEST.ADD bikes:sales 150 95 75 34
OK
```

##### C#

```csharp
        bool res1 = db.TDIGEST().Create("bikes:sales", 100);
        Console.WriteLine(res1);    // >>> True

        bool res2 = db.TDIGEST().Add("bikes:sales", 21);
        Console.WriteLine(res2);    // >>> True

        bool res3 = db.TDIGEST().Add("bikes:sales", 150, 95, 75, 34);
        Console.WriteLine(res3);    // >>> true
```

##### Go

```go
	res1, err := rdb.TDigestCreate(ctx, "bikes:sales").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res1) // >>> OK

	res2, err := rdb.TDigestAdd(ctx, "bikes:sales", 21).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res2) // >>> OK

	res3, err := rdb.TDigestAdd(ctx, "bikes:sales",
		150, 95, 75, 34,
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res3) // >>> OK

```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> tdigStartExample = asyncCommands
                    .tdigestCreate("bikes:sales", 100L)
                    .thenCompose(res1 -> {
                        System.out.println(res1);
                        // >>> OK
                        return asyncCommands.tdigestAdd("bikes:sales", 21);
                    })
                    .thenCompose(res2 -> {
                        System.out.println(res2);
                        // >>> OK
                        return asyncCommands.tdigestAdd("bikes:sales", 150, 95, 75, 34);
                    })
                    .thenAccept(res3 -> {
                        System.out.println(res3);
                        // >>> OK
                    })
                    .toCompletableFuture();

            tdigStartExample.join();
```

##### Java (Reactive - Lettuce)

```java
            String res1 = reactiveCommands.tdigestCreate("bikes:sales", 100L).block();
            System.out.println(res1);
            // >>> OK

            String res2 = reactiveCommands.tdigestAdd("bikes:sales", 21).block();
            System.out.println(res2);
            // >>> OK

            String res3 = reactiveCommands.tdigestAdd("bikes:sales", 150, 95, 75, 34).block();
            System.out.println(res3);
            // >>> OK
```

##### Java (Synchronous - Jedis)

```java
        String res1 = jedis.tdigestCreate("bikes:sales", 100);
        System.out.println(res1); // >>> True

        String res2 = jedis.tdigestAdd("bikes:sales", 21);
        System.out.println(res2); // >>> OK

        String res3 = jedis.tdigestAdd("bikes:sales", 150, 95, 75, 34);
        System.out.println(res3); // >>> OK
```

##### JavaScript (Node.js)

```javascript
const res1 = await client.tDigest.create('bikes:sales', 100);
console.log(res1);  // >>> OK

const res2 = await client.tDigest.add('bikes:sales', [21]);
console.log(res2);  // >>> OK

const res3 = await client.tDigest.add('bikes:sales', [150, 95, 75, 34]);
console.log(res3);  // >>> OK
```

##### PHP

```php
        $res1 = $r->tdigestcreate('bikes:sales', 100);
        echo $res1 . PHP_EOL;
        // >>> OK

        $res2 = $r->tdigestadd('bikes:sales', 21);
        echo $res2 . PHP_EOL;
        // >>> OK

        $res3 = $r->tdigestadd('bikes:sales', 150, 95, 75, 34);
        echo $res3 . PHP_EOL;
        // >>> OK
```

##### Python

```python
res1 = r.tdigest().create("bikes:sales", 100)
print(res1)  # >>> True

res2 = r.tdigest().add("bikes:sales", [21])
print(res2)  # >>> OK

res3 = r.tdigest().add("bikes:sales", [150, 95, 75, 34])
print(res3)  # >>> OK
```




Bạn có thể gọi lại [TDIGEST.ADD](https://redis.io/docs/latest/commands/tdigest.add) bất cứ khi nào có quan sát mới

#### Ước lượng tỷ lệ hoặc rank theo giá trị (Estimating fractions or ranks by values)

Một tính năng hữu ích khác của t-digest là CDF (định nghĩa của rank), cho ta tỷ lệ số quan sát nhỏ hơn hoặc bằng một giá trị nhất định. Lệnh này rất hữu ích để trả lời các câu hỏi như "*Bao nhiêu phần trăm số quan sát có giá trị nhỏ hơn hoặc bằng X*".

>Chính xác hơn, [`TDIGEST.CDF`](https://redis.io/docs/latest/commands/tdigest.cdf) sẽ trả về tỷ lệ ước lượng của số quan sát trong sketch nhỏ hơn X cộng với một nửa số quan sát bằng X. Ta cũng có thể dùng lệnh [`TDIGEST.RANK`](https://redis.io/docs/latest/commands/tdigest.rank), rất giống. Thay vì trả về một tỷ lệ, nó trả về rank ----ước lượng---- của một giá trị. Lệnh [`TDIGEST.RANK`](https://redis.io/docs/latest/commands/tdigest.rank) cũng là variadic (nhận số lượng tham số thay đổi), nghĩa là bạn có thể dùng một lệnh duy nhất để lấy ước lượng cho một hoặc nhiều giá trị.

Đây là một ví dụ. Cho một tập tuổi của những người đi xe đạp, bạn có thể hỏi một câu như "Bao nhiêu phần trăm tay đua xe đạp trẻ hơn 50 tuổi?"

*Ước lượng rank phân vị: Dùng TDIGEST.CDF để ước lượng tỷ lệ giá trị dưới một ngưỡng và TDIGEST.RANK để ước lượng rank của các giá trị khi bạn cần xác định vị trí phân vị*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Dựa trên (Builds upon):** tdig_start

**Lệnh (Commands):** TDIGEST.CREATE, TDIGEST.ADD, TDIGEST.CDF, TDIGEST.RANK

**Độ phức tạp (Complexity):**
- TDIGEST.CREATE: O(1)
- TDIGEST.ADD: O(N)
- TDIGEST.CDF: O(N)
- TDIGEST.RANK: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python

##### Redis CLI

```
> TDIGEST.CREATE racer_ages
OK
> TDIGEST.ADD racer_ages 45.88 44.2 58.03 19.76 39.84 69.28 50.97 25.41 19.27 85.71 42.63
OK
> TDIGEST.CDF racer_ages 50
1) "0.6363636363636364"
> TDIGEST.RANK racer_ages 50
1) (integer) 7
> TDIGEST.RANK racer_ages 50 40
1) (integer) 7
2) (integer) 4
```

##### C#

```csharp
        bool res4 = db.TDIGEST().Create("racer_ages");
        Console.WriteLine(res4);    // >>> True

        bool res5 = db.TDIGEST().Add("racer_ages",
            45.88,
            44.2,
            58.03,
            19.76,
            39.84,
            69.28,
            50.97,
            25.41,
            19.27,
            85.71,
            42.63
        );
        Console.WriteLine(res5);    // >>> True

        long[] res6 = db.TDIGEST().Rank("racer_ages", 50);
        Console.WriteLine(string.Join(", ", res6)); // >>> 7

        long[] res7 = db.TDIGEST().Rank("racer_ages", 50, 40);
        Console.WriteLine(string.Join(", ", res7)); // >>> 7, 4
```

##### Go

```go
	res4, err := rdb.TDigestCreate(ctx, "racer_ages").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res4) // >>> OK

	res5, err := rdb.TDigestAdd(ctx, "racer_ages",
		45.88, 44.2, 58.03, 19.76, 39.84, 69.28,
		50.97, 25.41, 19.27, 85.71, 42.63,
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res5) // >>> OK

	res6, err := rdb.TDigestRank(ctx, "racer_ages", 50).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res6) // >>> [7]

	res7, err := rdb.TDigestRank(ctx, "racer_ages", 50, 40).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res7) // >>> [7 4]
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> tdigCdfExample = asyncCommands
                    .tdigestCreate("racer_ages")
                    .thenCompose(res4 -> {
                        System.out.println(res4);
                        // >>> OK
                        return asyncCommands.tdigestAdd("racer_ages",
                                45.88, 44.2, 58.03, 19.76, 39.84, 69.28,
                                50.97, 25.41, 19.27, 85.71, 42.63);
                    })
                    .thenCompose(res5 -> {
                        System.out.println(res5);
                        // >>> OK
                        return asyncCommands.tdigestRank("racer_ages", 50);
                    })
                    .thenCompose(res6 -> {
                        System.out.println(res6);
                        // >>> [7]
                        return asyncCommands.tdigestRank("racer_ages", 50, 40);
                    })
                    .thenAccept(res7 -> {
                        System.out.println(res7);
                        // >>> [7, 4]
                    })
                    .toCompletableFuture();

            tdigCdfExample.join();
```

##### Java (Reactive - Lettuce)

```java
            String res4 = reactiveCommands.tdigestCreate("racer_ages").block();
            System.out.println(res4);
            // >>> OK

            String res5 = reactiveCommands.tdigestAdd("racer_ages",
                    45.88, 44.2, 58.03, 19.76, 39.84, 69.28,
                    50.97, 25.41, 19.27, 85.71, 42.63).block();
            System.out.println(res5);
            // >>> OK

            List<Long> res6 = reactiveCommands.tdigestRank("racer_ages", 50).collectList().block();
            System.out.println(res6);
            // >>> [7]

            List<Long> res7 = reactiveCommands.tdigestRank("racer_ages", 50, 40).collectList().block();
            System.out.println(res7);
            // >>> [7, 4]
```

##### Java (Synchronous - Jedis)

```java
        String res4 = jedis.tdigestCreate("racer_ages");
        System.out.println(res4); // >>> True

        String res5 = jedis.tdigestAdd("racer_ages", 45.88,
                44.2,
                58.03,
                19.76,
                39.84,
                69.28,
                50.97,
                25.41,
                19.27,
                85.71,
                42.63);
        System.out.println(res5); // >>> OK

        List<Long> res6 = jedis.tdigestRank("racer_ages", 50);
        System.out.println(res6); // >>> [7]

        List<Long> res7 = jedis.tdigestRank("racer_ages", 50, 40);
        System.out.println(res7); // >>> [7, 4]
```

##### JavaScript (Node.js)

```javascript
const res4 = await client.tDigest.create('racer_ages');
console.log(res4);  // >>> OK

const res5 = await client.tDigest.add('racer_ages', [
  45.88, 44.2, 58.03, 19.76, 39.84, 69.28, 50.97, 25.41, 19.27, 85.71, 42.63
]);
console.log(res5);  // >>> OK

const res6 = await client.tDigest.rank('racer_ages', [50]);
console.log(res6);  // >>> [7]

const res7 = await client.tDigest.rank('racer_ages', [50, 40]);
console.log(res7);  // >>> [7, 4]
```

##### PHP

```php
        $res4 = $r->tdigestcreate('racer_ages');
        echo $res4 . PHP_EOL;
        // >>> OK

        $res5 = $r->tdigestadd(
            'racer_ages',
            45.88,
            44.2,
            58.03,
            19.76,
            39.84,
            69.28,
            50.97,
            25.41,
            19.27,
            85.71,
            42.63
        );
        echo $res5 . PHP_EOL;
        // >>> OK

        $res6 = $r->tdigestrank('racer_ages', 50);
        echo json_encode($res6) . PHP_EOL;
        // >>> [7]

        $res7 = $r->tdigestrank('racer_ages', 50, 40);
        echo json_encode($res7) . PHP_EOL;
        // >>> [7,4]
```

##### Python

```python
res4 = r.tdigest().create("racer_ages")
print(res4)  # >>> True

res5 = r.tdigest().add(
    "racer_ages",
    [
        45.88,
        44.2,
        58.03,
        19.76,
        39.84,
        69.28,
        50.97,
        25.41,
        19.27,
        85.71,
        42.63,
    ],
)
print(res5)  # >>> OK

res6 = r.tdigest().rank("racer_ages", 50)
print(res6)  # >>> [7]

res7 = r.tdigest().rank("racer_ages", 50, 40)
print(res7)  # >>> [7, 4]
```




Và cuối cùng, `TDIGEST.REVRANK key value...` giống [TDIGEST.RANK](https://redis.io/docs/latest/commands/tdigest.rank), nhưng với mỗi giá trị đầu vào, trả về ước lượng của (số quan sát lớn hơn giá trị đã cho + một nửa số quan sát bằng giá trị đã cho).


#### Ước lượng giá trị theo tỷ lệ hoặc rank (Estimating values by fractions or ranks)

`TDIGEST.QUANTILE key fraction...` trả về, với mỗi tỷ lệ đầu vào, giá trị ước lượng (số thực) nhỏ hơn tỷ lệ quan sát đã cho. `TDIGEST.BYRANK key rank...` trả về, với mỗi rank đầu vào, giá trị ước lượng (số thực) có rank đó.

*Ước lượng giá trị theo quantile và rank: Dùng TDIGEST.QUANTILE để tìm giá trị tại các phân vị cụ thể và TDIGEST.BYRANK để tìm giá trị theo rank khi bạn cần lấy giá trị phân vị từ một sketch*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Dựa trên (Builds upon):** tdig_cdf

**Lệnh (Commands):** TDIGEST.QUANTILE, TDIGEST.BYRANK

**Độ phức tạp (Complexity):**
- TDIGEST.QUANTILE: O(N)
- TDIGEST.BYRANK: O(N)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python

##### Redis CLI

```
> TDIGEST.QUANTILE racer_ages .5
1) "44.2"
> TDIGEST.BYRANK racer_ages 4
1) "42.63"
```

##### C#

```csharp
        double[] res8 = db.TDIGEST().Quantile("racer_ages", 0.5); ;
        Console.WriteLine(string.Join(", ", res8)); // >>> 44.2

        double[] res9 = db.TDIGEST().ByRank("racer_ages", 4);
        Console.WriteLine(string.Join(", ", res9)); // >>> 42.63
```

##### Go

```go
	res8, err := rdb.TDigestQuantile(ctx, "racer_ages", 0.5).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res8) // >>> [44.2]

	res9, err := rdb.TDigestByRank(ctx, "racer_ages", 4).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res9) // >>> [42.63]
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> tdigQuantExample = asyncCommands
                    .tdigestQuantile("racer_ages", 0.5)
                    .thenCompose(res8 -> {
                        System.out.println(res8);
                        // >>> [44.2]
                        return asyncCommands.tdigestByRank("racer_ages", 4L);
                    })
                    .thenAccept(res9 -> {
                        System.out.println(res9);
                        // >>> [42.63]
                    })
                    .toCompletableFuture();

            tdigQuantExample.join();
```

##### Java (Reactive - Lettuce)

```java
            List<Double> res8 = reactiveCommands.tdigestQuantile("racer_ages", 0.5).collectList().block();
            System.out.println(res8);
            // >>> [44.2]

            List<Double> res9 = reactiveCommands.tdigestByRank("racer_ages", 4L).collectList().block();
            System.out.println(res9);
            // >>> [42.63]
```

##### Java (Synchronous - Jedis)

```java
        List<Double> res8 = jedis.tdigestQuantile("racer_ages", 0.5);
        System.out.println(res8); // >>> [44.2]

        List<Double> res9 = jedis.tdigestByRank("racer_ages", 4);
        System.out.println(res9); // >>> [42.63]
```

##### JavaScript (Node.js)

```javascript
const res8 = await client.tDigest.quantile('racer_ages', [0.5]);
console.log(res8);  // >>> [44.2]

const res9 = await client.tDigest.byRank('racer_ages', [4]);
console.log(res9);  // >>> [42.63]
```

##### PHP

```php
        $res8 = $r->tdigestquantile('racer_ages', 0.5);
        echo json_encode($res8) . PHP_EOL;
        // >>> ["44.2"]

        $res9 = $r->tdigestbyrank('racer_ages', 4);
        echo json_encode($res9) . PHP_EOL;
        // >>> ["42.63"]
```

##### Python

```python
res8 = r.tdigest().quantile("racer_ages", 0.5)
print(res8)  # >>> [44.2]

res9 = r.tdigest().byrank("racer_ages", 4)
print(res9)  # >>> [42.63]
```



`TDIGEST.BYREVRANK key rank...` trả về, với mỗi **rank ngược** đầu vào, **giá trị** ước lượng (số thực) có rank ngược đó.

#### Ước lượng trung bình cắt (Estimating trimmed mean)

Dùng `TDIGEST.TRIMMED_MEAN key lowFraction highFraction` để lấy giá trị trung bình ước lượng giữa các tỷ lệ được chỉ định.

Điều này đặc biệt hữu ích để tính giá trị trung bình bỏ qua các giá trị ngoại lai. Ví dụ — tính giá trị trung bình giữa phân vị thứ 20 và phân vị thứ 80.

#### Gộp sketch (Merging sketches)

Đôi khi việc gộp các sketch là hữu ích. Ví dụ, giả sử ta đo độ trễ của 3 server, và muốn tính độ trễ 90%, 95% và 99% cho tất cả các server gộp lại.

`TDIGEST.MERGE destKey numKeys sourceKey... [COMPRESSION compression] [OVERRIDE]` gộp nhiều sketch thành một sketch duy nhất.

Nếu `destKey` chưa tồn tại — một sketch mới sẽ được tạo.

Nếu `destKey` là một sketch đã tồn tại, các giá trị của nó được gộp với các giá trị của các key nguồn. Để ghi đè nội dung của key đích, hãy dùng `OVERRIDE`.

#### Lấy thông tin sketch (Retrieving sketch information)

Dùng [`TDIGEST.MIN`](https://redis.io/docs/latest/commands/tdigest.min) và [`TDIGEST.MAX`](https://redis.io/docs/latest/commands/tdigest.max) để lấy lần lượt giá trị nhỏ nhất và lớn nhất trong sketch.

*Lấy metadata của sketch: Dùng TDIGEST.MIN và TDIGEST.MAX để lấy giá trị nhỏ nhất và lớn nhất trong một sketch khi bạn cần kiểm tra biên của dữ liệu*

**Dựa trên (Builds upon):** tdig_cdf

**Lệnh (Commands):** TDIGEST.MIN, TDIGEST.MAX

**Độ phức tạp (Complexity):**
- TDIGEST.MIN: O(1)
- TDIGEST.MAX: O(1)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python

##### Redis CLI

```
> TDIGEST.MIN racer_ages
"19.27"
> TDIGEST.MAX racer_ages
"85.71"
```

##### C#

```csharp
        double res10 = db.TDIGEST().Min("racer_ages");
        Console.WriteLine(res10);   // >>> 19.27

        double res11 = db.TDIGEST().Max("racer_ages");
        Console.WriteLine(res11);   // >>> 85.71
```

##### Go

```go
	res10, err := rdb.TDigestMin(ctx, "racer_ages").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res10) // >>> 19.27

	res11, err := rdb.TDigestMax(ctx, "racer_ages").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res11) // >>> 85.71
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> tdigMinExample = asyncCommands
                    .tdigestMin("racer_ages")
                    .thenCompose(res10 -> {
                        System.out.println(res10);
                        // >>> 19.27
                        return asyncCommands.tdigestMax("racer_ages");
                    })
                    .thenAccept(res11 -> {
                        System.out.println(res11);
                        // >>> 85.71
                    })
                    .toCompletableFuture();

            tdigMinExample.join();
```

##### Java (Reactive - Lettuce)

```java
            Double res10 = reactiveCommands.tdigestMin("racer_ages").block();
            System.out.println(res10);
            // >>> 19.27

            Double res11 = reactiveCommands.tdigestMax("racer_ages").block();
            System.out.println(res11);
            // >>> 85.71
```

##### Java (Synchronous - Jedis)

```java
        double res10 = jedis.tdigestMin("racer_ages");
        System.out.println(res10); // >>> 19.27

        double res11 = jedis.tdigestMax("racer_ages");
        System.out.println(res11); // >>> 85.71
```

##### JavaScript (Node.js)

```javascript
const res10 = await client.tDigest.min('racer_ages');
console.log(res10);  // >>> 19.27

const res11 = await client.tDigest.max('racer_ages');
console.log(res11);  // >>> 85.71
```

##### PHP

```php
        $res10 = $r->tdigestmin('racer_ages');
        echo $res10 . PHP_EOL;
        // >>> 19.27

        $res11 = $r->tdigestmax('racer_ages');
        echo $res11 . PHP_EOL;
        // >>> 85.71
```

##### Python

```python
res10 = r.tdigest().min("racer_ages")
print(res10)  # >>> 19.27

res11 = r.tdigest().max("racer_ages")
print(res11)  # >>> 85.71
```



Cả hai đều trả về `nan` khi sketch rỗng.

Cả hai lệnh đều trả về kết quả chính xác và lần lượt tương đương với `TDIGEST.BYRANK racer_ages 0` và `TDIGEST.BYREVRANK racer_ages 0`.

Dùng `TDIGEST.INFO racer_ages` để lấy thêm một số thông tin về sketch.

#### Đặt lại sketch (Resetting a sketch)

*Đặt lại sketch: Dùng TDIGEST.RESET để xoá toàn bộ dữ liệu khỏi một sketch khi bạn cần dùng lại sketch cho dữ liệu mới*

**Dựa trên (Builds upon):** tdig_cdf

**Lệnh (Commands):** TDIGEST.RESET

**Độ phức tạp (Complexity):**
- TDIGEST.RESET: O(1)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python

##### Redis CLI

```
> TDIGEST.RESET racer_ages
OK
```

##### C#

```csharp
        bool res12 = db.TDIGEST().Reset("racer_ages");
        Console.WriteLine(res12);   // >>> True
```

##### Go

```go
	res12, err := rdb.TDigestReset(ctx, "racer_ages").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res12) // >>> OK
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> tdigResetExample = asyncCommands
                    .tdigestReset("racer_ages")
                    .thenAccept(res12 -> {
                        System.out.println(res12);
                        // >>> OK
                    })
                    .toCompletableFuture();

            tdigResetExample.join();
```

##### Java (Reactive - Lettuce)

```java
            String res12 = reactiveCommands.tdigestReset("racer_ages").block();
            System.out.println(res12);
            // >>> OK
```

##### Java (Synchronous - Jedis)

```java
        String res12 = jedis.tdigestReset("racer_ages");
        System.out.println(res12); // >>> OK
```

##### JavaScript (Node.js)

```javascript
const res12 = await client.tDigest.reset('racer_ages');
console.log(res12);  // >>> OK
```

##### PHP

```php
        $res12 = $r->tdigestreset('racer_ages');
        echo $res12 . PHP_EOL;
        // >>> OK
```

##### Python

```python
res12 = r.tdigest().reset("racer_ages")
print(res12)  # >>> OK
```



## Nguồn học thuật (Academic sources)
- [The _t_-digest: Efficient estimates of distributions](https://www.sciencedirect.com/science/article/pii/S2665963820300403)

## Tài liệu tham khảo (References)
- [t-digest: A New Probabilistic Data Structure in Redis Stack](https://redis.com/blog/t-digest-in-redis-stack/)
