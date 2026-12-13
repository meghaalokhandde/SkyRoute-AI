
import { useEffect, useState } from "react";

function MyBookings({ onBack }) {
    const [bookings, setBookings] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");

    const fetchBookings = async () => {
        setLoading(true);
        setError("");

        try {
            const response = await fetch("/api/bookings/my-bookings", {
                headers: {
                    Authorization: `Bearer ${localStorage.getItem("token")}`,
                },
            });

            const text = await response.text();
            const data = text ? JSON.parse(text) : [];

            if (!response.ok) {
                throw new Error(data.message || "Unable to load bookings.");
            }

            setBookings(Array.isArray(data) ? data : []);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchBookings();
    }, []);

    const cancelBooking = async (bookingId) => {
        if (!window.confirm("Are you sure you want to cancel this booking?")) {
            return;
        }

        setError("");
        setMessage("");

        try {
            const response = await fetch(
                `/api/bookings/${bookingId}/cancel`,
                {
                    method: "PUT",
                    headers: {
                        Authorization: `Bearer ${localStorage.getItem("token")}`,
                    },
                }
            );

            const text = await response.text();

            let data = {};
            try {
                data = text ? JSON.parse(text) : {};
            } catch {
                data = { message: text };
            }

            if (!response.ok) {
                throw new Error(
                    data.message || text || "Cancellation failed."
                );
            }

            setMessage("Booking cancelled successfully!");
            await fetchBookings();

        } catch (err) {
            setError(err.message);
        }
    };

    return (
        <div className="my-bookings-page">
            <button className="back-btn" onClick={onBack}>
                ← Back to Home
            </button>

            <h1>My Bookings</h1>
            <p>Manage your flight reservations.</p>

            {loading && <p>Loading bookings...</p>}
            {error && <p className="flight-error">{error}</p>}
            {message && <p className="flight-success">{message}</p>}

            {!loading && bookings.length === 0 && !error && (
                <p className="no-flights">You have no bookings yet.</p>
            )}

            <div className="my-bookings-list">
                {bookings.map((booking) => (
                    <div className="my-booking-card" key={booking.bookingId}>
                        <div className="my-booking-header">
                            <h3>{booking.airline}</h3>

                            <span
                                className={
                                    booking.bookingStatus === "CONFIRMED"
                                        ? "status-confirmed"
                                        : "status-cancelled"
                                }
                            >
                                {booking.bookingStatus}
                            </span>
                        </div>

                        <p>Booking ID: {booking.bookingId}</p>

                        <h2>
                            {booking.origin} → {booking.destination}
                        </h2>

                        <p>Flight: {booking.flightNumber}</p>
                        <p>Passenger: {booking.passengerName}</p>
                        <p>Email: {booking.passengerEmail}</p>
                        <p>Seats: {booking.numberOfSeats}</p>

                        <p>
                            Booking Date:{" "}
                            {booking.bookingDate
                                ? new Date(booking.bookingDate).toLocaleString("en-IN")
                                : "Not available"}
                        </p>

                        <h3>Total Amount: ₹{booking.totalPrice}</h3>

                        {booking.bookingStatus === "CONFIRMED" && (
                            <button
                                className="cancel-booking-btn"
                                onClick={() => cancelBooking(booking.bookingId)}
                            >
                                Cancel Booking
                            </button>
                        )}
                    </div>
                ))}
            </div>
        </div>
    );
}

export default MyBookings;
