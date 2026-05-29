package game;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

public class Game extends JFrame {

    private static Game game;
    private static long lastFrameTime;
    private static Random random = new Random();

    // Изображения (будут загружены)
    private static Image backgroundImg;
    private static Image snowflakeImg;
    private static Image giftImg;
    private static Image logoImg;
    private static Image gameoverImg;

    private static ArrayList<Snowflake> snowflakes = new ArrayList<>();
    private static int score = 0;
    private static int lives = 3;
    private static boolean gameActive = true;
    private static boolean imagesLoaded = false;

    private static final int MAX_SNOWFLAKES = 15;
    private static final int SNOWFLAKE_SIZE = 50;
    private static final int GIFT_SIZE = 60;

    private static boolean lightsOn = false;
    private static int lightTimer = 0;

    public static void main(String[] args) {
        // Загружаем картинки
        loadImages();

        game = new Game();
        game.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        game.setLocation(200, 50);
        game.setSize(900, 700);
        game.setResizable(false);
        game.setTitle("🎄 Новогодняя игра | Счёт: 0 | ❤️ Жизни: 3");

        lastFrameTime = System.nanoTime();

        GamePanel panel = new GamePanel();
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!gameActive) {
                    if (e.getX() > 250 && e.getX() < 650 && e.getY() > 280 && e.getY() < 380) {
                        restart();
                    }
                    return;
                }
                int mx = e.getX();
                int my = e.getY();
                for (int i = 0; i < snowflakes.size(); i++) {
                    Snowflake s = snowflakes.get(i);
                    if (mx >= s.x && mx <= s.x + SNOWFLAKE_SIZE &&
                        my >= s.y && my <= s.y + SNOWFLAKE_SIZE) {
                        snowflakes.remove(i);
                        score += 10;
                        game.setTitle("🎄 Новогодняя игра | Счёт: " + score + " | ❤️ Жизни: " + lives);
                        break;
                    }
                }
            }
        });

        game.add(panel);
        game.setVisible(true);
    }

    private static void loadImages() {
        try {
            backgroundImg = ImageIO.read(Game.class.getResourceAsStream("/images/background.png"));
            snowflakeImg = ImageIO.read(Game.class.getResourceAsStream("/images/snowflake.png"));
            giftImg = ImageIO.read(Game.class.getResourceAsStream("/images/gift.png"));
            logoImg = ImageIO.read(Game.class.getResourceAsStream("/images/logo.png"));
            gameoverImg = ImageIO.read(Game.class.getResourceAsStream("/images/gameover.png"));
            imagesLoaded = true;
            System.out.println("Все изображения загружены");
        } catch (IOException e) {
            System.out.println("Не удалось загрузить изображения. Будут использованы встроенные.");
            imagesLoaded = false;
        }
    }

    private static void restart() {
        score = 0;
        lives = 3;
        gameActive = true;
        snowflakes.clear();
        game.setTitle("🎄 Новогодняя игра | Счёт: 0 | ❤️ Жизни: 3");
    }

    private static void updateGame(float deltaTime) {
        if (!gameActive) return;

        if (snowflakes.size() < MAX_SNOWFLAKES && random.nextInt(100) < 3) {
            float x = random.nextInt(game.getWidth() - SNOWFLAKE_SIZE);
            float speed = 80 + random.nextInt(150);
            snowflakes.add(new Snowflake(x, -SNOWFLAKE_SIZE, speed));
        }

        for (int i = 0; i < snowflakes.size(); i++) {
            Snowflake s = snowflakes.get(i);
            s.y += s.speed * deltaTime;
            if (s.y > game.getHeight()) {
                snowflakes.remove(i);
                lives--;
                game.setTitle("🎄 Новогодняя игра | Счёт: " + score + " | ❤️ Жизни: " + lives);
                if (lives <= 0) gameActive = false;
                i--;
            }
        }

        lightTimer++;
        if (lightTimer > 20) {
            lightsOn = !lightsOn;
            lightTimer = 0;
        }
    }

    private static void drawGame(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Фон: если есть картинка — рисуем её, иначе — градиент
        if (imagesLoaded && backgroundImg != null) {
            g.drawImage(backgroundImg, 0, 0, game.getWidth(), game.getHeight(), null);
        } else {
            // Градиентное небо
            for (int i = 0; i <= game.getHeight(); i++) {
                float ratio = (float) i / game.getHeight();
                int r = (int) (25 + ratio * 30);
                int gb = (int) (25 + ratio * 20);
                g.setColor(new Color(r, gb, 112 + (int)(ratio * 50)));
                g.drawLine(0, i, game.getWidth(), i);
            }
            // Снег
            g.setColor(Color.WHITE);
            g.fillRect(0, game.getHeight() - 80, game.getWidth(), 80);
            // Ёлка (упрощённая, так как фон рисуется сам)
            g.setColor(new Color(34, 139, 34));
            int treeX = game.getWidth() / 2;
            int[] x1 = {treeX, treeX - 80, treeX + 80};
            int[] y1 = {150, 300, 300};
            g.fillPolygon(x1, y1, 3);
            int[] x2 = {treeX, treeX - 65, treeX + 65};
            int[] y2 = {260, 410, 410};
            g.fillPolygon(x2, y2, 3);
            int[] x3 = {treeX, treeX - 50, treeX + 50};
            int[] y3 = {360, 500, 500};
            g.fillPolygon(x3, y3, 3);
            g.setColor(new Color(101, 67, 33));
            g.fillRect(treeX - 18, 500, 36, 45);
            // Украшения
            if (lightsOn) g.setColor(Color.YELLOW);
            else g.setColor(Color.RED);
            g.fillOval(treeX - 40, 220, 14, 14);
            g.fillOval(treeX + 30, 280, 14, 14);
            g.fillOval(treeX - 25, 350, 14, 14);
        }

        // Логотип
        if (imagesLoaded && logoImg != null) {
            g.drawImage(logoImg, 20, 20, 200, 90, null);
        } else {
            g.setColor(new Color(220, 20, 60));
            g.setFont(g.getFont().deriveFont(18f));
            g.drawString("❄️ С НОВЫМ ГОДОМ! ❄️", 30, 50);
            g.setFont(g.getFont().deriveFont(14f));
            g.drawString("Компания: Зимняя Сказка", 40, 85);
        }

        // Снежинки
        for (Snowflake s : snowflakes) {
            if (imagesLoaded && snowflakeImg != null) {
                g.drawImage(snowflakeImg, (int) s.x, (int) s.y, SNOWFLAKE_SIZE, SNOWFLAKE_SIZE, null);
            } else {
                g.setColor(Color.WHITE);
                g.fillOval((int) s.x, (int) s.y, SNOWFLAKE_SIZE, SNOWFLAKE_SIZE);
                g.setColor(Color.CYAN);
                g.drawLine((int) s.x + SNOWFLAKE_SIZE/2, (int) s.y, (int) s.x + SNOWFLAKE_SIZE/2, (int) s.y + SNOWFLAKE_SIZE);
                g.drawLine((int) s.x, (int) s.y + SNOWFLAKE_SIZE/2, (int) s.x + SNOWFLAKE_SIZE, (int) s.y + SNOWFLAKE_SIZE/2);
            }
        }

        // Инструкция
        g.setColor(Color.WHITE);
        g.setFont(g.getFont().deriveFont(14f));
        g.drawString("❄️ Кликай на снежинки (+10 очков)", 20, game.getHeight() - 50);
        g.drawString("⚠️ Пропустил снежинку = -1 жизнь", 20, game.getHeight() - 30);

        // Экран окончания игры
        if (!gameActive) {
            if (imagesLoaded && gameoverImg != null) {
                g.drawImage(gameoverImg, game.getWidth()/2 - 200, game.getHeight()/2 - 100, 400, 200, null);
            } else {
                g.setColor(new Color(0, 0, 0, 200));
                g.fillRect(0, 0, game.getWidth(), game.getHeight());
                g.setColor(Color.RED);
                g.setFont(g.getFont().deriveFont(36f));
                g.drawString("ИГРА ОКОНЧЕНА", game.getWidth()/2 - 140, game.getHeight()/2 - 40);
                g.setColor(Color.WHITE);
                g.setFont(g.getFont().deriveFont(24f));
                g.drawString("Финальный счёт: " + score, game.getWidth()/2 - 90, game.getHeight()/2 + 10);
                g.drawString("Кликни сюда, чтобы начать заново", game.getWidth()/2 - 170, game.getHeight()/2 + 70);
            }
        }
    }

    private static class Snowflake {
        float x, y, speed;
        Snowflake(float x, float y, float speed) {
            this.x = x; this.y = y; this.speed = speed;
        }
    }

    private static class GamePanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            long now = System.nanoTime();
            float delta = (now - lastFrameTime) / 1_000_000_000.0f;
            lastFrameTime = now;
            if (delta > 0.05f) delta = 0.05f;
            updateGame(delta);
            drawGame(g);
            repaint();
        }
    }
}