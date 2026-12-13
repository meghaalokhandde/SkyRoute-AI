
import { useState } from "react";

function Flights({ onBack }) {
    const [form, setForm] = useState({
        origin: "",
        destination: "",
        departureDate: "",
    });

    const [sortBy, setSortBy] = useState("price");
    const [flights, setFlights] = useState([]);
    const [seats, setSeats] = useState({});
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");
    const [booking, setBooking] = useState(null);
    const [loading, setLoading] = useState(false);

    const handleChange = (e) => {
        setForm({ ...form, [e.target.name]: e.target.value });
    };

    const handleSearch = async (e) => {
        e.preventDefault();
        setError("");
        setSuccess("");
        setBooking(null);
        setFlights([]);
        setLoading(true);

        try {
            const params = new URLSearchParams({
                origin: form.origin,
                destination: form.destination,
                departureDate: form.departureDate,
                sortBy,
            });

            const token = localStorage.getItem("token");

            const response = await fetch(`/api/flights/search?${params}`, {
                headers: { Authorization: `Bearer ${token}` },
            });

            const text = await response.text();
            const data = text ? JSON.parse(text) : [];

            if (!response.ok) {
                throw new Error(data.message || `Search failed (${response.status})`);
            }

            setFlights(Array.isArray(data) ? data : []);
        } catch (err) {
            setError(err.message || "Unable to search flights.");
        } finally {
            setLoading(false);
        }
    };

    const handleBooking = async (flight) => {
        setError("");
        setSuccess("");
        setBooking(null);

        try {
            const token = localStorage.getItem("token");
            const numberOfSeats = Number(seats[flight.id] || 1);

            const response = await fetch("/api/bookings", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${token}`,
                },
                body: JSON.stringify({
                    flightId: flight.id,
                    numberOfSeats,
                }),
            });

            const text = await response.text();
            const data = text ? JSON.parse(text) : {};

            if (!response.ok) {
                throw new Error(data.message || `Booking failed (${response.status})`);
            }

            setBooking(data);
            setSuccess("Your flight has been booked successfully!");

            // Refresh flight availability after booking
            handleRefresh();
        } catch (err) {
            setError(err.message || "Unable to complete booking.");
        }
    };

    const handleRefresh = async () => {
        try {
            const params = new URLSearchParams({
                origin: form.origin,
                destination: form.destination,
                departureDate: form.departureDate,
                sortBy,
            });

            const response = await fetch(`/api/flights/search?${params}`, {
                headers: {
                    Authorization: `Bearer ${localStorage.getItem("token")}`,
                },
            });

            const text = await response.text();
            const data = text ? JSON.parse(text) : [];

            if (response.ok) {
                setFlights(Array.isArray(data) ? data : []);
            }
        } catch {
            // Booking confirmation is already available.
        }
    };

    return (
        <div className="flights-page">
            <button className="back-btn" onClick={onBack}>← Back to Home</button>

            <h1>Find Your Flight</h1>
            <p>Search and book your next journey.</p>

            <form className="flight-search-form" onSubmit={handleSearch}>
                <select name="origin" value={form.origin} onChange={handleChange} required>
                    <option value="">Select departure city</option>
                    <option value="Delhi">Delhi</option>
                    <option value="Mumbai">Mumbai</option>
                    <option value="Bhopal">Bhopal</option>
                    <option value="Indore">Indore</option>
                    <option value="Bangalore">Bangalore</option>
                    <option value="Hyderabad">Hyderabad</option>
                </select>

                <select name="destination" value={form.destination} onChange={handleChange} required>
                    <option value="">Select destination city</option>
                    <option value="Delhi">Delhi</option>
                    <option value="Mumbai">Mumbai</option>
                    <option value="Bhopal">Bhopal</option>
                    <option value="Indore">Indore</option>
                    <option value="Bangalore">Bangalore</option>
                    <option value="Hyderabad">Hyderabad</option>
                </select>

                <input
                    type="date"
                    name="departureDate"
                    min={new Date().toISOString().split("T")[0]}
                    value={form.departureDate}
                    onChange={handleChange}
                    onClick={(e) => e.target.showPicker()}
                    required
                />

                <select value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
                    <option value="price">Sort by Price</option>
                    <option value="departureTime">Sort by Departure</option>
                </select>

                <button type="submit" disabled={loading}>
                    {loading ? "Searching..." : "Search Flights"}
                </button>
            </form>

            {error && <p className="flight-error">{error}</p>}
            {success && <p className="flight-success">{success}</p>}

            {booking && (
                <div className="booking-confirmation">
                    <h2>Booking Confirmed!</h2>
                    <p>Booking ID: {booking.bookingId}</p>
                    <p>Passenger: {booking.passengerName}</p>
                    <p>Flight: {booking.airline} - {booking.flightNumber}</p>
                    <p>Route: {booking.origin} to {booking.destination}</p>
                    <p>Seats: {booking.numberOfSeats}</p>
                    <h3>Total: ₹{booking.totalPrice}</h3>
                    <p>Status: {booking.bookingStatus}</p>
                </div>
            )}

            <div className="flight-results">
                {flights.map((flight) => (
                    <div className="flight-card" key={flight.id}>
                        <div>
                            <h3>{flight.airline}</h3>
                            <p>{flight.flightNumber}</p>
                        </div>

                        <div>
                            <strong>{flight.origin}</strong>
                            <p>Origin</p>
                        </div>

                        <div>
                            <strong>{flight.destination}</strong>
                            <p>Destination</p>
                        </div>

                        <div>
                            <strong>₹{flight.price}</strong>
                            <p>{flight.availableSeats} seats available</p>
                        </div>

                        <div className="booking-actions">
                            <select
                                value={seats[flight.id] || "1"}
                                onChange={(e) =>
                                    setSeats({ ...seats, [flight.id]: e.target.value })
                                }
                            >
                                {Array.from(
                                    { length: Math.min(flight.availableSeats, 6) },
                                    (_, i) => i + 1
                                ).map((count) => (
                                    <option key={count} value={count}>
                                        {count} {count === 1 ? "Seat" : "Seats"}
                                    </option>
                                ))}
                            </select>

                            <button
                                className="book-btn"
                                onClick={() => handleBooking(flight)}
                                disabled={flight.availableSeats < 1}
                            >
                                {flight.availableSeats < 1 ? "Sold Out" : "Book Now"}
                            </button>
                        </div>
                    </div>
                ))}

                {!loading && !error && flights.length === 0 && (
                    <p className="no-flights">Search to see available flights.</p>
                )}
            </div>
        </div>
    );
}

export default Flights;