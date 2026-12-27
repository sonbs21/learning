# Top-K

> Nguồn: <https://redis.io/docs/latest/develop/data-types/probabilistic/top-k/>
> Top-K là một cấu trúc dữ liệu xác suất cho phép bạn ước lượng các phần tử có tần suất cao nhất trong một luồng dữ liệu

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


### Tóm tắt các lệnh Top-K (Top-K command summary)

**7 lệnh trong nhóm này:**

[Xem tất cả các lệnh topk](https://redis.io/commands/?group=topk)

| Lệnh | Tóm tắt | Độ phức tạp | Từ phiên bản |
|---------|---------|------------|-------|
| [TOPK.ADD](https://redis.io/commands/topk.add/) | Thêm một phần tử vào sketch Top-k. Có thể thêm nhiều phần tử cùng lúc. | O(n * k) với n là số phần tử và k là... | 2.0.0 |
| [TOPK.COUNT](https://redis.io/commands/topk.count/) | Trả về số đếm của một hoặc nhiều phần tử có trong sketch | O(n) với n là số phần tử | 2.0.0 |
| [TOPK.INCRBY](https://redis.io/commands/topk.incrby/) | Tăng số đếm của một hoặc nhiều phần tử thêm một lượng increment | O(n * k * incr) với n là số phần tử,... | 2.0.0 |
| [TOPK.INFO](https://redis.io/commands/topk.info/) | Trả về thông tin về một sketch | O(1) | 2.0.0 |
| [TOPK.LIST](https://redis.io/commands/topk.list/) | Trả về toàn bộ danh sách phần tử trong sketch Top-K. | O(k*log(k)) với k là giá trị của top-k | 2.0.0 |
| [TOPK.QUERY](https://redis.io/commands/topk.query/) | Kiểm tra xem một hoặc nhiều phần tử có nằm trong sketch hay không | O(n) với n là số phần tử | 2.0.0 |
| [TOPK.RESERVE](https://redis.io/commands/topk.reserve/) | Khởi tạo một sketch Top-K với các tham số được chỉ định | O(1) | 2.0.0 |



Top K là một cấu trúc dữ liệu xác suất trong Redis Open Source, dùng để ước lượng `K` phần tử có thứ hạng cao nhất từ một luồng dữ liệu.

"Thứ hạng cao nhất" ở đây nghĩa là "các phần tử gắn với số hoặc điểm cao nhất", trong đó điểm có thể là số lần phần tử xuất hiện trong luồng — điều này khiến cấu trúc dữ liệu này rất phù hợp để tìm các phần tử có tần suất cao nhất trong một luồng.
Một ứng dụng rất phổ biến là phát hiện bất thường mạng và tấn công DDoS, nơi Top K có thể trả lời câu hỏi: Có sự gia tăng đột ngột trong lưu lượng request tới cùng một địa chỉ hoặc từ cùng một IP không?

Quả thật có một phần chức năng trùng lặp với Count-Min Sketch, nhưng hai cấu trúc dữ liệu này có những khác biệt và nên được áp dụng cho các use case khác nhau.

Bản hiện thực Top-K của Redis Open Source dựa trên thuật toán [HeavyKeepers](https://www.usenix.org/conference/atc18/presentation/gong) do Junzhi Gong và cộng sự trình bày. Nó loại bỏ một số cách tiếp cận cũ như "count-all" (đếm tất cả) và "admit-all-count-some" (nhận tất cả, đếm một số) để chuyển sang chiến lược "**count-with-exponential-decay**" (đếm với suy giảm theo hàm mũ), vốn thiên lệch chống lại các luồng nhỏ (mouse flows) và ít ảnh hưởng tới các luồng lớn (elephant flows). Bản hiện thực này dùng hai cấu trúc dữ liệu song song: một bảng băm (hash table) giữ các số đếm xác suất (rất giống Count-Min Sketch), và một min heap giữ `K` phần tử có số đếm cao nhất. Điều này đảm bảo độ chính xác cao với thời gian thực thi ngắn hơn so với các thuật toán xác suất trước đây, đồng thời giữ mức sử dụng bộ nhớ chỉ bằng một phần nhỏ so với mức thường cần cho một Sorted Set. Nó còn có lợi ích bổ sung là có thể nhận thông báo thời gian thực khi các phần tử được thêm vào hoặc bị loại khỏi danh sách Top K.

## Trường hợp sử dụng (Use case)

**Hashtag thịnh hành (nền tảng mạng xã hội, mạng phân phối tin tức) — Trending hashtags (social media platforms, news distribution networks)**

Ứng dụng này trả lời các câu hỏi:

- K hashtag nào được mọi người nhắc tới nhiều nhất trong X giờ qua?
- K tin tức nào có lượt đọc/xem cao nhất hôm nay?

Luồng dữ liệu là các bài đăng mạng xã hội đi vào, từ đó bạn tách ra các hashtag khác nhau.

Lệnh [`TOPK.LIST`](https://redis.io/docs/latest/commands/topk.list) có độ phức tạp thời gian `O(K*log(k))`, nên nếu `K` nhỏ thì không cần giữ một set hoặc sorted set riêng chứa mọi hashtag. Bạn có thể truy vấn trực tiếp từ chính Top K.



## Ví dụ (Example)

Ví dụ này sẽ cho bạn thấy cách theo dõi các từ khoá có chứa "bike" khi mua sắm online; ví dụ "bike store" và "bike handlebars". Thực hiện như sau.

* Dùng [`TOPK.RESERVE`](https://redis.io/docs/latest/commands/topk.reserve) để khởi tạo một sketch top K với các tham số cụ thể. Lưu ý: các tham số `width`, `depth` và `decay_constant` có thể bỏ qua, vì nếu không có chúng sẽ lần lượt được đặt về giá trị mặc định 7, 8 và 0.9.

 ```
 > TOPK.RESERVE key k width depth decay_constant
 ```

 * Dùng [`TOPK.ADD`](https://redis.io/docs/latest/commands/topk.add) để thêm phần tử vào sketch. Như bạn thấy, có thể thêm nhiều phần tử cùng lúc. Nếu một phần tử được trả về khi thêm các phần tử khác, điều đó có nghĩa là phần tử đó đã bị đẩy ra khỏi min heap của các phần tử top, ở ví dụ bên dưới nghĩa là phần tử được trả về không còn nằm trong top 5 nữa; nếu không thì `nil` được trả về. Điều này cho phép phát hiện động các phần tử nặng (heavy-hitter) khi chúng được đưa vào hoặc bị loại khỏi danh sách top K.

Trong ví dụ bên dưới, "pedals" thay thế chỗ của "handlebars", và "handlebars" được trả về sau khi "pedals" được thêm. Cũng lưu ý rằng việc thêm "store" và "seat" lần thứ hai không trả về gì, vì chúng đã nằm trong top K.

 * Dùng [`TOPK.LIST`](https://redis.io/docs/latest/commands/topk.list) để liệt kê các phần tử đã được đưa vào cho tới nay.

 * Dùng [`TOPK.QUERY`](https://redis.io/docs/latest/commands/topk.query) để xem một phần tử có nằm trong danh sách top K hay không. Giống như [`TOPK.ADD`](https://redis.io/docs/latest/commands/topk.add), có thể truy vấn nhiều phần tử cùng lúc.

*Các thao tác Top-K: Dùng TOPK.RESERVE để khởi tạo sketch, TOPK.ADD để theo dõi tần suất phần tử, TOPK.LIST để lấy các phần tử top, và TOPK.QUERY để kiểm tra thành viên khi bạn cần xác định các phần tử xuất hiện thường xuyên nhất trong một luồng dữ liệu*

**Độ khó (Difficulty):** Trung bình (Intermediate)

**Lệnh (Commands):** TOPK.RESERVE, TOPK.ADD, TOPK.LIST, TOPK.QUERY

**Độ phức tạp (Complexity):**
- TOPK.RESERVE: O(1)
- TOPK.ADD: O(n * k)
- TOPK.LIST: O(k*log(k)
- TOPK.QUERY: O(n)

**Có sẵn trong (Available in):** Redis CLI, C#, Go, Java (Asynchronous - Lettuce), Java (Reactive - Lettuce), Java (Synchronous - Jedis), JavaScript (Node.js), PHP, Python

##### Redis CLI

```
> TOPK.RESERVE bikes:keywords 5 2000 7 0.925
OK
> TOPK.ADD bikes:keywords store seat handlebars handles pedals tires store seat
1) (nil)
2) (nil)
3) (nil)
4) (nil)
5) (nil)
6) "handlebars"
7) (nil)
8) (nil)
> TOPK.LIST bikes:keywords
1) "store"
2) "seat"
3) "pedals"
4) "tires"
5) "handles"
> TOPK.QUERY bikes:keywords store handlebars
1) (integer) 1
2) (integer) 0
```

##### C#

```csharp
        bool res1 = db.TOPK().Reserve("bikes:keywords", 5, 2000, 7, 0.925);
        Console.WriteLine(res1);    // >>> True

        RedisResult[]? res2 = db.TOPK().Add("bikes:keywords",
                "store",
                "seat",
                "handlebars",
                "handles",
                "pedals",
                "tires",
                "store",
                "seat"
        );

        if (res2 is not null)
        {
            Console.WriteLine(string.Join(", ", string.Join(", ", res2.Select(r => $"{(r.IsNull ? "Null" : r)}"))));
            // >>> Null, Null, Null, Null, Null, handlebars, Null, Null
        }

        RedisResult[] res3 = db.TOPK().List("bikes:keywords");

        if (res3 is not null)
        {
            Console.WriteLine(string.Join(", ", string.Join(", ", res3.Select(r => $"{(r.IsNull ? "Null" : r)}"))));
            // >>> store, seat, pedals, tires, handles
        }

        bool[] res4 = db.TOPK().Query("bikes:keywords", "store", "handlebars");
        Console.WriteLine(string.Join(", ", res4)); // >>> True, False
```

##### Go

```go
	res1, err := rdb.TopKReserve(ctx, "bikes:keywords", 5).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res1) // >>> OK

	res2, err := rdb.TopKAdd(ctx, "bikes:keywords",
		"store",
		"seat",
		"handlebars",
		"handles",
		"pedals",
		"tires",
		"store",
		"seat",
	).Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res2) // >>> [     handlebars  ]

	res3, err := rdb.TopKList(ctx, "bikes:keywords").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res3) // [store seat pedals tires handles]

	res4, err := rdb.TopKQuery(ctx, "bikes:keywords", "store", "handlebars").Result()

	if err != nil {
		panic(err)
	}

	fmt.Println(res4) // [true false]
```

##### Java (Asynchronous - Lettuce)

```java
            CompletableFuture<Void> topKExample = asyncCommands
                    .topKReserve("bikes:keywords", 5L,
                            TopKReserveArgs.Builder.width(2000L).depth(7L).decay(0.925))
                    .thenCompose(res1 -> {
                        System.out.println(res1);
                        // >>> OK
                        return asyncCommands.topKAdd("bikes:keywords",
                                "store", "seat", "handlebars", "handles", "pedals",
                                "tires", "store", "seat");
                    })
                    .thenCompose(res2 -> {
                        System.out.println(res2);
                        // >>> [null, null, null, null, null, handlebars, null, null]
                        return asyncCommands.topKList("bikes:keywords");
                    })
                    .thenCompose(res3 -> {
                        System.out.println(res3);
                        // >>> [store, seat, pedals, tires, handles]
                        return asyncCommands.topKQuery("bikes:keywords", "store", "handlebars");
                    })
                    .thenAccept(res4 -> {
                        System.out.println(res4);
                        // >>> [true, false]
                    })
                    .toCompletableFuture();

            topKExample.join();
```

##### Java (Reactive - Lettuce)

```java
            Mono<Void> topKExample = reactiveCommands
                    .topKReserve("bikes:keywords", 5L,
                            TopKReserveArgs.Builder.width(2000L).depth(7L).decay(0.925))
                    .doOnNext(res1 -> {
                        System.out.println(res1);
                        // >>> OK
                    })
                    .thenMany(reactiveCommands.topKAdd("bikes:keywords",
                            "store", "seat", "handlebars", "handles", "pedals",
                            "tires", "store", "seat"))
                    .collectList()
                    .doOnNext(res2 -> {
                        System.out.println(res2);
                        // >>> [Value.empty, Value.empty, Value.empty, Value.empty, Value.empty, Value[handlebars], Value.empty, Value.empty]
                    })
                    .thenMany(reactiveCommands.topKList("bikes:keywords"))
                    .collectList()
                    .doOnNext(res3 -> {
                        System.out.println(res3);
                        // >>> [store, seat, pedals, tires, handles]
                    })
                    .thenMany(reactiveCommands.topKQuery("bikes:keywords", "store", "handlebars"))
                    .collectList()
                    .doOnNext(res4 -> {
                        System.out.println(res4);
                        // >>> [true, false]
                    })
                    .then();

            topKExample.block();
```

##### Java (Synchronous - Jedis)

```java
        String res1 = jedis.topkReserve("bikes:keywords", 5L, 2000L, 7L, 0.925D);
        System.out.println(res1); // >>> True

        List<String> res2 = jedis.topkAdd("bikes:keywords",
                "store",
                "seat",
                "handlebars",
                "handles",
                "pedals",
                "tires",
                "store",
                "seat");

        System.out.println(res2); // >>> [None, None, None, None, None, 'handlebars', None, None]

        List<String> res3 = jedis.topkList("bikes:keywords");
        System.out.println(res3); // >>> ['store', 'seat', 'pedals', 'tires', 'handles']

        List<Boolean> res4 = jedis.topkQuery("bikes:keywords", "store", "handlebars");
        System.out.println(res4); // >>> [1, 0]
```

##### JavaScript (Node.js)

```javascript
const res1 = await client.topK.reserve('bikes:keywords', 5, {
    width: 2000,
    depth: 7,
    decay: 0.925
});
console.log(res1);  // >>> OK

const res2 = await client.topK.add('bikes:keywords', [
  'store',
  'seat',
  'handlebars',
  'handles',
  'pedals',
  'tires',
  'store',
  'seat'
]);
console.log(res2);  // >>> [null, null, null, null, null, 'handlebars', null, null]

const res3 = await client.topK.list('bikes:keywords');
console.log(res3);  // >>> ['store', 'seat', 'pedals', 'tires', 'handles']

const res4 = await client.topK.query('bikes:keywords', ['store', 'handlebars']);
console.log(res4);  // >>> [true, false]
```

##### PHP

```php
        $res1 = $r->topkreserve('bikes:keywords', 5, 2000, 7, 0.925);
        echo $res1 . PHP_EOL;
        // >>> OK

        $res2 = $r->topkadd(
            'bikes:keywords',
            'store',
            'seat',
            'handlebars',
            'handles',
            'pedals',
            'tires',
            'store',
            'seat',
        );
        echo json_encode($res2) . PHP_EOL;
        // >>> [null,null,null,null,null,"handlebars",null,null]

        $res3 = $r->topklist('bikes:keywords');
        echo json_encode($res3) . PHP_EOL;
        // >>> ["store","seat","pedals","tires","handles"]

        $res4 = $r->topkquery('bikes:keywords', 'store', 'handlebars');
        echo json_encode($res4) . PHP_EOL;
        // >>> [1,0]
```

##### Python

```python
"""
Code samples for Top-K pages:
    https://redis.io/docs/latest/develop/data-types/probabilistic/top-k/
"""

import redis

r = redis.Redis(decode_responses=True)


res1 = r.topk().reserve("bikes:keywords", 5, 2000, 7, 0.925)
print(res1)  # >>> True

res2 = r.topk().add(
    "bikes:keywords",
    "store",
    "seat",
    "handlebars",
    "handles",
    "pedals",
    "tires",
    "store",
    "seat",
)
print(res2)  # >>> [None, None, None, None, None, 'handlebars', None, None]

res3 = r.topk().list("bikes:keywords")
print(res3)  # >>> ['store', 'seat', 'pedals', 'tires', 'handles']

res4 = r.topk().query("bikes:keywords", "store", "handlebars")
print(res4)  # >>> [1, 0]

```



## Định kích thước (Sizing)

Chọn kích thước cho một sketch Top K tương đối dễ, vì hai tham số duy nhất bạn cần đặt là hàm trực tiếp của số phần tử (K) bạn muốn giữ trong danh sách.

Nếu bạn bắt đầu bằng việc biết `k` mong muốn, bạn có thể dễ dàng suy ra width và depth:

```
width = k*log(k)
depth =  log(k)  # but a minimum of 5
```

Với `decay_constant`, bạn có thể dùng giá trị `0.9`, vốn được thấy là tối ưu trong nhiều trường hợp, nhưng bạn có thể thử nghiệm các giá trị khác và tìm ra giá trị phù hợp nhất cho use case của mình.

## Hiệu năng (Performance)
Chèn vào top-k có độ phức tạp thời gian O(K + depth) ≈ O(K) và tra cứu có độ phức tạp thời gian O(K), trong đó K là số phần tử top cần giữ trong danh sách và depth là số hàm băm được dùng.


## Nguồn học thuật (Academic sources)
- [HeavyKeeper: An Accurate Algorithm for Finding Top-k Elephant Flows.](https://yangtonghome.github.io/uploads/HeavyKeeper_ToN.pdf)

## Tài liệu tham khảo (References)
- [Meet Top-K: an Awesome Probabilistic Addition to Redis](https://redis.com/blog/meet-top-k-awesome-probabilistic-addition-redis/)
