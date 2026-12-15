<div align="center">
<img src="app/src/main/icon.png" alt="Data Tracker app icon">

# Data Tracker
Monitor your mobile data and Wi-Fi usage in one place.

<br>

[![Platform](https://img.shields.io/badge/platform-Android-green.svg)](https://github.com/InLem/DataTracker)
[![License](https://img.shields.io/badge/license-GPL3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0.en.html)

</div>

> This repository is an actively maintained fork of Data Tracker. It preserves the original app and documents independent improvements maintained by InLem.

## Features

- Track daily data usage.
- View data usage statistics by app.
- Review usage over different time periods (last month, this year, all time, and more).
- Monitor both mobile data and Wi-Fi usage.
- View weekly data usage.
- Use the original Data Tracker widget and notification.
- Receive data usage alerts.
- Customize the mobile data reset time.
- Run network diagnostics.
- Monitor live network speed.
- Track app usage time.
- No ads or in-app purchases.
- Lightweight and open source.

## Additional feature in this fork

### Independent Daily Quota Widget

The independent Daily Quota Widget displays two usage periods at the same time:

- **Today's usage** — tracks data consumed during the current day.
- **Billing-cycle usage** — tracks data consumed during the current billing period.

The two counters are tracked independently. The new widget is separate from the original Data Tracker widget, so the original widget and its behavior remain unchanged.

**Implementation status:** The widget implementation is currently maintained on the [`feature/widget-dual-quota` branch](https://github.com/InLem/DataTracker/tree/feature/widget-dual-quota) and is included in APK releases built from that branch. It has not yet been merged into `main`.

#### Adding the widget

On your Android home screen, open the widget picker and add **Daily Quota Widget**.

![Widget setup guide](https://raw.githubusercontent.com/InLem/DataTracker/main/Image/Add%20Widgets.jpg)

## Installation

Download the latest APK from the [GitHub Releases](https://github.com/InLem/DataTracker/releases/latest) page.

You can also install and track future updates with [Obtainium](https://github.com/ImranR98/Obtainium), using this repository:
`https://github.com/InLem/DataTracker`

## Changelog

See [GitHub Releases](https://github.com/InLem/DataTracker/releases) for build downloads and release notes.

## Project origin and modifications

This is a fork of [Sergey842248/DataTracker](https://github.com/Sergey842248/DataTracker), based on [itsdrnoob/DataMonitor](https://github.com/itsdrnoob/DataMonitor). The original authors' notices are retained. Fork-specific changes maintained by **InLem** are documented in [MODIFICATIONS.md](MODIFICATIONS.md).

## Support

If you find the app useful, please consider starring or forking this repository. Bug reports and feature suggestions are welcome through [GitHub Issues](https://github.com/InLem/DataTracker/issues).

## License

This project is distributed under the [GNU GPL-3.0 license](LICENSE). See [MODIFICATIONS.md](MODIFICATIONS.md) for project provenance and information about matching source code for releases.
