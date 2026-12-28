---
name: piece-cachee-game
description: 'Work on the "Pièce cachée" Android Java shell game (com.example.deviner): add or tune levels, change game rules, edit the cup-shuffle animation, extend the SQLite schema, add screens, and test a full game. Use for any change to this project, including requests about niveaux, verres, rotations, tentatives, parties, joueurs or historique.'
argument-hint: 'Describe the change to the game: level, rule, animation, data or screen'
user-invocable: true
disable-model-invocation: false
---

# Pièce Cachée Game Skill

A coin is shown, hidden under a cup, and the cups are shuffled. The player finds the coin. Winning a game unlocks the next level.

This skill covers what is specific to this game. For the general layer rules, also use the `android-layered-architecture` skill if it is available.

## 1. Domain Model

The source of truth is version 2 of the UML in `conception.html`.

| Class | Attributes | Links |
|---|---|---|
| `Joueur` | id, nom, niveauActuel | 1 to 0..* `Partie` |
| `Niveau` | niveau, nbrVerre, speed, nbrRotation, nbrTentative | 1 to 0..* `Partie` |
| `Partie` | id, status, dateDebut | composed of 2..5 ordered `Verre`; exactly 1 `verrePiece` |
| `Verre` | num | belongs to 1 `Partie` |
| `Rotation` | order | exactly 2 `Verre` |
| `Tentative` | id, numero, date | 1 `Verre` |

Keep these design decisions:

- The coin's cup is the association role `verrePiece`. Do not add a `hasPiece` boolean to `Verre`.
- `Rotation` and `Tentative` have no direct link to `Partie`, which would create a cycle. `Partie.getRotations()` and `Partie.getTentatives()` reach them through the cups.
- `Verre.num` is the cup's identity, not its position on screen. It never changes during the shuffle.

If a request changes the model, update the UML as well as the code.

## 2. Game Rules

| Rule | Where |
|---|---|
| Starting level, 2 to 5 cups, at least 1 attempt and fewer attempts than cups | `business/ReglesJeu` |
| Coin cup and rotated cups belong to the game; a rotation swaps 2 distinct cups | `business/ReglesJeu` |
| Locked levels cannot be played; a cup cannot be chosen twice; a finished game accepts no attempt | `business/JeuServiceImpl` |
| Winning unlocks the next level; losing keeps the same level | `business/JeuServiceImpl` |
| Success rate ignores unfinished games | `business/JeuServiceImpl` |

Never put limits, validation or rule-based defaults in `model`. An abandoned game stays `EN_COURS` and is shown as "Non terminée".

The service draws the coin's cup and every rotation when the game starts, and saves them. The view only replays them. Never use randomness in the view.

## 3. Common Changes

### Add or tune a level

Levels are the `NIVEAUX` rows in `persistence/database/SQLiteDatabaseHelper`:

```java
// niveau, nbr_verre, speed (rotations per minute), nbr_rotation, nbr_tentative
{8, 5, 130, 12, 2},
```

- Keep level numbers consecutive: the next level is the current number + 1.
- One swap lasts `60000 / speed` milliseconds.
- Rows are inserted only when the database is created. For installed apps, increase `VERSION` and update the rows in `onUpgrade`, without deleting players or history.

### Change the number of cups allowed

Change all of these together:

1. `MIN_VERRES` / `MAX_VERRES` and the error message in `ReglesJeu`.
2. The `CHECK` constraints on `niveau.nbr_verre` and `verre.num`. SQLite cannot alter a `CHECK`, so `onUpgrade` must rebuild those tables.
3. The cardinality in the UML.
4. The tests, then check on a narrow screen that the cups remain readable.

### Change the animation

`presentation/view/TableView` is a state machine:

```text
ATTENTE -> MONTRER -> CACHER -> MELANGE -> CHOIX -> REVELER -> CHOIX (attempt left)
                                                            -> REPOS (won)
                                                            -> VERITE -> REPOS (lost)
```

- Durations are the `*_MS` constants.
- Time advances frame by frame with a capped delta, so the shuffle pauses when the screen is hidden. Do not replace this with timers.
- Create `Paint`, `Path` and `Shader` objects outside `onDraw`.
- Touches count only in `CHOIX`.
- The view reports events through `TableView.Listener`. It does not decide who wins.

### Add a screen

Create the `activity_*.xml` layout, an Action (view) and an Activity (controller), then declare the Activity in the manifest with `launchMode="singleTop"` and portrait orientation like the others. The Activity gets the service from `DevinerApplication.getJeuService()`.

### Add a DAO

Create the interface in `persistence/dao` and the implementation in `persistence/sqlite`. Build it in `AppContainer`, then pass it to `JeuServiceImpl.initialize(...)` in `DevinerApplication`. Update the in-memory DAOs in the tests.

## 4. Style

- Keep domain names, user text and comments in French. Put user text in `strings.xml`, and colors in `colors.xml`.
- Visual identity: green felt table, red lacquer cups with an ivory band, brass coin, Bricolage Grotesque font.
- Do not use Java method references for callbacks.

## 5. Validation

Run from the project root:

```text
./gradlew testDebugUnitTest assembleDebug lintDebug
```

Add a test in `JeuServiceImplTest` for each new or changed rule.

Then play in the app. Compiling is not enough to say the game works. Check:

- a win, and that the next level is unlocked;
- a loss, and that the level stays the same;
- a level with 2 attempts: one empty cup, then a second choice;
- a level with 5 cups;
- the history and its totals.

### Emulator crash on screen changes

If the emulator closes the game or restarts when changing screens, look for `hasReadColorBufferDma` in logcat. This is an emulator graphics problem, not a game bug. These options fixed it with emulator 37.3.10 and the Android 36.1 image:

```text
emulator -avd <name> -gpu host -feature GLESDynamicVersion,GLDirectMem,HasSharedSlotsHostMemoryAllocator
```
