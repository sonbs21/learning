# Hiệu năng (Performance)

> Nguồn: <https://redis.io/docs/latest/develop/data-types/vector-sets/performance/>
> Tìm hiểu cách Redis vector sets hoạt động khi chịu tải và cách tối ưu cho tốc độ và độ phủ (recall)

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


## Hiệu năng truy vấn (Query performance)

Các truy vấn tương đồng vector dùng [`VSIM`](https://redis.io/docs/latest/commands/vsim) mặc định chạy đa luồng (threaded). Redis dùng tối đa 32 thread để xử lý song song các truy vấn này.

- Hiệu năng của `VSIM` tăng gần như tuyến tính theo số nhân CPU có sẵn.
- Kỳ vọng khoảng ~50,000 truy vấn tương đồng mỗi giây với một set 3 triệu phần tử, vector 300 chiều, dùng lượng tử hoá int8.
- Hiệu năng phụ thuộc nhiều vào tham số `EF`:
  - `EF` cao hơn cải thiện độ phủ (recall), nhưng làm chậm việc tìm kiếm.
  - `EF` thấp hơn trả kết quả nhanh hơn nhưng độ chính xác giảm.

## Hiệu năng chèn (Insertion performance)

Chèn vector bằng lệnh [`VADD`](https://redis.io/docs/latest/commands/vadd) tốn nhiều tính toán hơn truy vấn:

- Việc chèn mặc định chạy đơn luồng (single-threaded).
- Dùng tuỳ chọn `CAS` để chuyển việc tìm kiếm ứng viên trên đồ thị sang một thread nền.
- Kỳ vọng vài nghìn lượt chèn mỗi giây trên một node.

## Ảnh hưởng của lượng tử hoá (Quantization effects)

Lượng tử hoá (quantization) ảnh hưởng lớn tới cả tốc độ lẫn bộ nhớ:

- `Q8` (mặc định): nhỏ hơn `FP32` 4 lần, recall cao, tốc độ cao
- `BIN` (nhị phân): nhỏ hơn `FP32` 32 lần, recall thấp hơn, tìm kiếm nhanh nhất
- `NOQUANT` (`FP32`): Độ chính xác đầy đủ, hiệu năng chậm hơn, tốn bộ nhớ nhất

Hãy dùng chế độ lượng tử hoá phù hợp nhất với sự đánh đổi giữa độ chính xác và hiệu quả mà bạn cần. Các ví dụ dưới đây cho thấy các chế độ khác nhau ảnh hưởng thế nào tới một vector đơn giản. Lưu ý rằng ngay cả với chế độ `NOQUANT`, giá trị vẫn thay đổi một chút do làm tròn số thực dấu phẩy động.

*Các chế độ lượng tử hoá: So sánh các chế độ Q8, NOQUANT và BIN bằng VADD và VEMB để hiểu sự đánh đổi giữa độ chính xác, bộ nhớ và hiệu năng*

**Độ khó (Difficulty):** Nâng cao (Advanced)

**Lệnh (Commands):** VADD, VEMB

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
> VADD quantSetQ8 VALUES 2 1.262185 1.958231 quantElement Q8
(integer) 1
> VEMB quantSetQ8 quantElement
1) "1.2643694877624512"
2) "1.958230972290039"

> VADD quantSetNoQ VALUES 2 1.262185 1.958231 quantElement NOQUANT
(integer) 1
> VEMB quantSetNoQ quantElement
1) "1.262184977531433"
2) "1.958230972290039"

> VADD quantSetBin VALUES 2 1.262185 1.958231 quantElement BIN
(integer) 1
> VEMB quantSetBin quantElement
1) "1"
2) "1"
```

##### C#

```csharp
        VectorSetAddRequest addInt8 = VectorSetAddRequest.Member("quantElement", new float[] { 1.262185f, 1.958231f }, null);
        addInt8.Quantization = VectorSetQuantization.Int8;
        bool q8Added = db.VectorSetAdd("quantSetQ8", addInt8);
        Console.WriteLine(q8Added); // >>> True
        using (Lease<float>? eInt8 = db.VectorSetGetApproximateVector("quantSetQ8", "quantElement"))
        {
            Span<float> v = eInt8!.Span;
            Console.WriteLine($"Q8: [{v[0]}, {v[1]}]");
            // >>> Q8: [1.2643694877624512, 1.958230972290039]
        }

        VectorSetAddRequest addNone = VectorSetAddRequest.Member("quantElement", new float[] { 1.262185f, 1.958231f }, null);
        addNone.Quantization = VectorSetQuantization.None;
        bool noQuantAdded = db.VectorSetAdd("quantSetNoQ", addNone);
        Console.WriteLine(noQuantAdded); // >>> True
        using (Lease<float>? eNone = db.VectorSetGetApproximateVector("quantSetNoQ", "quantElement"))
        {
            Span<float> v = eNone!.Span;
            Console.WriteLine($"NOQUANT: [{v[0]}, {v[1]}]");
            // >>> NOQUANT: [1.262184977531433, 1.958230972290039]
        }

        VectorSetAddRequest addBinary = VectorSetAddRequest.Member("quantElement", new float[] { 1.262185f, 1.958231f }, null);
        addBinary.Quantization = VectorSetQuantization.Binary;
        bool binAdded = db.VectorSetAdd("quantSetBin", addBinary);
        Console.WriteLine(binAdded); // >>> True
        using (Lease<float>? eBinary = db.VectorSetGetApproximateVector("quantSetBin", "quantElement"))
        {
            Span<float> v = eBinary!.Span;
            Console.WriteLine($"BIN: [{v[0]}, {v[1]}]");
            // >>> BIN: [1, 1]
        }
```

##### Go

```go
	// Add with Q8 quantization
	vecQ := &redis.VectorValues{Val: []float64{1.262185, 1.958231}}

	res1, err := rdb.VAddWithArgs(ctx, "quantSetQ8", "quantElement", vecQ,
		&redis.VAddArgs{
			Q8: true,
		},
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res1) // >>> true

	embQ8, err := rdb.VEmb(ctx, "quantSetQ8", "quantElement", false).Result()

	if err != nil {
		panic(err)
	}

	fmt.Printf("Q8 embedding: %v\n", embQ8)
	// >>> Q8 embedding: [1.2621850967407227 1.9582309722900391]

	// Add with NOQUANT option
	res2, err := rdb.VAddWithArgs(ctx, "quantSetNoQ", "quantElement", vecQ,
		&redis.VAddArgs{
			NoQuant: true,
		},
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res2) // >>> true

	embNoQ, err := rdb.VEmb(ctx, "quantSetNoQ", "quantElement", false).Result()

	if err != nil {
		panic(err)
	}

	fmt.Printf("NOQUANT embedding: %v\n", embNoQ)
	// >>> NOQUANT embedding: [1.262185 1.958231]

	// Add with BIN quantization
	res3, err := rdb.VAddWithArgs(ctx, "quantSetBin", "quantElement", vecQ,
		&redis.VAddArgs{
			Bin: true,
		},
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res3) // >>> true

	embBin, err := rdb.VEmb(ctx, "quantSetBin", "quantElement", false).Result()

	if err != nil {
		panic(err)
	}

	fmt.Printf("BIN embedding: %v\n", embBin)
	// >>> BIN embedding: [1 1]
```

##### Java (Asynchronous - Lettuce)

```java
            VAddArgs q8Args = VAddArgs.Builder.quantizationType(QuantizationType.Q8);
            CompletableFuture<Void> quantizationOperations = asyncCommands
                    .vadd("quantSetQ8", "quantElement", q8Args, 1.262185, 1.958231).thenCompose(result -> {
                        System.out.println(result); // >>> true
                        return asyncCommands.vemb("quantSetQ8", "quantElement");
                    }).thenCompose(result -> {
                        System.out.println("Q8: " + result); // >>> Q8: [1.2643694877624512, 1.958230972290039]

                        VAddArgs noQuantArgs = VAddArgs.Builder.quantizationType(QuantizationType.NO_QUANTIZATION);
                        return asyncCommands.vadd("quantSetNoQ", "quantElement", noQuantArgs, 1.262185, 1.958231);
                    }).thenCompose(result -> {
                        System.out.println(result); // >>> true
                        return asyncCommands.vemb("quantSetNoQ", "quantElement");
                    }).thenCompose(result -> {
                        System.out.println("NOQUANT: " + result); // >>> NOQUANT: [1.262184977531433, 1.958230972290039]

                        VAddArgs binArgs = VAddArgs.Builder.quantizationType(QuantizationType.BINARY);
                        return asyncCommands.vadd("quantSetBin", "quantElement", binArgs, 1.262185, 1.958231);
                    }).thenCompose(result -> {
                        System.out.println(result); // >>> true
                        return asyncCommands.vemb("quantSetBin", "quantElement");
                    }).thenAccept(result -> {
                        System.out.println("BIN: " + result); // >>> BIN: [1.0, 1.0]
                    }).toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            VAddArgs q8Args = VAddArgs.Builder.quantizationType(QuantizationType.Q8);
            Mono<Void> quantizationOperations = reactiveCommands.vadd("quantSetQ8", "quantElement", q8Args, 1.262185, 1.958231)
                    .doOnNext(result -> {
                        System.out.println(result); // >>> true
                    }).flatMap(result -> reactiveCommands.vemb("quantSetQ8", "quantElement").collectList()).doOnNext(result -> {
                        System.out.println("Q8: " + result); // >>> Q8: [1.2643694877624512, 1.958230972290039]
                    }).flatMap(result -> {
                        VAddArgs noQuantArgs = VAddArgs.Builder.quantizationType(QuantizationType.NO_QUANTIZATION);
                        return reactiveCommands.vadd("quantSetNoQ", "quantElement", noQuantArgs, 1.262185, 1.958231);
                    }).doOnNext(result -> {
                        System.out.println(result); // >>> true
                    }).flatMap(result -> reactiveCommands.vemb("quantSetNoQ", "quantElement").collectList())
                    .doOnNext(result -> {
                        System.out.println("NOQUANT: " + result); // >>> NOQUANT: [1.262184977531433, 1.958230972290039]
                    }).flatMap(result -> {
                        VAddArgs binArgs = VAddArgs.Builder.quantizationType(QuantizationType.BINARY);
                        return reactiveCommands.vadd("quantSetBin", "quantElement", binArgs, 1.262185, 1.958231);
                    }).doOnNext(result -> {
                        System.out.println(result); // >>> true
                    }).flatMap(result -> reactiveCommands.vemb("quantSetBin", "quantElement").collectList())
                    .doOnNext(result -> {
                        System.out.println("BIN: " + result); // >>> BIN: [1.0, 1.0]
                    }).then();
```

##### Java (Synchronous - Jedis)

```java
      boolean res31 = jedis.vadd("quantSetQ8", new float[] { 1.262185f, 1.958231f }, "quantElement",
        new VAddParams().q8());
      System.out.println(res31); // >>> true

      List<Double> res32 = jedis.vemb("quantSetQ8", "quantElement");
      System.out.println("Q8: " + res32);
      // >>> Q8: [~1.264, ~1.958]

      boolean res33 = jedis.vadd("quantSetNoQ", new float[] { 1.262185f, 1.958231f },
        "quantElement", new VAddParams().noQuant());
      System.out.println(res33); // >>> true

      List<Double> res34 = jedis.vemb("quantSetNoQ", "quantElement");
      System.out.println("NOQUANT: " + res34);
      // >>> NOQUANT: [~1.262185, ~1.958231]

      boolean res35 = jedis.vadd("quantSetBin", new float[] { 1.262185f, 1.958231f },
        "quantElement", new VAddParams().bin());
      System.out.println(res35); // >>> true

      List<Double> res36 = jedis.vemb("quantSetBin", "quantElement");
      System.out.println("BIN: " + res36);
      // >>> BIN: [1, 1]
```

##### JavaScript (Node.js)

```javascript
const res31 = await client.vAdd("quantSetQ8", [1.262185, 1.958231], "quantElement", {
  QUANT: 'Q8'
});
console.log(res31);  // >>> true

const res32 = await client.vEmb("quantSetQ8", "quantElement");
console.log(`Q8: ${res32}`);
// >>> Q8: [1.2643694877624512, 1.958230972290039]

const res33 = await client.vAdd("quantSetNoQ", [1.262185, 1.958231], "quantElement", {
  QUANT: 'NOQUANT'
});
console.log(res33);  // >>> true

const res34 = await client.vEmb("quantSetNoQ", "quantElement");
console.log(`NOQUANT: ${res34}`);
// >>> NOQUANT: [1.262184977531433, 1.958230972290039]

const res35 = await client.vAdd("quantSetBin", [1.262185, 1.958231], "quantElement", {
  QUANT: 'BIN'
});
console.log(res35);  // >>> true

const res36 = await client.vEmb("quantSetBin", "quantElement");
console.log(`BIN: ${res36}`);
// >>> BIN: [1, 1]
```

##### PHP

```php
        $res31 = $r->vadd('quantSetQ8', [1.262185, 1.958231], 'quantElement', null, false,
            Predis\Command\Redis\VADD::QUANT_Q8
        );
        echo $res31 . PHP_EOL;
        // >>> 1

        $res32 = $r->vemb('quantSetQ8', 'quantElement');
        echo json_encode($res32) . PHP_EOL;
        // >>> [1.2643694877624512, 1.958230972290039]

        $res33 = $r->vadd('quantSetNoQ', [1.262185, 1.958231], 'quantElement', null, false,
            Predis\Command\Redis\VADD::QUANT_NOQUANT
        );
        echo $res33 . PHP_EOL;
        // >>> 1

        $res34 = $r->vemb('quantSetNoQ', 'quantElement');
        echo json_encode($res34) . PHP_EOL;
        // >>> [1.262184977531433, 1.958230972290039]

        $res35 = $r->vadd('quantSetBin', [1.262185, 1.958231], 'quantElement', null, false,
            Predis\Command\Redis\VADD::QUANT_BIN
        );
        echo $res35 . PHP_EOL;
        // >>> 1

        $res36 = $r->vemb('quantSetBin', 'quantElement');
        echo json_encode($res36) . PHP_EOL;
        // >>> [1, 1]
```

##### Python

```python
# Import `QuantizationOptions` enum using:
#
# from redis.commands.vectorset.commands import (
#   QuantizationOptions
# )
res31 = r.vset().vadd(
    "quantSetQ8", [1.262185, 1.958231],
    "quantElement",
    quantization=QuantizationOptions.Q8
)
print(res31)  # >>> 1

res32 = r.vset().vemb("quantSetQ8", "quantElement")
print(f"Q8: {res32}")
# >>> Q8: [1.2643694877624512, 1.958230972290039]

res33 = r.vset().vadd(
    "quantSetNoQ", [1.262185, 1.958231],
    "quantElement",
    quantization=QuantizationOptions.NOQUANT
)
print(res33)  # >>> 1

res34 = r.vset().vemb("quantSetNoQ", "quantElement")
print(f"NOQUANT: {res34}")
# >>> NOQUANT: [1.262184977531433, 1.958230972290039]

res35 = r.vset().vadd(
    "quantSetBin", [1.262185, 1.958231],
    "quantElement",
    quantization=QuantizationOptions.BIN
)
print(res35)  # >>> 1

res36 = r.vset().vemb("quantSetBin", "quantElement")
print(f"BIN: {res36}")
# >>> BIN: [1, 1]
```

##### Ruby

```ruby
res31 = r.vadd(
  'quantSetQ8', [1.262185, 1.958231],
  'quantElement',
  quantization: :q8
)
puts res31 # >>> true

res32 = r.vemb('quantSetQ8', 'quantElement')
puts "Q8: #{res32}"
# >>> Q8: [1.2643694877624512, 1.958230972290039]

res33 = r.vadd(
  'quantSetNoQ', [1.262185, 1.958231],
  'quantElement',
  quantization: :noquant
)
puts res33 # >>> true

res34 = r.vemb('quantSetNoQ', 'quantElement')
puts "NOQUANT: #{res34}"
# >>> NOQUANT: [1.262184977531433, 1.958230972290039]

res35 = r.vadd(
  'quantSetBin', [1.262185, 1.958231],
  'quantElement',
  quantization: :bin
)
puts res35 # >>> true

res36 = r.vemb('quantSetBin', 'quantElement')
puts "BIN: #{res36}"
# >>> BIN: [1.0, 1.0]
```

##### Rust (Asynchronous)

```rust
        let opts = VAddOptions::default().set_quantization(VectorQuantization::Q8);
        if let Ok(res) = r
            .vadd_options(
                "quantSetQ8",
                VectorAddInput::Values(EmbeddingInput::Float64(&[1.262185, 1.958231])),
                "quantElement",
                &opts,
            )
            .await
        {
            let res: bool = res;
            println!("{res}"); // >>> true
        }

        if let Ok(res) = r.vemb("quantSetQ8", "quantElement").await {
            let res: Vec<f64> = res;
            println!("{res:?}");
            // >>> [1.2643694877624512, 1.958230972290039]
        }

        let opts = VAddOptions::default().set_quantization(VectorQuantization::NoQuant);
        if let Ok(res) = r
            .vadd_options(
                "quantSetNoQ",
                VectorAddInput::Values(EmbeddingInput::Float64(&[1.262185, 1.958231])),
                "quantElement",
                &opts,
            )
            .await
        {
            let res: bool = res;
            println!("{res}"); // >>> true
        }

        if let Ok(res) = r.vemb("quantSetNoQ", "quantElement").await {
            let res: Vec<f64> = res;
            println!("{res:?}");
            // >>> [1.262184977531433, 1.958230972290039]
        }

        let opts = VAddOptions::default().set_quantization(VectorQuantization::Bin);
        if let Ok(res) = r
            .vadd_options(
                "quantSetBin",
                VectorAddInput::Values(EmbeddingInput::Float64(&[1.262185, 1.958231])),
                "quantElement",
                &opts,
            )
            .await
        {
            let res: bool = res;
            println!("{res}"); // >>> true
        }

        if let Ok(res) = r.vemb("quantSetBin", "quantElement").await {
            let res: Vec<f64> = res;
            println!("{res:?}"); // >>> [1.0, 1.0]
        }
```

##### Rust (Synchronous)

```rust
        let opts = VAddOptions::default().set_quantization(VectorQuantization::Q8);
        if let Ok(res) = r.vadd_options(
            "quantSetQ8",
            VectorAddInput::Values(EmbeddingInput::Float64(&[1.262185, 1.958231])),
            "quantElement",
            &opts,
        ) {
            let res: bool = res;
            println!("{res}"); // >>> true
        }

        if let Ok(res) = r.vemb("quantSetQ8", "quantElement") {
            let res: Vec<f64> = res;
            println!("{res:?}");
            // >>> [1.2643694877624512, 1.958230972290039]
        }

        let opts = VAddOptions::default().set_quantization(VectorQuantization::NoQuant);
        if let Ok(res) = r.vadd_options(
            "quantSetNoQ",
            VectorAddInput::Values(EmbeddingInput::Float64(&[1.262185, 1.958231])),
            "quantElement",
            &opts,
        ) {
            let res: bool = res;
            println!("{res}"); // >>> true
        }

        if let Ok(res) = r.vemb("quantSetNoQ", "quantElement") {
            let res: Vec<f64> = res;
            println!("{res:?}");
            // >>> [1.262184977531433, 1.958230972290039]
        }

        let opts = VAddOptions::default().set_quantization(VectorQuantization::Bin);
        if let Ok(res) = r.vadd_options(
            "quantSetBin",
            VectorAddInput::Values(EmbeddingInput::Float64(&[1.262185, 1.958231])),
            "quantElement",
            &opts,
        ) {
            let res: bool = res;
            println!("{res}"); // >>> true
        }

        if let Ok(res) = r.vemb("quantSetBin", "quantElement") {
            let res: Vec<f64> = res;
            println!("{res:?}"); // >>> [1.0, 1.0]
        }
```



## Hiệu năng xoá (Deletion performance)

Xoá các vector set lớn bằng [`DEL`](https://redis.io/docs/latest/commands/del) có thể gây ra các đợt tăng độ trễ đột biến (latency spike):

- Redis phải gỡ liên kết và tái cấu trúc nhiều node của đồ thị.
- Độ trễ dễ thấy nhất khi xoá hàng triệu phần tử.

## Hiệu năng lưu và nạp (Save and load performance)

Vector set lưu và nạp toàn bộ cấu trúc đồ thị HNSW:

- Việc nạp lại từ đĩa nhanh và không cần xây dựng lại đồ thị.

Ví dụ: Một vector set 3 triệu phần tử với 300 thành phần (chiều) được nạp trong khoảng ~15 giây.

## Tóm tắt các mẹo tinh chỉnh (Summary of tuning tips)

| Yếu tố (Factor) | Ảnh hưởng tới hiệu năng        | Mẹo (Tip)                                      |
|------------|-------------------------------------|------------------------------------------------|
| `EF`       | Truy vấn chậm hơn nhưng recall cao hơn | Bắt đầu thấp (ví dụ 200) rồi tăng dần để tinh chỉnh |
| `M`        | Tốn bộ nhớ hơn trên mỗi node, recall tốt hơn | Dùng mặc định trừ khi recall quá thấp |
| Kiểu quant | Binary nhanh nhất, `FP32` chậm nhất | Dùng `Q8` hoặc `BIN` trừ khi cần độ chính xác đầy đủ |
| `CAS`      | Chèn nhanh hơn nhờ đa luồng         | Dùng khi cần thông lượng ghi cao               |

## Xem thêm (See also)

- [Sử dụng bộ nhớ (Memory usage)](https://redis.io/docs/latest/develop/data-types/vector-sets/memory)
- [Khả năng mở rộng (Scalability)](https://redis.io/docs/latest/develop/data-types/vector-sets/scalability)
- [Tìm kiếm có lọc (Filtered search)](https://redis.io/docs/latest/develop/data-types/vector-sets/filtered-search)

