package tridentIT;

import javax.swing.table.DefaultTableCellRenderer;

class EmpIDRenderer extends DefaultTableCellRenderer {
	private static final long serialVersionUID = 7709850063507507454L;

	public EmpIDRenderer() {
		super();
	}

	public void setValue(Object value) {
		setText((value == null) ? "" : String.format("E-%05d", (Integer) value));
	}
}
