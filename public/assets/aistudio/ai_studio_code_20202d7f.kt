val nestedScrollConnection = remember {
  var scrollDeltaAccumulator = 0f
  val thresholdPx = 24f
  object : NestedScrollConnection {
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
      if (!currentAutoHide) {
        if (!isBottomNavVisible) isBottomNavVisible = true
        return Offset.Zero
      }
      if (source == NestedScrollSource.UserInput && available.y != 0f) {
        if ((available.y < 0f && scrollDeltaAccumulator > 0f) ||
            (available.y > 0f && scrollDeltaAccumulator < 0f)
        ) {
          scrollDeltaAccumulator = 0f
        }
        scrollDeltaAccumulator += available.y
        if (scrollDeltaAccumulator < -thresholdPx && isBottomNavVisible) {
          isBottomNavVisible = false
          scrollDeltaAccumulator = 0f
        } else if (scrollDeltaAccumulator > thresholdPx && !isBottomNavVisible) {
          isBottomNavVisible = true
          scrollDeltaAccumulator = 0f
        }
      }
      return Offset.Zero
    }
  }
}