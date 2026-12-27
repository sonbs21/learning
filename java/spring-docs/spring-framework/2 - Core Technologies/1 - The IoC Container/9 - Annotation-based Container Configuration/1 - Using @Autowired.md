# Sử dụng `@Autowired`

> Nguồn: [Using `@Autowired`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html) (Spring Framework 7.1.0)

> **Ghi chú (Note)**
>
> Annotation `@Inject` của JSR 330 có thể được dùng thay cho annotation `@Autowired` của Spring trong các ví dụ ở phần này. Xem [tại đây](https://docs.spring.io/spring-framework/reference/core/beans/standard-annotations.html) để biết thêm chi tiết.

Bạn có thể áp dụng annotation `@Autowired` cho constructor, như ví dụ sau:

**Java**

```java
public class MovieRecommender {

	private final CustomerPreferenceDao customerPreferenceDao;

	@Autowired
	public MovieRecommender(CustomerPreferenceDao customerPreferenceDao) {
		this.customerPreferenceDao = customerPreferenceDao;
	}

	// ...
}
```

**Kotlin**

```kotlin
class MovieRecommender @Autowired constructor(
	private val customerPreferenceDao: CustomerPreferenceDao)
```

> **Mẹo (Tip)**
>
> Annotation `@Autowired` trên constructor như vậy là không cần thiết nếu bean đích chỉ định nghĩa một constructor. Tuy nhiên, nếu có nhiều constructor và không có constructor chính (primary) hoặc mặc định, ít nhất một trong các constructor phải được gắn `@Autowired` để chỉ cho container biết nên dùng constructor nào. Xem phần bàn về [phân giải constructor](#beans-autowired-annotation-constructor-resolution) để biết chi tiết.

Bạn có thể áp dụng annotation `@Autowired` cho các setter method truyền thống, như ví dụ sau:

**Java**

```java
public class SimpleMovieLister {

	private MovieFinder movieFinder;

	@Autowired
	public void setMovieFinder(MovieFinder movieFinder) {
		this.movieFinder = movieFinder;
	}

	// ...
}
```

**Kotlin**

```kotlin
class SimpleMovieLister {

	@set:Autowired
	lateinit var movieFinder: MovieFinder

	// ...

}
```

Bạn có thể áp dụng `@Autowired` cho các method có tên tùy ý và nhiều tham số, như ví dụ sau:

**Java**

```java
public class MovieRecommender {

	private MovieCatalog movieCatalog;

	private CustomerPreferenceDao customerPreferenceDao;

	@Autowired
	public void prepare(MovieCatalog movieCatalog,
			CustomerPreferenceDao customerPreferenceDao) {
		this.movieCatalog = movieCatalog;
		this.customerPreferenceDao = customerPreferenceDao;
	}

	// ...
}
```

**Kotlin**

```kotlin
class MovieRecommender {

	private lateinit var movieCatalog: MovieCatalog

	private lateinit var customerPreferenceDao: CustomerPreferenceDao

	@Autowired
	fun prepare(movieCatalog: MovieCatalog,
				customerPreferenceDao: CustomerPreferenceDao) {
		this.movieCatalog = movieCatalog
		this.customerPreferenceDao = customerPreferenceDao
	}

	// ...
}
```

Bạn cũng có thể áp dụng `@Autowired` cho field và thậm chí kết hợp với constructor, như ví dụ sau:

**Java**

```java
public class MovieRecommender {

	private final CustomerPreferenceDao customerPreferenceDao;

	@Autowired
	private MovieCatalog movieCatalog;

	@Autowired
	public MovieRecommender(CustomerPreferenceDao customerPreferenceDao) {
		this.customerPreferenceDao = customerPreferenceDao;
	}

	// ...
}
```

**Kotlin**

```kotlin
class MovieRecommender @Autowired constructor(
	private val customerPreferenceDao: CustomerPreferenceDao) {

	@Autowired
	private lateinit var movieCatalog: MovieCatalog

	// ...
}
```

> **Mẹo (Tip)**
>
> Hãy đảm bảo rằng các component đích (ví dụ `MovieCatalog` hoặc `CustomerPreferenceDao`) được khai báo nhất quán theo đúng kiểu mà bạn dùng cho các điểm tiêm gắn `@Autowired`. Nếu không, việc tiêm có thể thất bại do lỗi "no type match found" lúc runtime.
>
> Với các bean định nghĩa bằng XML hoặc các component class tìm thấy qua classpath scanning, container thường biết trước kiểu cụ thể. Tuy nhiên, với các factory method `@Bean`, bạn cần đảm bảo kiểu trả về đã khai báo đủ rõ ràng. Với các component implement nhiều interface hoặc các component có thể được tham chiếu theo kiểu implementation, hãy khai báo kiểu trả về cụ thể nhất trên factory method (ít nhất phải cụ thể như yêu cầu của các điểm tiêm tham chiếu tới bean của bạn).

<a id="beans-autowired-annotation-self-injection"></a>
> **Tự tiêm (Self Injection)**
>
> `@Autowired` cũng xem xét các tự tham chiếu (self reference) khi tiêm (tức là các tham chiếu ngược về chính bean đang được tiêm).
>
> Tuy nhiên, lưu ý rằng tự tiêm là một cơ chế dự phòng (fallback). Các dependency thông thường tới các component khác luôn được ưu tiên. Theo nghĩa đó, tự tham chiếu không tham gia vào việc chọn ứng viên autowiring thông thường và do đó đặc biệt không bao giờ là primary. Ngược lại, chúng luôn có độ ưu tiên thấp nhất.
>
> Trên thực tế, bạn chỉ nên dùng tự tham chiếu như giải pháp cuối cùng — ví dụ, để gọi các method khác trên cùng instance thông qua transactional proxy của bean. Một cách thay thế là tách các method bị ảnh hưởng ra một bean delegate riêng trong tình huống như vậy.
>
> Một cách thay thế khác là dùng `@Resource`, có thể lấy lại một proxy tới bean hiện tại bằng tên duy nhất của nó.

> **Ghi chú (Note)**
>
> Cố tiêm kết quả từ các method `@Bean` trong cùng class `@Configuration` thực chất cũng là một tình huống tự tham chiếu. Hãy phân giải lười (lazily) các tham chiếu như vậy trong chữ ký method nơi thực sự cần chúng (thay vì dùng một field autowire trong configuration class), hoặc khai báo các method `@Bean` bị ảnh hưởng là `static`, tách chúng khỏi instance configuration class chứa chúng và vòng đời của nó. Nếu không, các bean như vậy chỉ được xem xét trong giai đoạn dự phòng, và các bean khớp trên các configuration class khác sẽ được chọn làm ứng viên chính thay thế (nếu có).

Bạn cũng có thể yêu cầu Spring cung cấp tất cả bean của một kiểu cụ thể từ `ApplicationContext` bằng cách thêm annotation `@Autowired` vào một field hoặc method mong đợi một mảng của kiểu đó, như ví dụ sau:

**Java**

```java
public class MovieRecommender {

	@Autowired
	private MovieCatalog[] movieCatalogs;

	// ...
}
```

**Kotlin**

```kotlin
class MovieRecommender {

	@Autowired
	private lateinit var movieCatalogs: Array<MovieCatalog>

	// ...
}
```

Điều tương tự áp dụng cho collection có kiểu, như ví dụ sau:

**Java**

```java
public class MovieRecommender {

	private Set<MovieCatalog> movieCatalogs;

	@Autowired
	public void setMovieCatalogs(Set<MovieCatalog> movieCatalogs) {
		this.movieCatalogs = movieCatalogs;
	}

	// ...
}
```

**Kotlin**

```kotlin
class MovieRecommender {

	@Autowired
	lateinit var movieCatalogs: Set<MovieCatalog>

	// ...
}
```

> **Mẹo (Tip)**
>
> Các bean đích của bạn có thể implement interface `org.springframework.core.Ordered` hoặc dùng annotation `@Order` hay annotation chuẩn `@Priority` nếu bạn muốn các phần tử trong mảng hoặc list được sắp xếp theo một thứ tự cụ thể. Nếu không, thứ tự của chúng theo thứ tự đăng ký của các bean definition đích tương ứng trong container.
>
> Bạn có thể khai báo annotation `@Order` ở cấp class đích và trên các method `@Bean`, có thể cho từng bean definition riêng lẻ (trong trường hợp có nhiều definition dùng cùng một bean class). Giá trị `@Order` có thể ảnh hưởng tới độ ưu tiên tại các điểm tiêm, nhưng hãy lưu ý rằng chúng không ảnh hưởng tới thứ tự khởi động singleton, vốn là một mối quan tâm độc lập được quyết định bởi các quan hệ dependency và khai báo `@DependsOn`.
>
> Lưu ý rằng annotation `@Order` trên configuration class chỉ ảnh hưởng tới thứ tự đánh giá trong toàn bộ tập configuration class lúc khởi động. Các giá trị thứ tự ở cấp cấu hình như vậy hoàn toàn không ảnh hưởng tới các method `@Bean` bên trong. Để sắp thứ tự ở cấp bean, mỗi method `@Bean` cần có annotation `@Order` riêng, áp dụng trong một tập nhiều kết quả khớp cho kiểu bean cụ thể (như được trả về bởi factory method).
>
> Lưu ý rằng annotation chuẩn `jakarta.annotation.Priority` không dùng được ở cấp `@Bean`, vì nó không thể khai báo trên method. Ngữ nghĩa của nó có thể được mô phỏng bằng giá trị `@Order` kết hợp với `@Primary` hoặc `@Fallback` trên một bean duy nhất cho mỗi kiểu.

Ngay cả các instance `Map` có kiểu cũng có thể được autowire miễn là kiểu key mong đợi là `String`. Các value của map là tất cả bean có kiểu mong đợi, và key là tên bean tương ứng, như ví dụ sau:

**Java**

```java
public class MovieRecommender {

	private Map<String, MovieCatalog> movieCatalogs;

	@Autowired
	public void setMovieCatalogs(Map<String, MovieCatalog> movieCatalogs) {
		this.movieCatalogs = movieCatalogs;
	}

	// ...
}
```

**Kotlin**

```kotlin
class MovieRecommender {

	@Autowired
	lateinit var movieCatalogs: Map<String, MovieCatalog>

	// ...
}
```

Mặc định, autowiring thất bại khi không có bean ứng viên nào khớp cho một điểm tiêm nhất định. Với mảng, collection hoặc map đã khai báo, cần ít nhất một phần tử khớp.

Hành vi mặc định là coi các method và field có annotation là các dependency bắt buộc. Bạn có thể thay đổi hành vi này như ví dụ sau, cho phép framework bỏ qua một điểm tiêm không thể đáp ứng bằng cách đánh dấu nó là không bắt buộc (tức là đặt thuộc tính `required` trong `@Autowired` thành `false`):

**Java**

```java
public class SimpleMovieLister {

	private MovieFinder movieFinder;

	@Autowired(required = false)
	public void setMovieFinder(MovieFinder movieFinder) {
		this.movieFinder = movieFinder;
	}

	// ...
}
```

**Kotlin**

```kotlin
class SimpleMovieLister {

	@Autowired(required = false)
	var movieFinder: MovieFinder? = null

	// ...
}
```

> **Ghi chú (Note)**
>
> Một method không bắt buộc sẽ hoàn toàn không được gọi nếu dependency của nó (hoặc một trong các dependency, trong trường hợp nhiều tham số) không có sẵn. Một field không bắt buộc sẽ hoàn toàn không được gán trong những trường hợp như vậy, giữ nguyên giá trị mặc định của nó.
>
> Nói cách khác, đặt thuộc tính `required` thành `false` cho biết property tương ứng là tùy chọn đối với mục đích autowiring, và property sẽ bị bỏ qua nếu không thể autowire. Điều này cho phép property được gán giá trị mặc định, có thể được ghi đè tùy chọn thông qua dependency injection.

<a id="beans-autowired-annotation-constructor-resolution"></a>
Tham số constructor và factory method được tiêm là một trường hợp đặc biệt, vì thuộc tính `required` trong `@Autowired` có ý nghĩa hơi khác do thuật toán phân giải constructor của Spring có thể phải xử lý nhiều constructor. Tham số constructor và factory method thực chất là bắt buộc theo mặc định, nhưng có vài quy tắc đặc biệt trong tình huống chỉ có một constructor, chẳng hạn các điểm tiêm nhiều phần tử (mảng, collection, map) được phân giải thành instance rỗng nếu không có bean nào khớp. Điều này cho phép một pattern implementation phổ biến, trong đó mọi dependency có thể được khai báo trong một constructor nhiều tham số duy nhất — ví dụ, được khai báo là một public constructor duy nhất không có annotation `@Autowired`.

> **Ghi chú (Note)**
>
> Chỉ một constructor của bất kỳ bean class nào được phép khai báo `@Autowired` với thuộc tính `required` đặt thành `true`, cho biết constructor sẽ được autowire khi dùng như một Spring bean. Hệ quả là, nếu thuộc tính `required` để ở giá trị mặc định `true`, chỉ một constructor duy nhất được gắn `@Autowired`. Nếu nhiều constructor khai báo annotation này, tất cả chúng đều phải khai báo `required=false` để được xem là ứng viên cho autowiring (tương tự `autowire=constructor` trong XML). Constructor có số dependency lớn nhất có thể được đáp ứng bởi các bean khớp trong Spring container sẽ được chọn. Nếu không ứng viên nào được đáp ứng, constructor chính/mặc định (nếu có) sẽ được dùng. Tương tự, nếu một class khai báo nhiều constructor nhưng không constructor nào được gắn `@Autowired`, constructor chính/mặc định (nếu có) sẽ được dùng. Nếu một class chỉ khai báo duy nhất một constructor ngay từ đầu, nó sẽ luôn được dùng, kể cả khi không có annotation. Lưu ý rằng constructor có annotation không nhất thiết phải là public.

Ngoài ra, bạn có thể thể hiện bản chất không bắt buộc của một dependency cụ thể thông qua `java.util.Optional` của Java, như ví dụ sau:

```java
public class SimpleMovieLister {

	@Autowired
	public void setMovieFinder(Optional<MovieFinder> movieFinder) {
		...
	}
}
```

Bạn cũng có thể dùng annotation `@Nullable` ở cấp tham số (bất kỳ loại nào trong bất kỳ package nào — ví dụ `org.jspecify.annotations.Nullable` từ JSpecify) hoặc đơn giản là tận dụng hỗ trợ null-safety có sẵn của Kotlin:

**Java**

```java
public class SimpleMovieLister {

	@Autowired
	public void setMovieFinder(@Nullable MovieFinder movieFinder) {
		...
	}
}
```

**Kotlin**

```kotlin
class SimpleMovieLister {

	@Autowired
	var movieFinder: MovieFinder? = null

	// ...
}
```

Bạn cũng có thể dùng `@Autowired` cho các interface là những dependency có thể phân giải phổ biến: `BeanFactory`, `ApplicationContext`, `Environment`, `ResourceLoader`, `ApplicationEventPublisher` và `MessageSource`. Các interface này và các interface mở rộng của chúng, chẳng hạn `ConfigurableApplicationContext` hoặc `ResourcePatternResolver`, được tự động phân giải mà không cần thiết lập đặc biệt nào. Ví dụ sau autowire một object `ApplicationContext`:

**Java**

```java
public class MovieRecommender {

	@Autowired
	private ApplicationContext context;

	public MovieRecommender() {
	}

	// ...
}
```

**Kotlin**

```kotlin
class MovieRecommender {

	@Autowired
	lateinit var context: ApplicationContext

	// ...
}
```

> **Ghi chú (Note)**
>
> Các annotation `@Autowired`, `@Inject`, `@Value` và `@Resource` được xử lý bởi các implementation `BeanPostProcessor` của Spring. Điều này có nghĩa là bạn không thể áp dụng các annotation này bên trong các kiểu `BeanPostProcessor` hoặc `BeanFactoryPostProcessor` của riêng bạn (nếu có). Các kiểu này phải được 'liên kết' tường minh bằng XML hoặc một method `@Bean` của Spring.
