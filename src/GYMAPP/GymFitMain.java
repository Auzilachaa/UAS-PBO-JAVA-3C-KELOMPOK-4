package GYMAPP;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class GymFitMain extends JFrame {
    private final ArrayList<PersonalTrainer> daftarTrainer = new ArrayList<>(Arrays.asList(
            new PersonalTrainer("TR001", "Andi"),
            new PersonalTrainer("TR002", "Budi"),
            new PersonalTrainer("TR003", "Agung"),
            new PersonalTrainer("TR004", "Citra")
        )
    );

    private final JTextField txtNama = new JTextField(15);
    private final JTextField txtHp = new JTextField(15);
    private final JTextField txtCari = new JTextField(12);

    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"Regular", "VIP"});
    private final JComboBox<String> cmbFilterJenis = new JComboBox<>(new String[]{"Semua", "Regular", "VIP"});
    private final JComboBox<String> cmbMemberReservasi = new JComboBox<>();
    private final JComboBox<PersonalTrainer> cmbTrainer = new JComboBox<>();
    private final JTextField txtCariPresensi = new JTextField(12);
    private final JComboBox<String> cmbFilterJenisPresensi = new JComboBox<>(new String[]{"Semua", "Regular", "VIP"});
    private final JLabel lblInfoTrainer = new JLabel("-");
    private boolean pembaruanTanggal = false;   // mencegah query berulang saat daftar hari dibangun ulang

    
    private final JComboBox<String> cmbBulanLap = new JComboBox<>(new String[]{
        "Semua Bulan", "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"});
    private final JComboBox<String> cmbTahunLap = new JComboBox<>();
    private final JLabel lblTotalPemasukan = new JLabel("Rp 0");
    private final JLabel lblJmlTransaksi = new JLabel("0");
    private final JLabel lblDariPendaftaran = new JLabel("Rp 0");
    private final JLabel lblDariUpgrade = new JLabel("Rp 0");
    private final JLabel lblDariRegular = new JLabel("Rp 0");
    private final JLabel lblDariVip = new JLabel("Rp 0");
    private final int[] ringkasanLap = new int[6];


    private final JComboBox<Integer> cmbTglRsv = new JComboBox<>();
    private final JComboBox<String> cmbBlnRsv = new JComboBox<>(new String[]{
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"});
    private final JComboBox<Integer> cmbThnRsv = new JComboBox<>();
    private final JComboBox<String> cmbJamRsv = new JComboBox<>();
    private final DefaultTableModel modelMember = buatModel(new String[]{
                "ID Member", "Nama", "Nomor HP",
                "Jenis Member", "Biaya Paket", "Aksi"
    });

    private final DefaultTableModel modelReservasi = buatModel(new String[]{
                "ID Reservasi", "ID Member", "Nama",
                "Trainer", "Tanggal", "Jam"
    });

    private final DefaultTableModel modelPresensi = buatModel(new String[]{
                "ID Presensi", "ID Member", "Nama", "Jenis Member", "Tanggal", "Jam"
    });

    private final JTable tabelMember = new JTable(modelMember);
    private final JTable tabelReservasi = new JTable(modelReservasi);
    private final JTable tabelPresensi = new JTable(modelPresensi);

    private final DefaultTableModel modelPemasukan = buatModel(new String[]{
                "ID Pembayaran", "Tanggal", "ID Member", "Nama",
                "Paket", "Transaksi", "Metode", "Jumlah"
    });
    private final JTable tabelPemasukan = new JTable(modelPemasukan);

    public GymFitMain() {
        setTitle("GymApp");
        setSize(1050, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        siapkanTabelPembayaran();

        for (PersonalTrainer trainer : daftarTrainer) { cmbTrainer.addItem(trainer);}

        JLabel judul = new JLabel( "GYMAPP", SwingConstants.CENTER);
        judul.setFont(new Font("SansSerif", Font.BOLD, 22));
        judul.setOpaque(true);
        judul.setBackground(WARNA_GELAP);
        judul.setForeground(Color.WHITE);
        judul.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 5));

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Data Member", buatPanelMember());
        tab.addTab("Reservasi Trainer", buatPanelReservasi());
        tab.addTab("Riwayat Presensi", buatPanelPresensi());
        tab.addTab("Laporan Pemasukan", buatPanelPemasukan());

        setLayout(new BorderLayout());
        add(judul, BorderLayout.NORTH);
        add(tab, BorderLayout.CENTER);

        // Muat data awal dari database
        tampilkanMember("");
        sinkronisasiMember();
        tampilkanReservasi();
        tampilkanPresensi();
        tampilkanPemasukan();
    }

    private DefaultTableModel buatModel(String[] kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }


    private static final Color WARNA_GELAP  = new Color(0x263238);
    private static final Color WARNA_UTAMA  = new Color(0x2E7D32);
    private static final Color WARNA_INFO   = new Color(0x002171);
    private static final Color WARNA_BAHAYA = new Color(0xC62828);
    private static final Color WARNA_LATAR  = new Color(0xF5F7F8);

    private static javax.swing.border.TitledBorder judulBorder(String teks) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), teks,
                javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), WARNA_GELAP);
    }

    private static void styleTombol(JButton tombol, Color warna) {
        tombol.setBackground(warna);
        tombol.setForeground(Color.WHITE);
        tombol.setFont(tombol.getFont().deriveFont(Font.BOLD));
        tombol.setFocusPainted(false);
        tombol.setOpaque(true);
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static void styleTabel(JTable tabel, int kolomJenis) {
        tabel.setRowHeight(25);
        tabel.setGridColor(new Color(0xCFD8DC));

        JTableHeader header = tabel.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 30));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai,
                    boolean dipilih, boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(t, nilai, false, false, baris, kolom);
                setOpaque(true);
                setBackground(WARNA_GELAP);
                setForeground(Color.WHITE);
                setFont(t.getFont().deriveFont(Font.BOLD));
                setHorizontalAlignment(SwingConstants.CENTER);
                return this;
            }
        });
    }


    private void errorDb(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Kesalahan database:\n" + ex.getMessage());
    }

    private String idBerikutnya(Connection con, String tabel, String kolom, String prefix) throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(" + kolom + ",4) AS UNSIGNED)),0)+1 FROM " + tabel;
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return String.format(prefix + "%03d", rs.getInt(1));
        }
    }

    private static String rupiah(int nilai) {
        return Struk.rupiah(nilai);
    }

    private Member buatMember(String id, String nama, String hp, String jenis) {
        return "VIP".equals(jenis) ? new MemberVIP(id, nama, hp)
                                   : new MemberRegular(id, nama, hp);
    }

    // PEMBAYARAN & STRUK 

    private void siapkanTabelPembayaran() {
        String sql = "CREATE TABLE IF NOT EXISTS pembayaran ("
                   + "id_pembayaran VARCHAR(10) PRIMARY KEY, "
                   + "id_member VARCHAR(10) NOT NULL, "
                   + "nama_member VARCHAR(100) NOT NULL, "
                   + "jenis_member VARCHAR(20) NOT NULL, "
                   + "jenis_transaksi VARCHAR(20) NOT NULL, "
                   + "metode VARCHAR(20) NOT NULL, "
                   + "jumlah INT NOT NULL, "
                   + "tanggal DATE NOT NULL, "
                   + "jam TIME NOT NULL)";
        try (Connection con = Koneksi.getConnection();
             Statement st = con.createStatement()) {
            st.executeUpdate(sql);
        } catch (SQLException ex) {
            errorDb(ex);
        }
    }

    
    private String catatPembayaran(Connection con, String idMember, String nama, String jenisPaket, String jenisTransaksi, HasilBayar hb, LocalDateTime waktu) throws SQLException {
        String idPay = idBerikutnya(con, "pembayaran", "id_pembayaran", "PAY");
        String sql = "INSERT INTO pembayaran (id_pembayaran, id_member, nama_member, jenis_member, "
                   + "jenis_transaksi, metode, jumlah, tanggal, jam) VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idPay);
            ps.setString(2, idMember);
            ps.setString(3, nama);
            ps.setString(4, jenisPaket);
            ps.setString(5, jenisTransaksi);
            ps.setString(6, hb.metode);
            ps.setInt(7, hb.tagihan);
            ps.setDate(8, java.sql.Date.valueOf(waktu.toLocalDate()));
            ps.setTime(9, java.sql.Time.valueOf(waktu.toLocalTime()));
            ps.executeUpdate();
        }
        return idPay;
    }

    
    private void tampilkanStruk(String noStruk, Member m, String paketTeks, String transaksi, HasilBayar hb, LocalDateTime waktu) {
        ArrayList<String> baris = Struk.buatTeks(noStruk, m, paketTeks, transaksi, hb, waktu);

        JTextArea area = new JTextArea(String.join("\n", baris));
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setEditable(false);
        area.setBackground(Color.WHITE);
        area.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        Object[] opsi = {"Simpan Struk (PNG)", "Tutup"};
        int pilihan = JOptionPane.showOptionDialog(this, area,
                "Pembayaran Berhasil - Struk " + noStruk,
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, opsi, opsi[1]);

        if (pilihan == 0) {
            StrukPng.simpan(this, baris, "Struk_" + noStruk);
        }
    }

    // ================= MEMBER =================

    private JPanel buatPanelMember() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(judulBorder("Form Pendaftaran dan Paket Langganan"));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        tambahField(form, c, 0, "Nama Lengkap:", txtNama);
        tambahField(form, c, 1, "Nomor HP:", txtHp);
        tambahField(form, c, 2, "Jenis Paket:", cmbJenis);

        JButton btnTambah = new JButton("Tambah Member");
        styleTombol(btnTambah, WARNA_UTAMA);
        JButton btnCari = new JButton("Search");
        styleTombol(btnCari, WARNA_INFO);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnTambah);

        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        form.add(tombol, c);

        // panel pencarian: kata kunci, tombol Cari, lalu filter jenis member di sebelahnya
        JPanel pencarian = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pencarian.setBorder(judulBorder("Searching"));
        pencarian.add(new JLabel("Nama / ID / HP:"));
        pencarian.add(txtCari);
        pencarian.add(btnCari);
        pencarian.add(new JLabel("Jenis Member:"));
        pencarian.add(cmbFilterJenis);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.WEST);
        atas.add(pencarian, BorderLayout.CENTER);

        styleTabel(tabelMember, 3);
        pasangAksiMember();

        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelMember), BorderLayout.CENTER);

        btnTambah.addActionListener(e -> tambahMember());
        btnCari.addActionListener(e -> tampilkanMember(txtCari.getText()));
        txtCari.addActionListener(e -> tampilkanMember(txtCari.getText()));

        cmbFilterJenis.addActionListener(e -> tampilkanMember(txtCari.getText()));
        return panel;
    }

    private void tambahField(JPanel panel, GridBagConstraints c, int baris, String label, JComponent input) {
        c.gridx = 0;
        c.gridy = baris;
        c.gridwidth = 1;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        panel.add(input, c);
    }

    private void tambahMember() {
        String nama = txtNama.getText().trim();
        String hp = txtHp.getText().trim();
        String jenis = (String) cmbJenis.getSelectedItem();

        if (nama.isEmpty() || hp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama dan nomor HP wajib diisi!");
            return;
        }


        Member pratinjau = buatMember("-", nama, hp, jenis);
        HasilBayar bayar = konfirmasiPembayaran(pratinjau);
        if (bayar == null) {
            JOptionPane.showMessageDialog(this, "Pendaftaran dibatalkan.\nMember belum disimpan.");
            return;
        }

        LocalDateTime waktu = LocalDateTime.now();
        Member member = null;
        String noStruk = null;

        try (Connection con = Koneksi.getConnection()) {
            con.setAutoCommit(false);  
            try {
                String id = idBerikutnya(con, "member", "id_member", "MBR");
                member = buatMember(id, nama, hp, jenis);

                String sql = "INSERT INTO member VALUES (?,?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, member.getId());
                    ps.setString(2, member.getNama());
                    ps.setString(3, member.getNomorHp());
                    ps.setString(4, member.getJenisMember());
                    ps.setInt(5, member.getBiayaPaket());
                    ps.executeUpdate();
                }

                noStruk = catatPembayaran(con, member.getId(), member.getNama(), member.getJenisMember(), "Pendaftaran", bayar, waktu);
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            errorDb(ex);
            return;
        }

        sinkronisasiMember();
        txtCari.setText("");
        cmbFilterJenis.setSelectedIndex(0);
        tampilkanMember("");
        tampilkanPemasukan();
        bersihkanForm();
        tampilkanStruk(noStruk, member, member.getJenisMember(), "Pendaftaran", bayar, waktu);
    }

    /**
     * Dialog konfirmasi pembayaran.
     * @return hasil pembayaran, atau null jika dibatalkan.
     */
    private HasilBayar konfirmasiPembayaran(Member m) {
        return konfirmasiPembayaran(m, m.getBiayaPaket(), "Total Tagihan:");
    }

    private HasilBayar konfirmasiPembayaran(Member m, int tagihan, String labelTagihan) {
        final int biaya = tagihan;

        JComboBox<String> cmbMetode = new JComboBox<>(new String[]{"Tunai", "Transfer Bank", "QRIS"});
        JTextField txtBayar = new JTextField(String.valueOf(biaya), 10);

        cmbMetode.addActionListener(e -> {
            boolean tunai = "Tunai".equals(cmbMetode.getSelectedItem());
            txtBayar.setEnabled(tunai);
            if (!tunai) txtBayar.setText(String.valueOf(biaya));
        });

        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.add(new JLabel("Nama:"));           p.add(new JLabel(m.getNama()));
        p.add(new JLabel("Nomor HP:"));       p.add(new JLabel(m.getNomorHp()));
        p.add(new JLabel("Jenis Member:"));   p.add(new JLabel(m.getJenisMember()));
        p.add(new JLabel(labelTagihan));      p.add(new JLabel(rupiah(biaya)));
        p.add(new JLabel("Metode Bayar:"));   p.add(cmbMetode);
        p.add(new JLabel("Jumlah Dibayar (Rp):")); p.add(txtBayar);

        Object[] opsi = {"Konfirmasi Pembayaran", "Batal"};

        while (true) {
            int pilihan = JOptionPane.showOptionDialog(this, p, "Konfirmasi Pembayaran",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, opsi, opsi[0]);
            if (pilihan != 0) return null;

            int bayar;
            try {
                bayar = Integer.parseInt(txtBayar.getText().replaceAll("[^0-9]", ""));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Jumlah pembayaran tidak valid!");
                continue;
            }

            if (bayar < biaya) {
                JOptionPane.showMessageDialog(this,
                        "Pembayaran kurang!\nKekurangan: " + rupiah(biaya - bayar));
                continue;
            }

            return new HasilBayar((String) cmbMetode.getSelectedItem(), biaya, bayar);
        }
    }

    // memakai filter jenis member 
    private void tampilkanMember(String kataKunci) {
        modelMember.setRowCount(0);
        String jenis = (String) cmbFilterJenis.getSelectedItem();
        boolean semua = jenis == null || "Semua".equals(jenis);

        String sql = "SELECT * FROM member WHERE (LOWER(id_member) LIKE ? "
                   + "OR LOWER(nama) LIKE ? OR LOWER(nomor_hp) LIKE ?) "
                   + (semua ? "" : "AND jenis_member = ? ")
                   + "ORDER BY id_member";
        String kata = "%" + kataKunci.trim().toLowerCase(Locale.ROOT) + "%";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, kata);
            ps.setString(2, kata);
            ps.setString(3, kata);
            if (!semua) ps.setString(4, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelMember.addRow(new Object[]{
                        rs.getString("id_member"),
                        rs.getString("nama"),
                        rs.getString("nomor_hp"),
                        rs.getString("jenis_member"),
                        rupiah(rs.getInt("biaya_paket")),
                        ""
                    });
                }
            }
        } catch (SQLException ex) {
            errorDb(ex);
        }
    }

    private void sinkronisasiMember() {
        muatMemberReservasi();
    }

    private void muatMemberReservasi() {
        Object lama = cmbMemberReservasi.getSelectedItem();
        cmbMemberReservasi.removeAllItems();

        try (Connection con = Koneksi.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT id_member, nama FROM member WHERE jenis_member = 'VIP' ORDER BY id_member")) {
            while (rs.next()) {
                cmbMemberReservasi.addItem(rs.getString(1) + " - " + rs.getString(2));
            }
        } catch (SQLException ex) {
            errorDb(ex);
        }
        if (lama != null) cmbMemberReservasi.setSelectedItem(lama);
    }

    // ---------- tombol Edit / Hapus pada tiap baris member ----------
    private void pasangAksiMember() {
        final int kolomAksi = 5;
        javax.swing.table.TableColumn kolom = tabelMember.getColumnModel().getColumn(kolomAksi);
        kolom.setMinWidth(210);
        kolom.setPreferredWidth(210);
        kolom.setMaxWidth(240);
        kolom.setCellRenderer((t, nilai, dipilih, fokus, baris, kol) -> {
            JPanel p = new JPanel(new GridLayout(1, 3, 4, 0));
            p.setBackground(dipilih ? t.getSelectionBackground() : t.getBackground());
            p.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
            JButton btnA = new JButton("Absen");
            JButton btnE = new JButton("Edit");
            JButton btnH = new JButton("Hapus");
            styleTombol(btnA, WARNA_UTAMA);
            styleTombol(btnE, WARNA_INFO);
            styleTombol(btnH, WARNA_BAHAYA);
            btnA.setMargin(new Insets(0, 2, 0, 2));
            btnE.setMargin(new Insets(0, 2, 0, 2));
            btnH.setMargin(new Insets(0, 2, 0, 2));
            p.add(btnA);
            p.add(btnE);
            p.add(btnH);
            return p;
        });

        tabelMember.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int baris = tabelMember.rowAtPoint(e.getPoint());
                int kol = tabelMember.columnAtPoint(e.getPoint());
                if (baris < 0 || kol != kolomAksi) return;

                Rectangle r = tabelMember.getCellRect(baris, kol, false);
                double posisi = (e.getX() - r.x) / (double) r.width;
                String id = modelMember.getValueAt(baris, 0).toString();
                String nama = modelMember.getValueAt(baris, 1).toString();
                String hp = modelMember.getValueAt(baris, 2).toString();
                String jenis = modelMember.getValueAt(baris, 3).toString();

                tabelMember.setRowSelectionInterval(baris, baris);
                if (posisi < 1.0 / 3) absenMember(id, nama);
                else if (posisi < 2.0 / 3) editMember(id, nama, hp, jenis);
                else hapusMember(id, nama);
            }
        });
    }

    // Mencatat kehadiran member pada tanggal & jam saat ini.
    private void absenMember(String id, String nama) {
        LocalDateTime sekarang = LocalDateTime.now().withSecond(0).withNano(0);
        LocalDate tanggal = sekarang.toLocalDate();
        LocalTime jam = sekarang.toLocalTime();

        try (Connection con = Koneksi.getConnection()) {
            boolean sudahHadir = false;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) FROM presensi WHERE id_member = ? AND tanggal = ?")) {
                ps.setString(1, id);
                ps.setDate(2, java.sql.Date.valueOf(tanggal));
                try (ResultSet rs = ps.executeQuery()) {
                    sudahHadir = rs.next() && rs.getInt(1) > 0;
                }
            }

            String pesan = "Catat kehadiran " + id + " - " + nama
                         + "\npada " + tanggal + " jam " + jam + "?";
            if (sudahHadir) pesan += "\n\nCatatan: member ini sudah tercatat hadir hari ini.";
            int ok = JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi Absensi",
                    JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) return;

            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO presensi (id_member, tanggal, jam) VALUES (?,?,?)")) {
                ps.setString(1, id);
                ps.setDate(2, java.sql.Date.valueOf(tanggal));
                ps.setTime(3, java.sql.Time.valueOf(jam));
                ps.executeUpdate();
            }
            tampilkanPresensi();
            JOptionPane.showMessageDialog(this, "Kehadiran " + nama + " berhasil dicatat!");
        } catch (SQLException ex) {
            errorDb(ex);
        }
    }

    private void hapusMember(String id, String nama) {
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus member " + id + " - " + nama + "?\n"
                + "Reservasi dan presensi member ini juga akan terhapus.",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);

        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "DELETE FROM member WHERE id_member = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();   // reservasi & presensi ikut terhapus (ON DELETE CASCADE)

            sinkronisasiMember();
            tampilkanMember(txtCari.getText());
            tampilkanReservasi();
            tampilkanPresensi();
        } catch (SQLException ex) {
            errorDb(ex);
        }
    }

    // Edit data member, termasuk ganti / upgrade paket (upgrade wajib bayar selisih). 
    private void editMember(String id, String namaLama, String hpLama, String jenisLama) {
        JTextField txtNamaEdit = new JTextField(namaLama, 18);
        JTextField txtHpEdit = new JTextField(hpLama, 18);
        JComboBox<String> cmbJenisEdit = new JComboBox<>(new String[]{"Regular", "VIP"});
        cmbJenisEdit.setSelectedItem(jenisLama);
        JLabel lblBiaya = new JLabel();

        int biayaLama = buatMember(id, namaLama, hpLama, jenisLama).getBiayaPaket();
        Runnable perbarui = () -> {
            String jenis = (String) cmbJenisEdit.getSelectedItem();
            int selisih = buatMember(id, namaLama, hpLama, jenis).getBiayaPaket() - biayaLama;
            if (jenis.equals(jenisLama)) {
                lblBiaya.setText("Tidak ada perubahan paket");
            } else if (selisih > 0) {
                lblBiaya.setText("Upgrade: bayar selisih " + rupiah(selisih));
            } else {
                lblBiaya.setText("Downgrade: gratis, tanpa refund");
            }
        };
        cmbJenisEdit.addActionListener(e -> perbarui.run());
        perbarui.run();

        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.add(new JLabel("ID Member:"));       p.add(new JLabel(id));
        p.add(new JLabel("Nama Lengkap:"));    p.add(txtNamaEdit);
        p.add(new JLabel("Nomor HP:"));        p.add(txtHpEdit);
        p.add(new JLabel("Paket Saat Ini:"));  p.add(new JLabel(jenisLama + " (" + rupiah(biayaLama) + ")"));
        p.add(new JLabel("Jenis Paket:"));     p.add(cmbJenisEdit);
        p.add(new JLabel("Biaya Perubahan:")); p.add(lblBiaya);

        Object[] opsi = {"Simpan", "Batal"};
        String nama;
        String hp;
        String jenisBaru;
        while (true) {
            int pilihan = JOptionPane.showOptionDialog(this, p, "Edit Member " + id,
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, opsi, opsi[0]);
            if (pilihan != 0) return;

            nama = txtNamaEdit.getText().trim();
            hp = txtHpEdit.getText().trim();
            if (nama.isEmpty() || hp.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama dan nomor HP wajib diisi!");
                continue;
            }
            jenisBaru = (String) cmbJenisEdit.getSelectedItem();
            break;
        }

        if (nama.equals(namaLama) && hp.equals(hpLama) && jenisBaru.equals(jenisLama)) {
            JOptionPane.showMessageDialog(this, "Tidak ada perubahan data.");
            return;
        }

        Member baru = buatMember(id, nama, hp, jenisBaru);
        int selisih = baru.getBiayaPaket() - biayaLama;

        HasilBayar bayar = null;
        if (selisih > 0) {
            // upgrade: bayar selisih biaya
            bayar = konfirmasiPembayaran(baru, selisih, "Selisih Upgrade:");
            if (bayar == null) {
                JOptionPane.showMessageDialog(this, "Perubahan dibatalkan.");
                return;
            }
        } else if (selisih < 0) {
            // downgrade: konfirmasi saja
            int ok = JOptionPane.showConfirmDialog(this,
                    "Turunkan paket " + nama + " dari " + jenisLama + " ke " + jenisBaru
                    + "?\nTidak ada pengembalian dana.\nReservasi trainer member ini akan dibatalkan.",
                    "Konfirmasi Downgrade", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) return;
        }

        LocalDateTime waktu = LocalDateTime.now();
        String noStruk = null;

        try (Connection con = Koneksi.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE member SET nama = ?, nomor_hp = ?, jenis_member = ?, biaya_paket = ? "
                        + "WHERE id_member = ?")) {
                    ps.setString(1, nama);
                    ps.setString(2, hp);
                    ps.setString(3, baru.getJenisMember());
                    ps.setInt(4, baru.getBiayaPaket());
                    ps.setString(5, id);
                    ps.executeUpdate();
                }

                // hanya VIP yang boleh punya reservasi trainer
                if (!"VIP".equals(baru.getJenisMember())) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "DELETE FROM reservasi WHERE id_member = ?")) {
                        ps.setString(1, id);
                        ps.executeUpdate();
                    }
                }

                if (bayar != null) {
                    noStruk = catatPembayaran(con, id, nama, baru.getJenisMember(),
                            "Upgrade Paket", bayar, waktu);
                }
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            errorDb(ex);
            return;
        }

        sinkronisasiMember();
        tampilkanMember(txtCari.getText());
        tampilkanReservasi();
        tampilkanPresensi();
        tampilkanPemasukan();

        if (bayar != null) {
            tampilkanStruk(noStruk, baru, jenisLama + " -> " + jenisBaru, "Upgrade Paket", bayar, waktu);
        } else {
            JOptionPane.showMessageDialog(this, "Data member " + id + " berhasil diperbarui!");
        }
    }

    private void bersihkanForm() {
        txtNama.setText("");
        txtHp.setText("");
        cmbJenis.setSelectedIndex(0);
        txtNama.requestFocusInWindow();
    }

    // ================= RESERVASI TRAINER =================

    private JPanel buatPanelReservasi() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBorder(judulBorder("Form Reservasi Personal Trainer"));

        form.add(new JLabel("Pilih Member (khusus VIP):"));
        form.add(cmbMemberReservasi);

        form.add(new JLabel("Pilih Trainer:"));
        form.add(cmbTrainer);

        form.add(new JLabel("Ketersediaan Trainer:"));
        form.add(lblInfoTrainer);

        inisialisasiPilihanReservasi();

        JPanel panelTanggal = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelTanggal.add(cmbTglRsv);
        panelTanggal.add(cmbBlnRsv);
        panelTanggal.add(cmbThnRsv);

        form.add(new JLabel("Tanggal:"));
        form.add(panelTanggal);

        form.add(new JLabel("Jam:"));
        form.add(cmbJamRsv);

        JButton btnBooking = new JButton("Booking Trainer");
        JButton btnHapus = new JButton("Batalkan Reservasi");
        styleTombol(btnBooking, WARNA_UTAMA);
        styleTombol(btnHapus, WARNA_BAHAYA);

        form.add(btnBooking);
        form.add(btnHapus);

        styleTabel(tabelReservasi, -1);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelReservasi), BorderLayout.CENTER);

        btnBooking.addActionListener(e -> tambahReservasi());
        // jam yang tampil menyesuaikan trainer & tanggal yang dipilih
        cmbTrainer.addActionListener(e -> sinkronisasiJam());
        cmbTglRsv.addActionListener(e -> { if (!pembaruanTanggal) sinkronisasiJam(); });
        btnHapus.addActionListener(e -> hapusReservasi());

        return panel;
    }

    private void inisialisasiPilihanReservasi() {
        LocalDate hariIni = LocalDate.now();

        for (int t = hariIni.getYear(); t <= hariIni.getYear() + 2; t++) cmbThnRsv.addItem(t);

        // jam sesi: 06:00 - 21:00, tiap 1 jam
        for (int j = 6; j <= 21; j++) cmbJamRsv.addItem(String.format("%02d:00", j));
        cmbJamRsv.setSelectedItem("10:00");

        cmbBlnRsv.setSelectedIndex(hariIni.getMonthValue() - 1);
        cmbThnRsv.setSelectedItem(hariIni.getYear());
        perbaruiHariReservasi();
        cmbTglRsv.setSelectedItem(hariIni.getDayOfMonth());

        // jumlah hari menyesuaikan bulan & tahun yang dipilih
        cmbBlnRsv.addActionListener(e -> perbaruiHariReservasi());
        cmbThnRsv.addActionListener(e -> perbaruiHariReservasi());
    }

    private void perbaruiHariReservasi() {
        Integer tahun = (Integer) cmbThnRsv.getSelectedItem();
        int bulan = cmbBlnRsv.getSelectedIndex() + 1;
        if (tahun == null || bulan < 1) return;

        Integer dipilih = (Integer) cmbTglRsv.getSelectedItem();
        int jumlahHari = java.time.YearMonth.of(tahun, bulan).lengthOfMonth();

        pembaruanTanggal = true;
        try {
            cmbTglRsv.removeAllItems();
            for (int d = 1; d <= jumlahHari; d++) cmbTglRsv.addItem(d);
            if (dipilih != null) cmbTglRsv.setSelectedItem(Math.min(dipilih, jumlahHari));
        } finally {
            pembaruanTanggal = false;
        }
        sinkronisasiJam();
    }

    private void tambahReservasi() {
        if (cmbMemberReservasi.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                    "Belum ada member VIP!\nReservasi trainer hanya untuk member VIP.");
            return;
        }
        if (cmbTrainer.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Pilih trainer terlebih dahulu!");
            return;
        }
        if (cmbJamRsv.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                    "Semua jam trainer pada tanggal ini sudah terisi!\nPilih tanggal atau trainer lain.");
            return;
        }

        LocalDate tanggal;
        LocalTime jam;
        try {
            tanggal = LocalDate.of((Integer) cmbThnRsv.getSelectedItem(),
                                   cmbBlnRsv.getSelectedIndex() + 1,
                                   (Integer) cmbTglRsv.getSelectedItem());
            jam = LocalTime.parse((String) cmbJamRsv.getSelectedItem());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Tanggal atau jam tidak valid!");
            return;
        }

        String idMember = cmbMemberReservasi.getSelectedItem().toString().split(" - ")[0];
        PersonalTrainer trainer = (PersonalTrainer) cmbTrainer.getSelectedItem();

        try (Connection con = Koneksi.getConnection()) {
            // 1. hanya member VIP
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT jenis_member FROM member WHERE id_member = ?")) {
                ps.setString(1, idMember);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !"VIP".equals(rs.getString(1))) {
                        JOptionPane.showMessageDialog(this, "Reservasi trainer hanya untuk member VIP!");
                        muatMemberReservasi();
                        return;
                    }
                }
            }

            // satu trainer hanya melayani satu member pada tiap jam
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id_member FROM reservasi WHERE id_trainer = ? AND tanggal = ? AND jam = ? LIMIT 1")) {
                ps.setString(1, trainer.getIdTrainer());
                ps.setDate(2, java.sql.Date.valueOf(tanggal));
                ps.setTime(3, java.sql.Time.valueOf(jam));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this,
                                "Trainer " + trainer.getNama() + " pada " + tanggal + " jam " + jam
                                + " sudah dibooking member " + rs.getString(1) + "!");
                        sinkronisasiJam();
                        return;
                    }
                }
            }

            // satu member tidak bisa punya dua sesi pada jam yang sama
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id_trainer FROM reservasi WHERE id_member = ? AND tanggal = ? AND jam = ? LIMIT 1")) {
                ps.setString(1, idMember);
                ps.setDate(2, java.sql.Date.valueOf(tanggal));
                ps.setTime(3, java.sql.Time.valueOf(jam));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this,
                                "Member " + idMember + " sudah punya sesi dengan trainer lain pada jam tersebut!");
                        return;
                    }
                }
            }

            String idRsv = idBerikutnya(con, "reservasi", "id_reservasi", "RSV");

            String sql = "INSERT INTO reservasi VALUES (?,?,?,?,?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, idRsv);
                ps.setString(2, idMember);
                ps.setString(3, trainer.getIdTrainer());
                ps.setDate(4, java.sql.Date.valueOf(tanggal));
                ps.setTime(5, java.sql.Time.valueOf(jam));
                ps.executeUpdate();
            }
            tampilkanReservasi();
            JOptionPane.showMessageDialog(this, "Reservasi berhasil dibuat!");
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {   // duplicate key -> UNIQUE jadwal
                JOptionPane.showMessageDialog(this, "Jadwal trainer sudah dibooking!");
                sinkronisasiJam();
            } else {
                errorDb(ex);
            }
        }
    }

    private void tampilkanReservasi() {
        modelReservasi.setRowCount(0);
        String sql = "SELECT r.id_reservasi, r.id_member, m.nama AS nama_member, "
                   + "t.nama AS nama_trainer, r.tanggal, r.jam "
                   + "FROM reservasi r "
                   + "JOIN member m ON r.id_member = m.id_member "
                   + "JOIN trainer t ON r.id_trainer = t.id_trainer "
                   + "ORDER BY r.id_reservasi";

        try (Connection con = Koneksi.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                modelReservasi.addRow(new Object[]{
                    rs.getString("id_reservasi"),
                    rs.getString("id_member"),
                    rs.getString("nama_member"),
                    rs.getString("nama_trainer"),
                    rs.getDate("tanggal").toString(),
                    rs.getTime("jam").toLocalTime().toString()
                });
            }
        } catch (SQLException ex) {
            errorDb(ex);
        }
        sinkronisasiJam();
    }

    private void hapusReservasi() {
        int baris = tabelReservasi.getSelectedRow();

        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih reservasi yang ingin dibatalkan!");
            return;
        }

        String id = modelReservasi.getValueAt(baris, 0).toString();

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "DELETE FROM reservasi WHERE id_reservasi = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
            tampilkanReservasi();
            JOptionPane.showMessageDialog(this, "Reservasi berhasil dibatalkan!");
        } catch (SQLException ex) {
            errorDb(ex);
        }
    }

    // Menampilkan hanya jam yang masih kosong untuk trainer & tanggal yang dipilih.

    private void sinkronisasiJam() {
        PersonalTrainer trainer = (PersonalTrainer) cmbTrainer.getSelectedItem();
        Integer thn = (Integer) cmbThnRsv.getSelectedItem();
        Integer tgl = (Integer) cmbTglRsv.getSelectedItem();
        int bln = cmbBlnRsv.getSelectedIndex() + 1;
        if (trainer == null || thn == null || tgl == null || bln < 1) return;

        LocalDate tanggal;
        try {
            tanggal = LocalDate.of(thn, bln, tgl);
        } catch (Exception ex) {
            return;
        }

        TreeSet<String> terisi = new TreeSet<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT jam FROM reservasi WHERE id_trainer = ? AND tanggal = ?")) {
            ps.setString(1, trainer.getIdTrainer());
            ps.setDate(2, java.sql.Date.valueOf(tanggal));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) terisi.add(rs.getTime(1).toLocalTime().toString());
            }
        } catch (SQLException ex) {
            errorDb(ex);
            return;
        }

        Object lama = cmbJamRsv.getSelectedItem();
        cmbJamRsv.removeAllItems();
        for (int j = 6; j <= 21; j++) {
            String jam = String.format("%02d:00", j);
            if (!terisi.contains(jam)) cmbJamRsv.addItem(jam);
        }
        cmbJamRsv.setSelectedItem(lama != null ? lama : "10:00");

        if (terisi.isEmpty()) {
            lblInfoTrainer.setText("Semua jam tersedia");
        } else if (cmbJamRsv.getItemCount() == 0) {
            lblInfoTrainer.setText("Semua jam sudah terisi");
        } else {
            lblInfoTrainer.setText("Jam terisi: " + String.join(", ", terisi));
        }
    }

    // ================= PRESENSI =================

    private JPanel buatPanelPresensi() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton btnCari = new JButton("Cari");
        JButton btnHapusPresensi = new JButton("Hapus Presensi");
        styleTombol(btnCari, WARNA_INFO);
        styleTombol(btnHapusPresensi, WARNA_BAHAYA);

        // kata kunci (nama / ID), tombol Cari, lalu filter jenis member di sebelahnya
        JPanel pencarian = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pencarian.setBorder(judulBorder("Pencarian Riwayat Kehadiran"));
        pencarian.add(new JLabel("Nama / ID:"));
        pencarian.add(txtCariPresensi);
        pencarian.add(btnCari);
        pencarian.add(new JLabel("Jenis Member:"));
        pencarian.add(cmbFilterJenisPresensi);
        pencarian.add(btnHapusPresensi);

        styleTabel(tabelPresensi, -1);

        panel.add(pencarian, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelPresensi), BorderLayout.CENTER);

        btnCari.addActionListener(e -> tampilkanPresensi());
        txtCariPresensi.addActionListener(e -> tampilkanPresensi());
        cmbFilterJenisPresensi.addActionListener(e -> tampilkanPresensi());
        btnHapusPresensi.addActionListener(e -> hapusPresensi());

        return panel;
    }

    private void tampilkanPresensi() {
        modelPresensi.setRowCount(0);
        String jenis = (String) cmbFilterJenisPresensi.getSelectedItem();
        boolean semua = jenis == null || "Semua".equals(jenis);

        String sql = "SELECT p.id_presensi, p.id_member, m.nama, m.jenis_member, p.tanggal, p.jam "
                   + "FROM presensi p JOIN member m ON p.id_member = m.id_member "
                   + "WHERE (LOWER(p.id_member) LIKE ? OR LOWER(m.nama) LIKE ?) "
                   + (semua ? "" : "AND m.jenis_member = ? ")
                   + "ORDER BY p.id_presensi";
        String kata = "%" + txtCariPresensi.getText().trim().toLowerCase(Locale.ROOT) + "%";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, kata);
            ps.setString(2, kata);
            if (!semua) ps.setString(3, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelPresensi.addRow(new Object[]{
                        rs.getString("id_presensi"),
                        rs.getString("id_member"),
                        rs.getString("nama"),
                        rs.getString("jenis_member"),
                        rs.getDate("tanggal").toString(),
                        rs.getTime("jam").toLocalTime().toString()
                    });
                }
            }
        } catch (SQLException ex) {
            errorDb(ex);
        }
    }

    private void hapusPresensi() {
        int baris = tabelPresensi.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data presensi yang ingin dihapus!");
            return;
        }

        String idPresensi = modelPresensi.getValueAt(baris, 0).toString();
        String idMember = modelPresensi.getValueAt(baris, 1).toString();
        String nama = modelPresensi.getValueAt(baris, 2).toString();
        String tanggal = modelPresensi.getValueAt(baris, 4).toString();
        String jam = modelPresensi.getValueAt(baris, 5).toString();

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus presensi " + idMember + " - " + nama + "\npada " + tanggal + " jam " + jam + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "DELETE FROM presensi WHERE id_presensi = ?")) {
            ps.setString(1, idPresensi);
            ps.executeUpdate();
            tampilkanPresensi();
            JOptionPane.showMessageDialog(this, "Presensi berhasil dihapus!");
        } catch (SQLException ex) {
            errorDb(ex);
        }
    }

    // ================= LAPORAN PEMASUKAN =================
    private JPanel buatPanelPemasukan() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // pilihan periode
        LocalDate hariIni = LocalDate.now();
        cmbTahunLap.addItem("Semua Tahun");
        for (int t = hariIni.getYear() - 3; t <= hariIni.getYear(); t++) cmbTahunLap.addItem(String.valueOf(t));
        cmbBulanLap.setSelectedIndex(hariIni.getMonthValue());
        cmbTahunLap.setSelectedItem(String.valueOf(hariIni.getYear()));

        JButton btnTampil = new JButton("Tampilkan");
        styleTombol(btnTampil, WARNA_INFO);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.setBorder(judulBorder("Periode Laporan"));
        filter.add(new JLabel("Bulan:"));
        filter.add(cmbBulanLap);
        filter.add(new JLabel("Tahun:"));
        filter.add(cmbTahunLap);
        filter.add(btnTampil);

        // kartu ringkasan
        JPanel kartuPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        kartuPanel.add(buatKartu("Total Pemasukan", lblTotalPemasukan, WARNA_UTAMA));
        kartuPanel.add(buatKartu("Jumlah Transaksi", lblJmlTransaksi, WARNA_INFO));
        kartuPanel.add(buatKartu("Dari Pendaftaran Member", lblDariPendaftaran, WARNA_INFO));
        kartuPanel.add(buatKartu("Dari Upgrade Paket", lblDariUpgrade, WARNA_INFO));
        kartuPanel.add(buatKartu("Paket Regular", lblDariRegular, WARNA_INFO));
        kartuPanel.add(buatKartu("Paket VIP", lblDariVip, WARNA_INFO));

        JPanel atas = new JPanel(new BorderLayout(0, 10));
        atas.add(filter, BorderLayout.NORTH);
        atas.add(kartuPanel, BorderLayout.CENTER);

        styleTabel(tabelPemasukan, -1);

        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelPemasukan), BorderLayout.CENTER);

        btnTampil.addActionListener(e -> tampilkanPemasukan());
        cmbBulanLap.addActionListener(e -> tampilkanPemasukan());
        cmbTahunLap.addActionListener(e -> tampilkanPemasukan());

        return panel;
    }

    private JPanel buatKartu(String judul, JLabel nilai, Color warna) {
        JPanel kartu = new JPanel(new GridLayout(2, 1));
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCFD8DC)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setForeground(Color.GRAY);
        nilai.setFont(nilai.getFont().deriveFont(Font.BOLD, 16f));
        nilai.setForeground(warna);

        kartu.add(lblJudul);
        kartu.add(nilai);
        return kartu;
    }

    private void tampilkanPemasukan() {
        modelPemasukan.setRowCount(0);
        Arrays.fill(ringkasanLap, 0);

        int bulan = cmbBulanLap.getSelectedIndex();        // 0 = semua bulan
        int tahun = cmbTahunLap.getSelectedIndex() <= 0 ? 0
                  : Integer.parseInt((String) cmbTahunLap.getSelectedItem());

        String sql = "SELECT id_pembayaran, tanggal, id_member, nama_member, jenis_member, "
                   + "jenis_transaksi, metode, jumlah FROM pembayaran "
                   + "WHERE (? = 0 OR MONTH(tanggal) = ?) AND (? = 0 OR YEAR(tanggal) = ?) "
                   + "ORDER BY tanggal, jam, id_pembayaran";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bulan);
            ps.setInt(2, bulan);
            ps.setInt(3, tahun);
            ps.setInt(4, tahun);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int jumlah = rs.getInt("jumlah");
                    String paket = rs.getString("jenis_member");
                    String transaksi = rs.getString("jenis_transaksi");

                    String[] baris = {
                        rs.getString("id_pembayaran"),
                        rs.getDate("tanggal").toString(),
                        rs.getString("id_member"),
                        rs.getString("nama_member"),
                        paket,
                        transaksi,
                        rs.getString("metode"),
                        rupiah(jumlah)
                    };
                    modelPemasukan.addRow(baris);

                    ringkasanLap[0] += jumlah;
                    ringkasanLap[1]++;
                    if ("Pendaftaran".equals(transaksi)) ringkasanLap[2] += jumlah;
                    else ringkasanLap[3] += jumlah;
                    if ("VIP".equals(paket)) ringkasanLap[5] += jumlah;
                    else ringkasanLap[4] += jumlah;
                }
            }
        } catch (SQLException ex) {
            errorDb(ex);
        }

        lblTotalPemasukan.setText(rupiah(ringkasanLap[0]));
        lblJmlTransaksi.setText(ringkasanLap[1] + " transaksi");
        lblDariPendaftaran.setText(rupiah(ringkasanLap[2]));
        lblDariUpgrade.setText(rupiah(ringkasanLap[3]));
        lblDariRegular.setText(rupiah(ringkasanLap[4]));
        lblDariVip.setText(rupiah(ringkasanLap[5]));
    }

    // ================= MAIN =================

    public static void main(String[] args) {
        try {
            // Metal agar warna tombol & tab tampil di semua OS
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }
        UIManager.put("Panel.background", WARNA_LATAR);

        SwingUtilities.invokeLater(() -> {
            new GymFitMain().setVisible(true);
        });
    }
}