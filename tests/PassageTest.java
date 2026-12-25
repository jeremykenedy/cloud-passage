package com.jeremykenedy.cloudpassage;

import java.util.Arrays;
import java.util.Random;

public final class PassageTest {
  private static void check(boolean condition) {
    if (!condition) throw new AssertionError();
  }

  public static void main(String[] args) {
    String[] values = new String[PassageOptions.SCHEMA.length];
    for (int row = 0; row < values.length; row++) values[row] = PassageOptions.SCHEMA[row][2];
    PassageOptions defaults = new PassageOptions(values, new Random(1), false);
    check(
        defaults.palette == 0
            && defaults.density == 1
            && defaults.speed == 1
            && defaults.brightness == 1);
    check(!PassageOptions.supported(null, "random"));
    check(!PassageOptions.supported("palette", null));
    check(!PassageOptions.supported("palette", "invalid"));
    check(!PassageOptions.supported("randomize_all", "random"));
    check(PassageOptions.supported("randomize_all", "true"));
    check(PassageOptions.supported("randomize_all", "false"));
    for (int row = 0; row < values.length; row++) {
      String[] spec = PassageOptions.SCHEMA[row];
      check(PassageOptions.row(spec[0]) == row);
      for (int option = 3; option < spec.length; option++) {
        values[row] = spec[option];
        check(PassageOptions.supported(spec[0], values[row]));
        PassageOptions resolved = new PassageOptions(values, new Random(1), false);
        check(resolved.speed > 0 && resolved.brightness > 0);
      }
      values[row] = null;
      PassageOptions fallback = new PassageOptions(values, new Random(1), false);
      check(fallback.speed > 0);
      values[row] = spec[2];
      check(PassageOptions.supported(spec[0], "random"));
    }
    Arrays.fill(values, "random");

    boolean slow = false, fast = false;
    for (int seed = 0; seed < 100; seed++) {
      PassageOptions opts = new PassageOptions(values, new Random(seed * 73), seed % 2 == 0);
      check(opts.palette >= 0 && opts.palette <= 2 && opts.density >= 0 && opts.density <= 2);
      slow |= opts.speed < 1;
      fast |= opts.speed > 1;
    }
    check(slow && fast);
    values[0] = "invalid";
    check(new PassageOptions(values, new Random(5), false).palette == 0);
  }
}
