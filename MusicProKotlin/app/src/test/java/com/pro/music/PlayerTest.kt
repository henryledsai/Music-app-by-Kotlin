package com.pro.music

import android.widget.*
import android.view.*
import com.pro.music.activity.LocalPlayerActivity
import com.pro.music.activity.SplashActivity
import com.pro.music.model.User
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class PlayerTest {
    @Test fun accountRecordContainsNoCredential() {
        assertEquals("{\"email\":\"test@example.invalid\"}",User("test@example.invalid").toJSon())
    }
    @Test fun startsOfflineWithoutFirebase() {
        val activity = Robolectric.buildActivity(SplashActivity::class.java).setup().get()
        shadowOf(android.os.Looper.getMainLooper()).idleFor(Duration.ofSeconds(3))
        assertEquals(LocalPlayerActivity::class.java.name, shadowOf(activity).nextStartedActivity.component?.className)
    }
    @Test fun libraryAndNavigation() {
        val controller = Robolectric.buildActivity(LocalPlayerActivity::class.java).setup()
        val activity = controller.get()
        val layout = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as LinearLayout
        assertEquals(3,(layout.getChildAt(5) as ListView).count)
        val row = layout.getChildAt(3) as LinearLayout
        row.getChildAt(0).performClick()
        assertTrue((layout.getChildAt(1) as TextView).text.contains("Last train"))
        row.getChildAt(2).performClick()
        assertTrue((layout.getChildAt(1) as TextView).text.contains("First light"))
        controller.pause().stop().destroy()
    }
}
