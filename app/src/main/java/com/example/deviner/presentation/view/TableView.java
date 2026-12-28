package com.example.deviner.presentation.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

import com.example.deviner.R;
import com.example.deviner.model.Partie;
import com.example.deviner.model.Rotation;
import com.example.deviner.model.Verre;

import java.util.List;

/**
 * Table de jeu : montre la pièce, joue les rotations de la partie, puis laisse choisir un verre.
 * Le temps avance image par image, donc le mélange se met en pause quand l'écran est masqué.
 */
public final class TableView extends View {
    public interface Listener {
        void onMelangeCommence();

        void onChoixPossible();

        void onVerreChoisi(Verre verre);

        void onRevelationTerminee();
    }

    private enum Etape { REPOS, ATTENTE, MONTRER, CACHER, MELANGE, CHOIX, REVELER, VERITE }

    private static final long IMAGE_MAX_MS = 40;
    private static final long ATTENTE_MS = 450;
    private static final long MONTRER_MS = 1700;
    private static final long CACHER_MS = 550;
    private static final long REVELER_MS = 1150;
    private static final long VERITE_MS = 1000;
    private static final float LEVEE_MS = 320f;

    /** Le verre est dessiné dans un repère local : 100 de large, 125 de haut, base en y = 0. */
    private static final float LARGEUR = 100f;
    private static final float HAUTEUR = 125f;

    private final Paint corps = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dessus = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bande = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bord = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ombre = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lumiere = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint piece = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tranche = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gravure = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path formeCorps = new Path();
    private final Path formeBande = new Path();
    private final RectF ovale = new RectF();

    private Listener listener;
    private Partie partie;
    private List<Rotation> rotations;
    private Etape etape = Etape.REPOS;
    private long tempsEtape;
    private long derniereImage;
    private long dureeRotation;
    private int indexRotation;
    private boolean trouve;
    private boolean veriteDemandee;
    private float tourPiece;

    private int nombre = 3;
    private int indexPiece = 1;
    /** Position (0 = gauche) de chaque verre, indexée par num - 1. */
    private int[] positions = {0, 1, 2};
    private float[] levees = {0, 1, 0};
    private boolean[] leves = {false, true, false};

    public TableView(Context context, AttributeSet attrs) {
        super(context, attrs);
        int laque = context.getColor(R.color.laque);
        int laqueSombre = context.getColor(R.color.laque_sombre);
        int laqueClaire = context.getColor(R.color.laque_claire);
        int ivoire = context.getColor(R.color.ivoire);
        int laiton = context.getColor(R.color.laiton);
        int laitonSombre = context.getColor(R.color.laiton_sombre);

        corps.setShader(new LinearGradient(-50, 0, 50, 0,
                new int[]{laqueSombre, laque, laqueClaire, laque, laqueSombre},
                new float[]{0f, .22f, .36f, .62f, 1f}, Shader.TileMode.CLAMP));
        dessus.setShader(new LinearGradient(-37, 0, 37, 0, laqueClaire, laque,
                Shader.TileMode.CLAMP));
        bande.setShader(new LinearGradient(-50, 0, 50, 0,
                new int[]{0xFF9C8F76, ivoire, 0xFFFFFFFF, ivoire, 0xFF9C8F76},
                new float[]{0f, .22f, .36f, .62f, 1f}, Shader.TileMode.CLAMP));
        bord.setStyle(Paint.Style.STROKE);
        bord.setStrokeWidth(2.5f);
        bord.setColor(laqueSombre);
        ombre.setShader(new RadialGradient(0, 0, 62,
                new int[]{0xB0000000, 0x70000000, 0x00000000},
                new float[]{0f, .6f, 1f}, Shader.TileMode.CLAMP));
        piece.setShader(new LinearGradient(-30, -20, 30, 20,
                new int[]{0xFFFFE3A0, laiton, laitonSombre},
                new float[]{0f, .5f, 1f}, Shader.TileMode.CLAMP));
        tranche.setColor(laitonSombre);
        gravure.setStyle(Paint.Style.STROKE);
        gravure.setStrokeWidth(2f);
        gravure.setColor(laitonSombre);

        formeCorps.moveTo(-50, 0);
        ovale.set(-50, -12, 50, 12);
        formeCorps.arcTo(ovale, 180, -180);
        ovale.set(-37, -125, 37, -107);
        formeCorps.arcTo(ovale, 0, -180);
        formeCorps.close();

        float bas = 50 - 13 * (26 / 116f);
        float haut = 50 - 13 * (44 / 116f);
        ovale.set(-bas, -26 - 11.5f, bas, -26 + 11.5f);
        formeBande.arcTo(ovale, 180, -180, true);
        ovale.set(-haut, -44 - 11, haut, -44 + 11);
        formeBande.arcTo(ovale, 0, 180);
        formeBande.close();
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    /** Table immobile, un verre levé sur la pièce. */
    public void afficherApercu(int nombreVerres) {
        partie = null;
        preparer(nombreVerres, nombreVerres / 2);
        leves[indexPiece] = true;
        levees[indexPiece] = 1;
        passerA(Etape.REPOS);
    }

    public void demarrer(Partie partie) {
        this.partie = partie;
        rotations = partie.getRotations();
        dureeRotation = 60_000L / partie.getNiveau().getSpeed();
        indexRotation = 0;
        preparer(partie.getVerres().size(), partie.getVerrePiece().getNum() - 1);
        passerA(Etape.ATTENTE);
    }

    /** Lève le verre choisi, puis celui de la pièce si la partie est perdue. */
    public void reveler(Verre verre, boolean trouve, boolean montrerVerite) {
        this.trouve = trouve;
        this.veriteDemandee = montrerVerite;
        leves[verre.getNum() - 1] = true;
        passerA(Etape.REVELER);
    }

    private void preparer(int nombreVerres, int piece) {
        nombre = nombreVerres;
        indexPiece = piece;
        positions = new int[nombre];
        levees = new float[nombre];
        leves = new boolean[nombre];
        for (int i = 0; i < nombre; i++) positions[i] = i;
        trouve = false;
        tourPiece = 0;
    }

    private void passerA(Etape suivante) {
        etape = suivante;
        tempsEtape = 0;
        derniereImage = 0;
        invalidate();
    }

    private void avancer() {
        long maintenant = SystemClock.uptimeMillis();
        long delta = derniereImage == 0 ? 0 : Math.min(IMAGE_MAX_MS, maintenant - derniereImage);
        derniereImage = maintenant;
        tempsEtape += delta;
        for (int i = 0; i < nombre; i++) {
            float pas = delta / LEVEE_MS;
            levees[i] = leves[i] ? Math.min(1, levees[i] + pas) : Math.max(0, levees[i] - pas);
        }
        if (trouve && levees[indexPiece] == 1) tourPiece = Math.min(1, tourPiece + delta / 900f);

        switch (etape) {
            case ATTENTE:
                if (tempsEtape >= ATTENTE_MS) {
                    leves[indexPiece] = true;
                    passerA(Etape.MONTRER);
                }
                break;
            case MONTRER:
                if (tempsEtape >= MONTRER_MS) {
                    leves[indexPiece] = false;
                    passerA(Etape.CACHER);
                }
                break;
            case CACHER:
                if (tempsEtape >= CACHER_MS) {
                    passerA(Etape.MELANGE);
                    prevenir(Etape.MELANGE);
                }
                break;
            case MELANGE:
                while (indexRotation < rotations.size() && tempsEtape >= dureeRotation) {
                    tempsEtape -= dureeRotation;
                    echanger(rotations.get(indexRotation++));
                }
                if (indexRotation == rotations.size()) {
                    passerA(Etape.CHOIX);
                    prevenir(Etape.CHOIX);
                }
                break;
            case REVELER:
                if (tempsEtape >= REVELER_MS) {
                    if (veriteDemandee) {
                        leves[indexPiece] = true;
                        passerA(Etape.VERITE);
                    } else {
                        finirRevelation();
                    }
                }
                break;
            case VERITE:
                if (tempsEtape >= VERITE_MS) finirRevelation();
                break;
            default:
                break;
        }
    }

    private void finirRevelation() {
        boolean fini = trouve || veriteDemandee;
        passerA(fini ? Etape.REPOS : Etape.CHOIX);
        prevenir(Etape.REVELER);
    }

    /** Prévient après le dessin, car l'écran peut changer en réponse. */
    private void prevenir(Etape evenement) {
        final Partie concernee = partie;
        post(new Runnable() {
            @Override
            public void run() {
                if (listener == null || partie != concernee) return;
                if (evenement == Etape.MELANGE) listener.onMelangeCommence();
                else if (evenement == Etape.CHOIX) listener.onChoixPossible();
                else listener.onRevelationTerminee();
            }
        });
    }

    private void echanger(Rotation rotation) {
        int a = rotation.getVerres().get(0).getNum() - 1;
        int b = rotation.getVerres().get(1).getNum() - 1;
        int position = positions[a];
        positions[a] = positions[b];
        positions[b] = position;
    }

    private float pas() {
        float largeur = getWidth() - getPaddingLeft() - getPaddingRight();
        float densite = getResources().getDisplayMetrics().density;
        return Math.min(largeur / nombre, 128 * densite);
    }

    private float centreX(float position) {
        return getWidth() / 2f + (position - (nombre - 1) / 2f) * pas();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ancienW, int ancienH) {
        super.onSizeChanged(w, h, ancienW, ancienH);
        if (w == 0 || h == 0) return;
        lumiere.setShader(new RadialGradient(w / 2f, h / 2f, h / 2f,
                getContext().getColor(R.color.tapis_clair),
                getContext().getColor(R.color.tapis_clair) & 0x00FFFFFF,
                Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        avancer();
        canvas.drawRect(0, 0, getWidth(), getHeight(), lumiere);

        float echelle = Math.min(pas() * .78f / LARGEUR, getHeight() / (HAUTEUR * 2.35f));
        float sol = getHeight() * .5f + HAUTEUR * echelle * .72f;

        int devant = -1;
        int derriere = -1;
        float progres = 0;
        if (etape == Etape.MELANGE && indexRotation < rotations.size()) {
            Rotation rotation = rotations.get(indexRotation);
            devant = rotation.getVerres().get(indexRotation % 2).getNum() - 1;
            derriere = rotation.getVerres().get(1 - indexRotation % 2).getNum() - 1;
            float t = Math.min(1, tempsEtape / (float) dureeRotation);
            progres = t * t * (3 - 2 * t);
        }

        if (derriere >= 0) dessinerEnMouvement(canvas, derriere, devant, progres, -1, sol, echelle);
        for (int i = 0; i < nombre; i++) {
            if (i != devant && i != derriere) {
                dessinerVerre(canvas, i, centreX(positions[i]), sol, echelle);
            }
        }
        if (devant >= 0) dessinerEnMouvement(canvas, devant, derriere, progres, 1, sol, echelle);

        if (enMouvement()) postInvalidateOnAnimation();
    }

    private boolean enMouvement() {
        if (etape != Etape.REPOS && etape != Etape.CHOIX) return true;
        if (trouve && tourPiece < 1) return true;
        for (int i = 0; i < nombre; i++) {
            if (levees[i] != (leves[i] ? 1 : 0)) return true;
        }
        return false;
    }

    private void dessinerEnMouvement(Canvas canvas, int verre, int autre, float progres,
                                     int sens, float sol, float echelle) {
        float position = positions[verre] + (positions[autre] - positions[verre]) * progres;
        float arc = (float) Math.sin(Math.PI * progres) * sens;
        dessinerVerre(canvas, verre, centreX(position), sol + arc * 42 * echelle,
                echelle * (1 + .1f * arc));
    }

    private void dessinerVerre(Canvas canvas, int index, float x, float y, float echelle) {
        float l = levees[index];
        float levee = 1 - (1 - l) * (1 - l) * (1 - l);

        canvas.save();
        canvas.translate(x, y);
        canvas.scale(echelle, echelle);

        canvas.save();
        canvas.scale(1, .3f);
        ombre.setAlpha((int) (255 * (1 - .65f * levee)));
        canvas.drawCircle(0, 8, 62, ombre);
        canvas.restore();

        if (index == indexPiece && l > 0) dessinerPiece(canvas);

        canvas.translate(0, -levee * 98);
        canvas.rotate(levee * 13, 0, -60);
        canvas.drawPath(formeCorps, corps);
        canvas.drawPath(formeBande, bande);
        ovale.set(-37, -125, 37, -107);
        canvas.drawOval(ovale, dessus);
        ovale.set(-49, -13, 49, 11);
        canvas.drawArc(ovale, 0, 180, false, bord);
        canvas.restore();
    }

    private void dessinerPiece(Canvas canvas) {
        canvas.save();
        if (tourPiece > 0) {
            // Victoire : la pièce se dresse et tourne deux fois sur elle-même.
            float adouci = 1 - (1 - tourPiece) * (1 - tourPiece);
            canvas.translate(0, -26 * adouci);
            float face = (float) Math.cos(adouci * 4 * Math.PI);
            canvas.scale(Math.max(.08f, Math.abs(face)), .3f + .7f * adouci);
        } else {
            ovale.set(-30, -7, 30, 10);
            canvas.drawOval(ovale, tranche);
            canvas.translate(0, -2);
            canvas.scale(1, .3f);
        }
        canvas.drawCircle(0, 0, 30, piece);
        canvas.drawCircle(0, 0, 23, gravure);
        canvas.drawLine(-8, 9, 0, -11, gravure);
        canvas.drawLine(0, -11, 8, 9, gravure);
        canvas.drawLine(-5, 2, 5, 2, gravure);
        canvas.restore();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (etape != Etape.CHOIX || partie == null) return false;
        if (event.getActionMasked() == MotionEvent.ACTION_UP) {
            int verre = verreTouche(event.getX());
            if (verre >= 0) {
                performClick();
                performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                if (listener != null) listener.onVerreChoisi(partie.getVerres().get(verre));
            }
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    /** Index du verre touché, ou -1 si le doigt est à côté ou si le verre est déjà levé. */
    private int verreTouche(float x) {
        for (int i = 0; i < nombre; i++) {
            if (!leves[i] && Math.abs(x - centreX(positions[i])) <= pas() / 2) return i;
        }
        return -1;
    }
}
