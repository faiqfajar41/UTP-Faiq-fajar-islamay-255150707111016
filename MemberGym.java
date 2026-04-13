import java.util.*;

// kelas abstrak Member sesuai diagram UML
abstract class Member {
    private String id;
    private String nama;
    private int saldo;

    public Member(String id, String nama) {
        this.id = id;
        this.nama = nama;
        this.saldo = 0;
    }
    // getter sesuai diagram: getId, getNama, getSaldo, getInfo
    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public int getSaldo() {
        return saldo;
    }

    // topUp sesuai diagram
    public void topUp(int jumlah) {
        saldo += jumlah;
    }

    // getInfo sesuai diagram
    public String getInfo() {
        return id + " | " + nama + " | " + getTipe() + " | saldo: " + saldo;
    }

    // buy sesuai diagram: buy(layanan: String, sesi: int): int
    public void buy(String layanan, int sesi) {
        int hargaDasar = getHargaLayanan(layanan) * sesi;
        int total = hitungPembayaran(hargaDasar, sesi);
        saldo -= total;
    }

    // helper ambil harga layanan
    public int getHargaLayanan(String layanan) {
        if (layanan.equals("cardio")) return 20000;
        if (layanan.equals("yoga")) return 25000;
        if (layanan.equals("personal_training")) return 40000;
        return -1;
    }

    // buat tau tipe member (REGULER / VIP)
    public abstract String getTipe();

    // abstract sesuai diagram: hitungPembayaran(hargaDasar: int, sesi: int): int
    public abstract int hitungPembayaran(int hargaDasar, int sesi);
}

// kelas Reguler turunan dari Member
class Reguler extends Member {

    // konstruktor sesuai diagram: Reguler(id: String, nama: String)
    public Reguler(String id, String nama) {
        super(id, nama);
    }

    @Override
    public String getTipe() {
        return "REGULER";
    }

    // hitungPembayaran sesuai diagram
    @Override
    public int hitungPembayaran(int hargaDasar, int sesi) {
        int subtotal = hargaDasar;

        // diskon 10% kalo sesi > 5
        if (sesi > 5) {
            int diskon = (int)(hargaDasar * 0.10);
            subtotal -= diskon;
        }

        // pajak 5% dari subtotal, bulatkan ke bawah
        int pajak = (int)(subtotal * 0.05);
        int total = subtotal + pajak;

        if (total < 0) total = 0;
        return total;
    }
}

// kelas VIP turunan dari Member
class VIP extends Member {

    // konstruktor sesuai diagram: VIP(id: String, nama: String)
    public VIP(String id, String nama) {
        super(id, nama);
    }

    @Override
    public String getTipe() {
        return "VIP";
    }

    // hitungPembayaran sesuai diagram
    @Override
    public int hitungPembayaran(int hargaDasar, int sesi) {
        int subtotal = hargaDasar;

        // diskon 10% kalo sesi > 5
        if (sesi > 5) {
            int diskon = (int)(hargaDasar * 0.10);
            subtotal -= diskon;
        }

        // diskon tambahan VIP 15% dari harga dasar
        int diskonVip = (int)(hargaDasar * 0.15);
        subtotal -= diskonVip;

        // pajak 5% dari subtotal, bulatkan ke bawah
        int pajak = (int)(subtotal * 0.05);
        int total = subtotal + pajak;

        if (total < 0) total = 0;
        return total;
    }
}

// kelas GymSystem sesuai diagram
class GymSystem {
    private List<Member> members = new ArrayList<>();

    // addMember(tipe: String, id: String, nama: String): void
    public void addMember(String tipe, String id, String nama) {
        if (findMember(id) != null) {
            System.out.println("Member sudah terdaftar");
            return;
        }

        Member m;
        if (tipe.equals("REGULER")) {
            m = new Reguler(id, nama);
        } else {
            m = new VIP(id, nama);
        }

        members.add(m);
        System.out.println(tipe + " " + id + " berhasil ditambahkan");
    }

    // topUp(id: String, jumlah: int): void
    public void topUp(String id, int jumlah) {
        Member m = findMember(id);
        if (m == null) {
            System.out.println("Member tidak ditemukan");
            return;
        }
        m.topUp(jumlah);
        System.out.println("Saldo " + id + ": " + m.getSaldo());
    }

    // buy(id: String, layanan: String, sesi: int): void
    public void buy(String id, String layanan, int sesi) {
        // cek member dulu
        Member m = findMember(id);
        if (m == null) {
            System.out.println("Member tidak ditemukan");
            return;
        }

        // cek layanan valid
        if (m.getHargaLayanan(layanan) == -1) {
            System.out.println("Layanan tidak valid");
            return;
        }

        // hitung total
        int hargaDasar = m.getHargaLayanan(layanan) * sesi;
        int total = m.hitungPembayaran(hargaDasar, sesi);

        // cek saldo cukup
        if (m.getSaldo() < total) {
            System.out.println("Saldo " + id + " tidak cukup");
            return;
        }

        m.buy(layanan, sesi);
        System.out.println("Total bayar " + id + ": " + total);
        System.out.println("Saldo " + id + ": " + m.getSaldo());
    }

    // check(id: String): void
    public void check(String id) {
        Member m = findMember(id);
        if (m == null) {
            System.out.println("Member tidak ditemukan");
            return;
        }
        System.out.println(m.getInfo());
    }

    // count(): int
    public int count() {
        return members.size();
    }

    // findMember(id: String): Member
    public Member findMember(String id) {
        for (Member m : members) {
            if (m.getId().equals(id)) return m;
        }
        return null;
    }
}

public class MemberGym {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        GymSystem gym = new GymSystem();

        int n = Integer.parseInt(sc.nextLine().trim());

        for (int i = 0; i < n; i++) {
            String line = sc.nextLine().trim();
            String[] parts = line.split(" ");
            String perintah = parts[0];

            if (perintah.equals("ADD")) {
                String tipe = parts[1];
                String id = parts[2];
                String nama = parts[3];
                gym.addMember(tipe, id, nama);

            } else if (perintah.equals("TOPUP")) {
                String id = parts[1];
                int jumlah = Integer.parseInt(parts[2]);
                gym.topUp(id, jumlah);

            } else if (perintah.equals("BUY")) {
                String id = parts[1];
                String layanan = parts[2];
                int sesi = Integer.parseInt(parts[3]);
                gym.buy(id, layanan, sesi);

            } else if (perintah.equals("CHECK")) {
                String id = parts[1];
                gym.check(id);

            } else if (perintah.equals("COUNT")) {
                System.out.println("Total member: " + gym.count());
            }
        }

        sc.close();
    }
}