package dev.lab.l09;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;

/**
 * Bài 9: giống chế độ "sau" của bài 8 (xử lý rồi mới commit → at-least-once),
 * nhưng xử lý IDEMPOTENT: nhớ event nào đã xử lý trong "database" (file kho-da-xu-ly.txt),
 * gặp lại thì bỏ qua.
 *   ./chay.sh dev.lab.l09.XuLyDonIdem 3    crash ở event thứ 3, ngay sau khi xử lý, trước khi commit
 */
public class XuLyDonIdem {

    static final Path DATABASE = Path.of("kho-da-xu-ly.txt");

    public static void main(String[] args) throws IOException {
        int crashTai = args.length > 0 ? Integer.parseInt(args[0]) : -1;
        Set<String> daXuLy = Files.exists(DATABASE) ? new HashSet<>(Files.readAllLines(DATABASE)) : new HashSet<>();

        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "kho-idem");
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());

        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props);
        Thread mainThread = Thread.currentThread();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            consumer.wakeup();
            try {
                mainThread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }));

        System.out.printf("Service kho (group kho-idem) đã bật, database đang có %d event đã xử lý%s%n",
                daXuLy.size(), crashTai > 0 ? ", sẽ crash ở event thứ " + crashTai : "");
        int dem = 0;
        try {
            consumer.subscribe(List.of("don-hang"));
            while (true) {
                for (ConsumerRecord<String, String> r : consumer.poll(Duration.ofSeconds(1))) {
                    dem++;
                    xuLyIdempotent(r, daXuLy);
                    if (dem == crashTai) {
                        System.out.println("  💥 CRASH (mất điện): JVM tắt ngay, chưa commit");
                        Runtime.getRuntime().halt(1);
                    }
                    consumer.commitSync(Map.of(new TopicPartition(r.topic(), r.partition()),
                            new OffsetAndMetadata(r.offset() + 1)));
                }
            }
        } catch (WakeupException e) {
            // tắt êm (bài 7)
        } finally {
            consumer.close();
            System.out.println("Đã close().");
        }
    }

    /** Mã định danh event: mỗi trạng thái của một đơn chỉ xảy ra một lần, nên nội dung event là duy nhất. */
    static void xuLyIdempotent(ConsumerRecord<String, String> r, Set<String> daXuLy) {
        String eventId = r.value();
        if (daXuLy.contains(eventId)) {
            System.out.printf("  bỏ qua p%d/offset %d: %s (đã xử lý rồi)%n", r.partition(), r.offset(), eventId);
            return;
        }
        try {
            // "Xử lý" và "ghi nhớ đã xử lý" là MỘT lần ghi vào database: hoặc có cả hai, hoặc không có gì.
            Files.writeString(DATABASE, eventId + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        daXuLy.add(eventId);
        System.out.printf("  xử lý p%d/offset %d: %s%n", r.partition(), r.offset(), eventId);
    }
}
