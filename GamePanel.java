import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.ArrayList;

public class GamePanel extends JPanel implements KeyListener, MouseListener, MouseMotionListener, ActionListener
{
    private final int screenWidth = 960;
    private final int screenHeight = 672;
    private final int tileSize = World.TILE_SIZE;

    private static final int STARTUP = 0;
    private static final int MAIN_MENU = 1;
    private static final int INSTRUCTIONS = 2;
    private static final int LOADING = 3;
    private static final int PLAYING = 4;
    private static final int END_SCREEN = 5;
    private static final int PAUSED = 6;
    private static final int STORY_INTRO = 7;

    private int gameState;
    private int stateFrame;
    private String loadingTarget;

    private World world;
    private Player player;
    private Ghost ghost;
    private Ghost[] floorGhosts;
    private ArrayList<Agent> livingAgents;
    private ArrayList<Footstep> footsteps;
    private ArrayList<SonarDevice> sonars;
    private ArrayList<FloatingText> floatingTexts;

    private UIButton playButton;
    private UIButton instructionsButton;
    private UIButton quitButton;
    private UIButton backButton;
    private UIButton retryButton;
    private UIButton menuButton;
    private UIButton pauseButton;
    private UIButton resumeButton;

    private boolean upPressed;
    private boolean downPressed;
    private boolean leftPressed;
    private boolean rightPressed;
    private boolean silentPressed;
    private boolean gameOver;
    private boolean playerWon;
    private boolean stageTwo;
    private int stagePopupFrames;
    private int footstepCooldown;
    private int elapsedFrames;
    private int toxicFrames;
    private int hpFlashFrames;
    private int toxicFlashFrames;
    private int hitFlashFrames;
    private int electricFlashFrames;
    private int screenShakeFrames;
    private int lastHp;
    private int lastToxic;
    private String statusMessage;
    private String deathMessage;
    private Timer timer;
    private SoundManager soundManager;
    private String previousGhostState;
    private int heartbeatSoundCooldown;
    private int floorTransitionCooldown;
    private int flickerSoundCooldown;
    private int flashlightFlickerFrames;
    private double flashlightFlickerStrength;
    private int objectivePopupFrames;
    private String objectiveTitle;
    private String objectiveText;
    private boolean finalEscapeSequence;
    private int finalEscapePulseFrames;

    private final double PLAYER_SPEED = 3.7;
    private final double SILENT_SPEED = 1.75;
    private final double ADRENALINE_SPEED = 5.2;
    private final double NORMAL_HEARING_RANGE = 720.0;
    private final double SILENT_HEARING_RANGE = 340.0;
    private final int STAGE_TWO_START = 5400;
    private final int TOXIC_INTERVAL = 1300;

    public GamePanel()
    {
        setPreferredSize(new Dimension(screenWidth, screenHeight));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);

        soundManager = new SoundManager();
        previousGhostState = "";
        heartbeatSoundCooldown = 0;

        playButton = new UIButton("PLAY", 365, 275, 230, 54);
        instructionsButton = new UIButton("INSTRUCTIONS", 365, 345, 230, 54);
        quitButton = new UIButton("QUIT", 365, 415, 230, 54);
        backButton = new UIButton("BACK", 35, 585, 170, 48);
        retryButton = new UIButton("RETRY", 325, 380, 150, 50);
        menuButton = new UIButton("MAIN MENU", 495, 380, 170, 50);
        pauseButton = new UIButton("MENU", 820, 18, 105, 40);
        resumeButton = new UIButton("RESUME", 325, 380, 150, 50);

        gameState = STARTUP;
        stateFrame = 0;
        loadingTarget = "PLAY";
        restartGame();
        timer = new Timer(16, this);
        timer.start();
    }

    private void restartGame()
    {
        world = new World();
        world.setCurrentFloor(0);
        player = new Player(world.getPlayerStartX(0), world.getPlayerStartY(0));
        floorGhosts = null; // V18 uses only one active ghost for the current floor.
        ghost = createGhostForFloor(0);
        livingAgents = new ArrayList<Agent>();
        livingAgents.add(player);
        livingAgents.add(ghost);
        footsteps = new ArrayList<Footstep>();
        sonars = new ArrayList<SonarDevice>();
        floatingTexts = new ArrayList<FloatingText>();
        upPressed = false;
        downPressed = false;
        leftPressed = false;
        rightPressed = false;
        silentPressed = false;
        gameOver = false;
        playerWon = false;
        stageTwo = false;
        stagePopupFrames = 0;
        footstepCooldown = 0;
        elapsedFrames = 0;
        toxicFrames = 0;
        hpFlashFrames = 0;
        toxicFlashFrames = 0;
        hitFlashFrames = 0;
        electricFlashFrames = 0;
        screenShakeFrames = 0;
        lastHp = 5;
        lastToxic = 0;
        statusMessage = "Enter the poisoned hospital. Find keys, reach 3F, recover the Antibody Antidote.";
        deathMessage = "";
        previousGhostState = "";
        heartbeatSoundCooldown = 0;
        floorTransitionCooldown = 0;
        flickerSoundCooldown = 0;
        flashlightFlickerFrames = 0;
        flashlightFlickerStrength = 0.0;
        objectivePopupFrames = 150;
        objectiveTitle = "OBJECTIVE";
        objectiveText = "Find Blue and Red keys, then unlock the 2F stairwell.";
        finalEscapeSequence = false;
        finalEscapePulseFrames = 0;
    }

    public void actionPerformed(ActionEvent e)
    {
        stateFrame++;
        updateState();
        repaint();
    }

    private void updateState()
    {
        updateButtonAnimations();
        updateBgmForState();

        if (gameState == STARTUP && stateFrame > 105)
        {
            gameState = MAIN_MENU;
            stateFrame = 0;
        }
        else if (gameState == LOADING && stateFrame > 75)
        {
            if (loadingTarget.equals("PLAY"))
            {
                soundManager.play("click");
                restartGame();
                gameState = STORY_INTRO;
            }
            else
            {
                gameState = INSTRUCTIONS;
            }
            stateFrame = 0;
        }
        else if (gameState == STORY_INTRO && stateFrame > 245)
        {
            gameState = PLAYING;
            stateFrame = 0;
            setObjective("OBJECTIVE", "Find Blue and Red keys, then unlock the 2F stairwell.", 160);
        }
        else if (gameState == PLAYING)
        {
            updateGame();
        }
    }

    private void updateBgmForState()
    {
        if (gameState == PLAYING || gameState == PAUSED || gameState == END_SCREEN || gameState == STORY_INTRO)
        {
            soundManager.loopBgm("game");
        }
        else if (gameState == MAIN_MENU || gameState == INSTRUCTIONS || gameState == LOADING || gameState == STARTUP)
        {
            soundManager.loopBgm("menu");
        }
    }

    private void updateButtonAnimations()
    {
        playButton.update();
        instructionsButton.update();
        quitButton.update();
        backButton.update();
        retryButton.update();
        menuButton.update();
        pauseButton.update();
        resumeButton.update();
    }

    private void updateGame()
    {
        if (gameOver) return;

        int oldHp = player.getHp();
        int oldToxic = player.getToxicLevel();

        elapsedFrames++;
        updateTimedSystems();
        updateFlickeringLightAudio();
        updateFlashlightFlicker();
        player.updateBuffs();
        updatePlayerMovement();
        collectResources();
        updateElectricalSwitch();
        updateDoorOpening();
        updateFloorTransition();
        updateFootsteps();
        updateSonars();
        updateFloatingTexts();
        updateObjectivePopup();
        if (finalEscapePulseFrames > 0) finalEscapePulseFrames--;
        ghost.update(world, player, footsteps, stageTwo);
        updateGhostAudioAndHeartbeat();

        if (player.getHp() < oldHp)
        {
            hpFlashFrames = 45;
            hitFlashFrames = 40;
            screenShakeFrames = 28;
            soundManager.play("beingHit");
            floatingTexts.add(new FloatingText("-2 HP", player.getX() - 18, player.getY() - 35, new Color(255, 50, 55)));
            statusMessage = "The ghost attacked. HP decreased.";
        }
        if (player.getToxicLevel() > oldToxic)
        {
            toxicFlashFrames = 45;
        }
        if (hpFlashFrames > 0) hpFlashFrames--;
        if (toxicFlashFrames > 0) toxicFlashFrames--;
        if (hitFlashFrames > 0) hitFlashFrames--;
        if (electricFlashFrames > 0) electricFlashFrames--;
        if (screenShakeFrames > 0) screenShakeFrames--;
        lastHp = player.getHp();
        lastToxic = player.getToxicLevel();

        if (player.getToxicLevel() >= 5)
        {
            gameOver = true;
            playerWon = false;
            statusMessage = "Toxic level reached maximum.";
            deathMessage = "The toxin overtook your body before you escaped.";
            gameState = END_SCREEN;
            stateFrame = 0;
        }
        else if (player.getHp() <= 0)
        {
            gameOver = true;
            playerWon = false;
            deathMessage = "The ghost caught you. Try a quieter route next time.";
            gameState = END_SCREEN;
            stateFrame = 0;
        }
        else if (world.isExitAt(player.getX(), player.getY()))
        {
            if (player.canEscape())
            {
                gameOver = true;
                playerWon = true;
                gameState = END_SCREEN;
                stateFrame = 0;
            }
            else
            {
                statusMessage = "Elevator locked: need Antibody Antidote and electrical power.";
            }
        }
    }


    private void updateGhostAudioAndHeartbeat()
    {
        String current = ghost.getState();
        if (!current.equals(previousGhostState))
        {
            if (current.equals("CLOSE SOUND LOCK"))
            {
                soundManager.play("shock");
            }
            else if (current.equals("INVESTIGATING SOUND") || current.equals("DISTRACTED BY SONAR"))
            {
                soundManager.play("whisper");
            }
            previousGhostState = current;
        }

        if (heartbeatSoundCooldown > 0) heartbeatSoundCooldown--;
        if (current.equals("CLOSE SOUND LOCK"))
        {
            if (heartbeatSoundCooldown <= 0)
            {
                soundManager.play("heartbeat");
                heartbeatSoundCooldown = 16;
            }
        }
        else if (current.equals("INVESTIGATING SOUND") || current.equals("DISTRACTED BY SONAR"))
        {
            if (heartbeatSoundCooldown <= 0)
            {
                soundManager.play("heartbeat");
                heartbeatSoundCooldown = 36;
            }
        }
    }

    private void updateTimedSystems()
    {
        if (!stageTwo && elapsedFrames >= STAGE_TWO_START)
        {
            stageTwo = true;
            stagePopupFrames = 105;
            floatingTexts.add(new FloatingText("STAGE 2", player.getX() - 34, player.getY() - 60, new Color(255, 80, 80)));
            statusMessage = "Warning: Stage 2 has begun. The ghost is faster.";
        }

        if (stagePopupFrames > 0) stagePopupFrames--;

        toxicFrames++;
        if (toxicFrames >= TOXIC_INTERVAL)
        {
            toxicFrames = 0;
            player.increaseToxic(1);
            floatingTexts.add(new FloatingText("Toxic +1", player.getX() - 28, player.getY() - 48, new Color(160, 255, 120)));
            statusMessage = "Toxic level increased. Find Antidote to lower it.";
        }
    }

    private void updatePlayerMovement()
    {
        player.setSilentWalking(silentPressed);

        double speed;
        if (silentPressed) speed = SILENT_SPEED;
        else if (player.hasAdrenaline()) speed = ADRENALINE_SPEED;
        else speed = PLAYER_SPEED;

        double dx = 0;
        double dy = 0;

        if (upPressed)
        {
            dy -= speed;
            player.setDirection("up");
        }
        if (downPressed)
        {
            dy += speed;
            player.setDirection("down");
        }
        if (leftPressed)
        {
            dx -= speed;
            player.setDirection("left");
        }
        if (rightPressed)
        {
            dx += speed;
            player.setDirection("right");
        }

        if (dx != 0 && dy != 0)
        {
            dx *= 0.7071;
            dy *= 0.7071;
        }

        if (dx != 0 || dy != 0)
        {
            player.move(dx, dy, world);
            if (footstepCooldown <= 0)
            {
                if (silentPressed)
                {
                    footsteps.add(new Footstep(player.getX(), player.getY(), SILENT_HEARING_RANGE, 0.25, 22, "silent footstep", 1, false));
                    soundManager.play("sneak");
                    footstepCooldown = 32;
                }
                else
                {
                    footsteps.add(new Footstep(player.getX(), player.getY(), NORMAL_HEARING_RANGE, 1.0, 45, "footstep", 1, false));
                    soundManager.play("footstep");
                    footstepCooldown = 15;
                }
            }
        }

        if (footstepCooldown > 0) footstepCooldown--;
    }

    private void collectResources()
    {
        char item = world.collectItemAt(player.getX(), player.getY());
        if (item == 'S')
        {
            player.addSonar();
            soundManager.play("pickup");
            floatingTexts.add(new FloatingText("+1 Sonar", player.getX() - 20, player.getY() - 26, new Color(80, 190, 255)));
            statusMessage = "Picked up Sonar Device. Press F to throw it.";
        }
        else if (item == 'H')
        {
            player.heal(2);
            soundManager.play("drink");
            hpFlashFrames = 35;
            floatingTexts.add(new FloatingText("+2 HP", player.getX() - 18, player.getY() - 26, new Color(100, 255, 120)));
            statusMessage = "Healing Potion used: +2 HP.";
        }
        else if (item == 'A')
        {
            player.startAdrenaline();
            soundManager.play("drink");
            floatingTexts.add(new FloatingText("Speed Up!", player.getX() - 28, player.getY() - 26, new Color(255, 210, 70)));
            statusMessage = "Adrenaline Potion used: temporary speed boost.";
        }
        else if (item == 'T')
        {
            player.decreaseToxic(2);
            soundManager.play("drink");
            toxicFlashFrames = 35;
            floatingTexts.add(new FloatingText("Toxic -2", player.getX() - 28, player.getY() - 26, new Color(180, 255, 110)));
            statusMessage = "Antidote used: toxic level decreased.";
        }
        else if (item == 'M')
        {
            player.addAntibodyAntidote();
            soundManager.play("pickup");
            floatingTexts.add(new FloatingText("ANTIBODY", player.getX() - 36, player.getY() - 30, new Color(190, 255, 230)));
            statusMessage = "Antibody Antidote secured. Restore elevator power and escape.";
            setObjective("OBJECTIVE UPDATED", "Antibody secured. Find Orange and White keys, then restore elevator power.", 165);
        }
        else if (item == 'B' || item == 'R' || item == 'G' || item == 'Y' || item == 'P' || item == 'O' || item == 'W')
        {
            player.addKey(item);
            soundManager.play("key");
            String keyName = keyName(item);
            floatingTexts.add(new FloatingText(keyName, player.getX() - 38, player.getY() - 26, keyColor(item)));
            statusMessage = "Picked up " + keyName + ". Keys stay in your backpack.";
        }
    }

    private void updateDoorOpening()
    {
        char opened = world.openDoorAt(player.getX(), player.getY(), player);
        if (opened != ' ')
        {
            String label;
            Color color;
            if (opened == 'r')
            {
                label = "RED DOOR OPEN";
                color = new Color(255, 80, 80);
            }
            else if (opened == '1')
            {
                label = "2F STAIR UNLOCKED";
                color = new Color(90, 180, 255);
            }
            else if (opened == '2')
            {
                label = "3F STAIR UNLOCKED";
                color = new Color(170, 110, 255);
            }
            else if (opened == '3')
            {
                label = "ELECTRICAL ROOM OPEN";
                color = new Color(255, 230, 90);
            }
            else
            {
                label = "DOOR OPEN";
                color = new Color(90, 255, 110);
            }
            floatingTexts.add(new FloatingText(label, player.getX() - 48, player.getY() - 30, color));
            statusMessage = label + ". Keys are not consumed.";
            if (opened == '1') setObjective("OBJECTIVE UPDATED", "Reach Floor 2 and search the patient ward for three stair keys.", 155);
            else if (opened == '2') setObjective("OBJECTIVE UPDATED", "Reach Floor 3. Find the Antibody Antidote and restore elevator power.", 155);
            else if (opened == '3') setObjective("OBJECTIVE UPDATED", "Enter the Electrical Room and pull the power switch.", 145);
        }
    }

    private void updateElectricalSwitch()
    {
        if (world.isSwitchAt(player.getX(), player.getY()) && !player.isElectricalSwitchOn())
        {
            player.activateElectricalSwitch();
            soundManager.play("pull");
            screenShakeFrames = 18;
            electricFlashFrames = 34;
            floatingTexts.add(new FloatingText("POWER RESTORED", player.getX() - 54, player.getY() - 35, new Color(255, 235, 90)));
            statusMessage = "Electrical switch activated. Emergency power restored.";
            finalEscapeSequence = true;
            finalEscapePulseFrames = 180;
            setObjective("FINAL ESCAPE", "Elevator power restored. Get to the elevator with the Antibody Antidote!", 190);
        }
    }

    private void updateFlickeringLightAudio()
    {
        if (flickerSoundCooldown > 0) flickerSoundCooldown--;
        if (flickerSoundCooldown <= 0 && world.isNearFlickeringLight(player.getX(), player.getY(), 330.0))
        {
            if (Math.random() < 0.018)
            {
                soundManager.play("flicker");
                flickerSoundCooldown = 55 + (int)(Math.random() * 65);
            }
        }
    }

    private void updateFlashlightFlicker()
    {
        if (flashlightFlickerFrames > 0)
        {
            flashlightFlickerFrames--;
            return;
        }

        // Random flashlight instability: mostly stable, sometimes weak flicker, rarely a heavy flicker.
        double roll = Math.random();
        if (roll < 0.006)
        {
            flashlightFlickerFrames = 8 + (int)(Math.random() * 12);
            flashlightFlickerStrength = 0.72;
            soundManager.play("flashlightFlicker");
        }
        else if (roll < 0.025)
        {
            flashlightFlickerFrames = 4 + (int)(Math.random() * 8);
            flashlightFlickerStrength = 0.35;
            soundManager.play("flashlightFlicker");
        }
        else
        {
            flashlightFlickerStrength = 0.0;
        }
    }


    private Ghost createGhostForFloor(int floor)
    {
        double gx = world.getGhostStartX(floor);
        double gy = world.getGhostStartY(floor);
        if (floor == 0) return new SoundGhost(gx, gy);
        if (floor == 1) return new PatrolGhost(gx, gy);
        return new AggressiveGhost(gx, gy);
    }

    private void updateFloorTransition()
    {
        if (floorTransitionCooldown > 0)
        {
            floorTransitionCooldown--;
            return;
        }

        int row = world.rowFromY(player.getY());
        int col = world.colFromX(player.getX());
        char tile = world.getTile(row, col);
        int oldFloor = world.getCurrentFloor();
        int newFloor = oldFloor;

        if (tile == 'U' && world.canGoUp()) newFloor = oldFloor + 1;
        else return;

        world.setCurrentFloor(newFloor);

        // V18 floor progression is one-way. After entering a new floor,
        // the previous floor is locked behind the player for tension and performance.
        double[] safeStart = world.getSafePlayerStart(newFloor);
        player.setPosition(safeStart[0], safeStart[1]);
        ghost = createGhostForFloor(newFloor);
        livingAgents.clear();
        livingAgents.add(player);
        livingAgents.add(ghost);
        footsteps.clear();
        sonars.clear();
        previousGhostState = "";
        floorTransitionCooldown = 45;
        statusMessage = "Entered " + world.getFloorName() + ".";
        floatingTexts.add(new FloatingText(world.getFloorName(), player.getX() - 75, player.getY() - 45, new Color(220, 220, 255)));
        if (newFloor == 1) setObjective("NEW FLOOR", "Floor 2: collect Green, Yellow, and Purple keys to unlock 3F.", 165);
        else if (newFloor == 2) setObjective("NEW FLOOR", "Floor 3: recover the Antibody, restore power, and escape by elevator.", 165);
    }

    private void updateFootsteps()
    {
        for (int i = footsteps.size() - 1; i >= 0; i--)
        {
            footsteps.get(i).update();
            if (footsteps.get(i).isGone()) footsteps.remove(i);
        }
    }

    private void updateSonars()
    {
        for (int i = sonars.size() - 1; i >= 0; i--)
        {
            SonarDevice s = sonars.get(i);
            s.update(world);
            if (s.isLanded() && !s.hasCreatedSound())
            {
                footsteps.add(new Footstep(s.getX(), s.getY(), 100000.0, 3.0, 150, "sonar", 5, true));
                floatingTexts.add(new FloatingText("SONAR!", s.getX() - 28, s.getY() - 22, new Color(80, 190, 255)));
                s.markSoundCreated();
                soundManager.play("sonar");
                statusMessage = "Sonar Device created a loud distraction.";
                sonars.remove(i); // used sonar disappears after creating its sound wave
            }
        }
    }

    private void updateFloatingTexts()
    {
        for (int i = floatingTexts.size() - 1; i >= 0; i--)
        {
            floatingTexts.get(i).update();
            if (floatingTexts.get(i).isGone()) floatingTexts.remove(i);
        }
    }

    private void throwSonar()
    {
        if (gameState != PLAYING || gameOver) return;
        if (player.useSonar())
        {
            sonars.add(new SonarDevice(player.getX(), player.getY(), player.getDirection()));
            statusMessage = "Sonar Device thrown.";
        }
        else
        {
            statusMessage = "No Sonar Device in backpack.";
        }
    }

    public void paintComponent(Graphics g)
    {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);

        if (gameState == STARTUP) drawStartup(g2);
        else if (gameState == MAIN_MENU) drawMainMenu(g2);
        else if (gameState == INSTRUCTIONS) drawInstructions(g2);
        else if (gameState == LOADING) drawLoading(g2);
        else if (gameState == STORY_INTRO) drawStoryIntro(g2);
        else
        {
            drawGame(g2);
            if (gameState == END_SCREEN) drawEndScreen(g2);
            else if (gameState == PAUSED) drawPauseScreen(g2);
        }
    }

    private void drawGame(Graphics2D g2)
    {
        double cameraX = player.getX() - screenWidth / 2.0;
        double cameraY = player.getY() - screenHeight / 2.0;

        if (screenShakeFrames > 0)
        {
            double shakePower = Math.min(10, 3 + screenShakeFrames * 0.22);
            cameraX += (Math.random() * 2 - 1) * shakePower;
            cameraY += (Math.random() * 2 - 1) * shakePower;
        }

        drawWorld(g2, cameraX, cameraY);
        drawFootsteps(g2, cameraX, cameraY);
        drawSonars(g2, cameraX, cameraY);
        drawEntity(g2, ghost.getX(), ghost.getY(), cameraX, cameraY, ghostColor(), "G");
        drawEntity(g2, player.getX(), player.getY(), cameraX, cameraY, new Color(60, 210, 255), "P");
        drawFloatingTexts(g2, cameraX, cameraY);
        drawFlashlight(g2);
        drawGhostProximityOverlay(g2);
        drawHeartbeatOverlay(g2);
        drawHitOverlay(g2);
        drawElectricOverlay(g2);
        drawFinalEscapeOverlay(g2);
        drawHUD(g2);
        drawObjectivePopup(g2);
    }

    private void drawWorld(Graphics2D g2, double cameraX, double cameraY)
    {
        int startCol = Math.max(0, (int)(cameraX / tileSize) - 1);
        int startRow = Math.max(0, (int)(cameraY / tileSize) - 1);
        int endCol = Math.min(world.getCols(), startCol + screenWidth / tileSize + 4);
        int endRow = Math.min(world.getRows(), startRow + screenHeight / tileSize + 4);

        for (int r = startRow; r < endRow; r++)
        {
            for (int c = startCol; c < endCol; c++)
            {
                int x = (int)(c * tileSize - cameraX);
                int y = (int)(r * tileSize - cameraY);
                char tile = world.getTile(r, c);

                if (tile == '#')
                {
                    drawHospitalWall(g2, x, y, r, c);
                }
                else
                {
                    drawHospitalFloor(g2, x, y, r, c);

                    if ((r * 13 + c * 7 + world.getCurrentFloor() * 5) % 23 == 0) drawBloodStain(g2, x, y, r + c + world.getCurrentFloor());
                    if ((r * 17 + c * 19 + world.getCurrentFloor() * 11) % 83 == 0) drawDeadBody(g2, x, y, r + c + world.getCurrentFloor() * 13);
                    if ((r * 5 + c * 11 + world.getCurrentFloor() * 7) % 37 == 0) drawHospitalProp(g2, x, y, r + c + world.getCurrentFloor() * 20);
                }

                if (tile == 'E')
                {
                    g2.setColor(new Color(20, 100, 55));
                    g2.fillRect(x + 4, y + 4, tileSize - 8, tileSize - 8);
                    drawTileLabel(g2, "EXIT", x, y, Color.WHITE);
                }
                else if (tile == 'U') drawStairTile(g2, x, y, "UP");
                else if (tile == 'D') drawStairTile(g2, x, y, "DOWN");
                else if (tile == 'S') drawSonarPickup(g2, x, y);
                else if (tile == 'H') drawPotion(g2, x, y, new Color(220, 35, 45), "H");
                else if (tile == 'T') drawPotion(g2, x, y, new Color(75, 230, 95), "T");
                else if (tile == 'A') drawPotion(g2, x, y, new Color(65, 130, 255), "A");
                else if (tile == 'B') drawKeyIcon(g2, x, y, new Color(80, 150, 255), "B");
                else if (tile == 'R') drawKeyIcon(g2, x, y, new Color(255, 70, 70), "R");
                else if (tile == 'G') drawKeyIcon(g2, x, y, new Color(90, 255, 110), "G");
                else if (tile == 'Y') drawKeyIcon(g2, x, y, new Color(255, 225, 80), "Y");
                else if (tile == 'P') drawKeyIcon(g2, x, y, new Color(180, 90, 255), "P");
                else if (tile == 'O') drawKeyIcon(g2, x, y, new Color(255, 150, 45), "O");
                else if (tile == 'W') drawKeyIcon(g2, x, y, Color.WHITE, "W");
                else if (tile == 'M') drawAntibody(g2, x, y);
                else if (tile == 'L') drawFlickeringLight(g2, x, y, r, c);
                else if (tile == 'Q') drawElectricalSwitch(g2, x, y);
                else if (tile == 'b') drawBloodStain(g2, x, y, r + c + 777);
                else if (tile == 'd') drawDeadBody(g2, x, y, 0);
                else if (tile == 'n') drawDeadBody(g2, x, y, 1);
                else if (tile == 'p') drawDeadBody(g2, x, y, 2);
                else if (tile == 'c') drawHospitalProp(g2, x, y, 8);
                else if (tile == 'h') drawHospitalProp(g2, x, y, world.getCurrentFloor() == 1 ? 2 : 12);
                else if (tile == 'f') drawHospitalProp(g2, x, y, 0);
                else if (tile == 'v') drawHospitalProp(g2, x, y, 1);
                else if (tile == 'x') drawHospitalProp(g2, x, y, 22);
                else if (tile == '1') drawDoorTile(g2, x, y, new Color(80, 150, 255), "B+R");
                else if (tile == '2') drawDoorTile(g2, x, y, new Color(150, 90, 255), "GYP");
                else if (tile == '3') drawDoorTile(g2, x, y, new Color(240, 210, 70), "O+W");
            }
        }
    }

    private void drawHospitalFloor(Graphics2D g2, int x, int y, int r, int c)
    {
        // Dirty off-white hospital tiles. The slight color variation keeps the
        // hospital readable while still feeling old and contaminated.
        int variation = Math.abs(r * 17 + c * 31 + world.getCurrentFloor() * 9) % 18;
        Color base = new Color(156 + variation, 158 + variation, 150 + variation / 2);
        g2.setColor(base);
        g2.fillRect(x, y, tileSize, tileSize);

        g2.setColor(new Color(92, 96, 90, 85));
        g2.drawLine(x, y, x + tileSize, y);
        g2.drawLine(x, y, x, y + tileSize);
        g2.drawLine(x + tileSize / 2, y, x + tileSize / 2, y + tileSize);
        g2.drawLine(x, y + tileSize / 2, x + tileSize, y + tileSize / 2);

        if ((r * 11 + c * 7) % 19 == 0)
        {
            g2.setColor(new Color(90, 90, 80, 75));
            g2.fillRect(x + 7, y + 28, 10, 3);
            g2.fillRect(x + 18, y + 30, 6, 2);
        }
        if ((r * 5 + c * 13) % 29 == 0)
        {
            g2.setColor(new Color(70, 75, 70, 70));
            g2.drawLine(x + 10, y + 11, x + 28, y + 22);
            g2.drawLine(x + 27, y + 22, x + 38, y + 17);
        }
    }

    private void drawHospitalWall(Graphics2D g2, int x, int y, int r, int c)
    {
        // Pale green-gray hospital walls with dirty trim and cracked paint.
        g2.setColor(new Color(112, 130, 120));
        g2.fillRect(x, y, tileSize, tileSize);
        g2.setColor(new Color(142, 158, 148));
        g2.fillRect(x + 2, y + 2, tileSize - 4, 15);
        g2.setColor(new Color(76, 88, 82));
        g2.fillRect(x + 2, y + 34, tileSize - 4, 7);
        g2.setColor(new Color(42, 48, 45));
        g2.drawRect(x, y, tileSize, tileSize);

        if ((r * 23 + c * 3) % 17 == 0)
        {
            g2.setColor(new Color(55, 65, 60, 130));
            g2.drawLine(x + 12, y + 6, x + 29, y + 17);
            g2.drawLine(x + 29, y + 17, x + 22, y + 29);
        }
        if ((r + c + world.getCurrentFloor()) % 31 == 0)
        {
            g2.setColor(new Color(105, 0, 10, 110));
            g2.fillRect(x + 6, y + 28, 12, 5);
            g2.fillRect(x + 13, y + 33, 4, 7);
        }
    }


    private void drawStairTile(Graphics2D g2, int x, int y, String label)
    {
        g2.setColor(new Color(18, 18, 24));
        g2.fillRect(x + 5, y + 5, tileSize - 10, tileSize - 10);
        g2.setColor(new Color(100, 100, 118));
        for (int i = 0; i < 5; i++)
        {
            g2.fillRect(x + 10 + i * 5, y + 32 - i * 5, 24, 4);
        }
        g2.setColor(new Color(215, 215, 230));
        drawTileLabel(g2, label, x, y, Color.WHITE);
    }

    private void drawTileLabel(Graphics2D g2, String label, int x, int y, Color color)
    {
        g2.setFont(pixelFont(label.length() > 3 ? 11 : 18, Font.BOLD));
        int tx = x + (tileSize - g2.getFontMetrics().stringWidth(label)) / 2;
        int ty = y + 29;
        g2.setColor(Color.BLACK);
        g2.drawString(label, tx + 2, ty + 2);
        g2.setColor(color);
        g2.drawString(label, tx, ty);
    }

    private void drawDoorTile(Graphics2D g2, int x, int y, Color color, String label)
    {
        g2.setColor(new Color(10, 10, 12));
        g2.fillRect(x + 5, y + 4, tileSize - 10, tileSize - 8);
        g2.setColor(color);
        g2.fillRect(x + 9, y + 8, tileSize - 18, tileSize - 16);
        g2.setColor(new Color(0, 0, 0, 90));
        for (int yy = y + 10; yy < y + tileSize - 8; yy += 8) g2.drawLine(x + 9, yy, x + tileSize - 9, yy);
        drawTileLabel(g2, label, x, y, Color.WHITE);
    }

    private void drawFootsteps(Graphics2D g2, double cameraX, double cameraY)
    {
        for (Footstep f : footsteps)
        {
            int x = (int)(f.getX() - cameraX);
            int y = (int)(f.getY() - cameraY);
            int alpha = (int)(150.0 * f.getLife() / f.getMaxLife());

            if (f.getSource().equals("sonar"))
            {
                int age = f.getMaxLife() - f.getLife();
                int radius = 22 + age * 7;
                if (alpha < 0) alpha = 0;
                if (alpha > 160) alpha = 160;
                g2.setColor(new Color(70, 210, 255, alpha));
                g2.setStroke(new BasicStroke(3));
                g2.drawOval(x - radius, y - radius, radius * 2, radius * 2);
                if (age > 8)
                {
                    int r2 = radius - 45;
                    if (r2 > 0) g2.drawOval(x - r2, y - r2, r2 * 2, r2 * 2);
                }
                g2.setColor(new Color(140, 240, 255, Math.min(220, alpha + 45)));
                g2.fillRect(x - 8, y - 8, 16, 16);
            }
            else
            {
                int size = f.getSource().equals("silent footstep") ? 5 : 8;
                if (f.getSource().equals("silent footstep")) g2.setColor(new Color(120, 120, 130, alpha / 3));
                else g2.setColor(new Color(170, 170, 180, alpha));
                g2.fillRect(x - size / 2, y - size / 2, size, size);
            }
        }
    }

    private void drawSonars(Graphics2D g2, double cameraX, double cameraY)
    {
        for (SonarDevice s : sonars)
        {
            int x = (int)(s.getX() - cameraX) - 24;
            int y = (int)(s.getY() - cameraY) - 24;
            drawSonarPickup(g2, x, y);
        }
    }

    private void drawEntity(Graphics2D g2, double worldX, double worldY, double cameraX, double cameraY, Color color, String label)
    {
        int x = (int)(worldX - cameraX);
        int y = (int)(worldY - cameraY);

        if (label.equals("P"))
        {
            drawPixelPlayer(g2, x, y);
        }
        else
        {
            drawPixelGhost(g2, x, y, color);
        }
    }

    private void drawPixelPlayer(Graphics2D g2, int x, int y)
    {
        boolean moving = upPressed || downPressed || leftPressed || rightPressed;
        int step = moving && (stateFrame / 8) % 2 == 0 ? 3 : -3;

        // Dark survivor sprite: less arcade-blue, more vulnerable hospital horror.
        // Still uses clear pixel blocks so the player remains readable.
        g2.setColor(new Color(0, 0, 0, 130));
        g2.fillRect(x - 14, y + 15, 28, 8);

        // Backpack / shadow coat
        g2.setColor(new Color(20, 18, 16));
        g2.fillRect(x - 16, y - 2, 7, 19);

        // Dark jacket
        g2.setColor(new Color(32, 34, 34));
        g2.fillRect(x - 11, y - 4, 22, 21);
        g2.setColor(new Color(58, 53, 44));
        g2.fillRect(x - 6, y - 2, 12, 17);

        // Pale face and dark hair
        g2.setColor(new Color(34, 25, 20));
        g2.fillRect(x - 12, y - 17, 24, 9);
        g2.setColor(new Color(210, 190, 165));
        g2.fillRect(x - 9, y - 12, 18, 9);
        g2.setColor(new Color(12, 12, 14));
        g2.fillRect(x - 5, y - 9, 3, 3);
        g2.fillRect(x + 4, y - 9, 3, 3);

        // Flashlight direction, warm and small.
        g2.setColor(new Color(255, 218, 120));
        if (player.getDirection().equals("left"))
        {
            g2.fillRect(x - 25, y + 1, 11, 4);
            g2.setColor(new Color(255, 240, 150, 90));
            g2.fillRect(x - 34, y, 10, 6);
        }
        else if (player.getDirection().equals("right"))
        {
            g2.fillRect(x + 14, y + 1, 11, 4);
            g2.setColor(new Color(255, 240, 150, 90));
            g2.fillRect(x + 25, y, 10, 6);
        }
        else if (player.getDirection().equals("up"))
        {
            g2.fillRect(x + 7, y - 24, 4, 12);
            g2.setColor(new Color(255, 240, 150, 90));
            g2.fillRect(x + 5, y - 34, 8, 10);
        }
        else
        {
            g2.fillRect(x + 7, y + 14, 4, 12);
            g2.setColor(new Color(255, 240, 150, 90));
            g2.fillRect(x + 5, y + 25, 8, 10);
        }

        // Animated legs
        g2.setColor(new Color(18, 20, 22));
        g2.fillRect(x - 8, y + 12, 6, 9 + step);
        g2.fillRect(x + 2, y + 12, 6, 9 - step);
        g2.setColor(new Color(55, 50, 43));
        g2.fillRect(x - 9, y + 21 + step, 8, 3);
        g2.fillRect(x + 1, y + 21 - step, 8, 3);
    }

    private void drawPixelGhost(Graphics2D g2, int x, int y, Color color)
    {
        int floatOffset = (int)(Math.sin(stateFrame * 0.22) * 4);
        boolean flicker = stateFrame % 10 < 5;
        boolean close = ghost.getState().equals("CLOSE SOUND LOCK");
        boolean stunned = ghost.isStunned();
        String type = ghost.getGhostType();
        y += floatOffset;

        Color core = color;
        Color shadow = stageTwo ? new Color(65, 0, 70, 190) : new Color(10, 0, 10, 175);
        Color eyeColor = close ? new Color(255, 35, 35) : new Color(5, 5, 5);
        if (stunned)
        {
            shadow = new Color(45, 45, 45, 180);
            eyeColor = new Color(25, 25, 25);
        }

        // All ghosts keep the same AI color-state functions, but each subclass has a different costume.
        if (type.equals("Patrol"))
        {
            drawPatrolGhostCostume(g2, x, y, core, shadow, eyeColor, flicker, close, stunned);
        }
        else if (type.equals("Aggressive"))
        {
            drawAggressiveGhostCostume(g2, x, y, core, shadow, eyeColor, flicker, close, stunned);
        }
        else
        {
            drawSoundGhostCostume(g2, x, y, core, shadow, eyeColor, flicker, close, stunned);
        }
    }

    private void drawSoundGhostCostume(Graphics2D g2, int x, int y, Color core, Color shadow, Color eyeColor, boolean flicker, boolean close, boolean stunned)
    {
        // Floor 1: Cthulhu-inspired sound ghost.
        // This changes only the costume. The sound-hunting AI and all state colors still come from Ghost.java.
        Color tentacle = stunned ? new Color(85, 85, 85, 190) : (stageTwo ? new Color(80, 0, 95, 210) : new Color(20, 85, 70, 205));
        Color accent = close ? new Color(255, 30, 45, 220) : new Color(60, 220, 180, 175);

        // Deep shadow body
        g2.setColor(shadow);
        g2.fillRect(x - 28, y - 34, 56, 64);
        g2.fillRect(x - 34, y - 17, 12, 39);
        g2.fillRect(x + 22, y - 13, 12, 42);

        // Main alien robe/head mass
        g2.setColor(core.darker());
        g2.fillRect(x - 17, y - 39, 34, 12);
        g2.fillRect(x - 24, y - 29, 48, 22);
        g2.fillRect(x - 22, y - 7, 44, 31);
        g2.fillRect(x - 17, y + 24, 34, 10);

        // Tentacles under the face/body
        g2.setColor(tentacle);
        g2.fillRect(x - 21, y + 23, 6, 22);
        g2.fillRect(x - 10, y + 25, 6, 28);
        g2.fillRect(x + 1, y + 24, 6, 24);
        g2.fillRect(x + 12, y + 23, 6, 20);
        g2.fillRect(x - 30, y + 7, 7, 21);
        g2.fillRect(x + 24, y + 3, 7, 24);
        if (flicker)
        {
            g2.fillRect(x - 37, y + 19, 7, 10);
            g2.fillRect(x + 31, y + 20, 7, 10);
        }

        // Multiple small eyes, but keep close-lock red/state readable.
        g2.setColor(new Color(210, 245, 230, stunned ? 80 : 180));
        g2.fillRect(x - 15, y - 21, 8, 7);
        g2.fillRect(x + 7, y - 21, 8, 7);
        g2.fillRect(x - 4, y - 27, 8, 6);
        g2.setColor(eyeColor);
        g2.fillRect(x - 13, y - 19, 4, 4);
        g2.fillRect(x + 9, y - 19, 4, 4);
        g2.fillRect(x - 2, y - 25, 4, 3);

        // Mouth / abyss
        g2.setColor(new Color(0, 0, 0, 220));
        g2.fillRect(x - 7, y - 6, 14, 8);
        g2.fillRect(x - 4, y + 2, 8, 5);

        // State accents: purple/red in Stage 2 or close lock.
        if (stageTwo || close || flicker)
        {
            g2.setColor(close ? new Color(255, 0, 30, 170) : new Color(170, 40, 255, 145));
            g2.fillRect(x - 26, y - 31, 5, 25);
            g2.fillRect(x + 22, y - 3, 5, 28);
            g2.fillRect(x - 2, y + 32, 4, 19);
        }

        g2.setColor(accent);
        g2.fillRect(x - 34, y - 25, 6, 8);
        g2.fillRect(x + 28, y - 26, 6, 8);

        if (stunned)
        {
            drawGhostStaticLines(g2, x, y);
        }
    }

    private void drawPatrolGhostCostume(Graphics2D g2, int x, int y, Color core, Color shadow, Color eyeColor, boolean flicker, boolean close, boolean stunned)
    {
        // Floor 2: Western demon-style patrol ghost.
        // Patrol behavior remains in PatrolGhost.java; this method only changes the sprite.
        Color horn = stunned ? new Color(120, 120, 120, 160) : new Color(230, 215, 180, 190);
        Color wing = stunned ? new Color(55, 55, 55, 160) : (stageTwo ? new Color(75, 0, 90, 180) : new Color(35, 10, 15, 190));
        Color demonAccent = close ? new Color(255, 25, 30, 220) : new Color(150, 20, 20, 180);

        // Wings / cloak shadow
        g2.setColor(wing);
        g2.fillRect(x - 42, y - 24, 17, 44);
        g2.fillRect(x + 25, y - 24, 17, 44);
        g2.fillRect(x - 48, y - 9, 10, 25);
        g2.fillRect(x + 38, y - 9, 10, 25);

        // Shadow body
        g2.setColor(shadow);
        g2.fillRect(x - 29, y - 33, 58, 66);

        // Horns
        g2.setColor(horn);
        g2.fillRect(x - 24, y - 45, 8, 16);
        g2.fillRect(x - 29, y - 49, 8, 8);
        g2.fillRect(x + 16, y - 45, 8, 16);
        g2.fillRect(x + 21, y - 49, 8, 8);

        // Main demon body
        g2.setColor(core.darker());
        g2.fillRect(x - 18, y - 37, 36, 14);
        g2.fillRect(x - 24, y - 25, 48, 36);
        g2.fillRect(x - 20, y + 11, 40, 23);
        g2.fillRect(x - 25, y + 34, 8, 15);
        g2.fillRect(x - 8, y + 34, 7, 20);
        g2.fillRect(x + 3, y + 34, 7, 18);
        g2.fillRect(x + 17, y + 34, 8, 14);

        // Claw arms
        g2.setColor(demonAccent);
        g2.fillRect(x - 36, y - 2, 10, 27);
        g2.fillRect(x + 26, y - 2, 10, 27);
        g2.fillRect(x - 40, y + 22, 7, 5);
        g2.fillRect(x + 33, y + 22, 7, 5);

        // Face
        g2.setColor(new Color(230, 220, 210, stunned ? 75 : 145));
        g2.fillRect(x - 14, y - 19, 10, 10);
        g2.fillRect(x + 5, y - 19, 10, 10);
        g2.setColor(eyeColor);
        g2.fillRect(x - 12, y - 17, 6, 7);
        g2.fillRect(x + 7, y - 17, 6, 7);
        g2.setColor(new Color(0, 0, 0, 220));
        g2.fillRect(x - 8, y - 2, 16, 6);
        g2.fillRect(x - 5, y + 4, 10, 5);

        if (stageTwo || close || flicker)
        {
            g2.setColor(close ? new Color(255, 0, 25, 175) : new Color(185, 40, 255, 145));
            g2.fillRect(x - 32, y - 27, 5, 28);
            g2.fillRect(x + 27, y - 25, 5, 29);
            g2.fillRect(x - 2, y + 29, 4, 20);
        }
        if (stunned)
        {
            drawGhostStaticLines(g2, x, y);
        }
    }

    private void drawAggressiveGhostCostume(Graphics2D g2, int x, int y, Color core, Color shadow, Color eyeColor, boolean flicker, boolean close, boolean stunned)
    {
        // Floor 3: Chinese female ghost-inspired final hunter.
        // Long hair and white robe; AI difficulty remains in AggressiveGhost.java.
        Color hair = stunned ? new Color(45, 45, 45, 190) : new Color(2, 2, 5, 230);
        Color robe = stunned ? new Color(120, 120, 120, 165) : (stageTwo ? new Color(185, 165, 215, 210) : new Color(225, 222, 210, 215));
        Color shadowAccent = stageTwo ? new Color(85, 0, 105, 210) : new Color(20, 0, 10, 190);

        // Hanging hair silhouette
        g2.setColor(shadowAccent);
        g2.fillRect(x - 29, y - 48, 58, 85);
        g2.setColor(hair);
        g2.fillRect(x - 22, y - 52, 44, 16);
        g2.fillRect(x - 28, y - 38, 18, 65);
        g2.fillRect(x + 10, y - 38, 18, 65);
        g2.fillRect(x - 8, y - 44, 16, 29);
        if (flicker)
        {
            g2.fillRect(x - 32, y - 7, 6, 38);
            g2.fillRect(x + 26, y - 11, 6, 41);
        }

        // White robe and long sleeves
        g2.setColor(robe);
        g2.fillRect(x - 17, y - 31, 34, 10);
        g2.fillRect(x - 22, y - 21, 44, 43);
        g2.fillRect(x - 18, y + 22, 36, 19);
        g2.fillRect(x - 31, y - 5, 10, 42);
        g2.fillRect(x + 21, y - 5, 10, 42);
        g2.fillRect(x - 21, y + 41, 7, 16);
        g2.fillRect(x - 5, y + 41, 7, 22);
        g2.fillRect(x + 9, y + 41, 7, 18);

        // Pale face partly hidden by hair
        g2.setColor(new Color(232, 226, 212, stunned ? 75 : 180));
        g2.fillRect(x - 10, y - 31, 20, 13);
        g2.setColor(hair);
        g2.fillRect(x - 13, y - 33, 7, 25);
        g2.fillRect(x + 6, y - 33, 7, 22);

        // Eyes and mouth
        g2.setColor(close ? new Color(255, 0, 30, 230) : eyeColor);
        g2.fillRect(x - 7, y - 25, 4, 5);
        g2.fillRect(x + 4, y - 25, 4, 5);
        g2.setColor(new Color(0, 0, 0, 220));
        g2.fillRect(x - 4, y - 15, 8, 8);

        // Stage 2 / close lock aura, keeping original color-change readable.
        if (stageTwo || close || flicker)
        {
            g2.setColor(close ? new Color(255, 0, 35, 180) : new Color(170, 40, 255, 155));
            g2.fillRect(x - 32, y - 41, 5, 33);
            g2.fillRect(x + 27, y - 25, 5, 44);
            g2.fillRect(x - 2, y + 38, 4, 22);
        }
        if (stunned)
        {
            drawGhostStaticLines(g2, x, y);
        }
    }

    private void drawGhostStaticLines(Graphics2D g2, int x, int y)
    {
        g2.setColor(new Color(220, 220, 220, 145));
        g2.drawLine(x - 27, y - 29, x + 25, y + 25);
        g2.drawLine(x + 28, y - 21, x - 24, y + 20);
        g2.drawLine(x - 18, y + 36, x + 18, y + 2);
    }

    private void drawFlashlight(Graphics2D g2)
    {
        BufferedImage darkness = new BufferedImage(screenWidth, screenHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D d = darkness.createGraphics();
        d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // V21 flashlight flicker: the beam shape/range stays fixed.
        // Only brightness changes, so the cone no longer appears to shrink.
        int baseDarkness = player.isElectricalSwitchOn() ? 72 : 118;
        int flickerImpact = player.isElectricalSwitchOn() ? 45 : 82;
        int darknessAlpha = baseDarkness + (int)(flashlightFlickerStrength * flickerImpact);
        if (darknessAlpha > 210) darknessAlpha = 210;
        d.setColor(new Color(0, 0, 0, darknessAlpha));
        d.fillRect(0, 0, screenWidth, screenHeight);
        d.setComposite(AlphaComposite.Clear);

        int px = screenWidth / 2;
        int py = screenHeight / 2;
        int closeRadius = 55;
        d.fillOval(px - closeRadius, py - closeRadius, closeRadius * 2, closeRadius * 2);

        double angle = 0;
        if (player.getDirection().equals("right")) angle = 0;
        else if (player.getDirection().equals("down")) angle = Math.PI / 2;
        else if (player.getDirection().equals("left")) angle = Math.PI;
        else if (player.getDirection().equals("up")) angle = -Math.PI / 2;

        double halfSpread = Math.toRadians(22);
        int length = 560;
        int leftX = px + (int)(Math.cos(angle - halfSpread) * length);
        int leftY = py + (int)(Math.sin(angle - halfSpread) * length);
        int rightX = px + (int)(Math.cos(angle + halfSpread) * length);
        int rightY = py + (int)(Math.sin(angle + halfSpread) * length);

        Polygon cone = new Polygon();
        cone.addPoint(px, py);
        cone.addPoint(leftX, leftY);
        cone.addPoint(rightX, rightY);
        d.fillPolygon(cone);
        d.dispose();
        g2.drawImage(darkness, 0, 0, null);

        g2.setColor(new Color(80, 80, 95, 35));
        g2.fillRect(0, 0, screenWidth, screenHeight);
        int beamAlpha = 40 - (int)(flashlightFlickerStrength * 31);
        if (beamAlpha < 8) beamAlpha = 8;
        g2.setColor(new Color(255, 245, 170, beamAlpha));
        g2.fillPolygon(cone);
        int lineAlpha = 78 - (int)(flashlightFlickerStrength * 55);
        if (lineAlpha < 16) lineAlpha = 16;
        g2.setColor(new Color(255, 245, 170, lineAlpha));
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(px, py, leftX, leftY);
        g2.drawLine(px, py, rightX, rightY);
    }


    private void drawHeartbeatOverlay(Graphics2D g2)
    {
        String st = ghost.getState();
        boolean chase = st.equals("CLOSE SOUND LOCK");
        boolean investigate = st.equals("INVESTIGATING SOUND") || st.equals("DISTRACTED BY SONAR");
        if (!chase && !investigate) return;

        double rate = chase ? 0.38 : 0.20;
        int baseAlpha = chase ? 70 : 35;
        int pulse = (int)(Math.abs(Math.sin(stateFrame * rate)) * baseAlpha);
        g2.setColor(new Color(120, 0, 10, pulse));
        g2.fillRect(0, 0, screenWidth, screenHeight);

        int edge = chase ? 105 : 70;
        g2.setColor(new Color(160, 0, 12, Math.min(120, pulse + 25)));
        g2.fillRect(0, 0, screenWidth, edge / 3);
        g2.fillRect(0, screenHeight - edge / 3, screenWidth, edge / 3);
        g2.fillRect(0, 0, edge / 3, screenHeight);
        g2.fillRect(screenWidth - edge / 3, 0, edge / 3, screenHeight);
    }

    private void drawHitOverlay(Graphics2D g2)
    {
        if (hitFlashFrames <= 0) return;

        int alpha = Math.min(190, 55 + hitFlashFrames * 4);
        if (hitFlashFrames % 8 < 4) alpha += 25;
        if (alpha > 220) alpha = 220;

        // Strong horror hit feedback without detailed gore: red flash, dark edges, and pixel splatter shapes.
        g2.setColor(new Color(155, 0, 10, alpha));
        g2.fillRect(0, 0, screenWidth, screenHeight);

        g2.setColor(new Color(80, 0, 8, Math.min(210, alpha + 20)));
        int edge = 95;
        g2.fillRect(0, 0, screenWidth, edge);
        g2.fillRect(0, screenHeight - edge, screenWidth, edge);
        g2.fillRect(0, 0, edge, screenHeight);
        g2.fillRect(screenWidth - edge, 0, edge, screenHeight);

        g2.setColor(new Color(220, 0, 18, Math.min(175, alpha)));
        for (int i = 0; i < 14; i++)
        {
            int x = (i * 83 + hitFlashFrames * 17) % screenWidth;
            int y = (i * 47 + hitFlashFrames * 11) % screenHeight;
            g2.fillRect(x, y, 18 + (i % 3) * 8, 8);
            g2.fillRect(x + 8, y + 8, 8, 8);
        }
    }


    private void drawElectricOverlay(Graphics2D g2)
    {
        if (electricFlashFrames <= 0) return;

        int alpha = Math.min(190, 40 + electricFlashFrames * 5);
        if (electricFlashFrames % 6 < 3) alpha += 30;
        if (alpha > 220) alpha = 220;

        // Power-restored effect: bright electric flash, not the red hit/blood effect.
        g2.setColor(new Color(255, 245, 175, alpha));
        g2.fillRect(0, 0, screenWidth, screenHeight);

        g2.setColor(new Color(120, 210, 255, Math.min(185, alpha)));
        for (int i = 0; i < 10; i++)
        {
            int x = (i * 97 + electricFlashFrames * 23) % screenWidth;
            int y = (i * 53 + electricFlashFrames * 19) % screenHeight;
            g2.fillRect(x, y, 42, 4);
            g2.fillRect(x + 18, y - 10, 4, 24);
        }
    }


    private void setObjective(String title, String text, int frames)
    {
        objectiveTitle = title;
        objectiveText = text;
        objectivePopupFrames = frames;
    }

    private void updateObjectivePopup()
    {
        if (objectivePopupFrames > 0) objectivePopupFrames--;
    }

    private void drawObjectivePopup(Graphics2D g2)
    {
        if (objectivePopupFrames <= 0) return;
        int boxW = 620;
        int boxH = 70;
        int boxX = (screenWidth - boxW) / 2;
        int boxY = 130;
        int alpha = Math.min(220, 90 + objectivePopupFrames * 2);
        if (objectivePopupFrames < 30) alpha = Math.max(0, objectivePopupFrames * 7);

        g2.setColor(new Color(0, 0, 0, alpha));
        g2.fillRect(boxX, boxY, boxW, boxH);
        g2.setColor(new Color(255, 255, 255, Math.min(200, alpha)));
        g2.drawRect(boxX, boxY, boxW, boxH);
        g2.setColor(new Color(160, 0, 15, Math.min(190, alpha)));
        g2.fillRect(boxX + 4, boxY + 4, 7, boxH - 8);

        g2.setFont(pixelFont(16, Font.BOLD));
        g2.setColor(new Color(255, 90, 90, Math.min(255, alpha + 30)));
        drawCenteredString(g2, objectiveTitle, screenWidth / 2, boxY + 25);
        g2.setFont(pixelFont(13, Font.PLAIN));
        g2.setColor(new Color(235, 235, 235, Math.min(255, alpha + 20)));
        drawCenteredFittedString(g2, objectiveText, screenWidth / 2, boxY + 50, boxW - 40);
    }

    private void drawGhostProximityOverlay(Graphics2D g2)
    {
        if (ghost == null || gameOver) return;
        double dx = ghost.getX() - player.getX();
        double dy = ghost.getY() - player.getY();
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist > 310) return;

        double danger = 1.0 - dist / 310.0;
        if (ghost.getState().equals("CLOSE SOUND LOCK")) danger = Math.min(1.0, danger + 0.35);
        int alpha = (int)(45 + danger * 75 + Math.abs(Math.sin(stateFrame * (0.2 + danger * 0.35))) * 45);
        if (alpha > 150) alpha = 150;

        g2.setColor(new Color(120, 0, 18, alpha));
        int edge = (int)(55 + danger * 85);
        g2.fillRect(0, 0, screenWidth, edge / 2);
        g2.fillRect(0, screenHeight - edge / 2, screenWidth, edge / 2);
        g2.fillRect(0, 0, edge / 2, screenHeight);
        g2.fillRect(screenWidth - edge / 2, 0, edge / 2, screenHeight);

        if (danger > 0.72 && stateFrame % 42 < 8)
        {
            g2.setFont(pixelFont(28, Font.BOLD));
            g2.setColor(new Color(255, 45, 55, 170));
            drawCenteredString(g2, "IT IS NEAR", screenWidth / 2, 170);
        }
    }

    private void drawFinalEscapeOverlay(Graphics2D g2)
    {
        if (!finalEscapeSequence) return;
        int pulse = (int)(Math.abs(Math.sin(stateFrame * 0.22)) * 55);
        g2.setColor(new Color(255, 230, 80, 20 + pulse / 2));
        g2.fillRect(0, 0, screenWidth, screenHeight);

        if (finalEscapePulseFrames > 0)
        {
            g2.setFont(pixelFont(34, Font.BOLD));
            g2.setColor(new Color(255, 245, 130, 210));
            drawCenteredString(g2, "ELEVATOR POWER RESTORED", screenWidth / 2, 190);
            g2.setFont(pixelFont(19, Font.BOLD));
            g2.setColor(new Color(255, 255, 255, 205));
            drawCenteredString(g2, "GET TO THE ELEVATOR", screenWidth / 2, 222);
        }
    }

    private void drawHUD(Graphics2D g2)
    {
        // V21: compact two-row HUD. Every chip has fixed bounds so text cannot overlap.
        g2.setColor(new Color(0, 0, 0, 222));
        g2.fillRect(0, 0, screenWidth, 118);
        g2.setColor(new Color(255, 255, 255, 55));
        g2.drawRect(8, 8, screenWidth - 16, 102);
        g2.drawLine(0, 117, screenWidth, 117);

        drawBlockBar(g2, "HP", 18, 16, player.getHp(), 5, new Color(230, 45, 55), hpFlashFrames);
        drawBlockBar(g2, "TOXIC", 18, 54, player.getToxicLevel(), 5, new Color(70, 230, 95), toxicFlashFrames);

        drawHudChip(g2, "FLOOR", (world.getCurrentFloor() + 1) + "F", 250, 16, 92, new Color(190, 210, 255));
        drawHudChip(g2, "SONAR", "x" + player.getSonarCount(), 352, 16, 100, new Color(90, 190, 255));
        drawHudChip(g2, "KEYS", keyDisplay(), 462, 16, 205, new Color(255, 225, 105));

        String mode = silentPressed ? "SILENT" : (player.hasAdrenaline() ? "FAST" : "NORMAL");
        Color modeColor = silentPressed ? new Color(150, 230, 255) : (player.hasAdrenaline() ? new Color(100, 170, 255) : new Color(220, 220, 220));
        drawHudChip(g2, "MODE", mode, 250, 54, 112, modeColor);

        String ghostLabel = ghost.getState();
        Color ghostText = ghostLabel.contains("CLOSE") ? new Color(255, 80, 80) : new Color(215, 215, 215);
        drawHudChip(g2, "GHOST", ghostLabel, 372, 54, 170, ghostText);

        String hospital = stageTwo ? "STAGE 2" : "STAGE 1";
        Color hospitalColor = stageTwo ? new Color(190, 90, 255) : new Color(175, 175, 185);
        drawHudChip(g2, "HOSPITAL", hospital, 552, 54, 125, hospitalColor);

        pauseButton.draw(g2);

        g2.setFont(pixelFont(10, Font.BOLD));
        g2.setColor(new Color(210, 210, 210));
        drawCenteredString(g2, "WASD MOVE   SHIFT SILENT   F SONAR   MENU PAUSE", screenWidth / 2, 92);

        g2.setFont(pixelFont(10, Font.PLAIN));
        g2.setColor(new Color(190, 190, 190));
        drawCenteredFittedString(g2, statusMessage, screenWidth / 2, 108, screenWidth - 120);

        if (stagePopupFrames > 0)
        {
            int boxW = 520;
            int boxH = 96;
            int boxX = (screenWidth - boxW) / 2;
            int boxY = (screenHeight - boxH) / 2 - 40;
            float fade = Math.min(1.0f, stagePopupFrames / 25.0f);
            int alpha = (int)(185 * fade);

            g2.setColor(new Color(0, 0, 0, alpha));
            g2.fillRoundRect(boxX, boxY, boxW, boxH, 14, 14);
            g2.setColor(new Color(255, 80, 80, Math.min(255, alpha + 60)));
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(boxX, boxY, boxW, boxH, 14, 14);

            g2.setColor(new Color(255, 80, 80, Math.min(255, alpha + 70)));
            g2.setFont(pixelFont(34, Font.BOLD));
            drawCenteredString(g2, "STAGE 2 AWAKENED", screenWidth / 2, boxY + 42);
            g2.setColor(new Color(255, 255, 255, Math.min(255, alpha + 70)));
            g2.setFont(pixelFont(17, Font.PLAIN));
            drawCenteredString(g2, "Every floor is more dangerous now.", screenWidth / 2, boxY + 72);
        }
    }

    private void drawHudChip(Graphics2D g2, String label, String value, int x, int y, int w, Color valueColor)
    {
        int h = 28;
        g2.setColor(new Color(12, 12, 16, 225));
        g2.fillRect(x, y, w, h);
        g2.setColor(new Color(255, 255, 255, 90));
        g2.drawRect(x, y, w, h);
        g2.setFont(pixelFont(10, Font.BOLD));
        g2.setColor(new Color(150, 150, 160));
        g2.drawString(label, x + 7, y + 11);
        g2.setFont(pixelFont(12, Font.BOLD));
        g2.setColor(valueColor);
        drawFittedString(g2, value, x + 7, y + 24, w - 14);
    }

    private void drawFittedString(Graphics2D g2, String text, int x, int y, int maxWidth)
    {
        String shown = text;
        while (shown.length() > 3 && g2.getFontMetrics().stringWidth(shown) > maxWidth)
        {
            shown = shown.substring(0, shown.length() - 4) + "...";
        }
        g2.drawString(shown, x, y);
    }

    private void drawCenteredFittedString(Graphics2D g2, String text, int centerX, int y, int maxWidth)
    {
        String shown = text;
        while (shown.length() > 3 && g2.getFontMetrics().stringWidth(shown) > maxWidth)
        {
            shown = shown.substring(0, shown.length() - 4) + "...";
        }
        drawCenteredString(g2, shown, centerX, y);
    }

    private void drawBlockBar(Graphics2D g2, String label, int x, int y, int value, int max, Color fillColor, int flashFrames)
    {
        int shake = flashFrames > 0 ? (int)(Math.sin(flashFrames * 0.8) * 4) : 0;
        x += shake;
        g2.setFont(pixelFont(15, Font.BOLD));
        g2.setColor(Color.WHITE);
        g2.drawString(label, x, y + 18);
        int bx = x + 68;
        int by = y;
        int blockW = 25;
        int blockH = 18;
        int gap = 5;
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(bx - 5, by - 5, max * blockW + (max - 1) * gap + 10, blockH + 10, 8, 8);
        for (int i = 0; i < max; i++)
        {
            if (i < value)
            {
                if (flashFrames > 0 && flashFrames % 10 < 5) g2.setColor(Color.WHITE);
                else g2.setColor(fillColor);
                g2.fillRect(bx + i * (blockW + gap), by, blockW, blockH);
            }
            else
            {
                g2.setColor(new Color(50, 50, 55));
                g2.fillRect(bx + i * (blockW + gap), by, blockW, blockH);
            }
        }
    }

    private void drawStartup(Graphics2D g2)
    {
        // Simpler, smoother startup: fade in, hold, fade out. No chunky moving gradient.
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, screenWidth, screenHeight);

        float alpha;
        if (stateFrame < 30) alpha = stateFrame / 30.0f;
        else if (stateFrame > 75) alpha = Math.max(0, (105 - stateFrame) / 30.0f);
        else alpha = 1.0f;

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.setFont(pixelFont(54, Font.BOLD));
        String title = "CHARLI x AI";
        int tx = (screenWidth - g2.getFontMetrics().stringWidth(title)) / 2;
        int ty = screenHeight / 2;

        g2.setColor(new Color(90, 0, 0));
        g2.drawString(title, tx + 4, ty + 4);
        g2.setColor(new Color(245, 245, 245));
        g2.drawString(title, tx, ty);
        g2.setColor(new Color(180, 25, 35));
        g2.drawLine(tx, ty + 12, tx + g2.getFontMetrics().stringWidth(title), ty + 12);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
    }

    private void drawMainMenu(Graphics2D g2)
    {
        drawMenuBackground(g2);
        g2.setFont(pixelFont(62, Font.BOLD));
        drawPixelText(g2, "ECHO WARD", 280, 155, new Color(235, 235, 235), 62);
        g2.setColor(new Color(145, 0, 12));
        g2.fillRect(280, 170, 382, 6);
        g2.setColor(new Color(210, 220, 235));
        g2.setFont(pixelFont(18, Font.PLAIN));
        drawCenteredString(g2, "Recover the Antibody Antidote before the hospital turns you.", screenWidth / 2, 205);
        playButton.draw(g2);
        instructionsButton.draw(g2);
        quitButton.draw(g2);
    }

    private void drawInstructions(Graphics2D g2)
    {
        drawMenuBackground(g2);
        g2.setFont(pixelFont(42, Font.BOLD));
        g2.setColor(Color.WHITE);
        drawCenteredString(g2, "INSTRUCTIONS", screenWidth / 2, 72);

        int boxX = 55;
        int boxY = 96;
        int boxW = screenWidth - 110;
        int boxH = 450;
        g2.setColor(new Color(0, 0, 0, 185));
        g2.fillRect(boxX, boxY, boxW, boxH);
        g2.setColor(new Color(255, 255, 255, 100));
        g2.drawRect(boxX, boxY, boxW, boxH);

        int x = boxX + 32;
        int y = boxY + 34;
        int maxW = boxW - 64;
        g2.setFont(pixelFont(13, Font.BOLD));

        y = drawInstructionWrapped(g2, x, y, maxW, new String[][] { {"STORY: ", "white"}, {"A poison exploded in the hospital and turned victims into ghosts.", "gray"} });
        y = drawInstructionWrapped(g2, x, y + 6, maxW, new String[][] { {"MISSION: ", "white"}, {"Start at 1F, reach 3F, collect the ", "gray"}, {"Antibody Antidote", "cyan"}, {", restore power, and escape by elevator.", "gray"} });
        y = drawInstructionWrapped(g2, x, y + 6, maxW, new String[][] { {"MOVE: ", "white"}, {"W/A/S/D", "yellow"}, {".  SILENT WALK: ", "white"}, {"Hold SHIFT", "cyan"}, {".  SONAR: ", "white"}, {"Press F", "yellow"}, {".", "gray"} });
        y = drawInstructionWrapped(g2, x, y + 6, maxW, new String[][] { {"The ghost has ", "gray"}, {"NO EYES", "red"}, {". It hunts by ", "gray"}, {"SOUND", "cyan"}, {". Sonar can distract it across the map.", "gray"} });
        y = drawInstructionWrapped(g2, x, y + 6, maxW, new String[][] { {"F1 -> F2: ", "white"}, {"Blue", "blue"}, {" + ", "gray"}, {"Red", "red"}, {" keys.  F2 -> F3: ", "white"}, {"Green", "green"}, {" + ", "gray"}, {"Yellow", "yellow"}, {" + ", "gray"}, {"Purple", "purple"}, {" keys.", "gray"} });
        y = drawInstructionWrapped(g2, x, y + 6, maxW, new String[][] { {"Electrical Room: ", "white"}, {"Orange", "orange"}, {" + ", "gray"}, {"White", "white"}, {" keys. Then activate the switch to power the elevator.", "gray"} });
        y = drawInstructionWrapped(g2, x, y + 6, maxW, new String[][] { {"TOXIN: ", "green"}, {"Staying too long raises toxic level. At 5, you become one of them.", "gray"} });
        y = drawInstructionWrapped(g2, x, y + 6, maxW, new String[][] { {"RESOURCES: ", "white"}, {"Red potion", "red"}, {" heals, ", "gray"}, {"Blue potion", "blue"}, {" speeds you up, ", "gray"}, {"Green potion", "green"}, {" lowers toxin.", "gray"} });
        drawInstructionWrapped(g2, x, y + 6, maxW, new String[][] { {"RESTART: ", "white"}, {"Press R", "yellow"}, {" after winning or losing.", "gray"} });

        backButton.draw(g2);
    }

    private int drawInstructionWrapped(Graphics2D g2, int x, int y, int maxWidth, String[][] parts)
    {
        int currentX = x;
        int currentY = y;
        int lineH = g2.getFontMetrics().getHeight() + 4;

        for (int i = 0; i < parts.length; i++)
        {
            String colorName = parts[i][1];
            String[] words = parts[i][0].split("(?<= )");
            for (int j = 0; j < words.length; j++)
            {
                String word = words[j];
                int w = g2.getFontMetrics().stringWidth(word);
                if (currentX > x && currentX + w > x + maxWidth)
                {
                    currentX = x;
                    currentY += lineH;
                }
                g2.setColor(instructionColor(colorName));
                g2.drawString(word, currentX, currentY);
                currentX += w;
            }
        }
        return currentY + lineH;
    }

    private void drawInstructionLine(Graphics2D g2, int x, int y, String[][] parts)
    {
        drawInstructionWrapped(g2, x, y, screenWidth - x - 80, parts);
    }

    private Color instructionColor(String name)
    {
        if (name.equals("red")) return new Color(255, 70, 80);
        if (name.equals("green")) return new Color(90, 255, 120);
        if (name.equals("blue")) return new Color(90, 160, 255);
        if (name.equals("cyan")) return new Color(100, 230, 255);
        if (name.equals("yellow")) return new Color(255, 225, 95);
        if (name.equals("purple")) return new Color(190, 110, 255);
        if (name.equals("orange")) return new Color(255, 150, 45);
        if (name.equals("gray")) return new Color(205, 205, 210);
        return Color.WHITE;
    }

    private int drawWrappedText(Graphics2D g2, String text, int x, int y, int maxWidth, int lineHeight)
    {
        String[] words = text.split(" ");
        String line = "";
        for (String word : words)
        {
            String test = line.length() == 0 ? word : line + " " + word;
            if (g2.getFontMetrics().stringWidth(test) > maxWidth)
            {
                g2.drawString(line, x, y);
                y += lineHeight;
                line = word;
            }
            else
            {
                line = test;
            }
        }
        if (line.length() > 0)
        {
            g2.drawString(line, x, y);
            y += lineHeight;
        }
        return y;
    }


    private void drawStoryIntro(Graphics2D g2)
    {
        drawMenuBackground(g2);
        int alpha = Math.min(255, stateFrame * 5);
        if (stateFrame > 200) alpha = Math.max(0, 255 - (stateFrame - 200) * 8);

        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRect(85, 120, screenWidth - 170, 395);
        g2.setColor(new Color(255, 255, 255, 85));
        g2.drawRect(85, 120, screenWidth - 170, 395);

        g2.setFont(pixelFont(36, Font.BOLD));
        g2.setColor(new Color(255, 70, 80, alpha));
        drawCenteredString(g2, "ECHO WARD: INCIDENT REPORT", screenWidth / 2, 175);

        g2.setFont(pixelFont(18, Font.PLAIN));
        g2.setColor(new Color(230, 230, 235, alpha));
        int y = 240;
        drawCenteredString(g2, "A poison leak was reported at Charli General Hospital.", screenWidth / 2, y);
        drawCenteredString(g2, "Emergency power failed. The upper floors went silent.", screenWidth / 2, y + 42);
        drawCenteredString(g2, "Some patients and staff changed into sound-hunting ghosts.", screenWidth / 2, y + 84);
        drawCenteredString(g2, "Retrieve the Antibody Antidote from Floor 3.", screenWidth / 2, y + 126);
        drawCenteredString(g2, "Restore elevator power. Escape before the toxin takes you.", screenWidth / 2, y + 168);

        g2.setFont(pixelFont(13, Font.BOLD));
        g2.setColor(new Color(255, 230, 120, alpha));
        drawCenteredString(g2, "Loading mission...", screenWidth / 2, 475);
    }

    private void drawLoading(Graphics2D g2)
    {
        drawMenuBackground(g2);
        g2.setColor(new Color(240, 240, 240));
        g2.setFont(pixelFont(42, Font.BOLD));
        String dots = "";
        int count = (stateFrame / 15) % 4;
        for (int i = 0; i < count; i++) dots += ".";
        g2.drawString("LOADING" + dots, 365, 300);
        g2.setStroke(new BasicStroke(3));
        g2.setColor(Color.WHITE);
        g2.drawRect(300, 335, 360, 22);
        int blocks = Math.min(18, stateFrame / 4);
        g2.setColor(new Color(165, 0, 14));
        for (int i = 0; i < blocks; i++) g2.fillRect(306 + i * 19, 340, 14, 12);
    }

    private void drawMenuBackground(Graphics2D g2)
    {
        g2.setColor(new Color(6, 6, 10));
        g2.fillRect(0, 0, screenWidth, screenHeight);

        // Pixel grid background.
        g2.setColor(new Color(30, 30, 38));
        for (int x = 0; x < screenWidth; x += 32) g2.drawLine(x, 0, x, screenHeight);
        for (int y = 0; y < screenHeight; y += 32) g2.drawLine(0, y, screenWidth, y);

        // Blood-red blocks and scan lines for horror/sci-fi pixel art.
        g2.setColor(new Color(95, 0, 8, 80));
        for (int i = 0; i < 18; i++)
        {
            int bx = (i * 137 + stateFrame * 2) % screenWidth;
            int by = (i * 83) % screenHeight;
            g2.fillRect(bx, by, 24, 8);
            g2.fillRect(bx + 8, by + 8, 8, 8);
        }

        g2.setColor(new Color(255, 255, 255, 22));
        for (int y = stateFrame % 12; y < screenHeight; y += 12) g2.drawLine(0, y, screenWidth, y);
    }

    private void drawEndScreen(Graphics2D g2)
    {
        g2.setColor(new Color(0, 0, 0, 205));
        g2.fillRect(0, 0, screenWidth, screenHeight);

        int centerX = screenWidth / 2;
        g2.setColor(Color.WHITE);
        g2.setFont(pixelFont(50, Font.BOLD));
        if (playerWon) drawCenteredString(g2, "YOU ESCAPED", centerX, 300);
        else drawCenteredString(g2, "GAME OVER", centerX, 300);

        g2.setFont(pixelFont(21, Font.PLAIN));
        if (playerWon) drawCenteredString(g2, "You escaped with the Antibody Antidote by restoring elevator power.", centerX, 345);
        else drawCenteredString(g2, deathMessage.length() > 0 ? deathMessage : "You failed to escape the poisoned ward.", centerX, 345);

        retryButton.draw(g2);
        menuButton.draw(g2);
    }


    private void drawPauseScreen(Graphics2D g2)
    {
        g2.setColor(new Color(0, 0, 0, 210));
        g2.fillRect(0, 0, screenWidth, screenHeight);

        g2.setColor(Color.WHITE);
        g2.setFont(pixelFont(50, Font.BOLD));
        drawCenteredString(g2, "PAUSED", screenWidth / 2, 285);

        g2.setFont(pixelFont(18, Font.PLAIN));
        g2.setColor(new Color(220, 220, 220));
        drawCenteredString(g2, "Choose an option below.", screenWidth / 2, 325);

        resumeButton.draw(g2);
        menuButton.draw(g2);
    }

    private void drawCenteredString(Graphics2D g2, String text, int centerX, int baselineY)
    {
        int textWidth = g2.getFontMetrics().stringWidth(text);
        g2.drawString(text, centerX - textWidth / 2, baselineY);
    }

    private Font pixelFont(int size, int style)
    {
        return new Font("Monospaced", style, size);
    }

    private void drawPixelText(Graphics2D g2, String text, int x, int y, Color color, int size)
    {
        g2.setFont(pixelFont(size, Font.BOLD));
        g2.setColor(Color.BLACK);
        g2.drawString(text, x + 3, y + 3);
        g2.setColor(color);
        g2.drawString(text, x, y);
    }

    private void drawBloodStain(Graphics2D g2, int x, int y, int seed)
    {
        // Larger pixel stains and drag marks. Horror-styled, but not detailed/gory.
        g2.setColor(new Color(110, 0, 10, 160));
        g2.fillRect(x + 6, y + 10, 24, 13);
        g2.fillRect(x + 18, y + 22, 15, 11);
        g2.fillRect(x + 4 + seed % 10, y + 32, 10, 7);
        g2.fillRect(x + 33 - seed % 8, y + 7, 9, 8);
        g2.fillRect(x + 12, y + 38, 24, 4);
        g2.setColor(new Color(45, 0, 4, 135));
        g2.fillRect(x + 11, y + 14, 11, 5);
        g2.fillRect(x + 28, y + 26, 7, 5);
    }

    private void drawDeadBody(Graphics2D g2, int x, int y, int seed)
    {
        int type = Math.abs(seed) % 4;
        g2.setColor(new Color(75, 0, 8, 150));
        g2.fillRect(x + 7, y + 34, 34, 7);
        g2.fillRect(x + 33, y + 27, 8, 8);

        if (type == 0) // fallen doctor with white coat
        {
            g2.setColor(new Color(18, 18, 22, 205));
            g2.fillRect(x + 12, y + 28, 30, 8);
            g2.setColor(new Color(210, 215, 215, 215));
            g2.fillRect(x + 17, y + 16, 20, 18);
            g2.fillRect(x + 13, y + 22, 7, 11);
            g2.fillRect(x + 35, y + 22, 7, 11);
            g2.setColor(new Color(220, 225, 225, 215));
            g2.fillRect(x + 22, y + 9, 11, 9);
            g2.setColor(new Color(175, 0, 15, 190));
            g2.fillRect(x + 26, y + 20, 2, 7);
            g2.fillRect(x + 24, y + 22, 6, 2);
        }
        else if (type == 1) // nurse silhouette
        {
            g2.setColor(new Color(210, 215, 225, 210));
            g2.fillRect(x + 20, y + 15, 18, 18);
            g2.fillRect(x + 14, y + 25, 28, 8);
            g2.setColor(new Color(70, 90, 115, 210));
            g2.fillRect(x + 12, y + 32, 33, 7);
            g2.setColor(new Color(235, 235, 240, 220));
            g2.fillRect(x + 23, y + 8, 11, 8);
            g2.setColor(new Color(190, 0, 18, 190));
            g2.fillRect(x + 27, y + 9, 2, 6);
            g2.fillRect(x + 25, y + 11, 6, 2);
        }
        else if (type == 2) // patient in gown
        {
            g2.setColor(new Color(105, 170, 180, 210));
            g2.fillRect(x + 14, y + 20, 30, 14);
            g2.setColor(new Color(210, 190, 165, 210));
            g2.fillRect(x + 38, y + 17, 10, 9);
            g2.setColor(new Color(22, 22, 28, 200));
            g2.fillRect(x + 8, y + 31, 26, 7);
            g2.setColor(new Color(140, 0, 12, 170));
            g2.fillRect(x + 18, y + 35, 23, 6);
        }
        else // medical cart accident / covered body
        {
            g2.setColor(new Color(170, 175, 180, 210));
            g2.fillRect(x + 9, y + 23, 36, 12);
            g2.setColor(new Color(95, 100, 110, 210));
            g2.fillRect(x + 11, y + 35, 6, 5);
            g2.fillRect(x + 36, y + 35, 6, 5);
            g2.setColor(new Color(150, 0, 15, 175));
            g2.fillRect(x + 23, y + 26, 12, 5);
            g2.fillRect(x + 36, y + 31, 7, 6);
        }
    }

    private void drawHospitalProp(Graphics2D g2, int x, int y, int seed)
    {
        int floor = world.getCurrentFloor();
        int type = Math.abs(seed + floor * 3) % 5;
        if (floor == 0 && type == 0) // front desk / counter
        {
            g2.setColor(new Color(76, 56, 42, 165));
            g2.fillRect(x + 5, y + 24, 38, 12);
            g2.setColor(new Color(120, 90, 55, 150));
            g2.fillRect(x + 8, y + 18, 28, 6);
        }
        else if (floor == 0 && type == 1) // pharmacy shelf
        {
            g2.setColor(new Color(75, 85, 90, 150));
            g2.fillRect(x + 8, y + 9, 32, 30);
            g2.setColor(new Color(120, 200, 210, 120));
            g2.fillRect(x + 12, y + 14, 5, 7);
            g2.fillRect(x + 22, y + 24, 5, 7);
            g2.fillRect(x + 32, y + 14, 5, 7);
        }
        else if (floor == 1 && type <= 2) // hospital bed
        {
            g2.setColor(new Color(150, 160, 170, 160));
            g2.fillRect(x + 7, y + 18, 35, 15);
            g2.setColor(new Color(210, 215, 220, 160));
            g2.fillRect(x + 10, y + 15, 12, 8);
            g2.setColor(new Color(70, 75, 80, 160));
            g2.fillRect(x + 10, y + 34, 4, 6);
            g2.fillRect(x + 35, y + 34, 4, 6);
        }
        else if (floor == 1 && type == 3) // pushcart
        {
            g2.setColor(new Color(100, 110, 120, 160));
            g2.fillRect(x + 10, y + 18, 28, 14);
            g2.setColor(new Color(190, 205, 210, 160));
            g2.drawRect(x + 10, y + 18, 28, 14);
            g2.fillRect(x + 13, y + 34, 5, 5);
            g2.fillRect(x + 31, y + 34, 5, 5);
        }
        else if (floor == 2 && type <= 2) // lab table / toxic container
        {
            g2.setColor(new Color(80, 90, 95, 165));
            g2.fillRect(x + 8, y + 25, 34, 9);
            g2.setColor(new Color(80, 255, 120, 120));
            g2.fillRect(x + 14, y + 15, 6, 10);
            g2.fillRect(x + 28, y + 13, 7, 12);
        }
        else // broken equipment
        {
            g2.setColor(new Color(70, 75, 80, 150));
            g2.fillRect(x + 12, y + 16, 18, 18);
            g2.fillRect(x + 31, y + 28, 10, 5);
            g2.setColor(new Color(180, 0, 14, 115));
            g2.fillRect(x + 10, y + 35, 24, 5);
        }
    }

    private void drawFlickeringLight(Graphics2D g2, int x, int y, int r, int c)
    {
        int flicker = Math.abs((stateFrame * 7 + r * 13 + c * 17) % 80);
        boolean on = flicker < 16 || (flicker > 31 && flicker < 37) || flicker > 72;
        g2.setColor(new Color(35, 35, 28));
        g2.fillRect(x + 13, y + 8, 22, 10);
        g2.setColor(on ? new Color(255, 245, 160, 210) : new Color(90, 80, 50, 90));
        g2.fillRect(x + 16, y + 11, 16, 5);
        if (on)
        {
            g2.setColor(new Color(255, 240, 120, 45));
            g2.fillRect(x - 18, y - 18, tileSize + 36, tileSize + 36);
        }
    }

    private void drawElectricalSwitch(Graphics2D g2, int x, int y)
    {
        g2.setColor(new Color(18, 18, 22));
        g2.fillRect(x + 10, y + 8, 28, 34);
        g2.setColor(new Color(180, 180, 170));
        g2.drawRect(x + 10, y + 8, 28, 34);
        g2.setColor(player != null && player.isElectricalSwitchOn() ? new Color(90, 255, 120) : new Color(255, 70, 70));
        g2.fillRect(x + 20, y + 16, 8, 18);
        drawTileLabel(g2, "PWR", x, y, Color.WHITE);
    }

    private void drawAntibody(Graphics2D g2, int x, int y)
    {
        g2.setColor(new Color(10, 14, 18));
        g2.fillRect(x + 12, y + 10, 24, 28);
        g2.setColor(new Color(160, 255, 230));
        g2.fillRect(x + 16, y + 15, 16, 18);
        g2.setColor(Color.WHITE);
        g2.fillRect(x + 21, y + 18, 6, 12);
        g2.fillRect(x + 18, y + 21, 12, 6);
        drawTileLabel(g2, "ANTI", x, y, new Color(190, 255, 235));
    }


    private void drawPotion(Graphics2D g2, int x, int y, Color liquid, String label)
    {
        // Pixel potion bottle.
        g2.setColor(new Color(12, 12, 18));
        g2.fillRect(x + 17, y + 7, 14, 6);
        g2.fillRect(x + 13, y + 13, 22, 26);
        g2.setColor(new Color(220, 230, 235));
        g2.fillRect(x + 19, y + 8, 10, 4);
        g2.setColor(new Color(80, 90, 105));
        g2.drawRect(x + 13, y + 13, 22, 26);
        g2.setColor(liquid);
        g2.fillRect(x + 16, y + 24, 16, 12);
        g2.setColor(new Color(255, 255, 255, 95));
        g2.fillRect(x + 18, y + 16, 4, 7);
        g2.setFont(pixelFont(9, Font.BOLD));
        g2.setColor(Color.WHITE);
        g2.drawString(label, x + 19, y + 35);
    }

    private void drawSonarPickup(Graphics2D g2, int x, int y)
    {
        // Pixel grenade-like throwable.
        g2.setColor(new Color(15, 15, 18));
        g2.fillRect(x + 16, y + 13, 20, 23);
        g2.setColor(new Color(40, 140, 170));
        g2.fillRect(x + 18, y + 15, 16, 19);
        g2.setColor(new Color(10, 55, 70));
        g2.drawRect(x + 18, y + 15, 16, 19);
        g2.setColor(new Color(220, 220, 220));
        g2.fillRect(x + 21, y + 8, 10, 6);
        g2.fillRect(x + 29, y + 10, 8, 3);
        g2.setColor(new Color(160, 245, 255));
        g2.fillRect(x + 22, y + 20, 8, 3);
        g2.fillRect(x + 22, y + 26, 8, 3);
    }

    private void drawKeyIcon(Graphics2D g2, int x, int y, Color color, String letter)
    {
        g2.setColor(color);
        g2.fillRect(x + 13, y + 18, 18, 8);
        g2.fillRect(x + 27, y + 24, 5, 8);
        g2.fillRect(x + 34, y + 24, 5, 6);
        g2.fillRect(x + 9, y + 14, 10, 10);
        g2.setColor(Color.BLACK);
        g2.fillRect(x + 12, y + 17, 4, 4);
        g2.setColor(Color.WHITE);
        g2.setFont(pixelFont(10, Font.BOLD));
        g2.drawString(letter, x + 20, y + 17);
    }

    private Color keyColor(char item)
    {
        if (item == 'B') return new Color(80, 150, 255);
        if (item == 'R') return new Color(255, 80, 80);
        if (item == 'G') return new Color(90, 255, 110);
        if (item == 'Y') return new Color(255, 225, 80);
        if (item == 'P') return new Color(180, 90, 255);
        if (item == 'O') return new Color(255, 150, 45);
        return Color.WHITE;
    }

    private String keyName(char item)
    {
        if (item == 'B') return "Blue Key";
        if (item == 'R') return "Red Key";
        if (item == 'G') return "Green Key";
        if (item == 'Y') return "Yellow Key";
        if (item == 'P') return "Purple Key";
        if (item == 'O') return "Orange Key";
        if (item == 'W') return "White Key";
        return "Key";
    }

    private Color ghostColor()
    {
        if (ghost.isStunned()) return new Color(120, 120, 120);
        if (stageTwo) return new Color(150, 30, 220);
        return new Color(210, 40, 50);
    }

    private String keyDisplay()
    {
        return (player.hasBlueKey() ? "B" : "_")
            + (player.hasRedKey() ? "R" : "_")
            + (player.hasGreenKey() ? "G" : "_")
            + (player.hasYellowKey() ? "Y" : "_")
            + (player.hasPurpleKey() ? "P" : "_")
            + (player.hasOrangeKey() ? "O" : "_")
            + (player.hasWhiteKey() ? "W" : "_");
    }

    private String objectiveDisplay()
    {
        String antibody = player.hasAntibodyAntidote() ? "A" : "_";
        String power = player.isElectricalSwitchOn() ? "P" : "_";
        return antibody + power;
    }

    private void drawFloatingTexts(Graphics2D g2, double cameraX, double cameraY)
    {
        for (FloatingText t : floatingTexts)
        {
            t.draw(g2, cameraX, cameraY);
        }
    }

    public void keyPressed(KeyEvent e)
    {
        int key = e.getKeyCode();
        if (gameState == PLAYING)
        {
            if (key == KeyEvent.VK_W) upPressed = true;
            else if (key == KeyEvent.VK_S) downPressed = true;
            else if (key == KeyEvent.VK_A) leftPressed = true;
            else if (key == KeyEvent.VK_D) rightPressed = true;
            else if (key == KeyEvent.VK_SHIFT) silentPressed = true;
            else if (key == KeyEvent.VK_F) throwSonar();
            else if (key == KeyEvent.VK_R) restartGame();
        }
        else if (gameState == END_SCREEN && key == KeyEvent.VK_R)
        {
            restartGame();
            gameState = PLAYING;
            stateFrame = 0;
        }
    }

    public void keyReleased(KeyEvent e)
    {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_W) upPressed = false;
        else if (key == KeyEvent.VK_S) downPressed = false;
        else if (key == KeyEvent.VK_A) leftPressed = false;
        else if (key == KeyEvent.VK_D) rightPressed = false;
        else if (key == KeyEvent.VK_SHIFT) silentPressed = false;
    }

    public void keyTyped(KeyEvent e) { }

    public void mouseMoved(MouseEvent e)
    {
        playButton.setHover(playButton.contains(e.getX(), e.getY()));
        instructionsButton.setHover(instructionsButton.contains(e.getX(), e.getY()));
        quitButton.setHover(quitButton.contains(e.getX(), e.getY()));
        backButton.setHover(backButton.contains(e.getX(), e.getY()));
        retryButton.setHover(retryButton.contains(e.getX(), e.getY()));
        menuButton.setHover(menuButton.contains(e.getX(), e.getY()));
        pauseButton.setHover(pauseButton.contains(e.getX(), e.getY()));
        resumeButton.setHover(resumeButton.contains(e.getX(), e.getY()));
    }

    public void mouseDragged(MouseEvent e) { }

    public void mousePressed(MouseEvent e)
    {
        int mx = e.getX();
        int my = e.getY();
        if (gameState == MAIN_MENU)
        {
            if (playButton.contains(mx, my))
            {
                soundManager.play("click");
                loadingTarget = "PLAY";
                gameState = LOADING;
                stateFrame = 0;
            }
            else if (instructionsButton.contains(mx, my))
            {
                soundManager.play("click");
                loadingTarget = "INSTRUCTIONS";
                gameState = LOADING;
                stateFrame = 0;
            }
            else if (quitButton.contains(mx, my))
            {
                soundManager.play("click");
                System.exit(0);
            }
        }
        else if (gameState == INSTRUCTIONS)
        {
            if (backButton.contains(mx, my))
            {
                soundManager.play("click");
                gameState = MAIN_MENU;
                stateFrame = 0;
            }
        }
        else if (gameState == PLAYING)
        {
            if (pauseButton.contains(mx, my))
            {
                soundManager.play("click");
                gameState = PAUSED;
                stateFrame = 0;
            }
        }
        else if (gameState == PAUSED)
        {
            if (resumeButton.contains(mx, my))
            {
                soundManager.play("click");
                gameState = PLAYING;
                stateFrame = 0;
            }
            else if (menuButton.contains(mx, my))
            {
                soundManager.play("click");
                gameState = MAIN_MENU;
                stateFrame = 0;
            }
        }
        else if (gameState == END_SCREEN)
        {
            if (retryButton.contains(mx, my))
            {
                soundManager.play("click");
                restartGame();
                gameState = PLAYING;
                stateFrame = 0;
            }
            else if (menuButton.contains(mx, my))
            {
                soundManager.play("click");
                gameState = MAIN_MENU;
                stateFrame = 0;
            }
        }
        requestFocusInWindow();
    }

    public void mouseReleased(MouseEvent e) { }
    public void mouseClicked(MouseEvent e) { }
    public void mouseEntered(MouseEvent e) { }
    public void mouseExited(MouseEvent e) { }

    private class UIButton
    {
        private String text;
        private Rectangle rect;
        private boolean hover;
        private double glow;

        public UIButton(String text, int x, int y, int w, int h)
        {
            this.text = text;
            rect = new Rectangle(x, y, w, h);
            hover = false;
            glow = 0;
        }

        public boolean contains(int x, int y)
        {
            return rect.contains(x, y);
        }

        public void setHover(boolean value)
        {
            hover = value;
        }

        public void update()
        {
            if (hover && glow < 1.0) glow += 0.12;
            else if (!hover && glow > 0.0) glow -= 0.12;
            if (glow < 0) glow = 0;
            if (glow > 1) glow = 1;
        }

        public void draw(Graphics2D g2)
        {
            int grow = (int)(glow * 4);
            int x = rect.x - grow;
            int y = rect.y - grow;
            int w = rect.width + grow * 2;
            int h = rect.height + grow * 2;

            g2.setColor(new Color(0, 0, 0, 210));
            g2.fillRect(x, y, w, h);
            g2.setColor(new Color(100, 0, 8, 55 + (int)(glow * 90)));
            g2.fillRect(x + 4, y + 4, w - 8, h - 8);

            g2.setStroke(new BasicStroke(2));
            g2.setColor(new Color(255, 255, 255, 180 + (int)(glow * 70)));
            g2.drawRect(x, y, w, h);
            g2.drawRect(x + 4, y + 4, w - 8, h - 8);

            g2.setColor(new Color(170, 0, 12, 160 + (int)(glow * 75)));
            g2.fillRect(x, y, 8, 8);
            g2.fillRect(x + w - 8, y, 8, 8);
            g2.fillRect(x, y + h - 8, 8, 8);
            g2.fillRect(x + w - 8, y + h - 8, 8, 8);

            g2.setFont(pixelFont(22, Font.BOLD));
            int tx = x + (w - g2.getFontMetrics().stringWidth(text)) / 2;
            int ty = y + h / 2 + 8;
            g2.setColor(Color.BLACK);
            g2.drawString(text, tx + 2, ty + 2);
            g2.setColor(Color.WHITE);
            g2.drawString(text, tx, ty);
        }
    }
}