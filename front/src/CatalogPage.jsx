import { useEffect, useState } from "react";

const apiUrl = "http://localhost:9003";

function createItemCard(item) {
  return (
    <article className="item-card" key={item.id}>
      <h2>{item.name}</h2>
      <p className="item-description">{item.description || "No description."}</p>
      <p className="item-price">{item.price} gp</p>
      <p className="item-details">
        {item.stock} in stock · {item.available ? "Available" : "Unavailable"}
      </p>
    </article>
  );
}

export default function CatalogPage() {
  const [items, setItems] = useState([]);
  const [message, setMessage] = useState("Loading catalog…");
  const [hasError, setHasError] = useState(false);

  useEffect(() => {
    async function loadItems() {
      try {
        const response = await fetch(`${apiUrl}/api/objets`, {
          credentials: "include"
        });

        if (response.status === 401 || response.status === 403) {
          throw new Error("Please log in to view the catalog.");
        }
        if (!response.ok) {
          throw new Error(`Could not load the catalog (${response.status}).`);
        }

        const result = await response.json();
        setItems(result);
        setMessage(result.length ? "" : "No items in the catalog.");
      } catch (error) {
        setHasError(true);
        setMessage(error instanceof TypeError
          ? "Server unavailable. Check that the backend is running."
          : error instanceof Error ? error.message : "Something went wrong.");
      }
    }

    loadItems();
  }, []);

  return (
    <main className="catalog-page">
      <header className="catalog-header">
        <h1>Catalog</h1>
        <p className="description">Items available in the shop</p>
      </header>

      <p className={`catalog-message${hasError ? " error" : ""}`} role="status" aria-live="polite">
        {message}
      </p>
      <section className="items-grid" aria-label="Item list">
        {items.map(createItemCard)}
      </section>
    </main>
  );
}
