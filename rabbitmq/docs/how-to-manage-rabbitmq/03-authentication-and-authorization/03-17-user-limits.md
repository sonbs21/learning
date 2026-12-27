# Giới hạn tài nguyên theo user (Per-user Resource Limits)

> Nguồn: <https://www.rabbitmq.com/docs/user-limits>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Tương tự [giới hạn tài nguyên theo virtual host](../02-configuration/02-03-vhosts.md#limits), có thể giới hạn số connection và channel mà một user cụ thể mở được.

Có thể dùng các giới hạn này làm rào chắn ở những môi trường mà ứng dụng không thể được tin tưởng và giám sát chi tiết, ví dụ khi cluster RabbitMQ được cung cấp như một dịch vụ.

Có thể cấu hình các giới hạn bằng công cụ CLI hoặc [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md#http-api).

<a id="connections"></a>
## Số connection tối đa (Maximum Number of Connections)

Để giới hạn số connection một user mở được, đặt giới hạn `max-connections` là một số nguyên dương:

**rabbitmqctl với bash**

```bash
rabbitmqctl set_user_limits user1 '{"max-connections": 10}'
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin user_limits declare --user user1 --name max-connections --value 10
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat set_user_limits user1 "{""max-connections"": 10}"
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe user_limits declare --user user1 --name max-connections --value 10
```

**HTTP API**

Dùng endpoint `PUT /api/user-limits/{username}/{limit}` với body request như sau:

```javascript
{"value": 20}
```

Đây là ví dụ dùng `curl`:

```bash
curl -v -u guest:guest -X PUT http://localhost:15672/api/user-limits/user1/max-connections \
                       -H "content-type: application/json" \
                       -d @- <<EOF
{
  "value": 20
}
EOF
```

<a id="channels"></a>
## Số channel tối đa (Maximum Number of Channels)

Để giới hạn tổng số channel một user mở được, đặt giới hạn `max-channels` là một số nguyên dương:

**rabbitmqctl với bash**

```bash
rabbitmqctl set_user_limits guest '{"max-connections": 10, "max-channels": 20}'
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin user_limits declare --user guest --name max-channels --value 20
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat set_user_limits guest "{""max-connections"": 10, ""max-channels"": 20}"
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe user_limits declare --user guest --name max-channels --value 20
```

**HTTP API**

Dùng endpoint `PUT /api/user-limits/{username}/{limit}` với body request như sau:

```javascript
{"value": 20}
```

Đây là ví dụ dùng `curl` để đặt giới hạn cho user `user1`:

```bash
curl -v -u guest:guest -X PUT http://localhost:15672/api/user-limits/user1/max-channels \
                       -H "content-type: application/json" \
                       -d @- <<EOF
{
  "value": 20
}
EOF
```

Giới hạn áp dụng cho tổng số channel trên mọi connection do user mở. Vì vậy nó phải lớn hơn hoặc bằng giới hạn số connection tối đa nói trên.

<a id="listing"></a>
## Liệt kê giới hạn của user (Listing User Limits)

Để liệt kê giới hạn của một user cụ thể:

**rabbitmqctl với bash**

```bash
rabbitmqctl list_user_limits user1
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin user_limits list --user user1
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat list_user_limits user1
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe user_limits list --user user1
```

**HTTP API**

```bash
curl -u guest:guest -X GET http://localhost:15672/api/user-limits/user1
```

<a id="clearing"></a>
## Xóa giới hạn của user (Clearing User Limits)

Để xóa giới hạn của một user, dùng công cụ CLI hoặc [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md#http-api).

**rabbitmqctl với bash**

```bash
# clears the maximum number of connections limit
rabbitmqctl clear_user_limits user1 'max-connections'

# clears the maximum number of channels limit
rabbitmqctl clear_user_limits user1 'max-channels'

# clears all limits in a single operation
rabbitmqctl clear_user_limits user1 all
```

**rabbitmqadmin với bash**

```bash
# clears the maximum number of connections limit
rabbitmqadmin user_limits delete --user user1 --name max-connections

# clears the maximum number of channels limit
rabbitmqadmin user_limits delete --user user1 --name max-channels
```

**rabbitmqctl với PowerShell**

```PowerShell
# clears the maximum number of connections limit
rabbitmqctl.bat clear_user_limits user1 "max-connections"

# clears the maximum number of channels limit
rabbitmqctl.bat clear_user_limits user1 "max-channels"

# clears all limits in a single operation
rabbitmqctl.bat clear_user_limits user1 all
```

**rabbitmqadmin với PowerShell**

```PowerShell
# clears the maximum number of connections limit
rabbitmqadmin.exe user_limits delete --user user1 --name max-connections

# clears the maximum number of channels limit
rabbitmqadmin.exe user_limits delete --user user1 --name max-channels
```

**HTTP API**

Dùng endpoint `DELETE /api/user-limits/{username}/{limit}` không kèm body.

Đây là ví dụ dùng `curl` để xóa mọi giới hạn của user `user1`:

```bash
curl -v -u guest:guest -X DELETE http://localhost:15672/api/user-limits/user1/max-channels

curl -v -u guest:guest -X DELETE http://localhost:15672/api/user-limits/user1/max-connections
```
