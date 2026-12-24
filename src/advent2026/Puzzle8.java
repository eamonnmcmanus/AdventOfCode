package advent2026;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkState;
import static com.google.common.collect.ImmutableMap.toImmutableMap;
import static com.google.common.collect.ImmutableSet.toImmutableSet;
import static java.lang.Integer.parseInt;
import static java.lang.Math.toIntExact;
import static java.util.Map.entry;
import static java.util.stream.Collectors.joining;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.SetMultimap;
import com.google.common.collect.Sets;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import org.jspecify.annotations.Nullable;

/**
 * @author Éamonn McManus
 */
public class Puzzle8 {

  private static final String SAMPLE =
      """
      Seed: abcde
      Password start: 60
      Password length: 8
      """;

  private static final Map<String, Callable<Reader>> INPUT_PRODUCERS =
      ImmutableMap.of(
          "sample",
          () -> new StringReader(SAMPLE),
          "problem",
          () -> new InputStreamReader(Puzzle8.class.getResourceAsStream("puzzle8.txt")));

  private static final Pattern PATTERN =
      Pattern.compile(
          """
          Seed: (.*)
          Password start: (\\d+)
          Password length: (\\d+)
          """);

  public static void main(String[] args) throws Exception {
    for (var entry : INPUT_PRODUCERS.entrySet()) {
      String name = entry.getKey();
      try (Reader r = entry.getValue().call()) {
        String input = r.readAllAsString();
        Matcher matcher = PATTERN.matcher(input);
        checkArgument(matcher.matches(), "Does not match:\n%s", input);
        String seed = " " + matcher.group(1); // prefix space to get 1-origin
        int start = Integer.parseInt(matcher.group(2));
        int length = Integer.parseInt(matcher.group(3));
        System.out.printf("For %s, Part 1 password is %s\n", name, password(seed, start, length));
        System.out.printf(
            "For %s, Part 2 password is %s\n",
            name, password(seed, start + 100000000000000L, length));
      }
    }
  }

  private static String password(String seed, long start, int length) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < length; i++) {
      long index = start + i;
      sb.append(charAt(seed, index));
    }
    return sb.toString();
  }

  private static char charAt(String seed, long index) {
    if (index < seed.length()) {
      return seed.charAt(toIntExact(index));
    }
    long len = seed.length();
    for (int step = 1; ; step++) {
      // The characters at this step start at index `len` and continue to before `len + step`.
      // The character at `len + i` comes from `2 * step - 1 - i`, so the character at `len` comes
      // from `2 * step - 1`, the character at `len + 1` comes from `2 * step - 2`, etc.
      long end = len + step;
      if (index < end) {
        long i = index - len;
        return charAt(seed, 2 * step - 1 - i);
      }
      len = end;
    }
  }
}
