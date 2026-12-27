// Một danh sách liên kết tự viết: mỗi "toa" giữ một giá trị và một mũi tên tới toa kế tiếp.
public class DanhSachLienKet {
    static class Node {
        String key;
        Node next;                      // mũi tên tới node kế tiếp (null = hết)
        Node(String key) { this.key = key; }
    }

    public static void main(String[] args) {
        Node dau = new Node("an");
        dau.next = new Node("binh");
        dau.next.next = new Node("chi");
        dau.next.next.next = new Node("dung");

        String canTim = "dung";
        int buoc = 0;
        for (Node n = dau; n != null; n = n.next) {        // phải đi lần lượt từ đầu
            buoc++;
            System.out.println("Bước " + buoc + ": so \"" + n.key + "\"");
            if (n.key.equals(canTim)) { System.out.println("Tìm thấy sau " + buoc + " bước"); break; }
        }
    }
}
