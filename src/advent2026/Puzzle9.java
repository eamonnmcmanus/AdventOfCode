package advent2026;

import static com.google.common.base.Preconditions.checkArgument;
import static java.lang.Long.max;
import static java.lang.Long.min;
import static java.lang.Math.addExact;
import static java.lang.Math.subtractExact;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Range;
import com.google.common.collect.RangeSet;
import com.google.common.collect.TreeRangeSet;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.LongPredicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/// @author Éamonn McManus
public class Puzzle11 {

  private static final String SAMPLE =
      """
      acc = acc + 48 if acc < 460
      acc = 1538 - acc
      acc = 2109 - acc if acc > 1055
      acc = acc + 513
      acc = acc + -8 if acc > 1554
      acc = 3937 - acc
      acc = 4773 - acc if acc > 2385
      acc = acc + 1 if acc > 2380
      acc = 4765 - acc if acc < 2382
      acc = acc + -1 if acc < 2384
      acc = 4769 - acc if acc < 2385
      acc = acc + -359
      """;

  private static final Map<String, Callable<Reader>> INPUT_PRODUCERS =
      ImmutableMap.of(
          "sample",
          () -> new StringReader(SAMPLE),
          "problem",
          () -> new InputStreamReader(Puzzle11.class.getResourceAsStream("puzzle11.txt")));

  private static final Pattern ADD = Pattern.compile("acc = acc \\+ (-?\\d+)(.*)");
  private static final Pattern SUBTRACT = Pattern.compile("acc = (-?\\d+) - acc(.*)");
  private static final Pattern IF = Pattern.compile(" if acc ([<>]) (-?\\d+)");

  public static void main(String[] args) throws Exception {
    for (var entry : INPUT_PRODUCERS.entrySet()) {
      String name = entry.getKey();
      try (Reader r = entry.getValue().call()) {
        List<String> lines = r.readAllLines();
        List<Instruction> instructions = lines.stream().map(Puzzle11::parseInstruction).toList();
        long acc = 2026;
        for (var instruction : instructions) {
          acc = instruction.run(acc);
        }
        System.out.printf("For %s, part 1 result is %d\n", name, acc);
        RangeSet<Long> possible = TreeRangeSet.create();
        // Merging adjacent ranges doesn't work if they are all closed, apparently, so I ended up
        // using closedOpen for everything.
        possible.add(Range.closedOpen(2026L, 2027L));
        for (var instruction : instructions.reversed()) {
          Condition condition = instruction.condition();
          RangeSet<Long> newPossible = TreeRangeSet.create();
          for (Range<Long> range : possible.asRanges()) {
            long first = range.lowerEndpoint();
            long last = range.upperEndpoint() - 1;
            long firstPrevious = instruction.invert(first);
            long lastPrevious = instruction.invert(last);
            Range<Long> previousRange =
                Range.closedOpen(
                    min(firstPrevious, lastPrevious), max(firstPrevious, lastPrevious) + 1);
            newPossible.add(condition.allPassing(previousRange));
            newPossible.add(condition.allFailing(range));
          }
          possible = newPossible;
        }
        System.out.printf("For %s, part 2 result is %d\n", name, size(possible));
      }
    }
  }

  private static long size(RangeSet<Long> rangeSet) {
    long size = 0;
    for (Range<Long> range : rangeSet.asRanges()) {
      // This assumes all ranges are closedOpen.
      size += range.upperEndpoint() - range.lowerEndpoint();
    }
    return size;
  }

  // Working backwards from the end, the last four instructions are these:
  //       a2 = 4765 - a1 if a1 < 2382
  //       a3 = a2 + -1 if a2 < 2384
  //       a4 = 4769 - a3 if a3 < 2385
  //       a5 = a4 + -359
  // Where a1 is the value of acc at the start of the first instruction. We want a5 = 2026, so
  // a4 - 359 = 2026  =>  a4 = 2026 + 359 = 2385.
  // Then, to get a4 = 2385, two possibilities:
  // (1) a3 < 2385 in which case a4 = 4769 - a3  =>  2385 = 4769 - a3  =>  a3 = 2384;
  // (2) a3 >= 2385 in which case a4 = a3  =>  a3 = 2385, which does satisfy the condition.
  // Then, to get a3 = 2384, two possibilities:
  // (1) a2 < 2384 in which case a3 = a2 - 1  =>  2384 = a2 - 1  => a2 = 2385
  // (2) a2 >= 2384 in which case a3 = a2  =>  a2 = 2384, which does satisfy the condition.
  // And, to get a3 = 2385, two possibilities:
  // (1) a2 < 2384 in which case a3 = a2 - 1  =>  2385 = a2 - 1  => a2 = 2386
  // (2) a2 >= 2384 in which case a3 = a2  =>  a2 = 2385, which does satisfy the condition.
  // So a2 is one of {2384, 2385, 2386}.
  // This of course leads to a combinatorial explosion if pursued naively. However, by maintaining a
  // set of *ranges* of integers and slicing them appropriately, the problem becomes tractable.

  private static Instruction parseInstruction(String s) {
    Matcher m;
    if ((m = ADD.matcher(s)).matches()) {
      return new Add(Long.parseLong(m.group(1)), parseCondition(m.group(2)));
    } else if ((m = SUBTRACT.matcher(s)).matches()) {
      return new Subtract(Long.parseLong(m.group(1)), parseCondition(m.group(2)));
    } else {
      throw new IllegalArgumentException("Bad instruction: <" + s + ">");
    }
  }

  private static Condition parseCondition(String s) {
    if (s.isEmpty()) {
      return Always.INSTANCE;
    }
    Matcher m = IF.matcher(s);
    checkArgument(m.matches(), "Bad condition: <" + s + ">");
    long rhs = Long.parseLong(m.group(2));
    return switch (m.group(1)) {
      case "<" -> new LessThan(rhs);
      case ">" -> new GreaterThan(rhs);
      case String bad -> throw new AssertionError(bad);
    };
  }

  private sealed interface Condition extends LongPredicate {
    /// Given a range of integers, return the subrange for which the condition is true.
    Range<Long> allPassing(Range<Long> range);

    /// Given a range of integers, return the subrange for which the condition is false.
    Range<Long> allFailing(Range<Long> range);
  }

  private enum Always implements Condition {
    INSTANCE;

    @Override
    public boolean test(long value) {
      return true;
    }

    @Override
    public Range<Long> allPassing(Range<Long> range) {
      return range;
    }

    @Override
    public Range<Long> allFailing(Range<Long> range) {
      return Range.closedOpen(0L, 0L);
    }
  }

  private static final Range<Long> EMPTY = Range.closedOpen(0L, 0L);

  private static Range<Long> rangeOf(long first, long firstNot) {
    if (first >= firstNot) {
      return EMPTY;
    } else {
      return Range.closedOpen(first, firstNot);
    }
  }

  private record LessThan(long rhs) implements Condition {
    @Override
    public boolean test(long value) {
      return value < rhs;
    }

    @Override
    public Range<Long> allPassing(Range<Long> range) {
      // values in range that are < rhs, means we have to set the open endpoint to rhs
      if (range.upperEndpoint() > rhs) {
        return rangeOf(range.lowerEndpoint(), rhs);
      } else {
        return range;
      }
    }

    @Override
    public Range<Long> allFailing(Range<Long> range) {
      // values in range that are >= rhs, means we have to set the closed startpoint to rhs
      if (range.lowerEndpoint() < rhs) {
        return rangeOf(rhs, range.upperEndpoint());
      } else {
        return range;
      }
    }
  }

  private record GreaterThan(long rhs) implements Condition {
    @Override
    public boolean test(long value) {
      return value > rhs;
    }

    @Override
    public Range<Long> allPassing(Range<Long> range) {
      // values in range that are > rhs, means we have to set the closed startpoint to rhs + 1
      if (range.lowerEndpoint() <= rhs) {
        return rangeOf(rhs + 1, range.upperEndpoint());
      } else {
        return range;
      }
    }

    @Override
    public Range<Long> allFailing(Range<Long> range) {
      // values in range that are <= rhs, means we have to set the open endpoint to rhs + 1
      if (range.upperEndpoint() > rhs + 1) {
        return rangeOf(range.lowerEndpoint(), rhs + 1);
      } else {
        return range;
      }
    }
  }

  private sealed interface Instruction {
    long run(long acc);

    /// Given a result, return the acc that would have produced that result (assuming the optional
    // condition is true).
    long invert(long target);

    Condition condition();
  }

  record Add(long addend, Condition condition) implements Instruction {
    @Override
    public long run(long acc) {
      return condition.test(acc) ? addExact(acc, addend) : acc;
    }

    @Override
    public long invert(long target) {
      return subtractExact(target, addend);
    }
  }

  record Subtract(long minuend, Condition condition) implements Instruction {
    @Override
    public long run(long acc) {
      return condition.test(acc) ? subtractExact(minuend, acc) : acc;
    }

    @Override
    public long invert(long target) {
      // target = minuend - previous  =>  previous = minuend - target
      return subtractExact(minuend, target);
    }
  }
}