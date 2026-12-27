# Count-min sketch

> Nguồn: <https://redis.io/docs/latest/develop/data-types/probabilistic/count-min-sketch/>
> Count-min sketch là một cấu trúc dữ liệu xác suất ước lượng tần suất của một phần tử trong một luồng dữ liệu (data stream)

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


### Tóm tắt các lệnh Count-min sketch (Count-min sketch command summary)

**6 lệnh trong nhóm này:**

[Xem tất cả các lệnh cms](https://redis.io/commands/?group=cms)

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [CMS.INCRBY](https://redis.io/commands/cms.incrby/) | Tăng bộ đếm của một hoặc nhiều phần tử thêm một lượng increment, có thể là số âm | O(n) với n là số phần tử | 2.0.0 |
| [CMS.INFO](https://redis.io/commands/cms.info/) | Trả về thông tin về một sketch | O(1) | 2.0.0 |
| [CMS.INITBYDIM](https://redis.io/commands/cms.initbydim/) | Khởi tạo một Count-Min Sketch với kích thước (dimensions) do user chỉ định | O(1) | 2.0.0 |
| [CMS.INITBYPROB](https://redis.io/commands/cms.initbyprob/) | Khởi tạo một Count-Min Sketch đáp ứng các mức sai số yêu cầu. | O(1) | 2.0.0 |
| [CMS.MERGE](https://redis.io/commands/cms.merge/) | Gộp nhiều sketch thành một sketch | O(n) với n là số sketch | 2.0.0 |
| [CMS.QUERY](https://redis.io/commands/cms.query/) | Trả về bộ đếm của một hoặc nhiều phần tử trong một sketch | O(n) với n là số phần tử | 2.0.0 |



Count-Min Sketch là một cấu trúc dữ liệu xác suất trong Redis Open Source, có thể dùng để ước lượng tần suất của các sự kiện/phần tử trong một luồng dữ liệu.

Nó dùng không gian dưới tuyến tính (sub-linear) với cái giá là đếm dư một số sự kiện do va chạm (collision). Nó tiêu thụ một luồng các sự kiện/phần tử và giữ các bộ đếm ước lượng tần suất của chúng.

Điều rất quan trọng cần biết là các kết quả từ Count-min sketch thấp hơn một ngưỡng nhất định (được xác định bởi `error_rate`) nên bị bỏ qua, và thường thậm chí được xấp xỉ về 0. Vì vậy Count-min sketch đúng là một cấu trúc dữ liệu để đếm tần suất phần tử trong một luồng, nhưng nó chỉ hữu ích với các giá trị đếm cao. Các giá trị đếm rất thấp nên bị bỏ qua như nhiễu.

## Các trường hợp sử dụng (Use cases)

**Sản phẩm (bán lẻ, cửa hàng online) — Products (retail, online shops)**

Ứng dụng này trả lời câu hỏi: Doanh số (trong một ngày nhất định) của một sản phẩm là bao nhiêu?

Dùng một Count-Min sketch được tạo cho mỗi ngày (mỗi kỳ). Mỗi lượt bán sản phẩm được đưa vào CMS. CMS cho kết quả khá chính xác với các sản phẩm đóng góp nhiều nhất vào doanh số. Các sản phẩm chiếm tỷ lệ thấp trong tổng doanh số bị bỏ qua.



## Ví dụ (Examples)
Giả sử bạn chọn tỷ lệ lỗi 0.1% (0.001) với độ chắc chắn 99.8% (0.998). Nghĩa là bạn có xác suất lỗi 0.2% (0.002). Sketch của bạn cố gắng giữ sai số trong khoảng 0.1% của tổng số đếm của mọi phần tử bạn đã thêm. Có 0.2% khả năng sai số vượt quá mức này — chẳng hạn khi một phần tử dưới ngưỡng bị trùng (overlap) với một phần tử trên ngưỡng. Khi bạn thêm vài phần tử vào CMS và đánh giá tần suất của chúng, hãy nhớ rằng với một mẫu nhỏ như vậy, va chạm là hiếm, giống như với các cấu trúc dữ liệu xác suất khác.

*Các thao tác Count-min sketch: Dùng CMS.INITBYPROB để tạo sketch, CMS.INCRBY để tăng bộ đếm của phần tử, CMS.QUERY để ước lượng tần suất, và CMS.INFO để kiểm tra các thuộc tính của sketch khi bạn cần ước lượng tần suất phần tử trong một luồng dữ liệu*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** CMS.INITBYPROB, CMS.INCRBY, CMS.QUERY, CMS.INFO

**Độ phức tạp (Complexity):**
- CMS.INITBYPROB: O(1)
- CMS.INCRBY: O(n)
- CMS.QUERY: O(n)
- CMS.INFO: O(1)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python

##### Redis CLI

```
> CMS.INITBYPROB bikes:profit 0.001 0.002
OK
> CMS.INCRBY bikes:profit "Smokey Mountain Striker" 100
1) (integer) 100
> CMS.INCRBY bikes:profit "Rocky Mountain Racer" 200 "Cloudy City Cruiser" 150
1) (integer) 200
2) (integer) 150
> CMS.QUERY bikes:profit "Smokey Mountain Striker" "Rocky Mountain Racer" "Cloudy City Cruiser" "Terrible Bike Name"
1) (integer) 100
2) (integer) 200
3) (integer) 150
4) (integer) 0
> CMS.INFO bikes:profit
1) width
2) (integer) 2000
3) depth
4) (integer) 9
5) count
6) (integer) 450
```

##### C#

```csharp
        bool res1 = db.CMS().InitByProb("bikes:profit", 0.001, 0.002);
        Console.WriteLine(res1);    // >>> True

        long res2 = db.CMS().IncrBy("bikes:profit", "Smoky Mountain Striker", 100);
        Console.WriteLine(res2);    // >>> 100

        long[] res3 = db.CMS().IncrBy("bikes:profit",
            [
                new("Rocky Mountain Racer", 200),
                new("Cloudy City Cruiser", 150)
            ]
        );
        Console.WriteLine(string.Join(", ", res3)); // >>> 200, 150

        long[] res4 = db.CMS().Query("bikes:profit", new RedisValue[] { "Smoky Mountain Striker" });
        Console.WriteLine(string.Join(", ", res4)); // >>> 100

        CmsInformation res5 = db.CMS().Info("bikes:profit");
        Console.WriteLine($"Width: {res5.Width}, Depth: {res5.Depth}, Count: {res5.Count}");
        // >>> Width: 2000, Depth: 9, Count: 450
```

##### Go

```go
	res1, err := rdb.CMSInitByProb(ctx, "bikes:profit", 0.001, 0.002).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res1) // >>> OK

	res2, err := rdb.CMSIncrBy(ctx, "bikes:profit",
		"Smoky Mountain Striker", 100,
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res2) // >>> [100]

	res3, err := rdb.CMSIncrBy(ctx, "bikes:profit",
		"Rocky Mountain Racer", 200,
		"Cloudy City Cruiser", 150,
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res3) // >>> [200 150]

	res4, err := rdb.CMSQuery(ctx, "bikes:profit",
		"Smoky Mountain Striker",
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res4) // >>> [100]

	res5, err := rdb.CMSInfo(ctx, "bikes:profit").Result()

	if err != nil {
		panic(err)
	}

	fmt.Printf("Width: %v, Depth: %v, Count: %v",
		res5.Width, res5.Depth, res5.Count)
	// >>> Width: 2000, Depth: 9, Count: 450
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> cmsExample = asyncCommands
                    .cmsInitByProb("bikes:profit", 0.001, 0.002)
                    .thenCompose(res1 -> {
                        System.out.println(res1);
                        // >>> OK
                        return asyncCommands.cmsIncrBy("bikes:profit",
                                IncrementPair.of("Smoky Mountain Striker", 100L));
                    })
                    .thenCompose(res2 -> {
                        System.out.println(res2);
                        // >>> [100]
                        return asyncCommands.cmsIncrBy("bikes:profit",
                                IncrementPair.of("Rocky Mountain Racer", 200L),
                                IncrementPair.of("Cloudy City Cruiser", 150L));
                    })
                    .thenCompose(res3 -> {
                        System.out.println(res3);
                        // >>> [200, 150]
                        return asyncCommands.cmsQuery("bikes:profit", "Smoky Mountain Striker");
                    })
                    .thenCompose(res4 -> {
                        System.out.println(res4);
                        // >>> [100]
                        return asyncCommands.cmsInfo("bikes:profit");
                    })
                    .thenAccept(res5 -> {
                        System.out.println(res5.getWidth() + " " + res5.getDepth() + " " + res5.getCount());
                        // >>> 2000 9 450
                    })
                    .toCompletableFuture();

            cmsExample.join();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Void> cmsExample = reactiveCommands
                    .cmsInitByProb("bikes:profit", 0.001, 0.002)
                    .doOnNext(res1 -> {
                        System.out.println(res1);
                        // >>> OK
                    })
                    .thenMany(reactiveCommands.cmsIncrBy("bikes:profit",
                            IncrementPair.of("Smoky Mountain Striker", 100L)))
                    .collectList()
                    .doOnNext(res2 -> {
                        System.out.println(res2);
                        // >>> [100]
                    })
                    .thenMany(reactiveCommands.cmsIncrBy("bikes:profit",
                            IncrementPair.of("Rocky Mountain Racer", 200L),
                            IncrementPair.of("Cloudy City Cruiser", 150L)))
                    .collectList()
                    .doOnNext(res3 -> {
                        System.out.println(res3);
                        // >>> [200, 150]
                    })
                    .thenMany(reactiveCommands.cmsQuery("bikes:profit", "Smoky Mountain Striker"))
                    .collectList()
                    .doOnNext(res4 -> {
                        System.out.println(res4);
                        // >>> [100]
                    })
                    .then(reactiveCommands.cmsInfo("bikes:profit"))
                    .doOnNext(res5 -> {
                        System.out.println(res5.getWidth() + " " + res5.getDepth() + " " + res5.getCount());
                        // >>> 2000 9 450
                    })
                    .then();

            cmsExample.block();
```

##### Java (Synchronous - Jedis)

```java
    String res1 = jedis.cmsInitByProb("bikes:profit", 0.001d, 0.002d);
    System.out.println(res1); // >>> OK

    long res2 = jedis.cmsIncrBy("bikes:profit", "Smoky Mountain Striker", 100L);
    System.out.println(res2); // >>> 100

    List<Long> res3 = jedis.cmsIncrBy("bikes:profit", new HashMap<String, Long>() {{
      put("Rocky Mountain Racer", 200L);
      put("Cloudy City Cruiser", 150L);
    }});
    System.out.println(res3); // >>> [200, 150]

    List<Long> res4 = jedis.cmsQuery("bikes:profit", "Smoky Mountain Striker");
    System.out.println(res4); // >>> [100]

    Map<String, Object> res5 = jedis.cmsInfo("bikes:profit");
    System.out.println(res5.get("width") + " " + res5.get("depth") + " " + res5.get("count")); // >>> 2000 9 450
```

##### JavaScript (Node.js)

```javascript
const res1 = await client.cms.initByProb('bikes:profit', 0.001, 0.002);
console.log(res1);  // >>> OK

const res2 = await client.cms.incrBy('bikes:profit', {
    item: 'Smoky Mountain Striker',
    incrementBy: 100
});
console.log(res2);  // >>> [100]

const res3 = await client.cms.incrBy('bikes:profit', [
  {
    item: 'Rocky Mountain Racer',
    incrementBy: 200
  },
  {
    item: 'Cloudy City Cruiser',
    incrementBy: 150
  }
]);
console.log(res3);  // >>> [200, 150]

const res4 = await client.cms.query('bikes:profit', 'Smoky Mountain Striker');
console.log(res4);  // >>> [100]

const res5 = await client.cms.info('bikes:profit');
console.log(res5.width, res5.depth, res5.count);  // >>> 2000 9 450
```

##### PHP

```php
        $res1 = $r->cmsinitbyprob('bikes:profit', 0.001, 0.002);
        echo $res1 . PHP_EOL;
        // >>> OK

        $res2 = $r->cmsincrby('bikes:profit', 'Smoky Mountain Striker', 100);
        echo json_encode($res2) . PHP_EOL;
        // >>> [100]

        $res3 = $r->cmsincrby(
            'bikes:profit',
            'Rocky Mountain Racer', 200,
            'Cloudy City Cruiser', 150
        );
        echo json_encode($res3) . PHP_EOL;
        // >>> [200,150]

        $res4 = $r->cmsquery('bikes:profit', 'Smoky Mountain Striker');
        echo json_encode($res4) . PHP_EOL;
        // >>> [100]

        $res5 = $r->cmsinfo('bikes:profit');
        echo $res5['width'] . ' ' . $res5['depth'] . ' ' . $res5['count'] . PHP_EOL;
        // >>> 2000 9 450
```

##### Python

```python
res1 = r.cms().initbyprob("bikes:profit", 0.001, 0.002)
print(res1)  # >>> True

res2 = r.cms().incrby("bikes:profit", ["Smoky Mountain Striker"], [100])
print(res2)  # >>> [100]

res3 = r.cms().incrby(
    "bikes:profit", ["Rocky Mountain Racer", "Cloudy City Cruiser"], [200, 150]
)
print(res3)  # >>> [200, 150]

res4 = r.cms().query("bikes:profit", "Smoky Mountain Striker")
print(res4)  # >>> [100]

res5 = r.cms().info("bikes:profit")
print(res5.width, res5.depth, res5.count)  # >>> 2000 9 450
```



##### Ví dụ 1 (Example 1):
Nếu ta có một phân phối đều gồm 1000 phần tử, mỗi phần tử có số đếm khoảng 500, thì ngưỡng sẽ là 500:

```
threshold = error * total_count  = 0.001 * (1000*500) = 500
```

Điều này cho thấy CMS có lẽ không phải cấu trúc dữ liệu tốt nhất để đếm tần suất của một luồng phân phối đều.
Hãy thử giảm sai số xuống 0.01%:

```
threshold = error * total_count  = 0.0001 * (1000*500) = 100
```
Ngưỡng này trông đã chấp nhận được hơn, nhưng nó có nghĩa là ta sẽ cần một sketch có độ rộng lớn hơn `w = 2/error = 20 000` và kéo theo — nhiều bộ nhớ hơn.

##### Ví dụ 2 (Example 2):
Trong một ví dụ khác, hãy hình dung một phân phối chuẩn (gaussian) gồm 1000 phần tử, trong đó 800 phần tử có tổng số đếm là 400K (số đếm trung bình là 500) và 200 phần tử có tổng số đếm cao hơn nhiều là 1.6M (số đếm trung bình là 8000), khiến chúng trở thành các phần tử nặng (heavy hitters, "elephant flow"). Ngưỡng sau khi "nạp" sketch với cả 1000 phần tử sẽ là:

```
threshold = error * total_count = 0.001 * 2M = 2000
```

Ngưỡng này có vẻ nằm thoải mái giữa hai số đếm trung bình 500 và 8000, nên tỷ lệ lỗi được chọn ban đầu sẽ hoạt động tốt trong trường hợp này.


## Định kích thước (Sizing)

Mặc dù Count-Min sketch giống Bloom filter ở nhiều điểm, việc định kích thước cho nó phức tạp hơn đáng kể. Lệnh khởi tạo chỉ nhận hai tham số kích thước, nhưng bạn phải hiểu thấu đáo chúng nếu muốn có một sketch dùng được.

```
CMS.INITBYPROB key error probability
```

### 1. Sai số (Error)

Tham số `error` sẽ xác định độ rộng `w` của sketch, còn xác suất (probability) sẽ xác định số hàm băm (độ sâu `d`). Tỷ lệ lỗi ta chọn sẽ xác định ngưỡng mà phía trên nó ta có thể tin kết quả từ sketch. Mối tương quan là:
```
threshold = error * total_count 
```
hoặc
```
error = threshold/total_count
```

trong đó `total_count` là tổng số đếm của mọi phần tử, có thể lấy từ key `count` trong kết quả của lệnh [`CMS.INFO`](https://redis.io/docs/latest/commands/cms.info), và tất nhiên là động — nó thay đổi với mỗi lần tăng mới trong sketch. Lúc tạo, bạn có thể xấp xỉ `total_count` bằng tích của số đếm trung bình bạn dự kiến trong sketch và số phần tử trung bình.

Vì ngưỡng là một hàm của tổng số đếm trong filter, điều rất quan trọng cần lưu ý là nó sẽ tăng khi số đếm tăng, nhưng khi biết tổng số đếm ta luôn có thể tính ngưỡng một cách động. Nếu một kết quả nằm dưới ngưỡng — nó có thể bị loại bỏ.


### 2. Xác suất (Probability)

`probability` trong cấu trúc dữ liệu này biểu thị khả năng một phần tử có số đếm dưới ngưỡng bị va chạm với các phần tử có số đếm trên ngưỡng trên tất cả các sketch/độ sâu, do đó trả về số đếm nhỏ nhất (min-count) của một phần tử xuất hiện thường xuyên thay vì số đếm của chính nó.



## Hiệu năng (Performance)
Thêm, cập nhật và truy vấn phần tử trong CMS có độ phức tạp thời gian O(1).


## Nguồn học thuật (Academic sources)
- [An Improved Data Stream Summary: The Count-Min Sketch and its Applications](http://dimacs.rutgers.edu/~graham/pubs/papers/cm-full.pdf)

## Tài liệu tham khảo (References)
- [Count-Min Sketch: The Art and Science of Estimating Stuff](https://redis.com/blog/count-min-sketch-the-art-and-science-of-estimating-stuff/)
