package com.example.deviner.business;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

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

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Règles du jeu testées avec des DAO en mémoire à la place de SQLite. */
public class JeuServiceImplTest {
    private final List<Niveau> niveaux = Arrays.asList(
            new Niveau(1, 2, 75, 4, 1),
            new Niveau(2, 4, 100, 30, 2));
    private JeuServiceImpl service;
    private Joueur joueur;

    @Before
    public void preparer() {
        service = JeuServiceImpl.getInstance();
        service.initialize(new JoueursEnMemoire(), new NiveauxEnMemoire(), new PartiesEnMemoire());
        joueur = service.connecterJoueur("  Sara ");
    }

    @Test
    public void unNomDejaConnuRetrouveLeMemeJoueur() {
        assertSame(joueur, service.connecterJoueur("sara"));
        assertEquals(1, service.getJoueurs().size());
        assertThrows(IllegalArgumentException.class, () -> service.connecterJoueur("  "));
    }

    @Test
    public void laPartieRespecteLeNiveau() {
        joueur.setNiveauActuel(2);
        Partie partie = service.commencerPartie(joueur, niveaux.get(1));
        assertEquals(4, partie.getVerres().size());
        assertEquals(30, partie.getRotations().size());
        assertTrue(partie.getVerres().contains(partie.getVerrePiece()));
        List<Verre> precedente = null;
        for (int i = 0; i < 30; i++) {
            Rotation rotation = partie.getRotations().get(i);
            assertEquals(i + 1, rotation.getOrder());
            assertNotSame(rotation.getVerres().get(0), rotation.getVerres().get(1));
            assertFalse(rotation.getVerres().equals(precedente));
            precedente = rotation.getVerres();
        }
    }

    @Test
    public void unNiveauVerrouilleNeSeJouePas() {
        assertThrows(IllegalStateException.class,
                () -> service.commencerPartie(joueur, niveaux.get(1)));
    }

    @Test
    public void gagnerDebloqueLeNiveauSuivant() {
        Partie partie = service.commencerPartie(joueur, niveaux.get(0));
        service.jouerTentative(partie, partie.getVerrePiece());
        assertEquals(StatutPartie.GAGNEE, partie.getStatus());
        assertEquals(2, joueur.getNiveauActuel());
    }

    @Test
    public void perdreGardeLeMemeNiveau() {
        Partie partie = service.commencerPartie(joueur, niveaux.get(0));
        service.jouerTentative(partie, mauvaisVerres(partie).get(0));
        assertEquals(StatutPartie.PERDUE, partie.getStatus());
        assertEquals(1, joueur.getNiveauActuel());
        assertThrows(IllegalStateException.class,
                () -> service.jouerTentative(partie, partie.getVerrePiece()));
    }

    @Test
    public void laDeuxiemeTentativePeutGagnerLeDernierNiveau() {
        joueur.setNiveauActuel(2);
        Partie partie = service.commencerPartie(joueur, niveaux.get(1));
        Verre mauvais = mauvaisVerres(partie).get(0);
        service.jouerTentative(partie, mauvais);
        assertEquals(StatutPartie.EN_COURS, partie.getStatus());
        assertEquals(1, service.getTentativesRestantes(partie));
        assertThrows(IllegalArgumentException.class,
                () -> service.jouerTentative(partie, mauvais));

        Tentative seconde = service.jouerTentative(partie, partie.getVerrePiece());
        assertEquals(2, seconde.getNumero());
        assertEquals(StatutPartie.GAGNEE, partie.getStatus());
        assertNull(service.getNiveauSuivant(partie));
        assertEquals(2, joueur.getNiveauActuel());
    }

    @Test
    public void laReussiteIgnoreLesPartiesNonTerminees() {
        Partie gagnee = service.commencerPartie(joueur, niveaux.get(0));
        service.jouerTentative(gagnee, gagnee.getVerrePiece());
        Partie perdue = service.commencerPartie(joueur, niveaux.get(0));
        service.jouerTentative(perdue, mauvaisVerres(perdue).get(0));
        service.commencerPartie(joueur, niveaux.get(0));
        List<Partie> historique = service.getHistorique(joueur);
        assertEquals(3, historique.size());
        assertEquals(1, service.compterVictoires(historique));
        assertEquals(50, service.calculerReussite(historique));
    }

    @Test
    public void lesReglesRefusentUnNiveauInvalide() {
        ReglesJeu.verifierNiveau(new Niveau(1, 5, 75, 4, 4));
        for (Niveau invalide : Arrays.asList(new Niveau(1, 1, 75, 4, 1),
                new Niveau(1, 6, 75, 4, 1), new Niveau(1, 3, 75, 4, 3))) {
            assertThrows(IllegalArgumentException.class,
                    () -> ReglesJeu.verifierNiveau(invalide));
        }
    }

    @Test
    public void lesReglesRefusentUnePieceOuUneRotationHorsDeLaPartie() {
        Partie partie = service.commencerPartie(joueur, niveaux.get(0));
        Partie autre = service.commencerPartie(joueur, niveaux.get(0));
        Verre piece = partie.getVerrePiece();
        partie.setVerrePiece(autre.getVerres().get(0));
        assertThrows(IllegalArgumentException.class, () -> ReglesJeu.verifierPartie(partie));

        partie.setVerrePiece(piece);
        ReglesJeu.verifierPartie(partie);
        new Rotation(5, partie.getVerres().get(0), autre.getVerres().get(0));
        assertThrows(IllegalArgumentException.class, () -> ReglesJeu.verifierPartie(partie));
    }

    private List<Verre> mauvaisVerres(Partie partie) {
        List<Verre> verres = new ArrayList<>(partie.getVerres());
        verres.remove(partie.getVerrePiece());
        return verres;
    }

    private static final class JoueursEnMemoire implements JoueurDao {
        private final List<Joueur> joueurs = new ArrayList<>();

        @Override
        public long insert(Joueur joueur) {
            joueurs.add(joueur);
            joueur.setId(joueurs.size());
            return joueur.getId();
        }

        @Override
        public Joueur getById(long id) {
            return joueurs.get((int) id - 1);
        }

        @Override
        public Joueur getByNom(String nom) {
            for (Joueur joueur : joueurs) {
                if (joueur.getNom().equalsIgnoreCase(nom)) return joueur;
            }
            return null;
        }

        @Override
        public List<Joueur> getAll() {
            return joueurs;
        }

        @Override
        public boolean update(Joueur joueur) {
            return true;
        }
    }

    private final class NiveauxEnMemoire implements NiveauDao {
        @Override
        public Niveau getByNumero(int numero) {
            return numero <= niveaux.size() ? niveaux.get(numero - 1) : null;
        }

        @Override
        public List<Niveau> getAll() {
            return niveaux;
        }
    }

    private static final class PartiesEnMemoire implements PartieDao {
        private final List<Partie> parties = new ArrayList<>();

        @Override
        public long insert(Partie partie) {
            parties.add(partie);
            partie.setId(parties.size());
            return partie.getId();
        }

        @Override
        public List<Partie> getByJoueur(Joueur joueur) {
            return new ArrayList<>(parties);
        }

        @Override
        public long insertTentative(Tentative tentative) {
            return 1;
        }
    }
}
