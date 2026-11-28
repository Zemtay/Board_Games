package bigwork.gui;

import bigwork.common.StoneColor;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * 棋子图片享元工厂。
 * <p>
 * 同一种直径的黑白棋子图片只生成一次并缓存复用，
 * 避免 19×19 棋盘反复创建绘制对象（享元模式 + 单例模式）。
 */
public final class StoneImageFactory {
    private static final StoneImageFactory INSTANCE = new StoneImageFactory();

    private final Map<Integer, BufferedImage[]> cache = new HashMap<Integer, BufferedImage[]>();

    private StoneImageFactory() {
    }

    public static StoneImageFactory getInstance() {
        return INSTANCE;
    }

    /** 取得指定颜色与直径的棋子图片；空格返回 null。 */
    public BufferedImage getStone(StoneColor color, int diameter) {
        if (color == null || color == StoneColor.EMPTY) {
            return null;
        }
        int d = Math.max(10, diameter);
        BufferedImage[] pair = cache.get(Integer.valueOf(d));
        if (pair == null) {
            pair = new BufferedImage[2];
            pair[0] = create(StoneColor.BLACK, d);
            pair[1] = create(StoneColor.WHITE, d);
            cache.put(Integer.valueOf(d), pair);
        }
        return color == StoneColor.BLACK ? pair[0] : pair[1];
    }

    private BufferedImage create(StoneColor color, int d) {
        BufferedImage image = new BufferedImage(d, d, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(new Color(0, 0, 0, 55));
        g.fillOval(2, 2, d - 3, d - 3);

        boolean black = color == StoneColor.BLACK;
        Color light = black ? new Color(105, 105, 105) : new Color(255, 255, 255);
        Color dark = black ? new Color(12, 12, 12) : new Color(198, 198, 198);
        RadialGradientPaint paint = new RadialGradientPaint(
                new Point2D.Float(d * 0.36f, d * 0.32f), d * 0.78f,
                new float[]{0f, 1f}, new Color[]{light, dark});
        g.setPaint(paint);
        g.fillOval(1, 1, d - 3, d - 3);

        g.setColor(new Color(255, 255, 255, black ? 65 : 150));
        g.fillOval(d / 3, d / 4, Math.max(2, d / 5), Math.max(2, d / 7));
        g.dispose();
        return image;
    }
}
