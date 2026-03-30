package button;

public class DecimalModel {
	private int[] bits; // 4 int'а как в s21_decimal

	public DecimalModel() {
		bits = new int[4];
	}

	// Получить значение бита по индексу (0-3)
	public int getBitsValue(int index) {
		return bits[index];
	}

	// Установить значение бита по индексу (0-3)
	public void setBitsValue(int index, int value) {
		bits[index] = value;
	}

	// Получить состояние бита в визуализации (для отображения)
	public boolean getBitButton(int row, int col) {
		if (row < 0 || row >= 4 || col < 0 || col >= 32)
			return false;
		return ((bits[row] >> (31 - col)) & 1) == 1;
	}

	// Переключить бит в визуализации
	public void toggleBitButton(int row, int col) {
		if (row < 0 || row >= 4 || col < 0 || col >= 32)
			return;

		int mask = 1 << (31 - col);
		if ((bits[row] & mask) == 0) {
			bits[row] |= mask; // Устанавливаем 1
		} else {
			bits[row] &= ~mask; // Устанавливаем 0
		}
	}

	// Сбросить все биты в 0
	public void reset() {
		bits = new int[4];
	}

	// Получить полную копию битов
	public int[] getBits() {
		return bits.clone();
	}

	// Установить биты
	public void setBits(int[] newBits) {
		if (newBits != null && newBits.length == 4) {
			bits = newBits.clone();
		}
	}
}