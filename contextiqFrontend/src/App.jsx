import { useEffect, useState } from "react";
import axiosInstance from "./api/axiosInstance";

function App() {
  const [status, setStatus] = useState("Checking...");

  useEffect(() => {
    axiosInstance
      .get("/health")
      .then((res) => setStatus(res.data.status))
      .catch(() => setStatus("DOWN"));
  }, []);

  return (
    <div className="min-h-screen flex flex-col items-center justify-center gap-4">
      <h1 className="text-4xl font-bold text-blue-600">ContextIQ</h1>
      <p
        className={`text-lg font-semibold ${
          status === "UP" ? "text-green-600" : "text-red-600"
        }`}
      >
        Backend: {status}
      </p>
    </div>
  );
}

export default App;