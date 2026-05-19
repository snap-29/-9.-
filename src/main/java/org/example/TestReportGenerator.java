package org.example;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class TestReportGenerator {

    public static void generateHtmlReport(List<TestResult> results, String outputPath) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n");
        html.append("<html lang='ru'>\n<head>\n");
        html.append("<meta charset='UTF-8'>\n");
        html.append("<title>Cross-Platform Testing Report</title>\n");
        html.append("<style>\n");
        html.append("body { font-family: Arial, sans-serif; margin: 20px; background: #f5f5f5; }\n");
        html.append(".container { max-width: 1200px; margin: 0 auto; background: white; padding: 20px; border-radius: 8px; }\n");
        html.append("h1 { color: #333; border-bottom: 2px solid #4CAF50; padding-bottom: 10px; }\n");
        html.append(".summary { background: #e3f2fd; padding: 15px; border-radius: 5px; margin: 20px 0; }\n");
        html.append(".test-card { border: 1px solid #ddd; margin: 15px 0; padding: 15px; border-radius: 5px; }\n");
        html.append(".success { border-left: 5px solid #4CAF50; }\n");
        html.append(".failed { border-left: 5px solid #f44336; }\n");
        html.append(".error { color: #f44336; font-weight: bold; }\n");
        html.append(".warning { color: #ff9800; }\n");
        html.append(".screenshots { display: flex; flex-wrap: wrap; gap: 10px; margin-top: 10px; }\n");
        html.append(".screenshots img { max-width: 300px; border: 1px solid #ddd; border-radius: 4px; }\n");
        html.append("table { width: 100%; border-collapse: collapse; margin: 10px 0; }\n");
        html.append("th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }\n");
        html.append("th { background: #4CAF50; color: white; }\n");
        html.append("</style>\n");
        html.append("</head>\n<body>\n");
        html.append("<div class='container'>\n");

        html.append("<h1>Cross-Platform Web Application Testing Report</h1>\n");
        html.append("<p><strong>Report Date:</strong> ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"))).append("</p>\n");

        long total = results.size();
        long passed = 0;
        for (TestResult r : results) {
            if (r.success) {
                passed++;
            }
        }
        long failed = total - passed;

        html.append("<div class='summary'>\n");
        html.append("<h2>Summary</h2>\n");
        html.append("<p>Successful: ").append(passed).append("</p>\n");
        html.append("<p>Failed: ").append(failed).append("</p>\n");
        html.append("<p>Total Tests: ").append(total).append("</p>\n");
        html.append("</div>\n");

        html.append("<h2>Test Results by OS and Browser</h2>\n");

        for (TestResult result : results) {
            String statusClass = result.success ? "success" : "failed";
            html.append("<div class='test-card ").append(statusClass).append("'>\n");
            html.append("<h3>").append(result.osName).append(" - ").append(result.browserName).append("</h3>\n");
            html.append("<p><strong>Time:</strong> ").append(result.testTime).append("</p>\n");
            html.append("<p><strong>Page Title:</strong> ").append(escapeHtml(result.pageTitle)).append("</p>\n");
            html.append("<p><strong>Status:</strong> ").append(result.success ? "SUCCESS" : "FAILED").append("</p>\n");

            if (!result.errors.isEmpty()) {
                html.append("<div class='error'>Errors:<ul>");
                for (String error : result.errors) {
                    html.append("<li>").append(escapeHtml(error)).append("</li>");
                }
                html.append("</ul></div>\n");
            }

            if (!result.warnings.isEmpty()) {
                html.append("<div class='warning'>Warnings:<ul>");
                for (String warning : result.warnings) {
                    html.append("<li>").append(escapeHtml(warning)).append("</li>");
                }
                html.append("</ul></div>\n");
            }

            html.append("<h4>Responsiveness:</h4>\n");
            html.append("<table>\n<tr><th>Screen Width</th><th>Result</th></tr>\n");
            for (Map.Entry<String, String> entry : result.responsiveTests.entrySet()) {
                String status = entry.getValue().contains("OK") ? "OK" : "FAIL";
                html.append("<tr><td>").append(entry.getKey()).append("</td><td>").append(status).append(" ").append(escapeHtml(entry.getValue())).append("</td></tr>\n");
            }
            html.append("</table>\n");

            if (!result.screenshotPaths.isEmpty()) {
                html.append("<h4>Screenshots:</h4>\n");
                html.append("<div class='screenshots'>\n");
                for (String path : result.screenshotPaths) {
                    if (path.contains(".png")) {
                        html.append("<div><img src='../").append(path).append("' alt='Screenshot' style='max-width:300px'><br><small>").append(path).append("</small></div>\n");
                    }
                }
                html.append("</div>\n");
            }

            html.append("</div>\n");
        }

        html.append("<h2>Recommendations</h2>\n");
        html.append("<ul>\n");
        html.append("<li>Use relative units (rem, vw, %) instead of fixed pixels</li>\n");
        html.append("<li>Add CSS media queries for different resolutions</li>\n");
        html.append("<li>Test navigation on mobile devices</li>\n");
        html.append("<li>Optimize images for different screen sizes</li>\n");
        html.append("</ul>\n");

        html.append("</div>\n</body>\n</html>");

        try (FileWriter writer = new FileWriter(outputPath)) {
            writer.write(html.toString());
            System.out.println("HTML report saved: " + outputPath);
        } catch (IOException e) {
            System.err.println("Failed to save report: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}