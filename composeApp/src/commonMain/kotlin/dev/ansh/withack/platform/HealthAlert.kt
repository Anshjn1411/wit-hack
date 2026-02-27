package dev.ansh.withack.platform

/**
 * Starts the health alert flow for abnormal readings.
 *
 * Platform-specific implementation should:
 * - Show a notification asking "Are you OK?"
 * - Give the user a window (e.g. 10 seconds) to acknowledge.
 * - If the user does NOT respond in time, automatically trigger an SOS in the background.
 */
expect fun triggerHealthAlertFlow(heartRate: Int, systolic: Int?, diastolic: Int?)

