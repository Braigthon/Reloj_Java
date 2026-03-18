/**
 * Hilo de ejecución para la manecilla de horas.
 * Se ejecuta cada 5 segundos ya que la manecilla de horas
 * se mueve muy lentamente y no requiere actualización frecuente.
 */
public class HiloHoras extends Thread {

    private PanelReloj panel;

    public HiloHoras(PanelReloj panel) {
        this.panel = panel;
        setDaemon(true);
        setName("Hilo-Horas");
    }

    @Override
    public void run() {
        while (true) {
            panel.actualizarTiempo();
            try {
                Thread.sleep(5000); // cada 5 segundos
            } catch (InterruptedException e) {
                break;
            }
        }
    }
}
