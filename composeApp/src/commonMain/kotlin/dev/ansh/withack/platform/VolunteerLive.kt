package dev.ansh.withack.platform

/**
 * Mark the current device as \"on duty\" / live volunteer.
 * On Android this shows a persistent notification so the user knows they are live
 * and keeps the app ready in the background. On other platforms this is a no-op.
 */
expect fun startVolunteerLiveService()

/**
 * Stop the volunteer \"on duty\" / live state.
 */
expect fun stopVolunteerLiveService()

