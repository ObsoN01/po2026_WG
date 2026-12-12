package racesim.strategy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import racesim.model.Driver;

import static org.junit.jupiter.api.Assertions.*;

class DrivingModeTest {

    @Test
    @DisplayName("Kierowca z wysokim tireManagement niszczy opony wolniej na PUSH niż słabszy kierowca")
    void highTireManagementShouldWearSlowerInPushThanLow() {
        Driver goodMgmt = new Driver("Norris", 4, 88, 95, 78, 86, 88);
        Driver weakMgmt = new Driver("Rookie", 99, 88, 50, 78, 86, 88);

        double multGood = DrivingMode.PUSH.getEffectiveTireWearMultiplier(goodMgmt);
        double multWeak = DrivingMode.PUSH.getEffectiveTireWearMultiplier(weakMgmt);

        assertTrue(multGood < multWeak,
                "Kierowca z wyższym tireManagement powinien mieć mniejszy mnożnik zużycia na PUSH");
    }

    @Test
    @DisplayName("Kierowca z wysokim pace zyskuje więcej czasu na PUSH")
    void highPaceDriverShouldGainMoreTimeOnPush() {
        Driver fastDriver = new Driver("Verstappen", 1, 96, 89, 89, 92, 88);
        Driver slowerDriver = new Driver("Sargeant", 2, 74, 89, 89, 92, 88);

        double deltaFast = DrivingMode.PUSH.getEffectiveLapTimeDelta(fastDriver);
        double deltaSlower = DrivingMode.PUSH.getEffectiveLapTimeDelta(slowerDriver);

        // Obie wartości są ujemne (zysk czasowy), więc bardziej ujemna = większy zysk
        assertTrue(deltaFast < deltaSlower,
                "Kierowca z wyższym pace powinien zyskiwać więcej sekund w trybie PUSH");
    }

    @Test
    @DisplayName("Kierowca z wysokim tireManagement traci mniej czasu podczas oszczędzania (CONSERVE)")
    void highTireManagementShouldLoseLessTimeOnConserve() {
        Driver goodMgmt = new Driver("Norris", 4, 88, 95, 78, 86, 88);
        Driver weakMgmt = new Driver("Rookie", 99, 88, 50, 78, 86, 88);

        double lossGood = DrivingMode.CONSERVE.getEffectiveLapTimeDelta(goodMgmt);
        double lossWeak = DrivingMode.CONSERVE.getEffectiveLapTimeDelta(weakMgmt);

        assertTrue(lossGood < lossWeak,
                "Kierowca lepiej dbający o opony powinien mniej tracić w trybie CONSERVE");
    }
}