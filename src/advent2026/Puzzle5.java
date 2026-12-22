package advent2026;

import static com.google.common.base.Preconditions.checkArgument;

import com.google.common.base.Preconditions;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableMap;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

/**
 * @author Éamonn McManus
 */
public class Puzzle5 {

  private static final String SAMPLE
      = """
      [9] [*9] [/2] [1->9] [oct] [bksp]
      """;

  private static final Map<String, Callable<Reader>> INPUT_PRODUCERS
      = ImmutableMap.of("sample", () -> new StringReader(SAMPLE),
          "problem", () -> new InputStreamReader(Puzzle5.class.getResourceAsStream("puzzle5.txt")));

  public static void main(String[] args) throws Exception {
    for (var entry : INPUT_PRODUCERS.entrySet()) {
      String name = entry.getKey();
      try (Reader r = entry.getValue().call()) {
        String line = r.readAllAsString().stripTrailing();
        List<Button> buttons = parseButtons(line);
        System.out.printf("For %s, part 1 solution is %d\n", name, part1(buttons));
        System.out.printf("For %s, part 2 solution is %d\n", name, part2(buttons));
      }
    }
  }

  private static long part1(List<Button> buttons) {
    Set<String> values = Set.of("0");
    for (int i = 0; i < 3; i++) {
      Set<String> nextValues = new HashSet<>(values);
      for (String value : values) {
        for (Button button : buttons) {
          nextValues.add(button.apply(value));
        }
      }
      values = nextValues;
    }
    return values.stream().mapToLong(Long::parseLong).sum();
  }

  private static long part2(List<Button> buttons) {
    Set<String> values = Set.of("0");
    Set<String> nextValues;
    while (true) {
      nextValues = new HashSet<>(values);
      for (String value : values) {
        for (Button button : buttons) {
          String nextValue = button.apply(value);
          if (nextValue.length() <= 4) {
            nextValues.add(nextValue);
          }
        }
      }
      if (nextValues.equals(values)) {
        break;
      }
      values = nextValues;
    }
    return values.stream().mapToLong(Long::parseLong).sum();
  }

  private static List<Button> parseButtons(String line) {
    return Splitter.on(' ').splitToStream(line).map(Puzzle5::parseButton).toList();
  }

  private static final Pattern BRACKETED = Pattern.compile("\\[(.*)\\]");
  private static final Pattern DIGIT = Pattern.compile("(\\d+)");
  private static final Pattern MULTIPLY = Pattern.compile("\\*(\\d+)");
  private static final Pattern DIVIDE = Pattern.compile("/(\\d+)");
  private static final Pattern REPLACE = Pattern.compile("(\\d+)->(\\d+)");

  private static Button parseButton(String s) {
    Matcher bracketed = BRACKETED.matcher(s);
    checkArgument(bracketed.matches(), "missing brackets in '%s'", s);
    String text = bracketed.group(1);
    return switch (text) {
      case "oct" ->
        new Oct();
      case "bksp" ->
        new Bksp();
      case String _ when match(DIGIT, text) instanceof Matcher m ->
        new Digit(m.group(1));
      case String _ when match(MULTIPLY, text) instanceof Matcher m ->
        new Multiply(Integer.parseInt(m.group(1)));
      case String _ when match(DIVIDE, text) instanceof Matcher m ->
        new Divide(Integer.parseInt(m.group(1)));
      case String _ when match(REPLACE, text) instanceof Matcher m ->
        new Replace(m.group(1), m.group(2));
      default -> throw new IllegalArgumentException(text);
    };
  }

  private static @Nullable
  Matcher match(Pattern pattern, String s) {
    Matcher matcher = pattern.matcher(s);
    return matcher.matches() ? matcher : null;
  }

  private sealed interface Button extends UnaryOperator<String> {
  }

  private record Digit(String digit) implements Button {

    @Override
    public String apply(String display) {
      return display.equals("0") ? digit : (display + digit);
    }

    @Override
    public String toString() {
      return "[" + digit + "]";
    }
  }

  private record Multiply(int digit) implements Button {

    @Override
    public String apply(String display) {
      return Long.toString(Math.multiplyExact(Long.parseLong(display), digit));
    }

    @Override
    public String toString() {
      return "[*" + digit + "]";
    }
  }

  private record Divide(int digit) implements Button {

    @Override
    public String apply(String display) {
      return Long.toString(Long.parseLong(display) / digit);
    }

    @Override
    public String toString() {
      return "[/" + digit + "]";
    }
  }

  private record Replace(String from, String to) implements Button {

    @Override
    public String apply(String display) {
      return display.replace(from, to);
    }

    @Override
    public String toString() {
      return "[" + from + "->" + to + "]";
    }
  }

  private record Oct() implements Button {

    @Override
    public String apply(String display) {
      return Long.toString(Long.parseLong(display), 8);
    }

    @Override
    public String toString() {
      return "[oct]";
    }
  }

  private record Bksp() implements Button {

    @Override
    public String apply(String display) {
      return display.length() < 2 ? "0" : display.substring(0, display.length() - 1);
    }

    @Override
    public String toString() {
      return "[bksp]";
    }
  }
}
