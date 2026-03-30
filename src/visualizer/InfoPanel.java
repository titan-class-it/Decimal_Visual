package visualizer;

import javax.swing.*;
import java.awt.*;
import core.InputController;

public class InfoPanel extends JPanel {
	private InputController controller;
	private JLabel decimalLabel;
	private JLabel hexLabel;
	private JLabel scaleLabel;
	private JLabel signLabel;

	public InfoPanel(InputController controller) {
		this.controller = controller;
		setBackground(Color.BLACK);
		setLayout(new GridLayout(4, 1, 5, 5));
		setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

		decimalLabel = new JLabel("Decimal: 0");
		decimalLabel.setForeground(new Color(255, 165, 0));
		decimalLabel.setFont(new Font("Monaco", Font.PLAIN, 15));
		add(decimalLabel);

		hexLabel = new JLabel("Hex: 0x000000000000000000000000");
		hexLabel.setForeground(new Color(255, 165, 0));
		hexLabel.setFont(new Font("Monaco", Font.PLAIN, 15));
		add(hexLabel);

		scaleLabel = new JLabel("Scale (bits 16-23): 0");
		scaleLabel.setForeground(new Color(255, 165, 0));
		scaleLabel.setFont(new Font("Monaco", Font.PLAIN, 15));
		add(scaleLabel);

		signLabel = new JLabel("Sign (bit 31): Positive (0)");
		signLabel.setForeground(new Color(255, 165, 0));
		signLabel.setFont(new Font("Monaco", Font.PLAIN, 15));
		add(signLabel);
	}

	public void updateInfo() {
		String decimalStr = controller.getCurrentDecimal();
		String hexStr = controller.getCurrentHex();

		decimalLabel.setText("Decimal: " + decimalStr);
		hexLabel.setText("Hex: " + hexStr);

		int[] bits = controller.getCurrentBits();
		int scale = (bits[3] >> 16) & 0xFF;
		int sign = (bits[3] >> 31) & 1;

		scaleLabel.setText("Scale (bits 16-23): " + scale);

		if (sign == 1) {
			signLabel.setText("Sign (bit 31): Negative (Minus) (1)");
			signLabel.setForeground(new Color(255, 100, 100));
		} else {
			signLabel.setText("Sign (bit 31): Positive (Plus) (0)");
			signLabel.setForeground(new Color(100, 255, 100));
		}
	}

	public void setLeftMargin(int margin) {
		setBorder(BorderFactory.createEmptyBorder(10, margin, 10, 20));
		revalidate();
		repaint();
	}
}