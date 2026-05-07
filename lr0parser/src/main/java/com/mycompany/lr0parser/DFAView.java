package com.mycompany.lr0parser;

import javax.swing.*;
import java.awt.*;
import java.util.*;

public class DFAView extends JPanel {

    private final Parser parser;

    private static final int BOX_W  = 210;
    private static final int BOX_H  = 120;
    private static final int GAP_X  = 100;
    private static final int GAP_Y  = 80;
    private static final int MARGIN = 60;
    private static final int COLS   = 3;

    private static final Color BG         = new Color(245, 248, 255);
    private static final Color BOX_FILL   = Color.WHITE;
    private static final Color BOX_BORDER = new Color(41, 98, 181);
    private static final Color HEADER_BG  = new Color(41, 98, 181);
    private static final Color HEADER_TXT = Color.WHITE;
    private static final Color ITEM_TXT   = new Color(20, 20, 60);
    private static final Color ARROW_CLR  = new Color(160, 40, 40);
    private static final Color ACCEPT_CLR = new Color(22, 135, 90);

    private final Map<Integer, Point> boxPos;

    public DFAView(Parser parser) {
        this.parser = parser;
        this.boxPos = new LinkedHashMap<>();
        setBackground(BG);
        computePositions();
    }

    private void computePositions() {
        int n = parser.states.size();
        for (int i = 0; i < n; i++) {
            int col = i % COLS, row = i / COLS;
            boxPos.put(i, new Point(MARGIN + col * (BOX_W + GAP_X), MARGIN + row * (BOX_H + GAP_Y)));
        }
        int rows   = (n + COLS - 1) / COLS;
        int totalW = MARGIN * 2 + COLS * BOX_W + (COLS - 1) * GAP_X;
        int totalH = MARGIN * 2 + rows * BOX_H + (rows - 1) * GAP_Y;
        setPreferredSize(new Dimension(totalW + 50, totalH + 50));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        drawArrows(g2);
        drawBoxes(g2);
    }

    private void drawBoxes(Graphics2D g2) {
        Font headerFont = new Font("Segoe UI", Font.BOLD,  11);
        Font itemFont   = new Font("Consolas", Font.PLAIN, 9);

        for (Parser.State state : parser.states) {
            Point p = boxPos.get(state.id);
            if (p == null) continue;

            int x = p.x, y = p.y;
            Map<String,String> aRow = parser.actionTable.get(state.id);
            boolean isAccept = aRow != null && aRow.containsValue("acc");

            g2.setColor(new Color(0, 0, 0, 25));
            g2.fillRoundRect(x + 3, y + 3, BOX_W, BOX_H, 8, 8);

            g2.setColor(BOX_FILL);
            g2.fillRoundRect(x, y, BOX_W, BOX_H, 8, 8);

            g2.setStroke(new BasicStroke(2f));
            g2.setColor(isAccept ? ACCEPT_CLR : BOX_BORDER);
            g2.drawRoundRect(x, y, BOX_W, BOX_H, 8, 8);
            if (isAccept) {
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(x + 4, y + 4, BOX_W - 8, BOX_H - 8, 6, 6);
            }
            g2.setStroke(new BasicStroke(1f));

            g2.setColor(isAccept ? ACCEPT_CLR : HEADER_BG);
            g2.fillRoundRect(x, y, BOX_W, 22, 8, 8);
            g2.fillRect(x, y + 12, BOX_W, 10);

            g2.setFont(headerFont);
            g2.setColor(HEADER_TXT);
            g2.drawString("I" + state.id + (isAccept ? "  [ACCEPT]" : ""), x + 6, y + 15);

            g2.setFont(itemFont);
            int lineY    = y + 32;
            int lineH    = 11;
            int maxLines = (BOX_H - 28) / lineH;
            int count    = 0;

            for (Parser.Item item : state.items) {
                if (count >= maxLines) {
                    g2.setColor(Color.GRAY);
                    g2.drawString("  ... (" + (state.items.size() - count) + " more)", x + 4, lineY);
                    break;
                }
                g2.setColor(ITEM_TXT);
                g2.drawString("  " + item, x + 4, lineY);
                lineY += lineH;
                count++;
            }
        }

        Point p0 = boxPos.get(0);
        if (p0 != null) {
            g2.setColor(BOX_BORDER);
            g2.setStroke(new BasicStroke(2f));
            int ax = p0.x - 35, ay = p0.y + BOX_H / 2;
            g2.drawLine(ax, ay, p0.x - 2, ay);
            drawHead(g2, ax, ay, p0.x, ay);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.drawString("start", ax - 33, ay + 4);
            g2.setStroke(new BasicStroke(1f));
        }
    }

    private void drawArrows(Graphics2D g2) {
        Font lblFont = new Font("Segoe UI", Font.BOLD, 10);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        for (Parser.State state : parser.states) {
            Point src = boxPos.get(state.id);
            if (src == null) continue;

            for (Map.Entry<String,Integer> entry : state.transitions.entrySet()) {
                String sym   = entry.getKey();
                int    dstId = entry.getValue();
                Point  dst   = boxPos.get(dstId);
                if (dst == null) continue;

                g2.setColor(ARROW_CLR);

                if (state.id == dstId) {
                    int cx = src.x + BOX_W / 2, cy = src.y;
                    g2.drawArc(cx - 18, cy - 32, 36, 32, 0, 300);
                    drawHead(g2, cx + 16, cy - 10, cx + 2, cy - 2);
                    drawLabel(g2, cx + 22, cy - 20, sym, lblFont);
                } else {
                    boolean hasReverse = parser.states.get(dstId).transitions.containsValue(state.id)
                                     && parser.states.get(dstId).transitions.containsKey(getSymbolForTransition(dstId, state.id));

                    int srcCX = src.x + BOX_W / 2, srcCY = src.y + BOX_H / 2;
                    int dstCX = dst.x + BOX_W / 2, dstCY = dst.y + BOX_H / 2;

                    int[] sp = edgePoint(src, dstCX, dstCY);
                    int[] ep = edgePoint(dst, srcCX, srcCY);
                    int x1 = sp[0], y1 = sp[1], x2 = ep[0], y2 = ep[1];

                    if (hasReverse) {
                        double dx = x2 - x1, dy = y2 - y1;
                        double len = Math.sqrt(dx * dx + dy * dy);
                        if (len > 0) {
                            int off = 8;
                            x1 += (int)(-dy / len * off); y1 += (int)( dx / len * off);
                            x2 += (int)(-dy / len * off); y2 += (int)( dx / len * off);
                        }
                    }

                    g2.drawLine(x1, y1, x2, y2);
                    drawHead(g2, x1, y1, x2, y2);
                    drawLabel(g2, (x1 + x2) / 2, (y1 + y2) / 2, sym, lblFont);
                }
            }
        }
        g2.setStroke(new BasicStroke(1f));
    }

    private String getSymbolForTransition(int from, int to) {
        for (Map.Entry<String,Integer> e : parser.states.get(from).transitions.entrySet())
            if (e.getValue() == to) return e.getKey();
        return "";
    }

    private int[] edgePoint(Point box, int tx, int ty) {
        int    cx = box.x + BOX_W / 2, cy = box.y + BOX_H / 2;
        double dx = tx - cx, dy = ty - cy;
        double len = Math.sqrt(dx * dx + dy * dy);
        if (len == 0) return new int[]{cx, cy};
        double scaleX = (BOX_W / 2.0) / Math.abs(dx == 0 ? 0.001 : dx);
        double scaleY = (BOX_H / 2.0) / Math.abs(dy == 0 ? 0.001 : dy);
        double scale  = Math.min(scaleX, scaleY);
        return new int[]{(int)(cx + dx * scale), (int)(cy + dy * scale)};
    }

    private void drawHead(Graphics2D g2, int x1, int y1, int x2, int y2) {
        double dx = x2 - x1, dy = y2 - y1;
        double len = Math.sqrt(dx * dx + dy * dy);
        if (len == 0) return;
        double ux = dx / len, uy = dy / len;
        int sz = 8;
        int[] xs = {x2, (int)(x2 - sz*ux + sz*0.4*uy), (int)(x2 - sz*ux - sz*0.4*uy)};
        int[] ys = {y2, (int)(y2 - sz*uy - sz*0.4*ux), (int)(y2 - sz*uy + sz*0.4*ux)};
        g2.fillPolygon(xs, ys, 3);
    }

    private void drawLabel(Graphics2D g2, int mx, int my, String text, Font font) {
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(text) + 6, h = fm.getHeight() + 2;
        Color old = g2.getColor();
        g2.setColor(new Color(255, 250, 220));
        g2.fillRoundRect(mx - w/2, my - h/2, w, h, 4, 4);
        g2.setColor(new Color(180, 140, 0));
        g2.drawRoundRect(mx - w/2, my - h/2, w, h, 4, 4);
        g2.setColor(new Color(100, 50, 0));
        g2.drawString(text, mx - fm.stringWidth(text)/2, my + fm.getAscent()/2 - 1);
        g2.setColor(old);
    }
}