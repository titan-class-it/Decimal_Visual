package visualizer;

import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import core.InputController;

public class InputPanel extends JPanel {
	private JTextField inputField;
	private JButton clearButton;
	private InputController controller; // на что он ругается?
	private JLabel hintLabel;

	public InputPanel(InputController controller) {
		this.controller = controller;
		setBackground(Color.BLACK);
		setLayout(new BorderLayout());
		setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

		// Верхняя панель с заголовком и ESC
		JPanel topPanel = new JPanel(new BorderLayout());
		topPanel.setBackground(Color.BLACK);

		// Заголовок по центру
		JLabel title = new JLabel("Визуализатор Decimal");
		title.setForeground(new Color(255, 165, 0));
		title.setFont(new Font("Arial", Font.BOLD, 24));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		topPanel.add(title, BorderLayout.CENTER);

		// ESC - выход в правом верхнем углу
		JLabel exitLabel = new JLabel("ESC - выход");
		exitLabel.setForeground(Color.RED);
		exitLabel.setFont(new Font("Monaco", Font.PLAIN, 10));
		exitLabel.setHorizontalAlignment(SwingConstants.RIGHT);
		topPanel.add(exitLabel, BorderLayout.EAST);

		add(topPanel, BorderLayout.NORTH);

		// Центральная панель с вводом (с отступом сверху 10px)
		JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
		inputPanel.setBackground(Color.BLACK);
		inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0)); // ← отступ сверху 10px

		// Поле ввода с фильтром
		inputField = new JTextField(35);
		inputField.setBackground(Color.BLACK);
		// inputField.setForeground(new Color(255, 165, 0));
		inputField.setForeground(Color.WHITE);
		inputField.setCaretColor(new Color(200, 200, 200));
		inputField.setFont(new Font("Monospaced", Font.BOLD, 16));
		inputField.setPreferredSize(new Dimension(400, 35));
		inputField.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(255, 165, 0), 2), // оранжевая рамка
				BorderFactory.createEmptyBorder(0, 8, 0, 0) // отступ слева
		));
		// inputPanel.add(inputField);

		// Добавляем фильтр для ограничения ввода
		((AbstractDocument) inputField.getDocument()).setDocumentFilter(new DocumentFilter() {
			@Override
			public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
					throws BadLocationException {
				if (isValidInput(string, fb.getDocument().getText(0, fb.getDocument().getLength()), offset)) {
					super.insertString(fb, offset, string, attr);
				}
			}

			@Override
			public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
					throws BadLocationException {
				if (isValidInput(text, fb.getDocument().getText(0, fb.getDocument().getLength()), offset)) {
					super.replace(fb, offset, length, text, attrs);
				}
			}

			private boolean isValidInput(String text, String currentText, int offset) {
				if (text == null || text.isEmpty()) {
					return true;
				}

				// Проверяем каждый символ
				for (int i = 0; i < text.length(); i++) {
					char c = text.charAt(i);

					// Разрешаем цифры
					if (Character.isDigit(c)) {
						continue;
					}

					// Разрешаем минус только в начале строки
					if (c == '-' && offset == 0 && !currentText.contains("-")) {
						continue;
					}

					// Разрешаем точку только одну и не в начале
					if (c == '.' && !currentText.contains(".") && offset > 0) {
						// Проверяем что точка не после минуса в начале
						if (!(currentText.length() == 0 && offset == 0)) {
							continue;
						}
					}

					// Если символ не прошел проверку - блокируем
					return false;
				}
				return true;
			}
		});

		inputPanel.add(inputField);

		// Кнопка "Стереть"
		clearButton = new JButton("Стереть");
		clearButton.setBackground(new Color(135, 60, 0));
		clearButton.setForeground(Color.WHITE);
		clearButton.setFont(new Font("Monospaced", Font.BOLD, 14));
		clearButton.setFocusPainted(false);
		clearButton.setPreferredSize(new Dimension(100, 35));
		clearButton.setBorder(BorderFactory.createLineBorder(new Color(255, 165, 0), 2)); // оранжевая рамка
		inputPanel.add(clearButton);

		add(inputPanel, BorderLayout.CENTER);

		// Нижняя панель с подсказкой (с отступом сверху 10px)
		JPanel hintPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
		hintPanel.setBackground(Color.BLACK);
		hintPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0)); // ← отступ сверху 10px

		hintLabel = new JLabel(
				"Введите число от -79,228,162,514,264,337,593,543,950,335 до +79,228,162,514,264,337,593,543,950,335 и нажмите Enter");
		hintLabel.setForeground(new Color(150, 150, 150));
		hintLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
		hintPanel.add(hintLabel);

		add(hintPanel, BorderLayout.SOUTH);

		// Обработчики событий
		clearButton.addActionListener(e -> {
			inputField.setText("");
			controller.updateFromInput("");
		});

		inputField.addActionListener(e -> {
			String text = inputField.getText();
			String validated = controller.validateInput(text);
			if (validated != null) {
				controller.updateFromInput(validated);
				inputField.setText(controller.getCurrentDecimal());
			}
		});
	}

	public void setInputText(String text) {
		inputField.setText(text);
	}

	public String getInputText() {
		return inputField.getText();
	}
}