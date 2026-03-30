package core;

import button.DecimalModel;
import converter.DecimalConverter;

public class InputController {
	private DecimalModel model;

	public InputController(DecimalModel model) {
		this.model = model;
	}

	public void updateFromInput(String inputText) {
		int[] bits = DecimalConverter.decimalToBits(inputText);
		for (int i = 0; i < 4; i++) {
			model.setBitsValue(i, bits[i]);
		}
	}

	public String getCurrentDecimal() {
		int[] bits = new int[4];
		for (int i = 0; i < 4; i++) {
			bits[i] = model.getBitsValue(i);
		}
		return DecimalConverter.bitsToDecimal(bits);
	}

	public String getCurrentHex() {
		return String.format("0x%08X%08X%08X",
				model.getBitsValue(2),
				model.getBitsValue(1),
				model.getBitsValue(0));
	}

	public String validateInput(String text) {
		if (text.isEmpty())
			return "";
		if (!text.matches("^-?\\d*\\.?\\d*$")) {
			return null;
		}
		return text;
	}

	public int[] getCurrentBits() {
		int[] bits = new int[4];
		for (int i = 0; i < 4; i++) {
			bits[i] = model.getBitsValue(i);
		}
		return bits;
	}
}