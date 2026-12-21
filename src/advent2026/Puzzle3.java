package advent2026;

import adventlib.CharGrid;
import java.io.InputStreamReader;
import java.io.Reader;

/**
 * @author Éamonn McManus
 */
public class Puzzle3 {

  public static void main(String[] args) throws Exception {
    String input;
    try (Reader reader = new InputStreamReader(Puzzle3.class.getResourceAsStream("puzzle3.txt"))) {
      input = reader.readAllAsString();
    }
    System.out.printf("Part 1, square count is %d\n", countSquares(input));
    System.out.printf("Part 2, square count is %d\n", countRotatedSquares(input));
  }

  static long countSquares(String gridString) {
    CharGrid grid = new CharGrid(gridString.lines().toList());
    return countSquares(grid);
  }

  private static long countSquares(CharGrid grid) {
    long squares = 0;
    for (int h = 0; h < grid.height(); h++) {
      for (int w = 0; w < grid.width(); w++) {
        if (grid.get(h, w) == '#') {
          int stop = Math.min(grid.height() - h, grid.width() - w);
          for (int i = 1; i < stop; i++) {
            if (grid.get(h, w + i) == '#'
                && grid.get(h + i, w) == '#'
                && grid.get(h + i, w + i) == '#') {
              squares++;
            }
          }
        }
      }
    }
    return squares;
  }

  static long countRotatedSquares(String gridString) {
    CharGrid grid = new CharGrid(gridString.lines().toList());
    return countRotatedSquares(grid);
  }

  private static long countRotatedSquares(CharGrid grid) {
    long squares = countSquares(grid);
    // Now we're looking for tilted squares.
    // The topmost point of the square t will be our (h, w).
    // There is an adjacent corner c of the square that is below and to the left of t, with
    // coordinates (h', w'). Then the other adjacent corner is reached from t by going down as much
    // as we went left to c, and right as much as we went down, giving (h + (w - w'), w + (h' - h)),
    // And the diagonally opposite corner is reached from c by applying that
    // same delta,
    // .#...  <-- t = (h, w)
    // ....#  <-- (h + (w - w'), w + (h' - h)
    // .....
    // #....  <-- c = (h', w')
    // ...#.  <-- (h' + (w - w'), w' + (h' - h)
    for (int h = 0; h < grid.height(); h++) {
      for (int w = 0; w < grid.width(); w++) {
        if (grid.get(h, w) == '#') {
          for (int hh = h + 1; hh < grid.height(); hh++) {
            for (int ww = 0; ww < w; ww++) {
              if (grid.get(hh, ww) == '#'
                  && grid.get(h + w - ww, w + hh - h) == '#'
                  && grid.get(hh + w - ww, ww + hh - h) == '#') {
                squares++;
              }
            }
          }
        }
      }
    }
    return squares;
  }
}
