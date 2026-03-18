import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Calendar;

/**
 * Panel principal del reloj.
 * Implementa doble búfer (Double Buffering) para evitar parpadeo.
 * Contiene toda la lógica de dibujo: cielo, sol/luna, estrellas, paisaje,
 * cara del reloj, manecillas y texto digital.
 */
public class PanelReloj extends JPanel {

    // Dimensiones
    static final int ANCHO = 700;
    static final int ALTO = 700;

    // Doble búfer
    private BufferedImage bufferImagen;
    private Graphics2D bufferGraficos;

    // Tiempo
    private int horas, minutos, segundos;
    private int offsetSegundos = 0;
    private boolean usarHoraReal = true;

    // Hilos
    private HiloSegundos hiloSegundos;
    private HiloMinutos hiloMinutos;
    private HiloHoras hiloHoras;

    // Estrellas precalculadas
    private double[][] estrellas;

    // Colores del tema
    static final Color COLOR_NUMEROS = new Color(230, 230, 240);
    static final Color COLOR_MANECILLA_HORA = new Color(220, 220, 230);
    static final Color COLOR_MANECILLA_MINUTO = new Color(200, 200, 215);
    static final Color COLOR_MANECILLA_SEGUNDO = new Color(220, 60, 60);
    static final Color COLOR_CENTRO = new Color(200, 50, 50);

    public PanelReloj() {
        setPreferredSize(new Dimension(ANCHO, ALTO));
        generarEstrellas(120);
    }

    private void generarEstrellas(int cantidad) {
        estrellas = new double[cantidad][3]; // x, y, brillo
        for (int i = 0; i < cantidad; i++) {
            estrellas[i][0] = Math.random() * ANCHO;
            estrellas[i][1] = Math.random() * (ALTO * 0.65);
            estrellas[i][2] = 0.3 + Math.random() * 0.7;
        }
    }

    // ============================================================
    // Iniciar los 3 hilos de ejecución
    // ============================================================
    public void iniciarHilos() {
        hiloSegundos = new HiloSegundos(this);
        hiloMinutos = new HiloMinutos(this);
        hiloHoras = new HiloHoras(this);
        hiloSegundos.start();
        hiloMinutos.start();
        hiloHoras.start();
    }

    // ============================================================
    // Métodos sincronizados para manejo del tiempo
    // ============================================================
    public synchronized void actualizarTiempo() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.SECOND, offsetSegundos);
        horas = cal.get(Calendar.HOUR_OF_DAY);
        minutos = cal.get(Calendar.MINUTE);
        segundos = cal.get(Calendar.SECOND);
    }

    public synchronized int getHoras() { return horas; }
    public synchronized int getMinutos() { return minutos; }
    public synchronized int getSegundos() { return segundos; }

    public synchronized void adelantarTiempo(int segs) {
        offsetSegundos += segs;
        usarHoraReal = false;
        actualizarTiempo();
        repaint();
    }

    public synchronized void atrasarTiempo(int segs) {
        offsetSegundos -= segs;
        usarHoraReal = false;
        actualizarTiempo();
        repaint();
    }

    public synchronized void restaurarHoraReal() {
        offsetSegundos = 0;
        usarHoraReal = true;
        actualizarTiempo();
        repaint();
    }

    public synchronized boolean esHoraReal() {
        return usarHoraReal && offsetSegundos == 0;
    }

    // ============================================================
    // DOBLE BÚFER - Toda la pintura se hace sobre un BufferedImage
    // y luego se copia a pantalla de un solo golpe
    // ============================================================
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Crear búfer si es necesario
        if (bufferImagen == null || bufferImagen.getWidth() != getWidth()
                || bufferImagen.getHeight() != getHeight()) {
            bufferImagen = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
            bufferGraficos = bufferImagen.createGraphics();
        }

        // Activar antialiasing en el búfer
        bufferGraficos.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        bufferGraficos.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        bufferGraficos.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // Dibujar todo en el búfer
        dibujarFondoCielo(bufferGraficos);
        dibujarSolOLuna(bufferGraficos);
        dibujarEstrellas(bufferGraficos);
        dibujarPaisaje(bufferGraficos);
        dibujarCaraReloj(bufferGraficos);
        dibujarManecillas(bufferGraficos);
        dibujarTextoDigital(bufferGraficos);
        dibujarIndicadorModo(bufferGraficos);

        // Copiar búfer a pantalla (doble búfer completo)
        g.drawImage(bufferImagen, 0, 0, null);
    }

    // ============================================================
    // Fondo del cielo con gradiente según hora
    // ============================================================
    private void dibujarFondoCielo(Graphics2D g) {
        float factorDia = calcularFactorDia();
        Color cieloArriba, cieloAbajo;

        if (factorDia > 0.8f) {
            cieloArriba = interpolarColor(new Color(25, 30, 60), new Color(70, 150, 230), (factorDia - 0.8f) / 0.2f);
            cieloAbajo = interpolarColor(new Color(40, 40, 70), new Color(170, 210, 250), (factorDia - 0.8f) / 0.2f);
        } else if (factorDia > 0.4f) {
            float t = (factorDia - 0.4f) / 0.4f;
            cieloArriba = interpolarColor(new Color(20, 20, 50), new Color(25, 30, 60), t);
            cieloAbajo = interpolarColor(new Color(30, 25, 50), new Color(40, 40, 70), t);
            Color naranja = new Color(230, 120, 50);
            cieloAbajo = interpolarColor(cieloAbajo, naranja, (float) Math.sin(t * Math.PI) * 0.6f);
        } else {
            cieloArriba = new Color(10, 12, 30);
            cieloAbajo = new Color(20, 22, 45);
        }

        GradientPaint gradiente = new GradientPaint(0, 0, cieloArriba, 0, ALTO, cieloAbajo);
        g.setPaint(gradiente);
        g.fillRect(0, 0, ANCHO, ALTO);
    }

    // ============================================================
    // Sol y Luna con recorrido en arco semicircular
    // ============================================================
    private void dibujarSolOLuna(Graphics2D g) {
        int centroX = ANCHO / 2;
        int baseY = ALTO - 80;
        int radioArco = 280;
        float horaDecimal = horas + minutos / 60f + segundos / 3600f;

        // --- SOL (visible entre 5:30 y 18:30) ---
        if (horaDecimal >= 5.5f && horaDecimal <= 18.5f) {
            float progreso = (horaDecimal - 5.5f) / 13f;
            float anguloSol = (float) (Math.PI * (1 - progreso));
            int solX = centroX + (int) (radioArco * Math.cos(anguloSol));
            int solY = baseY - (int) (radioArco * Math.sin(anguloSol));

            float opacidadSol;
            if (horaDecimal < 6.5f) opacidadSol = (horaDecimal - 5.5f);
            else if (horaDecimal > 17.5f) opacidadSol = (18.5f - horaDecimal);
            else opacidadSol = 1f;
            opacidadSol = Math.max(0, Math.min(1, opacidadSol));

            dibujarSol(g, solX, solY, opacidadSol);
        }

        // --- LUNA (visible entre 18:00 y 6:00) ---
        if (horaDecimal >= 18f || horaDecimal <= 6f) {
            float progresoLuna;
            if (horaDecimal >= 18f) progresoLuna = (horaDecimal - 18f) / 12f;
            else progresoLuna = (horaDecimal + 6f) / 12f;

            float anguloLuna = (float) (Math.PI * (1 - progresoLuna));
            int lunaX = centroX + (int) (radioArco * Math.cos(anguloLuna));
            int lunaY = baseY - (int) (radioArco * Math.sin(anguloLuna));

            float opacidadLuna;
            if (horaDecimal >= 18f && horaDecimal < 19f) opacidadLuna = horaDecimal - 18f;
            else if (horaDecimal > 5f && horaDecimal <= 6f) opacidadLuna = 6f - horaDecimal;
            else opacidadLuna = 1f;
            opacidadLuna = Math.max(0, Math.min(1, opacidadLuna));

            dibujarLuna(g, lunaX, lunaY, opacidadLuna);
        }
    }

    private void dibujarSol(Graphics2D g, int x, int y, float opacidad) {
        Composite original = g.getComposite();

        // Resplandor exterior
        for (int i = 5; i >= 1; i--) {
            float alpha = opacidad * (0.04f * i);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(alpha, 1f)));
            int radio = 25 + i * 18;
            g.setColor(new Color(255, 200, 50));
            g.fillOval(x - radio, y - radio, radio * 2, radio * 2);
        }

        // Rayos animados del sol
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(opacidad * 0.6f, 1f)));
        g.setColor(new Color(255, 220, 80));
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double tiempoAnimacion = System.currentTimeMillis() / 3000.0;
        for (int i = 0; i < 12; i++) {
            double angulo = (Math.PI * 2 * i / 12) + tiempoAnimacion;
            int longInterna = 30;
            int longExterna = 45 + (int) (5 * Math.sin(tiempoAnimacion * 2 + i));
            int x1 = x + (int) (longInterna * Math.cos(angulo));
            int y1 = y + (int) (longInterna * Math.sin(angulo));
            int x2 = x + (int) (longExterna * Math.cos(angulo));
            int y2 = y + (int) (longExterna * Math.sin(angulo));
            g.drawLine(x1, y1, x2, y2);
        }

        // Disco solar con gradiente
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(opacidad, 1f)));
        GradientPaint gradSol = new GradientPaint(x - 20, y - 20, new Color(255, 240, 120),
                x + 20, y + 20, new Color(255, 180, 40));
        g.setPaint(gradSol);
        g.fillOval(x - 25, y - 25, 50, 50);

        g.setColor(new Color(255, 255, 200, (int) (180 * opacidad)));
        g.setStroke(new BasicStroke(2f));
        g.drawOval(x - 25, y - 25, 50, 50);

        g.setComposite(original);
    }

    private void dibujarLuna(Graphics2D g, int x, int y, float opacidad) {
        Composite original = g.getComposite();

        // Resplandor lunar
        for (int i = 4; i >= 1; i--) {
            float alpha = opacidad * (0.03f * i);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(alpha, 1f)));
            int radio = 22 + i * 14;
            g.setColor(new Color(180, 200, 255));
            g.fillOval(x - radio, y - radio, radio * 2, radio * 2);
        }

        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(opacidad, 1f)));

        // Disco lunar
        GradientPaint gradLuna = new GradientPaint(x - 18, y - 18, new Color(230, 235, 255),
                x + 18, y + 18, new Color(190, 200, 230));
        g.setPaint(gradLuna);
        g.fillOval(x - 22, y - 22, 44, 44);

        // Cráteres
        g.setColor(new Color(170, 180, 210, (int) (100 * opacidad)));
        g.fillOval(x - 10, y - 8, 8, 8);
        g.fillOval(x + 4, y + 2, 6, 6);
        g.fillOval(x - 3, y + 8, 5, 5);
        g.fillOval(x + 8, y - 10, 4, 4);

        // Sombra para efecto de media luna
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(opacidad * 0.25f, 1f)));
        g.setColor(new Color(20, 20, 50));
        g.fillOval(x - 12, y - 22, 30, 44);

        g.setComposite(original);
    }

    private void dibujarEstrellas(Graphics2D g) {
        float factorDia = calcularFactorDia();
        if (factorDia > 0.7f) return;

        float opacidad = 1f - (factorDia / 0.7f);
        Composite original = g.getComposite();
        double tiempoParpadeo = System.currentTimeMillis() / 1000.0;

        for (double[] estrella : estrellas) {
            float brillo = (float) (estrella[2] * (0.6 + 0.4 * Math.sin(tiempoParpadeo * 1.5 + estrella[0])));
            float alpha = opacidad * brillo;
            alpha = Math.max(0, Math.min(1, alpha));
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            int tamano = (brillo > 0.7f) ? 3 : 2;
            g.setColor(Color.WHITE);
            g.fillOval((int) estrella[0], (int) estrella[1], tamano, tamano);

            if (brillo > 0.85f) {
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.4f));
                g.drawLine((int) estrella[0] + 1, (int) estrella[1] - 2,
                        (int) estrella[0] + 1, (int) estrella[1] + 4);
                g.drawLine((int) estrella[0] - 1, (int) estrella[1] + 1,
                        (int) estrella[0] + 3, (int) estrella[1] + 1);
            }
        }
        g.setComposite(original);
    }

    // ============================================================
    // Paisaje de fondo (montañas y árboles en silueta)
    // ============================================================
    private void dibujarPaisaje(Graphics2D g) {
        float factorDia = calcularFactorDia();

        // Montañas lejanas
        Color colorMontanaLejana = interpolarColor(new Color(15, 18, 35), new Color(100, 140, 120), factorDia * 0.5f);
        g.setColor(colorMontanaLejana);
        int[] xM1 = {0, 80, 180, 260, 350, 420, 500, 580, 650, 700, 700, 0};
        int[] yM1 = {580, 520, 490, 530, 480, 510, 470, 520, 500, 560, 700, 700};
        g.fillPolygon(xM1, yM1, xM1.length);

        // Montañas cercanas
        Color colorMontanaCercana = interpolarColor(new Color(10, 12, 28), new Color(60, 90, 70), factorDia * 0.4f);
        g.setColor(colorMontanaCercana);
        int[] xM2 = {0, 100, 200, 300, 400, 500, 600, 700, 700, 0};
        int[] yM2 = {620, 560, 590, 550, 580, 545, 575, 600, 700, 700};
        g.fillPolygon(xM2, yM2, xM2.length);

        // Suelo
        Color colorSuelo = interpolarColor(new Color(8, 10, 22), new Color(45, 70, 50), factorDia * 0.3f);
        g.setColor(colorSuelo);
        g.fillRect(0, 630, ANCHO, 70);

        // Árboles
        Color colorArbol = interpolarColor(new Color(5, 8, 18), new Color(30, 55, 35), factorDia * 0.3f);
        g.setColor(colorArbol);
        dibujarArbol(g, 60, 620, 25);
        dibujarArbol(g, 150, 625, 20);
        dibujarArbol(g, 550, 618, 28);
        dibujarArbol(g, 640, 622, 22);
        dibujarArbol(g, 100, 630, 18);
        dibujarArbol(g, 600, 628, 24);
    }

    private void dibujarArbol(Graphics2D g, int x, int baseY, int tamano) {
        g.fillRect(x - 2, baseY - tamano, 4, tamano);
        int[] xCopa = {x - tamano, x, x + tamano};
        int[] yCopa = {baseY - tamano, baseY - tamano * 3, baseY - tamano};
        g.fillPolygon(xCopa, yCopa, 3);
        int[] xCopa2 = {x - (int)(tamano * 0.8), x, x + (int)(tamano * 0.8)};
        int[] yCopa2 = {baseY - tamano * 2, baseY - (int)(tamano * 3.5), baseY - tamano * 2};
        g.fillPolygon(xCopa2, yCopa2, 3);
    }

    // ============================================================
    // Cara del reloj (marco, marcas y números)
    // ============================================================
    private void dibujarCaraReloj(Graphics2D g) {
        int cx = ANCHO / 2;
        int cy = 300;
        int radioExterior = 200;
        int radioInterior = 185;

        // Sombra
        g.setColor(new Color(0, 0, 0, 60));
        g.fillOval(cx - radioExterior + 5, cy - radioExterior + 8,
                radioExterior * 2, radioExterior * 2);

        // Marco exterior metálico
        GradientPaint gradMarco = new GradientPaint(
                cx - radioExterior, cy - radioExterior, new Color(80, 80, 95),
                cx + radioExterior, cy + radioExterior, new Color(35, 35, 45));
        g.setPaint(gradMarco);
        g.fillOval(cx - radioExterior, cy - radioExterior,
                radioExterior * 2, radioExterior * 2);

        // Borde brillante
        g.setColor(new Color(120, 120, 140));
        g.setStroke(new BasicStroke(2.5f));
        g.drawOval(cx - radioExterior, cy - radioExterior,
                radioExterior * 2, radioExterior * 2);

        // Cara interior
        GradientPaint gradCara = new GradientPaint(
                cx - radioInterior, cy - radioInterior, new Color(35, 38, 55),
                cx + radioInterior, cy + radioInterior, new Color(20, 22, 35));
        g.setPaint(gradCara);
        g.fillOval(cx - radioInterior, cy - radioInterior,
                radioInterior * 2, radioInterior * 2);

        // Anillo decorativo
        g.setColor(new Color(60, 62, 80));
        g.setStroke(new BasicStroke(1f));
        g.drawOval(cx - 175, cy - 175, 350, 350);

        dibujarMarcas(g, cx, cy);
        dibujarNumeros(g, cx, cy);
    }

    private void dibujarMarcas(Graphics2D g, int cx, int cy) {
        int radioExterno = 172;
        for (int i = 0; i < 60; i++) {
            double angulo = Math.toRadians(i * 6 - 90);
            if (i % 5 == 0) {
                int radioInterno = 155;
                g.setColor(new Color(200, 200, 215));
                g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(cx + (int)(radioInterno * Math.cos(angulo)),
                           cy + (int)(radioInterno * Math.sin(angulo)),
                           cx + (int)(radioExterno * Math.cos(angulo)),
                           cy + (int)(radioExterno * Math.sin(angulo)));
            } else {
                int radioInterno = 165;
                g.setColor(new Color(100, 100, 120));
                g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(cx + (int)(radioInterno * Math.cos(angulo)),
                           cy + (int)(radioInterno * Math.sin(angulo)),
                           cx + (int)(radioExterno * Math.cos(angulo)),
                           cy + (int)(radioExterno * Math.sin(angulo)));
            }
        }
    }

    private void dibujarNumeros(Graphics2D g, int cx, int cy) {
        g.setFont(new Font("Serif", Font.BOLD, 28));
        g.setColor(COLOR_NUMEROS);
        int radioNumeros = 140;
        String[] numeros = {"12", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11"};
        FontMetrics fm = g.getFontMetrics();

        for (int i = 0; i < 12; i++) {
            double angulo = Math.toRadians(i * 30 - 90);
            int x = cx + (int)(radioNumeros * Math.cos(angulo));
            int y = cy + (int)(radioNumeros * Math.sin(angulo));
            int anchoTexto = fm.stringWidth(numeros[i]);
            int altoTexto = fm.getAscent();

            g.setColor(new Color(0, 0, 0, 80));
            g.drawString(numeros[i], x - anchoTexto / 2 + 1, y + altoTexto / 2 + 1);
            g.setColor(COLOR_NUMEROS);
            g.drawString(numeros[i], x - anchoTexto / 2, y + altoTexto / 2);
        }

    }

    // ============================================================
    // Manecillas del reloj
    // ============================================================
    private void dibujarManecillas(Graphics2D g) {
        int cx = ANCHO / 2;
        int cy = 300;

        double anguloSeg = Math.toRadians(segundos * 6 - 90);
        double anguloMin = Math.toRadians(minutos * 6 + segundos * 0.1 - 90);
        double anguloHora = Math.toRadians((horas % 12) * 30 + minutos * 0.5 - 90);

        // Sombras
        Composite original = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
        g.setColor(Color.BLACK);
        dibujarManecillaSimple(g, cx + 3, cy + 3, 95, anguloHora, 6f);
        dibujarManecillaSimple(g, cx + 2, cy + 2, 130, anguloMin, 4f);
        g.setComposite(original);

        // Hora (gruesa, corta)
        g.setColor(COLOR_MANECILLA_HORA);
        dibujarManecillaLanza(g, cx, cy, 95, 20, anguloHora, 6f);

        // Minuto (media, larga)
        g.setColor(COLOR_MANECILLA_MINUTO);
        dibujarManecillaLanza(g, cx, cy, 130, 25, anguloMin, 4f);

        // Segundo (delgada, roja, con cola)
        g.setColor(COLOR_MANECILLA_SEGUNDO);
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int xSeg = cx + (int)(145 * Math.cos(anguloSeg));
        int ySeg = cy + (int)(145 * Math.sin(anguloSeg));
        int xCola = cx - (int)(30 * Math.cos(anguloSeg));
        int yCola = cy - (int)(30 * Math.sin(anguloSeg));
        g.drawLine(xCola, yCola, xSeg, ySeg);

        // Centro
        g.setColor(COLOR_CENTRO);
        g.fillOval(cx - 7, cy - 7, 14, 14);
        g.setColor(new Color(180, 40, 40));
        g.fillOval(cx - 4, cy - 4, 8, 8);
        g.setColor(new Color(30, 30, 30));
        g.fillOval(cx - 2, cy - 2, 4, 4);
    }

    private void dibujarManecillaSimple(Graphics2D g, int cx, int cy, int longitud,
                                         double angulo, float grosor) {
        g.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(cx, cy,
                cx + (int)(longitud * Math.cos(angulo)),
                cy + (int)(longitud * Math.sin(angulo)));
    }

    private void dibujarManecillaLanza(Graphics2D g, int cx, int cy, int longitud, int cola,
                                        double angulo, float grosor) {
        double perpAngulo = angulo + Math.PI / 2;
        float mitadGrosor = grosor / 2;

        int xPunta = cx + (int)(longitud * Math.cos(angulo));
        int yPunta = cy + (int)(longitud * Math.sin(angulo));
        int xCola = cx - (int)(cola * Math.cos(angulo));
        int yCola = cy - (int)(cola * Math.sin(angulo));
        int xIzq = cx + (int)(mitadGrosor * Math.cos(perpAngulo));
        int yIzq = cy + (int)(mitadGrosor * Math.sin(perpAngulo));
        int xDer = cx - (int)(mitadGrosor * Math.cos(perpAngulo));
        int yDer = cy - (int)(mitadGrosor * Math.sin(perpAngulo));

        int[] xPoly = {xPunta, xIzq, xCola, xDer};
        int[] yPoly = {yPunta, yIzq, yCola, yDer};
        g.fillPolygon(xPoly, yPoly, 4);

        g.setColor(new Color(255, 255, 255, 40));
        g.setStroke(new BasicStroke(0.5f));
        g.drawPolygon(xPoly, yPoly, 4);
    }

    // ============================================================
    // Texto digital y modo
    // ============================================================
    private void dibujarTextoDigital(Graphics2D g) {
        int cx = ANCHO / 2;
        String horaDigital = String.format("%02d:%02d:%02d", horas, minutos, segundos);
        g.setFont(new Font("Monospaced", Font.BOLD, 18));
        g.setColor(new Color(180, 180, 200, 180));
        FontMetrics fm = g.getFontMetrics();
        int anchoTexto = fm.stringWidth(horaDigital);
        g.drawString(horaDigital, cx - anchoTexto / 2, 545);

        String periodo = (horas < 12) ? "AM" : "PM";
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.setColor(new Color(140, 140, 165, 160));
        g.drawString(periodo, cx + anchoTexto / 2 + 8, 545);
    }

    private void dibujarIndicadorModo(Graphics2D g) {
        if (!esHoraReal()) {
            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            String texto = "⏱ MODO MANUAL";
            FontMetrics fm = g.getFontMetrics();
            int anchoTexto = fm.stringWidth(texto);
            int cx = ANCHO / 2;

            g.setColor(new Color(255, 160, 50, 30));
            g.fillRoundRect(cx - anchoTexto / 2 - 10, 558, anchoTexto + 20, 24, 12, 12);
            g.setColor(new Color(255, 160, 50, 220));
            g.drawString(texto, cx - anchoTexto / 2, 575);
        }
    }

    // ============================================================
    // Utilidades de color
    // ============================================================
    float calcularFactorDia() {
        float horaDecimal = horas + minutos / 60f;
        if (horaDecimal >= 7 && horaDecimal <= 17) return 1f;
        else if (horaDecimal > 5 && horaDecimal < 7) return (horaDecimal - 5) / 2f;
        else if (horaDecimal > 17 && horaDecimal < 19) return (19 - horaDecimal) / 2f;
        else return 0f;
    }

    Color interpolarColor(Color c1, Color c2, float t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(
                Math.max(0, Math.min(255, (int)(c1.getRed() + (c2.getRed() - c1.getRed()) * t))),
                Math.max(0, Math.min(255, (int)(c1.getGreen() + (c2.getGreen() - c1.getGreen()) * t))),
                Math.max(0, Math.min(255, (int)(c1.getBlue() + (c2.getBlue() - c1.getBlue()) * t)))
        );
    }
}
