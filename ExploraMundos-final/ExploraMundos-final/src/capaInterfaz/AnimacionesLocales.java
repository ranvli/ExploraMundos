package capaInterfaz;

import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.Timer;

final class AnimacionesLocales {
    private static final Rectangle RECORTE_AVATAR = new Rectangle(12, 0, 49, 63);
    private static final Rectangle RECORTE_EFECTO = new Rectangle(0, 0, 64, 64);
    private static final BufferedImage AVATAR = cargaHoja("ha.png");
    private static final Icon[] ABAJO = fotogramas(AVATAR, RECORTE_AVATAR, 0, 20);
    private static final Icon[] DERECHA = fotogramas(AVATAR, RECORTE_AVATAR, 3 * 16 + 8, 20);
    private static final Icon[] ARRIBA = fotogramas(AVATAR, RECORTE_AVATAR, 7 * 16, 20);
    private static final Icon[] IZQUIERDA = fotogramas(AVATAR, RECORTE_AVATAR, 10 * 16 + 8, 20);
    static final Icon[] SALTO = fotogramas(cargaHoja("teleport.png"), RECORTE_EFECTO, 0, 31);
    static final Icon[] DIAMANTE = fotogramas(cargaHoja("agarra-diam.png"), RECORTE_EFECTO, 0, 28);
    static final Icon[] BOMBA = fotogramas(cargaHoja("bomb_anim.png"), RECORTE_EFECTO, 0, 14);

    private final Map<JLabel, Animacion> activas = new HashMap<>();
    private final Timer reloj = new Timer(16, evento -> actualiza());
    private final Runnable repinta;

    AnimacionesLocales(Runnable repinta) {
        this.repinta = repinta;
    }

    static Icon[] caminata(int dx, int dy) {
        if (dy < 0) return ARRIBA;
        if (dy > 0) return ABAJO;
        return dx < 0 ? IZQUIERDA : DERECHA;
    }

    void reproduce(JLabel pieza, Icon[] cuadros, int milisegundos, Point destino, Icon reposo) {
        long ahora = System.nanoTime();
        Animacion anterior = activas.get(pieza);
        long inicioCiclo = anterior != null && anterior.cuadros == cuadros ? anterior.inicioCiclo : ahora;
        Animacion animacion = new Animacion(pieza, cuadros, milisegundos, destino, reposo, ahora, inicioCiclo);
        activas.put(pieza, animacion);
        animacion.pinta(ahora);
        repinta.run();
        reloj.start();
    }

    void cancela(JLabel pieza) {
        activas.remove(pieza);
        if (activas.isEmpty()) {
            reloj.stop();
        }
    }

    void detiene() {
        reloj.stop();
        activas.clear();
    }

    private void actualiza() {
        long ahora = System.nanoTime();
        activas.values().removeIf(animacion -> animacion.pinta(ahora));
        repinta.run();
        if (activas.isEmpty()) {
            reloj.stop();
        }
    }

    private static BufferedImage cargaHoja(String archivo) {
        try {
            return ImageIO.read(AnimacionesLocales.class.getResource("/Imagenes/" + archivo));
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo leer la hoja de sprites " + archivo, ex);
        }
    }

    private static Icon[] fotogramas(BufferedImage hoja, Rectangle recorte, int primero, int cantidad) {
        int columnas = hoja.getWidth() / 64;
        Icon[] cuadros = new Icon[cantidad];
        for (int i = 0; i < cantidad; i++) {
            int indice = primero + i;
            int x = indice % columnas * 64 + recorte.x;
            int y = indice / columnas * 64 + recorte.y;
            BufferedImage imagen = new BufferedImage(45, 60, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graficos = imagen.createGraphics();
            int alto = recorte == RECORTE_EFECTO ? 45 : 60;
            graficos.drawImage(hoja, 0, 60 - alto, 45, 60,
                    x, y, x + recorte.width, y + recorte.height, null);
            graficos.dispose();
            cuadros[i] = new ImageIcon(imagen);
        }
        return cuadros;
    }

    private static final class Animacion {
        private final JLabel pieza;
        private final Icon[] cuadros;
        private final long duracion;
        private final Point origen;
        private final Point destino;
        private final Icon reposo;
        private final long inicio;
        private final long inicioCiclo;

        Animacion(JLabel pieza, Icon[] cuadros, int milisegundos, Point destino, Icon reposo,
                long inicio, long inicioCiclo) {
            this.pieza = pieza;
            this.cuadros = cuadros;
            this.duracion = TimeUnit.MILLISECONDS.toNanos(milisegundos);
            this.origen = pieza.getLocation();
            this.destino = destino;
            this.reposo = reposo;
            this.inicio = inicio;
            this.inicioCiclo = inicioCiclo;
        }

        boolean pinta(long ahora) {
            long transcurrido = ahora - inicio;
            if (transcurrido >= duracion) {
                if (reposo == null) {
                    Container tablero = pieza.getParent();
                    Rectangle area = pieza.getBounds();
                    tablero.remove(pieza);
                    tablero.repaint(area.x, area.y, area.width, area.height);
                } else {
                    pieza.setLocation(destino);
                    pieza.setIcon(reposo);
                }
                return true;
            }
            double avance = (double) transcurrido / duracion;
            int x = origen.x + (int) Math.round((destino.x - origen.x) * avance);
            int y = origen.y + (int) Math.round((destino.y - origen.y) * avance);
            int cuadro = (int) (((ahora - inicioCiclo) % duracion) * cuadros.length / duracion);
            pieza.setLocation(x, y);
            pieza.setIcon(cuadros[cuadro]);
            return false;
        }
    }
}
