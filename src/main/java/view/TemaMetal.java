package view;

import javax.swing.UIDefaults;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.OceanTheme;

/**
 * Tema Metal yang diwarnai ulang dengan palet aplikasi: tanpa gradasi biru bawaan Ocean,
 * seleksi & fokus berwarna teal, dan font antarmuka sistem (Segoe UI di Windows).
 */
public class TemaMetal extends OceanTheme {

    private static final ColorUIResource PRIMER_1 = new ColorUIResource(Tema.PRIMER);
    private static final ColorUIResource PRIMER_2 = new ColorUIResource(0x5EAFA6);
    private static final ColorUIResource PRIMER_3 = new ColorUIResource(Tema.PRIMER_CINCIN);
    private static final ColorUIResource SEKUNDER_1 = new ColorUIResource(0x94A3B8);
    private static final ColorUIResource SEKUNDER_2 = new ColorUIResource(Tema.GARIS_KUAT);
    private static final ColorUIResource SEKUNDER_3 = new ColorUIResource(Tema.LATAR);
    private static final FontUIResource FONT = new FontUIResource(Tema.FONT_BIASA);
    private static final FontUIResource FONT_KECIL = new FontUIResource(Tema.FONT_KECIL);

    @Override
    public String getName() {
        return "Uang Saku";
    }

    @Override
    protected ColorUIResource getPrimary1() {
        return PRIMER_1;
    }

    @Override
    protected ColorUIResource getPrimary2() {
        return PRIMER_2;
    }

    @Override
    protected ColorUIResource getPrimary3() {
        return PRIMER_3;
    }

    @Override
    protected ColorUIResource getSecondary1() {
        return SEKUNDER_1;
    }

    @Override
    protected ColorUIResource getSecondary2() {
        return SEKUNDER_2;
    }

    @Override
    protected ColorUIResource getSecondary3() {
        return SEKUNDER_3;
    }

    @Override
    protected ColorUIResource getBlack() {
        return new ColorUIResource(Tema.TEKS);
    }

    @Override
    public FontUIResource getControlTextFont() {
        return FONT;
    }

    @Override
    public FontUIResource getSystemTextFont() {
        return FONT;
    }

    @Override
    public FontUIResource getUserTextFont() {
        return FONT;
    }

    @Override
    public FontUIResource getMenuTextFont() {
        return FONT;
    }

    @Override
    public FontUIResource getWindowTitleFont() {
        return FONT;
    }

    @Override
    public FontUIResource getSubTextFont() {
        return FONT_KECIL;
    }

    @Override
    public void addCustomEntriesToTable(UIDefaults table) {
        super.addCustomEntriesToTable(table);
        for (String k : new String[] {"Button.gradient", "CheckBox.gradient", "RadioButton.gradient",
            "ToggleButton.gradient", "ScrollBar.gradient", "Slider.gradient", "MenuBar.gradient",
            "InternalFrame.activeTitleGradient", "Slider.focusGradient", "CheckBoxMenuItem.gradient",
            "RadioButtonMenuItem.gradient"}) {
            table.put(k, null);
        }
        table.put("Button.rollover", Boolean.TRUE);
    }
}
