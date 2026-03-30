// import javax.swing.SwingUtilities;
// import visualizer.BitVisualizer;

// public class Main {
// 	public static void main(String[] args) {
// 		SwingUtilities.invokeLater(() -> {
// 			BitVisualizer visual = new BitVisualizer();
// 			visual.setVisible(true);
// 		});
// 	}
// }

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import visualizer.BitVisualizer;

public class Main {
	public static void main(String[] args) {
		// Устанавливаем Look and Feel для Mac
		try {
			UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
		} catch (Exception e) {
			e.printStackTrace();
		}

		SwingUtilities.invokeLater(() -> {
			BitVisualizer visual = new BitVisualizer();
			visual.setVisible(true);
		});
	}
}

/*
 * УДАЛЯЛКА КЛАССОВ
 * 
 * find . -name "*.class" -exec rm {} \;
 */