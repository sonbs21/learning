# Wiring trong Spring: `@Autowired`, `@Resource` và `@Inject`

> Nguồn: [Baeldung – Wiring in Spring: @Autowired, @Resource and @Inject](https://www.baeldung.com/spring-annotations-resource-inject-autowire) (cập nhật lần cuối: 11/05/2024)

## 1. Tổng quan

Trong bài hướng dẫn Spring Framework này, chúng ta sẽ minh họa cách dùng các annotation liên quan đến dependency injection, cụ thể là **`@Resource`**, **`@Inject`** và **`@Autowired`**. Các annotation này cho phép class **phân giải dependency theo cách khai báo (declarative)**:

```java
@Autowired
ArbitraryClass arbObject;
```

thay vì tự khởi tạo trực tiếp (cách mệnh lệnh – imperative):

```java
ArbitraryClass arbObject = new ArbitraryClass();
```

Hai trong ba annotation thuộc **package mở rộng của Java**: `javax.annotation.Resource` và `javax.inject.Inject`. Annotation `@Autowired` thuộc package `org.springframework.beans.factory.annotation`.

> *(Ghi chú người dịch: từ **Spring 6 / Spring Boot 3**, Jakarta EE đổi namespace từ `javax.*` sang `jakarta.*`, nên ta dùng `jakarta.annotation.Resource` và `jakarta.inject.Inject`. Ví dụ trong bài vẫn dùng `javax.*` như bài gốc.)*

Mỗi annotation đều có thể phân giải dependency bằng **field injection** hoặc **setter injection**. Ta sẽ dùng một ví dụ đơn giản nhưng thực tế để minh họa sự khác biệt giữa ba annotation, dựa trên **thứ tự các "đường thực thi" (execution path)** mà mỗi annotation dùng để tìm bean.

Các ví dụ sẽ tập trung vào cách dùng ba annotation trong **integration test**. Dependency mà test cần có thể là một file bất kỳ hoặc một class bất kỳ.

Đọc thêm:
- [Constructor Dependency Injection in Spring](https://www.baeldung.com/constructor-injection-in-spring) – giới thiệu nhanh, thực tế về constructor injection trong Spring. *(Bản dịch: `1 - Basics/4 - Constructor Dependency Injection in Spring.md`)*
- [Intro to Inversion of Control and Dependency Injection with Spring](https://www.baeldung.com/inversion-control-and-dependency-injection-in-spring) – giới thiệu nhanh về IoC và DI. *(Bản dịch: `1 - Basics/1 - Intro to Inversion of Control and Dependency Injection with Spring.md`)*
- [Using @Autowired in Abstract Classes](https://www.baeldung.com/spring-autowired-abstract-class) – sự khác nhau khi dùng `@Autowired` trên abstract class so với class cụ thể.

## 2. Annotation `@Resource`

Annotation `@Resource` thuộc bộ annotation **JSR-250**, và được đóng gói cùng **Jakarta EE**. Annotation này có các đường thực thi sau, **theo thứ tự ưu tiên**:

1. **Khớp theo tên** (Match by Name)
2. **Khớp theo kiểu** (Match by Type)
3. **Khớp theo Qualifier** (Match by Qualifier)

Các đường thực thi này áp dụng cho cả setter injection và field injection.

### 2.1. Field Injection

Ta phân giải dependency bằng field injection bằng cách gắn annotation `@Resource` lên một biến instance.

#### 2.1.1. Khớp theo tên

Ta dùng integration test sau để minh họa field injection khớp theo tên:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(
  loader=AnnotationConfigContextLoader.class,
  classes=ApplicationContextTestResourceNameType.class)
public class FieldResourceInjectionIntegrationTest {

    @Resource(name="namedFile")
    private File defaultFile;

    @Test
    public void givenResourceAnnotation_WhenOnField_ThenDependencyValid(){
        assertNotNull(defaultFile);
        assertEquals("namedFile.txt", defaultFile.getName());
    }
}
```

Hãy đi qua đoạn code. Trong integration test `FieldResourceInjectionTest`, ở dòng 7, ta phân giải dependency **theo tên** bằng cách truyền tên bean làm giá trị thuộc tính cho annotation `@Resource`:

```java
@Resource(name="namedFile")
private File defaultFile;
```

Cấu hình này sẽ phân giải dependency theo đường thực thi **khớp theo tên**. Ta phải định nghĩa bean `namedFile` trong application context `ApplicationContextTestResourceNameType`.

Lưu ý rằng **bean id và giá trị thuộc tính tham chiếu tương ứng phải khớp nhau**:

```java
@Configuration
public class ApplicationContextTestResourceNameType {

    @Bean(name="namedFile")
    public File namedFile() {
        File namedFile = new File("namedFile.txt");
        return namedFile;
    }
}
```

Nếu không định nghĩa bean trong application context, sẽ có `org.springframework.beans.factory.NoSuchBeanDefinitionException` bị ném ra. Ta có thể kiểm chứng điều này bằng cách đổi giá trị thuộc tính truyền vào `@Bean` trong `ApplicationContextTestResourceNameType`, hoặc đổi giá trị thuộc tính truyền vào `@Resource` trong integration test `FieldResourceInjectionTest`.

#### 2.1.2. Khớp theo kiểu

Để minh họa đường thực thi khớp theo kiểu, ta chỉ cần **bỏ giá trị thuộc tính** ở dòng 7 của integration test `FieldResourceInjectionTest`:

```java
@Resource
private File defaultFile;
```

Rồi chạy lại test.

Test vẫn pass, vì nếu `@Resource` không nhận tên bean làm giá trị thuộc tính, Spring sẽ chuyển sang mức ưu tiên tiếp theo – **khớp theo kiểu** – để cố phân giải dependency.

#### 2.1.3. Khớp theo Qualifier

Để minh họa đường thực thi khớp theo qualifier, kịch bản test được sửa sao cho có **hai bean** được định nghĩa trong application context `ApplicationContextTestResourceQualifier`:

```java
@Configuration
public class ApplicationContextTestResourceQualifier {

    @Bean(name="defaultFile")
    public File defaultFile() {
        File defaultFile = new File("defaultFile.txt");
        return defaultFile;
    }

    @Bean(name="namedFile")
    public File namedFile() {
        File namedFile = new File("namedFile.txt");
        return namedFile;
    }
}
```

Ta dùng integration test `QualifierResourceInjectionTest` để minh họa phân giải dependency theo qualifier. Trong kịch bản này, **mỗi biến tham chiếu cần được inject một bean cụ thể**:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(
  loader=AnnotationConfigContextLoader.class,
  classes=ApplicationContextTestResourceQualifier.class)
public class QualifierResourceInjectionIntegrationTest {

    @Resource
    private File dependency1;
	
    @Resource
    private File dependency2;

    @Test
    public void givenResourceAnnotation_WhenField_ThenDependency1Valid(){
        assertNotNull(dependency1);
        assertEquals("defaultFile.txt", dependency1.getName());
    }

    @Test
    public void givenResourceQualifier_WhenField_ThenDependency2Valid(){
        assertNotNull(dependency2);
        assertEquals("namedFile.txt", dependency2.getName());
    }
}
```

Khi chạy integration test, sẽ có **`org.springframework.beans.factory.NoUniqueBeanDefinitionException`** bị ném ra. Nguyên nhân là application context tìm thấy **hai định nghĩa bean kiểu `File`**, và không biết nên dùng bean nào để phân giải dependency.

Để giải quyết, ta xem dòng 7 đến dòng 10 của integration test `QualifierResourceInjectionTest`:

```java
@Resource
private File dependency1;

@Resource
private File dependency2;
```

Ta cần thêm các dòng code sau:

```java
@Qualifier("defaultFile")

@Qualifier("namedFile")
```

Để khối code trở thành:

```java
@Resource
@Qualifier("defaultFile")
private File dependency1;

@Resource
@Qualifier("namedFile")
private File dependency2;
```

Chạy lại integration test, nó sẽ pass. Test này cho thấy rằng ngay cả khi định nghĩa nhiều bean trong application context, ta vẫn có thể dùng annotation **`@Qualifier`** để loại bỏ sự nhập nhằng, cho phép inject các dependency cụ thể vào class.

### 2.2. Setter Injection

Các đường thực thi khi inject dependency vào field **cũng áp dụng cho setter injection**.

#### 2.2.1. Khớp theo tên

Khác biệt duy nhất là integration test `MethodResourceInjectionTest` có một setter method:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(
  loader=AnnotationConfigContextLoader.class,
  classes=ApplicationContextTestResourceNameType.class)
public class MethodResourceInjectionIntegrationTest {

    private File defaultFile;

    @Resource(name="namedFile")
    protected void setDefaultFile(File defaultFile) {
        this.defaultFile = defaultFile;
    }

    @Test
    public void givenResourceAnnotation_WhenSetter_ThenDependencyValid(){
        assertNotNull(defaultFile);
        assertEquals("namedFile.txt", defaultFile.getName());
    }
}
```

Ta phân giải dependency bằng setter injection bằng cách **gắn annotation lên setter method tương ứng** của biến tham chiếu. Sau đó truyền tên của bean dependency làm giá trị thuộc tính cho `@Resource`:

```java
private File defaultFile;

@Resource(name="namedFile")
protected void setDefaultFile(File defaultFile) {
    this.defaultFile = defaultFile;
}
```

Ta dùng lại bean dependency `namedFile` trong ví dụ này. Tên bean và giá trị thuộc tính tương ứng phải khớp nhau.

Chạy integration test, nó sẽ pass.

Để xác nhận rằng đường thực thi khớp theo tên đã phân giải dependency, ta đổi giá trị thuộc tính truyền cho `@Resource` thành một giá trị tùy ý rồi chạy lại test. Lần này test sẽ thất bại với **`NoSuchBeanDefinitionException`**.

#### 2.2.2. Khớp theo kiểu

Để minh họa setter injection khớp theo kiểu, ta dùng integration test `MethodByTypeResourceTest`:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(
  loader=AnnotationConfigContextLoader.class,
  classes=ApplicationContextTestResourceNameType.class)
public class MethodByTypeResourceIntegrationTest {

    private File defaultFile;

    @Resource
    protected void setDefaultFile(File defaultFile) {
        this.defaultFile = defaultFile;
    }

    @Test
    public void givenResourceAnnotation_WhenSetter_ThenValidDependency(){
        assertNotNull(defaultFile);
        assertEquals("namedFile.txt", defaultFile.getName());
    }
}
```

Chạy test này, nó sẽ pass.

Để xác nhận rằng đường thực thi khớp theo kiểu đã phân giải dependency `File`, ta đổi kiểu của biến `defaultFile` sang một kiểu khác, ví dụ `String`. Sau đó chạy lại integration test `MethodByTypeResourceTest`, lần này sẽ có `NoSuchBeanDefinitionException` bị ném ra.

Exception này xác nhận rằng **khớp theo kiểu** đã thực sự được dùng để phân giải dependency `File`. `NoSuchBeanDefinitionException` cho thấy **tên biến tham chiếu không cần khớp với tên bean**. Thay vào đó, việc phân giải phụ thuộc vào việc **kiểu của bean khớp với kiểu của biến tham chiếu**.

#### 2.2.3. Khớp theo Qualifier

Ta dùng integration test `MethodByQualifierResourceTest` để minh họa đường thực thi khớp theo qualifier:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(
  loader=AnnotationConfigContextLoader.class,
  classes=ApplicationContextTestResourceQualifier.class)
public class MethodByQualifierResourceIntegrationTest {

    private File arbDependency;
    private File anotherArbDependency;

    @Test
    public void givenResourceQualifier_WhenSetter_ThenValidDependencies(){
        assertNotNull(arbDependency);
        assertEquals("namedFile.txt", arbDependency.getName());
        assertNotNull(anotherArbDependency);
        assertEquals("defaultFile.txt", anotherArbDependency.getName());
    }

    @Resource
    @Qualifier("namedFile")
    public void setArbDependency(File arbDependency) {
        this.arbDependency = arbDependency;
    }

    @Resource
    @Qualifier("defaultFile")
    public void setAnotherArbDependency(File anotherArbDependency) {
        this.anotherArbDependency = anotherArbDependency;
    }
}
```

Test này cho thấy rằng ngay cả khi định nghĩa nhiều implementation bean của cùng một kiểu trong application context, ta vẫn có thể dùng `@Qualifier` **cùng với** `@Resource` để phân giải dependency.

Tương tự field injection, nếu định nghĩa nhiều bean trong application context, ta **phải dùng `@Qualifier`** để chỉ định bean nào được dùng, nếu không sẽ có `NoUniqueBeanDefinitionException` bị ném ra.

## 3. Annotation `@Inject`

Annotation `@Inject` thuộc bộ annotation **JSR-330**. Annotation này có các đường thực thi sau, **theo thứ tự ưu tiên**:

1. **Khớp theo kiểu** (Match by Type)
2. **Khớp theo Qualifier** (Match by Qualifier)
3. **Khớp theo tên** (Match by Name)

Các đường thực thi này áp dụng cho cả setter injection và field injection. Để dùng được `@Inject`, ta phải khai báo thư viện `javax.inject` làm dependency trong Gradle hoặc Maven.

Với Gradle:

```groovy
testCompile group: 'javax.inject', name: 'javax.inject', version: '1'
```

Với Maven:

```xml
<dependency>
    <groupId>javax.inject</groupId>
    <artifactId>javax.inject</artifactId>
    <version>1</version>
</dependency>
```

> *(Ghi chú người dịch: `testCompile` đã bị loại bỏ trong Gradle 7+, nay dùng `testImplementation`. Với Spring 6 / Spring Boot 3, dùng artifact `jakarta.inject:jakarta.inject-api` thay cho `javax.inject:javax.inject`.)*

### 3.1. Field Injection

#### 3.1.1. Khớp theo kiểu

Ta sửa ví dụ integration test để dùng một loại dependency khác, đó là class `ArbitraryDependency`. Class này **chỉ đóng vai trò một dependency đơn giản** và không có ý nghĩa gì thêm:

```java
@Component
public class ArbitraryDependency {

    private final String label = "Arbitrary Dependency";

    public String toString() {
        return label;
    }
}
```

Đây là integration test `FieldInjectTest`:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(
  loader=AnnotationConfigContextLoader.class,
  classes=ApplicationContextTestInjectType.class)
public class FieldInjectIntegrationTest {

    @Inject
    private ArbitraryDependency fieldInjectDependency;

    @Test
    public void givenInjectAnnotation_WhenOnField_ThenValidDependency(){
        assertNotNull(fieldInjectDependency);
        assertEquals("Arbitrary Dependency",
          fieldInjectDependency.toString());
    }
}
```

**Khác với `@Resource`** (phân giải theo tên trước), hành vi mặc định của **`@Inject` là phân giải dependency theo kiểu**.

Điều này có nghĩa là ngay cả khi tên biến tham chiếu khác tên bean, dependency vẫn được phân giải, miễn là bean được định nghĩa trong application context. Hãy để ý tên biến tham chiếu trong test sau:

```java
@Inject
private ArbitraryDependency fieldInjectDependency;
```

khác với tên bean được cấu hình trong application context:

```java
@Bean
public ArbitraryDependency injectDependency() {
    ArbitraryDependency injectDependency = new ArbitraryDependency();
    return injectDependency;
}
```

Khi chạy test, ta vẫn phân giải được dependency.

#### 3.1.2. Khớp theo Qualifier

Nếu có **nhiều implementation** của một kiểu class nào đó, và một class cụ thể cần một bean cụ thể thì sao? Hãy sửa ví dụ integration test để nó cần thêm một dependency khác.

Trong ví dụ này, ta tạo class con của `ArbitraryDependency` (đã dùng trong ví dụ khớp theo kiểu) để tạo class `AnotherArbitraryDependency`:

```java
public class AnotherArbitraryDependency extends ArbitraryDependency {

    private final String label = "Another Arbitrary Dependency";

    public String toString() {
        return label;
    }
}
```

Mục tiêu của mỗi test case là đảm bảo **mỗi dependency được inject đúng vào từng biến tham chiếu**:

```java
@Inject
private ArbitraryDependency defaultDependency;

@Inject
private ArbitraryDependency namedDependency;
```

Ta dùng integration test `FieldQualifierInjectTest` để minh họa khớp theo qualifier:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(
  loader=AnnotationConfigContextLoader.class,
  classes=ApplicationContextTestInjectQualifier.class)
public class FieldQualifierInjectIntegrationTest {

    @Inject
    private ArbitraryDependency defaultDependency;

    @Inject
    private ArbitraryDependency namedDependency;

    @Test
    public void givenInjectQualifier_WhenOnField_ThenDefaultFileValid(){
        assertNotNull(defaultDependency);
        assertEquals("Arbitrary Dependency",
          defaultDependency.toString());
    }

    @Test
    public void givenInjectQualifier_WhenOnField_ThenNamedFileValid(){
        assertNotNull(defaultDependency);
        assertEquals("Another Arbitrary Dependency",
          namedDependency.toString());
    }
}
```

Nếu application context có nhiều implementation của một class, và integration test `FieldQualifierInjectTest` cố inject dependency theo cách dưới đây, sẽ có `NoUniqueBeanDefinitionException` bị ném ra:

```java
@Inject 
private ArbitraryDependency defaultDependency;

@Inject 
private ArbitraryDependency namedDependency;
```

Việc ném exception này là cách Spring báo rằng **có nhiều implementation của một class và nó không biết nên dùng cái nào**. Để làm rõ, ta xem dòng 7 và 10 của integration test `FieldQualifierInjectTest`:

```java
@Inject
private ArbitraryDependency defaultDependency;

@Inject
private ArbitraryDependency namedDependency;
```

Ta có thể truyền tên bean cần dùng cho annotation `@Qualifier`, dùng cùng với `@Inject`. Khối code giờ sẽ như sau:

```java
@Inject
@Qualifier("defaultFile")
private ArbitraryDependency defaultDependency;

@Inject
@Qualifier("namedFile")
private ArbitraryDependency namedDependency;
```

Annotation `@Qualifier` **yêu cầu khớp chính xác** khi nhận tên bean. Ta phải đảm bảo tên bean được truyền đúng cho Qualifier, nếu không sẽ có `NoUniqueBeanDefinitionException` bị ném ra. Chạy lại test, nó sẽ pass.

> *(Ghi chú người dịch: nếu truyền **sai tên** cho `@Qualifier` thì thường không có bean nào khớp, nên exception gặp phải sẽ là `NoSuchBeanDefinitionException` chứ không phải `NoUniqueBeanDefinitionException` như bài gốc viết.)*

#### 3.1.3. Khớp theo tên

Integration test `FieldByNameInjectTest` dùng để minh họa khớp theo tên tương tự đường thực thi khớp theo kiểu. Khác biệt duy nhất là giờ ta cần **một bean cụ thể**, thay vì một kiểu cụ thể. Trong ví dụ này, ta lại tạo class con của `ArbitraryDependency` để có class `YetAnotherArbitraryDependency`:

```java
public class YetAnotherArbitraryDependency extends ArbitraryDependency {

    private final String label = "Yet Another Arbitrary Dependency";

    public String toString() {
        return label;
    }
}
```

Để minh họa đường thực thi khớp theo tên, ta dùng integration test sau:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(
  loader=AnnotationConfigContextLoader.class,
  classes=ApplicationContextTestInjectName.class)
public class FieldByNameInjectIntegrationTest {

    @Inject
    @Named("yetAnotherFieldInjectDependency")
    private ArbitraryDependency yetAnotherFieldInjectDependency;

    @Test
    public void givenInjectQualifier_WhenSetOnField_ThenDependencyValid(){
        assertNotNull(yetAnotherFieldInjectDependency);
        assertEquals("Yet Another Arbitrary Dependency",
          yetAnotherFieldInjectDependency.toString());
    }
}
```

Application context như sau:

```java
@Configuration
public class ApplicationContextTestInjectName {

    @Bean
    public ArbitraryDependency yetAnotherFieldInjectDependency() {
        ArbitraryDependency yetAnotherFieldInjectDependency =
          new YetAnotherArbitraryDependency();
        return yetAnotherFieldInjectDependency;
    }
}
```

Chạy integration test, nó sẽ pass.

Để xác nhận rằng dependency được inject qua đường thực thi khớp theo tên, ta đổi giá trị `yetAnotherFieldInjectDependency` truyền vào annotation **`@Named`** thành một tên tùy ý. Chạy lại test, sẽ có `NoSuchBeanDefinitionException` bị ném ra.

### 3.2. Setter Injection

Setter injection với `@Inject` tương tự cách làm với setter injection của `@Resource`. Thay vì gắn annotation lên biến tham chiếu, ta gắn nó lên **setter method tương ứng**. Các đường thực thi của field injection **cũng áp dụng cho setter injection**.

## 4. Annotation `@Autowired`

Hành vi của `@Autowired` **tương tự `@Inject`**. Khác biệt duy nhất là **`@Autowired` là một phần của Spring Framework**. Annotation này có cùng các đường thực thi như `@Inject`, theo thứ tự ưu tiên:

1. **Khớp theo kiểu** (Match by Type)
2. **Khớp theo Qualifier** (Match by Qualifier)
3. **Khớp theo tên** (Match by Name)

Các đường thực thi này áp dụng cho cả setter injection và field injection.

### 4.1. Field Injection

#### 4.1.1. Khớp theo kiểu

Ví dụ integration test dùng để minh họa đường thực thi khớp theo kiểu của `@Autowired` sẽ tương tự test minh họa khớp theo kiểu của `@Inject`. Ta dùng integration test `FieldAutowiredTest` sau để minh họa khớp theo kiểu bằng `@Autowired`:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(
  loader=AnnotationConfigContextLoader.class,
  classes=ApplicationContextTestAutowiredType.class)
public class FieldAutowiredIntegrationTest {

    @Autowired
    private ArbitraryDependency fieldDependency;

    @Test
    public void givenAutowired_WhenSetOnField_ThenDependencyResolved() {
        assertNotNull(fieldDependency);
        assertEquals("Arbitrary Dependency", fieldDependency.toString());
    }
}
```

Application context cho integration test này:

```java
@Configuration
public class ApplicationContextTestAutowiredType {

    @Bean
    public ArbitraryDependency autowiredFieldDependency() {
        ArbitraryDependency autowiredFieldDependency =
          new ArbitraryDependency();
        return autowiredFieldDependency;
    }
}
```

Ta dùng integration test này để chứng minh rằng **khớp theo kiểu được ưu tiên cao nhất** so với các đường thực thi khác. Hãy để ý tên biến tham chiếu ở dòng 8 của integration test `FieldAutowiredTest`:

```java
@Autowired
private ArbitraryDependency fieldDependency;
```

Tên này khác với tên bean trong application context:

```java
@Bean
public ArbitraryDependency autowiredFieldDependency() {
    ArbitraryDependency autowiredFieldDependency =
      new ArbitraryDependency();
    return autowiredFieldDependency;
}
```

Chạy test, nó sẽ pass.

Để xác nhận rằng dependency thực sự được phân giải qua đường thực thi khớp theo kiểu, ta đổi kiểu của biến tham chiếu `fieldDependency` rồi chạy lại integration test. Lần này, integration test `FieldAutowiredTest` sẽ thất bại, với `NoSuchBeanDefinitionException` bị ném ra. Điều này xác nhận ta đã dùng khớp theo kiểu để phân giải dependency.

#### 4.1.2. Khớp theo Qualifier

Nếu ta gặp tình huống đã định nghĩa **nhiều implementation bean** trong application context thì sao:

```java
@Configuration
public class ApplicationContextTestAutowiredQualifier {

    @Bean
    public ArbitraryDependency autowiredFieldDependency() {
        ArbitraryDependency autowiredFieldDependency =
          new ArbitraryDependency();
        return autowiredFieldDependency;
    }

    @Bean
    public ArbitraryDependency anotherAutowiredFieldDependency() {
        ArbitraryDependency anotherAutowiredFieldDependency =
          new AnotherArbitraryDependency();
        return anotherAutowiredFieldDependency;
    }
}
```

Nếu chạy integration test `FieldQualifierAutowiredTest` sau, sẽ có `NoUniqueBeanDefinitionException` bị ném ra:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(
  loader=AnnotationConfigContextLoader.class,
  classes=ApplicationContextTestAutowiredQualifier.class)
public class FieldQualifierAutowiredIntegrationTest {

    @Autowired
    private ArbitraryDependency fieldDependency1;

    @Autowired
    private ArbitraryDependency fieldDependency2;

    @Test
    public void givenAutowiredQualifier_WhenOnField_ThenDep1Valid(){
        assertNotNull(fieldDependency1);
        assertEquals("Arbitrary Dependency", fieldDependency1.toString());
    }

    @Test
    public void givenAutowiredQualifier_WhenOnField_ThenDep2Valid(){
        assertNotNull(fieldDependency2);
        assertEquals("Another Arbitrary Dependency",
          fieldDependency2.toString());
    }
}
```

Exception này là do sự nhập nhằng gây ra bởi hai bean được định nghĩa trong application context. Spring không biết bean dependency nào nên được autowire vào biến tham chiếu nào. Ta giải quyết bằng cách thêm annotation `@Qualifier` vào dòng 7 và 10 của integration test `FieldQualifierAutowiredTest`:

```java
@Autowired
private FieldDependency fieldDependency1;

@Autowired
private FieldDependency fieldDependency2;
```

để khối code trở thành:

```java
@Autowired
@Qualifier("autowiredFieldDependency")
private FieldDependency fieldDependency1;

@Autowired
@Qualifier("anotherAutowiredFieldDependency")
private FieldDependency fieldDependency2;
```

> *(Ghi chú người dịch: hai đoạn code ngay trên trong bài gốc dùng kiểu `FieldDependency`, nhưng test và application context ở trên dùng `ArbitraryDependency`. Khi tự chạy thử, hãy dùng `ArbitraryDependency`.)*

Chạy lại test, nó sẽ pass.

#### 4.1.3. Khớp theo tên

Ta dùng cùng kịch bản integration test để minh họa đường thực thi khớp theo tên khi dùng `@Autowired` để inject dependency vào field. Khi autowire dependency theo tên, **phải dùng annotation `@ComponentScan`** với application context `ApplicationContextTestAutowiredName`:

```java
@Configuration
@ComponentScan(basePackages={"com.baeldung.dependency"})
public class ApplicationContextTestAutowiredName {
}
```

Ta dùng `@ComponentScan` để quét các package tìm những class Java được gắn `@Component`. Ví dụ, trong application context này, package `com.baeldung.dependency` sẽ được quét để tìm các class gắn `@Component`. Trong kịch bản này, Spring phải phát hiện được class `ArbitraryDependency`, vốn có annotation `@Component`:

```java
@Component(value="autowiredFieldDependency")
public class ArbitraryDependency {

    private final String label = "Arbitrary Dependency";

    public String toString() {
        return label;
    }
}
```

Giá trị thuộc tính `autowiredFieldDependency` truyền vào `@Component` cho Spring biết rằng class `ArbitraryDependency` là một component **có tên `autowiredFieldDependency`**. Để `@Autowired` phân giải dependency theo tên, **tên component phải trùng với tên field** được định nghĩa trong integration test `FieldAutowiredNameTest`; hãy xem dòng 8:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(
  loader=AnnotationConfigContextLoader.class,
  classes=ApplicationContextTestAutowiredName.class)
public class FieldAutowiredNameIntegrationTest {

    @Autowired
    private ArbitraryDependency autowiredFieldDependency;

    @Test
    public void givenAutowired_WhenSetOnField_ThenDependencyResolved(){
        assertNotNull(autowiredFieldDependency);
        assertEquals("Arbitrary Dependency",
          autowiredFieldDependency.toString());
	}
}
```

Chạy integration test `FieldAutowiredNameTest`, nó sẽ pass.

Nhưng làm sao biết `@Autowired` thực sự đã đi theo đường thực thi khớp theo tên? Ta đổi tên biến tham chiếu `autowiredFieldDependency` thành một tên tùy ý rồi chạy lại test.

Lần này, test sẽ thất bại và có `NoUniqueBeanDefinitionException` bị ném ra. Một cách kiểm tra tương tự là đổi giá trị thuộc tính `autowiredFieldDependency` của `@Component` thành một giá trị tùy ý rồi chạy lại test. Cũng sẽ có `NoUniqueBeanDefinitionException` bị ném ra.

Exception này chứng minh rằng nếu dùng **sai tên bean**, sẽ không tìm được bean hợp lệ nào. Đó là cách ta biết đường thực thi khớp theo tên đã được dùng.

### 4.2. Setter Injection

Setter injection với `@Autowired` tương tự cách làm đã minh họa với setter injection của `@Resource`. Thay vì gắn annotation lên biến tham chiếu, ta gắn nó lên **setter tương ứng**. Các đường thực thi của field injection **cũng áp dụng cho setter injection**.

> *(Ghi chú người dịch: bài gốc ở đây viết nhầm "thay vì gắn `@Inject` lên biến tham chiếu" – đúng ra là `@Autowired`.)*

## 5. Áp dụng các annotation này

Điều này đặt ra câu hỏi: **nên dùng annotation nào, trong hoàn cảnh nào?** Câu trả lời phụ thuộc vào kịch bản thiết kế mà ứng dụng gặp phải, và cách developer muốn tận dụng **đa hình (polymorphism)** dựa trên đường thực thi mặc định của mỗi annotation.

### 5.1. Dùng singleton trên toàn ứng dụng thông qua đa hình

Nếu thiết kế là: hành vi của ứng dụng dựa trên các implementation của một interface hoặc abstract class, và các hành vi này được dùng **xuyên suốt toàn ứng dụng**, thì ta có thể dùng **`@Inject` hoặc `@Autowired`**.

Lợi ích của cách này là khi nâng cấp ứng dụng, hoặc vá lỗi, các class có thể được **thay thế với ảnh hưởng tiêu cực tối thiểu** đến hành vi tổng thể của ứng dụng. Trong kịch bản này, đường thực thi mặc định chính là **khớp theo kiểu**.

### 5.2. Cấu hình hành vi chi tiết thông qua đa hình

Nếu thiết kế là: ứng dụng có hành vi phức tạp, mỗi hành vi dựa trên các interface/abstract class khác nhau, và cách dùng mỗi implementation **khác nhau ở từng nơi** trong ứng dụng, thì ta có thể dùng **`@Resource`**. Trong kịch bản này, đường thực thi mặc định chính là **khớp theo tên**.

### 5.3. Dependency injection chỉ do nền tảng Jakarta EE xử lý

Nếu có yêu cầu thiết kế bắt buộc mọi dependency phải được inject bởi **nền tảng Jakarta EE** thay vì Spring, thì lựa chọn nằm giữa **`@Resource` và `@Inject`**. Ta nên chọn giữa hai annotation này dựa trên **đường thực thi mặc định** cần dùng.

### 5.4. Dependency injection chỉ do Spring Framework xử lý

Nếu yêu cầu là mọi dependency phải do **Spring Framework** xử lý, lựa chọn duy nhất là **`@Autowired`**.

### 5.5. Tóm tắt

Bảng dưới đây tóm tắt nội dung thảo luận.

| Kịch bản | `@Resource` | `@Inject` | `@Autowired` |
|---|:---:|:---:|:---:|
| Dùng singleton trên toàn ứng dụng thông qua đa hình | ✗ | ✔ | ✔ |
| Cấu hình hành vi chi tiết thông qua đa hình | ✔ | ✗ | ✗ |
| Dependency injection chỉ do nền tảng Jakarta EE xử lý | ✔ | ✔ | ✗ |
| Dependency injection chỉ do Spring Framework xử lý | ✗ | ✗ | ✔ |

## 6. Kết luận

Trong bài này, chúng ta muốn mang đến cái nhìn sâu hơn về hành vi của từng annotation. Hiểu cách mỗi annotation hoạt động sẽ góp phần giúp **thiết kế và bảo trì ứng dụng tốt hơn**.

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
