# TrapGradien JSON Summary

This workspace contains configuration and telemetry data for two device profiles:

- `labp320` — a purification/air-quality monitor (`TrapGradien`)
- `mobile4` — a mobile air-quality sensor (`AirGradien`)

---

## 1. Device Overview

| Device    | Type          | ID | Created             | Updated             | Notes                                         |
|-----------|---------------|---:|---------------------|---------------------|-----------------------------------------------|
| `labp320` | `TrapGradien` | 27 | 2025-12-02 07:03:01 | 2025-12-14 12:26:07 | Purification control + air quality monitoring |
| `mobile4` | `AirGradien`  | 33 | 2026-03-11 05:25:24 | 2026-03-11 05:25:24 | Mobile sensor telemetry with battery and GPS  |

---

## 2. labp320

### Device metadata
From `labp320/labp320.json`:

- Name: `Lab P320`
- Node ID: `b30c7928`
- Node Key: `fe2a6b06`
- Sharing: `private`
- Icon: `TrapGradien.png`

### Configuration summary
From `labp320/config.json`:

The device tracks the following metric groups:

1. `field1`: Purification Status
   - Scale: 0 to 4
   - Labels: `No Purification`, `Ion Added`, `Normal Purification`, `Significant Purification`, `Maximum Purification`

2. `field2`: AQI
   - Scale: 0 to 500
   - Thresholds: Good, Moderate, Unhealthy for Sensitive Groups, Unhealthy, Very Unhealthy, Hazardous

3. `field3`: PM2.5
   - Scale: 0 to 500 µg/m³
   - Thresholds: Good to Hazardous

4. `field4`: PM10
   - Scale: 0 to 600 µg/m³
   - Thresholds: Good to Hazardous

5. `field5`: CO2
   - Scale: 0 to 10000 ppm
   - Thresholds: Fresh Air to Dangerous

6. `field6`: VOC
   - Scale: 0 to 5000 µg/m³

7. `field7`: Temperature
   - Scale: -20°C to 50°C

8. `field8`: Humidity
   - Scale: 0% to 100%

### Buttons and controls
From `labp320/buttons.json`:

- `Start Purification` (`PURI_ON`)
- `Stop Purification` (`PURI_OFF`)
- `Activate Ionizer` (`ION_ON`)
- `Sampling Time (s)` (`SAMP_TIME`, default value `10`)

### Commands log
From `labp320/commands.json`:

- 2025-12-14 12:14:46 — `PURI_ON` — Request
- 2025-12-14 12:14:52 — `SAMP_TIME=2` — Request
- 2025-12-14 12:18:16 — `SAMP_TIME=2` — Request
- 2025-12-14 12:26:07 — `SAMP_TIME=2` — Request

This suggests the device was being actively configured and commanded around a single session.

### Issue log
From `labp320/issues.json`:

- 2025-12-02 23:12:58 — `Low Battery` — `Unresolved`

### Sample readings
From `labp320/read.json`:

The latest captured readings include:

- `field1`: `1` (purification state)
- `field2`: `2` (AQI category index)
- `field3`: `81` (PM2.5)
- `field4`: `86` (PM10)
- `field5`: `603.1` (CO2)
- `field6`: `195` (VOC)
- `field7`: `30.27` (temperature °C)
- `field8`: `62.04` (humidity %)

These values were recorded on 2026-03-11 between 00:52:47 and 00:53:10.

---

## 3. mobile4

### Device metadata
From `mobile4/mobile4.json`:

- Name: `Mobile 4`
- Node ID: `cdec7b39`
- Node Key: `316d3940`
- Sharing: `private`
- Icon: `AirGradien.png`

### Configuration summary
From `mobile4/config.json`:

The device includes these telemetry channels:

1. `field1`: AQI
   - Scale: 0 to 500
   - Thresholds from Good to Hazardous

2. `field2`: PM2.5
   - Scale: 0 to 500 µg/m³

3. `field3`: PM10
   - Scale: 0 to 600 µg/m³

4. `field4`: CO2
   - Scale: 0 to 10000 ppm

5. `field5`: VOC
   - Scale: 0 to 5000 µg/m³

6. `field6`: Temperature
   - Scale: -20°C to 50°C

7. `field7`: Humidity
   - Scale: 0% to 100%

8. `field8`: Battery
   - Scale: 0 to 150%
   - Thresholds: Critical, Low, Normal, Good, Full, Charging

9. `field9`: Longitude
   - Scale: -180° to 180°

10. `field10`: Latitude
- Scale: -90° to 90°

11. `field11`: Altitude
- Scale: -100 m to 8000 m

### Controls, issues, commands
From `mobile4` JSON metadata:

- Buttons: empty array (`[]`)
- Issues: empty array (`[]`)
- Commands: empty array (`[]`)

This indicates the device is primarily a sensor platform rather than a control-enabled purifier.

---

## 4. Overall Interpretation

The data set represents two related environmental-monitoring devices:

- `labp320` is a purification-focused station with active command interface, issue tracking, and a few command events.
- `mobile4` is a mobile environmental monitoring station built around AQI, particulate matter, gases, battery status, and location data.

Both devices use a consistent threshold-based alert model for air quality and environmental ranges, but `labp320` adds operational control features and a low-battery issue record.
