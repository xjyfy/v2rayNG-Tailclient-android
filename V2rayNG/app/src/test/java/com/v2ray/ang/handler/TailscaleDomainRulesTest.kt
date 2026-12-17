package com.v2ray.ang.handler

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TailscaleDomainRulesTest {

    @Test
    fun `stored list keeps netmap entries and ignores invalid json`() {
        assertEquals(
            listOf("domain:lsp.com", "full:nas.lsp.com"),
            TailscaleDomainRules.parseStored("""["domain:lsp.com","full:nas.lsp.com"]""")
        )
        assertEquals(emptyList<String>(), TailscaleDomainRules.parseStored(""))
        assertEquals(emptyList<String>(), TailscaleDomainRules.parseStored("{not json"))
        assertEquals(emptyList<String>(), TailscaleDomainRules.parseStored("""{"a":1}"""))
    }

    @Test
    fun `bare host becomes an exact match and wildcard becomes a suffix match`() {
        assertEquals(
            listOf("full:ai.linspirer.com"),
            TailscaleDomainRules.parseExtra("ai.linspirer.com")
        )
        assertEquals(
            listOf("domain:linspirer.com"),
            TailscaleDomainRules.parseExtra("*.linspirer.com")
        )
        assertEquals(
            listOf("domain:linspirer.com"),
            TailscaleDomainRules.parseExtra(".linspirer.com")
        )
    }

    @Test
    fun `explicit prefixes are preserved and separators are accepted`() {
        assertEquals(
            listOf("domain:lsp.com", "full:nas.lsp.com"),
            TailscaleDomainRules.parseExtra("domain:LSP.com, full:Nas.LSP.com")
        )
        assertEquals(
            listOf("full:a.example.com", "full:b.example.com"),
            TailscaleDomainRules.parseExtra(" a.example.com ; b.example.com ")
        )
    }

    @Test
    fun `blank and prefix-only input produce no rules`() {
        assertEquals(emptyList<String>(), TailscaleDomainRules.parseExtra(""))
        assertEquals(emptyList<String>(), TailscaleDomainRules.parseExtra("   "))
        assertEquals(emptyList<String>(), TailscaleDomainRules.parseExtra("domain:"))
        assertEquals(emptyList<String>(), TailscaleDomainRules.parseExtra("full: . "))
    }

    @Test
    fun `combined rules add the fallback suffix only while magicdns is on`() {
        val stored = """["domain:lsp.com","full:nas.lsp.com"]"""

        val enabled = TailscaleDomainRules.combined(true, stored, "ai.linspirer.com")
        assertEquals(
            listOf(
                "domain:lsp.com",
                "full:nas.lsp.com",
                TailscaleDomainRules.FALLBACK_RULE,
                "full:ai.linspirer.com"
            ),
            enabled
        )

        val disabled = TailscaleDomainRules.combined(false, stored, "ai.linspirer.com")
        assertEquals(listOf("full:ai.linspirer.com"), disabled)

        assertTrue(TailscaleDomainRules.combined(false, stored, "").isEmpty())
    }
}
