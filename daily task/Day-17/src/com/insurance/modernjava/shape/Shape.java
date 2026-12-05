package com.insurance.modernjava.shape;

/**
 * Sealed Shape hierarchy permitting only Circle, Rectangle, and Triangle records.
 */
public sealed interface Shape permits Circle, Rectangle, Triangle {
}
