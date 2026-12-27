# Tài nguyên (Resources)

> Nguồn: [Resources](https://docs.spring.io/spring-framework/reference/core/resources.html) (Spring Framework 7.1.0)

Chương này trình bày cách Spring xử lý tài nguyên (resource) và cách bạn có thể làm việc với tài nguyên trong Spring. Chương gồm các chủ đề sau:

* [Giới thiệu](#resources-introduction)
* [Interface `Resource`](#resources-resource)
* [Các implementation `Resource` có sẵn](#resources-implementations)
* [Interface `ResourceLoader`](#resources-resourceloader)
* [Interface `ResourcePatternResolver`](#resources-resourcepatternresolver)
* [Interface `ResourceLoaderAware`](#resources-resourceloaderaware)
* [Tài nguyên như Dependency](#resources-as-dependencies)
* [Application Context và đường dẫn tài nguyên](#resources-app-ctx)

<a id="resources-introduction"></a>
## Giới thiệu (Introduction)

Đáng tiếc là class chuẩn `java.net.URL` của Java và các handler chuẩn cho các tiền tố URL khác nhau chưa thực sự đủ cho mọi nhu cầu truy cập tài nguyên cấp thấp. Ví dụ, không có implementation `URL` chuẩn hóa nào có thể dùng để truy cập một tài nguyên cần lấy từ classpath hoặc tương đối với một `ServletContext`. Dù có thể đăng ký handler mới cho các tiền tố `URL` chuyên biệt (tương tự các handler có sẵn cho tiền tố như `http:`), việc này nhìn chung khá phức tạp, và interface `URL` vẫn thiếu một số chức năng đáng có, như một method để kiểm tra tài nguyên được trỏ tới có tồn tại hay không.

<a id="resources-resource"></a>
## Interface `Resource` (The `Resource` Interface)

Interface `Resource` của Spring, nằm trong package `org.springframework.core.io.`, được thiết kế là một interface mạnh hơn để trừu tượng hóa việc truy cập tài nguyên cấp thấp. Đoạn sau cho thấy tổng quan về interface `Resource`. Xem javadoc của [`Resource`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/io/Resource.html) để biết thêm chi tiết.

```java
public interface Resource extends InputStreamSource {

	boolean exists();

	boolean isReadable();

	boolean isOpen();

	boolean isFile();

	URL getURL() throws IOException;

	URI getURI() throws IOException;

	File getFile() throws IOException;

	ReadableByteChannel readableChannel() throws IOException;

	long contentLength() throws IOException;

	long lastModified() throws IOException;

	Resource createRelative(String relativePath) throws IOException;

	String getFilename();

	String getDescription();
}
```

Như định nghĩa của interface `Resource` cho thấy, nó kế thừa interface `InputStreamSource`. Đoạn sau cho thấy định nghĩa của interface `InputStreamSource`:

```java
public interface InputStreamSource {

	InputStream getInputStream() throws IOException;
}
```

Một số method quan trọng nhất của interface `Resource` là:

* `getInputStream()`: Định vị và mở tài nguyên, trả về một `InputStream` để đọc từ tài nguyên. Mỗi lần gọi được kỳ vọng trả về một `InputStream` mới. Bên gọi có trách nhiệm đóng stream.
* `exists()`: Trả về một `boolean` cho biết tài nguyên này có thực sự tồn tại ở dạng vật lý hay không.
* `isOpen()`: Trả về một `boolean` cho biết tài nguyên này có đại diện cho một handle với stream đang mở hay không. Nếu `true`, `InputStream` không thể được đọc nhiều lần, mà phải chỉ đọc một lần rồi đóng để tránh rò rỉ tài nguyên. Trả về `false` với mọi implementation tài nguyên thông thường, ngoại trừ `InputStreamResource`.
* `getDescription()`: Trả về mô tả của tài nguyên này, dùng cho đầu ra lỗi khi làm việc với tài nguyên. Đây thường là tên file đầy đủ hoặc URL thực tế của tài nguyên.

Các method khác cho phép bạn lấy một object `URL` hoặc `File` thực tế đại diện cho tài nguyên (nếu implementation bên dưới tương thích và hỗ trợ chức năng đó).

Một số implementation của interface `Resource` cũng implement interface mở rộng [`WritableResource`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/io/WritableResource.html) cho tài nguyên hỗ trợ ghi vào.

Bản thân Spring dùng trừu tượng `Resource` rất rộng rãi, làm kiểu đối số trong nhiều chữ ký method khi cần một tài nguyên. Các method khác trong một số API của Spring (như constructor của các implementation `ApplicationContext` khác nhau) nhận một `String`, mà ở dạng trơn hoặc đơn giản được dùng để tạo một `Resource` phù hợp với implementation context đó, hoặc, thông qua các tiền tố đặc biệt trên đường dẫn `String`, cho phép bên gọi chỉ định rằng một implementation `Resource` cụ thể phải được tạo và sử dụng.

Dù interface `Resource` được dùng nhiều cùng Spring và bởi Spring, thực ra nó rất tiện để dùng như một class tiện ích tổng quát trong code của chính bạn, để truy cập tài nguyên, kể cả khi code của bạn không biết hay không quan tâm tới bất kỳ phần nào khác của Spring. Dù điều này gắn code của bạn với Spring, thực ra nó chỉ gắn với tập nhỏ các class tiện ích này, vốn đóng vai trò thay thế mạnh hơn cho `URL` và có thể được coi tương đương với bất kỳ thư viện nào khác bạn dùng cho mục đích này.

> **Ghi chú (Note)**
>
> Trừu tượng `Resource` không thay thế chức năng. Nó bọc chức năng đó khi có thể. Ví dụ, một `UrlResource` bọc một URL và dùng `URL` được bọc để làm việc của nó.

<a id="resources-implementations"></a>
## Các implementation `Resource` có sẵn (Built-in `Resource` Implementations)

Spring bao gồm một số implementation `Resource` có sẵn:

* [`UrlResource`](#resources-implementations-urlresource)
* [`ClassPathResource`](#resources-implementations-classpathresource)
* [`FileSystemResource`](#resources-implementations-filesystemresource)
* [`PathResource`](#resources-implementations-pathresource)
* [`ServletContextResource`](#resources-implementations-servletcontextresource)
* [`InputStreamResource`](#resources-implementations-inputstreamresource)
* [`ByteArrayResource`](#resources-implementations-bytearrayresource)

Để có danh sách đầy đủ các implementation `Resource` có trong Spring, hãy tham khảo mục "All Known Implementing Classes" trong javadoc của [`Resource`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/io/Resource.html).

<a id="resources-implementations-urlresource"></a>
### `UrlResource`

`UrlResource` bọc một `java.net.URL` và có thể được dùng để truy cập bất kỳ object nào thường truy cập được bằng URL, như file, một đích HTTPS, một đích FTP, và các loại khác. Mọi URL đều có biểu diễn `String` chuẩn hóa, sao cho các tiền tố chuẩn hóa thích hợp được dùng để phân biệt loại URL này với loại khác. Điều này bao gồm `file:` để truy cập đường dẫn filesystem, `https:` để truy cập tài nguyên qua giao thức HTTPS, `ftp:` để truy cập tài nguyên qua FTP, và các tiền tố khác.

Một `UrlResource` được tạo bởi code Java bằng cách dùng tường minh constructor `UrlResource`, nhưng thường được tạo ngầm khi bạn gọi một method API nhận đối số `String` nhằm biểu diễn một đường dẫn. Với trường hợp sau, một JavaBeans `PropertyEditor` rốt cuộc quyết định loại `Resource` nào sẽ được tạo. Nếu chuỗi đường dẫn chứa một tiền tố mà property editor biết rõ (như `classpath:`), nó tạo một `Resource` chuyên biệt thích hợp cho tiền tố đó. Tuy nhiên, nếu không nhận ra tiền tố, nó giả định chuỗi là một chuỗi URL chuẩn và tạo một `UrlResource`.

<a id="resources-implementations-classpathresource"></a>
### `ClassPathResource`

Class này đại diện cho một tài nguyên cần được lấy từ classpath. Nó dùng hoặc thread context class loader, hoặc một class loader được chỉ định, hoặc một class được chỉ định để nạp tài nguyên.

Implementation `Resource` này hỗ trợ phân giải thành `java.io.File` nếu tài nguyên classpath nằm trong file system, nhưng không hỗ trợ cho các tài nguyên classpath nằm trong một jar và chưa được giải nén (bởi servlet engine hay bất kể môi trường nào) ra filesystem. Để giải quyết điều này, các implementation `Resource` khác nhau luôn hỗ trợ phân giải thành `java.net.URL`.

Một `ClassPathResource` được tạo bởi code Java bằng cách dùng tường minh constructor `ClassPathResource`, nhưng thường được tạo ngầm khi bạn gọi một method API nhận đối số `String` nhằm biểu diễn một đường dẫn. Với trường hợp sau, một JavaBeans `PropertyEditor` nhận ra tiền tố đặc biệt `classpath:` trên chuỗi đường dẫn và tạo một `ClassPathResource` trong trường hợp đó.

<a id="resources-implementations-filesystemresource"></a>
### `FileSystemResource`

Đây là một implementation `Resource` cho các handle `java.io.File`. Nó cũng hỗ trợ các handle `java.nio.file.Path`, áp dụng các phép biến đổi đường dẫn dựa trên String chuẩn của Spring nhưng thực hiện mọi thao tác thông qua API `java.nio.file.Files`. Để có hỗ trợ thuần dựa trên `java.nio.path.Path`, hãy dùng `PathResource`. `FileSystemResource` hỗ trợ phân giải thành `File` và thành `URL`.

<a id="resources-implementations-pathresource"></a>
### `PathResource`

Đây là một implementation `Resource` cho các handle `java.nio.file.Path`, thực hiện mọi thao tác và biến đổi thông qua API `Path`. Nó hỗ trợ phân giải thành `File` và thành `URL`, đồng thời implement interface mở rộng `WritableResource`. `PathResource` thực chất là một lựa chọn thay thế thuần dựa trên `java.nio.path.Path` cho `FileSystemResource`, với hành vi `createRelative` khác.

<a id="resources-implementations-servletcontextresource"></a>
### `ServletContextResource`

Đây là một implementation `Resource` cho các tài nguyên `ServletContext`, diễn giải đường dẫn tương đối bên trong thư mục gốc của ứng dụng web liên quan.

Nó luôn hỗ trợ truy cập stream và truy cập URL, nhưng chỉ cho phép truy cập `java.io.File` khi archive ứng dụng web đã được giải nén và tài nguyên nằm vật lý trên filesystem. Việc nó có được giải nén và nằm trên filesystem hay được truy cập trực tiếp từ JAR hoặc từ một nơi khác như database (điều có thể xảy ra) thực ra phụ thuộc vào Servlet container.

<a id="resources-implementations-inputstreamresource"></a>
### `InputStreamResource`

`InputStreamResource` là một implementation `Resource` cho một `InputStream` được cho trước. Chỉ nên dùng nó khi không có implementation `Resource` cụ thể nào áp dụng được. Đặc biệt, hãy ưu tiên `ByteArrayResource` hoặc bất kỳ implementation `Resource` dựa trên file nào khi có thể.

Khác với các implementation `Resource` khác, đây là descriptor cho một tài nguyên đã được mở sẵn. Vì vậy, nó trả về `true` từ `isOpen()`. Đừng dùng nó nếu bạn cần giữ descriptor tài nguyên ở đâu đó hoặc nếu bạn cần đọc stream nhiều lần.

<a id="resources-implementations-bytearrayresource"></a>
### `ByteArrayResource`

Đây là một implementation `Resource` cho một mảng byte được cho trước. Nó tạo một `ByteArrayInputStream` cho mảng byte đó.

Nó hữu ích để nạp nội dung từ bất kỳ mảng byte nào mà không phải dùng tới một `InputStreamResource` chỉ dùng được một lần.

<a id="resources-resourceloader"></a>
## Interface `ResourceLoader` (The `ResourceLoader` Interface)

Interface `ResourceLoader` được thiết kế để implement bởi các object có thể trả về (tức là nạp) các instance `Resource`. Đoạn sau cho thấy định nghĩa interface `ResourceLoader`:

```java
public interface ResourceLoader {

	Resource getResource(String location);

	ClassLoader getClassLoader();
}
```

Mọi application context đều implement interface `ResourceLoader`. Vì vậy, mọi application context đều có thể được dùng để lấy các instance `Resource`.

Khi bạn gọi `getResource()` trên một application context cụ thể, và đường dẫn vị trí được chỉ định không có tiền tố cụ thể, bạn nhận lại một kiểu `Resource` phù hợp với application context cụ thể đó. Ví dụ, giả sử đoạn code sau được chạy trên một instance `ClassPathXmlApplicationContext`:

**Java**

```java
Resource template = ctx.getResource("some/resource/path/myTemplate.txt");
```

**Kotlin**

```kotlin
val template = ctx.getResource("some/resource/path/myTemplate.txt")
```

Với `ClassPathXmlApplicationContext`, đoạn code đó trả về một `ClassPathResource`. Nếu cùng method được chạy trên một instance `FileSystemXmlApplicationContext`, nó sẽ trả về một `FileSystemResource`. Với một `WebApplicationContext`, nó sẽ trả về một `ServletContextResource`. Tương tự, nó sẽ trả về các object thích hợp cho mỗi context.

Kết quả là bạn có thể nạp tài nguyên theo cách phù hợp với application context cụ thể.

Mặt khác, bạn cũng có thể buộc dùng `ClassPathResource`, bất kể kiểu application context, bằng cách chỉ định tiền tố đặc biệt `classpath:`, như ví dụ sau:

**Java**

```java
Resource template = ctx.getResource("classpath:some/resource/path/myTemplate.txt");
```

**Kotlin**

```kotlin
val template = ctx.getResource("classpath:some/resource/path/myTemplate.txt")
```

Tương tự, bạn có thể buộc dùng `UrlResource` bằng cách chỉ định bất kỳ tiền tố `java.net.URL` chuẩn nào. Các ví dụ sau dùng tiền tố `file` và `https`:

**Java**

```java
Resource template = ctx.getResource("file:///some/resource/path/myTemplate.txt");
```

**Kotlin**

```kotlin
val template = ctx.getResource("file:///some/resource/path/myTemplate.txt")
```

**Java**

```java
Resource template = ctx.getResource("https://myhost.com/resource/path/myTemplate.txt");
```

**Kotlin**

```kotlin
val template = ctx.getResource("https://myhost.com/resource/path/myTemplate.txt")
```

Bảng sau tóm tắt chiến lược chuyển đổi object `String` sang object `Resource`:

**Bảng 1. Chuỗi tài nguyên (Resource strings)**

| Tiền tố (Prefix) | Ví dụ (Example) | Giải thích (Explanation) |
|---|---|---|
| classpath: | `classpath:com/myapp/config.xml` | Nạp từ classpath. |
| file: | `file:///data/config.xml` | Nạp dưới dạng `URL` từ filesystem. Xem thêm [Lưu ý về `FileSystemResource`](#resources-filesystemresource-caveats). |
| https: | `https://myserver/logo.png` | Nạp dưới dạng `URL`. |
| (không có) | `/data/config.xml` | Phụ thuộc vào `ApplicationContext` bên dưới. |

<a id="resources-resourcepatternresolver"></a>
## Interface `ResourcePatternResolver` (The `ResourcePatternResolver` Interface)

Interface `ResourcePatternResolver` là một phần mở rộng của interface `ResourceLoader`, định nghĩa một chiến lược phân giải một pattern vị trí (ví dụ, một pattern đường dẫn kiểu Ant) thành các object `Resource`.

```java
public interface ResourcePatternResolver extends ResourceLoader {

	String CLASSPATH_ALL_URL_PREFIX = "classpath*:";

	Resource[] getResources(String locationPattern) throws IOException;
}
```

Như thấy ở trên, interface này cũng định nghĩa một tiền tố tài nguyên đặc biệt `classpath*:` cho mọi tài nguyên khớp từ class path. Lưu ý rằng trong trường hợp này, vị trí tài nguyên được kỳ vọng là một đường dẫn không có placeholder — ví dụ `classpath*:/config/beans.xml`. Các file JAR hoặc các thư mục khác nhau trong class path có thể chứa nhiều file có cùng đường dẫn và cùng tên. Xem [Wildcard trong đường dẫn tài nguyên của constructor Application Context](#resources-app-ctx-wildcards-in-resource-paths) và các mục con của nó để biết thêm chi tiết về hỗ trợ wildcard với tiền tố tài nguyên `classpath*:`.

Một `ResourceLoader` được truyền vào (ví dụ, được cung cấp theo ngữ nghĩa [`ResourceLoaderAware`](#resources-resourceloaderaware)) có thể được kiểm tra xem nó có implement cả interface mở rộng này hay không.

`PathMatchingResourcePatternResolver` là một implementation độc lập, dùng được bên ngoài `ApplicationContext` và cũng được `ResourceArrayPropertyEditor` dùng để điền các bean property kiểu `Resource[]`. `PathMatchingResourcePatternResolver` có thể phân giải một đường dẫn vị trí tài nguyên được chỉ định thành một hoặc nhiều object `Resource` khớp. Đường dẫn nguồn có thể là một đường dẫn đơn giản ánh xạ một-một tới một `Resource` đích, hoặc có thể chứa tiền tố đặc biệt `classpath*:` và/hoặc các biểu thức kiểu Ant bên trong (được so khớp bằng tiện ích `org.springframework.util.AntPathMatcher` của Spring). Cả hai cách sau thực chất đều là wildcard.

> **Ghi chú (Note)**
>
> `ResourceLoader` mặc định trong bất kỳ `ApplicationContext` chuẩn nào thực ra là một instance của `PathMatchingResourcePatternResolver`, vốn implement interface `ResourcePatternResolver`. Điều tương tự cũng đúng với chính instance `ApplicationContext`, vốn cũng implement interface `ResourcePatternResolver` và ủy quyền cho `PathMatchingResourcePatternResolver` mặc định.

<a id="resources-resourceloaderaware"></a>
## Interface `ResourceLoaderAware` (The `ResourceLoaderAware` Interface)

Interface `ResourceLoaderAware` là một callback interface đặc biệt, đánh dấu các component muốn được cung cấp một tham chiếu `ResourceLoader`. Đoạn sau cho thấy định nghĩa của interface `ResourceLoaderAware`:

```java
public interface ResourceLoaderAware {

	void setResourceLoader(ResourceLoader resourceLoader);
}
```

Khi một class implement `ResourceLoaderAware` và được deploy vào một application context (dưới dạng bean do Spring quản lý), nó được application context nhận diện là `ResourceLoaderAware`. Application context sau đó gọi `setResourceLoader(ResourceLoader)`, truyền chính nó làm đối số (hãy nhớ rằng mọi application context trong Spring đều implement interface `ResourceLoader`).

Vì một `ApplicationContext` là một `ResourceLoader`, bean cũng có thể implement interface `ApplicationContextAware` và dùng trực tiếp application context được cung cấp để nạp tài nguyên. Tuy nhiên, nhìn chung, tốt hơn nên dùng interface chuyên biệt `ResourceLoader` nếu đó là tất cả những gì bạn cần. Code sẽ chỉ gắn với interface nạp tài nguyên (có thể coi là một interface tiện ích) chứ không gắn với toàn bộ interface `ApplicationContext` của Spring.

Trong các component ứng dụng, bạn cũng có thể dựa vào việc autowire `ResourceLoader` thay cho việc implement interface `ResourceLoaderAware`. Các chế độ autowiring truyền thống `constructor` và `byType` (như mô tả trong [Autowiring Collaborators](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-autowire.html)) có khả năng cung cấp một `ResourceLoader` cho đối số constructor hoặc tham số setter method tương ứng. Để linh hoạt hơn (bao gồm khả năng autowire field và method nhiều tham số), hãy cân nhắc dùng các tính năng autowiring dựa trên annotation. Khi đó, `ResourceLoader` được autowire vào một field, đối số constructor hoặc tham số method có kiểu `ResourceLoader`, miễn là field, constructor hoặc method đó mang annotation `@Autowired`. Để biết thêm, xem [Using `@Autowired`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html).

> **Ghi chú (Note)**
>
> Để nạp một hoặc nhiều object `Resource` cho một đường dẫn tài nguyên chứa wildcard hoặc dùng tiền tố tài nguyên đặc biệt `classpath*:`, hãy cân nhắc autowire một instance [`ResourcePatternResolver`](#resources-resourcepatternresolver) vào các component ứng dụng thay vì `ResourceLoader`.

<a id="resources-as-dependencies"></a>
## Tài nguyên như Dependency (Resources as Dependencies)

Nếu chính bean sẽ xác định và cung cấp đường dẫn tài nguyên thông qua một quá trình động nào đó, có lẽ hợp lý khi bean dùng interface `ResourceLoader` hoặc `ResourcePatternResolver` để nạp tài nguyên. Ví dụ, xét việc nạp một template nào đó, trong đó tài nguyên cụ thể cần dùng phụ thuộc vào vai trò của người dùng. Nếu tài nguyên là tĩnh, hợp lý hơn là loại bỏ hoàn toàn việc dùng interface `ResourceLoader` (hoặc `ResourcePatternResolver`), để bean để lộ các property `Resource` mà nó cần và mong đợi chúng được tiêm vào.

Điều khiến việc tiêm các property này trở nên đơn giản là mọi application context đều đăng ký và dùng một JavaBeans `PropertyEditor` đặc biệt, có thể chuyển đổi đường dẫn `String` sang object `Resource`. Ví dụ, class `MyBean` sau có một property `template` kiểu `Resource`.

**Java**

```java
public class MyBean {

	private Resource template;

	public setTemplate(Resource template) {
		this.template = template;
	}

	// ...
}
```

**Kotlin**

```kotlin
class MyBean(var template: Resource)
```

Trong file cấu hình XML, property `template` có thể được cấu hình bằng một chuỗi đơn giản cho tài nguyên đó, như ví dụ sau:

```xml
<bean id="myBean" class="example.MyBean">
	<property name="template" value="some/resource/path/myTemplate.txt"/>
</bean>
```

Lưu ý rằng đường dẫn tài nguyên không có tiền tố. Do đó, vì chính application context sẽ được dùng làm `ResourceLoader`, tài nguyên được nạp thông qua một `ClassPathResource`, một `FileSystemResource` hoặc một `ServletContextResource`, tùy theo kiểu chính xác của application context.

Nếu bạn cần buộc dùng một kiểu `Resource` cụ thể, bạn có thể dùng tiền tố. Hai ví dụ sau cho thấy cách buộc dùng `ClassPathResource` và `UrlResource` (cái sau được dùng để truy cập một file trong filesystem):

```xml
<property name="template" value="classpath:some/resource/path/myTemplate.txt"/>
```

```xml
<property name="template" value="file:///some/resource/path/myTemplate.txt"/>
```

Nếu class `MyBean` được refactor để dùng với cấu hình hướng annotation, đường dẫn tới `myTemplate.txt` có thể được lưu dưới một key tên `template.path` — ví dụ, trong một file properties được cung cấp cho `Environment` của Spring (xem [Environment Abstraction](https://docs.spring.io/spring-framework/reference/core/beans/environment.html)). Đường dẫn template sau đó có thể được tham chiếu qua annotation `@Value` bằng một property placeholder (xem [Using `@Value`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/value-annotations.html)). Spring sẽ lấy giá trị đường dẫn template dưới dạng chuỗi, và một `PropertyEditor` đặc biệt sẽ chuyển chuỗi đó thành một object `Resource` để tiêm vào constructor của `MyBean`. Ví dụ sau minh họa cách làm:

**Java**

```java
@Component
public class MyBean {

	private final Resource template;

	public MyBean(@Value("${template.path}") Resource template) {
		this.template = template;
	}

	// ...
}
```

**Kotlin**

```kotlin
@Component
class MyBean(@Value("\${template.path}") private val template: Resource)
```

Nếu muốn hỗ trợ nhiều template được tìm thấy dưới cùng một đường dẫn ở nhiều vị trí trong classpath — ví dụ, trong nhiều jar trong classpath — ta có thể dùng tiền tố đặc biệt `classpath*:` và wildcard để định nghĩa một key `templates.path` là `classpath*:/config/templates/*.txt`. Nếu định nghĩa lại class `MyBean` như sau, Spring sẽ chuyển pattern đường dẫn template thành một mảng object `Resource` có thể được tiêm vào constructor của `MyBean`.

**Java**

```java
@Component
public class MyBean {

	private final Resource[] templates;

	public MyBean(@Value("${templates.path}") Resource[] templates) {
		this.templates = templates;
	}

	// ...
}
```

**Kotlin**

```kotlin
@Component
class MyBean(@Value("\${templates.path}") private val templates: Array<Resource>)
```

<a id="resources-app-ctx"></a>
## Application Context và đường dẫn tài nguyên (Application Contexts and Resource Paths)

Phần này trình bày cách tạo application context với tài nguyên, bao gồm các lối tắt dùng với XML, cách dùng wildcard, và các chi tiết khác.

<a id="resources-app-ctx-construction"></a>
### Khởi tạo Application Context (Constructing Application Contexts)

Constructor của một application context (cho một kiểu application context cụ thể) thường nhận một chuỗi hoặc mảng chuỗi làm đường dẫn vị trí của tài nguyên, như các file XML tạo nên định nghĩa của context.

Khi một đường dẫn vị trí như vậy không có tiền tố, kiểu `Resource` cụ thể được xây dựng từ đường dẫn đó và dùng để nạp bean definition phụ thuộc vào và phù hợp với application context cụ thể. Ví dụ, xét ví dụ sau, tạo một `ClassPathXmlApplicationContext`:

**Java**

```java
ApplicationContext ctx = new ClassPathXmlApplicationContext("conf/appContext.xml");
```

**Kotlin**

```kotlin
val ctx = ClassPathXmlApplicationContext("conf/appContext.xml")
```

Các bean definition được nạp từ classpath, vì một `ClassPathResource` được dùng. Tuy nhiên, xét ví dụ sau, tạo một `FileSystemXmlApplicationContext`:

**Java**

```java
ApplicationContext ctx =
	new FileSystemXmlApplicationContext("conf/appContext.xml");
```

**Kotlin**

```kotlin
val ctx = FileSystemXmlApplicationContext("conf/appContext.xml")
```

Giờ các bean definition được nạp từ một vị trí trên filesystem (trong trường hợp này, tương đối với thư mục làm việc hiện tại).

Lưu ý rằng việc dùng tiền tố đặc biệt `classpath` hoặc một tiền tố URL chuẩn trên đường dẫn vị trí sẽ ghi đè kiểu `Resource` mặc định được tạo để nạp bean definition. Xét ví dụ sau:

**Java**

```java
ApplicationContext ctx =
	new FileSystemXmlApplicationContext("classpath:conf/appContext.xml");
```

**Kotlin**

```kotlin
val ctx = FileSystemXmlApplicationContext("classpath:conf/appContext.xml")
```

Dùng `FileSystemXmlApplicationContext` sẽ nạp bean definition từ classpath. Tuy nhiên, nó vẫn là một `FileSystemXmlApplicationContext`. Nếu sau đó nó được dùng như một `ResourceLoader`, mọi đường dẫn không có tiền tố vẫn được xử lý như đường dẫn filesystem.

<a id="resources-app-ctx-classpathxml"></a>
#### Khởi tạo instance `ClassPathXmlApplicationContext` — Lối tắt (Shortcuts)

`ClassPathXmlApplicationContext` cung cấp một số constructor để khởi tạo tiện lợi. Ý tưởng cơ bản là bạn chỉ cần truyền một mảng chuỗi chứa riêng tên các file XML (không có thông tin đường dẫn phía trước) kèm một `Class`. Khi đó `ClassPathXmlApplicationContext` suy ra thông tin đường dẫn từ class được cung cấp.

Xét cấu trúc thư mục sau:

```
com/
  example/
    services.xml
    repositories.xml
    MessengerService.class
```

Ví dụ sau cho thấy cách khởi tạo một instance `ClassPathXmlApplicationContext` gồm các bean định nghĩa trong các file tên `services.xml` và `repositories.xml` (nằm trên classpath):

**Java**

```java
ApplicationContext ctx = new ClassPathXmlApplicationContext(
	new String[] {"services.xml", "repositories.xml"}, MessengerService.class);
```

**Kotlin**

```kotlin
val ctx = ClassPathXmlApplicationContext(arrayOf("services.xml", "repositories.xml"), MessengerService::class.java)
```

Xem javadoc của [`ClassPathXmlApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/support/ClassPathXmlApplicationContext.html) để biết chi tiết về các constructor khác nhau.

<a id="resources-app-ctx-wildcards-in-resource-paths"></a>
### Wildcard trong đường dẫn tài nguyên của constructor Application Context (Wildcards in Application Context Constructor Resource Paths)

Các đường dẫn tài nguyên trong giá trị constructor của application context có thể là đường dẫn đơn giản (như đã thấy ở trên), mỗi đường dẫn ánh xạ một-một tới một `Resource` đích, hoặc có thể chứa tiền tố đặc biệt `classpath*:` hay các pattern kiểu Ant bên trong (được so khớp bằng tiện ích `PathMatcher` của Spring). Cả hai cách sau thực chất đều là wildcard.

Một ứng dụng của cơ chế này là khi bạn cần lắp ráp ứng dụng theo kiểu component. Mọi component có thể công bố các mảnh định nghĩa context tới một đường dẫn vị trí đã biết, và khi application context cuối cùng được tạo bằng cùng đường dẫn đó có tiền tố `classpath*:`, mọi mảnh của các component sẽ tự động được thu nhận.

Lưu ý rằng wildcard này đặc thù cho việc dùng đường dẫn tài nguyên trong constructor của application context (hoặc khi bạn dùng trực tiếp phân cấp class tiện ích `PathMatcher`) và được phân giải lúc khởi tạo. Nó không liên quan gì tới chính kiểu `Resource`. Bạn không thể dùng tiền tố `classpath*:` để tạo một `Resource` thực sự, vì một resource chỉ trỏ tới đúng một tài nguyên tại một thời điểm.

<a id="resources-app-ctx-ant-patterns-in-paths"></a>
#### Pattern kiểu Ant (Ant-style Patterns)

Vị trí đường dẫn có thể chứa pattern kiểu Ant, như ví dụ sau:

```
/WEB-INF/*-context.xml
com/mycompany/**/applicationContext.xml
file:C:/some/path/*-context.xml
classpath:com/mycompany/**/applicationContext.xml
```

Khi vị trí đường dẫn chứa một pattern kiểu Ant, resolver áp dụng một quy trình phức tạp hơn để cố phân giải wildcard. Nó tạo một `Resource` cho phần đường dẫn tới đoạn không-wildcard cuối cùng và lấy một URL từ đó. Nếu URL này không phải URL `jar:` hay biến thể đặc thù của container (như `zip:` trong WebLogic, `wsjar` trong WebSphere, v.v.), một `java.io.File` được lấy từ nó và dùng để phân giải wildcard bằng cách duyệt filesystem. Trong trường hợp URL jar, resolver hoặc lấy một `java.net.JarURLConnection` từ nó, hoặc tự phân tích URL jar rồi duyệt nội dung file jar để phân giải wildcard.

<a id="resources-app-ctx-portability"></a>
##### Hệ quả đối với tính khả chuyển (Implications on Portability)

Nếu đường dẫn được chỉ định đã là một URL `file` (hoặc ngầm định vì `ResourceLoader` cơ sở là loại filesystem, hoặc tường minh), wildcard được đảm bảo hoạt động hoàn toàn khả chuyển (portable).

Nếu đường dẫn được chỉ định là một vị trí `classpath`, resolver phải lấy URL của đoạn đường dẫn không-wildcard cuối cùng bằng một lời gọi `Classloader.getResource()`. Vì đây chỉ là một nút của đường dẫn (không phải file ở cuối), loại URL nào được trả về trong trường hợp này thực ra không được định nghĩa (trong javadoc của `ClassLoader`). Trên thực tế, nó luôn là một `java.io.File` đại diện cho thư mục (khi tài nguyên classpath phân giải tới một vị trí filesystem) hoặc một URL jar nào đó (khi tài nguyên classpath phân giải tới một vị trí jar). Dù vậy, thao tác này vẫn có vấn đề về tính khả chuyển.

Nếu lấy được một URL jar cho đoạn không-wildcard cuối cùng, resolver phải có khả năng lấy một `java.net.JarURLConnection` từ nó hoặc tự phân tích URL jar, để có thể duyệt nội dung jar và phân giải wildcard. Cách này hoạt động trong hầu hết môi trường nhưng thất bại ở một số môi trường khác, và chúng tôi đặc biệt khuyến nghị kiểm thử kỹ việc phân giải wildcard cho tài nguyên đến từ jar trong môi trường cụ thể của bạn trước khi dựa vào nó.

<a id="resources-classpath-wildcards"></a>
#### Tiền tố `classpath*:` (The `classpath*:` Prefix)

Khi khởi tạo một application context dựa trên XML, chuỗi vị trí có thể dùng tiền tố đặc biệt `classpath*:`, như ví dụ sau:

**Java**

```java
ApplicationContext ctx =
	new ClassPathXmlApplicationContext("classpath*:conf/appContext.xml");
```

**Kotlin**

```kotlin
val ctx = ClassPathXmlApplicationContext("classpath*:conf/appContext.xml")
```

Tiền tố đặc biệt này chỉ định rằng mọi tài nguyên classpath khớp với tên đã cho phải được lấy về (bên trong, việc này về cơ bản diễn ra thông qua lời gọi `ClassLoader.getResources(…)`) rồi gộp lại để tạo thành định nghĩa application context cuối cùng.

> **Ghi chú (Note)**
>
> Wildcard classpath dựa vào method `getResources()` của `ClassLoader` bên dưới. Vì ngày nay hầu hết application server cung cấp implementation `ClassLoader` riêng, hành vi có thể khác nhau, đặc biệt khi làm việc với file jar. Một phép thử đơn giản để kiểm tra `classpath*` có hoạt động không là dùng `ClassLoader` để nạp một file từ bên trong một jar trên classpath: `getClass().getClassLoader().getResources("<someFileInsideTheJar>")`. Hãy thử với các file có cùng tên nhưng nằm ở hai vị trí khác nhau — ví dụ, các file cùng tên, cùng đường dẫn nhưng ở các jar khác nhau trên classpath. Nếu kết quả trả về không như mong đợi, hãy xem tài liệu của application server để tìm các thiết lập có thể ảnh hưởng tới hành vi của `ClassLoader`.

Bạn cũng có thể kết hợp tiền tố `classpath*:` với một pattern `PathMatcher` trong phần còn lại của đường dẫn vị trí (ví dụ `classpath*:META-INF/*-beans.xml`). Khi đó, chiến lược phân giải khá đơn giản: một lời gọi `ClassLoader.getResources()` được dùng trên đoạn đường dẫn không-wildcard cuối cùng để lấy mọi tài nguyên khớp trong phân cấp class loader, rồi với từng tài nguyên, cùng chiến lược phân giải `PathMatcher` mô tả ở trên được dùng cho phần đường dẫn con có wildcard.

<a id="resources-wildcards-in-path-other-stuff"></a>
#### Các lưu ý khác liên quan tới Wildcard (Other Notes Relating to Wildcards)

Lưu ý rằng `classpath*:`, khi kết hợp với pattern kiểu Ant, chỉ hoạt động tin cậy khi có ít nhất một thư mục gốc trước khi pattern bắt đầu, trừ khi các file đích thực tế nằm trong file system. Điều này có nghĩa là một pattern như `classpath*:*.xml` có thể không lấy được file từ gốc của các file jar mà chỉ từ gốc của các thư mục đã giải nén.

Khả năng lấy các mục classpath của Spring bắt nguồn từ method `ClassLoader.getResources()` của JDK, vốn chỉ trả về các vị trí file system cho chuỗi rỗng (chỉ ra các gốc tiềm năng để tìm kiếm). Spring cũng đánh giá cấu hình runtime của `URLClassLoader` và manifest `java.class.path` trong các file jar, nhưng điều này không đảm bảo dẫn tới hành vi khả chuyển.

> **Ghi chú (Note)**
>
> Việc quét các package classpath đòi hỏi sự hiện diện của các mục thư mục tương ứng trong classpath. Khi build JAR bằng Ant, đừng bật công tắc `files-only` của task JAR. Ngoài ra, các thư mục classpath có thể không được để lộ do chính sách bảo mật ở một số môi trường — ví dụ, ứng dụng standalone trên JDK 1.7.0_45 trở lên (đòi hỏi thiết lập 'Trusted-Library' trong manifest. Xem [stackoverflow.com/questions/19394570/java-jre-7u45-breaks-classloader-getresources](https://stackoverflow.com/questions/19394570/java-jre-7u45-breaks-classloader-getresources)).
>
> Trên module path (Java Module System), việc quét classpath của Spring nhìn chung hoạt động như mong đợi. Ở đây cũng rất nên đặt tài nguyên vào một thư mục riêng, để tránh các vấn đề khả chuyển đã nói khi tìm kiếm ở cấp gốc của file jar.

Pattern kiểu Ant với tài nguyên `classpath:` không đảm bảo tìm được tài nguyên khớp nếu package gốc cần tìm có mặt ở nhiều vị trí classpath. Xét ví dụ sau về một vị trí tài nguyên:

```
com/mycompany/package1/service-context.xml
```

Giờ xét một đường dẫn kiểu Ant mà ai đó có thể dùng để cố tìm file đó:

```
classpath:com/mycompany/**/service-context.xml
```

Tài nguyên như vậy có thể chỉ tồn tại ở một vị trí trong classpath, nhưng khi một đường dẫn như ví dụ trên được dùng để cố phân giải nó, resolver làm việc dựa trên URL (đầu tiên) được trả về bởi `getResource("com/mycompany");`. Nếu nút package cơ sở này tồn tại ở nhiều vị trí `ClassLoader`, tài nguyên mong muốn có thể không tồn tại ở vị trí đầu tiên được tìm thấy. Vì vậy, trong những trường hợp như thế, bạn nên ưu tiên dùng `classpath*:` với cùng pattern kiểu Ant, vốn tìm kiếm ở mọi vị trí classpath chứa package cơ sở `com.mycompany`: `classpath*:com/mycompany/**/service-context.xml`.

<a id="resources-filesystemresource-caveats"></a>
### Lưu ý về `FileSystemResource` (`FileSystemResource` Caveats)

Một `FileSystemResource` không gắn với `FileSystemApplicationContext` (tức là khi `FileSystemApplicationContext` không phải là `ResourceLoader` thực tế) xử lý đường dẫn tuyệt đối và tương đối như bạn mong đợi. Đường dẫn tương đối là tương đối với thư mục làm việc hiện tại, còn đường dẫn tuyệt đối là tương đối với gốc của filesystem.

Tuy nhiên, vì lý do tương thích ngược (lịch sử), điều này thay đổi khi `FileSystemApplicationContext` là `ResourceLoader`. `FileSystemApplicationContext` buộc mọi instance `FileSystemResource` gắn với nó xử lý mọi đường dẫn vị trí là tương đối, dù chúng có bắt đầu bằng dấu gạch chéo hay không. Trên thực tế, điều này có nghĩa là các ví dụ sau là tương đương:

**Java**

```java
ApplicationContext ctx =
	new FileSystemXmlApplicationContext("conf/context.xml");
```

**Kotlin**

```kotlin
val ctx = FileSystemXmlApplicationContext("conf/context.xml")
```

**Java**

```java
ApplicationContext ctx =
	new FileSystemXmlApplicationContext("/conf/context.xml");
```

**Kotlin**

```kotlin
val ctx = FileSystemXmlApplicationContext("/conf/context.xml")
```

Các ví dụ sau cũng tương đương (dù hợp lý hơn nếu chúng khác nhau, vì một trường hợp là tương đối còn trường hợp kia là tuyệt đối):

**Java**

```java
FileSystemXmlApplicationContext ctx = ...;
ctx.getResource("some/resource/path/myTemplate.txt");
```

**Kotlin**

```kotlin
val ctx: FileSystemXmlApplicationContext = ...
ctx.getResource("some/resource/path/myTemplate.txt")
```

**Java**

```java
FileSystemXmlApplicationContext ctx = ...;
ctx.getResource("/some/resource/path/myTemplate.txt");
```

**Kotlin**

```kotlin
val ctx: FileSystemXmlApplicationContext = ...
ctx.getResource("/some/resource/path/myTemplate.txt")
```

Trên thực tế, nếu bạn cần đường dẫn filesystem tuyệt đối thực sự, bạn nên tránh dùng đường dẫn tuyệt đối với `FileSystemResource` hoặc `FileSystemXmlApplicationContext`, và buộc dùng `UrlResource` bằng tiền tố URL `file:`. Các ví dụ sau cho thấy cách làm:

**Java**

```java
// actual context type doesn't matter, the Resource will always be UrlResource
ctx.getResource("file:///some/resource/path/myTemplate.txt");
```

**Kotlin**

```kotlin
// actual context type doesn't matter, the Resource will always be UrlResource
ctx.getResource("file:///some/resource/path/myTemplate.txt")
```

**Java**

```java
// force this FileSystemXmlApplicationContext to load its definition via a UrlResource
ApplicationContext ctx =
	new FileSystemXmlApplicationContext("file:///conf/context.xml");
```

**Kotlin**

```kotlin
// force this FileSystemXmlApplicationContext to load its definition via a UrlResource
val ctx = FileSystemXmlApplicationContext("file:///conf/context.xml")
```
