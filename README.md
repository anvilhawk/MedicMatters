<div align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" width="112" height="112" alt="MedicCalc Icon" />
  <h1>MedicCalc (MedicMatters)</h1>
  <p><strong>100% Offline EMS Calculator, Nursing Calculator &amp; Medical Math Calculator (Med Math) for Android</strong></p>
  <p>
    <a href="https://github.com/anvilhawk/MedicMatters/releases/download/v8.0/MedicCalc-v8.0.apk">
      <img src="https://img.shields.io/badge/Download_APK-v8.0-0284c7?style=for-the-badge&logo=android&logoColor=white" alt="Download MedicCalc v8.0 APK" />
    </a>
    <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/anvilhawk/MedicMatters">
      <img src="https://img.shields.io/badge/Obtainium-Auto--Updates-7c3aed?style=for-the-badge&logo=android&logoColor=white" alt="Add to Obtainium for Auto-Updates" />
    </a>
    <a href="LICENSE">
      <img src="https://img.shields.io/badge/License-MIT-22c55e?style=for-the-badge" alt="MIT License" />
    </a>
  </p>
</div>

**MedicCalc** is a fast, privacy-first, 100% offline **EMS calculator**, **nursing calculator**, and **medical math calculator** (**med math**) built for paramedics, EMTs, flight nurses, ICU/ER nurses, respiratory therapists, and critical care transport teams. It requires zero permissions, zero accounts, and zero internet connectivity.

## Screenshots

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="31%" alt="IV Drip Rate Calculator" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="31%" alt="ABG Blood Gas Interpreter" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/6.png" width="31%" alt="IV Y-Site Compatibility" />
</p>
<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="31%" alt="Oxygen Calc Tank Duration" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="31%" alt="Syringe & Vial Dosing" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5.png" width="31%" alt="Mechanical Ventilator Setup" />
</p>

## Features

- **IV Drip Rate & Infusion Pump Calculator**: Macro- and micro-drip calculations (`gtt/min`, `gtt/15 sec`, `mL/hr`, `sec/drop`) for volume/time infusions and weight-based or fixed-rate medication infusions (`mcg/kg/min`, `mcg/kg/hr`, `mcg/min`, `mg/min`, `mg/hr`, `units/min`, `units/hr`), with visual drip pacing, tap-rate synchronization, and protocol dose range alerts.
- **Oxygen Tank Duration (Oxygen Calc)**: Usable and total oxygen duration (`min` and `L`) for ambulance and transport `D`, `Jumbo D`, `E`, `M`, `G`, and `H/K` cylinders with configurable safe residual PSI.
- **Syringe & Vial Bolus Dosing**: Exact med math draw volumes (`mL`), concentrations, recommended syringe sizes, and vial counts for weight-based (`kg`/`lbs`) and fixed bolus doses.
- **Ideal Body Weight (IBW)**: Devine formula IBW (`ft/in` or `cm`) with lung-protective tidal volume ranges (`6–8 mL/kg`) and one-tap sync to Drip, Syringe, and Ventilator calculators.
- **Glasgow Coma Scale (GCS)**: Eye, Verbal, and Motor scoring (`3–15`) with severity classification and `GCS ≤ 8` airway protection alert.
- **Blood Gas Interpreter (ABG / VBG)**: Arterial and venous blood gas analysis with Winter's compensation, anion gap, delta-delta ratio, `PaO2/FiO2` oxygenation ratio, and preset clinical scenarios.
- **Mechanical Ventilator Assistant**: IBW-based initial setup (`PCV+` / `SIMV+`) across lung-protective, metabolic acidosis, ARDS, obstructive, perfusion-limited shock (`PLV`), TBI/neuro, and pediatric strategies, plus bedside respiratory mechanics troubleshooting (`Cstat`, `Rinsp`, `RCexp`, driving pressure, AutoPEEP).
- **IV Y-Site Compatibility**: Multi-drug compatibility checker across vasopressors, sedatives/RSI agents, cardiac infusions, resuscitation drugs, blood products, and IV carrier fluids.
- **Customizable Agency Profiles**: Local Room SQLite storage for multiple EMS agency or hospital unit profiles, custom medication formularies, and daylight/night-shift themes.

## Download & Install

- **Direct APK Download**: [**MedicCalc-v8.0.apk**](https://github.com/anvilhawk/MedicMatters/releases/download/v8.0/MedicCalc-v8.0.apk)
- **Auto-Updates via Obtainium**: [**One-Tap Add to Obtainium**](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/anvilhawk/MedicMatters) (installs from GitHub Releases and checks for updates automatically)

## Build from Source

Prerequisites: JDK 21 and Android SDK (API 36.1).

```bash
./gradlew assembleDebug
```

To run unit and Robolectric UI tests:

```bash
./gradlew testDebugUnitTest
```

## Clinical Disclaimer

MedicCalc is provided for educational and calculation reference only. It is not medical advice and does not replace clinical judgment, training, or local medical direction protocols. Always independently verify every calculation, medication concentration, drip rate, dose, and ventilator setting against original medication labels and official agency protocols prior to patient care.

## Support

If you find MedicCalc useful, you can support development via [PayPal Donate](https://www.paypal.com/donate/?hosted_button_id=ARDLXUDQG6S82).

## License

Licensed under the [MIT License](LICENSE).
