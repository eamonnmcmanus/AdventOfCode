package advent2026;

import static advent2026.Puzzle10.CellType.EMPTY;
import static advent2026.Puzzle10.CellType.ROBOT;
import static advent2026.Puzzle10.CellType.SHELTER;
import static advent2026.Puzzle10.CellType.WALL;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkState;
import static java.util.Objects.requireNonNull;

import adventlib.CharGrid.Coord;
import com.google.common.collect.ImmutableMap;
import com.google.common.graph.GraphBuilder;
import com.google.common.graph.ImmutableGraph;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

/// @author Éamonn McManus
public class Puzzle10 {

  private static final String SAMPLE =
      """
      ###################
      #@#...#@....#@....#
      #.#.#.#.###.#.#####
      #...#.#.#.#.#.#...#
      #.#####.#.#.#.#.#.#
      #....S#...#S#...#S#
      ###################

      #########################
      #@..#.#@....#@..#.#@....#
      #.###.#.#####.#.#.#####.#
      #.....#.#...#.#.#.#.#...#
      #####.#.#.###.###.#.#.###
      #....S#....S#....S#....S#
      #########################

      #########################
      #@..#...#@....#.#@......#
      #.#.#.#.#.#####.#.#.#####
      #.#...#.#.#.....#.#.....#
      #.#######.#.###.#.#####.#
      #...#...#.#...#.#.#...#.#
      #.#.#.###.###.#.#.###.#.#
      #.#....S#.....#S#...#..S#
      #########################
      """;

  private static final Map<String, Callable<Reader>> INPUT_PRODUCERS =
      ImmutableMap.of(
          "sample",
          () -> new StringReader(SAMPLE),
          "problem",
          () -> new InputStreamReader(Puzzle10.class.getResourceAsStream("puzzle10.txt")));

  public static void main(String[] args) throws Exception {
    for (var entry : INPUT_PRODUCERS.entrySet()) {
      String name = entry.getKey();
      try (Reader r = entry.getValue().call()) {
        List<String> lines = r.readAllLines();
        List<Region> regions = new ArrayList<>();
        int split;
        while ((split = lines.indexOf("")) >= 0) {
          regions.add(Region.parse(lines.subList(0, split)));
          lines = lines.subList(split + 1, lines.size());
        }
        regions.add(Region.parse(lines));
        long product =
            regions.stream()
                .mapToLong(region -> region.shortestPathTotal())
                .reduce(1L, Math::multiplyExact);
        System.out.printf("For %s, product is %d\n", name, product);
      }
    }
  }

  enum CellType {
    WALL,
    ROBOT,
    SHELTER,
    EMPTY
  }

  private static final ImmutableMap<Character, CellType> CHAR_TO_CELL_TYPE =
      ImmutableMap.of('#', WALL, '@', ROBOT, 'S', SHELTER, '.', EMPTY);

  private record Region(ImmutableGraph<Coord> graph, ImmutableMap<Coord, Coord> robotToShelter) {
    static Region parse(List<String> lines) {
      checkArgument(lines.size() > 2);
      int height = lines.size();
      int width = lines.getFirst().length();
      checkArgument(lines.stream().allMatch(line -> line.length() == width));
      checkArgument(
          lines.stream().allMatch(line -> line.charAt(0) == '#' && line.charAt(width - 1) == '#'));
      List<Coord> robots = new ArrayList<>();
      List<Coord> shelters = new ArrayList<>();
      ImmutableGraph.Builder<Coord> builder = GraphBuilder.undirected().immutable();
      for (int i = 0; i < height; i++) {
        String line = lines.get(i);
        for (int j = 0; j < width; j++) {
          char c = line.charAt(j);
          CellType cellType = CHAR_TO_CELL_TYPE.get(c);
          requireNonNull(cellType, String.valueOf(c));
          if (cellType != WALL) {
            Coord coord = new Coord(i, j);
            if (line.charAt(j + 1) != '#') {
              builder.putEdge(coord, new Coord(i, j + 1));
            }
            if (lines.get(i + 1).charAt(j) != '#') {
              builder.putEdge(coord, new Coord(i + 1, j));
            }
            switch (cellType) {
              case ROBOT -> robots.add(coord);
              case SHELTER -> shelters.add(coord);
              default -> {}
            }
          }
        }
      }
      checkArgument(robots.size() == shelters.size());
      ImmutableMap.Builder<Coord, Coord> robotToShelter = ImmutableMap.builder();
      for (int i = 0; i < robots.size(); i++) {
        // This is only valid because all the robots are on the top line and all the shelters on the
        // bottom line.
        robotToShelter.put(robots.get(i), shelters.get(i));
      }
      return new Region(builder.build(), robotToShelter.build());
    }

    int shortestPathTotal() {
      return robotToShelter.entrySet().stream()
          .map(e -> shortestPath(e.getKey(), e.getValue()))
          .mapToInt(i -> i)
          .sum();
    }

    private int shortestPath(Coord start, Coord end) {
      Map<Coord, Integer> distances = new HashMap<>(Map.of(start, 0));
      List<Coord> startingPoints = new ArrayList<>(distances.keySet());
      int distance = 1;
      while (!distances.containsKey(end)) {
        checkState(!startingPoints.isEmpty(), "cannot reach %s from %s", end, start);
        List<Coord> nextStartingPoints = new ArrayList<>();
        for (Coord startingPoint : startingPoints) {
          for (Coord next : graph.adjacentNodes(startingPoint)) {
            if (!distances.containsKey(next)) {
              distances.put(next, distance);
              nextStartingPoints.add(next);
            }
          }
          startingPoints = nextStartingPoints;
        }
        distance++;
      }
      return distances.get(end);
    }
  }
}