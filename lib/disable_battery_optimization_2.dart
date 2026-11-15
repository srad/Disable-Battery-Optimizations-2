import 'dart:async';

import 'package:flutter/services.dart';

/// Checks and disables Android battery optimizations, including the
/// manufacturer-specific power managers of OEMs such as Xiaomi, Samsung,
/// Huawei, Oppo, Vivo and OnePlus.
///
/// The `show*` methods return `true` once the dialog or settings screen has
/// been shown, not when the user has actually changed the setting. They return
/// `false` if it could not be shown (for example, when no activity is attached).
class DisableBatteryOptimization {
  static const MethodChannel _channel =
      MethodChannel('in.jvapps.disable_battery_optimization');

  /// Shows a dialog with [dialogTitle] and [dialogBody] that guides the user to
  /// the manufacturer's auto-start setting, if the device has one.
  static Future<bool?> showEnableAutoStartSettings(
      String dialogTitle, String dialogBody) async {
    return _channel.invokeMethod<bool>(
        'showEnableAutoStart', <dynamic>[dialogTitle, dialogBody]);
  }

  /// Shows a dialog with [dialogTitle] and [dialogBody] that guides the user to
  /// the manufacturer's own battery optimization setting, if the device has one.
  static Future<bool?> showDisableManufacturerBatteryOptimizationSettings(
      String dialogTitle, String dialogBody) async {
    return _channel.invokeMethod<bool>('showDisableManBatteryOptimization',
        <dynamic>[dialogTitle, dialogBody]);
  }

  /// Opens the system prompt to exclude this app from Android's battery
  /// optimization. Does nothing if the app is already excluded.
  static Future<bool?> showDisableBatteryOptimizationSettings() async {
    return _channel.invokeMethod<bool>('showDisableBatteryOptimization');
  }

  /// Runs the auto-start, manufacturer battery optimization and system battery
  /// optimization steps one after another, skipping the ones that are already
  /// done or not available on this device.
  static Future<bool?> showDisableAllOptimizationsSettings(
      String autoStartTitle,
      String autoStartBody,
      String manBatteryTitle,
      String manBatteryBody) async {
    return _channel.invokeMethod<bool>('disableAllOptimizations', <dynamic>[
      autoStartTitle,
      autoStartBody,
      manBatteryTitle,
      manBatteryBody
    ]);
  }

  /// Whether auto-start is enabled.
  ///
  /// This is `true` when the device has no manufacturer auto-start setting, or
  /// when the user acknowledged the auto-start dialog. The actual OEM setting
  /// cannot be read.
  static Future<bool?> get isAutoStartEnabled async {
    return _channel.invokeMethod<bool>('isAutoStartEnabled');
  }

  /// Whether this app is excluded from Android's battery optimization.
  static Future<bool?> get isBatteryOptimizationDisabled async {
    return _channel.invokeMethod<bool>('isBatteryOptimizationDisabled');
  }

  /// Whether the manufacturer's battery optimization is disabled.
  ///
  /// This is `true` when the device has no such setting, or when the user
  /// acknowledged the dialog. The actual OEM setting cannot be read.
  static Future<bool?> get isManufacturerBatteryOptimizationDisabled async {
    return _channel.invokeMethod<bool>('isManBatteryOptimizationDisabled');
  }

  /// Whether auto-start is enabled and both the system and the manufacturer
  /// battery optimizations are disabled.
  static Future<bool?> get isAllBatteryOptimizationDisabled async {
    return _channel.invokeMethod<bool>('isAllOptimizationsDisabled');
  }
}
