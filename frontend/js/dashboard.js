(() => {
  const fields = {
    farmers: document.getElementById("total-farmers"),
    fertilizers: document.getElementById("total-fertilizers"),
    stock: document.getElementById("available-stock"),
    requests: document.getElementById("pending-requests"),
    alerts: document.getElementById("low-stock-list")
  };

  function display(value) {
    return value === null || value === undefined ? "—" : String(value);
  }

  async function loadDashboard() {
    window.AgriUi.clearAlert();
    fields.alerts.innerHTML = '<div class="loading-state"><span class="spinner-border spinner-border-sm"></span> Loading inventory alerts…</div>';
    try {
      const [data, fertilizers, lowStock] = await Promise.all([
        window.AgriApi.get("dashboard"),
        window.AgriApi.get("fertilizers"),
        window.AgriApi.get("lowStockFertilizers")
      ]);
      fields.farmers.textContent = display(data.totalFarmers);
      fields.fertilizers.textContent = display(data.totalFertilizers);
      fields.stock.textContent = display(fertilizers.reduce((total, item) => total + item.availableQuantity, 0));
      fields.requests.textContent = display(data.pendingRequests);
      if (!lowStock.length) {
        fields.alerts.innerHTML = '<div class="empty-state">No low-stock alerts.</div>';
        return;
      }
      fields.alerts.innerHTML = lowStock.map(item => `
        <div class="low-stock-row">
          <div><div class="low-stock-name">${window.AgriUi.escape(item.fertilizerName)}</div>
          <div class="low-stock-detail">Minimum stock level: ${display(item.minimumStockLevel)}</div></div>
          <span class="stock-badge">${display(item.availableQuantity)} remaining</span>
        </div>`).join("");
    } catch (error) {
      fields.alerts.innerHTML = '<div class="empty-state">Dashboard data could not be loaded.</div>';
      window.AgriUi.alert(error.message);
    }
  }

  document.getElementById("refresh-dashboard").addEventListener("click", loadDashboard);
  loadDashboard();
})();
