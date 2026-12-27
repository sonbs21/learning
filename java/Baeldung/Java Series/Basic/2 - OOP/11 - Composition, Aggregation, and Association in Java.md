# Composition, Aggregation và Association trong Java

> Nguồn: [Composition, Aggregation, and Association in Java – Baeldung](https://www.baeldung.com/java-composition-aggregation-association) (cập nhật lần cuối: 15/4/2026)

## 1. Giới thiệu

Các object có quan hệ với nhau, cả ngoài đời lẫn trong lập trình. Đôi khi các quan hệ này khó hiểu hoặc khó cài đặt.

Trong bài này, ta sẽ tập trung vào cách Java thể hiện ba loại quan hệ hay bị nhầm lẫn: **composition** (hợp thành), **aggregation** (kết tập) và **association** (liên kết).

## 2. Composition

Composition là quan hệ kiểu **"thuộc về"** (belongs-to). Nghĩa là một object là cấu trúc lớn hơn về mặt logic và **chứa** object kia. Nói cách khác, object kia là **một phần** hay **thành viên** của object này.

Ta cũng hay gọi nó là quan hệ **"has-a"** (có một), đối lập với quan hệ **"is-a"** (là một) của kế thừa.

Ví dụ, một **căn phòng thuộc về một tòa nhà**, hay nói cách khác, **tòa nhà có căn phòng**. Về cơ bản, gọi là "belongs-to" hay "has-a" chỉ là chuyện góc nhìn.

Composition là dạng "has-a" **mạnh**, vì object chứa **sở hữu** object kia. Do đó **vòng đời của chúng gắn liền** với nhau: nếu hủy object chủ sở hữu, các thành viên của nó cũng bị hủy theo. Ở ví dụ trên, căn phòng bị phá hủy cùng tòa nhà.

Lưu ý, điều đó **không** có nghĩa object chứa không thể tồn tại khi thiếu các phần của nó. Ví dụ, ta có thể đập hết các bức tường bên trong tòa nhà, tức là phá hủy các căn phòng, nhưng tòa nhà vẫn tồn tại.

Về **bản số** (cardinality), object chứa có thể có bao nhiêu phần cũng được. Tuy nhiên, **mỗi phần phải có đúng một object chứa**.

### 2.1. UML

Trong UML, composition được ký hiệu bằng **hình thoi tô đặc** (◆) đặt ở đầu đường nối phía **object chứa**:

```
Building ◆────── Room
```

Lưu ý hình thoi nằm ở phía object chứa và là **gốc** của đường nối, không phải đầu mũi tên. Cho rõ ràng, người ta thường vẽ thêm mũi tên ở đầu kia:

```
Building ◆─────> Room
```

> 📝 Ghi chú của người dịch: bài gốc dùng hình ảnh cho các sơ đồ UML. Mình vẽ lại bằng ký tự cho dễ đọc trong file markdown.

### 2.2. Mã nguồn

Trong Java, ta có thể mô hình hóa quan hệ này bằng một **inner class non-static**:

```java
class Building {
    class Room {}
}
```

Hoặc ta có thể khai báo class đó trong thân method. Dù là class có tên, anonymous class hay lambda thì đều được:

```java
class Building {
    Room createAnonymousRoom() {
        return new Room() {
            @Override
            void doInRoom() {}
        };
    }

    Room createInlineRoom() {
        class InlineRoom implements Room {
            @Override
            void doInRoom() {}
        }
        return new InlineRoom();
    }

    Room createLambdaRoom() {
        return () -> {};
    }

    interface Room {
        void doInRoom();
    }
}
```

> 📝 Ghi chú của người dịch: đoạn code này **không biên dịch được**. Method trong interface `Room` ngầm là `public`, còn hai cài đặt `void doInRoom()` không ghi `public` nên là package-private, tức **thu hẹp quyền truy cập**. Đã chạy thử:
>
> ```
> error: doInRoom() in <anonymous Building$1> cannot implement doInRoom() in Room
> error: doInRoom() in InlineRoom cannot implement doInRoom() in Room
> ```
>
> Sửa bằng cách thêm `public`, thành `@Override public void doInRoom() {}`. Sau khi sửa thì biên dịch được (xem bài `10 - Method Overloading and Overriding in Java.md` về quy tắc không thu hẹp quyền truy cập).

Lưu ý: điều quan trọng là inner class phải **non-static**, vì nó gắn mọi instance của nó với object chứa.

Thường thì object chứa muốn truy cập các thành viên của nó. Vì vậy ta nên lưu tham chiếu tới chúng:

```java
class Building {
    List<Room> rooms;
    class Room {}
}
```

Lưu ý: mọi object của inner class đều lưu một **tham chiếu ngầm** tới object chứa nó. Vì vậy ta không cần tự lưu tham chiếu đó mà vẫn truy cập được:

```java
class Building {
    String address;

    class Room {
        String getBuildingAddress() {
            return Building.this.address;
        }
    }
}
```

> 📝 Ghi chú của người dịch: đã chạy thử, `building.new Room().getBuildingAddress()` trả về đúng địa chỉ của tòa nhà. Để ý cú pháp `building.new Room()`: một object inner class **không thể tạo nếu không có** object `Building` đi kèm. Đây chính là "vòng đời gắn liền" thể hiện ở mức ngôn ngữ.
>
> Tuy vậy, trong code thực tế, composition **thường không** được viết bằng inner class. Cách phổ biến hơn là một field `private` mà object chứa **tự tạo ra và không chia sẻ ra ngoài**. Chính ví dụ ở mục 6 của bài này cũng dùng class `Department` riêng cho quan hệ composition. Inner class chỉ là một cách **ép** quan hệ này ở mức ngôn ngữ.

## 3. Aggregation

Aggregation cũng là quan hệ **"has-a"**. Điểm khác với composition là nó **không bao hàm quyền sở hữu**. Do đó vòng đời của các object **không gắn liền**: mỗi object có thể tồn tại độc lập với nhau.

Ví dụ, **ô tô và bánh xe**. Ta có thể tháo bánh xe ra và chúng vẫn tồn tại. Ta có thể lắp các bánh xe khác (đã có sẵn), hoặc lắp những bánh này sang xe khác, và mọi thứ vẫn ổn.

Tất nhiên, xe không có bánh hay bánh xe rời thì không hữu ích bằng xe có đủ bánh. Nhưng đó chính là lý do quan hệ này tồn tại: **lắp ráp các phần** thành một cấu trúc lớn hơn, làm được nhiều việc hơn từng phần riêng lẻ.

Vì aggregation không bao hàm quyền sở hữu, một thành viên **không cần gắn với duy nhất một object chứa**. Ví dụ, tam giác được tạo từ các đoạn thẳng, nhưng các tam giác có thể **dùng chung** đoạn thẳng làm cạnh.

### 3.1. UML

Aggregation rất giống composition. Khác biệt logic duy nhất là aggregation là quan hệ **yếu hơn**.

Vì vậy biểu diễn UML cũng rất giống. Khác biệt duy nhất là hình thoi **rỗng** (◇):

```
Car ◇─────> Wheel
```

### 3.2. Mã nguồn

Trong Java, ta có thể mô hình hóa aggregation bằng một **tham chiếu bình thường**:

```java
class Wheel {}

class Car {
    List<Wheel> wheels;
}
```

Thành viên có thể là class bất kỳ, **trừ inner class non-static**.

Trong đoạn code trên, hai class nằm ở hai file nguồn riêng. Tuy nhiên, ta cũng có thể dùng **static nested class**:

```java
class Car {
    List<Wheel> wheels;
    static class Wheel {}
}
```

Lưu ý Java chỉ tạo tham chiếu ngầm trong inner class non-static. Vì vậy, ở đâu cần, ta phải **tự duy trì quan hệ** theo chiều ngược lại:

```java
class Wheel {
    Car car;
}

class Car {
    List<Wheel> wheels;
}
```

## 4. Association

Association là quan hệ **yếu nhất** trong ba loại. Nó **không phải** quan hệ "has-a": không object nào là một phần hay thành viên của object kia.

Association chỉ có nghĩa là các object **"biết"** nhau. Ví dụ, **người mẹ và đứa con**.

### 4.1. UML

Trong UML, association được đánh dấu bằng **mũi tên**:

```
Mother ──────> Child
```

Nếu association là **hai chiều**, ta có thể dùng hai mũi tên, một mũi tên có đầu ở cả hai phía, hoặc một đường thẳng không có đầu mũi tên:

```
Mother <─────> Child
Mother ─────── Child
```

### 4.2. Mã nguồn

Trong Java, ta mô hình hóa association **giống hệt aggregation**:

```java
class Child {}

class Mother {
    List<Child> children;
}
```

Nhưng khoan đã, vậy làm sao biết một tham chiếu là aggregation hay association?

Câu trả lời là **không biết được**. Khác biệt chỉ nằm ở **mặt logic**: một object có phải là một phần của object kia hay không.

Ngoài ra, ta cũng phải tự duy trì tham chiếu ở cả hai đầu, như với aggregation:

```java
class Child {
    Mother mother;
}

class Mother {
    List<Child> children;
}
```

> 📝 Ghi chú của người dịch: với quan hệ hai chiều, cần cẩn thận giữ hai đầu **đồng bộ**. Ví dụ viết method `mother.addChild(c)` để vừa thêm `c` vào `children` vừa gán `c.mother = mother`, tránh trường hợp một bên cập nhật còn bên kia thì không. Cũng cẩn thận với `toString()`/`equals()`/`hashCode()` tự sinh: hai bên gọi lẫn nhau sẽ gây **đệ quy vô hạn** (`StackOverflowError`).

## 5. Ghi chú về UML

Cho rõ ràng, đôi khi ta muốn ghi **bản số** của quan hệ trên sơ đồ UML. Ta làm bằng cách ghi nó ở hai đầu mũi tên:

```
Mother 1 ──────> 1..* Child
```

Lưu ý ghi bản số là 0 thì không có nghĩa, vì nó có nghĩa là không có quan hệ. Ngoại lệ duy nhất là khi ta dùng **khoảng** để chỉ quan hệ **tùy chọn**, ví dụ `0..1` hoặc `0..*`.

Cũng lưu ý: vì composition có **đúng một** chủ sở hữu, ta không ghi bản số đó lên sơ đồ.

## 6. Một ví dụ phức tạp hơn

Hãy xem một ví dụ phức tạp hơn (một chút)!

Ta sẽ mô hình hóa một **trường đại học** có các **khoa**. Mỗi khoa có các **giáo sư** làm việc, và các giáo sư cũng có bạn bè trong số đồng nghiệp.

Các khoa có còn tồn tại khi ta đóng cửa trường đại học không? Tất nhiên là không, nên đây là **composition**.

Nhưng các giáo sư thì vẫn tồn tại (hy vọng vậy). Ta phải quyết định điều nào hợp lý hơn: coi giáo sư là một phần của khoa hay không. Nói cách khác: giáo sư có phải thành viên của khoa không? **Có**. Do đó đây là **aggregation**. Hơn nữa, một giáo sư có thể làm việc ở nhiều khoa.

Quan hệ giữa các giáo sư là **association**, vì nói "giáo sư này là một phần của giáo sư kia" chẳng có nghĩa gì.

Kết quả là ta có thể mô hình hóa ví dụ này bằng sơ đồ UML sau:

```
University ◆──── 1..* Department ◇──── 1..* Professor
                                            │    ▲
                                            └────┘ friends (association)
```

Và code Java như sau:

```java
class University {
    List<Department> department;
}

class Department {
    List<Professor> professors;
}

class Professor {
    List<Department> department;
    List<Professor> friends;
}
```

Lưu ý: nếu dựa vào các cụm từ "has-a", "belongs-to", "member-of", "part-of"..., ta sẽ dễ nhận ra quan hệ giữa các object hơn.

## 7. Kết luận

Trong bài này, ta đã xem đặc điểm và cách biểu diễn của composition, aggregation và association. Ta cũng đã xem cách mô hình hóa các quan hệ đó bằng UML và Java.

## Tóm tắt nhanh

| | Composition | Aggregation | Association |
|---|---|---|---|
| Ý nghĩa | **part-of**, sở hữu | **has-a**, không sở hữu | **biết nhau** |
| Vòng đời | Gắn liền với object chứa | Độc lập | Độc lập |
| Chia sẻ thành viên | Không, đúng 1 chủ | Có thể | Có thể |
| UML | ◆ hình thoi đặc | ◇ hình thoi rỗng | → mũi tên |
| Ví dụ | Tòa nhà và phòng, đại học và khoa | Xe và bánh, khoa và giáo sư | Mẹ và con, giáo sư và bạn bè |
| Java | inner class non-static, hoặc field tự tạo, không chia sẻ | tham chiếu thường | tham chiếu thường |
