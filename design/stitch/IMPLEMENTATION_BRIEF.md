# RemPing Google Stitch UI Handoff

## Source of truth
The approved Google Stitch export ZIP is named `stitch_remping_premium_reminder_app.zip`. Extract its contents into this folder before UI implementation. Expected references:

- `remping_design_system.md`
- `home_dashboard.html`
- `add_reminder.html`
- `inbox.html`
- `reminder_details.html`
- `people.html`
- `upcoming_timeline.html`
- `settings.html`

These are web-based design reference files, NOT app screens. Translate their layouts and styling into native Kotlin Jetpack Compose. Do not use WebViews.

## Design system snapshot
- Identity: RemPing Editorial Luxury
- Mood: editorial luxury journal + precise modern personal organizer; premium and calm, not generic Material template
- Light canvas: warm ivory `#FCF9F3`
- Main text / hero: deep charcoal `#1C1B18`
- Elevated charcoal: `#2A2824`
- Champagne gold: `#C5A059`, muted gold `#785915`; use sparingly for priority, celebration and selected states—not borders everywhere
- Champagne tint: `#F7F1E3`
- Muted success: `#2A6049`; warning: `#9A5B13`; error: `#BA1A1A`
- Typography in Stitch: Playfair Display for display/headline; Raleway for UI/body; Spline Sans Mono for compact date/metadata. Use bundled/local Android fonts where practical and licensing permits.
- Shape language: restrained 6/10/12/16/24px radii, clear surface tiers, avoid repeated giant pill cards
- Spacing: 4/8/12/16/20px, 28px section spacing, 20px page margin
- Motion: subtle and purposeful, fast state feedback, restrained transitions

## Screens in the export
1. Home Dashboard
2. Add Reminder
3. Inbox
4. Reminder Details
5. People / celebrations
6. Upcoming Timeline
7. Settings

## Implementation rules
1. Inspect the current repository and existing Compose screens before editing.
2. Read the design-system source and all screen references once they are added here.
3. Map each design screen to the existing Compose screen/components; document the mapping.
4. Implement the design faithfully in native Compose, responsive to Android phone widths.
5. Preserve Room/DataStore, reminders, categories, recurrence, parser, voice input, alarms, notifications, completion history, People, snooze/edit/delete and offline-first behaviour.
6. Do not seed demo reminders, add fake authentication/cloud sync, change Room enum compatibility, or remove features to simplify UI.
7. Do not redesign the Stitch layouts arbitrarily. If Android-native adaptation is needed, explain it.
8. Capture device/emulator screenshots if available and compare them to Stitch references. Never claim device QA if no device/emulator was used.
9. Run unit tests and debug/release builds; report actual results and regressions.

## Antigravity task
Treat this folder as the design handoff. First audit the references and produce a screen-to-Compose implementation plan. Then implement in phases: design tokens/components, Home, Add Reminder, Inbox/Details, People/Timeline/Settings, regression testing. Do not begin by changing reminder business logic.
