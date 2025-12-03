/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package juegoso;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * GamePanel: panel que mantiene un BufferedImage (canvas) donde se dibuja El
 * panel expone el Graphics2D del buffer para que FrmJuego (el scheduler) haga
 * Dibujar/Borrar directamente sobre el buffer (como Canvas en Delphi).
 */
public class GamePanel extends JPanel {

    private final BufferedImage buffer;
    private final Graphics2D bufferG;

    public boolean leftPressed = false;     //izq
    public boolean rightPressed = false;    //der
    public boolean spacePressed = false;    //disparo

    public boolean upPressed = false;    //arriba
    public boolean downPressed = false;  //abajjo

    public GamePanel(int width, int height) {
        setPreferredSize(new Dimension(width, height));
        setDoubleBuffered(true);

        buffer = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        bufferG = buffer.createGraphics();

        // Inicializar fondo negro (o el color que quieras)
        bufferG.setColor(Color.BLACK);
        bufferG.fillRect(0, 0, width, height);

        setupKeyBindings();
    }

    /**
     * Devuelve el Graphics2D del buffer para dibujar (Dibujar/Borrar)
     */
    public Graphics2D getBufferGraphics() {
        return bufferG;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Solo dibujamos el buffer (no alteramos la cola aquí)
        g.drawImage(buffer, 0, 0, null);
    }

    private void setupKeyBindings() {
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        // LEFT pressed/released
        im.put(KeyStroke.getKeyStroke("pressed LEFT"), "left_pressed");
        am.put("left_pressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                leftPressed = true;
            }
        });
        im.put(KeyStroke.getKeyStroke("released LEFT"), "left_released");
        am.put("left_released", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                leftPressed = false;
            }
        });

        // RIGHT pressed/released
        im.put(KeyStroke.getKeyStroke("pressed RIGHT"), "right_pressed");
        am.put("right_pressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                rightPressed = true;
            }
        });
        im.put(KeyStroke.getKeyStroke("released RIGHT"), "right_released");
        am.put("right_released", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                rightPressed = false;
            }
        });

        // SPACE pressed/released
        im.put(KeyStroke.getKeyStroke("pressed SPACE"), "space_pressed");
        am.put("space_pressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                spacePressed = true;
            }
        });
        im.put(KeyStroke.getKeyStroke("released SPACE"), "space_released");
        am.put("space_released", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                spacePressed = false;
            }
        });
        // UP pressed
        im.put(KeyStroke.getKeyStroke("pressed UP"), "up_pressed");
        am.put("up_pressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                upPressed = true;
            }
        });

        // UP released
        im.put(KeyStroke.getKeyStroke("released UP"), "up_released");
        am.put("up_released", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                upPressed = false;
            }
        });

        // DOWN pressed
        im.put(KeyStroke.getKeyStroke("pressed DOWN"), "down_pressed");
        am.put("down_pressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                downPressed = true;
            }
        });

        // DOWN released
        im.put(KeyStroke.getKeyStroke("released DOWN"), "down_released");
        am.put("down_released", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                downPressed = false;
            }
        });
    }
}
