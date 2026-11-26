Here is a set of Markdown-formatted instructions and logical rules to differentiate and categorize your node types based on their JSON properties.

---

# Node Categorization & Differentiation Guide

Use the following schema rules to parse incoming JSON responses and assign nodes to their correct functional categories.

## 1. Quick Classification Criteria

| Attribute | **AirGradien** Node | **TrapGradien** Node |
| --- | --- | --- |
| **`type` Key** | `"AirGradien"` | `"TrapGradien"` |
| **Primary Role** | Telemetry & Mobility Monitoring | Interactive Air Purification & Control |
| **Field Count (`config`)** | 12 Fields (`field1` – `field12`) | 8 Fields (`field1` – `field8`) |
| **Data Format (Scales/Thresholds)** | Standard Integers/Floats (e.g., `"min": 0`) | String-wrapped Numbers (e.g., `"min": "0"`) |
| **Control Support (`buttons`)** | `false` (Always empty array `"[]"`) | `true` (Contains actionable commands/inputs) |
| **Movement Tracking** | `true` (GPS, Speed, Altitude fields) | `false` (Static location) |

---

## 2. Categorization Rules

### Category A: Mobile Tracking Nodes (`type: "AirGradien"`)

Classify a response under **Mobile Tracking Nodes** if the payload matches the following logic:

* **Type Identifier:** `type == "AirGradien"`
* **Key Indicators:**
* Contains location and movement metrics in `config`: `Longitude`, `Latitude`, `Altitude`, `Ground Speed`.
* Contains power diagnostics: `Battery`.
* Config JSON includes internal field counters: `"numField": 12, "numString": 0`.


* **Behavior:** Read-only device. Array attributes (`buttons`, `issues`, `commands`) are typically empty or strictly observational.

---

### Category B: Interactive Purification Nodes (`type: "TrapGradien"`)

Classify a response under **Interactive Purification Nodes** if the payload matches the following logic:

* **Type Identifier:** `type == "TrapGradien"`
* **Key Indicators:**
* `field1` is configured as **Purification Status** (Levels `0` to `4`).
* `buttons` key is **non-empty** and contains controllable actions (e.g., `PURI_ON`, `PURI_OFF`, `ION_ON`, `SAMP_TIME`).
* `commands` key tracks command execution history.


* **Behavior:** Read-Write / Control device. Supports active state toggles, configuration updates, and issue diagnostics.

---

## 3. Parsing Decision Flowchart

When evaluating an incoming JSON object programmatically or manually:

1. **Check `type` property:**
* If `"AirGradien"` $\rightarrow$ Assign to **Mobile Telemetry**.
* If `"TrapGradien"` $\rightarrow$ Assign to **Purification Controller**.


2. **Fallback Verification (if `type` is missing or ambiguous):**
* Does `buttons` contain entries?
* **Yes** $\rightarrow$ **Control Node**
* **No** $\rightarrow$ **Passive Monitoring Node**


* Does parsed `config` contain `Ground Speed` or `Latitude`?
* **Yes** $\rightarrow$ **Mobile Node**
* **No** $\rightarrow$ **Stationary Node**