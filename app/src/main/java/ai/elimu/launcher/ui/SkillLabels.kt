package ai.elimu.launcher.ui

import ai.elimu.launcher.R
import ai.elimu.model.v2.enums.content.LiteracySkill
import ai.elimu.model.v2.enums.content.NumeracySkill
import androidx.annotation.StringRes

val LiteracySkill.labelResId: Int
    @StringRes get() = when (this) {
        LiteracySkill.ORAL_VOCABULARY -> R.string.literacy_skill_oral_vocabulary
        LiteracySkill.LISTENING_COMPREHENSION -> R.string.literacy_skill_listening_comprehension
        LiteracySkill.CONCEPTS_ABOUT_PRINT -> R.string.literacy_skill_concepts_about_print
        LiteracySkill.PHONEMIC_AWARENESS -> R.string.literacy_skill_phonemic_awareness
        LiteracySkill.LETTER_IDENTIFICATION -> R.string.literacy_skill_letter_identification
        LiteracySkill.SYLLABLE_NAMING -> R.string.literacy_skill_syllable_naming
        LiteracySkill.NONWORD_READING -> R.string.literacy_skill_nonword_reading
        LiteracySkill.FAMILIAR_WORD_READING -> R.string.literacy_skill_familiar_word_reading
        LiteracySkill.ORAL_READING_FLUENCY -> R.string.literacy_skill_oral_reading_fluency
        LiteracySkill.DICTATION -> R.string.literacy_skill_dictation
        LiteracySkill.MAZE_CLOZE -> R.string.literacy_skill_maze_cloze
    }

val NumeracySkill.labelResId: Int
    @StringRes get() = when (this) {
        NumeracySkill.SHAPE_IDENTIFICATION -> R.string.numeracy_skill_shape_identification
        NumeracySkill.SHAPE_NAMING -> R.string.numeracy_skill_shape_naming
        NumeracySkill.ORAL_COUNTING -> R.string.numeracy_skill_oral_counting
        NumeracySkill.ONE_TO_ONE_CORRESPONDENCE -> R.string.numeracy_skill_one_to_one_correspondence
        NumeracySkill.NUMBER_IDENTIFICATION -> R.string.numeracy_skill_number_identification
        NumeracySkill.QUANTITY_DISCRIMINATION -> R.string.numeracy_skill_quantity_discrimination
        NumeracySkill.MISSING_NUMBER -> R.string.numeracy_skill_missing_number
        NumeracySkill.ADDITION -> R.string.numeracy_skill_addition
        NumeracySkill.SUBTRACTION -> R.string.numeracy_skill_subtraction
        NumeracySkill.MULTIPLICATION -> R.string.numeracy_skill_multiplication
        NumeracySkill.WORD_PROBLEMS -> R.string.numeracy_skill_word_problems
    }
