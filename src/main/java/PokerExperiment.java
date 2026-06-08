import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Runs repeated simulations and summarizes stability of estimation errors.
 */
public class PokerExperiment {

  private static class Sample {
    final double empirical;
    final double absError;

    Sample(double empirical, double absError) {
      this.empirical = empirical;
      this.absError = absError;
    }
  }

  public static void main(String[] args) {
    if (args.length != 3) {
      System.err.println("Usage: PokerExperiment <runs> <trials-per-run> <output-csv>");
      System.exit(1);
    }

    try {
      int runs = Integer.parseInt(args[0]);
      int trials = Integer.parseInt(args[1]);
      if (runs <= 0 || trials <= 0) {
        throw new IllegalArgumentException("runs and trials-per-run must be positive");
      }

      Map<PokerHand.HandRank, List<Sample>> samples = runExperiment(runs, trials);
      writeSummary(samples, args[2]);
      System.out.printf("Experiment summary generated: %s%n", args[2]);
    }
    catch (IllegalArgumentException error) {
      System.err.printf("Error: %s%n", error.getMessage());
      System.exit(1);
    }
    catch (IOException error) {
      System.err.printf("Error: %s%n", error.getMessage());
      System.exit(2);
    }
  }

  private static Map<PokerHand.HandRank, List<Sample>> runExperiment(int runs, int trials)
      throws IOException {
    Map<PokerHand.HandRank, List<Sample>> map =
        new EnumMap<PokerHand.HandRank, List<Sample>>(PokerHand.HandRank.class);
    for (PokerHand.HandRank rank : PokerHand.HandRank.values()) {
      map.put(rank, new ArrayList<Sample>());
    }

    for (int i = 1; i <= runs; ++i) {
      String logName = String.format(Locale.US, "build/experiment-log-%02d.txt", i);
      String csvName = String.format(Locale.US, "build/experiment-run-%02d.csv", i);

      PokerStats stats = new PokerStats(logName, trials);
      stats.runTrials();
      stats.writeCsv(csvName);
      collectRunSamples(csvName, map);

      new File(logName).delete();
      new File(csvName).delete();
    }

    return map;
  }

  private static void collectRunSamples(String csvFile, Map<PokerHand.HandRank, List<Sample>> map)
      throws IOException {
    try (BufferedReader reader = new BufferedReader(new FileReader(csvFile))) {
      String header = reader.readLine();
      if (header == null) {
        return;
      }

      String line;
      while ((line = reader.readLine()) != null) {
        String[] parts = line.split(",");
        if (parts.length < 5) {
          continue;
        }
        PokerHand.HandRank rank = PokerHand.HandRank.valueOf(parts[0]);
        double empirical = Double.parseDouble(parts[2]);
        double absError = Double.parseDouble(parts[4]);
        map.get(rank).add(new Sample(empirical, absError));
      }
    }
  }

  private static void writeSummary(Map<PokerHand.HandRank, List<Sample>> samples, String output)
      throws IOException {
    try (PrintWriter writer = new PrintWriter(new File(output))) {
      writer.println(
          "hand_rank,mean_empirical_percent,mean_abs_error_percent,"
              + "std_abs_error_percent,min_abs_error_percent,max_abs_error_percent"
      );

      for (PokerHand.HandRank rank : PokerHand.HandRank.values()) {
        List<Sample> values = samples.get(rank);
        double meanEmpirical = meanEmpirical(values);
        double meanError = meanError(values);
        double stdError = stdError(values, meanError);
        double minError = minError(values);
        double maxError = maxError(values);

        writer.printf(Locale.US, "%s,%.6f,%.6f,%.6f,%.6f,%.6f%n",
            rank.name(), meanEmpirical, meanError, stdError, minError, maxError);
      }
    }
  }

  private static double meanEmpirical(List<Sample> samples) {
    double sum = 0.0;
    for (Sample sample : samples) {
      sum += sample.empirical;
    }
    return samples.isEmpty() ? 0.0 : sum / samples.size();
  }

  private static double meanError(List<Sample> samples) {
    double sum = 0.0;
    for (Sample sample : samples) {
      sum += sample.absError;
    }
    return samples.isEmpty() ? 0.0 : sum / samples.size();
  }

  private static double stdError(List<Sample> samples, double mean) {
    if (samples.isEmpty()) {
      return 0.0;
    }
    double sumSq = 0.0;
    for (Sample sample : samples) {
      double delta = sample.absError - mean;
      sumSq += delta * delta;
    }
    return Math.sqrt(sumSq / samples.size());
  }

  private static double minError(List<Sample> samples) {
    double min = Double.POSITIVE_INFINITY;
    for (Sample sample : samples) {
      min = Math.min(min, sample.absError);
    }
    return samples.isEmpty() ? 0.0 : min;
  }

  private static double maxError(List<Sample> samples) {
    double max = 0.0;
    for (Sample sample : samples) {
      max = Math.max(max, sample.absError);
    }
    return max;
  }
}
