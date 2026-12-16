# ScreenSense v0.8 (usage types explorer, professional comparisons, calibration, minimal branded reports, day comparison, dashboard, usage personality, Export Center)
Kotlin, Jetpack Compose, Hilt, Room, DataStore, WorkManager. minSdk 29.

## Build
1. Open this folder in Android Studio (Ladybug or newer, JDK 17). Let Gradle sync (versions in build files can be bumped).
2. Run unit tests: `./gradlew :app:testDebugUnitTest` (or right-click `SessionBuilderTest`).
3. Install: connect a device and press Run, or `./gradlew :app:installDebug`; APK: `app/build/outputs/apk/debug/`.
4. Grant Usage Access in the app's setup screen. Use the phone for a bit, then tap "Refresh now".

## Included
Onboarding, permission setup, UsageStatsManager collector, pure session builder, Room schema (all 6 entities), periodic WorkManager collection, minimal Home screen using real DB data.

## Notes
- Durations stored in milliseconds. Sessions inferred (midnight cut, missing events, still running) have `isEstimated = true`.
- Collection runs periodically (>=15 min system floor, 30 min here), not in real time; Android keeps only ~7-10 days of events, so history before install is limited.
- No boot receiver: WorkManager reschedules itself after reboot.
- Single Gradle module with clean package layers (core/data/domain/di/worker/presentation); split into modules later if wanted.
- Not yet built or run on a device in my environment: expect small Gradle/version fixes on first sync.

## v0.2 changes (Phase 2: onboarding and permissions)
- Swipeable 3-page onboarding with animated indicator and Skip.
- Permission screen: "what we read / never read" disclosure, Usage Access (required) and Notifications (optional, shown on Android 13+ only) as separate status cards.
- Notification flow: first tap shows the system dialog; after a denial it opens the app's notification settings (the system will not re-prompt).
- Permission state is re-checked every time the app returns to the foreground, on the permission screen and on Home. If Usage Access is revoked later, Home sends the user back to setup.
- Notification channels (reminders, focus) are created at startup for later phases.
- UI tests: `./gradlew :app:connectedDebugAndroidTest` (needs a device/emulator). Screens are stateless composables so they are testable without Hilt.
- A boot receiver is still not needed: WorkManager restores its schedule after reboot.

## v0.3: Export Center (all formats)
Open Home > "Export reports". Choose a period, one or more formats, data sections and options, then Preview or Generate.

| Format | File(s) | Notes |
|---|---|---|
| PDF | `ScreenSense_Report_<tag>.pdf` | A4, printable light theme, tables and bar charts (Android PdfDocument) |
| Excel | `ScreenSense_Analytics_<tag>.xlsx` | Sheets: Dashboard Summary, Daily Usage, Application Analytics, Usage Sessions, Hourly Statistics, Weekly Reports, Monthly Reports, Insights (+ Productivity). Styled header, frozen row, filters, typed cells, SUM totals. No charts inside the workbook. |
| CSV | `ScreenSense_Usage/Daily/Hourly/Sessions/Categories/History/Insights/Summary_<tag>.csv` | UTF-8 (BOM), snake_case headers, durations in seconds, shares in percent |
| JSON | `ScreenSense_Data_<tag>.json` | Spec structure with real values; durations in seconds, ISO-8601 timestamps |
| HTML | `ScreenSense_Report_<tag>.html` | Standalone, responsive, light/dark, inline SVG charts, no external requests |
| Markdown | `ScreenSense_Report_<tag>.md` | Tables for Obsidian; unicode bar charts |
| TXT | `ScreenSense_Report_<tag>.txt` | Aligned columns, ASCII bars |

`<tag>` is the export date, or `start_to_end` for a custom range. Existing files are never overwritten (`_2`, `_3`, ... is added).
Every file is validated after writing (PDF header, XLSX structure, JSON parse, CSV header, HTML end tag, ZIP). Failures are shown, not hidden.
Optional ZIP bundle. Open / Share (FileProvider + Sharesheet) / Save as (ACTION_CREATE_DOCUMENT) / Save all to folder (ACTION_OPEN_DOCUMENT_TREE). No storage permissions are requested.
Export History keeps name, format, date, period, size and status; Open, Share, Regenerate, Delete. Delete removes the app's private copy only; copies you saved elsewhere are not touched, and the app says so.

### Design notes
- Excel is written by a small built-in writer (no Apache POI) because POI is heavy and unreliable on Android; this also keeps memory low.
- PDF/HTML/MD/TXT show at most 25 apps and 62 days; the notes tell you to use CSV/JSON/Excel for the full lists. Raw sessions are only in CSV/JSON/XLSX (capped at 1,000,000 rows in Excel).
- Insights are deterministic and only state numbers present in the data (no causal claims, no comparison without previous-period data).
- DB is now version 2 with `MIGRATION_1_2` (adds `export_record`).
- Not included yet: app icons inside exports, Export Center links from History/Settings (those screens come in later phases; it is reachable from Home).
- Tests: `./gradlew :app:testDebugUnitTest` (ExportTest: hourly split, aggregation, insights, CSV/JSON/XLSX/HTML/MD/TXT, validators). `connectedDebugAndroidTest` adds PdfExportTest.

## v0.4: Logo, dashboard, usage personality
- **Logo:** adaptive launcher icon (`res/drawable/ic_launcher_foreground.xml`, themed-icon ready), in-app `ScreenSenseLogo` composable, master art in `branding/` (SVG + 1024px PNG). A purple usage ring, a teal accent arc and a white "sense" dot.
- **Dashboard (Home):** period chips (Today, Yesterday, Last 7, Last 30), total with change vs previous period, productive / distracting, most used app, opens, insights, hourly bar chart, app donut, daily trend, top apps. Charts are drawn with Compose Canvas from real database records (no chart library), with accessibility descriptions.
- **Usage personality:** `persona/PersonaEngine` (pure Kotlin, unit-tested) labels your last 30 days as one of 10 types (Night Owl, Social Butterfly, Focused Builder, Quick Checker, Binge Streamer, Gamer, Explorer, Minimalist, Marathoner, Balanced Navigator), with a match %, a secondary type, six behavior traits (Sociability, Focus, Checking habit, Night-owl tendency, Exploration, Routine) each scored 0-100 **with the evidence behind it**, a "what this can mean" note, a small experiment to try, and fun facts (open cadence, busiest part of day, loyal app, longest session, weekend vs weekday, a labelled projection).
- **Honesty rules:** confidence (Low / Medium / High) depends on days of data; traits that cannot be measured show "n/a"; the card always carries a disclaimer that this is a playful usage-based reflection, not a psychological test or diagnosis. Nothing leaves the device.
- Tests: `PersonaTest` (night owl, social, gamer, confidence, bounds, evidence).

## v0.5: Today vs yesterday, minimal branded UI
- **Day comparison** (`compare/DayCompare`, pure + unit-tested): headline is **today so far vs yesterday at the same time of day** (fair, because today is unfinished), plus today vs all of yesterday and yesterday vs the day before. Percentages are hidden when the base day has under 1 minute, and the like-for-like figure waits until 15 minutes after midnight. Sessions that cross midnight are split between the two days. Less time shows in teal, more in amber (never alarming red). The comparison is always based on the last three days, whatever period tab is selected.
- **Minimal redesign:** one quiet type scale (light display numerals, medium titles, small tracked labels), text tabs with a short brand underline instead of chips, hairline dividers instead of cards, a single filled surface (the usage type), thinner charts, no decorative emoji except the usage-type glyph. Logo + wordmark in the header and on the permission screen.
- Export Center / History keep their existing layout (they pick up the new typography and colors).

## v0.6: Minimal, stylish reports in every format
One shared design language (the same as the dashboard): brand ring, a single large light number, a quiet row of figures, hairline rules, no boxes or fills.
- **PDF:** A4, white page, ring mark + wordmark, 50pt light "Screen time" number, small tracked-out section labels, hairline tables (right-aligned numerals), thin purple bars, page number footer.
- **HTML:** one centered 720px column, system font stack, light/dark via `prefers-color-scheme`, print styles, thin SVG bars, inline ring mark. Still a single offline file with no external assets.
- **Markdown:** `#` title, italic period, bold hero number, a one-row figures table, `---` between sections, `━` bars in a code block (reads well in Obsidian).
- **TXT:** same order with uppercase labels, thin rules and aligned columns.
- **Excel:** no fill colors or gridlines; grey small-caps header with a hairline, bold total row with a top hairline. Still filterable with a frozen header row.
- **Simpler content:** documents now show 15 apps / 45 days, plain-word comparison ("12% less per day than the previous period"), and only the columns people read (name, category, time, share, opens). Package names, timestamps and per-session data remain in CSV, JSON and Excel, which are data formats and are not styled.

## v0.7: Calibration
Found from a real device screenshot: "2327%" (4 min yesterday by 8:38 AM vs 1h52m today) and "Pie Launcher 42m, 280 opens, every 1 min".
- **Fair percentages:** a percentage needs a base of 10+ minutes and (for like-for-like) at least an hour of the day. Otherwise the app shows the plain difference ("▲ 1h 48m vs yesterday at this time") and says why. Jumps of 4x or more read as multiples ("▲ 4.2×"). First hour of the day: "Too early to compare".
- **Calibrate screen** (Home > "Numbers look off? Calibrate"): every app from the last 7 days with total, sessions and average length, and a switch for "counts as screen time". Switching recalculates the entire stored history, and can be undone.
- **Auto exclusions:** home launchers, keyboards and system UI start excluded (user choices always win).
- **Helper detection:** apps with 100+ sessions per active day averaging under 15 s are flagged as likely overlay / gesture helpers ("may be inflating your numbers"). They are suggested, never excluded silently.
- **How it stays correct:** all sessions are now stored; per-app, daily, hourly, persona, comparison and export data are all built with the same filter. DB is version 3 (`MIGRATION_2_3`).
- Dashboard: "opens" replaces the duplicate "sessions" count; the three comparison labels now align.
- Tests: `CalibrationTest` (ignore logic, advisor on the Pie Launcher pattern), `DeltaFormatTest`, new `DayCompareTest` cases for the screenshot scenario.

## v0.8: Professional comparisons, today vs yesterday, usage types explorer
- **Change formatting (`compare/ChangeFormat`)**, used everywhere: signed values with a true minus (+18%, −6.0%), one decimal under 10%, whole numbers from 10%, "0%" under 0.5%, multiples from +300% (×4.2), percentage points (pp) for shares, tabular numerals, and a base of at least 10 minutes / 10 opens before any percentage is shown (otherwise the plain difference, e.g. +1h 48m, with the reason).
- **Today vs yesterday only:** a table of Screen time, App opens, Productive time, Distracting time and Productive share, with Today, Yesterday and Change columns and a plain-English headline. Two bases: **Same time** (both days from 00:00 to now, the fair one) and **Full day** (today so far vs all of yesterday). Colours follow meaning: less screen time or more productive time is teal, the opposite amber.
- **Usage types explorer** (Dashboard > "Explore all types"): all 10 types ranked by your match %, each expandable to show how it is decided, your own numbers behind the score, what it can mean and a small experiment to try.
- Reports use the same formatting (hero note: "+50% per day vs the previous period (1h 30m vs 1h per day)").
- Tests: `ChangeFormatTest`, `DayCompareTest`, `CompareViewTest`, `PersonaTest.everyTypeIsListed...`.
