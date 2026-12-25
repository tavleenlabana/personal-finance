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
public class BarChartPanel extends JPanel {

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
        double max = data.values().stream().mapToDouble(BigDecimal::doubleValue).max().orElse(1);
        int slot = (getWidth() - 40) / data.size();
        int barWidth = Math.min(70, slot * 2 / 3);
        int base = getHeight() - 30;
        int i = 0;
        for (Map.Entry<String, BigDecimal> e : data.entrySet()) {
            int height = (int) ((base - 30) * e.getValue().doubleValue() / max);
            int x = 20 + i * slot + (slot - barWidth) / 2;
            g.setColor(PieChartPanel.COLORS[i % PieChartPanel.COLORS.length]);
            g.fillRect(x, base - height, barWidth, height);
            g.setColor(getForeground());
            g.drawString(String.format("₹%.0f", e.getValue()), x, base - height - 5);
            g.drawString(e.getKey(), x, base + 18);
            i++;
        }
    }
}
