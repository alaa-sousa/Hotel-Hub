# What the flow/UI code (person C) expects from the model and logic code

The code in `service`, `command` and `ui` was written before the model was pushed.
It calls the methods below. If your names are different, rename on one side when merging.

## model (person A)

| Class | Methods used |
|---|---|
| `BookingStatus` | enum `PENDING, CONFIRMED, CHECKED_IN, CHECKED_OUT, CANCELLED, NO_SHOW` (C added a copy in `model/`; keep A's if both exist) |
| `RoomStatus` | enum `AVAILABLE, OCCUPIED, DIRTY, MAINTENANCE` |
| `Room` | `int getNumber()`, `RoomStatus getStatus()`, `void setStatus(RoomStatus)` |
| `Guest` | `String getName()`, `getEmail()` (its `toString()` must return the address), `Optional<?> getPhone()` (its `toString()` must return the number) |
| `Money` | `BigDecimal getAmount()` |
| `DateRange` | `LocalDate getCheckIn()`, `boolean overlaps(DateRange other)` (a stay may start on the day another ends) |
| `Booking` | `String getId()`, `Guest getGuest()`, `Room getRoom()`, `DateRange getDates()`, `Money getTotal()`, `BookingStatus getStatus()`, `boolean isActive()` (false for CANCELLED / NO_SHOW) |
| `Booking` (State actions, throw `InvalidStateTransitionException`) | `confirm()`, `checkIn(LocalDate today)`, `checkOut()`, `cancel()`, `markNoShow(LocalDate today)` |
| `Booking` (for undo) | `BookingState getState()`, `void restoreState(BookingState previous)` |
| `HousekeepingTask` | constructor `(String id, Room room)`, `getId()`, `getRoom()`, `isCompleted()`, `complete()` |

## exception (person A)
`RoomNotAvailableException(String message)`, `InvalidStateTransitionException`.
C added: `NothingToUndoException`, `NothingToRedoException`, `UndoNotAllowedException`,
`BookingNotFoundException`, `PaymentDeclinedException`, `RoomNotReadyException`.

## logic (person B) - uses the current `feature/logic-integration` branch
- `PaymentProcessor`: `pay(account, amount)`, `refund(txId, amount)`, `setStrategy(...)`, `getStrategy().getName()`
- `PaymentResult`: `success()`, `transactionId()`, `message()`
- `RefundService.calculateRefund(paid, cancelDate, checkInDate)`. Missing: the GOLD = 100% rule (scenario R4).
- `Repository<T, ID>` and `InMemoryRepository(idExtractor)`

## Still TODO in C's part (needs A's BookingBuilder / RoomFactory and B's pricing)
- Receptionist "Create booking" menu option
- Manager: switch pricing policy, monthly report
- `AcceptanceScenarios` (Run acceptance scenarios)
