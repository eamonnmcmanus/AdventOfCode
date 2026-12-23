package advent2026;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkState;
import static com.google.common.collect.Iterables.getOnlyElement;
import static java.util.Objects.requireNonNull;

import com.google.common.base.Splitter;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableMap;
import com.google.common.graph.Graph;
import com.google.common.graph.GraphBuilder;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.function.Function;
import java.util.stream.IntStream;

/**
 * @author Éamonn McManus
 */
public class Puzzle6 {

  private static final String SAMPLE =
      """
      7-8
      6-9,8
      1-4,6
      5-7,6,2
      9-2,4
      3-1
      8-3
      """;

  private static final Map<String, Callable<Reader>> INPUT_PRODUCERS =
      ImmutableMap.of(
          "sample",
          () -> new StringReader(SAMPLE),
          "problem",
          () -> new InputStreamReader(Puzzle6.class.getResourceAsStream("puzzle6.txt")));

  private static final Splitter ON_DASH = Splitter.on('-');
  private static final Splitter ON_COMMA = Splitter.on(',');

  public static void main(String[] args) throws Exception {
    for (var entry : INPUT_PRODUCERS.entrySet()) {
      String name = entry.getKey();
      try (Reader r = entry.getValue().call()) {
        List<String> lines = r.readAllLines();
        var builder = GraphBuilder.undirected().<Integer>immutable();
        for (String line : lines) {
          var sides = ON_DASH.splitToList(line);
          checkArgument(sides.size() == 2, "Bad line %s", line);
          int lhs = Integer.parseInt(sides.get(0));
          List<String> rhsNumbers = ON_COMMA.splitToList(sides.get(1));
          for (String rhsNumber : rhsNumbers) {
            builder.putEdge(lhs, Integer.valueOf(rhsNumber));
          }
        }
        Graph<Integer> graph = builder.build();
        int square = graph.nodes().size();
        int side = (int) Math.sqrt(square);
        checkState(side * side == square, "Not a square: %s", square);
        List<Integer> corners =
            graph.nodes().stream().filter(node -> graph.degree(node) == 2).toList();
        BiMap<Integer, Coord> nodeToCoord = HashBiMap.create();

        // Choose a corner arbitrarily to be (0,0). Then repeatedly choose a neighbour to be (x,0),
        // where each neighbour must be new and be on the edge (have fewer than 4 neighbours).
        Integer origin = corners.getFirst();
        nodeToCoord.put(origin, new Coord(0, 0));
        Integer prev = origin;
        int x = 1;
        do {
          Integer next =
              graph.adjacentNodes(prev).stream()
                  .filter(node -> graph.degree(node) < 4 && !nodeToCoord.containsKey(node))
                  .findFirst()
                  .orElseThrow();
          nodeToCoord.put(next, new Coord(x++, 0));
          prev = next;
        } while (graph.adjacentNodes(prev).size() > 2);

        // Now build upwards a row at a time.
        Set<Integer> prevRow = new HashSet<>(nodeToCoord.keySet());
        do {
          Set<Integer> nextRow = new HashSet<>();
          // Each node in the previous row must have exactly one neighbour that is not already in
          // nodeToCoord, and that neighbour is the one that goes above it.
          for (Integer node : prevRow) {
            List<Integer> nextList =
                graph.adjacentNodes(node).stream()
                    .filter(n -> !nodeToCoord.containsKey(n))
                    .toList();
            Integer next = getOnlyElement(nextList);
            Coord prevCoord = nodeToCoord.get(node);
            Coord nextCoord = new Coord(prevCoord.x(), prevCoord.y() + 1);
            nodeToCoord.put(next, nextCoord);
            nextRow.add(next);
          }
          prevRow = nextRow;
        } while (nodeToCoord.size() < graph.nodes().size());
        int mid = side / 2;
        System.out.printf(
            "%s graph midpoint %s\n", name, nodeToCoord.inverse().get(new Coord(mid, mid)));
        if (!name.equals("problem")) {
          continue;
        }

        // Pick out our reference points, the ones labeled 1,2,3. Then translate the midpoint of the
        // graph to (0,0) and apply various transforms to it until we find one that matches the
        // given target coordinates.
        List<Coord> references = IntStream.range(1, 4).mapToObj(nodeToCoord::get).toList();
        Translate midToOrigin = new Translate(-mid, -mid);

        // Build the list of all transforms: we can rotate anticlockwise from 0 to 3 times
        // inclusive, and then we can either reflect about the Y axis or not.
        List<List<Transform>> allTransforms = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
          List<Transform> transforms = new ArrayList<>();
          transforms.add(midToOrigin);
          for (int j = 0; j < i; j++) {
            transforms.add(RotateLeft.INSTANCE);
          }
          allTransforms.add(transforms);
        }
        for (List<Transform> transform : List.copyOf(allTransforms)) {
          List<Transform> copy = new ArrayList<>(transform);
          copy.add(Reflect.INSTANCE);
          allTransforms.add(copy);
        }

        // Now try each of those transforms on our reference points until we find one that matches.
        // We translate point 1 to its target location (47, 30), and we apply the same translation
        // to each of the other two points. If they also match then we have found the right
        // transform.
        List<Transform> orientation = null;
        List<Coord> target = List.of(new Coord(47, 30), new Coord(29, 59), new Coord(56, 35));
        for (List<Transform> transform : allTransforms) {
          List<Coord> transformed =
              references.stream().map(coord -> coord.applyAll(transform)).toList();
          Coord point1T = transformed.get(0);
          Translate translate = new Translate(47 - point1T.x(), 30 - point1T.y());
          if (transformed.stream().map(translate::apply).toList().equals(target)) {
            orientation = new ArrayList<>(transform);
            orientation.add(translate);
            break;
          }
        }
        Coord p2026 = requireNonNull(nodeToCoord.get(2026));
        System.out.printf("final position of 2026 is %s\n", p2026.applyAll(orientation));
      }
    }
  }

  private record Coord(int x, int y) {
    @Override
    public String toString() {
      return x + "," + y;
    }

    Coord applyAll(List<Transform> transforms) {
      Coord c = this;
      for (Transform transform : transforms) {
        c = transform.apply(c);
      }
      return c;
    }
  }

  @FunctionalInterface
  private interface Transform extends Function<Coord, Coord> {}

  // Anticlockwise rotation about the origin.
  private enum RotateLeft implements Transform {
    INSTANCE;

    @Override
    public Coord apply(Coord t) {
      return new Coord(-t.y(), t.x());
    }

    @Override
    public String toString() {
      return "RotateLeft";
    }
  }

  // Reflect about the Y-axis.
  private enum Reflect implements Transform {
    INSTANCE;

    @Override
    public Coord apply(Coord t) {
      return new Coord(-t.x(), t.y());
    }

    @Override
    public String toString() {
      return "Reflect";
    }
  }

  private record Translate(int dx, int dy) implements Transform {
    @Override
    public Coord apply(Coord t) {
      return new Coord(t.x() + dx, t.y() + dy);
    }

    @Override
    public String toString() {
      return "Translate(" + dx + "," + dy + ")";
    }
  }
}
