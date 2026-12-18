package advent2026;

import com.google.common.collect.HashMultiset;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Multiset;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.util.Map;
import java.util.concurrent.Callable;

/**
 * @author Éamonn McManus
 */
public class Puzzle2 {
  private static final String SAMPLE1 = "obbvb";
  private static final String SAMPLE2 = "roygbv";
  private static final String SAMPLE3 = "vbgyor";
  private static final String SAMPLE4 = "vvvvvv";

  private static final Map<String, Callable<Reader>> INPUT_PRODUCERS =
      ImmutableMap.of(
          SAMPLE1,
          () -> new StringReader(SAMPLE1),
          SAMPLE2,
          () -> new StringReader(SAMPLE2),
          SAMPLE3,
          () -> new StringReader(SAMPLE3),
          SAMPLE4,
          () -> new StringReader(SAMPLE4),
          "problem",
          () -> new InputStreamReader(Puzzle2.class.getResourceAsStream("puzzle2.txt")));

  private static final String COLOURS = "roybgv";

  public static void main(String[] args) throws Exception {
    String problem = null;
    for (var entry : INPUT_PRODUCERS.entrySet()) {
      String name = entry.getKey();
      try (Reader r = entry.getValue().call()) {
        String program = r.readAllAsString().trim();
        part1(name, program);
        if (name.equals("problem")){
          problem = program;
        }
      }
    }
    for (String program : new String[] {"rybryb", "vrvbvg", "groovyyoyo", "roygbvroygbvroygbv"}) {
      part2(program, program);
    }
    part2("problem", problem);
  }

  private static void part1(String name, String program) {
    long distance = 0;
    int currentColour = 0;
    for (char c : program.toCharArray()) {
      int colour = COLOURS.indexOf(c);
      if (colour == currentColour) {
        distance += 6;
      } else {
        distance += Math.floorMod(colour - currentColour, 6);
        currentColour = colour;
      }
    }
    System.out.printf("Part 1: for %s, total distance %d\n", name, distance);
  }

  private static void part2(String name, String program) {
    Multiset<Integer> coloursRemaining = HashMultiset.create();
    for (char c : program.toCharArray()) {
      coloursRemaining.add(COLOURS.indexOf(c));
    }
    long distance = 0;
    int currentColour = 0;
    while (!coloursRemaining.isEmpty()) {
      if (coloursRemaining.contains(currentColour)) {
        distance += 6;
        coloursRemaining.remove(currentColour);
      } else {
        for (int next = 5; next > 0; next--) {
          int nextColour = Math.floorMod(currentColour + next, 6);
          if (coloursRemaining.contains(nextColour)) {
            distance += next;
            coloursRemaining.remove(nextColour);
            currentColour = nextColour;
            break;
          }
        }
      }
    }
    System.out.printf("Part 2: for %s, total distance %d\n", name, distance);
  }
}
