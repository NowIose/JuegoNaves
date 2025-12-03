/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package juegoso;

/**
 *
 * @author Usuario
 */
public class Cola {
       private final int MAX = 200;
    private PCB[] v;
    private int frente;  // índice del primer elemento válido
    private int ultimo;  // índice del último elemento válido
    private int length;  // cantidad de elementos

    public Cola() {
        v = new PCB[MAX];
        frente = 0;
        ultimo = -1;
        length = 0;
    }

    public int length() {
        return length;
    }

    public boolean vacia() {
        return length == 0;
    }

    public void meter(PCB p) {
        if (length == MAX) throw new RuntimeException("Cola llena");
        ultimo = (ultimo + 1) % MAX;
        v[ultimo] = p;
        length++;
    }

    public PCB sacar() {
        if (length == 0) throw new RuntimeException("Cola vacia");
        PCB p = v[frente];
        v[frente] = null;               // limpieza importante
        frente = (frente + 1) % MAX;
        length--;
        return p;
    }

    // Métodos auxiliares (útiles si quieres inspeccionar sin modificar la cola)
    public PCB getElementAt(int idx) { return v[idx]; }
    public int getFrenteIndex() { return frente; }
    public int getMax() { return MAX; }
}
