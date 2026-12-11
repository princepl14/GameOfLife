package com.princepl14.ui;

import com.princepl14.model.LifeEngine;
import com.princepl14.model.Pattern;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GamePanel extends JPanel {

    public static final int CELL_SIZE = 8;

    private static final Color BG_COLOR = new Color(18, 22, 20);
    private static final Color GRID_LINE = new Color(28, 34, 30);
    private static final Color NEWBORN_COLOR = new Color(110, 235, 131);
    private static final Color MATURE_COLOR = new Color(255, 209, 102);
    private static final Color BLOOM_COLOR = new Color(239, 71, 111);
    private static final Color OLD_COLOR = new Color(160, 108, 213);
    private static final Color HUD_BG_COLOR = new Color(0, 0, 0, 160);
    private static final Color TRAVELER_CORE_COLOR = new Color(235, 248, 255);
    private static final Color TRAVELER_AURA_COLOR = new Color(110, 210, 255);
    private static final Color PYRAMID_DARK_COLOR  = new Color(32, 34, 42);
    private static final Color PYRAMID_GOLD_COLOR  = new Color(255, 175, 40);

    private final boolean isIntroMode;
    private final Runnable onIntroFinished;
    private final LifeEngine engine;
    private final Timer timer;

    public GamePanel(int rows, int columns, Runnable onIntroFinished){
        this.isIntroMode = true;
        this.onIntroFinished = onIntroFinished;
        this.engine = new LifeEngine(rows, columns);
        this.engine.loadDestinyIntroScene();
        setPreferredSize(new Dimension(columns * CELL_SIZE, rows * CELL_SIZE));
        setBackground(BG_COLOR);
        setFocusable(true);
        this.timer = new Timer(120, e -> {
            engine.step();
            repaint();
        });
        Timer introDelayTimer = new Timer(2000, e -> timer.start());
        introDelayTimer.setRepeats(false);
        introDelayTimer.start();
        setupIntroListeners(introDelayTimer);
    }

    public GamePanel(int rows, int columns){
        this.isIntroMode = false;
        this.onIntroFinished = null;
        this.engine = new LifeEngine(rows, columns);
        this.engine.seedRandom(0.25);
        setPreferredSize(new Dimension(columns * CELL_SIZE, rows * CELL_SIZE));
        setBackground(BG_COLOR);
        setFocusable(true);
        this.timer = new Timer(150, e ->{
            boolean isStabilized = engine.step();
            repaint();
            if(isStabilized){
                ((Timer) e.getSource()).stop();
                String msg = engine.hasAliveCells()
                        ? "Мир стабилизируется небольшими островками жизни."
                        : "Мир стабилизируется отсутствием жизни.";
                JOptionPane.showMessageDialog(this, msg,"Финал симуляции", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        setupInputListeners();
        this.timer.start();

    }
    private void setupInputListeners(){
        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                handleMouseDraw(e);
            }
            @Override
            public void mousePressed(MouseEvent e) {
                handleMouseDraw(e);
            }
        };
        addMouseListener(mouseAdapter);
        addMouseMotionListener(mouseAdapter);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()){
                    case KeyEvent.VK_SPACE -> {
                        if(timer.isRunning()) timer.stop();
                        else timer.start();
                    }
                    case KeyEvent.VK_R -> {
                        engine.seedRandom(0.25);
                        if(!timer.isRunning()) timer.start();
                        repaint();
                    }
                    case KeyEvent.VK_C -> {
                        engine.clear();
                        timer.stop();
                        repaint();
                    }
                    case KeyEvent.VK_EQUALS -> timer.setDelay(Math.max(20, timer.getDelay() - 25));
                    case KeyEvent.VK_MINUS -> timer.setDelay(timer.getDelay() + 25);
                    case KeyEvent.VK_1 -> spawnPreset(Pattern.GLIDER, e.isShiftDown());
                    case KeyEvent.VK_2 -> spawnPreset(Pattern.LWSS, e.isShiftDown());
                    case KeyEvent.VK_3 -> spawnPreset(Pattern.PULSAR, e.isShiftDown()); // Убрать проверку стабил
                    case KeyEvent.VK_4 -> spawnPreset(Pattern.GOSPER_GLIDER_GUN, e.isShiftDown());
                    case KeyEvent.VK_S -> {
                        engine.setAutoStopEnabled(!engine.isAutoStopEnabled());
                        repaint();
                    }
                }
            }
        });
    }
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        int rows = engine.getRows();
        int columns = engine.getColumns();
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                byte age = engine.getCellAge(row, column);
                if (age == LifeEngine.DEAD_STATE) {
                    graphics.setColor(GRID_LINE);
                } else if (isIntroMode) {
                    if (column < columns / 2) {
                        graphics.setColor(age == LifeEngine.OLD_AGE
                                ? TRAVELER_CORE_COLOR
                                : TRAVELER_AURA_COLOR);
                    } else {
                        graphics.setColor(age == LifeEngine.NEWBORN_AGE
                                ? PYRAMID_GOLD_COLOR
                                : PYRAMID_DARK_COLOR);
                    }
                } else {
                    graphics.setColor(switch (age) {
                        case LifeEngine.NEWBORN_AGE -> NEWBORN_COLOR;
                        case LifeEngine.MATURE_AGE -> MATURE_COLOR;
                        case LifeEngine.BLOOM_AGE -> BLOOM_COLOR;
                        default -> OLD_COLOR;
                    });
                }
                graphics.fillRoundRect(column * CELL_SIZE, row * CELL_SIZE,
                        CELL_SIZE - 1, CELL_SIZE - 1, 4, 4);
            }
        }
        if (isIntroMode) {
            graphics.setColor(new Color(0, 0, 0, 170));
            graphics.fillRoundRect(columns * CELL_SIZE / 2 - 190,
                    rows * CELL_SIZE / 2 - 45, 380, 90, 16, 16);
            graphics.setColor(new Color(255, 225, 130));
            graphics.setFont(new Font("SansSerif", Font.BOLD, 28));
            graphics.drawString("Будь счастлив!", columns * CELL_SIZE / 2 - 125,
                    rows * CELL_SIZE / 2 - 5);
            graphics.setColor(new Color(200, 210, 220));
            graphics.setFont(new Font("SansSerif", Font.PLAIN, 13));
            graphics.drawString("Нажми ПРОБЕЛ или кликни, чтобы посеять свои цветы",
                    columns * CELL_SIZE / 2 - 165, rows * CELL_SIZE / 2 + 26);
        } else {
            graphics.setColor(HUD_BG_COLOR);
            graphics.fillRect(8, 8, 220, 68);
            graphics.setColor(Color.WHITE);
            graphics.setFont(new Font("SansSerif", Font.BOLD, 13));
            graphics.drawString("Поколение: " + engine.getGeneration(), 16, 26);
            graphics.drawString("Живых клеток: " + engine.countAliveCells(), 16, 46);
            graphics.drawString("Автостоп [S]: " + (engine.isAutoStopEnabled()
                    ? "ВКЛ"
                    : "ВЫКЛ"),
                    16, 66);
            graphics.setColor(HUD_BG_COLOR);
            graphics.fillRect(0, rows * CELL_SIZE - 26, columns * CELL_SIZE, 26);
            graphics.setColor(new Color(200, 200, 200));
            graphics.setFont(new Font("SansSerif", Font.PLAIN, 11));
            graphics.drawString(
                    "[Space] Пауза  [R] Посев  [C] Очистить  [1-4] Подселить (+Shift: с очисткой)  [S] Автостоп",
                    16, rows * CELL_SIZE - 10);
        }
    }
    private void handleMouseDraw(MouseEvent e){
        int row = e.getY() / CELL_SIZE;
        int column = e.getX() / CELL_SIZE;
        if(SwingUtilities.isLeftMouseButton(e)){
            engine.setCell(row, column, LifeEngine.NEWBORN_AGE);
        } else if(SwingUtilities.isRightMouseButton(e)){
            engine.setCell(row, column, LifeEngine.DEAD_STATE);
        }
        repaint();
    }
    private void spawnPreset(Pattern pattern, boolean clearBeforeSpawn){
        engine.spawnSignature(pattern, clearBeforeSpawn);
        repaint();
    }
    private void setupIntroListeners(Timer introDelayTimer) {
        Runnable finishIntro = () -> {
            introDelayTimer.stop();
            timer.stop();
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                window.dispose();
            }
            if (onIntroFinished != null) {
                onIntroFinished.run();
            }
        };
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                finishIntro.run();
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                finishIntro.run();
            }
        });
    }
}

