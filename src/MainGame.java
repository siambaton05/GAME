import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MainGame {
    public static void main(String[] args) {
        // Membuat Frame Utama
        JFrame frame = new JFrame("Tugas Akhir: Game Mancala (Java)");

        // Inisialisasi Model (Logika) dan View (Tampilan)
        MancalaModel model = new MancalaModel();
        MancalaPanel view = new MancalaPanel(model);

        // --- CONTROLLER: MENGHUBUNGKAN KLIK MOUSE KE LOGIKA ---
        view.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // 1. Cek lubang mana yang diklik berdasarkan koordinat mouse
                int index = view.getPitIndexFromCoordinates(e.getX(), e.getY());

                // 2. Jika klik valid (bukan di tempat kosong), jalankan logika
                if (index != -1) {
                    System.out.println("Diklik Lubang Index: " + index); // Debug di console
                    model.move(index);
                }
            }
        });

        // Mendaftarkan view agar repaint otomatis saat data model berubah
        model.addListener(() -> view.repaint());

        // Setup Frame
        frame.add(view);
        frame.pack(); // Menyesuaikan ukuran frame dengan panel
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null); // Muncul di tengah layar
        frame.setResizable(false);
        frame.setVisible(true);
    }
}