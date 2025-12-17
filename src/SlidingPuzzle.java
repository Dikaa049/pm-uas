import javax.swing.*;
import java.awt.*;
import java.util.*;

public class SlidingPuzzle extends JFrame {

    private final int SIZE = 3;
    private JButton[][] buttons = new JButton[SIZE][SIZE];
    private int emptyRow, emptyCol;

    // NEW → tempat menyimpan langkah
    private ArrayList<String> moveHistory = new ArrayList<>();
    private JTextArea historyArea; // untuk menampilkan langkah

    public SlidingPuzzle() {

        setTitle("Sliding Puzzle 3x3");
        setSize(400, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(SIZE, SIZE, 5, 5));

        ArrayList<String> numbers = new ArrayList<>();
        for (int i = 1; i <= 8; i++) numbers.add(String.valueOf(i));
        numbers.add("");
        Collections.shuffle(numbers);

        int index = 0;

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {

                String text = numbers.get(index++);
                JButton btn = new JButton(text);
                btn.setFont(new Font("Arial", Font.BOLD, 32));

                buttons[r][c] = btn;

                if (text.equals("")) {
                    emptyRow = r;
                    emptyCol = c;
                }

                final int row = r;
                final int col = c;

                btn.addActionListener(e -> moveTile(row, col));

                panel.add(btn);
            }
        }

        // NEW → Panel untuk menampilkan history
        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(historyArea);

        scroll.setPreferredSize(new Dimension(400, 120));

        mainPanel.add(panel, BorderLayout.CENTER);
        mainPanel.add(scroll, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void moveTile(int r, int c) {
        boolean validMove =
                (Math.abs(r - emptyRow) == 1 && c == emptyCol) ||
                        (Math.abs(c - emptyCol) == 1 && r == emptyRow);

        if (!validMove) return;

        // Simpan angka yg dipindah
        String movedNumber = buttons[r][c].getText();

        // Geser tile
        String temp = buttons[r][c].getText();
        buttons[r][c].setText("");
        buttons[emptyRow][emptyCol].setText(temp);

        // Update posisi kosong
        emptyRow = r;
        emptyCol = c;

        // NEW → Tambahkan ke history
        moveHistory.add("Geser angka " + movedNumber);
        updateHistoryArea();

        if (checkWin()) {
            JOptionPane.showMessageDialog(this,
                    "SELAMAT! Kamu berhasil!",
                    "Selesai", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // NEW → update tampilan riwayat langkah
    private void updateHistoryArea() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < moveHistory.size(); i++) {
            sb.append((i + 1) + ". " + moveHistory.get(i) + "\n");
        }
        historyArea.setText(sb.toString());
    }

    private boolean checkWin() {
        int counter = 1;

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {

                String expected = (counter == 9) ? "" : String.valueOf(counter);
                if (!buttons[r][c].getText().equals(expected)) return false;

                counter++;
            }
        }
        return true;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SlidingPuzzle().setVisible(true));
    }
}
