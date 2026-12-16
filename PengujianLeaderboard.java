import java.util.*;

public class PengujianLeaderboard {

    static class Pemain {
        String idPemain;
        String nama;
        int totalPoin;
        double waktuDetik;
        int urutanMasuk; 

        Pemain(String idPemain, String nama, int totalPoin, double waktuDetik, int urutanMasuk) {
            this.idPemain = idPemain;
            this.nama = nama;
            this.totalPoin = totalPoin;
            this.waktuDetik = waktuDetik;
            this.urutanMasuk = urutanMasuk;
        }
    }

    static class MetrikPengujian {
        long perbandingan = 0;
        long operasiTulis = 0; 

        void reset() {
            perbandingan = 0;
            operasiTulis = 0;
        }
    }

    static class HasilMetrik {
        String algoritma;
        double waktuUs;
        long perbandingan;
        long operasiTulis;
        long memoriBytes;
        boolean stabil;
        boolean terurutValid;
    }

    static int bandingkanPemain(Pemain a, Pemain b, MetrikPengujian metrik) {
        metrik.perbandingan++;
        if (a.totalPoin != b.totalPoin) {
            return a.totalPoin > b.totalPoin ? -1 : 1;
        }
        if (a.waktuDetik != b.waktuDetik) {
            return a.waktuDetik < b.waktuDetik ? -1 : 1;
        }
        return 0;
    }

    static List<Pemain> bangkitkanDataTurnamen(int jumlah, long seed) {
        Random rng = new Random(seed);
        List<Pemain> daftarPemain = new ArrayList<>();

        int[] pilihanSkor = new int[19];
        for (int k = 2; k <= 20; k++) {
            pilihanSkor[k - 2] = k * 50; 
        }

        for (int i = 0; i < jumlah; i++) {
            int poin = pilihanSkor[rng.nextInt(pilihanSkor.length)];
            double waktu = Math.round((120.0 + rng.nextDouble() * (300.0 - 120.0)) * 10.0) / 10.0;

            if (i > 0 && i % 8 == 0) {
                poin = daftarPemain.get(i - 1).totalPoin;
                waktu = daftarPemain.get(i - 1).waktuDetik;
            }

            daftarPemain.add(new Pemain(
                    String.format("PLY-%04d", i + 1),
                    String.format("Pemain_%03d", i + 1),
                    poin,
                    waktu,
                    i + 1
            ));
        }
        return daftarPemain;
    }
}

static boolean cekValiditasUrutan(List<Pemain> arr) {
        for (int idx = 0; idx < arr.size() - 1; idx++) {
            Pemain a = arr.get(idx);
            Pemain b = arr.get(idx + 1);
            if (a.totalPoin < b.totalPoin) {
                return false;
            }
            if (a.totalPoin == b.totalPoin && a.waktuDetik > b.waktuDetik) {
                return false;
            }
        }
        return true;
    }

    static boolean cekStabilitas(List<Pemain> arr) {
        for (int idx = 0; idx < arr.size() - 1; idx++) {
            Pemain a = arr.get(idx);
            Pemain b = arr.get(idx + 1);
            if (a.totalPoin == b.totalPoin && a.waktuDetik == b.waktuDetik) {
                if (a.urutanMasuk > b.urutanMasuk) {
                    return false;
                }
            }
        }
        return true;
    }

    static int[] analisisDuplikasi(List<Pemain> data) {
        Set<Integer> skorUnik = new HashSet<>();
        Set<String> pasanganUnik = new HashSet<>();
        for (Pemain p : data) {
            skorUnik.add(p.totalPoin);
            pasanganUnik.add(p.totalPoin + "|" + p.waktuDetik);
        }
        int pasanganIdentik = data.size() - pasanganUnik.size();
        return new int[]{skorUnik.size(), pasanganIdentik};
    }

static void quickSort3way(List<Pemain> arr, int low, int high, MetrikPengujian metrik, Random rng) {
        if (low >= high) {
            return;
        }

        int pivotIdx = low + rng.nextInt(high - low + 1);
        Collections.swap(arr, low, pivotIdx);
        metrik.operasiTulis += 2;

        Pemain pivot = arr.get(low);
        int lt = low;      
        int i = low + 1; 
        int gt = high;   

        while (i <= gt) {
            int hasil = bandingkanPemain(arr.get(i), pivot, metrik);
            if (hasil < 0) {
                Collections.swap(arr, lt, i);
                metrik.operasiTulis += 2;
                lt++;
                i++;
            } else if (hasil > 0) {
                Collections.swap(arr, i, gt);
                metrik.operasiTulis += 2;
                gt--;
            } else {
                i++;
            }
        }

        quickSort3way(arr, low, lt - 1, metrik, rng);
        quickSort3way(arr, gt + 1, high, metrik, rng);
    }

    static Object[] jalankanQuickSort3way(List<Pemain> data) {
        List<Pemain> salinan = new ArrayList<>(data);
        MetrikPengujian metrik = new MetrikPengujian();
        Random rng = new Random(101);

        Runtime runtime = Runtime.getRuntime();
        System.gc();
        long memoriAwal = runtime.totalMemory() - runtime.freeMemory();
        long waktuMulai = System.nanoTime();

        quickSort3way(salinan, 0, salinan.size() - 1, metrik, rng);

        long waktuSelesai = System.nanoTime();
        long memoriAkhir = runtime.totalMemory() - runtime.freeMemory();

        HasilMetrik hasilMetrik = new HasilMetrik();
        hasilMetrik.algoritma = "Quick Sort (3-Way)";
        hasilMetrik.waktuUs = (waktuSelesai - waktuMulai) / 1_000.0;
        hasilMetrik.perbandingan = metrik.perbandingan;
        hasilMetrik.operasiTulis = metrik.operasiTulis;
        hasilMetrik.memoriBytes = Math.max(0, memoriAkhir - memoriAwal);
        hasilMetrik.stabil = cekStabilitas(salinan);
        hasilMetrik.terurutValid = cekValiditasUrutan(salinan);

        return new Object[]{salinan, hasilMetrik};
    }