import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Panel de controles para manipular el tiempo del reloj.
 * Permite adelantar (+1m, +10m, +1h), atrasar (-1m, -10m, -1h)
 * y restaurar la hora real del sistema.
 */
public class PanelControles extends JPanel {

    private PanelReloj panelReloj;

    public PanelControles(PanelReloj panelReloj) {
        this.panelReloj = panelReloj;

        setBackground(new Color(30, 32, 45));
        setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(60, 62, 78)));
        setLayout(new FlowLayout(FlowLayout.CENTER, 6, 8));

        // Botones de retroceso
        JButton btnRetroceder1h = crearBoton("⏪ -1h", new Color(70, 130, 200));
        JButton btnRetroceder10m = crearBoton("◀ -10m", new Color(80, 140, 200));
        JButton btnRetroceder1m = crearBoton("◁ -1m", new Color(90, 150, 200));

        // Botón de hora real
        JButton btnHoraReal = crearBoton("🕐 Hora Real", new Color(50, 180, 100));

        // Botones de avance
        JButton btnAdelantar1m = crearBoton("+1m ▷", new Color(200, 140, 70));
        JButton btnAdelantar10m = crearBoton("+10m ▶", new Color(200, 130, 60));
        JButton btnAdelantar1h = crearBoton("+1h ⏩", new Color(200, 120, 50));

        // Listeners
        btnRetroceder1h.addActionListener(e -> panelReloj.atrasarTiempo(3600));
        btnRetroceder10m.addActionListener(e -> panelReloj.atrasarTiempo(600));
        btnRetroceder1m.addActionListener(e -> panelReloj.atrasarTiempo(60));
        btnHoraReal.addActionListener(e -> panelReloj.restaurarHoraReal());
        btnAdelantar1m.addActionListener(e -> panelReloj.adelantarTiempo(60));
        btnAdelantar10m.addActionListener(e -> panelReloj.adelantarTiempo(600));
        btnAdelantar1h.addActionListener(e -> panelReloj.adelantarTiempo(3600));

        add(btnRetroceder1h);
        add(btnRetroceder10m);
        add(btnRetroceder1m);
        add(btnHoraReal);
        add(btnAdelantar1m);
        add(btnAdelantar10m);
        add(btnAdelantar1h);
    }

    private JButton crearBoton(String texto, Color colorFondo) {
        JButton boton = new JButton(texto);
        boton.setBackground(colorFondo);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("SansSerif", Font.BOLD, 11));
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(90, 32));

        // Efecto hover
        boton.addMouseListener(new MouseAdapter() {
            Color original = colorFondo;

            public void mouseEntered(MouseEvent e) {
                boton.setBackground(original.brighter());
            }

            public void mouseExited(MouseEvent e) {
                boton.setBackground(original);
            }
        });

        return boton;
    }
}
