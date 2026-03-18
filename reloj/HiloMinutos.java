/**
 * Hilo de ejecución para la manecilla de minutos.
 * Se ejecuta cada 1 segundo para sincronizar la posición
 * de la manecilla de minutos con el tiempo actual.
 */
public class HiloMinutos extends Thread {

    private PanelReloj panel;

    public HiloMinutos(PanelReloj panel) {
        this.panel = panel;
        setDaemon(true);
        setName("Hilo-Minutos");
    }

    @Override
    public void run() {
        while (true) {
            panel.actualizarTiempo();
            try {
                Thread.sleep(1000); // cada segundo
            } catch (InterruptedException e) {
                break;
            }
        }
    }
}
