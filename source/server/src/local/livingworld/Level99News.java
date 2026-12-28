package local.livingworld;

import core.game.node.entity.player.Player;
import core.game.node.entity.skill.Skills;
import core.game.world.repository.Repository;
import java.util.ArrayDeque;

/** Native level-up hook for the private world. No polling or XP modification. */
public final class Level99News {
    public static final String BOT_INBOX = "livingworld:level99:inbox";
    private static final int INBOX_LIMIT = 16;
    private Level99News() {}

    public static void announce(Player achiever, int skill, int gain) {
        if (achiever == null || !achiever.isActive() || gain <= 0 ||
            skill < 0 || skill >= Skills.SKILL_NAME.length ||
            achiever.getSkills().getStaticLevel(skill) != 99) return;
        String name = achiever.getUsername();
        if (name == null || name.isEmpty()) return;
        name = name.replace('<', ' ').replace('>', ' ').replace('\n', ' ').replace('\r', ' ');
        if (name.length() > 32) name = name.substring(0, 32);
        String text = "<col=CC6600>News: Congratulations to " + name +
            " for reaching level 99 in " + Skills.SKILL_NAME[skill] + "!</col>";
        // NodeList includes headless bots, unlike a connected-session broadcast.
        for (Object entry : Repository.getPlayers().toArray()) {
            if (!(entry instanceof Player)) continue;
            Player recipient = (Player) entry;
            if (!recipient.isActive()) continue;
            try {
                if (recipient.isArtificial()) {
                    // Headless AI has no client packet handler. Give it a bounded
                    // server-side chat inbox for later social interactions.
                    Object previous = recipient.getAttribute(BOT_INBOX);
                    ArrayDeque<String> inbox;
                    if (previous instanceof ArrayDeque) {
                        @SuppressWarnings("unchecked") ArrayDeque<String> existing = (ArrayDeque<String>) previous;
                        inbox = existing;
                    } else {
                        inbox = new ArrayDeque<>(INBOX_LIMIT);
                        recipient.setAttribute(BOT_INBOX, inbox);
                    }
                    if (inbox.size() >= INBOX_LIMIT) inbox.removeFirst();
                    inbox.addLast(text);
                } else {
                    recipient.sendMessage(text);
                }
            } catch (RuntimeException ex) {
                // A disappearing recipient must not interfere with the level-up.
                System.err.println("[Level99News] Delivery failed: " + recipient.getUsername());
            }
        }
    }
}
