package advent2026;

import java.io.InputStreamReader;
import java.io.Reader;
import java.util.List;

/**
 * @author Éamonn McManus
 */
public class Puzzle4 {

  public static void main(String[] args) throws Exception {
    List<String> lines;
    try (Reader reader = new InputStreamReader(Puzzle4.class.getResourceAsStream("puzzle4.txt"))) {
      lines = reader.readAllLines();
    }
    long count = 0;
    for (String line : lines) {
      count += minInstructions(line);
    }
    System.out.printf("Part 1, min instructions %d\n", count);
    System.out.printf("Part 2, min instructions %d\n", minInstructions(String.join("", lines)));
  }

  static long minInstructions(String barcode) {
    int len = barcode.length();
    for (int minLen = 1; minLen <= len; minLen++) {
      char[] found = new char[minLen];
      boolean ok = true;
      for (int i = 0; i < len; i++) {
        int mi = i % minLen;
        char c = barcode.charAt(i);
        if (c != '?') {
          char existing = found[mi];
          if (existing != 0 && existing != c) {
            ok = false;
            break;
          }
          found[mi] = c;
        }
      }
      if (ok) {
        return minLen;
      }
    }
    return 0;
  }

}
