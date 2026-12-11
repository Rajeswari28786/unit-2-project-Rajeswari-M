
import React, { useContext, useEffect, useRef } from "react";
import { useLocation } from "react-router-dom";
import { DataContext } from "../context/DataContext.jsx";

function ScreenTimeTracker() {
  const { pathname } = useLocation();
  const { saveScreenTime } = useContext(DataContext);

  const saveFunctionRef = useRef(saveScreenTime);
  const sessionRef = useRef(null);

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

    let session = sessionRef.current;

    // Reuse the session during React Strict Mode replay.
    if (!session || session.kidId !== kidId || session.saved) {
      session = {
        kidId,
        startDate: new Date(),
        saved: false,
        cancelPendingSave: false
      };

      sessionRef.current = session;
      localStorage.setItem(
  "brainyBeeScreenTimeStart",
  String(session.startDate.getTime())
);
    }

    session.cancelPendingSave = false;

    const saveSession = async () => {
      if (session.saved) return;

      const endDate = new Date();

      const durationSeconds = Math.floor(
        (endDate - session.startDate) / 1000
      );

      if (durationSeconds <= 0) return;

      session.saved = true;
      localStorage.removeItem("brainyBeeScreenTimeStart");

      const toLocalDateTime = (date) => {
        const pad = (number) => String(number).padStart(2, "0");

        return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`;
      };

      try {
        await saveFunctionRef.current({
          kidId: session.kidId,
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

      session.cancelPendingSave = true;

      // Wait briefly to distinguish Strict Mode replay
      // from a genuine departure from the gaming section.
      Promise.resolve().then(() => {
        if (
          session.cancelPendingSave &&
          sessionRef.current === session
        ) {
          saveSession();
          sessionRef.current = null;
        }
      });
    };
  }, [isTracking, kidId]);

  return null;
}

export default ScreenTimeTracker;
