// Mỗi class do class loader nào nạp? Và cha của các loader đó là ai?
public class AiNap {
    public static void main(String[] args) throws Exception {
        System.out.println("String     ← " + String.class.getClassLoader());
        System.out.println("Connection ← " + java.sql.Connection.class.getClassLoader());
        System.out.println("AiNap      ← " + AiNap.class.getClassLoader());

        ClassLoader l = AiNap.class.getClassLoader();
        while (l != null) {
            System.out.println("  " + l.getName() + " → cha: " + (l.getParent() == null ? "bootstrap (null)" : l.getParent().getName()));
            l = l.getParent();
        }
    }
}
