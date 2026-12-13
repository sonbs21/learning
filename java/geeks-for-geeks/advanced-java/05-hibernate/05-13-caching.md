# Caching trong Hibernate

> Nguồn: https://www.geeksforgeeks.org/java/hibernate-caching/

Caching trong Hibernate lưu dữ liệu hay được truy cập vào bộ nhớ để giảm số lần gọi cơ sở dữ liệu và cải thiện hiệu năng ứng dụng. Nó hoạt động qua cache cấp 1 (first-level) và cache cấp 2 (second-level), cho phép truy cập dữ liệu nhanh hơn trước khi phải truy vấn cơ sở dữ liệu.

- Cache cấp 1 được bật mặc định và gắn với một session.
- Cache cấp 2 là tùy chọn và được dùng chung giữa nhiều session.

![hibernate_caching](https://media.geeksforgeeks.org/wp-content/uploads/20250827110446459042/hibernate_caching.webp)

*Caching trong Hibernate*

#### 1. Cache cấp 1

Cache cấp 1 là cache ở mức session mà [Hibernate](05-16-hibernate-tutorial.md) sử dụng.

- Nó lưu các entity đang được một session cụ thể sử dụng.
- Khi một entity được nạp hoặc cập nhật lần đầu trong một session, nó được lưu vào cache này.
- Mọi yêu cầu lấy lại cùng entity đó trong cùng session đều được phục vụ từ cache, tránh một truy vấn cơ sở dữ liệu.
- Được bật mặc định và không thể tắt.

**Ví dụ:**

```java
Session session = sessionFactory.openSession();
Transaction tx = session.beginTransaction();

MyEntity entity1 = session.get(MyEntity.class, 1); // fetched from DB
MyEntity entity2 = session.get(MyEntity.class, 1); // fetched from first-level cache

tx.commit();
session.close();
```

*Ghi chú của người dịch: cache cấp 1 không tắt được, nhưng có thể xóa bằng `session.clear()` hoặc đưa một entity ra khỏi cache bằng `session.evict(entity)`. Nó chỉ áp dụng cho việc lấy theo id (`get`/`find`); một truy vấn HQL vẫn luôn chạy SQL xuống cơ sở dữ liệu.*

#### 2. Cache cấp 2

Hibernate cũng hỗ trợ cache cấp 2, là một cache dùng chung giữa nhiều session.

- Nó lưu dữ liệu hay được dùng giữa các session khác nhau, giảm số truy vấn cơ sở dữ liệu.
- Có thể cấu hình với nhiều nhà cung cấp cache như Ehcache, Infinispan, Hazelcast, JBoss Cache và Caffeine.
- Khác với cache cấp 1, cache cấp 2 là tùy chọn và phải được bật tường minh.

#### Các nhà cung cấp cache cấp 2 trong Hibernate

Hibernate có nhiều nhà cung cấp cache cấp 2 dùng để lưu dữ liệu vào một cache dùng chung giữa nhiều session, gồm:

- **Ehcache:** cache trong bộ nhớ hiệu quả, hỗ trợ hết hạn, cache phân tán và lưu bền.
- **Infinispan:** data grid phân tán, hỗ trợ chế độ cục bộ, nhân bản và phân tán, có transaction và eviction.
- **Hazelcast:** data grid trong bộ nhớ, hỗ trợ phân vùng, nhân bản và chuyển đổi dự phòng.
- **JBoss Cache:** cache có khả năng mở rộng, phân tán và hỗ trợ transaction.
- **Caffeine:** cache trong bộ nhớ hiệu năng cao, eviction nhanh và hỗ trợ nạp bất đồng bộ.

Lập trình viên cũng có thể tự cài đặt nhà cung cấp cache bằng interface `CacheProvider` của Hibernate.

*Ghi chú của người dịch: JBoss Cache đã ngừng phát triển từ lâu (được thay bằng Infinispan). Interface `CacheProvider` đã bị thay bằng `RegionFactory` từ Hibernate 3.3 và không còn tồn tại. Từ Hibernate 6, cách chính để dùng Ehcache 3, Caffeine hay Hazelcast là qua chuẩn JCache (module `hibernate-jcache`); Infinispan có module riêng.*

### Cách cấu hình cache cấp 2

Để cấu hình cache cấp 2 trong Hibernate, cần thực hiện các bước sau:

#### Bước 1. Chọn nhà cung cấp cache

Chọn một nhà cung cấp cache đáp ứng yêu cầu của ứng dụng. Hibernate có nhiều nhà cung cấp cache như Ehcache, Infinispan, Hazelcast, JBoss Cache và Caffeine.

#### Bước 2. Thêm nhà cung cấp vào classpath

Thêm thư viện của nhà cung cấp cache vào classpath của ứng dụng Hibernate.

#### Bước 3. Cấu hình các thuộc tính Hibernate

Cấu hình các thuộc tính Hibernate để bật cache cấp 2 và chỉ định nhà cung cấp cache. Ví dụ, để bật Ehcache, thêm các thuộc tính sau vào file `hibernate.cfg.xml`:

```xml
<property name="hibernate.cache.use_second_level_cache">true</property>
<property name="hibernate.cache.region.factory_class">
    org.hibernate.cache.ehcache.EhCacheRegionFactory
</property>
```

*Ghi chú của người dịch: `org.hibernate.cache.ehcache.EhCacheRegionFactory` thuộc module `hibernate-ehcache` (Ehcache 2), đã bị gỡ ở Hibernate 6. Với Hibernate 6, thêm `hibernate-jcache` cùng một cài đặt JCache (ví dụ Ehcache 3) và dùng `<property name="hibernate.cache.region.factory_class">jcache</property>`.*

#### Bước 4. Cấu hình cache cho entity

Cấu hình cache cho các entity cụ thể trong ứng dụng Hibernate, bằng cách thêm annotation `@Cacheable` vào lớp entity và chỉ định tên vùng cache (region). Ví dụ:

```java
@Entity
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE, region="myEntityCache")
public class MyEntity {
    // ...
}
```

#### Bước 5. Cấu hình cache truy vấn

Ta cũng có thể cấu hình cache truy vấn để lưu kết quả của các truy vấn hay chạy, bằng cách gọi `setCacheable(true)` trên đối tượng `Query` và chỉ định tên vùng cache. Ví dụ:

```java
Query query = session.createQuery("from MyEntity where name=:name");
query.setParameter("name", "John");
query.setCacheable(true);
query.setCacheRegion("myQueryCache");
```

*Ghi chú của người dịch: query cache chỉ hoạt động khi bật thêm thuộc tính `hibernate.cache.use_query_cache=true`; nếu không, `setCacheable(true)` bị bỏ qua.*

#### Cache cấp 2 của Hibernate hoạt động thế nào

- **Yêu cầu:** một session yêu cầu một entity hoặc thực thi một truy vấn.
- **Tra cache:** Hibernate kiểm tra dữ liệu có trong cache cấp 2 không.
- **Cache hit:** nếu có, Hibernate trả dữ liệu từ cache.
- **Cache miss:** nếu không có, Hibernate truy vấn cơ sở dữ liệu và lưu kết quả vào cache.
- **Loại khỏi cache (eviction):** các thao tác cập nhật hoặc xóa tự động loại bỏ mục cache tương ứng.
- **Hết hạn cache:** các mục có thể hết hạn theo thời gian sống (time-to-live) hoặc theo kích thước tối đa.

#### Ưu điểm của caching trong Hibernate

- **Cải thiện hiệu năng:** giảm số lượt đi-về với cơ sở dữ liệu nhờ phục vụ dữ liệu từ bộ nhớ.
- **Giảm tải cơ sở dữ liệu:** giảm số truy vấn, tăng khả năng mở rộng.
- **Tăng khả năng đồng thời:** phục vụ nhiều yêu cầu cùng lúc từ cache.
- **Tùy biến được:** hỗ trợ cấu hình nhà cung cấp, vùng cache, chiến lược và chính sách eviction.
