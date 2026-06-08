import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Renders a lightweight HTML report from PokerStats CSV output.
 */
public class PokerReport {

  private static final int CHART_WIDTH = 920;
  private static final int CHART_HEIGHT = 280;
  private static final int CHART_PADDING = 40;

  private static class Row {
    String rank;
    int count;
    double empirical;
    double theory;
    double error;
    double ci95;
  }

  public static void main(String[] args) {
    if (args.length != 2) {
      System.err.println("Usage: PokerReport <input-csv> <output-html>");
      System.exit(1);
    }

    try {
      List<Row> rows = readRows(args[0]);
      writeHtml(rows, args[1]);
      System.out.printf("Report generated: %s%n", args[1]);
    }
    catch (IOException error) {
      System.err.printf("Error: %s%n", error.getMessage());
      System.exit(2);
    }
  }

  private static List<Row> readRows(String csvFile) throws IOException {
    List<Row> rows = new ArrayList<Row>();
    try (BufferedReader reader = new BufferedReader(new FileReader(csvFile))) {
      String header = reader.readLine();
      if (header == null) {
        return rows;
      }

      String line;
      while ((line = reader.readLine()) != null) {
        String[] parts = line.split(",");
        if (parts.length < 5) {
          continue;
        }

        Row row = new Row();
        row.rank = parts[0];
        row.count = Integer.parseInt(parts[1]);
        row.empirical = Double.parseDouble(parts[2]);
        row.theory = Double.parseDouble(parts[3]);
        row.error = Double.parseDouble(parts[4]);
        row.ci95 = parts.length >= 6 ? Double.parseDouble(parts[5]) : 0.0;
        rows.add(row);
      }
    }
    return rows;
  }

  private static void writeHtml(List<Row> rows, String outputFile) throws IOException {
    double maxEmpirical = 0.0;
    double maxTheory = 0.0;
    double maxError = 0.0;

    for (Row row : rows) {
      maxEmpirical = Math.max(maxEmpirical, row.empirical);
      maxTheory = Math.max(maxTheory, row.theory);
      maxError = Math.max(maxError, row.error);
    }
    if (maxEmpirical <= 0.0) {
      maxEmpirical = 1.0;
    }
    if (maxTheory <= 0.0) {
      maxTheory = 1.0;
    }
    if (maxError <= 0.0) {
      maxError = 1.0;
    }

    double maxCurveY = Math.max(maxEmpirical, maxTheory);
    String empiricalCurve = buildCurvePoints(rows, maxCurveY, true);
    String theoryCurve = buildCurvePoints(rows, maxCurveY, false);

    try (PrintWriter writer = new PrintWriter(outputFile)) {
      writer.println("<!doctype html>");
      writer.println("<html lang=\"en\">");
      writer.println("<head>");
      writer.println("  <meta charset=\"utf-8\">");
      writer.println(
        "  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
      );
      writer.println("  <title>Poker Statistics Report</title>");
      writer.println("  <style>");
      writer.println(
        "    :root { --bg: #f6f8fb; --card: #ffffff; --ink: #18212f;"
          + " --muted: #4e5c74; --bar: #0f766e; --grid: #dbe3ef; }"
      );
      writer.println(
        "    body { font-family: 'Segoe UI', Tahoma, sans-serif; margin: 0;"
          + " background: radial-gradient(circle at top right, #dde7ff, var(--bg));"
          + " color: var(--ink); }"
      );
      writer.println("    .wrap { max-width: 1024px; margin: 0 auto; padding: 32px 18px 48px; }");
      writer.println(
        "    .card { background: var(--card); border-radius: 14px;"
          + " box-shadow: 0 10px 30px rgba(24,33,47,0.08);"
          + " padding: 18px; margin-bottom: 18px; }"
      );
      writer.println("    h1 { margin: 0 0 8px; font-size: 28px; }");
      writer.println("    p { margin: 0; color: var(--muted); }");
      writer.println("    table { width: 100%; border-collapse: collapse; margin-top: 14px; }");
      writer.println(
        "    th, td { border-bottom: 1px solid var(--grid); padding: 10px;"
          + " text-align: right; font-size: 14px; }"
      );
      writer.println("    th:first-child, td:first-child { text-align: left; }");
      writer.println(
        "    .bar-row { display: grid; grid-template-columns: 180px 1fr 80px;"
          + " gap: 10px; align-items: center; margin: 8px 0; }"
      );
      writer.println(
        "    .bar-shell { background: #e9eef7; border-radius: 8px;"
          + " overflow: hidden; height: 20px; }"
      );
      writer.println(
        "    .bar { height: 20px;"
          + " background: linear-gradient(90deg, #0ea5a3, var(--bar)); }"
      );
      writer.println(
          "    .legend { display: flex; gap: 18px; margin-top: 12px; color: var(--muted); }"
      );
      writer.println(
          "    .dot { display: inline-block; width: 10px; height: 10px; border-radius: 50%; }"
      );
      writer.println("    .dot.e { background: #0f766e; } .dot.t { background: #e11d48; }");
        writer.println("    .dot.c { background: #7c3aed; }");
      writer.println("    ul { margin: 10px 0 0; padding-left: 18px; color: var(--muted); }");
      writer.println("  </style>");
      writer.println("</head>");
      writer.println("<body>");
      writer.println("  <div class=\"wrap\">");
      writer.println("    <div class=\"card\">");
      writer.println("      <h1>Poker Simulation Report</h1>");
        writer.println(
          "      <p>Empirical probabilities vs theoretical baselines"
            + " for five-card draw ranks.</p>"
        );
      writer.println("    </div>");
      writer.println("    <div class=\"card\">");
      writer.println("      <h2>Distribution</h2>");
      for (Row row : rows) {
        double width = 100.0 * row.empirical / maxEmpirical;
        writer.printf(
          "      <div class=\"bar-row\"><div>%s</div><div class=\"bar-shell\">"
            + "<div class=\"bar\" style=\"width: %.2f%%\"></div></div>"
            + "<div>%.4f%%</div></div>%n",
            prettyRank(row.rank), width, row.empirical);
      }
      writer.println("    </div>");
      writer.println("    <div class=\"card\">");
      writer.println("      <h2>Empirical vs Theoretical Curve</h2>");
      writer.printf(
          "      <svg viewBox=\"0 0 %d %d\" width=\"100%%\" role=\"img\">%n",
          CHART_WIDTH,
          CHART_HEIGHT
      );
      writer.printf(
          "        <line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\" stroke=\"#bfd0ea\"/>%n",
          CHART_PADDING,
          CHART_HEIGHT - CHART_PADDING,
          CHART_WIDTH - CHART_PADDING,
          CHART_HEIGHT - CHART_PADDING
      );
      writer.printf(
          "        <line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\" stroke=\"#bfd0ea\"/>%n",
          CHART_PADDING,
          CHART_PADDING,
          CHART_PADDING,
          CHART_HEIGHT - CHART_PADDING
      );
      writer.printf(
          "        <polyline fill=\"none\" stroke=\"#0f766e\" stroke-width=\"3\" points=\"%s\"/>%n",
          empiricalCurve
      );
      writer.printf(
          "        <polyline fill=\"none\" stroke=\"#e11d48\" stroke-width=\"3\" points=\"%s\"/>%n",
          theoryCurve
      );
          for (int i = 0; i < rows.size(); ++i) {
          Row row = rows.get(i);
          double x = xPosition(rows.size(), i);
          double lowY = yPosition(maxCurveY, Math.max(0.0, row.empirical - row.ci95));
          double highY = yPosition(maxCurveY, row.empirical + row.ci95);
          double empiricalY = yPosition(maxCurveY, row.empirical);
          writer.printf(
            Locale.US,
            "        <line x1=\"%.2f\" y1=\"%.2f\" x2=\"%.2f\" y2=\"%.2f\" stroke=\"#7c3aed\" stroke-width=\"2\" opacity=\"0.55\"/>%n",
            x, lowY, x, highY
          );
          writer.printf(
            Locale.US,
            "        <circle cx=\"%.2f\" cy=\"%.2f\" r=\"4\" fill=\"#0f766e\"/>%n",
            x, empiricalY
          );
          }
      writer.println("      </svg>");
      writer.println("      <div class=\"legend\">");
      writer.println("        <span><span class=\"dot e\"></span> Empirical</span>");
      writer.println("        <span><span class=\"dot t\"></span> Theoretical</span>");
          writer.println("        <span><span class=\"dot c\"></span> 95% confidence interval</span>");
      writer.println("      </div>");
      writer.println("    </div>");
      writer.println("    <div class=\"card\">");
      writer.println("      <h2>Auto Insights</h2>");
        double meanAbsError = meanError(rows);
      writer.printf(
          "      <p>Mean absolute error across ranks: <strong>%.4f%%</strong></p>%n",
          meanAbsError
      );
      writer.println("      <ul>");
      for (Row row : topErrorRows(rows, 3)) {
        writer.printf(
            Locale.US,
            "        <li>%s shows %.4f%% absolute error (empirical %.4f%% vs theory %.4f%%).</li>%n",
            prettyRank(row.rank),
            row.error,
            row.empirical,
            row.theory
        );
      }
      writer.println("      </ul>");
          writer.println("      <h3>Suggested Next Run</h3>");
          writer.printf(
            "      <p><strong>Simulation:</strong> %s</p>%n",
            recommendSimulationCommand(meanAbsError)
          );
          writer.printf(
            "      <p><strong>Stability:</strong> %s</p>%n",
            recommendExperimentCommand(meanAbsError)
          );
      writer.println("    </div>");
      writer.println("    <div class=\"card\">");
      writer.println("      <h2>Detailed Comparison</h2>");
      writer.println("      <table>");
      writer.println(
          "        <thead><tr><th>Rank</th><th>Count</th><th>Empirical %</th>"
            + "<th>Theory %</th><th>Abs Error %</th><th>CI95 %</th></tr></thead>"
      );
      writer.println("        <tbody>");
      for (Row row : rows) {
        String heat = heatColor(row.error, maxError);
        writer.printf(
          "          <tr style=\"background:%s\"><td>%s</td><td>%d</td><td>%.6f</td>"
            + "<td>%.6f</td><td>%.6f</td><td>%.6f</td></tr>%n",
            heat, prettyRank(row.rank), row.count, row.empirical, row.theory, row.error, row.ci95);
      }
      writer.println("        </tbody>");
      writer.println("      </table>");
      writer.println("    </div>");
      writer.println("  </div>");
      writer.println("</body>");
      writer.println("</html>");
    }
  }

  private static String buildCurvePoints(
      List<Row> rows,
      double maxY,
      boolean empirical
  ) {
    if (rows.isEmpty()) {
      return "";
    }

    StringBuilder points = new StringBuilder();
    int plotWidth = CHART_WIDTH - 2 * CHART_PADDING;
    int plotHeight = CHART_HEIGHT - 2 * CHART_PADDING;

    for (int i = 0; i < rows.size(); ++i) {
      Row row = rows.get(i);
      double x;
      if (rows.size() == 1) {
        x = CHART_PADDING + plotWidth / 2.0;
      }
      else {
        x = CHART_PADDING + (plotWidth * i) / (double) (rows.size() - 1);
      }
      double value = empirical ? row.empirical : row.theory;
      double y = CHART_HEIGHT - CHART_PADDING - (plotHeight * value / maxY);
      if (i > 0) {
        points.append(' ');
      }
      points.append(String.format(Locale.US, "%.2f,%.2f", x, y));
    }
    return points.toString();
  }

  private static double xPosition(int rowCount, int index) {
    int plotWidth = CHART_WIDTH - 2 * CHART_PADDING;
    if (rowCount <= 1) {
      return CHART_PADDING + plotWidth / 2.0;
    }
    return CHART_PADDING + (plotWidth * index) / (double) (rowCount - 1);
  }

  private static double yPosition(double maxY, double value) {
    int plotHeight = CHART_HEIGHT - 2 * CHART_PADDING;
    double bounded = Math.max(0.0, Math.min(maxY, value));
    return CHART_HEIGHT - CHART_PADDING - (plotHeight * bounded / maxY);
  }

  private static String heatColor(double error, double maxError) {
    double ratio = Math.min(1.0, error / maxError);
    int red = 255;
    int green = (int) Math.round(255 - 105 * ratio);
    int blue = (int) Math.round(255 - 140 * ratio);
    return String.format("rgb(%d,%d,%d)", red, green, blue);
  }

  private static double meanError(List<Row> rows) {
    if (rows.isEmpty()) {
      return 0.0;
    }
    double sum = 0.0;
    for (Row row : rows) {
      sum += row.error;
    }
    return sum / rows.size();
  }

  private static List<Row> topErrorRows(List<Row> rows, int limit) {
    List<Row> sorted = new ArrayList<Row>(rows);
    Collections.sort(sorted, new Comparator<Row>() {
      @Override
      public int compare(Row left, Row right) {
        return Double.compare(right.error, left.error);
      }
    });
    int size = Math.min(limit, sorted.size());
    return sorted.subList(0, size);
  }

  private static String recommendSimulationCommand(double meanAbsError) {
    if (meanAbsError >= 0.8) {
      return "./gradlew simulateAndRenderReport -PreportTrials=120000";
    }
    if (meanAbsError >= 0.4) {
      return "./gradlew simulateAndRenderReport -PreportTrials=60000";
    }
    return "./gradlew simulateAndRenderReport -PreportTrials=30000";
  }

  private static String recommendExperimentCommand(double meanAbsError) {
    if (meanAbsError >= 0.8) {
      return "./gradlew runStabilityExperiment -PexperimentRuns=30 -PexperimentTrials=8000";
    }
    if (meanAbsError >= 0.4) {
      return "./gradlew runStabilityExperiment -PexperimentRuns=20 -PexperimentTrials=6000";
    }
    return "./gradlew runStabilityExperiment -PexperimentRuns=12 -PexperimentTrials=5000";
  }

  private static String prettyRank(String rank) {
    String[] words = rank.toLowerCase().split("_");
    StringBuilder title = new StringBuilder();
    for (String word : words) {
      if (title.length() > 0) {
        title.append(' ');
      }
      title.append(word.substring(0, 1).toUpperCase());
      title.append(word.substring(1));
    }
    return title.toString();
  }
}
