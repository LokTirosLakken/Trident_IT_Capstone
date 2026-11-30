package tridentIT;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

public class ScanEquipmentPanel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = -5318246191197704328L;

	DatabaseManager databaseManager;

	final JTextField idField = new JTextField(20);
	final JTextField serialField = new JTextField(20);
	final JTextField manuField = new JTextField(20);
	final JTextField descField = new JTextField(20);
	final JTextField typeField = new JTextField(20);
	final JTextField condField = new JTextField(20);

	public ScanEquipmentPanel(DatabaseManager databaseManager) {
		this.databaseManager = databaseManager;

		setBackground(new Color(245, 247, 250));
		setLayout(new BorderLayout(0, 20));
		setBorder(BorderFactory.createEmptyBorder(35, 40, 35, 40));

		JPanel header = new JPanel();
		header.setOpaque(false);
		header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

		JLabel title = new JLabel("Scan Equipment");
		title.setFont(new Font("SansSerif", Font.BOLD, 28));

		JLabel description = new JLabel(
				"Scan an equipment QR code or barcode to inspect specs, check out, or report damage.");
		description.setForeground(new Color(100, 110, 120));

		header.add(title);
		header.add(Box.createVerticalStrut(5));
		header.add(description);

		JPanel centerCard = new JPanel(new BorderLayout(15, 15));
		centerCard.setBackground(Color.WHITE);
		centerCard
				.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)),
						BorderFactory.createEmptyBorder(24, 24, 24, 24)));

		JPanel scanInputPanel = new JPanel(new BorderLayout(10, 0));
		scanInputPanel.setOpaque(false);
		JTextField scanField = new JTextField();
		scanField.setFont(new Font("SansSerif", Font.PLAIN, 16));
		scanField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210, 215, 220)),
				BorderFactory.createEmptyBorder(10, 12, 10, 12)));
		JButton scanBtn = new JButton("+ Add New Asset");
		scanBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
		scanBtn.setBackground(new Color(35, 90, 160));
		scanBtn.setForeground(Color.WHITE);
		scanBtn.setFocusPainted(false);

		scanInputPanel.add(new JLabel("Asset Barcode / ID: "), BorderLayout.WEST);
		scanInputPanel.add(scanField, BorderLayout.CENTER);
		scanInputPanel.add(scanBtn, BorderLayout.EAST);

		JTextArea resultArea = new JTextArea(
				"Scan or enter an asset ID above to view hardware specs, current custody, and action buttons (Take Back, Mark Damaged, Print Label)...\n");
		resultArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
		resultArea.setEditable(false);
		resultArea.setBackground(new Color(245, 247, 250));
		resultArea.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		scanField.addActionListener(_ -> {
			String code = scanField.getText().trim();
			if (!code.isEmpty()) {
				String result;
				try {
					List<Object> searchResult = databaseManager.equipSearch(Integer.parseInt(code));
					if (searchResult.size() == 0) {
						result = String.format("Equipment ID [EQP-%05d] not found.", Integer.parseInt(code));
					} else if (searchResult.get(6) == null) {
						result = String.format("""
								Loaded Asset details: [EQP-%05d]
								• Type: %s
								• Status: %s
								• Condition: %s
								""", searchResult.get(0), searchResult.get(4), "Available", searchResult.get(5));
					} else {
						result = String.format("""
								Loaded Asset details: [EQP-%05d]
								• Type: %s
								• Status: %s
								• Holder: %s (%s)
								• Condition: %s
								""", searchResult.get(0), searchResult.get(4), "Assigned", searchResult.get(7),
								searchResult.get(8), searchResult.get(5));
					}
				} catch (Exception e) {
					result = """
							Invalid input. Please only input numbers.
							For example, for equipment EQP-00001, try only searching for "1".
							""";
				}

				resultArea.setText(result);
				scanField.setText("");
			}
		});

		scanBtn.addActionListener(_ -> scanDialog());

		centerCard.add(scanInputPanel, BorderLayout.NORTH);
		centerCard.add(new JScrollPane(resultArea), BorderLayout.CENTER);

		add(header, BorderLayout.NORTH);
		add(centerCard, BorderLayout.CENTER);
	}

	private void scanDialog() {
		JDialog dialogBox = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Equipment", true);

		JPanel form = new JPanel(new GridBagLayout());
		form.setBackground(Color.WHITE);
		form.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));

		addRow(form, 0, "Equipment ID", idField);
		addRow(form, 1, "Serial Number", serialField);
		addRow(form, 2, "Manufacturer", manuField);
		addRow(form, 3, "Description", descField);
		addRow(form, 4, "Type", typeField);
		addRow(form, 5, "Condition", condField);

		// Buttons
		JButton saveButton = new JButton("Save");
		JButton cancelButton = new JButton("Cancel");

		saveButton.addActionListener(_ -> {
			save();
			dialogBox.dispose();
		});
		cancelButton.addActionListener(_ -> dialogBox.dispose());

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		buttons.setBackground(Color.WHITE);
		buttons.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 15));
		buttons.add(cancelButton);
		buttons.add(saveButton);

		// Put it all together
		dialogBox.getContentPane().setBackground(Color.WHITE);
		dialogBox.add(form, BorderLayout.CENTER);
		dialogBox.add(buttons, BorderLayout.SOUTH);

		// Pressing Enter clicks Save
		dialogBox.getRootPane().setDefaultButton(saveButton);

		dialogBox.pack();
		dialogBox.setResizable(false);
		dialogBox.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
		dialogBox.setVisible(true);
	}

	private void save() {

		int id = -1;
		// If no equipment ID is entered, automatically find the next available one to
		// assign.
		if (idField.getText().trim().isEmpty()) {
			List<Integer> equip_ids = databaseManager.getAllEquipmentIDs();
			for (int i = 0; i < 100000; i++) {
				if (!equip_ids.contains(i)) {
					id = i;
					break;
				}
			}
		} else {
			id = Integer.parseInt(idField.getText().trim());
		}

		if (id < 0 || id > 100000) {
			showWarning("Too many equipment items registered or invalid number entered.");
			return;
		}

		String serial = serialField.getText().trim();
		String manu = manuField.getText().trim();
		String desc = descField.getText().trim();
		String type = typeField.getText().trim();
		String cond = condField.getText().trim();

		// Check that everything was filled in
		if (serial.isEmpty() || manu.isEmpty() || desc.isEmpty() || type.isEmpty() || cond.isEmpty()) {
			showWarning("Please fill in every field.");
			return;
		}

		// Save to the database (update if editing, add if new)
		try {
			BufferedImage qr = generateQRCodeImage("" + id);
			JOptionPane.showMessageDialog(this, "Equipment added successfully!", "Success",
					JOptionPane.INFORMATION_MESSAGE, new ImageIcon(qr));
			saveQRCodeImage(qr, id);
		} catch (Exception e) {

		}
		databaseManager.addEquip(id, serial, manu, desc, type, cond, Date.valueOf(LocalDate.now()));
	}

	private void showWarning(String message) {
		JOptionPane.showMessageDialog(this, message, "Add Equipment", JOptionPane.WARNING_MESSAGE);
	}

	private void addRow(JPanel form, int row, String labelText, JComponent field) {

		JLabel label = new JLabel(labelText);
		label.setFont(new Font("SansSerif", Font.BOLD, 12));
		label.setForeground(new Color(30, 41, 59));

		GridBagConstraints c = new GridBagConstraints();
		c.gridy = row;
		c.insets = new Insets(6, 0, 6, 12);
		c.anchor = GridBagConstraints.WEST;

		c.gridx = 0;
		form.add(label, c);

		c.gridx = 1;
		c.fill = GridBagConstraints.HORIZONTAL;
		c.weightx = 1;
		c.insets = new Insets(6, 0, 6, 0);
		form.add(field, c);
	}

	// Generate a QR code from given input text
	public BufferedImage generateQRCodeImage(String barcodeText) throws Exception {
		QRCodeWriter barcodeWriter = new QRCodeWriter();
		BitMatrix bitMatrix = barcodeWriter.encode(barcodeText, BarcodeFormat.QR_CODE, 200, 200);

		return MatrixToImageWriter.toBufferedImage(bitMatrix);
	}

	public void saveQRCodeImage(BufferedImage qr, int id) {
		JFileChooser chooser = new JFileChooser();
		chooser.setFileFilter(new FileNameExtensionFilter("*.png", "png"));
		chooser.setSelectedFile(new File(String.format("EQP-%05d.png", id)));
		if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
			File file = chooser.getSelectedFile();
			try {
				ImageIO.write(qr, "png", new File(file.getAbsolutePath()));
			} catch (IOException ex) {
				System.out.println("Failed to save image!");
			}
		} else {
			System.out.println("No file choosen!");
		}
	}
}