package CO3.patterns;

import CO1.models.ChargingSlot;
import CO1.type.ChargingStatus;
import CO1.type.ConnectorType;
import CO1.type.SpotId;
import CO1.type.StationId;

/**
 * Factory Method creating valid ChargingSlot families with compatible power ratings.
 * CO3 Justification: centralizes connector/power construction rules on one axis.
 */
public final class ConnectorFactory {

    private ConnectorFactory() {
    }

    public static ChargingSlot createAcStandardSlot(StationId stationId, int slotNumber) {
        return new ChargingSlot(
            new SpotId(stationId.value() + "-S" + slotNumber),
            stationId,
            slotNumber,
            ConnectorType.TYPE2_AC,
            22,
            new ChargingStatus.Available()
        );
    }

    public static ChargingSlot createDcFastSlot(StationId stationId, int slotNumber) {
        return new ChargingSlot(
            new SpotId(stationId.value() + "-S" + slotNumber),
            stationId,
            slotNumber,
            ConnectorType.CCS2_DC,
            60,
            new ChargingStatus.Available()
        );
    }

    public static ChargingSlot createDcHyperSlot(StationId stationId, int slotNumber) {
        return new ChargingSlot(
            new SpotId(stationId.value() + "-S" + slotNumber),
            stationId,
            slotNumber,
            ConnectorType.CCS2_DC,
            120,
            new ChargingStatus.Available()
        );
    }

    public static ChargingSlot createSlot(
        StationId stationId,
        int slotNumber,
        ConnectorType connector,
        int powerKw
    ) {
        return new ChargingSlot(
            new SpotId(stationId.value() + "-S" + slotNumber),
            stationId,
            slotNumber,
            connector,
            powerKw,
            new ChargingStatus.Available()
        );
    }
}
