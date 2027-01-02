package ai.elimu.launcher.ui

import ai.elimu.launcher.BuildConfig
import ai.elimu.launcher.R
import ai.elimu.model.v2.enums.content.LiteracySkill
import ai.elimu.model.v2.enums.content.NumeracySkill
import ai.elimu.model.v2.gson.application.ApplicationGson
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import com.afollestad.materialdialogs.GravityEnum
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.Theme
import timber.log.Timber

class PlaceHolderFragment : Fragment() {

    // Read from the Activity's list instead of keeping a copy in the Fragment, since a copy is lost
    // when the system re-creates the Fragment (e.g. after rotating the device)
    private val apps: List<ApplicationGson>
        get() = HomeScreensActivity.applications

    // Skill: Tablet navigation
    private var tabletNavigationImageView: ImageView? = null


    // Skills: EGRA
    private var egraOralVocabularyContainer: ConstraintLayout? = null
    private var egraOralVocabularyImageView: ImageView? = null

    private var egraPhonemicAwarenessContainer: ConstraintLayout? = null
    private var egraPhonemicAwarenessImageView: ImageView? = null

    private var egraLetterIdentificationImageView: ImageView? = null

    private var egraListeningComprehensionImageView: ImageView? = null

    private var egraSyllableNamingImageView: ImageView? = null

    private var egraFamiliarWordReadingImageView: ImageView? = null


    // Skills: EGMA
    private var egmaOralCountingContainer: ConstraintLayout? = null
    private var egmaOralCountingImageView: ImageView? = null

    private var egmaOneToOneCorrespondenceImageView: ImageView? = null

    private var egmaNumberIdentificationImageView: ImageView? = null

    private var egmaMissingNumberImageView: ImageView? = null

    private var egmaAdditionImageView: ImageView? = null

    private var lockedSkillToast: Toast? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        Timber.i("onCreateView")

        val sectionNumber = arguments?.getInt(ARG_SECTION_NUMBER)
        Timber.i("sectionNumber: $sectionNumber")

        val layoutIdentifier = resources.getIdentifier(
            "fragment_home_screen$sectionNumber",
            "layout",
            activity?.packageName
        )
        val rootView = inflater.inflate(layoutIdentifier, container, false)

        (rootView as SkillTrailsLayout).apply {
            hasPreviousPage = sectionNumber!! > 1
            hasNextPage = sectionNumber < SectionPagerAdapter.PAGE_COUNT
        }

        if (sectionNumber == 1) {
            // 1. Tablet navigation

            tabletNavigationImageView = rootView.findViewById(R.id.tabletNavigationImageView)
            tabletNavigationImageView?.setOnClickListener {
                Timber.i("tabletNavigationImageView onClick")
                // Tablet Navigation
                //                        initializeDialog(null, null);
                initializeDialog(null, NumeracySkill.SHAPE_IDENTIFICATION)
            }


            rootView.findViewById<OrbitingMoonView>(R.id.orbitingMoonView).setOnClickListener {
                Timber.i("orbitingMoonView onClick")
                (activity as HomeScreensActivity).soundEffects.playPress()
                DarkTheme.toggle(requireContext())
            }

            // 2. EGRA skills
            egraOralVocabularyContainer =
                rootView.findViewById(R.id.egraOralVocabularyContainer)
            egraOralVocabularyImageView =
                rootView.findViewById(R.id.egraOralVocabularyImageView)
            egraOralVocabularyImageView?.setOnClickListener {
                Timber.i("egraOralVocabularyImageView onClick")
                // Oral Vocabulary
                initializeDialog(LiteracySkill.ORAL_VOCABULARY, null)
            }

            egraListeningComprehensionImageView =
                rootView.findViewById(R.id.egraListeningComprehensionImageView)
            egraListeningComprehensionImageView?.setOnClickListener {
                Timber.i("egraListeningComprehensionImageView onClick")
                // Listening Comprehension
                initializeDialog(LiteracySkill.LISTENING_COMPREHENSION, null)
            }

            egraPhonemicAwarenessContainer =
                rootView.findViewById(R.id.egraPhonemicAwarenessContainer)
            egraPhonemicAwarenessImageView =
                rootView.findViewById(R.id.egraPhonemicAwarenessImageView)
            egraPhonemicAwarenessImageView?.setOnClickListener {
                Timber.i("egraPhonemicAwarenessImageView onClick")
                // Phonemic Awareness
                initializeDialog(LiteracySkill.PHONEMIC_AWARENESS, null)
            }


            // 3. EGMA skills
            egmaOralCountingContainer = rootView.findViewById(R.id.egmaOralCountingContainer)
            egmaOralCountingImageView = rootView.findViewById(R.id.egmaOralCountingImageView)
            egmaOralCountingImageView?.setOnClickListener {
                Timber.i("egmaOralCountingImageView onClick")
                // Oral Counting
                initializeDialog(null, NumeracySkill.ORAL_COUNTING)
            }

            egmaOneToOneCorrespondenceImageView =
                rootView.findViewById(R.id.egmaOneToOneCorrespondenceImageView)
            egmaOneToOneCorrespondenceImageView?.setOnClickListener {
                Timber.i("egmaOneToOneCorrespondenceImageView onClick")
                // One-to-One Correspondence
                initializeDialog(null, NumeracySkill.ONE_TO_ONE_CORRESPONDENCE)
            }

            egmaNumberIdentificationImageView =
                rootView.findViewById(R.id.egmaNumberIdentificationImageView)
            egmaNumberIdentificationImageView?.setOnClickListener {
                Timber.i("egmaNumberIdentificationImageView onClick")
                // Number Identification
                initializeDialog(null, NumeracySkill.NUMBER_IDENTIFICATION)
            }
        } else if (sectionNumber == 2) {
            // 1. EGRA skills

            egraLetterIdentificationImageView =
                rootView.findViewById(R.id.egraLetterIdentificationImageView)
            egraLetterIdentificationImageView?.setOnClickListener {
                Timber.i("egraLetterIdentificationImageView onClick")
                // Letter Identification
                initializeDialog(LiteracySkill.LETTER_IDENTIFICATION, null)
            }

            egraSyllableNamingImageView =
                rootView.findViewById(R.id.egraSyllableNamingImageView)
            egraSyllableNamingImageView?.setOnClickListener {
                Timber.i("egraSyllableNamingImageView onClick")
                // Syllable Naming
                initializeDialog(LiteracySkill.SYLLABLE_NAMING, null)
            }

            egraFamiliarWordReadingImageView =
                rootView.findViewById(R.id.egraFamiliarWordReadingImageView)
            egraFamiliarWordReadingImageView?.setOnClickListener {
                Timber.i("egraFamiliarWordReadingImageView onClick")
                // Familiar Word Reading
                initializeDialog(LiteracySkill.FAMILIAR_WORD_READING, null)
            }


            // 2. EGMA skills

            egmaMissingNumberImageView = rootView.findViewById(R.id.egmaMissingNumberImageView)
            egmaMissingNumberImageView?.setOnClickListener {
                Timber.i("egmaMissingNumberImageView onClick")
                // Missing Number and Quantity Discrimination
                initializeDialog(null, NumeracySkill.MISSING_NUMBER)
            }
        } else if (sectionNumber == 3) {
            // EGMA skills

            egmaAdditionImageView = rootView.findViewById(R.id.egmaAdditionImageView)
            egmaAdditionImageView?.setOnClickListener {
                Timber.i("egmaAdditionImageView onClick")
                // Addition
                initializeDialog(null, NumeracySkill.ADDITION)
            }
        } else if (sectionNumber == 4) {
            // TODO
        }

        setLockedSpaceshipListeners(rootView)

        return rootView
    }

    /**
     * Shows and speaks the name of the skill when pressing a locked (gray) spaceship.
     */
    private fun setLockedSpaceshipListeners(rootView: View) {
        lockedSkillLabels.forEach { (spaceshipId, labelResId) ->
            val spaceship = rootView.findViewById<View>(spaceshipId) ?: return@forEach
            spaceship.findViewById<ImageView>(R.id.lockedImageView).setOnClickListener {
                Timber.i("lockedImageView onClick")
                playPressSound()
                speakSkillName(getString(labelResId))
                // Replace the previous toast, so that repeated presses do not queue up
                lockedSkillToast?.cancel()
                lockedSkillToast = Toast.makeText(requireContext(), labelResId, Toast.LENGTH_SHORT)
                    .apply { show() }
            }
        }
    }

    private fun initializeDialog(literacySkill: LiteracySkill?, numeracySkill: NumeracySkill?) {
        Timber.i("initializeDialog")

        playPressSound()

        var dialogTitle: String? = null
        if (false) { // TODO
            dialogTitle = "TABLET_NAVIGATION" // TODO
        } else if (literacySkill != null) {
            dialogTitle = getString(literacySkill.labelResId)
        } else if (numeracySkill != null) {
            dialogTitle = getString(numeracySkill.labelResId)
        }

        dialogTitle?.let { speakSkillName(it) }

        val materialDialog = MaterialDialog.Builder(requireContext())
            .customView(R.layout.dialog_apps, true)
            .theme(Theme.DARK)
            .title(dialogTitle ?: "")
            .titleColorRes(R.color.skill_title)
            .titleGravity(GravityEnum.CENTER)
            .show()
        // The dialog has its own window, so the volume stream needs to be set here as well
        materialDialog.volumeControlStream = AudioManager.STREAM_MUSIC

        val customView = materialDialog.customView
        val appGridLayout = customView!!.findViewById<GridLayout>(R.id.appGridLayout)
        val spacing = requireContext().resources.getDimension(R.dimen.dialog_view_app_item_space).toInt()

        for (application in apps) {
            Timber.i("application.getPackageName(): %s", application.packageName)
            val isTabletNavigationSkill = false // TODO
            Timber.i("isTabletNavigationSkill: $isTabletNavigationSkill")
            val isLiteracySkill = application.literacySkills.contains(literacySkill)
            Timber.i("isLiteracySkill: $isLiteracySkill")
            val isNumeracySkill = application.numeracySkills.contains(numeracySkill)
            Timber.i("isNumeracySkill: $isNumeracySkill")
            if (isTabletNavigationSkill || isLiteracySkill || isNumeracySkill) {
                // Add Application to dialog

                // Check if the Application is already installed. If not, skip it.

                try {
                    val packageInfoAppstore =
                        requireContext().packageManager.getPackageInfo(application.packageName, 0)
                    Timber.i("packageInfoAppstore.versionCode: %s", packageInfoAppstore.versionCode)
                } catch (e: PackageManager.NameNotFoundException) {
                    Timber.i(
                        e,
                        "The Application has not been installed: %s", application.packageName
                    )
                    continue
                }

                val appView = LayoutInflater.from(activity)
                    .inflate(R.layout.dialog_apps_app_view, appGridLayout, false)

                // Set app icon
                val appIconImageView = appView.findViewById<ImageView>(R.id.appIconImageView)
                val packageManager = activity?.packageManager ?: return
                try {
                    val applicationInfo = packageManager.getApplicationInfo(
                        application.packageName,
                        PackageManager.GET_META_DATA
                    )
                    val resources =
                        packageManager.getResourcesForApplication(application.packageName)
                    val icon = resources.getDrawableForDensity(
                        applicationInfo.icon,
                        0,
                        null
                    )
                    appIconImageView.setImageDrawable(icon)
                } catch (e: PackageManager.NameNotFoundException) {
                    Timber.e(e)
                }

                // Open Application when pressing app icon
                appIconImageView.setOnClickListener {
                    Timber.i("appIconImageView onClick")
                    playPressSound()
                    val intent =
                        packageManager.getLaunchIntentForPackage(application.packageName)
                    intent?.let {
                        intent.addCategory(Intent.CATEGORY_LAUNCHER)
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                        // Open Filamu directly into the selected skill
                        if (application.packageName == BuildConfig.FILAMU_APPLICATION_ID) {
                            literacySkill?.let { skill -> intent.putExtra(EXTRA_LITERACY_SKILL, skill.name) }
                            numeracySkill?.let { skill -> intent.putExtra(EXTRA_NUMERACY_SKILL, skill.name) }
                            // Clear the task, since an app which is already running would otherwise
                            // be brought to the front without receiving the extras
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        }
                        startActivity(intent)
                    } ?: Timber.w("No launch intent found for package: ${application.packageName}")

                }
                val columnCount = appGridLayout.columnCount
                val pos = appGridLayout.childCount
                val row = pos / columnCount
                val column = pos % columnCount

                val gridLayoutParams = GridLayout.LayoutParams().apply {
                    rowSpec = GridLayout.spec(row)
                    columnSpec = GridLayout.spec(column, 1f)
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    setMargins(spacing, spacing, spacing, spacing)
                }

                appGridLayout.addView(appView, gridLayoutParams)
            }
        }

        if (appGridLayout.childCount == 0) {
            customView.findViewById<View>(R.id.peekingAlienView).visibility = View.VISIBLE
        }
    }

    private fun playPressSound() {
        (activity as? HomeScreensActivity)?.soundEffects?.playPress()
    }

    private fun speakSkillName(skillLabel: String) {
        (activity as? HomeScreensActivity)?.skillNameSpeaker?.speak(skillLabel)
    }

    override fun onStart() {
        Timber.i("onCreateView")
        super.onStart()
    }

    override fun onResume() {
        Timber.i("onResume")
        super.onResume()

        egraOralVocabularyContainer?.let { container ->
            // Add subtle movements to the space ships
            val objectAnimatorEGRA = ObjectAnimator.ofFloat(
                container,
                "rotation",
                (2 + (Math.random() * 3)).toFloat()
            )
            objectAnimatorEGRA.setDuration((1000 + (Math.random() * 1000)).toLong())
            objectAnimatorEGRA.repeatCount = ValueAnimator.INFINITE
            objectAnimatorEGRA.repeatMode = ValueAnimator.REVERSE
            objectAnimatorEGRA.start()
        }

        egraPhonemicAwarenessContainer?.let { container ->
            val objectAnimatorEgmaPhonemicAwareness = ObjectAnimator.ofFloat(
                container,
                "rotation",
                (2 + (Math.random() * 3)).toFloat()
            )
            objectAnimatorEgmaPhonemicAwareness.setDuration(
                (1000 + (Math.random() * 1000)).toLong()
            )
            objectAnimatorEgmaPhonemicAwareness.repeatCount = ValueAnimator.INFINITE
            objectAnimatorEgmaPhonemicAwareness.repeatMode = ValueAnimator.REVERSE
            objectAnimatorEgmaPhonemicAwareness.start()
        }

        egmaOralCountingContainer?.let { container ->
            val objectAnimatorEGMA = ObjectAnimator.ofFloat(
                container,
                "rotation",
                (2 + (Math.random() * 3)).toFloat()
            )
            objectAnimatorEGMA.setDuration((1000 + (Math.random() * 1000)).toLong())
            objectAnimatorEGMA.repeatCount = ValueAnimator.INFINITE
            objectAnimatorEGMA.repeatMode = ValueAnimator.REVERSE
            objectAnimatorEGMA.start()
        }
    }

    companion object {
        private const val EXTRA_LITERACY_SKILL = "ai.elimu.extra.LITERACY_SKILL"
        private const val EXTRA_NUMERACY_SKILL = "ai.elimu.extra.NUMERACY_SKILL"

        private const val ARG_SECTION_NUMBER = "section_number"

        // The skills without an unlocked spaceship yet, in the order of their enum values
        private val lockedSkillLabels = mapOf(
            R.id.egraConceptsAboutPrintContainer to LiteracySkill.CONCEPTS_ABOUT_PRINT.labelResId,
            R.id.egraNonwordReadingContainer to LiteracySkill.NONWORD_READING.labelResId,
            R.id.egraOralReadingFluencyContainer to LiteracySkill.ORAL_READING_FLUENCY.labelResId,
            R.id.egraDictationContainer to LiteracySkill.DICTATION.labelResId,
            R.id.egraMazeClozeContainer to LiteracySkill.MAZE_CLOZE.labelResId,
            R.id.egmaShapeNamingContainer to NumeracySkill.SHAPE_NAMING.labelResId,
            R.id.egmaQuantityDiscriminationContainer to NumeracySkill.QUANTITY_DISCRIMINATION.labelResId,
            R.id.egmaSubtractionContainer to NumeracySkill.SUBTRACTION.labelResId,
            R.id.egmaMultiplicationContainer to NumeracySkill.MULTIPLICATION.labelResId,
            R.id.egmaWordProblemsContainer to NumeracySkill.WORD_PROBLEMS.labelResId,
        )


        fun newInstance(sectionNumber: Int): PlaceHolderFragment {
            val fragment = PlaceHolderFragment()
            val args = Bundle()
            args.putInt(ARG_SECTION_NUMBER, sectionNumber)
            fragment.arguments = args
            return fragment
        }
    }
}