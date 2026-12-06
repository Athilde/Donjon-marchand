import { useState } from "react";
import { useNavigate } from "react-router-dom";

const apiUrl = "http://localhost:9003";

export default function LoginPage() {
  const [message, setMessage] = useState("");
  const navigate = useNavigate();

  async function handleSubmit(event) {
    event.preventDefault();
    setMessage("");

    try {
      const form = event.currentTarget;
      const csrfResponse = await fetch(`${apiUrl}/csrf`, {
        credentials: "include"
      });
      if (!csrfResponse.ok) throw new Error("Impossible de récupérer le jeton CSRF.");

      const { token, headerName } = await csrfResponse.json();
      const response = await fetch(`${apiUrl}/login`, {
        method: "POST",
        credentials: "include",
        headers: {
          "Content-Type": "application/x-www-form-urlencoded",
          [headerName]: token
        },
        body: new URLSearchParams(new FormData(form))
      });

      if (!response.ok) throw new Error("Nom d'utilisateur ou mot de passe incorrect.");
      navigate("/catalog");
    } catch (error) {
      setMessage(error instanceof Error ? error.message : "Une erreur est survenue.");
    }
  }

  return (
    <main className="page">
      <section className="login-card" aria-labelledby="page-title">
        <div className="intro">
          <h1 id="page-title">Connexion</h1>
          <p className="description">Connectez-vous pour retrouver votre comptoir et vos aventures.</p>
        </div>

        <form onSubmit={handleSubmit}>
          <label htmlFor="username">Nom d'utilisateur</label>
          <input
            id="username"
            name="username"
            autoComplete="username"
            placeholder="Votre identifiant"
            required
          />

          <label htmlFor="password">Mot de passe</label>
          <input
            id="password"
            name="password"
            type="password"
            autoComplete="current-password"
            placeholder="Votre mot de passe"
            required
          />

          <button type="submit">Se connecter <span aria-hidden="true">→</span></button>
          <p className="message" role="status" aria-live="polite">{message}</p>
        </form>
      </section>
    </main>
  );
}
