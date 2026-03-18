/**
 * Hilo de ejecución para la manecilla de segundos.
 * Se ejecuta cada 50ms (~20 FPS) para lograr una animación
 * suave y fluida en combinación con el doble búfer.
 */
public class HiloSegundos extends Thread {

    private PanelReloj panel;

    public HiloSegundos(PanelReloj panel) {
        this.panel = panel;
        setDaemon(true);
        setName("Hilo-Segundos");
    }

    @Override
    public void run() {
        while (true) {
            panel.actualizarTiempo();
            panel.repaint();
            try {
                Thread.sleep(50); // ~20 FPS
            } catch (InterruptedException e) {
                break;
            }
        }
    }
}
