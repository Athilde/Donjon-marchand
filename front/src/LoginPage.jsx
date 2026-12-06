import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { apiFetch, getApiErrorMessage } from "./api.js";

export default function LoginPage() {
  const [message, setMessage] = useState("");
  const navigate = useNavigate();

  async function handleSubmit(event) {
    event.preventDefault();
    setMessage("");

    try {
      const form = event.currentTarget;
      const response = await apiFetch("/login", {
        method: "POST",
        headers: {
          "Content-Type": "application/x-www-form-urlencoded"
        },
        body: new URLSearchParams(new FormData(form))
      });

      if (!response.ok) {
        throw new Error(await getApiErrorMessage(
          response,
          "Nom d'utilisateur ou mot de passe incorrect."
        ));
      }
      navigate("/catalog");
    } catch (error) {
      setMessage(error instanceof Error ? error.message : "Une erreur est survenue.");
    }
  }

  return (
    <main className="login">
      <section className="login__card" aria-labelledby="page-title">
        <div className="login__intro">
          <h1 className="login__title" id="page-title">Connexion</h1>
          <p className="description">Connectez-vous pour retrouver votre comptoir et vos aventures.</p>
        </div>

        <form className="login__form" onSubmit={handleSubmit}>
          <label className="login__label" htmlFor="username">Nom d'utilisateur</label>
          <input
            className="login__input"
            id="username"
            name="username"
            autoComplete="username"
            placeholder="Votre identifiant"
            required
          />

          <label className="login__label" htmlFor="password">Mot de passe</label>
          <input
            className="login__input"
            id="password"
            name="password"
            type="password"
            autoComplete="current-password"
            placeholder="Votre mot de passe"
            required
          />

          <button className="login__submit" type="submit">
            Se connecter <span aria-hidden="true">→</span>
          </button>
          <p className="login__message" role="status" aria-live="polite">{message}</p>
        </form>
      </section>
    </main>
  );
}
