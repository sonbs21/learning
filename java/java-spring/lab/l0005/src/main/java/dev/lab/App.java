package dev.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class App {

    public static void main(String[] args) {
        System.out.println("1. Khởi động Spring");
        ApplicationContext context = SpringApplication.run(App.class, args);

        System.out.println("2. Xin OrderService hai lần");
        OrderService a = context.getBean(OrderService.class);
        OrderService b = context.getBean(OrderService.class);
        System.out.println("   a == b ? " + (a == b));

        System.out.println("3. An và Bình mỗi người xin một giỏ hàng");
        ShoppingCart cartOfAn = context.getBean(ShoppingCart.class);
        ShoppingCart cartOfBinh = context.getBean(ShoppingCart.class);
        cartOfAn.add("Áo thun");
        System.out.println("   Cùng một giỏ? " + (cartOfAn == cartOfBinh));
        System.out.println("   Giỏ của An:   " + cartOfAn.getItems());
        System.out.println("   Giỏ của Bình: " + cartOfBinh.getItems());
    }
}
