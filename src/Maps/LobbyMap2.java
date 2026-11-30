package Maps;

import java.util.ArrayList;

import Level.Map;
import Level.NPC;
import Level.Player;
import Level.Script;
import NPCs.Ghost;
import NPCs.StoryNPCs;
import Scripts.ChangeMapScript;
import Scripts.LobbyIntroScript;
import Scripts.LobbyPuzzleScript;
import Scripts.LobbyStory;
import Scripts.TestMap.LobbyGhostScript;
import Tilesets.CleanLobbyTileset;
import Tilesets.LobbyTileset2;
import Puzzles.StoryProgress;

// Based on the LobbyMap2 you pasted earlier. Merge the new parts into your own copy if you have changed it since:
//   - lobbyIntroSeen + introStarted fields
//   - the ghost is hidden until the cutscene, and waits behind the front desk afterwards
//   - update() starts LobbyIntroScript the first time the lobby loads
//   - door scripts for the library and bedroom (the cutscene pans the camera to these doors)
public class LobbyMap2 extends Map {
    public static int returnTileX = 11;
    public static int returnTileY = 10;

    public static void setReturnPosition(int x, int y) {
        returnTileX = x;
        returnTileY = y;
    }

    // true once the lobby introduction has played. It is static because a new LobbyMap2 object is created
    // every time the player enters the lobby, so an instance field would always start as false.
    public static boolean lobbyIntroSeen = false;

    private boolean introStarted = false;

    public LobbyMap2() {
        super("lobby_map2.txt",  StoryProgress.reunionSeen ? new CleanLobbyTileset() : new LobbyTileset2());
        this.playerStartPosition = getMapTile(returnTileX, returnTileY).getLocation();
    }

    @Override
    public ArrayList<NPC> loadNPCs() {
        ArrayList<NPC> npcs = new ArrayList<>();

        // The lobby ghost stands behind the front desk (the desk is in row 4, the ghost is centered on column 5).
        // Before the intro cutscene it is hidden; LobbyIntroScript makes it appear.
        Ghost ghost = new Ghost(1, getMapTile(4, 2).getLocation().addX(-4).addY(-48));
        ghost.setIsHidden(!lobbyIntroSeen);
        ghost.setInteractScript(new LobbyGhostScript());
        npcs.add(ghost);

        StoryNPCs.addLobbyCast(npcs, this);

        return npcs;
    }

    // Starts the lobby introduction on the first frame of the first visit
    @Override
    public void update(Player player) {
        if (!introStarted && !lobbyIntroSeen) {
            introStarted = true;
            Script intro = new LobbyIntroScript();
            intro.setMap(this);
            intro.setPlayer(player);
            intro.setListeners(listeners);
            intro.initialize();
            setActiveScript(intro);
        }

         LobbyStory.update(this, player);

        super.update(player);
    }

    @Override
    public void loadScripts() {
        // doors on the right: the kitchen and bathroom
        getMapTile(17, 1).setInteractScript(new ChangeMapScript(KitchenMap::new, 17, 2));
        getMapTile(22, 1).setInteractScript(new ChangeMapScript(BathroomMap2::new, 22, 2));

        // door on the left: the bedroom
        getMapTile(2, 1).setInteractScript(new ChangeMapScript(BedroomMap2::new, 2, 2));
        
        // double doors on the left: the library
        // One of the newer commits must have changed this? I thought it's supposed to be the double doors?
        getMapTile(6, 1).setInteractScript(new ChangeMapScript(LibraryMap2::new, 6, 2));
        getMapTile(7, 1).setInteractScript(new ChangeMapScript(LibraryMap2::new, 7, 2));

        getMapTile(11, 5).setInteractScript(new LobbyPuzzleScript());

        getMapTile(11, 1).setInteractScript(new ChangeMapScript(FinalRoomMap::new, 11, 2));
    }
}