# Mã hóa và xác thực bằng SSL (Encryption and Authentication using SSL)

> Cách tự dựng hạ tầng PKI, tạo và ký certificate, rồi cấu hình Kafka broker và client dùng SSL để mã hóa và xác thực.
>
> Nguồn: <https://kafka.apache.org/44/security/encryption-and-authentication-using-ssl/> (Apache Kafka 4.4, Apache License 2.0)

Apache Kafka cho phép client dùng SSL để mã hóa lưu lượng cũng như để xác thực. Mặc định SSL bị tắt nhưng có thể bật khi cần. Các đoạn sau giải thích chi tiết cách dựng hạ tầng PKI (Public Key Infrastructure — hạ tầng khóa công khai) của riêng bạn, dùng nó để tạo certificate (chứng chỉ) và cấu hình Kafka sử dụng chúng.

### Tạo khóa và certificate SSL cho mỗi Kafka broker (Generate SSL key and certificate for each Kafka broker)

Bước đầu tiên khi triển khai một hoặc nhiều broker hỗ trợ SSL là tạo một cặp khóa công khai/khóa bí mật (public/private keypair) cho mỗi server. Vì Kafka yêu cầu mọi khóa và certificate được lưu trong keystore (kho khóa), ta sẽ dùng lệnh keytool của Java cho việc này. Công cụ này hỗ trợ hai định dạng keystore: định dạng jks riêng của Java, hiện đã bị deprecated, và PKCS12. PKCS12 là định dạng mặc định kể từ Java 9; để đảm bảo định dạng này được dùng bất kể phiên bản Java nào, mọi lệnh sau đây đều chỉ định tường minh định dạng PKCS12.

```bash
$ keytool -keystore {keystorefile} -alias localhost -validity {validity} -genkey -keyalg RSA -storetype pkcs12
```

Bạn cần chỉ định hai tham số trong lệnh trên:
1. keystorefile: file keystore lưu các khóa (và sau này là certificate) của broker này. File keystore chứa khóa bí mật và khóa công khai của broker, vì vậy cần được giữ an toàn. Lý tưởng nhất là chạy bước này trên chính Kafka broker sẽ dùng khóa đó, vì khóa này không bao giờ nên được truyền đi/rời khỏi server mà nó dành cho.
2. validity: thời gian hiệu lực của khóa tính theo ngày. Lưu ý rằng điều này khác với thời hạn hiệu lực của certificate, vốn sẽ được xác định ở bước Ký certificate. Bạn có thể dùng cùng một khóa để yêu cầu nhiều certificate: nếu khóa có hiệu lực 10 năm, nhưng CA của bạn chỉ ký các certificate có hiệu lực một năm, bạn có thể dùng cùng khóa đó với 10 certificate theo thời gian.
  
Để có được một certificate dùng được với khóa bí mật vừa tạo, cần tạo một certificate signing request (CSR — yêu cầu ký certificate). Yêu cầu ký này, khi được một CA đáng tin cậy ký, sẽ tạo ra certificate thực sự, sau đó có thể cài vào keystore và dùng cho mục đích xác thực.  
Để tạo các certificate signing request, chạy lệnh sau cho tất cả keystore của server đã tạo đến giờ.

```bash
$ keytool -keystore server.keystore.jks -alias localhost -validity {validity} -genkey -keyalg RSA -destkeystoretype pkcs12 -ext SAN=DNS:{FQDN},IP:{IPADDRESS1}
```

Lệnh này giả định rằng bạn muốn thêm thông tin hostname vào certificate; nếu không, bạn có thể bỏ tham số mở rộng `-ext SAN=DNS:{FQDN},IP:{IPADDRESS1}`. Xem thêm thông tin về điều này ở bên dưới.

### Xác minh tên host (Host Name Verification)

Xác minh tên host, khi được bật, là quá trình đối chiếu các thuộc tính trong certificate do server mà bạn đang kết nối tới xuất trình với hostname hoặc địa chỉ ip thực tế của server đó, để đảm bảo bạn thật sự đang kết nối tới đúng server.  
Lý do chính của việc kiểm tra này là để ngăn chặn tấn công man-in-the-middle (kẻ đứng giữa). Với Kafka, việc kiểm tra này đã bị tắt mặc định trong một thời gian dài, nhưng kể từ Kafka 2.0.0, xác minh tên host của server được bật mặc định cho cả kết nối của client lẫn kết nối giữa các broker.  
Có thể tắt xác minh tên host của server bằng cách đặt `ssl.endpoint.identification.algorithm` thành chuỗi rỗng.  
Với các listener của broker được cấu hình động, có thể tắt xác minh hostname bằng `kafka-configs.sh`:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9093 --entity-type brokers --entity-name 0 --alter --add-config "listener.name.internal.ssl.endpoint.identification.algorithm="
```

**Lưu ý:**

Thông thường không có lý do chính đáng nào để tắt xác minh hostname, ngoài việc đó là cách nhanh nhất để "cứ chạy được đã" kèm lời hứa "sửa sau khi có thời gian"!  
Làm đúng việc xác minh hostname không khó nếu làm đúng lúc, nhưng sẽ khó hơn nhiều khi cluster đã chạy - hãy tự giúp mình và làm ngay bây giờ!

Nếu xác minh tên host được bật, client sẽ đối chiếu tên miền đầy đủ (FQDN — fully qualified domain name) hoặc địa chỉ ip của server với một trong hai trường sau:
1. Common Name (CN)
2. [Subject Alternative Name (SAN)](https://tools.ietf.org/html/rfc5280#section-4.2.1.6)
  
Dù Kafka kiểm tra cả hai trường, việc dùng trường common name để xác minh hostname đã bị [deprecated](https://tools.ietf.org/html/rfc2818#section-3.1) từ năm 2000 và nên tránh nếu có thể. Ngoài ra trường SAN linh hoạt hơn nhiều, cho phép khai báo nhiều mục DNS và IP trong một certificate.  
Một ưu điểm khác là nếu dùng trường SAN để xác minh hostname, common name có thể được đặt thành một giá trị có ý nghĩa hơn cho mục đích phân quyền (authorization). Vì ta cần trường SAN nằm trong certificate đã ký, nó sẽ được chỉ định khi tạo yêu cầu ký. Nó cũng có thể được chỉ định khi tạo cặp khóa, nhưng khi đó sẽ không tự động được sao chép vào yêu cầu ký.  
Để thêm trường SAN, nối thêm đối số sau ` -ext SAN=DNS:{FQDN},IP:{IPADDRESS}` vào lệnh keytool:

```bash
$ keytool -keystore server.keystore.jks -alias localhost -validity {validity} -genkey -keyalg RSA -destkeystoretype pkcs12 -ext SAN=DNS:{FQDN},IP:{IPADDRESS1}
```

### Tạo CA của riêng bạn (Creating your own CA)

Sau bước này, mỗi máy trong cluster có một cặp khóa công khai/bí mật, vốn đã có thể dùng để mã hóa lưu lượng, và một certificate signing request, là cơ sở để tạo certificate. Để thêm khả năng xác thực, yêu cầu ký này cần được ký bởi một tổ chức đáng tin cậy (trusted authority), thứ sẽ được tạo ra ở bước này.

Certificate authority (CA — tổ chức cấp chứng chỉ) chịu trách nhiệm ký các certificate. CA hoạt động giống như một chính phủ cấp hộ chiếu - chính phủ đóng dấu (ký) lên mỗi hộ chiếu để hộ chiếu khó bị làm giả. Các chính phủ khác kiểm tra con dấu để đảm bảo hộ chiếu là thật. Tương tự, CA ký các certificate, và mật mã học đảm bảo rằng một certificate đã ký là khó làm giả về mặt tính toán. Do đó, miễn là CA là một tổ chức thật và đáng tin cậy, client có được sự đảm bảo chắc chắn rằng chúng đang kết nối tới đúng các máy thật.

Trong hướng dẫn này, chúng ta sẽ tự làm Certificate Authority của chính mình. Khi dựng một cluster production trong môi trường doanh nghiệp, các certificate này thường sẽ được ký bởi một CA của công ty, được tin cậy trong toàn công ty. Xem mục Những cạm bẫy thường gặp trong production để biết một số điều cần cân nhắc cho trường hợp này.

Do một [lỗi](https://www.openssl.org/docs/man1.1.1/man1/x509.html#BUGS) trong OpenSSL, module x509 sẽ không sao chép các trường mở rộng được yêu cầu từ CSR vào certificate cuối cùng. Vì ta muốn phần mở rộng SAN có mặt trong certificate để bật xác minh hostname, ta sẽ dùng module _ca_ thay thế. Việc này cần thêm một số cấu hình trước khi tạo cặp khóa CA.  
Lưu đoạn liệt kê sau vào một file tên openssl-ca.cnf và điều chỉnh các giá trị về thời hạn hiệu lực và các thuộc tính chung khi cần.

```ini
HOME            = .
RANDFILE        = $ENV::HOME/.rnd

####################################################################
[ ca ]
default_ca    = CA_default      # The default ca section

[ CA_default ]

base_dir      = .
certificate   = $base_dir/cacert.pem   # The CA certificate
private_key   = $base_dir/cakey.pem    # The CA private key
new_certs_dir = $base_dir              # Location for new certs after signing
database      = $base_dir/index.txt    # Database index file
serial        = $base_dir/serial.txt   # The current serial number

default_days     = 1000         # How long to certify for
default_crl_days = 30           # How long before next CRL
default_md       = sha256       # Use public key default MD
preserve         = no           # Keep passed DN ordering

x509_extensions = ca_extensions # The extensions to add to the cert

email_in_dn     = no            # Don't concat the email in the DN
copy_extensions = copy          # Required to copy SANs from CSR to cert

####################################################################
[ req ]
default_bits       = 4096
default_keyfile    = cakey.pem
distinguished_name = ca_distinguished_name
x509_extensions    = ca_extensions
string_mask        = utf8only

####################################################################
[ ca_distinguished_name ]
countryName         = Country Name (2 letter code)
countryName_default = DE

stateOrProvinceName         = State or Province Name (full name)
stateOrProvinceName_default = Test Province

localityName                = Locality Name (eg, city)
localityName_default        = Test Town

organizationName            = Organization Name (eg, company)
organizationName_default    = Test Company

organizationalUnitName         = Organizational Unit (eg, division)
organizationalUnitName_default = Test Unit

commonName         = Common Name (e.g. server FQDN or YOUR name)
commonName_default = Test Name

emailAddress         = Email Address
emailAddress_default = test@test.com

####################################################################
[ ca_extensions ]

subjectKeyIdentifier   = hash
authorityKeyIdentifier = keyid:always, issuer
basicConstraints       = critical, CA:true
keyUsage               = keyCertSign, cRLSign

####################################################################
[ signing_policy ]
countryName            = optional
stateOrProvinceName    = optional
localityName           = optional
organizationName       = optional
organizationalUnitName = optional
commonName             = supplied
emailAddress           = optional

####################################################################
[ signing_req ]
subjectKeyIdentifier   = hash
authorityKeyIdentifier = keyid,issuer
basicConstraints       = CA:FALSE
keyUsage               = digitalSignature, keyEncipherment
```

Sau đó tạo một file cơ sở dữ liệu và một file số serial; chúng sẽ được dùng để theo dõi những certificate nào đã được ký bằng CA này. Cả hai đơn giản là các file văn bản nằm cùng thư mục với các khóa CA của bạn.

```bash
$ echo 01 > serial.txt
$ touch index.txt
```

Sau khi hoàn tất các bước này, bạn đã sẵn sàng tạo CA sẽ được dùng để ký certificate sau này.

```bash
$ openssl req -x509 -config openssl-ca.cnf -newkey rsa:4096 -sha256 -nodes -out cacert.pem -outform PEM
```

CA đơn giản là một cặp khóa công khai/bí mật cùng một certificate được chính nó ký (tự ký), và chỉ nhằm mục đích ký các certificate khác.  
Cặp khóa này phải được giữ cực kỳ an toàn; nếu ai đó truy cập được nó, họ có thể tạo và ký các certificate sẽ được hạ tầng của bạn tin cậy, nghĩa là họ có thể mạo danh bất kỳ ai khi kết nối tới bất kỳ dịch vụ nào tin cậy CA này.  
Bước tiếp theo là thêm CA vừa tạo vào **truststore của client** (kho tin cậy) để client có thể tin cậy CA này:

```bash
$ keytool -keystore client.truststore.jks -alias CARoot -import -file ca-cert
```

**Lưu ý:** Nếu bạn cấu hình Kafka broker yêu cầu xác thực client bằng cách đặt ssl.client.auth thành "requested" hoặc "required" trong cấu hình Kafka broker, thì bạn cũng phải cung cấp truststore cho Kafka broker và truststore đó phải chứa tất cả certificate của các CA đã ký khóa của client.

```bash
$ keytool -keystore server.truststore.jks -alias CARoot -import -file ca-cert
```

Khác với keystore ở bước 1, nơi lưu danh tính riêng của mỗi máy, truststore của client lưu tất cả certificate mà client nên tin cậy. Nhập một certificate vào truststore của mình cũng có nghĩa là tin cậy mọi certificate được ký bởi certificate đó. Như phép so sánh ở trên, tin cậy chính phủ (CA) cũng có nghĩa là tin cậy mọi hộ chiếu (certificate) mà chính phủ đó cấp. Thuộc tính này gọi là chuỗi tin cậy (chain of trust), và nó đặc biệt hữu ích khi triển khai SSL trên một Kafka cluster lớn. Bạn có thể ký mọi certificate trong cluster bằng một CA duy nhất, và cho tất cả máy dùng chung một truststore tin cậy CA đó. Bằng cách đó mọi máy đều có thể xác thực mọi máy khác.
### Ký certificate (Signing the certificate)

Sau đó ký nó bằng CA:

```bash
$ openssl ca -config openssl-ca.cnf -policy signing_policy -extensions signing_req -out {server certificate} -infiles {certificate signing request}
```

Cuối cùng, bạn cần nhập cả certificate của CA lẫn certificate đã ký vào keystore:

```bash
$ keytool -keystore {keystore} -alias CARoot -import -file {CA certificate}
$ keytool -keystore {keystore} -alias localhost -import -file cert-signed
```

Ý nghĩa của các tham số như sau:
1. keystore: vị trí của keystore
2. CA certificate: certificate của CA
3. certificate signing request: csr được tạo bằng khóa của server
4. server certificate: file để ghi certificate đã ký của server vào
Kết quả là bạn có một truststore tên _truststore.jks_ \- file này có thể dùng chung cho mọi client và broker và không chứa thông tin nhạy cảm nào, nên không cần bảo vệ nó.  
Ngoài ra bạn sẽ có một file _server.keystore.jks_ cho mỗi node, chứa các khóa, certificate của node đó và certificate của CA; xem các mục Cấu hình Kafka Broker và Cấu hình Kafka Client để biết cách dùng các file này.

Để có công cụ hỗ trợ cho chủ đề này, hãy xem dự án [easyRSA](https://github.com/OpenVPN/easy-rsa), dự án có sẵn nhiều script giúp thực hiện các bước này.

### Khóa và certificate SSL ở định dạng PEM (SSL key and certificates in PEM format)

Từ 2.7.0 trở đi, key store và trust store SSL có thể được cấu hình cho Kafka broker và client trực tiếp trong cấu hình ở định dạng PEM. Điều này tránh việc phải lưu các file riêng trên hệ thống file và tận dụng được tính năng bảo vệ mật khẩu của cấu hình Kafka. PEM cũng có thể được dùng làm kiểu store cho key store và trust store dạng file, bên cạnh JKS và PKCS12. Để cấu hình PEM key store trực tiếp trong cấu hình broker hoặc client, khóa bí mật ở định dạng PEM cần được cung cấp trong `ssl.keystore.key` và chuỗi certificate (certificate chain) ở định dạng PEM cần được cung cấp trong `ssl.keystore.certificate.chain`. Để cấu hình trust store, các certificate tin cậy, ví dụ certificate công khai của CA, cần được cung cấp trong `ssl.truststore.certificates`. Vì PEM thường được lưu dưới dạng chuỗi base-64 nhiều dòng, giá trị cấu hình có thể được đưa vào cấu hình Kafka dưới dạng chuỗi nhiều dòng, với mỗi dòng kết thúc bằng dấu gạch chéo ngược ('\') để nối dòng.

Các cấu hình mật khẩu store `ssl.keystore.password` và `ssl.truststore.password` không được dùng cho PEM. Nếu khóa bí mật được mã hóa bằng mật khẩu, mật khẩu của khóa phải được cung cấp trong `ssl.key.password`. Khóa bí mật có thể được cung cấp ở dạng không mã hóa, không có mật khẩu. Trong trường hợp này, ở các triển khai production, cấu hình nên được mã hóa hoặc đưa ra ngoài (externalize) bằng tính năng bảo vệ mật khẩu của Kafka. Lưu ý rằng SSL engine factory mặc định có khả năng hạn chế trong việc giải mã các khóa bí mật đã mã hóa khi dùng công cụ bên ngoài như OpenSSL để mã hóa. Các thư viện bên thứ ba như BouncyCastle có thể được tích hợp với một `SslEngineFactory` tùy chỉnh để hỗ trợ nhiều loại khóa bí mật mã hóa hơn.

### Những cạm bẫy thường gặp trong production (Common Pitfalls in Production)

Các đoạn trên trình bày quy trình tạo CA của riêng bạn và dùng nó để ký certificate cho cluster. Dù rất hữu ích cho các hệ thống sandbox, dev, test và tương tự, đây thường không phải là quy trình đúng để tạo certificate cho một cluster production trong môi trường doanh nghiệp. Các doanh nghiệp thường vận hành CA riêng và người dùng có thể gửi CSR để được ký bằng CA đó; lợi ích là người dùng không phải chịu trách nhiệm giữ an toàn cho CA, đồng thời có một tổ chức trung tâm mà mọi người đều tin cậy. Tuy nhiên điều đó cũng lấy đi của người dùng nhiều quyền kiểm soát đối với quy trình ký certificate. Khá thường xuyên, những người vận hành CA của công ty áp đặt các hạn chế chặt chẽ lên certificate, có thể gây ra vấn đề khi dùng các certificate này với Kafka.
1. **[Extended Key Usage](https://tools.ietf.org/html/rfc5280#section-4.2.1.12)**  
Certificate có thể chứa một trường mở rộng kiểm soát mục đích mà certificate được phép dùng. Nếu trường này rỗng, không có hạn chế nào về cách dùng, nhưng nếu có bất kỳ mục đích nào được chỉ định ở đây, các hiện thực SSL hợp lệ phải thực thi các mục đích đó.  
Các mục đích liên quan tới Kafka là:
* Client authentication (xác thực client)
* Server authentication (xác thực server)
Kafka broker cần được cho phép cả hai mục đích này, vì trong giao tiếp nội bộ cluster, mỗi broker sẽ hoạt động vừa như client vừa như server đối với các broker khác. Không hiếm khi CA của công ty có một signing profile (hồ sơ ký) cho webserver và cũng dùng nó cho Kafka; profile này chỉ chứa giá trị mục đích _serverAuth_ và sẽ khiến quá trình SSL handshake (bắt tay SSL) thất bại.
2. **Certificate trung gian (Intermediate Certificates)**  
Root CA (CA gốc) của công ty thường được giữ offline vì lý do bảo mật. Để phục vụ việc sử dụng hằng ngày, người ta tạo ra cái gọi là intermediate CA (CA trung gian), sau đó dùng chúng để ký các certificate cuối cùng. Khi nhập vào keystore một certificate được ký bởi intermediate CA, cần cung cấp toàn bộ chuỗi tin cậy lên tới root CA. Có thể làm điều này đơn giản bằng cách _cat_ các file certificate thành một file certificate kết hợp rồi nhập file này bằng keytool.
3. **Không sao chép các trường mở rộng (Failure to copy extension fields)**  
Người vận hành CA thường ngần ngại sao chép các trường mở rộng được yêu cầu từ CSR và muốn tự chỉ định chúng, vì điều này khiến kẻ xấu khó lấy được certificate có giá trị gây hiểu nhầm hoặc gian lận. Nên kiểm tra kỹ các certificate đã ký xem chúng có chứa đầy đủ các trường SAN được yêu cầu để xác minh hostname đúng cách hay không. Có thể dùng lệnh sau để in chi tiết certificate ra console, rồi so sánh với những gì đã yêu cầu ban đầu:

```bash
$ openssl x509 -in certificate.crt -text -noout
```

### Cấu hình Kafka Broker (Configuring Kafka Brokers)

Nếu SSL không được bật cho giao tiếp giữa các broker (xem bên dưới để biết cách bật), sẽ cần cả port PLAINTEXT lẫn SSL.

```java-properties
listeners=PLAINTEXT://host.name:port,SSL://host.name:port
```

Các cấu hình SSL sau là cần thiết ở phía broker:

```java-properties
ssl.keystore.location=/var/private/ssl/server.keystore.jks
ssl.keystore.password=test1234
ssl.key.password=test1234
ssl.truststore.location=/var/private/ssl/server.truststore.jks
ssl.truststore.password=test1234
```

Lưu ý: ssl.truststore.password về mặt kỹ thuật là tùy chọn nhưng rất được khuyến nghị. Nếu không đặt mật khẩu, vẫn truy cập được truststore, nhưng việc kiểm tra tính toàn vẹn (integrity checking) bị tắt. Các thiết lập tùy chọn đáng cân nhắc:
1. ssl.client.auth=none ("required" => bắt buộc xác thực client, "requested" => yêu cầu xác thực client nhưng client không có cert vẫn kết nối được. Không khuyến khích dùng "requested" vì nó tạo cảm giác an toàn giả và các client cấu hình sai vẫn kết nối thành công.)
2. ssl.cipher.suites (Tùy chọn). Cipher suite (bộ mã hóa) là một tổ hợp có tên gồm các thuật toán xác thực, mã hóa, MAC và trao đổi khóa, dùng để thương lượng các thiết lập bảo mật cho một kết nối mạng dùng giao thức TLS hoặc SSL. (Mặc định là danh sách rỗng)
3. ssl.enabled.protocols=TLSv1.2,TLSv1.1,TLSv1 (liệt kê các giao thức SSL mà bạn sẽ chấp nhận từ client. Lưu ý rằng SSL đã bị deprecated để nhường chỗ cho TLS và không khuyến nghị dùng SSL trong production)
4. ssl.keystore.type=JKS
5. ssl.truststore.type=JKS
6. ssl.secure.random.implementation=SHA1PRNG
Nếu muốn bật SSL cho giao tiếp giữa các broker, thêm dòng sau vào file server.properties (mặc định là PLAINTEXT):

```java-properties
security.inter.broker.protocol=SSL
```

Do quy định nhập khẩu ở một số quốc gia, hiện thực của Oracle giới hạn độ mạnh của các thuật toán mật mã có sẵn theo mặc định. Nếu cần thuật toán mạnh hơn (ví dụ AES với khóa 256-bit), phải tải và cài [JCE Unlimited Strength Jurisdiction Policy Files](https://www.oracle.com/technetwork/java/javase/downloads/index.html) vào JDK/JRE. Xem [JCA Providers Documentation](https://docs.oracle.com/javase/8/docs/technotes/guides/security/SunProviders.html) để biết thêm thông tin.

JRE/JDK có sẵn một bộ sinh số giả ngẫu nhiên (PRNG — pseudo-random number generator) mặc định dùng cho các thao tác mật mã, nên không bắt buộc phải cấu hình hiện thực được dùng qua `ssl.secure.random.implementation`. Tuy nhiên, một số hiện thực có vấn đề về hiệu năng (đáng chú ý là hiện thực mặc định được chọn trên hệ thống Linux, `NativePRNG`, dùng một khóa toàn cục — global lock). Trong trường hợp hiệu năng của kết nối SSL trở thành vấn đề, hãy cân nhắc đặt tường minh hiện thực cần dùng. Hiện thực `SHA1PRNG` không chặn (non-blocking), và đã cho thấy đặc tính hiệu năng rất tốt dưới tải nặng (50 MB/giây message được produce, cộng thêm lưu lượng replication, trên mỗi broker).

Khi khởi động broker, bạn sẽ thấy trong server.log:

```text
with addresses: PLAINTEXT -> EndPoint(192.168.64.1,9092,PLAINTEXT),SSL -> EndPoint(192.168.64.1,9093,SSL)
```

Để kiểm tra nhanh keystore và truststore của server đã được thiết lập đúng chưa, bạn có thể chạy lệnh sau:

```bash
$ openssl s_client -debug -connect localhost:9093 -tls1
```

(Lưu ý: TLSv1 phải được liệt kê trong ssl.enabled.protocols)  
Trong output của lệnh này bạn sẽ thấy certificate của server:

```text
-----BEGIN CERTIFICATE-----
{variable sized random bytes}
-----END CERTIFICATE-----
subject=/C=US/ST=CA/L=Santa Clara/O=org/OU=org/CN=Sriharsha Chintalapani
issuer=/C=US/ST=CA/L=Santa Clara/O=org/OU=org/CN=kafka/emailAddress=test@test.com
```

Nếu certificate không hiện ra hoặc có bất kỳ thông báo lỗi nào khác, thì keystore của bạn chưa được thiết lập đúng.
### Cấu hình Kafka Client (Configuring Kafka Clients)

SSL chỉ được hỗ trợ cho Kafka Producer và Consumer mới, API cũ không được hỗ trợ. Cấu hình SSL giống nhau cho cả producer và consumer.  
Nếu broker không yêu cầu xác thực client, thì sau đây là ví dụ cấu hình tối thiểu:

```java-properties
security.protocol=SSL
ssl.truststore.location=/var/private/ssl/client.truststore.jks
ssl.truststore.password=test1234
```

Lưu ý: ssl.truststore.password về mặt kỹ thuật là tùy chọn nhưng rất được khuyến nghị. Nếu không đặt mật khẩu, vẫn truy cập được truststore, nhưng việc kiểm tra tính toàn vẹn bị tắt. Nếu bắt buộc xác thực client, thì phải tạo một keystore như ở bước 1 và cũng phải cấu hình thêm:

```java-properties
ssl.keystore.location=/var/private/ssl/client.keystore.jks
ssl.keystore.password=test1234
ssl.key.password=test1234
```

Các thiết lập cấu hình khác cũng có thể cần, tùy theo yêu cầu của chúng ta và cấu hình của broker:
1. ssl.provider (Tùy chọn). Tên của security provider dùng cho kết nối SSL. Giá trị mặc định là security provider mặc định của JVM.
2. ssl.cipher.suites (Tùy chọn). Cipher suite là một tổ hợp có tên gồm các thuật toán xác thực, mã hóa, MAC và trao đổi khóa, dùng để thương lượng các thiết lập bảo mật cho một kết nối mạng dùng giao thức TLS hoặc SSL.
3. ssl.enabled.protocols=TLSv1.2,TLSv1.1,TLSv1. Nên liệt kê ít nhất một trong các giao thức được cấu hình ở phía broker
4. ssl.truststore.type=JKS
5. ssl.keystore.type=JKS
  
Ví dụ dùng console-producer và console-consumer:

```bash
$ bin/kafka-console-producer.sh --bootstrap-server localhost:9093 --topic test --command-config client-ssl.properties
$ bin/kafka-console-consumer.sh --bootstrap-server localhost:9093 --topic test --command-config client-ssl.properties
```

---

Trang trước: [Cấu hình listener](02-listener-configuration.md) · Trang tiếp theo: [Xác thực bằng SASL](04-authentication-using-sasl.md)
