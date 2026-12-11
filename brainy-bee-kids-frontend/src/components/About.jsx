import React, { useState, useContext } from "react";
import { DataContext } from "../context/DataContext.jsx";
import "./About.css";
import ErrorMessage from "./ErrorMessage";
function About() {
  const { registerParent, isLoading } = useContext(DataContext);

  const [userName, setUserName] = useState("");
  const [email, setEmail] = useState("");
  const [kidsName, setKidsName] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");

  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const handleSubmit = async(event) => {
    event.preventDefault();
    setError("");
    setSuccess("");

    setError("");
    setSuccess("");

    if (password !== confirmPassword) {
      setError("Passwords do not match. Please try again.");
      return;
    }
    const parentData = {
      fullName: userName.trim(),
      email: email.trim(),
      password: password,
      confirmPassword: confirmPassword,
      kidName: kidsName.trim(),
    };
    try {
      const response = await registerParent(parentData);

      setSuccess(response.message || "Account created successfully!");

      setUserName("");
      setEmail("");
      setKidsName("");
      setPassword("");
      setConfirmPassword("");
    } catch (error) {
      setError(error.message || "Registration failed. Please try again.");
    }
  };
  return (
    <div className="about-page">

      <div className="about-info">
        <h1>ABOUT</h1><br></br>

        <p>
          Brainy Bee Kids is a gaming app designed to help children learn with fun.
        </p>

        <p>
          Our goal is to make kids play through quizzes, puzzles,
          and memory games inorder to have fun and to improve their skills.
        </p>

        <p> It also helps parents monitor their children’s screen time and track their progress. </p>
      </div>

      <div className="account-form">

        <h1>SIGN UP</h1><br></br>
        <h2>Sign up here to create an account</h2>

        <form onSubmit={handleSubmit}>

          <label htmlFor="fullName">Full Name</label>
          <input
            id="fullName"
            type="text"
            placeholder="Enter your full name"
            value={userName}
            onChange={(event) => setUserName(event.target.value)}
            required
          /> <br></br>

          <label htmlFor="email">Email</label>
          <input
            id="email"
            type="email"
            placeholder="Enter your email"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
            required
          /><br></br>

          <label htmlFor="kidsName">Kids Name</label>
          <input
            id="kidsName"
            type="text"
            placeholder="Enter your kids full name"
            value={kidsName}
            onChange={(event) => setKidsName(event.target.value)}
            required
          /><br></br>

          <label htmlFor="password">Password</label>
          <input
            id="password"
            type="password"
            placeholder="Create a password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            required
          /><br></br>

          <label htmlFor="confirmPassword">Confirm Password</label>
          <input
            id="confirmPassword"
            type="password"
            placeholder="Confirm your password"
            value={confirmPassword}
            onChange={(event) => setConfirmPassword(event.target.value)}
            required
          /><br></br>

          <ErrorMessage
           message={error || success}
           type={error ? "error" : "success"}
          />

          <button type="submit" disabled={isLoading}>
            {isLoading ? "Creating Account..." : "Create Account"}
          </button>
        </form>
      </div>
    </div>
  );
}

export default About;