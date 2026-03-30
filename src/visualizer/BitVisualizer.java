package visualizer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import core.BitController;
import core.InputController;
import button.DecimalModel;

public class BitVisualizer extends JFrame {
	private DecimalModel model;
	private BitController bitController;
	private InputController inputController;
	private InputPanel inputPanel;
	private BitPanel bitPanel;
	private InfoPanel infoPanel;

	public BitVisualizer() {
		initialize();
	}

	private void initialize() {
		model = new DecimalModel();
		bitController = new BitController(model);
		inputController = new InputController(model);

		setTitle("Bit Visualizer - Decimal 96-bit");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(1200, 800);
		setLayout(new BorderLayout());
		getContentPane().setBackground(Color.BLACK);

		// Верхняя панель с вводом
		inputPanel = new InputPanel(inputController);
		add(inputPanel, BorderLayout.NORTH);

		// Центральная панель с битами
		bitPanel = new BitPanel(bitController);
		add(bitPanel, BorderLayout.CENTER);

		// Нижняя панель с информацией
		infoPanel = new InfoPanel(inputController);
		add(infoPanel, BorderLayout.SOUTH);

		// ===== ОБРАБОТКА КЛАВИШИ ESC =====
		// Добавляем обработку нажатия ESC для закрытия окна
		InputMap inputMap = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
		ActionMap actionMap = getRootPane().getActionMap();

		inputMap.put(KeyStroke.getKeyStroke("ESCAPE"), "close");
		actionMap.put("close", new AbstractAction() {
			@Override
			public void actionPerformed(ActionEvent e) {
				dispose(); // Закрываем окно
				System.exit(0); // Завершаем программу
			}
		});
		// =================================

		// Синхронизируем отступ InfoPanel с 1-й разделительной линией
		Timer syncTimer = new Timer(100, e -> {
			if (bitPanel != null && infoPanel != null) {
				int lineX = bitPanel.getFirstLineX();
				infoPanel.setLeftMargin(lineX);
			}
		});
		syncTimer.start();

		// Обновляем отображение при изменении
		Timer timer = new Timer(50, e -> {
			bitPanel.repaint();
			infoPanel.updateInfo();
		});
		timer.start();

		setLocationRelativeTo(null);
	}
}