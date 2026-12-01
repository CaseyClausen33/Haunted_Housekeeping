package Scripts;

import java.util.ArrayList;
import java.util.function.Supplier;

import Level.GameListener;
import Level.Map;
import Level.Script;
import Level.ScriptState;
import ScriptActions.ScriptAction;
import Maps.LobbyMap2;

public class ChangeMapScript extends Script {
    private final Supplier<Map> nextMapSupplier;
    private final Integer lobbyX;
    private final Integer lobbyY;

    public ChangeMapScript(Supplier<Map> nextMapSupplier) {
        this.nextMapSupplier = nextMapSupplier;
        this.lobbyX = null;
        this.lobbyY = null;
    }

    public ChangeMapScript(Supplier<Map> nextMapSupplier, int lobbyX, int lobbyY) {
        this.nextMapSupplier = nextMapSupplier;
        this.lobbyX = lobbyX;
        this.lobbyY = lobbyY;
    }

    @Override
    public ArrayList<ScriptAction> loadScriptActions() {
        ArrayList<ScriptAction> scriptActions = new ArrayList<>();

        scriptActions.add(new ScriptAction() {
            @Override
            public ScriptState execute() {
                if (lobbyX != null && lobbyY != null) {
                    LobbyMap2.setReturnPosition(lobbyX, lobbyY);
                }
                Map nextMap = nextMapSupplier.get();
                for (GameListener listener : listeners) {
                    listener.onMapChange(nextMap);
                }
                return ScriptState.COMPLETED;
            }
        });

        return scriptActions;
    }
}
