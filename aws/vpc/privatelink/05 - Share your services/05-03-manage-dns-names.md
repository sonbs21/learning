# Manage DNS names for VPC endpoint services

> Nguồn: **AWS PrivateLink Guide — Manage DNS names for VPC endpoint services**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/manage-dns-names.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xác minh quyền sở hữu domain](#1-xác-minh-quyền-sở-hữu-domain)
2. [Lấy name và value](#2-lấy-name-và-value)
3. [Thêm TXT record vào DNS server của domain](#3-thêm-txt-record-vào-dns-server-của-domain)
4. [Kiểm tra TXT record đã được công bố chưa](#4-kiểm-tra-txt-record-đã-được-công-bố-chưa)
5. [Khắc phục sự cố xác minh domain](#5-khắc-phục-sự-cố-xác-minh-domain)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Service provider có thể cấu hình private DNS name cho endpoint service của mình. Giả sử một service provider cung cấp dịch vụ vừa qua một public endpoint vừa dưới dạng endpoint service. Nếu service provider dùng tên DNS của public endpoint làm private DNS name của endpoint service, service consumer có thể truy cập public endpoint hoặc endpoint service bằng cùng một ứng dụng client mà không phải sửa đổi. Nếu request đến từ service consumer VPC, các private DNS server phân giải tên DNS thành địa chỉ IP của các endpoint network interface. Nếu không, các public DNS server phân giải tên DNS thành public endpoint.

Trước khi cấu hình được private DNS name cho endpoint service, bạn phải chứng minh mình sở hữu domain bằng cách thực hiện kiểm tra xác minh quyền sở hữu domain.

**Các lưu ý**

- Một endpoint service chỉ có thể có một private DNS name.
- Khi consumer tạo một interface endpoint để kết nối tới dịch vụ của bạn, AWS tạo một private hosted zone và liên kết nó với service consumer VPC. AWS tạo một CNAME record trong private hosted zone, ánh xạ private DNS name của endpoint service tới tên DNS Regional của VPC endpoint. Khi consumer gửi request tới tên DNS công khai của dịch vụ, các private DNS server phân giải request thành địa chỉ IP của các endpoint network interface.
- Để xác minh một domain, bạn phải có public hostname hoặc public DNS provider.
- Bạn có thể xác minh domain của một subdomain. Ví dụ, bạn có thể xác minh *example.com* thay vì *a.example.com*. Mỗi DNS label có thể dài tối đa 63 ký tự và toàn bộ tên miền không được vượt quá tổng độ dài 255 ký tự.

  Nếu bạn thêm một subdomain khác, bạn phải xác minh subdomain đó, hoặc domain. Ví dụ, giả sử bạn đã có *a.example.com* và đã xác minh *example.com*. Giờ bạn thêm *b.example.com* làm private DNS name. Bạn phải xác minh *example.com* hoặc *b.example.com* trước khi service consumer dùng được tên này.
- Private DNS name không được hỗ trợ cho Gateway Load Balancer endpoint.

---

<a id="verify-domain-ownership"></a>

## 1. Xác minh quyền sở hữu domain

**📘 Theo docs AWS**

Domain của bạn gắn với một tập các record domain name service (DNS) mà bạn quản lý qua DNS provider. TXT record là một loại DNS record cung cấp thông tin bổ sung về domain. Nó gồm một name và một value. Trong quy trình xác minh, bạn phải thêm một TXT record vào DNS server của public domain.

Việc xác minh quyền sở hữu domain hoàn tất khi AWS phát hiện có TXT record trong thiết lập DNS của domain.

Sau khi thêm record, bạn có thể kiểm tra trạng thái của quy trình xác minh domain bằng Amazon VPC console. Trong navigation pane, chọn **Endpoint services**. Chọn endpoint service và kiểm tra giá trị của **Domain verification status** ở tab **Details**. Nếu việc xác minh domain đang chờ, đợi vài phút rồi làm mới màn hình. Nếu cần, bạn có thể khởi tạo quy trình xác minh thủ công. Chọn **Actions**, **Verify domain ownership for private DNS name**.

Private DNS name sẵn sàng cho service consumer dùng khi trạng thái xác minh là **verified**. Nếu trạng thái xác minh thay đổi, các connection request mới bị từ chối nhưng các kết nối hiện có không bị ảnh hưởng.

Nếu trạng thái xác minh là **failed**, xem [Khắc phục sự cố xác minh domain](#troubleshoot-domain-verification).

**💡 Giải thích thêm**

- Ý tưởng của việc xác minh: chỉ **chủ domain** mới thêm được record vào DNS của domain. AWS đưa một chuỗi, bạn đặt chuỗi đó vào DNS, AWS thấy đúng thì tin bạn là chủ.

---

<a id="get-name-and-value"></a>

## 2. Lấy name và value

**📘 Theo docs AWS**

AWS cung cấp cho bạn name và value để dùng trong TXT record. Ví dụ, thông tin này có trong AWS Management Console. Chọn endpoint service và xem **Domain verification name** và **Domain verification value** ở tab **Details** của endpoint service. Bạn cũng có thể dùng lệnh AWS CLI [describe-vpc-endpoint-service-configurations](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-vpc-endpoint-service-configurations.html) sau để lấy thông tin về cấu hình private DNS name của endpoint service được chỉ định.

```
aws ec2 describe-vpc-endpoint-service-configurations \
    --service-ids vpce-svc-071afff70666e61e0 \
    --query ServiceConfigurations[*].PrivateDnsNameConfiguration
```

Dưới đây là output ví dụ. Bạn sẽ dùng `Value` và `Name` khi tạo TXT record.

```json
[
    {
        "State": "pendingVerification",
        "Type": "TXT",
        "Value": "vpce:l6p0ERxlTt45jevFwOCp",
        "Name": "_6e86v84tqgqubxbwii1m"
    }
]
```

Ví dụ, giả sử tên miền của bạn là *example.com*, còn `Value` và `Name` như trong output ví dụ ở trên. Bảng sau là một ví dụ về các thiết lập TXT record.

| Name | Type | Value |
| --- | --- | --- |
| \_6e86v84tqgqubxbwii1m.example.com | TXT | vpce:l6p0ERxlTt45jevFwOCp |

AWS gợi ý dùng `Name` làm subdomain của record vì tên miền gốc có thể đã được dùng. Tuy nhiên, nếu DNS provider của bạn không cho phép tên DNS record chứa dấu gạch dưới, bạn có thể bỏ "\_6e86v84tqgqubxbwii1m" và chỉ dùng "example.com" trong TXT record.

Sau khi AWS xác minh "\_6e86v84tqgqubxbwii1m.example.com", service consumer có thể dùng "example.com" hoặc một subdomain (ví dụ, "service.example.com" hoặc "my.service.example.com").

---

<a id="add-txt-record-to-dns-server"></a>

## 3. Thêm TXT record vào DNS server của domain

**📘 Theo docs AWS**

Quy trình thêm TXT record vào DNS server của domain phụ thuộc vào bên cung cấp dịch vụ DNS cho bạn. DNS provider của bạn có thể là Amazon Route 53 hoặc một nhà đăng ký tên miền khác.

<a id="add-txt-record-route53"></a>

### 3.1. Amazon Route 53

Tạo một record cho public hosted zone của bạn bằng simple routing policy. Dùng các giá trị sau:

- Với **Record name**, nhập domain hoặc subdomain.
- Với **Record type**, chọn **TXT**.
- Với **Value/Route traffic to**, nhập domain verification value.
- Với **TTL (seconds)**, nhập **1800**.

Để biết thêm thông tin, xem [Create records using the console](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/resource-record-sets-creating.html) trong *Amazon Route 53 Developer Guide*.

<a id="add-txt-record-general"></a>

### 3.2. Quy trình chung

Vào website của DNS provider và đăng nhập tài khoản. Tìm trang cập nhật DNS record cho domain. Thêm một TXT record với name và value mà AWS đã cung cấp. Có thể mất tới 48 giờ để các cập nhật DNS record có hiệu lực, nhưng chúng thường có hiệu lực sớm hơn nhiều.

Để có hướng dẫn cụ thể hơn, tham khảo tài liệu của DNS provider. Bảng sau cung cấp link tới tài liệu của một số DNS provider phổ biến. Danh sách này không nhằm mục đích đầy đủ, cũng không phải là khuyến nghị về sản phẩm hay dịch vụ của các công ty này.

| DNS/Hosting provider | Link tài liệu |
| --- | --- |
| GoDaddy | [Add a TXT record](https://www.godaddy.com/help/add-a-txt-record-19232) |
| Dreamhost | [Adding custom DNS records](https://help.dreamhost.com/hc/en-us/articles/360035516812-Adding-custom-DNS-records) |
| Cloudflare | [Manage DNS records](https://developers.cloudflare.com/dns/manage-dns-records/how-to/create-dns-records/) |
| HostGator | [Manage DNS Records with HostGator/eNom](https://www.hostgator.com/help/article/manage-dns-records-with-hostgatorenom) |
| Namecheap | [How do I add TXT/SPF/DKIM/DMARC records for my domain?](https://www.namecheap.com/support/knowledgebase/article.aspx/317/2237/how-do-i-add-txtspfdkimdmarc-records-for-my-domain/) |
| Names.co.uk | [Changing your domain's DNS settings](https://www.names.co.uk/support/articles/changing-your-domains-dns-settings/) |
| Wix | [Adding or Updating TXT Records in Your Wix Account](https://support.wix.com/en/article/adding-or-updating-txt-records-in-your-wix-account) |

---

<a id="verify-txt-record-publication"></a>

## 4. Kiểm tra TXT record đã được công bố chưa

**📘 Theo docs AWS**

Bạn có thể xác minh rằng TXT record dùng để xác minh quyền sở hữu domain của private DNS name đã được công bố đúng trên DNS server bằng các bước sau. Bạn sẽ chạy lệnh **nslookup**, có trên Windows và Linux.

Bạn sẽ truy vấn các DNS server phục vụ domain của mình, vì các server đó chứa thông tin mới nhất về domain. Thông tin domain cần thời gian để lan truyền tới các DNS server khác.

**Để xác minh TXT record đã được công bố trên DNS server**

1. Tìm các name server của domain bằng lệnh sau.

   ```
   nslookup -type=NS example.com
   ```

   Output liệt kê các name server phục vụ domain. Bạn sẽ truy vấn một trong các server này ở bước tiếp theo.

1. Xác minh TXT record được công bố đúng bằng lệnh sau, trong đó *name_server* là một trong các name server bạn tìm được ở bước trước.

   ```
   nslookup -type=TXT  _6e86v84tqgqubxbwii1m.example.com name_server
   ```

1. Trong output của bước trước, xác minh rằng chuỗi theo sau `text =` khớp với giá trị TXT.

   Trong ví dụ này, nếu record được công bố đúng, output có nội dung sau.

   ```
   1. _6e86v84tqgqubxbwii1m.example.com text = "vpce:l6p0ERxlTt45jevFwOCp"
   ```

---

<a id="troubleshoot-domain-verification"></a>

## 5. Khắc phục sự cố xác minh domain

**📘 Theo docs AWS**

Nếu quy trình xác minh domain thất bại, thông tin sau có thể giúp bạn khắc phục.

- Kiểm tra DNS provider có cho phép dấu gạch dưới trong tên TXT record hay không. Nếu DNS provider không cho phép dấu gạch dưới, bạn có thể bỏ domain verification name (ví dụ, "\_6e86v84tqgqubxbwii1m") khỏi TXT record.
- Kiểm tra DNS provider có nối thêm tên miền vào cuối TXT record hay không. Một số DNS provider tự động nối tên miền của bạn vào tên thuộc tính của TXT record. Để tránh tên miền bị lặp như vậy, thêm dấu chấm vào cuối tên miền khi tạo TXT record. Dấu chấm này báo cho DNS provider rằng không cần nối tên miền vào TXT record.
- Kiểm tra DNS provider có đổi giá trị DNS record thành toàn chữ thường hay không. AWS chỉ xác minh domain khi có một verification record có giá trị thuộc tính khớp chính xác với giá trị AWS đã cung cấp. Nếu DNS provider đã đổi giá trị TXT record thành toàn chữ thường, liên hệ họ để được hỗ trợ.
- Bạn có thể phải xác minh domain nhiều lần vì đang hỗ trợ nhiều Region hoặc nhiều tài khoản AWS. Nếu DNS provider không cho phép có nhiều TXT record cùng tên thuộc tính, kiểm tra xem DNS provider có cho phép gán nhiều giá trị thuộc tính cho cùng một TXT record hay không. Ví dụ, nếu DNS của bạn do Amazon Route 53 quản lý, bạn có thể dùng quy trình sau.
  1. Trong Route 53 console, chọn TXT record bạn đã tạo khi xác minh domain ở Region đầu tiên.
  1. Với **Value**, tới cuối giá trị thuộc tính hiện có rồi nhấn Enter.
  1. Thêm giá trị thuộc tính cho Region bổ sung, rồi lưu record set.

  Nếu DNS provider không cho phép gán nhiều giá trị cho cùng một TXT record, bạn có thể xác minh domain một lần với giá trị nằm trong tên thuộc tính của TXT record, và một lần nữa với giá trị được bỏ khỏi tên thuộc tính. Tuy nhiên, bạn chỉ có thể xác minh cùng một domain hai lần.
