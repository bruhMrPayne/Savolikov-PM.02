package game;

import javax.swing.JFrame;
import javax.swing.WindowConstants;
import java.awt.Graphics;
import javax.swing.JPanel;
import java.awt.Image;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.ArrayList;
import java.util.Random;

public class Game extends JFrame {
    private static Game game_game;
    private static long last_frame_time;
    private static Image christmasSnow;
    private static Image snowFlake;
    
    // Список для хранения снежинок
    private static ArrayList<Snowflake> snowflakes = new ArrayList<>();
    private static Random random = new Random();
    
    // Класс для снежинки
    private static class Snowflake {
        float x, y;
        float speed;
        float size;
        float rotation;
        float rotationSpeed;
        float swing; // Для плавного колебания
        float swingSpeed;
        
        Snowflake() {
            reset();
        }
        
        void reset() {
            x = random.nextFloat() * 900;
            y = -random.nextFloat() * 100; // Начинаем выше экрана
            speed = 30 + random.nextFloat() * 70; // Медленнее для плавности
            size = 0.3f + random.nextFloat() * 0.7f;
            rotation = random.nextFloat() * 360;
            rotationSpeed = -1 + random.nextFloat() * 2;
            swing = random.nextFloat() * 100;
            swingSpeed = random.nextFloat() * 0.5f + 0.1f;
        }
        
        void update(float deltaTime) {
            // Плавное падение вниз
            y += speed * deltaTime;
            
            // Плавное колебание из стороны в сторону
            swing += swingSpeed * deltaTime;
            x += Math.sin(swing) * 20 * deltaTime;
            
            // Плавное вращение
            rotation += rotationSpeed * deltaTime * 60; // Нормализуем скорость вращения
            
            // Если снежинка упала за экран, создаем новую сверху
            if (y > 650) {
                reset();
                y = -20; // Начинаем сразу над экраном
            }
            
            // Если снежинка ушла за боковые границы, перемещаем на другую сторону
            if (x < -30) x = 930;
            if (x > 930) x = -30;
        }
    }

    public static void main(String[] args) {
        try {
            // Загрузка изображений
            loadImages();
            
            // Создаем снежинки
            for (int i = 0; i < 80; i++) { // Больше снежинок для лучшего эффекта
                snowflakes.add(new Snowflake());
            }
            
            game_game = new Game();
            game_game.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            game_game.setLocation(200, 50);
            game_game.setSize(900, 600);
            game_game.setResizable(false);
            last_frame_time = System.nanoTime();
            GameField game_field = new GameField();
            game_game.add(game_field);
            game_game.setVisible(true);
        } catch (Exception e) {
            System.err.println("Ошибка при запуске игры: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void loadImages() {
        try {
            // Пробуем разные пути для загрузки изображений
            christmasSnow = loadImageFromMultiplePaths("christmasSnow.png");
            if (christmasSnow == null) {
                System.out.println("Создаем фон программно");
                christmasSnow = createDefaultBackground();
            }
            
            snowFlake = loadImageFromMultiplePaths("snowFlake.png");
            if (snowFlake == null) {
                System.out.println("Создаем снежинку программно");
                snowFlake = createDefaultSnowflake();
            }
            
        } catch (Exception e) {
            System.out.println("Ошибка загрузки изображений: " + e.getMessage());
            // Создаем изображения программно
            christmasSnow = createDefaultBackground();
            snowFlake = createDefaultSnowflake();
        }
    }
    
    private static Image loadImageFromMultiplePaths(String filename) {
        try {
            // Пробуем загрузить из ресурсов
            Image img = ImageIO.read(Game.class.getResourceAsStream("/" + filename));
            if (img != null) return img;
            
            img = ImageIO.read(Game.class.getResourceAsStream(filename));
            if (img != null) return img;
            
            // Пробуем загрузить из файловой системы
            img = ImageIO.read(new File(filename));
            if (img != null) return img;
            
            // Пробуем загрузить из папки images
            img = ImageIO.read(new File("images/" + filename));
            if (img != null) return img;
            
        } catch (Exception e) {
            // Игнорируем ошибки, пробуем следующий путь
        }
        return null;
    }
    
    // Создание зимнего фона если изображение не найдено
    private static Image createDefaultBackground() {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(900, 600, java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g2d = img.createGraphics();
        
        // Градиентное небо
        java.awt.GradientPaint gradient = new java.awt.GradientPaint(
            0, 0, new java.awt.Color(0, 20, 60), 
            0, 600, new java.awt.Color(0, 40, 100)
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, 900, 600);
        
        // Снежная земля
        g2d.setColor(java.awt.Color.WHITE);
        g2d.fillRect(0, 450, 900, 150);
        
        // Елка
        drawChristmasTree(g2d, 400, 450);
        
        // Луна
        g2d.setColor(new java.awt.Color(255, 255, 200));
        g2d.fillOval(700, 50, 80, 80);
        
        g2d.dispose();
        return img;
    }
    
    private static void drawChristmasTree(java.awt.Graphics2D g2d, int x, int y) {
        int treeX = x - 100;
        int treeY = y - 300;
        
        // Ствол
        g2d.setColor(new java.awt.Color(101, 67, 33));
        g2d.fillRect(treeX + 85, treeY + 200, 30, 100);
        
        // Ярусы елки
        g2d.setColor(new java.awt.Color(0, 100, 0));
        int[] xPoints1 = {treeX, treeX + 100, treeX + 200};
        int[] yPoints1 = {treeY + 150, treeY, treeY + 150};
        g2d.fillPolygon(xPoints1, yPoints1, 3);
        
        g2d.setColor(new java.awt.Color(0, 120, 0));
        int[] xPoints2 = {treeX + 20, treeX + 100, treeX + 180};
        int[] yPoints2 = {treeY + 200, treeY + 80, treeY + 200};
        g2d.fillPolygon(xPoints2, yPoints2, 3);
        
        g2d.setColor(new java.awt.Color(0, 140, 0));
        int[] xPoints3 = {treeX + 40, treeX + 100, treeX + 160};
        int[] yPoints3 = {treeY + 250, treeY + 130, treeY + 250};
        g2d.fillPolygon(xPoints3, yPoints3, 3);
        
        // Украшения
        g2d.setColor(java.awt.Color.RED);
        g2d.fillOval(treeX + 60, treeY + 50, 15, 15);
        g2d.setColor(java.awt.Color.BLUE);
        g2d.fillOval(treeX + 130, treeY + 80, 15, 15);
        g2d.setColor(java.awt.Color.YELLOW);
        g2d.fillOval(treeX + 90, treeY + 120, 15, 15);
        
        // Звезда на верхушке
        g2d.setColor(java.awt.Color.YELLOW);
        drawStar(g2d, treeX + 95, treeY - 10, 20, 10);
    }
    
    private static void drawStar(java.awt.Graphics2D g2d, int x, int y, int outerRadius, int innerRadius) {
        int points = 10;
        int[] xPoints = new int[points];
        int[] yPoints = new int[points];
        
        for (int i = 0; i < points; i++) {
            double angle = Math.PI / 2 + i * 2 * Math.PI / points;
            int radius = (i % 2 == 0) ? outerRadius : innerRadius;
            xPoints[i] = x + (int) (radius * Math.cos(angle));
            yPoints[i] = y + (int) (radius * Math.sin(angle));
        }
        
        g2d.fillPolygon(xPoints, yPoints, points);
    }
    
    // Создание снежинки если изображение не найдено
    private static Image createDefaultSnowflake() {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(32, 32, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g2d = img.createGraphics();
        g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Прозрачный фон
        g2d.setComposite(java.awt.AlphaComposite.Clear);
        g2d.fillRect(0, 0, 32, 32);
        g2d.setComposite(java.awt.AlphaComposite.SrcOver);
        
        // Белая снежинка
        g2d.setColor(java.awt.Color.WHITE);
        g2d.setStroke(new java.awt.BasicStroke(2));
        
        // Центральный круг
        g2d.fillOval(12, 12, 8, 8);
        
        // Лучи снежинки
        for (int i = 0; i < 6; i++) {
            double angle = Math.PI * i / 3;
            int x1 = 16 + (int)(10 * Math.cos(angle));
            int y1 = 16 + (int)(10 * Math.sin(angle));
            int x2 = 16 + (int)(15 * Math.cos(angle));
            int y2 = 16 + (int)(15 * Math.sin(angle));
            
            g2d.drawLine(16, 16, x2, y2);
            g2d.fillOval(x1-2, y1-2, 4, 4);
        }
        
        g2d.dispose();
        return img;
    }
    
    public static void onRepaint(Graphics g) {
        long current_time = System.nanoTime();
        float delta_time = (current_time - last_frame_time) * 0.000000001f;
        last_frame_time = current_time;
        
        // Ограничиваем delta_time для избежания скачков
        if (delta_time > 0.05f) {
            delta_time = 0.05f;
        }
        
        // Рисуем статичный фон
        g.drawImage(christmasSnow, 0, 0, 900, 600, null);
        
        // Обновляем и рисуем снежинки
        for (Snowflake snowflake : snowflakes) {
            snowflake.update(delta_time);
            
            // Сохраняем текущие настройки трансформации
            java.awt.Graphics2D g2d = (java.awt.Graphics2D) g;
            java.awt.geom.AffineTransform originalTransform = g2d.getTransform();
            
            // Применяем трансформации для плавного вращения
            g2d.translate(snowflake.x, snowflake.y);
            g2d.rotate(Math.toRadians(snowflake.rotation));
            
            // Рисуем снежинку с масштабированием и полупрозрачностью
            int size = (int)(25 * snowflake.size);
            
            // Добавляем полупрозрачность для реалистичности
            g2d.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 0.8f));
            g2d.drawImage(snowFlake, -size/2, -size/2, size, size, null);
            
            // Восстанавливаем трансформацию и прозрачность
            g2d.setTransform(originalTransform);
            g2d.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 1.0f));
        }
    }
    
    public static class GameField extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            onRepaint(g);
            // Перерисовываем с оптимальной частотой
            try {
                Thread.sleep(16); // ~60 FPS для плавности
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            repaint();
        }
    }
}