package gui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;

/**
 * Pembuat QR Code (mode byte UTF-8, koreksi kesalahan level M, versi 1-10) tanpa library luar.
 * Alur: data -> bit stream -> blok Reed-Solomon -> interleave -> tempatkan di matriks -> pilih mask terbaik.
 */
public class QrCode {
    private static final int[] ECC_PER_BLOK = {-1, 10, 16, 26, 18, 24, 16, 18, 22, 22, 26};   // level M
    private static final int[] JUMLAH_BLOK  = {-1, 1, 1, 1, 2, 2, 4, 4, 4, 5, 5};            // level M

    private final int versi, ukuran;
    private final boolean[][] modul;
    private final boolean[][] fungsi;

    public static QrCode dari(String teks) {
        byte[] data = teks.getBytes(StandardCharsets.UTF_8);
        for (int v = 1; v <= 10; v++) {
            int kapasitas = jumlahDataCodeword(v);
            int bitHeader = 4 + (v < 10 ? 8 : 16);
            if (bitHeader + data.length * 8 <= kapasitas * 8) return new QrCode(v, data);
        }
        throw new IllegalArgumentException("Teks terlalu panjang untuk QR (maks. ~213 byte).");
    }

    public int getUkuran() { return ukuran; }
    public boolean gelap(int x, int y) { return x >= 0 && y >= 0 && x < ukuran && y < ukuran && modul[y][x]; }

    /** Menggambar QR menjadi gambar persegi (skala px per modul + zona tenang di sekeliling). */
    public BufferedImage gambar(int skala, int batas) {
        int s = (ukuran + batas * 2) * skala;
        BufferedImage im = new BufferedImage(s, s, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = im.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, s, s);
        g.setColor(Color.BLACK);
        for (int y = 0; y < ukuran; y++)
            for (int x = 0; x < ukuran; x++)
                if (modul[y][x]) g.fillRect((x + batas) * skala, (y + batas) * skala, skala, skala);
        g.dispose();
        return im;
    }

    // ===================== konstruksi =====================
    private QrCode(int versi, byte[] data) {
        this.versi = versi;
        this.ukuran = versi * 4 + 17;
        this.modul = new boolean[ukuran][ukuran];
        this.fungsi = new boolean[ukuran][ukuran];

        byte[] semua = tambahEcc(bitData(data));
        gambarPola();
        gambarCodeword(semua);

        int mask = 0, terbaik = Integer.MAX_VALUE;
        for (int m = 0; m < 8; m++) {
            terapkanMask(m);
            gambarFormat(m);
            int p = penalti();
            if (p < terbaik) { terbaik = p; mask = m; }
            terapkanMask(m);                 // XOR lagi = membatalkan
        }
        terapkanMask(mask);
        gambarFormat(mask);
    }

    private static int jumlahModulData(int v) {
        int r = (16 * v + 128) * v + 64;
        if (v >= 2) {
            int a = v / 7 + 2;
            r -= (25 * a - 10) * a - 55;
            if (v >= 7) r -= 36;
        }
        return r;
    }

    private static int jumlahDataCodeword(int v) {
        return jumlahModulData(v) / 8 - ECC_PER_BLOK[v] * JUMLAH_BLOK[v];
    }

    private byte[] bitData(byte[] data) {
        StringBuilder bits = new StringBuilder();
        tambahBit(bits, 4, 4);                                     // mode byte
        tambahBit(bits, data.length, versi < 10 ? 8 : 16);         // jumlah karakter
        for (byte b : data) tambahBit(bits, b & 0xFF, 8);
        int kap = jumlahDataCodeword(versi) * 8;
        tambahBit(bits, 0, Math.min(4, kap - bits.length()));      // terminator
        while (bits.length() % 8 != 0) bits.append('0');
        for (int pad = 0xEC; bits.length() < kap; pad ^= 0xEC ^ 0x11) tambahBit(bits, pad, 8);
        byte[] out = new byte[bits.length() / 8];
        for (int i = 0; i < bits.length(); i++)
            if (bits.charAt(i) == '1') out[i >> 3] |= 1 << (7 - (i & 7));
        return out;
    }

    private static void tambahBit(StringBuilder sb, int nilai, int jumlah) {
        for (int i = jumlah - 1; i >= 0; i--) sb.append(((nilai >>> i) & 1) == 1 ? '1' : '0');
    }

    // ---------- Reed-Solomon ----------
    private static int kaliGf(int x, int y) {
        int z = 0;
        for (int i = 7; i >= 0; i--) {
            z = (z << 1) ^ ((z >>> 7) * 0x11D);
            z ^= ((y >>> i) & 1) * x;
        }
        return z;
    }

    private static byte[] pembagi(int derajat) {
        byte[] hasil = new byte[derajat];
        hasil[derajat - 1] = 1;
        int akar = 1;
        for (int i = 0; i < derajat; i++) {
            for (int j = 0; j < derajat; j++) {
                hasil[j] = (byte) kaliGf(hasil[j] & 0xFF, akar);
                if (j + 1 < derajat) hasil[j] ^= hasil[j + 1];
            }
            akar = kaliGf(akar, 0x02);
        }
        return hasil;
    }

    private static byte[] sisaBagi(byte[] data, byte[] pembagi) {
        byte[] hasil = new byte[pembagi.length];
        for (byte b : data) {
            int faktor = (b ^ hasil[0]) & 0xFF;
            System.arraycopy(hasil, 1, hasil, 0, hasil.length - 1);
            hasil[hasil.length - 1] = 0;
            for (int i = 0; i < hasil.length; i++) hasil[i] ^= kaliGf(pembagi[i] & 0xFF, faktor);
        }
        return hasil;
    }

    private byte[] tambahEcc(byte[] data) {
        int blok = JUMLAH_BLOK[versi], eccLen = ECC_PER_BLOK[versi];
        int mentah = jumlahModulData(versi) / 8;
        int blokPendek = blok - mentah % blok, panjangPendek = mentah / blok;
        byte[][] blokData = new byte[blok][];
        byte[] div = pembagi(eccLen);
        for (int i = 0, k = 0; i < blok; i++) {
            int len = panjangPendek - eccLen + (i < blokPendek ? 0 : 1);
            byte[] dat = java.util.Arrays.copyOfRange(data, k, k + len);
            k += len;
            byte[] ecc = sisaBagi(dat, div);
            byte[] b = new byte[panjangPendek + 1];
            System.arraycopy(dat, 0, b, 0, dat.length);
            System.arraycopy(ecc, 0, b, b.length - eccLen, eccLen);
            blokData[i] = b;
        }
        byte[] hasil = new byte[mentah];
        for (int i = 0, k = 0; i < blokData[0].length; i++)
            for (int j = 0; j < blok; j++)
                if (i != panjangPendek - eccLen || j >= blokPendek) hasil[k++] = blokData[j][i];
        return hasil;
    }

    // ---------- pola fungsi ----------
    private void set(int x, int y, boolean gelap) { modul[y][x] = gelap; fungsi[y][x] = true; }

    private void gambarPola() {
        for (int i = 0; i < ukuran; i++) { set(6, i, i % 2 == 0); set(i, 6, i % 2 == 0); }
        finder(3, 3); finder(ukuran - 4, 3); finder(3, ukuran - 4);
        int[] pos = posisiAlignment();
        int n = pos.length;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                if (!((i == 0 && j == 0) || (i == 0 && j == n - 1) || (i == n - 1 && j == 0)))
                    alignment(pos[i], pos[j]);
        gambarFormat(0);
        gambarVersi();
    }

    private void finder(int x, int y) {
        for (int dy = -4; dy <= 4; dy++)
            for (int dx = -4; dx <= 4; dx++) {
                int d = Math.max(Math.abs(dx), Math.abs(dy)), xx = x + dx, yy = y + dy;
                if (xx >= 0 && xx < ukuran && yy >= 0 && yy < ukuran) set(xx, yy, d != 2 && d != 4);
            }
    }

    private void alignment(int x, int y) {
        for (int dy = -2; dy <= 2; dy++)
            for (int dx = -2; dx <= 2; dx++) set(x + dx, y + dy, Math.max(Math.abs(dx), Math.abs(dy)) != 1);
    }

    private int[] posisiAlignment() {
        if (versi == 1) return new int[0];
        int n = versi / 7 + 2;
        int langkah = (versi * 4 + n * 2 + 1) / (n * 2 - 2) * 2;
        int[] r = new int[n];
        r[0] = 6;
        for (int i = n - 1, p = ukuran - 7; i >= 1; i--, p -= langkah) r[i] = p;
        return r;
    }

    private static boolean bit(int x, int i) { return ((x >>> i) & 1) != 0; }

    private void gambarFormat(int mask) {
        int data = (0 << 3) | mask;                  // level M = 0
        int rem = data;
        for (int i = 0; i < 10; i++) rem = (rem << 1) ^ ((rem >>> 9) * 0x537);
        int bits = ((data << 10) | rem) ^ 0x5412;
        for (int i = 0; i <= 5; i++) set(8, i, bit(bits, i));
        set(8, 7, bit(bits, 6));
        set(8, 8, bit(bits, 7));
        set(7, 8, bit(bits, 8));
        for (int i = 9; i < 15; i++) set(14 - i, 8, bit(bits, i));
        for (int i = 0; i < 8; i++) set(ukuran - 1 - i, 8, bit(bits, i));
        for (int i = 8; i < 15; i++) set(8, ukuran - 15 + i, bit(bits, i));
        set(8, ukuran - 8, true);
    }

    private void gambarVersi() {
        if (versi < 7) return;
        int rem = versi;
        for (int i = 0; i < 12; i++) rem = (rem << 1) ^ ((rem >>> 11) * 0x1F25);
        int bits = (versi << 12) | rem;
        for (int i = 0; i < 18; i++) {
            boolean b = bit(bits, i);
            int a = ukuran - 11 + i % 3, c = i / 3;
            set(a, c, b);
            set(c, a, b);
        }
    }

    private void gambarCodeword(byte[] data) {
        int i = 0;
        for (int kanan = ukuran - 1; kanan >= 1; kanan -= 2) {
            if (kanan == 6) kanan = 5;
            for (int v = 0; v < ukuran; v++)
                for (int j = 0; j < 2; j++) {
                    int x = kanan - j;
                    boolean naik = ((kanan + 1) & 2) == 0;
                    int y = naik ? ukuran - 1 - v : v;
                    if (!fungsi[y][x] && i < data.length * 8) {
                        modul[y][x] = bit(data[i >>> 3], 7 - (i & 7));
                        i++;
                    }
                }
        }
    }

    private void terapkanMask(int m) {
        for (int y = 0; y < ukuran; y++)
            for (int x = 0; x < ukuran; x++) {
                boolean balik;
                switch (m) {
                    case 0: balik = (x + y) % 2 == 0; break;
                    case 1: balik = y % 2 == 0; break;
                    case 2: balik = x % 3 == 0; break;
                    case 3: balik = (x + y) % 3 == 0; break;
                    case 4: balik = (x / 3 + y / 2) % 2 == 0; break;
                    case 5: balik = x * y % 2 + x * y % 3 == 0; break;
                    case 6: balik = (x * y % 2 + x * y % 3) % 2 == 0; break;
                    default: balik = ((x + y) % 2 + x * y % 3) % 2 == 0;
                }
                if (balik && !fungsi[y][x]) modul[y][x] = !modul[y][x];
            }
    }

    // ---------- penalti pemilihan mask ----------
    private int penalti() {
        int hasil = 0, n = ukuran;
        for (int a = 0; a < n; a++) {
            int barisRun = 1, kolomRun = 1;
            for (int b = 1; b < n; b++) {
                barisRun = modul[a][b] == modul[a][b - 1] ? barisRun + 1 : 1;
                kolomRun = modul[b][a] == modul[b - 1][a] ? kolomRun + 1 : 1;
                if (barisRun == 5) hasil += 3; else if (barisRun > 5) hasil++;
                if (kolomRun == 5) hasil += 3; else if (kolomRun > 5) hasil++;
            }
        }
        for (int y = 0; y < n - 1; y++)
            for (int x = 0; x < n - 1; x++) {
                boolean c = modul[y][x];
                if (c == modul[y][x + 1] && c == modul[y + 1][x] && c == modul[y + 1][x + 1]) hasil += 3;
            }
        int[] pola = {1, 0, 1, 1, 1, 0, 1};
        for (int a = 0; a < n; a++)
            for (int b = 0; b + 7 <= n; b++) {
                boolean h = true, v = true;
                for (int k = 0; k < 7; k++) {
                    if (modul[a][b + k] != (pola[k] == 1)) h = false;
                    if (modul[b + k][a] != (pola[k] == 1)) v = false;
                }
                if (h && (kosong(a, b - 4, a, b - 1) || kosong(a, b + 7, a, b + 10))) hasil += 40;
                if (v && (kosong(b - 4, a, b - 1, a) || kosong(b + 7, a, b + 10, a))) hasil += 40;
            }
        int gelap = 0;
        for (boolean[] baris : modul) for (boolean m : baris) if (m) gelap++;
        int total = n * n;
        int k = (Math.abs(gelap * 20 - total * 10) + total - 1) / total - 1;
        return hasil + k * 10;
    }

    /** true jika kotak (y1..y2, x1..x2 dalam urutan baris,kolom) terang / di luar matriks. */
    private boolean kosong(int y1, int x1, int y2, int x2) {
        for (int y = y1; y <= y2; y++)
            for (int x = x1; x <= x2; x++)
                if (x >= 0 && y >= 0 && x < ukuran && y < ukuran && modul[y][x]) return false;
        return true;
    }
}
