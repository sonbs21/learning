# Cách Autowire Bean một cách động (Dynamically) trong Spring

> Nguồn: [Baeldung – How to Dynamically Autowire a Bean in Spring](https://www.baeldung.com/spring-dynamic-autowire) (cập nhật lần cuối: 08/01/2024)

## 1. Giới thiệu

Trong bài hướng dẫn ngắn này, chúng ta sẽ xem cách **autowire một bean một cách động** trong Spring.

Ta sẽ bắt đầu bằng một **tình huống thực tế** mà dynamic autowiring có thể hữu ích. Sau đó, ta sẽ xem **hai cách khác nhau** để giải quyết nó trong Spring.

## 2. Các tình huống dùng Dynamic Autowiring

Dynamic autowiring hữu ích ở những nơi ta cần **thay đổi động logic thực thi của Spring bean**. Nó đặc biệt thực tế ở những chỗ mà **code nào được chạy được chọn dựa trên một số biến lúc runtime**.

Để minh họa một tình huống thực tế, hãy tạo một ứng dụng điều khiển các server ở những khu vực khác nhau trên thế giới. Vì vậy, ta tạo một interface với hai method đơn giản:

```java
public interface RegionService {
    boolean isServerActive(int serverId);

    String getISOCountryCode();
}
```

và hai implementation:

```java
@Service("GBregionService")
public class GBRegionService implements RegionService {
    @Override
    public boolean isServerActive(int serverId) {
        return false;
    }

    @Override
    public String getISOCountryCode() {
        return "GB";
    }
}
```

```java
@Service("USregionService")
public class USRegionService implements RegionService {
    @Override
    public boolean isServerActive(int serverId) {
        return true;
    }

    @Override
    public String getISOCountryCode() {
        return "US";
    }
}
```

Giả sử ta có một website, nơi người dùng có thể **kiểm tra server có đang hoạt động ở khu vực đã chọn** hay không. Do đó, ta muốn có một service class **thay đổi động implementation của interface `RegionService` theo input của người dùng**. Rõ ràng đây chính là tình huống mà dynamic bean autowiring phát huy tác dụng.

## 3. Dùng `BeanFactory`

**`BeanFactory`** là **interface gốc để truy cập Spring bean container**. Cụ thể, nó có các method hữu ích để lấy những bean cụ thể. Vì `BeanFactory` cũng là một Spring bean, ta có thể **autowire và dùng trực tiếp** nó trong class:

```java
@Service
public class BeanFactoryDynamicAutowireService {
    private static final String SERVICE_NAME_SUFFIX = "regionService";
    private final BeanFactory beanFactory;

    @Autowired
    public BeanFactoryDynamicAutowireService(BeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    public boolean isServerActive(String isoCountryCode, int serverId) {
        RegionService service = beanFactory.getBean(getRegionServiceBeanName(isoCountryCode), 
          RegionService.class);

        return service.isServerActive(serverId);
    }

    private String getRegionServiceBeanName(String isoCountryCode) {
        return isoCountryCode + SERVICE_NAME_SUFFIX;
    }
}
```

Ta đã dùng một phiên bản overload của method **`getBean()`** để lấy bean **theo tên và kiểu mong muốn**.

Dù cách này hoạt động, ta thực sự muốn dựa vào một cách **đúng "phong cách" Spring hơn** – tức là một cách dùng dependency injection.

> *(Ghi chú người dịch: cách này cũng gặp nhược điểm giống "inject `ApplicationContext`" trong `3 - Injecting Prototype Beans into a Singleton Instance in Spring.md`, mục 3 – ta tự xin bean từ container, đi ngược Inversion of Control.)*

## 4. Dùng Interface

Để giải quyết bằng dependency injection, ta sẽ dựa vào một trong những **tính năng ít được biết đến** của Spring.

Ngoài việc autowire một field đơn lẻ thông thường, Spring cho phép ta **thu thập tất cả bean là implementation của một interface cụ thể vào một `Map`**:

```java
@Service
public class CustomMapFromListDynamicAutowireService {
    private final Map<String, RegionService> servicesByCountryCode;

    @Autowired
    public CustomMapFromListDynamicAutowireService(List<RegionService> regionServices) {
        servicesByCountryCode = regionServices.stream()
                .collect(Collectors.toMap(RegionService::getISOCountryCode, Function.identity()));
    }

    public boolean isServerActive(String isoCountryCode, int serverId) {
        RegionService service = servicesByCountryCode.get(isoCountryCode);

        return service.isServerActive(serverId);
    }
}
```

Ta đã tạo một map trong constructor, chứa các implementation **theo mã quốc gia** của chúng. Sau đó, ta có thể dùng map này trong một method để lấy implementation cụ thể, nhằm kiểm tra một server có đang hoạt động ở khu vực cụ thể hay không.

> *(Ghi chú người dịch: thực tế đoạn code trên inject một **`List<RegionService>`** rồi tự chuyển thành `Map`. Spring cũng có thể **inject trực tiếp `Map<String, RegionService>`** – khi đó **key là tên bean** (ví dụ `"GBregionService"`), không phải mã quốc gia. Ngoài ra, nếu người dùng nhập mã quốc gia không có trong map, `get()` trả về `null` và dòng `service.isServerActive(...)` sẽ ném `NullPointerException` – code thật nên kiểm tra trường hợp này.)*

## 5. Kết luận

Trong bài hướng dẫn ngắn này, chúng ta đã xem cách autowire một bean một cách động trong Spring bằng hai cách khác nhau.

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
