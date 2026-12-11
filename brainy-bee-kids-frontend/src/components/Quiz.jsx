import React, { useState, useContext } from "react";
import { DataContext } from "../context/DataContext.jsx";
import { useNavigate } from "react-router-dom";
import "./Quiz.css";


  function Quiz() {
  const navigate = useNavigate();
  const { saveGameResult, isLoading } = useContext(DataContext);

  const questions = [

    {
      question: "How many countries had the World Cup games this year?",
      options: ["1", "2", "4", "3"],
      answer: "3",
    },
    {
      question: "What will the winning team get?",
      options: ["a trophy", "hats", "ribbons", "crown"],
      answer: "a trophy",
    },
    {
      question: "Which of these is NOT a color on the World Cup ball?",
      options: ["red", "Yellow", "Green", "blue"],
      answer: "Yellow",
    },
    {
      question: "The World Cup happens every ______ years?",
      options: ["2", "4", "6", "8"],
      answer: "4",
    },
    {
      question: "Which team won the 2026 World Cup?",
      options: ["Argentina", "Spain", "France", "England"],
      answer: "Spain",
    },
  ];

  const [answers, setAnswers] = useState({});
  const [score, setScore] = useState(null);

  const handleAnswerChange = (questionIndex, answer) => {
    setAnswers({
      ...answers,
      [questionIndex]: answer,
    });
  };


const handleSubmit = async (event) => {
  event.preventDefault();

  let totalScore = 0;

  questions.forEach((question, index) => {
    if (answers[index] === question.answer) {
      totalScore++;
    }
  });

  // Get currently logged-in kid
  const savedKid = localStorage.getItem("currentKid");

  if (!savedKid) {
    alert("Please log in through Kids Zone first.");
    return;
  }

  const currentKid = JSON.parse(savedKid);

  if (!currentKid.kidId) {
    alert("Child information is missing. Please log in again.");
    return;
  }

  try {
    // Save quiz result in MySQL
    await saveGameResult({
      kidId: currentKid.kidId,
      gameType: "Quiz",
      score: totalScore,
      totalQuestions: questions.length,
    });

    setScore(totalScore);
  } catch (error) {
    console.error("Quiz result error:", error);
    alert("Unable to save your quiz result. Please try again.");
  }
};

  return (
    <div className="quiz-page">

      <h1> 🐝 Brainy Bee Kids Quiz 🐝</h1>

      <p>Choose the correct answer for each question!</p>

      <form onSubmit={handleSubmit}>

        {questions.map((question, index) => (
          <div className="question-card" key={index}>

            <h2>
              {index + 1}. {question.question}
            </h2>

            {question.options.map((option) => (
              <label
                key={option}
                className="answer-option"
              >
                <input
                  type="radio"
                  name={`question-${index}`}
                  value={option}
                  checked={answers[index] === option}
                  onChange={() =>
                    handleAnswerChange(index, option)
                  }
                />

                {option}
              </label>
            ))}

          </div>
        ))}

        <button type="submit" disabled={isLoading}>
  {isLoading ? "Saving..." : "Submit Quiz"}
     </button>

      </form>

      {score !== null && (
        <div className="score-card">

          <h2>🎉 Quiz Completed! 🎉</h2>

          <p>Your score is:</p>

          <h1>
            {score} / {questions.length}
          </h1>

          {score === questions.length && (
            <p>
              Amazing! You got all the answers correct!
            </p>
          )}

          {score >= 3 && score < questions.length && (
            <p>
              👏 Great job! Keep playing!
            </p>
          )}

          {score < 3 && (
            <p>
              Good try! Keep practicing!
            </p>
          )}
          <button
            onClick={() =>
              navigate("/kids-zone")
            }
          >
            Back to Kids Zone
          </button>

        </div>
      )}

    </div>
  );
}

export default Quiz;