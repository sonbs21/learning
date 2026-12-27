package dev.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class App {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(App.class, args);
        ProductRepository products = context.getBean(ProductRepository.class);
        OrderRepository orders = context.getBean(OrderRepository.class);
        WarehouseNotifier notifier = context.getBean(WarehouseNotifier.class);
        OrderService service = context.getBean(OrderService.class);

        System.out.println("Class thật của bean: " + service.getClass().getName());
        Long id = products.save(new Product("Áo thun", 10)).getId();
        print("Ban đầu", products, orders, id);

        System.out.println("--- Đơn 1: đặt 2 áo, mọi thứ bình thường");
        service.place(id, 2);
        print("Sau đơn 1", products, orders, id);

        System.out.println("--- Đơn 2: đặt 3 áo, nhưng hệ thống báo kho bị hỏng");
        notifier.setBroken(true);
        try {
            service.placeWithLog(id, 3);
        } catch (IllegalStateException e) {
            System.out.println("Đặt hàng thất bại: " + e.getMessage());
        }
        print("Sau đơn 2", products, orders, id);

        context.close();
    }

    static void print(String label, ProductRepository products, OrderRepository orders, Long id) {
        System.out.println(">>> " + label + ": kho còn " + products.findById(id).orElseThrow().getStock()
                + " áo, có " + orders.count() + " đơn");
    }
}
