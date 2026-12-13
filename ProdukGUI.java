import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.regex.Pattern;

public class ProdukGUI extends JFrame {

    // ====== Database ======
    private static final String URL  = "jdbc:mysql://localhost:3306/toko_elektronik";
    private static final String USER = "root";
    private static final String PASS = "";

    // ====== Warna & font ======
    private static final Color BG        = new Color(241, 245, 249);
    private static final Color DARK      = new Color(30, 41, 59);
    private static final Color PRIMARY   = new Color(37, 99, 235);
    private static final Color SUCCESS   = new Color(22, 163, 74);
    private static final Color WARNING   = new Color(217, 119, 6);
    private static final Color DANGER    = new Color(220, 38, 38);
    private static final Color GRAY      = new Color(100, 116, 139);
    private static final Color BORDER_C  = new Color(203, 213, 225);
    private static final Color ROW_ALT   = new Color(248, 250, 252);
    private static final Color SELECTION = new Color(219, 234, 254);

    private static final Font FONT      = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    private final NumberFormat rupiah = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));

    // ====== Komponen ======
    private JTextField tfId, tfNama, tfKategori, tfSupplier, tfHarga, tfSearch;
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private JLabel lblStatus;

    public ProdukGUI() {
        super("Manajemen Produk - Toko Elektronik");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }

        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        setSize(920, 640);
        setMinimumSize(new Dimension(780, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        loadProduk();
        setVisible(true);
    }

    // ================= UI BUILDER =================

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(DARK);
        header.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel title = new JLabel("Manajemen Produk");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Toko Elektronik  |  Kelola data produk, kategori, supplier, dan harga");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(148, 163, 184));

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);
        return header;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(16, 20, 12, 20));
        body.add(buildFormCard(), BorderLayout.NORTH);
        body.add(buildTableCard(), BorderLayout.CENTER);
        return body;
    }

    private JPanel buildFormCard() {
        JPanel card = makeCard(new GridBagLayout());

        tfId       = styleField(new JTextField(12));
        tfNama     = styleField(new JTextField(20));
        tfKategori = styleField(new JTextField(10));
        tfSupplier = styleField(new JTextField(10));
        tfHarga    = styleField(new JTextField(12));

        addField(card, "ID Produk",   tfId,       0, 0);
        addField(card, "Nama Produk", tfNama,     1, 0);
        addField(card, "ID Kategori", tfKategori, 0, 1);
        addField(card, "ID Supplier", tfSupplier, 1, 1);
        addField(card, "Harga (Rp)",  tfHarga,    0, 2);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);

        RoundButton btnAdd     = new RoundButton("Tambah", PRIMARY);
        RoundButton btnUpdate  = new RoundButton("Update", WARNING);
        RoundButton btnDelete  = new RoundButton("Hapus", DANGER);
        RoundButton btnClear   = new RoundButton("Bersihkan", GRAY);
        RoundButton btnRefresh = new RoundButton("Refresh", SUCCESS);

        btnAdd.addActionListener(e -> addProduk());
        btnUpdate.addActionListener(e -> updateProduk());
        btnDelete.addActionListener(e -> deleteProduk());
        btnClear.addActionListener(e -> clearForm());
        btnRefresh.addActionListener(e -> loadProduk());

        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);
        buttons.add(btnRefresh);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 3; g.gridwidth = 4;
        g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(14, 4, 0, 4);
        card.add(buttons, g);
        return card;
    }

    private JPanel buildTableCard() {
        JPanel card = makeCard(new BorderLayout(0, 10));

        // Toolbar: judul + pencarian
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);
        JLabel lbl = new JLabel("Daftar Produk");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(DARK);

        JPanel searchBox = new JPanel(new BorderLayout(8, 0));
        searchBox.setOpaque(false);
        JLabel lblCari = new JLabel("Cari:");
        lblCari.setFont(FONT);
        lblCari.setForeground(GRAY);
        tfSearch = styleField(new JTextField(18));
        tfSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { applyFilter(); }
            public void removeUpdate(DocumentEvent e)  { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
        searchBox.add(lblCari, BorderLayout.WEST);
        searchBox.add(tfSearch, BorderLayout.CENTER);

        bar.add(lbl, BorderLayout.WEST);
        bar.add(searchBox, BorderLayout.EAST);

        // Tabel
        model = new DefaultTableModel(
            new String[]{"ID Produk", "Nama Produk", "ID Kategori", "ID Supplier", "Harga"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        styleTable();

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromTable();
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(BORDER_C));
        scroll.getViewport().setBackground(Color.WHITE);

        card.add(bar, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, BORDER_C), new EmptyBorder(6, 20, 6, 20)));
        lblStatus = new JLabel("Total produk: 0");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setForeground(GRAY);
        bar.add(lblStatus, BorderLayout.WEST);
        return bar;
    }

    // ================= STYLING =================

    private JPanel makeCard(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(
            new LineBorder(BORDER_C, 1, true), new EmptyBorder(14, 16, 14, 16)));
        return p;
    }

    private JTextField styleField(JTextField f) {
        f.setFont(FONT);
        f.setForeground(DARK);
        f.setBorder(new CompoundBorder(
            new LineBorder(BORDER_C, 1, true), new EmptyBorder(7, 10, 7, 10)));
        return f;
    }

    private void addField(JPanel p, String label, JTextField f, int col, int row) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = row;
        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.WEST;

        JLabel l = new JLabel(label);
        l.setFont(FONT_BOLD);
        l.setForeground(GRAY);
        g.gridx = col * 2;
        p.add(l, g);

        g.gridx = col * 2 + 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        p.add(f, g);
    }

    private void styleTable() {
        table.setFont(FONT);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(DARK);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Header tabel
        JTableHeader th = table.getTableHeader();
        th.setReorderingAllowed(false);
        th.setPreferredSize(new Dimension(0, 38));
        th.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                l.setOpaque(true);
                l.setBackground(DARK);
                l.setForeground(Color.WHITE);
                l.setFont(FONT_BOLD);
                l.setBorder(new EmptyBorder(0, 12, 0, 12));
                l.setHorizontalAlignment(c == 4 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return l;
            }
        });

        // Sel tabel: zebra + format rupiah
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (v instanceof BigDecimal) {
                    l.setText("Rp " + rupiah.format(v));
                }
                l.setBorder(new EmptyBorder(0, 12, 0, 12));
                l.setHorizontalAlignment(v instanceof BigDecimal ? SwingConstants.RIGHT : SwingConstants.LEFT);
                l.setForeground(DARK);
                l.setBackground(sel ? SELECTION : (r % 2 == 0 ? Color.WHITE : ROW_ALT));
                return l;
            }
        });

        TableColumnModel cm = table.getColumnModel();
        cm.getColumn(0).setPreferredWidth(90);
        cm.getColumn(1).setPreferredWidth(280);
        cm.getColumn(2).setPreferredWidth(100);
        cm.getColumn(3).setPreferredWidth(100);
        cm.getColumn(4).setPreferredWidth(140);
    }

    /** Tombol bulat dengan efek hover. */
    static class RoundButton extends JButton {
        private final Color base, hover;
        private boolean over;

        RoundButton(String text, Color base) {
            super(text);
            this.base = base;
            this.hover = base.darker();
            setForeground(Color.WHITE);
            setFont(FONT_BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setBorder(new EmptyBorder(9, 20, 9, 20));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { over = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { over = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(over ? hover : base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ================= LOGIKA FORM =================

    private void applyFilter() {
        String text = tfSearch.getText().trim();
        if (text.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
        }
    }

    private void fillFormFromTable() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) return;
        int r = table.convertRowIndexToModel(viewRow);

        tfId.setText(model.getValueAt(r, 0).toString());
        tfNama.setText(model.getValueAt(r, 1).toString());
        tfKategori.setText(model.getValueAt(r, 2).toString());
        tfSupplier.setText(model.getValueAt(r, 3).toString());
        tfHarga.setText(((BigDecimal) model.getValueAt(r, 4)).stripTrailingZeros().toPlainString());

        tfId.setEditable(false);          // ID tidak boleh diubah saat edit
        tfId.setBackground(BG);
    }

    private void clearForm() {
        tfId.setText("");
        tfNama.setText("");
        tfKategori.setText("");
        tfSupplier.setText("");
        tfHarga.setText("");
        tfId.setEditable(true);
        tfId.setBackground(Color.WHITE);
        table.clearSelection();
        tfId.requestFocus();
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ================= CRUD =================

    private void loadProduk() {
        model.setRowCount(0);
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM produk")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_produk"),
                    rs.getString("nama_produk"),
                    rs.getString("id_kategori"),
                    rs.getString("id_supplier"),
                    rs.getBigDecimal("harga")
                });
            }
            lblStatus.setText("Total produk: " + model.getRowCount());
        } catch (SQLException e) {
            lblStatus.setText("Gagal memuat data");
            error("Gagal memuat data:\n" + e.getMessage());
        }
    }

    private void addProduk() {
        String id = tfId.getText().trim();
        String nama = tfNama.getText().trim();
        String kategori = tfKategori.getText().trim();
        String supplier = tfSupplier.getText().trim();
        String hargaText = tfHarga.getText().trim();

        if (id.isEmpty() || nama.isEmpty() || kategori.isEmpty()
                || supplier.isEmpty() || hargaText.isEmpty()) {
            error("Semua field harus diisi.");
            return;
        }

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO produk (id_produk, nama_produk, id_kategori, id_supplier, harga) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, id);
            ps.setString(2, nama);
            ps.setString(3, kategori);
            ps.setString(4, supplier);
            ps.setBigDecimal(5, new BigDecimal(hargaText));
            ps.executeUpdate();
            info("Produk berhasil ditambahkan.");
            clearForm();
            loadProduk();
        } catch (NumberFormatException e) {
            error("Harga harus berupa angka.");
        } catch (SQLException e) {
            error("Gagal menambah data:\n" + e.getMessage());
        }
    }

    private void updateProduk() {
        if (table.getSelectedRow() == -1) {
            error("Pilih produk di tabel yang ingin diupdate.");
            return;
        }
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE produk SET nama_produk = ?, id_kategori = ?, id_supplier = ?, harga = ? WHERE id_produk = ?")) {
            ps.setString(1, tfNama.getText().trim());
            ps.setString(2, tfKategori.getText().trim());
            ps.setString(3, tfSupplier.getText().trim());
            ps.setBigDecimal(4, new BigDecimal(tfHarga.getText().trim()));
            ps.setString(5, tfId.getText().trim());
            ps.executeUpdate();
            info("Produk berhasil diupdate.");
            clearForm();
            loadProduk();
        } catch (NumberFormatException e) {
            error("Harga harus berupa angka.");
        } catch (SQLException e) {
            error("Gagal mengupdate data:\n" + e.getMessage());
        }
    }

    private void deleteProduk() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            error("Pilih produk di tabel yang ingin dihapus.");
            return;
        }
        int r = table.convertRowIndexToModel(viewRow);
        String id = model.getValueAt(r, 0).toString();
        String nama = model.getValueAt(r, 1).toString();

        int ok = JOptionPane.showConfirmDialog(this,
            "Hapus produk \"" + nama + "\" (" + id + ")?",
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement("DELETE FROM produk WHERE id_produk = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
            info("Produk berhasil dihapus.");
            clearForm();
            loadProduk();
        } catch (SQLException e) {
            error("Gagal menghapus data:\n" + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ProdukGUI::new);
    }
}