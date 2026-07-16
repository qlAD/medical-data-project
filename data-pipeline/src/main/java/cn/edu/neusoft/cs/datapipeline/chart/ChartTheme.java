package cn.edu.neusoft.cs.datapipeline.chart;

import cn.edu.neusoft.cs.datapipeline.support.Constants;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.StandardChartTheme;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.DefaultDrawingSupplier;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.Plot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.ui.RectangleInsets;

import java.awt.*;
import java.text.DecimalFormat;

public final class ChartTheme {

    private static final Paint[] PALETTE = {
            new Color(0x3B6FB6),
            new Color(0xE84D3D),
            new Color(0x4DBD9C),
            new Color(0xE8923C),
            new Color(0x8E6CBB),
            new Color(0x56B4E9),
            new Color(0xE69F00),
            new Color(0x009E73),
            new Color(0xD55E00),
            new Color(0xCC79A7),
            new Color(0xF0E442),
            new Color(0x0072B2),
    };

    private static final Color GRID_COLOR = new Color(0xE8E8E8);
    private static final Color AXIS_COLOR = new Color(0x888888);
    private static final Font TITLE_FONT = new Font(Constants.CHART_FONT, Font.BOLD, 16);
    private static final Font SUBTITLE_FONT = new Font(Constants.CHART_FONT, Font.PLAIN, 12);
    private static final Font LABEL_FONT = new Font(Constants.CHART_FONT, Font.PLAIN, 11);
    private static final Font TICK_FONT = new Font(Constants.CHART_FONT, Font.PLAIN, 9);

    private static final StandardChartTheme theme;

    static {
        ChartFactory.setChartTheme(StandardChartTheme.createJFreeTheme());
        theme = (StandardChartTheme) StandardChartTheme.createJFreeTheme();
        theme.setExtraLargeFont(TITLE_FONT);
        theme.setLargeFont(SUBTITLE_FONT);
        theme.setRegularFont(LABEL_FONT);
        theme.setSmallFont(TICK_FONT);
        theme.setTitlePaint(new Color(0x333333));
        theme.setSubtitlePaint(new Color(0x666666));
        theme.setAxisLabelPaint(AXIS_COLOR);
        theme.setTickLabelPaint(new Color(0x777777));
        theme.setPlotBackgroundPaint(Color.WHITE);
        theme.setChartBackgroundPaint(Color.WHITE);
        theme.setDomainGridlinePaint(GRID_COLOR);
        theme.setRangeGridlinePaint(GRID_COLOR);
        theme.setDrawingSupplier(new DefaultDrawingSupplier(
                PALETTE,
                DefaultDrawingSupplier.DEFAULT_OUTLINE_PAINT_SEQUENCE,
                DefaultDrawingSupplier.DEFAULT_STROKE_SEQUENCE,
                DefaultDrawingSupplier.DEFAULT_OUTLINE_STROKE_SEQUENCE,
                DefaultDrawingSupplier.DEFAULT_SHAPE_SEQUENCE));
    }

    private ChartTheme() {
    }

    public static void apply(JFreeChart chart) {
        theme.apply(chart);

        chart.setBackgroundPaint(Color.WHITE);
        chart.setBorderVisible(false);
        chart.setPadding(new RectangleInsets(8, 8, 8, 8));

        Plot plot = chart.getPlot();
        if (plot == null) {
            return;
        }
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setNoDataMessage("暂无数据");
        plot.setNoDataMessageFont(LABEL_FONT);
        plot.setNoDataMessagePaint(new Color(0x999999));

        if (plot instanceof CategoryPlot cp) {
            cp.setDomainGridlinesVisible(true);
            cp.setRangeGridlinesVisible(true);
            cp.setDomainGridlinePaint(GRID_COLOR);
            cp.setRangeGridlinePaint(GRID_COLOR);
            cp.setOutlineVisible(false);

            if (cp.getDomainAxis() != null) {
                cp.getDomainAxis().setTickLabelFont(TICK_FONT);
                cp.getDomainAxis().setLabelFont(LABEL_FONT);
                cp.getDomainAxis().setAxisLinePaint(AXIS_COLOR);
                cp.getDomainAxis().setTickMarkPaint(AXIS_COLOR);
            }
            if (cp.getRangeAxis() != null) {
                cp.getRangeAxis().setTickLabelFont(TICK_FONT);
                cp.getRangeAxis().setLabelFont(LABEL_FONT);
                cp.getRangeAxis().setAxisLinePaint(AXIS_COLOR);
                cp.getRangeAxis().setTickMarkPaint(AXIS_COLOR);
            }

            if (cp.getRenderer() instanceof BarRenderer br) {
                br.setShadowVisible(false);
                br.setBarPainter(new StandardBarPainter());
                br.setDrawBarOutline(false);
                br.setItemMargin(0.02);
                int count = cp.getDataset().getColumnCount();
                for (int i = 0; i < count; i++) {
                    br.setSeriesPaint(i, PALETTE[i % PALETTE.length]);
                }
            }
        }

        if (plot instanceof PiePlot pp) {
            pp.setLabelGenerator(new StandardPieSectionLabelGenerator(
                    "{0}: {1} ({2})",
                    new DecimalFormat("0"), new DecimalFormat("0.0%")));
            pp.setLabelFont(new Font(Constants.CHART_FONT, Font.PLAIN, 10));
            pp.setLabelBackgroundPaint(new Color(255, 255, 255, 200));
            pp.setLabelOutlinePaint(null);
            pp.setLabelShadowPaint(null);
            pp.setShadowPaint(null);
            pp.setSectionOutlinesVisible(false);
            pp.setSimpleLabels(true);
            pp.setInteriorGap(0.04);
            pp.setCircular(true);

            int count = pp.getDataset().getItemCount();
            for (int i = 0; i < count; i++) {
                pp.setSectionPaint(pp.getDataset().getKey(i), PALETTE[i % PALETTE.length]);
            }
        }
    }
}
