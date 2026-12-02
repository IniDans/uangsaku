package view;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.ComboBoxEditor;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.ListCellRenderer;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/** Combo box datar: putih, sudut bulat (lewat border input), panah chevron, popup bergaris tipis. */
public class ComboBulat extends BasicComboBoxUI {

    public static ComponentUI createUI(JComponent c) {
        return new ComboBulat();
    }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        comboBox.setBorder(new Tema.BorderInput());
        comboBox.setBackground(Tema.KARTU);
        comboBox.setForeground(Tema.TEKS);
        comboBox.setFont(Tema.FONT_BIASA);
        padding = new java.awt.Insets(0, 0, 0, 0);
    }

    @Override
    protected JButton createArrowButton() {
        JButton b = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Ikon.gambar((java.awt.Graphics2D) g, Ikon.CHEVRON, (getWidth() - 16) / 2.0,
                        (getHeight() - 16) / 2.0, 16, comboBox.isEnabled() ? Tema.TEKS_SEKUNDER : Tema.TEKS_PUDAR);
            }
        };
        b.setBorder(BorderFactory.createEmptyBorder());
        b.setContentAreaFilled(false);
        b.setFocusable(false);
        b.setOpaque(false);
        b.setPreferredSize(new Dimension(22, 10));
        return b;
    }

    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        g.setColor(comboBox.isEnabled() ? Tema.KARTU : Tema.PERMUKAAN_REDUP);
        g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
    }

    @Override
    public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
        // Nilai terpilih tidak diberi blok seleksi; fokus ditandai oleh border teal.
        super.paintCurrentValue(g, bounds, false);
    }

    @Override
    protected ListCellRenderer<Object> createRenderer() {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, false);
                setFont(Tema.FONT_BIASA);
                setBorder(BorderFactory.createEmptyBorder(index < 0 ? 0 : 7, index < 0 ? 0 : 10,
                        index < 0 ? 0 : 7, 10));
                setBackground(selected && index >= 0 ? Tema.PRIMER_MUDA : Tema.KARTU);
                setForeground(Tema.TEKS);
                return this;
            }
        };
    }

    @Override
    protected ComboBoxEditor createEditor() {
        BasicComboBoxEditor editor = new BasicComboBoxEditor.UIResource();
        JComponent field = (JComponent) editor.getEditorComponent();
        field.setBorder(BorderFactory.createEmptyBorder());
        field.setFont(Tema.FONT_BIASA);
        field.setOpaque(false);
        return editor;
    }

    @Override
    protected ComboPopup createPopup() {
        BasicComboPopup popup = new BasicComboPopup(comboBox);
        popup.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.GARIS_KUAT), BorderFactory.createEmptyBorder(4, 0, 4, 0)));
        popup.getList().setSelectionBackground(Tema.PRIMER_MUDA);
        popup.getList().setSelectionForeground(Tema.TEKS);
        return popup;
    }
}
