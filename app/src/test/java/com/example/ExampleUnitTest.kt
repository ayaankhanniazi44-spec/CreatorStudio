package com.example

import com.example.data.model.CreatorToolCatalog
import com.example.data.model.ProviderType
import com.example.data.model.SupportedLanguage
import com.example.security.CryptoVault
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun catalogHasAllTwentyCreatorTools() {
        assertEquals(20, CreatorToolCatalog.tools.size)
        assertEquals(20, CreatorToolCatalog.tools.map { it.id }.distinct().size)
    }

    @Test
    fun allProvidersHaveHttpsEndpointsAndCuratedModels() {
        ProviderType.entries.forEach { provider ->
            assertTrue(provider.defaultBaseUrl.startsWith("https://"))
            assertTrue(provider.keyPortalUrl.startsWith("https://"))
            assertTrue(provider.curatedModels.isNotEmpty())
            assertTrue(provider.defaultModel.isNotBlank())
        }
    }

    @Test
    fun maskKeyHidesSecretMiddleCharacters() {
        val masked = CryptoVault.maskKey("gsk_1234567890abcdefXYZ9")
        assertTrue(masked.startsWith("gsk_"))
        assertTrue(masked.endsWith("XYZ9"))
        assertFalse(masked.contains("1234567890"))
        assertEquals("••••••••", CryptoVault.maskKey("short"))
    }

    @Test
    fun supportedLanguagesIncludeRequestedLocales() {
        val names = SupportedLanguage.entries.map { it.displayName }
        assertTrue("English" in names)
        assertTrue("Urdu" in names)
        assertTrue("Roman Urdu" in names)
        assertTrue("Arabic" in names)
        assertTrue("Spanish" in names)
        assertTrue("French" in names)
        assertTrue("Hindi" in names)
    }
}
