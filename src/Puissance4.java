import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.io.*;


public class Puissance4 extends JFrame {
    private Puis4 model;
    private JButton[] colonneBoutons;
    private JLabel[][] grilleLabels;
    private JLabel statutLabel;
    private JButton btnNouvellePartie, btnParametres, btnMode2Joueurs;
    private JPanel gridPanel, topPanel;
    private boolean mode2Joueurs = false;
    private int joueurActuel = Puis4.JOUEUR;

    private int nbColonnes = 7;
    private int nbLignes = 6;
    private int niveauJeu = 1;

    public Puissance4() {
        super("Puissance 4");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 800);
        setLayout(new BorderLayout());

        initJeu();
        setVisible(true);

    }

    private void activerBoutons() {
        for (JButton btn : colonneBoutons) {
            btn.setEnabled(true);
        }
    }

    private void desactiverBoutons() {
        for (JButton btn : colonneBoutons) {
            btn.setEnabled(false);
        }
    }

    private void initJeu() {
        this.model = new Puis4(nbColonnes, nbLignes, niveauJeu);
        model.addPropertyChangeListener(new Puissance4Listener(this));

        getContentPane().removeAll();


        if (getJMenuBar() == null) {
            setJMenuBar(creerMenuBar());
        }


        topPanel = new JPanel(new GridLayout(1, nbColonnes));
        colonneBoutons = new JButton[nbColonnes];

        for (int i = 0; i < nbColonnes; i++) {
            final int col = i;
            colonneBoutons[i] = new JButton("jouer");
            colonneBoutons[i].addActionListener(e -> jouerTour(col));
            topPanel.add(colonneBoutons[i]);
        }
        add(topPanel, BorderLayout.NORTH);


        gridPanel = new JPanel(new GridLayout(nbLignes, nbColonnes));
        grilleLabels = new JLabel[nbLignes][nbColonnes];

        for (int lig = 0; lig < nbLignes; lig++) {
            for (int col = 0; col < nbColonnes; col++) {
                grilleLabels[lig][col] = new JLabel(" ", SwingConstants.CENTER);
                grilleLabels[lig][col].setOpaque(true);
                grilleLabels[lig][col].setBackground(Color.WHITE);
                grilleLabels[lig][col].setBorder(BorderFactory.createLineBorder(Color.BLACK));
                gridPanel.add(grilleLabels[lig][col]);
            }
        }
        add(gridPanel, BorderLayout.CENTER);


        statutLabel = new JLabel("C'est au tour du Joueur 1 (Rouge)", SwingConstants.CENTER);

        JPanel bottomPanel = new JPanel(new GridLayout(2, 1));
        bottomPanel.add(statutLabel);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3));
        btnNouvellePartie = new JButton("Nouvelle Partie");
        btnNouvellePartie.addActionListener(e -> nouvellePartie());
        buttonPanel.add(btnNouvellePartie);

        btnParametres = new JButton("Paramètres");
        btnParametres.addActionListener(e -> ouvrirParametres());
        buttonPanel.add(btnParametres);

        btnMode2Joueurs = new JButton("Mode 2 Joueurs");
        btnMode2Joueurs.addActionListener(e -> basculerMode2Joueurs());
        buttonPanel.add(btnMode2Joueurs);

        bottomPanel.add(buttonPanel);
        add(bottomPanel, BorderLayout.SOUTH);

        revalidate();
        repaint();
    }

    private JMenuBar creerMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Options");

        JMenuItem itemNouvellePartie = new JMenuItem("Nouvelle Partie");
        itemNouvellePartie.addActionListener(e -> nouvellePartie());
        menu.add(itemNouvellePartie);

        JMenuItem itemParametres = new JMenuItem("Paramètres");
        itemParametres.addActionListener(e -> ouvrirParametres());
        menu.add(itemParametres);

        menuBar.add(menu);
        return menuBar;
    }

    private void jouerTour(int col) {
        if (!model.estPossibleJouer(col)) {
            statutLabel.setText("Colonne pleine !");
            return;
        }

        if (mode2Joueurs) {
            if (joueurActuel == Puis4.JOUEUR) {
                model.joueurJoue(col);
            } else {
                model.progJoue(col);
            }

            mettreAJourGrille();
            if (verifierFinDePartie()) return;

            desactiverBoutons();
            ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
            scheduler.schedule(() -> {
                joueurActuel = -joueurActuel;
                statutLabel.setText(joueurActuel == Puis4.JOUEUR ? "C'est au tour du Joueur 1 (Rouge)" : "C'est au tour du Joueur 2 (Bleu)");
                activerBoutons();
            }, 500, TimeUnit.MILLISECONDS);
        } else {
            model.joueurJoue(col);
            mettreAJourGrille();
            if (verifierFinDePartie()) return;

            int colIA = model.progJoue();
            mettreAJourGrille();
            verifierFinDePartie();
        }
    }

    private boolean verifierFinDePartie() {
        if (model.estJoueurGagne()) {
            statutLabel.setText("Le Joueur 1 (Rouge) gagne !");
            desactiverBoutons();
            return true;
        } else if (model.estProgGagne()) {
            statutLabel.setText(mode2Joueurs ? "Le Joueur 2 (Bleu) gagne !" : "L'IA gagne !");
            desactiverBoutons();
            return true;
        } else if (model.estTermine()) {
            statutLabel.setText("Match nul !");
            return true;
        }
        return false;
    }

    public void mettreAJourGrille() {
        for (int lig = 0; lig < nbLignes; lig++) {
            for (int col = 0; col < nbColonnes; col++) {
                int pion = model.getPion(col, nbLignes - 1 - lig);
                if (pion == Puis4.JOUEUR) {
                    grilleLabels[lig][col].setBackground(Color.RED);
                } else if (pion == Puis4.PROG) {
                    grilleLabels[lig][col].setBackground(mode2Joueurs ? Color.BLUE : Color.YELLOW);
                } else {
                    grilleLabels[lig][col].setBackground(Color.WHITE);
                }
            }
        }
    }

    private void nouvellePartie() {
        model.nouveauJeu();
        statutLabel.setText("C'est au tour du Joueur 1 (Rouge)");
        joueurActuel = Puis4.JOUEUR;
        mettreAJourGrille();
        activerBoutons();
    }

    private void ouvrirParametres() {
        JTextField txtCols = new JTextField(String.valueOf(nbColonnes));
        JTextField txtLignes = new JTextField(String.valueOf(nbLignes));
        String[] niveaux = {"1", "2", "3"};
        JComboBox<String> comboNiveau = new JComboBox<>(niveaux);
        comboNiveau.setSelectedIndex(niveauJeu - 1);

        JPanel panel = new JPanel(new GridLayout(3, 2));
        panel.add(new JLabel("Colonnes:"));
        panel.add(txtCols);
        panel.add(new JLabel("Lignes:"));
        panel.add(txtLignes);
        panel.add(new JLabel("Niveau de l'IA:"));
        panel.add(comboNiveau);

        int result = JOptionPane.showConfirmDialog(this, panel, "Paramètres", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            nbColonnes = Integer.parseInt(txtCols.getText());
            nbLignes = Integer.parseInt(txtLignes.getText());
            niveauJeu = Integer.parseInt((String) comboNiveau.getSelectedItem());
            initJeu();
        }
    }

    private void basculerMode2Joueurs() {
        mode2Joueurs = !mode2Joueurs;
        btnMode2Joueurs.setText(mode2Joueurs ? "Mode VS IA" : "Mode 2 Joueurs");
        nouvellePartie();
    }

    public static void main(String[] args) {
        new Puissance4();

    }
}