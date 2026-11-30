# Java Core Resources

## Knowledge

- [Spec: The Java Virtual Machine Specification, Java SE 21](https://docs.oracle.com/javase/specs/jvms/se21/html/index.html)
  Nguồn gốc của mọi thứ về JVM. Use for: class file format (ch.4), loading/linking/initialization (ch.5), bộ lệnh bytecode (ch.6), vùng nhớ runtime (§2.5).
- [Spec: The Java Language Specification, Java SE 21](https://docs.oracle.com/javase/specs/jls/se21/html/index.html)
  Định nghĩa chính thức của ngôn ngữ. Use for: câu bẫy ngữ nghĩa (pass-by-value, `==`, autoboxing), Java Memory Model (ch.17).
- [Oracle: Tài liệu lệnh `java`, `javac`, `javap` (JDK 21)](https://docs.oracle.com/en/java/javase/21/docs/specs/man/index.html)
  Use for: flag `-Xlog`, `-XX:...`, cách đọc output `javap`.
- [dev.java — Learn Java (Oracle)](https://dev.java/learn/)
  Tutorial chính thức, cập nhật. Use for: giải thích dễ đọc trước khi đọc spec.
- [Aleksey Shipilëv — JVM Anatomy Quarks](https://shipilev.net/jvm/anatomy-quarks/)
  Bài ngắn, đo đạc thật, do kỹ sư HotSpot viết. Use for: JIT, GC, object layout, các hiện tượng "lạ" của JVM.
- [Book: _Java Performance_ (2nd ed.) — Scott Oaks, O'Reilly](https://www.oreilly.com/library/view/java-performance-2nd/9781492056102/)
  Use for: GC, JIT, heap/thread dump, tuning thực tế.
- [Book: _Java Concurrency in Practice_ — Brian Goetz et al.](https://jcip.net/)
  Kinh điển về concurrency. Use for: thread safety, JMM, `volatile`, `synchronized`, executor.
- [Book: _Effective Java_ (3rd ed.) — Joshua Bloch](https://www.oreilly.com/library/view/effective-java-3rd/9780134686097/)
  Tác giả thiết kế Collections Framework. Use for: equals/hashCode (Item 10–11), immutability, generics, best practice API.
- [Source: OpenJDK jdk21u trên GitHub](https://github.com/openjdk/jdk21u/tree/master/src/java.base/share/classes)
  Source thật của thư viện chuẩn (máy này không có `src.zip`). Use for: trích nguyên văn `HashMap`, `Object`, `String`... khi giải thích "bên trong".
- [Oracle JDK 21 VM Guide: Tiered Compilation](https://docs.oracle.com/en/java/javase/21/vm/java-hotspot-virtual-machine-performance-enhancements.html#GUID-85BA7DE7-4AF9-47D9-BFCF-379230C66412)
  Tài liệu chính thức, ngắn. Use for: interpreter/C1/C2, warm-up.
- [Oracle JDK 21: GC Tuning Guide](https://docs.oracle.com/en/java/javase/21/gctuning/)
  Tài liệu chính thức về GC (G1, generations, tuning). Use for: mọi bài về GC.
- [Oracle JDK 21: Troubleshooting Memory Leaks](https://docs.oracle.com/en/java/javase/21/troubleshoot/troubleshooting-memory-leaks.html)
  Use for: OutOfMemoryError, heap dump, quy trình điều tra leak.
- [dev.java: The Collections Framework](https://dev.java/learn/api/collections-framework/)
  Loạt bài chính thức về List/Set/Map/Queue, dễ đọc. Use for: các bài collection.
- [Oracle Java Tutorial: Concurrency — Thread Interference / Synchronization](https://docs.oracle.com/javase/tutorial/essential/concurrency/interfere.html)
  Ngắn, dễ đọc, dùng đúng ví dụ `c++`. Use for: race condition, synchronized, intrinsic lock (nhập môn trước khi đọc JCiP).
- [Oracle JDK 21 Troubleshooting Guide: Diagnostic Tools](https://docs.oracle.com/en/java/javase/21/troubleshoot/diagnostic-tools.html)
  Use for: jcmd, jstack, thread dump, heap dump — quy trình debug production. Lưu ý: man page ghi jstack "experimental and unsupported", ưu tiên jcmd.
- [Spring Framework Reference: Proxying Mechanisms / Understanding AOP Proxies](https://docs.spring.io/spring-framework/reference/core/aop/proxying.html)
  Use for: proxy (JDK/CGLIB), self-invocation — cầu nối sang khoá Spring.
- [dev.java: Reflection](https://dev.java/learn/reflection/)
  Use for: reflection API, annotation lúc chạy.
- [JLS SE 21, Chapter 17.4: Memory Model](https://docs.oracle.com/javase/specs/jls/se21/html/jls-17.html#jls-17.4)
  Định nghĩa gốc happens-before (§17.4.5). Rất khó — chỉ để tra cứu/trích dẫn.
- [Aleksey Shipilëv — Close Encounters of The Java Memory Model Kind](https://shipilev.net/blog/2016/close-encounters-of-jmm-kind/)
  Nguồn đáng tin nhất về JMM ngoài spec. Use for: đào sâu sau khi đã nắm volatile/happens-before cơ bản.
- [JMH — Java Microbenchmark Harness (OpenJDK)](https://github.com/openjdk/jmh)
  Công cụ benchmark chuẩn. Use for: bất cứ khi nào cần đo hiệu năng nghiêm túc.
- [OpenJDK JEPs](https://openjdk.org/jeps/0)
  Use for: lý do thiết kế của từng tính năng (ví dụ JEP 280: string concat bằng `invokedynamic`).
- [Oracle Java Tutorial — Overriding and Hiding Methods](https://docs.oracle.com/javase/tutorial/java/IandI/override.html)
  Ngắn, dễ đọc. Use for: override vs hiding (static), bảng tóm tắt.
- [JLS §15.12.2 — Compile-Time Step 2: Determine Method Signature](https://docs.oracle.com/javase/specs/jls/se21/html/jls-15.html#jls-15.12.2)
  Luật chọn overload (3 vòng: không boxing → boxing → varargs; most specific). Use for: trích dẫn, giải thích bẫy overload.
- [Oracle Java Tutorial — Abstract Methods and Classes](https://docs.oracle.com/javase/tutorial/java/IandI/abstract.html) và [Controlling Access to Members](https://docs.oracle.com/javase/tutorial/java/javaOO/accesscontrol.html)
  Use for: so sánh interface/abstract class, bảng 4 mức truy cập.
- [Oracle Java Tutorial — Generics](https://docs.oracle.com/javase/tutorial/java/generics/index.html) (đặc biệt Type Erasure, Guidelines for Wildcard Use)
  Use for: erasure, wildcard, PECS. Kèm JLS §4.6 (erasure), §4.12.2 (heap pollution), §10.5 (ArrayStoreException).
- [Brian Goetz — Translation of Lambda Expressions](https://cr.openjdk.org/~briangoetz/lambda/lambda-translation.html)
  Người thiết kế lambda giải thích invokedynamic + LambdaMetafactory. Use for: lambda bên dưới.
- [Javadoc java.util.stream (package summary)](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/stream/package-summary.html) và [dev.java: Lambdas](https://dev.java/learn/lambdas/), [dev.java: Streams](https://dev.java/learn/api/streams/)
  Use for: laziness, side-effects, parallel; bài đọc dễ cho người mới.
- [Oracle Java Tutorial — Nested Classes](https://docs.oracle.com/javase/tutorial/java/javaOO/nested.html)
  Use for: inner vs static nested, local/anonymous class, khi nào dùng loại nào. Kèm JLS §8.1.3, Effective Java Item 24.
- [dev.java — Exceptions](https://dev.java/learn/exceptions/) và [Spring — Rolling Back a Declarative Transaction](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html)
  Use for: checked/unchecked, try-with-resources; Spring chỉ rollback unchecked mặc định. Kèm JLS §11, §14.20.2–3, JEP 358.
- [Javadoc TreeMap](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/TreeMap.html), [LinkedHashMap](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/LinkedHashMap.html), [Comparable](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Comparable.html)
  Use for: NavigableMap (floor/ceiling/subMap), LRU bằng removeEldestEntry, "consistent with equals".

- [dev.java — Using Records to Model Immutable Data](https://dev.java/learn/records/), [dev.java — Enums](https://dev.java/learn/classes-objects/enums/), JEP [395](https://openjdk.org/jeps/395) (record), [409](https://openjdk.org/jeps/409) (sealed), [440](https://openjdk.org/jeps/440) (record patterns), [441](https://openjdk.org/jeps/441) (switch pattern)
  Use for: Java hiện đại (bài 24). JEP 441 "Motivation" giải thích vì sao chuỗi instanceof dễ sai. Kèm Javadoc EnumMap, SwitchBootstraps; Effective Java Item 3, 37.

- [HashMap.java JDK 21 — "Implementation notes"](https://github.com/openjdk/jdk21u/blob/master/src/java.base/share/classes/java/util/HashMap.java), [JEP 180](https://openjdk.org/jeps/180), [Wikipedia: Red–black tree](https://en.wikipedia.org/wiki/Red%E2%80%93black_tree), [USFCA Red/Black Tree Visualization](https://www.cs.usfca.edu/~galles/visualization/RedBlack.html)
  Use for: bài 11–13 (bucket, treeify 8/64/6, Poisson, TreeNode ~2x size, thứ tự hash → compareTo → tieBreakOrder; luật cây đỏ-đen, h < 2·log₂(n+1)).

- [Oracle Tutorial — What Is an Object?](https://docs.oracle.com/javase/tutorial/java/concepts/object.html), [Martin Fowler — Tell Don't Ask](https://martinfowler.com/bliki/TellDontAsk.html), [Martin Fowler — Anemic Domain Model](https://martinfowler.com/bliki/AnemicDomainModel.html)
  Use for: OOP và đóng gói (bài 27). Kèm Effective Java Item 15, 16, 50 (Item 18 composition cho bài 28).

- [Javadoc ClassLoader](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/ClassLoader.html), [JVMS ch.5](https://docs.oracle.com/javase/specs/jvms/se21/html/jvms-5.html), [Spring Boot — The Executable Jar Format](https://docs.spring.io/spring-boot/specification/executable-jar/index.html), [Spring Boot — DevTools](https://docs.spring.io/spring-boot/reference/using/devtools.html)
  Use for: bài 29 (delegation, §5.3 class = tên + loader, §5.5 khởi tạo thất bại, fat jar JarLauncher, restart classloader).
- [Javadoc Stack](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Stack.html), [Javadoc AbstractList](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/AbstractList.html), [Oracle Tutorial — Inheritance](https://docs.oracle.com/javase/tutorial/java/IandI/subclasses.html)
  Use for: bài 28 (kế thừa vs composition), kèm Effective Java Item 18–19.

- [Javadoc ThreadLocal](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/ThreadLocal.html), [Tomcat Wiki — MemoryLeakProtection](https://cwiki.apache.org/confluence/display/TOMCAT/MemoryLeakProtection), [Spring Security — Servlet Authentication Architecture](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html), [Logback MDC](https://logback.qos.ch/manual/mdc.html), [JEP 506 Scoped Values](https://openjdk.org/jeps/506)
  Use for: bài 30 (ThreadLocal trong pool: lọt dữ liệu, giữ bộ nhớ/classloader; SecurityContextHolder mặc định ThreadLocal).
- [Javadoc CompletableFuture](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/CompletableFuture.html), [Javadoc CompletionStage](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/CompletionStage.html), [Spring Boot — Task Execution and Scheduling](https://docs.spring.io/spring-boot/reference/features/task-execution-and-scheduling.html), Book: _Modern Java in Action_ ch.16
  Use for: bài 31 (executor mặc định là commonPool, CompletionException, completeOnTimeout/orTimeout).

- [Javadoc java.util.concurrent](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/package-summary.html) (Semaphore, CountDownLatch, ReentrantLock, AQS), Book: _Java Concurrency in Practice_ §5.5 + ch.13
  Use for: bài 32 (synchronizers, tryLock, livelock).
- [Oracle Java 21 Troubleshooting Guide — Troubleshoot Memory Leaks](https://docs.oracle.com/en/java/javase/21/troubleshoot/troubleshooting-memory-leaks.html), [jcmd man page](https://docs.oracle.com/en/java/javase/21/docs/specs/man/jcmd.html), [Eclipse MAT](https://eclipse.dev/mat/), [Oracle — Diagnostic Tools (NMT)](https://docs.oracle.com/en/java/javase/21/troubleshoot/diagnostic-tools.html)
  Use for: bài 33 (các thông báo OOM, GC.class_histogram, HeapDumpOnOutOfMemoryError/ExitOnOutOfMemoryError, Native Memory Tracking).

- [Javadoc java.lang.ref](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/ref/package-summary.html), [Javadoc WeakHashMap](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/WeakHashMap.html), [Caffeine wiki — Eviction](https://github.com/ben-manes/caffeine/wiki/Eviction), [JEP 421](https://openjdk.org/jeps/421)
  Use for: bài 34 (reachability, soft xoá trước OOM, value trỏ key, khuyên giới hạn kích thước thay vì soft values).
- [jfr man page (JDK 21)](https://docs.oracle.com/en/java/javase/21/docs/specs/man/jfr.html), [JEP 328 Flight Recorder](https://openjdk.org/jeps/328), [JDK Mission Control](https://www.oracle.com/java/technologies/jdk-mission-control.html), [Flight Recorder API Programmer's Guide](https://docs.oracle.com/en/java/javase/21/jfapi/)
  Use for: bài 35 (jfr view hot-methods/contention-by-site, jcmd JFR.start/check/dump, custom event).

- [Oracle HotSpot GC Tuning Guide (JDK 21)](https://docs.oracle.com/en/java/javase/21/gctuning/), [JEP 439 Generational ZGC](https://openjdk.org/jeps/439), [JEP 474](https://openjdk.org/jeps/474)
  Use for: bài 36 (ergonomics: 1 CPU → Serial, MaxRAMPercentage 25%; G1 region; ZGC load barrier; generational ZGC mặc định từ JDK 23).
- [dev.java — The Date Time API](https://dev.java/learn/date-time/), [Javadoc java.time](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/package-summary.html), [Javadoc SimpleDateFormat](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/text/SimpleDateFormat.html), [Javadoc Clock](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/Clock.html)
  Use for: bài 37 (chọn kiểu, múi giờ ngầm định, Period vs Duration, SimpleDateFormat không thread-safe, test bằng Clock).
- [JEP 400: UTF-8 by Default](https://openjdk.org/jeps/400), [Javadoc Files](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Files.html), [dev.java — Java I/O API](https://dev.java/learn/java-io/), [RFC 8259 §8.1](https://www.rfc-editor.org/rfc/rfc8259#section-8.1), [MySQL utf8mb4](https://dev.mysql.com/doc/refman/8.0/en/charset-unicode-utf8mb4.html)
  Use for: bài 38 (charset mặc định trước/sau JDK 18, -Dfile.encoding=COMPAT, Files luôn UTF-8, readAllLines không dành cho file lớn, Files.lines phải đóng).
- [Oracle Secure Coding Guidelines §8](https://www.oracle.com/java/technologies/javase/seccodeguide.html#8), [OWASP Deserialization Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Deserialization_Cheat_Sheet.html), [JEP 290](https://openjdk.org/jeps/290), [Java Object Serialization Spec](https://docs.oracle.com/en/java/javase/21/docs/specs/serialization/index.html), [Spring Data Redis — Serializers](https://docs.spring.io/spring-data/redis/reference/redis/template.html), Effective Java 3rd ed. ch. 12 (Item 85, 88)
  Use for: bài 39 (không qua constructor, gadget chain, ObjectInputFilter, record dùng canonical constructor, RedisTemplate mặc định JDK serialization).
- [dev.java — Modules](https://dev.java/learn/modules/), [JEP 261](https://openjdk.org/jeps/261), [JEP 403](https://openjdk.org/jeps/403), [JEP 254 Compact Strings](https://openjdk.org/jeps/254), [jlink man page](https://docs.oracle.com/en/java/javase/21/docs/specs/man/jlink.html)
  Use for: bài 40 (exports vs opens, unnamed module, --add-opens khi nâng JDK 17, jlink).
- [retrievalpractice.org](https://www.retrievalpractice.org/)
  Use for: bài 41 ôn tập (vì sao tự kiểm tra + xen kẽ giúp nhớ lâu).
- [JEP 444 Virtual Threads](https://openjdk.org/jeps/444), [JEP 491](https://openjdk.org/jeps/491), [Oracle Core Libraries: Virtual Threads](https://docs.oracle.com/en/java/javase/21/core/virtual-threads.html), [Spring Boot 3.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.2-Release-Notes)
  Use for: bài 42 (carrier, pinning trong synchronized trên JDK 21, tracePinnedThreads, không pool virtual thread, spring.threads.virtual.enabled).
- [dev.java — Annotations](https://dev.java/learn/annotations/), [Javadoc RetentionPolicy](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/annotation/RetentionPolicy.html), [Javadoc Inherited](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/annotation/Inherited.html), [Spring — Meta-annotations](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html#beans-meta-annotations), [Spring — Using @Transactional](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html)
  Use for: bài 43 (retention mặc định CLASS, meta-annotation, @Inherited không qua interface, annotation processor).

## Wisdom (Communities)

- [r/java](https://www.reddit.com/r/java/)
  Moderation tốt, có kỹ sư OpenJDK tham gia. Use for: thảo luận thiết kế, tin tức JVM.
- [Stack Overflow — tag `java` / `jvm`](https://stackoverflow.com/questions/tagged/jvm)
  Use for: câu hỏi cụ thể, có code tái hiện.

## Gaps
- Chưa có nguồn tiếng Việt chất lượng cao, đáng tin cậy.
