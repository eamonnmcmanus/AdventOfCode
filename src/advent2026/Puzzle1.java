package advent2026;

import com.google.common.collect.HashMultiset;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Multiset;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

/**
 * @author Éamonn McManus
 */
public class Puzzle1 {
  private static final String SAMPLE =
      """
      57
      57
      55
      57
      76
      78
      57
      45
      43
      78
      43
      76
      43
      78
      57
      45
      57
      76
      43
      43
      76
      """;

  private static final Map<String, Callable<Reader>> INPUT_PRODUCERS =
      ImmutableMap.of(
          "sample", () -> new StringReader(SAMPLE),
          "problem", () -> new InputStreamReader(Puzzle1.class.getResourceAsStream("puzzle1.txt")));

  public static void main(String[] args) throws Exception {
    for (var entry : INPUT_PRODUCERS.entrySet()) {
      String name = entry.getKey();
      try (Reader r = entry.getValue().call()) {
        List<String> lines = r.readAllLines();
        Multiset<String> multilines = HashMultiset.create(lines);
        List<Long> sorted =
            multilines.entrySet().stream()
                .sorted(Comparator.comparing(Multiset.Entry::getCount))
                .map(Multiset.Entry::getElement)
                .map(Long::parseLong)
                .toList();
        long productOfGreatest =
            sorted.reversed().stream().limit(3).reduce(1L, Math::multiplyExact);
        long productOfLeast = sorted.stream().limit(3).reduce(1L, Math::multiplyExact);
        System.out.printf(
            "For %s, product of most frequent %d, of least frequent %d\n",
            name, productOfGreatest, productOfLeast);
      }
    }
  }
}
