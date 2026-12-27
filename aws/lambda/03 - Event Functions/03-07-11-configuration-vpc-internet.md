# Enable internet access for VPC-connected Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Enable internet access for VPC-connected Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-vpc-internet.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** code test ở mục 1.3 chỉ có bản Node.js và Python, không có bản Java; bản dịch giữ bản Python. Trang gốc lặp lại nguyên văn phần cấu hình và test function trong mục "đã có VPC"; bản dịch trỏ về mục 1.2 và 1.3 thay vì chép lại.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tôi chưa có VPC](#1-tôi-chưa-có-vpc)
2. [Tôi đã có VPC](#2-tôi-đã-có-vpc)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Theo mặc định, Lambda function chạy trong một VPC do Lambda quản lý, có truy cập internet. Để truy cập tài nguyên trong một VPC thuộc tài khoản của bạn, bạn có thể thêm cấu hình VPC vào function. Việc này giới hạn function vào các tài nguyên trong VPC đó, trừ khi VPC có truy cập internet. Trang này giải thích cách cung cấp truy cập internet cho Lambda function kết nối với VPC.

**💡 Giải thích thêm**

Đường đi ra internet mà trang này dựng lên:

```text
Lambda function (private subnet)
   ├─ IPv4: 0.0.0.0/0 ──► NAT gateway (public subnet) ──► internet gateway ──► internet
   └─ IPv6: ::/0      ──► egress-only internet gateway ─────────────────────► internet
```

Đặt function vào public subnet không cho nó truy cập internet. Function phải ở private subnet có route tới NAT gateway.

## 1. Tôi chưa có VPC

**📘 Theo docs AWS**

### 1.1 Tạo VPC

Quy trình **Create VPC workflow** tạo mọi tài nguyên VPC cần để Lambda function truy cập internet công cộng từ private subnet, gồm subnet, NAT gateway, internet gateway và các mục route table.

**Để tạo VPC**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
2. Trên dashboard, chọn **Create VPC**.
3. Ở **Resources to create**, chọn **VPC and more**.
4. **Cấu hình VPC**
   1. Ở **Name tag auto-generation**, nhập tên cho VPC.
   2. Ở **IPv4 CIDR block**, bạn có thể giữ gợi ý mặc định, hoặc nhập CIDR block mà ứng dụng hoặc mạng của bạn yêu cầu.
   3. Nếu ứng dụng giao tiếp bằng địa chỉ IPv6, chọn **IPv6 CIDR block**, **Amazon-provided IPv6 CIDR block**.
5. **Cấu hình subnet**
   1. Ở **Number of Availability Zones**, chọn **2**. Chúng tôi khuyến nghị ít nhất hai AZ để có tính sẵn sàng cao.
   2. Ở **Number of public subnets**, chọn **2**.
   3. Ở **Number of private subnets**, chọn **2**.
   4. Bạn có thể giữ CIDR block mặc định cho public subnet, hoặc mở rộng **Customize subnet CIDR blocks** và nhập một CIDR block. Xem thêm [Subnet CIDR blocks](https://docs.aws.amazon.com/vpc/latest/userguide/subnet-sizing.html).
6. Ở **NAT gateways**, chọn **1 per AZ** để cải thiện khả năng chịu lỗi.
7. Ở **Egress only internet gateway**, chọn **Yes** nếu bạn đã chọn thêm IPv6 CIDR block.
8. Ở **VPC endpoints**, giữ mặc định (**S3 Gateway**). Tùy chọn này không tốn phí. Xem thêm [Types of VPC endpoints for Amazon S3](https://docs.aws.amazon.com/AmazonS3/latest/userguide/privatelink-interface-endpoints.html#types-of-vpc-endpoints-for-s3).
9. Ở **DNS options**, giữ các thiết lập mặc định.
10. Chọn **Create VPC**.

### 1.2 Cấu hình Lambda function

**Để cấu hình VPC khi tạo function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn **Create Event Function**.
3. Dưới **Basic information**, ở **Function name**, nhập tên cho function.
4. Mở rộng **Advanced settings**.
5. Chọn **Enable VPC**, rồi chọn một VPC.
6. (Tùy chọn) Để cho phép [traffic IPv6 đi ra](03-07-09-configuration-vpc.md), chọn **Allow IPv6 traffic for dual-stack subnets**.
7. Ở **Subnets**, chọn mọi private subnet. Các private subnet truy cập được internet qua NAT gateway. Kết nối function với public subnet không cho nó truy cập internet.

   > **Lưu ý**
   >
   > Nếu bạn đã chọn **Allow IPv6 traffic for dual-stack subnets**, mọi subnet được chọn phải có một IPv4 CIDR block và một IPv6 CIDR block.

8. Ở **Security groups**, chọn một security group cho phép outbound traffic.
9. Chọn **Create Event Function**.

Lambda tự động tạo một execution role với AWS managed policy [AWSLambdaVPCAccessExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaVPCAccessExecutionRole.html). Các permission trong policy này chỉ cần để tạo elastic network interface cho cấu hình VPC, không cần để gọi function. Để áp dụng permission tối thiểu, bạn có thể gỡ policy **AWSLambdaVPCAccessExecutionRole** khỏi execution role sau khi tạo function và cấu hình VPC. Xem thêm [Required IAM permissions](03-07-09-configuration-vpc.md).

**Để cấu hình VPC cho function hiện có**

Để thêm cấu hình VPC vào function hiện có, execution role của function phải có [permission tạo và quản lý elastic network interface](03-07-09-configuration-vpc.md). AWS managed policy [AWSLambdaVPCAccessExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaVPCAccessExecutionRole.html) có các permission cần thiết. Để áp dụng permission tối thiểu, bạn có thể gỡ policy **AWSLambdaVPCAccessExecutionRole** khỏi execution role sau khi tạo cấu hình VPC.

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một function.
3. Chọn tab **Configuration**, rồi chọn **VPC**.
4. Dưới **VPC**, chọn **Edit**.
5. Chọn VPC.
6. (Tùy chọn) Để cho phép [traffic IPv6 đi ra](03-07-09-configuration-vpc.md), chọn **Allow IPv6 traffic for dual-stack subnets**.
7. Ở **Subnets**, chọn mọi private subnet. Các private subnet truy cập được internet qua NAT gateway. Kết nối function với public subnet không cho nó truy cập internet.

   > **Lưu ý**
   >
   > Nếu bạn đã chọn **Allow IPv6 traffic for dual-stack subnets**, mọi subnet được chọn phải có một IPv4 CIDR block và một IPv6 CIDR block.

8. Ở **Security groups**, chọn một security group cho phép outbound traffic.
9. Chọn **Save**.

### 1.3 Test function

Dùng code mẫu sau để xác nhận function kết nối với VPC của bạn truy cập được internet công cộng. Nếu thành công, code trả về status code `200`. Nếu không thành công, function timeout.

1. Trong khung **Code source** trên Lambda console, dán code sau vào file **lambda\_function.py**. Function gửi một HTTP GET request tới một endpoint công khai và trả về HTTP response code để kiểm tra xem function có truy cập được internet công cộng không.

   ![Code editor của Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/code-source-python.png)

```python
import urllib.request

def lambda_handler(event, context):
    try:
        response = urllib.request.urlopen('https://aws.amazon.com')
        status_code = response.getcode()
        print('Response Code:', status_code)
        return status_code
    except Exception as e:
        print('Error:', e)
        raise e
```

2. Trong mục **DEPLOY**, chọn **Deploy** để cập nhật code của function:

   ![Nút Deploy trong code editor của Lambda console](https://docs.aws.amazon.com/lambda/latest/dg/images/getting-started-tutorial/deploy-console.png)

3. Chọn tab **Test**.

   ![Tab Test của Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/test-tab.png)

4. Chọn **Test**.
5. Function trả về status code `200`. Nghĩa là function có truy cập internet đi ra.

   ![Tab Test của Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/test-successful-200.png)

   Nếu function không tới được internet công cộng, bạn nhận được thông báo lỗi như sau:

```json
{
  "errorMessage": "2024-04-11T17:22:20.857Z abe12jlc-640a-8157-0249-9be825c2y110 Task timed out after 3.01 seconds"
}
```

## 2. Tôi đã có VPC

**📘 Theo docs AWS**

Nếu bạn đã có VPC nhưng cần cấu hình truy cập internet công cộng cho Lambda function, làm theo các bước sau. Quy trình này giả định VPC của bạn có ít nhất hai subnet. Nếu bạn không có hai subnet, xem [Create a subnet](https://docs.aws.amazon.com/vpc/latest/userguide/create-subnets.html) trong *Amazon VPC User Guide*.

### 2.1 Xác minh cấu hình route table

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
2. Chọn **VPC ID**.

   ![Danh sách VPC trong VPC console.](https://docs.aws.amazon.com/lambda/latest/dg/images/vpc-id.png)

3. Cuộn xuống mục **Resource map**. Ghi lại các ánh xạ route table. Mở từng route table được ánh xạ tới một subnet.

   ![Mục Resource map trong VPC console.](https://docs.aws.amazon.com/lambda/latest/dg/images/route-table-associations.png)

4. Cuộn xuống tab **Routes**. Xem lại các route để xác định VPC của bạn có cả hai route table sau không. Mỗi yêu cầu này phải được đáp ứng bởi một route table riêng.
   - Traffic hướng ra internet (`0.0.0.0/0` với IPv4, `::/0` với IPv6) được định tuyến tới một internet gateway (`igw-xxxxxxxxxx`). Nghĩa là subnet gắn với route table đó là public subnet.

     > **Lưu ý**
     >
     > Nếu subnet không có IPv6 CIDR block, bạn chỉ thấy route IPv4 (`0.0.0.0/0`).

     **Ví dụ route table của public subnet**

     ![Route table của public subnet với route tới internet gateway.](https://docs.aws.amazon.com/lambda/latest/dg/images/routes-public.png)

   - Traffic IPv4 hướng ra internet (`0.0.0.0/0`) được định tuyến tới một NAT gateway (`nat-xxxxxxxxxx`) gắn với một public subnet. Nghĩa là subnet đó là private subnet truy cập được internet qua NAT gateway.

     > **Lưu ý**
     >
     > Nếu subnet có IPv6 CIDR block, route table cũng phải định tuyến traffic IPv6 hướng ra internet (`::/0`) tới một egress-only internet gateway (`eigw-xxxxxxxxxx`). Nếu subnet không có IPv6 CIDR block, bạn chỉ thấy route IPv4 (`0.0.0.0/0`).

     **Ví dụ route table của private subnet**

     ![Route table của private subnet với route tới NAT gateway.](https://docs.aws.amazon.com/lambda/latest/dg/images/routes-private.png)

5. Lặp lại bước trước cho tới khi bạn đã xem từng route table gắn với một subnet trong VPC, và xác nhận bạn có một route table với internet gateway và một route table với NAT gateway.

   Nếu bạn không có hai route table, một có route tới internet gateway và một có route tới NAT gateway, làm theo các bước sau để tạo các tài nguyên và mục route table còn thiếu.

### 2.2 Tạo route table

Làm theo các bước sau để tạo một route table và gắn nó với một subnet.

**Để tạo custom route table bằng Amazon VPC console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
2. Trong khung điều hướng, chọn **Route tables**.
3. Chọn **Create route table**.
4. (Tùy chọn) Ở **Name**, nhập tên cho route table.
5. Ở **VPC**, chọn VPC của bạn.
6. (Tùy chọn) Để thêm tag, chọn **Add new tag** rồi nhập tag key và tag value.
7. Chọn **Create route table**.
8. Trên tab **Subnet associations**, chọn **Edit subnet associations**.

   ![Tab Subnet associations của route table.](https://docs.aws.amazon.com/lambda/latest/dg/images/route-table-subnet.png)

9. Chọn check box của subnet cần gắn với route table.
10. Chọn **Save associations**.

### 2.3 Tạo internet gateway

Làm theo các bước sau để tạo một internet gateway, gắn nó vào VPC và thêm nó vào route table của public subnet.

**Để tạo internet gateway**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
2. Trong khung điều hướng, chọn **Internet gateways**.
3. Chọn **Create internet gateway**.
4. (Tùy chọn) Nhập tên cho internet gateway.
5. (Tùy chọn) Để thêm tag, chọn **Add new tag** rồi nhập key và value của tag.
6. Chọn **Create internet gateway**.
7. Chọn **Attach to a VPC** từ banner ở đầu màn hình, chọn một VPC có sẵn, rồi chọn **Attach internet gateway**.

   ![Gắn internet gateway vào VPC.](https://docs.aws.amazon.com/lambda/latest/dg/images/igw-attach-vpc.png)

8. Chọn **VPC ID**.

   ![Trang chi tiết internet gateway.](https://docs.aws.amazon.com/lambda/latest/dg/images/igw-subnet-1.png)

9. Chọn **VPC ID** lần nữa để mở trang chi tiết VPC.

   ![Danh sách VPC đã lọc trong Amazon VPC Console.](https://docs.aws.amazon.com/lambda/latest/dg/images/igw-your-vpcs.png)

10. Cuộn xuống mục **Resource map** rồi chọn một subnet. Chi tiết subnet hiển thị trong một tab mới.

    ![Resource map trong VPC console với danh sách subnet.](https://docs.aws.amazon.com/lambda/latest/dg/images/vpc-subnets.png)

11. Chọn link dưới **Route table**.

    ![Link tới route table trên trang chi tiết subnet.](https://docs.aws.amazon.com/lambda/latest/dg/images/subnet-route-table.png)

12. Chọn **Route table ID** để mở trang chi tiết route table.

    ![Danh sách route table đã lọc.](https://docs.aws.amazon.com/lambda/latest/dg/images/route-table-id.png)

13. Dưới **Routes**, chọn **Edit routes**.

    ![Danh sách route với nút Edit routes.](https://docs.aws.amazon.com/lambda/latest/dg/images/edit-routes.png)

14. Chọn **Add route**, rồi nhập `0.0.0.0/0` vào ô **Destination**.

    ![Thêm destination cho route mới.](https://docs.aws.amazon.com/lambda/latest/dg/images/create-route-1.png)

15. Ở **Target**, chọn **Internet gateway**, rồi chọn internet gateway bạn đã tạo trước đó. Nếu subnet có IPv6 CIDR block, bạn cũng phải thêm route cho `::/0` tới cùng internet gateway đó.

    ![Thêm target cho route mới.](https://docs.aws.amazon.com/lambda/latest/dg/images/create-route-2.png)

16. Chọn **Save changes**.

### 2.4 Tạo NAT gateway

Làm theo các bước sau để tạo một NAT gateway, gắn nó với một public subnet, rồi thêm nó vào route table của private subnet.

**Để tạo NAT gateway và gắn nó với public subnet**

1. Trong khung điều hướng, chọn **NAT gateways**.
2. Chọn **Create NAT gateway**.
3. (Tùy chọn) Nhập tên cho NAT gateway.
4. Ở **Subnet**, chọn một public subnet trong VPC. (Public subnet là subnet có route trực tiếp tới internet gateway trong route table của nó.)

   > **Lưu ý**
   >
   > NAT gateway gắn với public subnet, nhưng mục route table nằm ở private subnet.

5. Ở **Elastic IP allocation ID**, chọn một elastic IP address hoặc chọn **Allocate Elastic IP**.
6. Chọn **Create NAT gateway**.

**Để thêm route tới NAT gateway trong route table của private subnet**

1. Trong khung điều hướng, chọn **Subnets**.
2. Chọn một private subnet trong VPC. (Private subnet là subnet không có route tới internet gateway trong route table của nó.)
3. Chọn link dưới **Route table**.

   ![Link tới route table trên trang chi tiết subnet.](https://docs.aws.amazon.com/lambda/latest/dg/images/subnet-route-table.png)

4. Chọn **Route table ID** để mở trang chi tiết route table.

   ![Danh sách route table đã lọc.](https://docs.aws.amazon.com/lambda/latest/dg/images/route-table-id.png)

5. Cuộn xuống và chọn tab **Routes**, rồi chọn **Edit routes**.

   ![Tab Routes trên trang chi tiết route table.](https://docs.aws.amazon.com/lambda/latest/dg/images/route-table-edit-routes.png)

6. Chọn **Add route**, rồi nhập `0.0.0.0/0` vào ô **Destination**.

   ![Thêm destination cho route mới.](https://docs.aws.amazon.com/lambda/latest/dg/images/create-route-1.png)

7. Ở **Target**, chọn **NAT gateway**, rồi chọn NAT gateway bạn đã tạo trước đó.

   ![Thêm target cho route mới.](https://docs.aws.amazon.com/lambda/latest/dg/images/create-route-nat.png)

8. Chọn **Save changes**.

### 2.5 Tạo egress-only internet gateway (chỉ IPv6)

Làm theo các bước sau để tạo một egress-only internet gateway và thêm nó vào route table của private subnet.

**Để tạo egress-only internet gateway**

1. Trong khung điều hướng, chọn **Egress-only internet gateways**.
2. Chọn **Create egress only internet gateway**.
3. (Tùy chọn) Nhập tên.
4. Chọn VPC để tạo egress-only internet gateway trong đó.
5. Chọn **Create egress only internet gateway**.
6. Chọn link dưới **Attached VPC ID**.

   ![Trang chi tiết egress-only internet gateway.](https://docs.aws.amazon.com/lambda/latest/dg/images/eigw-details.png)

7. Chọn link dưới **VPC ID** để mở trang chi tiết VPC.
8. Cuộn xuống mục **Resource map** rồi chọn một private subnet. (Private subnet là subnet không có route tới internet gateway trong route table của nó.) Chi tiết subnet hiển thị trong một tab mới.

   ![Resource map trong VPC console với danh sách subnet.](https://docs.aws.amazon.com/lambda/latest/dg/images/vpc-subnet-private.png)

9. Chọn link dưới **Route table**.

   ![Link tới route table trên trang chi tiết subnet.](https://docs.aws.amazon.com/lambda/latest/dg/images/private-subnet-route-table.png)

10. Chọn **Route table ID** để mở trang chi tiết route table.

    ![Danh sách route table đã lọc.](https://docs.aws.amazon.com/lambda/latest/dg/images/route-table-id.png)

11. Dưới **Routes**, chọn **Edit routes**.

    ![Danh sách route với nút Edit routes.](https://docs.aws.amazon.com/lambda/latest/dg/images/edit-routes.png)

12. Chọn **Add route**, rồi nhập `::/0` vào ô **Destination**.

    ![Thêm destination cho route mới.](https://docs.aws.amazon.com/lambda/latest/dg/images/create-route-1.png)

13. Ở **Target**, chọn **Egress Only Internet Gateway**, rồi chọn gateway bạn đã tạo trước đó.

    ![Thêm target cho route mới.](https://docs.aws.amazon.com/lambda/latest/dg/images/eigw-route.png)

14. Chọn **Save changes**.

### 2.6 Cấu hình Lambda function

Nội dung giống hệt [mục 1.2](#12-cấu-hình-lambda-function).

### 2.7 Test function

Nội dung giống hệt [mục 1.3](#13-test-function).
