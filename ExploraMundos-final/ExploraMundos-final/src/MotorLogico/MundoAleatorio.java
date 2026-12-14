package MotorLogico;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

public final class MundoAleatorio {
    private static final int ANCHO = 9;
    private static final int ALTO = 7;
    private static final int PIEDRAS = 9;
    private static final int BOMBAS = 7;
    private static final int DIAMANTES = 6;
    private static final int[] PASOS = { -1, 0, 1, 0, -1 };

    private final int[][] mapa;
    private final int[][] premios;
    private final int[][] configuracion;

    public MundoAleatorio(Random azar) {
        this(azar, ANCHO);
    }

    public MundoAleatorio(Random azar, int anchoPantalla, int altoPantalla) {
        this(azar, columnasParaPantalla(anchoPantalla, altoPantalla));
    }

    private static int columnasParaPantalla(int anchoPantalla, int altoPantalla) {
        int altoTablero = Math.max(1, altoPantalla - 110);
        long columnas = Math.round((ALTO + 1) * 60.0 * anchoPantalla / (45.0 * altoTablero)) - 1;
        return (int) Math.max(5, Math.min(32, columnas));
    }

    private MundoAleatorio(Random azar, int ancho) {
        int area = ancho * ALTO;
        int maxPiedras = Math.round((float) PIEDRAS * area / (ANCHO * ALTO));
        mapa = new int[ancho][ALTO];
        premios = new int[ancho][ALTO];

        List<Point> celdas = new ArrayList<>(area - 1);
        for (int x = 0; x < ancho; x++) {
            for (int y = 0; y < ALTO; y++) {
                if (x != 0 || y != 0) {
                    celdas.add(new Point(x, y));
                }
            }
        }
        Collections.shuffle(celdas, azar);

        int colocadas = 0;
        for (Point celda : celdas) {
            mapa[celda.x][celda.y] = 3;
            if (celdasAlcanzables() == area - colocadas - 1) {
                if (++colocadas == maxPiedras) {
                    break;
                }
            } else {
                mapa[celda.x][celda.y] = 0;
            }
        }

        celdas.removeIf(celda -> mapa[celda.x][celda.y] == 3);
        for (Point celda : celdas.subList(0, BOMBAS)) {
            mapa[celda.x][celda.y] = 1;
        }
        for (Point celda : celdas.subList(BOMBAS, BOMBAS + DIAMANTES)) {
            mapa[celda.x][celda.y] = 2;
            premios[celda.x][celda.y] = 200 * (1 + azar.nextInt(5));
        }

        // Conserva el formato usado por el editor y los mundos de la entrega.
        int movidas = Math.max(140, 2 * (area - colocadas - 1) + DIAMANTES + BOMBAS);
        configuracion = new int[][] {
            {3, 300, movidas, 1 + azar.nextInt(5), 40, 44, 1, 0},
            new int[8]
        };
    }

    public int[][] getMapa() {
        return mapa;
    }

    public int[][] getPremios() {
        return premios;
    }

    public int[][] getConfiguracion() {
        return configuracion;
    }

    private int celdasAlcanzables() {
        int ancho = mapa.length;
        boolean[][] visitada = new boolean[ancho][ALTO];
        Deque<Point> pendientes = new ArrayDeque<>();
        pendientes.add(new Point(0, 0));
        visitada[0][0] = true;
        int alcance = 1;
        while (!pendientes.isEmpty()) {
            Point actual = pendientes.remove();
            for (int i = 0; i < 4; i++) {
                int x = actual.x + PASOS[i];
                int y = actual.y + PASOS[i + 1];
                if (x >= 0 && x < ancho && y >= 0 && y < ALTO && !visitada[x][y] && mapa[x][y] != 3) {
                    visitada[x][y] = true;
                    pendientes.add(new Point(x, y));
                    alcance++;
                }
            }
        }
        return alcance;
    }
}
