package com.personalfinance.personal.finance.ui.charts;

import java.awt.*;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JPanel;

/**
 *
 * @author Tavleen
 */
public class PieChartPanel extends JPanel {

    static final Color[] COLORS = {
        new Color(105, 117, 239), new Color(231, 76, 60), new Color(39, 174, 96),
        new Color(243, 156, 18), new Color(155, 89, 182), new Color(26, 188, 156),
        new Color(52, 73, 94), new Color(236, 112, 99), new Color(149, 165, 166)};

    private Map<String, BigDecimal> data = new LinkedHashMap<>();

    public void setData(Map<String, BigDecimal> data) {
        this.data = data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (data.isEmpty()) {
            g.drawString("No data for this month", getWidth() / 2 - 60, getHeight() / 2);
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double total = data.values().stream().mapToDouble(BigDecimal::doubleValue).sum();
        int size = Math.min(getWidth() / 2, getHeight() - 50);
        int x = 30, y = (getHeight() - size) / 2;
        double running = 0;
        int i = 0;
        for (Map.Entry<String, BigDecimal> e : data.entrySet()) {
            // angles come from running totals, so rounding never leaves a gap
            int start = (int) Math.round(360 * running / total);
            running += e.getValue().doubleValue();
            int end = (int) Math.round(360 * running / total);
            g2.setColor(COLORS[i % COLORS.length]);
            g2.fillArc(x, y, size, size, start, end - start);

            int legendY = 40 + i * 22;
            g2.fillRect(x + size + 40, legendY - 11, 12, 12);
            g2.setColor(getForeground());
            g2.drawString(String.format("%s  ₹%.2f (%.1f%%)", e.getKey(), e.getValue(),
                    100 * e.getValue().doubleValue() / total), x + size + 60, legendY);
            i++;
        }
        g2.dispose();
    }
}
