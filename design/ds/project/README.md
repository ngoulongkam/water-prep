# Water Prep — App Icon

Android adaptive icon for Water Prep, the app that works out how much Biological Enhancer and Water Conditioner to add to a turtle tank.

## Concept
A square glass water tank, filled with water, with a green turtle swimming inside. Bubbles and a wavy surface line say "water treatment" at a glance.

## Layers (108 × 108 dp)
- **Background** — deep teal vertical gradient (`bg-top` → `bg-bottom`).
- **Foreground** — tank, water, bubbles and turtle. All artwork sits inside the 66 dp safe zone so circle, squircle and rounded-square masks never crop it.
- **Monochrome** — single-colour version for Android 13+ themed icons; the turtle and bubbles are cut out of the water.

## Usage
Source files live in the repo's `design/` folder. Import the three SVGs in Android Studio (Vector Asset) and reference them in `mipmap-anydpi-v26/ic_launcher.xml` as `background`, `foreground` and `monochrome`.
