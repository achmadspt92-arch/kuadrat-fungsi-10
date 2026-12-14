package com.example

import com.example.model.QuadraticParams
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun quadraticParams_computesVertexDiscriminantAndRoots() {
    val p = QuadraticParams(a = 1f, b = -4f, c = 3f)
    assertEquals(4f, p.discriminant, 0.01f)
    assertEquals(2f, p.axisOfSymmetry, 0.01f)
    assertEquals(-1f, p.vertexY, 0.01f)
    assertEquals(2, p.roots.size)
    assertEquals(1f, p.roots[0], 0.01f)
    assertEquals(3f, p.roots[1], 0.01f)
    assertTrue(p.formattedFormula().contains("x²"))
  }

  @Test
  fun quadraticParams_definitPositiveHasNoRealRoots() {
    val p = QuadraticParams(a = 1f, b = 2f, c = 5f)
    assertTrue(p.discriminant < 0f)
    assertTrue(p.roots.isEmpty())
  }
}
