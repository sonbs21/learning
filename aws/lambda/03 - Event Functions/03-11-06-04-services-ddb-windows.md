# Implementing stateful DynamoDB stream processing in Lambda

> Nguồn: **AWS Lambda Developer Guide — Implementing stateful DynamoDB stream processing in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-ddb-windows.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Ghi chú:** trang gốc chỉ có ví dụ code Python, không có Java, nên file này giữ code Python.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tổng hợp và xử lý](#1-tổng-hợp-và-xử-lý)
2. [Cấu hình](#2-cấu-hình)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda Event Function có thể chạy các ứng dụng xử lý stream liên tục. Một stream đại diện cho dữ liệu không có giới hạn, chảy liên tục qua ứng dụng của bạn. Để phân tích thông tin từ nguồn đầu vào cập nhật liên tục này, bạn có thể giới hạn các record được tính bằng một window (cửa sổ) định nghĩa theo thời gian.

Tumbling window là các cửa sổ thời gian tách biệt, mở và đóng theo những khoảng đều nhau. Mặc định, Lambda invocation là stateless: bạn không thể dùng chúng để xử lý dữ liệu qua nhiều invocation liên tiếp mà không có database bên ngoài. Tuy nhiên, với tumbling window, bạn có thể duy trì state qua các invocation.

State này chứa kết quả tổng hợp của các message đã xử lý trước đó cho window hiện tại. State của bạn có thể lớn tối đa 1 MB cho mỗi shard. Nếu vượt kích thước đó, Lambda kết thúc window sớm.

Mỗi record trong stream thuộc về một window cụ thể. Lambda xử lý mỗi record ít nhất một lần, nhưng không đảm bảo mỗi record chỉ được xử lý một lần. Trong một số ít trường hợp, chẳng hạn khi xử lý lỗi, một số record có thể được xử lý nhiều hơn một lần. Record luôn được xử lý theo thứ tự ở lần đầu tiên. Nếu record được xử lý nhiều hơn một lần, chúng có thể được xử lý không theo thứ tự.

## 1. Tổng hợp và xử lý

**📘 Theo docs AWS**

Function do bạn quản lý được gọi cho cả việc tổng hợp lẫn việc xử lý kết quả cuối cùng của phép tổng hợp đó. Lambda tổng hợp mọi record nhận được trong window. Bạn có thể nhận các record này trong nhiều batch, mỗi batch là một invocation riêng. Mỗi invocation nhận một state.

Vì vậy, khi dùng tumbling window, response của Lambda Event Function phải chứa một property `state`. Nếu response không chứa property `state`, Lambda coi đây là một invocation thất bại. Để thỏa điều kiện này, function có thể trả về một object `TimeWindowEventResponse`, có dạng JSON như sau:

**Ví dụ giá trị `TimeWindowEventResponse`**

```
{
    "state": {
        "1": 282,
        "2": 715
    },
    "batchItemFailures": []
}
```

> **Lưu ý**
>
> Với function Java, chúng tôi khuyến nghị dùng `Map<String, String>` để biểu diễn state.

Ở cuối window, cờ `isFinalInvokeForWindow` được đặt là `true` để cho biết đây là state cuối cùng và đã sẵn sàng để xử lý. Sau khi xử lý, window hoàn tất, invocation cuối cùng của bạn hoàn tất, và state bị bỏ đi.

Ở cuối window, Lambda dùng bước xử lý cuối cùng (final processing) cho các hành động trên kết quả tổng hợp. Bước xử lý cuối cùng được gọi đồng bộ. Sau khi gọi thành công, function checkpoint sequence number và việc xử lý stream tiếp tục. Nếu invocation không thành công, Lambda Event Function tạm dừng xử lý tiếp cho tới khi có một invocation thành công.

**Ví dụ DynamodbTimeWindowEvent**

```
{
   "Records":[
      {
         "eventID":"1",
         "eventName":"INSERT",
         "eventVersion":"1.0",
         "eventSource":"aws:dynamodb",
         "awsRegion":"us-east-1",
         "dynamodb":{
            "Keys":{
               "Id":{
                  "N":"101"
               }
            },
            "NewImage":{
               "Message":{
                  "S":"New item!"
               },
               "Id":{
                  "N":"101"
               }
            },
            "SequenceNumber":"111",
            "SizeBytes":26,
            "StreamViewType":"NEW_AND_OLD_IMAGES"
         },
         "eventSourceARN":"stream-ARN"
      },
      {
         "eventID":"2",
         "eventName":"MODIFY",
         "eventVersion":"1.0",
         "eventSource":"aws:dynamodb",
         "awsRegion":"us-east-1",
         "dynamodb":{
            "Keys":{
               "Id":{
                  "N":"101"
               }
            },
            "NewImage":{
               "Message":{
                  "S":"This item has changed"
               },
               "Id":{
                  "N":"101"
               }
            },
            "OldImage":{
               "Message":{
                  "S":"New item!"
               },
               "Id":{
                  "N":"101"
               }
            },
            "SequenceNumber":"222",
            "SizeBytes":59,
            "StreamViewType":"NEW_AND_OLD_IMAGES"
         },
         "eventSourceARN":"stream-ARN"
      },
      {
         "eventID":"3",
         "eventName":"REMOVE",
         "eventVersion":"1.0",
         "eventSource":"aws:dynamodb",
         "awsRegion":"us-east-1",
         "dynamodb":{
            "Keys":{
               "Id":{
                  "N":"101"
               }
            },
            "OldImage":{
               "Message":{
                  "S":"This item has changed"
               },
               "Id":{
                  "N":"101"
               }
            },
            "SequenceNumber":"333",
            "SizeBytes":38,
            "StreamViewType":"NEW_AND_OLD_IMAGES"
         },
         "eventSourceARN":"stream-ARN"
      }
   ],
    "window": {
        "start": "2020-07-30T17:00:00Z",
        "end": "2020-07-30T17:05:00Z"
    },
    "state": {
        "1": "state1"
    },
    "shardId": "shard123456789",
    "eventSourceARN": "stream-ARN",
    "isFinalInvokeForWindow": false,
    "isWindowTerminatedEarly": false
}
```

**💡 Giải thích thêm**

Một window diễn ra như sau:

1. Window mở. Invocation đầu tiên nhận một batch và một `state`.
2. Function cộng batch này vào `state` rồi trả `state` mới về.
3. Invocation tiếp theo nhận lại đúng `state` đó cùng batch kế tiếp. Lặp lại cho tới hết window.
4. Ở invocation cuối, `isFinalInvokeForWindow` là `true`: function xử lý kết quả tổng hợp (ví dụ ghi ra nơi khác).
5. State bị bỏ, window mới bắt đầu.

Nếu `isWindowTerminatedEarly` là `true`, window đã bị kết thúc sớm, chẳng hạn vì state vượt 1 MB.

## 2. Cấu hình

**📘 Theo docs AWS**

Bạn có thể cấu hình tumbling window khi tạo hoặc cập nhật event source mapping. Để cấu hình tumbling window, chỉ định window tính bằng giây ([TumblingWindowInSeconds](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html#lambda-CreateEventSourceMapping-request-TumblingWindowInSeconds)). Lệnh AWS Command Line Interface (AWS CLI) ví dụ sau tạo một streaming event source mapping có tumbling window 120 giây. Lambda Event Function được định nghĩa để tổng hợp và xử lý có tên `tumbling-window-example-function`.

```
aws lambda create-event-source-mapping \
--event-source-arn arn:aws:dynamodb:us-east-2:123456789012:table/my-table/stream/2024-06-10T19:26:16.525 \
--function-name tumbling-window-example-function \
--starting-position TRIM_HORIZON \
--tumbling-window-in-seconds 120
```

Lambda xác định ranh giới tumbling window dựa trên thời điểm record được thêm vào stream. Mọi record đều có một timestamp gần đúng mà Lambda dùng để xác định ranh giới.

Phép tổng hợp của tumbling window không hỗ trợ resharding. Khi một shard kết thúc, Lambda coi window đã đóng, và các shard con bắt đầu window riêng với state mới.

Tumbling window hỗ trợ đầy đủ các retry policy hiện có `maxRetryAttempts` và `maxRecordAge`.

**Ví dụ Handler.py – Tổng hợp và xử lý**

Function Python sau minh họa cách tổng hợp rồi xử lý state cuối cùng:

```python
def lambda_handler(event, context):
    print('Incoming event: ', event)
    print('Incoming state: ', event['state'])

#Check if this is the end of the window to either aggregate or process.
    if event['isFinalInvokeForWindow']:
        # logic to handle final state of the window
        print('Destination invoke')
    else:
        print('Aggregate invoke')

#Check for early terminations
    if event['isWindowTerminatedEarly']:
        print('Window terminated early')

    #Aggregation logic
    state = event['state']
    for record in event['Records']:
        state[record['dynamodb']['NewImage']['Id']] = state.get(record['dynamodb']['NewImage']['Id'], 0) + 1

    print('Returning state: ', state)
    return {'state': state}
```

**💡 Giải thích thêm**

Code này đếm số lần mỗi `Id` xuất hiện trong window. Nó đọc `state` từ event, cộng 1 cho `Id` của từng record, rồi trả `state` về ở cuối. Dòng `return {'state': state}` là bắt buộc: thiếu nó, invocation bị coi là thất bại.
