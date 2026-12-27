# Resource configuration for VPC resources

> Nguồn: **AWS PrivateLink Guide — Resource configuration for VPC resources**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/resource-configuration.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các loại resource configuration](#1-các-loại-resource-configuration)
2. [Resource gateway](#2-resource-gateway)
3. [Tên miền tùy chỉnh cho resource provider](#3-tên-miền-tùy-chỉnh-cho-resource-provider)
4. [Tên miền tùy chỉnh cho resource consumer](#4-tên-miền-tùy-chỉnh-cho-resource-consumer)
5. [Tên miền tùy chỉnh cho chủ sở hữu service network](#5-tên-miền-tùy-chỉnh-cho-chủ-sở-hữu-service-network)
6. [Định nghĩa tài nguyên](#6-định-nghĩa-tài-nguyên)
7. [Protocol](#7-protocol)
8. [Port range](#8-port-range)
9. [Truy cập tài nguyên](#9-truy-cập-tài-nguyên)
10. [Liên kết với loại service network](#10-liên-kết-với-loại-service-network)
11. [Các loại service network](#11-các-loại-service-network)
12. [Share resource configuration qua AWS RAM](#12-share-resource-configuration-qua-aws-ram)
13. [Giám sát](#13-giám-sát)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Resource configuration đại diện cho một tài nguyên riêng lẻ, một nhóm tài nguyên, hoặc một danh sách CIDR range mà bạn muốn cho client ở các VPC và tài khoản khác truy cập. Bằng cách định nghĩa một resource configuration, bạn có thể cho phép kết nối mạng riêng tư, an toàn, một chiều tới các tài nguyên trong VPC của bạn từ client ở các VPC và tài khoản khác. Một resource configuration được liên kết với một resource gateway, và nhận lưu lượng qua gateway đó.

**Các chủ đề**

- [Create a resource configuration](10-01-create-resource-configuration.md)
- [Manage associations](10-02-resource-configuration-associations.md)

---

<a id="resource-configuration-types"></a>

## 1. Các loại resource configuration

**📘 Theo docs AWS**

Resource configuration có thể thuộc một trong nhiều loại. Các loại khác nhau giúp đại diện cho những kiểu tài nguyên khác nhau. Các loại gồm:

- **Single resource configuration**: Một địa chỉ IP hoặc một tên miền. Có thể được share độc lập.
- **Group resource configuration**: Một tập hợp các child resource configuration. Có thể được share độc lập.
- **Child resource configuration**: Một thành viên của Group resource configuration. Nó đại diện cho một địa chỉ IP hoặc một tên miền. Nó không thể được share độc lập, chỉ có thể được share như một phần của group. Nó có thể được thêm vào và gỡ khỏi group một cách liền mạch. Khi được thêm, nó tự động truy cập được với những ai truy cập được group.
- **ARN resource configuration**: Một loại tài nguyên được hỗ trợ, do một dịch vụ AWS provision. Ví dụ, một database Amazon RDS. Các child resource configuration được AWS quản lý tự động. Có thể được share độc lập.
- **CIDR resource configuration**: Một danh sách CIDR range. Có thể được share độc lập.

---

<a id="resource-gateway"></a>

## 2. Resource gateway

**📘 Theo docs AWS**

Một resource configuration được liên kết với một resource gateway. Resource gateway là một tập các ENI đóng vai trò điểm đi vào VPC chứa tài nguyên. Nhiều resource configuration có thể liên kết với cùng một resource gateway. Khi client ở các VPC hoặc tài khoản khác truy cập một tài nguyên trong VPC của bạn, tài nguyên đó thấy lưu lượng đến cục bộ từ resource gateway trong VPC đó.

---

<a id="custom-domain-name-resource-providers"></a>

## 3. Tên miền tùy chỉnh cho resource provider

**📘 Theo docs AWS**

Resource provider có thể gắn một tên miền tùy chỉnh vào resource configuration, chẳng hạn `example.com`, để resource consumer dùng khi truy cập resource configuration. Tên miền tùy chỉnh có thể do resource provider sở hữu và xác minh, hoặc có thể là domain của bên thứ ba hay của AWS. Resource provider có thể dùng resource configuration để share cache cluster và Kafka cluster, các ứng dụng dựa trên TLS, hoặc các tài nguyên AWS khác.

Các lưu ý sau áp dụng cho provider của resource configuration:

- Một resource configuration chỉ có thể có một domain tùy chỉnh.
- Không thể thay đổi tên miền tùy chỉnh của một resource configuration.
- Mọi consumer của resource configuration đều thấy tên miền tùy chỉnh.
- Bạn có thể xác minh tên miền tùy chỉnh bằng quy trình xác minh tên miền trong VPC Lattice. Để biết thêm thông tin, xem [https://docs.aws.amazon.com/vpc-lattice/latest/ug/create-and-verify.html](https://docs.aws.amazon.com/vpc-lattice/latest/ug/create-and-verify.html).
- Với resource configuration loại group và child, trước hết bạn phải chỉ định một group domain trên group resource configuration. Sau đó, các child resource configuration có thể có domain tùy chỉnh là subdomain của group domain. Nếu group không có group domain, bạn có thể dùng bất kỳ tên miền tùy chỉnh nào cho child, nhưng VPC Lattice sẽ không provision hosted zone nào cho các tên miền của child trong VPC của resource consumer.
- Tên miền tùy chỉnh không được hỗ trợ cho CIDR resource configuration.

---

<a id="custom-domain-name-resource-consumers"></a>

## 4. Tên miền tùy chỉnh cho resource consumer

**📘 Theo docs AWS**

Khi resource consumer bật kết nối tới một resource configuration có tên miền tùy chỉnh, họ có thể cho phép VPC Lattice quản lý một Route 53 private hosted zone trong VPC của mình. Resource consumer có các tùy chọn chi tiết để quyết định cho phép VPC Lattice quản lý private hosted zone cho những domain nào.

Resource consumer có thể đặt tham số `private-dns-enabled` khi bật kết nối tới resource configuration qua resource endpoint, service network endpoint hoặc service network VPC association. Cùng với tham số `private-dns-enabled`, consumer có thể dùng các DNS option để chỉ định những domain mà họ muốn VPC Lattice quản lý private hosted zone. Consumer có thể chọn một trong các private DNS preference sau:

- **`ALL_DOMAINS`**: VPC Lattice provision private hosted zone cho mọi tên miền tùy chỉnh.
- **`VERIFIED_DOMAINS_ONLY`**: VPC Lattice chỉ provision private hosted zone nếu tên miền tùy chỉnh đã được provider xác minh.
- **`VERIFIED_DOMAINS_AND_SPECIFIED_DOMAINS`**: VPC Lattice provision private hosted zone cho mọi tên miền tùy chỉnh đã xác minh và các tên miền khác mà resource consumer chỉ định. Resource consumer chỉ định các tên miền trong tham số `private DNS specified domains`.
- **`SPECIFIED_DOMAINS_ONLY`**: VPC Lattice provision private hosted zone cho các tên miền do resource consumer chỉ định. Resource consumer chỉ định các tên miền trong tham số `private DNS specified domains`.

Khi bạn bật private DNS, VPC Lattice tạo một private hosted zone trong VPC của bạn cho tên miền tùy chỉnh gắn với resource configuration. Mặc định, private DNS preference được đặt là `VERIFIED_DOMAINS_ONLY`. Điều này nghĩa là private hosted zone chỉ được tạo nếu tên miền tùy chỉnh đã được resource provider xác minh. Nếu bạn đặt private DNS preference là `ALL_DOMAINS` hoặc `SPECIFIED_DOMAINS_ONLY` thì VPC Lattice tạo private hosted zone bất kể trạng thái xác minh của tên miền tùy chỉnh. Khi một private hosted zone được tạo cho một domain, mọi lưu lượng tới domain đó từ VPC của bạn được định tuyến qua VPC Lattice. AWS khuyến nghị chỉ dùng các preference `ALL_DOMAINS`, `VERIFIED_DOMAINS_AND_SPECIFIED_DOMAINS` hoặc `SPECIFIED_DOMAINS_ONLY` khi bạn muốn lưu lượng tới các tên miền tùy chỉnh này đi qua VPC Lattice.

AWS khuyến nghị resource consumer đặt private DNS preference là `VERIFIED_DOMAINS_ONLY`. Điều này giúp consumer siết chặt phạm vi bảo mật, bằng cách chỉ cho phép VPC Lattice provision private hosted zone cho các domain đã xác minh trong tài khoản của resource consumer.

Để chọn các domain trong private DNS specified domains, resource consumer có thể nhập một tên miền đầy đủ, chẳng hạn `my.example.com`, hoặc dùng wildcard như `*.example.com`.

Private DNS preference và các domain được chỉ định không áp dụng cho resource configuration loại ARN. Khi private DNS được bật trên resource endpoint, service network endpoint hoặc service network VPC association, VPC Lattice tạo private hosted zone cho ARN resource configuration dù preference được đặt là gì.

Các lưu ý sau áp dụng cho consumer của resource configuration:

- Bạn có thể bật hoặc tắt private DNS sau khi tạo endpoint hoặc VPC association. Thay đổi chỉ áp dụng cho các resource configuration được kết nối sau đó. Trước khi bật private DNS, bật các thuộc tính `enableDnsHostnames` và `enableDnsSupport` cho VPC. VPC Lattice không kiểm tra các thuộc tính này khi bạn cập nhật endpoint hoặc VPC association, nên việc cập nhật vẫn thành công, nhưng các tên không phân giải được cho tới khi cả hai thuộc tính được bật. Để biết thêm thông tin, xem [Cập nhật thiết lập private DNS](#update-private-dns-settings).
- Để VPC Lattice tạo private hosted zone cho một resource configuration trong VPC của bạn, private DNS phải được bật trên cả service network resource association lẫn service network endpoint hoặc service network VPC association kết nối VPC của bạn. Service network resource association có thể tắt private DNS cho resource configuration của nó, nhưng không thể bật. Resource configuration loại ARN là ngoại lệ: service network resource association của chúng luôn bật private DNS, nên private DNS trên service network endpoint hoặc service network VPC association là yếu tố quyết định. Để biết thêm thông tin, xem [Tên miền tùy chỉnh cho chủ sở hữu service network](#resource-configuration-custom-domain-name-service-network-owners).

Với các resource configuration là domain-name target, mục private hosted zone không được tạo nếu những điều sau đúng:

- Resource gateway nằm trong cùng VPC với service network VPC endpoint/service network VPC association.
- DNS resolution được đặt là IN\_VPC trên resource gateway.
- Tên miền tùy chỉnh hoặc group domain trùng với, hoặc là domain cấp cao hơn của, domain-name target.

Với resource configuration loại ARN, VPC Lattice không tạo mục private hosted zone nếu điều sau đúng:

- Resource gateway nằm trong cùng VPC với resource endpoint, service network endpoint hoặc service network VPC association.

<a id="update-private-dns-settings"></a>

### 4.1. Cập nhật thiết lập private DNS

Sau khi tạo một resource VPC endpoint, service-network VPC endpoint hoặc service network VPC association, bạn có thể bật hoặc tắt private DNS, đổi private DNS preference và đổi các private DNS specified domain của nó. Để cập nhật resource VPC endpoint hoặc service-network VPC endpoint, dùng lệnh `modify-vpc-endpoint`. Để cập nhật service network VPC association, dùng lệnh `update-service-network-vpc-association`.

Thiết lập mới chỉ áp dụng cho các resource configuration được kết nối sau khi bạn thay đổi. Các resource configuration đã kết nối vẫn tiếp tục hoạt động, và DNS record hiện có của chúng không đổi. Để áp dụng thiết lập mới cho một resource configuration đã kết nối, hãy kết nối lại nó: xóa rồi tạo lại endpoint hoặc VPC association; hoặc, với service network, chủ sở hữu service network có thể gỡ resource configuration khỏi service network rồi thêm lại. Cả hai cách đều làm gián đoạn kết nối tới resource configuration. Với resource VPC endpoint tới một single resource configuration, việc cập nhật không có hiệu lực, nên hãy tạo lại endpoint với thiết lập bạn muốn. Với resource VPC endpoint tới một group resource configuration, mỗi child resource configuration được thêm vào group sau đó dùng thiết lập hiện tại của endpoint.

Cập nhật cho resource VPC endpoint hoặc service-network VPC endpoint được áp dụng ngay trong lời gọi. Cập nhật cho service network VPC association là bất đồng bộ, và trạng thái của association là `UPDATE_IN_PROGRESS` cho tới khi cập nhật hoàn tất. Bạn có thể cập nhật security group và thiết lập private DNS trong cùng một request.

Khi bạn cập nhật resource VPC endpoint hoặc service-network VPC endpoint, các DNS option bạn bỏ trống không thay đổi, trừ các ngoại lệ sau. Nếu bạn chỉ định private DNS preference mà không có specified domain, danh sách specified domain bị xóa. Nếu bạn chỉ định domain mà không có preference, việc cập nhật không có tác dụng và thiết lập hiện tại được giữ nguyên. Nếu bạn bật private DNS mà không có DNS option, preference được đặt là `VERIFIED_DOMAINS_ONLY` với specified domain là `*`. Nếu bạn tắt private DNS, preference và các specified domain bị xóa.

Với group resource configuration, chỉ định một wildcard cho group domain làm private DNS specified domain, ví dụ, `*.example.com`. Nếu bạn chỉ chỉ định các tên miền của child, hoặc chỉ group domain, VPC Lattice không tạo private DNS record cho group. Với single resource configuration, chỉ định tên miền tùy chỉnh của nó hoặc một wildcard bao gồm tên đó. Một wildcard như `*.example.com` khớp với example.com và mọi tên bên dưới nó.

Một private hosted zone mà VPC Lattice tạo cho một domain sẽ trả lời cho mọi tên bên dưới domain đó trong VPC của bạn. Ví dụ, một private hosted zone cho example.com khiến các tên example.com khác không phân giải được trong VPC đó. Chỉ bật private DNS cho những domain có lưu lượng mà bạn muốn định tuyến qua VPC Lattice.

Không bật private DNS cho một group domain mà bạn không sở hữu, chẳng hạn us-east-1.amazonaws.com. VPC Lattice tạo private hosted zone cho toàn bộ group domain, nên mọi tên khác bên dưới domain đó, bao gồm các AWS service endpoint khác, không còn phân giải được trong VPC của bạn. Một wildcard như \*.us-east-1.amazonaws.com có cùng tác động, vì nó cũng khớp với chính group domain. Để định tuyến lưu lượng của một AWS service endpoint qua VPC Lattice, dùng một single resource configuration có tên miền tùy chỉnh là tên của endpoint đó.

<a id="private-hosted-zone-reuse"></a>

### 4.2. Tái sử dụng private hosted zone

Nếu VPC Lattice đã tạo một private hosted zone trong VPC của bạn cho group domain của một group resource configuration, và bạn kết nối một group resource configuration khác có cùng group domain qua một resource VPC endpoint, service-network VPC endpoint hoặc service network VPC association khác, VPC Lattice tái sử dụng private hosted zone hiện có và thêm vào đó các record cho những child resource configuration mới. VPC Lattice chỉ tạo record cho tên miền của child, không tạo cho chính group domain. Khi đó bạn có thể truy cập nhiều group resource configuration dùng chung một group domain (ví dụ, nhiều group bên dưới example.com) từ cùng một VPC. Việc tái sử dụng chỉ áp dụng cho group resource configuration.

VPC Lattice giữ một private hosted zone dùng chung cho tới khi endpoint hoặc VPC association cuối cùng dùng nó bị xóa. Các record của một kết nối bị gỡ khi resource configuration của nó bị ngắt kết nối hoặc khi kết nối đó bị xóa.

Việc tái sử dụng áp dụng cho các tên miền child khác nhau bên dưới cùng một group domain. Nếu hai endpoint hoặc VPC association trong cùng một VPC cùng giành một tên miền, cái đầu tiên giữ DNS record. Ở kết nối thứ hai, chỉ resource configuration có tên đó thất bại và không tới được, còn các resource configuration khác của nó vẫn hoạt động. Nếu kết nối đang giữ record bị xóa, kết nối kia không tiếp quản record đó. Để lấy được record, tạo lại kết nối kia. Với resource VPC endpoint và service-network VPC endpoint, `describe-vpc-endpoint-associations` hiển thị `PrivateDnsAlreadyExists` cho resource configuration bị thất bại.

Nếu một private hosted zone do bạn sở hữu cho cùng domain đang liên kết với VPC, VPC Lattice báo `PrivateDnsAlreadyExists` cho domain đó và không thay đổi private hosted zone của bạn. Để tiếp tục dùng private hosted zone của riêng bạn, loại domain đó khỏi thiết lập private DNS trước khi kết nối. Sau đó, trong private hosted zone của bạn, tạo một record cho từng resource configuration, ánh xạ tên miền tùy chỉnh của nó (ví dụ, db.example.com) tới tên miền riêng của endpoint mà VPC Lattice sinh ra cho resource configuration đó (ví dụ, `vpce-0123456789abcdef0-snra-0123456789abcdef0.rcfg-0123456789abcdef0.4x5y6z.vpc-lattice-rsc.us-east-1.on.aws`). Nếu không có ánh xạ này, tên miền tùy chỉnh không phân giải tới endpoint. Để tìm các tên miền được sinh ra, dùng lệnh `describe-vpc-endpoint-associations`.

Một private hosted zone có thể chứa tới 10.000 record (quota của Route 53). Với service-network VPC endpoint, con số này tương đương khoảng 1.000 tên miền cho mỗi domain trong một VPC. Con số chính xác phụ thuộc vào số Availability Zone.

Các kết nối đã thất bại với `PrivateDnsAlreadyExists` trước khi có tính năng tái sử dụng sẽ không được thử lại. Để có private DNS cho chúng, tạo lại kết nối.

<a id="differences-between-connection-types"></a>

### 4.3. Khác biệt giữa các loại kết nối

Bạn có thể kết nối tới resource configuration qua resource VPC endpoint, service-network VPC endpoint hoặc service network VPC association. Bảng sau cho thấy chúng khác nhau thế nào khi bạn cập nhật.

| Đặc điểm | Resource VPC endpoint | Service-network VPC endpoint | Service network VPC association |
| --- | --- | --- | --- |
| Kết nối tới | Một resource configuration (single, group hoặc ARN) | Một service network | Một service network |
| API cập nhật | ModifyVpcEndpoint (Amazon EC2) | ModifyVpcEndpoint (Amazon EC2) | UpdateServiceNetworkVpcAssociation (VPC Lattice) |
| Thời điểm cập nhật được áp dụng | Ngay trong lời gọi | Ngay trong lời gọi | Bất đồng bộ. Trạng thái là UPDATE\_IN\_PROGRESS cho tới khi hoàn tất |
| Cập nhật DNS option | --dns-options. Các option bạn bỏ trống không thay đổi, trừ trường hợp preference không kèm specified domain sẽ xóa danh sách domain | Giống resource VPC endpoint | --dns-options cùng với --private-dns-enabled. Các option bỏ trống được đặt lại về mặc định |
| Áp dụng thiết lập DNS mới cho các resource configuration đã kết nối | Single resource configuration: cập nhật không bao giờ được áp dụng, nên hãy tạo lại endpoint. Group: mỗi child được thêm sau đó dùng thiết lập hiện tại của endpoint | Tạo lại endpoint, hoặc chủ sở hữu service network gỡ resource configuration rồi thêm lại | Tạo lại VPC association, hoặc chủ sở hữu service network gỡ resource configuration rồi thêm lại |
| Thiết lập private DNS của chủ sở hữu service network | Không áp dụng (không có service network) | Chỉ có thể tắt private DNS cho một resource configuration, không bao giờ bật được. Không áp dụng cho ARN (Amazon RDS) resource configuration | Giống service-network VPC endpoint |
| Báo xung đột DNS trùng tên | Có: describe-vpc-endpoint-associations hiển thị PrivateDnsAlreadyExists | Có: giống resource VPC endpoint | Hiện chưa báo theo từng tài nguyên. Để kiểm tra, phân giải tên đó từ một instance trong VPC |
| Subnet | Chọn khi tạo | Chọn khi tạo. Chỉ thêm được, trong một request riêng | Bạn không chọn subnet |
| Security group | Cập nhật được | Cập nhật được | Cập nhật được, nhưng không thể gỡ hết |
| Tên trường DNS option | PrivateDnsPreference, PrivateDnsSpecifiedDomains (0-10 domain) | Giống resource VPC endpoint | privateDnsPreference, privateDnsSpecifiedDomains (1-10 domain) |

**💡 Giải thích thêm**

- Ý xuyên suốt cả mục: private hosted zone khiến **toàn bộ** lưu lượng tới domain đó trong VPC đi qua VPC Lattice. Vì vậy mặc định chỉ áp dụng cho domain **đã xác minh**.
- Đổi thiết lập private DNS **không tác động tới thứ đã kết nối**. Muốn áp dụng thì phải kết nối lại, và lúc đó kết nối bị gián đoạn.

---

<a id="resource-configuration-custom-domain-name-service-network-owners"></a>

## 5. Tên miền tùy chỉnh cho chủ sở hữu service network

**📘 Theo docs AWS**

VPC Lattice chỉ provision private hosted zone cho một resource configuration trong một VPC khi private DNS được bật trên cả service network resource association lẫn service network endpoint hoặc service network VPC association kết nối VPC đó. Service network resource association có thể tắt private DNS cho resource configuration của nó, nhưng không thể bật.

Nếu chủ sở hữu service network tạo một service network resource association mà không bật private DNS, VPC Lattice sẽ không provision private hosted zone cho resource configuration đó ở bất kỳ VPC nào mà service network kết nối tới, dù private DNS được bật trên service network endpoint hoặc service network VPC association.

Khi bạn tạo một service network resource association, private DNS được bật mặc định nếu resource configuration có tên miền tùy chỉnh, và tắt mặc định nếu không có. Bạn không thể đổi thiết lập này sau khi tạo association; để đổi, xóa association rồi tạo lại. Để kết nối một resource configuration mà không có private hosted zone, ví dụ, để kiểm tra kết nối qua các tên DNS do VPC Lattice sinh ra, hãy tắt private DNS khi tạo association. Ví dụ, dùng `--no-private-dns-enabled` với lệnh `create-service-network-resource-association`. Điều này không áp dụng cho resource configuration loại ARN, vì association của chúng luôn bật private DNS.

Với resource configuration loại ARN, cờ private DNS của service network resource association là true và không đổi được. VPC Lattice provision private hosted zone cho các loại tài nguyên ARN khi private DNS được bật trên service network endpoint hoặc service network VPC association, bất kể private DNS preference và các specified domain. Nếu private DNS bị tắt trên service network endpoint hoặc service network VPC association, VPC Lattice không provision private hosted zone cho các loại tài nguyên ARN. Ngoại lệ là khi resource gateway nằm trong cùng VPC. Nói cách khác, khi một VPC vừa là consumer vừa là provider của một resource configuration loại ARN, VPC Lattice bỏ qua việc tạo private hosted zone trong VPC đó.

**💡 Giải thích thêm**

Với loại **không phải ARN**, hai công tắc phải cùng bật:

| Private DNS ở service network resource association | Private DNS ở endpoint hoặc VPC association | Có private hosted zone? |
| --- | --- | --- |
| Bật | Bật | Có |
| Bật | Tắt | Không |
| Tắt | Bật | Không |

---

<a id="resource-definition"></a>

## 6. Định nghĩa tài nguyên

**📘 Theo docs AWS**

Trong resource configuration, nhận diện tài nguyên bằng một trong các cách sau:

- Bằng **Amazon Resource Name (ARN)**: Các loại tài nguyên được hỗ trợ do dịch vụ AWS provision có thể được nhận diện bằng ARN. Chỉ hỗ trợ database Amazon RDS. Bạn không thể tạo resource configuration cho một cluster truy cập được công khai.
- Bằng **domain-name target**: Bạn có thể dùng bất kỳ tên miền nào. Nếu bạn dùng DNS server riêng hoặc domain của bạn nằm trong một Route 53 private hosted zone, resource gateway phải có DNS resolution được đặt là IN\_VPC. Nếu tên miền của bạn trỏ tới một IP nằm ngoài VPC, bạn phải có NAT gateway trong VPC. Domain-name target phân giải thành địa chỉ IPv6 public không được hỗ trợ.
- Bằng **địa chỉ IP**: Với IPv4, chỉ định một IP private từ các dải sau: 10.0.0.0/8, 100.64.0.0/10, 172.16.0.0/12, 192.168.0.0/16. Với IPv6, chỉ định một IP từ VPC. IP public không được hỗ trợ.
- Bằng **CIDR range**: Với resource configuration loại CIDR, chỉ định danh sách các CIDR bạn muốn share (ví dụ, 10.0.0.0/24). Các CIDR phải tới được từ resource gateway. Để cung cấp quyền truy cập toàn mạng, chỉ định 0.0.0.0/0 nếu dùng IPv4 hoặc ::/0 nếu dùng IPv6.

---

<a id="resource-configuration-protocol"></a>

## 7. Protocol

**📘 Theo docs AWS**

Khi tạo resource configuration, bạn có thể định nghĩa các protocol mà tài nguyên sẽ hỗ trợ. Hiện tại chỉ protocol TCP được hỗ trợ.

Với CIDR resource configuration, protocol phải là `TCP_UDP`: chỉ TCP được hỗ trợ cho lưu lượng ứng dụng, còn UDP chỉ được hỗ trợ cho DNS query.

---

<a id="resource-configuration-port"></a>

## 8. Port range

**📘 Theo docs AWS**

Khi tạo resource configuration, bạn có thể định nghĩa các port mà nó sẽ nhận request. Client truy cập ở các port khác sẽ không được phép.

---

<a id="resource-configuration-accessing"></a>

## 9. Truy cập tài nguyên

**📘 Theo docs AWS**

Consumer có thể truy cập resource configuration trực tiếp từ VPC của mình bằng VPC endpoint, hoặc qua service network. Với vai trò consumer, bạn có thể bật quyền truy cập từ VPC tới một resource configuration trong tài khoản của mình hoặc đã được share với bạn từ tài khoản khác qua AWS RAM.

- *Truy cập trực tiếp một resource configuration*

  Bạn có thể truy cập trực tiếp resource configuration qua resource endpoint và tunnel endpoint dựa trên AWS PrivateLink. Bạn có thể tạo resource endpoint trong VPC để truy cập resource configuration loại ARN, Single và Group, và có thể tạo tunnel endpoint để truy cập resource configuration loại CIDR. Để biết thêm về cách tạo resource endpoint và tunnel endpoint, xem [Accessing VPC resources](../07%20-%20Access%20VPC%20resources/07-00-privatelink-access-resources.md) và [Accessing network segments](../08%20-%20Access%20network%20segments/08-00-privatelink-access-cidr-ranges.md) trong *AWS PrivateLink user guide*.
- *Truy cập một resource configuration qua service network*

  Bạn có thể liên kết một resource configuration với một service network, và kết nối VPC của bạn tới service network. Bạn có thể kết nối VPC tới service network qua một association hoặc bằng một service network endpoint dựa trên AWS PrivateLink. CIDR resource configuration không thể liên kết với service network.

  Để biết thêm về service network association, xem [Manage the associations for a VPC Lattice service network](https://docs.aws.amazon.com/vpc-lattice/latest/ug/service-network-associations.html).

  Để biết thêm về service network VPC endpoint, xem [Access service networks](../09%20-%20Access%20service%20networks/09-00-privatelink-access-service-networks.md) trong *AWS PrivateLink user guide*.

Khi private DNS được bật cho VPC, bạn không thể truy cập cùng một resource configuration qua cả resource endpoint và service-network endpoint trong VPC đó. Endpoint đầu tiên giành được tên miền sẽ giữ DNS record, còn association của endpoint thứ hai thất bại. Để biết thêm thông tin, xem [Tái sử dụng private hosted zone](#private-hosted-zone-reuse). Để truy cập resource configuration qua cả hai, tắt private DNS trên một trong hai trước khi kết nối nó, và dùng tên DNS do VPC Lattice sinh ra của nó.

---

<a id="resource-configuration-service-network-association"></a>

## 10. Liên kết với loại service network

**📘 Theo docs AWS**

Khi bạn share một resource configuration với một tài khoản consumer, ví dụ Account-B, qua AWS RAM, Account-B có thể truy cập resource configuration trực tiếp qua resource endpoint hoặc tunnel endpoint, hoặc qua service network. CIDR resource configuration không thể truy cập qua service network. Chúng chỉ có thể được truy cập trực tiếp qua tunnel endpoint.

Để truy cập một resource configuration qua service network, Account-B sẽ phải liên kết resource configuration với một service network. Service network có thể được share giữa các tài khoản. Vì vậy, Account-B có thể share service network của mình (đang liên kết với resource configuration) cho Account-C, khiến tài nguyên của bạn truy cập được từ Account-C.

Để ngăn kiểu share bắc cầu như vậy, bạn có thể chỉ định rằng resource configuration của mình không được thêm vào các service network có thể share giữa các tài khoản. Nếu bạn chỉ định điều này, Account-B sẽ không thêm được resource configuration của bạn vào các service network đang được share, hoặc có thể được share với tài khoản khác trong tương lai.

**💡 Giải thích thêm**

Share bắc cầu, tức điều AWS cho phép bạn chặn:

```text
Bạn → share cho Account-B → B đưa vào service network → B share service network cho Account-C
```

---

<a id="service-network-types"></a>

## 11. Các loại service network

**📘 Theo docs AWS**

Khi bạn share một resource configuration với tài khoản khác, ví dụ Account-B, qua AWS RAM, Account-B có thể truy cập tài nguyên bằng một trong bốn cách:

- Dùng resource endpoint dựa trên AWS PrivateLink (với resource configuration loại Single, Group và ARN).
- Dùng tunnel endpoint dựa trên AWS PrivateLink (với CIDR resource configuration).
- Dùng service network endpoint dựa trên AWS PrivateLink.
- Dùng service network VPC association.

Khi bạn dùng service-network association, mỗi tài nguyên được gán một IP cho mỗi subnet từ block 129.224.0.0/17, do AWS sở hữu và không định tuyến được (non-routable). Đây là phần bổ sung bên cạnh [managed prefix list](https://docs.aws.amazon.com/vpc-lattice/latest/ug/security-groups.html#managed-prefix-list) mà VPC Lattice dùng để định tuyến lưu lượng tới các dịch vụ qua mạng VPC Lattice. Cả hai loại IP này được cập nhật vào route table của VPC.

Với service network endpoint và service network VPC association, resource configuration sẽ phải được đặt trong một service network ở Account-B. Service network có thể được share giữa các tài khoản. Vì vậy, Account-B có thể share service network của mình (chứa resource configuration) cho Account-C, khiến tài nguyên của bạn truy cập được từ Account-C. Để ngăn kiểu share bắc cầu như vậy, bạn có thể không cho phép thêm resource configuration của mình vào các service network có thể share giữa các tài khoản. Nếu bạn không cho phép điều này, Account-B sẽ không thêm được resource configuration của bạn vào một service network đang được share hoặc có thể được share với tài khoản khác.

---

<a id="sharing-resource-configuration-ram"></a>

## 12. Share resource configuration qua AWS RAM

**📘 Theo docs AWS**

Resource configuration được tích hợp với AWS Resource Access Manager. Bạn có thể share resource configuration của mình với tài khoản khác qua AWS RAM. Khi bạn share một resource configuration với một tài khoản AWS, các client trong tài khoản đó có thể truy cập riêng tư tài nguyên. Bạn có thể share một resource configuration bằng một [resource share](https://docs.aws.amazon.com/ram/latest/userguide/working-with-sharing.html) trong AWS RAM.

Dùng AWS RAM console để xem các resource share mà bạn đã được thêm vào, các tài nguyên được share mà bạn truy cập được, và các tài khoản AWS đã share tài nguyên với bạn. Để biết thêm thông tin, xem [Resources shared with you](https://docs.aws.amazon.com/ram/latest/userguide/working-with-shared.html) trong *AWS RAM User Guide*.

Để truy cập một tài nguyên từ VPC khác trong cùng tài khoản với resource configuration, bạn không cần share resource configuration qua AWS RAM.

---

<a id="resource-configuration-monitoring"></a>

## 13. Giám sát

**📘 Theo docs AWS**

Bạn có thể bật log giám sát trên resource configuration. Bạn có thể chọn một đích để gửi log tới.

VPC Lattice cũng publish các Amazon CloudWatch metric của từng resource configuration vào namespace `AWS/VpcLattice`. Bạn có thể xem metric của resource configuration tính chung, theo từng Availability Zone, hoặc theo từng association (service network resource association hoặc VPC endpoint association). Với group resource configuration, metric của group là tổng metric của các child resource configuration, và mỗi child resource configuration cũng có metric riêng. Để biết thêm thông tin, xem [Resource gateway and resource configuration metrics](https://docs.aws.amazon.com/vpc-lattice/latest/ug/monitoring-cloudwatch.html#resource-gateway-resource-configuration-metrics) trong *Amazon VPC Lattice User Guide*.
