package GYMAPP;

import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

//Isi teks struk
class Struk {
    private static final int LEBAR = 36;

    static String rupiah(int nilai) {
        return String.format(Locale.forLanguageTag("id-ID"), "Rp %,d", nilai);
    }

    private static String garis(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }

    private static String tengah(String teks, int lebar) {
        return garis(' ', Math.max(0, (lebar - teks.length()) / 2)) + teks;
    }

    private static String pendek(String teks, int maks) {
        return teks.length() <= maks ? teks : teks.substring(0, maks - 2) + "..";
    }

    static ArrayList<String> buatTeks(String noStruk, Member m, String paketTeks, String transaksi, HasilBayar hb, LocalDateTime waktu) {
        final int L = LEBAR;
        ArrayList<String> t = new ArrayList<>();
        t.add(garis('=', L));
        t.add(tengah("GYMAPP", L));
        t.add(tengah("STRUK PEMBAYARAN", L));
        t.add(garis('=', L));
        t.add(String.format("%-11s: %s", "No. Struk", noStruk));
        t.add(String.format("%-11s: %s", "Tanggal", waktu.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))));
        t.add(garis('-', L));
        t.add(String.format("%-11s: %s", "ID Member", m.getId()));
        t.add(String.format("%-11s: %s", "Nama", pendek(m.getNama(), 22)));
        t.add(String.format("%-11s: %s", "No. HP", pendek(m.getNomorHp(), 22)));
        t.add(String.format("%-11s: %s", "Paket", paketTeks));
        t.add(String.format("%-11s: %s", "Transaksi", transaksi));
        t.add(garis('-', L));
        t.add(String.format("%-11s: %s", "Total", rupiah(hb.tagihan)));
        t.add(String.format("%-11s: %s", "Metode", hb.metode));
        t.add(String.format("%-11s: %s", "Dibayar", rupiah(hb.dibayar)));
        t.add(String.format("%-11s: %s", "Kembalian", rupiah(hb.kembalian())));
        t.add(garis('=', L));
        t.add(tengah("Terima kasih", L));
        t.add(tengah("Selamat berlatih!", L));
        return t;
    }
}

// Struk : gambar PNG 
class StrukPng {
    private static final int SKALA = 2;       
    private static final int MARGIN = 20;

    static BufferedImage buatGambar(ArrayList<String> baris) {
        Font font = new Font(Font.MONOSPACED, Font.PLAIN, 14 * SKALA);

        BufferedImage ukur = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        Graphics2D gu = ukur.createGraphics();
        gu.setFont(font);
        FontMetrics fm = gu.getFontMetrics();
        int tinggiBaris = fm.getHeight();
        int lebarTeks = 0;
        for (String b : baris) lebarTeks = Math.max(lebarTeks, fm.stringWidth(b));
        gu.dispose();

        int margin = MARGIN * SKALA;
        int lebar = lebarTeks + margin * 2;
        int tinggi = tinggiBaris * baris.size() + margin * 2;

        BufferedImage img = new BufferedImage(lebar, tinggi, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, lebar, tinggi);
        g.setColor(Color.BLACK);
        g.setFont(font);

        int y = margin + fm.getAscent();
        for (String b : baris) {
            g.drawString(b, margin, y);
            y += tinggiBaris;
        }
        g.dispose();
        return img;
    }

    static void simpan(Component parent, ArrayList<String> baris, String namaFile) {
        JFileChooser pemilih = new JFileChooser();
        pemilih.setDialogTitle("Simpan Struk sebagai PNG");
        pemilih.setFileFilter(new FileNameExtensionFilter("Gambar PNG (*.png)", "png"));
        pemilih.setSelectedFile(new File(namaFile + ".png"));

        if (pemilih.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        File file = pemilih.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".png")) {
            file = new File(file.getParentFile(), file.getName() + ".png");
        }

        if (file.exists()) {
            int ok = JOptionPane.showConfirmDialog(parent,
                    "File " + file.getName() + " sudah ada. Timpa?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) return;
        }

        try {
            ImageIO.write(buatGambar(baris), "png", file);
            JOptionPane.showMessageDialog(parent, "Struk tersimpan:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "Gagal menyimpan struk:\n" + ex.getMessage());
        }
    }
}