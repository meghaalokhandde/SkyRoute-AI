
import { useState } from "react";

function Register({ onSwitch }) {
    const [form, setForm] = useState({
        fullName: "",
        email: "",
        phoneNumber: "",
        password: "",
    });

    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const handleChange = (e) => {
        setForm({ ...form, [e.target.name]: e.target.value });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setMessage("");
        setError("");
        setLoading(true);

        try {
            const response = await fetch("/api/auth/register", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(form),
            });

            const responseText = await response.text();
            const data = responseText ? JSON.parse(responseText) : {};

            if (!responseText) {
                throw new Error(`Backend returned an empty response. HTTP Status: ${response.status}`);
            }

            if (!response.ok) {
                throw new Error(data.message || "Registration failed!");
            }

            setMessage("Account created successfully! Please login.");
            setForm({
                fullName: "",
                email: "",
                phoneNumber: "",
                password: "",
            });
        } catch (err) {
            setError(err.message || "Unable to connect to server.");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-page">
            <form className="auth-card" onSubmit={handleSubmit}>
                <div className="auth-logo">✈ SkyRoute <span>AI</span></div>
                <h1>Create Account</h1>
                <p>Start your journey with us.</p>

                {message && <div className="auth-success">{message}</div>}
                {error && <div className="auth-error">{error}</div>}

                <label>Full Name</label>
                <input
                    name="fullName"
                    placeholder="Enter your full name"
                    value={form.fullName}
                    onChange={handleChange}
                    required
                />

                <label>Email Address</label>
                <input
                    type="email"
                    name="email"
                    placeholder="Enter your email"
                    value={form.email}
                    onChange={handleChange}
                    required
                />

                <label>Phone Number</label>
                <input
                    type="tel"
                    name="phoneNumber"
                    placeholder="Enter your phone number"
                    value={form.phoneNumber}
                    onChange={handleChange}
                    required
                />

                <label>Password</label>
                <input
                    type="password"
                    name="password"
                    placeholder="Create a password"
                    value={form.password}
                    onChange={handleChange}
                    required
                />

                <button className="auth-submit" disabled={loading}>
                    {loading ? "Creating account..." : "Create Account"}
                </button>

                <div className="auth-switch">
                    Already have an account?
                    <button type="button" onClick={onSwitch}>Login</button>
                </div>
            </form>
        </div>
    );
}

export default Register;
