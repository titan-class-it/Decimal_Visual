package core;

import button.DecimalModel;

public class BitController {
	private DecimalModel model;

	public BitController(DecimalModel model) {
		this.model = model;
	}

	public void toggleBit(int row, int column) {
		if (row >= 0 && row < 4 && column >= 0 && column < 32) {
			model.toggleBitButton(row, column);
		}
	}

	public void resetBits() {
		model.reset();
	}

	public int getBitValue(int row, int column) {
		return model.getBitButton(row, column) ? 1 : 0;
	}

	public int getBitsValue(int index) {
		return model.getBitsValue(index);
	}

	public int[] getAllBits() {
		return model.getBits();
	}
}