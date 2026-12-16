package dev.propulsionteam.propulsionsimulated.content.thruster;

import net.minecraft.util.Mth;

final class AtmosphericThrustMath {
    private AtmosphericThrustMath() {
    }

    static double calculateFactor(boolean ionThruster, double airPressure, double strength) {
        double clampedPressure = Mth.clamp(airPressure, 0.0d, 1.0d);
        double clampedStrength = Mth.clamp(strength, 0.0d, 2.0d);

        if (ionThruster) {
            // Ion propulsion suffers strongly in dense air and reaches full output in vacuum.
            double target = Mth.clamp(1.0d - 0.8d * clampedPressure, 0.2d, 1.0d);
            return Mth.clamp(1.0d + (target - 1.0d) * clampedStrength, 0.05d, 5.0d);
        }

        // Chemical/rocket thrusters stay mostly constant and receive a mild vacuum bonus.
        double target = 1.0d + (1.0d - clampedPressure) * 0.15d;
        return Mth.clamp(1.0d + (target - 1.0d) * clampedStrength, 0.05d, 5.0d);
    }
}
