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

    private final int[][] mapa = new int[ANCHO][ALTO];
    private final int[][] premios = new int[ANCHO][ALTO];
    private final int[][] configuracion;

    public MundoAleatorio(Random azar) {
        List<Point> celdas = new ArrayList<>(ANCHO * ALTO - 1);
        for (int x = 0; x < ANCHO; x++) {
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
            if (celdasAlcanzables() == ANCHO * ALTO - colocadas - 1) {
                if (++colocadas == PIEDRAS) {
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
        configuracion = new int[][] {
            {3, 300, 140, 1 + azar.nextInt(5), 40, 44, 1, 0},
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
        boolean[][] visitada = new boolean[ANCHO][ALTO];
        Deque<Point> pendientes = new ArrayDeque<>();
        pendientes.add(new Point(0, 0));
        visitada[0][0] = true;
        int alcance = 1;
        while (!pendientes.isEmpty()) {
            Point actual = pendientes.remove();
            for (int i = 0; i < 4; i++) {
                int x = actual.x + PASOS[i];
                int y = actual.y + PASOS[i + 1];
                if (x >= 0 && x < ANCHO && y >= 0 && y < ALTO && !visitada[x][y] && mapa[x][y] != 3) {
                    visitada[x][y] = true;
                    pendientes.add(new Point(x, y));
                    alcance++;
                }
            }
        }
        return alcance;
    }
}
