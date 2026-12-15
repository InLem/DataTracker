# Project origin, modifications, and licensing

## Project origin

This repository is a fork of [Sergey842248/DataTracker](https://github.com/Sergey842248/DataTracker), which is based on the original [itsdrnoob/DataMonitor](https://github.com/itsdrnoob/DataMonitor) project.

The original authors' copyright and license notices in the inherited source files are retained. This fork does not claim ownership of the upstream application or of third-party components.

## Fork maintenance

- Fork repository: [InLem/DataTracker](https://github.com/InLem/DataTracker)
- Fork maintainer: InLem
- Fork changes documented from: 2026-12-15
- License: GNU General Public License v3.0 (GPL-3.0); see [LICENSE](LICENSE).

## Fork-specific changes

The fork's independent Daily Quota Widget is maintained on the `feature/widget-dual-quota` branch. It displays today's mobile-data usage and current billing-cycle usage separately, without replacing the original Data Tracker widget.

The feature branch also contains the Android build and release workflow used to build and publish signed APKs.

The default `main` branch may not yet contain every change described above. Check the branch and release commit before assuming a feature is present in a particular source snapshot.

## Corresponding source code for releases

Each published APK is built from a specific Git commit. The GitHub Release identifies that commit and has a matching source archive generated from its tag (the **Source code (zip)** and **Source code (tar.gz)** links). The repository also retains the complete source tree and build files for that commit.

When redistributing a modified build, keep the GPL-3.0 license and applicable upstream notices, identify your changes, and provide recipients access to the corresponding complete source code under the GPL-3.0 terms.

## Signing and endorsement

APK signing identifies the party that signed that particular build; it does not transfer ownership of upstream code, change the GPL-3.0 license, or imply endorsement by the upstream authors.
