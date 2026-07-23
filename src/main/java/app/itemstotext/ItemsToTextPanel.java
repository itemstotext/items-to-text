package app.itemstotext;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

final class ItemsToTextPanel extends PluginPanel
{
	private final JLabel status = new JLabel("Waiting for account items…");
	private final JTextArea itemText = new JTextArea();
	private final JButton copyButton = new JButton("Copy items");

	ItemsToTextPanel()
	{
		super(false);
		setLayout(new BorderLayout(0, 8));
		setBorder(new EmptyBorder(10, 10, 10, 10));
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		status.setForeground(Color.LIGHT_GRAY);
		status.setBorder(new EmptyBorder(0, 1, 0, 0));
		add(status, BorderLayout.NORTH);

		itemText.setEditable(false);
		itemText.setLineWrap(false);
		itemText.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
		itemText.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		itemText.setForeground(Color.WHITE);
		itemText.setBorder(new EmptyBorder(8, 8, 8, 8));
		itemText.setText("Items to Text\n\nInventory:\nUnspecified\n\nEquipment:\nUnspecified\n\nBank:\nUnspecified\n\nGrand Exchange:\nUnspecified");
		JScrollPane scrollPane = new JScrollPane(itemText);
		scrollPane.setBorder(BorderFactory.createLineBorder(ColorScheme.MEDIUM_GRAY_COLOR));
		add(scrollPane, BorderLayout.CENTER);

		copyButton.setEnabled(false);
		copyButton.addActionListener(event -> copyItems());
		add(copyButton, BorderLayout.SOUTH);
	}

	void setText(String text)
	{
		SwingUtilities.invokeLater(() ->
		{
			itemText.setText(text);
			itemText.setCaretPosition(0);
			status.setText("Current item view");
			copyButton.setEnabled(true);
		});
	}

	private void copyItems()
	{
		Toolkit.getDefaultToolkit().getSystemClipboard()
			.setContents(new StringSelection(itemText.getText()), null);
		status.setText("Items copied");
	}
}
