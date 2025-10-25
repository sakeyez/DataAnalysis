import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.apache.commons.math3.stat.regression.OLSMultipleLinearRegression;

import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


public class DataAnalysis {

    public static void main(String[] args) {


        // 加载数据
        String csvFileName = "data.csv";
        List<double[]> rawData = loadDataFromCsv(csvFileName);

        // 报错
        if (rawData == null || rawData.isEmpty()) {
            System.err.println("error" + csvFileName );
            return;
        }

        // 数据处理
        List<Double> xValues = new ArrayList<>();
        List<Double> yValues = new ArrayList<>();
        List<double[]> xTransformedValues = new ArrayList<>();

        for (double[] row : rawData) {

            double nds_force = row[0];  //nds_force
            double ds_force = row[1];   //ds_force
            double nds_gap = row[2];    //nds_gap
            double ds_gap = row[3];     //ds_gap

            // 计算 x (总作用力)和 y (总位移)的值。
            double x = (nds_force + ds_force) / 10000.0;
            double y = -(nds_gap + ds_gap) / 2.0;

            xValues.add(x);
            yValues.add(y);


            double[] xTransformed = new double[4];
            xTransformed[0] = Math.sqrt(x);      // x ^0.5
            xTransformed[1] = x;                 // x
            xTransformed[2] = Math.pow(x, 1.5);  // x ^1.5
            xTransformed[3] = Math.pow(x, 2.0);  // x ^2.0
            xTransformedValues.add(xTransformed);
        }


        OLSMultipleLinearRegression regression = new OLSMultipleLinearRegression();


        // 将List<Double>转为 double[]
        double[] yArray = new double[yValues.size()];
        for (int i = 0; i < yValues.size(); i++) {
            yArray[i] = yValues.get(i);
        }

        double[][] xTransformedArray = new double[xTransformedValues.size()][];
        for (int i = 0; i < xTransformedValues.size(); i++) {
            xTransformedArray[i] = xTransformedValues.get(i);
        }


        regression.newSampleData(yArray, xTransformedArray);


        double[] coefficients = regression.estimateRegressionParameters();


        System.out.printf("A0 : %.2f%n", coefficients[0]);
        System.out.printf("A1 : %.2f%n", coefficients[1]);
        System.out.printf("A2 : %.2f%n", coefficients[2]);
        System.out.printf("A3 : %.2f%n", coefficients[3]);
        System.out.printf("A4 : %.2f%n", coefficients[4]);

        CurvePlotter.showChart(xValues, yValues, coefficients);
    }


    private static List<double[]> loadDataFromCsv(String fileName) {
        List<double[]> data = new ArrayList<>();

        // 查找文件。
        URL fileUrl = DataAnalysis.class.getClassLoader().getResource(fileName);
        if (fileUrl == null) {
            return null;
        }


        try (CSVReader reader = new CSVReader(new FileReader(fileUrl.getFile(), StandardCharsets.UTF_8))) {

            reader.skip(1);
            List<String[]> allRows = reader.readAll();
            for (String[] row : allRows) {
                double[] rowData = new double[4];
                rowData[0] = Double.parseDouble(row[0]); // nds_force
                rowData[1] = Double.parseDouble(row[1]); // ds_force
                rowData[2] = Double.parseDouble(row[2]); // nds_gap
                rowData[3] = Double.parseDouble(row[3]); // ds_gap
                data.add(rowData);
            }
        } catch (IOException | CsvException e) {
            // 报错
            System.err.println( e.getMessage());
            e.printStackTrace();
            return null;
        }
        return data;
    }
}