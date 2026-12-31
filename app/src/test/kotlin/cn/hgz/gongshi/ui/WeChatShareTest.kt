package cn.hgz.gongshi.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import cn.hgz.gongshi.engine.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WeChatShareTest {
    @Test fun sendsOnlySelectedYearWithReadOnlyAccess() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val state = defaultState(2026)
        state.activeJob()!!.days["2026-12-31"] = DayRecord(8.5)
        state.activeJob()!!.days["2027-01-01"] = DayRecord(6.0)
        val uri = shareReport(context, state, "工时记录_2026.xlsx")
        val intent = weChatIntent(uri)
        assertEquals("content", uri.scheme)
        assertEquals(Intent.ACTION_SEND, intent.action)
        assertEquals("com.tencent.mm", intent.`package`)
        assertEquals(uri, intent.clipData!!.getItemAt(0).uri)
        assertEquals(uri, intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))
        assertEquals(Intent.FLAG_GRANT_READ_URI_PERMISSION, intent.flags)
        val bytes = context.contentResolver.openInputStream(uri)!!.use { it.readBytes() }
        val data = XlsxReader.extract(XlsxReader.parseWorkbook(bytes))
        assertEquals(setOf("2026-12-31"), data.days.keys)
    }
}
