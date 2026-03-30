package visualizer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import core.BitController;

public class BitPanel extends JPanel {
	private BitController controller;

	// Размеры квадратов
	private final int SQUARE_SIZE = 26;
	private final int BIT_SPACING = 6; // отступ между битами ВНУТРИ байта
	private final int BYTE_SPACING = 16; // отступ МЕЖДУ байтами (большой отступ)
	private final int ROWS = 4;
	private final int COLS = 32;
	private final int ROW_SPACING = 30;

	// Динамические отступы
	private int startX = 0;
	private int startY = 60;

	// Цвета
	private final Color COLOR_BIT_NUMBER_BG = new Color(200, 200, 200);
	private final Color COLOR_BIT_NUMBER_TEXT = Color.BLACK;
	private final Color COLOR_BIT_VALUE_0_BG = new Color(90, 90, 90);
	private final Color COLOR_INDICATOR_OFF = new Color(135, 60, 0);
	private final Color COLOR_INDICATOR_ON = new Color(235, 165, 0);
	private final Color COLOR_BORDER = Color.BLACK;
	private final Color COLOR_BYTE_SEPARATOR = new Color(100, 100, 100);
	// private final Color COLOR_TITLE = new Color(235, 165, 0);
	private final Color COLOR_TITLE_DARK = new Color(215, 135, 0);
	private final Color COLOR_GREEN = new Color(50, 255, 50);

	public BitPanel(BitController controller) {
		this.controller = controller;
		setBackground(Color.BLACK);

		addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent e) {
				recalculatePosition();
				repaint();
			}
		});

		addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				handleClick(e.getX(), e.getY());
			}
		});
	}

	private void recalculatePosition() {
		// Ширина: 32 бита, но между байтами увеличенный отступ
		int totalWidth = 0;
		for (int byteNum = 0; byteNum < 4; byteNum++) {
			// 8 бит в байте
			totalWidth += 8 * (SQUARE_SIZE + BIT_SPACING) - BIT_SPACING;
			if (byteNum < 3) {
				totalWidth += BYTE_SPACING; // большой отступ между байтами
			}
		}
		int panelWidth = getWidth();
		startX = (panelWidth - totalWidth) / 2;
		startY = 50;
	}

	private void handleClick(int x, int y) {
		for (int row = 0; row < ROWS; row++) {
			int rowY = startY + row * (SQUARE_SIZE * 3 + BIT_SPACING * 2 + ROW_SPACING);

			for (int col = 0; col < COLS; col++) {
				int colX = getColX(col);
				int indicatorY = rowY + SQUARE_SIZE * 2 + BIT_SPACING * 2;

				Rectangle indicatorRect = new Rectangle(colX, indicatorY, SQUARE_SIZE, SQUARE_SIZE);
				if (indicatorRect.contains(x, y)) {
					controller.toggleBit(row, col);
					repaint();
					return;
				}
			}
		}
	}

	// Вычисление X координаты для бита с учетом увеличенных отступов между байтами
	private int getColX(int col) {
		int byteNum = col / 8;
		int bitInByte = col % 8;

		int x = startX;
		// Добавляем предыдущие байты
		for (int b = 0; b < byteNum; b++) {
			x += 8 * (SQUARE_SIZE + BIT_SPACING) - BIT_SPACING;
			x += BYTE_SPACING;
		}
		// Добавляем биты в текущем байте
		x += bitInByte * (SQUARE_SIZE + BIT_SPACING);
		return x;
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2d = (Graphics2D) g;
		g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		recalculatePosition();

		String[] rowTitles = {
				"bits [0]  (Mantissa low 0 - 31)",
				"bits [1]  (Mantissa mid 32 - 63)",
				"bits [2]  (Mantissa high 64 - 95)",
				"bits [3]  (Sign + Scale)"
		};

		for (int row = 0; row < ROWS; row++) {
			int rowY = startY + row * (SQUARE_SIZE * 3 + BIT_SPACING * 2 + ROW_SPACING);

			g2d.setColor(COLOR_TITLE_DARK); // цвет мантиссы
			g2d.setFont(new Font("Monaco", Font.BOLD, 12));

			// Используйте:
			int titleX = startX + 2; // начинаем с первого бита
			int titleY = rowY - 8; // над верхним рядом квадратиков
			g2d.drawString(rowTitles[row], titleX, titleY);

			for (int col = 0; col < COLS; col++) {
				int x = getColX(col);
				int bitNumber = 31 - col;

				// Верхний ряд: номера битов
				int numberY = rowY;
				g2d.setColor(COLOR_BIT_NUMBER_BG);
				g2d.fillRect(x, numberY, SQUARE_SIZE, SQUARE_SIZE);
				g2d.setColor(COLOR_BORDER);
				g2d.drawRect(x, numberY, SQUARE_SIZE, SQUARE_SIZE);

				g2d.setColor(COLOR_BIT_NUMBER_TEXT);
				g2d.setFont(new Font("Monaco", Font.PLAIN, 12));
				String bitNumStr = String.valueOf(bitNumber);
				FontMetrics fm = g2d.getFontMetrics();
				int numWidth = fm.stringWidth(bitNumStr);
				int numAscent = fm.getAscent();
				int textX = x + (SQUARE_SIZE - numWidth) / 2;
				int textY = numberY + (SQUARE_SIZE - fm.getHeight()) / 2 + numAscent;
				g2d.drawString(bitNumStr, textX, textY);

				// Средний ряд: значение бита
				int valueY = rowY + SQUARE_SIZE + BIT_SPACING;
				int bitValue = controller.getBitValue(row, col);

				g2d.setColor(COLOR_BIT_VALUE_0_BG);
				g2d.fillRect(x, valueY, SQUARE_SIZE, SQUARE_SIZE);
				g2d.setColor(COLOR_BORDER);
				g2d.drawRect(x, valueY, SQUARE_SIZE, SQUARE_SIZE);

				g2d.setColor(bitValue == 1 ? COLOR_GREEN : Color.WHITE);
				g2d.setFont(new Font("Monaco", Font.PLAIN, 14));
				String bitValStr = String.valueOf(bitValue);
				FontMetrics fmVal = g2d.getFontMetrics();
				int valWidth = fmVal.stringWidth(bitValStr);
				int valAscent = fmVal.getAscent();
				int valX = x + (SQUARE_SIZE - valWidth) / 2;
				int valY = valueY + (SQUARE_SIZE - fmVal.getHeight()) / 2 + valAscent;
				g2d.drawString(bitValStr, valX, valY);

				// Нижний ряд: индикатор
				int indicatorY = valueY + SQUARE_SIZE + BIT_SPACING;
				boolean isActive = controller.getBitValue(row, col) == 1;

				g2d.setColor(isActive ? COLOR_INDICATOR_ON : COLOR_INDICATOR_OFF);
				g2d.fillRect(x, indicatorY, SQUARE_SIZE, SQUARE_SIZE);
				g2d.setColor(COLOR_BORDER);
				g2d.drawRect(x, indicatorY, SQUARE_SIZE, SQUARE_SIZE);
			}

			// Рисуем вертикальные линии между байтами (в середине BYTE_SPACING)
			g2d.setColor(COLOR_BYTE_SEPARATOR);
			g2d.setStroke(new BasicStroke(4));

			int currentX = startX;
			for (int byteNum = 0; byteNum < 3; byteNum++) {
				// Проходим текущий байт
				currentX += 8 * (SQUARE_SIZE + BIT_SPACING) - BIT_SPACING;
				// Добавляем половину BYTE_SPACING для линии
				int lineX = currentX + BYTE_SPACING / 2;
				currentX += BYTE_SPACING;

				g2d.drawLine(lineX, rowY - 3, lineX, rowY + SQUARE_SIZE * 3 + BIT_SPACING * 2 + 3);
			}
		}
	}

	public int getStartX() {
		return startX;
	}

	public int getFirstLineX() {
		// Позиция 1-й вертикальной линии (после 8-го бита)
		int firstByteWidth = 8 * (SQUARE_SIZE + BIT_SPACING) - BIT_SPACING;
		return startX + firstByteWidth + BYTE_SPACING / 2;
	}
}