# MedicCalc (MedicMatters)

**MedicCalc** is a 100% offline clinical field calculator and reference utility for paramedics, EMTs, flight clinicians, and critical care transport teams.

## Features

- **IV Drip Rate Calculator**: Macro- and micro-drip calculations (`gtt/min`, `gtt/15 sec`, `mL/hr`, `sec/drop`) for volume/time infusions and weight-based or fixed-rate medication infusions, with visual drip pacing, tap-rate synchronization, and protocol dose range alerts.
- **Oxygen Tank Duration**: Usable and total duration (`min` and `L`) for `D`, `Jumbo D`, `E`, `M`, `G`, and `H/K` cylinders with configurable safe residual PSI.
- **Syringe & Vial Dosing**: Exact draw volumes (`mL`), concentrations, recommended syringe sizes, and vial counts for weight-based (`kg`/`lbs`) and fixed bolus doses.
- **Ideal Body Weight (IBW)**: Devine formula IBW (`ft/in` or `cm`) with lung-protective tidal volume ranges (`6–8 mL/kg`) and one-tap sync to Drip, Syringe, and Ventilator calculators.
- **Glasgow Coma Scale (GCS)**: Eye, Verbal, and Motor scoring (`3–15`) with severity classification and `GCS ≤ 8` airway protection alert.
- **Blood Gas Interpreter (ABG / VBG)**: Arterial and venous blood gas analysis with Winter's compensation, anion gap, delta-delta ratio, `PaO2/FiO2` oxygenation ratio, and preset clinical scenarios.
- **Mechanical Ventilator Assistant**: IBW-based initial setup (`PCV+` / `SIMV+`) across lung-protective, metabolic acidosis, ARDS, obstructive, perfusion-limited shock (`PLV`), TBI/neuro, and pediatric strategies, plus bedside respiratory mechanics troubleshooting (`Cstat`, `Rinsp`, `RCexp`, driving pressure, AutoPEEP).
- **IV Y-Site Compatibility**: Multi-drug compatibility checker across vasopressors, sedatives/RSI agents, cardiac infusions, resuscitation drugs, blood products, and IV carrier fluids.
- **Customizable Agency Profiles**: Local Room SQLite storage for multiple EMS agency profiles, custom medication formularies, and daylight/night-shift themes.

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
