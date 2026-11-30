import java.util.Stack;

// "Bệnh" 2: Stack của JDK kế thừa Vector, nên lộ hết method của danh sách.
public class StackSai {
    public static void main(String[] args) {
        Stack<String> don = new Stack<>();       // đơn mới nhất pha trước
        don.push("D01");
        don.push("D02");
        don.push("D03");
        don.add(0, "D99");                       // chen xuống đáy: Stack không được phép
        don.remove(1);                           // rút đơn ở giữa
        System.out.println(don + " | pop: " + don.pop());
    }
}
