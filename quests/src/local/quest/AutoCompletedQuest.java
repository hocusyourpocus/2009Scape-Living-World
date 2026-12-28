package local.quest;
import content.data.Quests;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.link.quest.Quest;
import core.game.node.entity.player.link.quest.QuestRepository;
import java.util.Map;

/** Completion-only marker; does not implement or award the missing quest. */
public final class AutoCompletedQuest extends Quest {
    private final int[] buttons;
    private static int bonus;
    private static int markers;
    private AutoCompletedQuest(Quests key, int qp, int... buttons) {
        super(key, 20000+buttons[0], buttons[0], qp, 101,0,0,0);
        this.buttons=buttons.clone();
    }
    private static void register(Quests key, int qp, int... buttons) {
        // Quests supplied by the quest patch are registered first and need no marker.
        if (QuestRepository.getQuests().get(key) instanceof local.quests.LwQuest) return;
        if (QuestRepository.getQuests().containsKey(key)) {
            throw new IllegalStateException("Quest already registered: "+key);
        }
        AutoCompletedQuest q=new AutoCompletedQuest(key,qp,buttons);
        for (Quest v: QuestRepository.getQuests().values()) {
            if (v.getIndex()==q.getIndex() || v.getButtonId()==q.getButtonId()) {
                throw new IllegalStateException("Quest slot collision: "+key);
            }
        }
        QuestRepository.register(q);
        markers++;
        bonus += qp;
    }
    public static void install() {
        local.quests.QuestPatch.install();
        register(Quests.MYTHS_OF_THE_WHITE_LANDS, 1, 162, 11, 10);
        register(Quests.BETWEEN_A_ROCK, 2, 33);
        register(Quests.CABIN_FEVER, 2, 36);
        register(Quests.CONTACT, 1, 38);
        register(Quests.DARKNESS_OF_HALLOWVALE, 2, 41);
        register(Quests.DEATH_TO_THE_DORGESHUUN, 1, 42);
        register(Quests.DEVIOUS_MINDS, 1, 45);
        register(Quests.EADGARS_RUSE, 1, 49);
        register(Quests.ELEMENTAL_WORKSHOP_II, 1, 52);
        register(Quests.ENAKHRAS_LAMENT, 2, 53);
        register(Quests.ENLIGHTENED_JOURNEY, 1, 54);
        register(Quests.THE_EYES_OF_GLOUPHRIE, 2, 55);
        register(Quests.FAIRYTALE_I_GROWING_PAINS, 2, 56);
        register(Quests.FAIRYTALE_II_CURE_A_QUEEN, 2, 57);
        register(Quests.THE_FEUD, 1, 59);
        register(Quests.FORGETTABLE_TALE, 2, 62);
        register(Quests.GARDEN_OF_TRANQUILITY, 2, 65);
        register(Quests.GHOSTS_AHOY, 2, 67);
        register(Quests.THE_GIANT_DWARF, 2, 68);
        register(Quests.HAUNTED_MINE, 2, 72);
        register(Quests.HORROR_FROM_THE_DEEP, 2, 76);
        register(Quests.ICTHLARINS_LITTLE_HELPER, 2, 77);
        register(Quests.IN_AID_OF_THE_MYREQUE, 2, 78);
        register(Quests.IN_SEARCH_OF_THE_MYREQUE, 2, 79);
        register(Quests.LEGENDS_QUEST, 4, 81);
        register(Quests.LUNAR_DIPLOMACY, 2, 84);
        register(Quests.MONKEY_MADNESS, 3, 87);
        register(Quests.MOUNTAIN_DAUGHTER, 2, 89);
        register(Quests.MOURNINGS_END_PART_I, 2, 90);
        register(Quests.MOURNINGS_END_PART_II, 2, 91);
        register(Quests.MY_ARMS_BIG_ADVENTURE, 1, 93);
        register(Quests.ONE_SMALL_FAVOUR, 2, 96);
        register(Quests.RATCATCHERS, 2, 100);
        register(Quests.RECIPE_FOR_DISASTER, 10, 101);
        register(Quests.REGICIDE, 3, 103);
        register(Quests.ROYAL_TROUBLE, 1, 105);
        register(Quests.RUM_DEAL, 2, 106);
        register(Quests.THE_SLUG_MENACE, 1, 109);
        register(Quests.SHADES_OF_MORTTON, 3, 110);
        register(Quests.SHADOW_OF_THE_STORM, 1, 111);
        register(Quests.SHILO_VILLAGE, 2, 113);
        register(Quests.A_SOULS_BANE, 1, 114);
        register(Quests.SPIRITS_OF_THE_ELID, 2, 115);
        register(Quests.SWAN_SONG, 2, 116);
        register(Quests.TAI_BWO_WANNAI_TRIO, 2, 117);
        register(Quests.A_TAIL_OF_TWO_CATS, 2, 118);
        register(Quests.THRONE_OF_MISCELLANIA, 1, 121);
        register(Quests.TROLL_ROMANCE, 2, 126);
        register(Quests.UNDERGROUND_PASS, 5, 128);
        register(Quests.WANTED, 1, 129);
        register(Quests.WATCHTOWER, 4, 130);
        register(Quests.COLD_WAR, 1, 131);
        register(Quests.THE_FREMENNIK_ISLES, 1, 132);
        register(Quests.THE_GREAT_BRAIN_ROBBERY, 2, 134);
        register(Quests.OLAFS_QUEST, 1, 136);
        register(Quests.ANOTHER_SLICE_OF_HAM, 1, 137);
        register(Quests.DREAM_MENTOR, 2, 138);
        register(Quests.GRIM_TALES, 1, 139);
        register(Quests.KINGS_RANSOM, 1, 140);
        register(Quests.THE_PATH_OF_GLOUPHRIE, 1, 141);
        register(Quests.BACK_TO_MY_ROOTS, 1, 142);
        register(Quests.LAND_OF_THE_GOBLINS, 1, 143);
        register(Quests.DEALING_WITH_SCABARAS, 1, 144);
        register(Quests.AS_A_FIRST_RESORT, 1, 146);
        register(Quests.CATAPULT_CONSTRUCTION, 2, 147);
        register(Quests.KENNITHS_CONCERNS, 1, 148);
        register(Quests.LEGACY_OF_SEERGAZE, 2, 149);
        register(Quests.PERILS_OF_ICE_MOUNTAIN, 1, 150);
        register(Quests.TOKTZ_KET_DILL, 1, 151);
        register(Quests.SMOKING_KILLS, 1, 152);
        register(Quests.ROCKING_OUT, 2, 153);
        register(Quests.SPIRIT_OF_SUMMER, 1, 154);
        register(Quests.MEETING_HISTORY, 1, 155);
        register(Quests.SUMMERS_END, 1, 157);
        register(Quests.DEFENDER_OF_VARROCK, 2, 158);
        register(Quests.SWEPT_AWAY, 1, 159);
        register(Quests.WHILE_GUTHIX_SLEEPS, 5, 160);
        register(Quests.IN_PYRE_NEED, 1, 161);
        System.out.println("[Quest Completion] Registered " + markers + " completion-only entries and " + bonus + " virtual quest points");
    }
    public static boolean requirement(Player player, Quests key, boolean show) {
        java.util.Objects.requireNonNull(player, "player");
        java.util.Objects.requireNonNull(key, "quest");
        if (isMarker(QuestRepository.getQuests().get(key))) return true;
        for (core.game.requirement.QuestRequirements r: core.game.requirement.QuestRequirements.values()) {
            if (r.getQuest()==key) return core.api.ContentAPIKt.hasRequirement(player,new core.game.requirement.QuestReq(r,100),show);
        }
        return false;
    }
    public static int visiblePoints(QuestRepository repository) { return repository.getPoints(); }
    public static int effectivePoints(int earned) { return earned + bonus; }
    public static int basePoints(QuestRepository repository) { return repository.getPoints() - bonus; }
    public static int earnedPoints(Quest q) { return isMarker(q) ? 0 : q.getQuestPoints(); }
    public static int bonusPoints() { return bonus; }
    public static int stage(Map<Integer,Integer> stages, Quest q) {
        if (q instanceof AutoCompletedQuest) return 100;
        if (q instanceof local.quests.LwQuest) return local.quests.QuestPatch.access(stages, q.getIndex());
        return stages.getOrDefault(q.getIndex(), 0);
    }
    public static Map<Integer,Integer> saveList(QuestRepository repository) {
        Map<Integer,Integer> copy=new java.util.HashMap<>(repository.getQuestList());
        for (Quest q: QuestRepository.getQuests().values()) {
            if (isMarker(q)) copy.remove(q.getIndex());
        }
        return copy;
    }
    // Recover only from the existing leaf-trap pit, using its registered exit
    // interaction. Normal trap damage, collision and player-controlled escape stay intact.
    public static void recoverPit(Player p) {
        if (!p.isArtificial() || p.getSkills().getLifepoints() <= 0) return;
        core.game.world.map.Location at = p.getLocation();
        if (at == null || at.getZ() != 0 || at.getX() < 2336 || at.getX() > 2337 ||
                at.getY() < 9656 || at.getY() > 9657) {
            return;
        }
        if (p.isTeleporting() || p.getProperties().getTeleportLocation() != null ||
                p.getLocks().isInteractionLocked() || p.getLocks().isTeleportLocked()) return;
        final String key = "local.quest.pit.retry";
        int tick = core.game.world.GameWorld.getTicks();
        int due = p.getAttribute(key, -1);
        if (due < 0) {
            p.setAttribute(key, tick + 2);
            return;
        }
        if (tick < due) return;
        p.setAttribute(key, tick + 4);
        core.game.node.scenery.Scenery rock = core.game.world.map.RegionManager.getObject(at);
        if (rock == null || rock.getId() != 3927) return;
        Object handler = rock.getDefinition().getHandlers().get("option:climb");
        if (!(handler instanceof core.game.interaction.OptionHandler)) return;
        p.getWalkingQueue().reset();
        if (((core.game.interaction.OptionHandler) handler).handle(p, rock, "climb")) {
            p.removeAttribute(key);
        }
    }
    public static boolean isMarker(Quest q) { return q instanceof AutoCompletedQuest; }
    @Override public Quest newInstance(Object ignored) { return this; }
    @Override public void start(Player p) {}
    @Override public void finish(Player p) {}
    @Override public void reset(Player p) {}
    @Override public void setStage(Player p,int stage) {}
    @Override public boolean hasRequirements(Player p) { return false; }
    @Override public int getStage(Player p) { return 100; }
    @Override public int[] getConfig(Player p,int stage) {
        return new int[]{101,p.getQuestRepository().getPoints()};
    }
    @Override public void updateVarps(Player p) {
        String label="<col=00ff00>"+getQuest().getQuestName()+"</col>";
        for (int b:buttons) p.getPacketDispatch().sendString(label,274,b);
    }
    @Override public void drawJournal(Player p,int stage) {
        super.drawJournal(p,stage);
        line(p,"Completed by local-world completion patch.",11);
        line(p,"Quest points are included automatically. No item or XP rewards.",12);
    }
}


