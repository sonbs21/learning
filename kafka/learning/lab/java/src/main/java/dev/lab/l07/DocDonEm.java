package dev.lab.l07;

import java.time.Duration;
import java.util.List;
import java.util.Properties;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;

/** Bài 7: service kho giống bài 6, nhưng tắt êm: Ctrl+C → wakeup() → close(). */
public class DocDonEm {

    public static void main(String[] args) {
        long batDau = System.currentTimeMillis();
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "kho");
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());

        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props);
        Thread mainThread = Thread.currentThread();

        // Ctrl+C → JVM chạy shutdown hook này trên một thread khác.
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Nhận Ctrl+C, gọi wakeup()...");
            consumer.wakeup();      // làm poll() đang chờ ném WakeupException
            try {
                mainThread.join();  // chờ main close() xong rồi JVM mới được tắt
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }));

        try {
            consumer.subscribe(List.of("don-hang"));
            System.out.println("Service kho đã bật, đang chờ event... (Ctrl+C để tắt)");
            while (true) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(1));
                if (!records.isEmpty()) {
                    System.out.printf("-- [%.1fs] poll trả về %d event%n", (System.currentTimeMillis() - batDau) / 1000.0, records.count());
                }
                for (ConsumerRecord<String, String> r : records) {
                    System.out.printf("partition %d, offset %d: %s = %s%n", r.partition(), r.offset(), r.key(), r.value());
                }
            }
        } catch (WakeupException e) {
            // Bình thường: đây là cách ta tự thoát khỏi vòng poll.
        } finally {
            consumer.close();       // commit offset lần cuối + rời group ngay
            System.out.println("Đã close(): offset đã commit, đã rời group.");
        }
    }
}
