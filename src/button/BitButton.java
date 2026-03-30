package button;

import java.awt.Rectangle;

public class BitButton {
	private int row;
	private int column;
	private Rectangle bounds;
	private boolean isActive;

	public BitButton(int row, int column, int x, int y, int width, int height) {
		this.row = row;
		this.column = column;
		this.bounds = new Rectangle(x, y, width, height);
		this.isActive = false;
	}

	public int getRow() {
		return row;
	}

	public int getColumn() {
		return column;
	}

	public Rectangle getBounds() {
		return bounds;
	}

	public boolean isActive() {
		return isActive;
	}

	public void setActive(boolean active) {
		isActive = active;
	}

	public void toggle() {
		isActive = !isActive;
	}
}