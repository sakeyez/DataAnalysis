import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartFrame;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.awt.Color;
import java.util.Collections;
import java.util.List;

/**
 * This class is responsible for plotting the data points and the regression curve.
 */
public class CurvePlotter {

    /**
     * Displays a chart with the original data points and the calculated regression line.
     * @param xData The original x values.
     * @param yData The original y values.
     * @param coefficients The calculated regression coefficients (A0 to A4).
     */
    public static void showChart(List<Double> xData, List<Double> yData, double[] coefficients) {
        // 1. Create a dataset for the original data points (plotted as dots)
        XYSeries originalDataSeries = new XYSeries("Original Data");
        // Because there are too many points (40k+), showing them all will be slow and messy.
        // So we only plot a subset of the points to get a general idea.
        int step = xData.size() / 1000; // We'll plot about 1000 points.
        if (step == 0) step = 1;
        for (int i = 0; i < xData.size(); i += step) {
            originalDataSeries.add(xData.get(i), yData.get(i));
        }

        // 2. Create a dataset for the regression curve (plotted as a line)
        XYSeries regressionLineSeries = new XYSeries("Regression Curve");
        // To draw a smooth curve, we find the min/max x and calculate many points in between.
        double minX = Collections.min(xData);
        double maxX = Collections.max(xData);
        int linePoints = 200; // The more points, the smoother the line.
        for (int i = 0; i <= linePoints; i++) {
            double currentX = minX + (maxX - minX) * i / linePoints;
            // Use the coefficients to calculate the predicted y for the current x
            double predictedY = calculatePredictedY(currentX, coefficients);
            regressionLineSeries.add(currentX, predictedY);
        }

        // 3. Combine both datasets to show on one chart
        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(originalDataSeries);
        dataset.addSeries(regressionLineSeries);

        // 4. Create the chart
        JFreeChart chart = ChartFactory.createXYLineChart(
                "Stiffness Curve Regression", // Chart title
                "x value",                    // X-axis label
                "y value",                    // Y-axis label
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false
        );

        // 5. Customize the chart's appearance
        XYPlot plot = chart.getXYPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        // Make the original data appear as small dots
        renderer.setSeriesLinesVisible(0, false); // Series 0: original data
        renderer.setSeriesShapesVisible(0, true);
        // Make the regression curve appear as a red line without dots
        renderer.setSeriesLinesVisible(1, true);  // Series 1: regression curve
        renderer.setSeriesShapesVisible(1, false);
        renderer.setSeriesPaint(1, Color.RED);
        plot.setRenderer(renderer);

        // 6. Display the chart in a window
        ChartFrame frame = new ChartFrame("Regression Analysis", chart);
        frame.pack();
        frame.setVisible(true);
    }

    /**
     * Calculates the predicted Y value for a given X using the regression formula.
     * Y = A0 + A1*x^0.5 + A2*x + A3*x^1.5 + A4*x^2
     */
    private static double calculatePredictedY(double x, double[] c) {
        return c[0] + c[1] * Math.sqrt(x) + c[2] * x + c[3] * Math.pow(x, 1.5) + c[4] * Math.pow(x, 2.0);
    }
}