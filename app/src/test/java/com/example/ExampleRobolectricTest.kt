package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ml.FaceRecognitionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun testAppNameResource() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("SentinelAI", appName)
  }

  @Test
  fun testEuclideanDistanceCalculation() {
    val engine = FaceRecognitionEngine()
    val v1 = List(128) { 0.0f }
    val v2 = List(128) { 0.0f }
    assertEquals(0.0f, engine.calculateEuclideanDistance(v1, v2), 0.0001f)

    val v3 = MutableList(128) { 0.0f }
    val v4 = MutableList(128) { 0.0f }
    v3[0] = 0.5f
    v4[0] = 0.1f
    assertEquals(0.4f, engine.calculateEuclideanDistance(v3, v4), 0.0001f)
  }

  @Test
  fun testNormalizedCentroidVector() {
    val engine = FaceRecognitionEngine()
    val vectors = listOf(
      engine.generateDeterministicEmbedding("Seed1"),
      engine.generateDeterministicEmbedding("Seed2"),
      engine.generateDeterministicEmbedding("Seed3")
    )
    val centroid = engine.computeCentroidEmbedding(vectors)
    assertEquals(128, centroid.size)

    // Verify norm is ~1.0
    var sumSq = 0.0f
    for (v in centroid) {
      sumSq += v * v
    }
    assertEquals(1.0f, Math.sqrt(sumSq.toDouble()).toFloat(), 0.01f)
  }

  @Test
  fun testCosineSimilarityIdentity() {
    val engine = FaceRecognitionEngine()
    val v = engine.generateDeterministicEmbedding("User42")
    val sim = engine.calculateCosineSimilarity(v, v)
    assertEquals(1.0f, sim, 0.01f)
  }

  @Test
  fun testLivenessThresholdConfig() {
    val engine = FaceRecognitionEngine()
    assertEquals(0.21f, engine.earLivenessThreshold, 0.001f)
    assertEquals(0.50f, engine.matchThreshold, 0.001f)
  }
}
