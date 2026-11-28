---
name: "Cloud Gradien"
description: "Clean, modern, light-mode IoT monitoring design system for TrapGradien air purification clusters and nodes."
---

## Overview

Cloud Gradien (*"Just Cloud It!"*) is a mobile-first IoT monitoring system designed for facility operations teams and building managers overseeing TrapGradien air purification units. The interface balances calm environmental clarity with technical precision: generous whitespace, crisp rounded cards (`16px`), soft ambient elevation, and clear semantic status signals let operators scan air quality, cluster health, and live sensor telemetry at a glance.

The visual language is **Clean Technical Minimalism**: a bright, airy light-mode canvas (`#F8F9FF`) paired with crisp white elevated cards (`#FFFFFF`), deep navy typography (`#1E2A38`), and vibrant teal-emerald (`#1ABC9C`) accents for active states and primary brand moments.

## Colors

The palette anchors on **Cloud Teal** (`#1ABC9C`) for brand identity and active controls, paired with **Deep Navy** (`#1E2A38`) for primary text and headers. To guarantee WCAG AA contrast for white text on interactive buttons, `primary` uses a deeper emerald-teal (`#006B58`), while `#1ABC9C` serves as `brand-teal` and `primary-container` for highlights, active indicators, and telemetry accents.

Semantic status colors are reserved strictly for live device and air quality states, always paired with a label or icon:
- **Good (`status-good`):** `#2ECC71` — Optimal air quality and healthy node operation.
- **Normal (`status-normal`):** `#F1C40F` — Moderate levels or routine sync activity.
- **Warning (`status-warning`):** `#E67E22` — Filter replacement due or elevated particulate levels.
- **Critical (`status-critical`):** `#E74C3C` — Offline unit, threshold breach, or urgent fault.

```yaml
colors:
  brand-teal: "#1ABC9C"
  brand-navy: "#1E2A38"
  status-good: "#2ECC71"
  status-normal: "#F1C40F"
  status-warning: "#E67E22"
  status-critical: "#E74C3C"
  status-good-bg: "#EAFBF1"
  status-normal-bg: "#FEF9E7"
  status-warning-bg: "#FDF2E9"
  status-critical-bg: "#FDEDEC"
  light:
    primary: "#006B58"
    on-primary: "#FFFFFF"
    primary-container: "#1ABC9C"
    on-primary-container: "#00382C"
    secondary: "#38675A"
    on-secondary: "#FFFFFF"
    secondary-container: "#B8EAD9"
    on-secondary-container: "#1E4F42"
    tertiary: "#9F402E"
    on-tertiary: "#FFFFFF"
    tertiary-container: "#FA866F"
    on-tertiary-container: "#601306"
    error: "#E74C3C"
    on-error: "#1B1B1B"
    error-container: "#FDEDEC"
    on-error-container: "#93000A"
    background: "#F8F9FF"
    on-background: "#1E2A38"
    surface: "#F8F9FF"
    surface-dim: "#CEDBEE"
    surface-bright: "#FFFFFF"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#EEF4FF"
    surface-container: "#E4EFFF"
    surface-container-high: "#DDE9FC"
    surface-container-highest: "#D7E3F6"
    on-surface: "#1E2A38"
    surface-variant: "#D7E6DF"
    on-surface-variant: "#3C4A45"
    outline: "#6C7A75"
    outline-variant: "#BBCAC3"
    inverse-surface: "#1E2A38"
    inverse-on-surface: "#E9F1FF"
    inverse-primary: "#4EDDBB"
    shadow: "#1E2A38"
    scrim: "#000000"
  dark:
    primary: "#4EDDBB"
    on-primary: "#00382C"
    primary-container: "#1ABC9C"
    on-primary-container: "#00382C"
    secondary: "#9FD1C0"
    on-secondary: "#00382C"
    secondary-container: "#1E4F42"
    on-secondary-container: "#BBEDDC"
    tertiary: "#FFB4A5"
    on-tertiary: "#601306"
    tertiary-container: "#FA866F"
    on-tertiary-container: "#3F0400"
    error: "#FFB4AB"
    on-error: "#690005"
    error-container: "#93000A"
    on-error-container: "#FFDAD6"
    background: "#081421"
    on-background: "#D7E3F6"
    surface: "#081421"
    surface-dim: "#081421"
    surface-bright: "#2E3A49"
    surface-container-lowest: "#030F1C"
    surface-container-low: "#101C2A"
    surface-container: "#14202E"
    surface-container-high: "#1F2B39"
    surface-container-highest: "#2A3644"
    on-surface: "#D7E3F6"
    surface-variant: "#3C4A45"
    on-surface-variant: "#BBCAC3"
    outline: "#85948E"
    outline-variant: "#3C4A45"
    inverse-surface: "#D7E3F6"
    inverse-on-surface: "#1E2A38"
    inverse-primary: "#006B58"
    shadow: "#000000"
    scrim: "#000000"
```

## Typography

**Poppins** is used for display metrics and section headlines to give numerical telemetry and cluster titles a geometric, modern presence. **Inter** is used for all body copy, device metadata, and controls for high legibility on mobile screens. Numeric sensor values (AQI, PM2.5, RPM, percentages) use `tabular-nums` so live updates never cause layout jitter.

```yaml
typography:
  display-lg:
    fontFamily: "Poppins"
    fontSize: 40px
    fontWeight: 700
    lineHeight: 48px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Poppins"
    fontSize: 32px
    fontWeight: 700
    lineHeight: 38px
    letterSpacing: -0.5px
  headline-lg:
    fontFamily: "Poppins"
    fontSize: 28px
    fontWeight: 600
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-md:
    fontFamily: "Poppins"
    fontSize: 22px
    fontWeight: 600
    lineHeight: 28px
    letterSpacing: -0.2px
  title-lg:
    fontFamily: "Poppins"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  title-md:
    fontFamily: "Inter"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Inter"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "Inter"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
    letterSpacing: 0.1px
  label-lg:
    fontFamily: "Inter"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0.1px
  label-md:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.2px
  label-sm:
    fontFamily: "Inter"
    fontSize: 11px
    fontWeight: 600
    lineHeight: 14px
    letterSpacing: 0.3px
```

## Layout & Spacing

Mobile-first **Fluid Grid** optimized for `390px` portrait viewports (Android and iOS friendly) with generous `20px` horizontal page margins (`page-margin`) and `16px` (`gutter-md`) vertical rhythm between cards. Bottom navigation is fixed at the bottom edge with safe-area padding (`80px` content clearance). Scales to a `max-width: 1200px` centered grid on tablet and desktop.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 24px
  gutter-xl: 32px
  page-margin: 20px
  section: 24px
```

## Elevation & Depth

Hierarchy relies on **tonal surface contrast** (`surface` `#F8F9FF` canvas with `surface-container-lowest` `#FFFFFF` cards) paired with **soft ambient shadows** tinted with deep navy (`rgba(30, 42, 56, 0.06)`). Avoid heavy borders or dark drop shadows; cards float lightly above the canvas with subtle `1px` `outline-variant` hairlines only when separating interactive rows.

## Shapes

All primary cards, telemetry widgets, and alert containers use a **`16px` (`rounded-lg`)** corner radius for a friendly, modern hardware-companion feel. Inner badges, chips, and status pills step down to `8px` (`rounded`) or `9999px` (`rounded-full`).

```yaml
rounded:
  sm: 6px
  DEFAULT: 8px
  md: 12px
  lg: 16px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Motion is crisp, purposeful, and understated. Tab switches and filter chips respond in `120ms`, while cards or bottom sheets enter with a smooth deceleration curve. Live sync indicators animate only when actively syncing; static status badges remain still. Honour `prefers-reduced-motion` and animate only `transform` and `opacity`.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 240ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 160ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone of voice:** Clear, reassuring, and technically grounded. Avoid marketing fluff; surface actionable telemetry (e.g., *"Air quality is good across 3 clusters"* rather than *"Breathe easy with next-gen purity"*).
- **Capitalisation:** Sentence case for headings, alert descriptions, and button labels; Title Case only for proper nouns and device/cluster names (e.g., *TrapGradien Pro-04*, *HQ Building A*).
- **Terminology:** Use **Cluster** for a location group, **Node** for an individual TrapGradien unit, **AQI** for Air Quality Index, and **Sync** for telemetry refresh.
- **Numbers & units:** Always include units (`µg/m³`, `RPM`, `m³/h`, `%`) and relative timestamps (`2m ago`, `Live`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
