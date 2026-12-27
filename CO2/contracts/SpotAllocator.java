package CO2.contracts;

import CO1.models.ChargingSlot;
import CO1.models.ChargingStation;
import CO1.type.ConnectorType;

import java.util.Optional;

/**
 * CO2 Design-by-Contract interface for choosing a charging spot.
 * Contract written BEFORE any implementation.
 *
 * Preconditions (CALLER obligations):
 *   - station must not be null.
 *   - preferredConnector must not be null.
 *
 * Postconditions (IMPLEMENTER obligations):
 *   - Never returns null (always returns Optional.empty() when no slot qualifies).
 *   - If present, the returned ChargingSlot belongs to the given station.
 *   - If present, the returned ChargingSlot is currently available (bookable).
 *   - If the station is inactive, returns Optional.empty().
 *   - If at least one available slot exists on an active station, returns a slot
 *     (implementations may prefer matching connector first, then fall back to any
 *     available slot if compatible charging is allowed).
 *
 * Class Invariant:
 *   - Implementations are stateless and never mutate the supplied station or slot list.
 *
 * Six clauses beyond the Java method signature:
 *   1. Null policy: null station or connector triggers ContractViolationException (CALLER).
 *   2. Mutation policy: read-only selection; does not reserve or mutate any slot.
 *   3. Empty result policy: returns Optional.empty() rather than throwing when full/inactive.
 *   4. Ordering / tie-break: deterministic for identical inputs (no hidden randomness).
 *   5. Error contract: never throws unchecked surprises on valid inputs.
 *   6. Liskov rule: subclasses/implementers may WEAKEN preconditions and STRENGTHEN
 *      postconditions, never the reverse.
 */
public interface SpotAllocator {

    String strategyName();

    Optional<ChargingSlot> allocate(ChargingStation station, ConnectorType preferredConnector);
}
