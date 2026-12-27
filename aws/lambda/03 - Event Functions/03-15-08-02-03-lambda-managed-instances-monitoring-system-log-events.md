# Capacity provider system log event reference

> Nguồn: **AWS Lambda Developer Guide — Capacity provider system log event reference**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-monitoring-system-log-events.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Định dạng log entry](#1-định-dạng-log-entry)
2. [Ánh xạ mức của sự kiện system log](#2-ánh-xạ-mức-của-sự-kiện-system-log)
3. [Các sự kiện FunctionLifecycle](#3-các-sự-kiện-functionlifecycle)
   - [3.1. Cài đặt của capacity provider trong các sự kiện thất bại](#31-cài-đặt-của-capacity-provider-trong-các-sự-kiện-thất-bại)
4. [Các sự kiện Autoscaling](#4-các-sự-kiện-autoscaling)
5. [Các sự kiện InstanceLifecycle](#5-các-sự-kiện-instancelifecycle)
6. [Các sự kiện ExecutionEnvironmentLifecycle](#6-các-sự-kiện-executionenvironmentlifecycle)
   - [6.1. Reason code khi execution environment thất bại](#61-reason-code-khi-execution-environment-thất-bại)
7. [Các field metadata](#7-các-field-metadata)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda publish các sự kiện system log cho capacity provider và cho các phiên bản function, Amazon EC2 instance và execution environment mà nó quản lý. Chủ đề này mô tả định dạng của mỗi log entry, các field metadata mà log entry có thể chứa, và các sự kiện mà Lambda publish.

Để biết thêm về cấu hình system log level, xem [Log-level filtering for capacity provider system logs](03-15-08-02-02-lambda-managed-instances-monitoring-log-levels.md). Để biết cách truy vấn và liên hệ các log này, xem [Using capacity provider system logs](03-15-08-02-04-lambda-managed-instances-monitoring-system-logs-usage.md).

**💡 Giải thích thêm**

- Đây là trang tra cứu, không cần đọc hết. Nên đọc mục 1, 2 và 6.1, phần còn lại tra khi gặp log cụ thể.
- Mục lục của AWS còn có trang "Log format", nhưng trang đó nay chuyển hướng về chính trang này.
- Cột "Message" giữ nguyên tiếng Anh để bạn tìm đúng chuỗi trong log.

## 1. Định dạng log entry

**📘 Theo docs AWS**

System log của capacity provider dùng định dạng JSON có cấu trúc. Mỗi log entry là một đối tượng JSON chứa các field cấp cao nhất sau:

| Field | Kiểu | Mô tả |
| --- | --- | --- |
| timestamp | String | Thời điểm sự kiện log được tạo, theo định dạng ISO 8601. |
| level | String | Log level của sự kiện: DEBUG, INFO, WARN hoặc ERROR. |
| operation | String | Nhóm của sự kiện: FunctionLifecycle, Autoscaling, InstanceLifecycle hoặc ExecutionEnvironmentLifecycle. |
| message | String | Mô tả sự kiện cho người đọc. |
| metadata | Object | Chi tiết có cấu trúc về sự kiện. Các field trong đối tượng này thay đổi theo sự kiện. Để xem mô tả từng field, xem [Các field metadata](#7-các-field-metadata). |

Ví dụ sau cho thấy một system log entry của một phiên bản function đã trở nên active:

```JSON
{
  "timestamp": "2026-07-22T18:09:30.000Z",
  "level": "INFO",
  "operation": "FunctionLifecycle",
  "message": "Function version is active.",
  "metadata": {
    "capacityProviderArn": "arn:aws:lambda:us-west-2:111122223333:capacity-provider:my-capacity-provider",
    "functionName": "my-function",
    "functionVersionArn": "arn:aws:lambda:us-west-2:111122223333:function:my-function:1",
    "functionVersion": "1",
    "lastUpdateStatus": "Successful",
    "executionEnvironmentCount": 3
  }
}
```

Vì mỗi log entry là JSON có cấu trúc, bạn có thể dùng filter pattern của CloudWatch Logs để tìm các sự kiện liên quan. Ví dụ:

- Mọi sự kiện của một nhóm: `{ $.operation = "FunctionLifecycle" }`
- Mọi sự kiện của một function: `{ $.metadata.functionName = "my-function" }`
- Mọi sự kiện của một function, cộng với các sự kiện của capacity provider không gắn với function cụ thể nào: `{ $.metadata.functionName = "my-function" || $.metadata.functionName NOT EXISTS }`
- Mọi cảnh báo và lỗi: `{ $.level = "WARN" || $.level = "ERROR" }`

## 2. Ánh xạ mức của sự kiện system log

**📘 Theo docs AWS**

Mỗi sự kiện có một log level cố định, thể hiện trong các bảng sự kiện ở chủ đề này. System log level bạn cấu hình cho capacity provider quyết định Lambda gửi những sự kiện nào:

| Mức của sự kiện | System log level `DEBUG` | System log level `INFO` | System log level `WARN` |
| --- | --- | --- | --- |
| DEBUG | Được ghi | Không ghi | Không ghi |
| INFO | Được ghi | Được ghi | Không ghi |
| WARN | Được ghi | Được ghi | Được ghi |
| ERROR | Được ghi | Được ghi | Được ghi |

## 3. Các sự kiện FunctionLifecycle

**📘 Theo docs AWS**

Các sự kiện `FunctionLifecycle` theo dõi từng phiên bản function chạy trên capacity provider, từ lúc kích hoạt tới lúc xóa. Message giống nhau cho phiên bản đánh số và `$LATEST.PUBLISHED`. Để phân biệt chúng, dùng field `functionVersion`.

Mọi sự kiện `FunctionLifecycle` có các field metadata sau: `capacityProviderArn`, `functionName`, `functionVersionArn`, `functionVersion` và `lastUpdateStatus`.

| Message | Mức | Khi nào phát | Metadata bổ sung |
| --- | --- | --- | --- |
| Function version is being activated. | INFO | Một phiên bản function được thêm vào capacity provider và việc kích hoạt bắt đầu. | `minExecutionEnvironments`<br />`maxExecutionEnvironments` (chỉ khi có cấu hình) |
| Function version is active. | INFO | Phiên bản function đã active và sẵn sàng phục vụ invocation. | `executionEnvironmentCount` |
| Function version activation failed. | ERROR | Phiên bản function không kích hoạt được. | `stateReasonCode`<br />Tùy reason code, có thêm `kmsKeyArn`, `subnetIds` hoặc `securityGroupIds`. Để biết chi tiết, xem [Cài đặt của capacity provider trong các sự kiện thất bại](#31-cài-đặt-của-capacity-provider-trong-các-sự-kiện-thất-bại). |
| Function scaling configuration is being updated. | INFO | Lambda chấp nhận một bản cập nhật cấu hình scaling của function và việc cập nhật đang diễn ra. | `previousMinExecutionEnvironments`<br />`previousMaxExecutionEnvironments` (chỉ khi có cấu hình)<br />`newMinExecutionEnvironments`<br />`newMaxExecutionEnvironments` (chỉ khi có cấu hình) |
| Function scaling configuration updated. | INFO | Việc cập nhật cấu hình scaling đã hoàn tất. | `previousMinExecutionEnvironments`<br />`previousMaxExecutionEnvironments` (chỉ khi có cấu hình)<br />`newMinExecutionEnvironments`<br />`newMaxExecutionEnvironments` (chỉ khi có cấu hình) |
| Function scaling configuration update failed. | ERROR | Việc cập nhật cấu hình scaling thất bại. | `lastUpdateStatusReasonCode`<br />Tùy reason code, có thêm `kmsKeyArn`, `subnetIds` hoặc `securityGroupIds`. Để biết chi tiết, xem [Cài đặt của capacity provider trong các sự kiện thất bại](#31-cài-đặt-của-capacity-provider-trong-các-sự-kiện-thất-bại). |
| Function version is being deactivated. | INFO | Lambda bắt đầu vô hiệu hóa phiên bản function. | Không có |
| Function version is deactivated. | INFO | Phiên bản function đã được vô hiệu hóa hoàn toàn. | Không có |
| Function version is being deleted. | INFO | Lambda bắt đầu gỡ phiên bản function khỏi capacity provider. | Không có |
| Function version is deleted. | INFO | Phiên bản function đã được gỡ hoàn toàn khỏi capacity provider. | Không có |
| No available capacity: requesting new instance launch. | INFO | Các instance hiện có trong capacity provider không chứa được các execution environment mà phiên bản function cần, nên Lambda yêu cầu instance mới. | `executionEnvironmentDeficit` |

### 3.1. Cài đặt của capacity provider trong các sự kiện thất bại

**📘 Theo docs AWS**

Khi reason code của một sự kiện `Function version activation failed.` hoặc `Function scaling configuration update failed.` chỉ tới một cài đặt của capacity provider, sự kiện cũng chứa cài đặt đó như đã cấu hình trên capacity provider. Điều này giúp bạn xác định resource nào cần sửa.

| Reason code | Field được thêm | Giá trị |
| --- | --- | --- |
| KMSKeyAccessDenied, KMSKeyNotFound, InvalidStateKMSKey, DisabledKMSKey | kmsKeyArn | AWS KMS key ARN được cấu hình trên capacity provider. |
| InvalidSubnet, SubnetOutOfIPAddresses | subnetIds | Mọi subnet ID được cấu hình trên capacity provider. |
| InvalidSecurityGroup | securityGroupIds | Mọi security group ID được cấu hình trên capacity provider. |

Các field này chứa giá trị được cấu hình trên capacity provider. Để biết chi tiết về lần khởi chạy thất bại, như instance type, Availability Zone và mã lỗi Amazon EC2, hãy tìm sự kiện khởi chạy thất bại `InstanceLifecycle` tương ứng.

Ví dụ sau cho thấy một lần kích hoạt phiên bản function thất bại do vấn đề về AWS KMS key:

```JSON
{
  "timestamp": "2026-07-22T18:25:00.000Z",
  "level": "ERROR",
  "operation": "FunctionLifecycle",
  "message": "Function version activation failed.",
  "metadata": {
    "capacityProviderArn": "arn:aws:lambda:us-west-2:111122223333:capacity-provider:my-capacity-provider",
    "functionName": "my-function",
    "functionVersionArn": "arn:aws:lambda:us-west-2:111122223333:function:my-function:1",
    "functionVersion": "1",
    "lastUpdateStatus": "Failed",
    "stateReasonCode": "KMSKeyAccessDenied",
    "kmsKeyArn": "arn:aws:kms:us-west-2:111122223333:key/1234abcd-12ab-34cd-56ef-1234567890ab"
  }
}
```

## 4. Các sự kiện Autoscaling

**📘 Theo docs AWS**

Các sự kiện `Autoscaling` ghi lại các quyết định scaling mà Lambda đưa ra dựa trên mức sử dụng tài nguyên, và các giới hạn ngăn việc scale.

Mọi sự kiện `Autoscaling` có field metadata `capacityProviderArn`. Các sự kiện áp dụng cho một phiên bản function cụ thể cũng có `functionName`, `functionVersionArn` và `functionVersion`. Các sự kiện áp dụng cho toàn bộ capacity provider không có các field về function.

| Message | Mức | Khi nào phát | Metadata bổ sung |
| --- | --- | --- | --- |
| Scale-out triggered: Resource utilization exceeded threshold. | INFO | Mức sử dụng của ít nhất một tài nguyên vượt ngưỡng scale-out của nó. | `action` (`scaleOut`)<br />`resources` (các tài nguyên vượt ngưỡng)<br />`currentCpuUtilization` (nếu `cpu` nằm trong `resources`)<br />`currentConcurrencyUtilization` (nếu `concurrency` nằm trong `resources`) |
| Scale-in triggered: Resource utilization fell below threshold. | INFO | Mức sử dụng của mọi tài nguyên được đo xuống dưới ngưỡng scale-in của chúng. | `action` (`scaleIn`)<br />`resources` (mọi tài nguyên được đo)<br />`currentCpuUtilization` (nếu `cpu` nằm trong `resources`)<br />`currentConcurrencyUtilization` (nếu `concurrency` nằm trong `resources`) |
| Scale-out blocked: function's maximum execution environments reached. | WARN | Lambda cố scale out, nhưng phiên bản function đã có số execution environment tối đa. | `action` (`scaleOut`)<br />`maxExecutionEnvironments`<br />`executionEnvironmentCount` |
| Scale-in blocked: function's minimum execution environments reached. | WARN | Nhu cầu xuống dưới số execution environment tối thiểu của phiên bản function, nên Lambda không scale in thêm. | `action` (`scaleIn`)<br />`minExecutionEnvironments`<br />`executionEnvironmentCount` |
| Scale-out blocked: capacity provider's maximum vCPU reached. | WARN | Lambda cố scale out, nhưng capacity provider đã đạt giới hạn vCPU tối đa. Sự kiện này áp dụng cho toàn bộ capacity provider và không có các field về function. | `action` (`scaleOut`)<br />`currentVCPU`<br />`vCPULimit` |
| No configured instance type can satisfy function resource requirements. Please add an instance type that satisfies the required resources to the allowed instance type list. | WARN | Lambda cố scale out, nhưng phiên bản function cần nhiều tài nguyên hơn mức instance type của capacity provider cung cấp. | `action` (`scaleOut`)<br />`instanceTypes`<br />`incompatibleResources`<br />`requiredVCPU`<br />`requiredMemoryMiB`<br />`requiredAcceleratorMemorySize` (chỉ với GPU capacity provider) |
| Workers scaling to zero: no active functions remain. | INFO | Mọi phiên bản function đã bị gỡ khỏi capacity provider, nên Lambda đang scale các instance về 0. Sự kiện này áp dụng cho toàn bộ capacity provider và không có các field về function hoặc action. | Không có |

Ví dụ sau cho thấy một sự kiện scale-out do mức sử dụng CPU:

```JSON
{
  "timestamp": "2026-07-22T18:15:30.000Z",
  "level": "INFO",
  "operation": "Autoscaling",
  "message": "Scale-out triggered: Resource utilization exceeded threshold.",
  "metadata": {
    "capacityProviderArn": "arn:aws:lambda:us-west-2:111122223333:capacity-provider:my-capacity-provider",
    "functionName": "my-function",
    "functionVersionArn": "arn:aws:lambda:us-west-2:111122223333:function:my-function:1",
    "functionVersion": "1",
    "action": "scaleOut",
    "resources": ["cpu"],
    "currentCpuUtilization": 78
  }
}
```

## 5. Các sự kiện InstanceLifecycle

**📘 Theo docs AWS**

Các sự kiện `InstanceLifecycle` ghi lại cách Lambda quản lý các Amazon EC2 instance trong capacity provider, gồm khởi chạy, terminate và health check.

Mọi sự kiện `InstanceLifecycle` có field metadata `capacityProviderArn`. Các sự kiện này áp dụng cho toàn bộ capacity provider và không có các field về function.

| Message | Mức | Khi nào phát | Metadata bổ sung |
| --- | --- | --- | --- |
| Launching instance | INFO | Lambda bắt đầu khởi chạy một instance cho capacity provider. | `launchRequestId`<br />`instanceTypes`<br />`availabilityZones` |
| Launched *instance-type* instance *instance-id* in *availability-zone* | INFO | Một instance đang chạy. | `instanceId`<br />`launchRequestId`<br />`instanceTypes`<br />`availabilityZones` |
| Failed to launch *instance-type* instance in *availability-zone*: *error-message* | ERROR | Một lần khởi chạy instance thất bại. | `launchRequestId`<br />`instanceTypes`<br />`availabilityZones`<br />`errorCode`<br />Với lỗi subnet, có thêm `subnetIds`. Với lỗi security group, có thêm `securityGroupIds`. |
| Terminating *instance-id* | INFO | Lambda bắt đầu terminate một instance. | `instanceId`<br />`instanceTypes`<br />`availabilityZones` |
| Terminated *instance-id* | INFO | Một instance đã bị terminate. | `instanceId`<br />`instanceTypes`<br />`availabilityZones` |
| Failed to terminate *instance-id*: *error* | ERROR | Lambda không terminate được một instance. | `instanceId`<br />`errorCode` |
| Health check failed for *instance-id*: Instance will be replaced. | ERROR | Một instance trượt health check. Lambda thay instance đó. | `instanceId`<br />`instanceTypes`<br />`availabilityZones` |

Ví dụ sau cho thấy một lần khởi chạy instance thất bại do Amazon EC2 không đủ capacity. Message có thông báo lỗi mà Amazon EC2 trả về, và `errorCode` chứa mã lỗi Amazon EC2:

```JSON
{
  "timestamp": "2026-07-22T19:36:29.000Z",
  "level": "ERROR",
  "operation": "InstanceLifecycle",
  "message": "Failed to launch m7i.xlarge instance in us-west-2b: We currently do not have sufficient m7i.xlarge capacity in the Availability Zone you requested (us-west-2b). Our system will be working on provisioning additional capacity. You can currently get m7i.xlarge capacity by not specifying an Availability Zone in your request or choosing us-west-2a, us-west-2c, us-west-2d.",
  "metadata": {
    "capacityProviderArn": "arn:aws:lambda:us-west-2:111122223333:capacity-provider:my-capacity-provider",
    "launchRequestId": "a1b2c3d4-5678-90ab-cdef-EXAMPLE11111",
    "instanceTypes": ["m7i.xlarge"],
    "availabilityZones": ["us-west-2b"],
    "errorCode": "InsufficientInstanceCapacity"
  }
}
```

## 6. Các sự kiện ExecutionEnvironmentLifecycle

**📘 Theo docs AWS**

Các sự kiện `ExecutionEnvironmentLifecycle` ghi lại việc tạo, terminate và thất bại của từng execution environment trên các instance của capacity provider.

Mọi sự kiện `ExecutionEnvironmentLifecycle` có các field metadata sau: `capacityProviderArn`, `functionName`, `functionVersionArn`, `functionVersion`, `instanceId` và `cloudWatchLogStreamName`.

| Message | Mức | Khi nào phát | Metadata bổ sung |
| --- | --- | --- | --- |
| Execution environment is being created. | INFO | Lambda bắt đầu tạo một execution environment trên một instance. | Không có |
| Execution environment created. | INFO | Execution environment đã được tạo. | Không có |
| Execution environment is being terminated. | INFO | Lambda bắt đầu terminate một execution environment. | Không có |
| Execution environment terminated. | INFO | Execution environment kết thúc bình thường. | Không có |
| Execution environment failed. | ERROR | Execution environment thất bại hoặc kết thúc bất thường. | `reasonCode`<br />Để biết các giá trị có thể có, xem [Reason code khi execution environment thất bại](#61-reason-code-khi-execution-environment-thất-bại). |
| Execution environment exceeded function's initialization timeout while initializing; replacement scheduled. | ERROR | Execution environment không khởi tạo xong trong timeout khởi tạo của function. Lambda thay execution environment đó. | `initElapsedTimeMs`<br />`initConfiguredTimeoutMs` |

### 6.1. Reason code khi execution environment thất bại

**📘 Theo docs AWS**

Field `reasonCode` của sự kiện `Execution environment failed.` chứa một trong các giá trị sau:

| `reasonCode` | Mô tả |
| --- | --- |
| RuntimeInitError | Runtime không khởi tạo được vì lỗi trong code function. |
| ExtensionInitError | Một Lambda extension thất bại trong lúc khởi tạo. |
| InvalidEntryPoint | Handler hoặc entry point của function không hợp lệ. |
| InvalidWorkingDirectory | Thư mục làm việc của function không hợp lệ. |
| PermissionDenied | Bị từ chối quyền trong lúc khởi tạo function. |
| TooManyExtensions | Function được cấu hình quá nhiều extension. |
| InitResourceExhausted | Execution environment hết tài nguyên, như bộ nhớ, trong lúc khởi tạo. |
| InitTimeout | Việc khởi tạo bị timeout. |
| ImageAccessDenied | Lambda không truy cập được container image. Kiểm tra quyền Amazon ECR. |
| ImageDeleted | Container image đã bị xóa khỏi Amazon ECR. |
| InvalidImage | Container image có manifest hoặc layer digest không hợp lệ. |
| KMSKeyAccessDenied | Lambda bị từ chối truy cập AWS KMS key. |
| InsufficientRolePermissions | Lambda không assume được execution role của function. |
| InternalError | Đã xảy ra lỗi nội bộ. Nếu lỗi vẫn tiếp diễn, liên hệ Support. |

**💡 Giải thích thêm**

Với Java, hai mã hay gặp:

- **RuntimeInitError:** exception trong khối `static` hoặc constructor của handler, ví dụ thiếu biến môi trường hay không kết nối được database.
- **InvalidEntryPoint:** cấu hình handler sai tên package hoặc class.

## 7. Các field metadata

**📘 Theo docs AWS**

Bảng sau mô tả mọi field có thể xuất hiện trong đối tượng `metadata`. Mỗi sự kiện chỉ có các field được liệt kê cho sự kiện đó trong các bảng trước.

| Field | Kiểu | Mô tả |
| --- | --- | --- |
| action | String | Hướng scaling của một sự kiện Autoscaling: scaleOut hoặc scaleIn. |
| availabilityZones | Mảng string | Các Availability Zone gắn với sự kiện. |
| capacityProviderArn | String | ARN của capacity provider. |
| cloudWatchLogStreamName | String | Tên CloudWatch Logs log stream chứa log function từ execution environment. |
| currentConcurrencyUtilization | Number | Mức sử dụng concurrency hiện tại, theo phần trăm, mà Lambda dùng để đưa ra quyết định scaling. |
| currentCpuUtilization | Number | Mức sử dụng CPU hiện tại, theo phần trăm, mà Lambda dùng để đưa ra quyết định scaling. |
| currentVCPU | Number | Số vCPU mà capacity provider đang dùng. |
| errorCode | String | Mã lỗi do lời gọi Amazon EC2 API thất bại trả về, ví dụ InsufficientInstanceCapacity. |
| executionEnvironmentCount | Number | Số execution environment hiện tại của phiên bản function. |
| executionEnvironmentDeficit | Number | Số execution environment cần capacity mà các instance hiện có không cung cấp được. |
| functionName | String | Tên function. |
| functionVersion | String | Phiên bản function, ví dụ 1 cho phiên bản đánh số hoặc $LATEST.PUBLISHED. |
| functionVersionArn | String | ARN của phiên bản function. |
| incompatibleResources | Mảng string | Các yêu cầu tài nguyên của function mà instance type của capacity provider không đáp ứng được: vcpu, memory hoặc acceleratorMemory. |
| initConfiguredTimeoutMs | Number | Timeout khởi tạo đã cấu hình của function, tính bằng mili giây. |
| initElapsedTimeMs | Number | Thời gian execution environment đã dùng để khởi tạo trước khi vượt timeout, tính bằng mili giây. |
| instanceId | String | Amazon EC2 instance ID gắn với sự kiện. Với sự kiện ExecutionEnvironmentLifecycle, đây là instance chứa execution environment. |
| instanceTypes | Mảng string | Các Amazon EC2 instance type gắn với sự kiện. |
| kmsKeyArn | String | ARN của AWS KMS key được cấu hình trên capacity provider. |
| lastUpdateStatus | String | Trạng thái của lần cập nhật gần nhất trên phiên bản function: InProgress, Successful hoặc Failed. Khớp với field LastUpdateStatus trong Lambda API. |
| lastUpdateStatusReasonCode | String | Lý do lần cập nhật gần nhất trên phiên bản function thất bại. Khớp với field LastUpdateStatusReasonCode trong Lambda API. |
| launchRequestId | String | ID của một lần khởi chạy instance. Sự kiện Launching instance và sự kiện Launched hoặc Failed to launch của cùng một lần dùng chung ID này. |
| maxExecutionEnvironments | Number | Số execution environment tối đa được cấu hình cho phiên bản function. |
| minExecutionEnvironments | Number | Số execution environment tối thiểu được cấu hình cho phiên bản function. |
| newMaxExecutionEnvironments | Number | Số execution environment tối đa sau khi cập nhật cấu hình scaling. |
| newMinExecutionEnvironments | Number | Số execution environment tối thiểu sau khi cập nhật cấu hình scaling. |
| previousMaxExecutionEnvironments | Number | Số execution environment tối đa trước khi cập nhật cấu hình scaling. |
| previousMinExecutionEnvironments | Number | Số execution environment tối thiểu trước khi cập nhật cấu hình scaling. |
| reasonCode | String | Lý do một execution environment thất bại. Để biết các giá trị có thể có, xem [Reason code khi execution environment thất bại](#61-reason-code-khi-execution-environment-thất-bại). |
| requiredAcceleratorMemorySize | Number | Accelerator memory, tính bằng MiB, mà phiên bản function cần cho mỗi execution environment. Field này chỉ có với capacity provider có GPU instance type. |
| requiredMemoryMiB | Number | Bộ nhớ, tính bằng MiB, mà phiên bản function cần cho mỗi execution environment. |
| requiredVCPU | Number | Số vCPU mà phiên bản function cần cho mỗi execution environment. Giá trị này có thể là số lẻ, ví dụ 0.5. |
| resources | Mảng string | Các tài nguyên dẫn tới một quyết định scaling: cpu, concurrency hoặc cả hai. |
| securityGroupIds | Mảng string | Mọi security group ID được cấu hình trên capacity provider. |
| stateReasonCode | String | Lý do phiên bản function không kích hoạt được. Reason code cho lỗi trong code function bắt đầu bằng FunctionError., ví dụ FunctionError.RuntimeInitError. Các reason code khác, như KMSKeyAccessDenied hoặc CapacityProviderScalingLimitExceeded, không có tiền tố. |
| subnetIds | Mảng string | Mọi subnet ID được cấu hình trên capacity provider. |
| vCPULimit | Number | Số vCPU tối đa được cấu hình cho capacity provider. |

> **Lưu ý**
>
> Danh sách này được mở rộng khi Lambda thêm các khả năng mới cho capacity provider.
