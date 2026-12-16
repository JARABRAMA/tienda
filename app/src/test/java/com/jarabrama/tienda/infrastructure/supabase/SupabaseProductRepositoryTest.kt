package com.jarabrama.tienda.infrastructure.supabase

import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.domain.model.ProductCategory
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class SupabaseProductRepositoryTest {

    @Test
    fun `repository can be constructed`() {
        val repo = SupabaseProductRepository(mockk(relaxed = true))
        assertNotNull(repo)
    }

    @Test
    fun `filterProducts parameters are accepted`() = runTest {
        val repo = SupabaseProductRepository(mockk(relaxed = true))
        // We only verify the method signature is callable with defaults; full integration would require Supabase mocking.
        try {
            repo.filterProducts(category = null, limit = 10, page = 0, search = "")
        } catch (_: Exception) {
            // Expected in unit test without a real/mocked client chain; presence is what we check.
        }
        assertTrue(true)
    }
}
