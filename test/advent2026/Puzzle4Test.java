package advent2026;

import static com.google.common.truth.Truth.assertThat;

import com.google.testing.junit.testparameterinjector.TestParameterInjector;
import com.google.testing.junit.testparameterinjector.TestParameters;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author emcmanus
 */
@RunWith(TestParameterInjector.class)
public class Puzzle4Test {
  @Test
  @TestParameters("{code: \"rgbrgbrgbr\", expected: 3}")
  @TestParameters("{code: \"?rv\", expected: 2}")
  @TestParameters("{code: \"o??v???y\", expected: 5}")
  @TestParameters("{code: \"??bg?v??\", expected: 4}")
  @TestParameters("{code: \"??b?????\", expected: 1}")
  @TestParameters("{code: \"???\", expected: 1}")
  @TestParameters(
      "{code: \"rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r\","
          + " expected: 16}")
  public void testPart1(String code, int expected) {
    assertThat(Puzzle4.minInstructions(code)).isEqualTo(expected);
  }
}