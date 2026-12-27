# Thông báo connection bị chặn (Blocked Connection Notifications)

> Nguồn: <https://www.rabbitmq.com/docs/connection-blocked>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Đôi khi client cần nhận thông báo khi connection của mình bị [chặn](../../how-to-manage-rabbitmq/08-resource-management/08-03-alarms.md) do broker sắp cạn tài nguyên (bộ nhớ hoặc đĩa).

Một phần mở rộng của giao thức AMQP 0-9-1 cho phép broker thông báo cho client khi connection bị chặn hoặc được bỏ chặn. Broker gửi phương thức `connection.blocked` khi connection bị chặn và `connection.unblocked` khi được bỏ chặn.

Để nhận các thông báo này, client phải đưa ra bảng `capabilities` trong `client-properties`, trong đó có khóa `connection.blocked` với giá trị boolean `true`.

Xem chi tiết ở phần [capabilities](../07-protocols/07-02-connections.md#capabilities). Các client được hỗ trợ mặc định khai báo khả năng này và có cơ chế đăng ký handler cho hai phương thức `connection.blocked` và `connection.unblocked`.

<a id="notifications"></a>
## Khi nào thông báo được gửi (When Notifications are Sent)

`connection.blocked` được gửi tới các connection đang publish vào lần đầu RabbitMQ thiếu một tài nguyên. Ví dụ, khi một node RabbitMQ phát hiện sắp hết RAM, nó gửi `connection.blocked` tới mọi client đang publish có hỗ trợ tính năng này. Nếu trước khi các connection được bỏ chặn, node lại bắt đầu thiếu dung lượng đĩa, sẽ không có thêm `connection.blocked` nào được gửi.

`connection.unblocked` được gửi khi **tất cả** cảnh báo tài nguyên đã được gỡ và connection được bỏ chặn hoàn toàn.

<a id="java"></a>
## Dùng thông báo với Java client (Using Blocked Connection Notifications with Java Client)

Với [Java client chính thức](https://www.rabbitmq.com/client-libraries/java-api-guide), thông báo connection bị chặn được xử lý bởi các lớp hiện thực interface `BlockedListener`. Có thể đăng ký chúng trên một `Connection` bằng phương thức `Connection.addBlockedListener`:

```java
ConnectionFactory factory = new ConnectionFactory();
Connection connection = factory.newConnection();
connection.addBlockedListener(new BlockedListener() {
    public void handleBlocked(String reason) throws IOException {
        // Connection is now blocked
    }

    public void handleUnblocked() throws IOException {
        // Connection is now unblocked
    }
});
```

<a id="dotnet"></a>
## Dùng thông báo với .NET client (Using Blocked Connection Notifications with .NET Client)

Với [.NET client chính thức](https://www.rabbitmq.com/client-libraries/dotnet-api-guide), có thể nhận thông báo bằng cách đăng ký các sự kiện `ConnectionBlocked` và `ConnectionUnblocked` trong `IConnection`:

```csharp
  public void HandleBlocked(object sender, ConnectionBlockedEventArgs args)
  {
      // Connection is now blocked
  }

  public void HandleUnblocked(object sender, EventArgs args)
  {
      // Connection is now unblocked
  }

Conn.ConnectionBlocked   += HandleBlocked;
Conn.ConnectionUnblocked += HandleUnblocked;
```
