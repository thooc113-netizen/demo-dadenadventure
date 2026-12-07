package GameStates;

import font.Fonts;
import main.*;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class StateManager {
    public GameState currentstate;
    public GameState previousstate;

    public GameState playstate;
    public InventoryState inventoryState;
    public BlackSmithState blacksmithstate;
    public MenuState menuState;
    public JeweryState jeweryState;
    public IntroState introState;
    public ScrollSellingState scrollSellingState;
    public PotionSellingState potionSellingState;
    public TutorialState tutorialState;
    public boolean hasActiveSession = false;

    gamepanel gp;

    private enum TransitionPhase {
        NONE, FADE_OUT, FADE_IN
    }

    private TransitionPhase transitionPhase = TransitionPhase.NONE;
    private GameState pendingState = null;
    private Map.Map pendingMap = null;
    private int pendingMapSpawnX = 0;
    private int pendingMapSpawnY = 0;
    private int transitionTick = 0;
    private int fadeOutDuration = 22;
    private int fadeInDuration = 90;
    private float transitionAlpha = 0f;
    private static final Color TRANSITION_COLOR = new Color(6, 8, 18);
    private static final Color MAP_TITLE_COLOR = Color.WHITE;

    public StateManager(gamepanel gp) {
        this.gp = gp;

        playstate = new PlayState(gp, this);
        inventoryState = new InventoryState(this, gp, ((PlayState) playstate).player);
        blacksmithstate = new BlackSmithState(this, gp);
        menuState = new MenuState(this, gp);
        jeweryState = new JeweryState(this, gp);
        scrollSellingState = new ScrollSellingState(this, gp);
        scrollSellingState = new ScrollSellingState(this, gp);
        potionSellingState = new PotionSellingState(this, gp);
        tutorialState = new TutorialState(this, gp);
        introState = new IntroState(this, gp);

        changeState(menuState);
    }

    public void resetForNewGame() {
        Map.TrainingGroundMap.setIntroSpoken(false);
        NPC.Npc.p = null;
        entities.Enemy.p = null;
        playstate = new PlayState(gp, this);
        inventoryState = new InventoryState(this, gp, ((PlayState) playstate).player);
        blacksmithstate = new BlackSmithState(this, gp);
        jeweryState = new JeweryState(this, gp);
        potionSellingState = new PotionSellingState(this, gp);
        tutorialState = new TutorialState(this, gp);
        hasActiveSession = false;
    }

    public boolean isTransitioning() {
        return transitionPhase != TransitionPhase.NONE;
    }

    public void changeState(GameState newstate) {
        newstate.enter();
        previousstate = currentstate;
        currentstate = newstate;
    }

    public void changeStateWithTransition(GameState newstate) {
        changeStateWithTransition(newstate, 120, 290);
    }

    public void changeStateWithTransition(GameState newstate, int fadeOutTicks, int fadeInTicks) {
        if (newstate == null || transitionPhase == TransitionPhase.FADE_OUT) {
            return;
        }
        this.pendingMap = null;
        this.pendingState = newstate;
        this.fadeOutDuration = Math.max(1, fadeOutTicks);
        this.fadeInDuration = Math.max(1, fadeInTicks);
        this.transitionTick = 0;
        this.transitionPhase = TransitionPhase.FADE_OUT;
    }

    public void changeMapWithTransition(Map.Map newMap, int spawnX, int spawnY) {
        changeMapWithTransition(newMap, spawnX, spawnY, 60, 240);
    }

    public void changeMapWithTransition(Map.Map newMap, int spawnX, int spawnY, int fadeOutTicks, int fadeInTicks) {
        if (newMap == null || transitionPhase == TransitionPhase.FADE_OUT) {
            return;
        }
        this.pendingState = null;
        this.pendingMap = newMap;
        this.pendingMapSpawnX = spawnX;
        this.pendingMapSpawnY = spawnY;
        this.fadeOutDuration = Math.max(1, fadeOutTicks);
        this.fadeInDuration = Math.max(1, fadeInTicks);
        this.transitionTick = 0;
        this.transitionPhase = TransitionPhase.FADE_OUT;
    }

    private float smoothstep(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return t * t * (3f - 2f * t);
    }

    private void updateTransition() {
        if (transitionPhase == TransitionPhase.FADE_OUT) {
            transitionTick++;
            transitionAlpha = smoothstep((float) transitionTick / fadeOutDuration);
            if (transitionTick >= fadeOutDuration) {
                transitionAlpha = 1f;
                if (pendingState != null) {
                    changeState(pendingState);
                    pendingState = null;
                } else if (pendingMap != null && playstate instanceof PlayState ps) {
                    ps.changeMap(pendingMap, pendingMapSpawnX, pendingMapSpawnY);
                    pendingMap = null;
                }
                transitionTick = 0;
                transitionPhase = TransitionPhase.FADE_IN;
            }
        } else if (transitionPhase == TransitionPhase.FADE_IN) {
            transitionTick++;
            transitionAlpha = 1f - smoothstep((float) transitionTick / fadeInDuration);
            if (transitionTick >= fadeInDuration) {
                transitionAlpha = 0f;
                transitionPhase = TransitionPhase.NONE;
            }
        }
    }

    public void update() {
        if (gp.mouseHandler.mouseClicked && currentstate != playstate) {
            System.out.println((gp.cameraX) + " " + (gp.cameraY));
        }

        if (!isTransitioning()) {
            if (currentstate == playstate && gp.keyHandler.menustate) {
                if (playstate instanceof PlayState ps) {
                    save.SaveManager.save(ps);
                }
                changeStateWithTransition(menuState, 22, 28);
                gp.keyHandler.menustate = false;
            }
        }

        currentstate.update();
        updateTransition();
    }

    public void draw(Graphics g) {
        currentstate.draw(g);

        if (transitionPhase != TransitionPhase.NONE && transitionAlpha > 0f) {
            Graphics2D g2 = (Graphics2D) g;
            Composite oldComp = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, transitionAlpha));
            g2.setColor(TRANSITION_COLOR);
            g2.fillRect(0, 0, gp.width, gp.height);

            if (transitionPhase == TransitionPhase.FADE_IN && currentstate instanceof PlayState ps
            && ps.currentmap != null && ps.currentmap.name != null && !ps.currentmap.name.isEmpty()) {
                float titleAlpha = (transitionAlpha >= 0.5f)
                ? (1f - transitionAlpha) * 2f
                : transitionAlpha * 2f;
                titleAlpha = Math.max(0f, Math.min(1f, titleAlpha));

                if (titleAlpha > 0.01f) {
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, titleAlpha));
                    g2.setFont(Fonts.get(Fonts.font3, Font.BOLD, 124f));

                    FontMetrics fm = g2.getFontMetrics();
                    String mapName = ps.currentmap.name;
                    int tx = (gp.width - fm.stringWidth(mapName)) / 2;
                    int ty = (gp.height + fm.getAscent() - fm.getDescent()) / 2;

                    g2.setColor(new Color(8, 10, 18));
                    g2.drawString(mapName, tx + 3, ty + 3- 130);
                    g2.setColor(MAP_TITLE_COLOR);
                    g2.drawString(mapName, tx, ty-130);
                }
            }

            g2.setComposite(oldComp);
        }
    }

    public void trigger(StatusEffect.StatusEffect effect) {
        if (effect == null) return;
        if (effect.owner == null && playstate instanceof PlayState ps) {
            effect.trigger(ps.player);
        } else {
            effect.trigger();
        }
    }

    public void trigger(entities.Entity target, StatusEffect.StatusEffect effect) {
        if (effect == null || target == null) return;
        effect.trigger(target);
    }
}
