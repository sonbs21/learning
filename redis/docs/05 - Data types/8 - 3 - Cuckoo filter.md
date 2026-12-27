# Cuckoo filter

> Nguồn: <https://redis.io/docs/latest/develop/data-types/probabilistic/cuckoo-filter/>
> Cuckoo filter là một cấu trúc dữ liệu xác suất kiểm tra sự có mặt của một phần tử trong một tập hợp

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


### Tóm tắt các lệnh Cuckoo filter (Cuckoo filter command summary)

**14 lệnh trong nhóm này:**

[Xem tất cả các lệnh cf](https://redis.io/commands/?group=cf)

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [CF.ADD](https://redis.io/commands/cf.add/) | Thêm một phần tử vào Cuckoo Filter | O(k + i) với k là số sub-filter... | 1.0.0 |
| [CF.ADDNX](https://redis.io/commands/cf.addnx/) | Thêm một phần tử vào Cuckoo Filter nếu phần tử đó chưa tồn tại trước đó. | O(k + i) với k là số sub-filter... | 1.0.0 |
| [CF.COMPACT](https://redis.io/commands/cf.compact/) | Nén (compact) một Cuckoo Filter bằng cách chuyển các phần tử vào các sub-filter trước đó | O(n * k) với n là tổng số slot... | 2.2.0 |
| [CF.COUNT](https://redis.io/commands/cf.count/) | Trả về số lần một phần tử có thể có mặt trong Cuckoo Filter | O(k) với k là số sub-filter | 1.0.0 |
| [CF.DEBUG](https://redis.io/commands/cf.debug/) | Trả về thông tin debug nội bộ của một Cuckoo Filter | O(1) | 1.0.0 |
| [CF.DEL](https://redis.io/commands/cf.del/) | Xoá một phần tử khỏi Cuckoo Filter | O(k) với k là số sub-filter | 1.0.0 |
| [CF.EXISTS](https://redis.io/commands/cf.exists/) | Kiểm tra xem một hoặc nhiều phần tử có tồn tại trong Cuckoo Filter hay không | O(k) với k là số sub-filter | 1.0.0 |
| [CF.INFO](https://redis.io/commands/cf.info/) | Trả về thông tin về một Cuckoo Filter | O(1) | 1.0.0 |
| [CF.INSERT](https://redis.io/commands/cf.insert/) | Thêm một hoặc nhiều phần tử vào Cuckoo Filter. Filter sẽ được tạo nếu chưa tồn tại | O(n * (k + i)) với n là số phần tử,... | 1.0.0 |
| [CF.INSERTNX](https://redis.io/commands/cf.insertnx/) | Thêm một hoặc nhiều phần tử vào Cuckoo Filter nếu các phần tử đó chưa tồn tại trước đó. Filter sẽ được tạo nếu chưa tồn tại | O(n * (k + i)) với n là số phần tử,... | 1.0.0 |

#### Tóm tắt các lệnh Cuckoo filter — phần 2 (Cuckoo filter command summary (part 2))

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [CF.LOADCHUNK](https://redis.io/commands/cf.loadchunk/) | Khôi phục một filter đã được lưu trước đó bằng SCANDUMP | O(n) với n là capacity (sức chứa) | 1.0.0 |
| [CF.MEXISTS](https://redis.io/commands/cf.mexists/) | Kiểm tra xem một hoặc nhiều phần tử có tồn tại trong Cuckoo Filter hay không | O(k * n) với k là số sub-filter... | 1.0.0 |
| [CF.RESERVE](https://redis.io/commands/cf.reserve/) | Tạo một Cuckoo Filter mới | O(1) | 1.0.0 |
| [CF.SCANDUMP](https://redis.io/commands/cf.scandump/) | Bắt đầu một lượt lưu tăng dần (incremental save) của bloom filter | O(n) với n là capacity (sức chứa) | 1.0.0 |



Cuckoo filter, giống như Bloom filter, là một cấu trúc dữ liệu xác suất trong Redis Open Source cho phép bạn kiểm tra xem một phần tử có nằm trong một tập hợp hay không một cách rất nhanh và tiết kiệm bộ nhớ, đồng thời cho phép xoá phần tử và thể hiện hiệu năng tốt hơn Bloom trong một số tình huống.

Trong khi Bloom filter là một mảng bit với các bit được bật ở những vị trí do hàm băm quyết định, Cuckoo filter là một mảng các bucket, lưu fingerprint (dấu vân tay) của các giá trị vào một trong các bucket ở những vị trí do hai hàm băm quyết định. Một truy vấn thành viên cho phần tử `x` sẽ tìm fingerprint của `x` trong các bucket có thể chứa nó, và trả về true nếu tìm thấy một fingerprint giống hệt. Kích thước fingerprint của cuckoo filter sẽ trực tiếp quyết định tỷ lệ false positive.


## Các trường hợp sử dụng (Use cases)

**Chiến dịch quảng cáo nhắm mục tiêu (quảng cáo, bán lẻ) — Targeted ad campaigns (advertising, retail)**

Ứng dụng này trả lời câu hỏi: User đã đăng ký chiến dịch này chưa?

Dùng một Cuckoo filter cho mỗi chiến dịch, chứa sẵn id của các user được nhắm tới. Ở mỗi lượt truy cập, id của user được kiểm tra với một trong các Cuckoo filter.

- Nếu có, user chưa đăng ký chiến dịch. Hiển thị quảng cáo.
- Nếu user click quảng cáo và đăng ký, xoá id của user khỏi Cuckoo filter đó.
- Nếu không, user đã đăng ký chiến dịch đó. Thử quảng cáo/Cuckoo filter kế tiếp.

**Xác thực mã giảm giá/coupon (bán lẻ, cửa hàng online) — Discount code/coupon validation (retail, online shops)**

Ứng dụng này trả lời câu hỏi: Mã giảm giá/coupon này đã được dùng chưa?

Dùng một Cuckoo filter chứa sẵn mọi mã giảm giá/coupon. Ở mỗi lần thử, mã được nhập sẽ được kiểm tra với filter.

- Nếu không, coupon không hợp lệ.
- Nếu có, coupon có thể hợp lệ. Kiểm tra database chính. Nếu hợp lệ, xoá khỏi Cuckoo filter như đã `used` (đã dùng).

Lưu ý> Ngoài hai trường hợp này, Cuckoo filter cũng phục vụ rất tốt mọi use case của Bloom filter.



## Ví dụ (Examples)

> Bạn sẽ học cách tạo một cuckoo filter rỗng với sức chứa ban đầu cho 1.000 phần tử, thêm phần tử, kiểm tra sự tồn tại của chúng, và xoá chúng. Mặc dù lệnh [`CF.ADD`](https://redis.io/docs/latest/commands/cf.add) có thể tạo filter mới nếu chưa có, filter đó có thể không có kích thước tối ưu cho nhu cầu của bạn. Tốt hơn là dùng lệnh [`CF.RESERVE`](https://redis.io/docs/latest/commands/cf.reserve) để thiết lập filter với sức chứa bạn mong muốn.

*Các thao tác Cuckoo filter: Dùng CF.RESERVE để tạo filter, CF.ADD để thêm phần tử, CF.EXISTS để kiểm tra sự có mặt, và CF.DEL để xoá phần tử khi bạn cần kiểm tra thành viên tập hợp theo xác suất một cách tiết kiệm bộ nhớ, có hỗ trợ xoá*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** CF.RESERVE, CF.ADD, CF.EXISTS, CF.DEL

**Độ phức tạp (Complexity):**
- CF.RESERVE: O(1)
- CF.ADD: O(k + i)
- CF.EXISTS: O(k)
- CF.DEL: O(k)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python

##### Redis CLI

```
> CF.RESERVE bikes:models 1000
OK
> CF.ADD bikes:models "Smoky Mountain Striker"
(integer) 1
> CF.EXISTS bikes:models "Smoky Mountain Striker"
(integer) 1
> CF.EXISTS bikes:models "Terrible Bike Name"
(integer) 0
> CF.DEL bikes:models "Smoky Mountain Striker"
(integer) 1
```

##### C#

```csharp
        bool res1 = db.CF().Reserve("bikes:models", 1000000);
        Console.WriteLine(res1);    // >>> True

        bool res2 = db.CF().Add("bikes:models", "Smoky Mountain Striker");
        Console.WriteLine(res2);    // >>> True

        bool res3 = db.CF().Exists("bikes:models", "Smoky Mountain Striker");
        Console.WriteLine(res3);    // >>> True

        bool res4 = db.CF().Exists("bikes:models", "Terrible Bike Name");
        Console.WriteLine(res4);    // >>> False

        bool res5 = db.CF().Del("bikes:models", "Smoky Mountain Striker");
        Console.WriteLine(res5);    // >>> True
```

##### Go

```go
	res1, err := rdb.CFReserve(ctx, "bikes:models", 1000000).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res1) // >>> OK

	res2, err := rdb.CFAdd(ctx, "bikes:models", "Smoky Mountain Striker").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res2) // >>> true

	res3, err := rdb.CFExists(ctx, "bikes:models", "Smoky Mountain Striker").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res3) // >>> true

	res4, err := rdb.CFExists(ctx, "bikes:models", "Terrible Bike Name").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res4) // >>> false

	res5, err := rdb.CFDel(ctx, "bikes:models", "Smoky Mountain Striker").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res5) // >>> true
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> cuckooExample = asyncCommands
                    .cfReserve("bikes:models", 1000000L)
                    .thenCompose(res1 -> {
                        System.out.println(res1);
                        // >>> OK
                        return asyncCommands.cfAdd("bikes:models", "Smoky Mountain Striker");
                    })
                    .thenCompose(res2 -> {
                        System.out.println(res2);
                        // >>> true
                        return asyncCommands.cfExists("bikes:models", "Smoky Mountain Striker");
                    })
                    .thenCompose(res3 -> {
                        System.out.println(res3);
                        // >>> true
                        return asyncCommands.cfExists("bikes:models", "Terrible Bike Name");
                    })
                    .thenCompose(res4 -> {
                        System.out.println(res4);
                        // >>> false
                        return asyncCommands.cfDel("bikes:models", "Smoky Mountain Striker");
                    })
                    .thenAccept(res5 -> {
                        System.out.println(res5);
                        // >>> true
                    })
                    .toCompletableFuture();

            cuckooExample.join();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Void> cuckooExample = reactiveCommands
                    .cfReserve("bikes:models", 1000000L)
                    .doOnNext(res1 -> {
                        System.out.println(res1);
                        // >>> OK
                    })
                    .then(reactiveCommands.cfAdd("bikes:models", "Smoky Mountain Striker"))
                    .doOnNext(res2 -> {
                        System.out.println(res2);
                        // >>> true
                    })
                    .then(reactiveCommands.cfExists("bikes:models", "Smoky Mountain Striker"))
                    .doOnNext(res3 -> {
                        System.out.println(res3);
                        // >>> true
                    })
                    .then(reactiveCommands.cfExists("bikes:models", "Terrible Bike Name"))
                    .doOnNext(res4 -> {
                        System.out.println(res4);
                        // >>> false
                    })
                    .then(reactiveCommands.cfDel("bikes:models", "Smoky Mountain Striker"))
                    .doOnNext(res5 -> {
                        System.out.println(res5);
                        // >>> true
                    })
                    .then();

            cuckooExample.block();
```

##### Java (Synchronous - Jedis)

```java
        String res1 = jedis.cfReserve("bikes:models", 1000000);
        System.out.println(res1); // >>> OK


        boolean res2 = jedis.cfAdd("bikes:models", "Smoky Mountain Striker");
        System.out.println(res2); // >>> True

        boolean res3 = jedis.cfExists("bikes:models", "Smoky Mountain Striker");
        System.out.println(res3); // >>> True

        boolean res4 = jedis.cfExists("bikes:models", "Terrible Bike Name");
        System.out.println(res4); // >>> False

        boolean res5 = jedis.cfDel("bikes:models", "Smoky Mountain Striker");
        System.out.println(res5); // >>> True

```

##### JavaScript (Node.js)

```javascript
const res1 = await client.cf.reserve('bikes:models', 1000000);
console.log(res1);  // >>> OK

const res2 = await client.cf.add('bikes:models', 'Smoky Mountain Striker');
console.log(res2);  // >>> true

const res3 = await client.cf.exists('bikes:models', 'Smoky Mountain Striker');
console.log(res3);  // >>> true

const res4 = await client.cf.exists('bikes:models', 'Terrible Bike Name');
console.log(res4);  // >>> false

const res5 = await client.cf.del('bikes:models', 'Smoky Mountain Striker');
console.log(res5);  // >>> true
```

##### PHP

```php
        $res1 = $r->cfreserve('bikes:models', 1000000);
        echo $res1 . PHP_EOL;
        // >>> OK

        $res2 = $r->cfadd('bikes:models', 'Smoky Mountain Striker');
        echo $res2 . PHP_EOL;
        // >>> 1

        $res3 = $r->cfexists('bikes:models', 'Smoky Mountain Striker');
        echo $res3 . PHP_EOL;
        // >>> 1

        $res4 = $r->cfexists('bikes:models', 'Terrible Bike Name');
        echo $res4 . PHP_EOL;
        // >>> 0

        $res5 = $r->cfdel('bikes:models', 'Smoky Mountain Striker');
        echo $res5 . PHP_EOL;
        // >>> 1
```

##### Python

```python
res1 = r.cf().reserve("bikes:models", 1000000)
print(res1)  # >>> True

res2 = r.cf().add("bikes:models", "Smoky Mountain Striker")
print(res2)  # >>> 1

res3 = r.cf().exists("bikes:models", "Smoky Mountain Striker")
print(res3)  # >>> 1

res4 = r.cf().exists("bikes:models", "Terrible Bike Name")
print(res4)  # >>> 0

res5 = r.cf().delete("bikes:models", "Smoky Mountain Striker")
print(res5)  # >>> 1
```



## Bloom so với Cuckoo filter (Bloom vs. Cuckoo filters)
Bloom filter thường thể hiện hiệu năng và khả năng mở rộng tốt hơn khi chèn
phần tử (nên nếu bạn thường xuyên thêm phần tử vào tập dữ liệu, Bloom filter có thể là lựa chọn lý tưởng).
Cuckoo filter nhanh hơn ở thao tác kiểm tra và còn cho phép xoá phần tử.

## Định kích thước Cuckoo filter (Sizing Cuckoo filters)

Đây là các tham số và đặc điểm chính của một cuckoo filter:

- `p` tỷ lệ false positive mục tiêu
- `f` độ dài fingerprint tính bằng bit
- `α` tỷ lệ lấp đầy (fill rate) hay hệ số tải (load factor) (0≤α≤1)
- `b` số entry trong mỗi bucket
- `m` số bucket
- `n` số phần tử
- `C` số bit trung bình cho mỗi phần tử

Hãy bắt đầu bằng việc nhớ rằng một bucket của cuckoo filter có thể có nhiều entry (mỗi entry lưu một fingerprint). Nếu cuối cùng mọi entry đều đã bị chiếm bởi fingerprint thì sẽ không còn slot trống để lưu phần tử mới và filter sẽ bị coi là đầy, đó là lý do ta luôn nên giữ một phần trăm nhất định của cuckoo filter còn trống.
Hệ quả là chi phí bộ nhớ "thực" của một phần tử nên bao gồm cả phần dư đó, ngoài kích thước fingerprint. Nếu `α` là hệ số tải (kích thước fingerprint / tổng kích thước filter) và `f` là số bit trong một entry, thì chi phí không gian khấu hao (amortised) là `f/α bits`.

Khi khởi tạo một filter mới, bạn sẽ được yêu cầu chọn sức chứa (capacity) và kích thước bucket của nó.

```
CF.RESERVE {key} {capacity} [BUCKETSIZE bucketSize] [MAXITERATIONS maxIterations]
[EXPANSION expansion]
``` 

### Chọn sức chứa (Choosing the capacity  (`capacity`))

Sức chứa của một Cuckoo filter được tính bằng

```
capacity = n*f/α
```
trong đó `n` là số phần tử bạn dự kiến có trong filter, `f` là độ dài fingerprint tính bằng bit, được đặt là `8`, và `α` là hệ số lấp đầy (fill factor). Vì vậy để có sức chứa của filter, trước tiên bạn phải chọn một hệ số lấp đầy. Hệ số lấp đầy sẽ quyết định mật độ dữ liệu của bạn và tất nhiên cả bộ nhớ.
Sức chứa sẽ được làm tròn lên tới số "lũy thừa của hai (2<sup>n</sup>)" kế tiếp.

> Lưu ý rằng chèn các phần tử lặp lại vào cuckoo filter sẽ cố thêm chúng nhiều lần, khiến filter bị đầy

Do cách Cuckoo Filter hoạt động, filter nhiều khả năng sẽ tự coi là đầy trước khi đạt tới capacity, và do đó tỷ lệ lấp đầy nhiều khả năng sẽ không bao giờ đạt 100%.


### Chọn kích thước bucket (Choosing the bucket size (`BUCKETSIZE`))
Số phần tử trong mỗi bucket. Kích thước bucket lớn hơn cải thiện tỷ lệ lấp đầy nhưng cũng làm tăng tỷ lệ lỗi và hiệu năng chậm hơn một chút.

```
error_rate = (buckets * hash_functions)/2^fingerprint_size = (buckets*2)/256
```

Khi dùng kích thước bucket bằng 1, tỷ lệ lấp đầy là 55% và tỷ lệ false positive là 2/256 ≈ 0.78% **— đây là tỷ lệ false positive nhỏ nhất bạn có thể đạt được**. Bucket lớn hơn làm tăng tỷ lệ lỗi theo tuyến tính nhưng cải thiện tỷ lệ lấp đầy của filter. Ví dụ, kích thước bucket 3 cho tỷ lệ lỗi 2.34% và tỷ lệ lấp đầy 80%. Kích thước bucket 4 cho tỷ lệ lỗi 3.12% và tỷ lệ lấp đầy 95%.

### Chọn hệ số mở rộng (Choosing the scaling factor (`EXPANSION`))

Khi filter tự coi là đầy, nó sẽ tự động mở rộng bằng cách tạo thêm các sub-filter, với cái giá là hiệu năng giảm và tỷ lệ lỗi tăng. Sub-filter mới được tạo với kích thước bằng sub-filter trước đó nhân với `EXPANSION` (chọn lúc tạo filter). Giống như kích thước bucket, các sub-filter bổ sung làm tỷ lệ lỗi tăng theo tuyến tính (sai số tổng hợp là tổng sai số của mọi sub-filter). Kích thước của sub-filter mới bằng kích thước của sub-filter cuối cùng nhân với expansion, và đây là điều rất quan trọng cần ghi nhớ. Nếu bạn biết đến một lúc nào đó mình sẽ phải mở rộng, tốt hơn là chọn giá trị expansion cao hơn. Giá trị mặc định là [`cf-expansion-factor`](https://redis.io/docs/latest/develop/data-types/probabilistic/configuration#cf-expansion-factor).

Có thể bạn đang tự hỏi "Tại sao tôi lại tạo một filter nhỏ hơn với tỷ lệ mở rộng cao nếu tôi biết đằng nào nó cũng sẽ mở rộng?"; câu trả lời là: dành cho các trường hợp bạn cần giữ nhiều filter (giả sử mỗi user hoặc mỗi sản phẩm một filter) và phần lớn chúng sẽ vẫn nhỏ, nhưng một số filter có nhiều hoạt động hơn sẽ phải mở rộng.

Hệ số mở rộng sẽ được làm tròn lên tới số "lũy thừa của hai (2<sup>n</sup>)" kế tiếp.

### Chọn số vòng lặp tối đa (Choosing the maximum number of iterations (`MAXITERATIONS`))
`MAXITERATIONS` quy định số lần thử để tìm một slot cho fingerprint mới đến. Khi filter đã đầy, giá trị MAXITERATIONS cao sẽ làm chậm việc chèn. Giá trị mặc định là [`cf-max-iterations`](https://redis.io/docs/latest/develop/data-types/probabilistic/configuration#cf-max-iterations).

### Những điều thú vị (Interesting facts):
- Sức chứa chưa dùng trong các sub-filter trước đó sẽ được tự động sử dụng khi có thể.
- Filter có thể mở rộng tối đa [`cf-max-expansions`](https://redis.io/docs/latest/develop/data-types/probabilistic/configuration#cf-max-expansions) lần.
- Bạn có thể xoá phần tử để giữ filter trong giới hạn thay vì phải build lại
- Thêm cùng một phần tử nhiều lần sẽ tạo ra nhiều entry, do đó làm đầy filter của bạn.


## Hiệu năng (Performance)
Thêm một phần tử vào Cuckoo filter có độ phức tạp thời gian O(1).

Tương tự, kiểm tra một phần tử và xoá một phần tử cũng có độ phức tạp thời gian O(1).



## Nguồn học thuật (Academic sources)
- [Cuckoo Filter: Practically Better Than Bloom](https://www.cs.cmu.edu/~dga/papers/cuckoo-conext2014.pdf)
