package model;

/**
 * The six states a booking can be in.
 * NOTE (shared with person A): if A already defines this enum, keep A's version and delete this one.
 */
public enum BookingStatus {
    PENDING,
    CONFIRMED,
    CHECKED_IN,
    CHECKED_OUT,
    CANCELLED,
    NO_SHOW
}
