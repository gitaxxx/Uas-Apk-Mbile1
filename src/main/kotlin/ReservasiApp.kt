import java.awt.*
import java.sql.*
import java.text.SimpleDateFormat
import javax.swing.*
import javax.swing.table.DefaultTableModel

class ReservasiApp : JFrame("Aplikasi Reservasi Ruang Kelas/Lab") {
    // Components
    private val txtId = JTextField(10).apply { isEditable = false }
    private val txtPemesan = JTextField(20)
    private val txtNIMNIP = JTextField(20)
    private val txtKeperluan = JTextField(20)
    private val txtTanggal = JTextField(10).apply {
        text = SimpleDateFormat("yyyy-MM-dd").format(java.util.Date())
    }
    private val comboRuangan = JComboBox<String>()
    private val comboJamMulai = JComboBox<String>()
    private val comboJamSelesai = JComboBox<String>()

    private val btnTambah = JButton("Tambah")
    private val btnUbah = JButton("Ubah")
    private val btnHapus = JButton("Hapus")
    private val btnReset = JButton("Reset")
    private val btnCek = JButton("Cek Jadwal")

    private val tableModel = DefaultTableModel()
    private val tabelReservasi = JTable(tableModel)

    private val dbUrl = "jdbc:mysql://localhost:3306/reservasi_kelas"
    private val dbUser = "root"
    private val dbPass = ""

    init {
        setupUI()
        loadRuangan()
        loadReservasi()
        setupListeners()
    }

    private fun setupUI() {
        defaultCloseOperation = EXIT_ON_CLOSE
        setSize(900, 600)
        setLocationRelativeTo(null)

        // Main layout
        val mainPanel = JPanel(BorderLayout(10, 10))

        // Form panel
        val formPanel = JPanel(GridBagLayout())
        val gbc = GridBagConstraints().apply {
            insets = Insets(5, 5, 5, 5)
            fill = GridBagConstraints.HORIZONTAL
        }

        // Add form fields
        val labels = listOf("ID:", "Pemesan:", "NIM/NIP:", "Keperluan:",
            "Tanggal:", "Ruangan:", "Jam Mulai:", "Jam Selesai:")
        val fields = listOf(txtId, txtPemesan, txtNIMNIP, txtKeperluan,
            txtTanggal, comboRuangan, comboJamMulai, comboJamSelesai)

        for (i in labels.indices) {
            gbc.gridx = 0
            gbc.gridy = i
            formPanel.add(JLabel(labels[i]), gbc)
            gbc.gridx = 1
            formPanel.add(fields[i], gbc)
        }

        // Setup time combobox
        for (hour in 7..21) {
            for (minute in listOf("00", "30")) {
                val time = String.format("%02d:%s", hour, minute)
                comboJamMulai.addItem(time)
                comboJamSelesai.addItem(time)
            }
        }
        comboJamMulai.selectedIndex = 0
        comboJamSelesai.selectedIndex = 2

        // Button panel
        val btnPanel = JPanel(FlowLayout())
        btnPanel.add(btnTambah)
        btnPanel.add(btnUbah)
        btnPanel.add(btnHapus)
        btnPanel.add(btnReset)
        btnPanel.add(btnCek)

        val northPanel = JPanel(BorderLayout())
        northPanel.add(formPanel, BorderLayout.CENTER)
        northPanel.add(btnPanel, BorderLayout.SOUTH)

        // Table setup
        val columns = arrayOf("ID", "Ruangan", "Tanggal", "Jam Mulai",
            "Jam Selesai", "Pemesan", "NIM/NIP", "Keperluan")
        for (col in columns) tableModel.addColumn(col)

        val scrollPane = JScrollPane(tabelReservasi)

        mainPanel.add(northPanel, BorderLayout.NORTH)
        mainPanel.add(scrollPane, BorderLayout.CENTER)

        contentPane.add(mainPanel)

        btnUbah.isEnabled = false
        btnHapus.isEnabled = false
    }

    private fun getConnection(): Connection? {
        return try {
            Class.forName("com.mysql.cj.jdbc.Driver")
            DriverManager.getConnection(dbUrl, dbUser, dbPass)
        } catch (e: Exception) {
            showError("Koneksi database gagal: ${e.message}")
            null
        }
    }

    private fun loadRuangan() {
        comboRuangan.removeAllItems()
        getConnection()?.use { conn ->
            val stmt = conn.createStatement()
            val rs = stmt.executeQuery("SELECT nama_ruangan FROM ruangan ORDER BY nama_ruangan")
            while (rs.next()) {
                comboRuangan.addItem(rs.getString("nama_ruangan"))
            }
        }
    }

    private fun loadReservasi() {
        tableModel.rowCount = 0
        getConnection()?.use { conn ->
            val sql = """
                SELECT r.*, rg.nama_ruangan 
                FROM reservasi r 
                JOIN ruangan rg ON r.ruangan_id = rg.id 
                ORDER BY tanggal DESC, jam_mulai DESC
            """.trimIndent()
            val stmt = conn.createStatement()
            val rs = stmt.executeQuery(sql)
            while (rs.next()) {
                tableModel.addRow(arrayOf(
                    rs.getInt("id"),
                    rs.getString("nama_ruangan"),
                    rs.getDate("tanggal"),
                    rs.getTime("jam_mulai"),
                    rs.getTime("jam_selesai"),
                    rs.getString("pemesan"),
                    rs.getString("nim_nip"),
                    rs.getString("keperluan")
                ))
            }
        }
    }

    private fun getRuanganId(nama: String): Int {
        getConnection()?.use { conn ->
            val pstmt = conn.prepareStatement("SELECT id FROM ruangan WHERE nama_ruangan = ?")
            pstmt.setString(1, nama)
            val rs = pstmt.executeQuery()
            if (rs.next()) return rs.getInt("id")
        }
        return -1
    }

    private fun setupListeners() {
        btnTambah.addActionListener { tambahReservasi() }
        btnUbah.addActionListener { ubahReservasi() }
        btnHapus.addActionListener { hapusReservasi() }
        btnReset.addActionListener { resetForm() }
        btnCek.addActionListener { cekKetersediaan() }

        tabelReservasi.selectionModel.addListSelectionListener {
            if (!it.valueIsAdjusting && tabelReservasi.selectedRow != -1) {
                val row = tabelReservasi.selectedRow
                txtId.text = tableModel.getValueAt(row, 0).toString()
                comboRuangan.selectedItem = tableModel.getValueAt(row, 1)
                txtTanggal.text = tableModel.getValueAt(row, 2).toString()
                comboJamMulai.selectedItem = tableModel.getValueAt(row, 3).toString().substring(0,5)
                comboJamSelesai.selectedItem = tableModel.getValueAt(row, 4).toString().substring(0,5)
                txtPemesan.text = tableModel.getValueAt(row, 5).toString()
                txtNIMNIP.text = tableModel.getValueAt(row, 6).toString()
                txtKeperluan.text = tableModel.getValueAt(row, 7).toString()

                btnUbah.isEnabled = true
                btnHapus.isEnabled = true
                btnTambah.isEnabled = false
            }
        }
    }

    private fun validasi(): Boolean {
        if (txtPemesan.text.isBlank()) { showError("Pemesan harus diisi"); return false }
        if (txtNIMNIP.text.isBlank()) { showError("NIM/NIP harus diisi"); return false }
        if (txtKeperluan.text.isBlank()) { showError("Keperluan harus diisi"); return false }
        return true
    }

    private fun tambahReservasi() {
        if (!validasi()) return

        val ruanganId = getRuanganId(comboRuangan.selectedItem as String)
        if (ruanganId == -1) { showError("Ruangan tidak valid"); return }

        getConnection()?.use { conn ->
            val sql = """
                INSERT INTO reservasi (ruangan_id, tanggal, jam_mulai, jam_selesai, 
                                      pemesan, nim_nip, keperluan)
                VALUES (?, ?, ?, ?, ?, ?, ?)
            """.trimIndent()
            val pstmt = conn.prepareStatement(sql)
            pstmt.setInt(1, ruanganId)
            pstmt.setString(2, txtTanggal.text)
            pstmt.setString(3, comboJamMulai.selectedItem as String)
            pstmt.setString(4, comboJamSelesai.selectedItem as String)
            pstmt.setString(5, txtPemesan.text)
            pstmt.setString(6, txtNIMNIP.text)
            pstmt.setString(7, txtKeperluan.text)

            if (pstmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "Berhasil tambah reservasi")
                resetForm()
                loadReservasi()
            }
        }
    }

    private fun ubahReservasi() {
        if (!validasi() || txtId.text.isBlank()) return

        val ruanganId = getRuanganId(comboRuangan.selectedItem as String)
        if (ruanganId == -1) { showError("Ruangan tidak valid"); return }

        getConnection()?.use { conn ->
            val sql = """
                UPDATE reservasi 
                SET ruangan_id=?, tanggal=?, jam_mulai=?, jam_selesai=?,
                    pemesan=?, nim_nip=?, keperluan=?
                WHERE id=?
            """.trimIndent()
            val pstmt = conn.prepareStatement(sql)
            pstmt.setInt(1, ruanganId)
            pstmt.setString(2, txtTanggal.text)
            pstmt.setString(3, comboJamMulai.selectedItem as String)
            pstmt.setString(4, comboJamSelesai.selectedItem as String)
            pstmt.setString(5, txtPemesan.text)
            pstmt.setString(6, txtNIMNIP.text)
            pstmt.setString(7, txtKeperluan.text)
            pstmt.setInt(8, txtId.text.toInt())

            if (pstmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "Berhasil ubah reservasi")
                resetForm()
                loadReservasi()
            }
        }
    }

    private fun hapusReservasi() {
        if (txtId.text.isBlank()) return

        val confirm = JOptionPane.showConfirmDialog(this, "Hapus reservasi ini?")
        if (confirm == JOptionPane.YES_OPTION) {
            getConnection()?.use { conn ->
                val pstmt = conn.prepareStatement("DELETE FROM reservasi WHERE id = ?")
                pstmt.setInt(1, txtId.text.toInt())
                if (pstmt.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Berhasil hapus reservasi")
                    resetForm()
                    loadReservasi()
                }
            }
        }
    }

    private fun cekKetersediaan() {
        if (comboRuangan.selectedIndex == -1) { showError("Pilih ruangan dulu"); return }

        getConnection()?.use { conn ->
            val ruanganId = getRuanganId(comboRuangan.selectedItem as String)
            val pstmt = conn.prepareStatement("""
                SELECT jam_mulai, jam_selesai, pemesan 
                FROM reservasi 
                WHERE ruangan_id=? AND tanggal=? 
                ORDER BY jam_mulai
            """.trimIndent())
            pstmt.setInt(1, ruanganId)
            pstmt.setString(2, txtTanggal.text)
            val rs = pstmt.executeQuery()

            val sb = StringBuilder("Jadwal untuk ${comboRuangan.selectedItem} pada ${txtTanggal.text}:\n\n")
            if (!rs.isBeforeFirst) {
                sb.append("Ruangan kosong sepanjang hari")
            } else {
                while (rs.next()) {
                    sb.append("${rs.getTime("jam_mulai")} - ${rs.getTime("jam_selesai")}: ${rs.getString("pemesan")}\n")
                }
            }
            JOptionPane.showMessageDialog(this, sb.toString())
        }
    }

    private fun resetForm() {
        txtId.text = ""
        txtPemesan.text = ""
        txtNIMNIP.text = ""
        txtKeperluan.text = ""
        txtTanggal.text = SimpleDateFormat("yyyy-MM-dd").format(java.util.Date())
        comboRuangan.selectedIndex = 0
        comboJamMulai.selectedIndex = 0
        comboJamSelesai.selectedIndex = 2

        btnUbah.isEnabled = false
        btnHapus.isEnabled = false
        btnTambah.isEnabled = true
        tabelReservasi.clearSelection()
    }

    private fun showError(msg: String) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE)
    }
}

fun main() {
    SwingUtilities.invokeLater {
        ReservasiApp().isVisible = true
    }
}