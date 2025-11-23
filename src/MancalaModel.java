import java.util.ArrayList;
import java.util.List;

public class MancalaModel {
    // Array 14 lubang:
    // 0-5: Pemain Bawah (P1)
    // 6: Lumbung Kanan (Skor P1)
    // 7-12: Pemain Atas (P2)
    // 13: Lumbung Kiri (Skor P2)
    private int[] board;
    private boolean isPlayer1Turn;
    private boolean gameOver;
    private List<Runnable> listeners; // Untuk memberi tahu tampilan update

    public MancalaModel() {
        board = new int[14];
        listeners = new ArrayList<>();
        resetGame();
    }

    public void resetGame() {
        for (int i = 0; i < 14; i++) {
            if (i == 6 || i == 13) board[i] = 0; // Lumbung 0
            else board[i] = 4; // Lubang kecil 4 biji
        }
        isPlayer1Turn = true;
        gameOver = false;
        notifyListeners();
    }

    // GANTI method move yang lama dengan yang ini
    public void move(int pitIndex) {
        if (gameOver) return;

        // Cek validasi giliran (Logic sama seperti sebelumnya)
        if (isPlayer1Turn && (pitIndex < 0 || pitIndex > 5)) return;
        if (!isPlayer1Turn && (pitIndex < 7 || pitIndex > 12)) return;
        if (board[pitIndex] == 0) return;

        // --- MULAI ANIMASI MENGGUNAKAN THREAD BARU ---
        new Thread(() -> {
            try {
                // 1. Ambil biji dari tangan
                int seeds = board[pitIndex];
                board[pitIndex] = 0;
                notifyListeners(); // Update layar (biji di tangan hilang)
                Thread.sleep(300); // Jeda sebentar

                int currentIndex = pitIndex;

                // 2. Loop menebar biji satu per satu
                while (seeds > 0) {
                    currentIndex = (currentIndex + 1) % 14;

                    // Lewati lumbung lawan
                    if (isPlayer1Turn && currentIndex == 13) continue;
                    if (!isPlayer1Turn && currentIndex == 6) continue;

                    board[currentIndex]++; // Taruh 1 biji
                    seeds--;

                    // UPDATE LAYAR & JEDA (ANIMASI)
                    notifyListeners();
                    // Mainkan suara 'tak' disini jika ada
                    Thread.sleep(300); // Kecepatan animasi (makin kecil makin cepat)
                }

                // 3. Logika Akhir (Aturan main) - Dijalankan setelah animasi selesai

                // Cek Jatuh di lumbung sendiri -> Main Lagi
                if ((isPlayer1Turn && currentIndex == 6) || (!isPlayer1Turn && currentIndex == 13)) {
                    checkGameOver();
                    notifyListeners();
                    return; // Keluar thread, tidak ganti giliran
                }

                // Cek Tembak (Capture)
                if (board[currentIndex] == 1 && isOwnSide(currentIndex)) {
                    int opposite = 12 - currentIndex;
                    if (board[opposite] > 0) {
                        Thread.sleep(300); // Jeda dramatis sebelum mengambil
                        int captured = board[opposite] + 1;
                        board[currentIndex] = 0;
                        board[opposite] = 0;
                        if (isPlayer1Turn) board[6] += captured;
                        else board[13] += captured;
                        notifyListeners();
                    }
                }

                // Ganti Giliran
                isPlayer1Turn = !isPlayer1Turn;
                checkGameOver();
                notifyListeners();

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start(); // Jalankan Thread
    }

    private boolean isOwnSide(int index) {
        return (isPlayer1Turn && index >= 0 && index <= 5) ||
                (!isPlayer1Turn && index >= 7 && index <= 12);
    }

    private void checkGameOver() {
        boolean p1Empty = true, p2Empty = true;
        for (int i = 0; i <= 5; i++) if (board[i] > 0) p1Empty = false;
        for (int i = 7; i <= 12; i++) if (board[i] > 0) p2Empty = false;

        if (p1Empty || p2Empty) {
            gameOver = true;
            // Masukkan sisa biji ke lumbung masing-masing
            for (int i = 0; i <= 5; i++) { board[6] += board[i]; board[i] = 0; }
            for (int i = 7; i <= 12; i++) { board[13] += board[i]; board[i] = 0; }
        }
    }

    // Helper untuk View
    public int getSeeds(int index) { return board[index]; }
    public boolean isP1Turn() { return isPlayer1Turn; }
    public boolean isGameFinished() { return gameOver; }
    public String getWinner() {
        if (board[6] > board[13]) return "Pemain 1 Menang!";
        if (board[13] > board[6]) return "Pemain 2 Menang!";
        return "Seri!";
    }

    // Observer Pattern sederhana
    public void addListener(Runnable listener) { listeners.add(listener); }
    private void notifyListeners() { for (Runnable l : listeners) l.run(); }
}