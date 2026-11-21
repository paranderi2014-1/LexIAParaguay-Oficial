package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.export.DocumentExporter
import com.example.data.model.AppRole
import com.example.data.model.LegalField
import com.example.data.model.ParaguayanLegalCatalog
import com.example.data.repository.ParaguayanLawData
import com.example.data.repository.PublicCitizenData
import com.example.data.security.SecurityManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("LexIA Paraguay", appName)
  }

  @Test
  fun `paraguayan law catalog searches articles and generates checksums`() {
    assertTrue(ParaguayanLawData.paraguayanLaws.size >= 15)
    val labor = ParaguayanLawData.paraguayanLaws.filter { it.field == LegalField.LABORAL }
    assertTrue(labor.isNotEmpty())
    val hash = SecurityManager.generateSha256Checksum("EXP-001|Despacho")
    assertEquals(64, hash.length)
    assertTrue(SecurityManager.verifyPin("1234"))
    assertFalse(SecurityManager.verifyPin("0000"))
  }

  @Test
  fun `document exporter formats csv and printable report`() {
    val cases = ParaguayanLawData.sampleInitialCases("test-user")
    val deadlines = ParaguayanLawData.sampleInitialDeadlines("test-user")
    val csv = DocumentExporter.generateExcelCsv(cases, deadlines)
    assertTrue(csv.contains("EXPEDIENTES JUDICIALES"))
    assertTrue(csv.contains("PLAZOS PROCESALES"))
    val report = DocumentExporter.generatePrintableReportText(cases, deadlines)
    assertTrue(report.contains("LEXIA PARAGUAY"))
    assertTrue(report.contains("EXPEDIENTES MONITOREADOS"))
  }

  @Test
  fun `public citizen data covers required legal topics, guides, and glossary`() {
    val expectedTopics = listOf("Alquileres", "Despidos", "Divorcios", "Deudas", "Accidentes")
    expectedTopics.forEach { topic ->
      assertTrue(
        "Topic $topic must exist in citizenSearchTopics",
        PublicCitizenData.citizenSearchTopics.contains(topic)
      )
      assertTrue(
        "Topic $topic must have a citizen guide",
        PublicCitizenData.citizenGuides.any { it.topicTag.equals(topic, ignoreCase = true) }
      )
    }
    assertTrue(PublicCitizenData.citizenFaqs.size >= 4)
    assertTrue(PublicCitizenData.legalGlossary.size >= 6)
    assertTrue(PublicCitizenData.commonProcedures.size >= 3)
    assertTrue(PublicCitizenData.citizenGuides.all { it.sampleDocumentBody.isNotBlank() })
  }

  @Test
  fun `app role parsing and bacn direct links catalog are valid`() {
    assertEquals(AppRole.ADMIN, AppRole.fromRaw("ADMIN"))
    assertEquals(AppRole.ADMIN, AppRole.fromRaw("Administrador"))
    assertEquals(AppRole.CIUDADANO, AppRole.fromRaw("ciudadano"))
    assertEquals(AppRole.ABOGADO, AppRole.fromRaw("unknown_role"))

    assertTrue(ParaguayanLegalCatalog.bacnDirectLinks.size >= 6)
    assertTrue(
      ParaguayanLegalCatalog.bacnDirectLinks.all { link ->
        link.url.startsWith("https://www.bacn.gov.py/") &&
          link.title.isNotBlank() &&
          link.lawCodeOrArticle.isNotBlank()
      }
    )
  }
}

