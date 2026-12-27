# Flow log files

> Nguồn: **Amazon VPC User Guide — Flow log files**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-s3-path.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

VPC Flow Logs thu thập dữ liệu về IP traffic đi tới và đi từ VPC thành các log record, tổng hợp các record đó thành log file, rồi publish các log file tới Amazon S3 bucket theo chu kỳ 5 phút. Có thể có nhiều file được publish, và mỗi log file có thể chứa một phần hoặc toàn bộ flow log record của IP traffic được ghi trong 5 phút trước đó.

Trong Amazon S3, field **Last modified** của flow log file cho biết ngày giờ file được upload lên Amazon S3 bucket. Thời điểm này muộn hơn timestamp trong tên file, và chênh lệch bằng khoảng thời gian cần để upload file lên Amazon S3 bucket.

**Định dạng log file**

Bạn có thể chỉ định một trong các định dạng sau cho log file. Mỗi file được nén thành một file Gzip duy nhất.

- **Text** – Plain text. Đây là định dạng mặc định.
- **Parquet** – Apache Parquet là định dạng dữ liệu theo cột. Truy vấn trên dữ liệu ở định dạng Parquet nhanh hơn 10 đến 100 lần so với truy vấn trên dữ liệu plain text. Dữ liệu ở định dạng Parquet nén Gzip chiếm ít hơn 20 phần trăm dung lượng lưu trữ so với plain text nén Gzip.

> **Lưu ý**
>
> Nếu dữ liệu ở định dạng Parquet nén Gzip ít hơn 100 KB mỗi aggregation period, lưu dữ liệu ở định dạng Parquet có thể chiếm nhiều dung lượng hơn plain text nén Gzip, do yêu cầu bộ nhớ của file Parquet.

**Tùy chọn log file**

Bạn có thể tùy chọn chỉ định các mục sau.

- **Hive-compatible S3 prefixes** – Bật các prefix tương thích Hive thay vì phải import partition vào các công cụ tương thích Hive. Trước khi chạy truy vấn, dùng lệnh **MSCK REPAIR TABLE**.
- **Hourly partitions** – Nếu có lượng log lớn và thường truy vấn theo một giờ cụ thể, bạn có thể có kết quả nhanh hơn và tiết kiệm chi phí truy vấn bằng cách chia partition log theo giờ.

**Cấu trúc S3 bucket của log file**

Log file được lưu vào Amazon S3 bucket đã chỉ định theo một cấu trúc thư mục dựa trên ID của flow log, Region, ngày tạo và các tùy chọn đích.

Mặc định, các file được phân phối tới vị trí sau.

```
bucket-and-optional-prefix/AWSLogs/account_id/vpcflowlogs/region/year/month/day/
```

Nếu bạn bật Hive-compatible S3 prefixes, các file được phân phối tới vị trí sau.

```
bucket-and-optional-prefix/AWSLogs/aws-account-id=account_id/aws-service=vpcflowlogs/aws-region=region/year=year/month=month/day=day/
```

Nếu bạn bật hourly partitions, các file được phân phối tới vị trí sau.

```
bucket-and-optional-prefix/AWSLogs/account_id/vpcflowlogs/region/year/month/day/hour/
```

Nếu bạn bật partition tương thích Hive và chia partition flow log theo giờ, các file được phân phối tới vị trí sau.

```
bucket-and-optional-prefix/AWSLogs/aws-account-id=account_id/aws-service=vpcflowlogs/aws-region=region/year=year/month=month/day=day/hour=hour/
```

**Tên log file**

Tên của log file dựa trên flow log ID, Region và ngày giờ tạo. Tên file dùng định dạng sau.

```
aws_account_id_vpcflowlogs_region_flow_log_id_YYYYMMDDTHHmmZ_hash.log.gz
```

Sau đây là ví dụ về log file của một flow log do tài khoản AWS 123456789012 tạo, cho một tài nguyên ở Region us-east-1, vào ngày 20 tháng 6, 2018 lúc 16:20 UTC. File chứa các flow log record có thời điểm kết thúc từ 16:20:00 đến 16:24:59.

```
123456789012_vpcflowlogs_us-east-1_fl-1234abcd_20180620T1620Z_fe123456.log.gz
```
