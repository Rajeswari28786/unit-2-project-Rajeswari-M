
import React, { useContext, useEffect, useRef } from "react";
import { useLocation } from "react-router-dom";
import { DataContext } from "../context/DataContext.jsx";

function ScreenTimeTracker() {
  const { pathname } = useLocation();
  const { saveScreenTime } = useContext(DataContext);

  const saveFunctionRef = useRef(saveScreenTime);
  const sessionRef = useRef(null);

  // Keep the latest save function available.
  saveFunctionRef.current = saveScreenTime;

  const gamePages = [
    "/kids-zone",
    "/quiz",
    "/puzzle",
    "/memory"
  ];

  const isTracking = gamePages.includes(pathname);

  const savedKid = localStorage.getItem("currentKid");
  const currentKid = savedKid ? JSON.parse(savedKid) : null;
  const kidId = currentKid?.kidId;

  useEffect(() => {
    if (!isTracking || !kidId) return;

    const startDate = new Date();

    const session = {
      startDate,
      saved: false
    };

    sessionRef.current = session;

    const saveSession = async () => {
      if (session.saved) return;

      const endDate = new Date();
      const durationSeconds = Math.floor(
        (endDate - session.startDate) / 1000
      );

      if (durationSeconds <= 0) return;

      session.saved = true;

      const toLocalDateTime = (date) => {
        const pad = (number) => String(number).padStart(2, "0");

        return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`;
      };

      try {
        await saveFunctionRef.current({
          kidId,
          startTime: toLocalDateTime(session.startDate),
          endTime: toLocalDateTime(endDate),
          durationSeconds
        });
      } catch (error) {
        console.error("Unable to save screen time:", error);
      }
    };

    const handlePageHide = () => {
      saveSession();
    };

    window.addEventListener("pagehide", handlePageHide);

    return () => {
      window.removeEventListener("pagehide", handlePageHide);
      saveSession();
    };
  }, [isTracking, kidId]);

  return null;
}

export default ScreenTimeTracker;
