package com.example.rag;

public final class PgVector {
  private PgVector() {}

  public static String toSqlVector(float[] v) {
    StringBuilder sb = new StringBuilder();
    sb.append('[');
    for (int i = 0; i < v.length; i++) {
      if (i > 0) sb.append(',');
      sb.append(Float.toString(v[i]));
    }
    sb.append(']');
    return sb.toString();
  }
}
