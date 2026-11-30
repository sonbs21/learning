package dev.lab.l11;

import java.util.Properties;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringSerializer;

/** Bài 11: ghi 1 event vào cụm 3 broker với acks chọn từ dòng lệnh: ./chay.sh dev.lab.l11.GuiAcks all|1 */
public class GuiAcks {

    public static void main(String[] args) throws Exception {
        String acks = args.length > 0 ? args[0] : "all";

        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092,localhost:9093,localhost:9094");
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.ACKS_CONFIG, acks);
        // Mặc định producer kiên nhẫn thử lại tới 2 phút; lab rút xuống 10 giây cho đỡ chờ.
        props.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, 5000);
        props.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, 10000);

        long batDau = System.currentTimeMillis();
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(props)) {
            ProducerRecord<String, String> record = new ProducerRecord<>("don-hang", "don-1", "don #1 da huy");
            RecordMetadata meta = producer.send(record).get();
            System.out.printf("acks=%s: ĐÃ GHI → partition %d, offset %d (sau %d ms)%n",
                acks, meta.partition(), meta.offset(), System.currentTimeMillis() - batDau);
        } catch (Exception e) {
            Throwable goc = e.getCause() != null ? e.getCause() : e;
            System.out.printf("acks=%s: THẤT BẠI sau %d ms → %s%n",
                acks, System.currentTimeMillis() - batDau, goc);
        }
    }
}
