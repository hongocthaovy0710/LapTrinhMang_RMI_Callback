package ui.tabs.teacher;

import model.ClassRoom;
import model.ClassScoreStats;
import model.User;
import remote.RemoteService;
import rmi.RmiClient;
import ui.theme.AppTheme;
import ui.theme.UIStyles;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class TeacherStatsPanel extends JPanel {

    private final User teacher;
    private JComboBox<ClassRoom> cboClass;
    private JLabel lblSummary;
    private ChartPanel chart;

    public TeacherStatsPanel(User teacher) {
        this.teacher = teacher;

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(AppTheme.BG_APP);

        add(buildHeader(), BorderLayout.NORTH);

        JPanel cardChart = UIStyles.cardLayout(new BorderLayout());
        cardChart.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        chart = new ChartPanel();
        chart.setPreferredSize(new Dimension(800, 420));
        cardChart.add(chart, BorderLayout.CENTER);

        lblSummary = UIStyles.muted("Chọn lớp rồi bấm Thống kê.");
        lblSummary.setBorder(new EmptyBorder(10, 2, 2, 2));
        cardChart.add(lblSummary, BorderLayout.SOUTH);

        add(cardChart, BorderLayout.CENTER);

        loadClasses();
    }

    private JPanel buildHeader() {
        JPanel card = UIStyles.cardLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));

        JPanel left = new JPanel();
        left.setBackground(AppTheme.BG_CARD);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(UIStyles.h2("Thống kê điểm theo lớp"));
        left.add(Box.createVerticalStrut(4));
        left.add(UIStyles.muted("AVG tất cả bài trong lớp (không nộp/chưa chấm => 0)"));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setBackground(AppTheme.BG_CARD);

        cboClass = new JComboBox<>();
        cboClass.setPreferredSize(new Dimension(280, 32));

        JButton btn = UIStyles.primary("Thống kê");
        btn.addActionListener(e -> loadStats());

        right.add(new JLabel("Lớp:"));
        right.add(cboClass);
        right.add(btn);

        card.add(left, BorderLayout.WEST);
        card.add(right, BorderLayout.EAST);

        return card;
    }

    private void loadClasses() {
        try {
            RemoteService s = RmiClient.getService();
            List<ClassRoom> list = s.getClassesByTeacher(teacher.getId());
            cboClass.removeAllItems();
            for (ClassRoom c : list) cboClass.addItem(c);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải lớp: " + e.getMessage());
        }
    }

    private void loadStats() {
        ClassRoom c = (ClassRoom) cboClass.getSelectedItem();
        if (c == null) return;

        try {
            RemoteService s = RmiClient.getService();
            ClassScoreStats st = s.getClassScoreStats(c.getId());

            chart.setStats(st);

            lblSummary.setText(String.format(
                    "Tổng SV: %d | A:%d  B:%d  C:%d  D:%d  F:%d",
                    st.getTotal(),
                    st.getACount(), st.getBCount(), st.getCCount(), st.getDCount(), st.getFCount()
            ));

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi thống kê: " + e.getMessage());
        }
    }

    static class ChartPanel extends JPanel {

        private ClassScoreStats stats;

        public ChartPanel() {
            setBackground(AppTheme.BG_CARD);
        }

        public void setStats(ClassScoreStats stats) {
            this.stats = stats;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (stats == null) return;

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            int[] values = { stats.getFCount(), stats.getDCount(), stats.getCCount(), stats.getBCount(), stats.getACount() };
            String[] labels = { "F", "D", "C", "B", "A" };

            int max = 1;
            for (int v : values) max = Math.max(max, v);

            int left = 70, right = 30, top = 60, bottom = 70;
            int baseY = h - bottom;
            int chartH = h - top - bottom;

            g2.setColor(AppTheme.DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString("Biểu đồ phân bố điểm (A/B/C/D/F)", left, 30);

            g2.setColor(AppTheme.BORDER);
            g2.drawLine(left, baseY, w - right, baseY);

            int barW = 70;
            int gap = 35;
            int startX = left + 20;

            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));

            Color[] barColors = {
                    new Color(239, 68, 68),   // F red
                    new Color(245, 158, 11),  // D orange
                    new Color(59, 130, 246),  // C blue
                    new Color(34, 197, 94),   // B green
                    new Color(124, 58, 237)   // A purple
            };

            for (int i = 0; i < values.length; i++) {
                int barH = (int) ((values[i] * 1.0 / max) * chartH);
                int x = startX + i * (barW + gap);
                int y = baseY - barH;

                g2.setColor(barColors[i]);
                g2.fillRoundRect(x, y, barW, barH, 14, 14);

                g2.setColor(AppTheme.DARK);
                g2.drawString(labels[i], x + 28, baseY + 25);
                g2.drawString(String.valueOf(values[i]), x + 26, y - 8);
            }

            g2.setColor(AppTheme.MUTED_TEXT);
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            g2.drawString("F:<4  D:[4,5.5)  C:[5.5,7)  B:[7,8.5)  A:>=8.5", left, h - 20);
        }
    }
}
