package advent2026;

import com.google.common.truth.Expect;
import org.junit.Rule;
import org.junit.Test;

public class Puzzle3Test {
  @Rule public final Expect expect = Expect.create();

  @Test
  public void oneSquare() {
    String[] grids = {
      """
      #...#
      .....
      .....
      .....
      #...#
      """,
      """
      .#..#
      .....
      .....
      .#..#
      .....
      """,
      """
      .....
      .....
      .##..
      .##..
      .....
      """,
      """
      #.###
      .##.#
      ##.##
      .#.#.
      .##.#
      """,
    };
    for (String grid : grids) {
      expect.that(Puzzle3.countSquares(grid)).isEqualTo(1);
    }
  }

  @Test
  public void twoSquares() {
    String[] grids = {
      """
      #..#
      .##.
      .##.
      #..#
      """,
      """
      #...#
      .....
      ..#.#
      .....
      #.#.#
      """,
      """
      #...#..
      .......
      ..#...#
      .......
      #...#..
      .......
      ..#...#
      """,
      """
      .##..
      .##.#
      .....
      #.##.
      ..##.
      """,
    };
    for (String grid : grids) {
      expect.that(Puzzle3.countSquares(grid)).isEqualTo(2);
    }
  }

  @Test
  public void fiveSquares() {
    String[] grids = {
      """
      #.#.#
      .....
      #.#.#
      .....
      #.#.#
      """,
    };
    for (String grid : grids) {
      expect.that(Puzzle3.countSquares(grid)).isEqualTo(5);
    }
  }

  @Test
  public void thirtySquares() {
    String[] grids = {
      """
      #####
      #####
      #####
      #####
      #####
      """,
    };
    for (String grid : grids) {
      expect.that(Puzzle3.countSquares(grid)).isEqualTo(30);
    }
  }

  @Test
  public void oneTiltedSquare() {
    String[] grids = {
      """
      .#...
      ....#
      .....
      #....
      ...#.
      """,
      """
      ..#..
      .....
      #...#
      .....
      ..#..
      """,
      """
      ....#..
      .......
      #......
      .......
      ......#
      .......
      ..#....
      """
    };
    for (String grid : grids) {
      expect.that(Puzzle3.countRotatedSquares(grid)).isEqualTo(1);
    }
  }

  @Test
  public void manyTiltedSquares() {
    String[] grids = {
      """
      #######
      #######
      #######
      #######
      #######
      #######
      #######
      """
    };
    for (String grid : grids) {
      expect.that(Puzzle3.countRotatedSquares(grid)).isEqualTo(196);
    }
  }
}
