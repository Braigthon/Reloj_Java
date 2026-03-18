import javax.swing.*;
import java.awt.*;

/**
 * Reloj Analógico con animación de Sol/Luna, doble búfer y control de tiempo.
 * Autor: Brayan (23310112)
 * Materia: Programación Avanzada - UTJ
 * Profesor: José Francisco Pérez Reyes
 *
 * Características:
 * - Animación de manecillas mediante hilos (Threads)
 * - Doble búfer (Double Buffering) para evitar parpadeo
 * - Fondo dinámico con sol/luna en arco según hora del día
 * - Controles para adelantar/atrasar tiempo y restaurar hora real
 */
public class RelojAnalogico extends JFrame {

    private PanelReloj panelReloj;
    private PanelControles panelControles;

    public RelojAnalogico() {
        setTitle("Reloj Analógico - Brayan 23310112");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        panelReloj = new PanelReloj();
        panelControles = new PanelControles(panelReloj);

        setLayout(new BorderLayout());
        add(panelReloj, BorderLayout.CENTER);
        add(panelControles, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            RelojAnalogico reloj = new RelojAnalogico();
            reloj.setVisible(true);
            reloj.panelReloj.iniciarHilos();
        });
    }
}
