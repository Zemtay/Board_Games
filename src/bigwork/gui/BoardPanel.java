package bigwork.gui;

import bigwork.common.GameViewData;
import bigwork.common.Position;
import bigwork.common.StoneColor;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/**
 * 棋盘显示组件。
 * <p>
 * 只消费 GameViewData 只读视图，通过 BoardClickListener 上报点击，
 * 不直接调用后端，因此显示逻辑与业务逻辑完全分离。
 */
public final class BoardPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final BoardClickListener listener;
    private GameViewData view = GameViewData.empty();
    private BoardGeometry geometry;
    private boolean showLastMove = true;

    public BoardPanel(BoardClickListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("棋盘点击回调不能为空");
        }
        this.listener = listener;
        setPreferredSize(new Dimension(600, 600));
        setBackground(new Color(0xE6C98C));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
    }

    public void setView(GameViewData data) {
        this.view = data == null ? GameViewData.empty() : data;
        ensureGeometry();
        repaint();
    }

    public void setShowLastMove(boolean show) {
        this.showLastMove = show;
        repaint();
    }

    private void ensureGeometry() {
        int size = view.isGameExists() ? view.getSize() : 19;
        int w = getWidth() > 10 ? getWidth() : 600;
        int h = getHeight() > 10 ? getHeight() : 600;
        if (geometry == null || geometry.getSize() != size
                || geometry.getWidth() != w || geometry.getHeight() != h) {
            geometry = new BoardGeometry(size, w, h);
        }
    }

    private void handleClick(int px, int py) {
        ensureGeometry();
        if (!view.isGameExists()) {
            return;
        }
        int col = geometry.colAt(px);
        int row = geometry.rowAt(py);
        if (row >= 0 && col >= 0) {
            listener.onCellClicked(row + 1, col + 1);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        ensureGeometry();
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = geometry.getSize();
        drawBackground(g2);
        drawGrid(g2, size);
        drawCoordinates(g2, size);
        drawStones(g2, size);
        if (!view.isGameExists()) {
            drawWaitingHint(g2);
        }
        g2.dispose();
    }

    private void drawBackground(Graphics2D g2) {
        g2.setColor(new Color(0xE6C98C));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(new Color(0xD9B877));
        g2.fillRect(geometry.getMargin() - 8, geometry.getMargin() - 8,
                geometry.boardPixelSize() + 16, geometry.boardPixelSize() + 16);
    }

    private void drawGrid(Graphics2D g2, int size) {
        g2.setColor(new Color(0x4A3418));
        g2.setStroke(new BasicStroke(1.2f));
        int first = geometry.lineAt(0);
        int last = geometry.lineAt(size - 1);
        for (int i = 0; i < size; i++) {
            int line = geometry.lineAt(i);
            g2.drawLine(first, line, last, line);
            g2.drawLine(line, first, line, last);
        }
        drawStarPoints(g2, size);
    }

    private void drawStarPoints(Graphics2D g2, int size) {
        int[] stars = starIndices(size);
        if (stars.length == 0) {
            return;
        }
        g2.setColor(new Color(0x3B2A12));
        int r = Math.max(2, geometry.getSpacing() / 7);
        for (int row : stars) {
            for (int col : stars) {
                int x = geometry.lineAt(col);
                int y = geometry.lineAt(row);
                g2.fillOval(x - r, y - r, r * 2, r * 2);
            }
        }
    }

    private int[] starIndices(int size) {
        if (size == 19) {
            return new int[]{3, 9, 15};
        }
        if (size == 13) {
            return new int[]{3, 6, 9};
        }
        if (size == 9) {
            return new int[]{4};
        }
        return new int[0];
    }

    private void drawCoordinates(Graphics2D g2, int size) {
        g2.setColor(new Color(0x5A4424));
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < size; i++) {
            String label = String.valueOf(i + 1);
            int x = geometry.lineAt(i);
            int y = geometry.lineAt(0);
            int textWidth = fm.stringWidth(label);
            if (x - textWidth / 2 >= 0) {
                g2.drawString(label, x - textWidth / 2, y - geometry.getMargin() / 2);
            }
            g2.drawString(label, geometry.getMargin() / 2 - textWidth / 2,
                    geometry.lineAt(i) + fm.getAscent() / 2 - 2);
        }
    }

    private void drawStones(Graphics2D g2, int size) {
        int diameter = Math.max(10, (int) (geometry.getSpacing() * 0.86));
        int half = diameter / 2;
        StoneImageFactory factory = StoneImageFactory.getInstance();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                StoneColor color = view.getBoardColor(col, row);
                if (color == StoneColor.EMPTY) {
                    continue;
                }
                BufferedImage image = factory.getStone(color, diameter);
                int x = geometry.lineAt(col) - half;
                int y = geometry.lineAt(row) - half;
                if (image != null) {
                    g2.drawImage(image, x, y, null);
                }
            }
        }
        Position last = view.getLastPosition();
        if (showLastMove && last != null && last.getX() >= 0 && last.getX() < size
                && last.getY() >= 0 && last.getY() < size) {
            StoneColor stone = view.getBoardColor(last.getX(), last.getY());
            if (stone.isPlayer()) {
                int cx = geometry.lineAt(last.getX());
                int cy = geometry.lineAt(last.getY());
                int r = Math.max(2, diameter / 7);
                g2.setColor(stone.opposite() == StoneColor.BLACK
                        ? new Color(20, 20, 20) : new Color(255, 255, 255));
                g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            }
        }
    }

    private void drawWaitingHint(Graphics2D g2) {
        String hint = "请选择棋种与棋盘大小，然后点击「开始游戏」";
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(hint)) / 2;
        int y = getHeight() / 2;
        g2.setColor(new Color(255, 255, 255, 190));
        g2.fillRoundRect(x - 14, y - 26, fm.stringWidth(hint) + 28, 46, 10, 10);
        g2.setColor(new Color(0x4A3418));
        g2.drawString(hint, x, y);
    }
}
