package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentManager {
    public static ExtentReports createInstance() {
        ExtentSparkReporter spark = new ExtentSparkReporter("reports/FinalReport.html");
        spark.config().setReportName("ParaBank Testing");
        spark.config().setDocumentTitle("Test Execution Report");
        ExtentReports extent = new ExtentReports();
        extent.attachReporter(spark);
        return extent;
    }
}
