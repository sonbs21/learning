// "Bệnh": trang chủ gọi 3 service LẦN LƯỢT, dù 3 việc không phụ thuộc nhau.
public class TuanTu {
    public static void main(String[] args) {
        long t0 = System.nanoTime();
        String khach = DichVu.thongTinKhach("K01");
        int diem = DichVu.diemThuong("K01");
        String mon = DichVu.goiYMon("K01");
        System.out.printf("%s | %d điểm | gợi ý: %s%n", khach, diem, mon);
        System.out.printf("mất %d ms%n", (System.nanoTime() - t0) / 1_000_000);
    }
}
