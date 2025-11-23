import javax.swing.*;
import java.awt.*;

public class MancalaPanel extends JPanel {
    private MancalaModel model;

    // Konstanta Ukuran agar presisi
    private final int PIT_W = 80, PIT_H = 80;
    private final int STORE_W = 100, STORE_H = 220;
    private final int GAP = 20;
    private final int START_X = 150; // Jarak dari kiri

    // Koordinat Y untuk baris atas dan bawah
    private final int Y_TOP = 80;
    private final int Y_BOTTOM = 200;

    public MancalaPanel(MancalaModel model) {
        this.model = model;
        setPreferredSize(new Dimension(1000, 400));
        setBackground(new Color(210, 180, 140)); // Warna Background Kayu Muda
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // --- GAMBAR STATUS TEKS ---
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        if (model.isGameFinished()) {
            g2.setColor(Color.RED);
            g2.drawString("GAME OVER: " + model.getWinner(), 350, 40);
        } else {
            String turnObj = model.isP1Turn() ? "Giliran: PEMAIN 1 (Bawah)" : "Giliran: PEMAIN 2 (Atas)";
            g2.drawString(turnObj, 350, 40);
        }

        // --- GAMBAR LUMBUNG (STORE) ---
        // Lumbung P2 (Kiri)
        drawPit(g2, 20, 70, STORE_W, STORE_H, model.getSeeds(13), "P2");
        // Lumbung P1 (Kanan)
        drawPit(g2, 880, 70, STORE_W, STORE_H, model.getSeeds(6), "P1");

        // --- GAMBAR LUBANG KECIL ---
        for (int i = 0; i < 6; i++) {
            int x = START_X + (i * (PIT_W + GAP));

            // BARIS ATAS (P2) - Index 12 turun ke 7 (kiri ke kanan visualnya terbalik)
            int idxTop = 12 - i;
            drawPit(g2, x, Y_TOP, PIT_W, PIT_H, model.getSeeds(idxTop), "");

            // BARIS BAWAH (P1) - Index 0 naik ke 5
            int idxBot = i;
            drawPit(g2, x, Y_BOTTOM, PIT_W, PIT_H, model.getSeeds(idxBot), "");
        }
    }

    // Method pembantu menggambar lubang + angka
    // GANTI method drawPit yang lama dengan yang ini
    private void drawPit(Graphics2D g2, int x, int y, int w, int h, int seeds, String label) {
        // 1. Gambar Lubang (Wadah)
        g2.setColor(new Color(101, 67, 33)); // Warna Coklat Gelap
        g2.fillOval(x, y, w, h);

        // Garis pinggir agar lebih tegas
        g2.setColor(new Color(222, 184, 135)); // Coklat muda (Burlywood)
        g2.setStroke(new BasicStroke(3));
        g2.drawOval(x, y, w, h);

        // 2. Gambar Biji-biji di dalamnya
        // Trik: Gunakan Random dengan 'seed' tetap agar posisi biji tidak berdansa/berubah saat repaint
        java.util.Random rand = new java.util.Random(x * y);

        g2.setColor(Color.WHITE); // Warna Biji (bisa diganti warna-warni jika mau)

        int seedSize = 12; // Ukuran biji
        int boundX = w - seedSize - 10;
        int boundY = h - seedSize - 10;

        for (int k = 0; k < seeds; k++) {
            // Posisi acak tapi tetap di dalam lingkaran lubang
            int rX = 5 + rand.nextInt(boundX);
            int rY = 5 + rand.nextInt(boundY);

            // Gambar biji
            g2.fillOval(x + rX, y + rY, seedSize, seedSize);
            g2.setColor(Color.LIGHT_GRAY); // Sedikit bayangan
            g2.drawOval(x + rX, y + rY, seedSize, seedSize);
            g2.setColor(Color.WHITE); // Reset warna
        }

        // 3. Tampilkan Angka Jumlah (Opsional, agar tetap mudah dihitung)
        g2.setColor(Color.YELLOW);
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        g2.drawString(String.valueOf(seeds), x + (w/2) - 5, y - 5);

        // Label Pemain (P1/P2)
        if (!label.isEmpty()) {
            g2.setColor(Color.BLACK);
            g2.drawString(label, x + (w/2)-10, y + h + 20);
        }
    }

    /**
     * Method PENTING: Mengubah koordinat Mouse (X,Y) menjadi Index Array (0-13)
     * INILAH YANG HILANG SEBELUMNYA
     */
    public int getPitIndexFromCoordinates(int x, int y) {
        // Cek Baris Bawah (P1: 0-5)
        if (y >= Y_BOTTOM && y <= Y_BOTTOM + PIT_H) {
            for (int i = 0; i < 6; i++) {
                int pitX = START_X + (i * (PIT_W + GAP));
                if (x >= pitX && x <= pitX + PIT_W) {
                    return i; // Index 0-5
                }
            }
        }
        // Cek Baris Atas (P2: 7-12)
        else if (y >= Y_TOP && y <= Y_TOP + PIT_H) {
            for (int i = 0; i < 6; i++) {
                int pitX = START_X + (i * (PIT_W + GAP));
                if (x >= pitX && x <= pitX + PIT_W) {
                    return 12 - i; // Index 12-7
                }
            }
        }
        return -1; // Tidak kena lubang manapun
    }
}