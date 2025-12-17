import java.util.*;

public class SlidingPuzzleGraph {

    // ================= NODE =================
    static class Node {
        int[][] board;
        String key;
        Node parent;
        String move;

        Node(int[][] board, Node parent, String move) {
            this.board = board;
            this.parent = parent;
            this.move = move;
            this.key = toKey(board);
        }
    }

    // ================= KONSTANTA =================
    static final String GOAL = "012345678";

    // ================= UTIL =================
    static String toKey(int[][] b) {
        StringBuilder sb = new StringBuilder();
        for (int[] row : b)
            for (int v : row)
                sb.append(v);
        return sb.toString();
    }

    static int[][] copy(int[][] b) {
        int[][] n = new int[3][3];
        for (int i = 0; i < 3; i++)
            n[i] = b[i].clone();
        return n;
    }

    // ================= INVERSION =================
    static int hitungInversion(int[][] board) {
        int[] arr = new int[9];
        int idx = 0;

        for (int[] row : board)
            for (int v : row)
                arr[idx++] = v;

        int inv = 0;
        for (int i = 0; i < 9; i++)
            for (int j = i + 1; j < 9; j++)
                if (arr[i] != 0 && arr[j] != 0 && arr[i] > arr[j])
                    inv++;

        return inv;
    }

    static boolean isGenap(int[][] board) {
        return hitungInversion(board) % 2 == 0;
    }

    // ================= PERBAIKI JIKA GANJIL =================
    static int[][] perbaikiJikaGanjil(int[][] board) {
        if (isGenap(board)) return board;

        int[][] b = copy(board);

        outer:
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (b[i][j] != 0) {
                    for (int x = i; x < 3; x++) {
                        for (int y = 0; y < 3; y++) {
                            if (b[x][y] != 0 && (i != x || j != y)) {
                                int tmp = b[i][j];
                                b[i][j] = b[x][y];
                                b[x][y] = tmp;
                                break outer;
                            }
                        }
                    }
                }
            }
        }
        return b;
    }

    // ================= NEIGHBORS =================
    static List<Node> getNeighbors(Node cur) {
        List<Node> list = new ArrayList<>();

        int zx = 0, zy = 0;
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (cur.board[i][j] == 0) {
                    zx = i;
                    zy = j;
                }

        int[][] dir = {{1,0},{-1,0},{0,1},{0,-1}};
        String[] move = {"Geser atas", "Geser bawah", "Geser kiri", "Geser kanan"};

        for (int i = 0; i < 4; i++) {
            int nx = zx + dir[i][0];
            int ny = zy + dir[i][1];

            if (nx >= 0 && nx < 3 && ny >= 0 && ny < 3) {
                int[][] nb = copy(cur.board);
                nb[zx][zy] = nb[nx][ny];
                nb[nx][ny] = 0;
                list.add(new Node(nb, cur, move[i]));
            }
        }
        return list;
    }

    // ================= BFS =================
    static Node solveWithBFS(int[][] start) {
        Queue<Node> q = new LinkedList<>();
        HashSet<String> visited = new HashSet<>();

        Node root = new Node(start, null, "Mulai");
        q.add(root);
        visited.add(root.key);

        while (!q.isEmpty()) {
            Node cur = q.poll();
            if (cur.key.equals(GOAL))
                return cur;

            for (Node n : getNeighbors(cur)) {
                if (!visited.contains(n.key)) {
                    visited.add(n.key);
                    q.add(n);
                }
            }
        }
        return null;
    }

    static List<Node> getPath(Node goal) {
        List<Node> path = new ArrayList<>();
        while (goal != null) {
            path.add(goal);
            goal = goal.parent;
        }
        Collections.reverse(path);
        return path;
    }

    // ================= OUTPUT =================
    static void printBoard(int[][] b) {
        for (int[] r : b) {
            for (int v : r)
                System.out.print((v == 0 ? "*" : v) + " ");
            System.out.println();
        }
        System.out.println();
    }

    // ================= MAIN =================
    public static void main(String[] args) {

        // ===== INPUT USER (BEBAS) =====
        int[][] start = {
                {0, 8, 7},
                {4, 5, 6},
                {3, 1, 2}
        };

        System.out.println("=== PUZZLE DARI USER ===");
        printBoard(start);

        System.out.println("Inversion awal = " + hitungInversion(start));

        if (!isGenap(start)) {
            System.out.println("Status: GANJIL → diperbaiki otomatis\n");
            start = perbaikiJikaGanjil(start);
        } else {
            System.out.println("Status: GENAP → langsung diselesaikan\n");
        }

        System.out.println("=== PUZZLE SETELAH VALIDASI ===");
        printBoard(start);
        System.out.println("Inversion baru = " + hitungInversion(start));
        System.out.println();

        Node goal = solveWithBFS(start);
        List<Node> path = getPath(goal);

        System.out.println("Total langkah: " + (path.size() - 1));
        System.out.println("=== LANGKAH SOLUSI ===\n");

        int step = 0;
        for (Node n : path) {
            System.out.println("Step " + step++);
            System.out.println("Aksi: " + n.move);
            printBoard(n.board);
        }
    }
}