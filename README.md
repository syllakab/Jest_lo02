# Jest - Jeu de Cartes

## Structure du projet
```
src/
├── ApplicationJest.java          # Point d'entrée
├── controleur/
│   └── ControleurJeu.java        # Contrôleur MVC
├── modele/
│   ├── carte/
│   │   ├── Carte.java            # Interface carte
│   │   ├── CarteCouleur.java     # Carte de couleur (As, 2, 3, 4)
│   │   ├── CarteJoker.java       # Le Joker
│   │   ├── CarteDouble.java      # Extension: carte Double
│   │   ├── CarteJokerColore.java # Extension: Joker Coloré
│   │   ├── Pioche.java           # Gestion du paquet
│   │   ├── PiocheEtendue.java    # Pioche avec extensions
│   │   ├── Couleur.java          # Enum des couleurs
│   │   ├── ConditionTrophee.java # Conditions des trophées
│   │   └── ContexteJest.java     # Contexte pour calcul score
│   ├── joueur/
│   │   ├── Joueur.java           # Classe joueur
│   │   └── Offre.java            # Offre de cartes
│   ├── jeu/
│   │   ├── MoteurJeu.java        # Moteur principal
│   │   ├── EtatJeu.java          # État de la partie
│   │   ├── PhaseJeu.java         # Phases du jeu
│   │   ├── EvenementJeu.java     # Événements
│   │   ├── TypeEvenement.java    # Types d'événements
│   │   └── ObservateurJeu.java   # Interface Observer
│   ├── score/
│   │   ├── VisiteurScore.java    # Interface Visitor
│   │   └── VisiteurScoreStandard.java
│   ├── strategie/
│   │   ├── StrategieJoueur.java  # Interface Strategy
│   │   ├── StrategieSimple.java  # IA simple
│   │   └── StrategieAgressive.java
│   └── variante/
│       ├── VarianteJeu.java      # Interface variante
│       ├── VarianteStandard.java # Règles standard
│       ├── VarianteOrdreAleatoire.java
│       └── VarianteJeuOuvert.java
└── vue/
    └── VueConsole.java           # Interface console
```

## Compilation et exécution

```bash
cd src
javac -encoding UTF-8 $(find . -name "*.java")
java ApplicationJest
```

Ou sous Windows :
```cmd
cd src
dir /s /B *.java > sources.txt
javac -encoding UTF-8 @sources.txt
java ApplicationJest
```

## Sauvegarde et chargement

### Sauvegarder une partie
- Pendant votre tour, tapez **S** au lieu d'un numéro
- La partie est sauvegardée dans `sauvegarde.jest`

### Charger une partie
- Menu principal → Option 2 "Charger une partie"
- Entrez le nom du fichier ou appuyez sur Entrée pour `sauvegarde.jest`

## Design Patterns utilisés

1. **Strategy** : `StrategieJoueur` avec `StrategieSimple` et `StrategieAgressive`
2. **Visitor** : `VisiteurScore` pour le calcul extensible des scores
3. **Observer** : `ObservateurJeu` pour la notification MVC

## Variantes disponibles

1. **Standard** : Règles de base du Jest
2. **Ordre Aléatoire** : L'ordre de jeu est aléatoire
3. **Jeu Ouvert** : Toutes les cartes sont visibles

## Extensions

- **CarteDouble** : Double la valeur de la plus haute carte de sa couleur
- **JokerColoré** : Joker qui prend la couleur la plus avantageuse

## Règles de scoring

| Carte | Valeur |
|-------|--------|
| ♠ Pique | +valeur |
| ♣ Trèfle | +valeur |
| ♦ Carreau | -valeur |
| ♥ Coeur | Dépend du Joker |
| Joker (sans ♥) | +4 |
| As seul de sa couleur | 5 |
| Paire noire (♠+♣) | +2 bonus |
