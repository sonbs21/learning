# Hướng dẫn về Enum trong Java

> Nguồn: [A Guide to Java Enums – Baeldung](https://www.baeldung.com/a-guide-to-java-enums) (cập nhật lần cuối: 5/1/2024)

## 1. Tổng quan

Trong bài này, ta sẽ học **enum** trong Java là gì, nó giải quyết vấn đề gì, và cách áp dụng một số design pattern với enum trong thực tế.

Java 5 lần đầu giới thiệu từ khóa **`enum`**. Nó biểu thị một **loại class đặc biệt**, luôn kế thừa class `java.lang.Enum`. Tài liệu chính thức về cách dùng có trong documentation của Oracle (bài gốc có link).

Hằng số định nghĩa theo cách này giúp code **dễ đọc hơn**, cho phép **kiểm tra lúc biên dịch**, **liệt kê sẵn** danh sách giá trị hợp lệ, và tránh hành vi bất ngờ do truyền vào giá trị không hợp lệ.

Đây là ví dụ nhanh và đơn giản về enum định nghĩa trạng thái của một đơn pizza. Trạng thái có thể là `ORDERED`, `READY` hoặc `DELIVERED`:

```java
public enum PizzaStatus {
    ORDERED,
    READY,
    DELIVERED;
}
```

Ngoài ra, enum đi kèm nhiều method hữu ích mà nếu dùng hằng số `public static final` truyền thống, ta sẽ phải tự viết.

> 📝 Ghi chú của người dịch: vài method có sẵn trên mọi enum, đã chạy thử với `PizzaStatus`:
>
> ```
> PizzaStatus.values()          -> [ORDERED, READY, DELIVERED]
> PizzaStatus.valueOf("READY")  -> READY
> PizzaStatus.READY.ordinal()   -> 1      (vị trí, đếm từ 0)
> PizzaStatus.READY.name()      -> "READY"
> PizzaStatus.valueOf("ready")  -> IllegalArgumentException (phân biệt hoa thường)
> ```
>
> **Không nên** lưu `ordinal()` vào database. Chỉ cần ai đó chèn hằng số mới vào giữa danh sách là mọi giá trị đã lưu bị lệch. Hãy lưu `name()` hoặc một field mã riêng.

## 2. Method tùy chỉnh trong enum

Giờ đã hiểu cơ bản enum là gì và cách dùng, ta nâng cấp ví dụ trước bằng cách định nghĩa thêm vài method API cho enum:

```java
public class Pizza {
    private PizzaStatus status;
    public enum PizzaStatus {
        ORDERED,
        READY,
        DELIVERED;
    }

    public boolean isDeliverable() {
        if (getStatus() == PizzaStatus.READY) {
            return true;
        }
        return false;
    }

    // Các method set và get biến status.
}
```

## 3. So sánh enum bằng toán tử `==`

Vì enum đảm bảo **mỗi hằng số chỉ có đúng một instance** trong JVM, ta có thể dùng toán tử **`==`** để so sánh hai biến một cách an toàn, như đã làm ở ví dụ trên. Hơn nữa, toán tử `==` an toàn cả **lúc biên dịch** lẫn **lúc runtime**.

Trước hết, xét **an toàn lúc runtime** qua đoạn code sau, dùng `==` để so sánh trạng thái. Giá trị nào là `null` cũng không gây `NullPointerException`. Ngược lại, nếu dùng method `equals`, ta sẽ gặp `NullPointerException`:

```java
if(testPz.getStatus().equals(Pizza.PizzaStatus.DELIVERED));
if(testPz.getStatus() == Pizza.PizzaStatus.DELIVERED);
```

> 📝 Ghi chú của người dịch: `equals` chỉ gây NPE khi **vế trái** là `null`. Đã chạy thử với `status = null`:
>
> ```
> status == DELIVERED          -> false   (không lỗi)
> DELIVERED.equals(status)     -> false   (không lỗi, hằng số đứng trước)
> status.equals(DELIVERED)     -> NullPointerException
> ```
>
> Ngoài ra, hai dòng `if(...);` trong bài gốc kết thúc bằng dấu `;` nên thân `if` là **câu lệnh rỗng**. Code này chỉ để minh họa phép so sánh, đừng viết `if` như vậy trong code thật.

Về **an toàn lúc biên dịch**, xét ví dụ so sánh với một enum **khác kiểu** bằng method `equals`. Ví dụ này cho thấy hai giá trị có thể bị coi là bằng nhau, vì giá trị của enum và của `getStatus` tình cờ trùng nhau, trong khi về logic thì phép so sánh phải là `false`. Dùng toán tử `==` sẽ tránh được vấn đề này.

Trình biên dịch sẽ đánh dấu phép so sánh là lỗi không tương thích kiểu:

```java
if(testPz.getStatus().equals(TestColor.GREEN));
if(testPz.getStatus() == TestColor.GREEN);
```

> 📝 Ghi chú của người dịch: đoạn giải thích trên của bài gốc hơi khó hiểu. Đã chạy thử:
>
> - `PizzaStatus.READY.equals(TestColor.GREEN)` **biên dịch bình thường** và luôn trả về `false`. Vấn đề **không** phải nó trả sai, mà là trình biên dịch **không phát hiện** được ta đang so hai thứ không bao giờ bằng nhau. Đây thường là dấu hiệu của bug (so nhầm biến).
> - `p == TC.G` (hai enum khác kiểu) bị **chặn ngay lúc biên dịch**: `error: incomparable types: PS and TC`.
>
> Vì vậy, với enum, **nên dùng `==`**.

## 4. Dùng enum trong câu lệnh `switch`

Ta cũng có thể dùng enum trong câu lệnh `switch`:

```java
public int getDeliveryTimeInDays() {
    switch (status) {
        case ORDERED: return 5;
        case READY: return 2;
        case DELIVERED: return 0;
    }
    return 0;
}
```

> 📝 Ghi chú của người dịch: từ Java 14, **switch expression** gọn hơn, và **không cần** dòng `return 0;` thừa ở cuối. Trình biên dịch tự kiểm tra rằng ta đã xử lý đủ mọi hằng số (exhaustive):
>
> ```java
> public int getDeliveryTimeInDays() {
>     return switch (status) {
>         case ORDERED -> 5;
>         case READY -> 2;
>         case DELIVERED -> 0;
>     };
> }
> ```
>
> Đã chạy thử, `READY` cho kết quả `2`. Nếu sau này thêm hằng số mới mà quên xử lý, code sẽ **lỗi biên dịch** thay vì lặng lẽ trả về `0`. Xem thêm bài `1 - Language Basics/10 - Java Switch Statement.md`.

## 5. Field, method và constructor trong enum

Ta có thể định nghĩa **constructor, method và field** bên trong enum, khiến chúng rất mạnh.

Tiếp theo, hãy mở rộng ví dụ trên bằng cách cài đặt việc chuyển từ trạng thái này sang trạng thái khác của đơn pizza. Ta sẽ thấy cách bỏ đi các câu lệnh `if` và `switch` đã dùng trước đó:

```java
public class Pizza {

    private PizzaStatus status;
    public enum PizzaStatus {
        ORDERED (5){
            @Override
            public boolean isOrdered() {
                return true;
            }
        },
        READY (2){
            @Override
            public boolean isReady() {
                return true;
            }
        },
        DELIVERED (0){
            @Override
            public boolean isDelivered() {
                return true;
            }
        };

        private int timeToDelivery;

        public boolean isOrdered() {return false;}

        public boolean isReady() {return false;}

        public boolean isDelivered(){return false;}

        public int getTimeToDelivery() {
            return timeToDelivery;
        }

        PizzaStatus (int timeToDelivery) {
            this.timeToDelivery = timeToDelivery;
        }
    }

    public boolean isDeliverable() {
        return this.status.isReady();
    }

    public void printTimeToDeliver() {
        System.out.println("Time to delivery is " +
          this.getStatus().getTimeToDelivery());
    }

    // Các method set và get biến status.
}
```

Đoạn test dưới đây minh họa cách nó hoạt động:

```java
@Test
public void givenPizaOrder_whenReady_thenDeliverable() {
    Pizza testPz = new Pizza();
    testPz.setStatus(Pizza.PizzaStatus.READY);
    assertTrue(testPz.isDeliverable());
}
```

> 📝 Ghi chú của người dịch: vài điểm về enum có constructor:
>
> - Constructor của enum **ngầm là `private`**. Ta không thể `new PizzaStatus(...)`. Viết `public` cho constructor enum thì báo lỗi, đã chạy thử: `error: modifier public not allowed here`.
> - Mỗi hằng số có thân `{ ... }` riêng (như `ORDERED (5) { ... }`) thực chất là một **anonymous subclass** của enum, override method mặc định.
> - Field `timeToDelivery` nên khai báo `private final`, vì enum là singleton dùng chung toàn chương trình và không nên có trạng thái thay đổi được.

## 6. `EnumSet` và `EnumMap`

### 6.1. `EnumSet`

**`EnumSet`** là một cài đặt `Set` chuyên biệt, dùng cho kiểu enum.

So với `HashSet`, nó là cách biểu diễn **rất hiệu quả và gọn nhẹ** cho một tập hằng số enum, nhờ dùng **vector bit** (bit vector) bên trong. Nó cũng là một lựa chọn **an toàn kiểu** thay cho các "cờ bit" (bit flags) truyền thống dựa trên `int`, giúp viết code ngắn gọn, dễ đọc và dễ bảo trì hơn.

`EnumSet` là một abstract class có hai cài đặt là **`RegularEnumSet`** và **`JumboEnumSet`**. Cài đặt nào được chọn phụ thuộc vào số hằng số trong enum lúc tạo instance.

> 📝 Ghi chú của người dịch: `RegularEnumSet` dùng cho enum có **tối đa 64** hằng số (nhét vừa một `long`), còn lại dùng `JumboEnumSet`. Đã chạy thử, `EnumSet.of(PizzaStatus.ORDERED).getClass()` là `RegularEnumSet`.

Vì vậy, trong đa số trường hợp, nên dùng set này khi làm việc với **tập hợp các hằng số enum** (như lấy tập con, thêm, xóa, và các thao tác hàng loạt như `containsAll`, `removeAll`). Còn nếu chỉ muốn duyệt qua mọi hằng số có thể có, dùng `Enum.values()`.

Trong đoạn code dưới đây, ta thấy cách dùng `EnumSet` để tạo một tập con các hằng số:

```java
public class Pizza {

    private static EnumSet<PizzaStatus> undeliveredPizzaStatuses =
      EnumSet.of(PizzaStatus.ORDERED, PizzaStatus.READY);

    private PizzaStatus status;

    public enum PizzaStatus {
        ...
    }

    public boolean isDeliverable() {
        return this.status.isReady();
    }

    public void printTimeToDeliver() {
        System.out.println("Time to delivery is " +
          this.getStatus().getTimeToDelivery() + " days");
    }

    public static List<Pizza> getAllUndeliveredPizzas(List<Pizza> input) {
        return input.stream().filter(
          (s) -> undeliveredPizzaStatuses.contains(s.getStatus()))
            .collect(Collectors.toList());
    }

    public void deliver() {
        if (isDeliverable()) {
            PizzaDeliverySystemConfiguration.getInstance().getDeliveryStrategy()
              .deliver(this);
            this.setStatus(PizzaStatus.DELIVERED);
        }
    }

    // Các method set và get biến status.
}
```

Chạy test sau sẽ thấy sức mạnh của `EnumSet`, một cài đặt của interface `Set`:

```java
@Test
public void givenPizaOrders_whenRetrievingUnDeliveredPzs_thenCorrectlyRetrieved() {
    List<Pizza> pzList = new ArrayList<>();
    Pizza pz1 = new Pizza();
    pz1.setStatus(Pizza.PizzaStatus.DELIVERED);

    Pizza pz2 = new Pizza();
    pz2.setStatus(Pizza.PizzaStatus.ORDERED);

    Pizza pz3 = new Pizza();
    pz3.setStatus(Pizza.PizzaStatus.ORDERED);

    Pizza pz4 = new Pizza();
    pz4.setStatus(Pizza.PizzaStatus.READY);

    pzList.add(pz1);
    pzList.add(pz2);
    pzList.add(pz3);
    pzList.add(pz4);

    List<Pizza> undeliveredPzs = Pizza.getAllUndeliveredPizzas(pzList);
    assertTrue(undeliveredPzs.size() == 3);
}
```

> 📝 Ghi chú của người dịch: `assertTrue(x.size() == 3)` khi fail chỉ báo "expected true". Viết `assertEquals(3, undeliveredPzs.size())` sẽ cho thông báo lỗi rõ hơn (giá trị mong đợi và giá trị thật).

### 6.2. `EnumMap`

**`EnumMap`** là một cài đặt `Map` chuyên biệt, dùng **hằng số enum làm key**. So với `HashMap`, nó là cài đặt hiệu quả và gọn nhẹ, bên trong được biểu diễn bằng **một mảng**:

```java
EnumMap<Pizza.PizzaStatus, Pizza> map;
```

Hãy xem ví dụ dùng nó trong thực tế:

```java
public static EnumMap<PizzaStatus, List<Pizza>>
  groupPizzaByStatus(List<Pizza> pizzaList) {
    EnumMap<PizzaStatus, List<Pizza>> pzByStatus =
      new EnumMap<PizzaStatus, List<Pizza>>(PizzaStatus.class);

    for (Pizza pz : pizzaList) {
        PizzaStatus status = pz.getStatus();
        if (pzByStatus.containsKey(status)) {
            pzByStatus.get(status).add(pz);
        } else {
            List<Pizza> newPzList = new ArrayList<Pizza>();
            newPzList.add(pz);
            pzByStatus.put(status, newPzList);
        }
    }
    return pzByStatus;
}
```

> 📝 Ghi chú của người dịch: khối `if/else` trong vòng lặp có thể rút gọn thành một dòng bằng `computeIfAbsent` (Java 8+):
>
> ```java
> pzByStatus.computeIfAbsent(pz.getStatus(), k -> new ArrayList<>()).add(pz);
> ```
>
> Ngoài ra, `EnumMap` **luôn duyệt key theo thứ tự khai báo** của enum (theo `ordinal`), nên khi in ra luôn thấy `ORDERED, READY, DELIVERED`.

Chạy test sau sẽ thấy sức mạnh của `EnumMap`, một cài đặt của interface `Map`:

```java
@Test
public void givenPizaOrders_whenGroupByStatusCalled_thenCorrectlyGrouped() {
    List<Pizza> pzList = new ArrayList<>();
    Pizza pz1 = new Pizza();
    pz1.setStatus(Pizza.PizzaStatus.DELIVERED);

    Pizza pz2 = new Pizza();
    pz2.setStatus(Pizza.PizzaStatus.ORDERED);

    Pizza pz3 = new Pizza();
    pz3.setStatus(Pizza.PizzaStatus.ORDERED);

    Pizza pz4 = new Pizza();
    pz4.setStatus(Pizza.PizzaStatus.READY);

    pzList.add(pz1);
    pzList.add(pz2);
    pzList.add(pz3);
    pzList.add(pz4);

    EnumMap<Pizza.PizzaStatus,List<Pizza>> map = Pizza.groupPizzaByStatus(pzList);
    assertTrue(map.get(Pizza.PizzaStatus.DELIVERED).size() == 1);
    assertTrue(map.get(Pizza.PizzaStatus.ORDERED).size() == 2);
    assertTrue(map.get(Pizza.PizzaStatus.READY).size() == 1);
}
```

## 7. Cài đặt design pattern bằng enum

### 7.1. Singleton Pattern

Thông thường, cài đặt một class theo **Singleton pattern** khá phức tạp. Enum cung cấp cách nhanh và dễ để cài đặt singleton.

Ngoài ra, vì enum ngầm cài đặt interface `Serializable`, **JVM đảm bảo** class đó là singleton. Điều này khác với cách cài đặt thông thường, nơi ta phải tự đảm bảo không có instance mới nào được tạo khi deserialize.

Trong đoạn code dưới đây, ta thấy cách cài đặt singleton pattern:

```java
public enum PizzaDeliverySystemConfiguration {
    INSTANCE;
    PizzaDeliverySystemConfiguration() {
        // Cấu hình khởi tạo, ví dụ
        // ghi đè các giá trị mặc định như chiến lược giao hàng
    }

    private PizzaDeliveryStrategy deliveryStrategy = PizzaDeliveryStrategy.NORMAL;

    public static PizzaDeliverySystemConfiguration getInstance() {
        return INSTANCE;
    }

    public PizzaDeliveryStrategy getDeliveryStrategy() {
        return deliveryStrategy;
    }
}
```

> 📝 Ghi chú của người dịch: enum singleton còn **chống được reflection**. JVM cấm tạo instance enum qua `Constructor.newInstance()`, trong khi singleton bằng class thường vẫn có thể bị phá bằng reflection. Đây là cách cài singleton được *Effective Java* khuyên dùng. Nhược điểm là enum **không `extends`** được class khác. So sánh với cách **holder class** ở bài `14 - A Guide to the Static Keyword in Java.md`.

### 7.2. Strategy Pattern

Thông thường, **Strategy pattern** được viết bằng một interface, cài đặt bởi nhiều class khác nhau.

Thêm strategy mới nghĩa là thêm một class cài đặt mới. Với enum, ta làm được việc này **ít công sức hơn**: thêm cài đặt mới chỉ đơn giản là định nghĩa thêm một hằng số kèm phần cài đặt của nó.

Đoạn code dưới đây cho thấy cách cài đặt Strategy pattern:

```java
public enum PizzaDeliveryStrategy {
    EXPRESS {
        @Override
        public void deliver(Pizza pz) {
            System.out.println("Pizza will be delivered in express mode");
        }
    },
    NORMAL {
        @Override
        public void deliver(Pizza pz) {
            System.out.println("Pizza will be delivered in normal mode");
        }
    };

    public abstract void deliver(Pizza pz);
}
```

> 📝 Ghi chú của người dịch: method `abstract` trong enum **buộc mỗi hằng số** phải tự cài đặt `deliver()`. Thêm hằng số mới mà quên cài đặt thì sẽ lỗi biên dịch. Đây là điểm mạnh so với `switch`.

Sau đó ta thêm method sau vào class `Pizza`:

```java
public void deliver() {
    if (isDeliverable()) {
        PizzaDeliverySystemConfiguration.getInstance().getDeliveryStrategy()
          .deliver(this);
        this.setStatus(PizzaStatus.DELIVERED);
    }
}
```

```java
@Test
public void givenPizaOrder_whenDelivered_thenPizzaGetsDeliveredAndStatusChanges() {
    Pizza pz = new Pizza();
    pz.setStatus(Pizza.PizzaStatus.READY);
    pz.deliver();
    assertTrue(pz.getStatus() == Pizza.PizzaStatus.DELIVERED);
}
```

## 8. Java 8 và enum

Ta có thể viết lại class `Pizza` bằng Java 8, và thấy các method `getAllUndeliveredPizzas()` và `groupPizzaByStatus()` trở nên **rất ngắn gọn** nhờ lambda và Stream API:

```java
public static List<Pizza> getAllUndeliveredPizzas(List<Pizza> input) {
    return input.stream().filter(
      (s) -> !deliveredPizzaStatuses.contains(s.getStatus()))
        .collect(Collectors.toList());
}
```

```java
public static EnumMap<PizzaStatus, List<Pizza>>
  groupPizzaByStatus(List<Pizza> pzList) {
    EnumMap<PizzaStatus, List<Pizza>> map = pzList.stream().collect(
      Collectors.groupingBy(Pizza::getStatus,
      () -> new EnumMap<>(PizzaStatus.class), Collectors.toList()));
    return map;
}
```

> 📝 Ghi chú của người dịch: method đầu dùng biến `deliveredPizzaStatuses` (có dấu `!` phủ định), **khác** với `undeliveredPizzaStatuses` ở mục 6.1, và biến này không được định nghĩa trong bài. Hai cách cho cùng kết quả nếu `deliveredPizzaStatuses = EnumSet.of(PizzaStatus.DELIVERED)`. Thực ra phiên bản ở mục 6.1 vốn đã dùng stream sẵn rồi.
>
> Ở method thứ hai, đối số `() -> new EnumMap<>(PizzaStatus.class)` là quan trọng. Thiếu nó thì `groupingBy` mặc định tạo ra `HashMap`.

## 9. Biểu diễn JSON của enum

Dùng thư viện **Jackson**, ta có thể biểu diễn enum dưới dạng JSON như thể chúng là POJO. Trong đoạn code dưới đây, ta sẽ thấy cách dùng các annotation của Jackson để làm việc này:

```java
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum PizzaStatus {
    ORDERED (5){
        @Override
        public boolean isOrdered() {
            return true;
        }
    },
    READY (2){
        @Override
        public boolean isReady() {
            return true;
        }
    },
    DELIVERED (0){
        @Override
        public boolean isDelivered() {
            return true;
        }
    };

    private int timeToDelivery;

    public boolean isOrdered() {return false;}

    public boolean isReady() {return false;}

    public boolean isDelivered(){return false;}

    @JsonProperty("timeToDelivery")
    public int getTimeToDelivery() {
        return timeToDelivery;
    }

    private PizzaStatus (int timeToDelivery) {
        this.timeToDelivery = timeToDelivery;
    }
}
```

Ta có thể dùng `Pizza` và `PizzaStatus` như sau:

```java
Pizza pz = new Pizza();
pz.setStatus(Pizza.PizzaStatus.READY);
System.out.println(Pizza.getJsonString(pz));
```

Đoạn này sẽ sinh ra biểu diễn JSON sau cho trạng thái của pizza:

```json
{
  "status" : {
    "timeToDelivery" : 2,
    "ready" : true,
    "ordered" : false,
    "delivered" : false
  },
  "deliverable" : true
}
```

Để biết thêm về serialize/deserialize enum sang JSON (kể cả tùy chỉnh), bài gốc có link tới bài *Jackson – Serialize Enums as JSON Objects*.

> 📝 Ghi chú của người dịch: phần này cần thư viện Jackson nên mình **không chạy thử**. Mặc định (không có `@JsonFormat`), Jackson serialize enum thành **chuỗi tên**, ví dụ `"status" : "READY"`. Đó cũng là dạng hay dùng nhất trong API.

## 10. Kết luận

Trong bài này, ta đã tìm hiểu enum trong Java, từ kiến thức ngôn ngữ cơ bản tới các trường hợp dùng thực tế nâng cao và thú vị.

## Tóm tắt nhanh

| Tính năng | Ghi nhớ |
|---|---|
| Bản chất | Class đặc biệt, ngầm `extends java.lang.Enum`, ngầm `final` (trừ khi hằng số có thân riêng) |
| So sánh | Dùng `==`: null-safe, kiểm tra kiểu lúc biên dịch |
| Constructor | Ngầm `private`, không `new` được |
| `values()` / `valueOf()` / `ordinal()` | Có sẵn. `valueOf` sai tên thì ném `IllegalArgumentException`. Đừng lưu `ordinal` |
| `switch` | Dùng switch expression (Java 14+) để được kiểm tra đủ trường hợp |
| `EnumSet` / `EnumMap` | Nhanh, gọn, giữ thứ tự khai báo. Nên dùng thay `HashSet`/`HashMap` khi key là enum |
| Pattern | Singleton (chống serialize và reflection), Strategy (method `abstract` cho từng hằng số) |
