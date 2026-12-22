package com.jarabrama.tienda.infrastructure.supabase

import io.mockk.mockk
import org.junit.Assert.assertNotNull
import org.junit.Test

class SupabaseProductBatchRepositoryTest {

    @Test
    fun `repository can be constructed`() {
        val repo = SupabaseProductBatchRepository(mockk(relaxed = true))
        assertNotNull(repo)
    }
}
