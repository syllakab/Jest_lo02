package modele.jeu;

import modele.carte.*;
import modele.joueur.*;
import modele.score.*;
import modele.strategie.*;
import modele.variante.*;
import java.io.*;
import java.util.*;

/**
 * Moteur principal du jeu Jest.
 * 
 * @author Équipe LO02
 * @version 1.0
 */
public class MoteurJeu {
    
    private EtatJeu etat;
    private final List<ObservateurJeu> observateurs;
    private VisiteurScore visiteurScore;
    private VarianteJeu variante;
    
    public MoteurJeu() {
        this.etat = new EtatJeu();
        this.observateurs = new ArrayList<>();
        this.visiteurScore = new VisiteurScoreStandard();
        this.variante = new VarianteStandard();
    }
    
    public void ajouterObservateur(ObservateurJeu obs) { 
        observateurs.add(obs); 
    }
    
    private void notifier(EvenementJeu evt) {
        // Enregistrer les étapes importantes dans l'historique
        if (estEtapeImportante(evt.getType())) {
            etat.ajouterEtape(evt.getMessage());
        }
        for (ObservateurJeu obs : observateurs) {
            obs.surEvenementJeu(evt);
        }
    }
    
    private boolean estEtapeImportante(EvenementJeu.Type type) {
        // Seulement les actions de jeu, pas les événements système
        return type == EvenementJeu.Type.PARTIE_DEMARREE 
            || type == EvenementJeu.Type.MANCHE_DEMARREE
            || type == EvenementJeu.Type.OFFRE_CREEE
            || type == EvenementJeu.Type.CARTE_PRISE
            || type == EvenementJeu.Type.MANCHE_TERMINEE;
    }
    
    public void setVariante(VarianteJeu v) { 
        this.variante = v; 
        this.etat.setNomVariante(v.getNom());
    }
    
    public void initialiser(List<Joueur> joueurs, boolean extensions) {
        if (joueurs.size() < 3 || joueurs.size() > 4) {
            throw new IllegalArgumentException("3 ou 4 joueurs requis");
        }
        
        etat = new EtatJeu();
        etat.setJoueurs(joueurs);
        etat.setExtensionsActivees(extensions);
        etat.setNomVariante(variante.getNom());
        
        Pioche pioche = extensions ? new PiocheEtendue(joueurs.size()) : new Pioche(joueurs.size());
        etat.setPioche(pioche);
        etat.setTrophees(pioche.getTrophees());
        
        notifier(new EvenementJeu(EvenementJeu.Type.PARTIE_DEMARREE, null, 
            "Partie initialisée avec " + joueurs.size() + " joueurs"));
    }
    
    public void demarrer() {
        notifier(new EvenementJeu(EvenementJeu.Type.PARTIE_DEMARREE, null, "=== DÉBUT DE LA PARTIE ==="));
        
        StringBuilder sb = new StringBuilder("Trophées : ");
        for (Carte t : etat.getTrophees()) {
            sb.append(t.getAffichage()).append(" ");
        }
        notifier(new EvenementJeu(EvenementJeu.Type.INFO, null, sb.toString()));
        
        demarrerNouvelleManche();
    }
    
    public void demarrerNouvelleManche() {
        etat.mancheSuivante();
        etat.setPhaseActuelle(PhaseJeu.DISTRIBUTION);
        etat.reinitialiserStatutTousJoueurs();
        
        notifier(new EvenementJeu(EvenementJeu.Type.MANCHE_DEMARREE, null, 
            "=== MANCHE " + etat.getMancheActuelle() + " ==="));
        
        distribuerCartes();
        etat.setPhaseActuelle(PhaseJeu.CREATION_OFFRES);
    }
    
    private void distribuerCartes() {
        List<Joueur> joueurs = etat.getJoueurs();
        Pioche pioche = etat.getPioche();
        
        if (etat.getMancheActuelle() > 1) {
            List<Carte> restantes = new ArrayList<>();
            for (Joueur j : joueurs) {
                Carte c = j.getOffre().prendreCarteRestante();
                if (c != null) restantes.add(c);
                j.getOffre().vider();
            }
            
            for (int i = 0; i < joueurs.size() && !pioche.estVide(); i++) {
                Carte c = pioche.piocher();
                if (c != null) restantes.add(c);
            }
            
            Collections.shuffle(restantes);
            for (int i = 0; i < restantes.size(); i++) {
                joueurs.get(i % joueurs.size()).ajouterALaMain(restantes.get(i));
            }
        } else {
            for (Joueur j : joueurs) {
                j.setMain(pioche.piocher(2));
            }
        }
        
        notifier(new EvenementJeu(EvenementJeu.Type.CARTES_DISTRIBUEES, null, "Cartes distribuées"));
    }
    
    public void creerOffre(Joueur joueur, Carte carteFaceCachee) {
        joueur.creerOffre(carteFaceCachee);
        
        notifier(new EvenementJeu(EvenementJeu.Type.OFFRE_CREEE, joueur, 
            joueur.getNom() + " a créé son offre : " + joueur.getOffre()));
        
        boolean toutesCreees = etat.getJoueurs().stream()
            .allMatch(j -> j.getOffre().estComplete());
        
        if (toutesCreees) {
            demarrerPhasePrise();
        }
    }
    
    private void demarrerPhasePrise() {
        etat.setPhaseActuelle(PhaseJeu.PRISE_CARTES);
        variante.auDebutManche(etat);
        
        int premier = variante.determinerPremierJoueur(etat);
        etat.setIndexJoueurActuel(premier);
        
        notifier(new EvenementJeu(EvenementJeu.Type.PHASE_PRISE_DEMARREE, etat.getJoueurActuel(),
            "Phase de prise - " + etat.getJoueurActuel().getNom() + " joue en premier"));
    }
    
    public void prendreCarte(Joueur preneur, Joueur cible, boolean prendreFaceVisible) {
        Carte prise = prendreFaceVisible ? 
            cible.getOffre().prendreCarteFaceVisible() : 
            cible.getOffre().prendreCarteFaceCachee();
        
        preneur.ajouterAuJest(prise);
        preneur.setAPrisCarte(true);
        
        notifier(new EvenementJeu(EvenementJeu.Type.CARTE_PRISE, preneur,
            preneur.getNom() + " prend " + prise.getAffichage() + " de " + cible.getNom()));
        
        determinerProchainJoueur(cible);
    }
    
    private void determinerProchainJoueur(Joueur cible) {
        List<Joueur> restants = etat.getJoueursNAyantPasPris();
        
        if (restants.isEmpty()) {
            terminerManche();
            return;
        }
        
        int prochain = variante.determinerJoueurSuivant(etat, cible);
        etat.setIndexJoueurActuel(prochain);
        
        notifier(new EvenementJeu(EvenementJeu.Type.TOUR_CHANGE, etat.getJoueurActuel(),
            "C'est au tour de " + etat.getJoueurActuel().getNom()));
    }
    
    private void terminerManche() {
        etat.setPhaseActuelle(PhaseJeu.FIN_MANCHE);
        notifier(new EvenementJeu(EvenementJeu.Type.MANCHE_TERMINEE, null, 
            "Fin de la manche " + etat.getMancheActuelle()));
        
        if (etat.getPioche().estVide()) {
            for (Joueur j : etat.getJoueurs()) {
                Carte restante = j.getOffre().prendreCarteRestante();
                if (restante != null) j.ajouterAuJest(restante);
            }
            terminerPartie();
        } else {
            demarrerNouvelleManche();
        }
    }
    
    private void terminerPartie() {
        etat.setPhaseActuelle(PhaseJeu.ATTRIBUTION_TROPHEES);
        notifier(new EvenementJeu(EvenementJeu.Type.INFO, null, "=== FIN DE LA PARTIE ==="));
        
        for (Joueur j : etat.getJoueurs()) {
            j.revelerJest();
        }
        
        variante.attribuerTrophees(etat, visiteurScore);
        notifier(new EvenementJeu(EvenementJeu.Type.TROPHEES_ATTRIBUES, null, "Trophées attribués"));
        
        calculerScoresFinaux();
        
        etat.terminerPartie();
        notifier(new EvenementJeu(EvenementJeu.Type.PARTIE_TERMINEE, null, "Partie terminée"));
    }
    
    private void calculerScoresFinaux() {
        List<Joueur> joueurs = etat.getJoueurs();
        Map<Joueur, Integer> scores = new HashMap<>();
        
        for (Joueur j : joueurs) {
            scores.put(j, j.calculerScore(visiteurScore));
        }
        
        joueurs.sort((j1, j2) -> scores.get(j2).compareTo(scores.get(j1)));
        
        StringBuilder sb = new StringBuilder("\n=== SCORES FINAUX ===\n");
        for (Joueur j : joueurs) {
            sb.append(j.getNom()).append(" : ").append(scores.get(j)).append(" points\n");
        }
        sb.append("\nGagnant : ").append(joueurs.get(0).getNom()).append(" !");
        
        notifier(new EvenementJeu(EvenementJeu.Type.SCORES_CALCULES, joueurs.get(0), sb.toString()));
    }
    
    public EtatJeu getEtat() { return etat; }
    public VisiteurScore getVisiteurScore() { return visiteurScore; }
    public HistoriquePartie getHistorique() { return etat.getHistorique(); }
    
    public void sauvegarderPartie(String nomFichier) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(nomFichier))) {
            out.writeObject(etat);
        }
        for (ObservateurJeu obs : observateurs) {
            obs.surEvenementJeu(new EvenementJeu(EvenementJeu.Type.PARTIE_SAUVEGARDEE, null, 
                "Partie sauvegardée dans " + nomFichier));
        }
    }
    
    public void chargerPartie(String nomFichier) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(nomFichier))) {
            etat = (EtatJeu) in.readObject();
            
            etat.setPioche(etat.getExtensionsActivees() ? 
                new PiocheEtendue(etat.getNombreJoueurs()) : 
                new Pioche(etat.getNombreJoueurs()));
            
            for (Joueur j : etat.getJoueurs()) {
                if (j.estVirtuel() && j.getStrategie() == null) {
                    String nomStrategie = j.getNomStrategie();
                    if ("Agressive".equals(nomStrategie)) {
                        j.setStrategie(new StrategieAgressive());
                    } else {
                        j.setStrategie(new StrategieSimple());
                    }
                }
            }
            
            String nomVariante = etat.getNomVariante();
            if ("Ordre Aléatoire".equals(nomVariante)) {
                variante = new VarianteOrdreAleatoire();
            } else if ("Jeu Ouvert".equals(nomVariante)) {
                variante = new VarianteJeuOuvert();
            } else {
                variante = new VarianteStandard();
            }
        }
        for (ObservateurJeu obs : observateurs) {
            obs.surEvenementJeu(new EvenementJeu(EvenementJeu.Type.PARTIE_CHARGEE, null, 
                "Partie chargée depuis " + nomFichier));
        }
    }
}
