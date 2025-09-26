package solitariogui;

/**
 *
 * @author Deniz
 */
public class Movimiento {
    public enum TipoMovimiento {
        WASTE_TO_TABLEAU,
        WASTE_TO_FOUNDATION,
        TABLEAU_TO_TABLEAU,
        TABLEAU_TO_FOUNDATION,
        DRAW_CARDS,
        RELOAD_DRAW_PILE
    }
    
    private TipoMovimiento tipo;
    private int origen;
    private int destino;
    private CartaInglesa carta; 
    private int cantidadCartasMovidas; 
    private boolean cartaVolteada; 
    
    private boolean wasteVacioAntes;
    private CartaInglesa cartaWasteAntes;
    private boolean drawVacioAntes;
    
    public Movimiento(TipoMovimiento tipo, int origen, int destino, CartaInglesa carta) {
        this.tipo = tipo;
        this.origen = origen;
        this.destino = destino;
        this.carta = carta;
        this.cartaVolteada = false;
        this.cantidadCartasMovidas = 1;
    }
    
    public Movimiento(TipoMovimiento tipo, int origen, int destino, CartaInglesa carta, int cantidad) {
        this.tipo = tipo;
        this.origen = origen;
        this.destino = destino;
        this.carta = carta; 
        this.cantidadCartasMovidas = cantidad;
        this.cartaVolteada = false;
    }
    
    public Movimiento(TipoMovimiento tipo, boolean wasteVacio, CartaInglesa cartaWaste, boolean drawVacio) {
        this.tipo = tipo;
        this.wasteVacioAntes = wasteVacio;
        this.cartaWasteAntes = cartaWaste;
        this.drawVacioAntes = drawVacio;
    }
    
    public TipoMovimiento getTipo() { 
        return tipo; 
    }
    
    public int getOrigen() {
        return origen;
    }
    
    public int getDestino() {
        return destino; 
    }
    
    public CartaInglesa getCarta() {
        return carta;
    }
    
    public int getCantidadCartasMovidas() {
        return cantidadCartasMovidas;
    }
    
    public boolean isCartaVolteada() {
        return cartaVolteada;
    }
    public void setCartaVolteada(boolean cartaVolteada) {
        this.cartaVolteada = cartaVolteada;
    }
    
    public boolean isWasteVacioAntes() {
        return wasteVacioAntes;
    }
    
    public CartaInglesa getCartaWasteAntes() {
        return cartaWasteAntes;
    }
    
    public boolean isDrawVacioAntes() {
        return drawVacioAntes;
    }
    
}
