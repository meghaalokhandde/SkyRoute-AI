
import { useState } from "react";

function Flights({ onBack }) {
    const [form, setForm] = useState({
        origin: "",
        destination: "",
        departureDate: "",
    });

    const [sortBy, setSortBy] = useState("price");
    const [flights, setFlights] = useState([]);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const handleChange = (e) => {
        setForm({ ...form, [e.target.name]: e.target.value });
    };

    const handleSearch = async (e) => {
        e.preventDefault();
        setError("");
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
                headers: {
                    Authorization: `Bearer ${token}`,
                },
            });

            const responseText = await response.text();
            const data = responseText ? JSON.parse(responseText) : [];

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

    return (
        <div className="flights-page">
            <button className="back-btn" onClick={onBack}>← Back to Home</button>

            <h1>Find Your Flight</h1>
            <p>Search available flights for your journey.</p>

            <form className="flight-search-form" onSubmit={handleSearch}>
                <select
                    name="origin"
                    value={form.origin}
                    onChange={handleChange}
                    required
                >
                    <option value="">Select departure city</option>
                    <option value="Delhi">Delhi</option>
                    <option value="Mumbai">Mumbai</option>
                    <option value="Bhopal">Bhopal</option>
                    <option value="Indore">Indore</option>
                    <option value="Bangalore">Bangalore</option>
                    <option value="Hyderabad">Hyderabad</option>
                </select>

                <select
                    name="destination"
                    value={form.destination}
                    onChange={handleChange}
                    required
                >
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

                        <div>
                            <span>{flight.status}</span>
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