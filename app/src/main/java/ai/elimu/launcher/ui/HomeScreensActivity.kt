package ai.elimu.launcher.ui

import ai.elimu.launcher.BuildConfig
import ai.elimu.launcher.R
import ai.elimu.launcher.databinding.ActivityHomeScreensBinding
import ai.elimu.launcher.util.CursorToApplicationConverter
import ai.elimu.model.v2.gson.application.ApplicationGson
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Point
import android.media.AudioManager
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.viewpager2.widget.ViewPager2
import androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
import com.afollestad.materialdialogs.MaterialDialog
import timber.log.Timber
import java.util.Locale
import androidx.core.net.toUri
import androidx.core.text.layoutDirection

class HomeScreensActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHomeScreensBinding
    private var mSectionPagerAdapter: SectionPagerAdapter? = null

    internal lateinit var soundEffects: SoundEffects
        private set

    internal lateinit var skillNameSpeaker: SkillNameSpeaker
        private set

    private var isRightToLeft = false

    private var isPortrait = false

    override fun onCreate(savedInstanceState: Bundle?) {
        // Draw behind the system bars and the camera cutout, so that no blank bars are left on screen
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        binding = ActivityHomeScreensBinding.inflate(layoutInflater)
        setContentView(binding.root)

        soundEffects = SoundEffects(this)
        skillNameSpeaker = SkillNameSpeaker(this)
        // Let the hardware volume buttons control the volume of the audio effects
        volumeControlStream = AudioManager.STREAM_MUSIC

        hideStatusBar()

        // Check if the elimu.ai Appstore is already installed
        checkIfAppstoreIsInstalled()

        // Create the adapter that will return a fragment for each of the primary sections of the activity.
        mSectionPagerAdapter = SectionPagerAdapter(this)

        // Set up the ViewPager with the sections adapter.
        binding.container.setAdapter(mSectionPagerAdapter)

        isRightToLeft =
            Locale.getDefault().layoutDirection == View.LAYOUT_DIRECTION_RTL

        // Scroll vertically in portrait mode, and horizontally in landscape mode.
        // (The Activity is re-created when the device is rotated, so this is only needed once.)
        isPortrait = resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT
        if (isPortrait) {
            binding.container.orientation = ViewPager2.ORIENTATION_VERTICAL
            showDotIndicatorAlongRightEdge()
        }

        // Increase the size of the background image to apply the parallax effect
        updateBackgroundImageSize()

        // The parallax effect follows the scroll direction
        val scrollLength = if (isPortrait) displayHeight else displayWidth
        val pageTranslation =
            (scrollLength * WIDTH_INCREMENT / (mSectionPagerAdapter!!.itemCount - 1)).toInt()

        binding.container.let {
            it.registerOnPageChangeCallback(object : OnPageChangeCallback() {
                override fun onPageScrolled(
                    position: Int,
                    positionOffset: Float,
                    positionOffsetPixels: Int,
                ) {
                    Timber.i("onPageScrolled")

                    if (positionOffset >= -1 && positionOffset <= 1) {
                        var translation = -((position + positionOffset) * pageTranslation).toInt()

                        if (isPortrait) {
                            // Vertical scrolling is not mirrored in right-to-left languages
                            binding.background.translationY = translation.toFloat()
                        } else {
                            if (isRightToLeft) {
                                translation = -(translation + this@HomeScreensActivity.displayWidth * WIDTH_INCREMENT).toInt()
                            }

                            binding.background.translationX = translation.toFloat()
                        }
                    }
                }

                override fun onPageSelected(position: Int) {
                    Timber.i("onPageSelected")
                }

                override fun onPageScrollStateChanged(state: Int) {
                    Timber.i("onPageScrollStateChanged")

                    // Only dragging is caused by the user; the page may also be scrolled programmatically
                    if (state == ViewPager2.SCROLL_STATE_DRAGGING) {
                        soundEffects.playSwipe()
                    }
                }
            })
            binding.dotIndicator.attachTo(it)
        }

        // Fetch Applications from the Appstore's ContentProvider
        val uri =
            ("content://" + BuildConfig.APPSTORE_APPLICATION_ID + ".provider.application_provider/applications").toUri()
        Timber.i("uri: $uri")
        val cursor = contentResolver.query(uri, null, null, null, null)
        if (cursor != null) {
            Timber.i("cursor.getCount(): %s", cursor.count)
            if (cursor.count > 0) {
                var isLast = false
                applications.clear()
                while (!isLast) {
                    cursor.moveToNext()

                    // Convert from database row to Gson
                    val application = CursorToApplicationConverter.getApplication(cursor)

                    applications.add(application)

                    isLast = cursor.isLast
                }
                Timber.i("cursor.isClosed(): %s", cursor.isClosed)
                cursor.close()
            } else {
                Toast.makeText(applicationContext, "cursor.getCount() == 0", Toast.LENGTH_LONG)
                    .show()
            }
        } else {
            Toast.makeText(applicationContext, "cursor == null", Toast.LENGTH_LONG).show()
        }
        Timber.i("applications.size(): %s", applications.size)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

        // The status bar may re-appear after a dialog or another app has been in focus
        if (hasFocus) {
            hideStatusBar()
        }
    }

    /**
     * Hides the status bar, to prevent notifications and icons from distracting the student.
     * It can still be revealed temporarily by swiping down from the top of the screen.
     */
    private fun hideStatusBar() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.statusBars())
        }
    }

    override fun onResume() {
        super.onResume()

        // Refresh the shortcut, in case the Kukariri app was installed/uninstalled in the meantime
        updateKukaririShortcut()
    }

    /**
     * Shows a shortcut to the Kukariri app at the top left of the Launcher.
     * The shortcut is hidden if the Kukariri app has not been installed.
     */
    private fun updateKukaririShortcut() {
        val kukaririShortcut = binding.kukaririShortcutImageView
        try {
            kukaririShortcut.setImageDrawable(
                packageManager.getApplicationIcon(BuildConfig.KUKARIRI_APPLICATION_ID)
            )
            kukaririShortcut.visibility = View.VISIBLE
            kukaririShortcut.setOnClickListener {
                Timber.i("kukaririShortcutImageView onClick")
                soundEffects.playPress()
                val intent = packageManager.getLaunchIntentForPackage(BuildConfig.KUKARIRI_APPLICATION_ID)
                intent?.let {
                    it.addCategory(Intent.CATEGORY_LAUNCHER)
                    it.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                    startActivity(it)
                } ?: Timber.w("No launch intent found for package: ${BuildConfig.KUKARIRI_APPLICATION_ID}")
            }
        } catch (e: PackageManager.NameNotFoundException) {
            Timber.i(e, "The Kukariri app has not been installed: %s", BuildConfig.KUKARIRI_APPLICATION_ID)
            kukaririShortcut.visibility = View.GONE
            kukaririShortcut.setOnClickListener(null)
        }
    }

    override fun onPause() {
        // Do not keep speaking after leaving the home screen
        skillNameSpeaker.stop()
        super.onPause()
    }

    override fun onDestroy() {
        soundEffects.release()
        skillNameSpeaker.shutdown()
        super.onDestroy()
    }

    private fun checkIfAppstoreIsInstalled() {
        try {
            val packageInfoAppstore =
                packageManager.getPackageInfo(BuildConfig.APPSTORE_APPLICATION_ID, 0)
            Timber.i("packageInfoAppstore.versionCode: %s", packageInfoAppstore.versionCode)
        } catch (e: PackageManager.NameNotFoundException) {
            Timber.e(e)
            MaterialDialog.Builder(this)
                .content(resources.getString(R.string.appstore_needed) + BuildConfig.APPSTORE_APPLICATION_ID)
                .positiveText(resources.getString(R.string.download))
                .onPositive { dialog, which ->
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        APPSTORE_DOWNLOAD_URL.toUri()
                    )
                    startActivity(intent)
                }
                .show()
        }
    }

    /**
     * Makes the background image larger than the screen, in the direction of the scrolling,
     * so that it can be moved to create a parallax effect.
     */
    private fun updateBackgroundImageSize() {
        val layoutParams = if (isPortrait) {
            val backgroundHeight = (displayHeight * (1 + WIDTH_INCREMENT)).toInt()
            ConstraintLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, backgroundHeight)
        } else {
            val backgroundWidth = (displayWidth * (1 + WIDTH_INCREMENT)).toInt()
            ConstraintLayout.LayoutParams(backgroundWidth, ViewGroup.LayoutParams.MATCH_PARENT)
        }
        binding.background.layoutParams = layoutParams
        if (isRightToLeft && !isPortrait) {
            binding.background.translationX =
                -(displayWidth * WIDTH_INCREMENT).toFloat()
        }
    }

    /**
     * The dot indicator is horizontal by design. In portrait mode, where the pages are scrolled
     * vertically, it is rotated and moved from the bottom of the screen to the right edge instead.
     */
    private fun showDotIndicatorAlongRightEdge() {
        binding.dotIndicator.apply {
            rotation = 90f
            // The dots are added after the first layout pass, so the indicator's size has to be
            // re-checked every time it changes (otherwise the spacing to the screen edge is off)
            addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                val margin = resources.getDimension(R.dimen.activity_vertical_margin)
                // Before the rotation, the indicator is centered horizontally at the bottom
                val content = binding.content
                val contentWidth = content.width - content.paddingLeft - content.paddingRight
                val contentHeight = content.height - content.paddingTop - content.paddingBottom
                translationX = contentWidth / 2f - height / 2f - margin
                translationY = -(contentHeight / 2f - height / 2f - margin)
            }
        }
    }

    private val displayWidth: Int
        get() {
            val displaySize = Point()
            windowManager.defaultDisplay.getRealSize(displaySize)
            return displaySize.x
        }

    private val displayHeight: Int
        get() {
            val displaySize = Point()
            windowManager.defaultDisplay.getRealSize(displaySize)
            return displaySize.y
        }

    @SuppressLint("MissingSuperCall")
    override fun onBackPressed() {
        Timber.i("onBackPressed")

        // Do nothing
    }

    companion object {
        private const val APPSTORE_DOWNLOAD_URL = "https://github.com/elimu-ai/appstore/releases"

        const val WIDTH_INCREMENT: Double = 0.1

        internal val applications: MutableList<ApplicationGson> by lazy { mutableListOf() }
    }
}
