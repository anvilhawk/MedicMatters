package io.github.anvilhawk.mediccalc

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import io.github.anvilhawk.mediccalc.data.ProtocolDatabase
import io.github.anvilhawk.mediccalc.ui.MedicCalcApp
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setUpDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ProtocolDatabase.resetInstanceForTesting()
        context.deleteDatabase("medic_protocols.db")
        context.getSharedPreferences("medic_calc_protocol_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @After
    fun tearDownDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ProtocolDatabase.resetInstanceForTesting()
        context.deleteDatabase("medic_protocols.db")
        context.getSharedPreferences("medic_calc_protocol_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("MedicCalc", appName)
    }

    private fun dismissStartupDisclaimer() {
        composeTestRule.waitForIdle()
        if (composeTestRule.onAllNodesWithTag("disclaimer_accept_button").fetchSemanticsNodes().isNotEmpty()) {
            composeTestRule.onNodeWithTag("disclaimer_accept_button").performClick()
            composeTestRule.waitForIdle()
        }
    }

    @Test
    fun `navigate through all four paramedic calculators and apply IBW`() {
        composeTestRule.setContent {
            MedicCalcApp()
        }
        dismissStartupDisclaimer()

        // Default Drip screen starts on Generic (1 mg/mL in 250 mL, 5 mcg/kg/min, 80 kg, 60 gtt/mL = 24 gtt/min)
        composeTestRule.onNodeWithTag("drip_result_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("drip_preset_generic").assertIsDisplayed()
        composeTestRule.onNodeWithText("CUSTOM / GENERIC").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("24").performScrollTo().assertIsDisplayed()

        // Select concentration 4 mg/mL and volume 500 mL on Generic Drip -> 6 gtt/min
        composeTestRule.onNodeWithTag("drip_quick_conc_4_mg").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("drip_bag_vol_500").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Mix Total: 2000 mg in 500 mL").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("6").performScrollTo().assertIsDisplayed()

        // Switch to Volume / Time @ 15 gtt/mL -> 31 gtt/min (500 mL / 4 hr)
        composeTestRule.onNodeWithTag("drip_mode_Volume / Time").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("drip_factor_15").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("31").performScrollTo().assertIsDisplayed()

        // Switch to O2 Tank tab
        composeTestRule.onNodeWithTag("nav_tab_oxygen").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("oxygen_result_card").assertIsDisplayed()

        // Switch to Syringe tab (starts on Generic: 75 mcg from 50 mcg/mL in 2 mL = 1.5 mL)
        composeTestRule.onNodeWithTag("nav_tab_syringe").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("syringe_result_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("syringe_preset_generic").assertIsDisplayed()
        composeTestRule.onNodeWithText("1.5").performScrollTo().assertIsDisplayed()

        // Select concentration 5 mg/mL and 10 mL vial on Generic Syringe -> 50 mg in 10 mL
        composeTestRule.onNodeWithTag("syringe_quick_conc_5_mg").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("syringe_vial_vol_10").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Vial Total: 50 mg in 10 mL").performScrollTo().assertIsDisplayed()

        // Switch to IBW tab and tap Female
        composeTestRule.onNodeWithTag("nav_tab_ibw").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ibw_result_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ibw_sex_female").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("68.5").performScrollTo().assertIsDisplayed()

        // Switch to GCS tab and score E2 V2 M4 = 8 (Severe)
        composeTestRule.onNodeWithTag("nav_tab_gcs").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("gcs_result_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("gcs_eye_2").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("gcs_verbal_2").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("gcs_motor_4").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("8").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Severe / Coma (3–8)").performScrollTo().assertIsDisplayed()

        // Switch to ABG tab, select DKA preset, and verify HAGMA diagnosis & causes
        composeTestRule.onNodeWithTag("nav_tab_abg").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("abg_result_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("abg_preset_dka").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("High-AG Metabolic Acidosis").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("abg_causes_card").performScrollTo().assertIsDisplayed()

        // Jump from ABG directly to Vent Strategy -> Met. Acidosis
        composeTestRule.onNodeWithTag("abg_open_vent_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("vent_setup_result_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("vent_pressure_mode_SIMV+").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("SIMV+: Start Pcontrol 15 + PEEP 5 (20/5), PS 5–10 cmH2O → titrate ΔP for ~511 mL VTE").performScrollTo().assertIsDisplayed()

        // Switch Vent sub-mode to Troubleshoot, select High Rinsp, verify DOPES & Resistance diagnosis
        composeTestRule.onNodeWithTag("vent_submode_Troubleshoot").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("vent_scenario_high_rinsp").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("vent_mechanics_result_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Airway Resistance Problem (Normal Alveolar Pplat)").performScrollTo().assertIsDisplayed()

        // Switch to Y-Site tab, verify default Norepi + Vaso is compatible, then check Bicarb + Norepi -> DO NOT MIX
        composeTestRule.onNodeWithTag("nav_tab_ysite").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ysite_result_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("ALL 1 PAIR COMPATIBLE").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("ysite_quick_bicarb_norepi").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("DO NOT MIX (1 Conflict)").performScrollTo().assertIsDisplayed()

        // Search filter for "Heparin" and clear
        composeTestRule.onNodeWithTag("ysite_search_input").performScrollTo().performTextReplacement("Heparin")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ysite_drug_heparin").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `selecting drip and syringe medications displays average range and overdose warnings`() {
        composeTestRule.setContent {
            MedicCalcApp()
        }
        dismissStartupDisclaimer()

        // Tap Dopamine chip at top of Drip screen
        composeTestRule.onNodeWithTag("drip_preset_dopamine").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("drip_protocol_banner").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Start 5 mcg/kg/min").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("IN PROTOCOL RANGE").performScrollTo().assertIsDisplayed()

        // Enter excessive Dopamine dose (25 mcg/kg/min > 20 max)
        composeTestRule.onNodeWithTag("drip_dose_input").performScrollTo().performTextReplacement("25")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("EXCEEDS PROTOCOL MAX").performScrollTo().assertIsDisplayed()

        // Switch to Syringe screen and tap Fentanyl
        composeTestRule.onNodeWithTag("nav_tab_syringe").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("syringe_preset_fentanyl").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("syringe_protocol_banner").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("0.5–1 mcg/kg (Avg 1 mcg/kg)").performScrollTo().assertIsDisplayed()

        // Set weight to 120 kg so 1 mcg/kg = 120 mcg > 100 mcg max single dose
        composeTestRule.onNodeWithTag("syringe_weight_input").performScrollTo().performTextReplacement("120")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("MAX SINGLE DOSE EXCEEDED").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `settings allows editing ranges, adding custom drug, and removing drugs`() {
        composeTestRule.setContent {
            MedicCalcApp()
        }
        dismissStartupDisclaimer()

        // Open Settings from TopAppBar
        composeTestRule.onNodeWithTag("action_settings").performClick()
        composeTestRule.waitForIdle()

        // Edit Dopamine normal max from 20 -> 12
        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            composeTestRule.onAllNodesWithText("Drips (11)").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("settings_protocol_list")
            .performScrollToNode(hasTestTag("settings_item_dopamine"))
        composeTestRule.onNodeWithTag("settings_edit_dopamine").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("editor_max_dose_input").performScrollTo().performTextReplacement("12")
        composeTestRule.onNodeWithTag("editor_save_button").performClick()

        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            composeTestRule.onAllNodesWithText("Range: 2 – 12 mcg/kg/min").fetchSemanticsNodes().isNotEmpty()
        }

        // Add a custom Drip drug: Milrinone
        composeTestRule.onNodeWithTag("settings_add_drug_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("editor_name_input").performScrollTo().performTextReplacement("Milrinone")
        composeTestRule.onNodeWithTag("editor_dose_input").performScrollTo().performTextReplacement("0.375")
        composeTestRule.onNodeWithTag("editor_min_dose_input").performScrollTo().performTextReplacement("0.125")
        composeTestRule.onNodeWithTag("editor_max_dose_input").performScrollTo().performTextReplacement("0.75")
        composeTestRule.onNodeWithTag("editor_bag_drug_input").performScrollTo().performTextReplacement("20")
        composeTestRule.onNodeWithTag("editor_bag_volume_input").performScrollTo().performTextReplacement("100")
        composeTestRule.onNodeWithTag("editor_save_button").performClick()

        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            composeTestRule.onAllNodesWithText("Drips (12)").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("settings_protocol_list")
            .performScrollToNode(hasTestTag("settings_item_milrinone"))
        composeTestRule.onNodeWithTag("settings_item_milrinone").assertIsDisplayed()

        // Scroll to Lidocaine and delete it
        composeTestRule.onNodeWithTag("settings_protocol_list")
            .performScrollToNode(hasTestTag("settings_item_lidocaine"))
        composeTestRule.onNodeWithTag("settings_delete_lidocaine").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_delete_drug").performClick()

        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            composeTestRule.onAllNodesWithText("Drips (11)").fetchSemanticsNodes().isNotEmpty()
        }

        // Return to calculators and verify Milrinone is selectable & Lidocaine is gone
        composeTestRule.onNodeWithTag("settings_back_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("drip_preset_lidocaine").assertDoesNotExist()
        composeTestRule.onNodeWithTag("drip_preset_milrinone").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("drip_protocol_banner").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("IN PROTOCOL RANGE").performScrollTo().assertIsDisplayed()

        // Enter dose > 0.75 max to verify custom protocol range warning
        composeTestRule.onNodeWithTag("drip_dose_input").performScrollTo().performTextReplacement("1.0")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("EXCEEDS PROTOCOL MAX").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `multi agency profiles switch from app header and settings header without a profiles tab`() {
        composeTestRule.setContent {
            MedicCalcApp()
        }
        dismissStartupDisclaimer()

        // Tap the profile pill directly below the app name ("Default Agency")
        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            composeTestRule.onAllNodesWithText("Default Agency").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("header_profile_selector").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_picker_item_default agency").assertIsDisplayed()

        // Create a second agency profile: "County EMS" with Generic Only, 15 gtt/mL, SIMV+
        composeTestRule.onNodeWithTag("profile_picker_add_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_name_input").performScrollTo().performTextReplacement("County EMS")
        composeTestRule.onNodeWithTag("profile_seed_Generic Only").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("profile_drop_15").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("profile_psi_0").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("profile_vent_mode_SIMV+").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("profile_save_button").performClick()

        // Close picker and verify County EMS defaults (15 gtt/mL) are active on main screen
        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            composeTestRule.onAllNodesWithTag("profile_picker_item_county ems").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("profile_picker_close_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("County EMS").assertIsDisplayed()
        composeTestRule.onNodeWithText("Exact 6 gtt/min · 15 gtt/mL").performScrollTo().assertIsDisplayed()

        // Open Settings and verify there is NO Profiles tab, only Drips (1) and Syringe
        composeTestRule.onNodeWithTag("action_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            composeTestRule.onAllNodesWithText("Drips (1)").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Profiles (2)").assertDoesNotExist()

        // Add custom medication "Norepi County" only inside County EMS
        composeTestRule.onNodeWithTag("settings_add_drug_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("editor_name_input").performScrollTo().performTextReplacement("Norepi County")
        composeTestRule.onNodeWithTag("editor_dose_input").performScrollTo().performTextReplacement("8")
        composeTestRule.onNodeWithTag("editor_min_dose_input").performScrollTo().performTextReplacement("2")
        composeTestRule.onNodeWithTag("editor_max_dose_input").performScrollTo().performTextReplacement("30")
        composeTestRule.onNodeWithTag("editor_bag_drug_input").performScrollTo().performTextReplacement("4")
        composeTestRule.onNodeWithTag("editor_bag_volume_input").performScrollTo().performTextReplacement("250")
        composeTestRule.onNodeWithTag("editor_save_button").performClick()

        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            composeTestRule.onAllNodesWithText("Drips (2)").fetchSemanticsNodes().isNotEmpty()
        }

        // Press the profile name below "Protocol Settings" inside Settings to switch back to Default Agency
        composeTestRule.onNodeWithTag("settings_profile_selector").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_picker_item_default agency").performClick()

        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            composeTestRule.onAllNodesWithText("Profile: Default Agency").fetchSemanticsNodes().isNotEmpty() &&
                composeTestRule.onAllNodesWithText("Drips (11)").fetchSemanticsNodes().isNotEmpty()
        }

        // Return to calculators and verify Default Agency defaults (60 gtt/mL) and County EMS drug is absent
        composeTestRule.onNodeWithTag("settings_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Default Agency").assertIsDisplayed()
        composeTestRule.onNodeWithText("Exact 24 gtt/min · 60 gtt/mL").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("drip_preset_norepi county").assertDoesNotExist()

        // Also test quick switching back to County EMS right from the main screen header pill
        composeTestRule.onNodeWithTag("header_profile_selector").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_picker_item_county ems").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            composeTestRule.onAllNodesWithTag("drip_preset_norepi county").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Exact 6 gtt/min · 15 gtt/mL").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun colorSchemeSwitcherInSettingsUpdatesPaletteAndShiftMode() {
        composeTestRule.setContent {
            MedicCalcApp()
        }
        dismissStartupDisclaimer()

        composeTestRule.onNodeWithTag("action_settings").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("EMS Classic · Night Shift").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_theme_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("appearance_mode_Daylight").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("appearance_scheme_monochrome").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("appearance_dialog_done").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Monochrome Ink · Daylight").assertIsDisplayed()

        // Switch via the quick appearance card to Field Olive + Night Shift
        composeTestRule.onNodeWithTag("settings_appearance_card").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("appearance_mode_Night Shift").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("appearance_scheme_field_olive").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("appearance_dialog_done").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Field Olive · Night Shift").assertIsDisplayed()
    }

    @Test
    fun startupDisclaimerNeverShowCheckboxMarksDisclaimerAcceptedAndShowsDonateButtonInSettings() {
        composeTestRule.setContent {
            MedicCalcApp()
        }
        composeTestRule.waitForIdle()

        // Startup disclaimer appears on first launch
        composeTestRule.onNodeWithTag("startup_disclaimer_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("disclaimer_never_show_checkbox").performClick()
        composeTestRule.onNodeWithTag("disclaimer_accept_button").performClick()
        composeTestRule.waitForIdle()

        // Open Settings and verify Disclaimer Accepted and PayPal Donate button are displayed
        composeTestRule.onNodeWithTag("action_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_disclaimer_status").assertIsDisplayed()
        composeTestRule.onNodeWithText("Disclaimer Accepted").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_donate_button").assertIsDisplayed()
        composeTestRule.onNodeWithText("PayPal Donate").assertIsDisplayed()
    }
}
