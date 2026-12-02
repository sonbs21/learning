# Spring – Inject Collection

> Nguồn: [Baeldung – Spring – Injecting Collections](https://www.baeldung.com/spring-injecting-collections) (cập nhật lần cuối: 07/03/2025)

## 1. Giới thiệu

Trong bài hướng dẫn này, chúng ta sẽ xem cách **inject các collection của Java** bằng Spring Framework.

Nói đơn giản, ta sẽ minh họa với các interface collection **`List`**, **`Map`** và **`Set`**.

## 2. `List` với `@Autowired`

Hãy tạo một bean ví dụ:

```java
public class CollectionsBean {

    @Autowired
    private List<String> nameList;

    public void printNameList() {
        System.out.println(nameList);
    }
}
```

Ở đây, ta khai báo property `nameList` để chứa một `List` các giá trị `String`.

Trong ví dụ này, ta dùng **field injection** cho `nameList`. Vì vậy, ta gắn annotation `@Autowired`.

Để tìm hiểu thêm về dependency injection hoặc các cách hiện thực nó, hãy xem [hướng dẫn này](https://www.baeldung.com/inversion-control-and-dependency-injection-in-spring). *(Bản dịch: `1 - Basics/1 - Intro to Inversion of Control and Dependency Injection with Spring.md`)*

Sau đó, ta đăng ký `CollectionsBean` trong class cấu hình:

```java
@Configuration
public class CollectionConfig {

    @Bean
    public CollectionsBean getCollectionsBean() {
        return new CollectionsBean();
    }

    @Bean
    public List<String> nameList() {
        return Arrays.asList("John", "Adam", "Harry");
    }
}
```

Ngoài việc đăng ký `CollectionsBean`, ta còn inject một list mới bằng cách **khởi tạo tường minh và trả về nó trong một `@Bean` riêng**.

Giờ ta kiểm tra kết quả:

```java
ApplicationContext context = new AnnotationConfigApplicationContext(CollectionConfig.class);
CollectionsBean collectionsBean = context.getBean(
  CollectionsBean.class);
collectionsBean.printNameList();
```

Output của method `printNameList()`:

```text
[John, Adam, Harry]
```

## 3. `Set` với Constructor Injection

Để làm ví dụ tương tự với collection `Set`, hãy sửa class `CollectionsBean`:

```java
public class CollectionsBean {

    private Set<String> nameSet;

    public CollectionsBean(Set<String> strings) {
        this.nameSet = strings;
    }

    public void printNameSet() {
        System.out.println(nameSet);
    }
}
```

Lần này ta muốn dùng **constructor injection** để khởi tạo property `nameSet`. Điều này cũng đòi hỏi thay đổi trong class cấu hình:

```java
@Bean
public CollectionsBean getCollectionsBean() {
    return new CollectionsBean(new HashSet<>(Arrays.asList("John", "Adam", "Harry")));
}
```

## 4. `Map` với Setter Injection

Theo cùng logic, hãy thêm field `nameMap` để minh họa việc inject map:

```java
public class CollectionsBean {

    private Map<Integer, String> nameMap;

    @Autowired
    public void setNameMap(Map<Integer, String> nameMap) {
        this.nameMap = nameMap;
    }

    public void printNameMap() {
        System.out.println(nameMap);
    }
}
```

Lần này ta có một setter method để dùng **setter injection**. Ta cũng cần thêm code khởi tạo `Map` trong class cấu hình:

```java
@Bean
public Map<Integer, String> nameMap(){
    Map<Integer, String>  nameMap = new HashMap<>();
    nameMap.put(1, "John");
    nameMap.put(2, "Adam");
    nameMap.put(3, "Harry");
    return nameMap;
}
```

Kết quả sau khi gọi method `printNameMap()`:

```text
{1=John, 2=Adam, 3=Harry}
```

## 5. Inject tham chiếu Bean

Hãy xem ví dụ inject **các tham chiếu bean làm phần tử của collection**.

Đầu tiên, tạo bean:

```java
public class BaeldungBean {

    private String name;

    // constructor
}
```

Và thêm một `List` các `BaeldungBean` làm property của class `CollectionsBean`:

```java
public class CollectionsBean {

    @Autowired(required = false)
    private List<BaeldungBean> beanList;

    public void printBeanList() {
        System.out.println(beanList);
    }
}
```

Tiếp theo, ta thêm các factory method cấu hình Java cho từng phần tử `BaeldungBean`:

```java
@Configuration
public class CollectionConfig {

    @Bean
    public BaeldungBean getElement() {
        return new BaeldungBean("John");
    }

    @Bean
    public BaeldungBean getAnotherElement() {
        return new BaeldungBean("Adam");
    }

    @Bean
    public BaeldungBean getOneMoreElement() {
        return new BaeldungBean("Harry");
    }

    // other factory methods
}
```

**Spring container inject từng bean riêng lẻ kiểu `BaeldungBean` vào chung một collection.**

Để kiểm tra, ta gọi method `collectionsBean.printBeanList()`. Output hiển thị tên các bean dưới dạng phần tử của list:

```text
[John, Harry, Adam]
```

> *(Ghi chú người dịch: output hiển thị được tên như trên là vì `BaeldungBean` có override `toString()` trả về `name` – phần này được lược trong đoạn code của bài. Thứ tự các phần tử khi **không dùng `@Order`** không nên được coi là cố định.)*

Giờ hãy xét tình huống **không có `BaeldungBean` nào**. Nếu không có `BaeldungBean` nào được đăng ký trong application context, Spring sẽ ném exception vì thiếu dependency bắt buộc.

Ta có thể dùng **`@Autowired(required = false)`** để đánh dấu dependency là **tùy chọn**. Thay vì ném exception, `beanList` sẽ không được khởi tạo và giá trị của nó vẫn là **`null`**.

Nếu cần **list rỗng thay vì `null`**, ta có thể khởi tạo `beanList` bằng một `ArrayList` mới:

```java
@Autowired(required = false)
private List<BaeldungBean> beanList = new ArrayList<>();
```

### 5.1. Dùng `@Order` để sắp xếp Bean

Ta có thể **chỉ định thứ tự các bean** khi inject vào collection.

Để làm vậy, ta dùng annotation **`@Order`** và chỉ định chỉ số:

```java
@Configuration
public class CollectionConfig {

    @Bean
    @Order(2)
    public BaeldungBean getElement() {
        return new BaeldungBean("John");
    }

    @Bean
    @Order(3)
    public BaeldungBean getAnotherElement() {
        return new BaeldungBean("Adam");
    }

    @Bean
    @Order(1)
    public BaeldungBean getOneMoreElement() {
        return new BaeldungBean("Harry");
    }
}
```

Spring container sẽ inject bean có tên "Harry" **trước tiên**, vì nó có **giá trị order nhỏ nhất**.

Sau đó inject "John", và cuối cùng là bean "Adam":

```text
[Harry, John, Adam]
```

Tìm hiểu thêm về `@Order` trong [hướng dẫn này](https://www.baeldung.com/spring-order). *(Bản dịch: `2 - Annotations/7 - @Order in Spring.md`)*

### 5.2. Dùng `@Qualifier` để chọn Bean

Ta có thể dùng **`@Qualifier`** để **chọn những bean sẽ được inject** vào collection cụ thể khớp với tên `@Qualifier`.

Đây là cách dùng tại điểm inject:

```java
@Autowired
@Qualifier("CollectionsBean")
private List<BaeldungBean> beanList;
```

Sau đó, ta gắn cùng `@Qualifier` đó lên những bean muốn inject vào `List`:

```java
@Configuration
public class CollectionConfig {

    @Bean
    @Qualifier("CollectionsBean")
    public BaeldungBean getElement() {
        return new BaeldungBean("John");
    }

    @Bean
    public BaeldungBean getAnotherElement() {
        return new BaeldungBean("Adam");
    }

    @Bean
    public BaeldungBean getOneMoreElement() {
        return new BaeldungBean("Harry");
    }

    // other factory methods
}
```

Trong ví dụ này, ta chỉ định rằng bean có tên "John" sẽ được inject vào `List` có tên "CollectionsBean". Kiểm tra kết quả:

```java
ApplicationContext context = new AnnotationConfigApplicationContext(CollectionConfig.class);
CollectionsBean collectionsBean = context.getBean(CollectionsBean.class);
collectionsBean.printBeanList();
```

Từ output, ta thấy collection **chỉ có một phần tử**:

```text
[John]
```

## 6. Đặt List rỗng làm giá trị mặc định

Ta có thể đặt giá trị mặc định cho một property `List` được inject là **list rỗng** bằng static method **`Collections.emptyList()`**:

```java
public class CollectionsBean {

    @Value("${names.list:}#{T(java.util.Collections).emptyList()}")
    private List<String> nameListWithDefaultValue;
    
    public void printNameListWithDefaults() {
        System.out.println(nameListWithDefaultValue);
    }
}
```

Nếu chạy với key `"names.list"` **không được khai báo** trong file properties:

```java
collectionsBean.printNameListWithDefaults();
```

Ta sẽ nhận được **list rỗng** ở output:

```text
[ ]
```

> *(Ghi chú người dịch: biểu thức `@Value` này ghép placeholder `${names.list:}` (rỗng khi thiếu key) với biểu thức SpEL `#{...}`. Người dịch chưa chạy thử để kiểm chứng hành vi khi key **có** giá trị – nên thử trước khi dùng trong dự án thật.)*

## 7. Tóm tắt

Qua hướng dẫn này, chúng ta đã học cách inject các loại collection khác nhau của Java bằng Spring Framework.

Chúng ta cũng đã xem cách inject với kiểu tham chiếu (bean), và cách **chọn** hoặc **sắp xếp** chúng bên trong collection.

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
