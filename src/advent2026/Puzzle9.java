package advent2026;

import static advent2026.Puzzle9.Adjacent.BLOCKED;
import static advent2026.Puzzle9.Adjacent.CONNECTING;
import static advent2026.Puzzle9.Adjacent.UNKNOWN;
import static java.util.stream.Collectors.joining;

import com.google.common.collect.ImmutableMap;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.Callable;

/// @author Éamonn McManus
public class Puzzle9 {

  private static final String SAMPLE1 =
      """
      ...#..
      ......
      F...F.
      L..7..
      ......
      ...#..
      """;

  private static final String SAMPLE2 =
      """
      F-7
      |#|
      L-J
      """;

  private static final String SAMPLE3 =
      """
      ..........
      .|.F..|...
      ..|....-..
      ...L.F-..J
      L...#...-.
      .....-...|
      ..7#L..|..
      |.........
      ..||..-.-.
      ..........
      """;

  private static final Map<String, Callable<Reader>> INPUT_PRODUCERS =
      ImmutableMap.of(
          "sample 1",
          () -> new StringReader(SAMPLE1),
          "sample 2",
          () -> new StringReader(SAMPLE2),
          "sample 3",
          () -> new StringReader(SAMPLE3),
          "problem",
          () -> new InputStreamReader(Puzzle9.class.getResourceAsStream("puzzle9.txt")));

  public static void main(String[] args) throws Exception {
    for (var entry : INPUT_PRODUCERS.entrySet()) {
      String name = entry.getKey();
      try (Reader r = entry.getValue().call()) {
        char[][] grid = r.readAllLines().stream().map(Puzzle9::prettify).toArray(char[][]::new);
        connect(grid);
        System.out.printf("For %s, print time is %d\n", name, cost(grid));
      }
    }
  }

  enum Adjacent {
    BLOCKED,
    CONNECTING,
    UNKNOWN
  }

  private static void connect(char[][] grid) {
    int height = grid.length;
    int width = grid[0].length;
    boolean changed;
    do {
      changed = false;
      for (int line = 0; line < height; line++) {
        for (int col = 0; col < width; col++) {
          if (grid[line][col] != '.') {
            continue;
          }
          char leftC = (col == 0) ? '#' : grid[line][col - 1];
          Adjacent left =
              switch (leftC) {
                case '#', '┃', '┛', '┓' -> BLOCKED;
                case '━', '┏', '┗' -> CONNECTING;
                default -> UNKNOWN;
              };

          char rightC = (col == width - 1) ? '#' : grid[line][col + 1];
          Adjacent right =
              switch (rightC) {
                case '#', '┃', '┏', '┗' -> BLOCKED;
                case '━', '┛', '┓' -> CONNECTING;
                default -> UNKNOWN;
              };

          char upC = (line == 0) ? '#' : grid[line - 1][col];
          Adjacent up =
              switch (upC) {
                case '#', '━', '┗', '┛' -> BLOCKED;
                case '┃', '┏', '┓' -> CONNECTING;
                default -> UNKNOWN;
              };

          char downC = (line == height - 1) ? '#' : grid[line + 1][col];
          Adjacent down =
              switch (downC) {
                case '#', '━', '┏', '┓' -> BLOCKED;
                case '┃', '┗', '┛' -> CONNECTING;
                default -> UNKNOWN;
              };

          char replace = '.';
          if ((left == BLOCKED && up == BLOCKED) || (right == CONNECTING && down == CONNECTING)) {
            replace = '┏';
          } else if ((left == BLOCKED && down == BLOCKED)
              || (right == CONNECTING && up == CONNECTING)) {
            replace = '┗';
          } else if ((right == BLOCKED && up == BLOCKED)
              || (left == CONNECTING && down == CONNECTING)) {
            replace = '┓';
          } else if ((right == BLOCKED && down == BLOCKED)
              || (left == CONNECTING && up == CONNECTING)) {
            replace = '┛';
          } else if ((up == BLOCKED && down == BLOCKED)
              || (left == CONNECTING && right == CONNECTING)) {
            replace = '━';
          } else if ((left == BLOCKED && right == BLOCKED)
              || (up == CONNECTING && down == CONNECTING)) {
            replace = '┃';
          }
          if (replace != '.') {
            grid[line][col] = replace;
            changed = true;
          }
        }
      }
    } while (changed);
  }

  private static final ImmutableMap<Character, Integer> COST =
      ImmutableMap.of(
          '┃', 2,
          '━', 3,
          '┏', 5,
          '┓', 7,
          '┗', 11,
          '┛', 13);

  private static long cost(char[][] grid) {
    long total = 0;
    int height = grid.length;
    int width = grid[0].length;
    for (int line = 0; line < height; line++) {
      for (int col = 0; col < width; col++) {
        char c = grid[line][col];
        Integer cost = COST.get(c);
        if (cost != null) {
          long positionFactor = 1 + line + 1000 * col;
          total += positionFactor * cost;
        }
      }
    }
    return total;
  }

  private static String gridString(char[][] grid) {
    return Arrays.stream(grid).map(String::new).collect(joining("\n"));
  }

  private static char[] prettify(String s) {
    char[] result = new char[s.length()];
    for (int i = 0; i < s.length(); i++) {
      char in = s.charAt(i);
      char out =
          switch (in) {
            case '#', '.' -> in;
            case '|' -> '┃';
            case '-' -> '━';
            case 'F' -> '┏';
            case 'J' -> '┛';
            case '7' -> '┓';
            case 'L' -> '┗';
            default -> throw new AssertionError(in);
          };
      result[i] = out;
    }
    return result;
  }
}