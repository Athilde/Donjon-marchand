import { Navigate, Route, Routes } from "react-router-dom";
import CatalogPage from "./CatalogPage.jsx";
import LoginPage from "./LoginPage.jsx";

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<LoginPage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/catalog" element={<CatalogPage />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
