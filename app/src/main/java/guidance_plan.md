Android port notes (for later)
Flags: use Jetpack DataStore Preferences (stringSetPreferencesKey("tips_seen")) rather than a Room table — it's the idiomatic equivalent of this key-value use; no schema migration needed. Expose as a Flow<Set<String>> from the repository and collect it in TarotViewModel.
Callout: a GuidanceCallout composable — Surface with border = BorderStroke(1.dp, SoftGold.copy(alpha = .33f)), ✦ Text + message + ✕ IconButton, wrapped in AnimatedVisibility(fadeIn() + slideInVertically()). Place it in MenuScreenDailySpread's Column and in ResultScreen above the card row.
History snackbar: use the SnackbarHostState on the existing Scaffold; launch from the save handler with the same copy.
Replay icon: ✦ as a TopAppBar actions IconButton on the Menu destination.
Keep the same three tip ids (daily, draw, history) so behavior stays identical acr oss platforms.


