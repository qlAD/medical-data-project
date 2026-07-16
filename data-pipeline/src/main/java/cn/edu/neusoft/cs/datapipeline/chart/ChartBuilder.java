package cn.edu.neusoft.cs.datapipeline.chart;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import java.util.Map;

public final class ChartBuilder {
    private ChartBuilder() {
    }

    public static JFreeChart bar(String title, String xLabel, String yLabel,
                                 Map<String, ? extends Number> data) {
        var ds = new DefaultCategoryDataset();
        data.forEach((k, v) -> ds.setValue(v, "", k));
        var chart = ChartFactory.createBarChart(title, xLabel, yLabel, ds);
        ChartTheme.apply(chart);
        return chart;
    }

    public static JFreeChart hbar(String title, String xLabel, String yLabel,
                                  Map<String, ? extends Number> data) {
        var ds = new DefaultCategoryDataset();
        data.forEach((k, v) -> ds.setValue(v, "", k));
        var chart = ChartFactory.createBarChart(title, xLabel, yLabel, ds,
                PlotOrientation.HORIZONTAL, true, true, false);
        ChartTheme.apply(chart);
        return chart;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static JFreeChart pie(String title, Map<String, ? extends Number> data) {
        DefaultPieDataset ds = new DefaultPieDataset();
        data.forEach((k, v) -> ds.setValue(k, (Number) v));
        var chart = ChartFactory.createPieChart(title, ds, true, true, false);
        ChartTheme.apply(chart);
        return chart;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static JFreeChart ring(String title, Map<String, ? extends Number> data) {
        DefaultPieDataset ds = new DefaultPieDataset();
        data.forEach((k, v) -> ds.setValue(k, (Number) v));
        var chart = ChartFactory.createRingChart(title, ds, true, true, false);
        ChartTheme.apply(chart);
        return chart;
    }

    public static JFreeChart line(String title, String xLabel, String yLabel,
                                  Map<String, ? extends Number> data) {
        var ds = new DefaultCategoryDataset();
        data.forEach((k, v) -> ds.setValue(v, "", k));
        var chart = ChartFactory.createLineChart(title, xLabel, yLabel, ds);
        ChartTheme.apply(chart);
        return chart;
    }

    public static JFreeChart area(String title, String xLabel, String yLabel,
                                  Map<String, ? extends Number> data) {
        var ds = new DefaultCategoryDataset();
        data.forEach((k, v) -> ds.setValue(v, "", k));
        var chart = ChartFactory.createAreaChart(title, xLabel, yLabel, ds);
        ChartTheme.apply(chart);
        return chart;
    }
}
