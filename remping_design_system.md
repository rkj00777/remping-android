---
name: "RemPing Luminous Glass"
description: "Atmospheric twilight-indigo glassmorphism, frosted pearl tactile cards, and sunlit gold accents for RemPing's gesture-first Android reminder experience."
---

## Overview

RemPing is a modern, glassy, gesture-first personal reminder and life organizer for Android. Inspired by tactile card-deck interfaces and luminous atmospheric glassmorphism, it replaces dense utility lists with a calm, focused Home triage stack, an interactive slide-out side drawer for secondary destinations, and crisp frosted-pearl surfaces floating over a deep twilight-indigo gradient.

## Colors

The palette pairs a deep twilight-indigo atmospheric backdrop (`#232852` to `#4B55A2`) with frosted pearl-white tactile cards (`#F7F8FC`) and a signature sunlit gold accent (`#F2CF49`) for the central quick-add action and priority highlights.

- **Primary (Twilight Indigo):** Anchors active states, primary dark buttons, and high-contrast ink on light glass cards.
- **Secondary (Sunlit Gold):** Reserved for the signature central `+` action button, active countdown badges, and celebration highlights—paired with deep ink (`#191C36`) for crisp contrast.
- **Surfaces:** Frosted pearl (`#F7F8FC`) and translucent glass layers (`surface-container-low` `#EEF1FA`, `surface-container` `#E4E8F5`) create depth without heavy borders.

```yaml
colors:
  twilight-deep: "#1E2246"
  twilight-mid: "#3C458A"
  twilight-soft: "#6570C4"
  sunlit-gold: "#F2CF49"
  on-sunlit-gold: "#191C36"
  pearl: "#F7F8FC"
  glass-border: "#D5DCF2"
  success: "#15803D"
  on-success: "#FFFFFF"
  success-container: "#DCFCE7"
  on-success-container: "#14532D"
  warning: "#B45309"
  on-warning: "#FFFFFF"
  warning-container: "#FEF3C7"
  on-warning-container: "#78350F"
  light:
    primary: "#232852"
    on-primary: "#FFFFFF"
    primary-container: "#3C458A"
    on-primary-container: "#FFFFFF"
    secondary: "#4A549E"
    on-secondary: "#FFFFFF"
    secondary-container: "#E6E9FA"
    on-secondary-container: "#1E2246"
    tertiary: "#85620A"
    on-tertiary: "#FFFFFF"
    tertiary-container: "#FDF3C7"
    on-tertiary-container: "#4D3700"
    error: "#BE123C"
    on-error: "#FFFFFF"
    error-container: "#FFE4E6"
    on-error-container: "#881337"
    background: "#F4F6FC"
    on-background: "#191C36"
    surface: "#F7F8FC"
    surface-dim: "#E3E7F5"
    surface-bright: "#FFFFFF"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#EEF1FA"
    surface-container: "#E4E8F5"
    surface-container-high: "#DAE0F0"
    surface-container-highest: "#CFD6EB"
    on-surface: "#191C36"
    surface-variant: "#E4E8F5"
    on-surface-variant: "#4B506D"
    outline: "#6E7494"
    outline-variant: "#D0D6EA"
    inverse-surface: "#1E2246"
    inverse-on-surface: "#F4F6FC"
    inverse-primary: "#BCC4F7"
    shadow: "#191C36"
    scrim: "#0E1024"
  dark:
    primary: "#BCC4F7"
    on-primary: "#191C36"
    primary-container: "#2C3266"
    on-primary-container: "#EEF1FA"
    secondary: "#F2CF49"
    on-secondary: "#191C36"
    secondary-container: "#4D3700"
    on-secondary-container: "#FDF3C7"
    tertiary: "#9FA8DA"
    on-tertiary: "#191C36"
    tertiary-container: "#2C3266"
    on-tertiary-container: "#EEF1FA"
    error: "#FDA4AF"
    on-error: "#4C0519"
    error-container: "#881337"
    on-error-container: "#FFE4E6"
    background: "#141730"
    on-background: "#F4F6FC"
    surface: "#141730"
    surface-dim: "#101226"
    surface-bright: "#2C3266"
    surface-container-lowest: "#0D0F21"
    surface-container-low: "#1B1F40"
    surface-container: "#232852"
    surface-container-high: "#2E3466"
    surface-container-highest: "#3A417A"
    on-surface: "#F4F6FC"
    surface-variant: "#2E3466"
    on-surface-variant: "#C2C8E3"
    outline: "#8C93B8"
    outline-variant: "#3A417A"
    inverse-surface: "#F4F6FC"
    inverse-on-surface: "#191C36"
    inverse-primary: "#3C458A"
    shadow: "#000000"
    scrim: "#000000"
```

## Typography

RemPing uses **Plus Jakarta Sans** for clean, modern, approachable-yet-confident headlines and UI controls, **Inter** for crisp body copy, and **JetBrains Mono** for tabular countdowns, timestamps, and currency amounts.

```yaml
typography:
  display-lg:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 38px
    fontWeight: 700
    lineHeight: 44px
    letterSpacing: -0.6px
  display-lg-mobile:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.4px
  headline-lg:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 24px
    fontWeight: 700
    lineHeight: 30px
    letterSpacing: -0.3px
  headline-md:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 20px
    fontWeight: 600
    lineHeight: 26px
    letterSpacing: -0.2px
  title-lg:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 17px
    fontWeight: 600
    lineHeight: 23px
    letterSpacing: 0px
  title-md:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 15px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Inter"
    fontSize: 15px
    fontWeight: 400
    lineHeight: 22px
    letterSpacing: 0px
  body-md:
    fontFamily: "Inter"
    fontSize: 13px
    fontWeight: 400
    lineHeight: 19px
    letterSpacing: 0.1px
  label-lg:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 13px
    fontWeight: 600
    lineHeight: 18px
    letterSpacing: 0.1px
  label-sm:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.4px
  mono-lg:
    fontFamily: "JetBrains Mono"
    fontSize: 22px
    fontWeight: 600
    lineHeight: 26px
    letterSpacing: -0.3px
  mono-sm:
    fontFamily: "JetBrains Mono"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.2px
```

## Layout & Spacing

Designed for a 390px-wide Android viewport. Destination screens float over a luminous twilight-indigo gradient with a slide-out glass side drawer for global navigation and a focused 3-slot bottom glass dock (`Home`, central `+` Quick Add, `Inbox`).

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 20px
  section: 24px
  page-margin: 20px
```

## Elevation & Depth

Depth relies on layered translucent glass (`backdrop-blur-xl`), crisp frosted pearl cards (`shadow-2xl` tinted with twilight indigo), and subtle 1px translucent white/indigo rims (`border-white/20`).

## Shapes

Generous, tactile pill and card radii: `28px` (`2xl`) for the centerpiece triage deck cards, `24px` (`xl`) for hero containers and glass docks, `16px` (`lg`) for secondary panels, `12px` (`md`) for inputs, and `full` for action pills.

```yaml
rounded:
  sm: 8px
  DEFAULT: 12px
  md: 14px
  lg: 18px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Smooth, spring-like card deck transitions and glass drawer slides (`260ms` ease-out) paired with crisp `140ms` tap feedback.

```yaml
motion:
  state-change:
    duration: 140ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 260ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 180ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

Warm, direct, and effortless. Short, scannable titles, clear countdowns, and verb-led action pills (`Mark Paid`, `Mark Done`, `Send Wishes`, `Snooze 2h`).
