import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Renders a lightweight HTML report from PokerStats CSV output.
 */
public class PokerReport {

  private static class Row {
    String rank;
    int count;
    double empirical;
    double theory;
    double error;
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
        rows.add(row);
      }
    }
    return rows;
  }

  private static void writeHtml(List<Row> rows, String outputFile) throws IOException {
    double maxEmpirical = 0.0;
    for (Row row : rows) {
      maxEmpirical = Math.max(maxEmpirical, row.empirical);
    }
    if (maxEmpirical <= 0.0) {
      maxEmpirical = 1.0;
    }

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
      writer.println("      <h2>Detailed Comparison</h2>");
      writer.println("      <table>");
        writer.println(
          "        <thead><tr><th>Rank</th><th>Count</th><th>Empirical %</th>"
            + "<th>Theory %</th><th>Abs Error %</th></tr></thead>"
        );
      writer.println("        <tbody>");
      for (Row row : rows) {
        writer.printf(
          "          <tr><td>%s</td><td>%d</td><td>%.6f</td>"
            + "<td>%.6f</td><td>%.6f</td></tr>%n",
            prettyRank(row.rank), row.count, row.empirical, row.theory, row.error);
      }
      writer.println("        </tbody>");
      writer.println("      </table>");
      writer.println("    </div>");
      writer.println("  </div>");
      writer.println("</body>");
      writer.println("</html>");
    }
  }

  private static String prettyRank(String rank) {
    return rank.toLowerCase().replace('_', ' ')
        .replace("a kind", "a kind");
  }
}
