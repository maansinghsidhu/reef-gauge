# ReefGauge — Complete Button, Feature & Screen Audit Matrix

- **App Package**: `io.appfactory.reefgauge`
- **Architecture**: Native Kotlin + Jetpack Compose + Material 3 (`foss` & `play` dual flavors)
- **Audit Scope**: Every navigation route, screen, top-bar action, FAB, button, toggle, chip, input, dialog, bottom sheet, and native Android superpower.

## 1. Global Chrome & Navigation

| Screen / Component | Control / Element (`testTag` / ID) | Expected Real Function | Code Status |
|---|---|---|---|
| Top App Bar | Title (`ReefGauge` / `ReefGauge PRO`) | Reflects active tier (`FREE` vs `PRO`) in localized string | Verified |
| Bottom Nav Bar | Tab 1: Tank (`nav_dashboard`) | Navigates to `DashboardScreen` | Verified |
| Bottom Nav Bar | Tab 2: Cycle (`nav_calculators`) | Navigates to `CalculatorsScreen` | Verified |
| Bottom Nav Bar | Tab 3: Species (`nav_species`) | Navigates to `SpeciesScreen` | Verified |
| Bottom Nav Bar | Tab 4: Advisor (`nav_advisor`) | Navigates to `AdvisorScreen` | Verified |
| Bottom Nav Bar | Tab 5: Settings (`nav_settings`) | Navigates to `SettingsScreen` | Verified |
| Dashboard FAB | Log Test (`log_test_fab`) | Opens `LogWaterTestSheet` for active tank | Verified |

## 2. Dashboard Screen (`DashboardScreen.kt`)

| Section | Control / Element (`testTag`) | Expected Real Function | Code Status |
|---|---|---|---|
| Onboarding Card | Dismiss (`dismiss_onboarding_button`) | Persists `onboardingDismissed=true` in DataStore & hides card | Verified |
| Onboarding Card | Log Water Test (`onboarding_log_test_button`) | Opens `LogWaterTestSheet` | Fixed (added `testTag`) |
| Tank Switcher | Tank Chip (`tank_chip_<id>`) | Switches active tank in DataStore, refreshes gauge/logs/widget | Fixed (added `testTag`) |
| Tank Switcher | Add Tank / Multi-Tank (Pro) (`add_tank_button`) | Opens `AddTankSheet` if Pro or empty; opens `SubscriptionScreen` if Free | Verified |
| Empty Tank Card | Add Aquarium | Opens `AddTankSheet` when zero tanks exist | Verified |
| Safe-Zone Gauge Card | Delete Tank (`delete_tank_button`) | Opens remove-tank confirmation dialog when `tanks.size > 1` | Fixed (added `testTag`) |
| Delete Tank Dialog | Remove (`confirm_delete_tank_button`) / Cancel (`cancel_delete_tank_button`) | Deletes tank from Room DB & switches active tank | Fixed (added `testTagsAsResourceId` & tags) |
| Safe-Zone Gauge Card | Parameter Chips (`param_chip_<ParameterKind>`) | Switches Gauge + Trend Chart parameter with optional haptic feedback | Verified |
| Safe-Zone Gauge Card | Log First Test (`empty_log_first_test_button`) | Opens `LogWaterTestSheet` when no logs exist | Fixed (added `testTag`) |
| Spike Alert Banner | Alert Banner (`spike_alert_banner`) | Appears when NH3 >= 0.25 ppm, NO2 >= 0.25 ppm, or toxic free NH3 | Fixed (localized via `structuredAlerts`) |
| Maintenance Task Card | Mark Done (`mark_task_done_<id>`) | Updates `lastDoneEpochMs` & `lastWaterChangeEpochMs` in Room + refreshes widget | Fixed (localized seed titles) |
| Maintenance Task Card | Snooze 1d (`snooze_task_<id>`) | Snoozes task by +1 day in Room DB & shows snackbar | Verified |
| Water Test Log Row | Delete Log (`delete_log_button_<id>`) | Opens delete-test confirmation dialog | Fixed (added `testTag`) |
| Delete Log Dialog | Delete (`confirm_delete_log_button`) / Cancel (`cancel_delete_log_button`) | Removes test log from Room DB & updates health score/widget | Fixed (added `testTagsAsResourceId`, localized date & seed notes) |

## 3. Calculators Screen (`CalculatorsScreen.kt`)

| Sub-Tab | Control / Element (`testTag`) | Expected Real Function | Code Status |
|---|---|---|---|
| Sub-Tab Row | Cycle (`calc_tab_cycle`) | Shows `NitrogenCyclePanel` with 3-curve graph & stage assessment | Fixed (localized headlines/guidance) |
| Sub-Tab Row | Volume (`calc_tab_volume`) | Shows `TankVolumeCalculatorPanel` | Verified |
| Sub-Tab Row | Dosing (`calc_tab_dosing`) | Shows Pro gate in Free mode; Dosing + NH3/CO2 calculators in Pro mode | Verified |
| Volume Calculator | Shape Chips (`tank_shape_RECTANGULAR`, `BOWFRONT`, `CYLINDER`) | Changes geometry formula & toggles Bow / Width/Diameter fields | Fixed (added `testTag`) |
| Volume Calculator | Dimension Fields (`input_length_cm`, `input_width_cm`, `input_height_cm`, `input_bow_cm`, `input_substrate_cm`, `input_hardscape_pct`, `input_wc_pct`) | Live-computes Gross L, Substrate L, Net Water L, US Gallons, Water Change L/gal | Fixed (added `testTag`s) |
| Dosing Pro Gate | Explore Pro Plan (`enable_pro_preview_inline_button`) | Opens `SubscriptionScreen` | Verified |
| Dosing Calculator | Method Chips (`dosing_method_ESTIMATIVE_INDEX`, `PPS_PRO`, `REEF_TWO_PART`) | Switches schedule & toggles Reef Ca/Alk/Mg inputs | Fixed (localized all schedules & converted to `FlowRow` so all 3 chips stay visible) |
| Dosing Calculator | Volume & Reef Target Inputs (`dosing_volume_input`, `dosing_cur_*`, `dosing_tgt_*`) | Live-computes safe multi-day split schedules | Fixed (added `testTag`s) |
| NH3 & CO2 Card | Chemistry Inputs (`nh3_tan_input`, `nh3_ph_input`, `nh3_temp_input`, `nh3_kh_input`) | Live-computes Emerson free NH3 fraction/status & CO2 drop-checker color/ppm | Fixed (added `testTag`s & localized summaries) |

## 4. Species Screen (`SpeciesScreen.kt`)

| Section | Control / Element (`testTag`) | Expected Real Function | Code Status |
|---|---|---|---|
| Compatibility Matrix | Pro Gate (`enable_pro_preview_inline_button`) / Matrix (`compatibility_matrix_card`) | Evaluates water type, reef safety, min tank size, temp/pH overlap & aggression | Fixed (localized summaries & issues) |
| Search Bar | Search Input (`species_search_input`) + Clear (`species_search_clear_button`) | Filters 84+ species catalog live; clear icon resets query | Fixed (added clear button) |
| Water Filters | Chips (`species_filter_ALL`, `FRESHWATER`, `MARINE`, `BRACKISH`) | Filters species list by water type | Verified |
| Species Card | Stock / Stocked (`species_stock_button_<id>`) | Adds/removes species in Room `TankStockItem` & updates compatibility score | Fixed (added `testTag`) |

## 5. Advisor Screen (`AdvisorScreen.kt`)

| Section | Control / Element (`testTag`) | Expected Real Function | Code Status |
|---|---|---|---|
| Advisor Pro Gate | Explore Pro Plan (`enable_pro_preview_inline_button`) | Opens `SubscriptionScreen` when in Free tier | Verified |
| Analyze Action | Analyze Chemistry (`run_advisor_button`) | Runs Offline Heuristic (FOSS) or Gemini/Fallback (Play) & displays `AdvisorReportCard` | Fixed (localized engine output & provider label) |
| Exports Card | PDF Report (`export_pdf_button`) | Generates local PDF via `PdfDocument`, saves to cache & launches Sharesheet | Verified |
| Exports Card | CSV Log (`export_csv_button`) | Generates local CSV water history, saves to cache & launches Sharesheet | Verified |

## 6. Settings, Subscription, Auth & Modals (`SettingsScreen.kt`, `SubscriptionScreen.kt`, `AuthScreen.kt`, `AquariumSheets.kt`, `SettingsLegalSheets.kt`)

| Screen / Dialog | Control / Element (`testTag`) | Expected Real Function | Code Status |
|---|---|---|---|
| Account Card (FOSS) | Offline Local Mode Card (`account_sync_card`) | Displays offline FOSS status with zero trackers/accounts | Verified |
| Account Card (Play) | Sign In (`settings_sign_in_button`), Sync Now (`settings_sync_now_button`), Log Out (`settings_logout_button`), Delete (`settings_delete_account_button`) | Opens `AuthScreen`, triggers Firestore/preview sync, 2-step delete with re-auth | Verified |
| Subscription Card | Manage Plan & Pro Features (`open_subscription_button`) | Opens `SubscriptionScreen` | Verified |
| Subscription Screen | Plan Cards (`plan_card_monthly`, `plan_card_yearly`, `plan_card_lifetime`), Unlock (`sub_unlock_pro_button`), Switch Free (`sub_switch_free_button`), Restore (`sub_restore_button`), Play Store (`sub_manage_play_button`), Back (`subscription_back_button`), Terms (`sub_terms_button`), Privacy (`sub_privacy_button`) | Selects billing option, activates Pro Preview or Play Billing flow, restores, opens legal sheets or returns | Fixed (text wrapping & duplicate snackbar race) |
| Preferences Card | Fahrenheit (`unit_fahrenheit_switch`), Gallons (`unit_gallons_switch`), Haptics (`haptics_switch`), Dynamic Color (`dynamic_color_switch`) | Persists preferences in DataStore & updates dashboard units/haptics/theme live | Verified |
| Preferences Card | Theme Mode (`theme_mode_SYSTEM`, `theme_mode_LIGHT`, `theme_mode_DARK`) | Switches light/dark/system theme immediately | Fixed (added `testTag`s) |
| Language Card | Language Picker (`settings_language_card`) -> `language_option_<tag>` / `cancel_language_button` | Sets per-app locale via `LocaleManager` (API 33+) or `SharedPreferences` + recreate | Fixed (added `testTag`s & `testTagsAsResourceId`) |
| Data & Privacy Card | Export JSON (`export_backup_button`) | Exports full Room backup JSON & launches Sharesheet | Fixed (maxLines=2 for DE/FR) |
| Data & Privacy Card | Restore JSON (`restore_backup_button`) -> `RestoreBackupDialog` (`restore_json_input`, `confirm_restore_button`, `cancel_restore_button`) | Decodes & restores tanks/tests/tasks/stock transactionally | Fixed (added `testTag`s & `testTagsAsResourceId`) |
| Data & Privacy Card | Preview Water-Change Reminder (`test_notification_button`) | Requests `POST_NOTIFICATIONS` if needed on API 33+, posts notification with `Mark Done` / `Snooze 1d` actions | Fixed (added runtime permission launcher) |
| Data & Privacy Card | Clear Export Cache (`clear_cache_button`) -> `ClearCacheConfirmDialog` (`confirm_clear_cache_button`, `cancel_clear_cache_button`) | Clears cached PDF/CSV/JSON share files & reports count | Fixed (added `testTagsAsResourceId`) |
| Data & Privacy Card | Privacy Policy (`privacy_policy_button`) & Terms (`terms_of_service_button`) -> `LegalDocumentSheet` (`legal_sheet`, `legal_sheet_close_button`) | Opens localized modal legal sheet | Fixed (maxLines=2, added `testTag`s) |
| About & Growth Card | Rate (`rate_app_button`), Share (`share_app_button`), Feedback (`feedback_button`), Licenses (`licenses_button`) | Opens Play/browser, Sharesheet, email client, or Licenses sheet with snackbar fallback if no handler app exists | Fixed (added snackbar fallback on `ActivityNotFoundException`) |
| Developer Preview | Show/Hide (`developer_preview_toggle`), Free (`tier_toggle_free`), Pro (`tier_toggle_pro`) | Expands/collapses debug preview switcher & toggles `AppTier` | Verified |
| Auth Screen (Play) | Back (`auth_back_button`), Continue Offline (`auth_continue_offline`, `auth_not_now_button`), Google (`auth_google_button`), Tabs (`auth_mode_signin`, `auth_mode_signup`), Inputs (`auth_name_input`, `auth_email_input`, `auth_password_input`), Toggle PW (`auth_toggle_password`), Forgot PW (`auth_forgot_password`), Submit (`auth_submit_button`) | Authenticates via Google Credential Manager or Email/Password or Local Preview fallback | Fixed (RTL emblem padding & dialog semantics) |
| Log Water Test Sheet | Inputs (`input_nh3`, `input_no2`, `input_no3`, `input_ph`, `input_kh`, `input_gh`, `input_temp`, `input_notes`), Marine fields, Cancel (`sheet_cancel_button`), Save (`save_water_test_button`) | Saves new `WaterTestLog` to Room DB & updates gauge/alerts/widget | Verified |
| Add Tank Sheet | Name (`input_tank_name`), Type (`tank_type_<TankType>`), Volume (`input_tank_volume`), WC% (`input_tank_wc_pct`), Interval (`input_tank_interval_d`), Cancel (`sheet_cancel_button`), Create (`save_tank_button`) | Creates new `TankProfile` + default WC task in Room DB & selects it | Fixed (added `testTag`s & converted preset chips to `FlowRow` so all 8 tank types are visible) |
| Navigation & Overlays | Auth / Subscription Back + Consecutive Snackbars (`AppRootScreenHost`) | Preserves active tab/calculator state via `SaveableStateProvider` and replaces stale snackbars immediately | Fixed (added `rememberSaveableStateHolder` & `currentSnackbarData?.dismiss()`) |

## 7. Native Android Superpowers

| Superpower | Class / Resource | Verification |
|---|---|---|
| Glance Home-Screen Widget | `TankHealthWidget` / `TankHealthWidgetReceiver` (`tank_health_widget_info.xml`) | Reads active tank health score, readout & next WC from Room + DataStore; refreshed async on every mutation |
| Notification Quick Actions | `MaintenanceNotificationHelper` + `MaintenanceActionReceiver` | Posts high-priority reminder with `Mark Water Change Done` and `Snooze 1d` broadcast actions |
| App Shortcuts | `res/xml/shortcuts.xml` + `MainActivity` `ShortcutHandlerEffect` | `ACTION_LOG_TEST` opens Log sheet on Dashboard; `ACTION_DOSING_CALC` opens Dosing sub-tab |
