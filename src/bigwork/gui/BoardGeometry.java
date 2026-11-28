package bigwork.gui;

/**
 * 棋盘像素坐标与行列索引之间的换算。
 * <p>
 * 这是纯计算类，不依赖任何 Swing 组件，因此可以在无图形环境下单测。
 * 显示坐标统一为 1 基的“行、列”，与控制台 play 指令语义一致。
 */
public final class BoardGeometry {
    private final int size;
    private final int width;
    private final int height;
    private final int margin;
    private final int spacing;

    public BoardGeometry(int size, int width, int height) {
        if (size <= 0) {
            throw new IllegalArgumentException("棋盘尺寸必须为正数");
        }
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("面板尺寸必须为正数");
        }
        this.size = size;
        this.width = width;
        this.height = height;
        int shorter = Math.min(width, height);
        this.margin = Math.max(20, (int) (shorter * 0.09));
        int usable = shorter - margin * 2;
        this.spacing = Math.max(6, usable / Math.max(1, size - 1));
    }

    public int getSize() {
        return size;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getMargin() {
        return margin;
    }

    public int getSpacing() {
        return spacing;
    }

    /** 第 index 条网格线（0 基）的像素位置。 */
    public int lineAt(int index) {
        return margin + index * spacing;
    }

    /** 像素 x 对应的列索引（0 基），落在棋盘外返回 -1。 */
    public int colAt(int px) {
        return indexAt(px, margin, size);
    }

    /** 像素 y 对应的行索引（0 基），落在棋盘外返回 -1。 */
    public int rowAt(int py) {
        return indexAt(py, margin, size);
    }

    private int indexAt(int pixel, int start, int count) {
        int half = spacing / 2;
        if (pixel < start - half || pixel > start + (count - 1) * spacing + half) {
            return -1;
        }
        int index = Math.round((float) (pixel - start) / spacing);
        return Math.max(0, Math.min(count - 1, index));
    }

    /** 棋盘在面板上占据的像素边长。 */
    public int boardPixelSize() {
        return (size - 1) * spacing;
    }
}
