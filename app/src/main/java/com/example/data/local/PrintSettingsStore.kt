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
        subtitle = "Choose Portrait or Landscape freely while printing"
    ),
    PORTRAIT(
        displayName = "Portrait (Upright)",
        subtitle = "Always prints upright in top half of 10\"×12\" paper"
    ),
    LANDSCAPE(
        displayName = "Landscape (Wide)",
        subtitle = "Prints sideways across wide paper"
    )
}

data class PrintCalibrationConfig(
    val preset: PaperPreset = PaperPreset.FANFOLD_10X6,
    val unit: PaperUnit = PaperUnit.INCHES,
    val orientation: PrintOrientation = PrintOrientation.AUTO,
    val customWidthInches: Double = 10.0,
    val customHeightInches: Double = 6.0,
    val marginInches: Double = 0.25,
    val fontSizePt: Int = 14,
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
        val marginStr = if (unit == PaperUnit.MILLIMETERS && preset == PaperPreset.CUSTOM) {
            "${String.format(Locale.US, "%.1f", marginInches * 25.4)}mm"
        } else {
            val mIn = String.format(Locale.US, "%.2f", marginInches).trimEnd('0').trimEnd('.')
            "${mIn}in"
        }

        // Never emit a wider-than-tall `size: 10in 6in` rule in Auto/Portrait mode,
        // because Chrome & Android WebView interpret width > height as forced Landscape!
        return when (orientation) {
            PrintOrientation.AUTO -> "@page { margin: $marginStr; }"
            PrintOrientation.PORTRAIT -> "@page { size: portrait; margin: $marginStr; }"
            PrintOrientation.LANDSCAPE -> "@page { size: landscape; margin: $marginStr; }"
        }
    }
}

class PrintSettingsStore(private val context: Context) {

    private object Keys {
        val PRESET = stringPreferencesKey("paper_preset")
        val UNIT = stringPreferencesKey("paper_unit")
        val ORIENTATION = stringPreferencesKey("print_orientation")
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
        PrintCalibrationConfig(
            preset = PaperPreset.entries.firstOrNull { it.name == presetName }
                ?: PaperPreset.FANFOLD_10X6,
            unit = PaperUnit.entries.firstOrNull { it.name == unitName }
                ?: PaperUnit.INCHES,
            orientation = PrintOrientation.entries.firstOrNull { it.name == orientName }
                ?: PrintOrientation.AUTO,
            customWidthInches = prefs[Keys.CUSTOM_WIDTH_IN] ?: 10.0,
            customHeightInches = prefs[Keys.CUSTOM_HEIGHT_IN] ?: 6.0,
            marginInches = prefs[Keys.MARGIN_IN] ?: 0.25,
            fontSizePt = (prefs[Keys.FONT_SIZE_PT] ?: 14).coerceIn(11, 20),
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
            prefs[Keys.FONT_SIZE_PT] = fontSizePt.coerceIn(11, 20)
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
