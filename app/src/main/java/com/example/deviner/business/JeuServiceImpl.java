package com.example.deviner.business;

import com.example.deviner.model.Joueur;
import com.example.deviner.model.Niveau;
import com.example.deviner.model.Partie;
import com.example.deviner.model.Rotation;
import com.example.deviner.model.StatutPartie;
import com.example.deviner.model.Tentative;
import com.example.deviner.model.Verre;
import com.example.deviner.persistence.dao.JoueurDao;
import com.example.deviner.persistence.dao.NiveauDao;
import com.example.deviner.persistence.dao.PartieDao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

public final class JeuServiceImpl implements JeuService {
    private static volatile JeuServiceImpl instance;

    private final Random hasard = new Random();
    private JoueurDao joueurDao;
    private NiveauDao niveauDao;
    private PartieDao partieDao;

    private JeuServiceImpl() {
    }

    public static JeuServiceImpl getInstance() {
        if (instance == null) {
            synchronized (JeuServiceImpl.class) {
                if (instance == null) {
                    instance = new JeuServiceImpl();
                }
            }
        }
        return instance;
    }

    public void initialize(JoueurDao joueurDao, NiveauDao niveauDao, PartieDao partieDao) {
        this.joueurDao = joueurDao;
        this.niveauDao = niveauDao;
        this.partieDao = partieDao;
    }

    @Override
    public List<Joueur> getJoueurs() {
        return joueurDao.getAll();
    }

    @Override
    public Joueur getJoueur(long id) {
        return joueurDao.getById(id);
    }

    @Override
    public Joueur connecterJoueur(String nom) {
        String propre = nom == null ? "" : nom.trim();
        if (propre.isEmpty()) {
            throw new IllegalArgumentException("Le nom du joueur est obligatoire");
        }
        Joueur joueur = joueurDao.getByNom(propre);
        if (joueur == null) {
            joueur = new Joueur(0, propre, ReglesJeu.NIVEAU_DE_DEPART);
            joueurDao.insert(joueur);
        }
        return joueur;
    }

    @Override
    public List<Niveau> getNiveaux() {
        return niveauDao.getAll();
    }

    @Override
    public Niveau getNiveau(int numero) {
        return niveauDao.getByNumero(numero);
    }

    @Override
    public boolean estDebloque(Joueur joueur, Niveau niveau) {
        return niveau.getNiveau() <= joueur.getNiveauActuel();
    }

    @Override
    public Niveau getNiveauSuivant(Partie partie) {
        return niveauDao.getByNumero(partie.getNiveau().getNiveau() + 1);
    }

    @Override
    public Partie commencerPartie(Joueur joueur, Niveau niveau) {
        if (!estDebloque(joueur, niveau)) {
            throw new IllegalStateException("Ce niveau n'est pas encore débloqué");
        }
        ReglesJeu.verifierNiveau(niveau);
        Partie partie = new Partie(joueur, niveau, new Date(), StatutPartie.EN_COURS);
        List<Verre> verres = new ArrayList<>();
        for (int num = 1; num <= niveau.getNbrVerre(); num++) {
            verres.add(new Verre(num));
        }
        partie.setVerres(verres);
        partie.setVerrePiece(verres.get(hasard.nextInt(verres.size())));
        melanger(partie);
        ReglesJeu.verifierPartie(partie);
        partieDao.insert(partie);
        joueur.getParties().add(partie);
        return partie;
    }

    /** Tire des paires au hasard, sans refaire deux fois de suite le même échange. */
    private void melanger(Partie partie) {
        List<Verre> verres = partie.getVerres();
        int nombre = verres.size();
        int precedentA = -1;
        int precedentB = -1;
        for (int ordre = 1; ordre <= partie.getNiveau().getNbrRotation(); ordre++) {
            int a;
            int b;
            do {
                int x = hasard.nextInt(nombre);
                int y = (x + 1 + hasard.nextInt(nombre - 1)) % nombre;
                a = Math.min(x, y);
                b = Math.max(x, y);
            } while (nombre > 2 && a == precedentA && b == precedentB);
            new Rotation(ordre, verres.get(a), verres.get(b));
            precedentA = a;
            precedentB = b;
        }
    }

    @Override
    public Tentative jouerTentative(Partie partie, Verre verre) {
        if (partie.getStatus() != StatutPartie.EN_COURS) {
            throw new IllegalStateException("La partie est terminée");
        }
        if (verre.getPartie() != partie) {
            throw new IllegalArgumentException("Ce verre n'est pas dans la partie");
        }
        if (!verre.getTentatives().isEmpty()) {
            throw new IllegalArgumentException("Ce verre a déjà été choisi");
        }
        int numero = partie.getTentatives().size() + 1;
        Tentative tentative = new Tentative(0, numero, new Date(), verre);
        if (verre == partie.getVerrePiece()) {
            partie.setStatus(StatutPartie.GAGNEE);
        } else if (getTentativesRestantes(partie) == 0) {
            partie.setStatus(StatutPartie.PERDUE);
        }
        partieDao.insertTentative(tentative);
        if (partie.getStatus() == StatutPartie.GAGNEE) {
            debloquerNiveauSuivant(partie);
        }
        return tentative;
    }

    private void debloquerNiveauSuivant(Partie partie) {
        Joueur joueur = partie.getJoueur();
        Niveau suivant = getNiveauSuivant(partie);
        if (suivant != null && suivant.getNiveau() > joueur.getNiveauActuel()) {
            joueur.setNiveauActuel(suivant.getNiveau());
            joueurDao.update(joueur);
        }
    }

    @Override
    public int getTentativesRestantes(Partie partie) {
        return partie.getNiveau().getNbrTentative() - partie.getTentatives().size();
    }

    @Override
    public List<Partie> getHistorique(Joueur joueur) {
        List<Partie> parties = partieDao.getByJoueur(joueur);
        joueur.setParties(parties);
        return parties;
    }

    @Override
    public int compterVictoires(List<Partie> parties) {
        return compter(parties, StatutPartie.GAGNEE);
    }

    @Override
    public int calculerReussite(List<Partie> parties) {
        int gagnees = compter(parties, StatutPartie.GAGNEE);
        int terminees = gagnees + compter(parties, StatutPartie.PERDUE);
        return terminees == 0 ? 0 : Math.round(100f * gagnees / terminees);
    }

    private int compter(List<Partie> parties, StatutPartie statut) {
        int total = 0;
        for (Partie partie : parties) {
            if (partie.getStatus() == statut) total++;
        }
        return total;
    }
}
