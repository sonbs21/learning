# Dùng `@Autowired` trong Abstract Class

> Nguồn: [Baeldung – Using @Autowired in Abstract Classes](https://www.baeldung.com/spring-autowired-abstract-class) (cập nhật lần cuối: 08/01/2024)

## 1. Giới thiệu

Trong bài hướng dẫn ngắn này, chúng ta sẽ giải thích cách dùng annotation **`@Autowired` trong abstract class**.

Ta sẽ áp dụng `@Autowired` lên một abstract class và tập trung vào những điểm quan trọng cần lưu ý.

## 2. Setter Injection

Ta có thể dùng `@Autowired` trên một setter method:

```java
public abstract class BallService {

    private LogRepository logRepository;

    @Autowired
    public final void setLogRepository(LogRepository logRepository) {
        this.logRepository = logRepository;
    }
}
```

Khi dùng `@Autowired` trên setter method, ta nên dùng từ khóa **`final`** để **class con không thể override setter method** đó. Nếu không, annotation sẽ không hoạt động như ta mong đợi.

> *(Ghi chú người dịch: ví dụ, nếu class con override setter mà **không** gắn lại `@Autowired`, Spring sẽ chỉ nhìn thấy method của class con – không có annotation – nên dependency sẽ không được inject và field giữ giá trị `null`.)*

## 3. Constructor Injection

Ta **không thể dùng `@Autowired` trên constructor của abstract class**.

Spring **không xử lý annotation `@Autowired` trên constructor của abstract class**. **Class con phải cung cấp các tham số cần thiết** cho constructor của class cha (super constructor).

Thay vào đó, ta nên dùng `@Autowired` trên **constructor của class con**:

```java
public abstract class BallService {

    private RuleRepository ruleRepository;

    public BallService(RuleRepository ruleRepository) {
        this.ruleRepository = ruleRepository;
    }
}
```

```java
@Component
public class BasketballService extends BallService {

    @Autowired
    public BasketballService(RuleRepository ruleRepository) {
        super(ruleRepository);
    }
}
```

> *(Ghi chú người dịch: vì `BasketballService` chỉ có một constructor, từ Spring 4.3 có thể bỏ `@Autowired` ở đây – xem `1 - Basics/4 - Constructor Dependency Injection in Spring.md`, mục 3.)*

## 4. Tóm tắt nhanh (Cheat Sheet)

Hãy tổng kết bằng một vài quy tắc cần nhớ.

**Thứ nhất**, abstract class **không được component-scan**, vì nó không thể được khởi tạo nếu không có class con cụ thể.

**Thứ hai**, setter injection **có thể dùng** trong abstract class, nhưng sẽ **rủi ro nếu không dùng từ khóa `final`** cho setter method. Ứng dụng có thể không ổn định nếu class con override setter method.

**Thứ ba**, vì Spring **không hỗ trợ constructor injection trong abstract class**, nói chung ta nên để **các class con cụ thể cung cấp tham số cho constructor**. Nghĩa là ta cần dựa vào constructor injection ở các class con cụ thể.

**Cuối cùng**, dùng **constructor injection cho dependency bắt buộc** và **setter injection cho dependency tùy chọn** là một quy tắc kinh nghiệm tốt. Tuy nhiên, như ta thấy qua một số điểm tinh tế với abstract class, ở đây **constructor injection thường được ưu tiên hơn**.

Vì vậy, có thể nói rằng **class con cụ thể quyết định cách class cha trừu tượng của nó nhận dependency**. Spring sẽ thực hiện việc inject miễn là Spring wire được class con.

## 5. Kết luận

Trong bài này, chúng ta đã thực hành dùng `@Autowired` bên trong abstract class và giải thích một vài điểm quan trọng.

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
