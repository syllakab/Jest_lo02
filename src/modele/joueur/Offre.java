package modele.joueur;

import modele.carte.Carte;
import java.io.Serializable;
import java.util.*;

/**
 * Offre d'un joueur (2 cartes : une cachée, une visible).
 */
public class Offre implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private Carte carteFaceCachee;
    private Carte carteFaceVisible;
    
    public Offre() {}
    
    public void setCarteFaceCachee(Carte carte) {
        if (carte != null) carte.setFaceVisible(false);
        this.carteFaceCachee = carte;
    }
    
    public void setCarteFaceVisible(Carte carte) {
        if (carte != null) carte.setFaceVisible(true);
        this.carteFaceVisible = carte;
    }
    
    public Carte getCarteFaceCachee() { return carteFaceCachee; }
    public Carte getCarteFaceVisible() { return carteFaceVisible; }
    
    public boolean estComplete() {
        return carteFaceCachee != null && carteFaceVisible != null;
    }
    
    public Carte prendreCarteFaceCachee() {
        Carte c = carteFaceCachee;
        carteFaceCachee = null;
        if (c != null) c.setFaceVisible(true);
        return c;
    }
    
    public Carte prendreCarteFaceVisible() {
        Carte c = carteFaceVisible;
        carteFaceVisible = null;
        return c;
    }
    
    public Carte prendreCarteRestante() {
        if (carteFaceCachee != null) return prendreCarteFaceCachee();
        return prendreCarteFaceVisible();
    }
    
    public List<Carte> getCartes() {
        List<Carte> cartes = new ArrayList<>();
        cartes.add(carteFaceCachee);
        cartes.add(carteFaceVisible);
        return cartes;
    }
    
    public void vider() {
        carteFaceCachee = null;
        carteFaceVisible = null;
    }
    
    @Override
    public String toString() {
        String cachee = (carteFaceCachee != null) ? "???" : "(vide)";
        String visible = (carteFaceVisible != null) ? carteFaceVisible.getAffichage() : "(vide)";
        return "[" + cachee + " | " + visible + "]";
    }
}
