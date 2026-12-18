object ExpressiveMotion {
  fun <T> spatialFast() =
    spring<T>(dampingRatio = 0.68f, stiffness = Spring.StiffnessMedium)

  fun effectsFast() =
    spring<Color>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)

  fun effectsFloatFast() =
    spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
}