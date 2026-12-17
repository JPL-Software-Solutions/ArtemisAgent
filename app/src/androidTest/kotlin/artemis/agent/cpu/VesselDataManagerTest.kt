package artemis.agent.cpu

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import com.walkertribe.ian.vesseldata.VesselData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class VesselDataManagerTest {
    @Test
    fun defaultVesselDataTest() {
        assertTrue(vesselDataManager.vesselData is VesselData.Loaded)
    }

    @Test
    fun countTest() {
        assert(vesselDataManager.externalCount > 0)
        assertEquals(vesselDataManager.count, vesselDataManager.externalCount + 1)
    }

    @Test
    fun reconcileTest() {
        assertEquals(0, vesselDataManager.reconcileIndex(-1))
        repeat(vesselDataManager.count) { index ->
            assertEquals(index, vesselDataManager.reconcileIndex(index))
        }
        assertEquals(0, vesselDataManager.reconcileIndex(vesselDataManager.count))
    }

    private companion object {
        val context by lazy {
            checkNotNull(InstrumentationRegistry.getInstrumentation().targetContext) {
                "Failed to get context"
            }
        }

        val vesselDataManager by lazy { VesselDataManager(context) }
    }
}
