package GYMAPP;

//Abstraksi
abstract class Member {
    private final String id;
    private final String nama;
    private final String nomorHp;

    public Member(String id, String nama, String nomorHp) {
        this.id = id;
        this.nama = nama;
        this.nomorHp = nomorHp;
    }

    // Encapsulation
    public String getId() {return id;}
    public String getNama() {return nama;}
    public String getNomorHp() {return nomorHp;}

    public abstract String getJenisMember();
    public abstract int getBiayaPaket();
}

// Inheritance 
class MemberRegular extends Member {
    public MemberRegular(String id, String nama, String hp) {
        super(id, nama, hp);
    }

    //Polymorphism
    @Override
    public String getJenisMember() {
        return "Regular";
    }

    @Override
    public int getBiayaPaket() {
        return 150000;
    }
}

// Inheritance
class MemberVIP extends Member {
    public MemberVIP(String id, String nama, String hp) {
        super(id, nama, hp);
    }

    //Polymorphism
    @Override
    public String getJenisMember() {
        return "VIP";
    }

    @Override
    public int getBiayaPaket() {
        return 250000;
    }
}

// Inheritance
class PersonalTrainer extends Member {
    public PersonalTrainer(String idTrainer, String nama) {
        super(idTrainer, nama, "-");
    }

    public String getIdTrainer() {
        return getId();
    }

    //Polymorphism
    @Override
    public String getJenisMember() {
        return "Personal Trainer";
    }

    @Override
    public int getBiayaPaket() {
        return 0;   // trainer tidak membayar paket
    }

    @Override
    public String toString() {
        return getId() + " - " + getNama();
    }
}


class HasilBayar {
    // Encapsulation
    final String metode;
    final int tagihan;
    final int dibayar;

    HasilBayar(String metode, int tagihan, int dibayar) {
        this.metode = metode;
        this.tagihan = tagihan;
        this.dibayar = dibayar;
    }

    int kembalian() {
        return dibayar - tagihan;
    }
}