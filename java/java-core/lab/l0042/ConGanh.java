// Một virtual thread "cưỡi" lên thread thật (carrier) nào? Trước và sau khi chờ có giống nhau không?
public class ConGanh {
    public static void main(String[] args) throws Exception {
        Thread[] ds = new Thread[4];
        for (int i = 0; i < ds.length; i++) {
            int so = i;
            ds[i] = Thread.ofVirtual().start(() -> {
                System.out.println("việc " + so + " trước khi chờ: " + Thread.currentThread());
                try { Thread.sleep(100); } catch (InterruptedException e) { return; }
                System.out.println("việc " + so + " sau khi chờ : " + Thread.currentThread());
            });
        }
        for (Thread t : ds) t.join();
    }
}
