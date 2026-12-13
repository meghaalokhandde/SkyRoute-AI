import { useState } from "react";
import "./App.css";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Flights from "./pages/Flights";
import MyBookings from "./pages/MyBookings";
import AdminDashboard from "./pages/AdminDashboard";

function App() {
  const [page, setPage] = useState("home");

  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem("user"));
    } catch {
      return null;
    }
  });

  const handleLogin = (data) => {
    localStorage.setItem("user", JSON.stringify(data));
    setUser(data);
    setPage("home");
  };

  if (page === "login") {
    return <Login onLogin={handleLogin} onSwitch={() => setPage("register")} />;
  }

  if (page === "register") {
    return <Register onSwitch={() => setPage("login")} />;
  }

  if (page === "flights") {
    return <Flights onBack={() => setPage("home")} />;
  }

  if (page === "myBookings") {
    return <MyBookings onBack={() => setPage("home")} />;
  }

  if (page === "adminDashboard") {
    return <AdminDashboard onBack={() => setPage("home")} />;
  }

  return (
      <div className="app">
        <nav className="navbar">
          <div className="logo">✈ SkyRoute <span>AI</span></div>

          <div className="nav-links">
            <a href="#home">Home</a>
            <a href="#flights">Flights</a>
            <a href="#about">About</a>
          </div>

          <div className="nav-buttons">
            {user ? (
                <>

                  <>
                    <span className="welcome-user">Hi, {user.fullName}</span>

                    {user.role === "ADMIN" ? (
                        <button
                            className="login-btn"
                            onClick={() => setPage("adminDashboard")}
                        >
                          Admin Dashboard
                        </button>
                    ) : (
                        <button
                            className="login-btn"
                            onClick={() => setPage("myBookings")}
                        >
                          My Bookings
                        </button>
                    )}

                    <button
                        className="login-btn"
                        onClick={() => {
                          localStorage.removeItem("token");
                          localStorage.removeItem("user");
                          setUser(null);
                          setPage("home");
                        }}
                    >
                      Logout
                    </button>
                  </>
                </>
            ) : (
                <>
                  <button className="login-btn" onClick={() => setPage("login")}>Login</button>
                  <button className="signup-btn" onClick={() => setPage("register")}>Sign Up</button>
                </>
            )}
          </div>
        </nav>

        <section className="hero" id="home">
          <div className="hero-content">
            <p className="tagline">✦ YOUR JOURNEY, OUR PRIORITY</p>
            <h1>
              Explore the World.
              <br />
              <span>Travel Smarter.</span>
            </h1>
            <p className="description">
              Discover destinations, find the best flights
              and experience smarter travel with SkyRoute AI.
            </p>
          </div>

          <div className="booking-card" id="flights">
            <h2>Find Your Flight</h2>
            <p>Where would you like to go?</p>

            <div className="search-fields">
              <div className="field">
                <label>FROM</label>
                <select defaultValue="">
                  <option value="" disabled>Select departure city</option>
                  <option value="Delhi">Delhi</option>
                  <option value="Mumbai">Mumbai</option>
                  <option value="Bhopal">Bhopal</option>
                  <option value="Indore">Indore</option>
                  <option value="Bangalore">Bangalore</option>
                  <option value="Hyderabad">Hyderabad</option>
                </select>
              </div>
              <div className="field">
                <label>TO</label>
                <select defaultValue="">
                  <option value="" disabled>Select destination city</option>
                  <option value="Delhi">Delhi</option>
                  <option value="Mumbai">Mumbai</option>
                  <option value="Bhopal">Bhopal</option>
                  <option value="Indore">Indore</option>
                  <option value="Bangalore">Bangalore</option>
                  <option value="Hyderabad">Hyderabad</option>
                </select>              </div>
              <div className="field">
                <label>DEPARTURE</label>
                <input
                    type="date"
                    min="2026-12-12"
                    onClick={(e) => e.target.showPicker()}
                    required
                />
              </div>
              <div className="field">
                <label>PASSENGERS</label>
                <select defaultValue="1 Passenger">
                  <option>1 Passenger</option>
                  <option>2 Passengers</option>
                  <option>3 Passengers</option>
                  <option>4 Passengers</option>
                </select>
              </div>
            </div>

            <button className="search-btn" onClick={() => setPage("flights")}>
              Search Flights →
            </button>
          </div>

        </section>

        <section className="features" id="about">
          <div>
            <span>✈</span>
            <h3>Easy Booking</h3>
            <p>Book your flights with ease.</p>
          </div>
          <div>
            <span>✦</span>
            <h3>Smart Travel</h3>
            <p>Discover smarter travel options.</p>
          </div>
          <div>
            <span>◈</span>
            <h3>Secure Payments</h3>
            <p>Your journey deserves security.</p>
          </div>
        </section>
      </div>
  );
}

export default App;
