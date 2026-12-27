package dev.lab;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final ProductRepository products;

    public OrderService(OrderRepository orders, ProductRepository products) {
        this.orders = orders;
        this.products = products;
    }

    // 3 đơn, mỗi đơn 2 dòng hàng.
    @Transactional
    public void seed() {
        Product ao = products.save(new Product("Áo thun"));
        Product mu = products.save(new Product("Mũ lưỡi trai"));
        Product quan = products.save(new Product("Quần jean"));
        Product[][] carts = { { ao, mu }, { mu, quan }, { quan, ao } };
        for (Product[] cart : carts) {
            Order order = new Order();
            order.addItem(cart[0], 1);
            order.addItem(cart[1], 2);
            orders.save(order);
        }
    }

    // In mọi đơn kèm các dòng hàng của nó.
    @Transactional
    public void printAll() {
        List<Order> all = orders.findAll();
        System.out.println("(có " + all.size() + " đơn)");
        for (Order order : all) {
            System.out.println("Đơn " + order.getId() + ": " + order.getItems());
        }
    }
}
