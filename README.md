<div align="center>
<img src="app/src/main/icon.png" alt="Data Tracker 應用程式圖示">

# Data Tracker
集中查看行動網路與 Wi-Fi 的流量使用情形。

<br>

[![平台](https://img.shields.io/badge/platform-Android-green.svg)](https://github.com/InLem/DataTracker)
[![授權](https://img.shields.io/badge/license-GPL3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0.en.html)

</div>

> 本專案是 Data Tracker 的持續維護分支（Fork），保留原始應用程式的功能，並由 InLem 維護額外改進項目。

## 原版功能

- 追蹤每日流量使用量。
- 查看各個應用程式的流量統計。
- 查看不同時間區間的流量紀錄（上個月、今年、全部期間等）。
- 同時監控行動網路與 Wi-Fi 流量。
- 查看每週流量使用量。
- 使用原版 Data Tracker 小工具與通知功能。
- 接收流量使用提醒。
- 自訂行動網路流量重置時間。
- 執行網路診斷。
- 即時監控網路速度。
- 追蹤應用程式使用時間。
- 無廣告、無應用程式內購買。
- 輕量化且開放原始碼。

## 此分支新增功能

### 獨立每日流量小工具

新增的「每日流量小工具」可同時顯示兩種不同統計週期的流量：

- **今日用量**：統計當天已使用的流量。
- **帳單週期用量**：統計目前帳單週期內已使用的流量。

兩個數值分別獨立追蹤。新小工具與原版 Data Tracker 小工具完全分開，不會改變或影響原版小工具及其運作方式。

**目前狀態：** 此小工具目前維護於 [feature/widget-dual-quota 分支](https://github.com/InLem/DataTracker/tree/feature/widget-dual-quota)，並包含在該分支建置的 APK 發布版本中；尚未合併至 main 分支。

#### 如何新增小工具

在 Android 手機的主畫面開啟「小工具」選單，找到並新增 **Daily Quota Widget（每日流量小工具）**。

![小工具新增教學](https://raw.githubusercontent.com/InLem/DataTracker/main/Image/Add%20Widgets.jpg)

## 下載與安裝

前往 [GitHub Releases 發布頁面](https://github.com/InLem/DataTracker/releases/latest)下載最新 APK。

也可以使用 [Obtainium](https://github.com/ImranR98/Obtainium) 安裝並追蹤後續更新，來源網址請填入：

**https://github.com/InLem/DataTracker**

## 版本更新紀錄

請前往 [GitHub Releases](https://github.com/InLem/DataTracker/releases) 查看 APK 下載及各版本更新內容。

## 專案來源與修改紀錄

本專案是從 [Sergey842248/DataTracker](https://github.com/Sergey842248/DataTracker) 分支而來，其基礎則源自 [itsdrnoob/DataMonitor](https://github.com/itsdrnoob/DataMonitor)。原作者的著作權聲明均予以保留。由 **InLem** 維護的分支修改內容，請參閱 [MODIFICATIONS.md](MODIFICATIONS.md)。

## 問題回報與支援

如果你覺得這個應用程式實用，歡迎為本專案點選 Star 或建立自己的 Fork。若遇到問題或有功能建議，請至 [GitHub Issues](https://github.com/InLem/DataTracker/issues) 回報。

## 授權條款

本專案採用 [GNU GPL-3.0 授權條款](LICENSE)。關於專案來源、修改紀錄，以及各次發布版本對應的原始碼資訊，請參閱 [MODIFICATIONS.md](MODIFICATIONS.md)。