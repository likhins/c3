# Changelog

All notable changes are listed here. Format based on [Keep a Changelog](https://keepachangelog.com/).

## [0.1.0-beta]

First public beta.

### Added
- **Calculator:** scientific functions (landscape, or the STD | SCI switch), DEG/RAD, history with multi-select delete,
  typed expressions that animate in like One UI, answers that morph between values, scrollable long numbers.
- **Scratchpad ribbon:** pin results, calendar events and clock times as note cards; rename them; they survive restarts.
- **Calendar:** month grid, daily agenda, events with duration and rate/tag, launch a timer or pin hours from an event,
  schedule a ribbon chip as a block, long-press multi-delete (deleting an event also unpins its chip).
- **Clock:** alarms (exact scheduling, full-screen ring, snooze, survive reboot), stopwatch with fastest/slowest lap
  highlighting, timer with a foreground service.
- **Home-screen widget:** next alarm plus quick-launch buttons.
- Swipe between tabs (looping), drag the tab indicator, landscape layouts, haptics, and a hidden easter egg.

### Known limitations
- A running timer or stopwatch is lost if Android kills the app process.
- Aggressive battery optimisation on some phones can delay alarms: set c³ to "Unrestricted".
