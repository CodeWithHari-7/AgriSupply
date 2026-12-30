/* These routes and response envelopes follow docs/api-contract.md. */
window.AGRISUPPLY_API_CONFIG = window.AGRISUPPLY_API_CONFIG || {
  baseUrl: "http://localhost:8081",
  endpoints: {
    dashboard: "/api/dashboard/summary",
    farmers: "/api/farmers",
    fertilizers: "/api/fertilizers",
    lowStockFertilizers: "/api/fertilizers/low-stock",
    requests: "/api/requests"
  }
};

(() => {
  const config = window.AGRISUPPLY_API_CONFIG;

  function endpoint(name, id) {
    const route = config.endpoints[name];
    if (!route) {
      throw new Error(`API route "${name}" is not configured. Add it to js/api.js using the backend team's API contract.`);
    }
    const normalized = route.replace(/\/+$/, "");
    return id === undefined ? normalized : `${normalized}/${encodeURIComponent(String(id))}`;
  }

  function errorMessage(envelope, response) {
    const message = envelope && typeof envelope.message === "string"
      ? envelope.message
      : `API request failed (${response.status} ${response.statusText})`;
    const errors = envelope && envelope.errors && typeof envelope.errors === "object"
      ? Object.entries(envelope.errors).map(([field, detail]) => `${field}: ${detail}`).join("; ")
      : "";
    return errors ? `${message} — ${errors}` : message;
  }

  async function request(method, path, body) {
    if (!config.baseUrl) {
      throw new Error("The backend base URL is not configured. Set AGRISUPPLY_API_CONFIG.baseUrl in js/api.js.");
    }
    const headers = { Accept: "application/json" };
    const options = { method, headers };
    if (body !== undefined) {
      headers["Content-Type"] = "application/json";
      options.body = JSON.stringify(body);
    }
    let response;
    try {
      response = await fetch(`${config.baseUrl.replace(/\/+$/, "")}/${path.replace(/^\/+/, "")}`, options);
    } catch (error) {
      throw new Error(`Could not reach the backend API. Check the base URL, server status, and CORS settings. ${error.message}`);
    }
    if (response.status === 204) return null;
    const text = await response.text();
    let envelope = null;
    if (text) {
      try {
        envelope = JSON.parse(text);
      } catch {
        throw new Error(`The API returned an invalid JSON response (${response.status} ${response.statusText}).`);
      }
    }
    if (!response.ok || !envelope || envelope.success !== true) {
      throw new Error(errorMessage(envelope, response));
    }
    if (!Object.prototype.hasOwnProperty.call(envelope, "data")) {
      throw new Error("The API response is missing the required data field.");
    }
    return envelope.data;
  }

  window.AgriApi = {
    get: (name, id) => request("GET", endpoint(name, id)),
    post: (name, data) => request("POST", endpoint(name), data),
    put: (name, id, data) => request("PUT", endpoint(name, id), data),
    delete: (name, id) => request("DELETE", endpoint(name, id)),
    requestAction: (id, action, data) => request(
      "PUT",
      `${endpoint("requests", id)}/${action}`,
      data
    )
  };

  window.AgriUi = {
    alert(message, type = "danger") {
      const element = document.getElementById("page-alert");
      if (!element) return;
      element.className = `alert alert-${type}`;
      element.textContent = message;
      element.scrollIntoView({ behavior: "smooth", block: "nearest" });
    },
    clearAlert() {
      const element = document.getElementById("page-alert");
      if (element) element.className = "alert d-none";
    },
    escape(value) {
      return String(value ?? "").replace(/[&<>"']/g, character => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
      })[character]);
    },
    records(payload) {
      if (Array.isArray(payload)) return payload;
      throw new Error("Unexpected API response: expected the contract's data field to contain a list.");
    }
  };
})();
