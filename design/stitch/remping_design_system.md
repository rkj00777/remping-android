---
name: "RemPing Editorial Luxury"
description: "Warm ivory, deep charcoal, and restrained champagne gold design system for RemPing, a tactile personal reminder and life organizer Android app."
---

## Overview

RemPing is a personal reminder and life organizer for Android designed with the editorial restraint of a luxury print journal and the precision of modern private-banking software. Rather than looking like a generic Android utility or a stack of identical white cards, RemPing uses warm ivory canvases, deep charcoal hero surfaces, asymmetric editorial proportions, and restrained champagne gold accents to make bills, birthdays, anniversaries, and personal commitments feel calm, intentional, and worth honoring.

## Colors

The palette pairs a warm ivory ground (`#FCF9F3`) with deep charcoal (`#1C1B18`) for high-priority focal surfaces and restrained champagne gold (`#C5A059` / `#785915`) reserved strictly for meaningful highlights, countdowns, and celebration moments.

- **Primary (Deep Charcoal):** Anchors primary actions, hero priority cards, and high-contrast typography.
- **Secondary (Champagne Gold):** Used sparingly for celebration spotlights, active indicators, and subtle metallic accents—never as a border on every card.
- **Surfaces:** Warm alabaster and ivory tonal tiers (`surface`, `surface-container-low`, `surface-container`, `surface-container-high`) create separation without heavy outlines.
- **Status:** Muted forest emerald (`success`), warm amber (`warning`), and deep crimson (`error`) communicate paid, upcoming, or overdue states strictly.

```yaml
colors:
  champagne: "#C5A059"
  champagne-muted: "#E8D9BA"
  champagne-tint: "#F7F1E3"
  charcoal: "#1C1B18"
  charcoal-elevated: "#2A2824"
  ivory: "#FCF9F3"
  success: "#2A6049"
  on-success: "#FFFFFF"
  success-container: "#E2EFE8"
  on-success-container: "#163B2B"
  warning: "#9A5B13"
  on-warning: "#FFFFFF"
  warning-container: "#FBEBD6"
  on-warning-container: "#5C3405"
  light:
    primary: "#1C1B18"
    on-primary: "#FCF9F3"
    primary-container: "#2A2824"
    on-primary-container: "#F3F0EA"
    secondary: "#785915"
    on-secondary: "#FFFFFF"
    secondary-container: "#F5ECD8"
    on-secondary-container: "#5D4200"
    tertiary: "#494740"
    on-tertiary: "#FFFFFF"
    tertiary-container: "#E7E2D8"
    on-tertiary-container: "#1D1C16"
    error: "#BA1A1A"
    on-error: "#FFFFFF"
    error-container: "#FFDAD6"
    on-error-container: "#93000A"
    background: "#FCF9F3"
    on-background: "#1C1C18"
    surface: "#FCF9F3"
    surface-dim: "#DCDAD4"
    surface-bright: "#FCF9F3"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#F6F3ED"
    surface-container: "#F0EEE8"
    surface-container-high: "#EBE8E2"
    surface-container-highest: "#E5E2DC"
    on-surface: "#1C1C18"
    surface-variant: "#E7E2D8"
    on-surface-variant: "#494740"
    outline: "#7A776F"
    outline-variant: "#CAC6BD"
    inverse-surface: "#31312D"
    inverse-on-surface: "#F3F0EA"
    inverse-primary: "#CAC6C1"
    shadow: "#000000"
    scrim: "#000000"
  dark:
    primary: "#E5E2DC"
    on-primary: "#1C1B18"
    primary-container: "#2A2824"
    on-primary-container: "#F3F0EA"
    secondary: "#EAC173"
    on-secondary: "#412D00"
    secondary-container: "#634600"
    on-secondary-container: "#FFDEA4"
    tertiary: "#CAC5C7"
    on-tertiary: "#323032"
    tertiary-container: "#1C1A1C"
    on-tertiary-container: "#E7E1E3"
    error: "#FFB4AB"
    on-error: "#690005"
    error-container: "#93000A"
    on-error-container: "#FFDAD6"
    background: "#131410"
    on-background: "#E5E2DC"
    surface: "#131410"
    surface-dim: "#131410"
    surface-bright: "#3A3935"
    surface-container-lowest: "#0E0E0B"
    surface-container-low: "#1C1C18"
    surface-container: "#20201C"
    surface-container-high: "#2A2A26"
    surface-container-highest: "#353531"
    on-surface: "#E5E2DC"
    surface-variant: "#494740"
    on-surface-variant: "#CAC6BD"
    outline: "#949088"
    outline-variant: "#494740"
    inverse-surface: "#E5E2DC"
    inverse-on-surface: "#31312D"
    inverse-primary: "#605E5A"
    shadow: "#000000"
    scrim: "#000000"
```

## Typography

RemPing uses **Playfair Display** for editorial headlines, greetings, and hero amounts, paired with **Raleway** for crisp, airy UI labels and body copy, and **Spline Sans Mono** for tabular countdowns, dates, and currency figures.

```yaml
typography:
  display-lg:
    fontFamily: "Playfair Display"
    fontSize: 40px
    fontWeight: 600
    lineHeight: 46px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Playfair Display"
    fontSize: 32px
    fontWeight: 600
    lineHeight: 38px
    letterSpacing: -0.4px
  headline-lg:
    fontFamily: "Playfair Display"
    fontSize: 28px
    fontWeight: 600
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-md:
    fontFamily: "Playfair Display"
    fontSize: 22px
    fontWeight: 500
    lineHeight: 28px
    letterSpacing: -0.15px
  title-lg:
    fontFamily: "Raleway"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  title-md:
    fontFamily: "Raleway"
    fontSize: 15px
    fontWeight: 600
    lineHeight: 21px
    letterSpacing: 0.1px
  body-lg:
    fontFamily: "Raleway"
    fontSize: 15px
    fontWeight: 400
    lineHeight: 22px
    letterSpacing: 0.1px
  body-md:
    fontFamily: "Raleway"
    fontSize: 13px
    fontWeight: 400
    lineHeight: 19px
    letterSpacing: 0.15px
  label-lg:
    fontFamily: "Raleway"
    fontSize: 13px
    fontWeight: 600
    lineHeight: 18px
    letterSpacing: 0.3px
  label-sm:
    fontFamily: "Raleway"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 14px
    letterSpacing: 0.8px
  mono-lg:
    fontFamily: "Spline Sans Mono"
    fontSize: 22px
    fontWeight: 500
    lineHeight: 26px
    letterSpacing: -0.3px
  mono-sm:
    fontFamily: "Spline Sans Mono"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.2px
```

## Layout & Spacing

Designed for a 390px-wide modern Android viewport with fluid responsiveness down to 360px narrow screens. Generous asymmetric margins (`20px` outer gutter) and intentional negative space separate sections. Rather than wrapping every item in a card, lists use hairline horizontal dividers and alternating tonal bands (`surface-container-low` vs `surface`) while reserving deep charcoal elevated blocks for the primary hero and active dock.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 20px
  section: 28px
  page-margin: 20px
```

## Elevation & Depth

Depth is achieved primarily through tonal layering (`surface` -> `surface-container-low` -> `surface-container` -> `charcoal`), selective frosted glass (`backdrop-blur-md` on the floating bottom navigation pill and sticky glass headers), and soft warm-tinted ambient shadows (`0 12px 32px -8px rgba(28, 27, 24, 0.14)`) reserved for the Next Priority hero and floating action surfaces. Hairline borders (`outline-variant` at low opacity) are used sparingly for structural dividers, never as gold frames around every card.

## Shapes

Architectural, asymmetric-friendly radii: soft 24px (`xl`) for primary hero blocks and floating navigation pills, 16px (`lg`) for secondary surface bands, 12px (`md`) for compact inputs and tiles, and pill (`full`) for category chips and primary buttons.

```yaml
rounded:
  sm: 6px
  DEFAULT: 10px
  md: 12px
  lg: 16px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Motion is tactile, weighted, and unhurried—evoking heavy paper and precision watchmaking. Micro-interactions (chip selection, toggle switches, button presses) resolve in 140ms, while sheet and view transitions decelerate smoothly over 280ms.

```yaml
motion:
  state-change:
    duration: 140ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 280ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 180ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone:** Calm, assured, editorial, and personal—never robotic or naggy.
- **Capitalisation:** Sentence case for greetings, titles, and actions; uppercase tracked micro-labels (`label-sm`) only for brief section eyebrows or timestamps.
- **Action Labels:** Specific outcome verbs (`Mark Paid`, `Mark Done`, `Send Wishes`, `Snooze 2h`, `Move to Tomorrow`).
- **Numbers & Dates:** Tabular monospace (`Spline Sans Mono`) for all countdowns (`2d 14h`), currency amounts (`$1,850.00`), and due timestamps (`Dec 31 · 09:00`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Chip** → `@components/chip.html` — `chip-action`, `chip-input`, `chip-with-icon`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Toggle** → `@components/toggle.html` — `toggle-standard`, `toggle-label`, `toggle-description`

## Do's and Don'ts

- **Do** alternate between deep charcoal hero surfaces, warm ivory open-canvas lists, and subtle tonal bands to create editorial rhythm.
- **Do** keep champagne gold restrained—use it for key numbers, celebration highlights, and active states.
- **Don't** put gold borders on every card.
- **Don't** use identical white rounded cards throughout the app.
- **Don't** make the design look like a standard Android settings utility or generic Material Design template.
