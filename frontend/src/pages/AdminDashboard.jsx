
import { useEffect, useState } from "react";

function AdminDashboard({ onBack }) {
    const [flights, setFlights] = useState([]);
    const [bookings, setBookings] = useState([]);
    const [stats, setStats] = useState(null);

    const [loading, setLoading] = useState(true);
    const [bookingsLoading, setBookingsLoading] = useState(true);
    const [statsLoading, setStatsLoading] = useState(true);

    const [error, setError] = useState("");
    const [message, setMessage] = useState("");

    const [editingFlightId, setEditingFlightId] = useState(null);

    const initialFlight = {
        airline: "",
        flightNumber: "",
        origin: "",
        destination: "",
        departureTime: "",
        arrivalTime: "",
        totalSeats: "",
        price: "",
        status: "SCHEDULED"
    };

    const [flight, setFlight] = useState(initialFlight);

    const token = localStorage.getItem("token");

    const fetchStats = async () => {
        setStatsLoading(true);

        try {
            const response = await fetch("/api/admin/dashboard/stats", {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.message || "Unable to load dashboard statistics.");
            }

            setStats(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setStatsLoading(false);
        }
    };

    const fetchFlights = async () => {
        setLoading(true);
        setError("");

        try {
            const response = await fetch("/api/flights", {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.message || "Unable to load flights.");
            }

            setFlights(Array.isArray(data) ? data : []);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const fetchBookings = async () => {
        setBookingsLoading(true);

        try {
            const response = await fetch("/api/bookings/all", {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.message || "Unable to load bookings.");
            }

            setBookings(Array.isArray(data) ? data : []);
        } catch (err) {
            setError(err.message);
        } finally {
            setBookingsLoading(false);
        }
    };

    useEffect(() => {
        fetchStats();
        fetchFlights();
        fetchBookings();
    }, []);

    const refreshDashboard = () => {
        fetchStats();
        fetchFlights();
        fetchBookings();
    };

    const handleChange = (e) => {
        setFlight({
            ...flight,
            [e.target.name]: e.target.value
        });
    };

    const resetFlightForm = () => {
        setFlight(initialFlight);
        setEditingFlightId(null);
    };

    const addFlight = async (e) => {
        e.preventDefault();
        setError("");
        setMessage("");

        try {
            const response = await fetch("/api/flights", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${token}`
                },
                body: JSON.stringify({
                    ...flight,
                    totalSeats: Number(flight.totalSeats),
                    price: Number(flight.price)
                })
            });

            const text = await response.text();
            let data = {};

            try {
                data = text ? JSON.parse(text) : {};
            } catch {
                data = { message: text };
            }

            if (!response.ok) {
                throw new Error(data.message || text || "Unable to add flight.");
            }

            setMessage("Flight added successfully!");
            resetFlightForm();

            await fetchFlights();
            await fetchStats();

        } catch (err) {
            setError(err.message);
        }
    };

    const editFlight = (item) => {
        setEditingFlightId(item.id);

        setFlight({
            airline: item.airline || "",
            flightNumber: item.flightNumber || "",
            origin: item.origin || "",
            destination: item.destination || "",
            departureTime: item.departureTime
                ? item.departureTime.slice(0, 16)
                : "",
            arrivalTime: item.arrivalTime
                ? item.arrivalTime.slice(0, 16)
                : "",
            totalSeats: String(item.totalSeats ?? ""),
            price: String(item.price ?? ""),
            status: item.status || "SCHEDULED"
        });

        setError("");
        setMessage("");

        window.scrollTo({
            top: 0,
            behavior: "smooth"
        });
    };

    const updateFlight = async (e) => {
        e.preventDefault();
        setError("");
        setMessage("");

        try {
            const response = await fetch(
                `/api/flights/${editingFlightId}`,
                {
                    method: "PUT",
                    headers: {
                        "Content-Type": "application/json",
                        Authorization: `Bearer ${token}`
                    },
                    body: JSON.stringify({
                        ...flight,
                        totalSeats: Number(flight.totalSeats),
                        price: Number(flight.price)
                    })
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
                    data.message || text || "Unable to update flight."
                );
            }

            setMessage("Flight updated successfully!");
            resetFlightForm();

            await fetchFlights();
            await fetchStats();

        } catch (err) {
            setError(err.message);
        }
    };

    const deleteFlight = async (flightId) => {
        if (!window.confirm("Are you sure you want to delete this flight?")) {
            return;
        }

        setError("");
        setMessage("");

        try {
            const response = await fetch(`/api/flights/${flightId}`, {
                method: "DELETE",
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });

            if (!response.ok) {
                const text = await response.text();
                throw new Error(text || "Unable to delete flight.");
            }

            setMessage("Flight deleted successfully!");

            if (editingFlightId === flightId) {
                resetFlightForm();
            }

            await fetchFlights();
            await fetchStats();

        } catch (err) {
            setError(err.message);
        }
    };

    return (
        <div className="my-bookings-page">

            <button className="back-btn" onClick={onBack}>
                ← Back to Home
            </button>

            <h1>Admin Dashboard</h1>
            <p>Manage your flights and reservations.</p>

            {error && <p className="flight-error">{error}</p>}
            {message && <p className="flight-success">{message}</p>}

            {/* Dashboard Analytics */}

            <h2>Dashboard Overview</h2>

            <button className="search-btn" onClick={refreshDashboard}>
                Refresh Dashboard
            </button>

            {statsLoading && <p>Loading dashboard statistics...</p>}

            {stats && (
                <div className="analytics-grid">

                    <div className="analytics-card">
                        <h3>Total Flights</h3>
                        <h1>{stats.totalFlights}</h1>
                    </div>

                    <div className="analytics-card">
                        <h3>Total Bookings</h3>
                        <h1>{stats.totalBookings}</h1>
                    </div>

                    <div className="analytics-card">
                        <h3>Total Customers</h3>
                        <h1>{stats.totalCustomers}</h1>
                    </div>

                    <div className="analytics-card">
                        <h3>Total Revenue</h3>
                        <h1>₹{Number(stats.totalRevenue).toLocaleString("en-IN")}</h1>
                    </div>

                </div>
            )}

            {/* Add / Edit Flight Form */}

            <div className="auth-card">
                <h2>
                    {editingFlightId ? "Edit Flight" : "Add New Flight"}
                </h2>

                <form onSubmit={editingFlightId ? updateFlight : addFlight}>

                    <label>Airline</label>
                    <input
                        name="airline"
                        value={flight.airline}
                        onChange={handleChange}
                        required
                    />

                    <label>Flight Number</label>
                    <input
                        name="flightNumber"
                        value={flight.flightNumber}
                        onChange={handleChange}
                        required
                    />

                    <label>Origin</label>
                    <input
                        name="origin"
                        value={flight.origin}
                        onChange={handleChange}
                        required
                    />

                    <label>Destination</label>
                    <input
                        name="destination"
                        value={flight.destination}
                        onChange={handleChange}
                        required
                    />

                    <label>Departure Date & Time</label>
                    <input
                        type="datetime-local"
                        name="departureTime"
                        value={flight.departureTime}
                        onChange={handleChange}
                        required
                    />

                    <label>Arrival Date & Time</label>
                    <input
                        type="datetime-local"
                        name="arrivalTime"
                        value={flight.arrivalTime}
                        onChange={handleChange}
                        required
                    />

                    <label>Total Seats</label>
                    <input
                        type="number"
                        name="totalSeats"
                        min="1"
                        value={flight.totalSeats}
                        onChange={handleChange}
                        required
                    />

                    <label>Ticket Price (₹)</label>
                    <input
                        type="number"
                        name="price"
                        min="1"
                        value={flight.price}
                        onChange={handleChange}
                        required
                    />

                    <label>Flight Status</label>
                    <select
                        name="status"
                        value={flight.status}
                        onChange={handleChange}
                    >
                        <option value="SCHEDULED">SCHEDULED</option>
                        <option value="CANCELLED">CANCELLED</option>
                        <option value="COMPLETED">COMPLETED</option>
                    </select>

                    <button type="submit" className="auth-submit">
                        {editingFlightId ? "Update Flight" : "Add Flight"}
                    </button>

                    {editingFlightId && (
                        <button
                            type="button"
                            className="cancel-booking-btn"
                            onClick={resetFlightForm}
                        >
                            Cancel Editing
                        </button>
                    )}

                </form>
            </div>

            {/* Manage Flights */}

            <h2>Manage Flights</h2>

            <button className="search-btn" onClick={fetchFlights}>
                Refresh Flights
            </button>

            {loading && <p>Loading flights...</p>}

            {!loading && flights.length === 0 && (
                <p className="no-flights">No flights found.</p>
            )}

            <div className="my-bookings-list">

                {flights.map((item) => (
                    <div className="my-booking-card" key={item.id}>

                        <h3>{item.airline} - {item.flightNumber}</h3>
                        <h2>{item.origin} → {item.destination}</h2>

                        <p>Departure: {item.departureTime}</p>
                        <p>Arrival: {item.arrivalTime}</p>
                        <p>Total Seats: {item.totalSeats}</p>
                        <p>Available Seats: {item.availableSeats}</p>
                        <p>Status: {item.status}</p>

                        <h3>Price: ₹{item.price}</h3>

                        <button
                            className="search-btn"
                            onClick={() => editFlight(item)}
                        >
                            Edit Flight
                        </button>

                        <button
                            className="cancel-booking-btn"
                            onClick={() => deleteFlight(item.id)}
                        >
                            Delete Flight
                        </button>

                    </div>
                ))}

            </div>

            <hr />

            {/* All Customer Bookings */}

            <h2>All Customer Bookings</h2>
            <p>View and monitor all customer reservations.</p>

            <button className="search-btn" onClick={fetchBookings}>
                Refresh Bookings
            </button>

            {bookingsLoading && <p>Loading bookings...</p>}

            {!bookingsLoading && bookings.length === 0 && (
                <p className="no-flights">No bookings found.</p>
            )}

            <div className="my-bookings-list">

                {bookings.map((booking) => (
                    <div className="my-booking-card" key={booking.bookingId}>

                        <div className="my-booking-header">
                            <h3>Booking #{booking.bookingId}</h3>

                            <span className={
                                booking.bookingStatus === "CONFIRMED"
                                    ? "status-confirmed"
                                    : "status-cancelled"
                            }>
                                {booking.bookingStatus}
                            </span>
                        </div>

                        <h3>{booking.passengerName}</h3>
                        <p>Email: {booking.passengerEmail}</p>

                        <h2>
                            {booking.origin} → {booking.destination}
                        </h2>

                        <p>
                            Flight: {booking.airline} - {booking.flightNumber}
                        </p>

                        <p>Seats: {booking.numberOfSeats}</p>

                        <p>
                            Booking Date: {
                            booking.bookingDate
                                ? new Date(booking.bookingDate).toLocaleString("en-IN")
                                : "Not available"
                        }
                        </p>

                        <h3>Total Amount: ₹{booking.totalPrice}</h3>

                    </div>
                ))}

            </div>

        </div>
    );
}

export default AdminDashboard;