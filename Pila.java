package solitariogui;

/**
 *
 * @author Deniz
 */
public class Pila<T> {
    private int tope = -1;
    private T[] pila;

    public Pila(int size) {
        pila = (T[]) new Object[size];
        this.tope = -1;
    }

    public void push(T dato) {
        if (isFull()) {
            System.out.println("Desbordamiento.");
        } else {
            tope++;
            pila[tope] = dato;
        }
    }

    public T pop() {
        T dato = null;
        if (isEmpty()) {
            System.out.println("SubDesabordamiento.");
            return null;
        } else {
            dato = pila[tope];
            tope--;
            return dato;
        }
    }

    public boolean isEmpty() {
        return tope == -1;
    }

    public boolean isFull() {
        return tope == pila.length - 1;
    }

    public T peek() {
        return pila[tope];
    }
}
