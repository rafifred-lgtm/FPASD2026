import java.io.*;
import java.util.List;
import java.util.Scanner;

public class SmartLibLogistics {
    static CatalogBST catalog = new CatalogBST();
    static BranchNetwork network;
    static final String FILE_BUKU = "database_buku.txt";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        seedInitialData();
        if (new File(FILE_BUKU).exists()) {
            loadBooks();   // pakai data dari file txt
        } else {
            saveBooks();   // pertama kali: buat file dari data awal
        }

        int choice;
        do {
            printHeader();
            System.out.println("1. [TREE]    Lihat Seluruh Katalog Buku (Inorder Traversal)");
            System.out.println("2. [TREE]    Tambah / Update Stok Buku Baru (BST Insert)");
            System.out.println("3. [TREE]    Cari Detail & Sebaran Stok Buku (BST Search + Min/Max)");
            System.out.println("4. [SORTING] Laporan Prioritas Restock & Buku Terpopuler");
            System.out.println("5. [GRAPH]   Simulasi & Eksekusi Pengiriman Antar-Cabang (Pilih BFS / Dijkstra)");
            System.out.println("0. Keluar");
            System.out.println("===================================================================================");
            System.out.print("Pilih menu (0-5): ");
            choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    displayCatalogTable(catalog.getSortedCatalog(), "KATALOG BUKU TERURUT BERDASARKAN ID (INORDER BST)");
                    break;

                case 2:
                    System.out.println("\n--- TAMBAH / UPDATE KATALOG BUKU ---");
                    System.out.print("Masukkan ID Katalog (angka) : ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Judul Buku                  : ");
                    String title = sc.nextLine();
                    System.out.print("Penulis                     : ");
                    String author = sc.nextLine();
                    System.out.print("Jumlah Stok Masuk           : ");
                    int stock = sc.nextInt();
                    System.out.print("Estimasi Permintaan (Demand): ");
                    int demand = sc.nextInt();
                    printBranchList();
                    System.out.print("Pilih ID Cabang Penyimpanan : ");
                    int branchId = sc.nextInt();

                    if (branchId < 0 || branchId >= network.size) {
                        System.out.println("\n[GAGAL] ID Cabang tidak valid!");
                    } else {
                        catalog.insert(new Book(id, title, author, stock, demand, branchId));
                        saveBooks();
                        System.out.println("\n[SUKSES] Data buku berhasil disimpan/diperbarui ke dalam BST!");
                    }
                    break;

                case 3:
                    System.out.println("\n--- PENCARIAN KATALOG CEPAT (BST SEARCH) ---");
                    Book minB = catalog.findMin();
                    Book maxB = catalog.findMax();
                    if (minB != null && maxB != null) {
                        System.out.println("Info Rentang ID -> Terkecil: [" + minB.catalogId + "] " + minB.title
                                + " | Terbesar: [" + maxB.catalogId + "] " + maxB.title);
                    }
                    System.out.print("Masukkan ID Katalog yang dicari: ");
                    int targetId = sc.nextInt();
                    Book found = catalog.search(targetId);
                    if (found != null) {
                        System.out.println("\n[DITEMUKAN] Detail Buku:");
                        System.out.println("  ID Katalog   : " + found.catalogId);
                        System.out.println("  Judul        : " + found.title + " (" + found.author + ")");
                        System.out.println("  Total Stok   : " + found.stock + " eks | Permintaan: " + found.demandCount);
                        System.out.println("  Sebaran Stok : " + found.getStockDistribution(network.branchNames));
                    } else {
                        System.out.println("\n[TIDAK DITEMUKAN] Buku dengan ID " + targetId + " tidak ada di katalog.");
                    }
                    break;

                case 4:
                    List<Book> copyForStock = catalog.getSortedCatalog();
                    BookSorter.sortByLowestStock(copyForStock);
                    displayCatalogTable(copyForStock, "PRIORITAS RESTOCK - STOK PALING SEDIKIT (SELECTION SORT ASC)");

                    List<Book> copyForDemand = catalog.getSortedCatalog();
                    BookSorter.sortByHighestDemand(copyForDemand);
                    displayCatalogTable(copyForDemand, "LAPORAN BUKU TERPOPULER - PERMINTAAN TERTINGGI (SELECTION SORT DESC)");
                    break;

                case 5:
                    System.out.println("\n--- SIMULASI & EKSEKUSI PENGIRIMAN ANTAR-CABANG ---");
                    System.out.print("Masukkan ID Katalog Buku yang dipesan: ");
                    int reqBookId = sc.nextInt();
                    Book reqBook = catalog.search(reqBookId);

                    if (reqBook == null) {
                        System.out.println("[GAGAL] ID Buku tidak ditemukan.");
                        break;
                    }

                    System.out.println("Buku '" + reqBook.title + "' (Total Stok: " + reqBook.stock + ")");
                    System.out.println("Sebaran Stok Saat Ini -> " + reqBook.getStockDistribution(network.branchNames));
                    printBranchList();

                    System.out.print("Masukkan ID Cabang Asal Pengirim  : ");
                    int fromBranch = sc.nextInt();
                    System.out.print("Masukkan ID Cabang Tujuan Pemesan : ");
                    int destBranch = sc.nextInt();
                    System.out.print("Jumlah Buku yang Dikirim          : ");
                    int qty = sc.nextInt();

                    if (fromBranch < 0 || fromBranch >= network.size || destBranch < 0 || destBranch >= network.size) {
                        System.out.println("[GAGAL] ID Cabang tidak valid.");
                        break;
                    }
                    if (fromBranch == destBranch) {
                        System.out.println("[INFO] Cabang asal dan tujuan sama, tidak perlu pengiriman.");
                        break;
                    }
                    if (reqBook.branchStocks[fromBranch] < qty || qty <= 0) {
                        System.out.println("[GAGAL] Stok di " + network.branchNames[fromBranch]
                                + " tidak mencukupi (Tersedia: " + reqBook.branchStocks[fromBranch] + " eks).");
                        break;
                    }

                    // Pilihan kondisi pengiriman (BFS vs Dijkstra)
                    System.out.println("\nPilih Kondisi / Prioritas Pengiriman:");
                    System.out.println("  [1] Kargo Besar / Minim Bongkar-Muat -> Gunakan BFS (Transit Paling Sedikit)");
                    System.out.println("  [2] Pengiriman Kilat / Mendesak       -> Gunakan Dijkstra (Waktu Tercepat)");
                    System.out.println("  [3] Bandingkan Keduanya               -> Tampilkan BFS & Dijkstra");
                    System.out.print("Pilih mode pengiriman (1-3): ");
                    int mode = sc.nextInt();

                    System.out.println("\nRute Pengiriman ("
                            + network.branchNames[fromBranch] + " -> " + network.branchNames[destBranch] + "):");

                    if (mode == 1) {
                        System.out.println("Alasan: Dipilih BFS untuk meminimalkan jumlah pemberhentian transit.");
                        network.findFewestStopsBFS(fromBranch, destBranch);
                    } else if (mode == 2) {
                        System.out.println("Alasan: Dipilih Dijkstra untuk mengejar waktu tempuh paling singkat.");
                        network.findFastestRouteDijkstra(fromBranch, destBranch);
                    } else if (mode == 3) {
                        network.findFewestStopsBFS(fromBranch, destBranch);
                        network.findFastestRouteDijkstra(fromBranch, destBranch);
                    } else {
                        System.out.println("[GAGAL] Mode pengiriman tidak valid. Pengiriman dibatalkan.");
                        break;
                    }

                    // Mutasi stok langsung pada node BST
                    reqBook.transferStock(fromBranch, destBranch, qty);
                    saveBooks();
                    System.out.println("\n[UPDATE STOK BERHASIL] " + qty + " eks buku dipindahkan!");
                    System.out.println("Sebaran Stok Terbaru -> " + reqBook.getStockDistribution(network.branchNames));
                    break;

                case 0:
                    System.out.println("Terima kasih telah menggunakan SmartLib Logistics!");
                    break;

                default:
                    System.out.println("Pilihan tidak valid.");
            }
        } while (choice != 0);

        sc.close();
    }

    static void seedInitialData() {
        String[] branches = {
            "Perpus Pusat (Sukolilo)",
            "Cabang Gubeng",           
            "Cabang Darmo",            
            "Cabang Rungkut",          
            "Cabang Wonokromo",        
            "Cabang Tunjungan"
        };
        network = new BranchNetwork(branches);

        // Topologi jaringan 6 cabang dengan Rungkut (3) sebagai hub tengah
       network.addRoute(0, 1, 10); // Sukolilo - Gubeng (10 mnt)
        network.addRoute(0, 2, 40); // Sukolilo - Darmo (40 mnt - jalur protokol macet)
        network.addRoute(1, 3, 12); // Gubeng - Rungkut (12 mnt)
        network.addRoute(1, 4, 22); // Gubeng - Wonokromo (22 mnt - alternatif atas)
        network.addRoute(2, 3, 18); // Darmo - Rungkut (18 mnt - penghubung hub tengah)
        network.addRoute(2, 5, 25); // Darmo - Tunjungan (25 mnt)
        network.addRoute(3, 4, 8);  // Rungkut - Wonokromo (8 mnt)
        network.addRoute(4, 5, 10); // Wonokromo - Tunjungan (10 mnt) -> Dijkstra 0 ke 5: 0-1-3-4-5 (4 transit, 40 mnt)
        network.addRoute(0, 3, 30); // Sukolilo - Rungkut (30 mnt)
        network.addRoute(3, 5, 24); // Rungkut - Tunjungan (24 mnt)

        // Data awal BST
        catalog.insert(new Book(500, "Clean Code", "Robert C. Martin", 4, 85, 0));
        catalog.insert(new Book(500, "Clean Code", "Robert C. Martin", 2, 20, 5)); 

        catalog.insert(new Book(250, "Introduction to Algorithms", "Thomas Cormen", 2, 95, 1));
        catalog.insert(new Book(750, "Design Patterns", "Erich Gamma", 8, 40, 3));
        catalog.insert(new Book(120, "Data Structures in Java", "Robert Lafore", 1, 110, 0)); // Stok kritis (1 eks)
        catalog.insert(new Book(380, "System Design Interview", "Alex Xu", 5, 78, 2));
        catalog.insert(new Book(380, "System Design Interview", "Alex Xu", 3, 25, 0)); // dipindah ke Pusat

        catalog.insert(new Book(620, "Operating System Concepts", "Silberschatz", 3, 55, 4));
        catalog.insert(new Book(105, "Algoritma & Pemrograman", "Rinaldi Munir", 6, 130, 0));
        catalog.insert(new Book(105, "Algoritma & Pemrograman", "Rinaldi Munir", 4, 45, 3)); // Tersebar di Sukolilo & Rungkut

        catalog.insert(new Book(890, "Artificial Intelligence", "Stuart Russell", 2, 88, 0)); // dipindah ke Pusat
        catalog.insert(new Book(410, "Database System Concepts", "Henry F. Korth", 7, 64, 1));
        catalog.insert(new Book(940, "Computer Networking", "James Kurose", 9, 50, 0)); // dipindah ke Pusat
        catalog.insert(new Book(310, "Pragmatic Programmer", "Andrew Hunt", 1, 92, 5)); // Stok kritis di Tunjungan
        catalog.insert(new Book(680, "Software Engineering", "Ian Sommerville", 5, 48, 4));
        catalog.insert(new Book(540, "Enterprise Architecture", "Marc Lankhorst", 4, 61, 3));
        catalog.insert(new Book(190, "Refactoring", "Martin Fowler", 3, 81, 2));
        catalog.insert(new Book(815, "Deep Learning", "Ian Goodfellow", 2, 102, 0)); // dipindah ke Pusat
    }

    // Format tiap baris: id|judul|penulis|stok|demand|idCabang|stok0,stok1,...,stok5
    static void saveBooks() {
        try (PrintWriter out = new PrintWriter(FILE_BUKU, "UTF-8")) {
            writeNode(out, catalog.root);
        } catch (IOException e) {
            System.out.println("[GAGAL] Tidak bisa menyimpan file: " + e.getMessage());
        }
    }

    // Preorder, supaya bentuk BST tetap sama saat file dibaca ulang
    static void writeNode(PrintWriter out, BookNode node) {
        if (node == null) {
            return;
        }
        Book b = node.book;
        StringBuilder cabang = new StringBuilder();
        for (int i = 0; i < b.branchStocks.length; i++) {
            if (i > 0) {
                cabang.append(",");
            }
            cabang.append(b.branchStocks[i]);
        }
        out.println(b.catalogId + "|" + b.title.replace('|', '/') + "|" + b.author.replace('|', '/') + "|"
                + b.stock + "|" + b.demandCount + "|" + b.branchId + "|" + cabang);
        writeNode(out, node.left);
        writeNode(out, node.right);
    }

    static void loadBooks() {
        CatalogBST loaded = new CatalogBST();
        try (Scanner file = new Scanner(new File(FILE_BUKU), "UTF-8")) {
            while (file.hasNextLine()) {
                String line = file.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] data = line.split("\\|");
                int idCabang = Integer.parseInt(data[5]);
                Book b = new Book(Integer.parseInt(data[0]), data[1], data[2], Integer.parseInt(data[3]),
                        Integer.parseInt(data[4]), idCabang < network.size ? idCabang : 0);
                String[] cabang = data[6].split(",");
                b.branchStocks = new int[network.size];
                for (int i = 0; i < cabang.length; i++) {
                    // stok dari cabang yang sudah dihapus masuk ke Pusat (0)
                    b.branchStocks[i < network.size ? i : 0] += Integer.parseInt(cabang[i]);
                }
                loaded.insert(b);
            }
            catalog = loaded;
        } catch (IOException | RuntimeException e) {
            System.out.println("[GAGAL] File " + FILE_BUKU + " tidak bisa dibaca: " + e.getMessage());
            System.exit(1); // berhenti, supaya file tidak tertimpa
        }
    }

    static void printHeader() {
        System.out.println("\n===================================================================================");
        System.out.println("          SMARTLIB LOGISTICS - SISTEM KATALOG & DISTRIBUSI BUKU CABANG             ");
        System.out.println("===================================================================================");
    }

    static void printBranchList() {
        System.out.println("Daftar Cabang:");
        for (int i = 0; i < network.size; i++) {
            System.out.println("  [" + i + "] " + network.branchNames[i]);
        }
    }

    static void displayCatalogTable(List<Book> books, String tableTitle) {
        System.out.println("\n--- " + tableTitle + " ---");
        System.out.println("+------+------------------------------+--------------------+-------+--------+--------------------------------+");
        System.out.printf("| %-4s | %-28s | %-18s | %-5s | %-6s | %-30s |\n",
                "ID", "Judul Buku", "Penulis", "Stok", "Demand", "Sebaran Stok Cabang");
        System.out.println("+------+------------------------------+--------------------+-------+--------+--------------------------------+");
        for (Book b : books) {
            System.out.printf("| %-4d | %-28s | %-18s | %-5d | %-6d | %-30s |\n",
                    b.catalogId,
                    truncate(b.title, 28),
                    truncate(b.author, 18),
                    b.stock,
                    b.demandCount,
                    truncate(b.getStockDistribution(network.branchNames), 30));
        }
        System.out.println("+------+------------------------------+--------------------+-------+--------+--------------------------------+");
    }

    static String truncate(String text, int maxLen) {
        if (text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen - 3) + "...";
    }
}