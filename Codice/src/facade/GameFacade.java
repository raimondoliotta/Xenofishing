package facade;

import builder.NewGameDirector;
import builder.StarterGameBuilder;
import chiusura.ExitHandler;
import chiusura.SystemExitHandler;
import intro.Intro;
import intro.IntroListener;
import intro.StoryIntro;
import partita.Game;
import partita.GameMemento;
import partita.SaveManager;
import salvataggio.FileStorage;
import salvataggio.StorageStrategy;

/** Facade (Singleton): unico punto d'accesso del menu alla logica di gioco. */
public final class GameFacade {

    private static GameFacade instance;

    private final NewGameDirector director;
    private SaveManager saveManager;
    private Game currentGame;
    private ExitHandler exitHandler;

    private GameFacade() {
        director = new NewGameDirector();
        saveManager = new SaveManager(new FileStorage());
        exitHandler = new SystemExitHandler();
    }

    public static synchronized GameFacade getInstance() {
        if (instance == null) {
            instance = new GameFacade();
        }
        return instance;
    }

    /** Elimina l'istanza corrente (usato dai test). */
    public static synchronized void resetInstance() {
        instance = null;
    }

    public boolean hasExistingSave() {
        return saveManager.hasSave();
    }

    /** Crea una nuova partita, la rende corrente e la salva subito. */
    public Game newGame() {
        StarterGameBuilder builder = new StarterGameBuilder();
        director.construct(builder);
        currentGame = builder.getResult();
        saveManager.save(currentGame.createMemento());
        return currentGame;
    }

    /** Crea l'intro della nuova partita e iscrive chi va avvisato quando finisce. */
    public Intro startIntro(IntroListener l) {
        Intro intro = StoryIntro.create();
        intro.subscribe(l);
        return intro;
    }

    /** Carica l'ultimo salvataggio e lo rende partita corrente; null se non esiste. */
    public Game continueGame() {
        GameMemento memento = saveManager.load();
        if (memento == null) {
            return null;
        }
        Game game = new Game();
        game.restore(memento);
        currentGame = game;
        return currentGame;
    }

    /** Chiude il gioco (nessun salvataggio). */
    public void exitGame() {
        exitHandler.exit();
    }

    public boolean shouldShowTutorial() {
        return currentGame != null && !currentGame.isTutorialCompleted();
    }

    public void completeTutorial() {
        if (!shouldShowTutorial()) return;
        currentGame.setTutorialCompleted(true);
        try {
            saveManager.save(currentGame.createMemento());
        } catch (RuntimeException failure) {
            currentGame.setTutorialCompleted(false);
            throw failure;
        }
    }

    public Game getCurrentGame() {
        return currentGame;
    }

    public void setStorage(StorageStrategy s) {
        saveManager = new SaveManager(s);
    }

    public void setExitHandler(ExitHandler h) {
        exitHandler = h;
    }
}
