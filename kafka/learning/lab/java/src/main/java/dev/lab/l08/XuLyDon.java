package dev.lab.l08;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;

/**
 * Bài 8: service kho tự commit bằng tay, sau từng event.
 *   ./chay.sh dev.lab.l08.XuLyDon sau        xử lý rồi mới commit   (group kho-sau)
 *   ./chay.sh dev.lab.l08.XuLyDon truoc      commit rồi mới xử lý   (group kho-truoc)
 *   thêm số N (vd: sau 3) để giả lập crash đúng ở event thứ N, ngay giữa "xử lý" và "commit".
 */
public class XuLyDon {

    public static void main(String[] args) {
        boolean commitTruoc = args.length > 0 && args[0].equals("truoc");
        int crashTai = args.length > 1 ? Integer.parseInt(args[1]) : -1;
        String group = commitTruoc ? "kho-truoc" : "kho-sau";

        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, group);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");   // tự quyết định lúc commit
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

        System.out.printf("Service kho (group %s, %s) đã bật%s%n", group,
                commitTruoc ? "commit TRƯỚC khi xử lý" : "xử lý TRƯỚC khi commit",
                crashTai > 0 ? ", sẽ crash ở event thứ " + crashTai : "");
        int dem = 0;
        try {
            consumer.subscribe(List.of("don-hang"));
            while (true) {
                for (ConsumerRecord<String, String> r : consumer.poll(Duration.ofSeconds(1))) {
                    dem++;
                    // committed offset = offset của event TIẾP THEO sẽ đọc
                    Map<TopicPartition, OffsetAndMetadata> offsetKeTiep =
                            Map.of(new TopicPartition(r.topic(), r.partition()), new OffsetAndMetadata(r.offset() + 1));
                    if (commitTruoc) {
                        consumer.commitSync(offsetKeTiep);
                        if (dem == crashTai) crash();
                        xuLy(r);
                    } else {
                        xuLy(r);
                        if (dem == crashTai) crash();
                        consumer.commitSync(offsetKeTiep);
                    }
                }
            }
        } catch (WakeupException e) {
            // tắt êm (bài 7)
        } finally {
            consumer.close();
            System.out.println("Đã close().");
        }
    }

    static void xuLy(ConsumerRecord<String, String> r) {
        System.out.printf("  xử lý p%d/offset %d: %s%n", r.partition(), r.offset(), r.value());
    }

    static void crash() {
        System.out.println("  💥 CRASH (mất điện): JVM tắt ngay, không close");
        Runtime.getRuntime().halt(1);   // tắt JVM ngay, không chạy shutdown hook: giống kill -9
    }
}
