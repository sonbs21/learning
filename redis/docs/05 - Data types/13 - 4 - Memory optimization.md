# Tối ưu bộ nhớ (Memory optimization)

> Nguồn: <https://redis.io/docs/latest/develop/data-types/vector-sets/memory/>
> Tìm hiểu cách tối ưu mức tiêu thụ bộ nhớ trong Redis vector sets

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


## Tổng quan (Overview)

Redis vector sets hoạt động hiệu quả, nhưng việc đánh chỉ mục tương đồng vector và duyệt đồ thị đòi hỏi sự đánh đổi về bộ nhớ. Hướng dẫn này giúp bạn quản lý việc sử dụng bộ nhớ thông qua lượng tử hoá (quantization), tinh chỉnh đồ thị và lựa chọn thuộc tính.

## Các chế độ lượng tử hoá (Quantization modes)

Vector set hỗ trợ ba mức lượng tử hoá:

| Chế độ     | Bộ nhớ sử dụng | Recall | Ghi chú                         |
|------------|---------------|--------|---------------------------------|
| `Q8`       | nhỏ hơn 4 lần  | Cao    | Mặc định, nhanh và chính xác    |
| `BIN`      | nhỏ hơn 32 lần | Thấp hơn | Nhanh nhất, tốt nhất cho tìm kiếm thô |
| `NOQUANT`  | Kích thước đầy đủ | Cao nhất | Chính xác nhất, chậm nhất |

Hãy dùng `Q8`, trừ khi use case của bạn đòi hỏi độ chính xác cực cao (dùng `NOQUANT`) hoặc hiệu quả cực cao (dùng `BIN`).

## Bộ nhớ của cấu trúc đồ thị (Graph structure memory)

Đồ thị HNSW lưu nhiều kết nối trên mỗi node. Mỗi node:

- Có trung bình `M * 2 + M * 0.33` con trỏ (mặc định M = 16).
- Lưu mỗi con trỏ bằng 8 byte.
- Cấp phát khoảng ~1.33 tầng (layer) cho mỗi node.

> Một node đơn lẻ với M = 64 có thể tiêu tốn khoảng ~1 KB chỉ riêng cho các liên kết.

Để giảm bộ nhớ:

- Giảm `M` để thu nhỏ số kết nối trên mỗi node.
- Tránh đặt `M` lớn không cần thiết, trừ khi cần cải thiện recall.

## Kích thước thuộc tính và nhãn (Attribute and label size)

Mỗi node lưu:

- Một nhãn dạng string (tên phần tử)
- Chuỗi thuộc tính JSON (tuỳ chọn)

Mẹo:

- Dùng string ngắn, độ dài cố định cho nhãn.
- Giữ JSON thuộc tính tối giản và phẳng. Ví dụ, dùng `{"year":2020}` thay vì dữ liệu lồng nhau.

## Số chiều vector (Vector dimension)

Vector nhiều chiều làm tăng dung lượng lưu trữ:

- 300 thành phần ở `FP32` = 1200 byte/vector
- 300 thành phần ở `Q8` = 300 byte/vector

Bạn có thể giảm con số này bằng tuỳ chọn `REDUCE` khi gọi [`VADD`](https://redis.io/docs/latest/commands/vadd), tuỳ chọn này áp dụng [phép chiếu ngẫu nhiên (random projection)](https://en.wikipedia.org/wiki/Random_projection):

*Giảm số chiều: Dùng tuỳ chọn REDUCE với VADD để áp dụng phép chiếu ngẫu nhiên và giảm số chiều vector khi bạn cần tối ưu bộ nhớ mà vẫn giữ chất lượng tìm kiếm*

**Độ khó (Difficulty):** Nâng cao (Advanced)

**Lệnh (Commands):** VDIM

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python, Ruby, Rust (Asynchronous), Rust (Synchronous)

##### Redis CLI

```
>VADD setNotReduced VALUES 300 ... element
(integer) 1
> VDIM setNotReduced
(integer) 300

>VADD setReduced REDUCE 100 VALUES 300 ... element
(integer) 1
> VDIM setReduced
(integer) 100
```

##### C#

```csharp
        float[] values = Enumerable.Range(0, 300).Select(x => (float)(x / 299.0)).ToArray();
        bool addedNotReduced = db.VectorSetAdd("setNotReduced", VectorSetAddRequest.Member("element", values, null));
        Console.WriteLine(addedNotReduced); // >>> True
        Console.WriteLine(db.VectorSetDimension("setNotReduced")); // >>> 300

        VectorSetAddRequest addReduced = VectorSetAddRequest.Member("element", values, null);
        addReduced.ReducedDimensions = 100;
        bool addedReduced = db.VectorSetAdd("setReduced", addReduced);
        Console.WriteLine(addedReduced); // >>> True
        Console.WriteLine(db.VectorSetDimension("setReduced")); // >>> 100
```

##### Go

```go
	// Create a vector with 300 dimensions
	values := make([]float64, 300)

	for i := 0; i < 300; i++ {
		values[i] = float64(i) / 299
	}

	vecLarge := &redis.VectorValues{Val: values}

	// Add without reduction
	res1, err := rdb.VAdd(ctx, "setNotReduced", "element", vecLarge).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res1) // >>> true

	dim1, err := rdb.VDim(ctx, "setNotReduced").Result()

	if err != nil {
		panic(err)
	}

	fmt.Printf("Dimension without reduction: %d\n", dim1)
	// >>> Dimension without reduction: 300

	// Add with reduction to 100 dimensions
	res2, err := rdb.VAddWithArgs(ctx, "setReduced", "element", vecLarge,
		&redis.VAddArgs{
			Reduce: 100,
		},
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res2) // >>> true

	dim2, err := rdb.VDim(ctx, "setReduced").Result()

	if err != nil {
		panic(err)
	}

	fmt.Printf("Dimension after reduction: %d\n", dim2)
	// >>> Dimension after reduction: 100
```

##### Java (Asynchronous - Lettuce)

```java
            // Create a list of 300 arbitrary values.
            Double[] values = new Double[300];
            for (int i = 0; i < 300; i++) {
                values[i] = (double) i / 299;
            }

            CompletableFuture<Void> dimensionalityReductionOperations = asyncCommands.vadd("setNotReduced", "element", values)
                    .thenCompose(result -> {
                        System.out.println(result); // >>> true
                        return asyncCommands.vdim("setNotReduced");
                    }).thenCompose(result -> {
                        System.out.println(result); // >>> 300
                        return asyncCommands.vadd("setReduced", 100, "element", values);
                    }).thenCompose(result -> {
                        System.out.println(result); // >>> true
                        return asyncCommands.vdim("setReduced");
                    }).thenAccept(result -> {
                        System.out.println(result); // >>> 100
                    }).toCompletableFuture();
```

##### Java (Reactive - Lettuce)

```java
            // Create a list of 300 arbitrary values.
            Double[] values = new Double[300];
            for (int i = 0; i < 300; i++) {
                values[i] = (double) i / 299;
            }

            Mono<Void> dimensionalityReductionOperations = reactiveCommands.vadd("setNotReduced", "element", values)
                    .doOnNext(result -> {
                        System.out.println(result); // >>> true
                    }).flatMap(result -> reactiveCommands.vdim("setNotReduced")).doOnNext(result -> {
                        System.out.println(result); // >>> 300
                    }).flatMap(result -> reactiveCommands.vadd("setReduced", 100, "element", values)).doOnNext(result -> {
                        System.out.println(result); // >>> true
                    }).flatMap(result -> reactiveCommands.vdim("setReduced")).doOnNext(result -> {
                        System.out.println(result); // >>> 100
                    }).then();
```

##### Java (Synchronous - Jedis)

```java
      float[] values = new float[300];
      for (int i = 0; i < 300; i++)
        values[i] = i / 299.0f;

      boolean res37 = jedis.vadd("setNotReduced", values, "element");
      System.out.println(res37); // >>> true

      long res38 = jedis.vdim("setNotReduced");
      System.out.println(res38); // >>> 300

      boolean res39 = jedis.vadd("setReduced", values, "element", 100, new VAddParams());
      System.out.println(res39); // >>> true

      long res40 = jedis.vdim("setReduced");
      System.out.println(res40); // >>> 100
```

##### JavaScript (Node.js)

```javascript
// Create a list of 300 arbitrary values.
const values = Array.from({length: 300}, (_, x) => x / 299);

const res37 = await client.vAdd("setNotReduced", values, "element");
console.log(res37);  // >>> true

const res38 = await client.vDim("setNotReduced");
console.log(res38);  // >>> 300

const res39 = await client.vAdd("setReduced", values, "element", {
  REDUCE: 100
});
console.log(res39);  // >>> true

const res40 = await client.vDim("setReduced");
console.log(res40);  // >>> 100
```

##### PHP

```php
        $values = array();

        for ($i = 0; $i < 300; $i++) {
            $values[] = $i / 299.0;
        }

        $res37 = $r->vadd('setNotReduced', $values, 'element');
        echo $res37 . PHP_EOL;
        // >>> 1

        $res38 = $r->vdim('setNotReduced');
        echo $res38 . PHP_EOL;
        // >>> 300

        $res39 = $r->vadd('setReduced', $values, 'element', 100);
        echo $res39 . PHP_EOL;
        // >>> 1

        $res40 = $r->vdim('setReduced');
        echo $res40 . PHP_EOL;
        // >>> 100
```

##### Python

```python
# Create a list of 300 arbitrary values.
values = [x / 299 for x in range(300)]

res37 = r.vset().vadd(
    "setNotReduced",
    values,
    "element"
)
print(res37)  # >>> 1

res38 = r.vset().vdim("setNotReduced")
print(res38)  # >>> 300

res39 = r.vset().vadd(
    "setReduced",
    values,
    "element",
    reduce_dim=100
)
print(res39)  # >>> 1

res40 = r.vset().vdim("setReduced")  # >>> 100
print(res40)
```

##### Ruby

```ruby
# Create a list of 300 arbitrary values.
values = (0...300).map { |x| x / 299.0 }

res37 = r.vadd(
  'setNotReduced',
  values,
  'element'
)
puts res37 # >>> true

res38 = r.vdim('setNotReduced')
puts res38 # >>> 300

res39 = r.vadd(
  'setReduced',
  values,
  'element',
  reduce: 100
)
puts res39 # >>> true

res40 = r.vdim('setReduced')
puts res40 # >>> 100
```

##### Rust (Asynchronous)

```rust
        let values: Vec<f64> = (0..300).map(|i| i as f64 / 299.0).collect();

        if let Ok(res) = r
            .vadd(
                "setNotReduced",
                VectorAddInput::Values(EmbeddingInput::Float64(&values)),
                "element",
            )
            .await
        {
            let res: bool = res;
            println!("{res}"); // >>> true
        }

        if let Ok(res) = r.vdim("setNotReduced").await {
            let res: usize = res;
            println!("{res}"); // >>> 300
        }

        let opts = VAddOptions::default().set_reduction_dimension(100);
        if let Ok(res) = r
            .vadd_options(
                "setReduced",
                VectorAddInput::Values(EmbeddingInput::Float64(&values)),
                "element",
                &opts,
            )
            .await
        {
            let res: bool = res;
            println!("{res}"); // >>> true
        }

        if let Ok(res) = r.vdim("setReduced").await {
            let res: usize = res;
            println!("{res}"); // >>> 100
        }
```

##### Rust (Synchronous)

```rust
        let values: Vec<f64> = (0..300).map(|i| i as f64 / 299.0).collect();

        if let Ok(res) = r.vadd(
            "setNotReduced",
            VectorAddInput::Values(EmbeddingInput::Float64(&values)),
            "element",
        ) {
            let res: bool = res;
            println!("{res}"); // >>> true
        }

        if let Ok(res) = r.vdim("setNotReduced") {
            let res: usize = res;
            println!("{res}"); // >>> 300
        }

        let opts = VAddOptions::default().set_reduction_dimension(100);
        if let Ok(res) = r.vadd_options(
            "setReduced",
            VectorAddInput::Values(EmbeddingInput::Float64(&values)),
            "element",
            &opts,
        ) {
            let res: bool = res;
            println!("{res}"); // >>> true
        }

        if let Ok(res) = r.vdim("setReduced") {
            let res: usize = res;
            println!("{res}"); // >>> 100
        }
```



Thao tác này chiếu một vector 300 chiều xuống còn 100 chiều, giảm kích thước và cải thiện tốc độ, đổi lại mất đi một phần recall.

## Tóm tắt (Summary)

| Chiến lược (Strategy) | Hiệu quả (Effect)                      |
|---------------------|------------------------------------------|
| Dùng `Q8`           | Đánh đổi tốt nhất cho hầu hết use case   |
| Dùng `BIN`          | Bộ nhớ tối thiểu, tìm kiếm nhanh nhất    |
| Giảm `M`            | Thu nhỏ kích thước đồ thị liên kết HNSW  |
| Giảm số chiều       | Cắt giảm bộ nhớ trên mỗi vector          |
| Tối giản JSON       | Thuộc tính nhỏ hơn, ít bộ nhớ hơn trên mỗi node |

## Xem thêm (See also)

- [Hiệu năng (Performance)](https://redis.io/docs/latest/develop/data-types/vector-sets/performance)
- [Khả năng mở rộng (Scalability)](https://redis.io/docs/latest/develop/data-types/vector-sets/scalability)

