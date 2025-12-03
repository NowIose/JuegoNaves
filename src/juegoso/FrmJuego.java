/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package juegoso;

import java.awt.Color;
import java.awt.Graphics2D;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Color;

/**
 * FrmJuego: ventana principal. Aquí vive el planificador RR y la lógica del
 * juego. Dibuja y borra directamente sobre el buffer del GamePanel (como en
 * Delphi).
 */
public class FrmJuego extends javax.swing.JFrame {

    private GamePanel gamePanel;
    private Cola cola;
    private PCB user;
    private javax.swing.Timer timer;
    private Graphics2D bufG;  // graphics del buffer obtenido desde GamePanel

    // Estado (0 = en juego)
    private int estado = 0;

    private int balasActivas = 0;
    private final int MAX_BALAS = 9;

    private int vidas = 3;   //VIDAS

    public FrmJuego() {
        super("Juego SO - Demo");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        iniciarJuego();
        pack();
        setLocationRelativeTo(null);
    }

    private void iniciarJuego() {
        // Configuración del canvas
        final int W = 800;
        final int H = 600;

        // Crear cola y usuario / objetos
        cola = new Cola();

        user = new PCB();
        user.tipo = PCB.Tipo.BALAU;
        user.ancho = 30;
        user.alto = 30;
        user.x = W / 2 - user.ancho / 2;
        user.y = H - user.alto - 30;
        user.color = 0x00FF00; // verde

        // Panel (buffer)
        gamePanel = new GamePanel(W, H);
        setContentPane(gamePanel);

        // Obtener Graphics2D del buffer
        bufG = gamePanel.getBufferGraphics();

        // DIBUJAR usuario 
        Dibujar(user);

        //LInea limite navaUser
        int limite = H / 2;
        bufG.setColor(Color.GRAY);
        bufG.drawLine(0, limite, W, limite);

        /*  // Crear una nave enemiga
        PCB nave = new PCB();
        nave.tipo = PCB.Tipo.NAVE;
        nave.ancho = 30;
        nave.alto = 30;
        nave.x = W / 2 - nave.ancho / 2;
        nave.y = 40;
        nave.color = 0xFF0000; // rojo
        nave.retardo = 20;     // ms
        nave.actualizarHora();
        Dibujar(nave);
        cola.meter(nave);*/
        // NAVE 1 arriba horizontal pid = 1
        PCB nave1 = new PCB();
        nave1.pid = 1;
        nave1.tipo = PCB.Tipo.NAVE;
        nave1.ancho = 30;
        nave1.alto = 30;
        nave1.x = W / 2 - nave1.ancho / 2;
        nave1.y = 40;
        nave1.dirX = 1;     // mover derecha
        nave1.dirY = 0;     // no vertical
        nave1.color = 0xFF0000;
        nave1.retardo = 20;
        nave1.actualizarHora();
        Dibujar(nave1);
        cola.meter(nave1);

// NAVE 2 izquierda vertical pid = 2
        PCB nave2 = new PCB();
        nave2.pid = 2;
        nave2.tipo = PCB.Tipo.NAVE;
        nave2.ancho = 30;
        nave2.alto = 30;
        nave2.x = 40;       // borde izquierdo
        nave2.y = 100;
        nave2.dirX = 0;
        nave2.dirY = 1;     // bajar
        nave2.color = 0x00FF00;
        nave2.retardo = 25;
        nave2.actualizarHora();
        Dibujar(nave2);
        cola.meter(nave2);

// NAVE 3 derecha vertical pid = 3
        PCB nave3 = new PCB();
        nave3.pid = 3;
        nave3.tipo = PCB.Tipo.NAVE;
        nave3.ancho = 30;
        nave3.alto = 30;
        nave3.x = W - 60;    // borde derecho
        nave3.y = 100;
        nave3.dirX = 0;
        nave3.dirY = 1;      // bajar
        nave3.color = 0xFFFF00;
        nave3.retardo = 25;
        nave3.actualizarHora();
        Dibujar(nave3);
        cola.meter(nave3);
        // Timer (bucle del juego) -> 10 ms tick (~100 FPS)
        timer = new javax.swing.Timer(8, e -> cicloJuego());
        timer.start();
    }

    private void Borrar(PCB p) {
        bufG.setColor(Color.BLACK);
        bufG.fillRect(p.x, p.y, p.ancho, p.alto);
    }

    private void Dibujar(PCB p) {
        bufG.setColor(new Color(p.color));
        bufG.fillRect(p.x, p.y, p.ancho, p.alto);
    }
    // Leer los booleans de GamePanel y ejecutar acciones

    private void leerTeclas() {

        int limite = gamePanel.getHeight() / 2; // coordenada Y de la línea
        int Linea = limite - user.alto;
        int Piso = gamePanel.getHeight() - user.alto - 10;
        if (gamePanel.leftPressed) {
            // mover con borrado/dibujo como en Delphi
            Borrar(user);
            user.x -= 5;
            if (user.x < 0) {
                user.x = 0;
            }
            Dibujar(user);
        }

        if (gamePanel.rightPressed) {
            Borrar(user);
            user.x += 5;
            if (user.x + user.ancho > gamePanel.getWidth()) {
                user.x = gamePanel.getWidth() - user.ancho;
            }
            Dibujar(user);
        }
        // SUBIR
        if (gamePanel.upPressed) {
            Borrar(user);
            user.y -= 5;
            if (user.y < Linea + user.alto) {
                user.y = Linea + user.alto;   // ← límite superior
            }
            Dibujar(user);
        }

        // BAJAR
        if (gamePanel.downPressed) {
            Borrar(user);
            user.y += 5;
            if (user.y > Piso) {
                user.y = Piso;   //  límite inferior
            }
            Dibujar(user);
        }
        if (gamePanel.spacePressed) {
            if (balasActivas < MAX_BALAS) {
                crearBala(0);     // recta
                crearBala(-1);    // diagonal izquierda (crearBala(-3);)
                crearBala(1);     // diagonal derecha (crearBala(3); )
            }
            gamePanel.spacePressed = false;
        }

        /* if (gamePanel.spacePressed) {
          
            PCB b = new PCB();
            b.tipo = PCB.Tipo.BALAU;
            b.ancho = 4;
            b.alto = 4;
            b.color = 0x0000FF; // azul
            b.x = user.x + (user.ancho - b.ancho) / 2;
            b.y = user.y - b.alto;
            b.retardo = 5;
            b.actualizarHora();

            // dibujar bala una vez y meterla
            Dibujar(b);
            cola.meter(b);
            // diprro por frame
            gamePanel.spacePressed = false;
        }*/
    }

    //para varias balas
    private void crearBala(int modo) {

        int velocidadBalas = 6;
        if (balasActivas >= MAX_BALAS) {
            return;
        }

        PCB b = new PCB();
        b.tipo = PCB.Tipo.BALAU;
        b.ancho = 5;
        b.alto = 10;
        b.color = 0x00AAFF;

        b.x = user.x + (user.ancho - b.ancho) / 2;
        b.y = user.y - b.alto;
        /*
        b.dx = dx;
        b.dy = -8; // la velocidad hacia arriba
         */
        // modo de disparo:
        // 0 = arriba
        // -1 = izquierda
        // 1 = derecha
        if (modo == 0) {        // ARRIBA
            b.dx = 0;
            b.dy = -8;

        } else if (modo == -1) { // IZQUIERDA
            b.dx = -8;
            b.dy = 0;           // NO sube

            b.y = user.y + user.alto / 2 - b.alto / 2; // centrada en Y

        } else if (modo == 1) {  // DERECHA
            b.dx = 8;
            b.dy = 0;           // NO sube

            b.y = user.y + user.alto / 2 - b.alto / 2; // centrada en Y
        }
        b.retardo = 15;
        b.actualizarHora();

        Dibujar(b);
        cola.meter(b);

        balasActivas++;
    }
    // Bucle principal: leer teclas, planificador, repintar buffer

    private void cicloJuego() {
        if (estado != 0) {
            return;
        }

        leerTeclas();
        /*
        leerTeclas();
        planificador();

        // pintar buffer en pantalla (invoca paintComponent -> dibuja buffer)
        gamePanel.repaint();*/
        // PROCESA MUCHOS PCBs POR TICK
        for (int i = 0; i < 15; i++) {   // el planificador procesara mas pcbs para que los frames no colapsen
            if (!cola.vacia()) {
                planificador();
            }
        }

        gamePanel.repaint();

    }
    // Planificador RR

    private void planificador() {
        if (cola.vacia()) {
            return;
        }

        PCB prun;
        try {
            prun = cola.sacar();
        } catch (RuntimeException ex) {
            return;
        }

        long ahora = System.currentTimeMillis();
        if (prun.hora + prun.retardo > ahora) {
            // aún no toca: reencolar
            cola.meter(prun);
            return;
        } else {
            switch (prun.tipo) {
                case NAVE ->
                    moverNave(prun);
                case BALAN ->
                    moverBalaN(prun);
                case BALAU ->
                    moverBalaU(prun);
            }
        }
    }
    // mover nave: borrar, mover, dibujar, actualizar hora y reencolar

    private void moverNave(PCB p) {
        Borrar(p);
        /* p.x -= 5;
        if (p.x < 0) {
            p.x = gamePanel.getWidth() - p.ancho;
        }
        Dibujar(p);
        p.actualizarHora();
        cola.meter(p);

        // La nave dispara a veces (ejemplo probabilístico)
        if ((int) (Math.random() * 25) == 0) {
            PCB b = new PCB();
            b.tipo = PCB.Tipo.BALAN;
            b.ancho = 6;
            b.alto = 6;
            b.color = 0x0000FD; // negro
            b.x = p.x + (p.ancho - b.ancho) / 2;
            b.y = p.y + p.alto + 2;
            b.retardo = 8;
            b.actualizarHora();
            Dibujar(b);
            cola.meter(b);
        }*/
        Borrar(p);

        switch (p.pid) {
            case 1 -> { // NAVE 1: movimiento horizontal arriba, dispara hacia abajo
                // velocidad horizontal (ajusta si quieres más lento/rápido)
                p.x += 7 * p.dirX;

                if (p.x <= 0) {
                    p.dirX = 1;
                }
                if (p.x + p.ancho >= gamePanel.getWidth()) {
                    p.dirX = -1;
                }

                Dibujar(p);
                p.actualizarHora();
                cola.meter(p);

                // disparo probabilístico (ajusta la probabilidad)
                dispararAbajo(p);
            }

            case 2 -> { // NAVE 2: izquierda, movimiento vertical, dispara a la derecha
                p.y += 6 * p.dirY;

                if (p.y <= 40) {
                    p.dirY = 1;
                }
                if (p.y + p.alto >= gamePanel.getHeight()) {
                    p.dirY = -1;
                }

                Dibujar(p);
                p.actualizarHora();
                cola.meter(p);

                dispararDerecha(p);
            }

            case 3 -> { // NAVE 3: derecha, movimiento vertical, dispara a la izquierda
                p.y += 6 * p.dirY;

                if (p.y <= 40) {
                    p.dirY = 1;
                }
                if (p.y + p.alto >= gamePanel.getHeight()) {
                    p.dirY = -1;
                }

                Dibujar(p);
                p.actualizarHora();
                cola.meter(p);

                dispararIzquierda(p);
            }

            default -> {
                // fallback: comportamiento horizontal por si creas más naves sin pid explícito
                p.x += 5 * p.dirX;
                if (p.x <= 0) {
                    p.dirX = 1;
                }
                if (p.x + p.ancho >= gamePanel.getWidth()) {
                    p.dirX = -1;
                }
                Dibujar(p);
                p.actualizarHora();
                cola.meter(p);
            }
        }
    }

    //DISPARPS
    private void dispararAbajo(PCB p) {
        if (Math.random() < 0.05) {
            PCB b = new PCB();
            b.tipo = PCB.Tipo.BALAN;
            b.ancho = 6;
            b.alto = 10;
            b.color = 0xFFFFFF;
            b.x = p.x + p.ancho / 2;
            b.y = p.y + p.alto + 5;
            b.dx = 0;
            b.dy = 6;  // baja
            b.retardo = 5;
            b.actualizarHora();

            Dibujar(b);
            cola.meter(b);
        }
    }

    private void dispararDerecha(PCB p) {
        if (Math.random() < 0.05) {
            PCB b = new PCB();
            b.tipo = PCB.Tipo.BALAN;
            b.ancho = 6;
            b.alto = 6;
            b.color = 0x00FFAA;
            b.x = p.x + p.ancho + 4;
            b.y = p.y + p.alto / 2;
            b.dx = 6;
            b.dy = 0;
            b.retardo = 5;
            b.actualizarHora();
            Dibujar(b);
            cola.meter(b);
        }
    }

    private void dispararIzquierda(PCB p) {
        if (Math.random() < 0.05) {
            PCB b = new PCB();
            b.tipo = PCB.Tipo.BALAN;
            b.ancho = 6;
            b.alto = 6;
            b.color = 0xAA00FF;
            b.x = p.x - 6;
            b.y = p.y + p.alto / 2;
            b.dx = -6;
            b.dy = 0;
            b.retardo = 5;
            b.actualizarHora();
            Dibujar(b);
            cola.meter(b);
        }
    }

    // bala enemiga baja
    private void moverBalaN(PCB p) {
        Borrar(p);

        // mover usando dx/dy (soporta balas que bajan, o que van horizontalmente)
        p.x += p.dx;
        p.y += p.dy;

        // colisión con el jugador
        if (colision(p, user)) {
            vidas--;
            Borrar(p);
            /*if (vidas <= 0) {
                estado = -1; // GAME OVER
                System.out.println("GAME OVER");
            }*/
            if (vidas <= 0) {
                estado = -1;
                mostrarGameOver();
                return;
            }
            return; // no reencolar la bala
        }

        // si aún está dentro del área, la redibujamos y reencolamos
        if (p.y >= 0 && p.y <= gamePanel.getHeight() && p.x >= 0 && p.x <= gamePanel.getWidth()) {
            Dibujar(p);
            p.actualizarHora();
            cola.meter(p);
        } else {
            // fuera de pantalla -> simplemente descartamos
        }
    }

    // bala usuario sube
    private void moverBalaU(PCB p) {
        Borrar(p);

        p.x += p.dx;
        p.y += p.dy;

        // eliminr cunado salga
        if (p.y < 0 || p.x < 0 || p.x > gamePanel.getWidth()) {
            balasActivas--;
            return;
        }

        //colision
        int n = cola.length();
        for (int i = 0; i < n; i++) {
            PCB obj = cola.sacar();

            if (obj.tipo == PCB.Tipo.NAVE) {
                if (colision(p, obj)) {
                    // borrar nave
                    Borrar(obj);

                    // borrar bala
                    Borrar(p);

                    balasActivas--;

                    // NO LA REENCOLAMOS
                    // Tampoco reencolamos nave → está destruida
                    return; // terminamos, no dibujar ni meter bala
                }
            }

            cola.meter(obj);
        }

        Dibujar(p);
        p.actualizarHora();
        cola.meter(p); // si sale de pantalla -> no se reencola
    }

    /////////////////COLISIONES
    
    private boolean colision(PCB a, PCB b) {
        return a.x < b.x + b.ancho
                && a.x + a.ancho > b.x
                && a.y < b.y + b.alto
                && a.y + a.alto > b.y;
    }

    //MEJORANDO VISUALES
    private void mostrarGameOver() {
        timer.stop();   // detener juego

        int opcion = javax.swing.JOptionPane.showOptionDialog(
                this,
                "¡GAME OVER!\n¿Deseas volver a jugar?",
                "Fin del juego",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.INFORMATION_MESSAGE,
                null,
                new String[]{"Reiniciar", "Salir"},
                "Reiniciar"
        );

        if (opcion == 0) {
            reiniciarJuego();
        } else {
            System.exit(0);
        }

    }

    private void reiniciarJuego() {
        getContentPane().removeAll();
        cola = new Cola();
        vidas = 3;
        balasActivas = 0;
        estado = 0;
        iniciarJuego();
        revalidate();
        repaint();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 816, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 505, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        SwingUtilities.invokeLater(() -> {
            FrmJuego f = new FrmJuego();

            f.setVisible(true);
        });
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
