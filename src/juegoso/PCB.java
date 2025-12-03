/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package juegoso;

/**
 *
 * @author Usuario
 */
public class PCB {

    public enum Tipo {
        NAVE, BALAU, BALAN
    }

    public int pid;
    public Tipo tipo;
    public int x, y;
    public int ancho, alto;
    public int color;     // RGB int (ej: 0xFF0000)
    public long hora;     // System.currentTimeMillis()
    public long retardo;  // ms

    public int dirY = 1;   // para mover verticalmente
    public int dirX = 1; // 1 derecha, -1 izquierda
    
    public int dx = 0;   // velocidad horizontal
    public int dy = 0;
    

    public PCB() {
    }

    public PCB(int pid, Tipo tipo, int x, int y, int ancho, int alto, int color, long retardo) {
        this.pid = pid;
        this.tipo = tipo;
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.color = color;
        this.hora = System.currentTimeMillis();
        this.retardo = retardo;
    }

    public void actualizarHora() {
        this.hora = System.currentTimeMillis();
    }
    
    
}
