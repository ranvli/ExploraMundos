package capaInterfaz;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.ImageIcon;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;

final class VistaTablero extends JPanel {
    private final JLayeredPane tablero;
    private final ImageIcon fondo;

    VistaTablero(JLayeredPane tablero, ImageIcon fondo) {
        this.tablero = tablero;
        this.fondo = fondo;
        Dimension dimensiones = tablero.getPreferredSize();
        tablero.setSize(dimensiones);
        setPreferredSize(dimensiones);
        setBackground(new Color(24, 21, 19));
        setFocusable(false);
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        super.paintComponent(graficos);
        double escala = Math.min((double) getWidth() / tablero.getWidth(),
                (double) getHeight() / tablero.getHeight());
        Graphics2D lienzo = (Graphics2D) graficos.create();
        lienzo.translate((getWidth() - tablero.getWidth() * escala) / 2,
                (getHeight() - tablero.getHeight() * escala) / 2);
        lienzo.scale(escala, escala);
        lienzo.clipRect(0, 0, tablero.getWidth(), tablero.getHeight());
        lienzo.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        int anchoBaldosa = fondo.getIconWidth();
        int altoBaldosa = fondo.getIconHeight();
        for (int y = 0; y < tablero.getHeight(); y += altoBaldosa) {
            for (int x = 0; x < tablero.getWidth(); x += anchoBaldosa) {
                fondo.paintIcon(this, lienzo, x, y);
            }
        }
        tablero.printAll(lienzo);
        lienzo.dispose();
    }
}
