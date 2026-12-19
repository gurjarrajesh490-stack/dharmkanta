package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale
import kotlin.math.roundToInt

private val Context.printSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kanta_print_calibration"
)

enum class PaperPreset(
    val displayName: String,
    val subtitle: String,
    val widthInches: Double,
    val heightInches: Double,
    val fullSheetLabel: String
) {
    FANFOLD_10X6(
        displayName = "10\" × 6\" Half-Page",
        subtitle = "Top half of 10\" × 12\" fanfold (254 × 152 mm)",
        widthInches = 10.0,
        heightInches = 6.0,
        fullSheetLabel = "10\" × 12\" Continuous Sheet"
    ),
    FANFOLD_11X7(
        displayName = "11\" × 7\" Half-Page",
        subtitle = "Top half of 11\" × 14\" fanfold (279 × 178 mm)",
        widthInches = 11.0,
        heightInches = 7.0,
        fullSheetLabel = "11\" × 14\" Continuous Sheet"
    ),
    CUSTOM(
        displayName = "Custom Size",
        subtitle = "Set exact width & height in inches or mm",
        widthInches = 10.0,
        heightInches = 6.0,
        fullSheetLabel = "Custom Continuous Sheet"
    )
}

enum class PaperUnit(val label: String, val cssUnit: String) {
    INCHES("in", "in"),
    MILLIMETERS("mm", "mm")
}

enum class PrintOrientation(val displayName: String, val subtitle: String) {
    AUTO(
        displayName = "Auto (Print Dialog)",
        subtitle = "Choose Portrait or Landscape freely while printing (zero bottom gap)"
    ),
    PORTRAIT(
        displayName = "Portrait (Upright)",
        subtitle = "Prints upright on continuous paper without rotating sideways"
    ),
    LANDSCAPE(
        displayName = "Landscape (Wide)",
        subtitle = "Prints sideways across wide continuous paper"
    ),
    COMPACT_STOP(
        displayName = "Next-Line Stop",
        subtitle = "Compact 8\" × 3.8\" height so dot-matrix printer stops right after last line"
    )
}

enum class PrintInkShade(
    val displayName: String,
    val shortLabel: String,
    val subtitle: String,
    val hexColor: String,
    val dashHexColor: String
) {
    LIGHT(
        displayName = "Light Ribbon",
        shortLabel = "Light",
        subtitle = "Very soft light gray-black dots (airy dot-matrix look)",
        hexColor = "#6E6E6E",
        dashHexColor = "#7C7C7C"
    ),
    SOFT(
        displayName = "Soft (Default)",
        shortLabel = "Soft",
        subtitle = "Matches classic 16.11.02 light dot-matrix tone",
        hexColor = "#484848",
        dashHexColor = "#5A5A5A"
    ),
    DARK(
        displayName = "Normal Dark",
        shortLabel = "Dark",
        subtitle = "Darker crisp text for faint ribbons",
        hexColor = "#1F1F1F",
        dashHexColor = "#333333"
    )
}

data class PrintCalibrationConfig(
    val preset: PaperPreset = PaperPreset.FANFOLD_10X6,
    val unit: PaperUnit = PaperUnit.INCHES,
    val orientation: PrintOrientation = PrintOrientation.AUTO,
    val inkShade: PrintInkShade = PrintInkShade.SOFT,
    val customWidthInches: Double = 10.0,
    val customHeightInches: Double = 6.0,
    val marginInches: Double = 0.25,
    val fontSizePt: Int = 13,
    val showTearLineInPreview: Boolean = true,
    val selectedCompanyId: Long = -1L
) {
    val activeWidthInches: Double
        get() = when (preset) {
            PaperPreset.FANFOLD_10X6 -> 10.0
            PaperPreset.FANFOLD_11X7 -> 11.0
            PaperPreset.CUSTOM -> customWidthInches.coerceIn(4.0, 16.0)
        }

    val activeHeightInches: Double
        get() = when (preset) {
            PaperPreset.FANFOLD_10X6 -> 6.0
            PaperPreset.FANFOLD_11X7 -> 7.0
            PaperPreset.CUSTOM -> customHeightInches.coerceIn(3.0, 12.0)
        }

    val fullSheetHeightInches: Double
        get() = activeHeightInches * 2.0

    val activeWidthMm: Int
        get() = (activeWidthInches * 25.4).roundToInt()

    val activeHeightMm: Int
        get() = (activeHeightInches * 25.4).roundToInt()

    val widthMils: Int
        get() = (activeWidthInches * 1000.0).roundToInt()

    val heightMils: Int
        get() = (activeHeightInches * 1000.0).roundToInt()

    val fullSheetHeightMils: Int
        get() = (fullSheetHeightInches * 1000.0).roundToInt()

    fun formattedDimensionsBadge(): String {
        val wIn = String.format(Locale.US, "%.2f", activeWidthInches).trimEnd('0').trimEnd('.')
        val hIn = String.format(Locale.US, "%.2f", activeHeightInches).trimEnd('0').trimEnd('.')
        return "${wIn}\" × ${hIn}\" (${activeWidthMm}mm × ${activeHeightMm}mm)"
    }

    fun cssPageRule(): String {
        val sideMarginStr = if (unit == PaperUnit.MILLIMETERS && preset == PaperPreset.CUSTOM) {
            "${String.format(Locale.US, "%.1f", marginInches * 25.4)}mm"
        } else {
            val mIn = String.format(Locale.US, "%.2f", marginInches).trimEnd('0').trimEnd('.')
            "${mIn}in"
        }

        // Bottom margin is strictly 0in so printing ends immediately after the last line.
        // Auto/Portrait never emit a wide `size: 10in 6in` rule so Portrait/Landscape stays unlocked.
        return when (orientation) {
            PrintOrientation.AUTO -> "@page { margin: 0.15in $sideMarginStr 0in $sideMarginStr; }"
            PrintOrientation.PORTRAIT -> "@page { size: portrait; margin: 0.15in $sideMarginStr 0in $sideMarginStr; }"
            PrintOrientation.LANDSCAPE -> "@page { size: landscape; margin: 0.15in $sideMarginStr 0in $sideMarginStr; }"
            PrintOrientation.COMPACT_STOP -> "@page { size: 8in 3.8in; margin: 0.1in 0.2in 0in 0.2in; }"
        }
    }
}

class PrintSettingsStore(private val context: Context) {

    private object Keys {
        val PRESET = stringPreferencesKey("paper_preset")
        val UNIT = stringPreferencesKey("paper_unit")
        val ORIENTATION = stringPreferencesKey("print_orientation")
        val INK_SHADE = stringPreferencesKey("print_ink_shade")
        val CUSTOM_WIDTH_IN = doublePreferencesKey("custom_width_in")
        val CUSTOM_HEIGHT_IN = doublePreferencesKey("custom_height_in")
        val MARGIN_IN = doublePreferencesKey("margin_in")
        val FONT_SIZE_PT = intPreferencesKey("font_size_pt")
        val SHOW_TEAR_LINE = booleanPreferencesKey("show_tear_line")
        val SELECTED_COMPANY_ID = longPreferencesKey("selected_company_id")
    }

    val configFlow: Flow<PrintCalibrationConfig> = context.printSettingsDataStore.data.map { prefs ->
        val presetName = prefs[Keys.PRESET] ?: PaperPreset.FANFOLD_10X6.name
        val unitName = prefs[Keys.UNIT] ?: PaperUnit.INCHES.name
        val orientName = prefs[Keys.ORIENTATION] ?: PrintOrientation.AUTO.name
        val shadeName = prefs[Keys.INK_SHADE] ?: PrintInkShade.SOFT.name
        PrintCalibrationConfig(
            preset = PaperPreset.entries.firstOrNull { it.name == presetName }
                ?: PaperPreset.FANFOLD_10X6,
            unit = PaperUnit.entries.firstOrNull { it.name == unitName }
                ?: PaperUnit.INCHES,
            orientation = PrintOrientation.entries.firstOrNull { it.name == orientName }
                ?: PrintOrientation.AUTO,
            inkShade = PrintInkShade.entries.firstOrNull { it.name == shadeName }
                ?: PrintInkShade.SOFT,
            customWidthInches = prefs[Keys.CUSTOM_WIDTH_IN] ?: 10.0,
            customHeightInches = prefs[Keys.CUSTOM_HEIGHT_IN] ?: 6.0,
            marginInches = prefs[Keys.MARGIN_IN] ?: 0.25,
            fontSizePt = (prefs[Keys.FONT_SIZE_PT] ?: 13).coerceIn(10, 16),
            showTearLineInPreview = prefs[Keys.SHOW_TEAR_LINE] ?: true,
            selectedCompanyId = prefs[Keys.SELECTED_COMPANY_ID] ?: -1L
        )
    }

    suspend fun updatePreset(preset: PaperPreset) {
        context.printSettingsDataStore.edit { prefs ->
            prefs[Keys.PRESET] = preset.name
        }
    }

    suspend fun updateUnit(unit: PaperUnit) {
        context.printSettingsDataStore.edit { prefs ->
            prefs[Keys.UNIT] = unit.name
        }
    }

    suspend fun updateOrientation(orientation: PrintOrientation) {
        context.printSettingsDataStore.edit { prefs ->
            prefs[Keys.ORIENTATION] = orientation.name
        }
    }

    suspend fun updateInkShade(inkShade: PrintInkShade) {
        context.printSettingsDataStore.edit { prefs ->
            prefs[Keys.INK_SHADE] = inkShade.name
        }
    }

    suspend fun updateCustomDimensionsInches(widthInches: Double, heightInches: Double) {
        context.printSettingsDataStore.edit { prefs ->
            prefs[Keys.PRESET] = PaperPreset.CUSTOM.name
            prefs[Keys.CUSTOM_WIDTH_IN] = widthInches.coerceIn(4.0, 16.0)
            prefs[Keys.CUSTOM_HEIGHT_IN] = heightInches.coerceIn(3.0, 12.0)
        }
    }

    suspend fun updateMarginInches(marginInches: Double) {
        context.printSettingsDataStore.edit { prefs ->
            prefs[Keys.MARGIN_IN] = marginInches.coerceIn(0.05, 1.0)
        }
    }

    suspend fun updateFontSizePt(fontSizePt: Int) {
        context.printSettingsDataStore.edit { prefs ->
            prefs[Keys.FONT_SIZE_PT] = fontSizePt.coerceIn(10, 16)
        }
    }

    suspend fun updateShowTearLine(show: Boolean) {
        context.printSettingsDataStore.edit { prefs ->
            prefs[Keys.SHOW_TEAR_LINE] = show
        }
    }

    suspend fun updateSelectedCompanyId(companyId: Long) {
        context.printSettingsDataStore.edit { prefs ->
            prefs[Keys.SELECTED_COMPANY_ID] = companyId
        }
    }
}
