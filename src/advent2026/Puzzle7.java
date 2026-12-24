package advent2026;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkState;
import static com.google.common.collect.ImmutableMap.toImmutableMap;
import static com.google.common.collect.ImmutableSet.toImmutableSet;
import static java.lang.Integer.parseInt;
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
public class Puzzle7 {

  private static final String SAMPLE =
      """
      A is at 10606,13707
      B is +17,-161 from A
      C is -91,+60 from D
      E is at 10379,13888
      G is +0,-0 from H
      SHOVEL is between F and C
      F is at 9960,13817
      D is between E and B
      """;

  private static final Map<String, Callable<Reader>> INPUT_PRODUCERS =
      ImmutableMap.of(
          "sample",
          () -> new StringReader(SAMPLE),
          "problem",
          () -> new InputStreamReader(Puzzle7.class.getResourceAsStream("puzzle7.txt")));

  private static final Pattern IS = Pattern.compile("([A-Z]+) is (.*)");
  private static final Pattern IS_AT = Pattern.compile("at ([0-9]+),([0-9]+)");
  private static final Pattern IS_FROM = Pattern.compile("([+-][0-9]+),([+-][0-9]+) from ([A-Z]+)");
  private static final Pattern IS_BETWEEN = Pattern.compile("between ([A-Z]+) and ([A-Z]+)");

  public static void main(String[] args) throws Exception {
    for (var entry : INPUT_PRODUCERS.entrySet()) {
      String name = entry.getKey();
      try (Reader r = entry.getValue().call()) {
        List<Instruction> instructions = new ArrayList<>();
        List<String> lines = r.readAllLines();
        for (String line : lines) {
          Matcher isMatcher = IS.matcher(line);
          checkArgument(isMatcher.matches(), "Could not parse <%s>", line);
          String label = isMatcher.group(1);
          String rest = isMatcher.group(2);
          Instruction instruction =
              switch (rest) {
                case String s when matcher(IS_AT, s) instanceof Matcher m ->
                    new IsAt(label, new Coord(parseInt(m.group(1)), parseInt(m.group(2))));
                case String s when matcher(IS_FROM, s) instanceof Matcher m ->
                    new IsFrom(
                        label, new Coord(parseInt(m.group(1)), parseInt(m.group(2))), m.group(3));
                case String s when matcher(IS_BETWEEN, s) instanceof Matcher m ->
                    new IsBetween(label, m.group(1), m.group(2));
                default ->
                    throw new IllegalArgumentException("Could not parse <" + line + ">" + rest);
              };
          instructions.add(instruction);
        }
        Map<String, Coord> vars = solve(instructions);
        System.out.printf("For %s, SHOVEL is %s\n", name, vars.get("SHOVEL"));
        System.out.printf("For %s, X is %s\n", name, vars.get("X"));
      }
    }
  }

  private static @Nullable Matcher matcher(Pattern pattern, String s) {
    Matcher matcher = pattern.matcher(s);
    return matcher.matches() ? matcher : null;
  }

  static class Variables {
    private final Map<String, Coord> locations = new TreeMap<>();

    Variables() {}

    int knownCount(String... labels) {
      return Sets.intersection(locations.keySet(), Set.of(labels)).size();
    }

    Coord location(String label) {
      return locations.get(label);
    }

    void setLocation(String label, Coord location) {
      Coord old = locations.put(label, location);
      if (old != null) {
        checkState(
            location.equals(old), "inconsistent value for %s: %s vs %s", label, old, location);
      }
    }

    @Override
    public String toString() {
      return locations.entrySet().stream()
          .map(e -> e.getKey() + " = " + e.getValue())
          .collect(joining("\n"));
    }
  }

  sealed interface Instruction {
    Set<String> variables();

    Map.@Nullable Entry<String, Coord> deduce(Variables vars);
  }

  record IsAt(String label, Coord coord) implements Instruction {
    @Override
    public Set<String> variables() {
      return Set.of(label);
    }

    @Override
    public Map.@Nullable Entry<String, Coord> deduce(Variables vars) {
      if (vars.knownCount(label) == 0) {
        return entry(label, coord);
      } else {
        return null;
      }
    }

    @Override
    public String toString() {
      return label + " is at " + coord;
    }
  }

  record IsFrom(String label, Coord offset, String from) implements Instruction {
    @Override
    public Set<String> variables() {
      return Set.of(label, from);
    }

    @Override
    public Map.@Nullable Entry<String, Coord> deduce(Variables vars) {
      // LABEL is +1,+1 from FROM
      if (vars.knownCount(label, from) == 1) {
        Coord labelCoord = vars.location(label);
        Coord fromCoord = vars.location(from);
        if (labelCoord == null) {
          // FROM is known, LABEL is obtained by adding the offset
          return entry(label, fromCoord.plus(offset));
        } else {
          // LABEL is known, FROM is obtained by subtracting the offset
          checkState(fromCoord == null);
          return entry(from, labelCoord.minus(offset));
        }
      } else {
        return null;
      }
    }

    @Override
    public String toString() {
      return label + " is " + offset.toSignedString() + " from " + from;
    }
  }

  record IsBetween(String label, String first, String second) implements Instruction {
    @Override
    public Set<String> variables() {
      return Set.of(label, first, second);
    }

    @Override
    public Map.@Nullable Entry<String, Coord> deduce(Variables vars) {
      // a = (b + c) / 2  =>  2a = b + c  =>  b = 2a -c and c = 2a - b
      // LABEL is between FIRST and SECOND
      if (vars.knownCount(label, first, second) == 2) {
        Coord labelCoord = vars.location(label);
        Coord firstCoord = vars.location(first);
        Coord secondCoord = vars.location(second);
        if (labelCoord == null) {
          // FIRST and SECOND are known, LABEL is (FIRST + SECOND) / 2
          return entry(label, firstCoord.midpoint(secondCoord));
        } else if (firstCoord == null) {
          // LABEL and SECOND are known, FIRST is LABEL * 2 - SECOND
          return entry(first, labelCoord.plus(labelCoord).minus(secondCoord));
        } else {
          // LABEL and FIRST are known, SECOND is LABEL * 2 - FIRST
          checkState(
              secondCoord == null,
              "inconsistent label %s=%s first %s=%s second %s=%s",
              label,
              labelCoord,
              first,
              firstCoord,
              second,
              secondCoord);
          return entry(second, labelCoord.plus(labelCoord).minus(firstCoord));
        }
      } else {
        return null;
      }
    }

    @Override
    public String toString() {
      return label + " is between " + first + " and " + second;
    }
  }

  record Coord(int x, int y) {
    @Override
    public String toString() {
      return x + "," + y;
    }

    String toSignedString() {
      return signed(x) + "," + signed(y);
    }

    private String signed(int x) {
      return (x > 0 ? "+" : "") + x;
    }

    Coord plus(Coord that) {
      return new Coord(this.x + that.x, this.y + that.y);
    }

    Coord minus(Coord that) {
      return new Coord(this.x - that.x, this.y - that.y);
    }

    Coord midpoint(Coord that) {
      return new Coord((this.x + that.x) / 2, (this.y + that.y) / 2);
    }
  }

  private static final BigDecimal MINUS_ONE = BigDecimal.valueOf(-1);

  static Map<String, Coord> solve(List<Instruction> instructions) {
    SetMultimap<String, Instruction> mentions = HashMultimap.create();
    for (Instruction instruction : instructions) {
      for (String variable : instruction.variables()) {
        mentions.put(variable, instruction);
      }
    }

    Variables vars = new Variables();
    Set<String> knowns =
        instructions.stream()
            .filter(i -> i instanceof IsAt)
            .flatMap(i -> i.variables().stream())
            .collect(toImmutableSet());
    while (!knowns.isEmpty()) {
      Set<String> newKnowns = new HashSet<>();
      for (String known : knowns) {
        for (Instruction instruction : mentions.get(known)) {
          var deduction = instruction.deduce(vars);
          if (deduction != null) {
            newKnowns.add(deduction.getKey());
            vars.setLocation(deduction.getKey(), deduction.getValue());
          }
        }
      }
      knowns = newKnowns;
    }

    // Now the only remaining unknowns should be in equations with two or three unknowns.
    // If there is only one unknown in an equation, we should already have solved it.

    List<String> unknowns =
        instructions.stream()
            .flatMap(eq -> eq.variables().stream())
            .filter(v -> vars.location(v) == null)
            .sorted()
            .distinct()
            .toList();
    Set<String> unknownSet = Set.copyOf(unknowns);
    int nUnknowns = unknowns.size();
    Map<String, Integer> unknownIndices =
        IntStream.range(0, unknowns.size())
            .mapToObj(i -> entry(unknowns.get(i), i))
            .collect(toImmutableMap(Map.Entry::getKey, Map.Entry::getValue));
    List<Instruction> equations =
        instructions.stream()
            .filter(i -> !Collections.disjoint(unknownSet, i.variables()))
            .toList();
    BigDecimal[][] xMatrix = new BigDecimal[equations.size()][nUnknowns + 1];
    BigDecimal[][] yMatrix = new BigDecimal[equations.size()][nUnknowns + 1];
    for (int i = 0; i < equations.size(); i++) {
      Arrays.fill(xMatrix[i], BigDecimal.ZERO);
      Arrays.fill(yMatrix[i], BigDecimal.ZERO);
      Instruction in = equations.get(i);
      switch (in) {
        case IsAt _ -> throw new AssertionError(); // we should only have unknown variables
        case IsFrom from -> {
          // A is +2,+3 from B  =>  B.x + 2   = A.x  =>  A.x - B.x = 2
          int aIndex = unknownIndices.get(from.label);
          int bIndex = unknownIndices.get(from.from);
          xMatrix[i][aIndex] = BigDecimal.ONE;
          yMatrix[i][aIndex] = BigDecimal.ONE;
          xMatrix[i][bIndex] = MINUS_ONE;
          yMatrix[i][bIndex] = MINUS_ONE;
          xMatrix[i][nUnknowns] = BigDecimal.valueOf(from.offset.x);
          yMatrix[i][nUnknowns] = BigDecimal.valueOf(from.offset.y);
        }
        case IsBetween between -> {
          // A is between B and C  =>  A = (B + C) / 2  =>  2A = B + C
          // If none are known:        2A - B - C = 0
          // If only A is known:       B + C      = 2A
          // If only B is known:       2A - C     = B
          // If only C is known:       2A - B     = C
          Coord a = vars.location(between.label);
          Integer aIndex = unknownIndices.get(between.label);
          Coord b = vars.location(between.first);
          Integer bIndex = unknownIndices.get(between.first);
          Coord c = vars.location(between.second);
          Integer cIndex = unknownIndices.get(between.second);
          if (a == null) {
            if (b == null) {
              if (c == null) {
                // If none are known, 2A - B - C = 0
                xMatrix[i][aIndex] = BigDecimal.TWO;
                yMatrix[i][aIndex] = BigDecimal.TWO;
                xMatrix[i][bIndex] = MINUS_ONE;
                yMatrix[i][bIndex] = MINUS_ONE;
                xMatrix[i][cIndex] = MINUS_ONE;
                yMatrix[i][cIndex] = MINUS_ONE;
                // RHS remains 0
              } else {
                // If only C is known, 2A - B = C
                xMatrix[i][aIndex] = BigDecimal.TWO;
                yMatrix[i][aIndex] = BigDecimal.TWO;
                xMatrix[i][bIndex] = MINUS_ONE;
                yMatrix[i][bIndex] = MINUS_ONE;
                xMatrix[i][nUnknowns] = BigDecimal.valueOf(c.x);
                yMatrix[i][nUnknowns] = BigDecimal.valueOf(c.y);
              }
            } else {
              // If only B is known, 2A - C = B
              xMatrix[i][aIndex] = BigDecimal.TWO;
              yMatrix[i][aIndex] = BigDecimal.TWO;
              xMatrix[i][cIndex] = MINUS_ONE;
              yMatrix[i][cIndex] = MINUS_ONE;
              xMatrix[i][nUnknowns] = BigDecimal.valueOf(b.x);
              yMatrix[i][nUnknowns] = BigDecimal.valueOf(b.y);
            }
          } else {
            // If only A is known, B + C = 2A
            xMatrix[i][bIndex] = BigDecimal.ONE;
            yMatrix[i][bIndex] = BigDecimal.ONE;
            xMatrix[i][cIndex] = BigDecimal.ONE;
            yMatrix[i][cIndex] = BigDecimal.ONE;
            xMatrix[i][nUnknowns] = BigDecimal.valueOf(2 * a.x);
            yMatrix[i][nUnknowns] = BigDecimal.valueOf(2 * a.y);
          }
        }
      }
    }
    var xResults = gauss(xMatrix);
    var yResults = gauss(yMatrix);
    checkState(xResults.keySet().equals(yResults.keySet()));
    Map<String, Coord> result = new TreeMap<>(vars.locations);
    for (int i : xResults.keySet()) {
      result.put(unknowns.get(i), new Coord(round(xResults.get(i)), round(yResults.get(i))));
    }
    return result;
  }

  private static int round(BigDecimal x) {
    return (int) Math.round(x.doubleValue());
  }

  // Returns a map from column number to solved value
  static Map<Integer, BigDecimal> gauss(BigDecimal[][] matrix) {
    // See https://en.wikipedia.org/wiki/Gaussian_elimination
    MathContext mc = MathContext.DECIMAL128;
    int nRows = matrix.length;
    int nCols = nRows == 0 ? 0 : matrix[0].length;
    int pivotRow = 0;
    int pivotCol = 0;

    while (pivotRow < nRows && pivotCol < nCols) {
      BigDecimal max = BigDecimal.ZERO;
      int idxMax = -1;
      for (int i = pivotRow; i < nRows; i++) {
        BigDecimal cand = matrix[i][pivotCol].abs();
        if (cand.compareTo(max) > 0) {
          max = cand;
          idxMax = i;
        }
      }
      if (idxMax == -1) {
        pivotCol++;
      } else {
        if (idxMax != pivotRow) {
          BigDecimal[] tmp = matrix[pivotRow];
          matrix[pivotRow] = matrix[idxMax];
          matrix[idxMax] = tmp;
        }
        BigDecimal pivot = matrix[pivotRow][pivotCol];
        for (int i = pivotRow + 1; i < nRows; i++) {
          if (matrix[i][pivotCol].signum() == 0) {
            continue;
          }
          BigDecimal factor = matrix[i][pivotCol].divide(pivot, mc);
          matrix[i][pivotCol] = BigDecimal.ZERO;
          for (int j = pivotCol + 1; j < nCols; j++) {
            matrix[i][j] = matrix[i][j].subtract(factor.multiply(matrix[pivotRow][j], mc), mc);
          }
        }
        pivotRow++;
        pivotCol++;
      }
    }
    boolean consistent = backSubstitute(matrix);
    checkState(consistent);
    Map<Integer, BigDecimal> result = new TreeMap<>();
    for (BigDecimal[] row : matrix) {
      int rhs = row.length - 1;
      List<Integer> nonzero =
          IntStream.range(0, row.length - 1)
              .filter(i -> row[i].signum() != 0)
              .mapToObj(i -> i)
              .toList();
      if (nonzero.size() == 1) {
        int i = nonzero.getFirst();
        row[rhs] = row[rhs].divide(row[i]);
        BigDecimal value = row[rhs];
        row[i] = BigDecimal.ONE;
        result.put(i, value);
      }
    }
    return result;
  }

  // Returns false in case of inconsistency
  private static boolean backSubstitute(BigDecimal[][] matrix) {
    int nRows = matrix.length;
    int nCols = nRows == 0 ? 0 : matrix[0].length;
    if (nRows == 0 || nCols == 0) {
      return true;
    }
    MathContext mc = MathContext.DECIMAL128;
    int rhsCol = nCols - 1;

    for (int r = nRows - 1; r >= 0; r--) {
      // Find the leading non-zero entry (its column may be > r if there are free variables).
      int pivotCol = -1;
      for (int c = r; c < nCols; c++) {
        if (matrix[r][c].signum() != 0) {
          pivotCol = c;
          break;
        }
      }
      if (pivotCol == -1) {
        continue; // all-zero row
      }
      if (pivotCol == rhsCol) {
        return false; // 0 = non-zero: inconsistent system
      }

      // Scale pivot row so the pivot becomes 1.
      BigDecimal pivot = matrix[r][pivotCol];
      matrix[r][pivotCol] = BigDecimal.ONE;
      if (pivot.compareTo(BigDecimal.ONE) != 0) {
        for (int j = pivotCol + 1; j < nCols; j++) {
          matrix[r][j] = matrix[r][j].divide(pivot, mc);
        }
      }

      // Eliminate this pivot column from every row above.
      for (int i = 0; i < r; i++) {
        BigDecimal factor = matrix[i][pivotCol];
        if (factor.signum() == 0) {
          continue;
        }
        matrix[i][pivotCol] = BigDecimal.ZERO;
        for (int j = pivotCol + 1; j < nCols; j++) {
          if (matrix[r][j].signum() != 0) {
            matrix[i][j] = matrix[i][j].subtract(factor.multiply(matrix[r][j], mc), mc);
          }
        }
      }
    }
    return true;
  }
}
