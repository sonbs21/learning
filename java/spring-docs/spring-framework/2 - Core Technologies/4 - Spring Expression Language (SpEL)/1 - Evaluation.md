# Đánh giá biểu thức (Evaluation)

> Nguồn: [Evaluation](https://docs.spring.io/spring-framework/reference/core/expressions/evaluation.html) (Spring Framework 7.1.0)

Phần này giới thiệu cách dùng bằng code các interface của SpEL và ngôn ngữ biểu thức của nó. Phần tham khảo ngôn ngữ đầy đủ có trong [Language Reference](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref.html).

Đoạn code sau minh họa cách dùng API SpEL để đánh giá (evaluate) biểu thức chuỗi literal `Hello World`.

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();
Expression exp = parser.parseExpression("'Hello World'"); (1)
String message = (String) exp.getValue();
```

1. Giá trị của biến message là `"Hello World"`.

**Kotlin**

```kotlin
val parser = SpelExpressionParser()
val exp = parser.parseExpression("'Hello World'") (1)
val message = exp.value as String
```

1. Giá trị của biến message là `"Hello World"`.

Các class và interface SpEL bạn nhiều khả năng sẽ dùng nhất nằm trong package `org.springframework.expression` và các sub-package của nó, như `spel.support`.

Interface `ExpressionParser` chịu trách nhiệm phân tích (parse) một chuỗi biểu thức. Trong ví dụ trên, chuỗi biểu thức là một string literal được đánh dấu bằng cặp dấu nháy đơn bao quanh. Interface `Expression` chịu trách nhiệm đánh giá chuỗi biểu thức đã định nghĩa. Hai loại exception có thể bị ném khi gọi `parser.parseExpression(…)` và `exp.getValue(…)` lần lượt là `ParseException` và `EvaluationException`.

SpEL hỗ trợ nhiều tính năng như gọi method, truy cập property và gọi constructor.

Trong ví dụ gọi method sau, ta gọi method `concat` trên string literal `Hello World`.

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();
Expression exp = parser.parseExpression("'Hello World'.concat('!')"); (1)
String message = (String) exp.getValue();
```

1. Giá trị của `message` giờ là `"Hello World!"`.

**Kotlin**

```kotlin
val parser = SpelExpressionParser()
val exp = parser.parseExpression("'Hello World'.concat('!')") (1)
val message = exp.value as String
```

1. Giá trị của `message` giờ là `"Hello World!"`.

Ví dụ sau minh họa cách truy cập JavaBean property `Bytes` của string literal `Hello World`.

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();

// invokes 'getBytes()'
Expression exp = parser.parseExpression("'Hello World'.bytes"); (1)
byte[] bytes = (byte[]) exp.getValue();
```

1. Dòng này chuyển literal thành một mảng byte.

**Kotlin**

```kotlin
val parser = SpelExpressionParser()

// invokes 'getBytes()'
val exp = parser.parseExpression("'Hello World'.bytes") (1)
val bytes = exp.value as ByteArray
```

1. Dòng này chuyển literal thành một mảng byte.

SpEL cũng hỗ trợ property lồng nhau bằng ký hiệu dấu chấm chuẩn (như `prop1.prop2.prop3`) cũng như việc đặt giá trị property tương ứng. Các public field cũng có thể được truy cập.

Ví dụ sau cho thấy cách dùng ký hiệu dấu chấm để lấy số byte trong dạng mã hóa theo nền tảng của một string literal.

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();

// invokes 'getBytes().length'
Expression exp = parser.parseExpression("'Hello World'.bytes.length"); (1)
int length = (Integer) exp.getValue();
```

1. `'Hello World'.bytes.length` cho ra số byte trong mảng byte của literal.

**Kotlin**

```kotlin
val parser = SpelExpressionParser()

// invokes 'getBytes().length'
val exp = parser.parseExpression("'Hello World'.bytes.length") (1)
val length = exp.value as Int
```

1. `'Hello World'.bytes.length` cho ra số byte trong mảng byte của literal.

Có thể gọi constructor của String thay vì dùng string literal, như ví dụ sau.

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();
Expression exp = parser.parseExpression("new String('hello world').toUpperCase()"); (1)
String message = exp.getValue(String.class);
```

1. Tạo một `String` mới từ literal và chuyển nó thành chữ hoa.

**Kotlin**

```kotlin
val parser = SpelExpressionParser()
val exp = parser.parseExpression("new String('hello world').toUpperCase()")  (1)
val message = exp.getValue(String::class.java)
```

1. Tạo một `String` mới từ literal và chuyển nó thành chữ hoa.

Hãy để ý việc dùng generic method: `public <T> T getValue(Class<T> desiredResultType)`. Dùng method này loại bỏ nhu cầu ép kiểu giá trị của biểu thức sang kiểu kết quả mong muốn. Một `EvaluationException` bị ném ra nếu giá trị không thể ép sang kiểu `T` hoặc không thể chuyển đổi bằng type converter đã đăng ký.

Cách dùng SpEL phổ biến hơn là cung cấp một chuỗi biểu thức được đánh giá trên một instance object cụ thể (gọi là root object). Ví dụ sau cho thấy cách lấy property `name` từ một instance của class `Inventor` và cách tham chiếu property `name` trong một biểu thức boolean.

**Java**

```java
// Create and set a calendar
GregorianCalendar c = new GregorianCalendar();
c.set(1856, 7, 9);

// The constructor arguments are name, birthday, and nationality.
Inventor tesla = new Inventor("Nikola Tesla", c.getTime(), "Serbian");

ExpressionParser parser = new SpelExpressionParser();

Expression exp = parser.parseExpression("name"); // Parse name as an expression
String name = (String) exp.getValue(tesla);
// name == "Nikola Tesla"

exp = parser.parseExpression("name == 'Nikola Tesla'");
boolean result = exp.getValue(tesla, Boolean.class);
// result == true
```

**Kotlin**

```kotlin
// Create and set a calendar
val c = GregorianCalendar()
c.set(1856, 7, 9)

// The constructor arguments are name, birthday, and nationality.
val tesla = Inventor("Nikola Tesla", c.time, "Serbian")

val parser = SpelExpressionParser()

var exp = parser.parseExpression("name") // Parse name as an expression
val name = exp.getValue(tesla) as String
// name == "Nikola Tesla"

exp = parser.parseExpression("name == 'Nikola Tesla'")
val result = exp.getValue(tesla, Boolean::class.java)
// result == true
```

<a id="expressions-evaluation-context"></a>
## Hiểu về `EvaluationContext` (Understanding `EvaluationContext`)

API `EvaluationContext` được dùng khi đánh giá biểu thức để phân giải property, method hoặc field và hỗ trợ thực hiện chuyển đổi kiểu. Spring cung cấp hai implementation.

**`SimpleEvaluationContext`**

Để lộ một tập con các tính năng ngôn ngữ SpEL thiết yếu và các tùy chọn cấu hình, dành cho các loại biểu thức không cần toàn bộ cú pháp ngôn ngữ SpEL và nên được giới hạn một cách có ý nghĩa. Ví dụ bao gồm nhưng không giới hạn ở các biểu thức data binding và bộ lọc dựa trên property.

**`StandardEvaluationContext`**

Để lộ toàn bộ tính năng ngôn ngữ SpEL và các tùy chọn cấu hình. Bạn có thể dùng nó để chỉ định một root object mặc định và cấu hình mọi chiến lược liên quan tới đánh giá có sẵn.

`SimpleEvaluationContext` được thiết kế để chỉ hỗ trợ một tập con cú pháp ngôn ngữ SpEL. Ví dụ, nó loại trừ tham chiếu kiểu Java, constructor và tham chiếu bean. Mặc định, nó cũng loại trừ các phép chuyển đổi kiểu gọi constructor hoặc method bằng reflection (xem [Các cân nhắc về bảo mật](#expressions-evaluation-context-security)). Nó cũng đòi hỏi bạn chọn tường minh mức hỗ trợ cho property và method trong biểu thức. Khi tạo một `SimpleEvaluationContext`, bạn cần chọn mức hỗ trợ cần thiết cho data binding trong biểu thức SpEL:

* Data binding cho truy cập chỉ đọc
* Data binding cho truy cập đọc và ghi
* Một `PropertyAccessor` tùy chỉnh (thường không dựa trên reflection), có thể kết hợp với một `DataBindingPropertyAccessor`

Tiện lợi là `SimpleEvaluationContext.forReadOnlyDataBinding()` bật truy cập chỉ đọc tới property thông qua `DataBindingPropertyAccessor`. Tương tự, `SimpleEvaluationContext.forReadWriteDataBinding()` bật truy cập đọc và ghi tới property. Ngoài ra, hãy cấu hình các accessor tùy chỉnh qua `SimpleEvaluationContext.forPropertyAccessors(…)`, có thể tắt phép gán, và tùy chọn kích hoạt việc phân giải method và/hoặc một type converter thông qua builder.

<a id="expressions-evaluation-context-security"></a>
### Các cân nhắc về bảo mật (Security Considerations)

SpEL là một ngôn ngữ biểu thức mạnh mẽ, có thể gọi constructor và method, đọc và ghi property và field, và tham chiếu bean – tất cả đều dựa trên reflection. Vì sức mạnh này, việc đánh giá một biểu thức SpEL lấy từ nguồn không tin cậy vốn dĩ nguy hiểm và nhìn chung nên tránh, vì làm vậy thực chất có thể trao cho nguồn đó khả năng thực thi code tùy ý bên trong ứng dụng, bất kể dùng implementation `EvaluationContext` nào.

Trong suốt phần này, một nguồn biểu thức SpEL chỉ được coi là "tin cậy" nếu đó là lập trình viên của ứng dụng hoặc quản trị viên chịu trách nhiệm cấu hình hay vận hành ứng dụng. Mọi nguồn biểu thức SpEL khác phải được coi là không tin cậy – ví dụ, một biểu thức do người dùng cuối của ứng dụng cung cấp hoặc nhận từ một hệ thống bên ngoài.

> **Cảnh báo (Warning)**
>
> `StandardEvaluationContext` để lộ toàn bộ ngôn ngữ SpEL và tuyệt đối không được dùng để đánh giá biểu thức lấy từ nguồn không tin cậy.
>
> Dù `SimpleEvaluationContext` giới hạn ngôn ngữ SpEL ở một tập con tính năng, giới hạn đó chỉ được cung cấp theo kiểu cố gắng tốt nhất (best-effort) và không đảm bảo việc đánh giá biểu thức là an toàn. Vì một biểu thức có thể gọi bất kỳ property, method hoặc function nào tiếp cận được thông qua root object, property accessor, method resolver, biến và function đã cấu hình, cần cẩn thận nếu bạn chọn đánh giá biểu thức từ nguồn không tin cậy. Vì vậy, code cấu hình một `EvaluationContext` – ví dụ, bằng cách cung cấp root object hoặc đăng ký property accessor, resolver, biến hay function – có trách nhiệm đảm bảo không object nào tiếp cận được qua context để lộ các thao tác nguy hiểm nếu bị gọi bởi một biểu thức từ nguồn không tin cậy.
>
> Hơn nữa, một property "getter" tiếp cận được từ biểu thức không nhất thiết là một thao tác đọc thuần túy, không có tác dụng phụ. Một accessor kiểu JavaBean (như `getName()` hay `isActive()`) và một accessor method thông thường dùng để hỗ trợ các data class như Java record và Kotlin data class (như `name()`) không thể phân biệt được với một method thực hiện một hành động và tình cờ trả về giá trị (tức là một method có hình dạng accessor). Ví dụ, method `public boolean delete()` trong `java.io.File` trông như một accessor method thông thường đối với SpEL. Cụ thể, cả `ReflectivePropertyAccessor` lẫn `DataBindingPropertyAccessor` đều không thể xác định một method như vậy có không có tác dụng phụ hay không. Ngoài ra, việc giới hạn một `SimpleEvaluationContext` ở data binding chỉ đọc chỉ quyết định việc gán cho property có được phép hay không: nó không xác minh rằng việc đọc một property là không có tác dụng phụ. Khi để lộ một root object hoặc object khác tiếp cận được cho một biểu thức không tin cậy, bạn phải đảm bảo không method có hình dạng accessor nào của nó thực hiện hành động không an toàn nếu bị biểu thức đó kích hoạt.

> **Ghi chú (Note)**
>
> **Điều gì khiến một method "có hình dạng accessor" (accessor-shaped)?**
>
> Một method có hình dạng accessor nếu nó là `public`, không nhận đối số, và trả về một giá trị – đúng hình dạng mà `ReflectivePropertyAccessor` và `DataBindingPropertyAccessor` tìm kiếm khi phân giải một property "getter" theo tên. Hình dạng đó không nói gì về việc gọi method có thực sự không có tác dụng phụ hay không. Ví dụ, các method sau đều có hình dạng accessor, nhưng chỉ một số trong đó an toàn để gọi như một thao tác đọc property.
>
> Không có tác dụng phụ (an toàn để để lộ như property):
>
> * `getName()` và `isActive()`: các accessor kiểu JavaBean thông thường.
> * `name()` và `active()`: các accessor method thông thường dùng bởi các data class như Java record và Kotlin data class.
>
> Có tác dụng phụ (không an toàn để để lộ như property, dù có cùng hình dạng):
>
> * `java.io.File#delete()`: xóa file bên dưới và trả về việc xóa có thành công hay không.
> * `java.util.Queue#poll()`: xóa và trả về phần tử đầu, làm thay đổi queue.
> * `java.util.concurrent.atomic.AtomicInteger#incrementAndGet()`: tăng và trả về một bộ đếm, làm thay đổi nó.
>
> Nếu một biểu thức không tin cậy có thể tham chiếu `someFile.delete`, `someQueue.poll` hoặc `someCounter.incrementAndGet` như một property, SpEL sẽ gọi method tương ứng dễ dàng như khi gọi một getter thực sự.

Mặc định, `SimpleEvaluationContext` dùng một conversion service bị giới hạn cho việc chuyển đổi kiểu: một `DefaultConversionService` không có các converter chuyển đổi giá trị bằng cách gọi constructor hoặc method của một kiểu tùy ý qua reflection. Việc chuyển đổi cho các kiểu thông dụng – như số, boolean, ký tự, enum, `Locale`, `Charset`, `Currency`, `UUID`, collection và mảng – vẫn được hỗ trợ. Để hỗ trợ thêm một phép chuyển đổi, hãy đăng ký một converter chuyên biệt qua method `withConverter(…)` của builder `SimpleEvaluationContext` – ví dụ, `withConverter(String.class, ZoneId.class, ZoneId::of)`.

Để khôi phục việc chuyển đổi kiểu dựa trên reflection cho mọi `SimpleEvaluationContext` không được cấu hình với `TypeConverter` hay `ConversionService` tùy chỉnh – ví dụ, một `SimpleEvaluationContext` do một thư viện tạo ra – bạn có thể đặt property `spring.expression.reflectiveConversion` thành `true` qua JVM system property hoặc cơ chế [`SpringProperties`](https://docs.spring.io/spring-framework/reference/appendix.html#appendix-spring-properties). Làm vậy có cùng hệ quả như việc đăng ký một `DefaultConversionService` (xem cảnh báo sau), vì vậy việc đăng ký các converter chuyên biệt được ưu tiên hơn.

> **Cảnh báo (Warning)**
>
> Một `TypeConverter` hoặc `ConversionService` được đăng ký qua builder `SimpleEvaluationContext` được dùng nguyên trạng. Nếu nó chuyển đổi giá trị bằng cách gọi constructor hoặc method qua reflection – như `DefaultConversionService` và một `StandardTypeConverter` tạo bằng constructor không đối số của nó – thì mọi kiểu mà một giá trị có thể được chuyển sang trong quá trình đánh giá phải đáp ứng cùng các yêu cầu [thiết kế object](#expressions-evaluation-context-object-design) như mọi object khác tiếp cận được từ biểu thức.

<a id="expressions-evaluation-context-object-design"></a>
### Thiết kế object (Object Design)

Tương tự hướng dẫn thiết kế cho [web data binding](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-data-binding.html#mvc-data-binding-design), bạn nên thiết kế cẩn thận mọi object có thể bị tiếp cận từ một biểu thức SpEL được đánh giá với dữ liệu đầu vào không tin cậy. Điều này không chỉ áp dụng cho root object cung cấp cho một `EvaluationContext` mà còn cho mọi object mà biểu thức đó có thể đi tới từ root object – ví dụ, một object được trả về bởi một property, một method, một phép đánh chỉ số, một biến hoặc một function.

Khi để lộ một object cho biểu thức từ nguồn không tin cậy, hãy cân nhắc các khuyến nghị sau.

**Dùng một kiểu chuyên biệt (Use a dedicated type)**

Hãy ưu tiên một kiểu chuyên biệt, được thiết kế riêng để được đánh giá với biểu thức không tin cậy, hơn là truyền "nguyên trạng" một kiểu domain hoặc hạ tầng có sẵn. Một kiểu chuyên biệt cho phép bạn kiểm soát chính xác những property và method nào tiếp cận được từ biểu thức, thay vì để lộ toàn bộ bề mặt của một class như JPA entity, `java.io.File` hoặc JDBC `Connection` – phần lớn chúng chưa bao giờ được thiết kế với việc đánh giá SpEL trong đầu.

**Ưu tiên tính bất biến (Prefer immutability)**

Một kiểu bất biến (immutable) – ví dụ, một Java record hoặc một Kotlin data class chỉ để lộ các property `val` – loại bỏ việc ghi property và loại bỏ mọi lo ngại rằng một "getter" có thể làm thay đổi trạng thái như tác dụng phụ, vì không có trạng thái thay đổi được nào để tác động. Tự bản thân tính bất biến không loại trừ một method có hình dạng accessor có tác dụng phụ bên ngoài (như một lời gọi mạng hoặc một thao tác file system), nhưng nó loại bỏ cả một nhóm rủi ro.

**Giới hạn phạm vi (Limit scope)**

Chỉ để lộ các property và method mà biểu thức được kỳ vọng sử dụng, không gì hơn. Vì một `PropertyAccessor` không thể giới hạn quyền truy cập tới các property hoặc method cụ thể theo từng biểu thức, mọi method có hình dạng accessor tiếp cận được trên một object được để lộ đều có thể bị tiếp cận bởi bất kỳ biểu thức nào tiếp cận được object đó – bất kể ứng dụng định cho biểu thức dùng property hay method nào.

**Kiểm tra các method có hình dạng accessor (Audit accessor-shaped methods)**

Hãy xem xét mọi method có hình dạng accessor do một kiểu để lộ trước khi cho nó tiếp cận được từ một biểu thức không tin cậy, ghi nhớ các [cân nhắc về bảo mật](#expressions-evaluation-context-security) đã bàn ở trên. Không method nào tiếp cận được nên thực hiện hành động không an toàn nếu bị biểu thức đó kích hoạt.

> **Cảnh báo (Warning)**
>
> Các khuyến nghị này áp dụng theo tính bắc cầu. Nếu root object để lộ một property hoặc method trả về một object khác, và một biểu thức không tin cậy có thể đi tới đó (ví dụ, `rootObject.child.grandchild`), thì object lồng nhau đó cũng tiếp cận được y như root object và phải đáp ứng cùng các yêu cầu thiết kế. Điều tương tự cũng đúng với một object tiếp cận được qua đánh chỉ số (ví dụ, `rootObject.items[0]` hoặc `rootObject.items['key']`): bất cứ thứ gì được trả về bởi phép đánh chỉ số cũng tiếp cận được như mọi object lồng nhau khác.

<a id="expressions-evaluation-context-lifecycle"></a>
### Vòng đời và tái sử dụng (Lifecycle and Reuse)

Vì hiệu năng, các nút AST tạo nên một `Expression` đã được parse có thể cache `PropertyAccessor`, `IndexAccessor`, `MethodExecutor` hoặc `ConstructorExecutor` cụ thể đã đáp ứng một lần đánh giá trước đó, để các lần đánh giá sau của cùng nút có thể tránh việc hỏi lần lượt từng accessor hoặc resolver đã đăng ký. Hiểu hành vi cache này là điều thiết yếu để dùng `Expression` và `EvaluationContext` đúng cách, bên cạnh các [cân nhắc về bảo mật](#expressions-evaluation-context-security) đã bàn trước đó.

Một `Expression` đã được parse được thiết kế để tạo một lần và đánh giá nhiều lần, và làm vậy vừa được hỗ trợ vừa được khuyến khích. Cụ thể:

* Một `Expression` đã được parse có thể được đánh giá với các root object khác nhau, và với các instance `EvaluationContext` khác nhau cùng kiểu và có cấu hình tương đương – ví dụ, nhiều instance `StandardEvaluationContext`, mỗi cái đăng ký cùng loại `PropertyAccessor` tùy chỉnh. Việc thay đổi các accessor hoặc resolver đăng ký với một context giữa các lần đánh giá cùng một biểu thức là không điển hình và nhìn chung không được khuyến nghị, nhưng được kỳ vọng hoạt động đúng: trạng thái đã đăng ký của context hiện tại là thứ được tham khảo, chứ không phải một bản chụp lấy trong lần đánh giá trước.
* Một `Expression` đã được parse không được đánh giá trước với một context có một tập hệ quả bảo mật, rồi sau đó với một context có hệ quả bảo mật khác, thường là hạn chế hơn – ví dụ, trước với `StandardEvaluationContext` rồi sau với `SimpleEvaluationContext`. Làm vậy tương tự như thực thi một truy vấn database thay mặt quản trị viên, cache execution plan có đặc quyền quản trị viên kết quả, rồi tái sử dụng plan đã cache đó cho một người dùng có đặc quyền thấp hơn mà vẫn mong các hạn chế của người dùng đặc quyền thấp được áp dụng: trạng thái được cache từ lần đánh giá đầu, dễ dãi hơn, có thể được tái sử dụng trong lần thứ hai, và do đó các hạn chế của context thứ hai không thể được thực thi một cách tin cậy. Nếu cùng một chuỗi biểu thức phải được đánh giá dưới các context có hệ quả bảo mật khác nhau, hãy parse nó thành các instance `Expression` riêng biệt, mỗi context một instance.

> **Cảnh báo (Warning)**
>
> Tái sử dụng một `Expression` đã parse duy nhất xuyên qua các instance `EvaluationContext` có hệ quả bảo mật khác nhau không phải là một cách dùng được hỗ trợ và phải tránh, bất kể các implementation `EvaluationContext` nào có liên quan.

<a id="expressions-type-conversion"></a>
### Chuyển đổi kiểu (Type Conversion)

Mặc định, SpEL dùng conversion service có sẵn trong Spring core (`org.springframework.core.convert.ConversionService`). Conversion service này đi kèm nhiều converter có sẵn cho các phép chuyển đổi thông dụng, nhưng cũng hoàn toàn có thể mở rộng để bạn thêm các phép chuyển đổi tùy chỉnh giữa các kiểu. Ngoài ra, nó nhận biết generic. Điều này có nghĩa là, khi bạn làm việc với các kiểu generic trong biểu thức, SpEL cố gắng chuyển đổi để duy trì tính đúng đắn về kiểu cho mọi object nó gặp.

> **Ghi chú (Note)**
>
> Mặc định, `SimpleEvaluationContext` dùng một conversion service bị giới hạn, không chuyển đổi giá trị bằng cách gọi constructor hoặc method qua reflection. Có thể đăng ký thêm converter qua method `withConverter(…)` của builder của nó. Xem [Các cân nhắc về bảo mật](#expressions-evaluation-context-security) để biết chi tiết.

Điều này có ý nghĩa gì trên thực tế? Giả sử phép gán, dùng `setValue()`, đang được dùng để đặt một property `List`. Kiểu của property thực ra là `List<Boolean>`. SpEL nhận ra rằng các phần tử của list cần được chuyển thành `Boolean` trước khi đặt vào. Ví dụ sau cho thấy cách làm.

**Java**

```java
class Simple {
	public List<Boolean> booleanList = new ArrayList<>();
}

Simple simple = new Simple();
simple.booleanList.add(true);

EvaluationContext context = SimpleEvaluationContext.forReadOnlyDataBinding().build();

// "false" is passed in here as a String. SpEL and the conversion service
// will recognize that it needs to be a Boolean and convert it accordingly.
parser.parseExpression("booleanList[0]").setValue(context, simple, "false");

// b is false
Boolean b = simple.booleanList.get(0);
```

**Kotlin**

```kotlin
class Simple {
	var booleanList: MutableList<Boolean> = ArrayList()
}

val simple = Simple()
simple.booleanList.add(true)

val context = SimpleEvaluationContext.forReadOnlyDataBinding().build()

// "false" is passed in here as a String. SpEL and the conversion service
// will recognize that it needs to be a Boolean and convert it accordingly.
parser.parseExpression("booleanList[0]").setValue(context, simple, "false")

// b is false
val b = simple.booleanList[0]
```

<a id="expressions-parser-configuration"></a>
## Cấu hình Parser (Parser Configuration)

Có thể cấu hình parser biểu thức SpEL bằng một object cấu hình parser (`org.springframework.expression.spel.SpelParserConfiguration`). Object cấu hình này điều khiển hành vi của một số thành phần biểu thức. Để tạo một instance `SpelParserConfiguration`, hãy ưu tiên `SpelParserConfiguration.builder()` hơn các constructor của `SpelParserConfiguration`, vì builder chỉ đòi hỏi cấu hình các property cần khác với giá trị mặc định hợp lý của chúng — hoặc dùng `SpelParserConfiguration.withDefaults()` nếu không cần ghi đè giá trị mặc định nào.

Ví dụ, nếu bạn đánh chỉ số vào một collection và phần tử tại chỉ số đó là `null`, SpEL có thể tự động tạo phần tử. Điều này hữu ích khi dùng các biểu thức tạo thành từ một chuỗi tham chiếu property. Tương tự, nếu bạn đánh chỉ số vào một collection và chỉ định một chỉ số lớn hơn kích thước hiện tại của collection, SpEL có thể tự động mở rộng collection để chứa chỉ số đó. Để thêm một phần tử tại chỉ số chỉ định, SpEL sẽ cố tạo phần tử bằng constructor mặc định của kiểu phần tử trước khi đặt giá trị chỉ định. Nếu kiểu phần tử không có constructor mặc định, `null` sẽ được thêm vào collection. Nếu không có converter có sẵn hoặc converter tùy chỉnh nào biết cách đặt giá trị, `null` sẽ vẫn nằm trong collection tại chỉ số chỉ định. Ví dụ sau minh họa cách tự động mở rộng một `List`.

**Java**

```java
class Demo {
	public List<String> list;
}

SpelParserConfiguration config = SpelParserConfiguration.builder()
		.autoGrowNullReferences()
		.autoGrowCollections()
		.build();

ExpressionParser parser = new SpelExpressionParser(config);

Expression expression = parser.parseExpression("list[3]");

Demo demo = new Demo();

Object o = expression.getValue(demo);

// demo.list will now be a real collection of 4 entries
// Each entry is a new empty String
```

**Kotlin**

```kotlin
class Demo {
	var list: List<String>? = null
}

val config = SpelParserConfiguration.builder()
		.autoGrowNullReferences()
		.autoGrowCollections()
		.build()

val parser = SpelExpressionParser(config)

val expression = parser.parseExpression("list[3]")

val demo = Demo()

val o = expression.getValue(demo)

// demo.list will now be a real collection of 4 entries
// Each entry is a new empty String
```

Khi bật tự động mở rộng collection, mặc định một collection không thể tự động mở rộng quá 256 phần tử; tuy nhiên, giá trị `maximumAutoGrowSize` có thể cấu hình được. Giá trị mặc định này khớp với `DataBinder.DEFAULT_AUTO_GROW_COLLECTION_LIMIT`, để nhất quán với [giới hạn auto-grow](https://docs.spring.io/spring-framework/reference/core/validation/data-binding.html#data-binding-auto-grow) dùng cho data binding trong Spring MVC và Spring WebFlux. Nếu bạn tạo một `SpelExpressionParser` bằng code, bạn có thể chỉ định `maximumAutoGrowSize` tùy chỉnh khi tạo `SpelParserConfiguration` truyền cho `SpelExpressionParser`.

Mặc định, một biểu thức SpEL không thể chứa quá 10.000 ký tự; tuy nhiên, `maxExpressionLength` có thể cấu hình được. Nếu bạn tạo một `SpelExpressionParser` bằng code, bạn có thể chỉ định `maxExpressionLength` tùy chỉnh qua `SpelParserConfiguration.builder().maximumExpressionLength(…)` khi tạo `SpelParserConfiguration` truyền cho `SpelExpressionParser`. Nếu bạn muốn đặt `maxExpressionLength` dùng để parse biểu thức SpEL bên trong một `ApplicationContext` — ví dụ, trong XML bean definition, `@Value`, v.v. — bạn có thể đặt một JVM system property hoặc Spring property tên `spring.context.expression.maxLength` thành độ dài biểu thức tối đa ứng dụng của bạn cần (xem [Supported Spring Properties](https://docs.spring.io/spring-framework/reference/appendix.html#appendix-spring-properties)).

Tương tự, số thao tác thực hiện trong quá trình đánh giá một biểu thức SpEL mặc định không thể vượt quá 10.000; tuy nhiên, giá trị `maxOperations` có thể cấu hình được. Nếu bạn tạo một `SpelExpressionParser` bằng code (cách được khuyến nghị), bạn có thể chỉ định giá trị `maxOperations` tùy chỉnh qua `SpelParserConfiguration.builder().maximumOperations(…)` khi tạo `SpelParserConfiguration` truyền cho `SpelExpressionParser`. Nếu bạn không thể cấu hình giá trị tường minh cho `maxOperations` qua `SpelParserConfiguration`, bạn có thể đặt một JVM system property hoặc Spring property tên `spring.expression.maxOperations` thành số thao tác tối đa ứng dụng của bạn cần (xem [Supported Spring Properties](https://docs.spring.io/spring-framework/reference/appendix.html#appendix-spring-properties)).

Lưu ý rằng giới hạn `maxOperations` áp dụng cho số thao tác được thực hiện trong quá trình đánh giá một biểu thức — ví dụ, đánh giá toán tử, truy cập property, gọi method, và mỗi phần tử được xử lý bởi các toán tử selection và projection. Nó không tính tới chi phí của từng thao tác riêng lẻ.

Ngoài ra, kết quả của một phép lũy thừa `BigDecimal` hoặc `BigInteger` trong một biểu thức SpEL mặc định không thể vượt quá 1.000.000 bit – xấp xỉ tương đương một số thập phân có 300.000 chữ số. Các phép lũy thừa có cơ số lớn hoặc số mũ lớn có thể tốn kém về tính toán, và giới hạn này đảm bảo các lần đánh giá vẫn bị chặn trên; tuy nhiên, giá trị `maximumBigPowerBits` có thể cấu hình được. Nếu bạn tạo một `SpelExpressionParser` bằng code (cách được khuyến nghị), bạn có thể chỉ định giá trị `maximumBigPowerBits` tùy chỉnh qua `SpelParserConfiguration.builder().maximumBigPowerBits(…)` khi tạo `SpelParserConfiguration` truyền cho `SpelExpressionParser`. Để bỏ hoàn toàn giới hạn này, hãy truyền `Integer.MAX_VALUE` làm giá trị `maximumBigPowerBits`. Nếu bạn không thể cấu hình giá trị tường minh cho `maximumBigPowerBits` qua `SpelParserConfiguration`, bạn có thể đặt một JVM system property hoặc Spring property tên `spring.expression.maxBigPowerBits` thành kích thước kết quả tối đa tính bằng bit (xem [Supported Spring Properties](https://docs.spring.io/spring-framework/reference/appendix.html#appendix-spring-properties)).

Tương tự, độ sâu lồng cấu trúc của một biểu thức SpEL — ví dụ, độ sâu của các inline list hoặc map lồng nhau, biểu thức trong ngoặc, biểu thức ba ngôi hoặc Elvis, hoặc chuỗi toán tử một ngôi — mặc định không thể vượt quá 200; tuy nhiên, giá trị `maximumNestingDepth` có thể cấu hình được. Nếu bạn tạo một `SpelExpressionParser` bằng code, bạn có thể chỉ định giá trị `maximumNestingDepth` tùy chỉnh qua `SpelParserConfiguration.builder().maximumNestingDepth(…)` khi tạo `SpelParserConfiguration` truyền cho `SpelExpressionParser`. Khác với `maxExpressionLength` và `maxOperations`, hiện chưa có JVM system property hay Spring property nào để cấu hình `maximumNestingDepth` ở phạm vi toàn cục.

> **Ghi chú (Note)**
>
> Nếu không có giới hạn như vậy, một biểu thức lồng đủ sâu có thể khiến parser đệ quy xuống (recursive-descent parser) của SpEL làm cạn kiệt call stack của thread hiện tại, dẫn tới `StackOverflowError` thay vì một exception mang tính mô tả.
>
> Giới hạn `maximumNestingDepth` cải thiện khả năng chẩn đoán cho trường hợp phổ biến đó bằng cách biến nó thành một `SpelParseException` rõ ràng; tuy nhiên, nó không phải là biện pháp phòng vệ được đảm bảo chống lại `StackOverflowError` dưới mọi cấu hình kích thước stack thread của JVM, vì lượng stack tiêu thụ cho mỗi cấp lồng phụ thuộc vào JVM, trạng thái biên dịch JIT của nó, và nền tảng. Các ứng dụng và framework đánh giá biểu thức SpEL từ nguồn không tin cậy không nên chỉ dựa vào `maximumNestingDepth`, mà nên tuân thủ các [cân nhắc về bảo mật](#expressions-evaluation-context-security) đã bàn trước đó trong chương này.

<a id="expressions-spel-compilation"></a>
## Biên dịch SpEL (SpEL Compilation)

Spring cung cấp một trình biên dịch cơ bản cho biểu thức SpEL. Biểu thức thường được thông dịch (interpreted), điều này mang lại nhiều sự linh hoạt động trong quá trình đánh giá nhưng không cho hiệu năng tối ưu. Với việc dùng biểu thức thỉnh thoảng, điều này ổn, nhưng khi được các component khác như Spring Integration dùng, hiệu năng có thể rất quan trọng, và không thực sự cần sự linh động đó.

Trình biên dịch SpEL nhằm giải quyết nhu cầu này. Trong quá trình đánh giá, trình biên dịch sinh ra một class Java hiện thực hành vi của biểu thức lúc runtime và dùng class đó để đạt được việc đánh giá biểu thức nhanh hơn nhiều. Do thiếu thông tin kiểu xung quanh biểu thức, trình biên dịch dùng thông tin thu thập được trong các lần đánh giá thông dịch của một biểu thức khi thực hiện biên dịch. Ví dụ, nó không biết kiểu của một tham chiếu property chỉ từ biểu thức, nhưng trong lần đánh giá thông dịch đầu tiên, nó tìm ra kiểu đó. Tất nhiên, việc dựa việc biên dịch trên thông tin suy ra như vậy có thể gây rắc rối sau này nếu kiểu của các thành phần biểu thức thay đổi theo thời gian. Vì lý do này, việc biên dịch phù hợp nhất với các biểu thức có thông tin kiểu không thay đổi qua các lần đánh giá lặp lại.

Xét biểu thức cơ bản sau.

```
someArray[0].someProperty.someOtherProperty < 0.1
```

Vì biểu thức trên liên quan tới truy cập mảng, một số phép tham chiếu property và các phép toán số, mức tăng hiệu năng có thể rất đáng kể. Trong một lần chạy micro benchmark ví dụ với 50.000 vòng lặp, mất 75ms để đánh giá bằng trình thông dịch và chỉ 3ms khi dùng phiên bản đã biên dịch của biểu thức.

> **Cảnh báo (Warning)**
>
> Các cơ chế bảo vệ an toàn được hỗ trợ ở chế độ thông dịch không được thực thi khi đánh giá một biểu thức đã biên dịch. Vì vậy không nên bật biên dịch cho các biểu thức lấy từ nguồn không tin cậy (xem [Các cân nhắc về bảo mật](#expressions-evaluation-context-security)). Lưu ý rằng `SimpleEvaluationContext` không hỗ trợ biên dịch trừ khi được bật tường minh qua `SimpleEvaluationContext.Builder.withCompilationSupported()`.

<a id="expressions-compiler-configuration"></a>
### Cấu hình trình biên dịch (Compiler Configuration)

Trình biên dịch không được bật mặc định, nhưng bạn có thể bật nó theo một trong hai cách. Bạn có thể bật bằng quá trình cấu hình parser ([đã bàn ở trên](#expressions-parser-configuration)) hoặc bằng một Spring property khi việc dùng SpEL được nhúng bên trong một component khác. Phần này bàn về cả hai lựa chọn.

Trình biên dịch có thể hoạt động ở một trong ba chế độ, được thể hiện trong enum `org.springframework.expression.spel.SpelCompilerMode`. Các chế độ như sau.

**`OFF`**

Trình biên dịch bị tắt, và mọi biểu thức sẽ được đánh giá ở chế độ thông dịch. Đây là chế độ mặc định.

**`IMMEDIATE`**

Ở chế độ immediate, biểu thức được biên dịch sớm nhất có thể, thường là sau lần đánh giá thông dịch đầu tiên. Nếu việc đánh giá biểu thức đã biên dịch thất bại (ví dụ, do kiểu thay đổi, như mô tả ở trên), bên gọi việc đánh giá biểu thức sẽ nhận một exception. Nếu kiểu của các thành phần biểu thức thay đổi theo thời gian, hãy cân nhắc chuyển sang chế độ `MIXED` hoặc tắt trình biên dịch.

**`MIXED`**

Ở chế độ mixed, việc đánh giá biểu thức âm thầm chuyển đổi giữa thông dịch và biên dịch theo thời gian. Sau một số lần chạy thông dịch thành công, biểu thức được biên dịch. Nếu việc đánh giá biểu thức đã biên dịch thất bại (ví dụ, do kiểu thay đổi), lỗi đó sẽ được bắt bên trong, và hệ thống sẽ chuyển lại chế độ thông dịch cho biểu thức đó. Về cơ bản, exception mà bên gọi nhận ở chế độ `IMMEDIATE` được xử lý bên trong. Một lúc sau, trình biên dịch có thể sinh một dạng biên dịch khác và chuyển sang nó. Chu kỳ chuyển đổi giữa chế độ thông dịch và biên dịch sẽ tiếp tục cho tới khi hệ thống xác định rằng không còn hợp lý để tiếp tục thử — ví dụ, khi đạt tới một ngưỡng lỗi nhất định — lúc đó hệ thống sẽ chuyển vĩnh viễn sang chế độ thông dịch cho biểu thức đó.

Chế độ `IMMEDIATE` tồn tại vì chế độ `MIXED` có thể gây vấn đề cho các biểu thức có tác dụng phụ. Nếu một biểu thức đã biên dịch thất bại sau khi thành công một phần, nó có thể đã làm điều gì đó ảnh hưởng tới trạng thái hệ thống. Nếu điều này xảy ra, bên gọi có thể không muốn nó âm thầm chạy lại ở chế độ thông dịch, vì một phần biểu thức có thể bị chạy hai lần.

Sau khi chọn chế độ, hãy dùng `SpelParserConfiguration` để cấu hình parser. Ví dụ sau cho thấy cách làm.

**Java**

```java
SpelParserConfiguration config = SpelParserConfiguration.builder()
		.compilerMode(SpelCompilerMode.IMMEDIATE)
		.compilerClassLoader(getClass().getClassLoader())
		.build();

SpelExpressionParser parser = new SpelExpressionParser(config);

Expression expr = parser.parseExpression("payload");

MyMessage message = new MyMessage();

Object payload = expr.getValue(message);
```

**Kotlin**

```kotlin
val config = SpelParserConfiguration.builder()
		.compilerMode(SpelCompilerMode.IMMEDIATE)
		.compilerClassLoader(javaClass.classLoader)
		.build()

val parser = SpelExpressionParser(config)

val expr = parser.parseExpression("payload")

val message = MyMessage()

val payload = expr.getValue(message)
```

Khi chỉ định chế độ biên dịch, bạn cũng có thể chỉ định một `ClassLoader` (được phép truyền `null`). Các biểu thức đã biên dịch được định nghĩa trong một `ClassLoader` con tạo bên dưới `ClassLoader` được cung cấp. Điều quan trọng là phải đảm bảo rằng, nếu chỉ định một `ClassLoader`, nó có thể thấy mọi kiểu liên quan tới quá trình đánh giá biểu thức. Nếu bạn không chỉ định `ClassLoader`, một `ClassLoader` mặc định được dùng (thường là context `ClassLoader` của thread đang chạy trong quá trình đánh giá biểu thức).

Cách thứ hai để cấu hình trình biên dịch dành cho khi SpEL được nhúng bên trong một component khác và có thể không cấu hình được nó qua object cấu hình. Trong những trường hợp đó, có thể đặt property `spring.expression.compiler.mode` qua một JVM system property (hoặc qua cơ chế [`SpringProperties`](https://docs.spring.io/spring-framework/reference/appendix.html#appendix-spring-properties)) thành một trong các giá trị enum `SpelCompilerMode` (`off`, `immediate` hoặc `mixed`).

<a id="expressions-compiler-limitations"></a>
### Hạn chế của trình biên dịch (Compiler Limitations)

Spring không hỗ trợ biên dịch mọi loại biểu thức. Trọng tâm chính là các biểu thức thông dụng có khả năng được dùng trong ngữ cảnh quan trọng về hiệu năng. Các loại biểu thức sau không thể được biên dịch.

* Biểu thức có phép gán
* Biểu thức dựa vào conversion service (ngoại trừ nối chuỗi, như mô tả bên dưới)
* Biểu thức dùng resolver tùy chỉnh
* Biểu thức dùng toán tử được overload
* Biểu thức dùng cú pháp tạo mảng
* Biểu thức dùng selection hoặc projection
* Biểu thức dùng tham chiếu bean

Việc biên dịch thêm các loại biểu thức khác có thể được hỗ trợ trong tương lai.

> **Ghi chú (Note)**
>
> Việc nối chuỗi với một toán hạng không phải String (ví dụ, `'Total: ' + order.total`) chuyển toán hạng đó thành `String` bằng `TypeConverter` cấu hình trong `EvaluationContext`. Một biểu thức như vậy có thể được biên dịch khi `TypeConverter` đã chuyển một giá trị khác null của toán hạng đó thành cùng `String` như `String.valueOf()` trong lần đánh giá thông dịch. Tuy nhiên, một biểu thức như vậy không bao giờ được biên dịch nếu toán hạng mang bất kỳ annotation nào (ví dụ, một field hoặc getter gắn `@NumberFormat`, `@Column` hoặc `@JsonProperty`), vì `TypeConverter` có thể áp dụng định dạng dựa trên annotation, thường phụ thuộc vào giá trị được định dạng. Tương tự, một biểu thức không thể được biên dịch chừng nào toán hạng còn được đánh giá thành `null`, và trình biên dịch cuối cùng có thể ngừng cố biên dịch biểu thức nếu toán hạng liên tục được đánh giá thành `null`.
>
> Sau khi biên dịch, biểu thức chuyển đổi toán hạng bằng `String.valueOf()` thay vì `TypeConverter`, điều này thường cho cùng kết quả với các giá trị khác cùng kiểu. Nếu sau đó toán hạng được đánh giá thành một giá trị có kiểu khác, việc đánh giá biểu thức đã biên dịch thất bại, và được xử lý theo chế độ biên dịch đã cấu hình (xem [Cấu hình trình biên dịch](#expressions-compiler-configuration)).
