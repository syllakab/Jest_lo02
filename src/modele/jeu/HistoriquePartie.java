package modele.jeu;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Historique des étapes d'une partie de Jest.
 * Enregistre uniquement les actions importantes.
 * 
 * @author Équipe LO02
 * @version 1.0
 */
public class HistoriquePartie implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /** Liste des messages de l'historique */
    private final List<String> etapes;
    
    public HistoriquePartie() {
        this.etapes = new ArrayList<>();
    }
    
    /**
     * Ajoute une étape à l'historique.
     */
    public void ajouter(String message) {
        etapes.add(message);
    }
    
    /**
     * @return la liste des étapes
     */
    public List<String> getEtapes() {
        return new ArrayList<>(etapes);
    }
    
    public int taille() {
        return etapes.size();
    }
}
