package advent2026;

import static advent2026.Puzzle7.solve;
import static com.google.common.truth.Truth.assertThat;
import static java.util.Map.entry;

import advent2026.Puzzle7.Coord;
import advent2026.Puzzle7.Instruction;
import advent2026.Puzzle7.IsAt;
import advent2026.Puzzle7.IsBetween;
import advent2026.Puzzle7.IsFrom;
import advent2026.Puzzle7.Variables;
import java.util.List;
import org.junit.Test;

/**
 * @author emcmanus
 */
public class Puzzle7Test {
  @Test
  public void isAtFind() {
    Variables vars = new Variables();
    var isAt = new IsAt("A", coord(3, 4));
    assertThat(isAt.variables()).containsExactly("A");
    assertThat(isAt.deduce(vars)).isEqualTo(entry("A", coord(3, 4)));
  }

  @Test
  public void isAtKnown() {
    Variables vars = new Variables();
    var isAt = new IsAt("A", coord(3, 4));
    assertThat(isAt.variables()).containsExactly("A");
    assertThat(isAt.deduce(vars)).isEqualTo(entry("A", coord(3, 4)));
  }

  @Test
  public void isFromFind() {
    Variables vars = new Variables();
    vars.setLocation("A", coord(2, 3));
    // "A is +1,+1 from B" and A is 2,3 => B is 1,2
    assertThat(new IsFrom("A", coord(1, 1), "B").deduce(vars)).isEqualTo(entry("B", coord(1, 2)));
    // "B is +1,+1 from A" and A is 2,3 => B is 3,4
    assertThat(new IsFrom("B", coord(1, 1), "A").deduce(vars)).isEqualTo(entry("B", coord(3, 4)));
  }

  @Test
  public void isFromKnown() {
    Variables vars = new Variables();
    vars.setLocation("A", coord(2, 3));
    vars.setLocation("B", coord(3, 4));
    assertThat(new IsFrom("A", coord(1, 1), "B").deduce(vars)).isNull();
  }

  @Test
  public void isBetweenFind() {
    Variables vars = new Variables();
    vars.setLocation("A", coord(2, 3));
    vars.setLocation("B", coord(4, 5));
    // "C is between A and B" => C is 3,4
    assertThat(new IsBetween("C", "A", "B").deduce(vars)).isEqualTo(entry("C", coord(3, 4)));
    assertThat(new IsBetween("C", "B", "A").deduce(vars)).isEqualTo(entry("C", coord(3, 4)));
    // "A is between B and C" => C is 0,1
    assertThat(new IsBetween("A", "B", "C").deduce(vars)).isEqualTo(entry("C", coord(0, 1)));
    assertThat(new IsBetween("A", "C", "B").deduce(vars)).isEqualTo(entry("C", coord(0, 1)));
    // "B is between A and C" => C is 6,7
    assertThat(new IsBetween("B", "A", "C").deduce(vars)).isEqualTo(entry("C", coord(6, 7)));
    assertThat(new IsBetween("B", "C", "A").deduce(vars)).isEqualTo(entry("C", coord(6, 7)));
  }

  @Test
  public void isBetweenKnown() {
    Variables vars = new Variables();
    vars.setLocation("A", coord(2, 3));
    vars.setLocation("B", coord(3, 4));
    vars.setLocation("C", coord(1, 2));
    assertThat(new IsBetween("A", "B", "C").deduce(vars)).isNull();
  }

  // Examples from
  // https://www.reddit.com/r/adventofcode/comments/1yez2i0/2026_day_7_part_2_why_your_solution_for_part_2/

  @Test
  public void solve1() {
    /*
      A is at 0,0
      D is at 2,0
      A is between B and C: 2A = B + C; 2(0,0) = B + C; B + C = 2(0,0)
      D is between B and E: 2D = B + E; 2(2,0) = B + E; B + E = 2(2,0)
      C is between D and E: 2C = D + E; 2C = (2,0) + E; 2C - E = (2,0)
    */
    List<Instruction> instructions =
        List.of(
            new IsAt("A", coord(0, 0)),
            new IsAt("D", coord(2, 0)),
            new IsBetween("A", "B", "C"),
            new IsBetween("D", "B", "E"),
            new IsBetween("C", "D", "E"));
    assertThat(solve(instructions))
        .containsExactly(
            "A", coord(0, 0),
            "B", coord(-6, 0),
            "C", coord(6, 0),
            "D", coord(2, 0),
            "E", coord(10, 0));
  }

  @Test
  public void solve2() {
    /*
      A is at 0,0
      A is between B and F
      C is +1,+1 from B
      D is between C and E
      E is +1,+1 from F
    */
    List<Instruction> instructions =
        List.of(
            new IsAt("A", coord(0, 0)),
            new IsBetween("A", "B", "F"),
            new IsFrom("C", coord(1, 1), "B"),
            new IsBetween("D", "C", "E"),
            new IsFrom("E", coord(1, 1), "F"));
    assertThat(solve(instructions)).containsExactly("A", coord(0, 0), "D", coord(1, 1));
  }

  private static Coord coord(int x, int y) {
    return new Coord(x, y);
  }
}