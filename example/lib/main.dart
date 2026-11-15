import 'package:disable_battery_optimization_2/disable_battery_optimization_2.dart';
import 'package:material_ui/material_ui.dart';

void main() => runApp(const MyApp());

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      theme: ThemeData(colorSchemeSeed: Colors.green),
      home: const HomePage(),
    );
  }
}

class HomePage extends StatelessWidget {
  const HomePage({super.key});

  static const _autoStartTitle = 'Enable Auto Start';
  static const _autoStartBody =
      'Follow the steps and enable the auto start of this app';
  static const _manBatteryTitle =
      'Your device has additional battery optimization';
  static const _manBatteryBody =
      'Follow the steps and disable the optimizations to allow smooth functioning of this app';

  @override
  Widget build(BuildContext context) {
    void show(String message) {
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(SnackBar(content: Text(message)));
    }

    Future<void> check(String label, Future<bool?> query) async {
      final value = await query;
      show('$label: ${value ?? 'unknown'}');
    }

    Widget button(String label, VoidCallback onPressed) => Padding(
          padding: const EdgeInsets.symmetric(vertical: 4),
          child: FilledButton.tonal(onPressed: onPressed, child: Text(label)),
        );

    return Scaffold(
      appBar: AppBar(
        title: const Text('Disable Battery Optimizations Plugin example app'),
      ),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: <Widget>[
          Text('Status', style: Theme.of(context).textTheme.titleMedium),
          button(
            'Is Auto Start Enabled',
            () => check('Auto start enabled',
                DisableBatteryOptimization.isAutoStartEnabled),
          ),
          button(
            'Is Battery optimization disabled',
            () => check('Battery optimization disabled',
                DisableBatteryOptimization.isBatteryOptimizationDisabled),
          ),
          button(
            'Is Manufacturer Battery optimization disabled',
            () => check(
                'Manufacturer battery optimization disabled',
                DisableBatteryOptimization
                    .isManufacturerBatteryOptimizationDisabled),
          ),
          button(
            'Are All Battery optimizations disabled',
            () => check('All battery optimizations disabled',
                DisableBatteryOptimization.isAllBatteryOptimizationDisabled),
          ),
          const SizedBox(height: 16),
          Text('Actions', style: Theme.of(context).textTheme.titleMedium),
          button(
            'Enable Auto Start',
            () => DisableBatteryOptimization.showEnableAutoStartSettings(
                _autoStartTitle, _autoStartBody),
          ),
          button(
            'Disable Battery Optimizations',
            DisableBatteryOptimization.showDisableBatteryOptimizationSettings,
          ),
          button(
            'Disable Manufacturer Battery Optimizations',
            () => DisableBatteryOptimization
                .showDisableManufacturerBatteryOptimizationSettings(
                    _manBatteryTitle, _manBatteryBody),
          ),
          button(
            'Disable all Optimizations',
            () => DisableBatteryOptimization.showDisableAllOptimizationsSettings(
                _autoStartTitle,
                _autoStartBody,
                _manBatteryTitle,
                _manBatteryBody),
          ),
        ],
      ),
    );
  }
}
